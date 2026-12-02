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
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.InsightsScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * RF-MOT-18 (1.8, LA2) e ERR-072: o gráfico de "Como vou fechar o ano?" começa travado. Passar o dedo por cima dele rola a
 * tela; só depois de "Mexer no gráfico" ele pega o dedo, e "Pronto" trava de novo.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class YearChartLockTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = LocalDate.now()

    @Before fun setUp() {
        io.github.h3yk0.cryo.domain.engine.EngineRunner.inline = true
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking { seed(c, day) }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides AppSettings(onboardingDone = true, dynamicColor = false),
                    LocalNav provides navigator, LocalFixedToday provides day,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { InsightsScreen() }
                }
            }
        }
        rule.waitUntil(15_000) { rule.onAllNodes(hasScrollToNodeAction()).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasContentDescription("Gráfico do saldo previsto", substring = true))
        rule.waitForIdle()
    }

    private val chart get() = rule.onNode(hasContentDescription("Gráfico do saldo previsto", substring = true))
    private fun chartTop() = chart.fetchSemanticsNode().boundsInRoot.top

    /** ERR-072: travado, passar o dedo para cima por cima do gráfico rola a tela (antes o gráfico prendia o dedo). */
    @Test fun travadoORolarPassaPorCima() {
        val before = chartTop()
        chart.performTouchInput { swipeUp(startY = centerY, endY = top) }
        rule.waitForIdle()
        assertNotEquals("a tela rolou", before, chartTop())
    }

    /** RF-MOT-18: "Mexer no gráfico" destrava (o gráfico pega o dedo, a tela não rola); "Pronto" trava de novo. */
    @Test fun destravarEPronto() {
        rule.onNodeWithText("Mexer no gráfico").performClick()
        rule.waitForIdle()
        val before = chartTop()
        chart.performTouchInput { swipeUp(startY = centerY, endY = top) }
        rule.waitForIdle()
        assertEquals("o gráfico pegou o dedo", before, chartTop())
        rule.onNodeWithText("Pronto").performClick()
        rule.waitForIdle()
        assertEquals(1, rule.onAllNodesWithText("Mexer no gráfico").fetchSemanticsNodes().size)
    }
}
