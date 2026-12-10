// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Budget
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.engine.Pacing
import java.time.LocalDate

/**
 * RF-GUI-10: os dados de uma demonstração do "Aprender o Cryo". São os da pessoa (as contas, os cartões, as categorias e
 * os lançamentos dela), completados com os de exemplo **só quando falta o que a lição precisa**: sem conta ativa, a conta
 * principal dos exemplos; sem cartão ativo, o cartão dos exemplos (para simular uma compra parcelada); sem nenhuma categoria
 * de gasto à vista, a primeira das categorias de sempre (para mostrar como mudar uma); na lição dos orçamentos, sem uma
 * categoria de gasto à vista sem orçamento, uma das de sempre que a pessoa não tem (para dar um limite a ela), e, sem
 * nenhum gasto no mês nas categorias de gasto sem orçamento, quatro gastos de exemplo numa delas (para a barra do bloco
 * novo ter o que encher); na lição do painel do mês, sem dois orçamentos por categoria, os de exemplo, e, sem nenhum que
 * passou do limite, um gasto de exemplo que faz o que mais apertou passar, com outro orçamento com folga para cobrir (o
 * "Remanejar" só aparece com dois e só tem o que passar com um que passou); e, na lição do cartão, sem uma
 * fatura para pagar com uma compra parcelada que siga para a fatura seguinte, a compra parcelada dos exemplos. Os de
 * exemplo seguem a moeda e a escala da pessoa (`SampleScale`) e têm ids negativos, que nunca colidem com os do banco (o
 * Room começa em 1). Regra pura: nada daqui vai para o banco; a demonstração só mostra.
 */
object LessonDemoData {
    /** Os ids dos dados de exemplo (negativos: o banco nunca os usa). */
    const val SAMPLE_ACCOUNT = -1L
    const val SAMPLE_CARD = -2L
    const val SAMPLE_CATEGORY = -3L

    /** O id da primeira parcela da compra parcelada dos exemplos (as outras descem dele: -101, -102...). */
    const val SAMPLE_PARCEL = -100L

    /** O id do primeiro gasto dos exemplos na lição dos orçamentos (os outros descem dele: -201, -202 e -203). */
    const val SAMPLE_SPENDING = -200L

    /** O id do gasto dos exemplos na lição do painel do mês (o que faz um orçamento passar do limite). */
    const val SAMPLE_OVER = -300L

    /** Os gastos dos exemplos na lição dos orçamentos, em centavos de real (a escala da moeda vem do `SampleScale`). */
    private val SAMPLE_SPENDS = longArrayOf(32_50, 18_90, 45_00, 27_40)

    /** O grupo das parcelas da compra dos exemplos (o banco usa um UUID: este nunca se repete lá). */
    const val SAMPLE_GROUP = "demo:parcelas"

    /** Em quantas vezes a compra dos exemplos foi parcelada (o celular novo dos dados de exemplo, em 10 vezes). */
    const val SAMPLE_PARCELS = 10

    /** O que uma lição precisa nos dados para a demonstração fazer sentido. */
    enum class Need { ACCOUNT, CARD, CATEGORY, INSTALLMENT, FREE_CATEGORY, SPENDING, BUDGETS, OVER }

    fun needs(l: Lesson): Set<Need> = when (l) {
        Lesson.SIMULATE -> setOf(Need.ACCOUNT, Need.CARD)
        // A lição do cartão mostra a fatura para pagar e uma parcela que segue para a fatura seguinte.
        Lesson.CARD -> setOf(Need.ACCOUNT, Need.CARD, Need.INSTALLMENT)
        Lesson.CATEGORIES -> setOf(Need.ACCOUNT, Need.CATEGORY)
        // A lição dos orçamentos dá um limite a uma categoria de gasto que ainda não tem, e a barra dela enche com os gastos
        // do mês.
        Lesson.BUDGETS -> setOf(Need.ACCOUNT, Need.FREE_CATEGORY, Need.SPENDING)
        // A lição do painel do mês mostra as categorias com orçamento e passa limite de uma com folga para uma que passou.
        Lesson.MONTH -> setOf(Need.ACCOUNT, Need.BUDGETS, Need.OVER)
        else -> setOf(Need.ACCOUNT)
    }

