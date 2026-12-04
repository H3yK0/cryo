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
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.Source
import io.github.h3yk0.cryo.ui.components.noteStart
import io.github.h3yk0.cryo.ui.components.rememberLedger
import io.github.h3yk0.cryo.ui.screens.TransactionsScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import io.github.h3yk0.cryo.ui.tx.QuickConfirmSheet
import io.github.h3yk0.cryo.ui.tx.TxDraft
import io.github.h3yk0.cryo.ui.tx.TxEditorScreen
import io.github.h3yk0.cryo.ui.tx.TxForm
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * RF-LAN-11 e RF-EXT-13 (issue #12, LA9 da 1.9): a nota também no lançamento rápido, atrás de "Adicionar nota"; o
 * iconezinho e o começo dela na linha do Extrato; a nota inteira na tela do lançamento; e a busca do Extrato, que continua
 * achando o lançamento pela nota.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class NotesTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = midMonthDay()
    private var bank = 0L
    private var food = 0L

    /** O exemplo da issue #12: categoria de comida, descrição "Mercado" e, na nota, o shopping. */
    private val note = "Shopping Iguatemi, piso 2\nperto da escada rolante"

    @Before fun setUp() {
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            c.repo.ensureSeeded()
            bank = c.repo.saveAccount(Account(name = "Banco", initialBalance = 100_000, color = 0))
            food = c.repo.loadOnce().categories.filter { it.kind == CategoryKind.EXPENSE }.minBy { it.sortOrder }.id
        }
        rule.waitUntil(10_000) { c.repo.snapshot.value?.accounts?.any { it.id == bank } == true }
    }

    private fun save(vararg txs: Tx): List<Long> {
        val ids = runBlocking { txs.map { c.repo.saveTx(it) } }
        rule.waitUntil(10_000) { c.repo.snapshot.value?.txs?.map { it.id }?.containsAll(ids) == true }
        return ids
    }

    private fun show(content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides AppSettings(onboardingDone = true, dynamicColor = false, defaultAccountId = bank),
                    LocalNav provides navigator, LocalFixedToday provides day,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                        NavHost(nav, startDestination = "tela") { composable("tela") { content() } }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun waitText(t: String) = rule.waitUntil(10_000) { rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty() }

    private fun noteField() = rule.onNode(hasSetTextAction() and hasText(Res.s(R.string.tx_nota_opcional)))

    /** RF-LAN-11: na folha do lançamento rápido, a nota fica atrás de "Adicionar nota", abre com o cursor nela e é salva. */
    @Test fun aNotaNoLancamentoRapido() {
        var saved = false
        show {
            val l = rememberLedger() ?: return@show
            val d = remember { TxDraft(type = TxType.EXPENSE, amount = 8_990, description = "Mercado", categoryId = food, source = Source.Acc(bank), date = day) }
            QuickConfirmSheet(d, l, onDismiss = {}, onSaved = { saved = true })
        }
        waitText(Res.s(R.string.tx_adicionar_nota))
        // A folha continua curta para quem não usa a nota: só o botão, sem o campo.
        assertTrue(rule.onAllNodesWithText(Res.s(R.string.tx_nota_opcional)).fetchSemanticsNodes().isEmpty())

        rule.onNodeWithText(Res.s(R.string.tx_adicionar_nota)).performScrollTo().performClick()
        waitText(Res.s(R.string.tx_nota_opcional))
        noteField().assertIsFocused()
        assertTrue(rule.onAllNodesWithText(Res.s(R.string.tx_adicionar_nota)).fetchSemanticsNodes().isEmpty())
        noteField().performTextInput("$note  ")
        rule.waitForIdle()
        noteField().performScrollTo()
        captureScreenRoboImage("screenshots/151_nota_lancamento_rapido.png")

        rule.onNodeWithText(Res.s(R.string.wallet_salvar)).performScrollTo().performClick()
        rule.waitUntil(10_000) { c.repo.snapshot.value?.txs?.any { it.description == "Mercado" } == true }
        assertTrue(saved)
        val t = c.repo.snapshot.value!!.txs.single { it.description == "Mercado" }
        assertEquals("a nota é salva sem os espaços das pontas", note, t.note)
        assertEquals(food, t.categoryId)
    }

    /** RF-LAN-11: quando o rascunho já tem nota, a folha mostra o campo direto (nada fica escondido atrás do botão). */
    @Test fun oRascunhoComNotaMostraOCampo() {
        show {
            val l = rememberLedger() ?: return@show
            val d = remember { TxDraft(type = TxType.EXPENSE, amount = 1_500, description = "Padaria", source = Source.Acc(bank), date = day, note = "pão de queijo") }
            TxForm(d, l, compact = true)
        }
        waitText("pão de queijo")
        assertTrue(rule.onAllNodesWithText(Res.s(R.string.tx_adicionar_nota)).fetchSemanticsNodes().isEmpty())
    }

    /** RF-EXT-13: a linha do Extrato mostra as duas coisas, o iconezinho de nota e o começo dela; a busca acha pela nota. */
    @Test fun aNotaNaLinhaDoExtrato() {
        save(
            Tx(type = TxType.EXPENSE, amount = 8_990, date = day, accountId = bank, description = "Mercado", categoryId = food, note = note),
            Tx(type = TxType.EXPENSE, amount = 1_500, date = day, accountId = bank, description = "Padaria", categoryId = food),
        )
        show { TransactionsScreen(null) }
        waitText("Padaria")
        // O começo da nota numa linha só (as quebras viram espaço); o ícone com o nome "Nota" para o leitor de tela.
        waitText("Shopping Iguatemi, piso 2 perto da escada rolante")
        assertEquals("só o lançamento com nota ganha o ícone", 1, rule.onAllNodesWithContentDescription(Res.s(R.string.tx_nota)).fetchSemanticsNodes().size)
        captureScreenRoboImage("screenshots/152_nota_no_extrato.png")

        // A busca do Extrato continua olhando a nota (RF-EXT-07).
        rule.onNodeWithContentDescription(Res.s(R.string.txs_buscar)).performClick()
        rule.onNode(hasSetTextAction()).performTextInput("escada")
        rule.waitUntil(10_000) { rule.onAllNodesWithText("Padaria").fetchSemanticsNodes().isEmpty() }
        assertTrue(rule.onAllNodesWithText("Mercado").fetchSemanticsNodes().isNotEmpty())
    }

    /** RF-LAN-11 (d): a tela do lançamento mostra a nota inteira, com o nome novo do campo. */
    @Test fun aNotaInteiraNaTelaDoLancamento() {
        val long = note + "\n" + "comprei as frutas da semana e o presente da Ana, que faz aniversário no sábado"
        val (id) = save(Tx(type = TxType.EXPENSE, amount = 8_990, date = day, accountId = bank, description = "Mercado", categoryId = food, note = long))
        show { TxEditorScreen(id, TxType.EXPENSE, null, null) {} }
        waitText(Res.s(R.string.tx_nota_opcional))
        noteField().assertExists()
        rule.onNode(hasSetTextAction() and hasText(long)).assertExists()
    }

    /** RF-EXT-13: o começo da nota junta as linhas e os espaços seguidos (inclusive os separadores incomuns, ERR-069). */
    @Test fun oComecoDaNota() {
        assertEquals("a b c d", noteStart("  a\n\nb c  d  "))
        assertEquals("", noteStart(" \n "))
    }
}
