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
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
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
import io.github.h3yk0.cryo.data.BillTemplates
import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Budget
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.BillMatcher
import io.github.h3yk0.cryo.domain.BillState
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.LessonDemoData
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.PhraseParser
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SampleScale
import io.github.h3yk0.cryo.domain.Spoken
import io.github.h3yk0.cryo.domain.Snapshot as Data
import io.github.h3yk0.cryo.domain.engine.EngineRunner
import io.github.h3yk0.cryo.domain.key as ymKey
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.components.LocalAppearAnimations
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.titleRes
import io.github.h3yk0.cryo.ui.learn.Demo
import io.github.h3yk0.cryo.ui.learn.DemoInput
import io.github.h3yk0.cryo.ui.learn.DemoPlayer
import io.github.h3yk0.cryo.ui.learn.DemoProbe
import io.github.h3yk0.cryo.ui.learn.DemoSpot
import io.github.h3yk0.cryo.ui.learn.DemoState
import io.github.h3yk0.cryo.ui.learn.LessonDemos
import io.github.h3yk0.cryo.ui.learn.amountKeystrokes
import io.github.h3yk0.cryo.ui.learn.billsPlan
import io.github.h3yk0.cryo.ui.learn.budgetsPlan
import io.github.h3yk0.cryo.ui.learn.monthPlan
import io.github.h3yk0.cryo.ui.learn.MonthPlan
import io.github.h3yk0.cryo.ui.learn.cardPlan
import io.github.h3yk0.cryo.ui.learn.categoriesPlan
import io.github.h3yk0.cryo.ui.learn.editTarget
import io.github.h3yk0.cryo.ui.learn.editedAmount
import io.github.h3yk0.cryo.ui.learn.demoProbeForTests
import io.github.h3yk0.cryo.ui.learn.demoSceneSemantics
import io.github.h3yk0.cryo.ui.learn.demoStateForTests
import io.github.h3yk0.cryo.ui.screens.TourExamples
import io.github.h3yk0.cryo.ui.screens.invoiceTitle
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
import java.time.LocalDate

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
    /**
     * O dia das demonstrações: do dia 15 em diante (os dados do mês), nunca o último dia do mês. Nele, a tela dos orçamentos
     * não mostra mais como a categoria fecha (RF-PRV-06) e a demonstração troca a legenda do passo 5: o caso tem o teste
     * dele (`orcamentosNoUltimoDiaDoMes`), e os outros não podem mudar com o dia em que a suíte roda.
     */
    private val day = midMonthDay().let { if (it.dayOfMonth == it.lengthOfMonth()) it.minusDays(1) else it }
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false, userName = "Marina")
    private var inline = false
    private val states = ArrayList<DemoState>()

    /** As demonstrações que já existem, com o nome das imagens. */
    private val demos = listOf(
        Lesson.PHRASE to "anotar_por_frase",
        Lesson.VOICE to "falar",
        Lesson.EDIT to "corrigir_ou_apagar",
        Lesson.CALCULATOR to "calculadora",
        Lesson.CATEGORIES to "categorias",
        Lesson.CARD to "cartao",
        Lesson.BILLS to "contas_fixas",
        Lesson.BUDGETS to "orcamentos",
        Lesson.MONTH to "painel_do_mes",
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
        demoProbeForTests = null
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
        DemoInput(LessonDemoData.of(lesson, s, st.defaultAccountId, day), day, st)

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
    private fun frames(
        lesson: Lesson, slug: String, s: Data, st: AppSettings = settings, check: (Demo, Int) -> Unit = { _, _ -> },
    ): Demo {
        val d = build(lesson, s, st)
        rule.mainClock.autoAdvance = false
        show(d, st)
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

    /**
     * RF-GUI-09/10: falar em vez de digitar, com a voz no botão do meio (o padrão): a folha de voz de verdade "ouvindo" a
     * frase do almoço palavra por palavra, o que o Cryo entendeu (o valor, a categoria e a conta), o "Salvar" levando o
     * gasto às últimas movimentações e, no fim, o dedo segurando o mesmo botão para abrir o campo de escrever.
     */
    @Test fun falar() {
        val s = seeded()
        val phrase = TourExamples.lunchPhrase()
        val entry = Spoken.entries(phrase, Ledger(s, day).parseContext(settings)).first()
        val amount = Money.format(entry.amount!!)
        val d = frames(Lesson.VOICE, "falar", s) { _, i ->
            when (i) {
                0 -> assertTrue("o botão da voz no meio da barra", Res.s(R.string.quick_registrar_falando) in texts())
                1 -> {
                    assertTrue("ouvindo", has(Res.s(R.string.voice_listening)))
                    phrase.split(' ').forEach { assertTrue("a palavra ouvida: $it", has(it)) }
                }
                2 -> {
                    assertTrue("entendeu", has(Res.s(R.string.voice_done)))
                    assertTrue("o valor entendido", has(amount))
                    assertTrue("o botão de salvar com o valor", has(Res.s(R.string.voice_save, amount)))
                }
                3 -> {
                    assertTrue("o gasto nas últimas movimentações", has(entry.description))
                    assertTrue("a mensagem do gasto salvo", has(Res.s(R.string.tx_registrada, Res.s(R.string.wallet_despesa), amount)))
                }
                4 -> {
                    assertTrue("a folha de escrever", has(Res.s(R.string.bar_type_title)))
                    assertTrue("o exemplo no campo", has(Res.s(R.string.quick_ex_almoco_25_debito)))
                }
            }
        }
        // Com a voz, tocar ouve (passo 2) e segurar escreve (passo 5): o anel do toque longo fica no último passo.
        assertEquals(4, d.stepAt(d.holds.single().to))
        assertUnchanged(s)
    }

    /**
     * RF-ALC-05: com o "+" no meio da barra, os gestos trocam e a demonstração acompanha: o dedo segura o + para falar
     * (passo 2) e toca nele para escrever (passo 5), com as legendas desse jeito.
     */
    @Test fun falarComOMaisNoMeio() {
        val s = seeded()
        val plus = settings.copy(barButton = AppSettings.BAR_WRITE)
        val d = frames(Lesson.VOICE, "falar_com_o_mais", s, plus) { d, i ->
            when (i) {
                0 -> {
                    assertEquals(Res.s(R.string.demo_voice_1w), d.steps[0].caption)
                    assertTrue("o + no meio da barra", Res.s(R.string.bar_type_title) in texts())
                }
                1 -> assertEquals(Res.s(R.string.demo_voice_2w), d.steps[1].caption)
                4 -> assertEquals(Res.s(R.string.demo_voice_5w), d.steps[4].caption)
            }
        }
        assertEquals(1, d.stepAt(d.holds.single().to))
        assertUnchanged(s)
    }

    /**
     * RF-GUI-09/10: corrigir e apagar um lançamento, com um gasto do mês da pessoa: o Extrato, o lançamento aberto com o
     * valor mudando tecla por tecla e o "Salvar alterações", a lixeira com a janela "Apagar lançamento?" e o "Desfazer"
     * trazendo a linha de volta, com o valor novo. O resumo do mês acompanha cada passo, e tudo fica só na memória.
     */
    @Test fun corrigirOuApagar() {
        val s = seeded()
        val (base, target) = editTarget(input(Lesson.EDIT, s))
        assertTrue("um gasto de verdade da pessoa, não o de exemplo", target.id > 0)
        val edited = editedAmount(target.amount)
        val spent = base.l.monthSummary(day.ym()).expense
        val d = frames(Lesson.EDIT, "corrigir_ou_apagar", s) { _, i ->
            when (i) {
                0 -> {
                    assertTrue("o resumo do Extrato", has(Res.s(R.string.txs_resultado)))
                    assertTrue("o lançamento na lista", has(target.description))
                    assertTrue("o que saiu no mês", has(Money.format(spent)))
                }
                1 -> assertTrue("o valor de antes na linha", has(Money.format(target.amount)))
                2 -> {
                    assertTrue("o Editar lançamento", has(Res.s(R.string.tx_editar_lancamento)))
                    assertTrue("o valor novo no campo", has(Money.format(edited)))
                    assertTrue(has(Res.s(R.string.tx_salvar_alteracoes)))
                }
                3 -> {
                    assertTrue("a janela de apagar", has(Res.s(R.string.tx_apagar_lancamento)))
                    assertTrue(has(Res.s(R.string.tx_voce_podera_desfazer_logo)))
                }
                4 -> {
                    assertTrue("a mensagem com o Desfazer", has(Res.s(R.string.tx_lancamento_apagado)))
                    assertTrue(has(Res.s(R.string.wallet_desfazer)))
                    assertTrue("o mês sem o lançamento apagado", has(Money.format(spent - target.amount)))
                }
            }
        }
        // No fim, a linha de volta com o valor corrigido, e o mês com ele.
        at(d.total)
        assertTrue(has(target.description))
        assertTrue("o valor corrigido na linha", has(Money.format(edited)))
        assertTrue("o mês com o valor corrigido", has(Money.format(spent - target.amount + edited)))
        assertUnchanged(s)
    }

    /**
     * RF-GUI-10: com "Esconder valores", a demonstração de editar nunca abre um lançamento da pessoa (o valor dele
     * apareceria no campo): ela mexe no almoço de exemplo, só na memória.
     */
    @Test fun corrigirComOsValoresEscondidosUsaOExemplo() {
        val s = seeded()
        val hidden = settings.copy(hideValues = true)
        val (base, target) = editTarget(input(Lesson.EDIT, s, hidden))
        assertTrue("o lançamento de exemplo (id negativo)", target.id < 0)
        assertTrue("o exemplo entrou só nos dados da demonstração", base.l.monthTxs(day.ym()).any { it.id == target.id })
        assertTrue("o banco continua sem ele", s.txs.none { it.id == target.id })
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

    /**
     * RF-GUI-09/10: as categorias, com as da pessoa: Ajustes › Categorias, a categoria de gasto que ela mais usa aberta no
     * cadastro de verdade, a cor nova, a folha "Escolher o ícone" com o ícone novo, o "Salvar" e, para quem ainda não tem
     * todas (como quem vem da 1.9), o + da primeira das "Categorias sugeridas", com o "Desfazer". Tudo só na memória.
     */
    @Test fun categorias() {
        val s = seeded()
        // Os dados de exemplo de hoje já têm as 15 sugeridas; quem vem da 1.9 não tem nenhuma (só na memória do teste).
        val from19 = s.copy(categories = s.categories.filter { c -> DefaultData.suggestions.none { it.icon == c.icon } })
        assertTrue("os lançamentos de exemplo só usam as categorias de sempre", s.txs.all { t -> t.categoryId == null || from19.categories.any { it.id == t.categoryId } })
        val plan = categoriesPlan(input(Lesson.CATEGORIES, from19))
        val target = plan.target
        val added = plan.added!!
        assertTrue("a categoria de gasto da pessoa, não a de exemplo", target.id > 0)
        assertTrue("uma cor nova e um ícone novo", plan.color != target.color && plan.icon != target.icon)
        assertTrue("o ícone novo não esconde nenhuma sugerida", plan.suggested == plan.suggestedBefore)
        assertEquals("a primeira sugerida que falta", Res.s(plan.suggested.first().name), added.name)
        frames(Lesson.CATEGORIES, "categorias", from19) { _, i ->
            when (i) {
                0 -> {
                    assertTrue("Despesas | Receitas", has(Res.s(R.string.settings_despesas)) && has(Res.s(R.string.settings_receitas)))
                    assertTrue("a categoria da pessoa na lista", has(target.name))
                }
                1 -> {
                    assertTrue("o cadastro de verdade", has(Res.s(R.string.settings_editar_categoria)))
                    assertTrue("o nome da categoria no campo", has(target.name))
                }
                2 -> {
                    assertTrue("a folha dos ícones", has(Res.s(R.string.icon_pick_title)))
                    assertTrue("o emoji no alto da folha", has(Res.s(R.string.icon_emoji_use)))
                }
                3 -> {
                    assertTrue("de volta à lista", has(Res.s(R.string.settings_despesas)))
                    assertTrue("a categoria mudada na lista", has(target.name))
                    assertTrue("as sugeridas embaixo", has(Res.s(R.string.cat_suggested_title)))
                }
                4 -> {
                    assertTrue("a categoria nova na lista", has(added.name))
                    assertTrue("a mensagem com o Desfazer", has(Res.s(R.string.cat_suggested_added, added.name)))
                    assertTrue(has(Res.s(R.string.wallet_desfazer)))
                }
            }
        }
        assertUnchanged(s)
    }

    /**
     * RF-GUI-09: quem já tem todas as categorias sugeridas (quem instala agora começa com as 40) vê a demonstração até o
     * "Salvar": quatro passos, sem o + de uma sugerida que não existe.
     */
    @Test fun categoriasComTodasAsSugeridas() {
        val s = seeded()
        val plan = categoriesPlan(input(Lesson.CATEGORIES, s))
        assertTrue(plan.suggested.isEmpty() && plan.suggestedBefore.isEmpty() && plan.added == null)
        val d = build(Lesson.CATEGORIES, s)
        assertEquals(4, d.steps.size)
        assertTrue(d.steps.none { it.caption == Res.s(R.string.demo_categories_5, Res.s(R.string.cat_suggested_title)) })
        assertUnchanged(s)
    }

    /**
     * RF-GUI-09/10: o cartão, com os dados da pessoa: a Carteira (as contas e os cartões), o cartão dela na fatura que pede
     * atenção, a compra parcelada nesta fatura e a parcela seguinte na fatura do mês seguinte (pelas setas), o "Pagar
     * fatura" com a folha de verdade (o que falta e a conta que paga, já escolhida) e o resultado: o pagamento na fatura,
     * a mensagem e, de volta à Carteira, o saldo da conta que pagou. Tudo só na memória.
     */
    @Test fun cartao() {
        val s = seeded()
        val input = input(Lesson.CARD, s)
        val plan = cardPlan(input)
        assertTrue("só os dados da pessoa: ${input.data.samples}", input.data.samples.isEmpty())
        assertTrue("o cartão da pessoa", plan.card.id > 0 && !plan.card.archived)
        val parcel = plan.parcel!!
        val next = plan.parcelNext!!
        assertEquals("a mesma compra", parcel.installmentGroup, next.installmentGroup)
        assertEquals("a parcela seguinte", parcel.installmentNumber + 1, next.installmentNumber)
        assertEquals("na fatura do mês seguinte", plan.focus.ym.plusMonths(1).ymKey(), next.invoiceYm)
        assertTrue("há o que pagar", plan.payment.amount > 0)
        val account = input.l.account[plan.account]!!
        assertFalse("a conta que paga está à vista (ERR-111)", account.archived)
        val balanceAfter = plan.after.l.balance(account.id)
        assertEquals("o saldo desconta o pagamento", input.l.balance(account.id) - plan.payment.amount, balanceAfter)
        frames(Lesson.CARD, "cartao", s) { _, i ->
            when (i) {
                0 -> {
                    assertTrue("a Carteira", has(Res.s(R.string.wallet_carteira)))
                    assertTrue("a conta da pessoa", has(account.name))
                    assertTrue("o cartão da pessoa", has(plan.card.name))
                }
                1 -> {
                    assertTrue("a tela do cartão", has(Res.s(R.string.home_card_title, plan.card.name)))
                    assertTrue("a fatura que pede atenção", has(invoiceTitle(plan.focus.ym, day)))
                    assertTrue("o botão de pagar", has(Res.s(R.string.wallet_pagar_fatura)))
                }
                2 -> {
                    assertTrue("a fatura do mês seguinte", has(invoiceTitle(plan.next.ym, day)))
                    assertTrue("a parcela seguinte", has(Res.s(R.string.common_parcela, next.installmentNumber, next.installmentTotal)))
                }
                3 -> {
                    assertTrue("a folha de pagar", has(Res.s(R.string.wallet_fatura, Dates.monthInSentence(plan.focus.ym), plan.card.name)))
                    assertTrue("a conta que paga", has(account.name))
                    val field = Res.s(R.string.amount_a11y, Res.s(R.string.amount_label), Money.format(plan.payment.amount))
                    assertTrue("o que falta, no campo", rule.onAllNodesWithContentDescription(field).fetchSemanticsNodes().isNotEmpty())
                    assertTrue(has(Res.s(R.string.wallet_confirmar_pagamento)))
                }
                4 -> {
                    assertTrue("a mensagem", has(Res.s(R.string.wallet_pagamento_registrado, Money.format(plan.payment.amount))))
                    assertTrue("o pagamento na fatura", has(Res.s(R.string.wallet_pagamentos)))
                }
                5 -> {
                    assertTrue("de volta à Carteira", has(Res.s(R.string.wallet_carteira)))
                    assertTrue("o saldo novo da conta que pagou", has(Money.format(balanceAfter)))
                }
            }
        }
        assertUnchanged(s)
    }

    /**
     * RF-GUI-10: sem conta e sem cartão, a demonstração do cartão completa com os de exemplo, na memória: o cartão dos
     * exemplos com a compra parcelada (esta parcela e a seguinte), pago pela conta dos exemplos. Cada peça do roteiro está
     * na cena (sem a compra da pessoa, a câmera e os destaques acham a dos exemplos) e o banco continua vazio.
     */
    @Test fun cartaoSemDadosUsaOsDeExemplo() {
        val s = empty()
        val plan = cardPlan(input(Lesson.CARD, s))
        assertEquals(LessonDemoData.SAMPLE_CARD, plan.card.id)
        assertEquals(LessonDemoData.SAMPLE_ACCOUNT, plan.account)
        assertNotNull(plan.parcel)
        assertNotNull(plan.parcelNext)
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        demoProbeForTests = { d, p -> probes += d to p }
        val d = frames(Lesson.CARD, "cartao_sem_dados", s) { _, i ->
            if (i == 1) assertTrue("o cartão dos exemplos", has(Res.s(R.string.home_card_title, Res.s(R.string.sample_roxo))))
            if (i == 2) assertTrue("a compra parcelada dos exemplos", has(Res.s(R.string.sample_celular_novo)))
            if (i == 3) assertTrue("a conta dos exemplos paga", has(Res.s(R.string.wallet_conta_principal)))
        }
        val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("a cena não foi medida")
        val missing = missingPieces(d, p)
        assertTrue("peças que não estão na cena: $missing", missing.isEmpty())
        val after = c.repo.snapshot.value!!
        assertTrue("nada foi para o banco", after.accounts.isEmpty() && after.cards.isEmpty() && after.txs.isEmpty())
        // As imagens desta conferência não entram na numeração: são só para conferir.
        File("screenshots").listFiles { f -> f.name.contains("_sem_dados") }?.forEach { it.delete() }
    }

    /** Um texto da tela com este estado para o leitor de tela (o número de um `Stepper`, por exemplo). */
    private fun stateShown(v: String) =
        rule.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, v), useUnmergedTree = true)
            .fetchSemanticsNodes().isNotEmpty()

    /**
     * RF-GUI-09/10: as contas fixas, com os dados da pessoa: em Planejar › Contas fixas, "Conta a pagar"; o cadastro de
     * verdade com o modelo que ela ainda não tem (o nome e o dia prontos), o valor, o lembrete que já vem ligado (um dia
     * antes) e o "Salvar"; a conta nova na lista do mês, com o dia em que vence; o "Paguei" com a folha de verdade (o valor e
     * a conta) e o "Confirmar"; e o pagamento no Extrato. A conta nunca nasce vencida, o pagamento fica ligado a ela e na
     * conta que a folha traz (nunca uma arquivada, ERR-111), e nada vai para o banco.
     */
    @Test fun contasFixas() {
        val s = seeded()
        val input = input(Lesson.BILLS, s)
        val plan = billsPlan(input)
        val bill = plan.bill
        val ym = day.ym()
        assertTrue("só os dados da pessoa: ${input.data.samples}", input.data.samples.isEmpty())
        val mine = s.bills.filter { it.active && it.kind == CategoryKind.EXPENSE }.map { it.name }
        assertTrue(
            "um modelo que a pessoa ainda não tem: ${bill.name} × $mine",
            mine.none { BillMatcher.sameName(it, bill.name) || BillMatcher.sameName(bill.name, it) },
        )
        assertEquals("o nome do modelo", BillTemplates.label(plan.template), bill.name)
        assertEquals("um modelo mensal", 1, plan.template.every)
        assertEquals("o dia sobe só quando o do modelo já passou", (day.dayOfMonth - plan.template.dueDay).coerceAtLeast(0), plan.plus)
        assertEquals(plan.template.dueDay + plan.plus, bill.dueDay)
        assertEquals("começa neste mês", ym.ymKey(), bill.startYm)
        assertTrue("o lembrete ligado, um dia antes", bill.remind && bill.remindDaysBefore == 1)
        assertEquals("o valor digitado", plan.amount, bill.amount)
        val pay = plan.payment
        assertEquals("o pagamento ligado à conta fixa", bill.id, pay.billId)
        assertEquals("no mês de hoje", ym.ymKey(), pay.billYm)
        assertEquals(plan.amount, pay.amount)
        assertEquals(day, pay.date)
        val account = input.l.account[pay.accountId]!!
        assertFalse("a conta que paga está à vista (ERR-111)", account.archived)
        val status = plan.saved.l.billStatuses(ym).first { it.bill.id == bill.id }
        assertTrue("a conta nova nunca nasce vencida: ${status.state}", status.state != BillState.OVERDUE)
        assertEquals("nenhum lançamento que já existe conta como o pagamento dela", null, status.payment)
        assertEquals("depois do \"Paguei\", paga pelo pagamento novo", pay.id, plan.paid.l.billStatuses(ym).first { it.bill.id == bill.id }.payment?.id)
        val due = if (status.state == BillState.DUE_SOON) Res.s(R.string.bill_due, Dates.relative(status.due, day))
        else Res.s(R.string.bill_due_day, status.due.dayOfMonth)
        val amountField = Res.s(R.string.amount_a11y, Res.s(R.string.amount_label), Money.format(plan.amount))
        frames(Lesson.BILLS, "contas_fixas", s) { _, i ->
            when (i) {
                0 -> {
                    assertTrue("Planejar", has(Res.s(R.string.tab_plan)))
                    assertTrue("o botão da conta a pagar", has(Res.s(R.string.plan_conta_pagar)))
                }
                1 -> {
                    assertTrue("o cadastro", has(Res.s(R.string.plan_nova_conta_fixa)))
                    assertTrue("o nome do modelo", has(bill.name))
                    assertTrue("o valor, no campo", rule.onAllNodesWithContentDescription(amountField).fetchSemanticsNodes().isNotEmpty())
                    assertTrue("o dia em que vence", has(Res.s(R.string.debt_vence_todo_dia)) && stateShown(bill.dueDay.toString()))
                }
                2 -> {
                    assertTrue("o lembrete ligado", has(Res.s(R.string.debt_lembrar_vencimento)))
                    assertTrue("um dia antes", has(Res.s(R.string.debt_avisar_antes)) && stateShown(Res.p(R.plurals.count_days, 1, 1)))
                    assertTrue(has(Res.s(R.string.wallet_salvar)))
                }
                3 -> {
                    assertTrue("a conta nova na lista do mês", has(bill.name))
                    assertTrue("quando ela vence", has(due))
                    assertTrue("o botão de pagar", has(Res.s(R.string.debt_paguei)))
                }
                4 -> {
                    assertTrue("a folha de pagar", has(Res.s(R.string.plan_marcar_como_paga, bill.name)))
                    assertTrue("a conta que paga", has(account.name))
                    assertTrue("o valor, no campo", rule.onAllNodesWithContentDescription(amountField).fetchSemanticsNodes().isNotEmpty())
                    assertTrue(has(Res.s(R.string.plan_confirmar)))
                }
                5 -> {
                    assertTrue("o Extrato", has(Res.s(R.string.txs_resultado)))
                    assertTrue("o pagamento no Extrato", has(bill.name))
                }
            }
        }
        assertUnchanged(s)
    }

    /**
     * RF-GUI-09: quando o dia do modelo já passou, o dedo sobe o dia até hoje no "+" (a conta nova nunca nasce vencida) e a
     * demonstração continua dentro do tempo: no dia 27 (a assinatura, do dia 20: 7 toques) e no último dia do mês, com a
     * água e a assinatura já cadastradas (o plano de saúde, do dia 5: o caso com mais toques). Os toques no "+" andam mais
     * depressa quando são muitos e nunca passam de 1 s; no caso com mais toques, cada peça do roteiro está na cena e o
     * cadastro mostra o dia de hoje no fim do passo do valor.
     */
    @Test fun contasFixasDepoisDoDiaDoModelo() {
        val s = seeded()
        val d27 = day.withDayOfMonth(27)
        val last = day.withDayOfMonth(day.lengthOfMonth())
        val mine = s.bills.first { it.kind == CategoryKind.EXPENSE }
        val taken = listOf(R.string.bill_tpl_water, R.string.bill_tpl_streaming)
            .mapIndexed { k, name -> mine.copy(id = 9_000L + k, name = Res.s(name), dueDay = 10, active = true) }
        val crowded = s.copy(bills = s.bills + taken)
        fun inputOn(data: Data, today: LocalDate) =
            DemoInput(LessonDemoData.of(Lesson.BILLS, data, settings.defaultAccountId, today), today, settings)
        val cases = listOf(
            Triple(inputOn(s, d27), R.string.bill_tpl_streaming, 27 - 20),
            Triple(inputOn(crowded, last), R.string.bill_tpl_health, last.dayOfMonth - 5),
        )
        var worst: Pair<DemoInput, Demo>? = null
        for ((input, name, plus) in cases) {
            val plan = billsPlan(input)
            assertEquals("o modelo", Res.s(name), plan.bill.name)
            assertEquals("um toque no \"+\" por dia que passou", plus, plan.plus)
            assertEquals("o dia sobe até hoje", input.today.dayOfMonth, plan.bill.dueDay)
            val status = plan.saved.l.billStatuses(input.today.ym()).first { it.bill.id == plan.bill.id }
            assertTrue("a conta nova nunca nasce vencida: ${status.state}", status.state != BillState.OVERDUE)
            val d = LessonDemos.build(Lesson.BILLS, input)!!
            assertEquals(6, d.steps.size)
            assertEquals("os toques: o botão, o modelo, cada \"+\", o valor, o Salvar, o Paguei, o Confirmar e a aba", plus + 7, d.taps.size)
            assertTrue("até cerca de 20 s (RF-GUI-09): ${d.total} ms", d.total <= 26_000)
            val plusTaps = d.taps.drop(2).take(plus)
            assertTrue("os toques no \"+\" em até 1 s: $plusTaps", plusTaps.last() - plusTaps.first() <= 1_000)
            worst = input to d
        }
        val (input, d) = worst!!
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        demoProbeForTests = { demo, probe -> probes += demo to probe }
        rule.mainClock.autoAdvance = false
        show(d)
        waitReady()
        val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("a cena não foi medida")
        val missing = missingPieces(d, p)
        assertTrue("peças que não estão na cena: $missing", missing.isEmpty())
        at(d.steps[1].still)
        rule.onNodeWithText(caption(d, 1)).assertIsDisplayed()
        assertTrue("o dia de hoje no cadastro", stateShown(input.today.dayOfMonth.toString()))
    }

    /**
     * RF-GUI-10: sem conta nenhuma, a demonstração das contas fixas completa com a conta dos exemplos, na memória: a conta
     * fixa nova paga por ela, cada peça do roteiro na cena e o banco continua vazio.
     */
    @Test fun contasFixasSemDadosUsaOsDeExemplo() {
        val s = empty()
        val plan = billsPlan(input(Lesson.BILLS, s))
        assertEquals(LessonDemoData.SAMPLE_ACCOUNT, plan.payment.accountId)
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        demoProbeForTests = { d, p -> probes += d to p }
        val d = frames(Lesson.BILLS, "contas_fixas_sem_dados", s) { _, i ->
            if (i == 4) assertTrue("a conta dos exemplos paga", has(Res.s(R.string.wallet_conta_principal)))
        }
        val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("a cena não foi medida")
        val missing = missingPieces(d, p)
        assertTrue("peças que não estão na cena: $missing", missing.isEmpty())
        val after = c.repo.snapshot.value!!
        assertTrue("nada foi para o banco", after.accounts.isEmpty() && after.bills.isEmpty() && after.txs.isEmpty())
        // As imagens desta conferência não entram na numeração: são só para conferir.
        File("screenshots").listFiles { f -> f.name.contains("_sem_dados") }?.forEach { it.delete() }
    }

    /**
     * RF-GUI-09/10: os orçamentos, com os dados da pessoa: em Planejar › Orçamentos, "Novo orçamento"; a folha de verdade
     * (o limite por mês e a categoria na grade) e o "Salvar orçamento"; o bloco novo na lista, com a barra enchendo com o
     * que já saiu no mês e o quanto resta; e, de perto, como a categoria deve fechar o mês. A categoria é de gasto do dia a
     * dia (sem conta fixa, nem a das dívidas nem "Outros"), ainda sem orçamento e com gasto no mês; o limite deixa a barra
     * longe do tom de atenção (80%); o bloco novo fica no lugar em que a tela o põe; e nada vai para o banco.
     */
    @Test fun orcamentos() {
        val s = seeded()
        val input = input(Lesson.BUDGETS, s)
        val plan = budgetsPlan(input)
        val cat = plan.category
        val ym = day.ym()
        assertTrue("só os dados da pessoa: ${input.data.samples}", input.data.samples.isEmpty())
        assertTrue("uma categoria de gasto à vista", cat.kind == CategoryKind.EXPENSE && !cat.archived)
        assertTrue("ainda sem orçamento", s.budgets.none { it.categoryId == cat.id })
        assertTrue("de gasto do dia a dia: sem conta fixa", s.bills.none { it.active && it.categoryId == cat.id })
        assertTrue("nem a das dívidas nem \"Outros\"", cat.icon != DefaultData.DEBT_ICON && cat.icon != DefaultData.MORE_ICON)
        val spent = input.l.categorySpent(ym, cat.id)
        assertTrue("com gasto no mês", spent > 0)
        assertTrue("a barra enche sem chegar ao tom de atenção: $spent de ${plan.limit}", spent * 10 < plan.limit * 8)
        assertTrue("antes de salvar, a lista não tem o bloco", plan.before.usages.none { it.category.id == cat.id })
        val usage = plan.after.usages.first { it.category.id == cat.id }
        assertEquals("o limite digitado", plan.limit, usage.limit)
        assertEquals("o que já saiu no mês", spent, usage.spent)
        assertEquals("a fileira e o lado do bloco novo", plan.after.usages.indexOf(usage), plan.row * 2 + plan.column)
        assertTrue("a barra enche aos poucos: ${plan.fills}", plan.fills.size in 2..6 && plan.fills.zipWithNext().all { (a, b) -> a < b })
        assertEquals(1f, plan.fills.last(), 1e-4f)
        val forecast = plan.after.forecasts[cat.id]
        assertNotNull("como a categoria fecha o mês (no meio do mês, a tela mostra)", forecast)
        val limitField = Res.s(R.string.amount_a11y, Res.s(R.string.plan_limite_por_mes), Money.format(plan.limit))
        frames(Lesson.BUDGETS, "orcamentos", s) { _, i ->
            when (i) {
                0 -> {
                    assertTrue("Planejar", has(Res.s(R.string.tab_plan)))
                    assertTrue("a parte dos orçamentos", has(Res.s(R.string.home_shortcut_budgets)))
                    assertTrue("o botão do orçamento novo", has(Res.s(R.string.plan_novo_orcamento)))
                }
                1 -> {
                    assertTrue("a folha", has(Res.s(R.string.plan_quanto_voce_quer_gastar)))
                    assertTrue("o limite, no campo", rule.onAllNodesWithContentDescription(limitField).fetchSemanticsNodes().isNotEmpty())
                    assertTrue(
                        "a categoria escolhida na grade",
                        rule.onAllNodes(hasText(cat.name) and isSelected()).fetchSemanticsNodes().isNotEmpty(),
                    )
                }
                2 -> {
                    assertTrue("a mensagem", has(Res.s(R.string.plan_orcamento_salvo)))
                    assertTrue("o bloco novo na lista", has(cat.name))
                }
                3 -> assertTrue("o quanto resta", has(Res.s(R.string.budget_left, Money.format(usage.remaining))))
                4 -> assertTrue("como a categoria fecha o mês", has(Res.s(R.string.budget_tile_close, Money.format(forecast!!.mid))))
            }
        }
        assertUnchanged(s)
    }

    /**
     * RF-GUI-09 e RF-PRV-06: no último dia do mês, a tela não mostra mais como a categoria fecha, e a demonstração também
     * não: a legenda do passo 5 fala do resto do mês, o contorno fica na linha que o bloco mostra (o ritmo, ou o quanto já
     * saiu do limite), cada peça do roteiro está na cena e nada vai para o banco.
     */
    @Test fun orcamentosNoUltimoDiaDoMes() {
        val s = seeded()
        val last = day.withDayOfMonth(day.lengthOfMonth())
        val input = DemoInput(LessonDemoData.of(Lesson.BUDGETS, s, settings.defaultAccountId, last), last, settings)
        val plan = budgetsPlan(input)
        assertTrue("sem como fecha o mês", plan.after.forecasts.isEmpty())
        val d = LessonDemos.build(Lesson.BUDGETS, input)!!
        assertEquals(Res.s(R.string.demo_budgets_5b), d.steps[4].caption)
        assertTrue("até cerca de 20 s (RF-GUI-09): ${d.total} ms", d.total <= 26_000)
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        demoProbeForTests = { demo, probe -> probes += demo to probe }
        rule.mainClock.autoAdvance = false
        show(d)
        waitReady()
        val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("a cena não foi medida")
        val missing = missingPieces(d, p)
        assertTrue("peças que não estão na cena: $missing", missing.isEmpty())
        at(d.steps[4].still)
        rule.onNodeWithText(caption(d, 4)).assertIsDisplayed()
        val usage = plan.after.usages.first { it.category.id == plan.category.id }
        val cross = plan.after.crossDay[plan.category.id]
        val line = if (cross != null) Res.s(R.string.budget_tile_pace, cross)
        else Res.s(R.string.goal_progress, Money.format(usage.spent), Money.format(usage.limit))
        assertTrue("a linha que o bloco mostra no último dia: $line", has(line))
        assertFalse("nada de como fecha o mês", has(Res.s(R.string.budget_tile_close, "#").substringBefore("#").trim()))
        assertUnchanged(s)
    }

    /**
     * RF-GUI-10: com todas as categorias de gasto já com orçamento, a demonstração dá o limite a uma das de sempre que a
     * pessoa não tem e, como ela ainda não teve gasto, com os gastos de exemplo do mês, tudo só na memória: a folha a
     * oferece na grade, o bloco novo aparece com a barra enchendo aos poucos, cada peça do roteiro está na cena e nada vai
     * para o banco.
     */
    @Test fun orcamentosSemCategoriaLivreUsaUmaDasDeSempre() {
        val s = seeded()
        val free = s.categories.filter { it.kind == CategoryKind.EXPENSE && !it.archived && s.budgets.none { b -> b.categoryId == it.id } }
        val full = s.copy(budgets = (s.budgets + free.map { Budget(it.id, SampleScale.m(500_00)) }).sortedBy { it.categoryId })
        val input = input(Lesson.BUDGETS, full)
        assertEquals(setOf(LessonDemoData.Need.FREE_CATEGORY, LessonDemoData.Need.SPENDING), input.data.samples)
        val plan = budgetsPlan(input)
        assertEquals(LessonDemoData.SAMPLE_CATEGORY, plan.category.id)
        assertTrue("a barra enche com os gastos de exemplo, um salto cada: ${plan.fills}", plan.fills.size == 4 && plan.fills.zipWithNext().all { (a, b) -> a < b })
        assertEquals(1f, plan.fills.last(), 1e-4f)
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        demoProbeForTests = { d, p -> probes += d to p }
        val d = frames(Lesson.BUDGETS, "orcamentos_sem_categoria_livre", full) { _, i ->
            if (i == 1) assertTrue("a categoria na grade", has(plan.category.name))
            if (i == 3) assertTrue("o bloco novo", has(plan.category.name))
        }
        val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("a cena não foi medida")
        val missing = missingPieces(d, p)
        assertTrue("peças que não estão na cena: $missing", missing.isEmpty())
        assertUnchanged(s)
        // As imagens desta conferência não entram na numeração: são só para conferir.
        File("screenshots").listFiles { f -> f.name.contains("_sem_categoria_livre") }?.forEach { it.delete() }
    }

    /**
     * RF-GUI-10: sem dados (sem conta, sem categoria e sem lançamento), a demonstração dos orçamentos usa a conta dos
     * exemplos, a primeira das categorias de sempre e os gastos de exemplo do mês, tudo só na memória: a barra do bloco
     * novo enche em quatro saltos com eles, longe do tom de atenção; o bloco mostra o quanto resta e como a categoria
     * fecha o mês; cada peça do roteiro está na cena e nada vai para o banco.
     */
    @Test fun orcamentosSemDadosUsaOsDeExemplo() {
        val s = empty()
        assertTrue(s.accounts.isEmpty() && s.budgets.isEmpty() && s.txs.isEmpty())
        assertTrue(s.categories.none { it.kind == CategoryKind.EXPENSE && !it.archived })
        val input = input(Lesson.BUDGETS, s)
        assertEquals(
            setOf(LessonDemoData.Need.ACCOUNT, LessonDemoData.Need.FREE_CATEGORY, LessonDemoData.Need.SPENDING), input.data.samples,
        )
        val plan = budgetsPlan(input)
        assertEquals("a categoria dos exemplos", LessonDemoData.SAMPLE_CATEGORY, plan.category.id)
        assertEquals(DefaultData.categories().first { it.kind == CategoryKind.EXPENSE }.name, plan.category.name)
        val samples = input.data.s.txs.filter { it.id < 0 }
        assertEquals(4, samples.size)
        assertTrue(
            "os gastos de exemplo, na conta dos exemplos e na categoria do bloco novo",
            samples.all { it.accountId == LessonDemoData.SAMPLE_ACCOUNT && it.categoryId == LessonDemoData.SAMPLE_CATEGORY },
        )
        val first = plan.category
        val usage = plan.after.usages.first { it.category.id == first.id }
        assertEquals(samples.sumOf { it.amount }, usage.spent)
        assertTrue("a barra enche em quatro saltos: ${plan.fills}", plan.fills.size == 4 && plan.fills.zipWithNext().all { (a, b) -> a < b })
        assertEquals(1f, plan.fills.last(), 1e-4f)
        assertTrue("longe do tom de atenção: ${usage.spent} de ${plan.limit}", usage.spent * 10 < plan.limit * 8)
        val forecast = plan.after.forecasts[first.id]
        assertNotNull("como a categoria fecha o mês", forecast)
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        demoProbeForTests = { d, p -> probes += d to p }
        val d = frames(Lesson.BUDGETS, "orcamentos_sem_dados", s) { _, i ->
            if (i == 3) assertTrue("o quanto resta", has(Res.s(R.string.budget_left, Money.format(usage.remaining))))
            if (i == 4) assertTrue("como a categoria fecha o mês", has(Res.s(R.string.budget_tile_close, Money.format(forecast!!.mid))))
        }
        val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("a cena não foi medida")
        val missing = missingPieces(d, p)
        assertTrue("peças que não estão na cena: $missing", missing.isEmpty())
        val after = c.repo.snapshot.value!!
        assertTrue("nada foi para o banco", after.accounts.isEmpty() && after.budgets.isEmpty() && after.txs.isEmpty())
        // As imagens desta conferência não entram na numeração: são só para conferir.
        File("screenshots").listFiles { f -> f.name.contains("_sem_dados") }?.forEach { it.delete() }
    }

    /**
     * RF-GUI-09/10: o painel do mês, com os dados da pessoa: em Planejar › Orçamentos, "Ver painel do mês"; o painel de
     * verdade, com a categoria que passou do limite; "Remanejar", com a folha de verdade já escolhida (para onde, a que
     * passou; de onde, a de mais folga; quanto, o que passou, arredondado para cima); "Passar", a mensagem e a mudança na
     * linha; e "Mudanças deste mês". Os dados são os da pessoa (sem nenhum orçamento que passou, um gasto de exemplo, só na
     * memória); depois de remanejar, a categoria que passou fica dentro do limite; e nada vai para o banco.
     */
    @Test fun painelDoMes() {
        val s = seeded()
        val input = input(Lesson.MONTH, s)
        val plan = monthPlan(input)
        val ym = day.ym()
        assertTrue(
            "só os dados da pessoa (e, no máximo, o gasto que passa do limite): ${input.data.samples}",
            (input.data.samples - LessonDemoData.Need.OVER).isEmpty(),
        )
        monthInvariants(input, plan)
        val names = input.data.s.categories.associate { it.id to it.name }
        val fromName = names.getValue(plan.from)
        val toName = names.getValue(plan.to)
        val free = input.l.budgetUsages(ym).first { it.category.id == plan.from }.remaining
        val amount = Money.format(plan.amount)
        frames(Lesson.MONTH, "painel_do_mes", s) { _, i ->
            when (i) {
                0 -> {
                    assertTrue("Planejar", has(Res.s(R.string.tab_plan)))
                    assertTrue("o botão do painel", has(Res.s(R.string.moment_panel)))
                }
                1 -> {
                    assertTrue("o painel", has(Res.s(R.string.budget_month_title, Dates.monthInSentence(ym))))
                    assertTrue("a categoria que passou", has(toName))
                }
                2 -> {
                    assertTrue("a folha", has(Res.s(R.string.budget_move_title)))
                    assertTrue("de onde sai, com o que tem livre", has(Res.s(R.string.budget_move_free, fromName, Money.format(free))))
                    assertTrue("o botão com o valor", has(Res.s(R.string.budget_move_button, amount)))
                }
                3 -> {
                    assertTrue("a mensagem", has(Res.s(R.string.moment_moved, amount, fromName, toName)))
                    assertTrue("a mudança na linha", has(Res.s(R.string.budget_month_adjusted, "+$amount")))
                }
                4 -> {
                    assertTrue("as mudanças deste mês", has(Res.s(R.string.budget_month_moves)))
                    assertTrue("a linha nova", has(Res.s(R.string.budget_month_move_row, amount, fromName, toName)))
                }
            }
        }
        assertUnchanged(s)
    }

    /**
     * RF-GUI-09/10: no primeiro dia do mês (quase nada gasto ainda) e no último, a demonstração do painel do mês continua
     * com uma categoria que passou do limite e outra com folga para cobrir; cada peça do roteiro está na cena e nada vai
     * para o banco.
     */
    @Test fun painelDoMesNoPrimeiroDia() = monthAt(day.withDayOfMonth(1))

    @Test fun painelDoMesNoUltimoDia() = monthAt(day.withDayOfMonth(day.lengthOfMonth()))

    private fun monthAt(date: LocalDate) {
        val s = seeded()
        val input = DemoInput(LessonDemoData.of(Lesson.MONTH, s, settings.defaultAccountId, date), date, settings)
        monthInvariants(input, monthPlan(input))
        val d = LessonDemos.build(Lesson.MONTH, input)!!
        assertTrue("até cerca de 20 s (RF-GUI-09): ${d.total} ms", d.total <= 26_000)
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        demoProbeForTests = { demo, probe -> probes += demo to probe }
        rule.mainClock.autoAdvance = false
        show(d)
        waitReady()
        val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("a cena não foi medida")
        val missing = missingPieces(d, p)
        assertTrue("peças que não estão na cena: $missing", missing.isEmpty())
        assertUnchanged(s)
    }

    /**
     * RF-GUI-10: sem dados, a demonstração do painel do mês usa a conta dos exemplos, dois orçamentos de exemplo nas
     * categorias de sempre e o gasto de exemplo que faz um passar do limite, num valor quebrado, tudo só na memória: o
     * "Remanejar" cobre o que passou e a categoria fecha o mês abaixo do limite; cada peça do roteiro está na cena e nada
     * vai para o banco.
     */
    @Test fun painelDoMesSemDadosUsaOsDeExemplo() {
        val s = empty()
        val input = input(Lesson.MONTH, s)
        assertEquals(setOf(LessonDemoData.Need.ACCOUNT, LessonDemoData.Need.BUDGETS, LessonDemoData.Need.OVER), input.data.samples)
        val plan = monthPlan(input)
        monthInvariants(input, plan)
        assertTrue("as duas categorias são as dos exemplos", plan.from < 0 && plan.to < 0)
        val amount = Money.format(plan.amount)
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        demoProbeForTests = { d, p -> probes += d to p }
        val d = frames(Lesson.MONTH, "painel_do_mes_sem_dados", s) { _, i ->
            if (i == 2) assertTrue("o botão com o valor", has(Res.s(R.string.budget_move_button, amount)))
        }
        val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("a cena não foi medida")
        val missing = missingPieces(d, p)
        assertTrue("peças que não estão na cena: $missing", missing.isEmpty())
        val after = c.repo.snapshot.value!!
        assertTrue(
            "nada foi para o banco",
            after.accounts.isEmpty() && after.budgets.isEmpty() && after.txs.isEmpty() && after.budgetAdjustments.isEmpty(),
        )
        // As imagens desta conferência não entram na numeração: são só para conferir.
        File("screenshots").listFiles { f -> f.name.contains("_painel_do_mes_sem_dados") }?.forEach { it.delete() }
    }

    /**
     * As regras do painel do mês que valem em qualquer dia e com quaisquer dados: pelo menos dois orçamentos; para onde vai
     * passou do limite; de onde sai é outra, com folga para o valor; o valor cobre o que passou; depois de remanejar, a
     * que passou fica dentro do limite e a outra perde só o valor (com o gasto de exemplo, a que passou fica abaixo do
     * limite: sem a barra vermelha).
     */
    private fun monthInvariants(input: DemoInput, plan: MonthPlan) {
        val ym = input.today.ym()
        val before = input.l.budgetUsages(ym)
        assertTrue("pelo menos dois orçamentos", before.size >= 2)
        val to = before.first { it.category.id == plan.to }
        val from = before.first { it.category.id == plan.from }
        assertTrue("para onde vai passou do limite: ${to.remaining}", to.remaining < 0)
        assertTrue("de onde sai é outra", plan.from != plan.to)
        assertTrue("o valor cobre o que passou: ${plan.amount} para ${-to.remaining}", plan.amount >= -to.remaining)
        assertTrue("e cabe no que sobra: ${plan.amount} de ${from.remaining}", plan.amount <= from.remaining)
        val after = plan.moved.l.budgetUsages(ym)
        val toAfter = after.first { it.category.id == plan.to }.remaining
        assertTrue("depois, dentro do limite: $toAfter", toAfter >= 0)
        assertEquals(from.remaining - plan.amount, after.first { it.category.id == plan.from }.remaining)
        if (LessonDemoData.Need.OVER in input.data.samples) assertTrue("com o gasto de exemplo, sem a barra vermelha", toAfter > 0)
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
     * RF-GUI-09: em cada demonstração, a câmera, o dedo e os destaques acham a peça que procuram em cada instante do roteiro
     * (a medida feita antes de tocar). Um nome errado ou uma peça que ainda não está na cena faria a câmera cair na cena
     * inteira, o dedo sumir ou o destaque não aparecer sem ninguém perceber. Os pontos da câmera e do dedo vêm na ordem do
     * tempo: o tocador acha o trecho de cada instante pelo último ponto que já passou, e um ponto mais cedo que o anterior
     * pularia um pedaço do caminho (o dedo sumiria de repente no meio do levantar). As categorias também do jeito de quem
     * vem da 1.9 (com o passo das sugeridas).
     */
    @Test fun cadaPecaDoRoteiroEstaNaCena() {
        val s = seeded()
        val from19 = s.copy(categories = s.categories.filter { c -> DefaultData.suggestions.none { it.icon == c.icon } })
        val runs = demos.map { it.first to s } + (Lesson.CATEGORIES to from19)
        val probes = ArrayList<Pair<Demo, DemoProbe>>()
        val problems = ArrayList<String>()
        demoProbeForTests = { d, p -> probes += d to p }
        rule.mainClock.autoAdvance = false
        show(build(runs.first().first, runs.first().second))
        for ((k, run) in runs.withIndex()) {
            if (k > 0) {
                rule.runOnUiThread { current = build(run.first, run.second); Snapshot.sendApplyNotifications() }
                rule.mainClock.advanceTimeByFrame()
            }
            waitReady()
            val d = current!!
            val p = probes.lastOrNull { it.first === d }?.second ?: throw AssertionError("${d.lesson}: a cena não foi medida")
            val missing = missingPieces(d, p) + outOfOrder(d)
            if (missing.isNotEmpty()) problems += "${d.lesson}: $missing"
        }
        assertTrue("peças que não estão na cena ou pontos fora da ordem do tempo: $problems", problems.isEmpty())
    }

    /** Os pontos da câmera e do dedo de [d] que vêm antes do ponto anterior na lista (o tocador os pularia). */
    private fun outOfOrder(d: Demo): List<String> = buildList {
        d.cams.zipWithNext().forEach { (a, b) -> if (b.t < a.t) add("câmera: ${b.t} ms depois do ponto de ${a.t} ms") }
        d.finger.zipWithNext().forEach { (a, b) -> if (b.t < a.t) add("dedo: ${b.t} ms depois do ponto de ${a.t} ms") }
    }

    /** As peças do roteiro de [d] que a medida [p] não achou no instante em que a câmera, o dedo ou o destaque as usa. */
    private fun missingPieces(d: Demo, p: DemoProbe): List<String> = buildList {
        for (cam in d.cams) {
            listOfNotNull(cam.anchor, cam.keep).forEach { a -> if (p.rect(a, cam.t) == null) add("câmera: $a em ${cam.t} ms") }
        }
        for (pt in d.finger) if (p.rect(pt.anchor, pt.t) == null) add("dedo: ${pt.anchor} em ${pt.t} ms")
        for (sp in d.spots) {
            val t = sp.from + DemoSpot.FADE
            if (p.rect(sp.anchor, t) == null) add("destaque: ${sp.anchor} em $t ms")
        }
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
        val data = LessonDemoData.of(Lesson.PHRASE, s, null, day)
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
            // Só as demonstrações que digitam um valor de exemplo (as categorias não mostram valor nenhum).
            if (examples(lesson, l).any { it != 0L }) assertTrue("${lesson.name}: o exemplo digitado continua à vista", shownExample)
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
            Lesson.VOICE -> Spoken.entries(TourExamples.lunchPhrase(), l.parseContext(settings)).mapNotNull { it.amount }
            // Com os valores escondidos, a demonstração mexe no almoço de exemplo: o valor dele e o de cada tecla no campo.
            Lesson.EDIT -> {
                val lunch = PhraseParser(l.parseContext(settings)).parse(TourExamples.lunchPhrase()).amount!!
                listOf(lunch) + amountKeystrokes(lunch, editedAmount(lunch))
            }
            Lesson.CALCULATOR -> listOf(SampleScale.m(32_50) + SampleScale.m(18_90), SampleScale.m(32_50), SampleScale.m(18_90))
            // O valor da conta fixa nova, tecla por tecla (o mesmo na folha do "Paguei" e no pagamento).
            Lesson.BILLS -> prefixes(billsPlan(input(Lesson.BILLS, l.s)).amount)
            // O limite do orçamento vem dos dados da pessoa (o que ela gasta): com os valores escondidos, o campo também o
            // esconde, e nenhum valor fica à vista.
            Lesson.BUDGETS -> emptyList()
            // Os valores do painel do mês vêm dos orçamentos da pessoa: com os valores escondidos, a folha "Remanejar" também
            // esconde o que passa (o campo e o botão), e nenhum valor fica à vista.
            Lesson.MONTH -> emptyList()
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
