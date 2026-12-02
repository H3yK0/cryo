// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.SPONSORS_URL
import io.github.h3yk0.cryo.ui.screens.SettingsScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Ajustes da 1.8: "Apoiar o Cryo" com o GitHub Sponsors e o Buy Me a Coffee (RF-AJU-14), "Aprender o Cryo" no lugar de
 * "Como usar o Cryo" (RF-GUI-08) e o modo privacidade à vista sem o bloqueio (RF-BLQ-09).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class Settings18Test {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private lateinit var c: AppContainer

    @Before fun setUp() {
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking { c.lockSettings.setLock(false); c.lockSettings.setPrivacyMode(false) }
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides AppSettings(onboardingDone = true, dynamicColor = false),
                    LocalNav provides navigator,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { SettingsScreen() }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun scrollTo(t: String) {
        rule.waitUntil(10_000) { rule.onAllNodes(hasScrollToNodeAction()).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(t))
        rule.waitForIdle()
    }

    /** RF-AJU-14: a folha tem as duas opções, e o GitHub Sponsors abre a página no navegador. */
    @Test fun apoiarTemDuasOpcoes() {
        scrollTo("Apoiar o Cryo")
        rule.onNodeWithText("Apoiar o Cryo").performClick()
        rule.waitUntil(5_000) { rule.onAllNodesWithText("GitHub Sponsors").fetchSemanticsNodes().isNotEmpty() }
        assertTrue(rule.onAllNodesWithText("Buy Me a Coffee").fetchSemanticsNodes().isNotEmpty())
        rule.onNodeWithText("GitHub Sponsors").performClick()
        rule.waitForIdle()
        assertEquals(SPONSORS_URL, shadowOf(rule.activity).nextStartedActivity?.data?.toString())
    }

    /** RF-GUI-08: em Sobre, só "Aprender o Cryo" (o passeio mora lá dentro). */
    @Test fun aprenderNoLugarDeComoUsar() {
        scrollTo("Aprender o Cryo")
        assertTrue(rule.onAllNodesWithText("Como usar o Cryo").fetchSemanticsNodes().isEmpty())
    }

    /** RF-BLQ-09: sem o bloqueio do app, a chave do modo privacidade continua à vista. */
    @Test fun modoPrivacidadeSemOBloqueio() {
        scrollTo("Modo privacidade")
        assertTrue(rule.onAllNodesWithText("Modo privacidade").fetchSemanticsNodes().isNotEmpty())
        assertTrue(rule.onAllNodesWithText("Bloquear de novo").fetchSemanticsNodes().isEmpty())
    }
}
