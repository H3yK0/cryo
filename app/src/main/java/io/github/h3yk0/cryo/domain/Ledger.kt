// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.Budget
import io.github.h3yk0.cryo.data.db.BudgetAdjustment
import io.github.h3yk0.cryo.data.db.NoSpendDay
import io.github.h3yk0.cryo.data.db.BillSkip
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtAdjustment
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.Goal
import io.github.h3yk0.cryo.data.db.Investment
import io.github.h3yk0.cryo.data.db.InvestmentYield
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import kotlin.math.max

/** Fotografia completa dos dados num instante. Todas as contas são feitas a partir dela. */
data class Snapshot(
    val accounts: List<Account> = emptyList(),
    val cards: List<CreditCard> = emptyList(),
    val categories: List<Category> = emptyList(),
    val txs: List<Tx> = emptyList(),
    val investments: List<Investment> = emptyList(),
    val yields: List<InvestmentYield> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val bills: List<Bill> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val debts: List<Debt> = emptyList(),
    val debtAdjustments: List<DebtAdjustment> = emptyList(),
    val budgetAdjustments: List<BudgetAdjustment> = emptyList(),
    val noSpendDays: List<NoSpendDay> = emptyList(),
    /** DAD-16 (1.6): os meses pulados das contas fixas. */
    val billSkips: List<BillSkip> = emptyList(),
)

/* ----------------------------- Cartão ----------------------------- */

object CardMath {
    /** Mês de vencimento da fatura em que cai uma compra feita em [date]. Compras no dia do fechamento ou depois vão para a próxima. */
    fun invoiceFor(card: CreditCard, date: LocalDate): YearMonth {
        val closingThisMonth = date.ym().dayClamped(card.closingDay)
        val closingMonth = if (date.isBefore(closingThisMonth)) date.ym() else date.ym().plusMonths(1)
        return if (card.dueDay > card.closingDay) closingMonth else closingMonth.plusMonths(1)
    }

    fun closingDate(card: CreditCard, dueYm: YearMonth): LocalDate {
        val closingMonth = if (card.dueDay > card.closingDay) dueYm else dueYm.minusMonths(1)
        return closingMonth.dayClamped(card.closingDay)
    }

    fun dueDate(card: CreditCard, dueYm: YearMonth): LocalDate = dueYm.dayClamped(card.dueDay)

    /** Divide um total em [n] parcelas; os centavos que sobram vão na primeira. */
    fun split(total: Long, n: Int): List<Long> {
        if (n <= 1) return listOf(total) // nunca divide por zero, venha o número de onde vier
        val base = total / n
        val rest = total - base * n
        return List(n) { i -> if (i == 0) base + rest else base }
    }
}

enum class InvoiceStatus { OPEN, CLOSED, PAID, OVERDUE, EMPTY }

data class Invoice(
    val card: CreditCard,
    val ym: YearMonth,
    val closing: LocalDate,
    val due: LocalDate,
    val items: List<Tx>,
    val total: Long,
    val paid: Long,
) {
    val remaining: Long get() = max(0, total - paid)

    fun status(today: LocalDate): InvoiceStatus = when {
        today.isBefore(closing) -> InvoiceStatus.OPEN
        total <= 0 -> InvoiceStatus.EMPTY
        remaining == 0L -> InvoiceStatus.PAID
        today.isAfter(due) -> InvoiceStatus.OVERDUE
        else -> InvoiceStatus.CLOSED
    }
}

/* -------------------------- Contas fixas -------------------------- */

enum class BillState { PAID, OVERDUE, DUE_SOON, UPCOMING }

/**
 * RF-CFX-09..11: o ritmo de uma conta fixa. Mensal é o caso de todo dia ([Bill.every] = 1); anual é `every = 12`, e um
 * IPVA em 3 vezes é `every = 12, installments = 3` (três cobranças seguidas e depois nove meses sem nada).
 */
object BillCycle {
    private fun monthsOf(ymKey: Int) = (ymKey / 100) * 12 + (ymKey % 100) - 1

    /** Quantas parcelas tem cada ciclo (nunca mais do que o próprio ciclo). */
    fun parts(b: Bill): Int = b.installments.coerceIn(1, b.every.coerceAtLeast(1))

