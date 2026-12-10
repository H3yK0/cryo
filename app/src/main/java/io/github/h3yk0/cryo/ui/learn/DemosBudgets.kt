// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.Budget
import io.github.h3yk0.cryo.data.db.BudgetAdjustment
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.BudgetBills
import io.github.h3yk0.cryo.domain.BudgetMove
import io.github.h3yk0.cryo.domain.BudgetUsage
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.GeneralBudget
import io.github.h3yk0.cryo.domain.Layouts
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.LessonDemoData
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SampleScale
import io.github.h3yk0.cryo.domain.engine.FinanceEngine
import io.github.h3yk0.cryo.domain.engine.Pacing
import io.github.h3yk0.cryo.domain.engine.Recurrence
import io.github.h3yk0.cryo.domain.engine.Recurrences
import io.github.h3yk0.cryo.domain.engine.Rng
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.predict.CategoryForecasts
import io.github.h3yk0.cryo.domain.predict.CategoryOutlook
import io.github.h3yk0.cryo.domain.predict.MonthEnds
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.GroupTitle
import io.github.h3yk0.cryo.ui.components.OrganizeButton
import io.github.h3yk0.cryo.ui.components.TileRow
import io.github.h3yk0.cryo.ui.screens.AdjustmentRow
import io.github.h3yk0.cryo.ui.screens.BudgetActionTiles
import io.github.h3yk0.cryo.ui.screens.BudgetBillsCard
import io.github.h3yk0.cryo.ui.screens.BudgetSheetContent
import io.github.h3yk0.cryo.ui.screens.BudgetSuggestionsCard
import io.github.h3yk0.cryo.ui.screens.BudgetTile
import io.github.h3yk0.cryo.ui.screens.GeneralBudgetCard
import io.github.h3yk0.cryo.ui.screens.MonthMoveButton
import io.github.h3yk0.cryo.ui.screens.MonthRow
import io.github.h3yk0.cryo.ui.screens.MonthSectionLabel
import io.github.h3yk0.cryo.ui.screens.MonthTotalCard
import io.github.h3yk0.cryo.ui.screens.MoveSheetContent
import io.github.h3yk0.cryo.ui.screens.NewBudgetButton
import io.github.h3yk0.cryo.ui.screens.NoBudgetRow
import io.github.h3yk0.cryo.ui.screens.NoBudgets
import io.github.h3yk0.cryo.ui.screens.PlanParts
import io.github.h3yk0.cryo.ui.screens.SimulateTile
import io.github.h3yk0.cryo.ui.screens.adjustmentRows
import io.github.h3yk0.cryo.ui.screens.budgetOptions
import io.github.h3yk0.cryo.ui.screens.monthChange
import io.github.h3yk0.cryo.ui.screens.monthPanel

/*
 * RF-GUI-09 (2.0, LA5): a demonstração da lição dos orçamentos ("Um limite por categoria"), com a tela de verdade de
 * Planejar › Orçamentos e a folha de verdade do "Novo orçamento". O que ela "salva" fica só na memória: o banco nunca vê.
 */

/* ============================================= Os orçamentos ============================================= */

/**
 * Planejar › Orçamentos como a tela mostra para os dados de [input]: os blocos de cada categoria ([usages], do mais
 * gasto para o menos), o dia em que o ritmo passa do limite ([crossDay], RF-MOT-07), como cada categoria deve fechar o
 * mês ([forecasts], RF-PRV-06: vazio no último dia do mês, como na tela), as sugestões pela média ([suggestions],
 * RF-ORC-03), as das contas fixas ([bills], RF-ORC-09) e o Geral ([general] e [generalSuggestion], RF-ORC-10).
 */
internal class BudgetsView(
    val input: DemoInput,
    val usages: List<BudgetUsage>,
    val crossDay: Map<Long, Int>,
    val forecasts: Map<Long, CategoryOutlook>,
    val suggestions: List<Pair<Category, Long>>,
    val bills: List<BudgetBills.Suggestion>,
    val general: GeneralBudget.Usage?,
    val generalSuggestion: Long?,
)

/**
 * As contas da tela dos orçamentos para [input], como o motor as faz ([recurrences] e [seed] são os do motor: os mesmos
 * antes e depois de salvar, porque o orçamento não entra neles). Aqui sem as recorrências escondidas pela pessoa (os
 * códigos delas ficam no cofre, que a demonstração não lê).
 */
internal fun budgetsView(input: DemoInput, recurrences: List<Recurrence>, seed: Long): BudgetsView {
    val l = input.l
    val ym = l.today.ym()
    val byCat = CategoryForecasts.of(l, recurrences, Rng.mix(seed, 3)).associateBy { it.categoryId }
    val pace = Pacing.alerts(l, byCat)
    val last = l.today.dayOfMonth >= ym.lengthOfMonth()
    return BudgetsView(
        input, l.budgetUsages(ym), pace.associate { it.categoryId to it.crossDay }, if (last) emptyMap() else byCat,
        Pacing.suggestions(l).mapNotNull { sg -> l.category[sg.categoryId]?.let { it to sg.amount } },
        BudgetBills.suggestions(l, ym, input.budgetDismissed), GeneralBudget.usage(l, ym), GeneralBudget.suggestion(MonthEnds.of(l)),
    )
}

