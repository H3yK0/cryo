// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.foundation.background
import kotlin.math.min
import kotlin.math.max
import io.github.h3yk0.cryo.ui.components.LocalDemoMarks
import io.github.h3yk0.cryo.ui.components.DemoMarks
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.VoiceTabBar
import io.github.h3yk0.cryo.ui.components.CryoSection
import io.github.h3yk0.cryo.ui.components.HomeHeader
import io.github.h3yk0.cryo.ui.components.InfoCard
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.ProfileAvatar
import io.github.h3yk0.cryo.ui.components.SectionPadding
import io.github.h3yk0.cryo.ui.components.Shortcuts
import io.github.h3yk0.cryo.ui.components.TxRow
import io.github.h3yk0.cryo.ui.screens.BalanceBlock
import io.github.h3yk0.cryo.ui.screens.InboxBell
import io.github.h3yk0.cryo.ui.screens.homeShortcuts
import io.github.h3yk0.cryo.ui.tx.QuickEntryFrame
import io.github.h3yk0.cryo.ui.tx.QuickEntryHint
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import io.github.h3yk0.cryo.ui.components.BottomBarSurface
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.Depth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layoutId
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.AccountStatement
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.components.FlatItem
import io.github.h3yk0.cryo.ui.components.MonthSelector
import io.github.h3yk0.cryo.ui.components.Segmented
import io.github.h3yk0.cryo.ui.components.groupedRow
import io.github.h3yk0.cryo.ui.screens.DayHeader
import io.github.h3yk0.cryo.ui.screens.SourceChip
import io.github.h3yk0.cryo.ui.screens.SummaryCell
import io.github.h3yk0.cryo.ui.screens.TxFilter
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlin.math.roundToInt

/*
 * RF-GUI-09 (2.0, LA5): as telas das demonstrações, montadas com as mesmas peças das telas de verdade (o cabeçalho do
 * Início, os atalhos, o campo de frase, a barra de baixo, as linhas do Extrato) e os dados da demonstração. Cada peça que
 * a câmera ou o dedo seguem ganha um nome (`anchor`). Nada aqui navega, grava ou recebe toques.
 */

/**
 * Quanto uma folha está aberta no instante [t] (de 0 a 1): sobe de [openA] a [openB], fica aberta e desce de [closeA] a
 * [closeB] (sem esses dois, fica aberta até o fim).
 */
fun sheetAt(t: Int, openA: Int, openB: Int, closeA: Int = Int.MAX_VALUE, closeB: Int = Int.MAX_VALUE): Float = when {
    t < openA -> 0f
    t < openB -> seg(t, openA, openB)
    t < closeA -> 1f
    t < closeB -> 1f - seg(t, closeA, closeB)
    else -> 0f
}

/**
 * Uma tela das abas: o conteúdo em cima e a barra de baixo do app (as quatro abas e o botão do meio, Voz ou "+", como a
 * pessoa escolheu), com a aba [pattern] acesa. As abas ficam marcadas como "tab0" a "tab3" e o botão do meio como "mic".
 * O conteúdo fica numa caixa, para as mensagens de baixo (a "snackbar") pousarem logo acima da barra, como no app; as
 * folhas vão em [overlay], por cima de tudo (a barra também), como as de verdade.
 */
@Composable
fun DemoScope.TabScene(
    input: DemoInput,
    pattern: String,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Box(Modifier.weight(1f).fillMaxWidth().clipToBounds(), content = content)
            // Uma barra nova a cada aba: a marca da aba escolhida já nasce no lugar (a animação dela andaria num relógio
            // só dela, e a mesma hora da demonstração tem de dar sempre o mesmo quadro).
            key(pattern) {
                VoiceTabBar(
                    pattern, navigator = null, onListen = NoOp, onType = NoOp, writes = input.settings.barWrites,
                    tabModifier = { Modifier.anchor("tab$it") }, micModifier = Modifier.anchor("mic"),
                )
            }
        }
        overlay()
    }
}

