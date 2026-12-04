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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.domain.Layouts
import io.github.h3yk0.cryo.domain.ScreenLayout
import io.github.h3yk0.cryo.ui.CryoRoot
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.PlanScreen
import io.github.h3yk0.cryo.ui.screens.WalletScreen
import io.github.h3yk0.cryo.ui.screens.partWidths
import io.github.h3yk0.cryo.ui.theme.CryoTheme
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
import org.robolectric.shadows.ShadowLooper

/**
 * RF-PLA-01 e RF-PLA-02 (1.9, LA16): Planejar em cinco partes, em caixinhas quadradas de cantos redondos (Orçamentos ·
 * Contas fixas · Metas · Investimentos · Dívidas), e a Carteira mais enxuta (patrimônio, contas e cartões), com as linhas do
 * patrimônio levando à parte certa de Planejar.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class PlanPartsTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = midMonthDay()
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)
    private val parts = listOf("Orçamentos", "Contas fixas", "Metas", "Investimentos", "Dívidas")

    @Before fun setUp() {
        io.github.h3yk0.cryo.domain.engine.EngineRunner.inline = true
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            c.settings.clear()
            seed(c, day)
        }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
    }

    private fun show(s: AppSettings = settings, content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides s,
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

    /** A caixinha de uma parte: o nó que se escolhe (aba) com esse nome. */
    private fun part(label: String) = rule.onNode(hasText(label) and isSelectable() and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))

    private fun selected(label: String) = rule.waitUntil(10_000) {
        rule.waitForIdle()
        rule.onAllNodes(hasText(label) and isSelected() and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)).fetchSemanticsNodes().isNotEmpty()
    }

    /** A rolagem da fileira das partes (o nó que rola para o lado e tem as caixinhas dentro). */
    private fun partsScroll() = rule.onNode(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange) and hasAnyDescendant(hasText("Dívidas") and isSelectable()),
    ).fetchSemanticsNode().config[SemanticsProperties.HorizontalScrollAxisRange]

    private fun tabSelected(label: String) =
        rule.onAllNodes(hasText(label) and isSelected()).fetchSemanticsNodes().isNotEmpty()

    /**
     * RF-PLA-01: as cinco partes, na ordem, cada uma uma aba para o leitor de tela; num celular comum (393 dp) as cinco
     * cabem lado a lado, quase quadradas e da mesma altura. Imagem 155.
     */
    @Test fun cincoPartesEmCaixinhas() {
        show { PlanScreen(0) }
        waitText("Orçamentos")
        selected("Orçamentos")
        val width = rule.onRoot().getUnclippedBoundsInRoot().right
        val boxes = parts.map { part(it).getUnclippedBoundsInRoot() }
        boxes.zipWithNext().forEach { (a, b) -> assertTrue("na ordem do Hanry", a.right <= b.left) }
        assertTrue("as cinco cabem na tela", boxes.first().left >= 0.dp && boxes.last().right <= width)
        assertTrue("todas da mesma altura", boxes.all { (it.height - boxes[0].height).value.let { d -> d > -1f && d < 1f } })
        boxes.forEach { b -> assertTrue("quase quadradas (${b.width} × ${b.height})", b.width / b.height in 0.75f..1.35f) }
        // Nada rola: a fileira inteira está à vista.
        assertEquals(0f, partsScroll().maxValue())
        captureScreenRoboImage("screenshots/155_planejar_cinco_partes.png")
    }

    /** RF-PLA-01: tocar numa caixinha troca de parte; Investimentos e Dívidas mostram o que estava na Carteira. Imagem 156. */
    @Config(qualifiers = "+w393dp-h1200dp-xxhdpi")
    @Test fun tocarTrocaDeParte() {
        show { PlanScreen(0) }
        waitText("Orçamentos")
        part("Investimentos").performClick()
        selected("Investimentos")
        waitText("Total investido hoje")
        waitText("Novo investimento")
        // A projeção da carteira ("se continuar como foi") pede anos de histórico: é conferida no Screens18Test (imagem 85).
        captureScreenRoboImage("screenshots/156_planejar_investimentos.png")
        part("Dívidas").performClick()
        selected("Dívidas")
        waitText("Você deve")
        // O botão de uma nova fica no fim da lista, depois das dívidas (a lista só monta o que está à vista).
        rule.onAllNodes(hasScrollToNodeAction()).onLast().performScrollToNode(hasText("Nova dívida"))
        waitText("Nova dívida")
        // A visita às dívidas conta para a lição do guia (até a 1.8, pela tela própria).
        assertTrue((c.guide.log().counts[io.github.h3yk0.cryo.domain.GuideCount.DEBTS] ?: 0) > 0)
    }

    /**
     * RF-PLA-01: numa tela estreita com a fonte grande, as cinco não cabem: a fileira rola para o lado e a parte escolhida
     * (Dívidas, a última) aparece inteira. Imagem 157.
     */
    @Config(qualifiers = "+w320dp-h700dp-xxhdpi", fontScale = 1.3f)
    @Test fun telaEstreitaRola() {
        show { PlanScreen(4) }
        waitText("Você deve")
        selected("Dívidas")
        val width = rule.onRoot().getUnclippedBoundsInRoot().right
        assertTrue("a fileira rola", partsScroll().maxValue() > 0f)
        rule.waitUntil(5_000) { rule.waitForIdle(); part("Dívidas").getUnclippedBoundsInRoot().let { it.left >= 0.dp && it.right <= width } }
        assertTrue("a primeira saiu da tela", part("Orçamentos").getUnclippedBoundsInRoot().left < 0.dp)
        captureScreenRoboImage("screenshots/157_planejar_tela_estreita.png")
        // Tocar na primeira (rolando a fileira até ela) volta para Orçamentos.
        part("Orçamentos").performScrollTo()
        part("Orçamentos").performClick()
        selected("Orçamentos")
    }

    /**
     * RF-PLA-01: num celular de 360 dp em português, "Investimentos" e "Orçamentos" não deixam as cinco caberem: a fileira
     * rola um pouco, as caixinhas continuam quase quadradas (o nome numa linha só) e tocar na última (Dívidas) leva a
     * fileira até ela, com a margem.
     */
    @Config(qualifiers = "+w360dp-h800dp-xxhdpi")
    @Test fun celularDe360Rola() {
        show { PlanScreen(0) }
        waitText("Orçamentos")
        selected("Orçamentos")
        val width = rule.onRoot().getUnclippedBoundsInRoot().right
        val range = partsScroll()
        assertTrue("a fileira rola", range.maxValue() > 0f)
        assertEquals("abre no começo", 0f, range.value())
        parts.map { part(it).getUnclippedBoundsInRoot() }.forEach { b ->
            assertTrue("quase quadradas (${b.width} × ${b.height})", b.width / b.height in 0.75f..1.35f)
        }
        part("Dívidas").performClick()
        selected("Dívidas")
        rule.waitUntil(5_000) { rule.waitForIdle(); partsScroll().let { it.value() == it.maxValue() } }
        part("Dívidas").getUnclippedBoundsInRoot().let { assertTrue(it.left >= 0.dp && it.right <= width) }
    }

    /**
     * RF-PLA-02: a Carteira fica com o patrimônio, as contas e os cartões; tocar em Investimentos no patrimônio abre a parte
     * deles em Planejar, e o Voltar traz de volta à Carteira (RF-GES-04). Dívidas, o mesmo. Imagem 158.
     */
    @Config(qualifiers = "+w393dp-h1200dp-xxhdpi")
    @Test fun carteiraLevaAPlanejar() {
        app()
        rule.onAllNodesWithText("Saldo em contas")[0].performClick()
        waitText("Patrimônio")
        waitText("Cartões de crédito")
        assertTrue("os investimentos saíram da Carteira", rule.onAllNodesWithText("Total investido hoje").fetchSemanticsNodes().isEmpty())
        assertTrue("as dívidas saíram da Carteira", rule.onAllNodesWithText("Você deve").fetchSemanticsNodes().isEmpty())
        captureScreenRoboImage("screenshots/158_carteira_enxuta.png")

        rule.onNodeWithText("Investimentos").performClick()
        selected("Investimentos")
        assertTrue(tabSelected("Planejar"))
        waitText("Total investido hoje")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        waitText("Cartões de crédito")

        rule.onNodeWithText("Dívidas").performClick()
        selected("Dívidas")
        waitText("Você deve")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        waitText("Cartões de crédito")
    }

    /** RF-PLA-01: no Início, o bloco e o atalho das dívidas e o bloco dos investimentos abrem as partes de Planejar. */
    @Config(qualifiers = "+w393dp-h2000dp-xxhdpi")
    @Test fun inicioLevaAsPartes() {
        app()
        waitText("Investimentos")
        rule.onAllNodesWithText("Investimentos")[0].performClick()
        selected("Investimentos")
        assertTrue(tabSelected("Planejar"))
        rule.onNode(hasText("Início") and isSelectable()).performClick()
        waitText("Saldo em contas")
        rule.onAllNodesWithText("Dívidas")[0].performClick()
        selected("Dívidas")
        assertTrue(tabSelected("Planejar"))
    }

    /** RF-PLA-02: a arrumação que a pessoa fez na Carteira continua valendo no que ficou (os blocos que saíram são ignorados). */
    @Test fun arrumacaoDaCarteiraPreservada() {
        val saved = ScreenLayout.decode("investimentos,-contas,dividas,cartoes,patrimonio")
        assertEquals(listOf("cartoes", "patrimonio"), saved.visible(listOf("patrimonio", "contas", "cartoes")))
        runBlocking { c.settings.setLayout(Layouts.WALLET, saved) }
        val s = runBlocking { c.settings.current() }.copy(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)
        show(s) { WalletScreen() }
        waitText("Cartões de crédito")
        assertTrue("as contas continuam escondidas", rule.onAllNodesWithText("Nova").fetchSemanticsNodes().isEmpty())
        assertTrue("os cartões vêm antes do patrimônio",
            rule.onAllNodesWithText("Cartões de crédito")[0].fetchSemanticsNode().boundsInRoot.top <
                rule.onAllNodesWithText("Patrimônio")[0].fetchSemanticsNode().boundsInRoot.top)
    }

    /** A conta do tamanho das caixinhas: as que precisam de mais ficam com o que precisam; as outras, iguais. */
    @Test fun aContaDasCaixinhas() {
        val w = partWidths(listOf(60, 40, 40, 80, 40), 300)
        assertEquals(300, w.sum())
        assertEquals(80, w[3])
        listOf(60, 40, 40, 80, 40).forEachIndexed { i, min -> assertTrue(w[i] >= min) }
        assertTrue("as que sobram ficam iguais", listOf(w[1], w[2], w[4]).let { it.max() - it.min() <= 1 })
        // Com espaço de sobra, todas iguais.
        assertEquals(listOf(70, 70, 70, 70, 70), partWidths(listOf(56, 56, 56, 56, 56), 350))
    }
}
