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
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.AccountDetailScreen
import io.github.h3yk0.cryo.ui.screens.AccountEditorScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * RF-CON-10 (LA14 da 1.9, ERR-081) nas telas: o extrato da carteira mostra o que faltou; Editar conta não oferece saldo
 * negativo para a carteira e corrige o saldo pelo saldo inicial ou, quando nenhum chega lá, com a saída "Ajuste do saldo"
 * de hoje, avisada antes de salvar.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class CashWalletFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    // Os lançamentos ficam no mês de "hoje" (do dia 15 em diante): o extrato da conta mostra o mês.
    private val day = midMonthDay()
    private lateinit var c: AppContainer
    private var walletId = 0L

    /** Carteira com 0: gasto de 50 (fica em 0, faltaram 50), saque de 100 e gasto de 30. Hoje ela tem 70. */
    private fun seed() {
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            val bank = c.repo.saveAccount(Account(name = "Banco", initialBalance = 100_000, color = 0))
            walletId = c.repo.saveAccount(Account(name = "Carteira", type = AccountType.CASH, initialBalance = 0, color = 0, sortOrder = 1))
            c.repo.saveTx(Tx(type = TxType.EXPENSE, amount = 5_000, date = day.minusDays(3), accountId = walletId, description = "Feira"))
            c.repo.saveTx(Tx(type = TxType.TRANSFER, amount = 10_000, date = day.minusDays(2), accountId = bank, toAccountId = walletId))
            c.repo.saveTx(Tx(type = TxType.EXPENSE, amount = 3_000, date = day.minusDays(1), accountId = walletId, description = "Padaria"))
        }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) == 3 }
        assertEquals(7_000L, ledger().balance(walletId))
    }

    private fun ledger() = Ledger(c.repo.snapshot.value!!, day)

    private fun show(content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides AppSettings(onboardingDone = true, dynamicColor = false),
                    LocalNav provides navigator, LocalFixedToday provides day,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                        NavHost(nav, startDestination = "tela") { composable("tela") { content() } }
                    }
                }
            }
        }
    }

    private fun exists(text: String) = rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    private fun typeBalance(cents: Long) {
        rule.onNode(hasSetTextAction() and hasContentDescription(Res.s(R.string.wallet_saldo) + ":", substring = true))
            .performTextReplacement(cents.toString())
    }

    @Test fun extratoDaCarteiraMostraOQueFaltou() {
        seed()
        show { AccountDetailScreen(walletId) }
        val missing = Res.s(R.string.acc_cash_missing, Money.format(5_000))
        rule.waitUntil(10_000) { exists(missing) }
        // Depois do gasto que passou do dinheiro anotado, a carteira fica em zero, nunca no negativo.
        assertTrue(exists(Res.s(R.string.acc_balance_after, Money.format(0))))
        assertTrue(exists(Res.s(R.string.acc_balance_after, Money.format(7_000))))
        assertTrue("nenhum saldo negativo na carteira", !exists(Res.s(R.string.acc_balance_after, Money.format(-5_000))))
    }

    @Test fun corrigirOSaldoAnotaOAjuste() {
        seed()
        show { AccountEditorScreen(walletId) }
        rule.waitUntil(10_000) { exists(Res.s(R.string.wallet_cash_rule)) }
        // A carteira não tem a escolha de saldo negativo.
        assertTrue(!exists(Res.s(R.string.wallet_saldo_esta_negativo)))
        // 60 não dá para alcançar pelo saldo inicial (o saque de 100 veio depois de a carteira esvaziar): o Cryo avisa
        // antes de salvar que anota hoje uma saída de 10.
        typeBalance(6_000)
        val note = Res.s(R.string.wallet_cash_adjust_note, Money.format(6_000), Money.format(1_000))
        rule.waitUntil(10_000) { exists(note) }
        rule.onNodeWithText(Res.s(R.string.wallet_salvar)).performClick()
        val name = Res.s(R.string.wallet_cash_adjust_name)
        rule.waitUntil(10_000) { c.repo.snapshot.value?.txs?.any { it.description == name } == true }
        val adjust = c.repo.snapshot.value!!.txs.single { it.description == name }
        assertEquals(TxType.EXPENSE, adjust.type)
        assertEquals(1_000L, adjust.amount)
        assertEquals(day, adjust.date)
        assertEquals(walletId, adjust.accountId)
        assertEquals(0L, c.repo.snapshot.value!!.accounts.single { it.id == walletId }.initialBalance)
        assertEquals(6_000L, ledger().balance(walletId))
    }

    @Test fun corrigirOSaldoPeloSaldoInicial() {
        seed()
        show { AccountEditorScreen(walletId) }
        rule.waitUntil(10_000) { exists(Res.s(R.string.wallet_cash_rule)) }
        // 100 dá para alcançar: só o saldo inicial muda (80 − 50 + 100 − 30), sem lançamento novo e sem aviso.
        typeBalance(10_000)
        rule.waitForIdle()
        assertTrue(!exists(Res.s(R.string.wallet_cash_adjust_note, Money.format(10_000), Money.format(0))))
        rule.onNodeWithText(Res.s(R.string.wallet_salvar)).performClick()
        rule.waitUntil(10_000) { c.repo.snapshot.value?.accounts?.single { it.id == walletId }?.initialBalance == 8_000L }
        assertEquals(3, c.repo.snapshot.value!!.txs.size)
        assertEquals(10_000L, ledger().balance(walletId))
    }
}
