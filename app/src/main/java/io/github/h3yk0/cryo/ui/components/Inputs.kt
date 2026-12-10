// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerFormatter
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.GuideCount
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.AppLocale
import io.github.h3yk0.cryo.domain.Money
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/* ============================== Valor (R$) ============================== */

/**
 * Quanto vale cada dígito digitado, em centésimos: 1 com centavos (1 → 0,01), 100 em moedas sem centavos (1 → ¥1),
 * já que guardamos sempre centésimos da unidade (DAD-01, RF-MOE-05).
 */
internal fun digitScale(): Long = when (AppLocale.fractionDigits) {
    0 -> 100L
    1 -> 10L
    else -> 1L
}

private class MoneyTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val cents = (text.text.toLongOrNull() ?: 0L) * digitScale()
        val out = Money.format(cents)
        return TransformedText(
            AnnotatedString(out),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int) = out.length
                override fun transformedToOriginal(offset: Int) = text.length
            },
        )
    }
}

/**
 * Campo de valor no estilo "caixa eletrônico": você digita só números e os centavos se ajustam sozinhos
 * (1 → R$ 0,01; 1250 → R$ 12,50; no iene, 1250 → ¥1,250). Teclado numérico grande, sem vírgulas para errar.
 */
@Composable
fun AmountField(
    cents: Long,
    onChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.amount_label),
    color: Color = MaterialTheme.colorScheme.onSurface,
    autoFocus: Boolean = false,
    onDone: (() -> Unit)? = null,
    calculatorModifier: Modifier = Modifier,
    /**
     * RF-GUI-10: só nas demonstrações, com "Esconder valores": a cena é um filme (ninguém digita ali), então o campo
     * mostra o valor escondido, como o `MoneyText`, e nunca um valor da pessoa. Nas telas, o campo sempre mostra o que
     * a pessoa digita.
     */
    hidden: Boolean = false,
) {
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    // RF-GUI-12: abrir a calculadora conta para a lição dela (fora do app e nas demonstrações, não conta nada).
    val guideCount = LocalGuideCount.current
    val a11y = stringResource(R.string.amount_a11y, label, Money.format(cents))
    val scale = digitScale()
    val digits = if (cents == 0L) "" else (cents / scale).toString()
    // RF-CAL-01: a calculadora é um caminho a mais; o campo continua o caixa eletrônico de sempre.
    var calculator by rememberSaveable { mutableStateOf(false) }
    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    focus.requestFocus(); keyboard?.show()
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // O nome do campo afastado das duas bordas por igual: fica no centro e nunca passa por baixo do botão.
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 28.dp),
            )
            Spacer(Modifier.height(4.dp))
            if (hidden) {
                // A mesma letra e a mesma altura do campo; o leitor de tela diz "Valor escondido" (ACS-04).
                val said = stringResource(R.string.common_valor_escondido)
                Text(
                    Money.HIDDEN, style = MaterialTheme.typography.displaySmall.copy(color = color, textAlign = TextAlign.Center),
                    maxLines = 1, modifier = Modifier.fillMaxWidth().semantics { contentDescription = said },
                )
            } else BasicTextField(
                value = TextFieldValue(digits, TextRange(digits.length)),
                onValueChange = { v ->
                    val d = v.text.filter(Char::isDigit).trimStart('0').take(12)
                    onChange((d.toLongOrNull() ?: 0L) * scale)
                },
                textStyle = MaterialTheme.typography.displaySmall.copy(color = color, textAlign = TextAlign.Center),
                visualTransformation = MoneyTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { keyboard?.hide(); onDone?.invoke() }),
                singleLine = true,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus)
                    .semantics { contentDescription = a11y },
            )
        }
        IconButton(
            onClick = { keyboard?.hide(); calculator = true; guideCount(GuideCount.CALCULATOR) },
            // [calculatorModifier]: o ponto da lição da calculadora (RF-GUI-12) e a âncora das demonstrações (RF-GUI-09).
            modifier = Modifier.align(Alignment.TopEnd).then(calculatorModifier),
        ) {
            Icon(
                Icons.Rounded.Calculate,
                contentDescription = stringResource(R.string.calc_open),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
    if (calculator) {
        CalculatorSheet(
            start = cents,
            label = label,
            onUse = { onChange(it); calculator = false },
            onDismiss = { calculator = false },
        )
    }
    LaunchedEffect(autoFocus) {
        if (autoFocus) { focus.requestFocus(); keyboard?.show() }
    }
}

/* ============================== Categorias ============================== */

/** Grade de categorias (ícone grande + nome), fácil de tocar e de ler. */
@Composable
fun CategoryGrid(categories: List<Category>, selectedId: Long?, onSelect: (Category) -> Unit, columns: Int = 4) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // largura em pixels inteiros (arredondada para baixo) para caberem exatamente [columns] por linha
        val itemW = with(density) { (constraints.maxWidth / columns).toDp() }
        FlowRow(Modifier.fillMaxWidth()) {
            categories.forEach { c ->
                val sel = c.id == selectedId
                Column(
                    Modifier
                        // RF-GUI-09: cada categoria marcada para o dedo das demonstrações (fora de uma cena, nada).
                        .demoMark("cat${c.id}")
                        .width(itemW)
                        .clip(MaterialTheme.shapes.medium)
                        .selectable(selected = sel, role = Role.RadioButton, onClick = { onSelect(c) })
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (sel) {
                            Box(
                                Modifier.size(52.dp).clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            )
                        }
                        CategoryBadge(c.icon, Color(c.color), size = 44.dp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        c.name, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                        color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/* ============================ Contas e cartões ============================ */

sealed interface Source {
    data class Acc(val id: Long) : Source
    data class Card(val id: Long) : Source
}

/** Escolha de onde sai/entra o dinheiro: contas e (opcionalmente) cartões. */
@Composable
fun SourceChips(
    accounts: List<Account>,
    cards: List<CreditCard>,
    selected: Source?,
    onSelect: (Source) -> Unit,
    balances: Map<Long, Long> = emptyMap(),
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
        accounts.forEach { a ->
            val sel = selected == Source.Acc(a.id)
            FilterChip(
                selected = sel,
                onClick = { onSelect(Source.Acc(a.id)) },
                label = { Text(a.name) },
                leadingIcon = {
                    Icon(if (sel) Icons.Rounded.Check else accountIcon(a.type), null, Modifier.size(18.dp))
                },
                // RF-GUI-09: o dedo das demonstrações acha a conta e o cartão pelo nome (fora delas, nada muda).
                modifier = Modifier.demoMark("acc${a.id}"),
            )
        }
        cards.forEach { c ->
            val sel = selected == Source.Card(c.id)
            FilterChip(
                selected = sel,
                onClick = { onSelect(Source.Card(c.id)) },
                label = { Text(Res.s(R.string.home_card_title, c.name)) },
                leadingIcon = { Icon(if (sel) Icons.Rounded.Check else Icons.Rounded.CreditCard, null, Modifier.size(18.dp)) },
                modifier = Modifier.demoMark("card${c.id}"),
            )
        }
    }
}

@Composable
fun AccountChips(accounts: List<Account>, selectedId: Long?, onSelect: (Long) -> Unit, exclude: Long? = null) {
    SourceChips(
        accounts = accounts.filter { it.id != exclude }, cards = emptyList(),
        selected = selectedId?.let { Source.Acc(it) }, onSelect = { if (it is Source.Acc) onSelect(it.id) },
    )
}

/* ================================= Data ================================= */

private fun LocalDate.toUtcMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.utcMillisToDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@Composable
fun DateChooser(date: LocalDate, today: LocalDate, onChange: (LocalDate) -> Unit, last: LocalDate? = null) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val isToday = date == today
    val isYesterday = date == today.minusDays(1)
    // RF-LAN-10: o último dia usado num lançamento vira um botão (quando não é hoje nem ontem).
    val lastDay = last?.takeIf { it != today && it != today.minusDays(1) }
    val isLast = lastDay != null && date == lastDay
    val other = !isToday && !isYesterday && !isLast
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = isToday, onClick = { onChange(today) }, label = { Text(Res.s(R.string.date_today)) })
        FilterChip(selected = isYesterday, onClick = { onChange(today.minusDays(1)) }, label = { Text(Res.s(R.string.date_yesterday)) })
        if (lastDay != null) {
            FilterChip(selected = isLast, onClick = { onChange(lastDay) }, label = { Text(Res.s(R.string.date_last, Dates.short(lastDay))) })
        }
        FilterChip(
            selected = other,
            onClick = { showPicker = true },
            label = { Text(if (other) Dates.full(date) else Res.s(R.string.input_outra_data)) },
            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp)) },
        )
    }
    if (showPicker) {
        DatePickerDialogField(date, onDismiss = { showPicker = false }, onPick = { onChange(it); showPicker = false })
    }
}

