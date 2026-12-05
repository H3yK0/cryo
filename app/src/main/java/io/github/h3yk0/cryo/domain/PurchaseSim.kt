// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.predict.MonthEnds
import java.time.LocalDate
import java.time.YearMonth

/**
 * RF-SIM-01: uma compra que a pessoa pensa fazer. [amount] é o total (com os juros, se for parcelada); [cashPrice], o preço
 * à vista, se ela souber (RF-SIM-02: para mostrar quanto o parcelado custa a mais). Com [cardId], é no cartão; senão, na
 * conta [accountId] (ou na principal), à vista ou em parcelas de carnê ou boleto. [key] só identifica a compra na tela.
 */
data class SimPurchase(
    val key: Int,
    val name: String,
    val amount: Long,
    val month: YearMonth,
    val cardId: Long? = null,
    val accountId: Long? = null,
    val installments: Int = 1,
    val categoryId: Long? = null,
    val cashPrice: Long = 0L,
    val on: Boolean = true,
) {
    val parts: Int get() = installments.coerceIn(1, PurchaseSim.MAX_PARTS)
    val counts: Boolean get() = on && amount > 0

    /** RF-SIM-03: carnê ou boleto parcelado na conta só vira conta fixa (o lançamento parcela só no cartão). */
    val canLaunch: Boolean get() = cardId != null || parts == 1

    /**
     * Em texto, para guardar a lista enquanto a tela existe (girar o celular) e para levar a compra ao formulário pelo
     * endereço da tela (RF-SIM-03). O nome vai por último: pode ter qualquer caractere.
     */
    fun encode(): String = listOf(
        VERSION, key, amount, month.key(), cardId ?: 0, accountId ?: 0, installments, categoryId ?: 0, cashPrice, if (on) 1 else 0, name,
    ).joinToString(";")

    companion object {
        private const val VERSION = "s1"

        fun decode(s: String?): SimPurchase? {
            if (s.isNullOrEmpty()) return null
            val f = s.split(';', limit = 11)
            if (f.size < 11 || f[0] != VERSION) return null
            return runCatching {
                SimPurchase(
                    key = f[1].toInt(), amount = f[2].toLong().coerceAtLeast(0L), month = ymOf(f[3].toInt()),
                    cardId = f[4].toLong().takeIf { it > 0 }, accountId = f[5].toLong().takeIf { it > 0 },
                    installments = f[6].toInt().coerceIn(1, PurchaseSim.MAX_PARTS), categoryId = f[7].toLong().takeIf { it > 0 },
                    cashPrice = f[8].toLong().coerceAtLeast(0L), on = f[9] == "1", name = f[10],
                )
            }.getOrNull()
        }
    }
}

/** O fim de um mês sem e com as compras (RF-PRV-10, o mesmo número do Início). */
data class SimMonth(val ym: YearMonth, val without: Long, val with: Long, val perDay: Long)

/** Um orçamento no mês da compra: [categoryId] = [GeneralBudget.ID] é o Geral. [before] e [after] são o gasto do mês. */
data class SimBudget(val categoryId: Long, val ym: YearMonth, val limit: Long, val before: Long, val after: Long)

/** Uma fatura que recebe parcela: o total sem e com as compras. */
data class SimInvoice(val cardId: Long, val ym: YearMonth, val before: Long, val after: Long)

/** Quanto o parcelado custa a mais que o preço à vista (0 = nada a mais). */
data class SimCost(val key: Int, val name: String, val parts: Int, val extra: Long)

/**
 * O resultado: [months] são os meses que as compras ligadas tocam, em ordem; [tightest], o de fim mais baixo com elas;
 * [fits] = todos fecham em zero ou mais. [alternative] = em quantas parcelas no cartão tudo caberia (null = não há).
 */
data class SimResult(
    val months: List<SimMonth>,
    val tightest: SimMonth?,
    val fits: Boolean,
    val alternative: Int?,
    val budgets: List<SimBudget>,
    val invoices: List<SimInvoice>,
    val costs: List<SimCost>,
) {
    val empty: Boolean get() = months.isEmpty()
}

