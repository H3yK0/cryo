// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.BillTemplates
import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.SuggestedCategory
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.BillMatcher
import io.github.h3yk0.cryo.domain.BillReconciler
import io.github.h3yk0.cryo.domain.CategorySuggestions
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.DebtMath
import io.github.h3yk0.cryo.domain.Invoice
import io.github.h3yk0.cryo.domain.Layouts
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.LessonDemoData
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SampleScale
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.CategoryIconGroup
import io.github.h3yk0.cryo.ui.components.CategoryIcons
import io.github.h3yk0.cryo.ui.components.CryoSection
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.Depth
import io.github.h3yk0.cryo.ui.components.EmojiChoice
import io.github.h3yk0.cryo.ui.components.EmptyState
import io.github.h3yk0.cryo.ui.components.Expandable
import io.github.h3yk0.cryo.ui.components.IconGroupBlock
import io.github.h3yk0.cryo.ui.components.IconPickerTitle
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.MonthSelector
import io.github.h3yk0.cryo.ui.components.OrganizeButton
import io.github.h3yk0.cryo.ui.components.SectionTitle
import io.github.h3yk0.cryo.ui.components.Source
import io.github.h3yk0.cryo.ui.components.TileButton
import io.github.h3yk0.cryo.ui.components.TxRow
import io.github.h3yk0.cryo.ui.components.groupedRow
import io.github.h3yk0.cryo.ui.screens.BillEditorFields
import io.github.h3yk0.cryo.ui.screens.BillRow
import io.github.h3yk0.cryo.ui.screens.BillSuggestionsCard
import io.github.h3yk0.cryo.ui.screens.BillsSummary
import io.github.h3yk0.cryo.ui.screens.CardActions
import io.github.h3yk0.cryo.ui.screens.CardBarActions
import io.github.h3yk0.cryo.ui.screens.CardLimit
import io.github.h3yk0.cryo.ui.screens.CategoryFields
import io.github.h3yk0.cryo.ui.screens.CategoryItem
import io.github.h3yk0.cryo.ui.screens.DataGroup
import io.github.h3yk0.cryo.ui.screens.DebtInstallmentRow
import io.github.h3yk0.cryo.ui.screens.EntriesGroup
import io.github.h3yk0.cryo.ui.screens.Header
import io.github.h3yk0.cryo.ui.screens.InvoiceHero
import io.github.h3yk0.cryo.ui.screens.MoneyActionContent
import io.github.h3yk0.cryo.ui.screens.NewBillButtons
import io.github.h3yk0.cryo.ui.screens.PaidBillsGroup
import io.github.h3yk0.cryo.ui.screens.PlanParts
import io.github.h3yk0.cryo.ui.screens.RemindersGroup
import io.github.h3yk0.cryo.ui.screens.SkippedBillsGroup
import io.github.h3yk0.cryo.ui.screens.SuggestedCategories
import io.github.h3yk0.cryo.ui.screens.SummaryLine
import io.github.h3yk0.cryo.ui.screens.VoiceGroup
import io.github.h3yk0.cryo.ui.screens.WalletAccountsSection
import io.github.h3yk0.cryo.ui.screens.WalletCardsSection
import io.github.h3yk0.cryo.ui.screens.WalletWorthCard
import io.github.h3yk0.cryo.ui.screens.invoiceTitle
import io.github.h3yk0.cryo.ui.screens.sheetAccount
import java.time.YearMonth

/*
 * RF-GUI-09 (2.0, LA5): as demonstrações das lições de "Organizar" com cena própria, montadas com as peças de verdade das
 * telas e os dados da pessoa. Cada uma é um roteiro (os passos com as legendas, a câmera, o dedo e os toques) e uma cena
 * que só depende do instante.
 */

/* ============================================= As categorias ============================================= */

/** O id da categoria que a sugerida vira na demonstração (só na memória: negativo, nunca o de uma linha do banco). */
private const val ADDED_ID = -10L

/** Quantas cores da paleta são as vivas (as últimas são as sóbrias: marrom, cinza e cinza-azulado). */
private const val VIVID_COLORS = 16

/**
 * O que a demonstração das categorias mostra, tirado dos dados da pessoa (regra pura: os testes conferem com ela).
 *
 * - [list]: as categorias de gasto à vista, na ordem da tela;
 * - [target]: a que a demonstração abre, a de gasto mais usada nos últimos 90 dias (no empate, a que vem antes na lista;
 *   sem nenhum gasto, a primeira);
 * - [color] e [icon]: o que a demonstração muda nela (a cor cinco adiante na paleta, bem diferente da de antes; o ícone
 *   seguinte do mesmo grupo que nenhuma categoria usa e que não é o de uma sugerida, que sumiria das sugeridas com ele);
 * - [suggestedBefore] e [suggested]: as "Categorias sugeridas" antes e depois de salvar (o cartão da tela de verdade,
 *   que acompanha as categorias);
 * - [added]: a categoria que o + da primeira sugerida põe (null quando a pessoa já tem todas), e [withAdded], a lista
 *   com ela no lugar em que o banco a poria.
 */
internal class CategoriesPlan(
    val list: List<Category>,
    val target: Category,
    val color: Int,
    val icon: String,
    val suggestedBefore: List<SuggestedCategory>,
    val suggested: List<SuggestedCategory>,
    val added: Category?,
) {
    /** A categoria depois de salvar. */
    val edited: Category = target.copy(color = color, icon = icon)

    /** A lista depois de salvar. */
    val afterEdit: List<Category> = list.map { if (it.id == target.id) edited else it }

    /** O grupo do ícone novo na folha "Escolher o ícone". */
    val group: CategoryIconGroup = CategoryIcons.groups.first { g -> g.icons.any { it.key == icon } }

    /**
     * A lista com a categoria nova: o banco ordena pelo lugar e, no mesmo lugar, pela ordem de criação, então ela entra
     * logo depois da última com o mesmo lugar (a que ela acompanha).
     */
    val withAdded: List<Category> = added?.let { a ->
        val at = afterEdit.indexOfLast { it.sortOrder <= a.sortOrder } + 1
        afterEdit.take(at) + a + afterEdit.drop(at)
    } ?: afterEdit
}

internal fun categoriesPlan(input: DemoInput): CategoriesPlan {
    val l = input.l
    val shown = l.categories(CategoryKind.EXPENSE)
    val since = input.today.minusDays(90)
    val uses = l.s.txs.asSequence()
        .filter { it.type == TxType.EXPENSE && !it.date.isBefore(since) && !it.date.isAfter(input.today) }
        .groupingBy { it.categoryId }.eachCount()
    val target = shown.withIndex().maxWithOrNull(compareBy({ uses[it.value.id] ?: 0 }, { -it.index }))?.value
        // Os dados da demonstração sempre têm uma categoria de gasto à vista (LessonDemoData); por garantia, a de sempre.
        ?: DefaultData.categories().first { it.kind == CategoryKind.EXPENSE }.copy(id = LessonDemoData.SAMPLE_CATEGORY)
    val list = shown.ifEmpty { listOf(target) }
    val i = Palette.colors.indexOf(target.color)
    val color = Palette.colors[if (i in 0 until VIVID_COLORS) (i + 5) % VIVID_COLORS else 5]
    val group = CategoryIcons.groups.firstOrNull { g -> g.icons.any { it.key == target.icon } }
        ?: CategoryIcons.groups.first { it.title == R.string.icon_group_food }
    val keys = group.icons.map { it.key }
    val at = keys.indexOf(target.icon)
    val next = (1..keys.size).map { keys[(at + it).mod(keys.size)] }.filter { it != target.icon }
    val used = l.s.categories.mapTo(HashSet()) { it.icon }
    val reserved = DefaultData.suggestions.mapTo(HashSet()) { it.icon }
    val icon = next.firstOrNull { it !in used && it !in reserved } ?: next.firstOrNull { it !in used } ?: next.first()
    val all = l.s.categories.ifEmpty { listOf(target) }
    val allAfter = all.map { if (it.id == target.id) target.copy(color = color, icon = icon) else it }
    val suggested = CategorySuggestions.missing(allAfter, CategoryKind.EXPENSE)
    val added = suggested.firstOrNull()?.let { CategorySuggestions.categoryFor(it, allAfter).copy(id = ADDED_ID) }
    return CategoriesPlan(list, target, color, icon, CategorySuggestions.missing(all, CategoryKind.EXPENSE), suggested, added)
}

/**
 * CATEGORIES: Ajustes › Categorias com as categorias da pessoa (Despesas | Receitas), o toque na categoria de gasto que
 * ela mais usa, o cadastro de verdade com a cor nova, a folha "Escolher o ícone" (com o "Usar um emoji" e o ícone novo) e
 * o "Salvar" levando a categoria mudada de volta para a lista. Por último, quando falta alguma, o + da primeira das
 * "Categorias sugeridas": ela entra na lista, ao lado da categoria que acompanha, com o "Desfazer" na mensagem de baixo.
 */
