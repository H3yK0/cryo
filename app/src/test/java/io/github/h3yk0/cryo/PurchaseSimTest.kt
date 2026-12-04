// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.Budget
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.Goal
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.CardMath
import io.github.h3yk0.cryo.domain.GeneralBudget
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.PurchaseSim
import io.github.h3yk0.cryo.domain.SimPurchase
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.predict.EndLine
import io.github.h3yk0.cryo.domain.predict.MonthEnds
import io.github.h3yk0.cryo.domain.ym
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/**
 * RF-SIM-01..03 (1.9, LA10): a simulação de compras. Tudo só na memória: as compras viram movimentações de mentira, do
 * jeito que o Cryo gravaria, e as contas são as do próprio app (o fim do mês real, os orçamentos e as faturas). Também
 * confere o fim de um mês que vem (`MonthEnds.at`), que a simulação usa para as parcelas.
 */
class PurchaseSimTest {
    @Before fun strings() = JvmStrings.install()

    private val today = LocalDate.of(2026, 11, 12)
    private val nov = YearMonth.of(2026, 11)
    private val dec = YearMonth.of(2026, 12)
    private val jan = YearMonth.of(2027, 1)
    private val feb = YearMonth.of(2027, 2)
    private val acc = Account(1, "Conta", initialBalance = 200_000, color = 0)
    /** Fecha no dia 25 e vence no dia 5: a compra de 12/11 cai na fatura de dezembro. */
    private val card = CreditCard(1, "Roxo", limitAmount = 2_000_000, closingDay = 25, dueDay = 5, color = 0)
    private val cats = listOf(
        Category(1, "Mercado", CategoryKind.EXPENSE, "cart", 0),
        Category(2, "Salário", CategoryKind.INCOME, "work", 0),
        Category(4, "Eletrônicos", CategoryKind.EXPENSE, "laptop", 0),
        Category(5, "Moradia", CategoryKind.EXPENSE, "home", 0),
    )
    private val rent = Bill(1, "Aluguel", 150_000, dueDay = 10, categoryId = 5, accountId = 1, startYm = 202607)

    /** Mercado todo dia e salário de R$ 4.500 no dia 5, de julho até hoje; o aluguel de R$ 1.500 ainda não foi pago. */
    private fun world(cards: List<CreditCard> = listOf(card), more: List<Tx> = emptyList(), budgets: List<Budget> = emptyList(),
                      debts: List<Debt> = emptyList(), goals: List<Goal> = emptyList()): Snapshot {
        val txs = ArrayList<Tx>()
        var id = 1L
        var day = LocalDate.of(2026, 7, 1)
        while (!day.isAfter(today)) {
            txs += Tx(id++, TxType.EXPENSE, 2_500L + (day.dayOfMonth % 5) * 700L, day, "Mercado", categoryId = 1, accountId = 1)
            if (day.dayOfMonth == 5) txs += Tx(id++, TxType.INCOME, 450_000, day, "Salário", categoryId = 2, accountId = 1)
            day = day.plusDays(1)
        }
        for (t in more) txs += t.copy(id = id++)
        return Snapshot(
            accounts = listOf(acc), cards = cards, categories = cats, txs = txs, bills = listOf(rent),
            budgets = budgets, debts = debts, goals = goals,
        )
    }

    private fun ledger(s: Snapshot = world()) = Ledger(s, today)

    /** O mercado de novembro até hoje: 12 dias. */
    private val marketNov = (1..12).sumOf { 2_500L + (it % 5) * 700L }

    /** O fim de novembro sem nada simulado: salário − aluguel − mercado. */
    private val novEnd = 450_000L - 150_000L - marketNov

    private fun buy(name: String, amount: Long, month: YearMonth = nov, card: Long? = null, parts: Int = 1, cat: Long? = 4,
                    cash: Long = 0, on: Boolean = true, key: Int = 1) =
        SimPurchase(key, name, amount, month, cardId = card, installments = parts, categoryId = cat, cashPrice = cash, on = on)

    /* ------------------------------ o fim de um mês que vem ------------------------------ */

    /** RF-SIM-02: o mês de hoje é exatamente o número do Início (RF-PRV-10); um mês que já passou conta como este. */
    @Test fun oMesDeHojeEhONumeroDoInicio() {
        val l = ledger()
        assertEquals(MonthEnds.of(l), MonthEnds.at(l, nov))
        assertEquals(MonthEnds.of(l), MonthEnds.at(l, YearMonth.of(2026, 3)))
        assertEquals(novEnd, MonthEnds.of(l).total)
    }