@Composable
fun DatePickerDialogField(initial: LocalDate?, onDismiss: () -> Unit, onPick: (LocalDate) -> Unit) {
    val state = rememberDatePickerState(initialSelectedDateMillis = (initial ?: LocalDate.now()).toUtcMillis())
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.selectedDateMillis?.let { onPick(it.utcMillisToDate()) } ?: onDismiss() }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(Res.s(R.string.wallet_cancelar)) } },
    ) { CryoDatePicker(state) }
}

/**
 * ERR-120: o miolo do calendário do app (a janela do [DatePickerDialogField]; a demonstração das metas desenha o mesmo).
 * É o `DatePicker` do Material com o título (a data escolhida, no alto) que nunca corta a data: o do Material escreve a
 * data numa linha só e corta o que não cabe, sem reticências; em português, "30 de set. de 2027" saía "30 de set. de",
 * sem o ano, em qualquer dia de dois algarismos. Aqui a letra do título diminui só o que precisa para a data inteira
 * caber; o resto (o texto, a cor, as margens e o que o leitor de tela diz) é o próprio título do Material.
 */
@Composable
fun CryoDatePicker(state: DatePickerState) {
    val formatter = remember { DatePickerDefaults.dateFormatter() }
    val colors = DatePickerDefaults.colors()
    DatePicker(
        state = state, dateFormatter = formatter, colors = colors, showModeToggle = true,
        headline = { WholeDateHeadline(state, formatter, colors.headlineContentColor) },
    )
}