fun categoriesDemo(input: DemoInput): Demo {
    val plan = categoriesPlan(input)
    val target = plan.target
    val sug = plan.suggested.firstOrNull()
    val added = plan.added
    val j = Palette.colors.indexOf(plan.color)
    val newIcon = "icon_${plan.icon}"

    // Passo 1: Ajustes e o toque em "Categorias".
    val tapLink = 1600
    val swapA = 1800
    val swapB = 2250
    val tabsA = 2500
    val tabsB = 3500
    val step1End = 3700
    // Passo 2: a categoria (a lista rola até ela, se precisar), o cadastro e a cor nova.
    val focusA = 3800
    val focusB = 4400
    val tapRow = 5100
    val in1A = 5300
    val in1B = 5750
    val nameA = 6100
    val nameB = 7000
    val tapColor = 7600
    val step2End = 8200
    // Passo 3: "Trocar o ícone", a folha e o ícone novo.
    val tapIcon = 8900
    val sheetA = 9050
    val sheetB = 9600
    val emojiA = 9800
    val emojiB = 10800
    val scrollA = 10800
    val scrollB = 11500
    val tapNew = 12100
    val closeA = 12350
    val closeB = 12850
    val step3End = 13000
    // Passo 4: "Salvar" e a categoria mudada na lista.
    val iconSpotA = 13100
    val iconSpotB = 14000
    val tapSave = 14600
    val out1A = 14800
    val out1B = 15250
    val step4End = if (sug != null) 16600 else 17400
    // Passo 5 (só quando falta alguma sugerida): a lista desce até as sugeridas, o + e a categoria nova na lista.
    val nextA = 16700
    val nextB = 17700
    val tapAdd = 18400
    val goneA = tapAdd + 100
    val goneB = goneA + 350
    val snackA = tapAdd + 150
    val snackB = snackA + 400
    // Daqui em diante a lista sobe do cartão das sugeridas até a categoria nova.
    val relabel = snackB + 50
    val backA = relabel + 100
    val backB = backA + 1100
    val end = if (sug != null) backB + 1600 else step4End

    val steps = listOfNotNull(
        DemoStep(Res.s(R.string.demo_categories_1, Res.s(R.string.settings), Res.s(R.string.settings_categorias)), step1End, 3200),
        DemoStep(Res.s(R.string.demo_categories_2), step2End, tapColor + 250),
        DemoStep(Res.s(R.string.demo_categories_3, Res.s(R.string.icon_change)), step3End, tapNew + 150),
        DemoStep(Res.s(R.string.demo_categories_4, Res.s(R.string.wallet_salvar)), step4End, out1B + 700),
        if (sug != null) DemoStep(Res.s(R.string.demo_categories_5, Res.s(R.string.cat_suggested_title)), end, backB + 500) else null,
    )
    val cams = buildList {
        add(DemoCam(0, null)); add(DemoCam(500, null))
        add(DemoCam(1200, "catLink", 1.1f)); add(DemoCam(tapLink + 150, "catLink", 1.1f))
        // A lista inteira (as duas abas em cima); depois a categoria, de perto.
        add(DemoCam(swapB + 150, null)); add(DemoCam(focusA, null))
        add(DemoCam(focusB + 100, "catRow", 1.1f)); add(DemoCam(tapRow + 100, "catRow", 1.1f))
        // O cadastro: o nome, o ícone e as cores juntos, em tamanho de verdade.
        add(DemoCam(in1B + 150, "catIcon", 1f)); add(DemoCam(tapIcon + 60, "catIcon", 1f))
        // A folha inteira subindo, com o "Usar um emoji" no alto; depois, de perto, o alto da folha (a alça e o título
        // continuam à vista) até o grupo do ícone novo, que a folha já trouxe para cima se ele estava mais embaixo.
        add(DemoCam(sheetB + 100, null)); add(DemoCam(scrollA, null))
        add(DemoCam(scrollB + 100, "sheetView", 1f, ay = 0f)); add(DemoCam(tapNew + 100, "sheetView", 1f, ay = 0f))
        add(DemoCam(closeB + 100, "catIcon", 1f)); add(DemoCam(iconSpotB, "catIcon", 1f))
        // O cadastro inteiro (o "Salvar" embaixo) e a volta para a lista, de perto na categoria mudada.
        add(DemoCam(tapSave - 500, null)); add(DemoCam(tapSave + 100, null))
        add(DemoCam(out1B + 150, "catRow", 1.1f)); add(DemoCam(step4End, "catRow", 1.1f))
        if (sug != null) {
            add(DemoCam(nextB + 100, "suggested", 1f, ay = .2f)); add(DemoCam(tapAdd + 100, "suggested", 1f, ay = .2f))
            // A categoria nova na lista e a mensagem com o "Desfazer", juntas.
            add(DemoCam(backB + 100, "newRow", 1f, keep = "snack")); add(DemoCam(end, "newRow", 1f, keep = "snack"))
        }
    }
    // O dedo nunca passa por cima de outra peça (REC-11). Nas linhas de ponta a ponta ("Categorias", a categoria, "Trocar
    // o ícone") e no + da sugerida, que fica no fim da linha, ele chega pela borda da tela, do lado delas (de baixo, passaria
    // pelas linhas e pelas cores de baixo). Nas grades das cores e dos ícones, onde toda peça tem vizinhas, ele pousa ali
    // mesmo. O "Salvar" fica no pé da tela: ele vem de baixo, onde não há nada. Depois de cada toque, levanta onde tocou.
    // Em árabe e hebraico, os lados espelham sozinhos.
    val finger = buildList {
        add(DemoPt(0, "catLink", 1.12f, .55f, alpha = 0f)); add(DemoPt(800, "catLink", 1.12f, .55f, alpha = 0f))
        add(DemoPt(1300, "catLink", .4f, .5f)); add(DemoPt(tapLink + 120, "catLink", .4f, .5f))
        add(DemoPt(tapLink + 450, "catLink", .46f, .9f, alpha = 0f))
        add(DemoPt(focusB, "catRow", 1.12f, .55f, alpha = 0f)); add(DemoPt(tapRow - 350, "catRow", .5f, .5f))
        add(DemoPt(tapRow + 120, "catRow", .5f, .5f)); add(DemoPt(tapRow + 450, "catRow", .56f, .9f, alpha = 0f))
        add(DemoPt(tapColor - 650, "color$j", .5f, .5f, alpha = 0f)); add(DemoPt(tapColor - 250, "color$j", .5f, .5f))
        add(DemoPt(tapColor + 120, "color$j", .5f, .5f)); add(DemoPt(tapColor + 450, "color$j", .54f, .66f, alpha = 0f))
        add(DemoPt(tapIcon - 650, "catIcon", 1.12f, .55f, alpha = 0f)); add(DemoPt(tapIcon - 250, "catIcon", .45f, .5f))
        add(DemoPt(tapIcon + 120, "catIcon", .45f, .5f)); add(DemoPt(tapIcon + 400, "catIcon", .5f, .9f, alpha = 0f))
        add(DemoPt(tapNew - 650, newIcon, .5f, .5f, alpha = 0f)); add(DemoPt(tapNew - 250, newIcon, .5f, .5f))
        add(DemoPt(tapNew + 120, newIcon, .5f, .5f)); add(DemoPt(tapNew + 400, newIcon, .54f, .66f, alpha = 0f))
        add(DemoPt(tapSave - 650, "save", .55f, 2.4f, alpha = 0f)); add(DemoPt(tapSave - 250, "save", .6f, .5f))
        add(DemoPt(tapSave + 120, "save", .6f, .5f)); add(DemoPt(tapSave + 450, "save", .7f, 2f, alpha = 0f))
        if (sug != null) {
            add(DemoPt(tapAdd - 650, "sugAdd0", 2.2f, .55f, alpha = 0f)); add(DemoPt(tapAdd - 250, "sugAdd0", .5f, .5f))
            add(DemoPt(tapAdd + 120, "sugAdd0", .5f, .5f)); add(DemoPt(tapAdd + 450, "sugAdd0", .54f, .66f, alpha = 0f))
        }
    }
    val taps = listOfNotNull(tapLink, tapRow, tapColor, tapIcon, tapNew, tapSave, if (sug != null) tapAdd else null)
    val spots = listOf(
        DemoSpot("catLink", 700, tapLink + 150, padX = 2f, padY = 2f),
        // As duas abas e as linhas ocupam a largura toda: o contorno fica um pouco por dentro.
        DemoSpot("catTabs", tabsA, tabsB, padX = -4f, padY = -2f),
        DemoSpot("catRow", focusB, tapRow + 150, padX = -4f, padY = -2f),
        DemoSpot("catName", nameA, nameB),
        DemoSpot("emoji", emojiA, emojiB),
        DemoSpot("catIcon", iconSpotA, iconSpotB),
    )
    val addedMsg = added?.let { Res.s(R.string.cat_suggested_added, it.name) }
    return Demo(Lesson.CATEGORIES, steps, cams, finger, taps, spots) { t ->
        when {
            // Ajustes, o toque em "Categorias" e a lista (rolando até a categoria, se ela estiver mais para baixo).
            t < in1A -> ScreenSwap(
                seg(t, swapA, swapB),
                from = { SettingsPart(input) },
                to = { CategoriesContent(plan.list, target, plan.suggestedBefore, focus = seg(t, focusA, focusB)) },
            )
            // O cadastro: a cor nova, a folha dos ícones e o ícone novo (escolher fecha a folha, como no app).
            t < out1A -> ScreenSwap(
                seg(t, in1A, in1B),
                from = { CategoriesContent(plan.list, target, plan.suggestedBefore, focus = 1f) },
                to = {
                    CategoryEditScene(
                        target, color = if (t < tapColor) target.color else plan.color,
                        icon = if (t < tapNew) target.icon else plan.icon,
                        sheet = sheetAt(t, sheetA, sheetB, closeA, closeB), sheetFocus = seg(t, scrollA, scrollB), group = plan.group,
                    )
                },
            )
            // "Salvar": de volta à lista com a categoria mudada; depois, o + da sugerida.
            else -> ScreenSwap(
                seg(t, out1A, out1B), back = true,
                from = { CategoryEditScene(target, plan.color, plan.icon, sheet = 0f, sheetFocus = 1f, group = plan.group) },
                to = {
                    val glow = if (t < step4End - 600) 1f else 1f - lin(t, step4End - 600, step4End + 400)
                    val adding = sug != null && t >= goneA
                    val afterAdd = t >= relabel
                    CategoriesContent(
                        if (adding) plan.withAdded else plan.afterEdit, plan.edited, plan.suggested,
                        glow = glow, focus = 1f, next = if (afterAdd) seg(t, backA, backB) else seg(t, nextA, nextB),
                        added = if (adding) added else null, addedShown = seg(t, goneA, goneB),
                        addedGlow = if (t < backB + 600) 1f else lerp(1f, .35f, lin(t, backB + 600, end)),
                        gone = sug, goneShown = 1f - seg(t, goneA, goneB), afterAdd = afterAdd,
                        snack = addedMsg, snackP = if (sug != null) seg(t, snackA, snackB) else 0f,
                    )
                },
            )
        }
    }
}