/**
 * O que a demonstração dos orçamentos mostra, tirado dos dados dela (regra pura: os testes conferem com ela).
 *
 * - [category] e [limit]: a categoria que ganha o orçamento e o limite digitado. Entre as categorias de gasto ainda sem
 *   orçamento (as da grade da folha) que já tiveram gasto no mês, a que mostra melhor a barra enchendo: primeiro as de
 *   gasto livre (sem conta fixa, que traria a sugestão das contas fixas para fora do caminho simples, e nem a das
 *   dívidas ou a de "Outros"), depois as de mais gastos do dia a dia no mês (até quatro: a barra enche aos poucos, e não
 *   num salto só; as parcelas, as contas fixas e as dívidas não contam), depois as que o Cryo sugeriria (RF-ORC-03) e,
 *   no empate, a de mais gasto. O limite é o sugerido quando o gasto do mês fica entre 15% e 75% dele (a barra enche sem chegar ao tom
 *   de atenção, que é dos 80%); senão, o gasto vezes 1,6, arredondado para cima. Os dados da lição sempre têm gasto no
 *   mês numa delas (sem nenhum, os gastos de exemplo: `LessonDemoData`, `Need.SPENDING`); fora deles, sem gasto em
 *   nenhuma, a primeira da grade, com 300 na escala da moeda, e a barra vazia;
 * - [before] e [after]: a tela antes e depois de salvar ([saved], os dados com o orçamento novo, só na memória);
 * - [row] e [column]: a fileira de blocos em que o bloco novo aparece ("linha<row>") e o lado dele nela (0, o primeiro);
 * - [fills]: a barra do bloco novo enche em saltos, um por gasto do mês na categoria (no máximo seis): a fração já
 *   desenhada depois de cada salto (vazio quando a categoria ainda não teve gasto no mês).
 */
internal class BudgetsPlan(
    val category: Category,
    val limit: Long,
    val saved: DemoInput,
    val before: BudgetsView,
    val after: BudgetsView,
    val row: Int,
    val column: Int,
    val fills: List<Float>,
)

/** Em quantos saltos, no máximo, a barra do bloco novo enche. */
private const val FILL_JUMPS = 6

internal fun budgetsPlan(input: DemoInput): BudgetsPlan {
    val l = input.l
    val ym = input.today.ym()
    val options = budgetOptions(l, null)
    // As mesmas regras dos dados da lição (LessonDemoData): uma só, para a categoria dos gastos de exemplo ser a escolhida.
    val billCats = LessonDemoData.billCategories(l.s)
    val suggested = Pacing.suggestions(l, max = Int.MAX_VALUE).associate { it.categoryId to it.amount }
    // Os gastos do dia a dia: sem as contas fixas, as parcelas e os pagamentos de dívida (que têm o valor certo).
    val everyday = LessonDemoData.everyday(l.monthTxs(ym))
    val spent = options.associate { it.id to l.categorySpent(ym, it.id) }
    // As de valor certo (as contas fixas e as dívidas) e a de "Outros" ficam por último; a ordem da grade desempata (a
    // ordenação é estável): o mesmo dado, a mesma categoria.
    fun fixed(c: Category) = LessonDemoData.fixed(c, billCats)
    val best = options.filter { spent.getValue(it.id) > 0 }.sortedWith(
        compareBy<Category>(
            { fixed(it) }, { -minOf(everyday[it.id] ?: 0, 4) }, { it.id !in suggested }, { -spent.getValue(it.id) },
        ),
    ).firstOrNull()
    val (cat, limit) = if (best != null) {
        val got = spent.getValue(best.id)
        val sg = suggested[best.id]
        best to if (sg != null && got.toDouble() / sg in .15..0.75) sg else Pacing.niceCeil(got * 1.6)
    } else {
        // Os dados da lição sempre têm uma categoria de gasto sem orçamento (LessonDemoData, FREE_CATEGORY).
        (options.firstOrNull() ?: l.categories(CategoryKind.EXPENSE).first()) to Pacing.niceCeil(SampleScale.m(300_00).toDouble())
    }
    val saved = input.with { s -> s.copy(budgets = (s.budgets + Budget(cat.id, limit)).sortedBy { it.categoryId }) }
    val recurrences = Recurrences.detect(input.data.s.txs, input.today)
    // O orçamento não entra na semente do motor: antes e depois de salvar, os mesmos sorteios.
    val seed = FinanceEngine.seedOf(input.data.s, input.today)
    val after = budgetsView(saved, recurrences, seed)
    val index = after.usages.indexOfFirst { it.category.id == cat.id }.coerceAtLeast(0)
    val txs = l.monthTxs(ym).filter { it.type == TxType.EXPENSE && it.categoryId == cat.id }
        .sortedWith(compareBy({ it.date }, { it.createdAt }, { it.id }))
    val total = txs.sumOf { it.amount }
    val fills = if (total <= 0L) emptyList() else {
        val jumps = minOf(txs.size, FILL_JUMPS)
        (1..jumps).map { k -> txs.take((k * txs.size + jumps - 1) / jumps).sumOf { it.amount }.toFloat() / total }
    }
    return BudgetsPlan(cat, limit, saved, budgetsView(input, recurrences, seed), after, index / 2, index % 2, fills)
}

