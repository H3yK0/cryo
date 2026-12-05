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
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtKind
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.DebtInfo
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.CryoRoot
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.DebtDetailScreen
import io.github.h3yk0.cryo.ui.screens.DebtEditorScreen
import io.github.h3yk0.cryo.ui.screens.PlanScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import io.github.h3yk0.cryo.ui.tx.TxEditorScreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * RF-DIV-10 a 13 (2.0, LA3): "Me devem" usado como uma pessoa usaria. O "Eu devo | Me devem" no alto de Planejar ›
 * Dívidas; anotar quem me deve emprestando agora (o Cryo lança a saída na conta, um "Emprestei", nunca um gasto) ou de
 * antes (nenhuma conta muda), em parcelas divididas sozinhas; "Recebi" com o desfazer, e o que passa do que falta virando
 * "Juros combinados"; "Emprestei mais" e "Atualizar saldo" (perdoar o resto); a linha "A receber" do patrimônio, que abre
 * "Me devem"; e a saída comum que vira "Emprestei" no formulário. Imagens 170 a 174.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class ReceivablesFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = midMonthDay()
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)
    private val messages = mutableListOf<UiMessage>()
    private var collecting: Job? = null

    @Before fun setUp() {
        io.github.h3yk0.cryo.domain.engine.EngineRunner.inline = true
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            c.settings.clear()
            seed(c, day)
        }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
        collecting = c.appScope.launch { c.messages.collect { m -> synchronized(messages) { messages += m } } }
        ShadowLooper.idleMainLooper()
    }

    @After fun tearDown() {
        collecting?.cancel()
    }

    private fun show(content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides settings,
                    LocalNav provides navigator, LocalFixedToday provides day,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { content() }
                }
            }
        }
        rule.waitForIdle()
    }

    /** O app inteiro (com a barra de abas e a navegação de verdade). */
    private fun app() {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides settings, LocalFixedToday provides day) {
                    CryoRoot(null)
                }
            }
        }
        rule.waitForIdle()
        waitText("Saldo em contas")
    }

    private fun waitText(t: String) = rule.waitUntil(15_000) {
        ShadowLooper.idleMainLooper()
        rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    private fun snapshot(): Snapshot = runBlocking { c.repo.loadOnce() }
    private fun ledger() = Ledger(snapshot(), day)
    private fun info(id: Long): DebtInfo = ledger().let { l -> l.debtInfo(l.debt.getValue(id)) }
    private fun person(name: String) = snapshot().debts.single { it.name == name && it.side == DebtSide.OWED_TO_ME }

    /** O campo de valor pelo rótulo (o nome dele para o leitor de tela começa pelo rótulo). */
    private fun amountField(label: String) = rule.onNode(hasSetTextAction() and hasContentDescription("$label:", substring = true))

    private fun amountShown(label: String, cents: Long) = rule.waitUntil(5_000) {
        rule.onAllNodes(hasContentDescription("$label: ${Money.format(cents)}", substring = true)).fetchSemanticsNodes().isNotEmpty()
    }

    /** A mensagem que chegou depois das [before] primeiras. */
    private fun messageAfter(before: Int): UiMessage {
        rule.waitUntil(8_000) { ShadowLooper.idleMainLooper(); synchronized(messages) { messages.size > before } }
        return synchronized(messages) { messages[before] }
    }

    private fun messageCount() = synchronized(messages) { messages.size }

    /** O "Recebi" do bloco de uma pessoa na lista (cada bloco tem o seu). */
    private fun receiveOf(name: String) = rule.onNode(hasText(Res_recebi) and hasClickAction() and hasAnyAncestor(hasText(name)))

    /**
     * A Ana pegou R$ 500 emprestados agora (saíram da conta principal, há 5 dias); o Bruno te deve R$ 600 de antes, em 4
     * parcelas de R$ 150 a partir do mês que vem.
     */
    private fun seedPeople(): Pair<Long, Long> = runBlocking {
        val ana = c.repo.createReceivable(
            Debt(
                name = "Ana", kind = DebtKind.PERSON, color = Palette.pick(5), initialBalance = 0, startYm = day.ym().key(),
                accountId = 1, side = DebtSide.OWED_TO_ME,
            ),
            lent = 50_000, accountId = 1, date = day.minusDays(5),
        )
        val bruno = c.repo.createReceivable(
            Debt(
                name = "Bruno", kind = DebtKind.PERSON, color = Palette.pick(8), initialBalance = 60_000, installmentAmount = 15_000,
                installmentCount = 4, dueDay = 10, startYm = day.ym().plusMonths(1).key(), accountId = 1, side = DebtSide.OWED_TO_ME,
            ),
            lent = 0, accountId = null, date = day,
        )
        rule.waitUntil(5_000) { (c.repo.snapshot.value?.debts?.count { it.side == DebtSide.OWED_TO_ME } ?: 0) == 2 }
        ana to bruno
    }

    /** RF-DIV-10: o "Eu devo | Me devem" no alto de Dívidas; sem ninguém, "Me devem" explica e convida a anotar. */
    @Test fun euDevoEMeDevem() {
        show { PlanScreen(4) }
        waitText("Você deve")
        rule.onNode(hasText("Eu devo") and isSelectable()).assertIsSelected()
        rule.onNode(hasText("Me devem") and isSelectable()).performClick()
        waitText("Emprestou dinheiro para alguém?")
        rule.onNode(hasText("Me devem") and isSelectable()).assertIsSelected()
        assertTrue(rule.onAllNodesWithText("Anotar quem me deve").fetchSemanticsNodes().isNotEmpty())
        rule.onNode(hasText("Eu devo") and isSelectable()).performClick()
        waitText("Você deve")
    }

    /**
     * RF-DIV-11 e 13: "Emprestei agora" lança a saída na conta escolhida, como "Emprestei" ligado a quem deve; o que saiu
     * acompanha o que te devem até a pessoa mexer; o patrimônio não muda (o dinheiro só trocou de lugar) e nada entra nos
     * gastos do mês. Imagem 171.
     */
    @Config(qualifiers = "+w393dp-h1400dp-xxhdpi")
    @Test fun anotarEmprestandoAgora() {
        val before = ledger()
        show { DebtEditorScreen(null, owed = true) }
        waitText("Quem te deve")
        rule.onNode(hasSetTextAction() and hasText("Quem te deve")).performTextInput("Ana")
        amountField("Falta receber").performTextReplacement("50000")
        amountShown("Quanto saiu da conta", 50_000)
        rule.onNode(hasText("Emprestei agora") and isSelectable()).assertIsSelected()
        waitText("O Cryo lança a saída na conta")
        captureScreenRoboImage("screenshots/171_me_devem_cadastro.png")

        val n = messageCount()
        rule.onNodeWithText("Salvar").performClick()
        rule.waitUntil(8_000) { snapshot().debts.any { it.name == "Ana" } }
        val l = ledger()
        val ana = person("Ana")
        assertEquals(DebtKind.PERSON, ana.kind)
        val out = l.s.txs.single { it.debtId == ana.id }
        assertEquals(TxType.LEND_OUT, out.type)
        assertEquals(50_000L, out.amount)
        assertEquals(1L, out.accountId)
        assertEquals(day, out.date)
        assertEquals(50_000L, l.debtInfo(ana).remaining)
        assertEquals(50_000L, l.totalReceivables)
        assertEquals(before.balance(1) - 50_000, l.balance(1))
        assertEquals("o dinheiro só trocou de lugar", before.netWorth, l.netWorth)
        assertEquals("emprestar não é gasto", before.monthSummary(day.ym()).expense, l.monthSummary(day.ym()).expense)
        assertEquals("Anotado em Me devem", messageAfter(n).text)
    }

    /** RF-DIV-11: "É de antes" só anota o saldo (nenhuma conta muda); em parcelas, o Cryo divide o que te devem (1.000 em 10x = 100). */
    @Config(qualifiers = "+w393dp-h1400dp-xxhdpi")
    @Test fun deAntesEmParcelas() {
        val before = ledger()
        show { DebtEditorScreen(null, owed = true) }
        waitText("Quem te deve")
        rule.onNode(hasSetTextAction() and hasText("Quem te deve")).performTextInput("Bruno")
        amountField("Falta receber").performTextReplacement("100000")
        rule.onNode(hasText("É de antes") and isSelectable()).performClick()
        waitText("Só o saldo: nenhuma conta muda.")
        assertTrue("sem a conta de saída", rule.onAllNodesWithText("Quanto saiu da conta").fetchSemanticsNodes().isEmpty())
        rule.onNode(hasText("Parcelas fixas") and isSelectable()).performScrollTo().performClick()
        amountShown("Parcela", 10_000)
        rule.onNodeWithText("Salvar").performClick()
        rule.waitUntil(8_000) { snapshot().debts.any { it.name == "Bruno" } }

        val l = ledger()
        val bruno = person("Bruno")
        assertEquals(100_000L, bruno.initialBalance)
        assertEquals(10_000L, bruno.installmentAmount)
        assertEquals(10, bruno.installmentCount)
        assertTrue("nenhum lançamento", l.s.txs.none { it.debtId == bruno.id })
        assertEquals("nenhuma conta muda", before.balances, l.balances)
        assertEquals(before.netWorth + 100_000, l.netWorth)
        assertEquals(100_000L, l.totalReceivables)
    }

    /**
     * RF-DIV-10 e 12: a lista de quem me deve (imagem 170); "Recebi" com uma parte entra na conta e o "Desfazer" tira; o
     * que volta a mais vira "Juros combinados", a pessoa chega a zero e vai para os "Recebidos".
     */
    @Config(qualifiers = "+w393dp-h1000dp-xxhdpi")
    @Test fun recebiDesfazerEJuros() {
        val (ana, bruno) = seedPeople()
        show { PlanScreen(4, owed = true) }
        waitText("Bruno")
        waitText("A receber")
        rule.onNode(hasText("Me devem") and isSelectable()).assertIsSelected()
        assertTrue(rule.onAllNodesWithText(Money.format(110_000)).fetchSemanticsNodes().isNotEmpty())
        captureScreenRoboImage("screenshots/170_me_devem.png")

        // Uma parte: R$ 200 de volta, na conta em que o dinheiro costuma voltar.
        receiveOf("Ana").performClick()
        waitText("Recebi de Ana")
        amountShown("Valor", 50_000)
        amountField("Valor").performTextReplacement("20000")
        var n = messageCount()
        rule.onNodeWithText("Registrar").performScrollTo().performClick()
        rule.waitUntil(8_000) { snapshot().txs.any { it.debtId == ana && it.type == TxType.LEND_IN } }
        val back = snapshot().txs.single { it.debtId == ana && it.type == TxType.LEND_IN }
        assertEquals(20_000L, back.amount)
        assertEquals(1L, back.accountId)
        assertEquals(30_000L, info(ana).remaining)
        val m = messageAfter(n)
        assertEquals("${Money.format(20_000)} de Ana de volta", m.text)
        assertEquals("Desfazer", m.actionLabel)
        runBlocking { m.action!!.invoke() }
        rule.waitUntil(8_000) { snapshot().txs.none { it.debtId == ana && it.type == TxType.LEND_IN } }
        assertEquals(50_000L, info(ana).remaining)

        // Voltaram R$ 550 dos 500: os 50 a mais viram "Juros combinados" e a Ana vai para os "Recebidos".
        receiveOf("Ana").performClick()
        waitText("Recebi de Ana")
        amountField("Valor").performTextReplacement("55000")
        n = messageCount()
        rule.onNodeWithText("Registrar").performScrollTo().performClick()
        rule.waitUntil(8_000) { info(ana).isPaidOff }
        // ERR-098: os juros saem da conta do que voltou a mais naquele dia; nada é guardado à parte.
        assertEquals(5_000L, info(ana).interest)
        assertEquals(0L, info(ana).remaining)
        assertTrue("nenhum ajuste guardado", snapshot().debtAdjustments.none { it.debtId == ana })
        assertEquals("Tudo de volta. ${Money.format(5_000)} a mais entrou como juros combinados.", messageAfter(n).text)
        waitText("Recebidos e arquivados (1)")
        assertEquals("só o Bruno continua", 60_000L, ledger().totalReceivables)
        assertEquals(60_000L, info(bruno).remaining)
    }

    /**
     * RF-DIV-12: na tela de quem me deve, "Emprestei mais" sai da conta e soma ao que falta; "Atualizar saldo" para zero
     * perdoa o resto (um ajuste "Valor perdoado", sem mexer em conta nenhuma). Imagem 172.
     */
    @Config(qualifiers = "+w393dp-h1200dp-xxhdpi")
    @Test fun empresteiMaisEPerdoar() {
        val (ana, _) = seedPeople()
        show { DebtDetailScreen(ana) }
        waitText("Falta receber")
        rule.onNodeWithText("Emprestei mais").performClick()
        waitText("Emprestei mais para Ana")
        amountField("Valor").performTextReplacement("10000")
        val n = messageCount()
        rule.onNodeWithText("Registrar").performScrollTo().performClick()
        rule.waitUntil(8_000) { snapshot().txs.count { it.debtId == ana && it.type == TxType.LEND_OUT } == 2 }
        assertEquals(60_000L, info(ana).remaining)
        assertEquals("${Money.format(10_000)} somados ao que Ana te deve", messageAfter(n).text)
        // O que foi emprestado ao todo: os 500 do começo e os 100 de agora.
        waitText("Emprestado ao todo")
        waitText(Money.format(60_000))
        captureScreenRoboImage("screenshots/172_me_devem_pessoa.png")

        val balances = ledger().balances
        rule.onNodeWithText("Atualizar saldo").performClick()
        waitText("Atualizar quanto falta receber")
        amountShown("Falta receber hoje", 60_000)
        amountField("Falta receber hoje").performTextReplacement("0")
        rule.onNode(hasText("Atualizar") and hasClickAction()).performScrollTo().performClick()
        rule.waitUntil(8_000) { info(ana).isPaidOff }
        val adj = snapshot().debtAdjustments.single { it.debtId == ana }
        assertEquals(-60_000L, adj.amount)
        assertEquals("Valor perdoado", adj.note)
        assertEquals("perdoar não mexe em conta", balances, ledger().balances)
        waitText("Tudo de volta!")
    }

    /**
     * RF-DIV-10: no patrimônio da Carteira, "A receber" soma o que me devem (imagem 174) e abre Planejar › Dívidas já em
     * "Me devem"; o Voltar traz de volta à Carteira (RF-GES-04).
     */
    @Config(qualifiers = "+w393dp-h1200dp-xxhdpi")
    @Test fun patrimonioMostraAReceber() {
        seedPeople()
        app()
        rule.onAllNodesWithText("Saldo em contas")[0].performClick()
        waitText("Patrimônio")
        waitText("A receber")
        assertTrue(rule.onAllNodesWithText(Money.format(110_000)).fetchSemanticsNodes().isNotEmpty())
        captureScreenRoboImage("screenshots/174_patrimonio_a_receber.png")
        rule.onNodeWithText("A receber").performClick()
        rule.waitUntil(10_000) {
            rule.waitForIdle()
            rule.onAllNodes(hasText("Me devem") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        waitText("Bruno")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        waitText("Patrimônio")
    }

    /**
     * RF-DIV-12: no formulário, uma saída comum da conta vira "Emprestei" (para quem, de qual conta), sem categoria; e o
     * "Voltar a ser despesa" desfaz a troca antes de salvar (PRI-09). Imagem 173.
     */
    @Config(qualifiers = "+w393dp-h1200dp-xxhdpi")
    @Test fun saidaViraEmprestei() {
        val (ana, _) = seedPeople()
        show { TxEditorScreen(txId = null, initialType = TxType.EXPENSE, presetAccountId = null, presetCardId = null, onDone = {}) }
        waitText("Foi um empréstimo para alguém")
        amountField("Valor").performTextReplacement("4000")
        rule.onNodeWithText("Foi um empréstimo para alguém").performScrollTo().performClick()
        waitText("Para quem")
        waitText("Voltar a ser despesa")
        waitText("Emprestar não é gasto")
        rule.onNode(hasText("Ana") and isSelectable()).performScrollTo().performClick()
        rule.waitUntil(5_000) { rule.onAllNodes(hasText("Ana") and isSelected()).fetchSemanticsNodes().isNotEmpty() }
        assertTrue("já pode salvar", rule.onAllNodesWithText("Escolha quem te deve").fetchSemanticsNodes().isEmpty())
        captureScreenRoboImage("screenshots/173_me_devem_formulario.png")
        val count = snapshot().txs.size
        rule.onNodeWithText("Salvar").performClick()
        rule.waitUntil(8_000) { snapshot().txs.size == count + 1 }
        val tx = snapshot().txs.single { it.debtId == ana && it.amount == 4_000L }
        assertEquals(TxType.LEND_OUT, tx.type)
        assertEquals(null, tx.categoryId)
        assertEquals(1L, tx.accountId)
        assertEquals(54_000L, info(ana).remaining)
    }

    /**
     * ERR-099: faltando R$ 0,49, a Ana continua em aberto, com o "Recebi" (que já vem com os R$ 0,49); receber zera e a
     * leva para os "Recebidos" ("Tudo de volta"); o "Desfazer" a traz de volta, com os R$ 0,49.
     */
    @Config(qualifiers = "+w393dp-h1000dp-xxhdpi")
    @Test fun osCentavosContinuamComORecebi() {
        val (ana, _) = seedPeople()
        runBlocking { c.repo.receiveBack(person("Ana"), 49_951, 1, day.minusDays(1), day) }
        rule.waitUntil(5_000) { info(ana).remaining == 49L }
        show { PlanScreen(4, owed = true) }
        waitText("Bruno")
        receiveOf("Ana").performClick()
        waitText("Recebi de Ana")
        amountShown("Valor", 49)
        val n = messageCount()
        rule.onNodeWithText("Registrar").performScrollTo().performClick()
        rule.waitUntil(8_000) { info(ana).isPaidOff }
        val m = messageAfter(n)
        assertEquals("Tudo de volta! Foi para Recebidos.", m.text)
        assertEquals(0L, info(ana).interest)
        waitText("Recebidos e arquivados (1)")
        runBlocking { m.action!!.invoke() }
        rule.waitUntil(8_000) { !info(ana).isPaidOff }
        assertEquals(49L, info(ana).remaining)
        rule.waitUntil(8_000) {
            ShadowLooper.idleMainLooper()
            rule.onAllNodes(hasText(Res_recebi) and hasClickAction() and hasAnyAncestor(hasText("Ana"))).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** ERR-098: na tela da pessoa, o que voltou a mais aparece como "Juros combinados" (a conta, nada guardado à parte). */
    @Config(qualifiers = "+w393dp-h1400dp-xxhdpi")
    @Test fun aTelaDaPessoaMostraOsJuros() {
        val (ana, _) = seedPeople()
        runBlocking { c.repo.receiveBack(person("Ana"), 55_000, 1, day.minusDays(1), day) }
        rule.waitUntil(5_000) { info(ana).isPaidOff }
        show { DebtDetailScreen(ana) }
        waitText("Tudo de volta!")
        waitText("Juros combinados")
        waitText(Money.format(5_000))
        assertTrue(snapshot().debtAdjustments.none { it.debtId == ana })
    }

    private companion object {
        const val Res_recebi = "Recebi"
    }
}
