// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Budget
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtKind
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.DebtMath
import io.github.h3yk0.cryo.domain.DebtState
import io.github.h3yk0.cryo.domain.FlowKind
import io.github.h3yk0.cryo.domain.GeneralBudget
import io.github.h3yk0.cryo.domain.Inbox
import io.github.h3yk0.cryo.domain.InboxKind
import io.github.h3yk0.cryo.domain.InboxLevel
import io.github.h3yk0.cryo.domain.InboxTarget
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.PhraseParser
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.domain.engine.Projection
import io.github.h3yk0.cryo.domain.engine.Projections
import io.github.h3yk0.cryo.domain.moneyFlow
import io.github.h3yk0.cryo.domain.predict.EndLine
import io.github.h3yk0.cryo.domain.predict.MonthEnds
import io.github.h3yk0.cryo.notify.debtReminders
import io.github.h3yk0.cryo.notify.receivableReminderText
import io.github.h3yk0.cryo.notify.receivableReminderTitle
import io.github.h3yk0.cryo.notify.receivableReminders
import io.github.h3yk0.cryo.ui.tx.parseContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * RF-DIV-10..14 e DAD-18 (2.0, LA3): "Me devem". Emprestar não é gasto e receber de volta não é renda: o dinheiro sai e
 * volta da conta, fica no patrimônio como "A receber", tem uma linha própria no fim do mês, os orçamentos não veem, e nada
 * é estimado (a volta só conta quando acontece ou quando a pessoa a agenda). Dados inventados; R$ 1.000 na conta.
 */
class ReceivablesTest {
    @Before fun strings() = JvmStrings.install()

    private val acc = Account(1, "Conta", initialBalance = 100_000, color = 0)
    private val cats = listOf(Category(1, "Mercado", CategoryKind.EXPENSE, "cart", 0), Category(2, "Outros", CategoryKind.INCOME, "more", 0))

    /** A Ana: tudo o que ela deve veio de "Emprestei" (o saldo de partida é zero) e sem lembrete. */
    private val ana = Debt(id = 1, name = "Ana", kind = DebtKind.PERSON, color = 0, initialBalance = 0, startYm = 202612, remind = false, side = DebtSide.OWED_TO_ME)

    /** [at]: quando foi anotado (no mesmo dia, vale essa ordem: ERR-098); por padrão, a ordem dos ids. */
    private fun lend(id: Long, amount: Long, date: LocalDate, debt: Long = 1, at: Long = id) =
        Tx(id, TxType.LEND_OUT, amount, date, "Emprestei", accountId = 1, debtId = debt, createdAt = at)
    private fun back(id: Long, amount: Long, date: LocalDate, debt: Long = 1, at: Long = id) =
        Tx(id, TxType.LEND_IN, amount, date, "Recebi de volta", accountId = 1, debtId = debt, createdAt = at)

    private fun ledger(txs: List<Tx>, today: LocalDate, debts: List<Debt> = listOf(ana), budgets: List<Budget> = emptyList()) =
        Ledger(Snapshot(accounts = listOf(acc), categories = cats, debts = debts, txs = txs, budgets = budgets), today)