    /** Qual parcela do ciclo vence em [ym] (1, 2, 3...), ou null quando a conta não vence nesse mês. */
    fun partOf(b: Bill, ym: YearMonth): Int? {
        val k = monthsOf(ym.key()) - monthsOf(b.startYm)
        if (k < 0) return null
        if (b.endYm != 0 && ym.key() > b.endYm) return null
        val pos = k % b.every.coerceAtLeast(1)
        return if (pos < parts(b)) pos + 1 else null
    }

    /** Quanto custa um ciclo inteiro: todas as parcelas somadas. */
    fun cycleTotal(b: Bill): Long = b.amount * parts(b)

    /** Os juros embutidos no parcelamento (0 quando não há preço à vista informado ou quando não sai mais caro). */
    fun interest(b: Bill): Long = if (b.cashAmount > 0) (cycleTotal(b) - b.cashAmount).coerceAtLeast(0) else 0
}

data class BillStatus(
    val bill: Bill,
    val ym: YearMonth,
    val due: LocalDate,
    val payment: Tx?,
    val state: BillState,
    val daysUntil: Long,
    /** RF-CFX-07: o pagamento foi reconhecido pelo Cryo (mesmo nome e valor) e a pessoa ainda não confirmou a ligação. */
    val inferred: Boolean = false,
    /** RF-CFX-10: qual parcela do ciclo é esta, de quantas (1 de 1 na conta mensal comum). */
    val part: Int = 1,
    val parts: Int = 1,
)

data class BudgetUsage(val category: Category, val limit: Long, val spent: Long) {
    val ratio: Float get() = if (limit > 0) spent.toFloat() / limit else 0f
    val remaining: Long get() = limit - spent
}

data class CategoryTotal(val category: Category?, val total: Long)

data class MonthSummary(
    val income: Long,
    val expense: Long,
    val invested: Long,
    val saved: Long,
    /** Dinheiro emprestado que entrou (não é receita). */
    val borrowed: Long = 0,
    /** RF-DIV-13 (2.0): o que a pessoa emprestou a alguém no mês ("Emprestei"; não é gasto). */
    val lent: Long = 0,
    /** RF-DIV-13 (2.0): o que voltou de quem devia a ela ("Recebi de volta"; não é renda). */
    val returned: Long = 0,
) {
    val result: Long get() = income - expense
}

/**
 * Livro-caixa: recebe a fotografia dos dados e calcula saldos, faturas, totais do mês,
 * orçamentos e contas fixas. É puro Kotlin (sem Android), por isso é testável.
 */
class Ledger(val s: Snapshot, val today: LocalDate) {
    val account = s.accounts.associateBy { it.id }
    val card = s.cards.associateBy { it.id }
    val category = s.categories.associateBy { it.id }
    val investment = s.investments.associateBy { it.id }
    val goal = s.goals.associateBy { it.id }
    val bill = s.bills.associateBy { it.id }
    val debt = s.debts.associateBy { it.id }

    val activeAccounts get() = s.accounts.filter { !it.archived }

    /**
     * ERR-111 (RF-CON-06): a conta [id] só serve para pagar ou receber se existe e está à vista (não arquivada); senão,
     * null. Toda conta que o Cryo escolhe sozinho (a do cartão, a da conta fixa, a da dívida, a principal) passa por aqui:
     * a conta arquivada some das escolhas, então, vinda escolhida, a pessoa não a veria e o dinheiro sairia dela.
     */
    fun activeAccount(id: Long?): Long? = id?.takeIf { account[it]?.archived == false }

    /**
     * ERR-111 (RF-CON-04): a conta que paga quando ninguém escolheu na hora (o "Já paguei" sem folha): a [preferred] (a
     * da conta fixa) se está à vista, senão a principal ([main]), senão a primeira corrente, senão a primeira à vista.
     * A mesma regra da frase (`PhraseParser.defaultAccount`) e do aviso.
     */
    fun payingAccount(preferred: Long?, main: Long?): Long? =
        activeAccount(preferred) ?: activeAccount(main)
            ?: activeAccounts.firstOrNull { it.type == AccountType.CHECKING }?.id ?: activeAccounts.firstOrNull()?.id

