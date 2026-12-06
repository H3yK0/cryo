// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.AppLocale
import io.github.h3yk0.cryo.domain.Calculator
import io.github.h3yk0.cryo.domain.Calculator.Key
import io.github.h3yk0.cryo.domain.Calculator.Op
import io.github.h3yk0.cryo.domain.Calculator.Problem
import io.github.h3yk0.cryo.domain.Money

/**
 * RF-CAL-01..04 (2.0, LA2): a calculadora do campo de valor. Uma folha com o teclado de calculadora do próprio Cryo (o
 * teclado numérico do celular não tem os sinais de conta); em cima a conta digitada e o resultado ao vivo; "Usar R$ X" põe
 * o valor no campo e fecha. Voltar fecha sem mudar nada. As regras da conta ficam em `Calculator` (domain), sem Android.
 *
 * [start]: o valor que já estava no campo (a conta começa com ele). [label]: o nome do campo, para a pessoa saber para
 * onde o resultado vai (o lançamento com o preço e o preço à vista, por exemplo, tem dois campos de valor).
 */
@Composable
fun CalculatorSheet(start: Long, label: String, onUse: (Long) -> Unit, onDismiss: () -> Unit) {
    // O texto da conta sobrevive a girar o celular (como os outros campos das folhas, ERR-087).
    var expr by rememberSaveable { mutableStateOf(Calculator.start(start)) }
    val haptics = rememberHaptics()
    CryoSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            CalculatorContent(
                expr, label,
                onKey = { key ->
                    haptics.tap()
                    expr = Calculator.press(expr, key)
                },
                onUse = onUse,
            )
        }
    }
}

/**
 * O que a folha da calculadora mostra para a conta [expr]: o título, o campo de destino, a conta com o resultado, o
 * teclado e o "Usar". As demonstrações do "Aprender o Cryo" (RF-GUI-09) desenham o mesmo conteúdo com a conta de cada
 * instante; as teclas, a conta e o "Usar" ficam marcados para o dedo (`demoMark`, que fora de uma cena não faz nada).
 */