    /** O exemplo da DLA: emprestei R$ 500 em dezembro e recebi de volta em janeiro. */
    @Test fun emprestarEmDezembroEReceberEmJaneiro() {
        val txs = listOf(lend(1, 50_000, LocalDate.of(2026, 12, 4)), back(2, 50_000, LocalDate.of(2027, 1, 10)))

        // Dezembro: o dinheiro saiu da conta, mas não é gasto.
        val dec = ledger(txs, LocalDate.of(2026, 12, 15))
        assertEquals(50_000L, dec.balance(1))
        val m = dec.monthSummary(YearMonth.of(2026, 12))
        assertEquals(0L, m.income)
        assertEquals(0L, m.expense)
        assertEquals(50_000L, m.lent)
        assertEquals(0L, m.returned)
        val endDec = MonthEnds.of(dec)
        assertEquals(-50_000L, endDec.amount(EndLine.LENT))
        assertEquals("o empréstimo não é despesa variável", 0L, endDec.amount(EndLine.OUT_VARIABLE))
        assertEquals(endDec.items.sumOf { it.amount }, endDec.total)
        // O patrimônio não muda: o dinheiro só está com a Ana ("A receber").
        assertEquals(50_000L, dec.totalReceivables)
        assertEquals(100_000L, dec.netWorth)
        assertEquals(0L, dec.totalDebts)
        assertTrue("quem me deve não é dívida minha", dec.debtOverview.open.isEmpty() && dec.activeDebts.isEmpty())
        assertEquals(listOf(1L), dec.receivableOverview.open.map { it.debt.id })

        // Janeiro: voltou. Não é renda; o que a Ana devia zera e a conta volta ao que era.
        val jan = ledger(txs, LocalDate.of(2027, 1, 15))
        assertEquals(100_000L, jan.balance(1))
        val mj = jan.monthSummary(YearMonth.of(2027, 1))
        assertEquals(0L, mj.income)
        assertEquals(50_000L, mj.returned)
        val endJan = MonthEnds.of(jan)
        assertEquals(50_000L, endJan.amount(EndLine.LENT))
        assertEquals("a volta não é renda fixa nem outra entrada", 0L, endJan.amount(EndLine.IN_OTHER) + endJan.amount(EndLine.IN_FIXED))
        assertEquals(0L, jan.totalReceivables)
        assertTrue(jan.debtInfo(ana).isPaidOff)
        assertTrue(jan.receivableOverview.open.isEmpty())
        assertEquals(100_000L, jan.netWorth)
    }

    /** O empréstimo agendado para depois de hoje entra na linha como o que ainda vem; a volta combinada, não. */
    @Test fun noFimDoMesSoOQueAconteceuOuEstaAgendado() {
        val d = ana.copy(initialBalance = 30_000, installmentAmount = 10_000, installmentCount = 3, dueDay = 20, startYm = 202612)
        val l = ledger(listOf(lend(1, 20_000, LocalDate.of(2026, 12, 22))), LocalDate.of(2026, 12, 15), listOf(d))
        val item = MonthEnds.of(l).item(EndLine.LENT)!!
        assertEquals(-20_000L, item.amount)
        assertEquals(-20_000L, item.pending)
        // A parcela que a Ana combinou para o dia 20 não aparece em lugar nenhum do fim do mês.
        assertEquals(0L, MonthEnds.of(l).amount(EndLine.OUT_DEBTS))
        assertEquals(0L, MonthEnds.at(l, YearMonth.of(2027, 1)).items.sumOf { it.amount })
    }

    @Test fun osOrcamentosNaoVeemOEmprestimo() {
        val txs = listOf(
            lend(1, 50_000, LocalDate.of(2026, 12, 4)),
            Tx(2, TxType.EXPENSE, 3_000, LocalDate.of(2026, 12, 5), "Mercado", categoryId = 1, accountId = 1),
        )
        val l = ledger(txs, LocalDate.of(2026, 12, 15), budgets = listOf(Budget(1, 10_000), Budget(GeneralBudget.ID, 100_000)))
        val ym = YearMonth.of(2026, 12)
        assertEquals(3_000L, l.categorySpent(ym, 1))
        assertEquals(3_000L, GeneralBudget.spent(l, ym))
        assertTrue(l.budgetUsages(ym).all { it.spent <= 3_000L })
    }

    @Test fun noFluxoEmprestadoEUmDestinoERecebidoDeVoltaUmaOrigem() {
        val txs = listOf(lend(1, 50_000, LocalDate.of(2026, 12, 4)), back(2, 20_000, LocalDate.of(2027, 1, 10)))
        val dec = ledger(txs, LocalDate.of(2026, 12, 15)).moneyFlow(YearMonth.of(2026, 12))
        val lent = dec.destinations.single { it.kind == FlowKind.LENT }
        assertEquals(50_000L, lent.value)
        assertEquals("Emprestado", lent.label)
        assertTrue(dec.sources.none { it.kind == FlowKind.RETURNED || it.kind == FlowKind.BORROWED })
        val jan = ledger(txs, LocalDate.of(2027, 1, 15)).moneyFlow(YearMonth.of(2027, 1))
        val ret = jan.sources.single { it.kind == FlowKind.RETURNED }
        assertEquals(20_000L, ret.value)
        assertEquals("Recebido de volta", ret.label)
        assertTrue(jan.destinations.none { it.kind == FlowKind.LENT })
    }