    val activeCards get() = s.cards.filter { !it.archived }
    val activeInvestments get() = s.investments.filter { !it.archived }
    val activeGoals get() = s.goals.filter { !it.archived }
    /** As dívidas da pessoa ("Eu devo"). O que os outros devem a ela fica em [activeReceivables] (DAD-18). */
    val activeDebts get() = s.debts.filter { !it.archived && it.side == DebtSide.I_OWE }

    /** RF-DIV-10 (2.0): "Me devem", o que outras pessoas devem à pessoa (não arquivado). */
    val activeReceivables get() = s.debts.filter { !it.archived && it.side == DebtSide.OWED_TO_ME }
    fun categories(kind: CategoryKind) = s.categories.filter { it.kind == kind && !it.archived }

    /* ------------------------------ contas ------------------------------ */

    val balances: Map<Long, Long> by lazy {
        val m = HashMap<Long, Long>()
        s.accounts.forEach { m[it.id] = it.initialBalance }
        fun add(id: Long?, v: Long) { if (id != null) m[id] = (m[id] ?: 0L) + v }
        for (t in s.txs) {
            if (t.date.isAfter(today)) continue
            when (t.type) {
                TxType.EXPENSE -> add(t.accountId, -t.amount)
                TxType.INCOME -> add(t.accountId, t.amount)
                TxType.TRANSFER -> { add(t.accountId, -t.amount); add(t.toAccountId, t.amount) }
                // RF-DIV-13: emprestar tira da conta e receber de volta põe (não são gasto nem renda, mas o dinheiro se mexe).
                TxType.CARD_PAYMENT, TxType.INVEST_IN, TxType.GOAL_IN, TxType.LEND_OUT -> add(t.accountId, -t.amount)
                TxType.INVEST_OUT, TxType.GOAL_OUT, TxType.DEBT_IN, TxType.LEND_IN -> add(t.accountId, t.amount)
            }
        }
        // RF-CON-10 (LA14 da 1.9, ERR-081): a carteira de dinheiro, na ordem do tempo, nunca fica abaixo de zero. Só ela
        // precisa da ordem; as contas de banco seguem a soma de sempre (podem ficar negativas).
        for (a in s.accounts) if (a.type == AccountType.CASH) m[a.id] = CashWallet.balance(a.initialBalance, s.txs, a.id, today)
        m
    }

    fun balance(accountId: Long): Long = balances[accountId] ?: 0L

    val totalBalance: Long by lazy {
        s.accounts.filter { it.includeInTotal && !it.archived }.sumOf { balance(it.id) }
    }

    /* ------------------------------ cartões ----------------------------- */

    private val cardTxs: Map<Long, List<Tx>> by lazy { s.txs.filter { it.cardId != null }.groupBy { it.cardId!! } }

    /** Quanto se deve no cartão (inclui parcelas futuras). Negativo = crédito a favor. */
    fun cardOutstanding(cardId: Long): Long = cardTxs[cardId].orEmpty().sumOf {
        when (it.type) {
            TxType.EXPENSE -> it.amount
            TxType.INCOME, TxType.CARD_PAYMENT -> -it.amount
            else -> 0L
        }
    }

    fun availableLimit(c: CreditCard): Long = c.limitAmount - max(0, cardOutstanding(c.id))

    private val invoiceCache = HashMap<Pair<Long, Int>, Invoice>()

    fun invoice(c: CreditCard, ym: YearMonth): Invoice = invoiceCache.getOrPut(c.id to ym.key()) {
        val key = ym.key()
        val all = cardTxs[c.id].orEmpty()
        val items = all.filter { it.invoiceYm == key && (it.type == TxType.EXPENSE || it.type == TxType.INCOME) }
        val total = items.sumOf { if (it.type == TxType.EXPENSE) it.amount else -it.amount }
        val paid = all.filter { it.type == TxType.CARD_PAYMENT && it.invoiceYm == key }.sumOf { it.amount }
        Invoice(c, ym, CardMath.closingDate(c, ym), CardMath.dueDate(c, ym), items, total, paid)
    }

    fun openInvoiceYm(c: CreditCard): YearMonth = CardMath.invoiceFor(c, today)

    fun invoiceMonths(c: CreditCard): List<YearMonth> =
        (cardTxs[c.id].orEmpty().mapNotNull { it.invoiceYm }.map(::ymOf) + openInvoiceYm(c)).distinct().sorted()

