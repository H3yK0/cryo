// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.domain.Calculator
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.engine.EngineRunner
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.AmountField
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.SimulateScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * RF-CAL-01..04 (2.0, LA2): a calculadora do campo de valor, usada de verdade: o botão no campo, a folha com o teclado, a
 * conta e o resultado ao vivo, "Usar R$ X" que põe o valor no campo, o Voltar que não muda nada, o porquê quando não dá, o
 * nome das teclas para o leitor de tela, girar o celular, a fonte grande, o árabe e a calculadora dentro de outra folha.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class CalculatorFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    /** O último valor que o campo recebeu (o que a pessoa veria nele). */
    private var field = -1L

    /** Um campo de valor sozinho na tela, como nos formulários do app. */
    @Composable
    private fun Host(start: Long, label: String = "Valor") {
        var v by rememberSaveable { mutableLongStateOf(start) }
        CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
            Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                Column(Modifier.padding(16.dp)) {
                    AmountField(v, { v = it; field = it }, label = label)
                }
            }
        }
    }

    private fun show(start: Long = 0L, label: String = "Valor") {
        field = start
        rule.setContent { Host(start, label) }
        rule.waitForIdle()
    }

    private fun waitText(t: String) = rule.waitUntil(10_000) {
        ShadowLooper.idleMainLooper()
        rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    private fun waitGone(t: String) = rule.waitUntil(10_000) {
        ShadowLooper.idleMainLooper()
        rule.onAllNodesWithText(t).fetchSemanticsNodes().isEmpty()
    }

    private fun open() {
        rule.onNodeWithContentDescription(Res.s(R.string.calc_open)).performClick()
        waitText(Res.s(R.string.calc_title))
    }

    private fun press(label: String) =
        rule.onNode(hasClickAction() and (hasText(label) or hasContentDescription(label))).performClick()

    /** Digita como a pessoa: "32,50+18,90" são as teclas 3, 2, vírgula, 5, 0, mais, 1, 8, vírgula, 9, 0. */
    private fun keys(s: String) = s.forEach { ch ->
        press(
            when (ch) {
                in '0'..'9' -> ch.toString()
                ',' -> Res.s(if (Calculator.decimalSeparator() == ',') R.string.calc_key_comma else R.string.calc_key_point)
                '+' -> Res.s(R.string.calc_key_plus)
                '-' -> Res.s(R.string.calc_key_minus)
                '*' -> Res.s(R.string.calc_key_times)
                '/' -> Res.s(R.string.calc_key_divide)
                '%' -> Res.s(R.string.calc_key_percent)
                '<' -> Res.s(R.string.calc_key_delete)
                'C' -> Res.s(R.string.calc_key_clear)
                else -> error("tecla $ch")
            },
        )
    }

    private fun result(cents: Long) =
        rule.onNode(hasContentDescription(Res.s(R.string.calc_result_a11y, Money.format(cents)))).assertExists()

    /** RF-CAL-01 e 02: o exemplo do PRD, do botão no campo até o valor no campo. */
    @Test fun oExemploDoPrdVaiParaOCampo() {
        show()
        open()
        // A conta vazia: o leitor de tela diz que não há conta, e o "Usar" fica apagado.
        rule.onNodeWithContentDescription(Res.s(R.string.calc_expr_empty)).assertExists()
        rule.onNodeWithText(Res.s(R.string.calc_use_none)).assertIsNotEnabled()
        keys("32,50+18,90")
        rule.onNodeWithText("32,50 + 18,90").assertExists()
        result(5_140)
        // O leitor de tela lê a conta com o nome dos sinais.
        rule.onNodeWithContentDescription("32,50 mais 18,90").assertExists()
        captureScreenRoboImage("screenshots/162_calculadora.png")
        rule.onNodeWithText(Res.s(R.string.calc_use, Money.format(5_140))).assertIsEnabled().performClick()
        waitGone(Res.s(R.string.calc_title))
        assertEquals(5_140L, field)
        rule.onNode(hasSetTextAction() and hasContentDescription(Res.s(R.string.amount_a11y, "Valor", Money.format(5_140)))).assertExists()
    }

    /** RF-CAL-02: a conta começa com o valor do campo; a gorjeta de 10% em cima dele. */
    @Test fun comecaComOValorDoCampo() {
        show(start = 8_640)
        open()
        rule.onNodeWithText("86,40").assertExists()
        result(8_640)
        keys("+10%")
        rule.onNodeWithText("86,40 + 10%").assertExists()
        result(9_504)
        rule.onNodeWithText(Res.s(R.string.calc_use, Money.format(9_504))).performClick()
        waitGone(Res.s(R.string.calc_title))
        assertEquals(9_504L, field)
    }

    /** RF-CAL-02: Voltar fecha a folha sem mudar o campo. */
    @Test fun voltarNaoMudaOCampo() {
        show(start = 1_000)
        open()
        keys("+5")
        result(1_500)
        Espresso.pressBack()
        waitGone(Res.s(R.string.calc_title))
        assertEquals(1_000L, field)
        rule.onNode(hasContentDescription(Res.s(R.string.amount_a11y, "Valor", Money.format(1_000)))).assertExists()
    }

    /** RF-CAL-03: negativo, zero e divisão por zero apagam o "Usar", com o porquê numa linha. */
    @Test fun oPorqueQuandoNaoDa() {
        show()
        open()
        keys("5-10")
        rule.onNodeWithText(Res.s(R.string.calc_problem_negative)).assertExists()
        rule.onNodeWithText(Res.s(R.string.calc_use_none)).assertIsNotEnabled()
        captureScreenRoboImage("screenshots/163_calculadora_negativo.png")
        keys("C5-5")
        rule.onNodeWithText(Res.s(R.string.calc_problem_zero)).assertExists()
        keys("C5/0")
        rule.onNodeWithText(Res.s(R.string.calc_problem_divide)).assertExists()
        rule.onNodeWithText(Res.s(R.string.calc_use_none)).assertIsNotEnabled()
        // Apagar o zero volta a conta para "5 ÷", que mostra 5 enquanto a pessoa digita: pode usar de novo.
        keys("<")
        rule.onAllNodesWithText(Res.s(R.string.calc_problem_divide)).fetchSemanticsNodes().let { assertTrue(it.isEmpty()) }
        result(500)
        rule.onNodeWithText(Res.s(R.string.calc_use, Money.format(500))).assertIsEnabled()
        // Nada foi para o campo.
        assertEquals(0L, field)
    }

    /** RF-CAL-04: cada tecla tem nome para o leitor de tela. */
    @Test fun asTeclasTemNome() {
        show()
        open()
        listOf(
            R.string.calc_key_plus, R.string.calc_key_minus, R.string.calc_key_times, R.string.calc_key_divide,
            R.string.calc_key_percent, R.string.calc_key_delete, R.string.calc_key_clear, R.string.calc_key_comma,
        ).forEach { rule.onNode(hasClickAction() and hasContentDescription(Res.s(it))).assertExists() }
        (0..9).forEach { rule.onNode(hasClickAction() and hasText(it.toString())).assertExists() }
        result(0)
    }

    /** A conta sobrevive a girar o celular (como os outros campos das folhas, ERR-087). */
    @Test fun girarOCelularGuardaAConta() {
        val restore = StateRestorationTester(rule)
        field = 1_000
        restore.setContent { Host(1_000) }
        rule.waitForIdle()
        open()
        keys("+5")
        rule.onNodeWithText("10 + 5").assertExists()
        restore.emulateSavedInstanceStateRestore()
        waitText(Res.s(R.string.calc_title))
        waitText("10 + 5")
        result(1_500)
    }

    /** RF-CAL-04: com a fonte do sistema em 200%, as teclas crescem e o "Usar" continua lá. */
    @Config(qualifiers = "+w393dp-h852dp-xxhdpi", fontScale = 2.0f)
    @Test fun fonteGrande() {
        show()
        open()
        keys("1250+10%")
        result(137_500)
        rule.onNode(hasClickAction() and hasText("7")).assertHeightIsAtLeast(56.dp)
        captureScreenRoboImage("screenshots/164_calculadora_fonte_200.png")
        rule.onNodeWithText(Res.s(R.string.calc_use, Money.format(137_500))).performScrollTo().assertIsEnabled()
    }

    /** RF-CAL-04: em árabe, a folha segue a língua, mas a conta e o teclado correm da esquerda para a direita. */
    @Config(qualifiers = "+ar-rSA-ldrtl-w393dp-h852dp-xxhdpi")
    @Test fun emArabe() {
        show(label = Res.s(R.string.sim_amount))
        open()
        keys("1250+10%")
        rule.onNodeWithText(Calculator.display("1250+10%")).assertExists()
        result(137_500)
        // Os algarismos 0–9 do app (RF-LNG-11) e o 7 à esquerda do 8, como em toda calculadora.
        assertTrue(Calculator.display("1250+10%").filter { it.isDigit() }.all { it in '0'..'9' })
        val seven = rule.onNode(hasClickAction() and hasText("7")).fetchSemanticsNode().boundsInRoot
        val eight = rule.onNode(hasClickAction() and hasText("8")).fetchSemanticsNode().boundsInRoot
        assertTrue("7 ($seven) à esquerda do 8 ($eight)", seven.left < eight.left)
        captureScreenRoboImage("screenshots/165_calculadora_arabe.png")
    }

    /**
     * RF-CAL-01: o botão está em todo campo de valor, também nos que ficam numa folha. Na compra da simulação, a
     * calculadora abre por cima da folha da compra, o resultado vai para o campo certo e a folha da compra continua aberta.
     */
    @Test fun dentroDeOutraFolha() {
        EngineRunner.inline = true
        val day = midMonthDay()
        val c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            c.settings.clear()
            seed(c, day)
        }
        rule.waitUntil(15_000) {
            ShadowLooper.idleMainLooper()
            (c.repo.snapshot.value?.txs?.size ?: 0) > 50
        }
        val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides settings,
                    LocalNav provides navigator, LocalFixedToday provides day,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { SimulateScreen(emptyList()) }
                }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText(Res.s(R.string.sim_add)).performClick()
        waitText(Res.s(R.string.sim_sheet_new))
        rule.onNode(hasSetTextAction() and hasContentDescription(Res.s(R.string.sim_amount), substring = true))
            .performTextReplacement("100000")
        // Um campo de valor na folha da compra (o preço à vista só aparece com parcelas): um botão.
        assertEquals(1, rule.onAllNodesWithContentDescription(Res.s(R.string.calc_open)).fetchSemanticsNodes().size)
        rule.onNodeWithContentDescription(Res.s(R.string.calc_open)).performClick()
        waitText(Res.s(R.string.calc_title))
        // A conta começa com o valor do campo, com o milhar da língua.
        rule.onNodeWithText("1.000").assertExists()
        keys("*3")
        result(300_000)
        rule.onNodeWithText(Res.s(R.string.calc_use, Money.format(300_000))).performClick()
        waitGone(Res.s(R.string.calc_title))
        // A folha da compra continua aberta, com o valor novo; nada foi gravado.
        rule.onNodeWithText(Res.s(R.string.sim_sheet_new)).assertExists()
        rule.onNode(hasSetTextAction() and hasContentDescription(Res.s(R.string.amount_a11y, Res.s(R.string.sim_amount), Money.format(300_000))))
            .assertExists()
    }
}