    /** As mesmas contas das dívidas, do outro lado: "Recebi de volta" baixa, "Emprestei" aumenta; o resto não mexe. */
    @Test fun aContaDeQuemMeDeve() {
        assertEquals(TxType.LEND_IN, DebtMath.payType(DebtSide.OWED_TO_ME))
        assertEquals(TxType.LEND_OUT, DebtMath.moreType(DebtSide.OWED_TO_ME))
        assertEquals(TxType.EXPENSE, DebtMath.payType(DebtSide.I_OWE))
        assertEquals(TxType.DEBT_IN, DebtMath.moreType(DebtSide.I_OWE))

        val d = ana.copy(initialBalance = 30_000) // de antes do Cryo: não mexeu em conta nenhuma
        val txs = listOf(
            lend(1, 20_000, LocalDate.of(2026, 12, 2)),
            back(2, 10_000, LocalDate.of(2026, 12, 3)),
            Tx(3, TxType.EXPENSE, 5_000, LocalDate.of(2026, 12, 3), "Gasto", accountId = 1, debtId = 1),
            Tx(4, TxType.DEBT_IN, 7_000, LocalDate.of(2026, 12, 3), "Entrada", accountId = 1, debtId = 1),
            back(5, 10_000, LocalDate.of(2026, 12, 20)), // agendada: só conta no dia
        )
        val i = DebtMath.info(d, txs, emptyList(), LocalDate.of(2026, 12, 15))
        assertEquals(40_000L, i.outstanding)
        assertEquals(10_000L, i.paid)
        assertEquals(20_000L, i.borrowed)
        assertEquals(DebtState.FREE, i.state)

        // Em parcelas combinadas: a parcela do mês, a seguinte e o atraso, como nas dívidas.
        val plan = ana.copy(initialBalance = 30_000, installmentAmount = 10_000, installmentCount = 3, dueDay = 10, startYm = 202612)
        val paid = DebtMath.info(plan, listOf(back(1, 10_000, LocalDate.of(2026, 12, 10))), emptyList(), LocalDate.of(2026, 12, 15))
        assertEquals(DebtState.PAID_THIS_MONTH, paid.state)
        assertEquals(LocalDate.of(2027, 1, 10), paid.nextDue)
        assertEquals(20_000L, paid.remaining)
        val late = DebtMath.info(plan, emptyList(), emptyList(), LocalDate.of(2026, 12, 11))
        assertEquals(DebtState.OVERDUE, late.state)
    }

    @Test fun oDiaCombinadoAparecePrimeiroNaCentral() {
        val d = ana.copy(initialBalance = 30_000, deadline = LocalDate.of(2026, 12, 20))
        fun inbox(day: LocalDate, hide: Boolean = false) =
            ledger(emptyList(), day, listOf(d)).let { l -> Inbox.items(l, null, MonthEnds.of(l), hide = hide) }
        val item = inbox(LocalDate.of(2026, 12, 20)).single { it.kind == InboxKind.RECEIVABLE }
        assertEquals("lend:1:2026-12-20", item.key)
        assertEquals(InboxLevel.ATTENTION, item.level)
        assertEquals(InboxTarget.Debt(1), item.target)
        assertTrue(item.text, item.text.startsWith("Hoje é o dia combinado com Ana"))
        assertTrue(inbox(LocalDate.of(2026, 12, 20), hide = true).single { it.kind == InboxKind.RECEIVABLE }.text.contains(Money.HIDDEN))
        // Só no dia; e o prazo que passou não vira aviso de dívida atrasada (quem atrasou foi a Ana).
        assertTrue(inbox(LocalDate.of(2026, 12, 19)).none { it.kind == InboxKind.RECEIVABLE })
        val after = inbox(LocalDate.of(2026, 12, 21))
        assertTrue(after.none { it.kind == InboxKind.RECEIVABLE || it.kind == InboxKind.DEBT })
    }