    /** A fatura que pede atenção: a mais antiga já fechada e não paga; se não houver, a aberta. */
    fun focusInvoice(c: CreditCard): Invoice {
        val open = openInvoiceYm(c)
        return invoiceMonths(c).filter { it < open }.map { invoice(c, it) }.firstOrNull { it.remaining > 0 }
            ?: invoice(c, open)
    }

    val totalCardDebt: Long by lazy { s.cards.sumOf { max(0, cardOutstanding(it.id)) } }

    /* --------------------------- investimentos -------------------------- */

    private val invTxs by lazy { s.txs.filter { it.investmentId != null }.groupBy { it.investmentId!! } }
    private val invYields by lazy { s.yields.groupBy { it.investmentId } }

    fun invested(id: Long): Long = invTxs[id].orEmpty().sumOf {
        when (it.type) {
            TxType.INVEST_IN -> it.amount
            TxType.INVEST_OUT -> -it.amount
            else -> 0L
        }
    }

    fun yieldOf(id: Long): Long = invYields[id].orEmpty().sumOf { it.amount }
    fun investmentValue(id: Long): Long = invested(id) + yieldOf(id)
    fun investmentHistory(id: Long): List<Any> =
        (invTxs[id].orEmpty() + invYields[id].orEmpty()).sortedByDescending {
            when (it) { is Tx -> it.date; is InvestmentYield -> it.date; else -> LocalDate.MIN }
        }

    val totalInvestments: Long by lazy { s.investments.sumOf { investmentValue(it.id) } }
    val totalInvestedPrincipal: Long by lazy { s.investments.sumOf { invested(it.id) } }
    val totalYield: Long by lazy { s.investments.sumOf { yieldOf(it.id) } }

    /* ------------------------------- metas ------------------------------ */

    private val goalTxs by lazy { s.txs.filter { it.goalId != null }.groupBy { it.goalId!! } }

    fun goalSaved(id: Long): Long = goalTxs[id].orEmpty().sumOf { goalNet(it) }

    /** O que uma movimentação soma numa meta: o que entra nela, menos o que sai. */
    fun goalNet(t: Tx): Long = when (t.type) {
        TxType.GOAL_IN -> t.amount
        TxType.GOAL_OUT -> -t.amount
        else -> 0L
    }

    fun goalHistory(id: Long): List<Tx> = goalTxs[id].orEmpty()

    /**
     * Os meses que a meta ainda tem até o prazo [deadline], contando este (RF-MET-03): em 20/11 com o prazo em 20/05, 7 (de
     * novembro a maio); com o prazo neste mês ou já passado, 1. É a conta de todo lugar que divide o que falta pelos meses:
     * a folha da meta, o fim do mês (RF-PRV-10), a previsão das metas (RF-MOT-16) e o ritmo dos depósitos (RF-MOT-10). Com
     * duas contas, a mesma meta tinha dois valores por mês na mesma folha: "Guarde R$ 300,00 por mês" e logo embaixo
     * "Faltariam R$ 350,00 por mês" (ERR-121).
     */
    fun goalMonthsLeft(deadline: LocalDate): Int =
        (ChronoUnit.MONTHS.between(today.ym(), deadline.ym()).coerceAtLeast(0) + 1).toInt()

    /**
     * O plano por mês de uma meta com prazo (RF-MET-03): o que faltava no começo deste mês ÷ os meses até o prazo, contando
     * este ([goalMonthsLeft]), arredondado para cima. É o mesmo o mês inteiro: guardar a parte do mês não muda o valor por
     * mês e, com as partes em dia, ele continua igual no dia 1º (antes, depois de guardar os R$ 300,00 do mês a folha
     * passava a dizer R$ 257,15 até o fim do mês, como se faltasse guardar de novo neste mês, e voltava a R$ 300,00 no dia
     * 1º; ERR-121). Null sem prazo ou com a meta já completa no começo do mês. O fim do mês (RF-PRV-10) tira dele o que já foi
     * guardado no mês; os meses que vêm (RF-SIM-02) contam com ele.
     */
    fun goalPlan(g: Goal): Long? {
        val deadline = g.deadline ?: return null
        val start = today.ym().atDay(1)
        val missingAtStart = g.target - goalHistory(g.id).filter { it.date.isBefore(start) }.sumOf { goalNet(it) }
        if (missingAtStart <= 0) return null
        val months = goalMonthsLeft(deadline).toLong()
        return (missingAtStart + months - 1) / months
    }

