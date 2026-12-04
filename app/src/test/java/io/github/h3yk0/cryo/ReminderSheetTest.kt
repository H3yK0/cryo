// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.notify.AlertState
import io.github.h3yk0.cryo.ui.CryoRoot
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.AlertSettingsScreen
import io.github.h3yk0.cryo.ui.screens.ReminderTimeSheet
import io.github.h3yk0.cryo.ui.screens.reminderTime
import io.github.h3yk0.cryo.ui.screens.uses24Hour
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.Locale

/**
 * RF-AVI-12 (LA7 e LA12 da 1.9): a folha do horário do lembrete do dia. O relógio já vem aberto (a hora e o minuto que a
 * pessoa quiser), as sugestões só mexem nele e nada é salvo antes do "Salvar" (ERR-085), na folha sozinha, em
 * Ajustes › Avisos e sons e na primeira abertura; e o relógio segue o jeito de ler as horas da língua (ERR-086).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h1700dp-xxhdpi")
class ReminderSheetTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val day = midMonthDay()
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)
    private val title = "Quando eu te lembro de anotar?"

    private fun sheet(current: Int?, chosen: MutableList<Int?>, onDismiss: () -> Unit = {}) {
        rule.setContent { CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) { ReminderTimeSheet(current, onDismiss) { chosen += it } } }
        rule.waitForIdle()
    }

    private fun screen(c: AppContainer, content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides settings, LocalNav provides navigator, LocalFixedToday provides day) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { content() }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun waitFor(ms: Long = 15_000, condition: () -> Boolean) = rule.waitUntil(ms) {
        ShadowLooper.idleMainLooper()
        condition()
    }

    private fun exists(t: String, substring: Boolean = false) = rule.onAllNodesWithText(t, substring = substring).fetchSemanticsNodes().isNotEmpty()

    /** A hora e o minuto que o relógio mostra no alto (no relógio de 24 horas do português, "20" e "30"). */
    private fun clockShows(minutes: Int) = exists("%02d".format(minutes / 60)) && exists("%02d".format(minutes % 60))

    /** Um número do mostrador do relógio (a hora ou o minuto), pelo que o leitor de tela fala: "7 horas", "45 minutos". */
    private fun dial(n: Int) = rule.onNode(
        hasClickAction() and SemanticsMatcher("o $n do mostrador") { node ->
            node.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }.any { it.startsWith("$n ") }
        },
    )

    private fun save() {
        rule.onNodeWithText("Salvar").performScrollTo().performClick()
        rule.waitForIdle()
    }

    /**
     * ERR-085 (LA7 da 1.9): tocar numa sugestão só leva o relógio até ela; a folha continua aberta e nada é salvo antes do
     * "Salvar". Antes, o toque na sugestão já salvava e fechava a folha ("vai direto").
     */
    @Test fun sugestaoSoMexeNoRelogio() {
        val chosen = mutableListOf<Int?>()
        var closed = false
        sheet(AlertState.DEFAULT_REMINDER, chosen) { closed = true }
        assertTrue("o relógio já vem aberto, no horário de agora", clockShows(AlertState.DEFAULT_REMINDER))

        rule.onNodeWithText(reminderTime(12 * 60)).performClick()
        rule.waitForIdle()
        assertTrue("tocar numa sugestão não pode salvar", chosen.isEmpty())
        assertFalse("nem fechar a folha", closed)
        assertTrue(exists(title))
        assertTrue("a sugestão leva o relógio até ela", clockShows(12 * 60))

        // Mudar de ideia: outra sugestão, e de novo nada é salvo.
        rule.onNodeWithText(reminderTime(22 * 60)).performClick()
        rule.waitForIdle()
        assertTrue(chosen.isEmpty())
        assertTrue(clockShows(22 * 60))

        save()
        assertEquals(listOf<Int?>(22 * 60), chosen)
    }

    /** LA12 da 1.9: a hora e o minuto livres, direto no relógio, sem passar por "Outro horário". */
    @Test fun horaEMinutoLivresNoRelogio() {
        val chosen = mutableListOf<Int?>()
        sheet(AlertState.DEFAULT_REMINDER, chosen)
        dial(7).performClick()
        rule.waitForIdle()
        // Depois da hora, o minuto (o relógio passa sozinho para os minutos; o toque no "30" do alto garante).
        rule.onNodeWithText("30").performClick()
        rule.waitForIdle()
        dial(45).performClick()
        rule.waitForIdle()
        assertTrue("nada é salvo enquanto a pessoa mexe no relógio", chosen.isEmpty())
        assertTrue(clockShows(7 * 60 + 45))
        save()
        assertEquals(listOf<Int?>(7 * 60 + 45), chosen)
    }

    /** "Não quero lembrete" continua embaixo e desliga o lembrete. */
    @Test fun naoQueroLembreteDesliga() {
        val chosen = mutableListOf<Int?>()
        sheet(18 * 60, chosen)
        assertTrue("abre no horário que já estava", clockShows(18 * 60))
        rule.onNodeWithText("Não quero lembrete").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals(listOf<Int?>(null), chosen)
    }

    /** ERR-085 em Ajustes › Avisos e sons: a sugestão não muda o horário guardado; o "Salvar" muda, e a tela mostra na hora. */
    @Test fun ajustesSoMudamNoSalvar() {
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        AlertState(app).reminderMinutes = AlertState.DEFAULT_REMINDER
        screen(AppContainer(app)) { AlertSettingsScreen() }
        waitFor { exists(reminderTime(AlertState.DEFAULT_REMINDER), substring = true) }
        rule.onNodeWithText("Horário").performClick()
        waitFor { exists(title) }

        rule.onNodeWithText(reminderTime(12 * 60)).performClick()
        rule.waitForIdle()
        assertEquals("tocar numa sugestão não pode salvar", AlertState.DEFAULT_REMINDER, AlertState(app).reminderMinutes)
        assertTrue("nem fechar a folha", exists(title))

        save()
        waitFor { !exists(title) }
        assertEquals(12 * 60, AlertState(app).reminderMinutes)
        waitFor { exists(reminderTime(12 * 60), substring = true) }
    }

    /** ERR-085 na primeira abertura (RF-AVI-11): a pergunta só é respondida no "Salvar" (ou no "Não quero lembrete"). */
    @Test fun primeiraAberturaSoGuardaNoSalvar() {
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val c = AppContainer(app)
        runBlocking { seed(c, day) }
        waitFor { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
        val state = AlertState(app)
        state.reminderMinutes = AlertState.DEFAULT_REMINDER
        state.reminderAsked = false
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides settings, LocalFixedToday provides day) { CryoRoot(null) }
            }
        }
        waitFor { exists(title) }

        rule.onNodeWithText(reminderTime(18 * 60)).performClick()
        rule.waitForIdle()
        assertEquals("tocar numa sugestão não pode salvar", AlertState.DEFAULT_REMINDER, AlertState(app).reminderMinutes)
        assertFalse("a pergunta continua sem resposta", AlertState(app).reminderAsked)
        assertTrue("e a folha continua aberta", exists(title))

        save()
        waitFor { !exists(title) }
        assertEquals(18 * 60, AlertState(app).reminderMinutes)
        assertTrue(AlertState(app).reminderAsked)
    }

    /**
     * ERR-086: o relógio segue o jeito de ler as horas da língua. Antes a conta procurava as letras A e P no horário
     * escrito: o coreano ("오후 12:00") e o árabe ("12:00 م") abriam o relógio de 24 horas, e o resto do app mostrava as
     * horas com o "da tarde".
     */
    @Test fun relogioSegueAsHorasDaLingua() {
        for (tag in listOf("pt-BR", "es-ES", "fr-FR", "de-DE", "it-IT", "ja-JP", "zh-CN", "ru-RU", "uk-UA", "he-IL")) {
            assertTrue("$tag lê as horas de 0 a 23", uses24Hour(Locale.forLanguageTag(tag)))
        }
        for (tag in listOf("en-US", "ko-KR", "ar-SA", "hi-IN")) {
            assertFalse("$tag lê as horas com o \"da tarde\"", uses24Hour(Locale.forLanguageTag(tag)))
        }
    }
}