@Composable
internal fun CalculatorContent(expr: String, label: String, onKey: (Key) -> Unit, onUse: (Long) -> Unit) {
    val result = remember(expr, AppLocale.signature) { Calculator.evaluate(expr) }
    Text(stringResource(R.string.calc_title), style = MaterialTheme.typography.titleLarge)
    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(12.dp))
    Box(Modifier.demoMark("calc_display")) { CalcDisplay(expr, result) }
    val problem = result.problem?.takeIf { it != Problem.EMPTY }
    if (problem != null) {
        Text(
            stringResource(problemText(problem)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(top = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
    Spacer(Modifier.height(14.dp))
    CalcKeypad(onKey)
    Spacer(Modifier.height(16.dp))
    val cents = result.cents
    CryoButton(
        onClick = { if (result.usable && cents != null) onUse(cents) },
        enabled = result.usable,
        modifier = Modifier.fillMaxWidth().height(56.dp).demoMark("calc_use"),
    ) {
        // A largura toda do botão: medido só pelo tamanho do texto, o valor em árabe (com as marcas de direção que
        // vêm junto com a moeda) era cortado com reticências mesmo cabendo.
        Text(
            if (result.usable && cents != null) stringResource(R.string.calc_use, Money.format(cents))
            else stringResource(R.string.calc_use_none),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** O nome da marca de cada tecla nas demonstrações ("calc_3", "calc_point", "calc_plus"...). */
internal fun calcMark(key: Key): String = when (key) {
    is Key.Digit -> "calc_${key.d}"
    Key.Point -> "calc_point"
    is Key.Sign -> "calc_" + key.op.name.lowercase()
    Key.Percent -> "calc_percent"
    Key.Delete -> "calc_delete"
    Key.Clear -> "calc_clear"
}

private fun problemText(p: Problem): Int = when (p) {
    Problem.NEGATIVE -> R.string.calc_problem_negative
    Problem.ZERO -> R.string.calc_problem_zero
    Problem.DIVIDE_BY_ZERO -> R.string.calc_problem_divide
    Problem.TOO_BIG -> R.string.calc_problem_too_big
    Problem.EMPTY -> R.string.calc_expr_empty
}

/** O nome de cada sinal para o leitor de tela (RF-CAL-04): "32,50 mais 18,90". */
@Composable
private fun opName(op: Op): String = stringResource(
    when (op) {
        Op.PLUS -> R.string.calc_key_plus
        Op.MINUS -> R.string.calc_key_minus
        Op.TIMES -> R.string.calc_key_times
        Op.DIVIDE -> R.string.calc_key_divide
    },
)

/**
 * A tela da calculadora: a conta e, embaixo, o resultado. A conta corre sempre da esquerda para a direita, também em árabe
 * e hebraico, como nas calculadoras desses países (RF-CAL-04); quando ela não cabe, diminui e depois mostra o fim (o que
 * está sendo digitado). O leitor de tela lê a conta com o nome dos sinais e avisa o resultado quando ele muda.
 */
@Composable
private fun CalcDisplay(expr: String, result: Calculator.Result) {
    val names = Op.entries.associateWith { opName(it) }
    val percentName = stringResource(R.string.calc_key_percent)
    val spoken = if (expr.isEmpty()) stringResource(R.string.calc_expr_empty)
    else Calculator.parts(expr).joinToString(" ") { p ->
        when (p) {
            is Calculator.Part.Number -> Calculator.formatNumber(p.text) + if (p.percent) " $percentName" else ""
            is Calculator.Part.Sign -> names.getValue(p.op)
        }
    }
    val shown = if (expr.isEmpty()) "0" else Calculator.display(expr)
    val cents = result.cents
    val resultText = when {
        // O menos de verdade, como no resto do app (TXT-07).
        cents != null -> if (cents < 0) Money.signed(cents) else Money.format(cents)
        result.problem == Problem.EMPTY -> Money.format(0)
        else -> "—"
    }
    val resultColor = when (result.problem) {
        null -> MaterialTheme.colorScheme.onSurface
        Problem.EMPTY -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.error
    }
    val resultA11y = stringResource(R.string.calc_result_a11y, resultText)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.End,
        ) {
            val exprStyle = MaterialTheme.typography.headlineSmall
            BasicText(
                shown,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = spoken },
                style = exprStyle.merge(
                    TextStyle(
                        color = if (expr.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        textDirection = TextDirection.Ltr,
                    ),
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.StartEllipsis,
                autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = exprStyle.fontSize, stepSize = 1.sp),
            )
            Spacer(Modifier.height(4.dp))
            val resultStyle = MaterialTheme.typography.headlineLarge
            BasicText(
                resultText,
                modifier = Modifier.fillMaxWidth().semantics {
                    contentDescription = resultA11y
                    liveRegion = LiveRegionMode.Polite
                },
                style = resultStyle.merge(TextStyle(color = resultColor, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)),
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = resultStyle.fontSize, stepSize = 0.5.sp),
            )
        }
    }
}

private enum class KeyKind { DIGIT, OP, CLEAR }

/**
 * O teclado (RF-CAL-02), como o teclado numérico de um computador: os números, a vírgula, os quatro sinais, a
 * porcentagem, apagar e limpar, com o "+" alto do lado do 1 ao 6. Sempre da esquerda para a direita (RF-CAL-04). As teclas
 * têm pelo menos 56 dp de altura e crescem com a fonte grande.
 */
@Composable
private fun CalcKeypad(onKey: (Key) -> Unit) {
    val sep = Calculator.decimalSeparator()
    val sepName = stringResource(if (sep == ',') R.string.calc_key_comma else R.string.calc_key_point)
    val gap = 8.dp
    val density = LocalDensity.current
    val lineHeight = MaterialTheme.typography.titleLarge.lineHeight
    val keyH = with(density) { maxOf(56.dp, lineHeight.toDp() * 1.2f + 12.dp) }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val keyW = (maxWidth - gap * 3) / 4
            @Composable
            fun digit(d: Int, w: Dp = keyW) = CalcKey(d.toString(), null, KeyKind.DIGIT, w, keyH, mark = Key.Digit(d)) { onKey(Key.Digit(d)) }

            @Composable
            fun op(o: Op, h: Dp = keyH) = CalcKey(Calculator.symbol(o), opName(o), KeyKind.OP, keyW, h, mark = Key.Sign(o)) { onKey(Key.Sign(o)) }
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    CalcKey("C", stringResource(R.string.calc_key_clear), KeyKind.CLEAR, keyW, keyH, mark = Key.Clear) { onKey(Key.Clear) }
                    CalcKey("%", stringResource(R.string.calc_key_percent), KeyKind.OP, keyW, keyH, mark = Key.Percent) { onKey(Key.Percent) }
                    op(Op.DIVIDE)
                    op(Op.TIMES)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    digit(7); digit(8); digit(9); op(Op.MINUS)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) { digit(4); digit(5); digit(6) }
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) { digit(1); digit(2); digit(3) }
                    }
                    op(Op.PLUS, h = keyH * 2 + gap)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    digit(0, w = keyW * 2 + gap)
                    CalcKey(sep.toString(), sepName, KeyKind.DIGIT, keyW, keyH, mark = Key.Point) { onKey(Key.Point) }
                    CalcKey("", stringResource(R.string.calc_key_delete), KeyKind.CLEAR, keyW, keyH, Icons.AutoMirrored.Rounded.Backspace, mark = Key.Delete) {
                        onKey(Key.Delete)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    a11y: String?,
    kind: KeyKind,
    width: Dp,
    height: Dp,
    icon: ImageVector? = null,
    mark: Key? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val scheme = MaterialTheme.colorScheme
    val (bg: Color, fg: Color) = when (kind) {
        KeyKind.DIGIT -> scheme.surfaceContainerHighest to scheme.onSurface
        KeyKind.OP -> scheme.secondaryContainer to scheme.onSecondaryContainer
        KeyKind.CLEAR -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    }
    val shape = RoundedCornerShape(18.dp)
    Box(
        Modifier
            .size(width, height)
            .then(if (mark != null) Modifier.demoMark(calcMark(mark)) else Modifier)
            .pressScale(interaction, 0.94f)
            .clip(shape)
            .background(bg)
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), role = Role.Button, onClick = onClick)
            .then(if (a11y != null) Modifier.semantics { contentDescription = a11y } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = fg)
        else Text(label, style = MaterialTheme.typography.titleLarge, color = fg, maxLines = 1)
    }
}
