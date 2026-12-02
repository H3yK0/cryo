// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.Festivity
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.FestiveDecor
import io.github.h3yk0.cryo.ui.components.Fireworks
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.SantaSleigh
import io.github.h3yk0.cryo.ui.components.SwitchRow
import io.github.h3yk0.cryo.ui.components.festiveAnimationsOn
import io.github.h3yk0.cryo.ui.components.systemAnimationsOn
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import java.time.LocalDate

/**
 * RF-FES-01 e RF-FES-05 (1.8, LA12), TELA-FESTAS: as datas festivas. As datas que o app conhece (o Natal e o Réveillon, por
 * enquanto), uma chave para cada parte (os enfeites, as animações, os sons e o ícone de época) e "Ver como fica", que mostra
 * a festa num cabeçalho de mentira, fora das datas também.
 */
@Composable
fun FestiveScreen() {
    val c = LocalContainer.current
    val s = LocalSettings.current
    val nav = LocalNav.current
    val ctx = LocalContext.current
    val today = LocalFixedToday.current ?: LocalDate.now()
    val now = remember(today) { Festivity.on(today) }
    // A festa da prévia e quantas vezes ela já tocou (cada toque em "Ver" toca a animação de novo).
    var preview by rememberSaveable { mutableStateOf((now ?: Festivity.NATAL).key) }
    var plays by remember { mutableIntStateOf(0) }
    Scaffold(
        topBar = { CryoTopBar(Res.s(R.string.festive_title), onBack = nav::back) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        ) {
            item(key = "previa") {
                Header(Res.s(R.string.festive_preview))
                FestivePreview(Festivity.of(preview) ?: Festivity.NATAL, plays)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { preview = Festivity.NATAL.key; plays++ }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Park, null)
                        Spacer(Modifier.padding(start = 6.dp))
                        Text(Res.s(R.string.festive_preview_natal), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(onClick = { preview = Festivity.REVEILLON.key; plays++ }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Celebration, null)
                        Spacer(Modifier.padding(start = 6.dp))
                        Text(Res.s(R.string.festive_preview_reveillon), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            item(key = "datas") {
                Header(Res.s(R.string.festive_dates))
                SettingsGroup {
                    Festivity.entries.forEach { f -> DateRow(f, today, active = f == now) }
                }
            }
            item(key = "chaves") {
                Spacer(Modifier.height(12.dp))
                SettingsGroup {
                    SwitchRow(Res.s(R.string.festive_decor), s.festiveDecor, { v -> c.launch { c.settings.setFestiveDecor(v) } }, Res.s(R.string.festive_decor_sub))
                    SwitchRow(
                        Res.s(R.string.festive_anim), s.festiveAnimations, { v -> c.launch { c.settings.setFestiveAnimations(v) } },
                        Res.s(R.string.festive_anim_sub) + if (!systemAnimationsOn(ctx)) " " + Res.s(R.string.festive_anim_system) else "",
                    )
                    SwitchRow(Res.s(R.string.festive_sound), s.festiveSounds, { v -> c.launch { c.settings.setFestiveSounds(v) } }, Res.s(R.string.festive_sound_sub))
                    SwitchRow(
                        Res.s(R.string.festive_icon), s.festiveIcon,
                        { v ->
                            // RF-ICO-03: o ícone só troca por escolha da pessoa, e o app avisa na hora (se a festa já é hoje).
                            if (v && now != null && !c.sandbox) c.message(Res.s(R.string.icon_will_change, Res.s(festivityName(now))))
                            c.launch { c.settings.setFestiveIcon(v) }
                        },
                        Res.s(R.string.festive_icon_sub),
                    )
                }
            }
        }
    }
}

internal fun festivityName(f: Festivity): Int = if (f == Festivity.NATAL) R.string.festive_natal else R.string.festive_reveillon

/** Uma data: o nome, de quando a quando, e "Agora" quando é hoje. */
@Composable
private fun DateRow(f: Festivity, today: LocalDate, active: Boolean) {
    val start = f.start(today)
    val end = f.to.atYear(if (f.to.isBefore(f.from)) start.year + 1 else start.year)
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (f == Festivity.NATAL) Icons.Rounded.Park else Icons.Rounded.Celebration, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.padding(start = 12.dp))
        Column(Modifier.weight(1f)) {
            Text(Res.s(festivityName(f)), style = MaterialTheme.typography.bodyLarge)
            Text(
                Res.s(R.string.festive_when, Dates.dayMonth(start), Dates.dayMonth(end)),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (active) {
            Text(
                Res.s(R.string.festive_now), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

/**
 * O cabeçalho de mentira da prévia: o degradê do tema, os enfeites (se ligados) e, a cada "Ver", a animação da festa (se as
 * animações das festas estão ligadas). Decorativo para o leitor de tela: os botões dizem o que é.
 */
@Composable
private fun FestivePreview(f: Festivity, plays: Int) {
    val s = LocalSettings.current
    val d = CryoTheme.depth
    val name = Res.s(festivityName(f))
    Box(
        Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(d.headerStart, d.headerEnd)))
            .semantics { contentDescription = name },
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(Res.s(R.string.home_hello_anonymous), style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(Res.s(R.string.wallet_saldo), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f), modifier = Modifier.padding(top = 22.dp))
            Text(io.github.h3yk0.cryo.domain.Money.HIDDEN, style = MaterialTheme.typography.headlineSmall, color = Color.White)
        }
        if (s.festiveDecor) FestiveDecor(f)
        if (plays > 0 && festiveAnimationsOn()) {
            // Cada "Ver" recomeça a animação (a chave muda).
            key(plays, f) {
                var playing by remember { mutableStateOf(true) }
                if (playing) {
                    if (f == Festivity.NATAL) SantaSleigh(Modifier.matchParentSize(), s.festiveSounds) { playing = false }
                    else Fireworks(Modifier.matchParentSize(), s.festiveSounds) { playing = false }
                }
            }
        }
    }
}