    /**
     * Os dados da demonstração de [l]: [s] com o que falta. [account] é a conta em que a demonstração lança (a principal
     * da pessoa, se ainda está ativa; senão a primeira ativa; senão a dos exemplos) e [card], o cartão (o primeiro ativo;
     * sem nenhum, o dos exemplos; null quando a lição não precisa de cartão e a pessoa não tem; na lição do cartão, o
     * que a demonstração abre, [cardFor]).
     */
    data class Data(val s: Snapshot, val account: Long, val card: Long?, val samples: Set<Need>)

    fun of(l: Lesson, s: Snapshot, defaultAccountId: Long?, today: LocalDate): Data {
        val needs = needs(l)
        val samples = HashSet<Need>()
        var accounts = s.accounts
        val active = accounts.filter { !it.archived }
        val account = when {
            defaultAccountId != null && active.any { it.id == defaultAccountId } -> defaultAccountId
            active.isNotEmpty() -> active.minWith(compareBy<Account>({ it.sortOrder }, { it.id })).id
            else -> {
                samples += Need.ACCOUNT
                accounts = accounts + Account(
                    id = SAMPLE_ACCOUNT, name = Res.s(R.string.wallet_conta_principal), type = AccountType.CHECKING,
                    initialBalance = SampleScale.m(150_000), color = Palette.pick(3),
                )
                SAMPLE_ACCOUNT
            }
        }
        var cards = s.cards
        var txs = s.txs
        val sampleCard = {
            samples += Need.CARD
            CreditCard(
                id = SAMPLE_CARD, name = Res.s(R.string.sample_roxo), limitAmount = SampleScale.m(350_000),
                closingDay = 3, dueDay = 10, color = Palette.pick(2), payAccountId = account,
            ).also { cards = cards + it }
        }
        val card = when {
            Need.INSTALLMENT in needs -> {
                val ledger = Ledger(s.copy(accounts = accounts), today)
                val shopping = s.categories.firstOrNull { it.kind == CategoryKind.EXPENSE && !it.archived && it.icon == "shopping" }?.id
                val firstParcel = CardMath.split(SampleScale.m(180_000), SAMPLE_PARCELS).first()
                val ready = ledger.activeCards.firstOrNull { c -> payable(ledger.focusInvoice(c)) && parcelsOf(ledger, c) != null }
                if (ready != null) ready.id else {
                    // Sem uma compra parcelada que siga para a fatura seguinte, a dos exemplos, a partir da fatura que a
                    // tela do cartão abre; ela só vai para o cartão da pessoa se deixar uma fatura para pagar.
                    val mine = ledger.activeCards.firstOrNull { c -> ledger.focusInvoice(c).let { it.total + firstParcel > it.paid } }
                    val target = mine ?: sampleCard()
                    val focus = if (mine != null) ledger.focusInvoice(mine) else Ledger(Snapshot(cards = listOf(target)), today).focusInvoice(target)
                    samples += Need.INSTALLMENT
                    txs = sampleParcels(target, focus, today, shopping).fold(txs) { acc, t -> acc.withNewest(t) }
                    target.id
                }
            }
            else -> cards.firstOrNull { !it.archived }?.id ?: if (Need.CARD in needs) sampleCard().id else null
        }
        // Sem nenhuma categoria de gasto à vista (todas arquivadas ou apagadas), a primeira das de sempre, na língua do app.
        var categories = s.categories
        if (Need.CATEGORY in needs && categories.none { it.kind == CategoryKind.EXPENSE && !it.archived }) {
            samples += Need.CATEGORY
            categories = categories + DefaultData.categories().first { it.kind == CategoryKind.EXPENSE }.copy(id = SAMPLE_CATEGORY)
        }
        // Sem uma categoria de gasto à vista sem orçamento (todas já têm o seu), uma das de sempre que a pessoa não tem (pelo
        // nome, sem acento nem maiúsculas), na língua do app; sem nenhuma assim, a primeira das de sempre.
        if (Need.FREE_CATEGORY in needs) {
            val budgeted = s.budgets.mapTo(HashSet()) { it.categoryId }
            if (categories.none { it.kind == CategoryKind.EXPENSE && !it.archived && it.id !in budgeted }) {
                samples += Need.FREE_CATEGORY
                val names = categories.mapTo(HashSet()) { it.name.normalized().trim() }
                val defaults = DefaultData.categories().filter { it.kind == CategoryKind.EXPENSE }
                val pick = defaults.firstOrNull { it.name.normalized().trim() !in names } ?: defaults.first()
                categories = categories + pick.copy(id = SAMPLE_CATEGORY)
            }
        }
        // Sem nenhum gasto no mês nas categorias de gasto sem orçamento (quem acabou de instalar, o primeiro dia do mês), a
        // barra do bloco novo não teria o que encher: quatro gastos de exemplo, na primeira delas (na ordem da grade da
        // folha) que é do dia a dia (sem ela, na primeira), na conta da demonstração.
        if (Need.SPENDING in needs) {
            val budgeted = s.budgets.mapTo(HashSet()) { it.categoryId }
            val free = categories.filter { it.kind == CategoryKind.EXPENSE && !it.archived && it.id !in budgeted }
            val ym = today.ym()
            val spent = txs.filter { it.type == TxType.EXPENSE && it.date.ym() == ym }.mapNotNullTo(HashSet()) { it.categoryId }
            if (free.none { it.id in spent }) {
                val bills = billCategories(s)
                val target = free.firstOrNull { !fixed(it, bills) } ?: free.firstOrNull()
                if (target != null) {
                    samples += Need.SPENDING
                    txs = sampleSpending(target.id, account, today).fold(txs) { acc, t -> acc.withNewest(t) }
                }
            }
        }
        // A lição do painel do mês: pelo menos dois orçamentos por categoria (o "Remanejar" só aparece com dois), um que
        // passou do limite e outro com folga para cobrir o que passou. Os orçamentos e os gastos da pessoa ficam como
        // estão; só o que falta entra, de exemplo.
        var budgets = s.budgets
        if (Need.BUDGETS in needs || Need.OVER in needs) {
            val ym = today.ym()
            val bills = billCategories(s)
            fun ledger() = Ledger(s.copy(accounts = accounts, cards = cards, categories = categories, txs = txs, budgets = budgets), today)
            // Um orçamento de exemplo, com folga: numa categoria de gasto à vista sem orçamento (as do dia a dia primeiro,
            // as de mais gasto no mês primeiro; a ordem da lista desempata) ou, sem nenhuma, numa das de sempre que a
            // pessoa não tem. O limite é o que já saiu mais 60% (no mínimo 300 na escala da moeda) e deixa livre pelo
            // menos o dobro de [need].
            fun addBudget(need: Long) {
                val l = ledger()
                val has = budgets.mapTo(HashSet()) { it.categoryId }
                val cat = categories.filter { it.kind == CategoryKind.EXPENSE && !it.archived && it.id !in has }
                    .sortedWith(compareBy({ fixed(it, bills) }, { -l.categorySpent(ym, it.id) }))
                    .firstOrNull() ?: run {
                    val names = categories.mapTo(HashSet()) { it.name.normalized().trim() }
                    val defaults = DefaultData.categories().filter { it.kind == CategoryKind.EXPENSE }
                    val pick = defaults.firstOrNull { it.name.normalized().trim() !in names } ?: defaults.first()
                    pick.copy(id = minOf(SAMPLE_CATEGORY, (categories.minOfOrNull { it.id } ?: 0L) - 1)).also { categories = categories + it }
                }
                val spent = l.categorySpent(ym, cat.id).toDouble()
                val limit = Pacing.niceCeil(maxOf(spent * 1.6, spent + need * 2.0, SampleScale.m(300_00).toDouble()))
                budgets = (budgets + Budget(cat.id, limit)).sortedBy { it.categoryId }
                samples += Need.BUDGETS
            }
            if (Need.BUDGETS in needs) while (ledger().budgetUsages(ym).size < 2) addBudget(0)
            if (Need.OVER in needs) {
                val usages = ledger().budgetUsages(ym)
                if (usages.isNotEmpty() && usages.none { it.remaining < 0 }) {
                    // Nenhum passou do limite: um gasto de exemplo, hoje, no que mais apertou (a maior fração do limite já
                    // gasta; os de categoria à vista e os do dia a dia primeiro), que o faz passar uns 10% do limite.
                    val tight = usages.sortedWith(compareBy({ it.category.archived }, { fixed(it.category, bills) })).first()
                    val over = overBy(Pacing.niceCeil(tight.limit * .1))
                    txs = txs.withNewest(
                        Tx(
                            id = SAMPLE_OVER, type = TxType.EXPENSE, amount = tight.remaining + over, date = today,
                            categoryId = tight.category.id, accountId = account, billYm = BillMatcher.NOT_A_BILL, createdAt = 0,
                        ),
                    )
                    samples += Need.OVER
                }
                // Sem outro orçamento com folga para cobrir o que passou (o que a folha "Remanejar" escolheria), um de
                // exemplo, com folga.
                val after = ledger().budgetUsages(ym)
                val to = BudgetMove.to(after)
                val need = BudgetMove.need(after, to)
                val free = after.firstOrNull { it.category.id == BudgetMove.from(after, to) }?.remaining ?: 0L
                if (to != null && free < need) addBudget(need)
            }
        }
        val out = if (samples.isEmpty()) s else s.copy(accounts = accounts, cards = cards, categories = categories, txs = txs, budgets = budgets)
        return Data(out, account, card, samples)
    }