/**
 * BUDGETS: em Planejar › Orçamentos, "Novo orçamento"; a folha de verdade (o limite por mês, a categoria na grade e
 * "Salvar orçamento"); o bloco novo na lista, com a barra enchendo com o que já saiu no mês e o quanto resta; e, de perto,
 * como a categoria deve fechar o mês (o aviso de ritmo, quando aperta).
 */
fun budgetsDemo(input: DemoInput): Demo {
    val plan = budgetsPlan(input)
    val id = plan.category.id
    val tile = "budget$id"
    val chip = "cat$id"
    val digits = digitsOf(plan.limit)
    val hide = input.settings.hideValues

    // Passo 1: Planejar › Orçamentos; a lista rola até "Novo orçamento" e o toque abre a folha.
    val partA = 400
    val partB = 1600
    val scrollA = 1500
    val scrollB = 2200
    val tapNew = 2900
    val openA = tapNew + 200
    val openB = openA + 500
    val step1End = openB + 150
    // Passo 2: o limite e a categoria. Os algarismos entram quando o dedo já saiu do campo (REC-11); mais algarismos (o
    // won, o peso colombiano) andam mais depressa, para o valor ficar pronto antes do passo terminar.
    val tapAmount = openB + 700
    val digitA = tapAmount + 400
    val digitStep = minOf(180, 900 / digits.length.coerceAtLeast(1))
    val typeEnd = digitA + (digits.length - 1) * digitStep
    // A folha rola só o que falta para a categoria aparecer inteira (a grade de verdade, com todas as da pessoa).
    val focusA = typeEnd + 300
    val focusB = focusA + 700
    val tapCat = focusB + 600
    val step2End = tapCat + 500
    // Passo 3: a folha desce até o "Salvar orçamento"; ela fecha, o "Orçamento salvo" aparece e a lista sobe até o bloco
    // novo. A mensagem sai antes de a câmera chegar perto: a vista nunca corta a mensagem no pé da tela.
    val endA = step2End + 100
    val endB = endA + 600
    val tapSave = endB + 600
    val closeA = tapSave + 200
    val closeB = closeA + 450
    val savedIn = closeA + 150
    val listA = closeB + 100
    val listB = listA + 700
    val savedOutA = listB - 200
    val savedOutB = listB + 100
    val step3End = listB + 300
    // Passo 4: de perto, a barra do bloco novo enche, um salto por gasto do mês na categoria.
    val fillA = step3End + 700
    val fillStep = 450
    val fillDur = 300
    val fillEnd = if (plan.fills.isEmpty()) fillA else fillA + (plan.fills.size - 1) * fillStep + fillDur
    val step4End = maxOf(fillEnd + 700, step3End + 4000)
    // Passo 5: o mesmo bloco, com o contorno nas linhas de como a categoria deve fechar o mês (a legenda mais longa: mais
    // tempo para ler).
    val linesA = step4End + 300
    val total = linesA + 5100

    // No último dia do mês, a tela não mostra mais como a categoria fecha (RF-PRV-06): a legenda fala do resto do mês.
    val last = input.today.dayOfMonth >= input.today.lengthOfMonth()
    val steps = listOf(
        DemoStep(
            Res.s(R.string.demo_budgets_1, Res.s(R.string.tab_plan), Res.s(R.string.home_shortcut_budgets), Res.s(R.string.plan_novo_orcamento)),
            step1End, tapNew + 100,
        ),
        DemoStep(Res.s(R.string.demo_budgets_2), step2End, tapCat + 250),
        DemoStep(Res.s(R.string.demo_budgets_3, Res.s(R.string.plan_salvar_orcamento)), step3End, listB - 150),
        DemoStep(Res.s(R.string.demo_budgets_4), step4End, fillEnd + 300),
        DemoStep(Res.s(if (last) R.string.demo_budgets_5b else R.string.demo_budgets_5), total, linesA + 900),
    )
    // De perto, o bloco ocupa meia tela: a câmera encosta na borda da cena do lado dele (o primeiro da fileira à
    // esquerda, o segundo à direita; em árabe e hebraico, espelhado), e a borda da vista cai no vão entre os dois blocos.
    // Assim ele aparece inteiro e o vizinho nunca sai cortado no meio.
    val side = if (plan.column == 0) 0f else 1f
    val cams = listOf(
        DemoCam(0, null), DemoCam(partB, null),
        // O botão de baixo na largura da tela, depois que a lista rolou até ele.
        DemoCam(scrollB + 100, "budgetNew", 1f), DemoCam(tapNew + 150, "budgetNew", 1f),
        // A folha: o campo do limite; a categoria na grade, depois que a folha rolou até ela; o "Salvar orçamento".
        DemoCam(openB + 100, "budgetAmount", 1f), DemoCam(typeEnd + 200, "budgetAmount", 1f),
        DemoCam(focusB, chip, 1f), DemoCam(tapCat + 300, chip, 1f),
        DemoCam(endB, "budgetSave", 1f), DemoCam(tapSave + 100, "budgetSave", 1f),
        // A lista inteira na volta, com a mensagem, enquanto ela sobe até o bloco novo; depois o bloco, de perto, até o fim.
        DemoCam(closeB + 100, null), DemoCam(listB + 100, null),
        DemoCam(listB + 700, tile, 2f, ax = side), DemoCam(total, tile, 2f, ax = side),
    )
    // O dedo nunca passa por cima de outra peça (REC-11). "Novo orçamento" (com "Organizar esta tela" embaixo) ele toca
    // vindo da borda, pela esquerda; o campo do limite também pela esquerda (no canto direito dele fica a calculadora); a
    // categoria, no meio das outras da grade, pousando ali mesmo; o "Salvar orçamento", no pé da folha, vindo de baixo.
    // Depois de cada toque, levanta onde tocou. Em árabe e hebraico, os lados espelham.
    val finger = listOf(
        DemoPt(0, "budgetNew", -.15f, .55f, alpha = 0f), DemoPt(tapNew - 650, "budgetNew", -.15f, .55f, alpha = 0f),
        DemoPt(tapNew - 250, "budgetNew", .4f, .5f), DemoPt(tapNew + 120, "budgetNew", .4f, .5f),
        DemoPt(tapNew + 450, "budgetNew", .46f, .7f, alpha = 0f),
        DemoPt(tapAmount - 500, "budgetAmount", -.1f, .6f, alpha = 0f), DemoPt(tapAmount - 150, "budgetAmount", .4f, .5f),
        DemoPt(tapAmount + 120, "budgetAmount", .4f, .5f), DemoPt(tapAmount + 450, "budgetAmount", .44f, .7f, alpha = 0f),
        DemoPt(tapCat - 650, chip, .5f, .5f, alpha = 0f), DemoPt(tapCat - 250, chip, .5f, .5f),
        DemoPt(tapCat + 120, chip, .5f, .5f), DemoPt(tapCat + 450, chip, .54f, .66f, alpha = 0f),
        DemoPt(tapSave - 650, "budgetSave", .55f, 2.4f, alpha = 0f), DemoPt(tapSave - 250, "budgetSave", .6f, .5f),
        DemoPt(tapSave + 120, "budgetSave", .6f, .5f), DemoPt(tapSave + 450, "budgetSave", .7f, 2f, alpha = 0f),
    )
    val taps = listOf(tapNew, tapAmount, tapCat, tapSave)
    val spots = listOf(
        DemoSpot("part0", partA, partB),
        // O bloco novo, da chegada na lista até a barra encher (os blocos ficam lado a lado: pouca folga dos lados).
        DemoSpot(tile, listB - 100, step4End - 150, padX = 4f, padY = 4f),
        // As linhas de como a categoria fecha o mês (ou, sem previsão, o ritmo e o quanto já saiu), até o fim.
        DemoSpot("budgetLines$id", linesA, total + DemoSpot.FADE, padX = 8f, padY = 5f),
    )
    fun fillAt(t: Int): Float {
        var f = 0f
        plan.fills.forEachIndexed { k, to ->
            val a = fillA + k * fillStep
            if (t >= a) f = lerp(if (k == 0) 0f else plan.fills[k - 1], to, seg(t, a, a + fillDur))
        }
        return f
    }
    val savedMsg = Res.s(R.string.plan_orcamento_salvo)
    return Demo(Lesson.BUDGETS, steps, cams, finger, taps, spots) { t ->
        // A tela muda um instante depois do "Salvar", enquanto a folha desce (como no app, que grava por trás).
        val saved = t >= closeA + 100
        TabScene(
            if (saved) plan.saved else input, Routes.PLAN,
            overlay = {
                PartSheetOverlay(sheetAt(t, openA, openB, closeA, closeB), seg(t, focusA, focusB), seg(t, endA, endB)) {
                    // A folha sempre com os dados de antes: enquanto ela desce, a grade continua a mesma.
                    FocusPart(chip) {
                        BudgetSheetContent(
                            input.l, null, cat = if (t >= tapCat + 60) id else null, onCat = {},
                            amount = valueOf(digits, pressed(t, digitA, digitStep, digits.length)), onAmount = {},
                            hideAmount = hide, onSave = { _, _ -> }, onDelete = {},
                        )
                    }
                }
            },
        ) {
            // De perto, o resto da tela esmaece enquanto a câmera chega: só o bloco novo fica.
            if (saved) BudgetsLook(plan.after, id, fillAt(t), "novo", "linha${plan.row}", seg(t, listA, listB), seg(t, listB + 100, listB + 600))
            else BudgetsLook(plan.before, null, 1f, null, "novo", seg(t, scrollA, scrollB))
            if (t < savedOutB) DemoSnackbar(savedMsg, if (t < savedOutA) seg(t, savedIn, savedIn + 400) else 1f - seg(t, savedOutA, savedOutB))
        }
    }
}

