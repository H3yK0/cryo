// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.ThemeScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import io.github.h3yk0.cryo.ui.theme.ThemeChoice
import io.github.h3yk0.cryo.ui.theme.ThemeColor
import io.github.h3yk0.cryo.ui.theme.themeChoice
import kotlinx.coroutines.launch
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
 * RF-TEM-01 e RF-TEM-04 (1.8, LA9), TELA-TEMA: escolher uma cor pronta muda o app na hora e fica guardado; a cor livre
 * aparece com o tom e a intensidade e guarda o que o dedo escolheu; as cores do papel de parede são uma escolha à parte.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class ThemeScreensTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private lateinit var c: AppContainer

    @Before fun setUp() {
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking { c.settings.clear(); c.settings.setOnboardingDone(true); c.settings.setThemeChoice(ThemeChoice.Preset(ThemeColor.GELO)) }
        rule.setContent {
            // Os ajustes de verdade (por fluxo), para a tela e o tema mudarem na hora, como no app.
            val s by c.settings.flow.collectAsState(initial = AppSettings(onboardingDone = true, dynamicColor = false))
            CryoTheme(mode = ThemeMode.LIGHT, choice = s.themeChoice()) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides s, LocalNav provides navigator) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { ThemeScreen() }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun waitFor(ms: Long = 10_000, condition: () -> Boolean) = rule.waitUntil(ms) {
        ShadowLooper.idleMainLooper()
        condition()
    }

    private fun choice() = runBlocking { c.settings.current().themeChoice() }

    /** RF-TEM-01: as 10 cores prontas estão à vista; tocar numa muda o app e fica guardada. */
    @Test fun escolherUmaCorPronta() {
        waitFor { rule.onAllNodesWithContentDescription("Gelo").fetchSemanticsNodes().isNotEmpty() }
        for (name in listOf("Gelo", "Oceano", "Menta", "Floresta", "Lavanda", "Ameixa", "Rosa", "Coral", "Âmbar", "Grafite")) {
            assertTrue("a cor $name está na lista", rule.onAllNodesWithContentDescription(name).fetchSemanticsNodes().isNotEmpty())
        }
        rule.onNodeWithContentDescription("Rosa").performClick()
        waitFor { choice() == ThemeChoice.Preset(ThemeColor.ROSA) }
        waitFor { rule.onAllNodes(isSelected() and androidx.compose.ui.test.hasContentDescription("Rosa")).fetchSemanticsNodes().isNotEmpty() }
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("screenshots/140_tema_cores.png")
        assertEquals("rosa", runBlocking { c.settings.current().themeColor })
        // A chave antiga das cores do papel de parede acompanha (desligada).
        assertEquals(false, runBlocking { c.settings.current().dynamicColor })
    }

    /** RF-TEM-01: a cor livre abre o tom e a intensidade; o que o dedo escolhe vira a cor do app. */
    @Test fun corLivreComOTomEAIntensidade() {
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Uma cor sua"))
        rule.onNodeWithText("Uma cor sua").performClick()
        waitFor { choice() is ThemeChoice.Custom }
        waitFor { rule.onAllNodesWithContentDescription("Tom").fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(androidx.compose.ui.test.hasContentDescription("Intensidade"))
        rule.onNodeWithContentDescription("Tom").performSemanticsAction(SemanticsActions.SetProgress) { it(0.5f) }
        waitFor { (choice() as? ThemeChoice.Custom)?.let { kotlin.math.abs(it.hue - 180.0) < 1.0 } == true }
        rule.onNodeWithContentDescription("Intensidade").performSemanticsAction(SemanticsActions.SetProgress) { it(1f) }
        waitFor { (choice() as? ThemeChoice.Custom)?.let { kotlin.math.abs(it.chroma - ThemeChoice.MAX_CHROMA) < 0.002 } == true }
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("screenshots/141_tema_cor_livre.png")
        val saved = choice() as ThemeChoice.Custom
        assertEquals(180.0, saved.hue, 1.0)
    }

    /** RF-ICO-03: escolher uma cor com "O ícone acompanha a cor do tema" ligada avisa na hora que o ícone vai mudar. */
    @Test fun avisaQueOIconeVaiMudar() {
        val got = java.util.concurrent.CopyOnWriteArrayList<String>()
        val job = c.appScope.launch { c.messages.collect { got += it.text } }
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("O ícone acompanha a cor do tema"))
        assertTrue(rule.onAllNodesWithText("O ícone acompanha a cor do tema").fetchSemanticsNodes().isNotEmpty())
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(androidx.compose.ui.test.hasContentDescription("Coral"))
        rule.onNodeWithContentDescription("Coral").performClick()
        waitFor { got.any { "O ícone muda para Coral" in it } }
        job.cancel()
    }

    /** As cores do papel de parede (Android 12+) são uma escolha à parte, e a chave antiga acompanha. */
    @Test fun coresDoPapelDeParede() {
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Cores do papel de parede"))
        rule.onNodeWithText("Cores do papel de parede").performClick()
        waitFor { choice() == ThemeChoice.Wallpaper }
        assertEquals(true, runBlocking { c.settings.current().dynamicColor })
    }

    /** RF-TEM-02: o aviso de que as cores de significado não mudam fica na tela. */
    @Test fun oSignificadoEstaExplicado() {
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("não mudam de cor", substring = true))
        assertTrue(rule.onAllNodesWithText("não mudam de cor", substring = true).fetchSemanticsNodes().isNotEmpty())
    }
}

