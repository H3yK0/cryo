// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtAdjustment
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.max
import kotlin.math.min

/**
 * Situação de uma dívida:
 * - PAID_OFF: quitada
 * - OVERDUE: tem parcela vencida (ou passou do prazo combinado)
 * - DUE_SOON: a próxima parcela vence em até 3 dias
 * - UPCOMING: a próxima parcela ainda está longe
 * - PAID_THIS_MONTH: a parcela deste mês já foi paga
 * - FREE: sem parcelas fixas (paga quando puder)
 */
enum class DebtState { PAID_OFF, OVERDUE, DUE_SOON, UPCOMING, PAID_THIS_MONTH, FREE }

/**
 * Os números de uma dívida. Em "Me devem" (DAD-18) valem os mesmos campos, do outro lado: [outstanding] = quanto falta
 * receber, [paid] = o que já voltou (LEND_IN), [borrowed] = o que a pessoa emprestou depois do cadastro (LEND_OUT) e o
 * estado diz se quem deve está atrasado, perto do dia combinado ou em dia.
 */
data class DebtInfo(
    val debt: Debt,
    /** Quanto falta pagar (pode ser ≤ 0 se quitada). */
    val outstanding: Long,
    /** Quanto foi pago pelo Cryo. */
    val paid: Long,
    /** Dinheiro emprestado depois do cadastro (DEBT_IN). */
    val borrowed: Long,
    /** Juros/encargos (+) e descontos (−). */
    val adjusted: Long,
    val installmentsPaid: Int,
    val installmentsTotal: Int,
    val installmentsLeft: Int,
    /** Vencimento da próxima parcela em aberto (ou o prazo combinado, nas dívidas sem parcelas). */
    val nextDue: LocalDate?,
    /** Quanto falta da próxima parcela. */
    val nextAmount: Long,
    val state: DebtState,
    /** Parcelas já vencidas e não pagas. */
    val overdueCount: Int,
    /** O que deveria ser pago até o fim deste mês (inclui atrasadas) e ainda não foi. */
    val pendingThisMonth: Long,
    /** Mês previsto da última parcela (ou do prazo). */
    val payoffYm: YearMonth?,
    /** Dívidas sem parcelas, com prazo: quanto pagar por mês para quitar a tempo. */
    val monthlyNeeded: Long?,
    val lastPayment: LocalDate?,
    /**
     * ERR-098 (auditoria do backup 6), só em "Me devem": o que voltou a mais do que faltava naquele dia, os juros
     * combinados ([DebtMath.receivableTimeline]). Já está dentro de [paid] (é dinheiro que entrou), mas não baixa o saldo.
     */
    val interest: Long = 0,
) {
    val hasInstallments: Boolean get() = debt.installmentAmount > 0
    val isPaidOff: Boolean get() = state == DebtState.PAID_OFF
    val remaining: Long get() = max(0, outstanding)

    /** Quanto já foi pago, contando as parcelas pagas antes de usar o Cryo. */
    val paidAll: Long get() = paid + debt.paidBefore.toLong() * debt.installmentAmount

    val progress: Float
        get() = when {
            isPaidOff -> 1f
            hasInstallments && installmentsTotal > 0 -> installmentsPaid.toFloat() / installmentsTotal
            paid + remaining > 0 -> (paid.toFloat() / (paid + remaining)).coerceIn(0f, 1f)
            else -> 0f
        }
}

object DebtMath {
    /**
     * "Eu devo": diferença de até R$ 0,50 é tratada como arredondamento (a parcela do banco nem sempre fecha no centavo).
     * ERR-099 (auditoria do backup 6): em "Me devem" não há folga nenhuma, vale o centavo exato ([toleranceOf]); perdoar
     * o resto é sempre uma escolha da pessoa ("Atualizar saldo", que grava um ajuste).
     */
    const val TOLERANCE = 50L

    /** A folga de cada lado: [TOLERANCE] em "Eu devo", zero em "Me devem" (ERR-099). */
    fun toleranceOf(side: DebtSide): Long = if (side == DebtSide.OWED_TO_ME) 0L else TOLERANCE

    /**
     * O saldo de quem me deve depois de cada coisa, na ordem em que aconteceu ([balance]), e os juros combinados: o que
     * voltou a mais do que faltava ([interest], e de cada "Recebi de volta" em [interestOf]).
     */
    data class ReceivableTimeline(val balance: Long, val interest: Long, val interestOf: Map<Long, Long>)