/**
 * O pedaço de Ajustes em volta de "Categorias", com as peças de verdade: a barra de cima e, como na tela rolada até
 * ali, os grupos Lembretes, Lançamentos (a conta principal e "Categorias", marcada como "catLink"), Voz e Seus dados.
 * O resumo do backup automático é lido aos poucos na tela de verdade; aqui fica a explicação que ela mostra antes dele.
 */
@Composable
private fun DemoScope.SettingsPart(input: DemoInput) {
    val main = input.settings.defaultAccountId?.let { id -> input.l.activeAccounts.firstOrNull { it.id == id } }
    val sandbox = LocalContainer.current.sandbox
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CryoTopBar(Res.s(R.string.settings), onBack = NoOp)
        ScrolledColumn(0f, Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Header(Res.s(R.string.settings_lembretes))
                RemindersGroup(NoOp)
                Header(Res.s(R.string.settings_group_entries))
                EntriesGroup(main?.name ?: Res.s(R.string.settings_main_account_none), NoOp, NoOp)
                Header(Res.s(R.string.settings_group_voice))
                VoiceGroup(NoOp)
                Header(Res.s(R.string.settings_seus_dados))
                DataGroup(sandbox, null, NoOp, NoOp, NoOp, NoOp, NoOp)
            }
        }
    }
}

/** Marca o item para a [FocusColumn] rolar até ele ([id] = [DemoFocus] ou [DemoFocusNext]; null, nada). */
private fun Modifier.focusMark(id: Any?): Modifier = if (id == null) this else this.layoutId(id)

/**
 * Ajustes › Categorias numa cena, com as peças de verdade: a barra de cima, Despesas | Receitas ("catTabs"), as
 * categorias de gasto ([list]) e, embaixo, o cartão das "Categorias sugeridas" ([suggested]), com o botão "Nova" no
 * canto, como no app.
 *
 * A linha de [target] fica marcada como "catRow" e acesa com [glow] (0 a 1); [focus] rola a lista até ela e, depois,
 * [next] segue até o cartão das sugeridas ([FocusColumn]). Quando o + põe a sugerida [gone], a linha dela no cartão
 * fecha conforme [goneShown] vai a 0, e a categoria nova [added] (já em [list]) abre conforme [addedShown] vai a 1,
 * marcada como "newRow" e acesa com [addedGlow]; com [afterAdd], a rolagem segue do cartão ([focus]) até ela ([next]).
 * A mensagem de baixo [snack] sobe conforme [snackP], com o "Desfazer", e o "Nova" sobe junto (ERR-046).
 */
@Composable
private fun DemoScope.CategoriesContent(
    list: List<Category>,
    target: Category,
    suggested: List<SuggestedCategory>,
    glow: Float = 0f,
    focus: Float = 0f,
    next: Float = 0f,
    added: Category? = null,
    addedShown: Float = 1f,
    addedGlow: Float = 0f,
    gone: SuggestedCategory? = null,
    goneShown: Float = 1f,
    afterAdd: Boolean = false,
    snack: String? = null,
    snackP: Float = 0f,
) {
    val p = if (snack == null) 0f else snackP.coerceIn(0f, 1f)
    val lit = MaterialTheme.colorScheme.primaryContainer
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize()) {
            CryoTopBar(Res.s(R.string.settings_categorias), onBack = NoOp)
            PrimaryTabRow(selectedTabIndex = 0, modifier = Modifier.anchor("catTabs")) {
                Tab(true, NoOp, text = { Text(Res.s(R.string.settings_despesas)) })
                Tab(false, NoOp, text = { Text(Res.s(R.string.settings_receitas)) })
            }
            FocusColumn(focus, Modifier.weight(1f).fillMaxWidth().clipToBounds(), next) {
                list.forEach { cat ->
                    when (cat.id) {
                        target.id -> Column(Modifier.focusMark(if (afterAdd) null else DemoFocus)) {
                            CategoryItem(cat, NoOp, Modifier.anchor("catRow"), lit.copy(alpha = glow.coerceIn(0f, 1f)))
                        }
                        added?.id -> Column(Modifier.focusMark(if (afterAdd) DemoFocusNext else null).revealed(addedShown)) {
                            CategoryItem(cat, NoOp, Modifier.anchor("newRow"), lit.copy(alpha = addedGlow.coerceIn(0f, 1f)))
                        }
                        else -> CategoryItem(cat, NoOp)
                    }
                }
                if (suggested.isNotEmpty()) {
                    Box(Modifier.layoutId(if (afterAdd) DemoFocus else DemoFocusNext)) {
                        SuggestedCategories(suggested, rowModifier = { s -> if (s === gone) Modifier.revealed(goneShown) else Modifier }, onAdd = {})
                    }
                }
                Spacer(Modifier.height(96.dp))
            }
        }
        ExtendedFloatingActionButton(
            onClick = NoOp, icon = { Icon(Icons.Rounded.Add, null) }, text = { Text(Res.s(R.string.wallet_nova)) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).padding(bottom = DemoSnackLift * p),
        )
        DemoSnackbar(
            snack.orEmpty(), p, Res.s(R.string.wallet_desfazer),
            modifier = Modifier.anchor("snack"), actionModifier = Modifier.anchor("undo"),
        )
    }
}

/**
 * O cadastro de verdade de [cat] numa cena ("Editar categoria", com o "Apagar" em cima e o "Salvar" embaixo), com a cor
 * [color] e o ícone [icon] de agora. Com [sheet] acima de 0, a folha "Escolher o ícone" por cima (o título, o "Usar um
 * emoji" e os 10 grupos, o escolhido marcado), rolada na fração [sheetFocus] até o grupo [group] (se ele estiver mais
 * embaixo: a [FocusColumn] só rola o que passa da metade).
 */
@Composable
private fun DemoScope.CategoryEditScene(
    cat: Category, color: Int, icon: String, sheet: Float, sheetFocus: Float, group: CategoryIconGroup,
) {
    EditorScene(
        Res.s(R.string.settings_editar_categoria),
        actions = { TextButton(onClick = NoOp) { Text(Res.s(R.string.wallet_apagar), color = MaterialTheme.colorScheme.error) } },
        overlay = {
            FocusSheetOverlay(sheet, sheetFocus) {
                IconPickerTitle()
                EmojiChoice(icon, Color(color), onPick = {})
                CategoryIcons.groups.forEach { g ->
                    IconGroupBlock(
                        g, icon, Color(color), onPick = {},
                        modifier = if (g === group) Modifier.layoutId(DemoFocus) else Modifier,
                    )
                }
            }
        },
    ) {
        CategoryFields(cat.name, {}, icon, color, {}, cat.keywords.replace(",", ", "), {}, onPickIcon = NoOp)
        Spacer(Modifier.height(24.dp))
    }
}

/* =============================================== O cartão =============================================== */

/** O id do pagamento da fatura na demonstração (só na memória: negativo, nunca o de uma linha do banco). */
private const val PAYMENT_ID = -60L

/**
 * O que a demonstração do cartão mostra, tirado dos dados dela (regra pura: os testes conferem com ela).
 *
 * - [card]: o cartão que ela abre (o dos dados da demonstração: o da pessoa com uma fatura para pagar e uma compra
 *   parcelada que segue para a fatura seguinte; sem isso, a compra ou o cartão dos exemplos, `LessonDemoData`);
 * - [focus]: a fatura que a tela do cartão abre (a que pede atenção, `focusInvoice`), e [next], a do mês seguinte;
 * - [parcel] e [parcelNext]: a parcela que está em [focus] e a seguinte, em [next] (null sem uma compra assim);
 * - [account]: a conta que paga, a que a folha "Pagar fatura" traz escolhida (a do cartão, a principal ou a primeira
 *   à vista, ERR-111);
 * - [payment]: o pagamento de tudo o que falta na fatura, como o Cryo gravaria (`payInvoice`), e [after], os dados com
 *   ele (só na memória).
 */
internal class CardPlan(
    val card: CreditCard,
    val focus: Invoice,
    val next: Invoice,
    val parcel: Tx?,
    val parcelNext: Tx?,
    val account: Long,
    val payment: Tx,
    val after: DemoInput,
)

internal fun cardPlan(input: DemoInput): CardPlan {
    val l = input.l
    // Os dados da lição do cartão sempre têm um cartão à vista (LessonDemoData); por garantia, o primeiro.
    val card = input.data.card?.let { l.card[it] } ?: l.activeCards.first()
    val focus = l.focusInvoice(card)
    val parcels = LessonDemoData.parcelsOf(l, card)
    val main = input.settings.defaultAccountId
    val account = l.sheetAccount(card.payAccountId ?: main, main) ?: input.data.account
    val payment = Tx(
        id = PAYMENT_ID, type = TxType.CARD_PAYMENT, amount = (focus.total - focus.paid).coerceAtLeast(0), date = input.today,
        description = Res.s(R.string.repo_fatura, card.name), accountId = account, cardId = card.id,
        invoiceYm = focus.ym.key(), createdAt = 0,
    )
    return CardPlan(
        card, focus, l.invoice(card, focus.ym.plusMonths(1)), parcels?.first, parcels?.second, account, payment,
        input.with { it.plusTx(payment) },
    )
}