/**
 * Planejar › Orçamentos (TELA-PLANEJAR, `plan?tab=0`) com as peças de verdade, como o `BudgetsTab` monta: a barra de cima,
 * a fileira das cinco partes ("part0"... "part4") e os blocos na ordem da pessoa (o Geral, as sugestões das contas fixas,
 * os botões-bloco e o "Simular compras", os orçamentos de cada categoria em duas colunas e as sugestões pela média), com
 * o "Novo orçamento" ("budgetNew") e o "Organizar esta tela" no fim. Os blocos de [always] ficam sempre à vista, mesmo
 * escondidos pela pessoa, porque são o que a lição mostra (os orçamentos das categorias; no painel do mês, também os
 * botões-bloco, com o "Ver painel do mês"). O bloco da categoria [marked] fica marcado como "budget<id>", com a barra desenhada até
 * a fração [fill]. A lista rola sozinha da peça de chave [from] até a de [to] (null = o começo) enquanto [p] vai de 0 a 1.
 * Com [focus] (de 0 a 1), tudo menos o bloco marcado esmaece: de perto, a vista tem meia tela de largura, e as peças da
 * largura da tela (os cartões, os botões, a fileira das partes) sairiam cortadas na borda dela.
 */
@Composable
internal fun DemoScope.BudgetsLook(
    v: BudgetsView, marked: Long?, fill: Float, from: String?, to: String?, p: Float, focus: Float = 0f,
    always: Set<String> = setOf("categorias"),
) {
    val l = v.input.l
    val hide = v.input.settings.hideValues
    val rest = 1f - focus
    val blocks = listOfNotNull(
        "geral", "bb".takeIf { v.bills.isNotEmpty() }, "acoes", "categorias", "media".takeIf { v.suggestions.isNotEmpty() },
    )
    val layout = v.input.settings.layout(Layouts.BUDGETS)
    val order = layout.arrange(blocks).filter { it !in layout.hidden || it in always }.ifEmpty { listOf("categorias") }
    @Composable
    fun Tile(u: BudgetUsage, m: Modifier) {
        val mine = u.category.id == marked
        BudgetTile(
            u, hide, v.crossDay[u.category.id], v.forecasts[u.category.id],
            if (mine) m.anchor("budget${u.category.id}") else m.graphicsLayer { alpha = rest },
            fill = if (mine) fill else 1f, onClick = NoOp,
        )
    }
    val pieces = buildList {
        order.forEach { block ->
            when (block) {
                "geral" -> add(Piece("geral") { GeneralBudgetCard(v.general, v.generalSuggestion, hide, NoOp) })
                "bb" -> add(Piece("bb") { BudgetBillsCard(l, v.bills, hide, onApply = {}, onNotNow = {}, onSee = {}) })
                "acoes" -> {
                    add(Piece("acoes") { BudgetActionTiles(v.usages.isNotEmpty(), onIncome = NoOp, onPanel = NoOp) })
                    add(Piece("simular") { SimulateTile(NoOp) })
                }
                "categorias" -> if (v.usages.isEmpty()) add(Piece("vazio") { NoBudgets() }) else {
                    add(Piece("cat") { GroupTitle(Res.s(R.string.budget_by_category)) })
                    v.usages.chunked(2).forEachIndexed { i, row ->
                        add(Piece("linha$i") {
                            TileRow(first = { m -> Tile(row[0], m) }, second = row.getOrNull(1)?.let { u -> { m -> Tile(u, m) } })
                        })
                    }
                }
                else -> add(Piece("media") { BudgetSuggestionsCard(v.suggestions, hide) { _, _ -> } })
            }
        }
        add(Piece("novo") { NewBudgetButton(NoOp) })
        add(Piece("organizar") { OrganizeButton(onClick = NoOp) })
    }
    fun indexOf(key: String?): Int? = key?.let { k -> pieces.indexOfFirst { it.key == k }.takeIf { it >= 0 } }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(Modifier.graphicsLayer { alpha = rest }) { CryoTopBar(Res.s(R.string.tab_plan)) }
        Box(Modifier.graphicsLayer { alpha = rest }) { PlanParts(0, {}, partModifier = { Modifier.anchor("part$it") }) }
        // O bloco novo para no meio da lista (centerTo): de perto, a câmera não pega a barra de baixo.
        ListFocusColumn(indexOf(from), indexOf(to), p, Modifier.weight(1f).fillMaxWidth().clipToBounds(), centerTo = marked != null) {
            // As fileiras de blocos esmaecem bloco a bloco (o marcado fica); as outras peças, inteiras.
            pieces.forEach { piece ->
                if (piece.key.startsWith("linha")) piece.draw() else Box(Modifier.graphicsLayer { alpha = rest }) { piece.draw() }
            }
        }
    }
}