/**
 * Uma tela de cadastro do app (o Novo lançamento e as do `EditorScaffold`): a barra de cima com o Voltar, o [title] e os
 * botões dela ([actions], como a lixeira do Editar lançamento), o conteúdo com as margens de sempre (rolado na fração
 * [scroll]) e, embaixo, o problema que impede salvar ([problem], em vermelho, como no Novo lançamento) e o botão de salvar
 * ("save"). As folhas e as janelas vão em [overlay], por cima de tudo.
 */
@Composable
fun DemoScope.EditorScene(
    title: String,
    saveLabel: String = Res.s(R.string.wallet_salvar),
    canSave: Boolean = true,
    problem: String? = null,
    scroll: Float = 0f,
    actions: @Composable RowScope.() -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            CryoTopBar(title, onBack = NoOp, actions = actions)
            ScrolledColumn(scroll, Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), content = content)
            }
            BottomBarSurface {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    if (problem != null) {
                        Text(problem, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                    }
                    CryoButton(onClick = NoOp, enabled = canSave, modifier = Modifier.fillMaxWidth().height(56.dp).anchor("save")) {
                        Icon(Icons.Rounded.Check, null)
                        Spacer(Modifier.width(8.dp))
                        Text(saveLabel)
                    }
                }
            }
        }
        overlay()
    }
}

/**
 * O Início da pessoa, com as peças de verdade: o cabeçalho com o saldo, os atalhos ("sc0", "sc1"...), o campo de frase
 * ("phrase", com a setinha "send") e as últimas movimentações ("recent"). Como na prévia aprovada, sem o cartão do mês e os
 * blocos (o que a lição mostra fica à vista, sem rolar). [phrase] é o texto que está sendo escrito; [focused], o cursor
 * piscando no campo; [extra], o lançamento que a demonstração acabou de "salvar" (ele já está nos dados de [input], que
 * trazem o saldo de depois), marcado como "new" e aceso com [glow] (0 a 1).
 */
@Composable
fun DemoScope.HomeContent(input: DemoInput, phrase: String = "", focused: Boolean = false, extra: Tx? = null, glow: Float = 0f) {
    val l = input.l
    val settings = input.settings
    val sandbox = LocalContainer.current.sandbox
    ScrolledColumn(0f, Modifier.fillMaxSize()) {
        HomeHeader(
            name = settings.userName, subtitle = Dates.longDate(l.today), hideValues = settings.hideValues,
            onToggleHide = NoOp, onProfile = NoOp,
            avatar = { ProfileAvatar(settings, 40.dp, onHeader = true) },
            bell = { InboxBell(0, false, NoOp) },
        ) { BalanceBlock(l, NoOp) }
        // Os mesmos atalhos do Início (o modo compras só com os dados de verdade, como no app).
        Shortcuts(homeShortcuts(l, null, onShopping = if (sandbox) null else NoOp), Modifier.padding(top = 16.dp)) { Modifier.anchor("sc$it") }
        Column(Modifier.fillMaxWidth().padding(start = SectionPadding, end = SectionPadding, top = 12.dp)) {
            QuickEntryFrame(
                sendEnabled = phrase.isNotBlank(), onSend = NoOp,
                modifier = Modifier.anchor("phrase"), sendModifier = Modifier.anchor("send"),
            ) { DemoTypedText(phrase, focused, Res.s(R.string.quick_ex_almoco_25_debito), Modifier.weight(1f)) }
            QuickEntryHint(Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp))
        }
        Spacer(Modifier.height(6.dp))
        RecentSection(input, extra, glow)
        Spacer(Modifier.height(24.dp))
    }
}