    /**
     * Quanto o gasto de exemplo da lição do painel do mês passa do limite: um pouco menos que [round] (o redondo de 10% do
     * limite), num valor quebrado, como um gasto de verdade (R$ 80 vira R$ 74,90; ¥4.000 vira ¥3.745). O "Remanejar"
     * sugere o valor arredondado para cima ([BudgetMove.amount]), então a categoria fecha o mês dentro do limite, sem a
     * barra vermelha; num valor redondo, ela pararia em 100%, ainda vermelha. Nunca um múltiplo de 10 unidades da moeda
     * (o passo do arredondamento): onde a escala dos exemplos dá um (o peso chileno e o colombiano, o won), sobe meio
     * passo, sem centavos (COP 24.905, e não COP 24.899,99). Sempre menos que [round] e nunca menos que a metade dele.
     */
    internal fun overBy(round: Long): Long {
        val unit = if (AppLocale.fractionDigits == 0) 100L else 1L
        val v = maxOf(round - SampleScale.m(5_10), round / 2 / unit * unit, unit)
        return if (v % 1_000 == 0L) v + 500 else v
    }

    /**
     * As categorias das contas fixas de gasto ativas de [s] (RF-GUI-10, a lição dos orçamentos): com a das dívidas e a de
     * "Outros", são as de valor certo ([fixed]).
     */
    fun billCategories(s: Snapshot): Set<Long> =
        s.bills.filter { it.active && it.kind == CategoryKind.EXPENSE }.mapNotNullTo(HashSet()) { it.categoryId }