/* ============================================= O painel do mês ============================================= */

/** O grupo e o primeiro id do remanejamento que a demonstração "faz" (só na memória: o banco usa um UUID e ids positivos). */
private const val MOVE_GROUP = "demo:remanejar"
private const val MOVE_ID = -301L

/**
 * O que a demonstração do painel do mês mostra, tirado dos dados dela (regra pura: os testes conferem com ela).
 *
 * - [view]: Planejar › Orçamentos, de onde o painel abre;
 * - [from], [to] e [amount]: o que a folha "Remanejar" traz escolhido quando abre (`BudgetMove`, as mesmas regras da
 *   folha de verdade): para onde, a primeira categoria que passou do limite; de onde, a que tem mais livre; quanto, o que
 *   passou, arredondado. Os dados da lição sempre têm uma que passou e outra com folga para cobrir (`LessonDemoData`,
 *   `Need.OVER`);
 * - [moved]: os dados depois de passar (os dois ajustes do mês, como o repositório grava, só na memória); a linha nova de
 *   "Mudanças deste mês" tem a chave "a<[rowId]>" na lista.
 */
internal class MonthPlan(
    val view: BudgetsView,
    val from: Long,
    val to: Long,
    val amount: Long,
    val moved: DemoInput,
    val rowId: Long,
)

