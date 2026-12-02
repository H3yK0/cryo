// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.AppIcons
import io.github.h3yk0.cryo.ui.components.SwitchRow
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.components.Art
import io.github.h3yk0.cryo.ui.components.ArtImage
import io.github.h3yk0.cryo.ui.components.ChoiceRow
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.depthCard
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import io.github.h3yk0.cryo.ui.theme.CryoThemeFor
import io.github.h3yk0.cryo.ui.theme.Seed
import io.github.h3yk0.cryo.ui.theme.ThemeChoice
import io.github.h3yk0.cryo.ui.theme.ThemeColor
import io.github.h3yk0.cryo.ui.theme.themeChoice

/**
 * RF-TEM-01 (1.8, LA9), TELA-TEMA: a cor do tema. Em cima, como fica no claro e no escuro; embaixo, as 10 cores prontas,
 * as cores do papel de parede (Android 12+) e uma cor livre (o tom e a intensidade). Tocar numa cor já muda o app inteiro;
 * a cor livre muda a prévia enquanto o dedo arrasta e o app quando ele solta.
 */
@Composable
fun ThemeScreen() {
    val c = LocalContainer.current
    val s = LocalSettings.current
    val nav = LocalNav.current
    val choice = s.themeChoice()
    // A posição do seletor da cor livre (a guardada, ou a cor livre de agora) e a cor que o dedo está arrastando.
    var custom by remember(s.themeCustom) { mutableStateOf(ThemeChoice.unpackCustom(s.themeCustom)) }
    var dragging by remember { mutableStateOf<ThemeChoice.Custom?>(null) }
    val shown = dragging ?: choice
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // RF-ICO-03: o ícone acompanha a cor (só nos dados de verdade); o app avisa na hora quando ele vai mudar. Durante a
    // data festiva, com o ícone de época ligado, ele fica o da festa até ela acabar.
    fun warnIcon(to: ThemeChoice) {
        if (c.sandbox) return
        if (s.festiveIcon && io.github.h3yk0.cryo.domain.Festivity.on(java.time.LocalDate.now()) != null) return
        val after = runCatching { AppIcons.forTheme(to, true, AppIcons.plain(ctx)) }.getOrNull() ?: return
        if (after != runCatching { AppIcons.current(ctx) }.getOrNull()) {
            ThemeColor.of(after.key)?.let { c.message(Res.s(R.string.icon_will_change, Res.s(it.label))) }
        }
    }
    fun pick(next: ThemeChoice) {
        if (s.iconFollowsTheme) warnIcon(next)
        c.launch { c.settings.setThemeChoice(next) }
    }
    Scaffold(
        topBar = { CryoTopBar(Res.s(R.string.theme_title), onBack = nav::back) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        ) {
            item(key = "previa") { ThemePreview(shown, s.hideValues) }
            item(key = "prontas_t") { Header(Res.s(R.string.theme_presets)) }
            item(key = "prontas") {
                SettingsGroup {
                    PresetGrid((choice as? ThemeChoice.Preset)?.color) { pick(ThemeChoice.Preset(it)) }
                }
            }
            item(key = "outras") {
                Spacer(Modifier.height(12.dp))
                SettingsGroup {
                    if (Build.VERSION.SDK_INT >= 31) {
                        ChoiceRow(
                            Res.s(R.string.theme_wallpaper), Res.s(R.string.settings_app_combina_com_cores),
                            selected = choice == ThemeChoice.Wallpaper,
                        ) { pick(ThemeChoice.Wallpaper) }
                    } else {
                        Text(
                            Res.s(R.string.theme_wallpaper) + " · " + Res.s(R.string.theme_wallpaper_old),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        )
                    }
                    ChoiceRow(Res.s(R.string.theme_custom), Res.s(R.string.theme_custom_sub), selected = choice is ThemeChoice.Custom) {
                        pick(custom)
                    }
                    if (choice is ThemeChoice.Custom || dragging != null) {
                        CustomPicker(
                            dragging ?: custom,
                            onChange = { dragging = it },
                            onDone = { done -> custom = done; dragging = null; pick(done) },
                        )
                    }
                }
            }
            item(key = "icone") {
                Spacer(Modifier.height(12.dp))
                SettingsGroup {
                    SwitchRow(
                        Res.s(R.string.icon_follow), s.iconFollowsTheme,
                        { on -> if (on) warnIcon(choice); c.launch { c.settings.setIconFollowsTheme(on) } },
                        Res.s(R.string.icon_follow_sub) + if (choice == ThemeChoice.Wallpaper) " " + Res.s(R.string.icon_stays) else "",
                    )
                }
            }
            item(key = "significado") {
                Text(
                    Res.s(R.string.theme_meaning), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                )
            }
        }
    }
}

/** A prévia: um pedacinho do Início no claro e no escuro, com a cor escolhida (ou a que o dedo está arrastando). */
@Composable
private fun ThemePreview(choice: ThemeChoice, hide: Boolean) {
    Text(
        Res.s(R.string.theme_preview), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp).semantics { heading() },
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(false, true).forEach { dark ->
            Box(Modifier.weight(1f)) {
                CryoThemeFor(choice, dark) { MiniHome(dark, hide) }
            }
        }
    }
}