    /**
     * A categoria [c] é de valor certo: a de uma conta fixa ([bills], de [billCategories]), a das dívidas ou a de "Outros".
     * A lição dos orçamentos a deixa por último: o limite dela não mostra a barra enchendo aos poucos.
     */
    fun fixed(c: Category, bills: Set<Long>): Boolean =
        c.id in bills || c.icon == DefaultData.DEBT_ICON || c.icon == DefaultData.MORE_ICON

    /**
     * Quantos gastos do dia a dia cada categoria tem em [txs]: sem as contas fixas, as parcelas e os pagamentos de dívida,
     * que têm o valor certo.
     */
    fun everyday(txs: List<Tx>): Map<Long?, Int> =
        txs.filter { it.type == TxType.EXPENSE && it.billId == null && it.debtId == null && it.installmentGroup == null }
            .groupingBy { it.categoryId }.eachCount()

    /**
     * Os gastos dos exemplos na lição dos orçamentos: quatro gastos do dia a dia na categoria [categoryId], na conta
     * [account], do dia 1 do mês até [today] (o último é hoje), na escala da moeda. A barra do bloco novo enche em quatro
     * saltos. A marca de "não é conta fixa" (`billYm = 0`) impede o casador de tomar um deles por uma conta fixa.
     */
    fun sampleSpending(categoryId: Long, account: Long, today: LocalDate): List<Tx> {
        val last = SAMPLE_SPENDS.size - 1
        return SAMPLE_SPENDS.mapIndexed { i, v ->
            Tx(
                id = SAMPLE_SPENDING - i, type = TxType.EXPENSE, amount = SampleScale.m(v),
                date = today.withDayOfMonth(1 + (today.dayOfMonth - 1) * i / last), categoryId = categoryId,
                accountId = account, billYm = BillMatcher.NOT_A_BILL, createdAt = 0,
            )
        }
    }