/**
 * CARD: do Início à Carteira (o toque no saldo), o cartão, a fatura que pede atenção com a compra parcelada (as setas
 * levam à fatura do mês seguinte, com a parcela seguinte, e de volta), o "Pagar fatura" com a folha de verdade (o que
 * falta, a conta que paga e o "Confirmar pagamento") e o resultado: o pagamento na fatura, o limite usado diminuindo e,
 * de volta à Carteira, o saldo da conta que pagou.
 */
fun cardDemo(input: DemoInput): Demo {
    val plan = cardPlan(input)
    val card = plan.card
    val amount = plan.payment.amount
    val hide = input.settings.hideValues
    val cardRow = "walletCard${card.id}"
    val accRow = "walletAcc${plan.account}"

    // Passo 1: o Início, o toque no saldo e a Carteira (rolando até os cartões, se precisar).
    val tapBalance = 1700
    val swap1A = 1900
    val swap1B = 2350
    val scrollA = 2400
    val scrollB = 2900
    val step1End = 3900
    // Passo 2: o cartão e a tela dele, na fatura que pede atenção.
    val tapCard = 4600
    val swap2A = 4800
    val swap2B = 5250
    val step2End = 6900
    // Passo 3: a parcela desta fatura, a seta, a parcela seguinte na fatura do mês seguinte e a volta.
    val focusA = 6900
    val focusB = 7300
    val tapNext = 8600
    val tapPrev = 10700
    val step3End = 11200
    // Passo 4: a lista volta ao alto, "Pagar fatura", a folha, a conta e "Confirmar pagamento".
    val upA = 11200
    val upB = 11600
    val tapPay = 11900
    val openA = 12100
    val openB = 12600
    val tapConfirm = 14500
    val closeA = 14700
    val closeB = 15150
    val step4End = 15200
    // Passo 5: o pagamento na fatura, o limite usado descendo e a mensagem.
    val barA = 15300
    val barB = 16100
    val snackOutA = 17300
    val snackOutB = 17600
    val step5End = 17400
    // Passo 6: o Voltar e a Carteira, com o saldo da conta que pagou.
    val tapBack = 18000
    val backA = 18200
    val backB = 18650
    val nextA = 18800
    val nextB = 19400
    val total = 21300

    val steps = listOf(
        DemoStep(
            Res.s(R.string.demo_card_1, Res.s(R.string.tab_home), Res.s(R.string.home_balance), Res.s(R.string.wallet_carteira)),
            step1End, 3400,
        ),
        DemoStep(Res.s(R.string.demo_card_2), step2End, 6300),
        DemoStep(Res.s(R.string.demo_card_3), step3End, 9800),
        DemoStep(Res.s(R.string.demo_card_4, Res.s(R.string.wallet_pagar_fatura), Res.s(R.string.wallet_confirmar_pagamento)), step4End, 13500),
        DemoStep(Res.s(R.string.demo_card_5), step5End, 16600),
        DemoStep(Res.s(R.string.demo_card_6, Res.s(R.string.wallet_carteira)), total, 20400),
    )
    // A compra marcada é a linha que aparece (a marca fica por dentro da margem): o contorno, um pouco por fora dela.
    val parcelSpot = plan.parcel?.let { DemoSpot("parcel", 7100, 8400, padX = 3f, padY = 3f) }
    val nextSpot = plan.parcelNext?.let { DemoSpot("parcelNext", 8900, 10400, padX = 3f, padY = 3f) }
    // O patrimônio, quando a pessoa não o escondeu: no fim, ele aparece inteiro junto com a conta que pagou.
    val worth = if (input.walletShowsWorth()) "worth" else null
    val cams = listOf(
        DemoCam(0, null), DemoCam(500, null),
        DemoCam(1100, "balance", 1.15f), DemoCam(tapBalance + 150, "balance", 1.15f),
        // A Carteira inteira: as contas e os cartões; depois, de perto, o cartão.
        DemoCam(swap1B + 150, null), DemoCam(3600, null),
        DemoCam(4100, cardRow, 1.1f), DemoCam(tapCard + 100, cardRow, 1.1f),
        // A tela do cartão inteira: o mês da fatura, o total, quando fecha e vence, e as compras.
        DemoCam(swap2B + 150, null), DemoCam(focusA, null),
        // As setas do mês e a parcela juntas (o zoom diminui até as duas caberem), nas duas faturas.
        DemoCam(7300, "month", 1.1f, keep = plan.parcel?.let { "parcel" }),
        DemoCam(tapNext - 50, "month", 1.1f, keep = plan.parcel?.let { "parcel" }),
        DemoCam(tapNext + 300, "month", 1.1f, keep = plan.parcelNext?.let { "parcelNext" }),
        DemoCam(tapPrev, "month", 1.1f, keep = plan.parcelNext?.let { "parcelNext" }),
        DemoCam(tapPrev + 600, "pay", 1.1f), DemoCam(tapPay + 100, "pay", 1.1f),
        // A folha inteira subindo; depois o "Confirmar pagamento", de perto.
        DemoCam(openB + 100, "sheetView", 1f, ay = .3f), DemoCam(13800, "sheetView", 1f, ay = .3f),
        DemoCam(14000, "actionConfirm", 1.15f), DemoCam(tapConfirm + 100, "actionConfirm", 1.15f),
        // O resultado com a tela inteira (a mensagem embaixo), o Voltar e a Carteira, de perto na conta que pagou.
        DemoCam(closeB + 150, null), DemoCam(nextA, null),
        DemoCam(nextB + 100, accRow, 1.1f, keep = worth), DemoCam(total, accRow, 1.1f, keep = worth),
    )
    // O dedo chega pelo lado de cada toque (de baixo passaria por cima de outro botão: os atalhos do Início, a seta do
    // mês, o "Cancelar" da folha) e, depois do toque, levanta ali mesmo, sem descer até a borda (embaixo da seta do mês,
    // do "Confirmar pagamento" e do Voltar há outros botões). Em árabe, o lado espelha sozinho.
    val finger = listOf(
        DemoPt(0, "balance", 1.15f, .55f, alpha = 0f), DemoPt(900, "balance", 1.15f, .55f, alpha = 0f),
        DemoPt(1300, "balance", .3f, .5f), DemoPt(tapBalance + 120, "balance", .3f, .5f),
        DemoPt(tapBalance + 450, "balance", .35f, .72f, alpha = 0f),
        DemoPt(3900, cardRow, 1.12f, .6f, alpha = 0f), DemoPt(tapCard - 350, cardRow, .5f, .5f),
        DemoPt(tapCard + 120, cardRow, .5f, .5f), DemoPt(tapCard + 450, cardRow, .58f, .95f, alpha = 0f),
        DemoPt(tapNext - 650, "monthNext", 2f, .75f, alpha = 0f), DemoPt(tapNext - 250, "monthNext", .5f, .5f),
        DemoPt(tapNext + 120, "monthNext", .5f, .5f), DemoPt(tapNext + 450, "monthNext", .56f, .7f, alpha = 0f),
        DemoPt(tapPrev - 650, "monthPrev", -1f, .75f, alpha = 0f), DemoPt(tapPrev - 250, "monthPrev", .5f, .5f),
        DemoPt(tapPrev + 120, "monthPrev", .5f, .5f), DemoPt(tapPrev + 450, "monthPrev", .56f, .7f, alpha = 0f),
        DemoPt(tapPay - 650, "pay", 1.1f, .6f, alpha = 0f), DemoPt(tapPay - 250, "pay", .55f, .5f),
        DemoPt(tapPay + 120, "pay", .55f, .5f), DemoPt(tapPay + 450, "pay", .58f, .72f, alpha = 0f),
        DemoPt(tapConfirm - 450, "actionConfirm", 1.1f, .6f, alpha = 0f), DemoPt(tapConfirm - 150, "actionConfirm", .55f, .5f),
        DemoPt(tapConfirm + 150, "actionConfirm", .55f, .5f), DemoPt(tapConfirm + 450, "actionConfirm", .58f, .68f, alpha = 0f),
        DemoPt(tapBack - 600, "back", 2.6f, .7f, alpha = 0f), DemoPt(tapBack - 200, "back", .5f, .5f),
        DemoPt(tapBack + 150, "back", .5f, .5f), DemoPt(tapBack + 450, "back", .56f, .7f, alpha = 0f),
    )
    val taps = listOf(tapBalance, tapCard, tapNext, tapPrev, tapPay, tapConfirm, tapBack)
    // Os blocos ocupam a largura toda (com a margem deles): o contorno fica um pouco por dentro. As linhas da Carteira vão
    // de uma ponta a outra do que mostram (o ícone e o valor): o contorno passa por fora, na margem do cartão.
    val spots = listOfNotNull(
        DemoSpot("accounts", scrollB, 3800, padX = -4f, padY = -2f),
        DemoSpot("cards", scrollB, 3800, padX = -4f, padY = -2f),
        DemoSpot(cardRow, 4000, tapCard + 150, padX = 10f, padY = -1f),
        DemoSpot("hero", 5500, 6800, padX = -10f, padY = -2f),
        parcelSpot, nextSpot,
        // "Confira a conta": a conta que paga, já escolhida.
        DemoSpot("acc${plan.account}", 12900, 14000),
        DemoSpot("hero", 15300, 17100, padX = -10f, padY = -2f),
        DemoSpot("limit", 15300, 17100, padX = -4f, padY = -2f),
        // A conta que pagou, até o fim (e no quadro parado do fim).
        DemoSpot(accRow, nextB, total + DemoSpot.FADE, padX = 10f, padY = -1f),
    )
    val usedBefore = card.limitAmount - input.l.availableLimit(card)
    val usedAfter = card.limitAmount - plan.after.l.availableLimit(card)
    val limit = card.limitAmount.coerceAtLeast(1).toFloat()
    val paidMsg = Res.s(R.string.wallet_pagamento_registrado, if (hide) Money.HIDDEN else Money.format(amount))
    val sheetTitle = Res.s(R.string.wallet_fatura, Dates.monthInSentence(plan.focus.ym), card.name)
    return Demo(Lesson.CARD, steps, cams, finger, taps, spots) { t ->
        val paid = t >= closeA + 100
        val onNext = t >= tapNext + 60 && t < tapPrev + 60
        // A barra do limite desce até o valor novo, como a de verdade (DS-MOV-06); o número já é o novo.
        val ratio = if (paid) lerp(usedBefore / limit, usedAfter / limit, seg(t, barA, barB)) else null
        val look: @Composable () -> Unit = {
            CardLook(
                if (paid) plan.after.l else input.l, card, if (onNext) plan.next.ym else plan.focus.ym,
                mark = if (onNext) plan.parcelNext else plan.parcel, markName = if (onNext) "parcelNext" else "parcel",
                glow = (if (onNext) nextSpot else parcelSpot)?.alphaAt(t) ?: 0f,
                focus = when {
                    onNext -> 1f
                    t < tapPrev -> seg(t, focusA, focusB)
                    else -> 1f - seg(t, upA, upB)
                },
                ratio = ratio,
            )
        }
        when {
            // O Início, o toque no saldo e a Carteira.
            t < swap2A -> ScreenSwap(
                seg(t, swap1A, swap1B),
                from = { TabScene(input, Routes.HOME) { HomeContent(input) } },
                to = { WalletLook(input, focus = seg(t, scrollA, scrollB)) },
            )
            // A tela do cartão, a folha "Pagar fatura" e a mensagem do pagamento.
            t < backA -> ScreenSwap(
                seg(t, swap2A, swap2B),
                from = { WalletLook(input, focus = 1f) },
                to = {
                    Box(Modifier.fillMaxSize()) {
                        look()
                        SheetOverlay(sheetAt(t, openA, openB, closeA, closeB)) {
                            MoneyActionContent(
                                Res.s(R.string.wallet_pagar_fatura), sheetTitle, input.l,
                                amount = amount, onAmount = {}, amountLabel = Res.s(R.string.amount_label),
                                accountLabel = Res.s(R.string.wallet_pagar_com_conta), acc = plan.account, onAcc = {},
                                offLabel = null, offHint = null, off = false, onOff = {},
                                showDate = true, date = input.today, onDate = {},
                                confirmLabel = Res.s(R.string.wallet_confirmar_pagamento), canConfirm = amount > 0,
                                onConfirm = NoOp, onDismiss = NoOp, hideAmount = hide,
                            )
                        }
                        if (t >= closeB) DemoSnackbar(paidMsg, if (t < snackOutA) seg(t, closeB, closeB + 400) else 1f - seg(t, snackOutA, snackOutB))
                    }
                },
            )
            // O Voltar: de volta à Carteira, com o saldo da conta que pagou.
            else -> ScreenSwap(
                seg(t, backA, backB), back = true,
                from = { look() },
                to = { WalletLook(plan.after, focus = 1f, next = seg(t, nextA, nextB)) },
            )
        }
    }
}

