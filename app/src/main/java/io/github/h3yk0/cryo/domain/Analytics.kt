// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.TxType
import java.time.YearMonth
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToLong

/* ===================== Previsão do fim do mês ===================== */

data class ForecastPoint(val day: Int, val actual: Long?, val projected: Long?)

data class MonthForecast(
    val ym: YearMonth,
    val dayOfMonth: Int,
    val daysInMonth: Int,
    val incomeSoFar: Long,
    val expenseSoFar: Long,
    val scheduledIncome: Long,
    val scheduledExpense: Long,
    val pendingBillsIncome: Long,
    val pendingBillsExpense: Long,
    /** Parcelas de dívidas deste mês (e atrasadas) que ainda não foram pagas. */
    val pendingDebts: Long,
    val dailyRate: Long,
    val projectedVariable: Long,
    val usedHistory: Boolean,
    val series: List<ForecastPoint>,
    /**
     * O que já está combinado para cada dia que falta (agendados, contas fixas e parcelas de dívidas), em centavos: entrada
     * positiva, saída negativa. Índice = dia do mês. O motor (RF-MOT-03) soma a isto o gasto do dia a dia simulado.
     */
    val plannedNet: List<Long> = emptyList(),
) {
    val projectedIncome: Long get() = incomeSoFar + scheduledIncome + pendingBillsIncome
    val projectedExpense: Long get() = expenseSoFar + scheduledExpense + pendingBillsExpense + pendingDebts + projectedVariable
    val projectedResult: Long get() = projectedIncome - projectedExpense
    val currentResult: Long get() = incomeSoFar - expenseSoFar
    val remainingDays: Int get() = daysInMonth - dayOfMonth

    /** Quanto dá para gastar por dia (incluindo hoje) e ainda terminar o mês no zero a zero. */
    val dailyAllowance: Long
        get() {
            val free = projectedIncome - expenseSoFar - scheduledExpense - pendingBillsExpense - pendingDebts
            return free / (remainingDays + 1)
        }
}

/** Gasto do dia a dia: não é conta fixa, nem parcela de cartão, nem pagamento de dívida. */
private fun isVariable(t: io.github.h3yk0.cryo.data.db.Tx) =
    t.type == TxType.EXPENSE && t.billId == null && t.debtId == null && t.installmentTotal <= 1

fun Ledger.forecast(): MonthForecast {
    val ym = today.ym()
    val days = ym.lengthOfMonth()
    val d = today.dayOfMonth
    val txs = monthTxs(ym)
    val past = txs.filter { !it.date.isAfter(today) }
    val future = txs.filter { it.date.isAfter(today) }

    val incomeSoFar = past.filter { it.type == TxType.INCOME }.sumOf { it.amount }
    val expenseSoFar = past.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
    val schedInc = future.filter { it.type == TxType.INCOME }.sumOf { it.amount }
    val schedExp = future.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }

    val pending = billStatuses(ym).filter { it.payment == null }
    val pendExp = pending.filter { it.bill.kind == CategoryKind.EXPENSE }.sumOf { it.bill.amount }
    val pendInc = pending.filter { it.bill.kind == CategoryKind.INCOME }.sumOf { it.bill.amount }
    // Parcelas de dívidas ainda não pagas. Pagamentos já agendados para depois de hoje entram em "agendados".
    val scheduledDebtPay = future.filter { it.type == TxType.EXPENSE && it.debtId != null }
        .groupBy { it.debtId!! }.mapValues { (_, list) -> list.sumOf { it.amount } }
    val debtsDue = activeDebts.map { debtInfo(it) }
        .map { it to (it.pendingThisMonth - (scheduledDebtPay[it.debt.id] ?: 0L)).coerceAtLeast(0) }
        .filter { it.second > 0 }
    val pendDebts = debtsDue.sumOf { it.second }

    // Ritmo de gastos do dia a dia (sem contas fixas e sem parcelas).
    val variableSoFar = past.filter(::isVariable).sumOf { it.amount }
    val currentRate = variableSoFar.toDouble() / d
    val hist = (1..3).map { ym.minusMonths(it.toLong()) }
        .map { m -> monthTxs(m).filter(::isVariable).sumOf { it.amount }.toDouble() / m.lengthOfMonth() }
        .filter { it > 0 }
    val histRate = if (hist.isEmpty()) null else hist.average()
    val usedHistory = histRate != null && d < 10
    val rate = when {
        histRate == null -> currentRate
        d >= 10 -> currentRate
        else -> { val w = d / 10.0; w * currentRate + (1 - w) * histRate }
    }
    val remaining = days - d
    val projectedVariable = (rate * remaining).roundToLong()

    // Série diária: real até hoje, projetada depois.
    val net = LongArray(days + 1)
    for (t in past) when (t.type) {
        TxType.INCOME -> net[t.date.dayOfMonth] += t.amount
        TxType.EXPENSE -> net[t.date.dayOfMonth] -= t.amount
        else -> {}
    }
    val planned = LongArray(days + 1)
    val points = ArrayList<ForecastPoint>(days)
    var cum = 0L
    for (day in 1..d) {
        cum += net[day]
        points += ForecastPoint(day, cum, if (day == d) cum else null)
    }
    if (d < days) {
        val proj = DoubleArray(days + 1)
        for (t in future) when (t.type) {
            TxType.INCOME -> planned[t.date.dayOfMonth] += t.amount
            TxType.EXPENSE -> planned[t.date.dayOfMonth] -= t.amount
            else -> {}
        }
        for (p in pending) {
            val day = max(p.due.dayOfMonth, d + 1).coerceAtMost(days)
            planned[day] += if (p.bill.kind == CategoryKind.INCOME) p.bill.amount else -p.bill.amount
        }
        for ((i, pend) in debtsDue) {
            val dueDay = if (i.overdueCount > 0) d + 1 else ym.dayClamped(i.debt.dueDay).dayOfMonth
            planned[max(dueDay, d + 1).coerceAtMost(days)] -= pend
        }
        for (day in d + 1..days) proj[day] = planned[day].toDouble()
        var pc = cum.toDouble()
        for (day in d + 1..days) {
            pc += proj[day] - rate
            points += ForecastPoint(day, null, pc.roundToLong())
        }
    } else if (pending.isNotEmpty() || pendDebts > 0) {
        // Último dia do mês: o que ainda está pendente entra direto no ponto final.
        val pendNet = pending.sumOf { if (it.bill.kind == CategoryKind.INCOME) it.bill.amount else -it.bill.amount } - pendDebts
        points += ForecastPoint(days, null, cum + pendNet)
    }

    return MonthForecast(
        ym = ym, dayOfMonth = d, daysInMonth = days,
        incomeSoFar = incomeSoFar, expenseSoFar = expenseSoFar,
        scheduledIncome = schedInc, scheduledExpense = schedExp,
        pendingBillsIncome = pendInc, pendingBillsExpense = pendExp, pendingDebts = pendDebts,
        dailyRate = rate.roundToLong(), projectedVariable = projectedVariable,
        usedHistory = usedHistory, series = points, plannedNet = planned.toList(),
    )
}