    /**
     * Quanto guardar por mês para atingir a meta no prazo: o plano do mês ([goalPlan]), o valor da folha da meta, do topo de
     * Metas e da previsão (RF-MOT-16). Null sem prazo ou já atingida. Se ela estava completa no começo do mês e algo saiu
     * dela neste mês, o que falta agora, pelos mesmos meses.
     */
    fun goalMonthlyNeeded(g: Goal): Long? {
        val deadline = g.deadline ?: return null
        val missing = g.target - goalSaved(g.id)
        if (missing <= 0) return null
        goalPlan(g)?.let { return it }
        val months = goalMonthsLeft(deadline).toLong()
        return (missing + months - 1) / months
    }

    val totalGoals: Long by lazy { s.goals.sumOf { goalSaved(it.id) } }

    /* ------------------------------ dívidas ------------------------------ */

    private val debtTxs by lazy { s.txs.filter { it.debtId != null }.groupBy { it.debtId!! } }
    private val debtAdj by lazy { s.debtAdjustments.groupBy { it.debtId } }
    private val debtCache = HashMap<Long, DebtInfo>()

    fun debtInfo(d: Debt): DebtInfo = debtCache.getOrPut(d.id) {
        DebtMath.info(d, debtTxs[d.id].orEmpty(), debtAdj[d.id].orEmpty(), today)
    }

    /** Pagamentos, empréstimos e ajustes de uma dívida, do mais novo para o mais antigo. */
    fun debtHistory(id: Long): List<Any> =
        (debtTxs[id].orEmpty() + debtAdj[id].orEmpty()).sortedByDescending {
            when (it) { is Tx -> it.date; is DebtAdjustment -> it.date; else -> LocalDate.MIN }
        }

    val debtOverview: DebtOverview by lazy { overviewOf(activeDebts) }

    /** RF-DIV-10 (2.0): o resumo de "Me devem" (o total a receber, quem está atrasado, os em aberto na ordem da tela). */
    val receivableOverview: DebtOverview by lazy { overviewOf(activeReceivables) }

    private fun overviewOf(list: List<Debt>): DebtOverview {
        val infos = list.map { debtInfo(it) }
        val open = infos.filter { !it.isPaidOff }
        val ends = open.map { it.payoffYm }
        return DebtOverview(
            total = open.sumOf { it.remaining },
            paidAll = open.sumOf { it.paidAll },
            monthlyInstallments = open.filter { it.hasInstallments }.sumOf { it.debt.installmentAmount },
            pendingThisMonth = open.sumOf { it.pendingThisMonth },
            overdueCount = open.sumOf { it.overdueCount },
            freeOfDebtYm = if (open.isNotEmpty() && ends.all { it != null }) ends.filterNotNull().max() else null,
            open = open.sortedWith(compareBy<DebtInfo>({ it.state.ordinal }, { it.nextDue ?: LocalDate.MAX })),
        )
    }

    val totalDebts: Long get() = debtOverview.total

    /** RF-DIV-10 (2.0): "A receber", o que falta voltar de tudo o que me devem. */
    val totalReceivables: Long get() = receivableOverview.total

    /** Média do que entrou por mês nos últimos 3 meses completos (ou neste mês, se ainda não há histórico). */
    val averageIncome: Long by lazy {
        val months = (1..3).map { monthSummary(today.ym().minusMonths(it.toLong())).income }.filter { it > 0 }
        if (months.isEmpty()) monthSummary(today.ym()).income else months.sum() / months.size
    }

    /**
     * Patrimônio: contas + investimentos + caixinhas + a receber − cartões − dívidas. O que me devem continua sendo meu,
     * só está com outra pessoa (RF-DIV-13).
     */
    val netWorth: Long by lazy {
        totalBalance + totalInvestments + totalGoals + totalReceivables - s.cards.sumOf { cardOutstanding(it.id) } - totalDebts
    }

    /* --------------------------- totais do mês -------------------------- */

    private val monthCache = HashMap<Int, List<Tx>>()

    fun monthTxs(ym: YearMonth): List<Tx> = monthCache.getOrPut(ym.key()) {
        val start = ym.atDay(1)
        val end = ym.atEndOfMonth()
        s.txs.filter { !it.date.isBefore(start) && !it.date.isAfter(end) }
    }