/** As últimas movimentações do Início (as mesmas linhas, as mesmas 4), com o lançamento novo [extra] aceso com [glow]. */
@Composable
private fun DemoScope.RecentSection(input: DemoInput, extra: Tx?, glow: Float) {
    val l = input.l
    val rows = l.s.txs.filter { !it.date.isAfter(l.today) }.take(4)
    CryoSection(Res.s(R.string.home_recent), onClick = NoOp, headerOnly = true, modifier = Modifier.anchor("recent")) {
        if (rows.isEmpty()) {
            InfoCard(Icons.Rounded.AutoAwesome, Res.s(R.string.home_empty_hint), tint = MaterialTheme.colorScheme.primary)
        }
        rows.forEachIndexed { i, tx ->
            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            val isNew = extra != null && tx.id == extra.id
            Box(
                if (isNew) Modifier.anchor("new").background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = glow.coerceIn(0f, 1f)), MaterialTheme.shapes.medium)
                else Modifier,
            ) { TxRow(tx, l, onClick = NoOp, modifier = Modifier.padding(horizontal = 0.dp)) }
        }
    }
}

/**
 * O campo de escrever de uma cena: o texto sendo "digitado" ([text]), o cursor quando [focused] e o exemplo cinza quando
 * vazio ([placeholder]), com o tamanho e a letra do campo de verdade. Como num campo de verdade, quando o texto passa da
 * largura o fim continua à vista e o começo some pela borda (em árabe e hebraico, pela outra).
 */
@Composable
internal fun DemoTypedText(text: String, focused: Boolean, placeholder: String, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.bodyLarge
    val caret = MaterialTheme.colorScheme.primary
    Box(modifier.heightIn(min = 56.dp).padding(horizontal = 16.dp).clipToBounds(), contentAlignment = Alignment.CenterStart) {
        if (text.isEmpty()) {
            Text(placeholder, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Layout(content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (text.isNotEmpty()) Text(text, style = style, maxLines = 1, softWrap = false)
                if (focused) Box(Modifier.padding(start = 1.dp).size(2.dp, 22.dp).background(caret))
            }
        }) { ms, c ->
            val p = ms.first().measure(Constraints(maxHeight = c.maxHeight))
            val w = if (c.hasBoundedWidth) c.maxWidth else p.width
            // placeRelative espelha em árabe e hebraico: lá o começo fica à direita e o fim (o que passa) à esquerda.
            layout(w, p.height) { p.placeRelative(if (p.width > w) w - p.width else 0, 0) }
        }
    }
}

/**
 * A mensagem de baixo (a "snackbar" do app), aparecendo enquanto [p] vai de 0 a 1; [action] é o botão dela
 * ("Desfazer"). Ela surge no lugar, crescendo de 80% e acendendo, e some do mesmo jeito, como a do Material no app
 * (o SnackbarHost não desliza a mensagem); assim o dedo e o anel de um toque no "Desfazer" ficam onde ela estava.
 * [modifier] marca a mensagem e [actionModifier], o botão (para a câmera e o dedo).
 */