/* ======================== Fluxo do dinheiro ======================== */

/** [LENT] e [RETURNED] (2.0, RF-DIV-13): o que a pessoa emprestou (um destino) e o que voltou de quem devia (uma origem). */
enum class FlowKind { CATEGORY, SURPLUS, FROM_BALANCE, BORROWED, INVEST, GOALS, OTHERS, LENT, RETURNED }

/** Uma parte do fluxo. [categoryId] = a categoria dela (RF-ANA-10: o toque abre o Extrato filtrado); null nas que não são categoria. */
data class FlowNode(val label: String, val value: Long, val color: Int, val kind: FlowKind = FlowKind.CATEGORY, val categoryId: Long? = null)

data class MoneyFlow(val sources: List<FlowNode>, val destinations: List<FlowNode>) {
    val total: Long get() = max(sources.sumOf { it.value }, destinations.sumOf { it.value })
    val isEmpty: Boolean get() = total == 0L
}

fun Ledger.moneyFlow(ym: YearMonth, maxDestinations: Int = 6): MoneyFlow {
    val until = if (ym == today.ym()) today.dayOfMonth else null
    val sources = byCategory(ym, CategoryKind.INCOME, until).map {
        FlowNode(it.category?.name ?: Res.s(R.string.insights_sem_categoria), it.total, it.category?.color ?: 0xFF8A9296.toInt(), categoryId = it.category?.id)
    }.toMutableList()
    val expenses = byCategory(ym, CategoryKind.EXPENSE, until)
    val dest = expenses.take(maxDestinations).map {
        FlowNode(it.category?.name ?: Res.s(R.string.insights_sem_categoria), it.total, it.category?.color ?: 0xFF8A9296.toInt(), categoryId = it.category?.id)
    }.toMutableList()
    val others = expenses.drop(maxDestinations).sumOf { it.total }
    if (others > 0) dest += FlowNode(Res.s(R.string.analytics_outras_categorias), others, 0xFF9E9E9E.toInt(), FlowKind.OTHERS)

    val summary = monthSummary(ym, until)
    if (summary.borrowed > 0) sources += FlowNode(Res.s(R.string.analytics_dinheiro_emprestado), summary.borrowed, 0xFFB23A48.toInt(), FlowKind.BORROWED)
    // RF-DIV-13: o que voltou de quem devia é uma origem, e o que a pessoa emprestou, um destino (nenhum dos dois é renda ou gasto).
    if (summary.returned > 0) sources += FlowNode(Res.s(R.string.analytics_recebido_de_volta), summary.returned, 0xFF00ACC1.toInt(), FlowKind.RETURNED)
    if (summary.invested > 0) dest += FlowNode(Res.s(R.string.home_investments), summary.invested, 0xFF3F51B5.toInt(), FlowKind.INVEST)
    if (summary.saved > 0) dest += FlowNode(Res.s(R.string.home_goals), summary.saved, 0xFF00897B.toInt(), FlowKind.GOALS)
    if (summary.lent > 0) dest += FlowNode(Res.s(R.string.analytics_emprestado), summary.lent, 0xFFF57C00.toInt(), FlowKind.LENT)

    val totalIn = sources.sumOf { it.value }
    val totalOut = dest.sumOf { it.value }
    if (totalIn > totalOut) dest += FlowNode(Res.s(R.string.insights_sobrou), totalIn - totalOut, 0xFF2E7D32.toInt(), FlowKind.SURPLUS)
    if (totalOut > totalIn) sources += FlowNode(Res.s(R.string.analytics_saldo_que_voce_ja), totalOut - totalIn, 0xFF78909C.toInt(), FlowKind.FROM_BALANCE)
    return MoneyFlow(sources, dest)
}