    @Test fun oLembreteDeCobrar() {
        val d = ana.copy(initialBalance = 30_000, deadline = LocalDate.of(2026, 12, 20), remind = true, remindDaysBefore = 1)
        fun at(day: Int) = ledger(emptyList(), LocalDate.of(2026, 12, day), listOf(d))
        val eve = at(19)
        assertEquals("Dia combinado com Ana: amanhã", receivableReminderTitle(receivableReminders(eve).single(), eve.today))
        val day = at(20)
        val r = receivableReminders(day).single()
        assertEquals("Hoje é o dia combinado com Ana", receivableReminderTitle(r, day.today))
        val text = receivableReminderText(r)
        assertTrue(text, text.contains(Money.format(30_000)) && text.contains("para receber"))
        assertTrue(receivableReminders(at(10)).isEmpty())
        assertTrue(receivableReminders(ledger(emptyList(), day.today, listOf(d.copy(remind = false)))).isEmpty())
        // Sem data combinada, nada a lembrar; e quem me deve nunca vira o lembrete de uma parcela minha.
        assertTrue(receivableReminders(ledger(emptyList(), day.today, listOf(d.copy(deadline = null)))).isEmpty())
        assertTrue(debtReminders(day).isEmpty())
        val owe = d.copy(id = 2, side = DebtSide.I_OWE, installmentAmount = 10_000, installmentCount = 3, dueDay = 20, startYm = 202612)
        val both = ledger(emptyList(), day.today, listOf(d, owe))
        assertEquals(listOf(1L), receivableReminders(both).map { it.info.debt.id })
        assertEquals(listOf(2L), debtReminders(both).map { it.info.debt.id })
    }

    /** A projeção (o ano, os próximos meses) só conta o que está lançado: a volta combinada não é estimada. */
    @Test fun aProjecaoSoContaOQueEstaLancado() {
        val d = ana.copy(initialBalance = 30_000, installmentAmount = 10_000, installmentCount = 3, dueDay = 10, startYm = 202701)
        val today = LocalDate.of(2026, 12, 15)
        val l = ledger(listOf(back(1, 5_000, LocalDate.of(2026, 12, 20)), lend(2, 2_000, LocalDate.of(2026, 12, 22))), today, listOf(d))
        val p = Projections.project(l, emptyList(), 1, months = 3, scenarios = 10)
        fun Projection.at(date: LocalDate) = mid[ChronoUnit.DAYS.between(start, date).toInt().coerceAtMost(horizonDays)]
        assertEquals(100_000L, p.at(LocalDate.of(2026, 12, 19)))
        assertEquals(105_000L, p.at(LocalDate.of(2026, 12, 20)))
        assertEquals(103_000L, p.at(LocalDate.of(2026, 12, 22)))
        assertEquals("as parcelas que a Ana combinou não entram", 103_000L, p.mid[p.horizonDays])
    }

    /** Anotar "Me devem" por frase e por voz fica para depois (DLA, resposta 7): a frase não pode ligar a quem me deve. */
    @Test fun aFraseNaoLigaAQuemMeDeve() {
        val today = LocalDate.of(2026, 12, 15)
        val joao = Debt(id = 3, name = "João", creditor = "João", kind = DebtKind.PERSON, color = 0, initialBalance = 80_000, startYm = 202612, side = DebtSide.OWED_TO_ME)
        val ctx = ledger(emptyList(), today, listOf(joao)).parseContext(AppSettings(defaultAccountId = 1))
        assertTrue(ctx.debts.isEmpty())
        val r = PhraseParser(ctx).parse("paguei 200 pro joão")
        assertEquals(TxType.EXPENSE, r.type)
        assertNull(r.debtId)
        assertFalse(r.type == TxType.LEND_IN || r.type == TxType.LEND_OUT)
        // Com a mesma pessoa em "Eu devo", a frase continua pagando a dívida.
        val owe = joao.copy(id = 4, side = DebtSide.I_OWE)
        val ctx2 = ledger(emptyList(), today, listOf(joao, owe)).parseContext(AppSettings(defaultAccountId = 1))
        assertEquals(4L, PhraseParser(ctx2).parse("paguei 200 pro joão").debtId)
    }