/**
 * RF-TEM-04 e RF-TEM-05 (1.8) no app de verdade: a cor escolhida chega ao app inteiro, inclusive à tela de bloqueio, e a
 * chave "Animações do app" desliga o movimento das telas.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "+w393dp-h852dp-xxhdpi")
class ThemeAppFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val app get() = rule.activity.application as CryoApp

    @Before fun setUp() {
        io.github.h3yk0.cryo.data.GuideStore(ApplicationProvider.getApplicationContext<android.app.Application>()).enabled = false
        runBlocking {
            val r = app.real
            r.settings.clear()
            io.github.h3yk0.cryo.data.SettingsRepository(app, sandbox = true).clear()
            io.github.h3yk0.cryo.notify.AlertState(app).reminderAsked = true
            val acc = r.repo.saveAccount(
                io.github.h3yk0.cryo.data.db.Account(
                    name = "Minha conta", type = io.github.h3yk0.cryo.data.db.AccountType.CHECKING, initialBalance = 50000,
                    color = io.github.h3yk0.cryo.data.Palette.pick(1),
                ),
            )
            r.settings.setDefaultAccount(acc)
            r.settings.setOnboardingDone(true)
        }
        waitFor { rule.onAllNodesWithText("Saldo em contas", substring = true).fetchSemanticsNodes().isNotEmpty() }
    }

    @org.junit.After fun tearDown() {
        runBlocking { app.real.settings.clear() }
        io.github.h3yk0.cryo.ui.components.Motion.enabled = true
    }

    private fun waitFor(ms: Long = 10_000, condition: () -> Boolean) = rule.waitUntil(ms) {
        ShadowLooper.idleMainLooper()
        condition()
    }

    /** RF-TEM-04: a cor escolhida vale para o app inteiro, inclusive o bloqueio, e volta ao abrir o app de novo. */
    @Test fun oAppInteiroSegueACor() {
        assertEquals("quem nunca escolheu fica com o de antes", ThemeChoice.Wallpaper, rule.activity.themeNow)
        runBlocking { app.real.settings.setThemeChoice(ThemeChoice.Preset(ThemeColor.FLORESTA)) }
        waitFor { rule.activity.themeNow == ThemeChoice.Preset(ThemeColor.FLORESTA) }
        // O bloqueio "Na hora": sair e voltar mostra a tela de bloqueio, na mesma cor.
        runBlocking { app.real.settings.setLock(true); app.real.settings.setLockAfter(0) }
        app.unlocked = true
        waitFor { rule.activity.lockAfterNow == 0 }
        rule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        rule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
        waitFor { rule.onAllNodesWithText("Desbloquear", substring = true).fetchSemanticsNodes().isNotEmpty() }
        assertEquals(ThemeChoice.Preset(ThemeColor.FLORESTA), rule.activity.themeNow)
        com.github.takahirom.roborazzi.captureScreenRoboImage("screenshots/142_bloqueio_na_cor_do_tema.png")
        // Abrir do zero (a tela recriada) já nasce na cor escolhida, sem piscar a de antes.
        rule.activityRule.scenario.recreate()
        waitFor { rule.activity.themeNow == ThemeChoice.Preset(ThemeColor.FLORESTA) }
    }

    /** RF-ICO-02 (1.8): com a chave "acompanha" ligada, o ícone troca para o da cor quando a pessoa sai do app. */
    @Test fun oIconeTrocaAoSairDoApp() {
        assertEquals(io.github.h3yk0.cryo.data.AppIcons.Icon.GELO, io.github.h3yk0.cryo.data.AppIcons.current(app))
        runBlocking { app.real.settings.setThemeChoice(ThemeChoice.Preset(ThemeColor.ROSA)) }
        waitFor { rule.activity.themeNow == ThemeChoice.Preset(ThemeColor.ROSA) }
        // Com o app aberto o ícone não muda (alguns celulares fechariam a tela).
        assertEquals(io.github.h3yk0.cryo.data.AppIcons.Icon.GELO, io.github.h3yk0.cryo.data.AppIcons.current(app))
        rule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        waitFor { io.github.h3yk0.cryo.data.AppIcons.current(app) == io.github.h3yk0.cryo.data.AppIcons.Icon.ROSA }
        rule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.RESUMED)
        // Desligar a chave: o ícone fica como está, mesmo trocando a cor.
        runBlocking { app.real.settings.setIconFollowsTheme(false); app.real.settings.setThemeChoice(ThemeChoice.Preset(ThemeColor.MENTA)) }
        waitFor { rule.activity.themeNow == ThemeChoice.Preset(ThemeColor.MENTA) }
        rule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        ShadowLooper.idleMainLooper()
        Thread.sleep(300)
        assertEquals(io.github.h3yk0.cryo.data.AppIcons.Icon.ROSA, io.github.h3yk0.cryo.data.AppIcons.current(app))
        io.github.h3yk0.cryo.data.AppIcons.apply(app, io.github.h3yk0.cryo.data.AppIcons.Icon.GELO)
    }

    /** RF-TEM-05: "Animações do app" desliga e religa o movimento das telas. */
    @Test fun asAnimacoesDoAppDesligam() {
        assertTrue(io.github.h3yk0.cryo.ui.components.Motion.enabled)
        runBlocking { app.real.settings.setAppAnimations(false) }
        waitFor { !io.github.h3yk0.cryo.ui.components.Motion.enabled }
        assertEquals(androidx.compose.animation.EnterTransition.None, io.github.h3yk0.cryo.ui.components.Motion.forwardEnter())
        runBlocking { app.real.settings.setAppAnimations(true) }
        waitFor { io.github.h3yk0.cryo.ui.components.Motion.enabled }
    }
}
