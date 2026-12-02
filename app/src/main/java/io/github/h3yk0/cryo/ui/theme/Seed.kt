// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import io.github.h3yk0.cryo.R
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * RF-TEM-01 a 03 (1.8, LA9): o esquema de cores do app inteiro a partir de uma cor só.
 *
 * Como funciona, em duas ideias:
 * - O **tom** (a cor: azul, verde, rosa) e a **intensidade** vêm do espaço OKLCH, que mantém o tom igual do claro ao escuro
 *   (no espaço antigo, CIELAB, um azul clarinho puxa para o roxo).
 * - A **claridade** de cada peça é a L* da CIE, de 0 (preto) a 100 (branco). O contraste entre duas cores depende só da
 *   claridade delas, então escolher a claridade de cada papel (o botão na 40, o texto dele na 100, o fundo na 94...) garante
 *   o contraste para qualquer cor, como o Material 3 faz. Com a cor do Gelo, a conta refaz a paleta de sempre quase igual.
 */
object Seed {
    /** O tom (0–360°) e a intensidade (o chroma do OKLCH, 0 a ~0,37) de uma cor. */
    fun hueChroma(argb: Int): Pair<Double, Double> {
        val (l, a, b) = linToOklab(lin(argb shr 16 and 255), lin(argb shr 8 and 255), lin(argb and 255))
        if (l <= 0.0) return 0.0 to 0.0
        val h = Math.toDegrees(atan2(b, a)).let { if (it < 0) it + 360 else it }
        return h to hypot(a, b)
    }

    /** A claridade L* (0–100) de uma cor. */
    fun lstar(argb: Int): Double = yToLstar(luminance(argb))

    /** A luminância relativa (WCAG) de uma cor. */
    fun luminance(argb: Int): Double =
        0.2126 * lin(argb shr 16 and 255) + 0.7152 * lin(argb shr 8 and 255) + 0.0722 * lin(argb and 255)

    /** O contraste WCAG entre duas cores (1 a 21). */
    fun contrast(a: Int, b: Int): Double {
        val x = luminance(a); val y = luminance(b)
        return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05)
    }

    /**
     * A cor de tom [hue] e intensidade [chroma] com a claridade [tone] (L*). Quando a intensidade não cabe nas cores da
     * tela naquela claridade, ela é reduzida até caber; a claridade nunca muda.
     */
    fun tone(hue: Double, chroma: Double, tone: Double): Int {
        if (tone <= 0.0) return 0xFF000000.toInt()
        if (tone >= 100.0) return 0xFFFFFFFF.toInt()
        val target = lstarToY(tone)
        val ca = cos(Math.toRadians(hue)); val sa = sin(Math.toRadians(hue))
        var lo = 0.0; var hi = 1.0
        repeat(26) {
            val l = (lo + hi) / 2
            val c = minOf(chroma, maxChroma(l, ca, sa))
            val (r, g, b) = oklabToLin(l, c * ca, c * sa)
            if (0.2126 * r + 0.7152 * g + 0.0722 * b < target) lo = l else hi = l
        }
        val l = (lo + hi) / 2
        val c = minOf(chroma, maxChroma(l, ca, sa))
        val (r, g, b) = oklabToLin(l, c * ca, c * sa)
        return (0xFF shl 24) or (enc(r) shl 16) or (enc(g) shl 8) or enc(b)
    }

    /** A maior intensidade que cabe nas cores da tela com a claridade OKLab [l] e o tom dado (cosseno e seno). */
    private fun maxChroma(l: Double, ca: Double, sa: Double): Double {
        if (!inGamut(oklabToLin(l, 0.0, 0.0))) return 0.0
        var lo = 0.0; var hi = 0.4
        repeat(22) {
            val m = (lo + hi) / 2
            if (inGamut(oklabToLin(l, m * ca, m * sa))) lo = m else hi = m
        }
        return lo
    }

    private fun inGamut(rgb: Triple<Double, Double, Double>): Boolean {
        val e = 1e-7
        return rgb.first in -e..1 + e && rgb.second in -e..1 + e && rgb.third in -e..1 + e
    }

    private fun lin(c: Int): Double {
        val v = c / 255.0
        return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
    }

    private fun enc(x: Double): Int {
        val v = x.coerceIn(0.0, 1.0)
        val s = if (v <= 0.0031308) 12.92 * v else 1.055 * v.pow(1 / 2.4) - 0.055
        return (s * 255).roundToInt().coerceIn(0, 255)
    }

    private fun lstarToY(t: Double): Double {
        val f = (t + 16) / 116
        val f3 = f * f * f
        return if (f3 > 216.0 / 24389) f3 else (116 * f - 16) / (24389.0 / 27)
    }

    private fun yToLstar(y: Double): Double = if (y > 216.0 / 24389) 116 * cbrt(y) - 16 else y * 24389 / 27

    private fun linToOklab(r: Double, g: Double, b: Double): Triple<Double, Double, Double> {
        val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
        val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
        val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
        return Triple(
            0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
            1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
            0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s,
        )
    }

    private fun oklabToLin(l0: Double, a: Double, b: Double): Triple<Double, Double, Double> {
        val l = (l0 + 0.3963377774 * a + 0.2158037573 * b).let { it * it * it }
        val m = (l0 - 0.1055613458 * a - 0.0638541728 * b).let { it * it * it }
        val s = (l0 - 0.0894841775 * a - 1.2914855480 * b).let { it * it * it }
        return Triple(
            4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
            -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
            -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s,
        )
    }
}