/* ========================= Evolução mensal ========================= */

data class MonthBar(val ym: YearMonth, val income: Long, val expense: Long)

fun Ledger.lastMonths(n: Int = 6, end: YearMonth = today.ym()): List<MonthBar> =
    (n - 1 downTo 0).map { end.minusMonths(it.toLong()) }.map {
        val s = monthSummary(it)
        MonthBar(it, s.income, s.expense)
    }

/* ===================== Percepções automáticas ===================== */

/**
 * [topic] marca as percepções que repetem um aviso (conta vencida, orçamento estourado): a central de avisos (RF-INI-19) já
 * mostra esses avisos no grupo deles e deixa a percepção de fora para não dizer a mesma coisa duas vezes.
 */
/** Uma frase percebida. [hidden] = a mesma frase com os valores escondidos ("Esconder valores", ERR-077). */
data class Insight(val text: String, val positive: Boolean?, val topic: String? = null, val hidden: String = text)

/** Frases curtas que o app "percebe" sozinho, comparando com o mesmo período do mês anterior. */
fun Ledger.insights(): List<Insight> {
    val out = ArrayList<Insight>()
    val ym = today.ym()
    val d = today.dayOfMonth
    val prev = ym.minusMonths(1)
    val prevUntil = minOf(d, prev.lengthOfMonth())
    val now = monthSummary(ym, d)
    val before = monthSummary(prev, prevUntil)

    if (before.expense > 0 && now.expense > 0) {
        val pct = ((now.expense - before.expense) * 100.0 / before.expense).roundToLong()
        if (abs(pct) >= 5) {
            out += if (pct < 0) Insight(Res.s(R.string.analytics_ate_hoje_voce_gastou_2, Num.percent(abs(pct).toInt()), Dates.monthInSentence(prev)), true)
            else Insight(Res.s(R.string.analytics_ate_hoje_voce_gastou, Num.percent(pct.toInt()), Dates.monthInSentence(prev)), false)
        }
    }

    val cats = byCategory(ym, CategoryKind.EXPENSE, d)
    val prevCats = byCategory(prev, CategoryKind.EXPENSE, prevUntil).associate { it.category?.id to it.total }
    cats.firstOrNull()?.let { top ->
        if (top.total > 0 && now.expense > 0) {
            val share = (top.total * 100.0 / now.expense).roundToLong()
            out += Insight(Res.s(R.string.analytics_seu_maior_gasto_mes, top.category?.name ?: Res.s(R.string.analytics_sem_categoria), Num.percent(share.toInt())), null)
        }
    }
    cats.mapNotNull { c ->
        val p = prevCats[c.category?.id] ?: return@mapNotNull null
        if (p < 2000 || c.total < 2000) return@mapNotNull null
        val pct = ((c.total - p) * 100.0 / p).roundToLong()
        if (pct >= 30) c to pct else null
    }.maxByOrNull { it.second }?.let { (c, pct) ->
        out += Insight(Res.s(R.string.analytics_subiu_relacao_ao_mesmo, c.category?.name ?: Res.s(R.string.analytics_categoria), Num.percent(pct.toInt())), false)
    }

    budgetUsages(ym).firstOrNull { it.ratio >= 1f }?.let {
        out += Insight(
            Res.s(R.string.analytics_orcamento_ja_passou_limite, it.category.name, Money.format(-it.remaining)), false, "alert:budget:${it.category.id}",
            Res.s(R.string.analytics_orcamento_ja_passou_limite, it.category.name, Money.HIDDEN),
        )
    }
    val overdue = billStatuses(ym).count { it.state == BillState.OVERDUE }
    if (overdue > 0) out += Insight(Res.p(R.plurals.insight_bills_overdue, overdue, overdue), false, "alert:bills")

    val debts = debtOverview
    if (debts.overdueCount > 0) {
        out += Insight(
            Res.p(R.plurals.insight_debts_overdue, debts.overdueCount, debts.overdueCount),
            false, "alert:debts",
        )
    }
    activeDebts.map { debtInfo(it) }
        .firstOrNull { it.isPaidOff && it.lastPayment?.ym() == ym }
        ?.let { out += Insight(Res.s(R.string.analytics_voce_quitou_neste_mes, it.debt.name), true) }

    if (now.income > 0 && now.expense < now.income && d >= 15) {
        val pct = ((now.income - now.expense) * 100.0 / now.income).roundToLong()
        if (pct >= 10) out += Insight(Res.s(R.string.analytics_voce_esta_guardando_que, Num.percent(pct.toInt())), true)
    }
    return out
}