/**
 * RF-SIM-01..03 (1.9, pedido do Hanry, LA10: "uma calculadora interna para saber se vale a pena comprar ou não"). Tudo na
 * hora e só na memória (decisão do Hanry, 03/12/2026): cada compra vira movimentações de mentira, montadas do mesmo jeito
 * que o Cryo gravaria (a mesma divisão das parcelas, a mesma fatura pela data, `FinanceRepository.saveCardPurchase`), e
 * entra numa cópia da fotografia dos dados. As contas são as do próprio app: o fim do mês real (RF-PRV-10), os orçamentos
 * e as faturas; nada é estimado (PRI-05) e nada é gravado. Regras puras, para a tela e os testes.
 */
object PurchaseSim {
    /** O máximo de parcelas de uma compra simulada. */
    const val MAX_PARTS = 24

    /** Até quantas parcelas no cartão o Cryo procura uma saída quando a compra não cabe. */
    const val MAX_ALTERNATIVE = 12

    /** Quantos meses à frente a compra pode ser planejada (contando o de hoje). */
    const val MONTHS_AHEAD = 24

    /**
     * O dia da compra: hoje, se for neste mês; num mês que vem, o mesmo dia do mês de hoje (o que decide a fatura no
     * cartão, como se a pessoa comprasse "daqui a um mês"). Um mês que já passou conta como este.
     */
    fun dateOf(today: LocalDate, month: YearMonth): LocalDate =
        if (!month.isAfter(today.ym())) today else month.dayClamped(today.dayOfMonth)

    /**
     * As movimentações de mentira de uma compra. Os números são negativos (nunca batem com os do banco), e a marca de
     * "não é conta fixa" (`billYm = 0`, [BillMatcher.NOT_A_BILL]) impede o casador de tomar a compra por uma conta fixa.
     */
    fun txsOf(l: Ledger, p: SimPurchase, mainAccount: Long?): List<Tx> {
        val date = dateOf(l.today, p.month)
        val base = Tx(
            id = -(p.key.toLong() * 100 + 1), type = TxType.EXPENSE, amount = p.amount, date = date,
            description = p.name.trim(), categoryId = p.categoryId, billYm = BillMatcher.NOT_A_BILL,
        )
        val n = p.parts
        val card = p.cardId?.let { l.card[it] }
        if (card != null) {
            val first = CardMath.invoiceFor(card, date)
            if (n <= 1) return listOf(base.copy(cardId = card.id, invoiceYm = first.key()))
            return CardMath.split(p.amount, n).mapIndexed { i, v ->
                base.copy(
                    id = base.id - i, amount = v, date = date.plusMonths(i.toLong()), cardId = card.id,
                    invoiceYm = first.plusMonths(i.toLong()).key(), installmentGroup = "sim:${p.key}",
                    installmentNumber = i + 1, installmentTotal = n,
                )
            }
        }
        val account = p.accountId ?: mainAccount
        if (n <= 1) return listOf(base.copy(accountId = account))
        // Carnê ou boleto parcelado: uma saída por mês na conta, contadas como parcelas (RF-PRV-10, "dívidas e parcelas").
        return CardMath.split(p.amount, n).mapIndexed { i, v ->
            base.copy(
                id = base.id - i, amount = v, date = date.plusMonths(i.toLong()), accountId = account,
                installmentGroup = "sim:${p.key}", installmentNumber = i + 1, installmentTotal = n,
            )
        }
    }

    /**
     * RF-SIM-03: a conta fixa que a compra vira (o formulário já preenchido; nada é salvo sem a pessoa confirmar): uma
     * cobrança por mês, do valor de cada parcela, do mês da compra até a última parcela (à vista, só naquele mês), no dia
     * do mês da compra, no cartão ou na conta dela. ERR-095: a conta fixa repete um valor só, então fica com a parcela de
     * sempre; a primeira, que leva os centavos que não dividem, repetiria o centavo a mais em todos os meses e o total
     * passaria do preço (o que fica de fora é menos de um centavo por parcela, e o formulário mostra quanto: [billCheck],
     * ERR-100).
     */
    fun billOf(p: SimPurchase, today: LocalDate, mainAccount: Long?): Bill {
        val date = dateOf(today, p.month)
        val start = date.ym()
        return Bill(
            name = p.name.trim(), amount = CardMath.split(p.amount, p.parts).last(), dueDay = date.dayOfMonth,
            categoryId = p.categoryId, cardId = p.cardId, accountId = if (p.cardId != null) null else p.accountId ?: mainAccount,
            startYm = start.key(), every = 1, installments = 1, endYm = start.plusMonths((p.parts - 1).toLong()).key(),
        )
    }