    /** A fatura tem o que pagar: é quando a tela do cartão mostra "Pagar fatura" (aberta ou não, o total passa do pago). */
    fun payable(inv: Invoice): Boolean = inv.total > inv.paid

    /**
     * A compra parcelada que a demonstração do cartão mostra: uma parcela na fatura que a tela do cartão abre
     * ([Ledger.focusInvoice]) e a seguinte na fatura do mês depois. A primeira na ordem da lista da tela (a mais nova
     * primeiro); null sem nenhuma assim.
     */
    fun parcelsOf(l: Ledger, card: CreditCard): Pair<Tx, Tx>? {
        val focus = l.focusInvoice(card)
        val next = focus.ym.plusMonths(1).key()
        val following = l.s.txs.filter { it.cardId == card.id && it.installmentGroup != null && it.invoiceYm == next }
        return focus.items.sortedByDescending { it.date }
            .filter { it.type == TxType.EXPENSE && it.installmentGroup != null }
            .firstNotNullOfOrNull { t ->
                following.firstOrNull { it.installmentGroup == t.installmentGroup && it.installmentNumber == t.installmentNumber + 1 }
                    ?.let { t to it }
            }
    }

    /**
     * Os lançamentos com [tx] no lugar em que o banco o poria (do mais novo para o mais antigo; no mesmo dia, o novo
     * primeiro, como o id mais alto do banco).
     */
    private fun List<Tx>.withNewest(tx: Tx): List<Tx> {
        val i = indexOfFirst { !it.date.isAfter(tx.date) }.let { if (it < 0) size else it }
        return take(i) + tx + drop(i)
    }

    /**
     * As parcelas da compra dos exemplos (o celular novo dos dados de exemplo, em [SAMPLE_PARCELS] vezes) no cartão [card],
     * a primeira na fatura [first], como o Cryo gravaria uma compra parcelada (`saveCardPurchase`): o dia da compra é hoje
     * (ou o último dia da fatura, se ela já fechou) e cada parcela vai para a fatura do mês dela. A marca de "não é conta
     * fixa" (`billYm = 0`) impede o casador de tomar a compra por uma conta fixa.
     */
    fun sampleParcels(card: CreditCard, first: Invoice, today: LocalDate, categoryId: Long?): List<Tx> {
        val day = minOf(today, first.closing.minusDays(1))
        return CardMath.split(SampleScale.m(180_000), SAMPLE_PARCELS).mapIndexed { i, v ->
            Tx(
                id = SAMPLE_PARCEL - i, type = TxType.EXPENSE, amount = v, date = day.plusMonths(i.toLong()),
                description = Res.s(R.string.sample_celular_novo), categoryId = categoryId, cardId = card.id,
                invoiceYm = first.ym.plusMonths(i.toLong()).key(), installmentGroup = SAMPLE_GROUP,
                installmentNumber = i + 1, installmentTotal = SAMPLE_PARCELS, billYm = BillMatcher.NOT_A_BILL, createdAt = 0,
            )
        }
    }
}