/** A Carteira da pessoa mostra o patrimônio (ela pode escondê-lo em "Organizar esta tela", RF-ORG). */
private fun DemoInput.walletShowsWorth(): Boolean = "patrimonio" !in settings.layout(Layouts.WALLET).hidden

/**
 * A Carteira (TELA-CARTEIRA) com as peças de verdade, na ordem que a pessoa escolheu: o patrimônio ("worth", se ela
 * não o escondeu), as contas ("accounts"; cada uma "walletAcc<id>") e os cartões ("cards"; cada um "walletCard<id>"), estas
 * duas sempre à vista, porque são o que a lição mostra; depois os arquivados e o "Organizar esta tela". [focus] rola
 * até os cartões e, depois, [next] até as contas (só o que falta para cada parte aparecer inteira).
 */
@Composable
private fun DemoScope.WalletLook(input: DemoInput, focus: Float, next: Float = 0f) {
    val l = input.l
    val layout = input.settings.layout(Layouts.WALLET)
    val order = layout.arrange(listOf("patrimonio", "contas", "cartoes")).filter { it != "patrimonio" || input.walletShowsWorth() }
    val archived = l.s.accounts.count { it.archived } + l.s.cards.count { it.archived } + l.s.investments.count { it.archived }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CryoTopBar(Res.s(R.string.wallet_carteira), onBack = NoOp)
        FocusColumn(focus, Modifier.weight(1f).fillMaxWidth().clipToBounds(), next, minimal = true) {
            order.forEach { k ->
                when (k) {
                    "patrimonio" -> Box(Modifier.anchor("worth")) { WalletWorthCard(l) }
                    "contas" -> Box(Modifier.layoutId(DemoFocusNext).anchor("accounts")) { WalletAccountsSection(l) }
                    else -> Box(Modifier.layoutId(DemoFocus).anchor("cards")) { WalletCardsSection(l) }
                }
            }
            if (archived > 0) {
                CryoSection(Res.s(R.string.wallet_arquivados_2, archived), onClick = NoOp, divider = false) {
                    Text(
                        Res.s(R.string.wallet_contas_cartoes_investimentos_que_2),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            OrganizeButton(Modifier.padding(horizontal = Depth.Margin, vertical = 12.dp), onClick = NoOp)
            Spacer(Modifier.height(32.dp))
        }
    }
}

/**
 * A tela do cartão (TELA-CARTAO) com as peças de verdade, na fatura [ym]: a barra de cima (o Voltar, "back"), o mês
 * da fatura com as setas ("month", "monthPrev" e "monthNext"), o alto da fatura ("hero", com o "Pagar fatura", "pay"),
 * o limite ("limit"; a barra mostra [ratio], quando ele vem), os botões, as compras da fatura e os pagamentos dela. A
 * compra [mark] fica marcada como [markName] e acesa com [glow]; [focus] rola a lista até ela (só o que falta para ela
 * aparecer inteira).
 *
 * O mês da fatura fica sempre à vista: na tela de verdade ele é o primeiro item da lista e rola com ela; aqui a lista só
 * rola quando a compra está mais para baixo, e as setas continuam onde o dedo as acha.
 */
@Composable
private fun DemoScope.CardLook(
    l: Ledger, card: CreditCard, ym: YearMonth, mark: Tx?, markName: String, glow: Float, focus: Float, ratio: Float?,
) {
    val inv = l.invoice(card, ym)
    val available = l.availableLimit(card)
    val used = card.limitAmount - available
    val lit = MaterialTheme.colorScheme.primaryContainer.copy(alpha = glow.coerceIn(0f, 1f))
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CryoTopBar(
            Res.s(R.string.home_card_title, card.name), onBack = NoOp, actions = { CardBarActions(NoOp, NoOp) },
            backModifier = Modifier.anchor("back"),
        )
        MonthSelector(
            invoiceTitle(ym, l.today), onPrev = NoOp, onNext = NoOp, modifier = Modifier.padding(horizontal = 8.dp).anchor("month"),
            prevModifier = Modifier.anchor("monthPrev"), nextModifier = Modifier.anchor("monthNext"),
        )
        FocusColumn(focus, Modifier.weight(1f).fillMaxWidth().clipToBounds(), minimal = true) {
            InvoiceHero(inv, inv.status(l.today), onPay = NoOp, modifier = Modifier.anchor("hero"), payModifier = Modifier.anchor("pay"))
            if (ratio != null) CardLimit(card, used, available, Modifier.anchor("limit"), ratio = ratio)
            else CardLimit(card, used, available, Modifier.anchor("limit"))
            CardActions(NoOp, NoOp, NoOp)
            SectionTitle(Res.s(R.string.wallet_compras_desta_fatura), Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            if (inv.items.isEmpty()) {
                Text(
                    Res.s(R.string.wallet_nenhuma_compra_nesta_fatura), Modifier.padding(horizontal = 20.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val purchases = inv.items.sortedByDescending { it.date }
            purchases.forEachIndexed { i, t ->
                if (t.id == mark?.id) {
                    // A marca em volta da linha que aparece (sem a margem dos lados), para o contorno abraçar a linha.
                    Box(Modifier.layoutId(DemoFocus).padding(horizontal = Depth.Margin).anchor(markName)) {
                        TxRow(t, l, onClick = NoOp, showDate = true, modifier = Modifier.groupedRow(i, purchases.size, lit, margin = 0.dp))
                    }
                } else {
                    TxRow(t, l, onClick = NoOp, showDate = true, modifier = Modifier.groupedRow(i, purchases.size))
                }
            }
            val payments = l.s.txs.filter { it.type == TxType.CARD_PAYMENT && it.cardId == card.id && it.invoiceYm == ym.key() }
            if (payments.isNotEmpty()) {
                SectionTitle(Res.s(R.string.wallet_pagamentos), Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                payments.forEachIndexed { i, t -> TxRow(t, l, onClick = NoOp, showDate = true, modifier = Modifier.groupedRow(i, payments.size)) }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

/* ============================================ As contas fixas ============================================ */

/** Os ids do que a demonstração das contas fixas "salva" (só na memória: negativos, nunca os de uma linha do banco). */
private const val BILL_ID = -70L
private const val BILL_PAYMENT_ID = -71L

/**
 * O valor de cada modelo mensal na demonstração (pensado em reais; `SampleScale` leva para a moeda da pessoa): perto do
 * que se paga de verdade, para o exemplo parecer uma conta de verdade.
 */
private val BILL_AMOUNTS = mapOf(
    R.string.bill_tpl_rent to 1_200_00L,
    R.string.bill_tpl_power to 150_00L,
    R.string.bill_tpl_water to 80_00L,
    R.string.bill_tpl_internet to 120_00L,
    R.string.bill_tpl_phone to 60_00L,
    R.string.bill_tpl_streaming to 40_00L,
    R.string.bill_tpl_health to 400_00L,
)

/**
 * O que a demonstração das contas fixas mostra, tirado dos dados dela (regra pura: os testes conferem com ela).
 *
 * - [template] e [index]: o modelo que o dedo toca (um dos mensais, na ordem dos chips: "tpl<index>"), um cujo nome a
 *   pessoa ainda não tem entre as contas a pagar e que ainda vence neste mês; sem nenhum assim, o que venceu mais perto
 *   de hoje, e o dia sobe até hoje com [plus] toques no "+" (a conta nova nunca nasce vencida);
 * - [amount]: o valor digitado (o do modelo na moeda da pessoa, um pouco acima quando ele coincidiria com um lançamento
 *   que ela já tem: aí o Cryo perguntaria se aquele lançamento é o pagamento, e a demonstração mostra o caminho simples);
 * - [bill]: a conta fixa como o cadastro a gravaria (o nome e o dia do modelo, a primeira conta à vista, o lembrete um
 *   dia antes) e [payment], o pagamento que o "Paguei" lança (`markBillPaid`), na conta que a folha traz escolhida;
 * - [saved] e [paid]: os dados com a conta fixa e, depois, com o pagamento (só na memória);
 * - [found], [foundSaved] e [foundPaid]: quantas sugestões o cartão do alto mostra antes, depois de salvar e depois de
 *   pagar (RF-CFX-05; aqui sem os apelidos guardados no cofre, que a demonstração não lê).
 */
internal class BillsPlan(
    val template: BillTemplates.Template,
    val index: Int,
    val plus: Int,
    val amount: Long,
    val bill: Bill,
    val payment: Tx,
    val saved: DemoInput,
    val paid: DemoInput,
    val found: Int,
    val foundSaved: Int,
    val foundPaid: Int,
)

internal fun billsPlan(input: DemoInput): BillsPlan {
    val l = input.l
    val today = input.today
    val ym = today.ym()
    val main = input.settings.defaultAccountId
    // A conta que o cadastro traz escolhida (a primeira à vista; os dados da demonstração sempre têm uma).
    val account = l.activeAccounts.firstOrNull()?.id ?: input.data.account
    val monthly = BillTemplates.all.withIndex().filter { (_, t) -> t.every == 1 && t.name in BILL_AMOUNTS }
    val mine = l.s.bills.filter { it.active && it.kind == CategoryKind.EXPENSE }.map { it.name }
    fun taken(label: String) = mine.any { BillMatcher.sameName(it, label) || BillMatcher.sameName(label, it) }
    val pool = monthly.filter { !taken(BillTemplates.label(it.value)) }.ifEmpty { monthly }
    // Primeiro os que ainda vencem neste mês, na ordem dos chips; depois os que já venceram, do mais perto de hoje.
    val day = today.dayOfMonth
    val ordered = pool.filter { it.value.dueDay >= day } + pool.filter { it.value.dueDay < day }.sortedByDescending { it.value.dueDay }
    val unit = SampleScale.m(1_00).coerceAtLeast(1)
    fun build(c: IndexedValue<BillTemplates.Template>, bump: Int): BillsPlan {
        val t = c.value
        val base = SampleScale.m(BILL_AMOUNTS.getValue(t.name))
        // Cada degrau sobe uns 7% (em unidades inteiras da moeda): longe o bastante do "valor igual" do casador (1%).
        val amount = base + unit * (((base / unit) * 7 * bump + 50) / 100)
        val plus = (day - t.dueDay).coerceAtLeast(0)
        val bill = Bill(
            id = BILL_ID, name = BillTemplates.label(t), amount = amount, dueDay = t.dueDay + plus, kind = CategoryKind.EXPENSE,
            accountId = account, remind = true, remindDaysBefore = 1, startYm = ym.key(), createdAt = 0, every = 1,
        )
        val payment = Tx(
            id = BILL_PAYMENT_ID, type = TxType.EXPENSE, amount = amount, date = today, description = bill.name,
            accountId = l.sheetAccount(bill.accountId ?: main, main) ?: account, billId = BILL_ID, billYm = ym.key(), createdAt = 0,
        )
        val saved = input.with { it.copy(bills = it.bills + bill) }
        val paid = saved.with { it.plusTx(payment) }
        return BillsPlan(
            t, c.index, plus, amount, bill, payment, saved, paid,
            BillReconciler.suggestions(input.data.s, today).size,
            BillReconciler.suggestions(saved.data.s, today).size,
            BillReconciler.suggestions(paid.data.s, today).size,
        )
    }
    // O caminho simples: a conta nova não é dada como paga por um lançamento que já existe (RF-CFX-07) e o "Paguei" não
    // abre a pergunta das sugestões (RF-CFX-06).
    fun simple(p: BillsPlan): Boolean =
        p.saved.l.billStatuses(ym).none { it.bill.id == BILL_ID && it.payment != null } &&
            BillReconciler.suggestions(p.saved.data.s, today, only = p.bill).isEmpty()
    for (c in ordered) for (bump in 0..2) build(c, bump).let { if (simple(it)) return it }
    return build(ordered.first(), 0)
}

/**
 * BILLS: em Planejar › Contas fixas, "Conta a pagar"; o cadastro de verdade com um modelo (o nome e o dia prontos, o dia
 * ajustado quando o do modelo já passou), o valor, o lembrete que já vem ligado e o "Salvar"; a conta nova na lista do
 * mês; o "Paguei" com a folha de verdade (o valor e a conta) e o "Confirmar"; e o resultado: a conta nas pagas e o
 * pagamento no Extrato.
 */
fun billsDemo(input: DemoInput): Demo {
    val plan = billsPlan(input)
    val bill = plan.bill
    val digits = digitsOf(plan.amount)
    val row = "bill$BILL_ID"
    val payButton = "billPay$BILL_ID"
    val chip = "tpl${plan.index}"
    val acc = plan.payment.accountId ?: input.data.account
    // O dia do cadastro antes do modelo (o de hoje, até 28, como a tela de verdade).
    val startDay = input.today.dayOfMonth.coerceAtMost(28)

    // Passo 1: Planejar › Contas fixas; a lista rola até "Conta a pagar" e o toque abre o cadastro.
    val partA = 400
    val partB = 1600
    val scrollA = 1500
    val scrollB = 2200
    val tapNew = 2900
    val edA = tapNew + 200
    val edB = edA + 450
    val step1End = edB + 150
    // Passo 2: o modelo (o nome e o dia já vêm), o dia subindo até hoje quando o do modelo já passou e o valor.
    val tapTpl = edB + 950
    val nameA = tapTpl + 250
    val nameB = nameA + 800
    val dayA = nameB
    val plusA = dayA + 400
    // Muitos degraus (o dia do modelo passou faz tempo) andam mais depressa: os toques no "+" nunca passam de 1 s.
    val plusStep = if (plan.plus > 0) minOf(170, 1000 / plan.plus) else 0
    val plusTimes = (0 until plan.plus).map { plusA + it * plusStep }
    val dayB = plusTimes.lastOrNull()?.let { it + 600 } ?: (dayA + 800)
    val tapAmount = dayB + 400
    // Os algarismos entram quando o dedo já saiu do campo: ele nunca cobre o valor que está sendo escrito (REC-11).
    val digitA = tapAmount + 400
    // Mais algarismos (o won, o peso colombiano) andam mais depressa, para o valor ficar pronto antes do passo terminar.
    val digitStep = minOf(180, 900 / digits.length.coerceAtLeast(1))
    val typeEnd = digitA + (digits.length - 1) * digitStep
    val step2End = typeEnd + 700
    // Passo 3: o cadastro desce até o lembrete (já ligado) e o "Salvar".
    val rollA = step2End + 100
    val rollB = rollA + 800
    val remindA = rollB + 100
    val remindB = remindA + 1400
    val tapSave = remindB + 300
    val backA = tapSave + 200
    val backB = backA + 450
    val step3End = backB + 50
    // Passo 4: de volta à lista inteira, com o "Salvo" embaixo, ela sobe até a conta nova, que aparece de perto com o dia
    // em que vence. O "Salvo" sai antes de a câmera chegar perto: a vista nunca corta a mensagem no pé da tela.
    val savedIn = backA + 250
    val listA = backB + 100
    val listB = listA + 700
    val savedOutA = listB - 200
    val savedOutB = listB + 100
    val rowA = listB + 300
    // A legenda deste passo é a mais longa: a conta fica de perto um pouco mais, para dar tempo de ler.
    val rowB = rowA + 1800
    val step4End = rowB + 100
    // Passo 5: "Paguei", a folha (o valor e a conta) e "Confirmar"; a câmera desce até ele sem pressa, antes do toque.
    val tapPay = step4End + 450
    val openA = tapPay + 200
    val openB = openA + 500
    val amtA = openB + 200
    val amtB = amtA + 900
    val accA = amtB - 100
    val accB = accA + 900
    val tapConfirm = accB + 600
    val closeA = tapConfirm + 200
    val closeB = closeA + 450
    val step5End = closeB + 200
    // Passo 6: a lista inteira com a mensagem "paga" (ela chega enquanto a folha desce, como no app); depois, de perto, os
    // três blocos do alto (que já contam com ela) e as pagas; a tela inteira de novo para a aba Extrato e o pagamento lá.
    // A mensagem sai enquanto a câmera sobe: a vista de perto nunca fica com um pedaço dela no pé.
    val paidIn = closeA + 150
    val upB = closeB + 600
    val statsA = closeB + 800
    val statsB = statsA + 1000
    val paidOutA = closeB + 650
    val paidOutB = paidOutA + 300
    val tapTab = statsB + 450
    val fadeA = tapTab + 100
    val fadeB = fadeA + 400
    val total = fadeB + 2000

    val steps = listOf(
        DemoStep(
            Res.s(R.string.demo_bills_1, Res.s(R.string.tab_plan), Res.s(R.string.home_shortcut_bills), Res.s(R.string.plan_conta_pagar)),
            step1End, tapNew + 100,
        ),
        DemoStep(Res.s(R.string.demo_bills_2), step2End, typeEnd + 300),
        DemoStep(Res.s(R.string.demo_bills_3, Res.s(R.string.wallet_salvar)), step3End, remindB - 200),
        DemoStep(Res.s(R.string.demo_bills_4), step4End, rowA + 900),
        DemoStep(Res.s(R.string.demo_bills_5, Res.s(R.string.debt_paguei), Res.s(R.string.plan_confirmar)), step5End, accA + 600),
        DemoStep(Res.s(R.string.demo_bills_6, Res.s(R.string.tab_transactions)), total, fadeB + 1200),
    )
    val cams = listOf(
        DemoCam(0, null), DemoCam(partB, null),
        // O botão de baixo na largura da tela, depois que a lista rolou até ele (com mais zoom, a vista centrada nele
        // cortaria os valores e o "A receber" do lado).
        DemoCam(scrollB + 100, "billNew", 1f), DemoCam(tapNew + 150, "billNew", 1f),
        // Os modelos inteiros; depois o nome, o valor e o dia juntos, em tamanho de verdade.
        DemoCam(edB + 150, "billTemplates", 1f), DemoCam(tapTpl + 100, "billTemplates", 1f),
        DemoCam(nameA + 200, "billName", 1f, keep = "billDay"), DemoCam(step2End, "billName", 1f, keep = "billDay"),
        // O cadastro inteiro enquanto desce; depois o lembrete com o "Salvar".
        DemoCam(rollA + 300, null), DemoCam(rollB, null),
        DemoCam(remindA + 200, "billRemind", 1.1f, keep = "save"), DemoCam(tapSave + 100, "billRemind", 1.1f, keep = "save"),
        // A lista inteira na volta, com o "Salvo", enquanto ela sobe; depois a conta nova, de perto, até o "Paguei".
        DemoCam(backB + 100, null), DemoCam(listB, null),
        DemoCam(listB + 600, row, 1.1f), DemoCam(tapPay + 100, row, 1.1f),
        // A folha inteira subindo, com o valor e a conta; depois o "Confirmar", de perto.
        DemoCam(openB + 100, "sheetView", 1f, ay = .3f), DemoCam(accB - 200, "sheetView", 1f, ay = .3f),
        DemoCam(tapConfirm - 300, "actionConfirm", 1.15f), DemoCam(tapConfirm + 100, "actionConfirm", 1.15f),
        // A lista inteira com a mensagem; os três blocos do alto com as pagas; a tela inteira para a aba; o pagamento no
        // Extrato, de perto.
        DemoCam(closeB + 200, null), DemoCam(closeB + 700, null),
        DemoCam(closeB + 1200, "billStats", 1f, keep = "billPaid"), DemoCam(statsB - 100, "billStats", 1f, keep = "billPaid"),
        DemoCam(tapTab - 150, null), DemoCam(fadeB + 100, null),
        DemoCam(fadeB + 700, "row", 1.1f), DemoCam(total, "row", 1.1f),
    )
    // O dedo nunca passa por cima de outra peça (REC-11). "Conta a pagar" (com o "Receber" ao lado e "Organizar esta tela"
    // embaixo) ele toca vindo da borda, pela esquerda; o modelo, no meio dos outros chips, ele toca pousando ali mesmo; o
    // "+" do dia, no fim da linha, chegando pela borda; o valor pela esquerda (no canto direito dele fica a calculadora);
    // o "Salvar" e a aba Extrato, no pé da tela, vindo de baixo; o "Paguei" e o "Confirmar" pela direita (embaixo deles
    // há outras linhas e o "Cancelar"). Depois de cada toque, levanta onde tocou. Em árabe e hebraico, os lados espelham.
    val finger = buildList {
        add(DemoPt(0, "billNew", -.15f, .55f, alpha = 0f)); add(DemoPt(tapNew - 650, "billNew", -.15f, .55f, alpha = 0f))
        add(DemoPt(tapNew - 250, "billNew", .4f, .5f)); add(DemoPt(tapNew + 120, "billNew", .4f, .5f))
        add(DemoPt(tapNew + 450, "billNew", .46f, .7f, alpha = 0f))
        add(DemoPt(tapTpl - 650, chip, .5f, .5f, alpha = 0f)); add(DemoPt(tapTpl - 250, chip, .5f, .5f))
        add(DemoPt(tapTpl + 120, chip, .5f, .5f)); add(DemoPt(tapTpl + 450, chip, .54f, .66f, alpha = 0f))
        if (plusTimes.isNotEmpty()) {
            add(DemoPt(plusA - 450, "billDay", 1f, .5f, dx = 30f, alpha = 0f)); add(DemoPt(plusA - 120, "billDay", 1f, .5f, dx = -24f))
            add(DemoPt(plusTimes.last() + 150, "billDay", 1f, .5f, dx = -24f))
            add(DemoPt(plusTimes.last() + 400, "billDay", 1f, .66f, dx = -20f, alpha = 0f))
        }
        add(DemoPt(tapAmount - 500, "billAmount", -.1f, .6f, alpha = 0f)); add(DemoPt(tapAmount - 150, "billAmount", .4f, .5f))
        add(DemoPt(tapAmount + 120, "billAmount", .4f, .5f)); add(DemoPt(tapAmount + 450, "billAmount", .44f, .7f, alpha = 0f))
        add(DemoPt(tapSave - 650, "save", .55f, 2.4f, alpha = 0f)); add(DemoPt(tapSave - 250, "save", .6f, .5f))
        add(DemoPt(tapSave + 120, "save", .6f, .5f)); add(DemoPt(tapSave + 450, "save", .7f, 2f, alpha = 0f))
        add(DemoPt(tapPay - 650, payButton, 1.6f, .5f, alpha = 0f)); add(DemoPt(tapPay - 250, payButton, .5f, .5f))
        add(DemoPt(tapPay + 120, payButton, .5f, .5f)); add(DemoPt(tapPay + 450, payButton, .56f, .7f, alpha = 0f))
        add(DemoPt(tapConfirm - 450, "actionConfirm", 1.08f, .55f, alpha = 0f)); add(DemoPt(tapConfirm - 150, "actionConfirm", .55f, .5f))
        add(DemoPt(tapConfirm + 150, "actionConfirm", .55f, .5f)); add(DemoPt(tapConfirm + 450, "actionConfirm", .58f, .68f, alpha = 0f))
        add(DemoPt(tapTab - 650, "tab1", .5f, 2.2f, alpha = 0f)); add(DemoPt(tapTab - 250, "tab1", .5f, .45f))
        add(DemoPt(tapTab + 120, "tab1", .5f, .45f)); add(DemoPt(tapTab + 450, "tab1", .54f, .7f, alpha = 0f))
    }
    val taps = listOf(tapNew, tapTpl) + plusTimes + listOf(tapAmount, tapSave, tapPay, tapConfirm, tapTab)
    val rowSpot = DemoSpot("row", fadeB + 200, total + DemoSpot.FADE, padX = 3f, padY = 3f)
    // As linhas e os blocos ocupam a largura toda: o contorno da conta nova fica na margem do cartão dela.
    val spots = listOf(
        DemoSpot("part1", partA, partB),
        DemoSpot("billName", nameA, nameB),
        DemoSpot("billDay", dayA, dayB),
        DemoSpot("billRemind", remindA, remindB),
        DemoSpot(row, rowA, rowB, padX = 4f, padY = -2f),
        // "Confira o valor e a conta": os dois, um depois do outro.
        DemoSpot("actionAmount", amtA, amtB),
        DemoSpot("acc$acc", accA, accB),
        DemoSpot("billStats", statsA, statsB, padX = 4f, padY = 4f),
        // O pagamento no Extrato, até o fim (e no quadro parado do fim).
        rowSpot,
    )
    val savedMsg = Res.s(R.string.plan_salvo)
    val paidMsg = Res.s(R.string.plan_paga, bill.name)
    return Demo(Lesson.BILLS, steps, cams, finger, taps, spots) { t ->
        val chosen = t >= tapTpl + 60
        val editor: @Composable () -> Unit = {
            BillEditorLook(
                input, bill, name = if (chosen) bill.name else "",
                amount = valueOf(digits, pressed(t, digitA, digitStep, digits.length)),
                day = if (chosen) plan.template.dueDay + plusTimes.count { t >= it + 60 } else startDay,
                scroll = seg(t, rollA, rollB),
            )
        }
        if (t < backA) {
            ScreenSwap(
                seg(t, edA, edB),
                from = { TabScene(input, Routes.PLAN) { BillsLook(input, plan.found, null, "nova", seg(t, scrollA, scrollB)) } },
                to = editor,
            )
        } else {
            val paid = t >= closeA + 100
            val fade = seg(t, fadeA, fadeB)
            ScreenSwap(
                seg(t, backA, backB), back = true,
                from = editor,
                to = {
                    TabScene(
                        if (paid) plan.paid else plan.saved, if (fade >= .5f) Routes.TXS else Routes.PLAN,
                        overlay = {
                            SheetOverlay(sheetAt(t, openA, openB, closeA, closeB)) {
                                MoneyActionContent(
                                    Res.s(R.string.plan_marcar_como_paga, bill.name), Res.s(R.string.plan_confira_valor_pode_mudar),
                                    plan.saved.l, amount = plan.amount, onAmount = {}, amountLabel = Res.s(R.string.amount_label),
                                    accountLabel = Res.s(R.string.plan_pago_com), acc = acc, onAcc = {},
                                    offLabel = Res.s(R.string.plan_fora_do_saldo), offHint = Res.s(R.string.plan_fora_do_saldo_hint),
                                    off = false, onOff = {}, showDate = true, date = input.today, onDate = {},
                                    confirmLabel = Res.s(R.string.plan_confirmar), canConfirm = true, onConfirm = NoOp, onDismiss = NoOp,
                                )
                            }
                        },
                    ) {
                        TabFade(
                            fade,
                            from = {
                                if (paid) BillsLook(plan.paid, plan.foundPaid, "pagas", "resumo", seg(t, closeB, upB))
                                else BillsLook(plan.saved, plan.foundSaved, "nova", "p$BILL_ID", seg(t, listA, listB))
                            },
                            to = { ExtratoContent(plan.paid, target = plan.payment, glow = rowSpot.alphaAt(t), focus = seg(t, fadeB, fadeB + 500)) },
                        )
                        when {
                            t < savedOutB -> DemoSnackbar(savedMsg, if (t < savedOutA) seg(t, savedIn, savedIn + 400) else 1f - seg(t, savedOutA, savedOutB))
                            t >= paidIn && t < paidOutB ->
                                DemoSnackbar(paidMsg, if (t < paidOutA) seg(t, paidIn, paidIn + 400) else 1f - seg(t, paidOutA, paidOutB))
                        }
                    }
                },
            )
        }
    }
}

/** Uma peça da lista de uma cena: a chave dela na tela de verdade (a mesma do `item` da `LazyColumn`) e o desenho. */
internal class Piece(val key: String, val draw: @Composable () -> Unit)

/**
 * Planejar › Contas fixas (TELA-PLANEJAR, `plan?tab=1`) com as peças de verdade, como o `BillsTab` monta: a barra de
 * cima, a fileira das cinco partes ("part0"... "part4"), o mês, o cartão das sugestões quando há [found], e os blocos
 * na ordem da pessoa (as contas a pagar com os três blocos do alto, "billStats", cada conta como "bill<id>" e as pagas
 * fechadas, "billPaid"; as parcelas das dívidas; os recebimentos; as puladas; "O que se repete"), com os botões de nova
 * conta fixa ("billNew") e o "Organizar esta tela" no fim. As contas a pagar ficam sempre à vista, porque são o que a
 * lição mostra. A lista rola sozinha da peça de chave [from] até a de [to] (null = o começo) enquanto [p] vai de 0 a 1,
 * para o que a demonstração mostra estar sempre inteiro à vista, com qualquer número de contas.
 */
@Composable
private fun DemoScope.BillsLook(input: DemoInput, found: Int, from: String?, to: String?, p: Float) {
    val l = input.l
    val hide = input.settings.hideValues
    val ym = l.today.ym()
    val statuses = l.billStatuses(ym)
    val pay = statuses.filter { it.bill.kind == CategoryKind.EXPENSE }
    val receive = statuses.filter { it.bill.kind == CategoryKind.INCOME }
    val installments = l.activeDebts.mapNotNull { DebtMath.installmentIn(l.debtInfo(it), ym) }.sortedBy { it.due }
    val skipped = l.skippedBills(ym)
    val blocks = listOfNotNull(
        "pagar".takeIf { pay.isNotEmpty() }, "dividas".takeIf { installments.isNotEmpty() },
        "receber".takeIf { receive.isNotEmpty() }, "puladas".takeIf { skipped.isNotEmpty() }, "repete",
    )
    val layout = input.settings.layout(Layouts.BILLS)
    val order = layout.arrange(blocks).filter { it !in layout.hidden || it == "pagar" }.ifEmpty { blocks.take(1) }
    val pieces = buildList {
        add(Piece("mes") { MonthSelector(Dates.monthYear(ym, l.today), onPrev = NoOp, onNext = NoOp) })
        if (statuses.isEmpty() && installments.isEmpty()) {
            add(Piece("vazio") {
                EmptyState(Icons.Rounded.EventRepeat, Res.s(R.string.plan_nenhuma_conta_fixa), Res.s(R.string.plan_cadastre_aluguel_internet_assinaturas))
            })
        }
        if (found > 0) add(Piece("sugestoes") { BillSuggestionsCard(found, NoOp) })
        order.forEach { block ->
            when (block) {
                "pagar" -> {
                    val paid = pay.filter { it.payment != null }
                    add(Piece("resumo") { BillsSummary(pay, hide) })
                    pay.filter { it.payment == null }.forEach { s ->
                        add(Piece("p${s.bill.id}") { BillRow(s, l, hide, onPay = NoOp, onUndo = NoOp, onSkip = NoOp) })
                    }
                    if (paid.isNotEmpty()) {
                        add(Piece("pagas") { Box(Modifier.anchor("billPaid")) { PaidBillsGroup(paid, l, hide, onPay = {}, onUndo = {}) } })
                    }
                }
                "dividas" -> {
                    add(Piece("dividas") {
                        SummaryLine(
                            Res.s(R.string.plan_parcelas_dividas), Res.s(R.string.plan_pagas, installments.count { it.paid }, installments.size),
                            installments.sumOf { it.info.debt.installmentAmount }, hide,
                        )
                    })
                    installments.filter { !it.paid }.forEach { m -> add(Piece("d${m.info.debt.id}") { DebtInstallmentRow(m, l, hide, onPay = NoOp) }) }
                    val paidDebts = installments.filter { it.paid }
                    if (paidDebts.isNotEmpty()) {
                        add(Piece("dpagas") {
                            Expandable(Res.s(R.string.bills_debts_paid_group, paidDebts.size), Modifier.padding(horizontal = 4.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    paidDebts.forEach { m -> DebtInstallmentRow(m, l, hide, onPay = NoOp) }
                                }
                            }
                        })
                    }
                }
                "receber" -> {
                    add(Piece("receber") {
                        SummaryLine(
                            Res.s(R.string.plan_receber), Res.s(R.string.plan_recebidos, receive.count { it.payment != null }, receive.size),
                            receive.sumOf { it.bill.amount }, hide,
                        )
                    })
                    receive.filter { it.payment == null }.forEach { s ->
                        add(Piece("r${s.bill.id}") { BillRow(s, l, hide, onPay = NoOp, onUndo = NoOp, onSkip = NoOp) })
                    }
                    val received = receive.filter { it.payment != null }
                    if (received.isNotEmpty()) {
                        add(Piece("recebidas") {
                            Expandable(Res.s(R.string.bills_received_group, received.size), Modifier.padding(horizontal = 4.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    received.forEach { s -> BillRow(s, l, hide, onPay = NoOp, onUndo = NoOp, onSkip = null) }
                                }
                            }
                        })
                    }
                }
                "puladas" -> add(Piece("puladas") { SkippedBillsGroup(skipped, hide) {} })
                else -> add(Piece("repete") {
                    TileButton(Res.s(R.string.engine_recurring_title), Icons.Rounded.Autorenew, subtitle = Res.s(R.string.bills_recurring_sub), onClick = NoOp)
                })
            }
        }
        add(Piece("nova") { NewBillButtons(NoOp, NoOp) })
        add(Piece("organizar") { OrganizeButton(onClick = NoOp) })
    }
    fun indexOf(key: String?): Int? = key?.let { k -> pieces.indexOfFirst { it.key == k }.takeIf { it >= 0 } }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CryoTopBar(Res.s(R.string.tab_plan))
        PlanParts(1, {}, partModifier = { Modifier.anchor("part$it") })
        ListFocusColumn(indexOf(from), indexOf(to), p, Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            pieces.forEach { it.draw() }
        }
    }
}

/**
 * O cadastro de uma conta fixa nova (`BillEditorScreen`, "Nova conta fixa") com o corpo de verdade (`BillEditorFields`):
 * a conta a pagar, os modelos, o nome, o valor, o dia, o ritmo mensal, "Já paguei o deste mês" desligado, sem categoria,
 * a conta de [bill] e o lembrete ligado, um dia antes. [scroll] desce o cadastro (0 = o alto, 1 = o fim, com o lembrete).
 */
@Composable
private fun DemoScope.BillEditorLook(input: DemoInput, bill: Bill, name: String, amount: Long, day: Int, scroll: Float) {
    EditorScene(Res.s(R.string.plan_nova_conta_fixa), canSave = name.isNotBlank() && amount > 0, scroll = scroll) {
        BillEditorFields(
            input.l, creating = true,
            kind = CategoryKind.EXPENSE, onKind = {},
            onTemplate = {},
            name = name, onName = {},
            amount = amount, onAmount = {},
            day = day, onDay = {},
            every = 1, onEvery = {},
            parts = 1, onParts = {},
            cash = 0L, onCash = {},
            startKey = bill.startYm, onStart = {},
            endKey = 0, onEnd = {},
            alreadyPaid = false, onAlreadyPaid = {},
            cat = null, onCat = {},
            source = bill.accountId?.let { Source.Acc(it) }, onSource = {},
            remind = true, onRemind = {},
            before = bill.remindDaysBefore, onBefore = {},
            active = true, onActive = {},
        )
        Spacer(Modifier.height(24.dp))
    }
}