    /* ---------------- ERR-098 e ERR-099 (auditoria do backup 6, o Goiaba e a Maçã, 05/12/2026) ---------------- */

    private fun adj(id: Long, amount: Long, date: LocalDate, at: Long, note: String = "") =
        io.github.h3yk0.cryo.data.db.DebtAdjustment(id = id, debtId = 1, date = date, amount = amount, note = note, createdAt = at)

    private fun infoOf(txs: List<Tx>, today: LocalDate, adjustments: List<io.github.h3yk0.cryo.data.db.DebtAdjustment> = emptyList(), d: Debt = ana) =
        DebtMath.info(d, txs, adjustments, today)

    /**
     * ERR-098: devia R$ 100 e voltaram R$ 120: o saldo zera e os R$ 20 a mais são juros combinados; emprestar mais R$ 50
     * deixa R$ 50 a receber (antes, sem nada guardado à parte, o Cryo dizia R$ 30: os R$ 20 a mais comiam o empréstimo
     * novo). A conta é a mesma pelos dois caminhos: só o que está lançado, na ordem em que aconteceu.
     */
    @Test fun oQueVoltaAMaisSaoJurosEONovoEmprestimoComecaDoZero() {
        val d1 = LocalDate.of(2026, 12, 1)
        val txs = listOf(lend(1, 10_000, d1), back(2, 12_000, d1.plusDays(4)))
        val i = infoOf(txs, d1.plusDays(5))
        assertEquals(0L, i.outstanding)
        assertEquals(0L, i.remaining)
        assertEquals(2_000L, i.interest)
        assertEquals(12_000L, i.paid)
        assertTrue(i.isPaidOff)
        assertEquals(mapOf(2L to 2_000L), DebtMath.receivableTimeline(ana, txs, emptyList()).interestOf)
        assertEquals(DebtMath.ReceiptResult(2_000, 0), DebtMath.receiptOf(ana, txs, emptyList(), txs[1], d1.plusDays(5)))

        val more = txs + lend(3, 5_000, d1.plusDays(7))
        val j = infoOf(more, d1.plusDays(8))
        assertEquals("o empréstimo novo começa do zero", 5_000L, j.remaining)
        assertEquals(2_000L, j.interest)
        assertFalse(j.isPaidOff)
        val l = ledger(more, d1.plusDays(8))
        assertEquals(5_000L, l.totalReceivables)
        assertEquals(listOf(1L), l.receivableOverview.open.map { it.debt.id })
        // A conta: saíram 100 e 50, voltaram 120. O patrimônio guarda os 20 de juros e os 50 que ainda vão voltar.
        assertEquals(100_000L - 10_000 + 12_000 - 5_000, l.balance(1))
        assertEquals(100_000L + 2_000, l.netWorth)

        // Tudo no mesmo dia, na ordem em que foi anotado: recebi R$ 120 dos R$ 100 e depois emprestei mais R$ 50.
        val day = LocalDate.of(2026, 12, 5)
        val sameDay = infoOf(listOf(lend(1, 10_000, day), back(2, 12_000, day), lend(3, 5_000, day)), day)
        assertEquals(5_000L, sameDay.remaining)
        assertEquals(2_000L, sameDay.interest)

        // Uma parte: R$ 40 de R$ 100, sem juros nenhum.
        val part = listOf(lend(1, 10_000, d1), back(2, 4_000, d1.plusDays(4)))
        assertEquals(6_000L, infoOf(part, d1.plusDays(5)).remaining)
        assertEquals(0L, infoOf(part, d1.plusDays(5)).interest)
        assertEquals(DebtMath.ReceiptResult(0, 6_000), DebtMath.receiptOf(ana, part, emptyList(), part[1], d1.plusDays(5)))
    }