    /**
     * RF-SIM-02: num mês que vem, nada aconteceu: conta o salário de sempre (reconhecido pelos meses completos antes de
     * hoje), as contas fixas dele e o que está agendado. Nada de gasto do dia a dia previsto.
     */
    @Test fun mesQueVemContaSoOQueEhFixoEAgendado() {
        val gift = Tx(0, TxType.EXPENSE, 50_000, LocalDate.of(2026, 12, 20), "Presente", categoryId = 1, accountId = 1)
        val l = ledger(world(more = listOf(gift)))
        val e = MonthEnds.at(l, dec)
        assertEquals(dec, e.ym)
        assertEquals(450_000L, e.amount(EndLine.IN_FIXED))
        assertEquals("o salário de dezembro ainda vem", 450_000L, e.item(EndLine.IN_FIXED)!!.pending)
        assertEquals(-150_000L, e.amount(EndLine.OUT_BILLS))
        assertEquals("o agendado de dezembro", -50_000L, e.amount(EndLine.OUT_SCHEDULED))
        assertEquals("nenhum gasto do dia a dia previsto", 0L, e.amount(EndLine.OUT_VARIABLE))
        assertEquals(450_000L - 150_000L - 50_000L, e.total)
        assertEquals(e.items.sumOf { it.amount }, e.total)
        assertEquals("o por dia vale para o mês inteiro", e.total / 31, e.perDay)
    }

    /** RF-SIM-02: a parcela de cada dívida no mês dela, a última só com o que sobra, e o agendado nunca em dobro. */
    @Test fun dividaNoMesQueVem() {
        val loan = Debt(1, "Empréstimo", color = 0, initialBalance = 100_000, installmentAmount = 30_000, installmentCount = 4,
            dueDay = 10, startYm = 202611, accountId = 1)
        val l = ledger(world(debts = listOf(loan)))
        assertEquals(-30_000L, MonthEnds.of(l).amount(EndLine.OUT_DEBTS))
        assertEquals(-30_000L, MonthEnds.at(l, dec).amount(EndLine.OUT_DEBTS))
        assertEquals(-30_000L, MonthEnds.at(l, jan).amount(EndLine.OUT_DEBTS))
        assertEquals("a última parcela é só o que sobra", -10_000L, MonthEnds.at(l, feb).amount(EndLine.OUT_DEBTS))
        assertEquals("depois de quitada, nada", 0L, MonthEnds.at(l, YearMonth.of(2027, 3)).amount(EndLine.OUT_DEBTS))

        // Paga a de novembro e agenda a de dezembro: dezembro conta o agendado uma vez só.
        val paid = Tx(0, TxType.EXPENSE, 30_000, LocalDate.of(2026, 11, 10), "Parcela", accountId = 1, debtId = 1)
        val sched = Tx(0, TxType.EXPENSE, 30_000, LocalDate.of(2026, 12, 10), "Parcela", accountId = 1, debtId = 1)
        val l2 = ledger(world(debts = listOf(loan), more = listOf(paid, sched)))
        assertEquals(-30_000L, MonthEnds.at(l2, dec).amount(EndLine.OUT_DEBTS))
        assertEquals(-30_000L, MonthEnds.at(l2, jan).amount(EndLine.OUT_DEBTS))
        assertEquals(-10_000L, MonthEnds.at(l2, feb).amount(EndLine.OUT_DEBTS))
    }

    /** RF-SIM-02: a meta com prazo pede o mesmo plano por mês até o mês do prazo; depois dele, nada. */
    @Test fun metaComPrazoNoMesQueVem() {
        val trip = Goal(1, "Viagem", target = 120_000, deadline = LocalDate.of(2027, 2, 28), color = 0)
        val l = ledger(world(goals = listOf(trip)))
        assertEquals(-30_000L, MonthEnds.of(l).amount(EndLine.OUT_GOALS))
        assertEquals(-30_000L, MonthEnds.at(l, dec).amount(EndLine.OUT_GOALS))
        assertEquals(-30_000L, MonthEnds.at(l, feb).amount(EndLine.OUT_GOALS))
        assertEquals(0L, MonthEnds.at(l, YearMonth.of(2027, 3)).amount(EndLine.OUT_GOALS))
        // Já agendado para dezembro: o plano do mês já está coberto.
        val sched = Tx(0, TxType.GOAL_IN, 30_000, LocalDate.of(2026, 12, 15), "Viagem", accountId = 1, goalId = 1)
        assertEquals(-30_000L, MonthEnds.at(ledger(world(goals = listOf(trip), more = listOf(sched))), dec).amount(EndLine.OUT_GOALS))
    }

    /* ----------------------------------- a simulação ----------------------------------- */