/** Uma família de cores do mesmo tom e intensidade, da claridade 0 à 100 (as peças do esquema escolhem a delas). */
class TonalPalette(val hue: Double, val chroma: Double) {
    private val cache = HashMap<Int, Color>()
    fun tone(t: Int): Color = cache.getOrPut(t) { Color(Seed.tone(hue, chroma, t.toDouble())) }
}

/**
 * As cinco famílias de um tema, como no Material 3: a principal (os botões e o que é da marca), a secundária (fundos de
 * escolha), a terciária (um contraponto, o tom 60° adiante), a neutra (fundos e texto) e a neutra variante (bordas).
 */
class SeedPalettes(val hue: Double, val chroma: Double) {
    val primary = TonalPalette(hue, chroma)
    /** Os fundos claros da cor principal (o "destaque"): a intensidade fica contida, senão uma cor livre bem viva vira neon. */
    private val primarySoft = TonalPalette(hue, minOf(chroma, 0.09))
    val secondary = TonalPalette(hue, maxOf(chroma / 4, minOf(chroma, 0.02)))
    val tertiary = TonalPalette((hue + 60) % 360, chroma / 2)
    val neutral = TonalPalette(hue, minOf(chroma * 0.05, 0.008))
    val neutralVariant = TonalPalette(hue, minOf(chroma * 0.1, 0.014))

    /** O esquema claro: as mesmas claridades da paleta Gelo feita à mão (DS-COR). */
    fun light(): ColorScheme = lightColorScheme(
        primary = primary.tone(40), onPrimary = primary.tone(100),
        primaryContainer = primarySoft.tone(90), onPrimaryContainer = primary.tone(10),
        inversePrimary = primary.tone(80),
        secondary = secondary.tone(40), onSecondary = secondary.tone(100),
        secondaryContainer = secondary.tone(90), onSecondaryContainer = secondary.tone(10),
        tertiary = tertiary.tone(40), onTertiary = tertiary.tone(100),
        tertiaryContainer = tertiary.tone(90), onTertiaryContainer = tertiary.tone(10),
        background = neutral.tone(98), onBackground = neutral.tone(10),
        surface = neutral.tone(98), onSurface = neutral.tone(10),
        surfaceVariant = neutralVariant.tone(90), onSurfaceVariant = neutralVariant.tone(30),
        surfaceTint = primary.tone(40),
        inverseSurface = neutral.tone(20), inverseOnSurface = neutral.tone(95),
        error = Color(0xFFBA1A1A), onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
        outline = neutralVariant.tone(50), outlineVariant = neutralVariant.tone(80),
        surfaceBright = neutral.tone(98), surfaceDim = neutral.tone(87),
        surfaceContainerLowest = neutral.tone(100), surfaceContainerLow = neutral.tone(96),
        surfaceContainer = neutral.tone(94), surfaceContainerHigh = neutral.tone(92),
        surfaceContainerHighest = neutral.tone(90),
    )