@Composable
fun BoxScope.DemoSnackbar(
    text: String, p: Float, action: String? = null, modifier: Modifier = Modifier, actionModifier: Modifier = Modifier,
) {
    if (p <= 0f) return
    // A mensagem é uma camada por cima da tela (o que ela cobre não leva mais o anel do toque).
    DemoLayer {
        Snackbar(
            action = action?.let { a ->
                {
                    TextButton(
                        onClick = NoOp, colors = ButtonDefaults.textButtonColors(contentColor = SnackbarDefaults.actionColor),
                        modifier = actionModifier,
                    ) { Text(a) }
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
                .graphicsLayer {
                    val q = p.coerceIn(0f, 1f)
                    alpha = q
                    scaleX = .8f + .2f * q
                    scaleY = .8f + .2f * q
                }
                .then(modifier).demoCover(),
        ) { Text(text) }
    }
}

/** A altura da mensagem de baixo com a margem dela: o quanto o botão "Lançar" sobe quando ela aparece (ERR-046). */
internal val DemoSnackLift = 72.dp

/**
 * A troca de tela do app (DS-MOV-01): a tela nova [to] entra pelo lado (a da frente; em árabe e hebraico, a outra) e a
 * antiga [from] recua um pouco, apagando. [p] vai de 0 (só a antiga) a 1 (só a nova). Com [back] (o Voltar, ou o "Salvar"
 * que fecha a tela), o contrário: a tela de cima sai pelo lado e a de baixo volta do recuo.
 */
@Composable
fun ScreenSwap(p: Float, from: @Composable () -> Unit, to: @Composable () -> Unit, back: Boolean = false) {
    val dir = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val q = p.coerceIn(0f, 1f)
    Box(Modifier.fillMaxSize()) {
        if (back) {
            // A de baixo (a nova) primeiro, para a de cima sair por cima dela.
            if (q > 0f) {
                Box(Modifier.fillMaxSize().graphicsLayer { translationX = -.3f * (1f - q) * size.width * dir; alpha = .5f + .5f * q }) { to() }
            }
            if (q < 1f) {
                Box(Modifier.fillMaxSize().graphicsLayer { translationX = q * size.width * dir }) { from() }
            }
            return@Box
        }
        if (q < 1f) {
            Box(Modifier.fillMaxSize().graphicsLayer { translationX = -.3f * q * size.width * dir; alpha = 1f - .5f * q }) { from() }
        }
        if (q > 0f) {
            Box(Modifier.fillMaxSize().graphicsLayer { translationX = (1f - q) * size.width * dir }) { to() }
        }
    }
}

/**
 * A troca entre duas abas (DS-MOV-03, o "fade through" do app): a aba de antes [from] apaga na primeira metade e a nova
 * [to] aparece na segunda, crescendo um pouco. [p] vai de 0 (só a de antes) a 1 (só a nova).
 */
@Composable
fun TabFade(p: Float, from: @Composable () -> Unit, to: @Composable () -> Unit) {
    val q = p.coerceIn(0f, 1f)
    Box(Modifier.fillMaxSize()) {
        if (q < .5f) Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - q * 2 }) { from() }
        if (q >= .5f) {
            val r = (q - .5f) * 2
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = r; scaleX = .92f + .08f * r; scaleY = .92f + .08f * r }) { to() }
        }
    }
}

/* ============================================ o Extrato ============================================ */

/** O item que a [FocusColumn] traz para a vista (marcado com `Modifier.layoutId(DemoFocus)`). */
internal object DemoFocus

/** O segundo item que a [FocusColumn] traz para a vista, depois do primeiro (marcado com `Modifier.layoutId(DemoFocusNext)`). */
internal object DemoFocusNext

/**
 * Uma coluna que mostra só o que cabe e rola, na fração [focus], até o item marcado com `Modifier.layoutId(DemoFocus)`:
 * 0 = o começo; 1 = o item à vista (quando ele começa para baixo do meio, sobe até um terço da altura). Depois, na
 * fração [next], segue do primeiro até o item marcado com `Modifier.layoutId(DemoFocusNext)`, do mesmo jeito (para
 * cima ou para baixo). Como a [ScrolledColumn], mede e posiciona na mesma passada: o mesmo instante dá sempre o mesmo
 * quadro. A conta usa o alto do item, e não a altura dele: a linha que fecha ou abre ([Reveal]) não mexe na rolagem.
 *
 * Com [minimal], rola só o que falta para o item aparecer inteiro, com uma folga embaixo (o item que já está à vista
 * fica onde está: o que vem antes dele, como o seletor do mês da fatura, continua na tela). Aí a conta usa também a
 * altura do item.
 *
 * Com [part], o ponto pode ser uma parte no fundo de uma peça (uma categoria da grade de verdade, marcada com
 * [demoFocusPart]): as linhas de alinhamento dela sobem pelas peças até aqui, com o alto e o pé da parte.
 */