    /**
     * ERR-098: no mesmo dia, vale a ordem em que foi anotado (emprestar e depois receber, receber e depois emprestar,
     * perdoar e depois receber, receber e depois corrigir o saldo para cima); o que veio junto do mesmo extrato (a mesma
     * hora), primeiro o que aumenta o saldo. Um recebimento anotado depois, com data de antes, refaz a conta sozinho; e
     * um agendado ainda não conta.
     */
    @Test fun osJurosSaoOsDoMomentoDoRecebimento() {
        val day = LocalDate.of(2026, 12, 5)
        // Emprestei e, mais tarde no mesmo dia, voltaram R$ 120.
        assertEquals(2_000L, infoOf(listOf(lend(1, 10_000, day), back(2, 12_000, day)), day).interest)
        // O mesmo extrato trouxe a saída e a volta (a mesma hora, a volta primeiro no arquivo), e a Ana já devia R$ 30:
        // primeiro o que aumenta (devia R$ 130, voltaram R$ 120: faltam R$ 10, sem juros).
        val batch = infoOf(
            listOf(back(1, 12_000, day, at = 7).copy(importKey = "a1|ofx.id:2"), lend(2, 10_000, day, at = 7).copy(importKey = "a1|ofx.id:1")),
            day, d = ana.copy(initialBalance = 3_000),
        )
        assertEquals(0L, batch.interest)
        assertEquals(1_000L, batch.remaining)
        // Anotados à mão no mesmo instante (a mesma hora): vale a ordem de gravação.
        val sameMs = infoOf(listOf(lend(1, 10_000, day, at = 7), back(2, 12_000, day, at = 7), lend(3, 5_000, day, at = 7)), day)
        assertEquals(5_000L, sameMs.remaining)
        assertEquals(2_000L, sameMs.interest)
        // Corrigi para R$ 70 ("Atualizar saldo") e depois voltaram R$ 80: R$ 10 de juros.
        val forgive = infoOf(listOf(back(2, 8_000, day, at = 2)), day, listOf(adj(1, -3_000, day, at = 1)), ana.copy(initialBalance = 10_000))
        assertEquals(1_000L, forgive.interest)
        assertEquals(0L, forgive.remaining)
        // Voltaram R$ 80 e depois perdoei o resto: zero, sem juros.
        val rest = infoOf(listOf(back(2, 8_000, day, at = 1)), day, listOf(adj(1, -2_000, day, at = 2)), ana.copy(initialBalance = 10_000))
        assertEquals(0L, rest.interest)
        assertTrue(rest.isPaidOff)
        // Voltaram R$ 120 dos R$ 100 e depois corrigi para "ainda falta R$ 30": R$ 30, e os R$ 20 continuam juros.
        val up = infoOf(listOf(lend(1, 10_000, day), back(2, 12_000, day)), day, listOf(adj(1, 3_000, day, at = 3)))
        assertEquals(3_000L, up.remaining)
        assertEquals(2_000L, up.interest)
        // O recebimento de R$ 120 no dia 10 e, anotado depois, um de R$ 30 no dia 5: no dia 10 faltavam R$ 70.
        val late = listOf(lend(1, 10_000, LocalDate.of(2026, 12, 1)), back(2, 12_000, LocalDate.of(2026, 12, 10)), back(3, 3_000, day))
        val t = DebtMath.receivableTimeline(ana, late, emptyList())
        assertEquals(mapOf(2L to 5_000L), t.interestOf)
        assertEquals(0L, t.balance)
        // Recebido no dia 5 e emprestado de novo no dia 10 (anotado antes): os juros continuam os do dia 5.
        val again = listOf(lend(1, 10_000, LocalDate.of(2026, 12, 1)), lend(2, 5_000, LocalDate.of(2026, 12, 10)), back(3, 12_000, day))
        assertEquals(2_000L, infoOf(again, LocalDate.of(2026, 12, 15)).interest)
        assertEquals(5_000L, infoOf(again, LocalDate.of(2026, 12, 15)).remaining)
        // Um recebimento agendado (depois de hoje) ainda não conta, nem os juros dele.
        val ahead = infoOf(listOf(lend(1, 10_000, LocalDate.of(2026, 12, 1)), back(2, 12_000, LocalDate.of(2026, 12, 20))), LocalDate.of(2026, 12, 15))
        assertEquals(10_000L, ahead.remaining)
        assertEquals(0L, ahead.interest)
    }

