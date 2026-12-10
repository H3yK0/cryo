// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.Budget
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.AppLanguage
import io.github.h3yk0.cryo.domain.AppLocale
import io.github.h3yk0.cryo.domain.BillMatcher
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.domain.BudgetMove
import io.github.h3yk0.cryo.domain.LessonDemoData
import io.github.h3yk0.cryo.domain.LessonDemoData.Need
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Snapshot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

/** RF-GUI-10: os dados da demonstração são os da pessoa, completados com os de exemplo só quando falta (JVM puro). */
class LessonDemoDataTest {
    @Before fun setUp() = JvmStrings.install()
    @After fun tearDown() = AppLocale.reset()

    private fun acc(id: Long, archived: Boolean = false, order: Int = 0) = Account(id = id, name = "C$id", color = 0, archived = archived, sortOrder = order)
    private fun card(id: Long, archived: Boolean = false) = CreditCard(id = id, name = "K$id", limitAmount = 100_000, closingDay = 5, dueDay = 12, color = 0, archived = archived)
    private fun cat(id: Long, kind: CategoryKind = CategoryKind.EXPENSE, archived: Boolean = false, icon: String = "cart") =
        Category(id = id, name = "G$id", kind = kind, icon = icon, color = 0, archived = archived)

    /**
     * O dia dos testes: o cartão (fecha dia 5 e vence dia 12) está com a fatura de dezembro aberta (de 5/11 a 4/12) e a
     * de novembro fechou em 5/11.
     */
    private val today = LocalDate.of(2026, 11, 20)

    /** Uma compra no cartão 7, na fatura [ym] (`AAAAMM`), parcela [n] de [of] do grupo [group] (sem grupo, à vista). */
    private fun buy(id: Long, ym: Int, day: LocalDate, amount: Long = 10_000, group: String? = null, n: Int = 0, of: Int = 0) =
        Tx(id = id, type = TxType.EXPENSE, amount = amount, date = day, description = "Compra $id", cardId = 7, invoiceYm = ym,
            installmentGroup = group, installmentNumber = n, installmentTotal = of)

    /** O pagamento de [amount] da fatura [ym] do cartão 7, saindo da conta 1. */
    private fun pay(id: Long, ym: Int, amount: Long) =
        Tx(id = id, type = TxType.CARD_PAYMENT, amount = amount, date = today, accountId = 1, cardId = 7, invoiceYm = ym)

    /** Um gasto do dia a dia de [amount] na categoria [category], saindo da conta 1, no dia [day] (hoje, se não disser). */
    private fun spend(id: Long, category: Long, day: LocalDate = today, amount: Long = 2_500) =
        Tx(id = id, type = TxType.EXPENSE, amount = amount, date = day, description = "Gasto $id", categoryId = category, accountId = 1)

    /** Os lançamentos na ordem do banco: do mais novo para o mais antigo (no mesmo dia, o id maior primeiro). */
    private fun ordered(vararg t: Tx) = t.sortedWith(compareByDescending<Tx> { it.date }.thenByDescending { it.id })

    /** Uma compra em 2 vezes: a primeira parcela na fatura aberta (dezembro) e a segunda na de janeiro. */
    private val twoParts = ordered(
        buy(11, 202612, LocalDate.of(2026, 11, 15), group = "g", n = 1, of = 2),
        buy(12, 202701, LocalDate.of(2026, 12, 15), group = "g", n = 2, of = 2),
    )

    /**
     * Com tudo o que a lição precisa (nos orçamentos, um gasto no mês numa categoria sem orçamento; no painel do mês, dois
     * orçamentos, um que passou do limite e outro com folga para cobrir), os dados são os da pessoa, sem nada a mais (o
     * mesmo objeto).
     */
    @Test fun comTudoUsaSoOsDadosDaPessoa() {
        val s = Snapshot(
            accounts = listOf(acc(1), acc(2)), cards = listOf(card(7)), categories = listOf(cat(5), cat(6), cat(8)),
            budgets = listOf(Budget(6, 2_000), Budget(8, 50_000)),
            txs = ordered(*twoParts.toTypedArray(), spend(13, 5), spend(14, 6)),
        )
        for (l in Lesson.entries) {
            val d = LessonDemoData.of(l, s, defaultAccountId = 2, today)
            assertSame("$l", s, d.s)
            assertEquals("$l: a conta principal da pessoa", 2L, d.account)
            assertEquals("$l: o cartão da pessoa", 7L, d.card)
            assertTrue("$l", d.samples.isEmpty())
        }
    }