@Composable
internal fun FocusColumn(
    focus: Float, modifier: Modifier = Modifier, next: Float = 0f, minimal: Boolean = false, part: Boolean = false,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier) { measurables, constraints ->
        val inner = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        val placeables = measurables.map { it.measure(inner) }
        val contentH = placeables.sumOf { it.height }
        val w = placeables.maxOfOrNull { it.width }?.coerceIn(constraints.minWidth, constraints.maxWidth) ?: constraints.minWidth
        val h = contentH.coerceIn(constraints.minHeight, constraints.maxHeight)
        var top = -1
        var topNext = -1
        var size = 0
        var sizeNext = 0
        var y = 0
        measurables.forEachIndexed { i, m ->
            if (top < 0 && m.layoutId == DemoFocus) { top = y; size = placeables[i].height }
            if (top < 0 && part) {
                // A parte marcada no fundo de uma peça ([demoFocusPart]): as linhas dela sobem até aqui.
                val a = placeables[i][DemoFocusTop]
                if (a != AlignmentLine.Unspecified) {
                    top = y + a
                    size = (placeables[i][DemoFocusBottom].takeIf { it != AlignmentLine.Unspecified } ?: a) - a
                }
            }
            if (topNext < 0 && m.layoutId == DemoFocusNext) { topNext = y; sizeNext = placeables[i].height }
            y += placeables[i].height
        }
        val maxShift = (contentH - h).coerceAtLeast(0)
        val margin = 16.dp.roundToPx()
        // Quanto rolar para o item que começa em [at] (com a altura [height]) ficar à vista (sem marca, nada).
        fun most(at: Int, height: Int) = when {
            at < 0 -> 0
            minimal -> (at + height + margin - h).coerceIn(0, maxShift)
            at > h / 2 -> (at - h / 3).coerceIn(0, maxShift)
            else -> 0
        }
        val first = most(top, size) * focus.coerceIn(0f, 1f)
        val shift = (if (topNext < 0) first else lerp(first, most(topNext, sizeNext).toFloat(), next.coerceIn(0f, 1f))).roundToInt()
        layout(w, h) {
            var yy = -shift
            placeables.forEach { it.placeRelative(0, yy); yy += it.height }
        }
    }
}

/** O alto e o pé da parte marcada com [demoFocusPart], como a [FocusColumn] com `part` os lê. */
internal val DemoFocusTop = HorizontalAlignmentLine(::min)
internal val DemoFocusBottom = HorizontalAlignmentLine(::max)

/**
 * Marca esta parte de uma peça como o ponto da [FocusColumn] (com `part`): as duas linhas de alinhamento passam pelas
 * peças de cima (como a linha de base de um texto), em qualquer língua e tamanho de letra.
 */
internal fun Modifier.demoFocusPart(): Modifier = this.layout { m, c ->
    val p = m.measure(c)
    layout(p.width, p.height, mapOf(DemoFocusTop to 0, DemoFocusBottom to p.height)) { p.placeRelative(0, 0) }
}

/**
 * As marcas da cena com a parte [name] de uma peça de verdade (marcada lá com `demoMark`) como o ponto da
 * [FocusColumn] (com `part`): para rolar até uma categoria da grade, que é uma peça só.
 */
@Composable
internal fun FocusPart(name: String?, content: @Composable () -> Unit) {
    val base = LocalDemoMarks.current
    if (name == null || base == null) { content(); return }
    val marks = remember(base, name) { DemoMarks { n -> if (n == name) base.mark(n).demoFocusPart() else base.mark(n) } }
    CompositionLocalProvider(LocalDemoMarks provides marks, content = content)
}

/**
 * O mesmo que o [Reveal], como modificador (para uma linha que a peça de verdade desenha, como as das "Categorias
 * sugeridas"): só a fração [shown] da altura, de cima para baixo e apagando junto.
 */