/** As margens do título do Material (as dele são internas: começo 24, fim 12, embaixo 12). */
private val HeadlineStart = 24.dp
private val HeadlineEnd = 12.dp
private val HeadlineBottom = 12.dp

/** A menor letra a que o título desce (com a fonte do celular no dobro, a data inteira ainda cabe e se lê). */
private val HeadlineMinSize = 12.sp

/**
 * O título do calendário do Material ([DatePickerDefaults.DatePickerHeadline]) com a letra do tamanho em que a data
 * inteira cabe na largura que ele tem (nunca maior que a do Material). Sem data (nada escolhido, ou a data digitada pela
 * metade), o título do Material como ele é.
 */
@Composable
private fun WholeDateHeadline(state: DatePickerState, formatter: DatePickerFormatter, color: Color) {
    val style = LocalTextStyle.current
    // A data na língua da janela, como o título do Material a escreve.
    val text = formatter.formatDate(state.selectedDateMillis, LocalConfiguration.current.locales[0])
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints {
        val room = with(density) { constraints.maxWidth - HeadlineStart.roundToPx() - HeadlineEnd.roundToPx() }
        val size = remember(text, style, room, density) { fittedSize(text, style, room, measurer) }
        ProvideTextStyle(style.copy(fontSize = size)) {
            DatePickerDefaults.DatePickerHeadline(
                state.selectedDateMillis, state.displayMode, formatter,
                Modifier.padding(start = HeadlineStart, end = HeadlineEnd, bottom = HeadlineBottom), color,
            )
        }
    }
}

/** O maior tamanho de letra, até o do [style], em que [text] cabe numa linha de [room] pixels (de 1 em 1 sp). */
private fun fittedSize(text: String?, style: TextStyle, room: Int, measurer: TextMeasurer): TextUnit {
    var size = style.fontSize
    if (text == null || !size.isSp || room <= 0 || room == Constraints.Infinity) return size
    while (size.value > HeadlineMinSize.value &&
        measurer.measure(text, style.copy(fontSize = size), maxLines = 1, softWrap = false).size.width > room
    ) {
        size = (size.value - 1f).sp
    }
    return size
}

/* ============================ Seletores simples ============================ */

/**
 * Opções lado a lado (escolha única). [itemModifier]: as demonstrações do "Aprender o Cryo" marcam cada opção para o dedo
 * (RF-GUI-09); fora delas, nada muda.
 */
@Composable
fun <T> Segmented(
    options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier,
    itemModifier: (Int) -> Modifier = { Modifier },
) {
    val haptics = rememberHaptics()
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        options.forEachIndexed { i, (value, label) ->
            SegmentedButton(
                selected = value == selected,
                onClick = { if (value != selected) haptics.tick(); onSelect(value) },
                shape = SegmentedButtonDefaults.itemShape(index = i, count = options.size),
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = itemModifier(i),
            )
        }
    }
}

@Composable
fun ColorChooser(selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(
        // As demonstrações do "Aprender o Cryo" (RF-GUI-09) olham as cores juntas ("colors") e tocam numa pelo lugar dela.
        Modifier.demoMark("colors"),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Palette.colors.forEachIndexed { i, c ->
            val sel = c == selected
            Box(
                Modifier
                    .demoMark("color$i")
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(c))
                    .then(if (sel) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                    .selectable(selected = sel, role = Role.RadioButton, onClick = { onSelect(c) })
                    .semantics { contentDescription = Res.s(R.string.input_cor, i + 1) },
                contentAlignment = Alignment.Center,
            ) { if (sel) Icon(Icons.Rounded.Check, null, tint = Color.White) }
        }
    }
}

