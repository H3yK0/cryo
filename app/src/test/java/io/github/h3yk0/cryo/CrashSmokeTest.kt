// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtKind
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.AccountDetailScreen
import io.github.h3yk0.cryo.ui.screens.AccountEditorScreen
import io.github.h3yk0.cryo.ui.screens.AlertSettingsScreen
import io.github.h3yk0.cryo.ui.screens.AutoBackupScreen
import io.github.h3yk0.cryo.ui.screens.BillEditorScreen
import io.github.h3yk0.cryo.ui.screens.BudgetIncomeScreen
import io.github.h3yk0.cryo.domain.SimPurchase
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.screens.SimulateScreen
import io.github.h3yk0.cryo.ui.screens.BudgetMonthScreen
import io.github.h3yk0.cryo.ui.screens.CardDetailScreen
import io.github.h3yk0.cryo.ui.screens.CardEditorScreen
import io.github.h3yk0.cryo.ui.screens.CategoriesScreen
import io.github.h3yk0.cryo.ui.screens.CategoryEditorScreen
import io.github.h3yk0.cryo.ui.screens.DebtDetailScreen
import io.github.h3yk0.cryo.ui.screens.DebtEditorScreen
import io.github.h3yk0.cryo.ui.screens.DebtPlanScreen
import io.github.h3yk0.cryo.ui.screens.DevScreen
import io.github.h3yk0.cryo.ui.screens.GoalEditorScreen
import io.github.h3yk0.cryo.ui.screens.GoalsArchiveScreen
import io.github.h3yk0.cryo.ui.screens.HealthScreen
import io.github.h3yk0.cryo.ui.screens.HomeScreen
import io.github.h3yk0.cryo.ui.screens.ImportReportScreen
import io.github.h3yk0.cryo.ui.screens.ImportScreen
import io.github.h3yk0.cryo.ui.screens.ImportsScreen
import io.github.h3yk0.cryo.ui.screens.InboxScreen
import io.github.h3yk0.cryo.ui.screens.InsightsScreen
import io.github.h3yk0.cryo.ui.screens.InvestmentDetailScreen
import io.github.h3yk0.cryo.ui.screens.InvestmentEditorScreen
import io.github.h3yk0.cryo.ui.screens.LearnScreen
import io.github.h3yk0.cryo.ui.screens.PlanScreen
import io.github.h3yk0.cryo.ui.screens.ProfileScreen
import io.github.h3yk0.cryo.ui.screens.RecurringScreen
import io.github.h3yk0.cryo.ui.screens.SettingsScreen
import io.github.h3yk0.cryo.ui.screens.TourScreen
import io.github.h3yk0.cryo.ui.screens.TransactionsScreen
import io.github.h3yk0.cryo.ui.screens.VoiceSettingsScreen
import io.github.h3yk0.cryo.ui.screens.WalletArchiveScreen
import io.github.h3yk0.cryo.ui.screens.WalletScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import io.github.h3yk0.cryo.ui.tx.TxEditorScreen
import io.github.h3yk0.cryo.domain.Layouts
import io.github.h3yk0.cryo.domain.WidgetConfig
import io.github.h3yk0.cryo.ui.components.ArrangeGroup
import io.github.h3yk0.cryo.ui.components.ArrangeSheet
import io.github.h3yk0.cryo.ui.widget.WidgetConfigScreen
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.ui.learn.DemoState
import io.github.h3yk0.cryo.ui.learn.LessonDemoScreen
import io.github.h3yk0.cryo.ui.learn.LessonDemos
import io.github.h3yk0.cryo.ui.learn.demoStateForTests
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import io.github.h3yk0.cryo.domain.Res
import org.junit.Assert.assertTrue