internal fun Modifier.revealed(shown: Float): Modifier {
    val f = shown.coerceIn(0f, 1f)
    return this.clipToBounds().graphicsLayer { alpha = f }.layout { m, c ->
        val p = m.measure(c.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        layout(p.width, (p.height * f).roundToInt()) { p.placeRelative(0, 0) }
    }
}

/**
 * Mostra a fração [shown] da altura de [content], de cima para baixo e apagando junto: a linha que sai da lista ou volta
 * para ela, como os itens do Extrato de verdade (DS-MOV-07). Com 0 não ocupa espaço, mas continua na cena.
 */
@Composable
private fun Reveal(shown: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val f = shown.coerceIn(0f, 1f)
    Layout(content, modifier.clipToBounds().graphicsLayer { alpha = f }) { ms, c ->
        val p = ms.first().measure(c.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        layout(p.width, (p.height * f).roundToInt()) { p.placeRelative(0, 0) }
    }
}

/**
 * O Extrato da pessoa (a aba), com as peças de verdade: a barra de cima com a busca, o seletor do mês, o resumo do mês
 * (entrou, saiu e o resultado), Lista | Calendário, os filtros e os lançamentos do mês por dia, do mais novo para o mais
 * antigo, com o botão "Lançar" no canto, como no app.
 *
 * A linha de [target] (ela tem de estar nos dados de [input]) fica marcada como "row" e acesa com [glow] (0 a 1). Com
 * [deleted], a cena a apagou: ela sai das contas (o resumo do mês e o total do dia) e fecha conforme [shown] vai a 0; ao
 * desfazer, volta para as contas e abre de novo conforme [shown] vai a 1 (DS-MOV-07). [focus] rola a lista até ela
 * ([FocusColumn]); [lift] (de 0 a 1) sobe o "Lançar" para cima da mensagem de baixo, como no app (ERR-046).
 */
@Composable
fun DemoScope.ExtratoContent(
    input: DemoInput, target: Tx? = null, glow: Float = 0f, deleted: Boolean = false, shown: Float = 1f,
    focus: Float = 0f, lift: Float = 0f,
) {
    val l = input.l
    val ym = l.today.ym()
    val txs = l.monthTxs(ym)
    val gone = if (deleted) target?.id else null
    // O resumo do mês sem a linha apagada (ele é a soma das entradas e das saídas do mês, como o `monthSummary`).
    val month = l.monthSummary(ym)
    val summary = AccountStatement.Summary(
        month.income - txs.filter { it.id == gone && it.type == TxType.INCOME }.sumOf { it.amount },
        month.expense - txs.filter { it.id == gone && it.type == TxType.EXPENSE }.sumOf { it.amount },
    )
    val tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = glow.coerceIn(0f, 1f))
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            CryoTopBar(
                Res.s(R.string.tab_transactions),
                actions = { IconButton(onClick = NoOp) { Icon(Icons.Rounded.Search, Res.s(R.string.txs_buscar)) } },
            )
            FocusColumn(focus, Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                MonthSelector(Dates.monthYear(ym, l.today), onPrev = NoOp, onNext = NoOp, modifier = Modifier.padding(horizontal = 8.dp))
                FlatItem(Modifier.padding(horizontal = 16.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        SummaryCell(Res.s(R.string.month_in), summary.income, CryoTheme.colors.income, Modifier.weight(1f))
                        SummaryCell(Res.s(R.string.month_out), summary.expense, CryoTheme.colors.expense, Modifier.weight(1f))
                        SummaryCell(
                            Res.s(R.string.txs_resultado), summary.result,
                            if (summary.result >= 0) CryoTheme.colors.income else CryoTheme.colors.expense, Modifier.weight(1f), signed = true,
                        )
                    }
                }
                Segmented(
                    listOf(0 to Res.s(R.string.txs_lista), 1 to Res.s(R.string.txs_calendario)), 0, {},
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SourceChip(null, l, onOpen = NoOp, onClear = NoOp)
                    TxFilter.entries.forEach { f -> FilterChip(selected = f == TxFilter.ALL, onClick = NoOp, label = { Text(f.label) }) }
                    FilterChip(
                        selected = false, onClick = NoOp, label = { Text(Res.s(R.string.txs_previstas)) },
                        leadingIcon = { Icon(Icons.Rounded.EventRepeat, null, Modifier.size(18.dp)) },
                    )
                }
                txs.groupBy { it.date }.toSortedMap(compareByDescending { it }).forEach { (date, list) ->
                    // As que continuam: com a linha apagada, as vizinhas já tomam o lugar dela (os cantos do grupo). Sozinha no
                    // dia, ela leva o título do dia junto, ao sair e ao voltar.
                    val rest = list.filter { it.id != gone }
                    if (list.all { it.id == target?.id }) Reveal(shown) { DayHeader(date, list, l) } else DayHeader(date, rest, l)
                    list.forEachIndexed { i, t ->
                        if (t.id == target?.id) {
                            // A marca na linha que aparece (a margem dos lados por fora dela): o contorno abraça a linha.
                            Reveal(shown, Modifier.layoutId(DemoFocus)) {
                                TxRow(
                                    t, l, onClick = NoOp,
                                    modifier = Modifier.padding(horizontal = Depth.Margin).anchor("row")
                                        .groupedRow(i, list.size, tint, margin = 0.dp),
                                )
                            }
                        } else {
                            TxRow(t, l, onClick = NoOp, modifier = Modifier.groupedRow(rest.indexOf(t), rest.size))
                        }
                    }
                }
                Spacer(Modifier.height(96.dp))
            }
        }
        ExtendedFloatingActionButton(
            onClick = NoOp, icon = { Icon(Icons.Rounded.Add, null) }, text = { Text(Res.s(R.string.home_shortcut_new)) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).padding(bottom = DemoSnackLift * lift.coerceIn(0f, 1f)),
        )
    }
}