/** O Início em miniatura: o cabeçalho em degradê com o saldo, um cartão com o botão e as cores de entrada e saída. */
@Composable
private fun MiniHome(dark: Boolean, hide: Boolean) {
    val d = CryoTheme.depth
    val label = Res.s(if (dark) R.string.settings_escuro else R.string.settings_claro)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(d.grouped)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .semantics { contentDescription = label },
    ) {
        Box(
            Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(d.headerStart, d.headerEnd))).padding(12.dp),
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                Spacer(Modifier.height(6.dp))
                Text(Res.s(R.string.wallet_saldo), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                Text(
                    if (hide) Money.HIDDEN else Money.format(452_380), style = MaterialTheme.typography.titleMedium, color = Color.White,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            ArtImage(Art.HEALTH, 34.dp, Modifier.align(Alignment.TopEnd))
        }
        Column(Modifier.padding(10.dp).fillMaxWidth().depthCard().padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(CryoTheme.colors.income))
                Spacer(Modifier.width(6.dp))
                Text(Res.s(R.string.txs_entradas), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(CryoTheme.colors.expense))
                Spacer(Modifier.width(6.dp))
                Text(Res.s(R.string.txs_saidas), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(6.dp),
            ) {
                Text(
                    Res.s(R.string.theme_title), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(8.dp))
            // Só para mostrar a cor do botão: a prévia não faz nada.
            CryoButton(onClick = {}, modifier = Modifier.fillMaxWidth().clearAndSetSemantics {}, contentPadding = PaddingValues(vertical = 4.dp)) {
                Text(Res.s(R.string.home_shortcut_new), style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
        }
    }
}

/** As 10 cores prontas, em bolinhas com o nome embaixo; a escolhida tem o anel e o visto. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetGrid(selected: ThemeColor?, onPick: (ThemeColor) -> Unit) {
    val chosen = Res.s(R.string.theme_selected)
    FlowRow(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        maxItemsInEachRow = 5,
    ) {
        ThemeColor.entries.forEach { color ->
            val on = color == selected
            val name = Res.s(color.label)
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                    .selectable(selected = on, role = Role.RadioButton) { onPick(color) }
                    .semantics { contentDescription = name; if (on) stateDescription = chosen; this.selected = on }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Swatch(color.palettes.headerStart, color.palettes.headerEnd, on)
                Spacer(Modifier.height(4.dp))
                Text(
                    name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center, color = if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** A bolinha de uma cor: o degradê do cabeçalho daquela cor (o mesmo do ícone), com o anel quando escolhida. */
@Composable
private fun Swatch(top: Color, bottom: Color, on: Boolean) {
    Box(
        Modifier.size(44.dp)
            .then(if (on) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape).padding(5.dp) else Modifier)
            .shadow(if (on) 0.dp else 2.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(top, bottom))),
        contentAlignment = Alignment.Center,
    ) {
        if (on) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

/**
 * RF-TEM-01: a cor livre, em dois controles: o **tom** (o arco-íris) e a **intensidade** (do cinza à cor viva). A prévia
 * acompanha o dedo ([onChange]); o app muda quando o dedo solta ([onDone]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomPicker(value: ThemeChoice.Custom, onChange: (ThemeChoice.Custom) -> Unit, onDone: (ThemeChoice.Custom) -> Unit) {
    var now by remember(value) { mutableStateOf(value) }
    val hueStops = remember { (0..12).map { Color(Seed.tone(it * 30.0, 0.15, 62.0)) } }
    val thumb = Color(Seed.tone(now.hue, now.chroma, 50.0))
    val hueLabel = Res.s(R.string.theme_hue)
    val intensityLabel = Res.s(R.string.theme_intensity)
    Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp)) {
        Text(hueLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        Slider(
            value = (now.hue / 360.0).toFloat(),
            onValueChange = { v -> now = now.copy(hue = (v * 360.0).coerceIn(0.0, 359.9)); onChange(now) },
            onValueChangeFinished = { onDone(now) },
            modifier = Modifier.semantics { contentDescription = hueLabel },
            thumb = { PickerThumb(thumb) },
            track = { PickerTrack(Brush.horizontalGradient(hueStops)) },
        )
        Text(intensityLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
        val gray = Color(Seed.tone(now.hue, 0.0, 55.0))
        val vivid = Color(Seed.tone(now.hue, ThemeChoice.MAX_CHROMA, 55.0))
        Slider(
            value = (now.chroma / ThemeChoice.MAX_CHROMA).toFloat(),
            onValueChange = { v -> now = now.copy(chroma = (v * ThemeChoice.MAX_CHROMA).coerceIn(0.0, ThemeChoice.MAX_CHROMA)); onChange(now) },
            onValueChangeFinished = { onDone(now) },
            modifier = Modifier.semantics { contentDescription = intensityLabel },
            thumb = { PickerThumb(thumb) },
            track = { PickerTrack(Brush.horizontalGradient(listOf(gray, vivid))) },
        )
    }
}

@Composable
private fun PickerThumb(color: Color) {
    Box(
        Modifier.size(28.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(Color.White).padding(3.dp)
            .clip(CircleShape).background(color),
    )
}

@Composable
private fun PickerTrack(brush: Brush) {
    Box(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)).background(brush))
}
