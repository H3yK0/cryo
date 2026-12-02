// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Festivity
import io.github.h3yk0.cryo.ui.theme.ThemeChoice
import io.github.h3yk0.cryo.ui.theme.ThemeColor
import java.time.LocalDate

/**
 * RF-ICO-01 a 04 (1.8, LA10): o ícone do app na cor do tema e o de época.
 *
 * O Android não deixa um app pintar o próprio ícone. O jeito é ter um "atalho" de abertura (activity-alias, no manifesto)
 * para cada um dos 12 ícones e deixar só um ligado. Trocar pode tirar o atalho da tela inicial por um instante (é o
 * launcher que decide), por isso: o ícone só troca por uma escolha da pessoa (a cor com "O ícone acompanha a cor do tema"
 * ligada, ou a chave do ícone de época), o app avisa na hora, e a troca acontece quando a pessoa sai do app (no meio do uso,
 * alguns celulares fecham a tela de um atalho que foi desligado).
 */
object AppIcons {
    enum class Icon(val key: String, val alias: String, @DrawableRes val badge: Int) {
        GELO("gelo", "LauncherGelo", R.drawable.ic_cryo_badge),
        OCEANO("oceano", "LauncherOceano", R.drawable.ic_cryo_badge_oceano),
        MENTA("menta", "LauncherMenta", R.drawable.ic_cryo_badge_menta),
        FLORESTA("floresta", "LauncherFloresta", R.drawable.ic_cryo_badge_floresta),
        LAVANDA("lavanda", "LauncherLavanda", R.drawable.ic_cryo_badge_lavanda),
        AMEIXA("ameixa", "LauncherAmeixa", R.drawable.ic_cryo_badge_ameixa),
        ROSA("rosa", "LauncherRosa", R.drawable.ic_cryo_badge_rosa),
        CORAL("coral", "LauncherCoral", R.drawable.ic_cryo_badge_coral),
        AMBAR("ambar", "LauncherAmbar", R.drawable.ic_cryo_badge_ambar),
        GRAFITE("grafite", "LauncherGrafite", R.drawable.ic_cryo_badge_grafite),
        NATAL("natal", "LauncherNatal", R.drawable.ic_cryo_badge_natal),
        REVEILLON("reveillon", "LauncherReveillon", R.drawable.ic_cryo_badge_reveillon);

        val festive: Boolean get() = this == NATAL || this == REVEILLON

        companion object {
            fun of(key: String?): Icon? = entries.firstOrNull { it.key == key }
            fun of(color: ThemeColor): Icon = entries.first { it.key == color.key }
            fun of(f: Festivity): Icon = if (f == Festivity.NATAL) NATAL else REVEILLON
        }
    }

    /**
     * RF-ICO-02 e 04: o ícone da cor do tema (sem contar a época). Com a chave "acompanha" desligada, ou com as cores do papel
     * de parede, é o [plain] (o último ícone comum que estava ligado: fica como está).
     */
    fun forTheme(choice: ThemeChoice, followTheme: Boolean, plain: Icon): Icon = when {
        !followTheme -> plain
        choice is ThemeChoice.Preset -> Icon.of(choice.color)
        choice is ThemeChoice.Custom -> Icon.of(ThemeColor.nearest(choice.hue, choice.chroma))
        else -> plain
    }

    /** RF-ICO-02 a 04: o ícone que deve ficar ligado. O de época só com a chave dele ligada e durante a data. */
    fun wanted(choice: ThemeChoice, followTheme: Boolean, festiveIcon: Boolean, festivity: Festivity?, plain: Icon): Icon =
        if (festiveIcon && festivity != null) Icon.of(festivity) else forTheme(choice, followTheme, plain)

    /** O selo do app (DS-ICO-03) que combina com o ícone ligado agora, para onde a marca aparece fora das telas (avisos). */
    @DrawableRes fun badge(ctx: Context): Int = current(ctx).badge

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("cryo_icons", Context.MODE_PRIVATE)

    /** O último ícone comum (não de época) que esteve ligado: é para ele que o ícone volta quando a festa acaba. */
    fun plain(ctx: Context): Icon = Icon.of(prefs(ctx).getString("plain", null))?.takeIf { !it.festive } ?: current(ctx).takeIf { !it.festive } ?: Icon.GELO

    private fun component(ctx: Context, icon: Icon) = ComponentName(ctx, "io.github.h3yk0.cryo.${icon.alias}")

    /** O ícone ligado agora (o Gelo é o que vem ligado no manifesto). */
    fun current(ctx: Context): Icon {
        val pm = ctx.packageManager
        return Icon.entries.firstOrNull { icon ->
            when (pm.getComponentEnabledSetting(component(ctx, icon))) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> icon == Icon.GELO
                else -> false
            }
        } ?: Icon.GELO
    }

    /** Liga [icon] e desliga os outros, sem fechar o app. Devolve se trocou. */
    fun apply(ctx: Context, icon: Icon): Boolean {
        val now = current(ctx)
        if (!icon.festive) prefs(ctx).edit().putString("plain", icon.key).apply()
        if (now == icon) return false
        val pm = ctx.packageManager
        // Primeiro liga o novo (nunca fica um instante sem nenhum ícone), depois desliga os outros.
        pm.setComponentEnabledSetting(component(ctx, icon), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        Icon.entries.filter { it != icon }.forEach {
            pm.setComponentEnabledSetting(component(ctx, it), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        }
        return true
    }

    /** O ícone que os ajustes de verdade pedem para hoje. */
    fun wantedNow(ctx: Context, s: AppSettings, today: LocalDate = LocalDate.now()): Icon = wanted(
        io.github.h3yk0.cryo.ui.theme.ThemeChoice.read(s.themeColor, s.themeCustom, s.dynamicColor),
        s.iconFollowsTheme, s.festiveIcon, Festivity.on(today), plain(ctx),
    )

    /** Acerta o ícone com os ajustes de verdade (quando a pessoa sai do app e no aviso da manhã). Nunca impede nada. */
    fun sync(ctx: Context, s: AppSettings, today: LocalDate = LocalDate.now()): Boolean =
        runCatching { apply(ctx, wantedNow(ctx, s, today)) }.getOrDefault(false)
}