/**
 * Uma janela de confirmação do app (o `AlertDialog` do Material, como o "Apagar lançamento?"), desenhada na cena com as
 * mesmas medidas e cores: enquanto [p] vai de 0 a 1, o fundo escurece e a janela aparece no meio, crescendo um pouco,
 * como a de verdade. A janela fica marcada como "dialog"; o botão de confirmar ([confirm]), como "dlg_ok", e o outro
 * ([dismiss]), como "dlg_cancel".
 */
@Composable
fun DemoScope.DemoDialog(p: Float, title: String, text: String, confirm: String, dismiss: String) {
    if (p <= 0f) return
    val q = p.coerceIn(0f, 1f)
    // A janela é uma camada por cima da tela (o que ela cobre não leva mais o anel do toque). O fundo escurece como o das
    // janelas do Android: 60% de preto, nos dois temas.
    DemoLayer {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .6f * q)), contentAlignment = Alignment.Center) {
            Surface(
                shape = AlertDialogDefaults.shape, color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
                modifier = Modifier.padding(horizontal = 16.dp).sizeIn(minWidth = 280.dp, maxWidth = 560.dp)
                    .graphicsLayer { alpha = q; scaleX = .9f + .1f * q; scaleY = .9f + .1f * q }
                    .anchor("dialog").demoCover(),
            ) {
                Column(Modifier.padding(24.dp)) {
                    Text(
                        title, style = MaterialTheme.typography.headlineSmall, color = AlertDialogDefaults.titleContentColor,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    Text(
                        text, style = MaterialTheme.typography.bodyMedium, color = AlertDialogDefaults.textContentColor,
                        modifier = Modifier.padding(bottom = 24.dp),
                    )
                    Row(Modifier.align(Alignment.End), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = NoOp, modifier = Modifier.anchor("dlg_cancel")) { Text(dismiss) }
                        TextButton(onClick = NoOp, modifier = Modifier.anchor("dlg_ok")) { Text(confirm) }
                    }
                }
            }
        }
    }
}
