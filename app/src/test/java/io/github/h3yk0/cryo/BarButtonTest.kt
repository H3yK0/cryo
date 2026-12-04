// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.domain.GuideCount
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.CryoRoot
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.LearnScreen
import io.github.h3yk0.cryo.ui.screens.SettingsScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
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
 * RF-ALC-05 (issue #11, LA8 da 1.9): Ajustes › Aparência › "Botão do meio da barra". Voz (o padrão, como sempre: tocar fala,
 * segurar escreve) ou Escrever (um "+" no lugar do microfone: tocar escreve, segurar fala). A lição do guia sobre a voz
 * acompanha a escolha.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class BarButtonTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = midMonthDay()
    private val base = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)
    private val speak get() = Res.s(R.string.quick_registrar_falando)
    private val write get() = Res.s(R.string.bar_type_title)

    @Before fun setUp() {
        io.github.h3yk0.cryo.domain.engine.EngineRunner.inline = true
        c = AppContainer(ApplicationProvider.getApplicationContext())
        // O DataStore dos ajustes é um só no processo (e o Robolectric não o zera): começa e termina limpo.
        runBlocking {
            c.settings.clear()
            seed(c, day)
        }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
    }

    @After fun tearDown() {
        runBlocking { c.settings.clear() }
    }

    /** [settings] null = os ajustes de verdade, ao vivo (como no app: a tela de Ajustes muda e tudo acompanha). */
    private fun show(settings: AppSettings?, content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                val live by c.settings.flow.collectAsState(initial = base)
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides (settings ?: live.copy(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)),
                    LocalNav provides navigator, LocalFixedToday provides day,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { content() }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun waitText(t: String) = rule.waitUntil(10_000) {
        ShadowLooper.idleMainLooper()
        rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    private fun voiceCount(): Int = c.guide.log().counts[GuideCount.VOICE] ?: 0

    /** O padrão continua a voz: o botão do meio é o microfone e tocar nele começa a ouvir (nada de campo de escrever). */
    @Test fun oPadraoContinuaAVoz() {
        assertEquals(AppSettings.BAR_VOICE, AppSettings().barButton)
        show(base) { CryoRoot(null) }
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(speak).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(rule.onAllNodesWithContentDescription(write).fetchSemanticsNodes().isEmpty())
        val before = voiceCount()
        rule.onNodeWithContentDescription(speak).performClick()
        rule.waitUntil(10_000) { voiceCount() == before + 1 }
        assertTrue("tocar na voz não abre o campo de escrever", rule.onAllNodesWithText(write).fetchSemanticsNodes().isEmpty())
    }

    /** Escrever: o "+" no meio da barra; tocar abre o campo de escrever, sem começar a ouvir. */
    @Test fun escreverTocarAbreOCampo() {
        show(base.copy(barButton = AppSettings.BAR_WRITE)) { CryoRoot(null) }
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(write).fetchSemanticsNodes().isNotEmpty() }
        assertTrue("o microfone saiu do meio da barra", rule.onAllNodesWithContentDescription(speak).fetchSemanticsNodes().isEmpty())
        captureScreenRoboImage("screenshots/153_botao_do_meio_escrever.png")
        val before = voiceCount()
        rule.onNodeWithContentDescription(write).performClick()
        waitText(write)
        assertEquals("tocar no + não começa a ouvir", before, voiceCount())
    }

    /** Escrever: segurar o "+" começa a ouvir (o outro gesto), sem abrir o campo de escrever. */
    @Test fun escreverSegurarAbreAVoz() {
        show(base.copy(barButton = AppSettings.BAR_WRITE)) { CryoRoot(null) }
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(write).fetchSemanticsNodes().isNotEmpty() }
        val before = voiceCount()
        rule.onNodeWithContentDescription(write).performTouchInput { longClick() }
        rule.waitUntil(10_000) { voiceCount() == before + 1 }
        assertTrue(rule.onAllNodesWithText(write).fetchSemanticsNodes().isEmpty())
    }

    /** Ajustes › Aparência: a escolha fica guardada na hora, e a frase de baixo explica os dois gestos. */
    @Config(qualifiers = "+w393dp-h1400dp-xxhdpi")
    @Test fun aEscolhaEmAparencia() {
        show(null) { SettingsScreen() }
        waitText(Res.s(R.string.bar_button_title))
        waitText(Res.s(R.string.bar_button_voice_sub))
        rule.onNodeWithText(Res.s(R.string.bar_button_write)).performScrollTo().performClick()
        rule.waitUntil(10_000) { runBlocking { c.settings.current().barButton } == AppSettings.BAR_WRITE }
        waitText(Res.s(R.string.bar_button_write_sub))
        captureScreenRoboImage("screenshots/154_ajustes_botao_do_meio.png")
        rule.onNodeWithText(Res.s(R.string.bar_button_voice)).performScrollTo().performClick()
        rule.waitUntil(10_000) { runBlocking { c.settings.current().barButton } == AppSettings.BAR_VOICE }
    }

    /** A lição do guia sobre a voz fala do microfone ou, com o "+", do segurar. */
    @Test fun aLicaoDaVozAcompanha() {
        show(base.copy(barButton = AppSettings.BAR_WRITE)) { LearnScreen() }
        waitText(Res.s(R.string.lesson_voice_x_write))
        assertTrue(rule.onAllNodesWithText(Res.s(R.string.lesson_voice_x)).fetchSemanticsNodes().isEmpty())
    }
}