    /** O esquema escuro. */
    fun dark(): ColorScheme = darkColorScheme(
        primary = primary.tone(80), onPrimary = primary.tone(20),
        primaryContainer = primary.tone(30), onPrimaryContainer = primarySoft.tone(90),
        inversePrimary = primary.tone(40),
        secondary = secondary.tone(80), onSecondary = secondary.tone(20),
        secondaryContainer = secondary.tone(30), onSecondaryContainer = secondary.tone(90),
        tertiary = tertiary.tone(80), onTertiary = tertiary.tone(20),
        tertiaryContainer = tertiary.tone(30), onTertiaryContainer = tertiary.tone(90),
        background = neutral.tone(6), onBackground = neutral.tone(90),
        surface = neutral.tone(6), onSurface = neutral.tone(90),
        surfaceVariant = neutralVariant.tone(30), onSurfaceVariant = neutralVariant.tone(80),
        surfaceTint = primary.tone(80),
        inverseSurface = neutral.tone(90), inverseOnSurface = neutral.tone(20),
        error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
        outline = neutralVariant.tone(60), outlineVariant = neutralVariant.tone(30),
        surfaceBright = neutral.tone(24), surfaceDim = neutral.tone(6),
        surfaceContainerLowest = neutral.tone(4), surfaceContainerLow = neutral.tone(10),
        surfaceContainer = neutral.tone(12), surfaceContainerHigh = neutral.tone(17),
        surfaceContainerHighest = neutral.tone(22),
    )

    /** O degradê do cabeçalho do Início (DS-PROF), nas claridades do degradê do ícone (30 e 55). */
    val headerStart: Color get() = primary.tone(30)
    val headerEnd: Color get() = primary.tone(55)
    val glowLight: Color get() = primary.tone(74)
    val glowDark: Color get() = primary.tone(80)
    val shadowTint: Color get() = TonalPalette(hue, chroma / 2).tone(22)

    /** RF-ILU-02 (1.8): as ilustrações na cor do tema, com as mesmas claridades das da marca. */
    fun art(): ArtPalette = ArtPalette(
        tileTop = primary.tone(67),
        tileBottom = TonalPalette(hue, chroma * 0.6).tone(31),
        deep = TonalPalette(hue, chroma * 0.6).tone(31),
        ink = TonalPalette(hue, chroma * 0.45).tone(20),
        ice = TonalPalette(hue, chroma * 0.27).tone(95),
        iceMid = TonalPalette(hue, chroma * 0.6).tone(85),
    )
}

/**
 * RF-TEM-01: as 10 cores prontas. [hue] e [chroma] são o tom e a intensidade (OKLCH) da cor que gera o tema. O Gelo é o
 * azul de sempre: ele usa a paleta feita à mão (DS-COR), que o gerador refaz quase igual.
 */
enum class ThemeColor(val key: String, val hue: Double, val chroma: Double, @StringRes val label: Int) {
    GELO("gelo", 222.0, 0.12, R.string.theme_gelo),
    OCEANO("oceano", 258.0, 0.14, R.string.theme_oceano),
    MENTA("menta", 178.0, 0.11, R.string.theme_menta),
    FLORESTA("floresta", 150.0, 0.10, R.string.theme_floresta),
    LAVANDA("lavanda", 295.0, 0.12, R.string.theme_lavanda),
    AMEIXA("ameixa", 335.0, 0.12, R.string.theme_ameixa),
    ROSA("rosa", 0.0, 0.15, R.string.theme_rosa),
    CORAL("coral", 40.0, 0.15, R.string.theme_coral),
    AMBAR("ambar", 72.0, 0.13, R.string.theme_ambar),
    GRAFITE("grafite", 250.0, 0.02, R.string.theme_grafite);

