// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToKeyAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.CategoryIcons
import io.github.h3yk0.cryo.ui.components.EmojiMasks
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFabLift
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.categoryIcon
import io.github.h3yk0.cryo.ui.screens.CategoriesScreen
import io.github.h3yk0.cryo.ui.screens.CategoryEditorScreen
import io.github.h3yk0.cryo.ui.screens.TransactionsScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * RF-AJU-15 e RF-AJU-16 (2.0, LA4): a folha "Escolher o ícone" pelo cadastro da categoria, as categorias sugeridas com o
 * + e o desfazer, o emoji do teclado como ícone (com a prévia), o Extrato com o emoji ao lado dos ícones do Cryo e o
 * backup que leva o emoji. Imagens 166 a 169.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class CategoryPickerFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = midMonthDay()
    private var bank = 0L

    @Before fun setUp() {
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            c.repo.ensureSeeded()
            bank = c.repo.saveAccount(Account(name = "Banco", initialBalance = 300_000, color = 0))
        }
        rule.waitUntil(10_000) { c.repo.snapshot.value?.accounts?.any { it.id == bank } == true }
    }

    private fun cats(): List<Category> = c.repo.snapshot.value!!.categories
    private fun cat(icon: String, kind: CategoryKind = CategoryKind.EXPENSE) = cats().first { it.icon == icon && it.kind == kind }

    /** Na tela, pelo lugar e depois pela ordem de criação (como o banco entrega). */
    private fun screenOrder(kind: CategoryKind) = cats().filter { it.kind == kind && !it.archived }.sortedWith(compareBy({ it.sortOrder }, { it.id }))

    /** Quem já usava o Cryo antes da 2.0: as 25 categorias de sempre, sem as 15 sugeridas. */
    private fun oldUser() {
        val icons = DefaultData.suggestions.map { it.icon }.toSet()
        runBlocking { c.repo.loadOnce().categories.filter { it.icon in icons }.forEach { c.repo.deleteCategory(it) } }
        rule.waitUntil(10_000) { cats().none { it.icon in icons } }
    }

    /** A tela com a barra de mensagem do app (o "Desfazer"), como no `CryoRoot`, e o "+" que sobe por cima dela. */
    private fun show(content: @Composable () -> Unit) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                val snackbar = remember { SnackbarHostState() }
                val density = LocalDensity.current
                var lift by remember { mutableStateOf(0.dp) }
                LaunchedEffect(Unit) {
                    c.messages.collect { m ->
                        val r = snackbar.showSnackbar(
                            m.text, actionLabel = m.actionLabel, withDismissAction = m.actionLabel == null,
                            duration = if (m.actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short,
                        )
                        if (r == SnackbarResult.ActionPerformed) m.action?.let { c.launch { it() } }
                    }
                }
                CompositionLocalProvider(
                    LocalContainer provides c,
                    LocalSettings provides AppSettings(onboardingDone = true, dynamicColor = false, defaultAccountId = bank),
                    LocalNav provides navigator, LocalFixedToday provides day, LocalFabLift provides lift,
                ) {
                    Scaffold(
                        snackbarHost = {
                            SnackbarHost(snackbar, Modifier.onGloballyPositioned { lift = with(density) { it.size.height.toDp() } })
                        },
                    ) { _ ->
                        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                            NavHost(nav, startDestination = "tela") { composable("tela") { content() } }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun waitText(t: String) =
        rule.waitUntil(10_000) { rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty() }

    private fun waitGone(t: String) =
        rule.waitUntil(10_000) { rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isEmpty() }

    private fun openPicker() {
        waitText(Res.s(R.string.icon_change))
        rule.onNodeWithText(Res.s(R.string.icon_change)).performClick()
        waitText(Res.s(R.string.icon_pick_title))
    }

    private val selected = SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)

    /** Os ícones do Cryo marcados na folha (a cor escolhida do cadastro também é "marcada", e fica de fora). */
    private fun selectedIcons(): List<String> {
        val labels = CategoryIcons.all.map { Res.s(it.label) }.toSet()
        return rule.onAllNodes(selected).fetchSemanticsNodes()
            .mapNotNull { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() }
            .filter { it in labels }
    }

    /** RF-AJU-15: "Trocar o ícone" abre a folha com os 10 grupos; tocar escolhe e fecha; nada é guardado antes do "Salvar". */
    @Test fun aFolhaDosIcones() {
        val food = cat("restaurant")
        show { CategoryEditorScreen(food.id, CategoryKind.EXPENSE) }
        // O ícone de agora, com o nome para o leitor de tela.
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(Res.s(R.string.icon_restaurant)).fetchSemanticsNodes().isNotEmpty() }
        openPicker()
        for (t in listOf(R.string.icon_emoji_use, R.string.icon_group_home, R.string.icon_group_food)) waitText(Res.s(t))
        // O escolhido vem marcado, e só ele.
        assertEquals(listOf(Res.s(R.string.icon_restaurant)), selectedIcons())
        rule.waitForIdle()
        captureScreenRoboImage("screenshots/166_icones_folha.png")

        // Os grupos de baixo estão na lista também (Dinheiro e Outros).
        val list = rule.onAllNodes(hasScrollToNodeAction()).onLast()
        list.performScrollToNode(hasContentDescription(Res.s(R.string.icon_heart)))
        waitText(Res.s(R.string.icon_group_other))
        // Escolher a pizza (um ícone novo) fecha a folha e troca o ícone do cadastro.
        list.performScrollToNode(hasContentDescription(Res.s(R.string.icon_pizza)))
        rule.onAllNodesWithContentDescription(Res.s(R.string.icon_pizza)).onLast().performClick()
        waitGone(Res.s(R.string.icon_pick_title))
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription(Res.s(R.string.icon_pizza)).fetchSemanticsNodes().isNotEmpty() }
        rule.waitForIdle()
        assertEquals("nada é guardado antes do Salvar", "restaurant", cat("restaurant").icon)

        rule.onNodeWithText(Res.s(R.string.wallet_salvar)).performClick()
        rule.waitUntil(10_000) { cats().first { it.id == food.id }.icon == "pizza" }
    }

    /**
     * RF-AJU-15: para quem já usa, "Categorias sugeridas" embaixo da lista; o + põe a categoria logo depois da que ela
     * acompanha, com "Desfazer"; a que já está na lista some da seção. Em Receitas, as três de entrada.
     */
    @Test fun asSugeridasComOMaisEODesfazer() {
        oldUser()
        show { CategoriesScreen() }
        waitText(Res.s(R.string.cat_restaurant_name))
        rule.onNode(hasScrollToKeyAction()).performScrollToKey("suggested")
        waitText(Res.s(R.string.cat_suggested_title))
        for (s in DefaultData.suggestions.filter { it.kind == CategoryKind.EXPENSE }.take(4)) waitText(Res.s(s.name))

        val pharmacy = Res.s(R.string.cat_pharmacy_name)
        rule.onNodeWithContentDescription(Res.s(R.string.cat_suggested_add, pharmacy)).performClick()
        rule.waitUntil(10_000) { cats().any { it.icon == "pharmacy" } }
        val added = cat("pharmacy")
        assertEquals(pharmacy, added.name)
        assertEquals(CategoryKind.EXPENSE, added.kind)
        assertTrue(added.keywords.split(',').containsAll(listOf("farmacia", "drogaria", "remedio")))
        // Logo depois da Saúde.
        val order = screenOrder(CategoryKind.EXPENSE).map { it.icon }
        assertEquals(order.toString(), order.indexOf("health") + 1, order.indexOf("pharmacy"))
        // O "Desfazer" e a seção sem a Farmácia.
        waitText(Res.s(R.string.cat_suggested_added, pharmacy))
        waitText(Res.s(R.string.wallet_desfazer))
        rule.waitUntil(10_000) {
            rule.onAllNodesWithContentDescription(Res.s(R.string.cat_suggested_add, pharmacy)).fetchSemanticsNodes().isEmpty()
        }
        rule.onNode(hasScrollToKeyAction()).performScrollToKey("suggested")
        rule.waitForIdle()
        captureScreenRoboImage("screenshots/167_categorias_sugeridas.png")

        // Desfazer tira a categoria e a sugestão volta.
        rule.onNodeWithText(Res.s(R.string.wallet_desfazer)).performClick()
        rule.waitUntil(10_000) { cats().none { it.icon == "pharmacy" } }
        rule.onNode(hasScrollToKeyAction()).performScrollToKey("suggested")
        rule.waitUntil(10_000) {
            rule.onAllNodesWithContentDescription(Res.s(R.string.cat_suggested_add, pharmacy)).fetchSemanticsNodes().isNotEmpty()
        }

        // Em Receitas, as três de entrada; o Bônus entra logo depois do Salário.
        rule.onNodeWithText(Res.s(R.string.settings_receitas)).performClick()
        rule.waitForIdle()
        rule.onNode(hasScrollToKeyAction()).performScrollToKey("suggested")
        for (s in DefaultData.suggestions.filter { it.kind == CategoryKind.INCOME }) waitText(Res.s(s.name))
        val bonus = Res.s(R.string.cat_bonus_name)
        rule.onNodeWithContentDescription(Res.s(R.string.cat_suggested_add, bonus)).performClick()
        rule.waitUntil(10_000) { cats().any { it.icon == "party" && it.kind == CategoryKind.INCOME } }
        val income = screenOrder(CategoryKind.INCOME).map { it.icon }
        assertEquals(income.toString(), income.indexOf("work") + 1, income.indexOf("party"))
    }

    /** Quem instala agora já tem as 15: a seção não aparece; e dois toques seguidos no + não põem a categoria duas vezes. */
    @Test fun quemInstalaAgoraNaoVeASecaoEODuploToqueNaoDuplica() {
        assertEquals(40, cats().size)
        show { CategoriesScreen() }
        waitText(Res.s(R.string.cat_restaurant_name))
        rule.waitForIdle()
        assertTrue(rule.onAllNodesWithText(Res.s(R.string.cat_suggested_title)).fetchSemanticsNodes().isEmpty())

        oldUser()
        val coffee = DefaultData.suggestions.first { it.icon == "coffee" }
        val results = runBlocking { coroutineScope { (1..3).map { async { c.repo.addSuggestedCategory(coffee) } }.awaitAll() } }
        assertEquals("só um toque vale", 1, results.count { it != null })
        rule.waitUntil(10_000) { cats().count { it.icon == "coffee" } == 1 }
        rule.waitForIdle()
        assertEquals(1, cats().count { it.icon == "coffee" })
    }

    /**
     * RF-AJU-16: "Usar um emoji" abre o campo; o Cryo fica com o último emoji digitado e mostra a prévia na cor da
     * categoria; "Usar este emoji" escolhe; o "Salvar" guarda "emoji:" e o emoji.
     */
    @Test fun oEmojiComoIcone() {
        val food = cat("restaurant")
        show { CategoryEditorScreen(food.id, CategoryKind.EXPENSE) }
        openPicker()
        rule.onNodeWithText(Res.s(R.string.icon_emoji_use)).performClick()
        waitText(Res.s(R.string.prf_emoji_label))
        rule.onNodeWithText(Res.s(R.string.icon_emoji_confirm)).assertIsNotEnabled()
        // ERR-094: uma letra não vira ícone; o campo diz por quê e o botão continua apagado.
        rule.onNode(hasSetTextAction() and hasText(Res.s(R.string.prf_emoji_label))).performTextInput("A")
        waitText(Res.s(R.string.icon_emoji_not))
        rule.onNodeWithText(Res.s(R.string.icon_emoji_confirm)).assertIsNotEnabled()
        rule.onNode(hasSetTextAction() and hasText(Res.s(R.string.prf_emoji_label))).performTextInput("🍕🍔")
        // Só o último emoji fica no campo, e a prévia aparece (o emoji desenhado, não o ícone padrão).
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription("🍔").fetchSemanticsNodes().isNotEmpty() }
        rule.onNode(hasSetTextAction() and hasText("🍔")).assertExists()
        assertNotNull("o celular desenha o emoji", EmojiMasks.of("🍔"))
        rule.onNodeWithText(Res.s(R.string.icon_emoji_confirm)).assertIsEnabled()
        rule.waitForIdle()
        captureScreenRoboImage("screenshots/168_icones_emoji.png")

        rule.onNodeWithText(Res.s(R.string.icon_emoji_confirm)).performClick()
        waitGone(Res.s(R.string.icon_pick_title))
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription("🍔").fetchSemanticsNodes().isNotEmpty() }
        assertEquals("nada é guardado antes do Salvar", "restaurant", cat("restaurant").icon)
        rule.onNodeWithText(Res.s(R.string.wallet_salvar)).performClick()
        rule.waitUntil(10_000) { cats().first { it.id == food.id }.icon == "emoji:🍔" }
    }

    /** RF-AJU-16: a categoria que já tem um emoji abre a folha com ele no campo e com a prévia. */
    @Test fun aFolhaComecaComOEmojiDaCategoria() {
        val id = runBlocking {
            c.repo.saveCategory(Category(name = "Lanches", kind = CategoryKind.EXPENSE, icon = "emoji:🍔", color = 0xFFF4511E.toInt(), sortOrder = 100))
        }
        rule.waitUntil(10_000) { cats().any { it.id == id } }
        show { CategoryEditorScreen(id, CategoryKind.EXPENSE) }
        // O cadastro mostra o emoji (o leitor de tela diz o próprio emoji).
        rule.waitUntil(10_000) { rule.onAllNodesWithContentDescription("🍔").fetchSemanticsNodes().isNotEmpty() }
        openPicker()
        rule.onNode(hasSetTextAction() and hasText("🍔")).assertExists()
        rule.onNodeWithText(Res.s(R.string.icon_emoji_confirm)).assertIsEnabled()
        // Nenhum ícone do Cryo vem marcado.
        assertEquals(emptyList<String>(), selectedIcons())
    }

    /** RF-AJU-16: no Extrato, o emoji fica do tamanho e na cor dos ícones do Cryo, ao lado deles. */
    @Test fun oExtratoComOEmoji() {
        val pizza = runBlocking {
            c.repo.saveCategory(Category(name = "Pizzaria", kind = CategoryKind.EXPENSE, icon = "emoji:🍕", color = 0xFFE53935.toInt(), sortOrder = 100))
        }
        rule.waitUntil(10_000) { cats().any { it.id == pizza } }
        val txs = listOf(
            Tx(type = TxType.EXPENSE, amount = 6_490, date = day, accountId = bank, description = "Pizza de sexta", categoryId = pizza),
            Tx(type = TxType.EXPENSE, amount = 3_250, date = day, accountId = bank, description = "Almoço", categoryId = cat("restaurant").id),
            Tx(type = TxType.EXPENSE, amount = 1_890, date = day, accountId = bank, description = "Café da manhã", categoryId = cat("coffee").id),
            Tx(type = TxType.EXPENSE, amount = 2_740, date = day.minusDays(1), accountId = bank, description = "Uber", categoryId = cat("taxi").id),
            Tx(type = TxType.EXPENSE, amount = 4_590, date = day.minusDays(1), accountId = bank, description = "Farmácia", categoryId = cat("pharmacy").id),
            Tx(type = TxType.EXPENSE, amount = 5_800, date = day.minusDays(2), accountId = bank, description = "Pizza com a família", categoryId = pizza),
        )
        runBlocking { txs.forEach { c.repo.saveTx(it) } }
        rule.waitUntil(10_000) { c.repo.snapshot.value?.txs?.size == txs.size }
        show { TransactionsScreen(null) }
        waitText("Pizza de sexta")
        waitText("Pizza com a família")
        assertNotNull("o celular desenha o emoji", EmojiMasks.of("🍕"))
        rule.waitForIdle()
        captureScreenRoboImage("screenshots/169_extrato_com_emoji.png")
    }

    /** DAD-19: o backup leva o emoji como texto e volta igual; uma versão que não conhece a chave mostra o ícone padrão. */
    @Test fun oBackupLevaOEmoji() {
        val id = runBlocking {
            c.repo.saveCategory(Category(name = "Pizzaria", kind = CategoryKind.EXPENSE, icon = "emoji:🍕", color = 0xFFE53935.toInt(), sortOrder = 100))
        }
        rule.waitUntil(10_000) { cats().any { it.id == id } }
        val json = runBlocking { Backup.export(c.repo.loadOnce()) }
        val back = Backup.import(json).snapshot.categories.single { it.id == id }
        assertEquals("emoji:🍕", back.icon)
        runBlocking { c.repo.replaceAll(Backup.import(json).snapshot) }
        assertEquals("emoji:🍕", runBlocking { c.repo.loadOnce() }.categories.single { it.id == id }.icon)
        // O mesmo que as versões antigas fazem com uma chave que não conhecem: os três pontinhos.
        assertEquals(Icons.Rounded.MoreHoriz, categoryIcon("emoji:🍕"))
    }
}