    /** RF-SIM-01: nada é gravado; a fotografia dos dados continua a mesma. */
    @Test fun nadaEhGravado() {
        val s = world()
        val l = ledger(s)
        val r = PurchaseSim.run(l, listOf(buy("TV", 300_000), buy("Notebook", 600_000, card = 1, parts = 3, key = 2)), 1L)
        assertFalse(r.empty)
        assertEquals(s, l.s)
        assertTrue(l.s.txs.none { it.id < 0 })
        assertEquals(s.txs.size, l.s.txs.size)
    }

    /** RF-SIM-02: à vista na conta, neste mês: o fim do mês cai o valor inteiro. */
    @Test fun aVistaNaContaNesteMes() {
        val r = PurchaseSim.run(ledger(), listOf(buy("TV", 200_000)), 1L)
        assertEquals(listOf(nov), r.months.map { it.ym })
        assertEquals(novEnd, r.months[0].without)
        assertEquals(novEnd - 200_000, r.months[0].with)
        assertTrue(r.fits)
        assertEquals(nov, r.tightest!!.ym)
        assertNull(r.alternative)
    }

    /** RF-SIM-01: o parcelado no cartão é montado como o Cryo grava (a mesma divisão e as faturas seguidas). */
    @Test fun parceladoNoCartaoComoOCryoGrava() {
        val l = ledger()
        val txs = PurchaseSim.txsOf(l, buy("Notebook", 100_000, card = 1, parts = 3), 1L)
        val first = CardMath.invoiceFor(card, today)
        assertEquals(dec, first)
        assertEquals(CardMath.split(100_000, 3), txs.map { it.amount })
        assertEquals(listOf(today, today.plusMonths(1), today.plusMonths(2)), txs.map { it.date })
        assertEquals(listOf(dec.key(), jan.key(), feb.key()), txs.map { it.invoiceYm })
        assertTrue(txs.all { it.cardId == 1L && it.accountId == null && it.installmentTotal == 3 && it.type == TxType.EXPENSE })
        assertEquals(listOf(1, 2, 3), txs.map { it.installmentNumber })
        assertTrue("números que nunca batem com os do banco", txs.all { it.id < 0 } && txs.map { it.id }.distinct().size == 3)

        val r = PurchaseSim.run(l, listOf(buy("Notebook", 120_000, card = 1, parts = 3)), 1L)
        assertEquals(listOf(nov, dec, jan), r.months.map { it.ym })
        for (m in r.months) assertEquals("cada mês leva a parcela dele", m.without - 40_000, m.with)
        assertEquals(listOf(dec, jan, feb), r.invoices.map { it.ym })
        for (i in r.invoices) assertEquals(i.before + 40_000, i.after)
    }

    /** RF-SIM-02: o carnê na conta conta uma parcela por mês, nas "dívidas e parcelas". */
    @Test fun carneNaConta() {
        val l = ledger()
        val p = buy("Sofá", 90_000, parts = 3)
        val r = PurchaseSim.run(l, listOf(p), 1L)
        assertEquals(listOf(nov, dec, jan), r.months.map { it.ym })
        val hypo = PurchaseSim.with(l, listOf(p), 1L)
        assertEquals(-30_000L, MonthEnds.at(hypo, dec).amount(EndLine.OUT_DEBTS))
        assertTrue(r.invoices.isEmpty())
    }

    /** RF-SIM-02: num mês que vem, a compra conta do mesmo dia do mês de hoje (o que decide a fatura). */
    @Test fun diaDaCompra() {
        assertEquals(today, PurchaseSim.dateOf(today, nov))
        assertEquals(LocalDate.of(2027, 1, 12), PurchaseSim.dateOf(today, jan))
        assertEquals(LocalDate.of(2027, 2, 28), PurchaseSim.dateOf(LocalDate.of(2027, 1, 31), feb))
        assertEquals("um mês que já passou conta como este", today, PurchaseSim.dateOf(today, YearMonth.of(2026, 1)))
        val r = PurchaseSim.run(ledger(), listOf(buy("Geladeira", 100_000, month = jan)), 1L)
        assertEquals(listOf(jan), r.months.map { it.ym })
        assertEquals(r.months[0].without - 100_000, r.months[0].with)
    }