    /** A conta principal arquivada não serve: vale a primeira ativa pela ordem da Carteira. */
    @Test fun aContaPrincipalArquivadaDaLugarAPrimeiraAtiva() {
        val s = Snapshot(accounts = listOf(acc(1, archived = true), acc(2, order = 5), acc(3, order = 1)))
        assertEquals(3L, LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = 1, today).account)
        assertEquals(3L, LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = null, today).account)
        assertEquals(3L, LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = 99, today).account)
    }

    /** Sem conta ativa, a conta principal dos exemplos entra, com id negativo e na escala da moeda. */
    @Test fun semContaEntraADosExemplos() {
        val s = Snapshot(accounts = listOf(acc(1, archived = true)))
        val d = LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = 1, today)
        assertEquals(LessonDemoData.SAMPLE_ACCOUNT, d.account)
        assertEquals(setOf(Need.ACCOUNT), d.samples)
        val sample = d.s.accounts.single { it.id == LessonDemoData.SAMPLE_ACCOUNT }
        assertEquals("Conta principal", sample.name)
        assertEquals(150_000L, sample.initialBalance)
        // As da pessoa continuam lá, como estavam.
        assertEquals(s.accounts, d.s.accounts.filter { it.id > 0 })
        // Sem cartão e numa lição que não precisa dele, nenhum cartão é inventado.
        assertNull(d.card)
        assertTrue(d.s.cards.isEmpty())
    }

    /**
     * Simular e o cartão precisam de um cartão: sem nenhum ativo, entra o dos exemplos, pago pela conta da demonstração
     * (no cartão, com a compra parcelada dos exemplos, que dá a fatura para pagar).
     */
    @Test fun semCartaoEntraODosExemplosSoQuandoALicaoPrecisa() {
        val s = Snapshot(accounts = listOf(acc(4)), cards = listOf(card(9, archived = true)))
        for (l in listOf(Lesson.SIMULATE, Lesson.CARD)) {
            val d = LessonDemoData.of(l, s, defaultAccountId = 4, today)
            assertEquals("$l", LessonDemoData.SAMPLE_CARD, d.card)
            assertEquals("$l", if (l == Lesson.CARD) setOf(Need.CARD, Need.INSTALLMENT) else setOf(Need.CARD), d.samples)
            val sample = d.s.cards.single { it.id == LessonDemoData.SAMPLE_CARD }
            assertEquals(4L, sample.payAccountId)
            assertEquals(350_000L, sample.limitAmount)
        }
        val card = LessonDemoData.of(Lesson.CARD, s, defaultAccountId = 4, today)
        assertTrue(card.s.txs.all { it.cardId == LessonDemoData.SAMPLE_CARD })
        assertTrue(LessonDemoData.payable(Ledger(card.s, today).focusInvoice(card.s.cards.single { it.id == LessonDemoData.SAMPLE_CARD })))
        assertTrue(LessonDemoData.of(Lesson.SIMULATE, s, defaultAccountId = 4, today).s.txs.isEmpty())
        assertNull(LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = 4, today).card)
    }

    /**
     * O cartão da pessoa sem compra parcelada: a dos exemplos (o celular novo em 10 vezes, na categoria de compras da
     * pessoa) entra nele, a primeira parcela hoje, na fatura que a tela do cartão abre, e cada uma na fatura do mês dela,
     * com ids negativos, na ordem do banco. As compras da pessoa continuam como estavam.
     */
    @Test fun cartaoSemParcelasGanhaACompraDosExemplos() {
        val mine = buy(1, 202612, LocalDate.of(2026, 11, 10))
        val s = Snapshot(accounts = listOf(acc(1)), cards = listOf(card(7)), categories = listOf(cat(5), cat(6, icon = "shopping")), txs = listOf(mine))
        val d = LessonDemoData.of(Lesson.CARD, s, defaultAccountId = 1, today)
        assertEquals(7L, d.card)
        assertEquals(setOf(Need.INSTALLMENT), d.samples)
        val parts = d.s.txs.filter { it.id < 0 }.sortedByDescending { it.id }
        assertEquals((0 until 10).map { LessonDemoData.SAMPLE_PARCEL - it }, parts.map { it.id })
        assertEquals((1..10).toList(), parts.map { it.installmentNumber })
        assertTrue(parts.all { it.installmentTotal == 10 && it.cardId == 7L && it.categoryId == 6L && it.description == "Celular novo" })
        assertEquals("o celular de 1.800 em 10 vezes", 180_000L, parts.sumOf { it.amount })
        assertEquals(today, parts[0].date)
        assertEquals(202612, parts[0].invoiceYm)
        assertEquals(LocalDate.of(2026, 12, 20), parts[1].date)
        assertEquals(202701, parts[1].invoiceYm)
        assertEquals(202709, parts[9].invoiceYm)
        assertEquals(listOf(mine), d.s.txs.filter { it.id > 0 })
        assertEquals("na ordem do banco", d.s.txs.sortedByDescending { it.date }, d.s.txs)
        // A demonstração acha a parcela da fatura aberta e a seguinte.
        val l = Ledger(d.s, today)
        val (now, next) = LessonDemoData.parcelsOf(l, l.card[7]!!)!!
        assertEquals(LessonDemoData.SAMPLE_PARCEL, now.id)
        assertEquals(LessonDemoData.SAMPLE_PARCEL - 1, next.id)
        assertTrue(LessonDemoData.payable(l.focusInvoice(l.card[7]!!)))
    }

    /** Com a compra parcelada da pessoa, ela é a que a demonstração mostra (a parcela de agora e a da fatura seguinte). */
    @Test fun aCompraParceladaDaPessoaEAQueAparece() {
        val s = Snapshot(accounts = listOf(acc(1)), cards = listOf(card(7)), txs = twoParts)
        val d = LessonDemoData.of(Lesson.CARD, s, defaultAccountId = 1, today)
        assertSame(s, d.s)
        val l = Ledger(d.s, today)
        val (now, next) = LessonDemoData.parcelsOf(l, l.card[7]!!)!!
        assertEquals(11L, now.id)
        assertEquals(12L, next.id)
    }

    /**
     * A fatura de novembro fechou sem ser paga: é ela que a tela do cartão abre, então a compra dos exemplos começa nela,
     * no último dia dela (4/11), e a segunda parcela cai na de dezembro.
     */
    @Test fun aFaturaFechadaRecebeACompraNoUltimoDiaDela() {
        val s = Snapshot(accounts = listOf(acc(1)), cards = listOf(card(7)), txs = listOf(buy(1, 202611, LocalDate.of(2026, 10, 20))))
        val d = LessonDemoData.of(Lesson.CARD, s, defaultAccountId = 1, today)
        val first = d.s.txs.single { it.id == LessonDemoData.SAMPLE_PARCEL }
        assertEquals(LocalDate.of(2026, 11, 4), first.date)
        assertEquals(202611, first.invoiceYm)
        assertEquals(202612, d.s.txs.single { it.id == LessonDemoData.SAMPLE_PARCEL - 1 }.invoiceYm)
        assertEquals(LessonDemoData.SAMPLE_PARCEL, LessonDemoData.parcelsOf(Ledger(d.s, today), card(7))!!.first.id)
    }

    /**
     * A fatura já paga não tem o que pagar: mesmo com a compra parcelada da pessoa, a dos exemplos entra, e a fatura volta
     * a ter o que pagar. Se nem com ela houver (um pagamento a mais, maior que a parcela), o cartão dos exemplos, e o da
     * pessoa fica como estava.
     */
    @Test fun semFaturaParaPagarACompraOuOCartaoDosExemplos() {
        val paid = Snapshot(accounts = listOf(acc(1)), cards = listOf(card(7)), txs = ordered(pay(20, 202612, 10_000), *twoParts.toTypedArray()))
        val d = LessonDemoData.of(Lesson.CARD, paid, defaultAccountId = 1, today)
        assertEquals(7L, d.card)
        assertEquals(setOf(Need.INSTALLMENT), d.samples)
        assertTrue(LessonDemoData.payable(Ledger(d.s, today).focusInvoice(card(7))))
        val ahead = paid.copy(txs = ordered(pay(20, 202612, 60_000), *twoParts.toTypedArray()))
        val e = LessonDemoData.of(Lesson.CARD, ahead, defaultAccountId = 1, today)
        assertEquals(LessonDemoData.SAMPLE_CARD, e.card)
        assertEquals(setOf(Need.CARD, Need.INSTALLMENT), e.samples)
        assertEquals(ahead.txs, e.s.txs.filter { it.id > 0 })
        assertTrue(e.s.txs.filter { it.id < 0 }.all { it.cardId == LessonDemoData.SAMPLE_CARD })
    }

    /**
     * As categorias precisam de uma categoria de gasto à vista: sem nenhuma (só as de entrada, ou só arquivadas), entra a
     * primeira de gasto de quem instala agora, com id negativo; as da pessoa continuam como estavam.
     */
    @Test fun semCategoriaDeGastoEntraADosExemplosSoNasCategorias() {
        val s = Snapshot(accounts = listOf(acc(1)), categories = listOf(cat(2, CategoryKind.INCOME), cat(3, archived = true)))
        val d = LessonDemoData.of(Lesson.CATEGORIES, s, defaultAccountId = 1, today)
        assertEquals(setOf(Need.CATEGORY), d.samples)
        val sample = d.s.categories.single { it.id == LessonDemoData.SAMPLE_CATEGORY }
        val first = DefaultData.categories().first { it.kind == CategoryKind.EXPENSE }
        assertEquals(first.name, sample.name)
        assertEquals(CategoryKind.EXPENSE, sample.kind)
        assertEquals(false, sample.archived)
        assertEquals(s.categories, d.s.categories.filter { it.id > 0 })
        assertEquals(s.accounts, d.s.accounts)
        // Com uma de gasto à vista, nada entra.
        val one = s.copy(categories = s.categories + cat(4))
        assertSame(one, LessonDemoData.of(Lesson.CATEGORIES, one, defaultAccountId = 1, today).s)
        // As outras lições nunca inventam uma categoria; a dos orçamentos e a do painel do mês, só pela regra delas (a dos
        // orçamentos, a categoria livre, logo abaixo, com os gastos de exemplo, porque ela ainda não teve gasto; a do
        // painel, os dois orçamentos de exemplo, nas de sempre, e o gasto que faz um passar do limite).
        for (l in Lesson.entries - Lesson.CATEGORIES) {
            val other = LessonDemoData.of(l, s, defaultAccountId = 1, today)
            when (l) {
                Lesson.BUDGETS -> assertEquals("$l", setOf(Need.FREE_CATEGORY, Need.SPENDING), other.samples)
                Lesson.MONTH -> assertEquals("$l", setOf(Need.BUDGETS, Need.OVER), other.samples)
                else -> assertTrue("$l", other.s.categories.none { it.id < 0 })
            }
        }
    }

    /**
     * RF-GUI-10: os orçamentos precisam de uma categoria de gasto à vista ainda sem orçamento. Com todas as de gasto já com
     * o seu (as arquivadas não contam), entra uma das de sempre que a pessoa não tem (pelo nome, sem acento nem
     * maiúsculas), com id negativo; com todas as de sempre já na pessoa, a primeira delas. Ela ainda não teve gasto: os
     * gastos de exemplo do mês vão para ela. As categorias e os orçamentos da pessoa continuam como estavam, e só a lição
     * dos orçamentos ganha a categoria (a do painel do mês ganha as dela pela regra própria, em painelDoMes*).
     */
    @Test fun semCategoriaLivreOsOrcamentosGanhamUmaDasDeSempre() {
        val defaults = DefaultData.categories().filter { it.kind == CategoryKind.EXPENSE }
        val first = defaults.first()
        // A primeira das de sempre, escrita de outro jeito e já com orçamento; uma de entrada e uma de gasto arquivada.
        val mine = Category(id = 2, name = first.name.uppercase(), kind = CategoryKind.EXPENSE, icon = first.icon, color = 0)
        val s = Snapshot(
            accounts = listOf(acc(1)), categories = listOf(mine, cat(3, CategoryKind.INCOME), cat(4, archived = true)),
            budgets = listOf(Budget(2, 50_000)),
        )
        val d = LessonDemoData.of(Lesson.BUDGETS, s, defaultAccountId = 1, today)
        assertEquals(setOf(Need.FREE_CATEGORY, Need.SPENDING), d.samples)
        val sample = d.s.categories.single { it.id < 0 }
        assertEquals(LessonDemoData.SAMPLE_CATEGORY, sample.id)
        assertEquals("a primeira das de sempre que a pessoa não tem", defaults[1].name, sample.name)
        assertEquals(CategoryKind.EXPENSE, sample.kind)
        assertEquals(false, sample.archived)
        assertEquals(s.categories, d.s.categories.filter { it.id > 0 })
        assertEquals(s.budgets, d.s.budgets)
        assertEquals(s.accounts, d.s.accounts)
        assertTrue("os gastos de exemplo na categoria dos exemplos", d.s.txs.all { it.categoryId == LessonDemoData.SAMPLE_CATEGORY })
        for (l in Lesson.entries - Lesson.BUDGETS - Lesson.MONTH) {
            assertTrue("$l", LessonDemoData.of(l, s, defaultAccountId = 1, today).s.categories.none { it.id < 0 })
        }
        val month = LessonDemoData.of(Lesson.MONTH, s, defaultAccountId = 1, today)
        assertEquals("o painel do mês não mexe nas categorias da pessoa", s.categories, month.s.categories.filter { it.id > 0 })
        // Com uma de gasto à vista ainda sem orçamento e com gasto no mês, nada entra.
        val free = s.copy(categories = s.categories + cat(5), txs = listOf(spend(1, 5)))
        assertSame(free, LessonDemoData.of(Lesson.BUDGETS, free, defaultAccountId = 1, today).s)
        // Com todas as de sempre na pessoa, e todas com orçamento, a primeira das de sempre.
        val all = defaults.mapIndexed { k, c -> c.copy(id = 100L + k) }
        val full = Snapshot(accounts = listOf(acc(1)), categories = all, budgets = all.map { Budget(it.id, 10_000) })
        val e = LessonDemoData.of(Lesson.BUDGETS, full, defaultAccountId = 1, today)
        assertEquals(setOf(Need.FREE_CATEGORY, Need.SPENDING), e.samples)
        assertEquals(first.name, e.s.categories.single { it.id < 0 }.name)
    }

    /** Os valores dos exemplos seguem a escala da moeda (no iene, sem centavos). */
    @Test fun osExemplosSeguemAMoeda() {
        AppLocale.set(AppLanguage.JA, Locale.JAPAN, "JPY")
        val d = LessonDemoData.of(Lesson.SIMULATE, Snapshot(), defaultAccountId = null, today)
        assertEquals(setOf(Need.ACCOUNT, Need.CARD), d.samples)
        assertEquals(150_000L * 50, d.s.accounts.single().initialBalance)
        assertEquals(350_000L * 50, d.s.cards.single().limitAmount)
        assertTrue(d.s.accounts.single().initialBalance % 100 == 0L)
        val card = LessonDemoData.of(Lesson.CARD, Snapshot(), defaultAccountId = null, today)
        assertEquals(setOf(Need.ACCOUNT, Need.CARD, Need.INSTALLMENT), card.samples)
        assertTrue(card.s.txs.all { it.amount == 18_000L * 50 })
        // Os gastos dos orçamentos também: no iene, sem centavos.
        val budgets = LessonDemoData.of(Lesson.BUDGETS, Snapshot(categories = listOf(cat(5))), defaultAccountId = null, today)
        assertEquals(setOf(Need.ACCOUNT, Need.SPENDING), budgets.samples)
        assertEquals(listOf(3_250L, 1_890L, 4_500L, 2_740L).map { it * 50 }, budgets.s.txs.sortedByDescending { it.id }.map { it.amount })
        assertTrue(budgets.s.txs.all { it.amount % 100 == 0L })
    }

    /**
     * Só a lição do cartão ganha a compra parcelada dos exemplos; só a dos orçamentos, os gastos de exemplo do mês (sem
     * cartão e sem parcela); só a do painel do mês, o gasto que faz um orçamento passar do limite; as outras, nenhum
     * lançamento.
     */
    @Test fun soOCartaoGanhaACompraDosExemplos() {
        val s = Snapshot(accounts = listOf(acc(1)), cards = listOf(card(7)), categories = listOf(cat(5)))
        for (l in Lesson.entries - Lesson.CARD - Lesson.BUDGETS - Lesson.MONTH) {
            assertTrue("$l", LessonDemoData.of(l, s, defaultAccountId = 1, today).s.txs.isEmpty())
        }
        assertEquals(10, LessonDemoData.of(Lesson.CARD, s, defaultAccountId = 1, today).s.txs.size)
        val budgets = LessonDemoData.of(Lesson.BUDGETS, s, defaultAccountId = 1, today).s.txs
        assertEquals(4, budgets.size)
        assertTrue(budgets.all { it.cardId == null && it.installmentGroup == null && it.categoryId == 5L })
        val month = LessonDemoData.of(Lesson.MONTH, s, defaultAccountId = 1, today).s.txs
        assertEquals(listOf(LessonDemoData.SAMPLE_OVER), month.map { it.id })
        assertTrue(month.all { it.cardId == null && it.installmentGroup == null && it.accountId == 1L })
    }

    /**
     * RF-GUI-10: a barra do orçamento novo precisa de gasto no mês. Sem nenhum gasto no mês nas categorias de gasto sem
     * orçamento, quatro gastos de exemplo do dia a dia, do dia 1 até hoje, na primeira delas (na ordem da grade) que não
     * é de valor certo (a de "Outros", a das dívidas e a de uma conta fixa ficam de fora), na conta da demonstração, com
     * ids negativos, na ordem do banco e com a marca de "não é conta fixa". O que a pessoa gastou em outros meses, nas
     * categorias com orçamento ou nas de entrada não conta; o gasto dela no mês numa categoria livre, de qualquer tipo
     * (uma parcela, a conta fixa), conta, e nada entra.
     */
    @Test fun semGastoNoMesOsOrcamentosGanhamGastosDeExemplo() {
        val outros = cat(2, icon = DefaultData.MORE_ICON)
        val rent = Bill(id = 1, name = "Aluguel", amount = 150_000, dueDay = 5, startYm = 202601, categoryId = 3, createdAt = 0)
        val s = Snapshot(
            accounts = listOf(acc(1), acc(2)),
            categories = listOf(outros, cat(3), cat(4), cat(5), cat(6), cat(7, CategoryKind.INCOME)),
            bills = listOf(rent), budgets = listOf(Budget(4, 50_000)),
            txs = ordered(
                spend(1, 4), // com orçamento
                spend(2, 5, LocalDate.of(2026, 10, 28)), // no mês passado
                Tx(id = 3, type = TxType.INCOME, amount = 400_000, date = LocalDate.of(2026, 11, 5), categoryId = 7, accountId = 1),
            ),
        )
        val d = LessonDemoData.of(Lesson.BUDGETS, s, defaultAccountId = 2, today)
        assertEquals(setOf(Need.SPENDING), d.samples)
        assertEquals("as da pessoa continuam como estavam", s.txs, d.s.txs.filter { it.id > 0 })
        assertEquals(s.categories, d.s.categories)
        val samples = d.s.txs.filter { it.id < 0 }.sortedByDescending { it.id }
        assertEquals((0 until 4).map { LessonDemoData.SAMPLE_SPENDING - it }, samples.map { it.id })
        assertTrue("na primeira do dia a dia, na conta da demonstração", samples.all { it.categoryId == 5L && it.accountId == 2L })
        assertTrue(samples.all { it.type == TxType.EXPENSE && it.billYm == BillMatcher.NOT_A_BILL && it.cardId == null })
        assertEquals("do dia 1 até hoje", listOf(1, 7, 13, 20).map { today.withDayOfMonth(it) }, samples.map { it.date })
        assertEquals(listOf(3_250L, 1_890L, 4_500L, 2_740L), samples.map { it.amount })
        assertEquals("todos do dia a dia", mapOf<Long?, Int>(5L to 4), LessonDemoData.everyday(samples))
        assertEquals("na ordem do banco", d.s.txs.sortedByDescending { it.date }, d.s.txs)
        // Só a lição dos orçamentos ganha os gastos.
        for (l in Lesson.entries - Lesson.BUDGETS) {
            assertTrue("$l", Need.SPENDING !in LessonDemoData.of(l, s, defaultAccountId = 2, today).samples)
        }
        // O gasto da pessoa no mês numa categoria livre conta, de qualquer tipo: nada entra.
        val mine = listOf(
            spend(10, 6),
            spend(10, 3), // a categoria da conta fixa
            spend(10, 2), // "Outros"
            spend(10, 5).copy(installmentGroup = "g", installmentNumber = 1, installmentTotal = 3, accountId = null, cardId = 7),
        )
        for (t in mine) {
            val with = s.copy(txs = ordered(t, *s.txs.toTypedArray()))
            assertSame("${t.categoryId}", with, LessonDemoData.of(Lesson.BUDGETS, with, defaultAccountId = 2, today).s)
        }
        // Só as de valor certo livres: os gastos vão para a primeira delas.
        val onlyFixed = s.copy(budgets = listOf(Budget(4, 50_000), Budget(5, 50_000), Budget(6, 50_000)))
        val f = LessonDemoData.of(Lesson.BUDGETS, onlyFixed, defaultAccountId = 2, today)
        assertTrue(f.s.txs.filter { it.id < 0 }.all { it.categoryId == 2L })
        // No dia 1, os quatro no dia 1; no dia 3, do dia 1 ao 3.
        val day1 = LessonDemoData.of(Lesson.BUDGETS, s, defaultAccountId = 2, today.withDayOfMonth(1)).s.txs.filter { it.id < 0 }
        assertTrue(day1.all { it.date == today.withDayOfMonth(1) })
        val day3 = LessonDemoData.of(Lesson.BUDGETS, s, defaultAccountId = 2, today.withDayOfMonth(3)).s.txs.filter { it.id < 0 }
        assertEquals(listOf(1, 1, 2, 3), day3.sortedByDescending { it.id }.map { it.date.dayOfMonth })
        // Sem conta ativa, na conta dos exemplos.
        val noAccount = LessonDemoData.of(Lesson.BUDGETS, s.copy(accounts = emptyList()), defaultAccountId = null, today)
        assertEquals(setOf(Need.ACCOUNT, Need.SPENDING), noAccount.samples)
        assertTrue(noAccount.s.txs.filter { it.id < 0 }.all { it.accountId == LessonDemoData.SAMPLE_ACCOUNT })
    }

    /**
     * RF-GUI-10, a lição do painel do mês: o "Remanejar" precisa de dois orçamentos, um que passou do limite e outro com
     * folga para cobrir. Sem nenhum que passou, um gasto de exemplo, hoje, na conta da demonstração, no que mais apertou
     * (a maior fração do limite já gasta; o de uma conta fixa, de valor certo, só se não houver outro), que o faz passar um
     * valor quebrado (R$ 74,90 num limite de R$ 800): o "Remanejar" sugere o valor arredondado para cima (R$ 80) e a
     * categoria fecha o mês dentro do limite. Os orçamentos e os gastos da pessoa ficam como estão; com um que já passou e
     * outro com folga, nada entra.
     */
    @Test fun painelDoMesComOsOrcamentosDaPessoa() {
        val rent = Bill(id = 1, name = "Aluguel", amount = 150_000, dueDay = 5, startYm = 202601, categoryId = 3, createdAt = 0)
        val s = Snapshot(
            accounts = listOf(acc(1)), categories = listOf(cat(3), cat(4), cat(5), cat(6)), bills = listOf(rent),
            budgets = listOf(Budget(3, 150_000), Budget(4, 80_000), Budget(5, 60_000)),
            txs = ordered(
                spend(1, 3, amount = 149_000), // a da conta fixa: 99% do limite, mas de valor certo
                spend(2, 4, amount = 40_978), // a que mais apertou entre as do dia a dia: 51%
                spend(3, 5, amount = 21_748), // 36%
            ),
        )
        val d = LessonDemoData.of(Lesson.MONTH, s, defaultAccountId = 1, today)
        assertEquals(setOf(Need.OVER), d.samples)
        assertEquals("os orçamentos da pessoa, como estão", s.budgets, d.s.budgets)
        assertEquals("os gastos da pessoa, como estão", s.txs, d.s.txs.filter { it.id > 0 })
        val over = d.s.txs.single { it.id < 0 }
        assertEquals(LessonDemoData.SAMPLE_OVER, over.id)
        assertEquals("no que mais apertou, fora o da conta fixa", 4L, over.categoryId)
        assertTrue(over.type == TxType.EXPENSE && over.date == today && over.accountId == 1L && over.cardId == null)
        assertEquals("com a marca de \"não é conta fixa\"", BillMatcher.NOT_A_BILL, over.billYm)
        val usages = Ledger(d.s, today).budgetUsages(today.ym())
        assertEquals("passa um valor quebrado", -7_490L, usages.single { it.category.id == 4L }.remaining)
        val to = BudgetMove.to(usages)
        val from = BudgetMove.from(usages, to)
        assertEquals(4L, to)
        assertEquals("a de mais folga", 5L, from)
        val amount = BudgetMove.amount(usages, from, to)
        assertEquals("o \"Remanejar\" arredonda para cima", 8_000L, amount)
        assertEquals("e a categoria fecha dentro do limite", 510L, usages.single { it.category.id == 4L }.remaining + amount)
        // Uma do dia a dia com orçamento, mesmo sem nenhum gasto, vem antes da de valor certo.
        val fresh = s.copy(budgets = listOf(Budget(3, 150_000), Budget(6, 60_000)), txs = ordered(spend(1, 3, amount = 149_000)))
        assertEquals(6L, LessonDemoData.of(Lesson.MONTH, fresh, defaultAccountId = 1, today).s.txs.single { it.id < 0 }.categoryId)
        // Só as de valor certo com orçamento (a da conta fixa e a de "Outros"): passa a que mais apertou entre elas.
        val onlyFixed = s.copy(
            categories = s.categories + cat(7, icon = "more"), budgets = listOf(Budget(3, 150_000), Budget(7, 60_000)),
            txs = ordered(spend(1, 3, amount = 149_000)),
        )
        assertEquals(3L, LessonDemoData.of(Lesson.MONTH, onlyFixed, defaultAccountId = 1, today).s.txs.single { it.id < 0 }.categoryId)
        // Com um que já passou e outro com folga para cobrir: só os dados da pessoa.
        val already = s.copy(txs = ordered(spend(4, 5, amount = 70_000), *s.txs.toTypedArray()))
        assertSame(already, LessonDemoData.of(Lesson.MONTH, already, defaultAccountId = 1, today).s)
    }

    /**
     * RF-GUI-10: com menos de dois orçamentos, os de exemplo completam, com folga: nas categorias de gasto à vista sem
     * orçamento (as do dia a dia e as de mais gasto no mês primeiro) ou, sem nenhuma, nas de sempre que a pessoa não tem
     * (com ids negativos). O limite é o que já saiu mais 60%, no mínimo 300 na escala da moeda. Quando o que passou é maior
     * que a folga de todos, mais um de exemplo, com folga para cobrir.
     */
    @Test fun painelDoMesCompletaOsOrcamentos() {
        val s = Snapshot(
            accounts = listOf(acc(1)), categories = listOf(cat(4), cat(5), cat(6)), budgets = listOf(Budget(4, 10_000)),
            txs = ordered(spend(1, 4, amount = 30_000), spend(2, 5, amount = 5_000), spend(3, 6, amount = 12_000)),
        )
        val d = LessonDemoData.of(Lesson.MONTH, s, defaultAccountId = 1, today)
        assertEquals("o da pessoa já passou: sem o gasto de exemplo", setOf(Need.BUDGETS), d.samples)
        assertEquals(s.txs, d.s.txs)
        assertEquals(
            "um na de mais gasto no mês (a 6, com o mínimo de R$ 300) e, como a folga dela não cobre os R$ 200 que " +
                "passaram, mais um na 5, com o dobro de folga",
            listOf(Budget(4, 10_000), Budget(5, 45_000), Budget(6, 30_000)), d.s.budgets,
        )
        val usages = Ledger(d.s, today).budgetUsages(today.ym())
        val to = BudgetMove.to(usages)
        assertEquals(4L, to)
        assertEquals("a folga sai do que entrou para cobrir", 5L, BudgetMove.from(usages, to))
        // Sem categoria nenhuma: as duas primeiras de sempre, e o gasto de exemplo na conta dos exemplos.
        val none = LessonDemoData.of(Lesson.MONTH, Snapshot(), defaultAccountId = null, today)
        assertEquals(setOf(Need.ACCOUNT, Need.BUDGETS, Need.OVER), none.samples)
        val defaults = DefaultData.categories().filter { it.kind == CategoryKind.EXPENSE }.take(2).map { it.name }
        assertEquals(defaults.toSet(), none.s.categories.map { it.name }.toSet())
        assertTrue("com ids negativos", none.s.categories.all { it.id < 0 } && none.s.budgets.all { it.categoryId < 0 })
        assertEquals("o mínimo de R$ 300 nos dois", listOf(30_000L, 30_000L), none.s.budgets.map { it.limitAmount })
        val over = none.s.txs.single()
        assertEquals(LessonDemoData.SAMPLE_ACCOUNT, over.accountId)
        assertEquals("R$ 300 e mais R$ 24,90", 32_490L, over.amount)
    }

    /**
     * RF-GUI-10 e RF-LNG-10: em toda moeda, o gasto de exemplo passa do limite num valor quebrado, na unidade da moeda
     * (sem centavos no iene, no won e no peso chileno; no peso colombiano, sem os centavos que ninguém usa), que nunca é
     * um múltiplo de dez unidades: o "Remanejar" sugere o valor arredondado para cima e a categoria fecha o mês dentro do
     * limite, sem a barra vermelha.
     */
    @Test fun painelDoMesEmTodaMoeda() {
        val cases = listOf(
            Triple(AppLanguage.PT_BR, Locale("pt", "BR"), "BRL"), Triple(AppLanguage.EN, Locale.US, "USD"),
            Triple(AppLanguage.JA, Locale.JAPAN, "JPY"), Triple(AppLanguage.KO, Locale.KOREA, "KRW"),
            Triple(AppLanguage.ES, Locale("es", "CL"), "CLP"), Triple(AppLanguage.ES, Locale("es", "CO"), "COP"),
            Triple(AppLanguage.HI, Locale("hi", "IN"), "INR"), Triple(AppLanguage.AR, Locale("ar", "SA"), "SAR"),
        )
        for ((lang, locale, code) in cases) {
            AppLocale.set(lang, locale, code)
            val unit = if (AppLocale.fractionDigits == 0 || code == "COP") 100L else 1L
            val d = LessonDemoData.of(Lesson.MONTH, Snapshot(), defaultAccountId = null, today)
            assertTrue("$code: na unidade da moeda", d.s.txs.all { it.amount % unit == 0L } && d.s.budgets.all { it.limitAmount % unit == 0L })
            val usages = Ledger(d.s, today).budgetUsages(today.ym())
            val to = BudgetMove.to(usages)
            val passed = -usages.single { it.category.id == to }.remaining
            assertTrue("$code: passou do limite", passed > 0)
            assertTrue("$code: num valor quebrado ($passed)", passed % 1_000 != 0L)
            val amount = BudgetMove.amount(usages, BudgetMove.from(usages, to), to)
            assertTrue("$code: dentro do limite depois de remanejar ($passed, $amount)", amount > passed)
        }
    }
}