internal fun monthPlan(input: DemoInput): MonthPlan {
    val l = input.l
    val ym = input.today.ym()
    val usages = l.budgetUsages(ym)
    val to = BudgetMove.to(usages) ?: usages.first().category.id
    val from = BudgetMove.from(usages, to) ?: usages.first { it.category.id != to }.category.id
    val amount = BudgetMove.amount(usages, from, to)
    // Como o `moveBudget` grava: a saída de uma e a entrada na outra, no mesmo grupo; o mais novo do mês.
    val created = (l.s.budgetAdjustments.maxOfOrNull { it.createdAt } ?: 0L) + 1
    val moved = input.with { s ->
        s.copy(
            budgetAdjustments = s.budgetAdjustments + listOf(
                BudgetAdjustment(MOVE_ID, ym.key(), from, -amount, MOVE_GROUP, created),
                BudgetAdjustment(MOVE_ID - 1, ym.key(), to, amount, MOVE_GROUP, created),
            ),
        )
    }
    // A chave da linha nova: a que o painel de verdade dá a este remanejamento.
    val rowId = adjustmentRows(moved.l, moved.l.budgetAdjustments(ym)) { "" }.first { it.first.moveGroup == MOVE_GROUP }.first.id
    val recurrences = Recurrences.detect(input.data.s.txs, input.today)
    return MonthPlan(budgetsView(input, recurrences, FinanceEngine.seedOf(input.data.s, input.today)), from, to, amount, moved, rowId)
}

/**
 * MONTH: em Planejar › Orçamentos, "Ver painel do mês"; o painel de verdade (o total e todas as categorias com orçamento,
 * a que passou do limite em vermelho); "Remanejar", com a folha de verdade já escolhida (de onde, para onde e quanto); o
 * botão de passar, a mensagem com o "Desfazer" e as duas categorias acertadas; e "Mudanças deste mês", com a seta de
 * desfazer. O que ela "passa" fica só na memória: o banco nunca vê.
 */