    /**
     * ERR-098 (auditoria do backup 6): em "Me devem", o que volta a mais do que faltava são juros combinados: o saldo
     * para no zero, e o próximo empréstimo começa do zero. Antes, a folha "Recebi" gravava os juros à parte (um ajuste) e
     * o formulário "Recebi de volta" não gravava nada: o saldo ficava negativo e o próximo "Emprestei" comia a diferença
     * (devia R$ 100, voltaram R$ 120, emprestou mais R$ 50: o Cryo dizia R$ 30, e não R$ 50). Agora a conta é uma só,
     * feita aqui com o que está lançado: os dois caminhos dão o mesmo, e editar, apagar ou desfazer o "Recebi de volta"
     * acerta os juros sozinho (não há nada guardado à parte para ficar para trás).
     *
     * A ordem: a das datas; no mesmo dia, a ordem em que foi anotado (`createdAt`, e no mesmo instante a ordem de
     * gravação). O que veio junto do mesmo extrato tem a mesma hora e a ordem do arquivo, que não diz nada: ali, primeiro o
     * que aumenta o saldo. O que volta quando a pessoa não devia nada (o recebimento tem data de antes do empréstimo, ou
     * foi importado antes de o empréstimo ser anotado no mesmo dia) espera o empréstimo seguinte: paga esse empréstimo, e
     * o que sobrar no fim daquele dia são juros (se nenhum empréstimo vier, tudo são juros: voltou sem nada emprestado).
     */
    fun receivableTimeline(d: Debt, txs: List<Tx>, adjustments: List<DebtAdjustment>): ReceivableTimeline {
        class Step(val date: LocalDate, val at: Long, val batch: Int, val seq: Long, val amount: Long, val txId: Long?)
        val steps = ArrayList<Step>(txs.size + adjustments.size)
        for (t in txs) when (t.type) {
            TxType.LEND_OUT -> steps += Step(t.date, t.createdAt, 0, t.id, t.amount, null)
            // A volta que veio de um extrato fica depois do que aumenta o saldo, entre os que têm a mesma hora.
            TxType.LEND_IN -> steps += Step(t.date, t.createdAt, if (t.importKey != null) 1 else 0, t.id, -t.amount, t.id)
            else -> Unit
        }
        // Os ajustes têm ids de outra tabela: no mesmo instante, depois dos lançamentos, na ordem deles.
        for (a in adjustments) steps += Step(a.date, a.createdAt, 0, Long.MAX_VALUE / 2 + a.id, a.amount, null)
        steps.sortWith(compareBy<Step>({ it.date }, { it.at }, { it.batch }, { it.seq }))
        var balance = d.initialBalance
        var interest = 0L
        val interestOf = HashMap<Long, Long>()
        // O que voltou quando nada era devido, esperando o empréstimo seguinte: [id do recebimento, quanto ainda espera].
        val held = ArrayDeque<LongArray>()
        fun release() {
            for (h in held) if (h[1] > 0) { interest += h[1]; interestOf.merge(h[0], h[1], Long::plus) }
            held.clear()
        }
        var i = 0
        while (i < steps.size) {
            val day = steps[i].date
            var usedHeld = false
            while (i < steps.size && steps[i].date == day) {
                val st = steps[i++]
                if (st.amount >= 0) {
                    balance += st.amount
                    // O dinheiro que esperava paga este empréstimo (o recebimento mais antigo primeiro).
                    while (balance > 0 && held.isNotEmpty()) {
                        val h = held.first()
                        val use = minOf(h[1], balance)
                        balance -= use
                        h[1] -= use
                        usedHeld = true
                        if (h[1] == 0L) held.removeFirst()
                    }
                    continue
                }
                val down = -st.amount
                val txId = st.txId
                when {
                    // Perdoar (um ajuste para baixo) nunca passa do que falta.
                    txId == null -> balance = (balance - down).coerceAtLeast(0)
                    balance <= 0 -> held.addLast(longArrayOf(txId, down))
                    down > balance -> {
                        val extra = down - balance
                        interest += extra
                        interestOf.merge(txId, extra, Long::plus)
                        balance = 0
                    }
                    else -> balance -= down
                }
            }
            // No fim do dia em que o dinheiro que esperava pagou um empréstimo, o que sobrou dele são juros.
            if (usedHeld) release()
        }
        release()
        return ReceivableTimeline(balance, interest, interestOf)
    }