    /**
     * ERR-100: quanto a conta fixa que veio de uma compra soma, para o formulário mostrar antes do "Salvar". A conta fixa
     * repete um valor só: com centavos que não dividem (R$ 1.200,01 em 6), ela fica com a parcela de sempre (ERR-095) e
     * soma um pouco menos que a compra, e a pessoa vê quanto e decide (pode mudar o valor ou os meses no próprio
     * formulário). [count] é quantas vezes ela vence, de [first] a [last], [each] por vez (os mesmos meses que o `Ledger`
     * conta, por `BillCycle.partOf`); [gap] é a compra menos o total: a menos, se positivo; a mais, se negativo.
     */
    data class BillCheck(val count: Int, val first: YearMonth, val last: YearMonth, val each: Long, val total: Long, val gap: Long) {
        /** O que falta é só o resto da divisão: menos de um centavo por vencimento. */
        val onlyCents: Boolean get() = gap in 1 until count
    }

    /** A conta de [BillCheck] para a compra de [price]; sem prazo, sem valor ou sem vencimento, não há total (null). */
    fun billCheck(price: Long, b: Bill): BillCheck? {
        if (b.endYm == 0 || b.amount <= 0) return null
        val end = ymOf(b.endYm)
        val due = generateSequence(ymOf(b.startYm)) { it.plusMonths(1) }.takeWhile { !it.isAfter(end) }
            .filter { BillCycle.partOf(b, it) != null }.toList()
        if (due.isEmpty()) return null
        val total = b.amount * due.size
        return BillCheck(due.size, due.first(), due.last(), b.amount, total, price - total)
    }

    /** ERR-100: a frase do formulário (o total, os meses e a diferença para a compra), na língua e na moeda de agora. */
    fun billCheckText(check: BillCheck, price: Long, today: LocalDate): String {
        val each = Money.format(check.each)
        val period = if (check.count == 1) {
            Res.s(R.string.sim_bill_period_one, each, Dates.monthYearInSentence(check.first, today))
        } else {
            Res.s(R.string.sim_bill_period, check.count, each, Dates.monthYearInSentence(check.first, today), Dates.monthYearInSentence(check.last, today))
        }
        val total = Money.format(check.total)
        return when {
            check.gap == 0L -> Res.s(R.string.sim_bill_total_same, total, period)
            check.onlyCents -> Res.s(R.string.sim_bill_total_cents, total, period, Money.format(check.gap), Money.format(price), check.count)
            check.gap > 0 -> Res.s(R.string.sim_bill_total_less, total, period, Money.format(check.gap), Money.format(price))
            else -> Res.s(R.string.sim_bill_total_more, total, period, Money.format(-check.gap), Money.format(price))
        }
    }

    /** A cópia dos dados com as compras ligadas (o livro-caixa de "e se eu comprar?"). */
    fun with(l: Ledger, purchases: List<SimPurchase>, mainAccount: Long?): Ledger {
        val extra = purchases.filter { it.counts }.flatMap { txsOf(l, it, mainAccount) }
        return Ledger(l.s.copy(txs = l.s.txs + extra), l.today)
    }

