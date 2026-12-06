// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.foundation.background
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
 * Uma tela de cadastro do app (o Novo lançamento e as do `EditorScaffold`): a barra de cima com o Voltar e o [title], o
 * conteúdo com as margens de sempre (rolado na fração [scroll]) e, embaixo, o problema que impede salvar ([problem], em
 * vermelho, como no Novo lançamento) e o botão de salvar ("save"). As folhas vão em [overlay], por cima de tudo.
 */
@Composable
fun DemoScope.EditorScene(
    title: String,
    saveLabel: String = Res.s(R.string.wallet_salvar),
    canSave: Boolean = true,
    problem: String? = null,
    scroll: Float = 0f,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            CryoTopBar(title, onBack = NoOp)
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
 * A mensagem de baixo (a "snackbar" do app), subindo enquanto [p] vai de 0 a 1; [action] é o botão dela ("Desfazer").
 */
@Composable
fun BoxScope.DemoSnackbar(text: String, p: Float, action: String? = null) {
    if (p <= 0f) return
    Snackbar(
        action = action?.let { a ->
            { TextButton(onClick = NoOp, colors = ButtonDefaults.textButtonColors(contentColor = SnackbarDefaults.actionColor)) { Text(a) } }
        },
        modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
            .graphicsLayer { translationY = (1f - p.coerceIn(0f, 1f)) * 140.dp.toPx(); alpha = p.coerceIn(0f, 1f) },
    ) { Text(text) }
}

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