/** RF-ILU-03: escolher a ilustração da meta (no azulejo da cor escolhida); a escolhida ganha um aro. */
@Composable
fun GoalArtChooser(selected: io.github.h3yk0.cryo.domain.GoalArt, color: Color, onSelect: (io.github.h3yk0.cryo.domain.GoalArt) -> Unit) {
    // A demonstração das metas (RF-GUI-09) olha os desenhos juntos ("goalArts") e toca num pelo nome dele ("art_<chave>").
    FlowRow(Modifier.demoMark("goalArts"), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        io.github.h3yk0.cryo.domain.GoalArt.entries.forEach { a ->
            val sel = a == selected
            val desc = Res.s(R.string.goal_art_desc, Res.s(goalArtName(a)))
            Box(
                Modifier
                    .demoMark("art_${a.key}")
                    .size(52.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .background(if (sel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                    .selectable(selected = sel, role = Role.RadioButton, onClick = { onSelect(a) })
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) { GoalImage(a, color, 44.dp, description = desc) }
        }
    }
}

/** O nome de cada ilustração de meta, para o leitor de tela (ACS-01). */
fun goalArtName(a: io.github.h3yk0.cryo.domain.GoalArt): Int = when (a) {
    io.github.h3yk0.cryo.domain.GoalArt.TARGET -> R.string.art_target
    io.github.h3yk0.cryo.domain.GoalArt.HOUSE -> R.string.art_house
    io.github.h3yk0.cryo.domain.GoalArt.PLANE -> R.string.art_plane
    io.github.h3yk0.cryo.domain.GoalArt.CAR -> R.string.art_car
    io.github.h3yk0.cryo.domain.GoalArt.GRADUATION -> R.string.art_graduation
    io.github.h3yk0.cryo.domain.GoalArt.RING -> R.string.art_ring
    io.github.h3yk0.cryo.domain.GoalArt.SHIELD -> R.string.art_shield
    io.github.h3yk0.cryo.domain.GoalArt.PHONE -> R.string.art_phone
    io.github.h3yk0.cryo.domain.GoalArt.LAPTOP -> R.string.art_laptop
    io.github.h3yk0.cryo.domain.GoalArt.GAME -> R.string.art_game
    io.github.h3yk0.cryo.domain.GoalArt.BEACH -> R.string.art_beach
    io.github.h3yk0.cryo.domain.GoalArt.BABY -> R.string.art_baby
    io.github.h3yk0.cryo.domain.GoalArt.PET -> R.string.art_pet
    io.github.h3yk0.cryo.domain.GoalArt.GUITAR -> R.string.art_guitar
    io.github.h3yk0.cryo.domain.GoalArt.MOTO -> R.string.art_moto
    io.github.h3yk0.cryo.domain.GoalArt.SAVINGS -> R.string.art_savings
    io.github.h3yk0.cryo.domain.GoalArt.GIFT -> R.string.art_gift
    io.github.h3yk0.cryo.domain.GoalArt.CHURCH -> R.string.art_church
    io.github.h3yk0.cryo.domain.GoalArt.GYM -> R.string.art_gym
    io.github.h3yk0.cryo.domain.GoalArt.BOOKS -> R.string.art_books
}

/** Número com botões − e + (dia do mês, parcelas...). */
@Composable
fun Stepper(
    value: Int,
    onChange: (Int) -> Unit,
    range: IntRange,
    label: String,
    modifier: Modifier = Modifier,
    format: (Int) -> String = { it.toString() },
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        FilledTonalIconButton(onClick = { if (value > range.first) onChange(value - 1) }, enabled = value > range.first) {
            Icon(Icons.Rounded.Remove, Res.s(R.string.input_diminuir, label))
        }
        Text(
            format(value), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
            modifier = Modifier.width(72.dp).semantics { stateDescription = format(value) },
        )
        FilledTonalIconButton(onClick = { if (value < range.last) onChange(value + 1) }, enabled = value < range.last) {
            Icon(Icons.Rounded.Add, Res.s(R.string.input_aumentar, label))
        }
    }
}

@Composable
fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, subtitle: String? = null, modifier: Modifier = Modifier) {
    val haptics = rememberHaptics()
    Row(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            // DS-PROF-07: vibra ao ligar e desligar.
            .toggleable(value = checked, role = Role.Switch, onValueChange = { haptics.toggle(it); onChange(it) })
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** Rótulo de campo de formulário. */
@Composable
fun FieldLabel(text: String) {
    Text(
        text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
    )
}

/**
 * RF-GUI-09 (2.0): as cores de um campo de texto "sendo escrito" para as cenas das demonstrações, que não recebem foco
 * de verdade: o contorno e o nome na cor do tema, como no campo com o cursor.
 */
@Composable
internal fun typingColors(): TextFieldColors {
    val primary = MaterialTheme.colorScheme.primary
    return OutlinedTextFieldDefaults.colors(unfocusedBorderColor = primary, unfocusedLabelColor = primary)
}

fun defaultColor(seed: Int) = Palette.pick(seed)

/** Opção de escolha única com título e explicação (botão redondo à esquerda). */
@Composable
fun ChoiceRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