    fun monthSummary(ym: YearMonth, untilDay: Int? = null): MonthSummary {
        var inc = 0L; var exp = 0L; var inv = 0L; var sav = 0L; var bor = 0L; var lent = 0L; var ret = 0L
        for (t in monthTxs(ym)) {
            if (untilDay != null && t.date.dayOfMonth > untilDay) continue
            when (t.type) {
                TxType.INCOME -> inc += t.amount
                TxType.EXPENSE -> exp += t.amount
                TxType.INVEST_IN -> inv += t.amount
                TxType.INVEST_OUT -> inv -= t.amount
                TxType.GOAL_IN -> sav += t.amount
                TxType.GOAL_OUT -> sav -= t.amount
                TxType.DEBT_IN -> bor += t.amount
                TxType.LEND_OUT -> lent += t.amount
                TxType.LEND_IN -> ret += t.amount
                else -> {}
            }
        }
        return MonthSummary(inc, exp, inv, sav, bor, lent, ret)
    }

    fun byCategory(ym: YearMonth, kind: CategoryKind, untilDay: Int? = null): List<CategoryTotal> {
        val type = if (kind == CategoryKind.EXPENSE) TxType.EXPENSE else TxType.INCOME
        return monthTxs(ym)
            .filter { it.type == type && (untilDay == null || it.date.dayOfMonth <= untilDay) }
            .groupBy { it.categoryId }
            .map { (id, list) -> CategoryTotal(id?.let { category[it] }, list.sumOf { it.amount }) }
            .sortedByDescending { it.total }
    }

    fun categorySpent(ym: YearMonth, categoryId: Long): Long =
        monthTxs(ym).filter { it.type == TxType.EXPENSE && it.categoryId == categoryId }.sumOf { it.amount }

    fun dailyExpenses(ym: YearMonth): LongArray {
        val arr = LongArray(ym.lengthOfMonth() + 1)
        monthTxs(ym).filter { it.type == TxType.EXPENSE }.forEach { arr[it.date.dayOfMonth] += it.amount }
        return arr
    }

    /* ----------------------------- orçamentos ---------------------------- */

    /** DAD-12: os ajustes do orçamento num mês (remanejamentos e limites só daquele mês). */
    fun budgetAdjustments(ym: YearMonth): List<BudgetAdjustment> = s.budgetAdjustments.filter { it.ym == ym.key() }

    /** DAD-12: o limite da categoria naquele mês, já com os ajustes (nunca menos que zero). */
    fun monthLimit(categoryId: Long, ym: YearMonth): Long {
        val base = budgetOf(categoryId)?.limitAmount ?: 0L
        val key = ym.key()
        return (base + s.budgetAdjustments.filter { it.ym == key && it.categoryId == categoryId }.sumOf { it.amount }).coerceAtLeast(0L)
    }

    fun budgetUsages(ym: YearMonth): List<BudgetUsage> = s.budgets.mapNotNull { b ->
        category[b.categoryId]?.let { BudgetUsage(it, monthLimit(b.categoryId, ym), categorySpent(ym, it.id)) }
    }.sortedByDescending { it.ratio }

    fun budgetOf(categoryId: Long): Budget? = s.budgets.firstOrNull { it.categoryId == categoryId }

    /* ---------------------------- contas fixas --------------------------- */

    private val billPayments: Map<Pair<Long, Int>, Tx> by lazy {
        s.txs.filter { it.billId != null && it.billYm != null }.associateBy { it.billId!! to it.billYm!! }
    }

    /**
     * RF-CFX-07: pagamentos que estão no app sem a ligação com a conta fixa (vieram do extrato ou foram digitados) e que o
     * casador reconhece com certeza. Contam como pagos em tudo o que lê [billStatuses] (previsão, avisos, telas), para nada
     * ser contado em dobro enquanto a pessoa não confirma.
     */
    val inferredBillPayments: Map<Pair<Long, Int>, Tx> by lazy { BillMatcher.certain(s.bills, s.txs, billPayments.keys) }

    /** RF-FIX-12 (1.6): (conta fixa, mês AAAAMM) pulados. */
    val billSkipKeys: Set<Pair<Long, Int>> by lazy { s.billSkips.mapTo(HashSet()) { it.billId to it.ym } }