    /**
     * ERR-098: o que volta quando a pessoa não devia nada (o crédito do extrato tem data de antes do empréstimo anotado,
     * ou foi importado antes de o empréstimo ser anotado no mesmo dia) espera o empréstimo seguinte: paga esse empréstimo,
     * e o que sobrar no fim daquele dia são juros. Sem empréstimo nenhum, tudo o que voltou são juros.
     */
    @Test fun oQueVoltaSemNadaDevidoEsperaOEmprestimo() {
        // O crédito de R$ 120 do dia 3 e o "Emprestei" de R$ 100 anotado com o dia 10.
        val back3 = back(1, 12_000, LocalDate.of(2026, 12, 3))
        val l10 = lend(2, 10_000, LocalDate.of(2026, 12, 10))
        val i = infoOf(listOf(back3, l10), LocalDate.of(2026, 12, 15))
        assertEquals(0L, i.remaining)
        assertEquals(2_000L, i.interest)
        assertTrue(i.isPaidOff)
        assertEquals(DebtMath.ReceiptResult(2_000, 0), DebtMath.receiptOf(ana, listOf(back3, l10), emptyList(), back3, LocalDate.of(2026, 12, 15)))
        // E o empréstimo seguinte começa do zero.
        assertEquals(5_000L, infoOf(listOf(back3, l10, lend(3, 5_000, LocalDate.of(2026, 12, 12))), LocalDate.of(2026, 12, 15)).remaining)
        // No mesmo dia: o crédito importado (anotado antes) e dois empréstimos anotados depois, de R$ 60 e R$ 40.
        val day = LocalDate.of(2026, 12, 5)
        val two = infoOf(listOf(back(1, 12_000, day), lend(2, 6_000, day), lend(3, 4_000, day)), day)
        assertEquals(0L, two.remaining)
        assertEquals(2_000L, two.interest)
        // Uma parte do empréstimo: R$ 50 antes, R$ 100 emprestados depois: faltam R$ 50.
        val half = infoOf(listOf(back(1, 5_000, LocalDate.of(2026, 12, 3)), l10), LocalDate.of(2026, 12, 15))
        assertEquals(5_000L, half.remaining)
        assertEquals(0L, half.interest)
        // Voltou sem nada emprestado: são juros (e o saldo continua zero).
        val none = infoOf(listOf(back(1, 5_000, day)), day)
        assertEquals(0L, none.remaining)
        assertEquals(5_000L, none.interest)
    }

    /** ERR-098: em parcelas, os juros não pagam parcela nenhuma; e "Eu devo" continua com a conta de sempre. */
    @Test fun osJurosNaoPagamParcela() {
        val plan = ana.copy(initialBalance = 30_000, installmentAmount = 10_000, installmentCount = 3, dueDay = 10, startYm = 202612)
        // Uma parcela e um pedaço da segunda.
        val one = infoOf(listOf(back(1, 12_000, LocalDate.of(2026, 12, 10))), LocalDate.of(2026, 12, 15), d = plan)
        assertEquals(18_000L, one.remaining)
        assertEquals(1, one.installmentsPaid)
        assertEquals(8_000L, one.nextAmount)
        // Tudo e mais R$ 50 de uma vez: quitado, as três parcelas pagas, R$ 50 de juros.
        val all = infoOf(listOf(back(1, 35_000, LocalDate.of(2026, 12, 10))), LocalDate.of(2026, 12, 15), d = plan)
        assertTrue(all.isPaidOff)
        assertEquals(5_000L, all.interest)
        assertEquals(3, all.installmentsPaid)
        // "Eu devo": pagar a mais continua deixando o saldo abaixo de zero (a dívida está quitada), sem juros de quem recebe.
        val owe = Debt(id = 9, name = "Banco", color = 0, initialBalance = 10_000, startYm = 202612)
        val paid = DebtMath.info(owe, listOf(Tx(1, TxType.EXPENSE, 12_000, LocalDate.of(2026, 12, 5), "Banco", accountId = 1, debtId = 9)), emptyList(), LocalDate.of(2026, 12, 15))
        assertEquals(-2_000L, paid.outstanding)
        assertEquals(0L, paid.interest)
        assertTrue(paid.isPaidOff)
    }