/**
 * RNF-EST-01 (1.7, LA1 da 1.7): nenhuma tela fecha nem trava. Cada teste abre **todas** as telas do app, uma de cada vez,
 * numa situação difícil (sem dado nenhum, com os dados de exemplo, com os valores escondidos, no escuro, em árabe, com a
 * fonte em 200%), rola até o fim (o que está fora da tela só é desenhado ao rolar) e falha dizendo qual tela quebrou.
 * As telas de detalhe também abrem com um código que não existe (o aviso de uma conta já apagada, por exemplo). As
 * demonstrações do "Aprender o Cryo" (2.0, RF-GUI-09) passam pelo instante de cada passo e pelo fim.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class CrashSmokeTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = LocalDate.now()
    private val base = AppSettings(onboardingDone = true, dynamicColor = false, userName = "Marina")

    /** A demonstração que está na tela (parada: quem anda pela linha do tempo é o teste). */
    private var demoState: DemoState? = null

    @Before fun setUp() {
        io.github.h3yk0.cryo.domain.engine.EngineRunner.inline = true
        demoStateForTests = { it.playing = false; demoState = it }
        c = AppContainer(ApplicationProvider.getApplicationContext())
    }

    @After fun tearDown() { demoStateForTests = null }

    private fun seed() {
        runBlocking {
            seed(c, day)
            // 2.0 (LA3, RF-DIV-10..12): "Me devem" com dados, nos dois combinados: uma data que já passou (atrasado) e parcelas.
            c.repo.createReceivable(
                Debt(
                    name = "Ana", kind = DebtKind.PERSON, color = 0, initialBalance = 0, startYm = day.ym().key(),
                    deadline = day.minusDays(3), side = DebtSide.OWED_TO_ME,
                ),
                lent = 45_000, accountId = 1, date = day.minusDays(20),
            )
            c.repo.createReceivable(
                Debt(
                    name = "Bruno", kind = DebtKind.PERSON, color = 0, initialBalance = 60_000, installmentAmount = 15_000,
                    installmentCount = 4, dueDay = 10, startYm = day.ym().key(), side = DebtSide.OWED_TO_ME,
                ),
                lent = 0, accountId = null, date = day,
            )
        }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 && (c.repo.snapshot.value?.debts?.count { it.side == DebtSide.OWED_TO_ME } ?: 0) == 2 }
    }

    /** As telas do catálogo (TELA-*), com os códigos que existem nos dados (e um que não existe). */
    private fun screens(): List<Pair<String, @Composable () -> Unit>> {
        rule.waitUntil(10_000) { c.repo.snapshot.value != null }
        val s = c.repo.snapshot.value!!
        val missing = 987_654L
        val account = s.accounts.firstOrNull()?.id ?: missing
        val card = s.cards.firstOrNull()?.id ?: missing
        val inv = s.investments.firstOrNull()?.id ?: missing
        val debt = s.debts.firstOrNull()?.id ?: missing
        val owed = s.debts.firstOrNull { it.side == DebtSide.OWED_TO_ME }?.id ?: missing
        val goal = s.goals.firstOrNull()?.id ?: missing
        val bill = s.bills.firstOrNull()?.id ?: missing
        val tx = s.txs.firstOrNull()?.id ?: missing
        val cat = s.categories.firstOrNull()?.id ?: missing
        val screens: List<Pair<String, @Composable () -> Unit>> = listOf(
            "inicio" to { HomeScreen() },
            "central de avisos" to { InboxScreen() },
            "extrato" to { TransactionsScreen(null) },
            "extrato por categoria" to { TransactionsScreen(cat) },
            "orçamentos" to { PlanScreen(0) },
            "contas fixas" to { PlanScreen(1) },
            "metas" to { PlanScreen(2) },
            "investimentos" to { PlanScreen(3) },
            "análises" to { InsightsScreen() },
            "carteira" to { WalletScreen() },
            "arquivados da carteira" to { WalletArchiveScreen() },
            "dívidas" to { PlanScreen(4) },
            "plano para quitar" to { DebtPlanScreen() },
            "saúde financeira" to { HealthScreen() },
            "o que se repete" to { RecurringScreen() },
            "painel do mês" to { BudgetMonthScreen() },
            "orçamento pela renda" to { BudgetIncomeScreen() },
            // RF-SIM (1.9): a simulação vazia e com compras (à vista na conta, parcelada no cartão, carnê num mês que vem,
            // uma desligada) e os dois formulários que ela abre já preenchidos (com um cartão que pode não existir).
            "simular compras" to { SimulateScreen() },
            "simular compras com compras" to {
                val ym = java.time.YearMonth.now()
                SimulateScreen(
                    listOf(
                        SimPurchase(1, "Fone", 19_990, ym, accountId = account, categoryId = cat),
                        SimPurchase(2, "Geladeira", 300_000, ym, cardId = card, installments = 10, cashPrice = 270_000),
                        SimPurchase(3, "", 120_000, ym.plusMonths(2), accountId = account, installments = 6),
                        SimPurchase(4, "Viagem", 9_000_000, ym, accountId = missing, on = false),
                    ),
                )
            },
            "lançamento vindo da simulação" to {
                TxEditorScreen(txId = null, initialType = TxType.EXPENSE, presetAccountId = null, presetCardId = null, onDone = {},
                    preset = SimPurchase(1, "Geladeira", 300_000, java.time.YearMonth.now(), cardId = card, installments = 10))
            },
            "conta fixa vinda da simulação" to {
                BillEditorScreen(null, CategoryKind.EXPENSE, SimPurchase(1, "Curso", 120_000, java.time.YearMonth.now(), accountId = account, installments = 6))
            },
            "metas arquivadas" to { GoalsArchiveScreen() },
            "ajustes" to { SettingsScreen() },
            "ajustes da voz" to { VoiceSettingsScreen() },
            "avisos e sons" to { AlertSettingsScreen() },
            "backup automático" to { AutoBackupScreen() },
            "categorias" to { CategoriesScreen() },
            "perfil" to { ProfileScreen() },
            "aprender o cryo" to { LearnScreen() },
            "importações feitas" to { ImportsScreen() },
            "importar extrato" to { ImportScreen() },
            "relatório da importação" to { ImportReportScreen() },
            "modo desenvolvedor" to { DevScreen() },
            "passeio" to { TourScreen() },
            "novo lançamento" to { TxEditorScreen(txId = null, initialType = TxType.EXPENSE, presetAccountId = null, presetCardId = null, onDone = {}) },
            "nova receita" to { TxEditorScreen(txId = null, initialType = TxType.INCOME, presetAccountId = null, presetCardId = null, onDone = {}) },
            "nova transferência" to { TxEditorScreen(txId = null, initialType = TxType.TRANSFER, presetAccountId = null, presetCardId = null, onDone = {}) },
            "editar lançamento" to { TxEditorScreen(txId = tx, initialType = TxType.EXPENSE, presetAccountId = null, presetCardId = null, onDone = {}) },
            "conta" to { AccountDetailScreen(account) },
            "editar conta" to { AccountEditorScreen(account) },
            "nova conta" to { AccountEditorScreen(null) },
            "cartão" to { CardDetailScreen(card) },
            "editar cartão" to { CardEditorScreen(card) },
            "investimento" to { InvestmentDetailScreen(inv) },
            "editar investimento" to { InvestmentEditorScreen(inv) },
            "dívida" to { DebtDetailScreen(debt) },
            "editar dívida" to { DebtEditorScreen(debt) },
            "nova dívida" to { DebtEditorScreen(null) },
            // 2.0 (LA3): "Me devem" (a lista, quem me deve, o cadastro e a edição).
            "me devem" to { PlanScreen(4, owed = true) },
            "quem me deve" to { DebtDetailScreen(owed) },
            "editar quem me deve" to { DebtEditorScreen(owed) },
            "anotar quem me deve" to { DebtEditorScreen(null, owed = true) },
            "editar meta" to { GoalEditorScreen(goal) },
            "nova meta" to { GoalEditorScreen(null) },
            "editar conta fixa" to { BillEditorScreen(bill, CategoryKind.EXPENSE) },
            "nova conta a receber" to { BillEditorScreen(null, CategoryKind.INCOME) },
            "editar categoria" to { CategoryEditorScreen(cat, CategoryKind.EXPENSE) },
            "nova categoria de entrada" to { CategoryEditorScreen(null, CategoryKind.INCOME) },
            "conta que não existe" to { AccountDetailScreen(missing) },
            "cartão que não existe" to { CardDetailScreen(missing) },
            "dívida que não existe" to { DebtDetailScreen(missing) },
            "investimento que não existe" to { InvestmentDetailScreen(missing) },
            "lançamento que não existe" to { TxEditorScreen(txId = missing, initialType = TxType.EXPENSE, presetAccountId = null, presetCardId = null, onDone = {}) },
            // 1.7 (DLA de 23/11/2026): o bloqueio por tempo e o modo privacidade só aparecem com o bloqueio ligado.
            "ajustes com o bloqueio" to {
                CompositionLocalProvider(LocalSettings provides LocalSettings.current.copy(lockEnabled = true, lockAfter = 0, privacyMode = true)) { SettingsScreen() }
            },
            // RF-ORG: as telas com blocos escondidos e fora de ordem, e a folha de organizar.
            "telas com blocos escondidos" to {
                val hidden = mapOf(
                    Layouts.HOME to "-mes,recentes,atalhos,frase,blocos", Layouts.HOME_TILES to "-contas,metas",
                    Layouts.INSIGHTS to "calendario,-saude,fim", Layouts.WALLET to "-patrimonio,cartoes",
                    Layouts.BUDGETS to "-geral,categorias", Layouts.BILLS to "-pagar,repete", Layouts.GOALS to "-total,metas",
                )
                CompositionLocalProvider(LocalSettings provides LocalSettings.current.copy(layouts = hidden)) {
                    androidx.compose.foundation.layout.Column {
                        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { HomeScreen() }
                        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { InsightsScreen() }
                    }
                }
            },
            "organizar esta tela" to {
                ArrangeSheet(
                    listOf(
                        ArrangeGroup(Layouts.HOME, "Partes", listOf("atalhos" to "Atalhos", "frase" to "Frase", "mes" to "O mês", "blocos" to "Blocos", "recentes" to "Recentes")),
                        ArrangeGroup(Layouts.HOME_TILES, "Blocos", listOf("contas" to "Contas", "orcamentos" to "Orçamentos", "metas" to "Metas")),
                    ),
                    onDismiss = {},
                )
            },
            // RF-WID-02: a tela de editar o widget (uma Activity própria, sem dados).
            "editar o widget" to { WidgetConfigScreen(WidgetConfig()) {} },
            // 1.8 (DLA de 24/11/2026): a cor do tema (com a cor livre aberta), as datas festivas, o fluxo em Pizza, o Início no
            // Natal e no Réveillon (com as animações) e o app numa cor gerada.
            "cor do tema" to { io.github.h3yk0.cryo.ui.screens.ThemeScreen() },
            "cor do tema, cor livre" to {
                CompositionLocalProvider(LocalSettings provides LocalSettings.current.copy(themeColor = "custom", themeCustom = io.github.h3yk0.cryo.ui.theme.ThemeChoice.packCustom(120.0, 0.2))) {
                    io.github.h3yk0.cryo.ui.screens.ThemeScreen()
                }
            },
            "datas festivas" to { io.github.h3yk0.cryo.ui.screens.FestiveScreen() },
            "fluxo em pizza" to { CompositionLocalProvider(LocalSettings provides LocalSettings.current.copy(flowView = 2)) { InsightsScreen() } },
            "início no natal" to { festive(java.time.LocalDate.of(2026, 12, 20)) { HomeScreen() } },
            "início no réveillon" to { festive(java.time.LocalDate.of(2026, 12, 31)) { HomeScreen() } },
            "app no grafite" to {
                io.github.h3yk0.cryo.ui.theme.CryoThemeFor(io.github.h3yk0.cryo.ui.theme.ThemeChoice.Preset(io.github.h3yk0.cryo.ui.theme.ThemeColor.GRAFITE), dark = false) { HomeScreen() }
            },
        )
        // RF-GUI-09 (2.0): as demonstrações do "Aprender o Cryo" e um atalho antigo, com o nome de uma lição que não
        // existe (a tela volta sozinha).
        val demos: List<Pair<String, @Composable () -> Unit>> =
            Lesson.entries.filter(LessonDemos::has).map { l -> "demonstração ${l.name}" to @Composable { LessonDemoScreen(l.name) } }
        return screens + demos + listOf<Pair<String, @Composable () -> Unit>>("demonstração que não existe" to { LessonDemoScreen("NAO_EXISTE") })
    }

    /** As datas festivas ligadas só nesta tela (o TestApp as desliga), num dia de festa. */
    @androidx.compose.runtime.Composable
    private fun festive(day: java.time.LocalDate, content: @androidx.compose.runtime.Composable () -> Unit) {
        // Liga antes de a tela compor (a data festiva é lida na primeira composição) e desliga ao sair.
        io.github.h3yk0.cryo.ui.components.Festive.enabled = true
        androidx.compose.runtime.DisposableEffect(Unit) { onDispose { io.github.h3yk0.cryo.ui.components.Festive.enabled = false } }
        CompositionLocalProvider(io.github.h3yk0.cryo.ui.components.LocalFixedToday provides day, content = content)
    }

    /**
     * ERR-110 (RF-INI-04, ACS-04): com "Esconder valores", nenhuma tela mostra um valor, nem na descrição para o leitor de
     * tela. Fora da conferência, de propósito: os campos de digitar valor (o texto e a descrição do `AmountField`: é o que
     * a pessoa digita) e as telas desta lista, com o porquê. As demonstrações ficam com o `LessonDemoTest`.
     */
    private val valuesShown = mapOf(
        "passeio" to "os valores do passeio são os do almoço de exemplo, não os da pessoa",
        "lançamento vindo da simulação" to "a fatura e as parcelas saem do valor do campo, que a pessoa digitou na simulação",
        "conta fixa vinda da simulação" to "a soma da conta fixa sai do valor do campo, que a pessoa digitou (RF-SIM-03)",
    )
    private val money = Regex("""R\$[\s ]*[-−]?\d""")

    /** Os textos e as descrições com um valor na tela agora, sem os campos de digitar valor. */
    private fun valuesOnScreen(): List<String> {
        val field = Res.s(R.string.amount_a11y, "", "\u0000").substringAfter('\u0000')
        val out = ArrayList<String>()
        fun walk(n: SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { if (money.containsMatchIn(it.text)) out += it.text }
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.forEach { if (money.containsMatchIn(it) && !it.endsWith(field)) out += it }
            n.children.forEach(::walk)
        }
        rule.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    private fun openAll(settings: AppSettings, dark: Boolean = false) {
        val list = screens()
        val shown = LinkedHashMap<String, MutableSet<String>>()
        fun check(name: String) {
            if (settings.hideValues && name !in valuesShown) valuesOnScreen().forEach { shown.getOrPut(name) { LinkedHashSet() } += it }
        }
        val index = mutableIntStateOf(0)
        rule.setContent {
            CryoTheme(mode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides settings, LocalNav provides navigator, LocalFixedToday provides day) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { list[index.intValue].second() }
                }
            }
        }
        var demos = 0
        for (i in list.indices) {
            val name = list[i].first
            try {
                demoState = null
                rule.runOnUiThread { index.intValue = i }
                rule.waitForIdle()
                check(name)
                // RF-GUI-09: a demonstração no instante que resume cada passo e no fim (a linha do tempo inteira, de 100
                // em 100 ms, fica com o LessonDemoTest).
                demoState?.let { d ->
                    demos++
                    for (t in d.demo.steps.map { it.still } + d.demo.total) {
                        rule.runOnUiThread { d.jump(t); if (t < d.demo.total) d.playing = false }
                        rule.waitForIdle()
                    }
                }
                // O que fica fora da tela só é desenhado ao rolar: rola cada lista até o fim. Rolar a primeira pode tirar a
                // segunda da tela (a fileira de atalhos do Início): por isso a lista é buscada de novo a cada vez.
                for (k in 0 until 3) {
                    if (k >= rule.onAllNodes(hasScrollAction()).fetchSemanticsNodes().size) break
                    try {
                        rule.onAllNodes(hasScrollAction())[k].performTouchInput { repeat(6) { swipeUp() } }
                    } catch (e: AssertionError) {
                        // Só a lista que saiu da tela no meio do caminho; qualquer erro do app passa adiante.
                        if (e.message?.startsWith("Failed to inject touch input") != true) throw e
                    }
                    rule.waitForIdle()
                    check(name)
                }
            } catch (e: Throwable) {
                throw AssertionError("A tela \"$name\" quebrou: ${e::class.simpleName}: ${e.message}", e)
            }
        }
        // Cada demonstração abriu de verdade (e o atalho antigo, não).
        assertEquals(Lesson.entries.count(LessonDemos::has), demos)
        assertTrue("valores à vista com \"Esconder valores\": $shown", shown.isEmpty())
    }

    @Test fun semDadoNenhum() = openAll(base)

    @Test fun comOsDadosDeExemplo() { seed(); openAll(base.copy(defaultAccountId = 1)) }

    @Test fun comOsValoresEscondidos() { seed(); openAll(base.copy(hideValues = true)) }

    @Test fun noEscuro() { seed(); openAll(base, dark = true) }

    @Config(qualifiers = "+ar-rSA-ldrtl")
    @Test fun emArabe() { seed(); openAll(base) }

    @Config(fontScale = 2.0f)
    @Test fun comAFonteGrande() { seed(); openAll(base) }
}
