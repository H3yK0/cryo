// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.app.LocaleManager
import android.app.NotificationManager
import android.content.res.Configuration
import android.os.LocaleList
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceRemoteViews
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.LocaleSettings
import io.github.h3yk0.cryo.data.SampleData
import io.github.h3yk0.cryo.data.SettingsRepository
import io.github.h3yk0.cryo.domain.AppLanguage
import io.github.h3yk0.cryo.domain.AppLocale
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.WidgetConfig
import io.github.h3yk0.cryo.domain.WidgetContents
import io.github.h3yk0.cryo.domain.engine.EngineOptions
import io.github.h3yk0.cryo.notify.Alerts
import io.github.h3yk0.cryo.ui.components.Festive
import io.github.h3yk0.cryo.ui.widget.WidgetTheme
import io.github.h3yk0.cryo.ui.widget.WidgetUi
import io.github.h3yk0.cryo.ui.widget.WidgetUpdates
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.time.LocalDate
import java.util.Locale

/**
 * RF-LNG-12 (LA1 e LA13 da 1.9) no app de verdade: trocar a língua, por dentro do Cryo ou pelo Android, muda tudo na hora,
 * sem fechar o app: as telas, as frases do motor (ERR-074), os nomes dos canais de aviso e o widget (ERR-076) e a língua
 * das regras quando o celular muda com o app aberto ou quando a pessoa escolhe a língua do Cryo nos Ajustes do Android 13+
 * (ERR-075). Também com o bloqueio "Na hora" e no modo de teste, como prometido na DLA da 1.9 (PRD 11.1e, LA1).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "+w393dp-h2000dp-xxhdpi")
class LocaleFollowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val app get() = rule.activity.application as CryoApp
    private val day = midMonthDay()

    @Before fun setUp() {
        Festive.enabled = false
        io.github.h3yk0.cryo.data.GuideStore(ApplicationProvider.getApplicationContext<android.app.Application>()).enabled = false
        runBlocking {
            val r = app.real
            r.settings.clear()
            SettingsRepository(app, sandbox = true).clear()
            io.github.h3yk0.cryo.notify.AlertState(app).reminderAsked = true
            markMonthClosedSeen(app)
            SampleData.fill(r.repo, day)
            r.settings.setDefaultAccount(r.repo.loadOnce().accounts.first().id)
            r.settings.setOnboardingDone(true)
        }
        waitFor { (app.real.repo.snapshot.value?.txs?.size ?: 0) > 50 }
        waitText(Res.s(R.string.prf_open), description = true)
    }

    @After fun tearDown() {
        LocaleSettings.setLanguage(app, null)
        LocaleSettings.setCurrency(app, null)
        runCatching { app.localeChanged() }
        app.real.dev.enabled = false // também sai do modo de teste
        runBlocking { app.real.settings.clear(); SettingsRepository(app, sandbox = true).clear() }
    }

    private fun waitFor(ms: Long = 15_000, condition: () -> Boolean) = rule.waitUntil(ms) {
        ShadowLooper.idleMainLooper()
        condition()
    }

    private fun exists(t: String) = rule.onAllNodesWithText(t).fetchSemanticsNodes().isNotEmpty()
    private fun waitText(t: String, description: Boolean = false) = waitFor {
        if (description) rule.onAllNodes(androidx.compose.ui.test.hasContentDescription(t)).fetchSemanticsNodes().isNotEmpty() else exists(t)
    }

    /** Início › perfil › Todos os ajustes (os textos na língua de agora). */
    private fun openSettings() {
        rule.onNodeWithContentDescription(Res.s(R.string.prf_open)).performClick()
        waitText(Res.s(R.string.prf_all_settings))
        rule.onAllNodesWithText(Res.s(R.string.prf_all_settings)).onFirst().performScrollTo().performClick()
        waitText(Res.s(R.string.locale_language_title))
    }

    /**
     * Ajustes › Idioma › [lang], pela folha de verdade, e espera a tela recriada. A tela nova precisa estar nos Ajustes, na
     * língua nova, e nunca no bloqueio: a recriação é do próprio Cryo, não é sair do app (com "Na hora", contaria).
     */
    private fun pickLanguage(lang: AppLanguage) {
        val title = Res.s(R.string.locale_language_title)
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(title))
        rule.onAllNodesWithText(title).onFirst().performClick()
        waitFor { exists(lang.nativeName) }
        // Na volta ao português há duas linhas com o nome (a do celular e a da língua): a da língua é a última.
        rule.onAllNodesWithText(lang.nativeName).onLast().performScrollTo().performClick()
        val locked = { exists(Res.s(R.string.onboarding_cryo_bloqueado)) }
        waitFor { AppLocale.language == lang && (exists(Res.s(R.string.locale_language_title)) || locked()) }
        assertFalse("${lang.name}: trocar a língua pediu o desbloqueio", locked())
    }

    /**
     * Espera os pedidos de refazer o widget pararem por 3 s: a atualização que os dados do começo do teste pedem (2 s depois
     * da última mudança) já passou, e o que vier depois é só da troca de língua.
     */
    private fun widgetQuiet() {
        var last = WidgetUpdates.requests.get()
        var since = System.currentTimeMillis()
        waitFor(20_000) {
            val n = WidgetUpdates.requests.get()
            if (n != last) { last = n; since = System.currentTimeMillis() }
            System.currentTimeMillis() - since > 3_000
        }
    }

    /** As frases do motor com os dados de agora, na língua de agora. */
    private fun insights(): Set<String> {
        val s = app.real.repo.snapshot.value!!
        return app.real.engine.runBlocking(s, day, EngineOptions()).insights.map { it.text }.toSet()
    }

    private fun channelName(): String =
        app.getSystemService(NotificationManager::class.java).getNotificationChannel(Alerts.Channel.BILLS.id).name.toString()

    /**
     * As 14 línguas pela folha de Ajustes › Idioma, uma depois da outra, sem sair da tela: a cada troca a tela fica na língua
     * nova, o motor não devolve as frases da língua anterior (nem guardadas, nem "enquanto recalcula"), o canal de aviso
     * muda de nome e o widget é mandado refazer. Antes as frases do motor ficavam na língua velha até o app ser fechado à
     * força (ERR-074).
     */
    @Test fun quatorzeLinguasPelaFolha() {
        widgetQuiet()
        openSettings()
        var before = insights()
        assertTrue("os dados de exemplo precisam dar frases do motor", before.isNotEmpty())
        val order = AppLanguage.entries.filter { it != AppLanguage.PT_BR } + AppLanguage.PT_BR
        for (lang in order) {
            val widget = WidgetUpdates.requests.get()
            pickLanguage(lang)
            // O widget na tela inicial é refeito na língua nova (ERR-076): antes ficava na língua velha até a próxima
            // mudança nos dados ou a atualização de hora em hora do Android.
            waitFor { WidgetUpdates.requests.get() > widget }

            val s = app.real.repo.snapshot.value!!
            assertNull("${lang.name}: o motor devolveu o resultado guardado na língua anterior", app.real.engine.cached(s, day, EngineOptions()))
            val showing = app.real.engine.latest
            assertTrue("${lang.name}: frases da língua anterior enquanto recalcula", showing == null || showing.insights.none { it.text in before })
            assertEquals("${lang.name}: o canal de aviso ficou com o nome antigo", Res.s(R.string.channel_bills), channelName())
            val now = insights()
            assertTrue("${lang.name}: sem frases do motor", now.isNotEmpty())
            assertEquals("${lang.name}: frases repetidas da língua anterior", emptySet<String>(), now intersect before)
            before = now
        }
        assertEquals(AppLanguage.PT_BR, LocaleSettings.chosenLanguage(app))
    }

    /**
     * Com o bloqueio "Na hora" (RF-BLQ-02), trocar a língua não pede o desbloqueio e a tela continua nos Ajustes, na língua
     * nova: a tela recriada pelo próprio Cryo não conta como sair do app.
     */
    @Test fun comOBloqueioNaHora() {
        runBlocking { app.real.settings.setLock(true); app.real.settings.setLockAfter(0) }
        app.unlocked = true
        waitFor { rule.activity.lockAfterNow == 0 }
        openSettings()
        pickLanguage(AppLanguage.EN)
        assertTrue("os Ajustes na língua nova", exists(Res.s(R.string.locale_language_title)))
        assertTrue(app.unlocked)
        // E de volta, ainda com o bloqueio ligado.
        pickLanguage(AppLanguage.PT_BR)
        assertTrue(app.unlocked)
    }

    /**
     * No modo de teste (modo desenvolvedor), trocar a língua continua no modo de teste, a faixa do modo de teste vem na
     * língua nova e o motor dos dados de exemplo também não devolve o resultado guardado na língua anterior (ERR-074).
     */
    @Test fun noModoDeTeste() {
        app.real.dev.enabled = true
        runBlocking { app.prepareTestData() }
        app.switchData(true)
        rule.activityRule.scenario.recreate()
        waitFor(20_000) { app.container.sandbox && exists(Res.s(R.string.dev_modo_teste_dados_exemplo)) }
        waitFor { (app.container.repo.snapshot.value?.txs?.size ?: 0) > 50 }
        openSettings()
        val test = app.container
        val ts = test.repo.snapshot.value!!
        val today = LocalDate.now()
        val pt = test.engine.runBlocking(ts, today, EngineOptions())
        assertNotNull("o resultado fica guardado enquanto nada muda", test.engine.cached(ts, today, EngineOptions()))
        pickLanguage(AppLanguage.ES)
        assertTrue("trocar a língua saiu do modo de teste", app.container.sandbox)
        assertNull("o motor dos dados de exemplo devolveu a língua anterior", test.engine.cached(ts, today, EngineOptions()))
        val es = test.engine.runBlocking(ts, today, EngineOptions())
        assertEquals("frases repetidas da língua anterior", emptySet<String>(),
            es.insights.map { it.text }.toSet() intersect pt.insights.map { it.text }.toSet())
        // De volta às abas (a faixa do modo de teste fica nelas), a faixa já vem na língua nova.
        val strip = Res.s(R.string.dev_modo_teste_dados_exemplo)
        repeat(4) {
            if (!exists(strip)) {
                rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
                rule.waitForIdle()
            }
        }
        waitFor { exists(strip) }
        assertTrue(app.container.sandbox)
    }

    /** Os textos do widget de verdade (o RemoteViews que o Glance entrega ao Android), no 4×4, com os dados de agora. */
    @OptIn(androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi::class)
    private fun widgetTexts(): List<String> {
        val content = WidgetContents.of(Ledger(app.real.repo.snapshot.value!!, day), WidgetConfig())
        val rv = runBlocking { GlanceRemoteViews().compose(app, DpSize(260.dp, 300.dp)) { WidgetTheme { WidgetUi(content) } } }.remoteViews
        val out = mutableListOf<String>()
        fun walk(v: View) {
            if (v is TextView) out += v.text.toString()
            if (v is ViewGroup) for (i in 0 until v.childCount) walk(v.getChildAt(i))
        }
        walk(rv.apply(app, FrameLayout(app)))
        return out
    }

    /**
     * ERR-076: trocar a língua pela folha manda refazer o widget, e o widget refeito sai na língua nova (o número principal
     * e o "Lançar"), sem nada da língua anterior.
     */
    @Test fun oWidgetAcompanha() {
        val ptTexts = widgetTexts()
        val ptLabel = Res.s(R.string.month_end)
        val ptEntry = Res.s(R.string.widget_entry)
        assertTrue("o widget em português antes da troca: $ptTexts", ptLabel in ptTexts && ptEntry in ptTexts)
        widgetQuiet()
        openSettings()
        val asked = WidgetUpdates.requests.get()
        pickLanguage(AppLanguage.EN)
        waitFor { WidgetUpdates.requests.get() > asked }
        val enTexts = widgetTexts()
        assertTrue("o widget na língua nova: $enTexts", Res.s(R.string.month_end) in enTexts && Res.s(R.string.widget_entry) in enTexts)
        assertFalse("o widget com textos da língua anterior: $enTexts", ptLabel in enTexts || ptEntry in enTexts)
    }

    private fun configWith(locale: Locale) = Configuration(app.resources.configuration).apply { setLocales(LocaleList(locale)) }

    /**
     * ERR-075: a língua do celular muda com o Cryo aberto (a pessoa segue o celular). O Android avisa o app; antes as regras
     * continuavam na língua antiga e a tela recriada saía misturada (o que vem das regras numa língua, o resto na outra).
     */
    @Test fun linguaDoCelularMudaComOAppAberto() {
        assertNull(LocaleSettings.chosenLanguage(app))
        assertEquals(AppLanguage.PT_BR, AppLocale.language)
        rule.runOnUiThread { app.onConfigurationChanged(configWith(Locale.US)) }
        assertEquals(AppLanguage.EN, AppLocale.language)
        assertEquals("as regras na língua nova", "Settings", Res.s(R.string.settings))
        assertEquals("o canal de aviso também", Res.s(R.string.channel_bills), channelName())
        assertNull("seguir o celular continua sendo a escolha", LocaleSettings.chosenLanguage(app))
        rule.runOnUiThread { app.onConfigurationChanged(configWith(Locale.forLanguageTag("pt-BR"))) }
        assertEquals(AppLanguage.PT_BR, AppLocale.language)
    }

    /**
     * ERR-075: no Android 13+, a língua escolhida em Ajustes do Android › Apps › Cryo › Idioma passa a valer, mesmo com uma
     * língua escolhida antes dentro do Cryo; "Padrão do sistema" volta a seguir o celular. Antes a página do Android não
     * fazia nada quando havia uma escolha feita no Cryo.
     */
    @Test fun idiomaDoAppNoAndroid13() {
        LocaleSettings.setLanguage(app, AppLanguage.DE)
        rule.runOnUiThread { app.localeChanged() }
        assertEquals(AppLanguage.DE, AppLocale.language)
        val lm = app.getSystemService(LocaleManager::class.java)
        lm.applicationLocales = LocaleList.forLanguageTags("es")
        rule.runOnUiThread { app.onConfigurationChanged(configWith(Locale.forLanguageTag("es"))) }
        assertEquals("a escolha do Android vence a de antes", AppLanguage.ES, LocaleSettings.chosenLanguage(app))
        assertEquals(AppLanguage.ES, AppLocale.language)
        assertEquals(Res.s(R.string.channel_bills), channelName())
        // A mesma escolha avisada de novo (o Android avisa a cada mudança de configuração) não muda nada.
        LocaleSettings.setLanguage(app, AppLanguage.FR)
        rule.runOnUiThread { app.onConfigurationChanged(configWith(Locale.forLanguageTag("es"))) }
        assertEquals("só uma mudança na página do Android conta", AppLanguage.FR, LocaleSettings.chosenLanguage(app))
        // "Padrão do sistema": volta a seguir o celular.
        lm.applicationLocales = LocaleList.getEmptyLocaleList()
        rule.runOnUiThread { app.onConfigurationChanged(configWith(Locale.forLanguageTag("pt-BR"))) }
        assertNull(LocaleSettings.chosenLanguage(app))
        assertEquals(AppLanguage.PT_BR, AppLocale.language)
    }
}