    /** RF-SIM-02: o mês mais apertado é o de fim mais baixo com as compras, e "cabe" é todos em zero ou mais. */
    @Test fun oMesMaisApertado() {
        // Dezembro já tem um presente agendado: é ele que fica mais apertado com as parcelas.
        val gift = Tx(0, TxType.EXPENSE, 280_000, LocalDate.of(2026, 12, 20), "Presente", categoryId = 1, accountId = 1)
        val r = PurchaseSim.run(ledger(world(more = listOf(gift))), listOf(buy("Fone", 30_000, card = 1, parts = 3)), 1L)
        assertEquals(dec, r.tightest!!.ym)
        assertEquals(450_000L - 150_000 - 280_000 - 10_000, r.tightest!!.with)
        assertTrue(r.fits)
    }

    /** RF-SIM-02: não cabe à vista, mas cabe parcelado: o menor número de parcelas no cartão que faz tudo caber. */
    @Test fun naoCabeMasCabeParcelado() {
        val l = ledger()
        val r = PurchaseSim.run(l, listOf(buy("Notebook", 600_000)), 1L)
        assertFalse(r.fits)
        assertEquals(nov, r.tightest!!.ym)
        assertEquals(novEnd - 600_000, r.tightest!!.with)
        assertEquals("em 2x não cabe (R$ 3.000 em novembro); em 3x cabe", 3, r.alternative)
        // E a conferência: em 3x no cartão, cabe mesmo.
        assertTrue(PurchaseSim.run(l, listOf(buy("Notebook", 600_000, card = 1, parts = 3)), 1L).fits)
        assertFalse(PurchaseSim.run(l, listOf(buy("Notebook", 600_000, card = 1, parts = 2)), 1L).fits)
    }

    /** RF-SIM-02: sem cartão não há "em Nx cabe"; e quando nem em 12x cabe, também não. */
    @Test fun semSaida() {
        assertNull(PurchaseSim.run(ledger(world(cards = emptyList())), listOf(buy("Notebook", 600_000)), 1L).alternative)
        val r = PurchaseSim.run(ledger(), listOf(buy("Carro", 5_000_000)), 1L)
        assertFalse(r.fits)
        assertNull(r.alternative)
    }

    /** RF-SIM-02: o mês que já fecha negativo sem as compras continua negativo (e a frase diz isso). */
    @Test fun mesQueJaFechaNegativo() {
        val trip = Tx(0, TxType.EXPENSE, 400_000, LocalDate.of(2026, 11, 20), "Viagem", categoryId = 1, accountId = 1)
        val r = PurchaseSim.run(ledger(world(more = listOf(trip))), listOf(buy("Fone", 10_000)), 1L)
        assertFalse(r.fits)
        assertTrue(r.tightest!!.without < 0)
        assertNull("nenhum parcelamento conserta um mês que já fecha negativo", r.alternative)
    }

    /** RF-SIM-02: o orçamento da categoria e o Geral no mês da compra, com o gasto sem e com ela. */
    @Test fun orcamentoDaCategoriaEGeral() {
        val l = ledger(world(budgets = listOf(Budget(4, 200_000), Budget(GeneralBudget.ID, 400_000))))
        val r = PurchaseSim.run(l, listOf(buy("TV", 300_000), buy("Pão", 1_000, cat = 1, key = 2)), 1L)
        val tv = r.budgets.single { it.categoryId == 4L }
        assertEquals(nov, tv.ym)
        assertEquals(200_000L, tv.limit)
        assertEquals(0L, tv.before)
        assertEquals(300_000L, tv.after)
        assertTrue("Mercado não tem orçamento: fica fora", r.budgets.none { it.categoryId == 1L })
        val general = r.budgets.single { it.categoryId == GeneralBudget.ID }
        assertEquals(400_000L, general.limit)
        assertEquals(GeneralBudget.spent(l, nov), general.before)
        assertEquals(general.before + 301_000, general.after)
    }

    /** RF-SIM-02: com o preço à vista, quanto o parcelado custa a mais (nada a mais quando não sai mais caro). */
    @Test fun oParceladoCustaAMais() {
        val r = PurchaseSim.run(ledger(), listOf(
            buy("Notebook", 400_000, card = 1, parts = 10, cash = 360_000),
            buy("Fone", 30_000, card = 1, parts = 3, cash = 30_000, key = 2),
            buy("TV", 200_000, cash = 180_000, key = 3), // à vista: não há o que comparar
        ), 1L)
        assertEquals(listOf(40_000L, 0L), r.costs.map { it.extra })
        assertEquals(listOf(10, 3), r.costs.map { it.parts })
    }