    fun isSkipped(billId: Long, ym: YearMonth): Boolean = (billId to ym.key()) in billSkipKeys

    /** RF-FIX-12: as contas fixas que venceriam em [ym] e foram puladas ("Puladas neste mês"). */
    fun skippedBills(ym: YearMonth): List<Bill> = s.bills
        .filter { it.active && BillCycle.partOf(it, ym) != null && isSkipped(it.id, ym) }
        .sortedBy { it.dueDay }

    fun billStatuses(ym: YearMonth): List<BillStatus> = s.bills
        .filter { it.active }
        // RF-CFX-09: só as que vencem neste mês (a anual aparece no mês dela; a parcelada, em cada parcela).
        .mapNotNull { b ->
            val part = BillCycle.partOf(b, ym) ?: return@mapNotNull null
            // RF-FIX-12: o mês pulado sai de tudo o que lê os vencimentos (lista, avisos, previsão, projeção, saúde).
            if (isSkipped(b.id, ym)) return@mapNotNull null
            val due = ym.dayClamped(b.dueDay)
            val linked = billPayments[b.id to ym.key()]
            val pay = linked ?: inferredBillPayments[b.id to ym.key()]
            val days = ChronoUnit.DAYS.between(today, due)
            val state = when {
                pay != null -> BillState.PAID
                days < 0 -> BillState.OVERDUE
                days <= 3 -> BillState.DUE_SOON
                else -> BillState.UPCOMING
            }
            BillStatus(b, ym, due, pay, state, days, inferred = linked == null && pay != null, part = part, parts = BillCycle.parts(b))
        }
        .sortedBy { it.due }

    /* ------------------------------ histórico ---------------------------- */

    /** Palavra da descrição -> categoria usada por último. Faz o registro por frase "aprender" com você. */
    val learnedCategories: Map<String, Long> by lazy {
        val m = HashMap<String, Long>()
        val stop = PhraseParser.STOP_WORDS
        val bank = BANK_WORDS + PhraseParser.BANK_WORDS
        for (t in s.txs) {
            if ((t.type != TxType.EXPENSE && t.type != TxType.INCOME) || t.categoryId == null) continue
            // Descrições criadas pelo próprio app ("Parcela · Financiamento") não ensinam nada.
            if (t.debtId != null || t.description.contains(" · ")) continue
            val norm = t.description.normalized().trim()
            if (norm.isEmpty()) continue
            m.putIfAbsent(norm, t.categoryId)
            PhraseParser.wordsOf(norm).firstOrNull { it.length >= PhraseParser.minLearned(it) && it !in stop && it !in bank }
                ?.let { m.putIfAbsent(it, t.categoryId) }
        }
        m
    }

    /** RF-MOT-12: a categoria aprendida com as movimentações da pessoa (só na memória, feita quando alguém pede). */
    val categoryModel: io.github.h3yk0.cryo.domain.engine.CategoryModel by lazy {
        io.github.h3yk0.cryo.domain.engine.CategoryModel.train(s.txs, today)
    }

    /** Descrições recentes (para sugestões ao digitar). */
    fun recentDescriptions(type: TxType, limit: Int = 30): List<Tx> =
        s.txs.asSequence().filter { it.type == type && it.description.isNotBlank() && it.debtId == null && !it.description.contains(" · ") }
            .distinctBy { it.description.normalized() }.take(limit).toList()

    private companion object {
        /**
         * Palavras que os bancos põem no começo de quase tudo ("PIX ENVIADO MARIA", "COMPRA DEBITO PADARIA"): não
         * dizem nada da categoria, então o Cryo aprende pela próxima palavra. Estas são as dos extratos brasileiros
         * (valem em qualquer língua do app, para quem importou extratos daqui); as de cada língua vêm de [PhraseLang].
         */
        val BANK_WORDS = setOf(
            "pix", "ted", "doc", "tef", "enviado", "enviada", "recebida", "debito", "credito", "boleto", "tarifa", "saque",
            "deposito", "pagto", "pgto", "transf", "compras", "estorno", "parcela", "automatico", "cartao", "elo", "visa",
            "master", "mastercard",
        )
    }

    fun accountName(id: Long?): String = id?.let { account[it]?.name } ?: "—"
    fun cardName(id: Long?): String = id?.let { card[it]?.name } ?: "—"
}
