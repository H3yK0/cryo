// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtAdjustment
import io.github.h3yk0.cryo.data.db.DebtKind
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.DebtInfo
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.notify.AlertKind
import io.github.h3yk0.cryo.notify.AlertPlanner
import io.github.h3yk0.cryo.notify.AlertSlot
import io.github.h3yk0.cryo.notify.AlertState
import io.github.h3yk0.cryo.notify.Alerts
import io.github.h3yk0.cryo.ui.components.Source
import io.github.h3yk0.cryo.ui.tx.TxDraft
import io.github.h3yk0.cryo.ui.tx.saveDraft
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/**
 * DAD-18 e RF-DIV-14 (2.0, LA3): "Me devem" no backup (versão 3, com o lado de cada dívida), na planilha e no aviso de
 * cobrar, que nunca mostra o nome nem o valor na tela de bloqueio.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReceivablesDataTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val today = LocalDate.of(2026, 12, 15)

    private val acc = Account(1, "Conta", initialBalance = 100_000, color = 0)
    private val ana = Debt(
        id = 7, name = "Ana", kind = DebtKind.PERSON, color = 0, initialBalance = 30_000, startYm = 202612,
        deadline = LocalDate.of(2026, 12, 20), remindDaysBefore = 0, side = DebtSide.OWED_TO_ME,
    )
    private val moto = Debt(id = 8, name = "Moto", color = 0, initialBalance = 100_000, installmentAmount = 10_000, installmentCount = 10, dueDay = 10, startYm = 202612)
    private val txs = listOf(
        Tx(1, TxType.LEND_OUT, 20_000, LocalDate.of(2026, 12, 2), "Para a Ana", accountId = 1, debtId = 7),
        Tx(2, TxType.LEND_IN, 5_000, LocalDate.of(2026, 12, 10), "Da Ana", accountId = 1, debtId = 7),
    )
    private val s = Snapshot(accounts = listOf(acc), debts = listOf(ana, moto), txs = txs)

    /** O backup novo é a versão 3: a 1.9 (que lê até a 2) recusa com "feito por uma versão mais nova", sem perder o lado. */
    @Test fun oBackupLevaOLadoDeCadaDivida() {
        val json = Backup.export(s, exportedAt = 1L)
        val root = JSONObject(json)
        assertEquals(3, Backup.VERSION)
        assertEquals(3, root.getInt("version"))
        val debts = root.getJSONArray("debts")
        val sides = (0 until debts.length()).associate { debts.getJSONObject(it).getLong("id") to debts.getJSONObject(it).getString("side") }
        assertEquals(mapOf(7L to "OWED_TO_ME", 8L to "I_OWE"), sides)
        val back = Backup.import(json).snapshot
        assertEquals(s.debts, back.debts)
        assertEquals(s.txs.toSet(), back.txs.toSet())
        assertEquals(Ledger(s, today).netWorth, Ledger(back, today).netWorth)
        assertEquals(45_000L, Ledger(back, today).totalReceivables)
    }

    /** Um backup da 1.9 (versão 2, sem o lado) abre com todas as dívidas em "Eu devo", como o banco depois da migração. */
    @Test fun oBackupDa19AbreComTudoEmEuDevo() {
        val root = JSONObject(Backup.export(s.copy(debts = listOf(moto), txs = emptyList()), exportedAt = 1L))
        root.put("version", 2)
        val debts = root.getJSONArray("debts")
        for (i in 0 until debts.length()) debts.getJSONObject(i).remove("side")
        val r = Backup.import(root.toString())
        assertEquals(2, r.version)
        assertEquals(DebtSide.I_OWE, r.snapshot.debts.single().side)
    }

    @Test fun aPlanilhaMostraOEmprestimoEAVolta() {
        val csv = Backup.csv(s, today)
        assertTrue(csv, csv.contains("2026-12-02;Emprestei;Para a Ana;;Conta;Ana;;;-200,00;;Ana"))
        assertTrue(csv, csv.contains("2026-12-10;Recebi de volta;Da Ana;;Conta;Conta;;;50,00;;Ana"))
    }

    /** RF-DIV-14: no dia combinado, com o lembrete ligado, o aviso da manhã; na tela de bloqueio, nem o nome nem o valor. */
    @Test fun oAvisoDeCobrarNaoMostraNadaNaTelaDeBloqueio() {
        ctx.getSharedPreferences("cryo_alerts", Context.MODE_PRIVATE).edit().clear().commit()
        shadowOf(ctx as android.app.Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        Alerts.createChannels(ctx)
        val state = AlertState(ctx)
        // Alguém que já usa o app há um tempo (um gasto de 20 dias atrás).
        val used = s.copy(txs = txs + Tx(3, TxType.EXPENSE, 1_000, LocalDate.of(2026, 11, 30), "Pão", accountId = 1))
        val day = LocalDate.of(2026, 12, 20)
        val a = AlertPlanner(Ledger(used, day), null, state).plan(AlertSlot.MORNING).single { it.kind == AlertKind.RECEIVABLE_DUE }
        assertEquals("Hoje é o dia combinado com Ana", a.title)
        assertEquals("receivables", a.open)
        assertTrue("cobrar não tem botão de pagar", a.actions.isEmpty())
        assertTrue(Alerts.post(ctx, a, state, record = false))
        val n = shadowOf(ctx.getSystemService(NotificationManager::class.java)).getNotification(Alerts.idOf(a))
        assertEquals(Notification.VISIBILITY_PRIVATE, n.visibility)
        val pub = n.publicVersion
        val pubText = "${pub.extras.getCharSequence(Notification.EXTRA_TITLE)} ${pub.extras.getCharSequence(Notification.EXTRA_TEXT)}"
        assertFalse(pubText, pubText.contains("Ana") || pubText.contains("450"))
        // Sem o lembrete ligado, nada.
        val off = used.copy(debts = listOf(ana.copy(remind = false), moto))
        assertTrue(AlertPlanner(Ledger(off, day), null, AlertState(ctx)).plan(AlertSlot.MORNING).none { it.kind == AlertKind.RECEIVABLE_DUE })
    }

    /* ---------------- ERR-098 e ERR-099 (auditoria do backup 6, o Goiaba e a Maçã, 05/12/2026) ---------------- */

    private val d1 = LocalDate.of(2026, 12, 1)

    /** Um banco de verdade só (o mesmo arquivo para o teste inteiro: cada cenário fica na sua conta). */
    private val container by lazy { AppContainer(ApplicationProvider.getApplicationContext()) }

    /** A conta [acc] (R$ 1.000) e a Ana, que pegou R$ 100 emprestados dela no dia 1. */
    private fun bank(acc: Long = 1): Pair<AppContainer, Long> = runBlocking {
        val c = container
        c.repo.saveAccount(Account(acc, "Conta $acc", initialBalance = 100_000, color = 0))
        val id = c.repo.createReceivable(
            Debt(name = "Ana", kind = DebtKind.PERSON, color = 0, initialBalance = 0, startYm = 202612, accountId = acc, remind = false, side = DebtSide.OWED_TO_ME),
            lent = 10_000, accountId = acc, date = d1,
        )
        c to id
    }

    private fun AppContainer.ledger() = Ledger(runBlocking { repo.loadOnce() }, today)
    private fun AppContainer.info(id: Long): DebtInfo = ledger().let { it.debtInfo(it.debt.getValue(id)) }
    private fun AppContainer.debt(id: Long) = runBlocking { repo.loadOnce() }.debts.single { it.id == id }
    private fun AppContainer.adjustments(id: Long): List<DebtAdjustment> = runBlocking { repo.loadOnce() }.debtAdjustments.filter { it.debtId == id }

    /** O formulário: "Recebi de volta" (ou "Emprestei") na conta [acc], como a pessoa salvaria. */
    private fun AppContainer.form(type: TxType, amount: Long, debtId: Long, date: LocalDate, acc: Long = 1) = runBlocking {
        saveDraft(TxDraft(type = type, amount = amount, description = "Ana", source = Source.Acc(acc), date = date, debtId = debtId), repo, ledger())
    }

    /**
     * ERR-098: devia R$ 100, voltaram R$ 120, emprestei mais R$ 50: pela folha "Recebi" e pelo formulário "Recebi de
     * volta", a mesma conta. O saldo zera com R$ 20 de juros (nada guardado à parte), a mensagem é a mesma, e o
     * empréstimo novo deixa R$ 50 a receber (antes, pelo formulário, R$ 30). A conta bancária anda o mesmo nos dois.
     */
    @Test fun oRecebidoAMaisPelosDoisCaminhos() {
        // A folha "Recebi".
        val (a, ana) = bank()
        val r = runBlocking { a.repo.receiveBack(a.debt(ana), 12_000, 1, d1.plusDays(4), today) }
        assertEquals(2_000L, r.interest)
        assertEquals(0L, r.left)
        assertEquals(1, r.undo.txs.size)
        assertTrue("nada guardado à parte", r.undo.adjustments.isEmpty() && a.adjustments(ana).isEmpty())
        assertEquals(0L, a.info(ana).remaining)
        assertEquals(2_000L, a.info(ana).interest)
        assertTrue(a.info(ana).isPaidOff)
        assertEquals(102_000L, a.ledger().balance(1))
        runBlocking { a.repo.lendMore(a.debt(ana), 5_000, 1, d1.plusDays(7)) }
        assertEquals(5_000L, a.info(ana).remaining)
        assertEquals(97_000L, a.ledger().balance(1))
        assertEquals(5_000L, a.ledger().totalReceivables)

        // O formulário "Recebi de volta", com outra Ana, na conta 2.
        val (b, bia) = bank(2)
        val saved = b.form(TxType.LEND_IN, 12_000, bia, d1.plusDays(4), acc = 2)
        assertEquals("a mesma mensagem da folha", "Tudo de volta. ${io.github.h3yk0.cryo.domain.Money.format(2_000)} a mais entrou como juros combinados.", saved.summary)
        assertEquals(0L, b.info(bia).remaining)
        assertEquals(2_000L, b.info(bia).interest)
        assertTrue(b.info(bia).isPaidOff)
        assertTrue(b.adjustments(bia).isEmpty())
        assertEquals(102_000L, b.ledger().balance(2))
        b.form(TxType.LEND_OUT, 5_000, bia, d1.plusDays(7), acc = 2)
        assertEquals("o empréstimo novo começa do zero", 5_000L, b.info(bia).remaining)
        assertEquals(97_000L, b.ledger().balance(2))
        assertEquals("as duas Anas devem o mesmo", 10_000L, b.ledger().totalReceivables)
        assertEquals("a conta 1 não mudou", 97_000L, b.ledger().balance(1))

        // Uma parte, pelos dois, na conta 3: R$ 40 de R$ 100 deixam R$ 60, sem juros, e a mensagem diz quanto voltou.
        val (p, pia) = bank(3)
        val part = runBlocking { p.repo.receiveBack(p.debt(pia), 4_000, 3, d1.plusDays(2), today) }
        assertEquals(io.github.h3yk0.cryo.data.FinanceRepository.Receipt(part.undo, 0, 6_000), part)
        assertEquals(6_000L, p.info(pia).remaining)
        val partForm = p.form(TxType.LEND_IN, 1_000, pia, d1.plusDays(3), acc = 3)
        assertEquals("${io.github.h3yk0.cryo.domain.Money.format(1_000)} de Ana de volta", partForm.summary)
        assertEquals(5_000L, p.info(pia).remaining)
        assertEquals(0L, p.info(pia).interest)
        assertEquals(95_000L, p.ledger().balance(3))
    }

    /**
     * ERR-098: o crédito que veio do extrato (uma receita comum) e a pessoa troca para "Recebi de volta" no formulário: o
     * mesmo lançamento muda (mesmo id, mesma chave de importação, nada duplicado), sai do "Entrou" do mês, e o que veio a
     * mais vira juros; a conta bancária não anda (o dinheiro já estava nela).
     */
    @Test fun oCreditoDoExtratoViraRecebiDeVolta() {
        val (c, ana) = bank()
        val ids = runBlocking {
            c.repo.importTxs(listOf(Tx(type = TxType.INCOME, amount = 12_000, date = d1.plusDays(4), description = "PIX ANA", accountId = 1, importKey = "a1|ofx.id:PIX42")))
        }
        val imported = runBlocking { c.repo.loadOnce() }.txs.single { it.id == ids.single() }
        val before = c.ledger()
        assertEquals(102_000L, before.balance(1))
        val dec = java.time.YearMonth.of(2026, 12)
        assertEquals(12_000L, before.monthSummary(dec).income)

        val d = TxDraft.fromTx(imported)
        d.type = TxType.LEND_IN
        d.debtId = ana
        val r = runBlocking { saveDraft(d, c.repo, before) }
        val after = runBlocking { c.repo.loadOnce() }
        assertEquals("nada duplicado", before.s.txs.size, after.txs.size)
        val tx = after.txs.single { it.id == imported.id }
        assertEquals(TxType.LEND_IN, tx.type)
        assertEquals(ana, tx.debtId)
        assertEquals("a chave do extrato continua (não importa de novo)", "a1|ofx.id:PIX42", tx.importKey)
        assertNull(tx.categoryId)
        val l = c.ledger()
        assertEquals(0L, l.debtInfo(l.debt.getValue(ana)).remaining)
        assertEquals(2_000L, l.debtInfo(l.debt.getValue(ana)).interest)
        assertEquals("o dinheiro já estava na conta", 102_000L, l.balance(1))
        assertEquals("voltar de um empréstimo não é renda", 0L, l.monthSummary(dec).income)
        assertEquals(12_000L, l.monthSummary(dec).returned)
        assertTrue(c.adjustments(ana).isEmpty())

        // O desfazer do formulário devolve a receita como era, e a Ana volta a dever R$ 100.
        runBlocking { r.undo() }
        val back = runBlocking { c.repo.loadOnce() }.txs.single { it.id == imported.id }
        assertEquals(imported, back)
        assertEquals(10_000L, c.info(ana).remaining)
        assertEquals(0L, c.info(ana).interest)
        assertEquals(12_000L, c.ledger().monthSummary(dec).income)

        // E a importação desfeita leva o "Recebi de volta" junto, sem deixar juros para trás.
        runBlocking { saveDraft(TxDraft.fromTx(back).also { it.type = TxType.LEND_IN; it.debtId = ana }, c.repo, c.ledger()) }
        assertEquals(2_000L, c.info(ana).interest)
        runBlocking { c.repo.undoImport(ids) }
        assertEquals(10_000L, c.info(ana).remaining)
        assertEquals(0L, c.info(ana).interest)
        assertEquals(90_000L, c.ledger().balance(1))
    }

    /**
     * ERR-098: editar, apagar ou desfazer o "Recebi" acerta os juros sozinho. Antes, a folha guardava os juros num ajuste à
     * parte: trocar os R$ 120 por R$ 80 no Extrato deixava a Ana devendo R$ 40 (eram R$ 20), e apagar o recebimento a
     * deixava devendo R$ 120 (eram R$ 100).
     */
    @Test fun editarApagarEDesfazerAcertamOsJuros() {
        val (c, ana) = bank()
        val r = runBlocking { c.repo.receiveBack(c.debt(ana), 12_000, 1, d1.plusDays(4), today) }
        val receipt = r.undo.txs.single()
        assertEquals(2_000L, c.info(ana).interest)

        // Editar no formulário: R$ 120 → R$ 80.
        val edit = TxDraft.fromTx(runBlocking { c.repo.loadOnce() }.txs.single { it.id == receipt.id })
        edit.amount = 8_000
        val saved = runBlocking { saveDraft(edit, c.repo, c.ledger()) }
        assertEquals(2_000L, c.info(ana).remaining)
        assertEquals(0L, c.info(ana).interest)
        assertFalse(c.info(ana).isPaidOff)
        assertEquals(98_000L, c.ledger().balance(1))
        // Desfazer a edição: volta aos R$ 120, com os R$ 20 de juros.
        runBlocking { saved.undo() }
        assertEquals(0L, c.info(ana).remaining)
        assertEquals(2_000L, c.info(ana).interest)

        // Apagar o recebimento no Extrato: a Ana volta a dever os R$ 100 de antes.
        runBlocking { c.repo.deleteTx(runBlocking { c.repo.loadOnce() }.txs.single { it.id == receipt.id }) }
        assertEquals(10_000L, c.info(ana).remaining)
        assertEquals(0L, c.info(ana).interest)
        assertEquals(90_000L, c.ledger().balance(1))

        // O "Desfazer" da folha: nada sobra (nem o recebimento, nem juros).
        val again = runBlocking { c.repo.receiveBack(c.debt(ana), 15_000, 1, d1.plusDays(5), today) }
        assertEquals(5_000L, again.interest)
        runBlocking { c.repo.undo(again.undo) }
        assertEquals(10_000L, c.info(ana).remaining)
        assertEquals(0L, c.info(ana).interest)
        assertEquals(90_000L, c.ledger().balance(1))
        assertTrue(c.adjustments(ana).isEmpty())
        assertTrue(runBlocking { c.repo.loadOnce() }.txs.none { it.debtId == ana && it.type == TxType.LEND_IN })
    }

    /**
     * ERR-098: tudo no mesmo dia, como a pessoa faria numa tarde: a Ana devia R$ 100, voltaram R$ 120 pela folha
     * "Recebi" e logo depois "Emprestei mais" R$ 50: R$ 50 a receber (no mesmo dia, vale a ordem em que foi anotado).
     * E o crédito do extrato importado antes de o empréstimo ser anotado (o mesmo dia): a volta espera o empréstimo e
     * os R$ 20 a mais são juros.
     */
    @Test fun noMesmoDiaValeAOrdemEmQueFoiAnotado() {
        val c = container
        runBlocking { c.repo.saveAccount(Account(1, "Conta", initialBalance = 100_000, color = 0)) }
        val ana = runBlocking {
            c.repo.createReceivable(
                Debt(name = "Ana", kind = DebtKind.PERSON, color = 0, initialBalance = 0, startYm = 202612, accountId = 1, remind = false, side = DebtSide.OWED_TO_ME),
                lent = 10_000, accountId = 1, date = today,
            )
        }
        val r = runBlocking { c.repo.receiveBack(c.debt(ana), 12_000, 1, today, today) }
        assertEquals(2_000L, r.interest)
        assertEquals(0L, r.left)
        runBlocking { c.repo.lendMore(c.debt(ana), 5_000, 1, today) }
        assertEquals(5_000L, c.info(ana).remaining)
        assertEquals(2_000L, c.info(ana).interest)
        // O mesmo pelo formulário, com a Bia (conta 2), também no mesmo dia.
        runBlocking { c.repo.saveAccount(Account(2, "Conta 2", initialBalance = 100_000, color = 0)) }
        val bia = runBlocking {
            c.repo.createReceivable(
                Debt(name = "Bia", kind = DebtKind.PERSON, color = 0, initialBalance = 0, startYm = 202612, accountId = 2, remind = false, side = DebtSide.OWED_TO_ME),
                lent = 10_000, accountId = 2, date = today,
            )
        }
        c.form(TxType.LEND_IN, 12_000, bia, today, acc = 2)
        c.form(TxType.LEND_OUT, 5_000, bia, today, acc = 2)
        assertEquals(5_000L, c.info(bia).remaining)
        assertEquals(2_000L, c.info(bia).interest)

        // O extrato da conta 3 (com o crédito de hoje) foi importado antes de o Caio ser anotado com "Emprestei agora".
        runBlocking { c.repo.saveAccount(Account(3, "Conta 3", initialBalance = 100_000, color = 0)) }
        val ids = runBlocking {
            c.repo.importTxs(listOf(Tx(type = TxType.INCOME, amount = 12_000, date = today, description = "PIX CAIO", accountId = 3, importKey = "a3|ofx.id:PIX7", createdAt = 1_000L)))
        }
        val caio = runBlocking {
            c.repo.createReceivable(
                Debt(name = "Caio", kind = DebtKind.PERSON, color = 0, initialBalance = 0, startYm = 202612, accountId = 3, remind = false, side = DebtSide.OWED_TO_ME),
                lent = 10_000, accountId = 3, date = today,
            )
        }
        val credit = runBlocking { c.repo.loadOnce() }.txs.single { it.id == ids.single() }
        val d = TxDraft.fromTx(credit)
        d.type = TxType.LEND_IN
        d.debtId = caio
        val saved = runBlocking { saveDraft(d, c.repo, c.ledger()) }
        assertEquals("Tudo de volta. ${io.github.h3yk0.cryo.domain.Money.format(2_000)} a mais entrou como juros combinados.", saved.summary)
        assertEquals(0L, c.info(caio).remaining)
        assertEquals(2_000L, c.info(caio).interest)
        assertTrue(c.info(caio).isPaidOff)
        assertEquals(102_000L, c.ledger().balance(3))
    }

    /**
     * ERR-099: faltando R$ 0,49, a Ana continua em aberto e pode receber; receber os R$ 0,49 zera e leva para os
     * "Recebidos", com a mensagem "Tudo de volta"; o desfazer devolve os R$ 0,49 em aberto.
     */
    @Test fun osCentavosContinuamEmAberto() {
        val (c, ana) = bank()
        runBlocking { c.repo.receiveBack(c.debt(ana), 9_951, 1, d1.plusDays(4), today) }
        assertEquals(49L, c.info(ana).remaining)
        assertFalse(c.info(ana).isPaidOff)
        assertEquals(listOf(ana), c.ledger().receivableOverview.open.map { it.debt.id })
        assertEquals(49L, c.ledger().totalReceivables)

        val last = runBlocking { c.repo.receiveBack(c.debt(ana), 49, 1, today, today) }
        assertEquals(0L, last.left)
        assertEquals(0L, last.interest)
        assertEquals("Tudo de volta! Foi para Recebidos.", io.github.h3yk0.cryo.ui.screens.receiptMessage(last.interest, last.left, 49, "Ana", future = false))
        assertTrue(c.info(ana).isPaidOff)
        assertTrue(c.ledger().receivableOverview.open.isEmpty())
        assertEquals(100_000L, c.ledger().balance(1))

        runBlocking { c.repo.undo(last.undo) }
        assertEquals(49L, c.info(ana).remaining)
        assertFalse(c.info(ana).isPaidOff)

        // Perdoar os centavos é só pelo ajuste da pessoa ("Atualizar saldo" para zero).
        runBlocking { c.repo.adjustDebt(c.debt(ana), -49, today, "Valor perdoado") }
        assertTrue(c.info(ana).isPaidOff)
        assertEquals(100_000L - 49, c.ledger().balance(1))
    }
}