    /** RF-SIM-01: a compra desligada não conta; todas desligadas, não há o que responder. */
    @Test fun desligadaNaoConta() {
        val l = ledger()
        val on = PurchaseSim.run(l, listOf(buy("TV", 200_000), buy("Fone", 30_000, on = false, key = 2)), 1L)
        assertEquals(novEnd - 200_000, on.months.single().with)
        assertTrue(PurchaseSim.run(l, listOf(buy("TV", 200_000, on = false)), 1L).empty)
        assertTrue(PurchaseSim.run(l, listOf(buy("TV", 0)), 1L).empty)
        assertTrue(PurchaseSim.run(l, emptyList(), 1L).empty)
    }

    /**
     * A compra com o nome e o valor de uma conta fixa não pode ser tomada pelo pagamento dela (o casador, RF-CFX-07): ela
     * é uma saída a mais, e a conta fixa continua a pagar.
     */
    @Test fun aCompraNaoViraOPagamentoDeUmaContaFixa() {
        val r = PurchaseSim.run(ledger(), listOf(buy("Aluguel", 150_000, cat = 5)), 1L)
        assertEquals(novEnd - 150_000, r.months.single().with)
    }

    /** A compra entra no mês da data, como no Extrato: a de janeiro não muda novembro nem dezembro. */
    @Test fun soOsMesesDaCompra() {
        val r = PurchaseSim.run(ledger(), listOf(buy("Geladeira", 100_000, month = jan, card = 1, parts = 2)), 1L)
        assertEquals(listOf(jan, feb), r.months.map { it.ym })
        assertEquals(listOf(feb, YearMonth.of(2027, 3)), r.invoices.map { it.ym })
        assertEquals(jan, r.months.first().ym)
        assertEquals(PurchaseSim.dateOf(today, jan).ym(), jan)
    }

    /* ------------------------------ levar ao formulário (RF-SIM-03) ------------------------------ */

    /** A compra vai e volta pelo endereço da tela sem perder nada, inclusive um nome com ";" e acentos. */
    @Test fun aCompraVaiEVoltaEmTexto() {
        val p = SimPurchase(7, "Sofá; 3 lugares — 50% off", 249_990, jan, cardId = 3, installments = 10, categoryId = 4, cashPrice = 220_000, on = false)
        assertEquals(p, SimPurchase.decode(p.encode()))
        val q = SimPurchase(8, "", 5_000, nov, accountId = 2)
        assertEquals(q, SimPurchase.decode(q.encode()))
        assertNull(SimPurchase.decode(null))
        assertNull(SimPurchase.decode(""))
        assertNull(SimPurchase.decode("lixo"))
        assertNull(SimPurchase.decode("s2;1;100;202611;0;0;1;0;0;1;x")) // outra versão do texto
        assertNull(SimPurchase.decode("s1;1;cem;202611;0;0;1;0;0;1;x")) // número estragado
        // Parcelas fora do limite voltam para dentro dele.
        assertEquals(PurchaseSim.MAX_PARTS, SimPurchase.decode("s1;1;100;202611;1;0;99;0;0;1;x")!!.parts)
    }

    /** Lançar: o formulário parcela só no cartão; na conta, só à vista (o carnê vira conta fixa). */
    @Test fun oQueDaParaLancar() {
        assertTrue(buy("TV", 100_000, card = 1, parts = 10).canLaunch)
        assertTrue(buy("TV", 100_000).canLaunch)
        assertFalse(buy("Curso", 120_000, parts = 6).canLaunch)
    }

    /** Virar conta fixa: uma cobrança por mês, do valor de cada parcela, do mês da compra até a última, no dia da compra. */
    @Test fun aContaFixaQueACompraVira() {
        val carne = PurchaseSim.billOf(buy("Curso", 120_001, month = jan, parts = 6), today, 1L)
        assertEquals("Curso", carne.name)
        assertEquals(CardMath.split(120_001, 6).first(), carne.amount)
        assertEquals(12, carne.dueDay) // o dia de hoje, no mês escolhido
        assertEquals(jan.key(), carne.startYm)
        assertEquals(YearMonth.of(2027, 6).key(), carne.endYm)
        assertEquals(1, carne.every)
        assertEquals(1, carne.installments)
        assertEquals(4L, carne.categoryId)
        assertEquals(1L, carne.accountId)
        assertNull(carne.cardId)
        // No cartão e à vista: só aquele mês, cobrado no cartão.
        val noCartao = PurchaseSim.billOf(buy("Streaming", 5_590, card = 1), today, 1L)
        assertEquals(1L, noCartao.cardId)
        assertNull(noCartao.accountId)
        assertEquals(nov.key(), noCartao.startYm)
        assertEquals(nov.key(), noCartao.endYm)
        // A conta escolhida vale mais que a principal.
        assertEquals(2L, PurchaseSim.billOf(buy("X", 1_000).copy(accountId = 2), today, 1L).accountId)
    }
}