    /**
     * ERR-099: em "Me devem" vale o centavo exato. Faltando R$ 0,49, a pessoa continua em aberto (no total "A receber", no
     * patrimônio, com o "Recebi"), e receber os R$ 0,49 zera e leva para os "Recebidos". Perdoar é só pelo ajuste que a
     * pessoa faz ("Atualizar saldo"). "Eu devo" continua com a folga de R$ 0,50 (a parcela do banco nem sempre fecha).
     */
    @Test fun meDevemValeOCentavoExato() {
        val d1 = LocalDate.of(2026, 12, 1)
        val today = LocalDate.of(2026, 12, 15)
        val left = listOf(lend(1, 10_000, d1), back(2, 9_951, d1.plusDays(4)))
        val i = infoOf(left, today)
        assertEquals(49L, i.remaining)
        assertFalse("R$ 0,49 continuam em aberto", i.isPaidOff)
        assertEquals(DebtState.FREE, i.state)
        assertEquals(49L, i.nextAmount)
        val l = ledger(left, today)
        assertEquals(listOf(1L), l.receivableOverview.open.map { it.debt.id })
        assertEquals(49L, l.totalReceivables)
        assertEquals(100_000L - 10_000 + 9_951 + 49, l.netWorth)

        val all = left + back(3, 49, today)
        val j = infoOf(all, today)
        assertEquals(0L, j.remaining)
        assertTrue(j.isPaidOff)
        assertEquals(0L, j.interest)
        assertTrue(ledger(all, today).receivableOverview.open.isEmpty())
        assertEquals(DebtMath.ReceiptResult(0, 0), DebtMath.receiptOf(ana, all, emptyList(), all.last(), today))

        // Perdoar os centavos é escolha da pessoa: um ajuste "Valor perdoado".
        val forgiven = infoOf(left, today, listOf(adj(1, -49, today, at = 99, note = "Valor perdoado")))
        assertTrue(forgiven.isPaidOff)
        assertEquals(0L, forgiven.interest)

        // Em parcelas: R$ 299,51 de R$ 300 em 3x deixa a última com R$ 0,49.
        val plan = ana.copy(initialBalance = 30_000, installmentAmount = 10_000, installmentCount = 3, dueDay = 10, startYm = 202612)
        val p = infoOf(listOf(back(1, 29_951, LocalDate.of(2026, 12, 10))), today, d = plan)
        assertFalse(p.isPaidOff)
        assertEquals(49L, p.remaining)
        assertEquals(1, p.installmentsLeft)
        assertEquals(49L, p.nextAmount)
        assertEquals(2, p.installmentsPaid)
        val pAll = infoOf(listOf(back(1, 29_951, LocalDate.of(2026, 12, 10)), back(2, 49, today)), today, d = plan)
        assertTrue(pAll.isPaidOff)
        assertEquals(3, pAll.installmentsPaid)

        // "Eu devo": faltando R$ 0,49, a dívida está quitada (folga do arredondamento); com R$ 0,51, continua aberta.
        assertEquals(0L, DebtMath.toleranceOf(DebtSide.OWED_TO_ME))
        assertEquals(DebtMath.TOLERANCE, DebtMath.toleranceOf(DebtSide.I_OWE))
        val owe = Debt(id = 9, name = "Banco", color = 0, initialBalance = 10_000, startYm = 202612)
        val oweInfo = DebtMath.info(owe, listOf(Tx(1, TxType.EXPENSE, 9_951, LocalDate.of(2026, 12, 5), "Banco", accountId = 1, debtId = 9)), emptyList(), today)
        assertTrue(oweInfo.isPaidOff)
        val oweOpen = DebtMath.info(owe, listOf(Tx(1, TxType.EXPENSE, 9_949, LocalDate.of(2026, 12, 5), "Banco", accountId = 1, debtId = 9)), emptyList(), today)
        assertFalse(oweOpen.isPaidOff)
    }
}