fun monthDemo(input: DemoInput): Demo {
    val plan = monthPlan(input)
    val hide = input.settings.hideValues
    fun money(v: Long) = if (hide) Money.HIDDEN else Money.format(v)
    val toRow = "monthRow${plan.to}"
    val fromRow = "monthRow${plan.from}"
    // A de baixo das duas que mudam (o painel fica em ordem alfabética): a lista desce até ela, e as duas ficam à vista.
    val order = monthPanel(input.l).usages.map { it.category.id }
    val lower = if (order.indexOf(plan.from) > order.indexOf(plan.to)) plan.from else plan.to
    // As linhas que ganham o "Neste mês" com o remanejamento (sem ele antes): a linha cresce, em vez de empurrar a lista.
    val reveal = setOf(plan.from, plan.to).filterTo(HashSet()) { id ->
        input.l.budgetUsages(input.today.ym()).firstOrNull { it.category.id == id }?.let { monthChange(input.l, it) } == null
    }

    // Passo 1: Planejar › Orçamentos; o toque em "Ver painel do mês" abre o painel.
    val partA = 400
    val partB = 1600
    val scrollA = 1500
    val scrollB = 2200
    val tapPanel = 2900
    val swapA = tapPanel + 200
    val swapB = swapA + 450
    val step1End = swapB + 150
    // Passo 2: o painel inteiro, com o total; depois, a categoria que passou do limite (a lista desce até ela, se preciso).
    val totA = swapB + 400
    val totB = totA + 1700
    val downA = totB - 300
    val downB = downA + 700
    val overA = downB + 100
    val overB = overA + 2200
    val step2End = overB + 100
    // Passo 3: "Remanejar"; a folha de verdade já vem escolhida: de onde, para onde e quanto (um contorno em cada).
    val tapMove = step2End + 650
    val openA = tapMove + 200
    val openB = openA + 500
    val fromA = openB + 300
    val fromB = fromA + 1500
    val toA = fromB + 100
    val toB = toA + 1300
    val amtA = toB + 100
    val amtB = amtA + 1300
    val step3End = amtB + 100
    // Passo 4: o botão de passar; a folha desce, a mensagem com o "Desfazer" aparece e as duas categorias mostram o limite
    // deste mês. A mensagem sai antes de a lista descer: a vista nunca corta a mensagem no pé da tela.
    val tapPass = step3End + 650
    val closeA = tapPass + 200
    val closeB = closeA + 450
    val snackIn = closeA + 150
    val rowsA = closeB + 250
    val rowsB = rowsA + 2800
    val snackOutA = rowsB - 250
    val snackOutB = snackOutA + 300
    val step4End = rowsB + 150
    // Passo 5: a lista desce até "Mudanças deste mês"; a linha nova, de perto, até o fim (a legenda mais longa).
    val listA = step4End + 100
    val listB = listA + 800
    val newA = listB + 300
    val total = newA + 4800

    val steps = listOf(
        DemoStep(
            Res.s(R.string.demo_budgets_1, Res.s(R.string.tab_plan), Res.s(R.string.home_shortcut_budgets), Res.s(R.string.moment_panel)),
            step1End, tapPanel + 100,
        ),
        DemoStep(Res.s(R.string.demo_month_2), step2End, overA + 900),
        DemoStep(Res.s(R.string.demo_month_3, Res.s(R.string.budget_month_move)), step3End, toA + 600),
        DemoStep(Res.s(R.string.demo_month_4), step4End, rowsA + 900),
        DemoStep(Res.s(R.string.demo_month_5, Res.s(R.string.budget_month_moves)), total, newA + 900),
    )
    val cams = listOf(
        DemoCam(0, null), DemoCam(partB, null),
        // Os dois botões-bloco na largura da tela, depois que a lista rolou até eles.
        DemoCam(scrollB + 100, "budgetPanel", 1f), DemoCam(tapPanel + 150, "budgetPanel", 1f),
        // O painel inteiro: todas as categorias de uma vez, com o total.
        DemoCam(swapB + 100, null), DemoCam(downB, null),
        // A categoria que passou do limite, na largura da tela.
        DemoCam(overA + 300, toRow, 1f), DemoCam(overB, toRow, 1f),
        // O "Remanejar", no pé da tela.
        DemoCam(tapMove - 250, "monthMove", 1f), DemoCam(tapMove + 150, "monthMove", 1f),
        // A folha inteira, com as escolhas e o botão de passar.
        DemoCam(openB + 100, "sheetView", 1f), DemoCam(tapPass + 150, "sheetView", 1f),
        // O painel inteiro na volta, com a mensagem e as duas categorias acertadas; depois, de perto, "Mudanças deste mês".
        DemoCam(closeB + 100, null), DemoCam(listB, null),
        DemoCam(listB + 600, "monthNewMove", 1.1f, keep = "monthMovesLabel"), DemoCam(total, "monthNewMove", 1.1f, keep = "monthMovesLabel"),
    )
    // O dedo nunca passa por cima de outra peça (REC-11). "Ver painel do mês" (o segundo dos dois botões-bloco, na borda da
    // tela) ele toca vindo da borda, pelo lado dele; o "Remanejar" e o botão de passar, no pé da tela e da folha, vindo de
    // baixo. Depois de cada toque, levanta onde tocou. Em árabe e hebraico, os lados espelham.
    val finger = listOf(
        DemoPt(0, "budgetPanel", 1.2f, .55f, alpha = 0f), DemoPt(tapPanel - 650, "budgetPanel", 1.2f, .55f, alpha = 0f),
        DemoPt(tapPanel - 250, "budgetPanel", .6f, .5f), DemoPt(tapPanel + 120, "budgetPanel", .6f, .5f),
        DemoPt(tapPanel + 450, "budgetPanel", .66f, .7f, alpha = 0f),
        DemoPt(tapMove - 650, "monthMove", .55f, 2.4f, alpha = 0f), DemoPt(tapMove - 250, "monthMove", .6f, .5f),
        DemoPt(tapMove + 120, "monthMove", .6f, .5f), DemoPt(tapMove + 450, "monthMove", .7f, 2f, alpha = 0f),
        DemoPt(tapPass - 650, "moveButton", .55f, 2.4f, alpha = 0f), DemoPt(tapPass - 250, "moveButton", .6f, .5f),
        DemoPt(tapPass + 120, "moveButton", .6f, .5f), DemoPt(tapPass + 450, "moveButton", .7f, 2f, alpha = 0f),
    )
    val taps = listOf(tapPanel, tapMove, tapPass)
    // As linhas do painel ocupam a largura toda: o contorno fica na margem do cartão de cada uma.
    val spots = listOf(
        DemoSpot("part0", partA, partB),
        DemoSpot("monthTotal", totA, totB, padX = 4f, padY = 4f),
        DemoSpot(toRow, overA, overB, padX = 4f, padY = -2f),
        // "De onde, para onde e quanto": os três, um depois do outro.
        DemoSpot("moveFrom${plan.from}", fromA, fromB, padX = 4f, padY = 4f),
        DemoSpot("moveTo${plan.to}", toA, toB, padX = 4f, padY = 4f),
        DemoSpot("moveAmount", amtA, amtB),
        // As duas categorias acertadas, juntas.
        DemoSpot(toRow, rowsA, rowsB, padX = 4f, padY = -2f),
        DemoSpot(fromRow, rowsA, rowsB, padX = 4f, padY = -2f),
        // A linha nova de "Mudanças deste mês", até o fim (e no quadro parado do fim).
        DemoSpot("monthNewMove", newA, total + DemoSpot.FADE, padX = 4f, padY = -2f),
    )
    val names = input.l.category
    val movedMsg = Res.s(R.string.moment_moved, money(plan.amount), names[plan.from]?.name.orEmpty(), names[plan.to]?.name.orEmpty())
    val undo = Res.s(R.string.wallet_desfazer)
    return Demo(Lesson.MONTH, steps, cams, finger, taps, spots) { t ->
        // O painel muda um instante depois do toque, enquanto a folha desce (como no app, que grava por trás).
        val moved = t >= closeA + 100
        ScreenSwap(
            seg(t, swapA, swapB),
            from = {
                TabScene(input, Routes.PLAN) {
                    BudgetsLook(plan.view, null, 1f, null, "acoes", seg(t, scrollA, scrollB), always = setOf("categorias", "acoes"))
                }
            },
            to = {
                val (fromKey, toKey, p) = when {
                    t < rowsA -> Triple(null, "b${plan.to}", seg(t, downA, downB))
                    t < listA -> Triple("b${plan.to}", "b$lower", seg(t, rowsA, rowsA + 600))
                    else -> Triple("b$lower", "a${plan.rowId}", seg(t, listA, listB))
                }
                MonthLook(
                    if (moved) plan.moved else input, if (moved) plan.rowId else null,
                    reveal = if (moved) reveal else emptySet(), shown = seg(t, rowsA - 250, rowsA + 250),
                    from = fromKey, to = toKey, p = p,
                    overlay = {
                        // A folha sempre com os dados de antes: enquanto ela desce, as escolhas continuam as mesmas.
                        SheetOverlay(sheetAt(t, openA, openB, closeA, closeB)) {
                            MoveSheetContent(
                                input.l, plan.from, plan.to, plan.amount, onFrom = {}, onTo = {}, onAmount = {}, onMove = NoOp,
                                hideAmount = hide,
                            )
                        }
                    },
                ) {
                    if (t in snackIn until snackOutB) {
                        DemoSnackbar(movedMsg, if (t < snackOutA) seg(t, snackIn, snackIn + 400) else 1f - seg(t, snackOutA, snackOutB), undo)
                    }
                }
            },
        )
    }
}

