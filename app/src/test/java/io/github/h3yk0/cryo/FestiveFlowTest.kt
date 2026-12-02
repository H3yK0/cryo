// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.FestiveStore
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.domain.Festivity
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.notify.Sound
import io.github.h3yk0.cryo.notify.Sounds
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.Festive
import io.github.h3yk0.cryo.ui.components.FestiveDecor
import io.github.h3yk0.cryo.ui.components.Fireworks
import io.github.h3yk0.cryo.ui.components.LocalAppearAnimations
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.SantaSleigh
import io.github.h3yk0.cryo.ui.screens.FestiveScreen
import io.github.h3yk0.cryo.ui.screens.HomeScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import java.time.LocalDate
import java.time.LocalTime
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
 * RF-FES-01 a 07 e RF-TEM-05 (1.8, LA12): as datas festivas no Início e na tela delas. Os enfeites ficam abaixo do saldo;
 * o Papai Noel passa uma vez depois da hora sorteada (com os sininhos) e não volta logo; os fogos saem na primeira abertura
 * do dia; cada parte tem a sua chave; nada pega o toque; as animações do app e as das festas são chaves separadas, e o
 * "Remover animações" do Android desliga as das festas. Imagens 144–148.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class FestiveFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val ctx get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val natal = LocalDate.of(2026, 12, 20)
    private val reveillon = LocalDate.of(2026, 12, 31)
    private val base = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false, userName = "Marina")
    private val sounds = mutableListOf<Sound>()

    @Before fun setUp() {
        io.github.h3yk0.cryo.domain.engine.EngineRunner.inline = true
        Festive.enabled = true
        // Depois das duas horas sorteadas de qualquer dia: o Papai Noel passa (uma vez) na primeira vez que o Início aparece.
        Festive.clock = { LocalTime.of(22, 0) }
        FestiveStore(ctx).clear()
        Sounds.testLog = sounds
        c = AppContainer(ctx)
        c.inbox.clear()
    }

    @After fun tearDown() {
        Festive.enabled = false
        Festive.clock = { LocalTime.now() }
        Sounds.testLog = null
        runCatching { Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) }
    }

    private fun seedOn(day: LocalDate) {
        runBlocking { seed(c, day) }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
    }

    private fun show(day: LocalDate, settings: AppSettings = base, appAnimations: Boolean = true, content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides settings, LocalNav provides navigator, LocalFixedToday provides day,
                    LocalAppearAnimations provides appAnimations,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { content() }
                }
            }
        }
    }

    private fun waitText(t: String) = rule.waitUntil(15_000) { rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty() }

    /** RF-FES-02 e 07: no Natal, os enfeites abaixo do saldo e o Papai Noel passando uma vez, com os sininhos (imagens 145 e 147). */
    @Config(qualifiers = "+w393dp-h852dp-xxhdpi")
    @Test fun natalNoInicio() {
        seedOn(natal)
        rule.mainClock.autoAdvance = false
        show(natal) { HomeScreen() }
        rule.mainClock.advanceTimeBy(500)
        rule.waitUntil(15_000) { rule.mainClock.advanceTimeBy(100); rule.onAllNodesWithText("Saldo em contas", substring = true).fetchSemanticsNodes().isNotEmpty() }
        // No meio da passagem (o trenó atravessa em 4 segundos).
        rule.mainClock.advanceTimeBy(2_000)
        rule.onRoot().captureRoboImage("screenshots/147_papai_noel.png")
        rule.mainClock.advanceTimeBy(3_000)
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("screenshots/145_inicio_natal.png")
        assertEquals("os sininhos tocaram uma vez", listOf(Sound.FES_BELLS), sounds.toList())
        assertEquals("as duas horas sorteadas foram usadas", 2, FestiveStore(ctx).santaDone(natal))
        // Os enfeites ficam abaixo do saldo (na margem de baixo do cabeçalho), nunca por cima dele.
        val l = Ledger(c.repo.snapshot.value!!, natal)
        val value = rule.onAllNodesWithText(Money.format(l.totalBalance), substring = true).onFirst().fetchSemanticsNode().boundsInRoot
        val decor = rule.onNodeWithTag(Festive.DECOR_TAG).fetchSemanticsNode().boundsInRoot
        assertTrue("os enfeites (${decor.top}) começam abaixo do saldo (${value.bottom})", decor.top >= value.bottom)
    }

    /** RF-FES-03: no Réveillon, os fogos na primeira abertura do dia, com os estalinhos; ao voltar ao Início, não de novo (148). */
    @Test fun reveillonComFogos() {
        seedOn(reveillon)
        var home by mutableStateOf(true)
        rule.mainClock.autoAdvance = false
        show(reveillon) { if (home) HomeScreen() }
        rule.waitUntil(15_000) { rule.mainClock.advanceTimeBy(100); rule.onAllNodesWithText("Saldo em contas", substring = true).fetchSemanticsNodes().isNotEmpty() }
        rule.mainClock.advanceTimeBy(1_300)
        rule.onRoot().captureRoboImage("screenshots/148_fogos.png")
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("screenshots/146_inicio_reveillon.png")
        assertEquals(listOf(Sound.FES_POP), sounds.toList())
        assertEquals(reveillon, FestiveStore(ctx).fireworksDay)
        // Sai e volta ao Início no mesmo dia: nada de fogos (nem de Papai Noel, que é do Natal).
        rule.runOnUiThread { home = false }
        rule.waitForIdle()
        rule.runOnUiThread { home = true }
        rule.waitForIdle()
        waitText("Saldo em contas")
        assertEquals(listOf(Sound.FES_POP), sounds.toList())
    }

    /** RF-FES-05: cada parte com a sua chave (sem som: o Papai Noel passa calado; sem animações: só os enfeites; sem enfeites: nada). */
    @Test fun cadaParteComASuaChave() {
        seedOn(natal)
        var s by mutableStateOf(base.copy(festiveSounds = false))
        var home by mutableStateOf(true)
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides s, LocalNav provides navigator, LocalFixedToday provides natal) {
                    Surface(Modifier.fillMaxSize()) { if (home) HomeScreen() }
                }
            }
        }
        waitText("Saldo em contas")
        rule.waitUntil(10_000) { FestiveStore(ctx).santaDone(natal) == 2 }
        rule.waitForIdle()
        assertTrue("sem o som, calado", sounds.isEmpty())
        // Animações das festas desligadas: o Papai Noel não passa (nem gasta a hora sorteada), os enfeites ficam.
        FestiveStore(ctx).clear()
        rule.runOnUiThread { s = base.copy(festiveAnimations = false); home = false }
        rule.waitForIdle()
        rule.runOnUiThread { home = true }
        waitText("Saldo em contas")
        rule.waitForIdle()
        assertEquals(0, FestiveStore(ctx).santaDone(natal))
        assertTrue(sounds.isEmpty())
        assertEquals(1, rule.onAllNodesWithTag(Festive.DECOR_TAG).fetchSemanticsNodes().size)
        // Enfeites desligados: a faixa some.
        rule.runOnUiThread { s = base.copy(festiveAnimations = false, festiveDecor = false) }
        rule.waitForIdle()
        assertEquals(0, rule.onAllNodesWithTag(Festive.DECOR_TAG).fetchSemanticsNodes().size)
    }

    /**
     * RF-TEM-05: as animações do app e as das festas são chaves separadas (com as do app desligadas, o Papai Noel passa); o
     * "Remover animações" do Android desliga as das festas (ficam só os enfeites parados, RF-FES-06).
     */
    @Test fun animacoesDoAppSeparadasDasFestas() {
        seedOn(natal)
        show(natal, appAnimations = false) { HomeScreen() }
        waitText("Saldo em contas")
        rule.waitUntil(10_000) { sounds.isNotEmpty() }
        assertEquals(listOf(Sound.FES_BELLS), sounds.toList())
    }

    @Test fun removerAnimacoesDoAndroidDesligaAsDasFestas() {
        Settings.Global.putFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        seedOn(natal)
        show(natal) { HomeScreen() }
        waitText("Saldo em contas")
        rule.waitForIdle()
        assertTrue(sounds.isEmpty())
        assertEquals(0, FestiveStore(ctx).santaDone(natal))
        assertEquals("os enfeites parados continuam", 1, rule.onAllNodesWithTag(Festive.DECOR_TAG).fetchSemanticsNodes().size)
    }

    /** RF-FES-07: os enfeites, o Papai Noel e os fogos ficam por cima, mas o toque passa para o que está embaixo. */
    @Test fun nadaPegaOToque() {
        var taps by mutableStateOf(0)
        show(natal) {
            Box(Modifier.fillMaxWidth().height(200.dp)) {
                Box(Modifier.matchParentSize().clickable { taps++ }.testTag("embaixo"))
                FestiveDecor(Festivity.NATAL)
                SantaSleigh(Modifier.matchParentSize(), sound = false) {}
                Fireworks(Modifier.matchParentSize(), sound = false) {}
            }
        }
        rule.waitForIdle()
        rule.onNodeWithTag("embaixo").performClick()
        rule.waitForIdle()
        assertEquals(1, taps)
    }

    /** RF-FES-01 e RF-FES-05, TELA-FESTAS (imagem 144): as datas, as quatro chaves e "Ver como fica" fora das datas. */
    @Config(qualifiers = "+w393dp-h1000dp-xxhdpi")
    @Test fun telaDasDatasFestivas() {
        val outside = LocalDate.of(2026, 11, 24)
        runBlocking { c.settings.clear(); c.settings.setOnboardingDone(true) }
        rule.setContent {
            val s by c.settings.flow.collectAsState(initial = base)
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides s, LocalNav provides navigator, LocalFixedToday provides outside) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { FestiveScreen() }
                }
            }
        }
        waitText("Natal")
        for (t in listOf("Réveillon", "1 de dezembro a 26 de dezembro", "27 de dezembro a 6 de janeiro", "Enfeites", "Animações das datas festivas", "Sons das datas festivas", "Ícone de época")) {
            rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(t, substring = true))
            assertTrue("$t na tela", rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty())
        }
        // O ícone de época começa desligado; ligar fica guardado.
        assertEquals(false, runBlocking { c.settings.current().festiveIcon })
        rule.onNodeWithText("Ícone de época").performClick()
        rule.waitUntil(5_000) { ShadowLooper.idleMainLooper(); runBlocking { c.settings.current().festiveIcon } }
        rule.onNodeWithText("Sons das datas festivas").performClick()
        rule.waitUntil(5_000) { ShadowLooper.idleMainLooper(); !runBlocking { c.settings.current().festiveSounds } }
        rule.onNodeWithText("Sons das datas festivas").performClick()
        rule.waitUntil(5_000) { ShadowLooper.idleMainLooper(); runBlocking { c.settings.current().festiveSounds } }
        // "Ver o Natal" mostra o Papai Noel mesmo fora das datas, com os sininhos.
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Ver o Natal"))
        rule.onNodeWithText("Ver o Natal").performClick()
        rule.waitForIdle()
        rule.waitUntil(10_000) { sounds.isNotEmpty() }
        assertEquals(listOf(Sound.FES_BELLS), sounds.toList())
        rule.waitForIdle()
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Ver como fica"))
        rule.onRoot().captureRoboImage("screenshots/144_datas_festivas.png")
    }

    /** RF-ICO-03: ligar o ícone de época durante a festa avisa na hora que o ícone vai mudar. */
    @Test fun iconeDeEpocaAvisaNaHora() {
        val got = java.util.concurrent.CopyOnWriteArrayList<String>()
        val job = c.appScope.launch { c.messages.collect { got += it.text } }
        runBlocking { c.settings.clear(); c.settings.setOnboardingDone(true) }
        rule.setContent {
            val s by c.settings.flow.collectAsState(initial = base)
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides s, LocalNav provides navigator, LocalFixedToday provides natal) {
                    Surface(Modifier.fillMaxSize()) { FestiveScreen() }
                }
            }
        }
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Ícone de época"))
        rule.onNodeWithText("Ícone de época").performClick()
        rule.waitUntil(5_000) { got.any { "O ícone muda para Natal" in it } }
        job.cancel()
    }
}
