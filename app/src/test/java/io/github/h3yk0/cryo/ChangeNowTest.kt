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
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.LocaleSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.AppLanguage
import io.github.h3yk0.cryo.domain.Inbox
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.engine.EngineOptions
import io.github.h3yk0.cryo.notify.AlertState
import io.github.h3yk0.cryo.notify.Sounds
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.AlertSettingsScreen
import io.github.h3yk0.cryo.ui.screens.reminderTime
import io.github.h3yk0.cryo.ui.screens.saveReminder
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/**
 * RNF-EST-02 (LA13 da 1.9): "o teste da mudança na hora". Muda uma coisa pelo caminho de verdade e confere a tela aberta,
 * sem sair e voltar. Cada caso é um defeito da LA13 (ERR-073, ERR-074, ERR-077, ERR-078, ERR-079).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h1700dp-xxhdpi")
class ChangeNowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private lateinit var c: AppContainer
    private val day = midMonthDay()

    @Before fun setUp() {
        c = AppContainer(app)
        runBlocking { seed(c, day) }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
    }

    @After fun tearDown() {
        LocaleSettings.setLanguage(app, null)
        LocaleSettings.setCurrency(app, null)
        LocaleSettings.install(app)
        Sounds.resetForTests()
    }

    private fun show(settings: AppSettings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false), content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides settings, LocalNav provides navigator, LocalFixedToday provides day,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { content() }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun waitFor(ms: Long = 8_000, condition: () -> Boolean) = rule.waitUntil(ms) {
        ShadowLooper.idleMainLooper()
        condition()
    }

    private fun exists(t: String) = rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty()

    /**
     * ERR-073: o horário escolhido na folha do lembrete aparece na hora em Ajustes › Avisos. Antes cada cópia do arquivo
     * dos avisos tinha o próprio contador: a folha salvava por uma cópia e a tela, que olhava outra, continuava no horário
     * antigo até a pessoa sair e voltar.
     */
    @Test fun horarioDoLembreteApareceNaHora() {
        AlertState(app).reminderMinutes = AlertState.DEFAULT_REMINDER
        show { AlertSettingsScreen() }
        waitFor { exists(reminderTime(AlertState.DEFAULT_REMINDER)) }
        val novo = 18 * 60 + 15
        // O mesmo caminho da folha: outra cópia do arquivo dos avisos guarda o horário.
        rule.runOnUiThread { saveReminder(app, novo) }
        waitFor { exists(reminderTime(novo)) }
        assertFalse(exists(reminderTime(AlertState.DEFAULT_REMINDER)))
        // E "Não lembrar" também aparece na hora.
        rule.runOnUiThread { saveReminder(app, null) }
        waitFor { !exists(reminderTime(novo)) }
    }

    /**
     * ERR-077: com "Esconder valores", a central de avisos (e o destaque do Início, que sai dela) não mostra os valores das
     * percepções do motor. Antes as frases vinham prontas com os valores e a central mostrava a frase como estava.
     */
    @Test fun centralEscondeValoresDasPercepcoes() {
        val acc = c.repo.snapshot.value!!.accounts.first().id
        // Uma cobrança repetida (mesma loja, mesmo valor, mesmo dia): o motor avisa, com o valor na frase.
        runBlocking {
            repeat(2) { c.repo.saveTx(Tx(type = TxType.EXPENSE, amount = 987_654, date = day, description = "Loja Repetida Teste", accountId = acc)) }
        }
        waitFor { c.repo.snapshot.value!!.txs.count { it.description == "Loja Repetida Teste" } == 2 }
        val s = c.repo.snapshot.value!!
        val report = c.engine.runBlocking(s, day, EngineOptions())
        val value = Money.format(987_654)
        val shown = Inbox.items(Ledger(s, day), report, null, hide = false)
        assertTrue("a cobrança repetida precisa estar na central para o teste valer", shown.any { value in it.text })
        val hidden = Inbox.items(Ledger(s, day), report, null, hide = true)
        assertEquals("com Esconder valores, nenhum valor das percepções", emptyList<String>(), hidden.map { it.text }.filter { value in it })
        assertTrue(hidden.any { Money.HIDDEN in it.text && it.key.startsWith("ins:dup:") })
    }

    /**
     * ERR-074: trocar a língua refaz as frases do motor. Antes o motor devolvia o resultado guardado (os mesmos dados) com
     * as frases na língua de antes, e a central ficava na língua velha até o app ser fechado à força.
     */
    @Test fun trocarALinguaRefazOMotor() {
        val s = c.repo.snapshot.value!!
        val pt = c.engine.runBlocking(s, day, EngineOptions())
        assertTrue(pt.insights.isNotEmpty())
        LocaleSettings.setLanguage(app, AppLanguage.EN)
        LocaleSettings.install(app)
        assertNull("o resultado em português não serve depois da troca", c.engine.cached(s, day, EngineOptions()))
        assertNull("nem para mostrar enquanto recalcula", c.engine.latest)
        val en = c.engine.runBlocking(s, day, EngineOptions())
        assertTrue(en.insights.isNotEmpty())
        assertEquals("nenhuma frase em português depois de trocar para o inglês", emptySet<String>(),
            en.insights.map { it.text }.toSet() intersect pt.insights.map { it.text }.toSet())
        // A moeda também: trocar a moeda refaz as frases (os valores saem no formato novo).
        LocaleSettings.setCurrency(app, "EUR")
        LocaleSettings.install(app)
        assertNull(c.engine.cached(s, day, EngineOptions()))
    }

    /**
     * ERR-078: ligar "Sons do Cryo" já carrega os sons. Antes eles só começavam a carregar no primeiro som pedido, e esse
     * primeiro som nunca tocava (o Android ainda não tinha terminado de ler o arquivo).
     */
    @Test fun ligarOsSonsJaCarregaOsSons() {
        Sounds.resetForTests()
        AlertState(app).sounds = false
        show { AlertSettingsScreen() }
        val label = io.github.h3yk0.cryo.domain.Res.s(R.string.alerts_sounds_on)
        rule.onNodeWithText(label).performScrollTo().performClick()
        waitFor { AlertState(app).sounds }
        assertTrue("os sons começam a carregar assim que a chave liga", Sounds.loading)
    }

    /**
     * ERR-079: o aviso "As notificações do Cryo estão desligadas" some assim que a pessoa permite as notificações nos
     * Ajustes do Android e volta para o Cryo. Antes a permissão só era conferida quando a tela era montada: o aviso
     * continuava lá até sair e voltar.
     */
    @Test fun avisoDePermissaoSomeAoVoltar() {
        val shadow = Shadows.shadowOf(app)
        shadow.denyPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        show { AlertSettingsScreen() }
        val notice = io.github.h3yk0.cryo.domain.Res.s(R.string.alerts_no_permission)
        waitFor { exists(notice) }
        // A pessoa vai aos Ajustes do Android (o Cryo sai da frente), permite e volta.
        rule.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        shadow.grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        rule.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        waitFor { !exists(notice) }
    }
}