    /** O que um "Recebi de volta" fez: os juros dele (o que passou do que faltava) e quanto ficou faltando (hoje). */
    data class ReceiptResult(val interest: Long, val left: Long)

    /**
     * ERR-098: a mesma conta para a folha "Recebi" (no repositório, logo depois de gravar) e para o formulário "Recebi de
     * volta" (e o crédito do extrato que vira um): a linha do tempo até hoje ([receipt] já entre os [txs]; com a data no
     * futuro, até o dia dele).
     */
    fun receiptOf(d: Debt, txs: List<Tx>, adjustments: List<DebtAdjustment>, receipt: Tx, today: LocalDate): ReceiptResult {
        val until = if (receipt.date.isAfter(today)) receipt.date else today
        val line = receivableTimeline(
            d,
            txs.filter { it.debtId == d.id && !it.date.isAfter(until) },
            adjustments.filter { it.debtId == d.id && !it.date.isAfter(until) },
        )
        return ReceiptResult(line.interestOf[receipt.id] ?: 0L, line.balance)
    }

    /**
     * DAD-18: o tipo do lançamento que baixa o saldo de cada lado: o pagamento da dívida (um gasto comum, [TxType.EXPENSE])
     * ou o que voltou de quem me deve ([TxType.LEND_IN], "Recebi de volta").
     */
    fun payType(side: DebtSide): TxType = if (side == DebtSide.OWED_TO_ME) TxType.LEND_IN else TxType.EXPENSE

    /**
     * DAD-18: o tipo do lançamento que aumenta o saldo de cada lado: o dinheiro emprestado que entrou ([TxType.DEBT_IN]) ou o
     * que eu emprestei ([TxType.LEND_OUT], "Emprestei").
     */
    fun moreType(side: DebtSide): TxType = if (side == DebtSide.OWED_TO_ME) TxType.LEND_OUT else TxType.DEBT_IN

    fun info(d: Debt, txs: List<Tx>, adjustments: List<DebtAdjustment>, today: LocalDate): DebtInfo {
        val past = txs.filter { !it.date.isAfter(today) }
        // A mesma conta dos dois lados (DAD-18): só mudam os tipos que baixam e que aumentam o saldo.
        val payType = payType(d.side)
        val moreType = moreType(d.side)
        val payments = past.filter { it.type == payType }
        val paid = payments.sumOf { it.amount }
        val borrowed = past.filter { it.type == moreType }.sumOf { it.amount }
        val pastAdj = adjustments.filter { !it.date.isAfter(today) }
        val adjusted = pastAdj.sumOf { it.amount }
        // ERR-098: em "Me devem", o saldo é o da linha do tempo (o que voltou a mais naquele dia são juros, não crédito).
        val timeline = if (d.side == DebtSide.OWED_TO_ME) receivableTimeline(d, past, pastAdj) else null
        val outstanding = timeline?.balance ?: (d.initialBalance + borrowed + adjusted - paid)
        val interest = timeline?.interest ?: 0L
        // O que baixou parcelas: sem os juros, que não pagam parcela nenhuma.
        val principal = paid - interest
        val tolerance = toleranceOf(d.side)
        val paidOff = outstanding <= tolerance
        val lastPayment = payments.maxOfOrNull { it.date }
        val a = d.installmentAmount

        if (a <= 0) {
            val deadline = d.deadline
            val monthly = if (deadline == null || paidOff) null else {
                val months = ChronoUnit.MONTHS.between(today.ym(), deadline.ym()).coerceAtLeast(0) + 1
                (outstanding + months - 1) / months
            }
            val state = when {
                paidOff -> DebtState.PAID_OFF
                deadline != null && deadline.isBefore(today) -> DebtState.OVERDUE
                else -> DebtState.FREE
            }
            return DebtInfo(
                debt = d, outstanding = outstanding, paid = paid, borrowed = borrowed, adjusted = adjusted,
                installmentsPaid = 0, installmentsTotal = 0, installmentsLeft = 0,
                nextDue = if (paidOff) null else deadline, nextAmount = if (paidOff) 0 else monthly ?: max(0, outstanding),
                state = state, overdueCount = if (state == DebtState.OVERDUE) 1 else 0, pendingThisMonth = 0,
                payoffYm = if (paidOff) null else deadline?.ym(), monthlyNeeded = monthly, lastPayment = lastPayment,
                interest = interest,
            )
        }

        // Parcelas cobertas pelos pagamentos (o dinheiro pago quita sempre a parcela mais antiga primeiro).
        val kPaid = ((principal + tolerance) / a).toInt().coerceAtLeast(0)
        val left = if (paidOff) 0 else ((outstanding - tolerance + a - 1) / a).toInt().coerceAtLeast(1)
        val start = ymOf(d.startYm)
        val nextDue = if (paidOff) null else start.plusMonths(kPaid.toLong()).dayClamped(d.dueDay)
        val partial = (principal - kPaid.toLong() * a).coerceAtLeast(0)
        val nextAmount = if (paidOff) 0 else min(outstanding, a - partial).coerceAtLeast(0)

        val cur = today.ym()
        val dueThroughMonth = if (cur < start) 0L else ChronoUnit.MONTHS.between(start, cur) + 1
        val dueCount = min(dueThroughMonth, (kPaid + left).toLong())
        val pending = if (paidOff) 0 else (dueCount * a - principal).coerceIn(0, outstanding)

        var overdue = 0
        var k = kPaid
        while (k < kPaid + left && start.plusMonths(k.toLong()).dayClamped(d.dueDay).isBefore(today)) {
            overdue++; k++
        }
        val state = when {
            paidOff -> DebtState.PAID_OFF
            overdue > 0 -> DebtState.OVERDUE
            nextDue!!.ym() > cur && cur >= start -> DebtState.PAID_THIS_MONTH
            ChronoUnit.DAYS.between(today, nextDue) <= 3 -> DebtState.DUE_SOON
            else -> DebtState.UPCOMING
        }
        // Quitada (às vezes com desconto, pagando menos que as parcelas): conta todas as parcelas como pagas.
        val installmentsPaid = if (paidOff) max(d.paidBefore + kPaid, d.installmentCount) else d.paidBefore + kPaid
        return DebtInfo(
            debt = d, outstanding = outstanding, paid = paid, borrowed = borrowed, adjusted = adjusted,
            installmentsPaid = installmentsPaid, installmentsTotal = installmentsPaid + left, installmentsLeft = left,
            nextDue = nextDue, nextAmount = nextAmount, state = state, overdueCount = overdue, pendingThisMonth = pending,
            payoffYm = nextDue?.ym()?.plusMonths((left - 1).toLong()), monthlyNeeded = null, lastPayment = lastPayment,
            interest = interest,
        )
    }

