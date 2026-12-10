// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.BillEditorScreen
import io.github.h3yk0.cryo.ui.screens.CardDetailScreen
import io.github.h3yk0.cryo.ui.screens.CardEditorScreen
import io.github.h3yk0.cryo.ui.screens.DebtDetailScreen
import io.github.h3yk0.cryo.ui.screens.TransactionsScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/**
 * ERR-111 (RF-CON-06 e RF-CON-04): conta arquivada some das listas e das escolhas, então nunca pode vir escolhida nem
 * pagar nada sozinha. A pessoa trocou de banco: arquivou a conta antiga, que ainda era a que paga o cartão e a da conta
 * fixa. As escolhas só mostram as contas à vista, então a antiga vinha marcada sem a pessoa ver nenhuma marcada, e o
 * dinheiro saía de uma conta escondida: o saldo à vista não mudava e o patrimônio subia o valor pago.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class ArchivedAccountTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = LocalDate.of(2026, 11, 20)
    private val old = Account(1, "Banco Antigo", initialBalance = 100_000, color = 0, archived = true)
    private val main = Account(2, "Banco Novo", initialBalance = 200_000, color = 0)

    /** Fecha dia 3 e vence dia 10: a compra de 15/11 está na fatura de dezembro, ainda aberta em 20/11. */
    private val card = CreditCard(1, "Roxinho", limitAmount = 500_000, closingDay = 3, dueDay = 10, color = 0, payAccountId = 1)
    private val bill = Bill(1, "Academia", 12_000, dueDay = 28, startYm = 202611, accountId = 1)
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 2, dynamicColor = false)

    @Before fun setUp() {
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            c.repo.eraseAll()
            c.repo.replaceAll(
                Snapshot(
                    accounts = listOf(old, main), cards = listOf(card), bills = listOf(bill),
                    txs = listOf(Tx(1, TxType.EXPENSE, 30_000, LocalDate.of(2026, 11, 15), "Loja", cardId = 1, invoiceYm = 202612)),
                ),
            )
        }
        rule.waitUntil(10_000) { c.repo.snapshot.value?.bills?.size == 1 }
    }

    private fun show(st: AppSettings = settings, content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides st, LocalNav provides navigator, LocalFixedToday provides day) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                        NavHost(nav, startDestination = "tela") { composable("tela") { content() } }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun waitText(t: String) = rule.waitUntil(10_000) { rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty() }
    private fun selected(name: String) = rule.onAllNodes(hasText(name) and isSelected()).fetchSemanticsNodes().isNotEmpty()
    private fun txs() = c.repo.snapshot.value!!.txs

    /** A regra pura: a conta só paga se está à vista; sem a preferida, a principal; sem as duas, a primeira corrente. */
    @Test fun aContaQuePagaNuncaEArquivada() {
        val savings = Account(3, "Poupança", type = AccountType.SAVINGS, color = 0)
        val l = Ledger(Snapshot(accounts = listOf(old, savings, main)), day)
        assertNull(l.activeAccount(1))
        assertNull("a que não existe mais também não", l.activeAccount(99))
        assertEquals(2L, l.activeAccount(2))
        assertEquals("a da conta fixa, se está à vista", 3L, l.payingAccount(3, 2))
        assertEquals("a principal, no lugar da arquivada", 2L, l.payingAccount(1, 2))
        assertEquals("a primeira corrente, sem a principal", 2L, l.payingAccount(1, 1))
        assertEquals(3L, Ledger(Snapshot(accounts = listOf(old, savings)), day).payingAccount(1, 1))
        assertNull("sem conta à vista, nenhuma", Ledger(Snapshot(accounts = listOf(old)), day).payingAccount(1, 1))
    }

    /**
     * "Pagar fatura" com a conta do cartão arquivada: a folha vem com a principal marcada (a antiga nem aparece entre as
     * escolhas) e o pagamento sai dela. Antes vinha com a antiga escolhida, invisível, e o pagamento saía dela.
     */
    @Test fun pagarFaturaComAContaDoCartaoArquivada() {
        show { CardDetailScreen(card.id) }
        waitText(Res.s(R.string.wallet_pagar_fatura))
        rule.onNodeWithText(Res.s(R.string.wallet_pagar_fatura)).performClick()
        waitText(Res.s(R.string.wallet_confirmar_pagamento))
        assertTrue("a principal vem marcada", selected(main.name))
        assertTrue("a conta arquivada não é uma escolha", rule.onAllNodesWithText(old.name).fetchSemanticsNodes().isEmpty())
        rule.onNodeWithText(Res.s(R.string.wallet_confirmar_pagamento)).performScrollTo().performClick()
        rule.waitUntil(10_000) { txs().any { it.type == TxType.CARD_PAYMENT } }
        val pay = txs().single { it.type == TxType.CARD_PAYMENT }
        assertEquals(30_000L, pay.amount)
        assertEquals("o pagamento sai da conta à vista", main.id, pay.accountId)
        // O saldo à vista mostra o pagamento.
        assertEquals(200_000L - 30_000L, Ledger(c.repo.snapshot.value!!, day).totalBalance)
    }

    /** "Paguei" nas Previstas do Extrato (sem folha): a conta fixa da conta arquivada é paga pela principal. */
    @Test fun pagueiNoExtratoComAContaDaContaFixaArquivada() {
        show { TransactionsScreen(null) }
        waitText(Res.s(R.string.txs_previstas))
        rule.onNodeWithText(Res.s(R.string.txs_previstas)).performScrollTo().performClick()
        waitText(bill.name)
        rule.onNodeWithText(Res.s(R.string.debt_paguei)).performScrollTo().performClick()
        rule.waitUntil(10_000) { txs().any { it.billId == bill.id } }
        assertEquals("a conta fixa paga pela principal", main.id, txs().single { it.billId == bill.id }.accountId)
    }

    /**
     * Editar a conta fixa e o cartão da conta arquivada: a conta à vista vem marcada, e salvar grava ela (antes a antiga
     * continuava gravada sem a pessoa ver nenhuma marcada).
     */
    @Test fun editarContaFixaDaContaArquivada() {
        show { BillEditorScreen(bill.id, CategoryKind.EXPENSE) }
        waitText(bill.name)
        assertTrue("a conta à vista vem marcada", selected(main.name))
        rule.onNodeWithText(Res.s(R.string.wallet_salvar)).performClick()
        rule.waitUntil(10_000) { c.repo.snapshot.value!!.bills.single().accountId == main.id }
    }

    /**
     * "Pagar parcela" da dívida da conta arquivada, com a principal também arquivada (a pessoa arquivou a antiga sem trocar
     * a principal): a folha da dívida não conferia a principal e vinha com ela escolhida, escondida. Agora vem a primeira
     * conta à vista, marcada, e o pagamento sai dela.
     */
    @Test fun pagarParcelaComAsContasDaDividaArquivadas() {
        val debt = Debt(
            1, "Empréstimo", color = 0, initialBalance = 250_000, installmentAmount = 50_000, installmentCount = 5, dueDay = 5,
            startYm = 202612, accountId = old.id,
        )
        runBlocking { c.repo.saveDebt(debt) }
        rule.waitUntil(10_000) { c.repo.snapshot.value!!.debts.size == 1 }
        show(settings.copy(defaultAccountId = old.id)) { DebtDetailScreen(debt.id) }
        waitText(Res.s(R.string.debt_pagar_parcela))
        rule.onNodeWithText(Res.s(R.string.debt_pagar_parcela)).performScrollTo().performClick()
        waitText(Res.s(R.string.debt_registrar_pagamento))
        assertTrue("a conta à vista vem marcada", selected(main.name))
        rule.onNodeWithText(Res.s(R.string.debt_registrar_pagamento)).performScrollTo().performClick()
        rule.waitUntil(10_000) { txs().any { it.debtId == debt.id } }
        assertEquals("a parcela sai da conta à vista", main.id, txs().single { it.debtId == debt.id }.accountId)
    }

    @Test fun editarCartaoDaContaArquivada() {
        show { CardEditorScreen(card.id, null) }
        waitText(card.name)
        assertTrue("a conta à vista vem marcada", selected(main.name))
        rule.onNodeWithText(Res.s(R.string.wallet_salvar)).performClick()
        rule.waitUntil(10_000) { c.repo.snapshot.value!!.cards.single().payAccountId == main.id }
    }
}