    val palettes: SeedPalettes by lazy { SeedPalettes(hue, chroma) }

    /** A cor que representa esta escolha (a bolinha da lista): a principal do claro. */
    val swatch: Color get() = palettes.primary.tone(40)

    companion object {
        fun of(key: String?): ThemeColor? = entries.firstOrNull { it.key == key }

        /**
         * RF-ICO-02: a cor pronta mais parecida com um tom e uma intensidade (para o ícone da cor livre). Compara no plano
         * das cores do OKLCH; abaixo de uma intensidade bem baixa, é o Grafite.
         */
        fun nearest(hue: Double, chroma: Double): ThemeColor {
            if (chroma < 0.045) return GRAFITE
            val a = chroma * cos(Math.toRadians(hue)); val b = chroma * sin(Math.toRadians(hue))
            return entries.filter { it != GRAFITE }.minBy {
                val x = it.chroma * cos(Math.toRadians(it.hue)) - a
                val y = it.chroma * sin(Math.toRadians(it.hue)) - b
                x * x + y * y
            }
        }
    }
}

/** RF-TEM-01: a escolha de cor do app (uma cor pronta, as do papel de parede ou uma cor livre). */
sealed interface ThemeChoice {
    data class Preset(val color: ThemeColor) : ThemeChoice
    data object Wallpaper : ThemeChoice
    data class Custom(val hue: Double, val chroma: Double) : ThemeChoice {
        val palettes: SeedPalettes get() = SeedPalettes(hue, chroma)
    }

    companion object {
        const val WALLPAPER = "wallpaper"
        const val CUSTOM = "custom"

        /** A intensidade mais alta do seletor da cor livre (OKLCH): acima disso quase nada cabe nas cores da tela. */
        const val MAX_CHROMA = 0.22

        /** A cor livre guardada num número só: o tom em décimos de grau e a intensidade em milésimos. */
        fun packCustom(hue: Double, chroma: Double): Int =
            ((hue.coerceIn(0.0, 359.9) * 10).roundToInt()) * 1000 + (chroma.coerceIn(0.0, MAX_CHROMA) * 1000).roundToInt()

        fun unpackCustom(v: Int): Custom = Custom(hue = (abs(v) / 1000) / 10.0, chroma = (abs(v) % 1000) / 1000.0)

        /** A cor livre de quem nunca escolheu uma: a do Gelo. */
        val DEFAULT_CUSTOM: Int = packCustom(ThemeColor.GELO.hue, ThemeColor.GELO.chroma)

        /**
         * Lê a escolha guardada. Sem escolha (quem vem da 1.7 ou de antes), vale o que já era: as cores do papel de parede
         * quando a chave antiga estava ligada, senão o Gelo (nada muda para quem já usa).
         */
        fun read(key: String?, custom: Int, legacyDynamic: Boolean): ThemeChoice = when {
            key == WALLPAPER -> Wallpaper
            key == CUSTOM -> unpackCustom(custom)
            ThemeColor.of(key) != null -> Preset(ThemeColor.of(key)!!)
            else -> if (legacyDynamic) Wallpaper else Preset(ThemeColor.GELO)
        }

        fun key(choice: ThemeChoice): String = when (choice) {
            is Preset -> choice.color.key
            Wallpaper -> WALLPAPER
            is Custom -> CUSTOM
        }
    }
}

/** RF-ILU-02: as cores das ilustrações que seguem o tema (o dourado, o verde e o vermelho de sinal não mudam). */
@androidx.compose.runtime.Immutable
data class ArtPalette(val tileTop: Color, val tileBottom: Color, val deep: Color, val ink: Color, val ice: Color, val iceMid: Color)

/** RF-TEM-01: a cor do tema guardada nos ajustes. */
fun io.github.h3yk0.cryo.data.AppSettings.themeChoice(): ThemeChoice = ThemeChoice.read(themeColor, themeCustom, dynamicColor)
