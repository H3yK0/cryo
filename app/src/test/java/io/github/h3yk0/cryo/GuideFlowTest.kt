// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.GuideStore
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.domain.GuideCount
import io.github.h3yk0.cryo.domain.GuidePlace
import io.github.h3yk0.cryo.domain.GuidePlanner
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.CryoRoot
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.guideFacts
import io.github.h3yk0.cryo.ui.components.titleRes
import io.github.h3yk0.cryo.ui.learn.DemoState
import io.github.h3yk0.cryo.ui.learn.demoStateForTests
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.time.LocalDate
import kotlin.math.abs

/**
 * RF-GUI-01, 05, 06, 07 e (2.0) 11: o caderninho do guia, o cartão da dica com os três botões ("Agora não", "Ir para" e
 * "Me mostra como"), o destaque, a demonstração aberta pela dica e pela lista, e a tela "Aprender o Cryo" (imagens 89–91).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class GuideFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val day = LocalDate.now()
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false, userName = "Marina")
    private val states = ArrayList<DemoState>()

    @Before fun setUp() {
        io.github.h3yk0.cryo.domain.engine.EngineRunner.inline = true
        demoStateForTests = { states += it }
        c = AppContainer(app)
        // O DataStore não zera entre testes: o backup automático de outro teste mudaria qual dica vem primeiro.
        runBlocking { c.autoBackup.clear(); seed(c, day) }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
    }

    @After fun tearDown() { demoStateForTests = null }

    /** Liga o guia como num celular em uso: a chave ligada e o app aberto pela primeira vez há um bom tempo. */
    private fun guideOn() {
        app.getSharedPreferences(GuideStore.FILE, Context.MODE_PRIVATE).edit().putLong("first", System.currentTimeMillis() - 3_600_000L).commit()
        c.guide.enabled = true
    }

    private fun showApp() {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides settings, LocalFixedToday provides day) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { CryoRoot(null) }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun has(t: String) = rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun waitText(t: String) = rule.waitUntil(10_000) { has(t) }
    private fun waitGone(t: String) = rule.waitUntil(10_000) { !has(t) }

    /**
     * Espera a demonstração abrir e a pausa logo no começo (ela só começa a andar quando a cena fica medida): assim as
     * esperas do teste, que adiantam o relógio até a tela parar, não a tocam até o fim.
     */
    private fun openedDemo(): DemoState {
        rule.waitUntil(10_000) { ShadowLooper.idleMainLooper(); states.isNotEmpty() }
        val s = states.last()
        rule.runOnUiThread { s.playing = false }
        rule.waitForIdle()
        return s
    }

    private fun caption(s: DemoState, i: Int) = Res.s(R.string.demo_caption, i + 1, s.demo.steps[i].caption)

    /** RF-GUI-07: nos testes (e com a chave desligada) nenhuma dica aparece e nada é anotado como mostrado. */
    @Test fun desligadoOGuiaNaoFala() {
        assertFalse("o TestApp desliga o guia", c.guide.enabled)
        showApp()
        waitText("Saldo em contas")
        assertFalse(has("Dica do Cryo"))
        assertTrue(c.guide.log().tipDays.isEmpty())
    }

    /**
     * RF-GUI-03/05: a dica sobe acima da barra, conta para o dia na hora, e "Agora não" a fecha sem outra em seguida. A
     * lição sem demonstração (RF-GUI-11) fica com dois botões: "Agora não" e "Ir para", o principal.
     */
    @Test fun aDicaApareceEAgoraNaoFecha() {
        guideOn()
        val expected = runBlocking { GuidePlanner.next(guideFacts(c, day), c.guide.log(), day, GuidePlace.HOME) }!!
        // Com os dados de exemplo (muitos lançamentos e nenhuma cópia), quem fala primeiro é o backup.
        assertEquals(Lesson.BACKUP, expected)
        showApp()
        waitText("Dica do Cryo")
        assertTrue(has(Res.s(expected.titleRes())))
        assertEquals(listOf(day.toEpochDay()), c.guide.log().tipDays)
        assertEquals(1, c.guide.log().lessons[expected]?.shown)
        rule.onNodeWithText(Res.s(R.string.guide_go)).assertHasClickAction()
        assertFalse("sem demonstração, sem o \"Me mostra como\"", has(Res.s(R.string.guide_show_how)))
        rule.onNodeWithText("Agora não").performClick()
        waitGone("Dica do Cryo")
        assertEquals(1, c.guide.log().laterStreak)
        // Trocar de aba no mesmo dia não traz outra dica.
        rule.onNodeWithText("Extrato").performClick()
        rule.waitForIdle()
        assertFalse(has("Dica do Cryo"))
        assertEquals(1, c.guide.log().tipDays.size)
    }

    /** RF-GUI-05: Voltar fecha a dica (vale como "Agora não") e o app continua onde estava. */
    @Test fun voltarFechaADica() {
        guideOn()
        showApp()
        waitText("Dica do Cryo")
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        waitGone("Dica do Cryo")
        assertEquals(1, c.guide.log().laterStreak)
        assertTrue(has("Saldo em contas"))
    }

    /**
     * RF-GUI-11 (2.0): a lição com demonstração mostra os três botões, na ordem da prévia aprovada: "Agora não" no
     * começo, "Ir para" e "Me mostra como" (o principal, com o ▶) no fim. Nenhum sai da tela. A imagem 89 é este cartão.
     */
    @Test fun osTresBotoesDoCartao() {
        guideOn()
        // O backup já foi visto: agora a vez é da primeira lição do primeiro degrau (que tem demonstração).
        c.guide.markSeen(Lesson.BACKUP)
        showApp()
        waitText("Dica do Cryo")
        assertTrue(has(Res.s(Lesson.PHRASE.titleRes())))
        fun bounds(t: String): Rect = rule.onNodeWithText(t).assertHasClickAction().fetchSemanticsNode().boundsInRoot
        val later = bounds(Res.s(R.string.guide_later))
        val go = bounds(Res.s(R.string.guide_go))
        val show = bounds(Res.s(R.string.guide_show_how))
        // Na ordem de leitura: na mesma linha, da esquerda para a direita; não cabendo, a linha de baixo depois.
        fun before(a: Rect, b: Rect) = a.bottom <= b.top + 1f || (abs(a.center.y - b.center.y) < 2f && a.right <= b.left + 1f)
        assertTrue("\"Agora não\" antes de \"Ir para\": $later $go", before(later, go))
        assertTrue("\"Ir para\" antes de \"Me mostra como\": $go $show", before(go, show))
        val width = rule.onRoot().fetchSemanticsNode().size.width
        for (r in listOf(later, go, show)) assertTrue("dentro da tela: $r", r.left >= 0f && r.right <= width)
        captureScreenRoboImage("screenshots/89_dica_do_guia.png")
    }

    /**
     * RF-GUI-05 e 11: "Ir para" (até a 1.9, "Me mostra") dá a lição como vista e contorna o ponto na tela, sem abrir a
     * demonstração; um toque fecha o destaque.
     */
    @Test fun irParaDestacaOPonto() {
        guideOn()
        // O backup já foi visto: agora a vez é da primeira lição do primeiro degrau, que mora no Início.
        c.guide.markSeen(Lesson.BACKUP)
        showApp()
        waitText("Dica do Cryo")
        val title = Res.s(Lesson.PHRASE.titleRes())
        assertTrue(has(title))
        rule.onNodeWithText(Res.s(R.string.guide_go)).performClick()
        waitGone("Dica do Cryo")
        assertTrue(c.guide.log().lessons[Lesson.PHRASE]?.seen == true)
        assertTrue("\"Ir para\" abre a tela, não a demonstração", states.isEmpty())
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(title).fetchSemanticsNodes().isNotEmpty() }
        captureScreenRoboImage("screenshots/90_destaque_do_guia.png")
        rule.onNodeWithContentDescription(title).assertHasClickAction().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(title).fetchSemanticsNodes().isEmpty() }
        assertTrue(has("Saldo em contas"))
    }

    /**
     * RF-GUI-11 (2.0): "Me mostra como" dá a lição como vista (e zera os "Agora não" seguidos) e abre a demonstração no
     * primeiro passo, com os dados da pessoa; o X volta ao Início, sem outra dica no mesmo dia.
     */
    @Test fun meMostraComoAbreADemonstracao() {
        guideOn()
        c.guide.markSeen(Lesson.BACKUP)
        // Um "Agora não" de ontem: a dica de hoje ainda aparece, e ver a lição zera a conta.
        c.guide.markLater(day.minusDays(1))
        assertEquals(1, c.guide.log().laterStreak)
        showApp()
        waitText("Dica do Cryo")
        val title = Res.s(Lesson.PHRASE.titleRes())
        rule.onNodeWithText(Res.s(R.string.guide_show_how)).performClick()
        val demo = openedDemo()
        assertEquals(Lesson.PHRASE, demo.demo.lesson)
        assertTrue(c.guide.log().lessons[Lesson.PHRASE]?.seen == true)
        assertEquals(0, c.guide.log().laterStreak)
        waitText(caption(demo, 0))
        assertTrue("o nome da lição no alto", has(title))
        assertFalse(has("Dica do Cryo"))
        rule.onNodeWithContentDescription(Res.s(R.string.demo_close)).assertHasClickAction().performClick()
        waitText("Saldo em contas")
        assertFalse(has(caption(demo, 0)))
        // A dica do dia já saiu: voltar ao Início não traz outra.
        assertFalse(has("Dica do Cryo"))
        assertEquals(1, c.guide.log().tipDays.size)
    }

    /**
     * RF-GUI-06 e 11 (2.0): na lista, a lição com demonstração (o ▶ no fim; o leitor de tela diz "ver a demonstração")
     * abre a demonstração; no fim, "Ir para" fecha a demonstração e abre a tela da lição, com o destaque no ponto dela.
     */
    @Test fun naListaALicaoAbreADemonstracaoEOIrParaLeva() {
        showApp()
        waitText("Saldo em contas")
        rule.onNodeWithContentDescription("Perfil e ajustes").performClick()
        waitText("Todos os ajustes")
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Aprender o Cryo"))
        rule.onNodeWithText("Aprender o Cryo").performClick()
        waitText("Você já conhece")
        val title = Res.s(Lesson.PHRASE.titleRes())
        val row = rule.onNodeWithText(title).fetchSemanticsNode()
        assertEquals(Res.s(R.string.learn_watch_demo), row.config[SemanticsActions.OnClick].label)
        rule.onNodeWithText(title).performClick()
        val demo = openedDemo()
        assertEquals(Lesson.PHRASE, demo.demo.lesson)
        assertTrue(c.guide.log().lessons[Lesson.PHRASE]?.seen == true)
        waitText(caption(demo, 0))
        assertFalse("a lista ficou por baixo", has("Você já conhece"))
        // Direto para o fim: "Ver de novo" e "Ir para".
        rule.runOnUiThread { demo.jump(demo.demo.total) }
        waitText(Res.s(R.string.demo_replay))
        rule.onNodeWithText(Res.s(R.string.guide_go)).assertHasClickAction().performClick()
        // O Início com o destaque no campo da frase; a lista e a demonstração saíram da pilha.
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(title).fetchSemanticsNodes().isNotEmpty() }
        assertFalse(has(Res.s(R.string.demo_replay)))
        rule.onNodeWithContentDescription(title).performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(title).fetchSemanticsNodes().isEmpty() }
        waitText("Saldo em contas")
        rule.onNodeWithText("Extrato").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Início").performClick()
        waitText("Saldo em contas")
        assertFalse(has("Você já conhece"))
        assertFalse(has(Res.s(R.string.demo_close)))
    }

    /** RF-GUI-06: pelo perfil, a lista inteira com o que já se usa marcado; tocar numa lição a mostra de novo. */
    @Test fun aprenderOCryoPeloPerfil() {
        showApp()
        waitText("Saldo em contas")
        rule.onNodeWithContentDescription("Perfil e ajustes").performClick()
        waitText("Todos os ajustes")
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Aprender o Cryo"))
        rule.onNodeWithText("Aprender o Cryo").performClick()
        waitText("Você já conhece")
        waitText("Dicas do Cryo")
        captureScreenRoboImage("screenshots/91_aprender_o_cryo.png")
        val before = runBlocking { GuidePlanner.progress(guideFacts(c, day), c.guide.log()) }
        assertTrue("os dados de exemplo já usam várias coisas", before in 3 until GuidePlanner.total)
        // A lição da voz (ainda sem demonstração): a lista abre a tela da lição, o Início, e contorna o botão do meio da barra.
        val voice = Res.s(Lesson.VOICE.titleRes())
        rule.onNodeWithText(voice).performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(voice).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(c.guide.log().lessons[Lesson.VOICE]?.seen == true)
        assertEquals(before + 1, runBlocking { GuidePlanner.progress(guideFacts(c, day), c.guide.log()) })
        rule.onNodeWithContentDescription(voice).performClick()
        waitText("Saldo em contas")
        // O Início ficou limpo: ir a outra aba e voltar não reabre a lista.
        rule.onNodeWithText("Extrato").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Início").performClick()
        waitText("Saldo em contas")
        assertFalse(has("Você já conhece"))
    }

    /** RF-GUI-01: o caderninho só tem chaves de lição e de tela, números, dias e sim/não. Nenhum valor, nome ou descrição. */
    @Test fun oCaderninhoSoGuardaContagensEDias() {
        val prefs = app.getSharedPreferences(GuideStore.FILE, Context.MODE_PRIVATE)
        val store = GuideStore(prefs)
        store.enabled = true
        assertEquals(0L, store.minutesSinceFirstOpen(1_000_000L))
        assertEquals(3L, store.minutesSinceFirstOpen(1_000_000L + 3 * 60_000L))
        store.markShown(Lesson.BACKUP, day)
        store.markLater(day)
        store.markSeen(Lesson.VOICE)
        store.markMoment(day)
        repeat(3) { store.count(GuideCount.INSIGHTS) }
        store.count(GuideCount.PHRASE)
        // O que foi escrito é o que se lê de volta.
        val g = store.log()
        assertEquals(1, g.lessons[Lesson.BACKUP]?.shown)
        assertEquals(day.toEpochDay(), g.lessons[Lesson.BACKUP]?.day)
        assertTrue(g.lessons[Lesson.VOICE]?.seen == true)
        assertEquals(listOf(day.toEpochDay()), g.tipDays)
        assertEquals(day.toEpochDay(), g.momentDay)
        assertEquals(3, g.counts[GuideCount.INSIGHTS])
        assertEquals(1, g.counts[GuideCount.PHRASE])
        // Dar a lição como vista ("Ir para", "Me mostra como" ou a lista) zera a conta dos "Agora não" seguidos.
        assertEquals(0, g.laterStreak)
        val key = Regex("^(enabled|first|tips|streak|paused|moment|[nds]_[A-Z_]+|c_[a-z]+)$")
        for ((k, v) in prefs.all) {
            assertTrue("chave estranha: $k", key.matches(k))
            when (v) {
                is Boolean, is Int, is Long -> Unit
                is String -> assertTrue("texto em $k", k == "tips" && Regex("^[0-9,]*$").matches(v))
                else -> throw AssertionError("tipo estranho em $k")
            }
        }
    }
}