    fun run(l: Ledger, purchases: List<SimPurchase>, mainAccount: Long?): SimResult {
        val active = purchases.filter { it.counts }
        if (active.isEmpty()) return SimResult(emptyList(), null, true, null, emptyList(), emptyList(), emptyList())
        val extra = active.flatMap { txsOf(l, it, mainAccount) }
        val hypo = Ledger(l.s.copy(txs = l.s.txs + extra), l.today)
        val months = monthsOf(l, extra).map { m ->
            val with = MonthEnds.at(hypo, m)
            SimMonth(m, MonthEnds.at(l, m).total, with.total, with.perDay)
        }
        val tightest = months.minByOrNull { it.with }
        val fits = months.all { it.with >= 0 }
        return SimResult(
            months = months,
            tightest = tightest,
            fits = fits,
            alternative = if (fits) null else alternative(l, active, mainAccount),
            budgets = budgets(l, hypo, active),
            invoices = invoices(l, hypo, extra),
            costs = active.filter { it.cashPrice > 0 && it.parts > 1 }
                .map { SimCost(it.key, it.name.trim(), it.parts, (it.amount - it.cashPrice).coerceAtLeast(0L)) },
        )
    }

    /** Os meses que as movimentações de mentira tocam, a partir deste. */
    private fun monthsOf(l: Ledger, txs: List<Tx>): List<YearMonth> {
        val now = l.today.ym()
        return txs.map { it.date.ym() }.filter { !it.isBefore(now) }.distinct().sorted()
    }

    /**
     * Quando não cabe: o menor número de parcelas no cartão (até [MAX_ALTERNATIVE], e mais do que já estão) que faz todos
     * os meses fecharem em zero ou mais. Cada compra vai para o cartão dela ou, se for na conta, para o primeiro cartão
     * ativo. Null sem cartão ou quando nem assim cabe.
     */
    private fun alternative(l: Ledger, active: List<SimPurchase>, mainAccount: Long?): Int? {
        val fallback = active.firstNotNullOfOrNull { p -> p.cardId?.let { l.card[it] }?.takeIf { !it.archived } }
            ?: l.activeCards.firstOrNull() ?: return null
        val already = active.maxOf { it.parts }
        for (n in (already + 1)..MAX_ALTERNATIVE) {
            val trial = active.map { p ->
                val card = p.cardId?.let { l.card[it] }?.takeIf { !it.archived } ?: fallback
                p.copy(cardId = card.id, accountId = null, installments = n)
            }
            val extra = trial.flatMap { txsOf(l, it, mainAccount) }
            val hypo = Ledger(l.s.copy(txs = l.s.txs + extra), l.today)
            if (monthsOf(l, extra).all { MonthEnds.at(hypo, it).total >= 0 }) return n
        }
        return null
    }

    /** RF-SIM-02: o orçamento da categoria de cada compra e o Geral, no mês da compra (só os que a pessoa tem). */
    private fun budgets(l: Ledger, hypo: Ledger, active: List<SimPurchase>): List<SimBudget> {
        val out = ArrayList<SimBudget>()
        val months = active.map { dateOf(l.today, it.month).ym() }.distinct().sorted()
        for (m in months) {
            val cats = active.filter { dateOf(l.today, it.month).ym() == m }.mapNotNull { it.categoryId }.distinct()
            for (cat in cats) {
                if (cat == GeneralBudget.ID || l.budgetOf(cat) == null || l.category[cat] == null) continue
                out += SimBudget(cat, m, l.monthLimit(cat, m), l.categorySpent(m, cat), hypo.categorySpent(m, cat))
            }
            if (l.budgetOf(GeneralBudget.ID) != null) {
                out += SimBudget(GeneralBudget.ID, m, l.monthLimit(GeneralBudget.ID, m), GeneralBudget.spent(l, m), GeneralBudget.spent(hypo, m))
            }
        }
        return out
    }

    /** RF-SIM-02: as faturas que recebem as compras, com o total sem e com elas, em ordem de mês. */
    private fun invoices(l: Ledger, hypo: Ledger, extra: List<Tx>): List<SimInvoice> =
        extra.filter { it.cardId != null && it.invoiceYm != null }
            .map { it.cardId!! to it.invoiceYm!! }
            .distinct()
            .sortedWith(compareBy({ it.second }, { it.first }))
            .mapNotNull { (cardId, key) ->
                val card = l.card[cardId] ?: return@mapNotNull null
                val ym = ymOf(key)
                SimInvoice(cardId, ym, l.invoice(card, ym).total, hypo.invoice(card, ym).total)
            }
}