/**
 * O painel do mês (TELA-ORCAMENTO-MES, `plan/budgets/month`) com as peças de verdade, como o `BudgetMonthScreen` monta: a
 * barra de cima com o Voltar, o cartão do total ("monthTotal"), cada categoria com orçamento ("monthRow<id>"), as sem
 * orçamento que tiveram gasto, "Mudanças deste mês" ("monthMovesLabel"; a linha de chave "a<[newRow]>" marcada como
 * "monthNewMove") e o "Remanejar" no pé ("monthMove"). Nas categorias de [reveal], a linha do "Neste mês" aparece na
 * fração [shown] da altura (ela cresce, em vez de empurrar a lista de uma vez). A lista rola sozinha da peça de chave
 * [from] até a de [to] (null = o começo) enquanto [p] vai de 0 a 1. A mensagem de baixo vai em [content], por cima da
 * tela, e as folhas em [overlay], por cima de tudo.
 */
@Composable
internal fun DemoScope.MonthLook(
    input: DemoInput,
    newRow: Long?,
    reveal: Set<Long>,
    shown: Float,
    from: String?,
    to: String?,
    p: Float,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit = {},
) {
    val l = input.l
    val hide = input.settings.hideValues
    fun money(v: Long) = if (hide) Money.HIDDEN else Money.format(v)
    val panel = monthPanel(l)
    val pieces = buildList {
        add(Piece("total") { MonthTotalCard(l, panel.usages, ::money, Modifier.anchor("monthTotal")) })
        panel.usages.forEach { u ->
            val id = u.category.id
            add(Piece("b$id") {
                MonthRow(
                    u, monthChange(l, u), ::money, Modifier.anchor("monthRow$id"),
                    changedModifier = if (id in reveal) Modifier.revealed(shown) else Modifier, onClick = NoOp,
                )
            })
        }
        if (panel.others.isNotEmpty()) {
            add(Piece("nolabel") { MonthSectionLabel(Res.s(R.string.budget_month_no_budget)) })
            panel.others.forEach { o -> add(Piece("o${o.category?.id}") { NoBudgetRow(o, ::money) }) }
        }
        if (panel.adjustments.isNotEmpty()) {
            add(Piece("movelabel") { MonthSectionLabel(Res.s(R.string.budget_month_moves), Modifier.anchor("monthMovesLabel")) })
            adjustmentRows(l, panel.adjustments, ::money).forEach { (a, text) ->
                add(Piece("a${a.id}") { AdjustmentRow(text, if (a.id == newRow) Modifier.anchor("monthNewMove") else Modifier, onUndo = NoOp) })
            }
        }
    }
    fun indexOf(key: String?): Int? = key?.let { k -> pieces.indexOfFirst { it.key == k }.takeIf { it >= 0 } }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            CryoTopBar(Res.s(R.string.budget_month_title, Dates.monthInSentence(l.today.ym())), onBack = NoOp)
            ListFocusColumn(indexOf(from), indexOf(to), p, Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                pieces.forEach { it.draw() }
            }
            Row(Modifier.fillMaxWidth().padding(16.dp)) { MonthMoveButton(NoOp, Modifier.anchor("monthMove")) }
        }
        content()
        overlay()
    }
}
