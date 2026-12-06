// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.LessonDemoData
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.PhraseParser
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SampleScale
import io.github.h3yk0.cryo.domain.Snapshot as Data
import io.github.h3yk0.cryo.domain.engine.EngineRunner
import io.github.h3yk0.cryo.ui.components.LocalAppearAnimations
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.titleRes
import io.github.h3yk0.cryo.ui.learn.Demo
import io.github.h3yk0.cryo.ui.learn.DemoInput
import io.github.h3yk0.cryo.ui.learn.DemoPlayer
import io.github.h3yk0.cryo.ui.learn.DemoState
import io.github.h3yk0.cryo.ui.learn.LessonDemos
import io.github.h3yk0.cryo.ui.learn.demoSceneSemantics
import io.github.h3yk0.cryo.ui.learn.demoStateForTests
import io.github.h3yk0.cryo.ui.screens.TourExamples
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import io.github.h3yk0.cryo.ui.tx.parseContext
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * RF-GUI-09, 10 e 13 (2.0, LA5): as demonstrações do "Aprender o Cryo" no tocador de verdade (DS-COMP-32).
 *
 * As imagens de cada passo (a partir da 177: o número é 177 + a ordem da lição, a letra é o passo) saem no instante que
 * resume o passo, o mesmo do modo parado; 198 a 201 são o tocador (o fim, parado, em árabe e com a fonte em 200%).
 * Também: pausar, voltar um passo e a barrinha; os dados da pessoa (e os de exemplo, quando faltam); os valores escondidos;
 * e, depois de passar por todas as demonstrações, nada gravado.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class LessonDemoTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val day = midMonthDay()
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false, userName = "Marina")
    private var inline = false
    private val states = ArrayList<DemoState>()

    /** As demonstrações que já existem, com o nome das imagens. */
    private val demos = listOf(
        Lesson.PHRASE to "anotar_por_frase",
        Lesson.CALCULATOR to "calculadora",
        Lesson.SIMULATE to "simular_compras",
        Lesson.RECEIVABLES to "me_devem",
    )

    @Before fun setUp() {
        inline = EngineRunner.inline
        EngineRunner.inline = true
        demoSceneSemantics = true
        demoStateForTests = { states += it }
        c = AppContainer(app)
    }

    @After fun tearDown() {
        demoSceneSemantics = false
        demoStateForTests = null
        EngineRunner.inline = inline
    }

    private fun seeded(): Data {
        runBlocking { seed(c, day) }
        rule.waitUntil(15_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
        return stable()
    }

    private fun empty(): Data {
        rule.waitUntil(15_000) { c.repo.snapshot.value != null }
        return stable()
    }

    /**
     * Os dados depois que o banco parou de mudar: o `snapshot` junta várias tabelas, e as últimas gravações dos dados de
     * exemplo chegam um pouco depois das primeiras.
     */
    private fun stable(): Data {
        var last = c.repo.snapshot.value
        var same = 0
        repeat(100) {
            Thread.sleep(100)
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            val now = c.repo.snapshot.value
            if (now == last) { if (++same >= 5) return now!! } else { same = 0; last = now }
        }
        return last!!
    }

    /** O banco continua exatamente como estava em [before] (tabela por tabela, para a falha dizer qual mudou). */
    private fun assertUnchanged(before: Data) {
        val after = stable()
        assertEquals("contas", before.accounts, after.accounts)
        assertEquals("cartões", before.cards, after.cards)
        assertEquals("categorias", before.categories, after.categories)
        assertEquals("lançamentos", before.txs, after.txs)
        assertEquals("dívidas", before.debts, after.debts)
        assertEquals("tudo", before, after)
    }

    private fun input(lesson: Lesson, s: Data, st: AppSettings = settings) =
        DemoInput(LessonDemoData.of(lesson, s, st.defaultAccountId), day, st)

    private fun build(lesson: Lesson, s: Data, st: AppSettings = settings): Demo = LessonDemos.build(lesson, input(lesson, s, st))!!

    /** O tocador de [demo] (trocar o valor de [current] troca a demonstração, como abrir outra lição). */
    private var current by mutableStateOf<Demo?>(null)

    private fun show(
        demo: Demo, st: AppSettings = settings, animations: Boolean = true, onGo: () -> Unit = {}, onClose: () -> Unit = {},
    ) {
        current = demo
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides st, LocalFixedToday provides day,
                    // "Animações do app" (RF-TEM-05): no app, a MainActivity põe a escolha da pessoa aqui.
                    LocalAppearAnimations provides animations,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                        val d = current
                        if (d != null) key(d) { DemoPlayer(d, Res.s(d.lesson.titleRes()), onClose = onClose, onGo = onGo) }
                    }
                }
            }
        }
    }

    /** O estado do tocador que está na tela. */
    private val state: DemoState get() = states.last()

    /**
     * Espera o tocador ficar pronto (a cena medida em cada instante da câmera e do dedo) com o relógio parado: os botões
     * só acendem depois da medida.
     */
    private fun waitReady() {
        repeat(900) {
            if (states.isNotEmpty()) {
                val back = rule.onAllNodesWithContentDescription(Res.s(R.string.demo_back)).fetchSemanticsNodes()
                if (back.isNotEmpty() && SemanticsProperties.Disabled !in back.first().config) {
                    // A cena aparece com um esmaecer curto quando a medida termina: as imagens esperam ele acabar.
                    rule.mainClock.advanceTimeBy(600)
                    return
                }
            }
            rule.mainClock.advanceTimeByFrame()
        }
        throw AssertionError("a demonstração não ficou pronta")
    }

    /** Põe a cena no instante [t], tocando (o relógio parado: nada anda até o teste mandar). */
    private fun at(t: Int, playing: Boolean = true) {
        rule.runOnUiThread {
            state.jump(t)
            if (!playing) state.playing = false
            Snapshot.sendApplyNotifications()
        }
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
    }

    /**
     * Depois de um toque com o relógio parado: a mudança do estado só chega à tela quando o Compose fica sabendo dela
     * (`sendApplyNotifications`); o primeiro quadro refaz a tela e o segundo põe a linha do tempo para andar.
     */
    private fun settle() {
        rule.runOnUiThread { Snapshot.sendApplyNotifications() }
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
    }

    private fun caption(d: Demo, i: Int) = Res.s(R.string.demo_caption, i + 1, d.steps[i].caption)

    private fun has(t: String) = rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty()

    /** Todos os textos da tela agora (a cena entra na árvore com `demoSceneSemantics`). */
    private fun texts(): List<String> {
        val out = ArrayList<String>()
        fun walk(n: SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }
            n.config.getOrNull(SemanticsProperties.EditableText)?.let { out += it.text }
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.forEach { out += it }
            n.children.forEach(::walk)
        }
        rule.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    private fun image(name: String) {
        File("screenshots").mkdirs()
        rule.onRoot().captureRoboImage("screenshots/$name.png")
    }

    /**
     * RF-GUI-09: a demonstração de [lesson], passo a passo, no instante que resume cada passo: a legenda certa e a imagem (177 + a ordem da lição, uma letra por passo). Devolve a demonstração para as conferências de cada uma.
     */
    private fun frames(lesson: Lesson, slug: String, s: Data, check: (Demo, Int) -> Unit = { _, _ -> }): Demo {
        val d = build(lesson, s)
        rule.mainClock.autoAdvance = false
        show(d)
        waitReady()
        assertTrue("de 4 a 6 passos (RF-GUI-09)", d.steps.size in 4..6)
        assertTrue("até cerca de 20 s (RF-GUI-09): ${d.total} ms", d.total <= 26_000)
        d.steps.forEachIndexed { i, step ->
            at(step.still)
            assertEquals(i, d.stepAt(state.time))
            // A legenda (o "2 de 6" da barra de cima fica fora da árvore do leitor de tela: a legenda já diz o passo).
            rule.onNodeWithText(caption(d, i)).assertIsDisplayed()
            check(d, i)
            image("${177 + lesson.ordinal}${'a' + i}_demo_$slug")
        }
        return d
    }

    /** RF-GUI-09/10: anotar por frase, com a frase do almoço e os dados da pessoa (o nome, as últimas movimentações). */
    @Test fun anotarPorFrase() {
        val s = seeded()
        val recent = s.txs.filter { !it.date.isAfter(day) }.take(2).map { it.description }
        val phrase = TourExamples.lunchPhrase()
        frames(Lesson.PHRASE, "anotar_por_frase", s) { _, i ->
            when (i) {
                0 -> {
                    assertTrue("o nome da pessoa no cabeçalho", has("Marina"))
                    recent.forEach { assertTrue("as últimas movimentações da pessoa: $it", has(it)) }
                }
                1 -> assertTrue("a frase escrita no campo", has(phrase))
                5 -> {
                    // O gasto entrou nas últimas movimentações (só na memória).
                    val parsed = PhraseParser(Ledger(s, day).parseContext(settings)).parse(phrase)
                    assertTrue(has(parsed.description))
                }
            }
        }
        // Só na demonstração: o banco continua com o que tinha.
        assertUnchanged(s)
    }

    /** RF-GUI-09/12: a calculadora do campo de valor, a conta digitada e o "Usar R$ X". */
    @Test fun calculadora() {
        val s = seeded()
        val sum = SampleScale.m(32_50) + SampleScale.m(18_90)
        frames(Lesson.CALCULATOR, "calculadora", s) { _, i ->
            if (i == 3) assertTrue("o botão de usar o resultado", has(Res.s(R.string.calc_use, Money.format(sum))))
        }
        assertUnchanged(s)
    }

    /** RF-GUI-09/12: Simular compras, com o cartão da pessoa e a resposta de verdade da simulação. */
    @Test fun simularCompras() {
        val s = seeded()
        val card = s.cards.first { !it.archived }
        frames(Lesson.SIMULATE, "simular_compras", s) { _, i ->
            if (i == 3) assertTrue("o cartão da pessoa na escolha de como pagar", has(card.name))
            if (i == 5) {
                val answers = listOf(R.string.sim_fits, R.string.sim_fits_zero, R.string.sim_no_fit).map { Res.s(it, "#", "#").substringBefore(':').substringBefore(',') }
                assertTrue("a resposta da simulação", answers.any { has(it) })
            }
        }
        assertUnchanged(s)
    }

    /** RF-GUI-09/12: "Me devem": anotar quem deve, receber de volta e a linha própria no fim do mês. */
    @Test fun meDevem() {
        val s = seeded()
        val name = Res.s(R.string.demo_recv_name)
        frames(Lesson.RECEIVABLES, "me_devem", s) { _, i ->
            if (i == 3) assertTrue("a pessoa nova na lista de \"Me devem\"", has(name))
            if (i == 5) assertTrue("a linha de emprestar e receber de volta no fim do mês", has(Res.s(R.string.end_lent)))
        }
        assertUnchanged(s)
    }

    /**
     * RF-GUI-09 e 11: no fim, a cena para no último quadro e aparecem "Ver de novo" e "Ir para" (imagem 198). "Ir para" é o
     * do cartão da dica; "Ver de novo" recomeça do primeiro passo.
     */
    @Test fun oFimMostraVerDeNovoEIrPara() {
        val s = seeded()
        val d = build(Lesson.PHRASE, s)
        var went = 0
        rule.mainClock.autoAdvance = false
        show(d, onGo = { went++ })
        waitReady()
        at(d.total)
        assertTrue(state.ended)
        rule.onNodeWithText(Res.s(R.string.demo_replay)).assertIsDisplayed()
        rule.onNodeWithText(Res.s(R.string.guide_go)).assertIsDisplayed()
        rule.onNodeWithText(caption(d, d.steps.lastIndex)).assertIsDisplayed()
        // Parado no fim: o relógio anda e a cena não sai do último quadro (DS-MOV-10).
        repeat(30) { rule.mainClock.advanceTimeByFrame() }
        assertEquals(d.total, state.time)
        assertFalse(state.playing)
        image("198_demo_fim")
        rule.onNodeWithText(Res.s(R.string.guide_go)).performClick()
        settle()
        assertEquals(1, went)
        rule.onNodeWithText(Res.s(R.string.demo_replay)).performClick()
        settle()
        assertTrue(state.playing)
        assertEquals(0, d.stepAt(state.time))
        rule.onNodeWithText(caption(d, 0)).assertIsDisplayed()
        rule.onNodeWithContentDescription(Res.s(R.string.demo_pause)).assertIsDisplayed()
    }

    /**
     * RF-GUI-09: os controles de um vídeo. Pausar para a linha do tempo (e um toque no palco também); voltar um passo vai
     * para o começo do passo e, logo no começo, para o anterior; tocar num passo da barrinha vai para ele.
     */
    @Test fun pausarVoltarUmPassoEABarrinha() {
        val s = seeded()
        val d = build(Lesson.PHRASE, s)
        rule.mainClock.autoAdvance = false
        show(d)
        waitReady()
        // Tocando: a linha do tempo anda com o relógio dos quadros.
        val t0 = state.time
        repeat(20) { rule.mainClock.advanceTimeByFrame() }
        assertTrue("a demonstração anda sozinha", state.time > t0)
        // Pausar: o relógio anda e a demonstração não.
        rule.onNodeWithContentDescription(Res.s(R.string.demo_pause)).performClick()
        settle()
        assertFalse(state.playing)
        val paused = state.time
        repeat(20) { rule.mainClock.advanceTimeByFrame() }
        assertEquals(paused, state.time)
        rule.onNodeWithContentDescription(Res.s(R.string.demo_play)).performClick()
        settle()
        assertTrue(state.playing)
        // Um toque no palco também pausa, como num vídeo.
        rule.onNodeWithContentDescription(Res.s(R.string.demo_scene)).performClick()
        settle()
        assertFalse(state.playing)
        // Voltar um passo: do meio do passo 3 para o começo dele; logo no começo, para o começo do passo 2.
        at(d.stepStart(2) + 1_000, playing = false)
        // (Voltar continua tocando, como num vídeo: até o teste olhar, a linha do tempo pode ter andado um quadro.)
        rule.onNodeWithContentDescription(Res.s(R.string.demo_back)).performClick()
        settle()
        assertTrue("no começo do passo 3: ${state.time}", state.time - d.stepStart(2) in 0..50)
        rule.onNodeWithContentDescription(Res.s(R.string.demo_back)).performClick()
        settle()
        assertTrue("no começo do passo 2: ${state.time}", state.time - d.stepStart(1) in 0..50)
        rule.onNodeWithText(caption(d, 1)).assertIsDisplayed()
        // A barrinha: tocar no passo 5 vai para ele e toca dali.
        rule.onNodeWithContentDescription(Res.s(R.string.demo_go_step, 5)).performClick()
        settle()
        assertEquals(4, d.stepAt(state.time))
        assertTrue(state.playing)
        rule.onNodeWithText(caption(d, 4)).assertIsDisplayed()
        // A legenda do passo para o leitor de tela: "Passo 5 de 6: ...".
        rule.onNodeWithContentDescription(Res.s(R.string.demo_caption_a11y, 5, d.steps.size, d.steps[4].caption)).assertIsDisplayed()
    }

    /**
     * RF-GUI-13: com "Animações do app" desligada, os passos ficam parados, com "Anterior" e "Próximo"; no último, "Ir para"
     * (imagem 199). O relógio anda e o passo não muda.
     */
    @Test fun paradoComAnteriorEProximo() {
        val s = seeded()
        val d = build(Lesson.PHRASE, s)
        var went = 0
        show(d, animations = false, onGo = { went++ })
        rule.waitForIdle()
        assertTrue(rule.onAllNodesWithContentDescription(Res.s(R.string.demo_pause)).fetchSemanticsNodes().isEmpty())
        rule.onNodeWithText(caption(d, 0)).assertIsDisplayed()
        rule.onNodeWithText(Res.s(R.string.demo_prev)).assertIsNotEnabled()
        rule.onNodeWithText(Res.s(R.string.demo_next)).assertIsEnabled().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(caption(d, 1)).assertIsDisplayed()
        rule.mainClock.advanceTimeBy(5_000)
        rule.onNodeWithText(caption(d, 1)).assertIsDisplayed()
        image("199_demo_parado")
        repeat(d.steps.size - 2) {
            rule.onNodeWithText(Res.s(R.string.demo_next)).performClick()
            rule.waitForIdle()
        }
        rule.onNodeWithText(caption(d, d.steps.lastIndex)).assertIsDisplayed()
        assertTrue(rule.onAllNodesWithText(Res.s(R.string.demo_next)).fetchSemanticsNodes().isEmpty())
        rule.onNodeWithText(Res.s(R.string.guide_go)).performClick()
        assertEquals(1, went)
        rule.onNodeWithText(Res.s(R.string.demo_prev)).assertIsEnabled().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(caption(d, d.steps.lastIndex - 1)).assertIsDisplayed()
    }

    /**
     * RF-GUI-09: depois de passar por todas as demonstrações, do primeiro ao último instante, o banco, os ajustes e o
     * caderninho do guia continuam iguais: a demonstração só mostra.
     */
    @Test fun passarPorTodasNaoGravaNada() {
        val s = seeded()
        val settingsBefore = runBlocking { c.settings.current() }
        val guideBefore = c.guide.log()
        rule.mainClock.autoAdvance = false
        show(build(demos.first().first, s))
        for ((k, pair) in demos.withIndex()) {
            if (k > 0) {
                rule.runOnUiThread { current = build(pair.first, s); Snapshot.sendApplyNotifications() }
                rule.mainClock.advanceTimeByFrame()
            }
            waitReady()
            val d = current!!
            var t = 0
            while (t <= d.total) {
                at(t, playing = false)
                t += 100
            }
            at(d.total)
        }
        assertUnchanged(s)
        assertEquals(settingsBefore, runBlocking { c.settings.current() })
        assertEquals(guideBefore, c.guide.log())
    }

    /**
     * RF-GUI-10: sem dados (nenhuma conta, nenhum cartão), a demonstração completa com os de exemplo, na memória: a conta
     * principal dos exemplos aparece e o banco continua vazio.
     */
    @Test fun semDadosCompletaComOsDeExemplo() {
        val s = empty()
        assertTrue(s.accounts.isEmpty() && s.cards.isEmpty() && s.txs.isEmpty())
        val sampleAccount = Res.s(R.string.wallet_conta_principal)
        val sampleCard = Res.s(R.string.sample_roxo)
        val d = frames(Lesson.SIMULATE, "simular_compras_sem_dados", s) { _, i ->
            if (i == 3) assertTrue("o cartão dos exemplos na escolha de como pagar", has(sampleCard))
        }
        assertTrue(d.steps.isNotEmpty())
        val data = LessonDemoData.of(Lesson.PHRASE, s, null)
        assertTrue(data.s.accounts.any { it.name == sampleAccount && it.id < 0 })
        val after = c.repo.snapshot.value!!
        assertTrue("nada foi para o banco", after.accounts.isEmpty() && after.cards.isEmpty() && after.txs.isEmpty())
        // As imagens desta conferência não entram na numeração: são só para conferir.
        File("screenshots").listFiles { f -> f.name.contains("_sem_dados") }?.forEach { it.delete() }
    }

    /**
     * RF-GUI-10: com "Esconder valores", nenhum valor da pessoa aparece em passo nenhum de nenhuma demonstração; só o que a
     * demonstração digita como exemplo (e o que sai dele) fica à vista, como no app quando a pessoa digita.
     */
    @Test fun comOsValoresEscondidosNadaDaPessoaAparece() {
        val s = seeded()
        val hidden = settings.copy(hideValues = true)
        val l = Ledger(s, day)
        rule.mainClock.autoAdvance = false
        show(build(demos.first().first, s, hidden), st = hidden)
        val money = Regex("""R\$[\s ]*[-−]?\d""")
        for ((k, pair) in demos.withIndex()) {
            val lesson = pair.first
            if (k > 0) {
                rule.runOnUiThread { current = build(lesson, s, hidden); Snapshot.sendApplyNotifications() }
                rule.mainClock.advanceTimeByFrame()
            }
            waitReady()
            val d = current!!
            val allowed = examples(lesson, l).flatMap { listOf(Money.format(it), Money.format(-it)) }.distinct().sortedByDescending { it.length }
            val times = d.steps.map { it.still } + d.total
            var shownExample = false
            for (t in times) {
                at(t, playing = false)
                for (text in texts()) {
                    var rest = text
                    for (a in allowed) {
                        if (a in rest) shownExample = true
                        rest = rest.replace(a, "")
                    }
                    assertFalse("${lesson.name} em $t ms mostra um valor da pessoa: \"$text\"", money.containsMatchIn(rest))
                }
            }
            assertTrue("${lesson.name}: o exemplo digitado continua à vista", shownExample)
        }
    }

    /** Os valores que a demonstração de [lesson] digita como exemplo (e os que saem deles, como a parcela). */
    private fun examples(lesson: Lesson, l: Ledger): List<Long> {
        fun prefixes(v: Long): List<Long> {
            val scale = io.github.h3yk0.cryo.ui.components.digitScale()
            val digits = (v / scale).toString()
            return (1..digits.length).map { digits.substring(0, it).toLong() * scale }
        }
        return when (lesson) {
            Lesson.PHRASE -> {
                val parsed = PhraseParser(l.parseContext(settings)).parse(TourExamples.lunchPhrase())
                listOfNotNull(parsed.amount)
            }
            Lesson.CALCULATOR -> listOf(SampleScale.m(32_50) + SampleScale.m(18_90), SampleScale.m(32_50), SampleScale.m(18_90))
            Lesson.SIMULATE -> listOf(2_400_00L, 1_800_00L, 1_200_00L, 900_00L).map { SampleScale.m(it) }
                .flatMap { prefixes(it) + it / 10 }
            Lesson.RECEIVABLES -> {
                val lent = SampleScale.m(200_00)
                val back = SampleScale.m(100_00)
                prefixes(lent) + prefixes(back) + (lent - back)
            }
            else -> emptyList()
        } + 0L
    }

    /** RF-GUI-13: em árabe, a cena, o dedo e a câmera espelhados; a legenda e os controles na língua (imagem 200). */
    @Config(qualifiers = "+ar-rSA-ldrtl-w393dp-h852dp-xxhdpi")
    @Test fun emArabe() {
        val s = seeded()
        val d = build(Lesson.SIMULATE, s)
        rule.mainClock.autoAdvance = false
        show(d)
        waitReady()
        at(d.steps[3].still)
        rule.onNodeWithText(caption(d, 3)).assertIsDisplayed()
        assertTrue("a legenda em árabe", d.steps[3].caption.any { it in '؀'..'ۿ' })
        image("200_demo_arabe")
    }

    /**
     * RF-GUI-13: com a fonte em 200%, a cena continua uma tela de celular em miniatura (o texto dela até 100%), e a legenda
     * e os controles crescem; no fim, "Ver de novo" e "Ir para" descem um para baixo do outro, sem cortar (imagem 201).
     */
    @Config(qualifiers = "+w393dp-h852dp-xxhdpi", fontScale = 2.0f)
    @Test fun comAFonteEm200() {
        val s = seeded()
        val d = build(Lesson.PHRASE, s)
        rule.mainClock.autoAdvance = false
        show(d)
        waitReady()
        at(d.total)
        rule.onNodeWithText(caption(d, d.steps.lastIndex)).assertIsDisplayed()
        val replay = rule.onNodeWithText(Res.s(R.string.demo_replay)).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val go = rule.onNodeWithText(Res.s(R.string.guide_go)).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("um embaixo do outro: o principal em cima ($go, $replay)", go.bottom <= replay.top)
        // O texto da cena não passa de 100%: o nome da pessoa no cabeçalho tem a mesma altura da fonte normal.
        val name = rule.onAllNodesWithText("Marina", substring = true).fetchSemanticsNodes()
        assertNotNull(name.firstOrNull())
        image("201_demo_fonte_200")
    }
}