    /** Parcela de uma dívida que vence no mês [ym] (para a lista de contas fixas). */
    data class MonthInstallment(val info: DebtInfo, val number: Int, val due: LocalDate, val paid: Boolean, val payable: Boolean)

    fun installmentIn(info: DebtInfo, ym: YearMonth): MonthInstallment? {
        val d = info.debt
        if (d.installmentAmount <= 0) return null
        val start = ymOf(d.startYm)
        if (ym < start) return null
        // Quitada antes do fim: não mostra parcelas nos meses depois da quitação.
        if (info.isPaidOff && ym > (info.lastPayment?.ym() ?: start)) return null
        val k = ChronoUnit.MONTHS.between(start, ym).toInt()
        val kPaid = info.installmentsPaid - d.paidBefore
        if (k >= kPaid + info.installmentsLeft) return null
        return MonthInstallment(
            info = info, number = d.paidBefore + k + 1, due = ym.dayClamped(d.dueDay),
            paid = k < kPaid, payable = k == kPaid,
        )
    }

    /** Primeira parcela a pagar sugerida no cadastro: se o vencimento deste mês já passou, a do mês que vem. */
    fun suggestedStart(today: LocalDate, dueDay: Int): YearMonth =
        if (today.dayOfMonth > dueDay) today.ym().plusMonths(1) else today.ym()
}

/** Categoria usada nos pagamentos de dívidas. */
fun List<Category>.debtCategory(): Category? =
    firstOrNull { it.kind == CategoryKind.EXPENSE && !it.archived && it.icon == DefaultData.DEBT_ICON }
        ?: firstOrNull { it.kind == CategoryKind.EXPENSE && !it.archived && it.name.normalized().contains("divida") }

/** Visão geral de todas as dívidas em aberto (ou, em [Ledger.receivableOverview], de tudo o que me devem). */
data class DebtOverview(
    val total: Long,
    val paidAll: Long,
    val monthlyInstallments: Long,
    val pendingThisMonth: Long,
    val overdueCount: Int,
    val freeOfDebtYm: YearMonth?,
    val open: List<DebtInfo>,
) {
    val progress: Float get() = if (paidAll + total > 0) paidAll.toFloat() / (paidAll + total) else 0f
}
