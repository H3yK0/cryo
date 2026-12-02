// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import io.github.h3yk0.cryo.ui.theme.CryoPalette
import io.github.h3yk0.cryo.ui.theme.Seed
import io.github.h3yk0.cryo.ui.theme.SeedPalettes
import io.github.h3yk0.cryo.ui.theme.ThemeChoice
import io.github.h3yk0.cryo.ui.theme.ThemeColor
import io.github.h3yk0.cryo.ui.theme.themeColors
import kotlin.math.abs
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * RF-TEM-02 e RF-TEM-03 (1.8, LA9): o gerador de cores. Qualquer cor (as 10 prontas e mil cores livres sorteadas) dá
 * texto legível, no claro e no escuro; o Gelo continua sendo a paleta de sempre; a cor livre volta igual do que foi
 * guardado; a escolha antiga (as cores do papel de parede) continua valendo para quem nunca escolheu.
 */
class ThemeSeedTest {
    private fun c(a: Color, b: Color) = Seed.contrast(a.toArgb(), b.toArgb())

    /** Os pares de texto sobre fundo que o app usa, com o contraste mínimo de cada um (WCAG AA: 4,5:1 para texto). */
    private fun pairs(s: ColorScheme): List<Triple<String, Color, Color>> = listOf(
        Triple("primary", s.primary, s.onPrimary),
        Triple("primaryContainer", s.primaryContainer, s.onPrimaryContainer),
        Triple("secondaryContainer", s.secondaryContainer, s.onSecondaryContainer),
        Triple("tertiaryContainer", s.tertiaryContainer, s.onTertiaryContainer),
        Triple("background", s.background, s.onBackground),
        Triple("surface", s.surface, s.onSurface),
        Triple("surfaceVariant", s.surfaceVariant, s.onSurfaceVariant),
        // O fundo agrupado das telas (DS-PROF-02) e o cartão, com o texto secundário por cima.
        Triple("surfaceContainer", s.surfaceContainer, s.onSurfaceVariant),
        Triple("surfaceContainerLowest", s.surfaceContainerLowest, s.onSurfaceVariant),
        Triple("surfaceContainerHighest", s.surfaceContainerHighest, s.onSurface),
        Triple("inverseSurface", s.inverseSurface, s.inverseOnSurface),
        // Texto na cor principal sobre o fundo (os títulos dos grupos de Ajustes, os botões de texto).
        Triple("primaryOnBackground", s.background, s.primary),
        Triple("primaryOnCard", s.surfaceContainerLowest, s.primary),
    )

    private fun assertReadable(where: String, s: ColorScheme) {
        for ((name, bg, fg) in pairs(s)) {
            val k = c(bg, fg)
            assertTrue("$where: $name com contraste ${"%.2f".format(k)} (precisa de 4,5:1)", k >= 4.5)
        }
    }

    /** RF-TEM-03: as 10 cores prontas, no claro e no escuro. */
    @Test fun asProntasSaoLegiveis() {
        for (color in ThemeColor.entries) {
            val choice = ThemeChoice.Preset(color)
            assertReadable("${color.key} claro", CryoPalette.scheme(choice, dark = false))
            assertReadable("${color.key} escuro", CryoPalette.scheme(choice, dark = true))
        }
    }

    /** RF-TEM-03: mil cores livres sorteadas (o tom e a intensidade em qualquer ponto do seletor), no claro e no escuro. */
    @Test fun milCoresLivresSaoLegiveis() {
        val r = Random(18)
        repeat(1000) {
            val hue = r.nextDouble(0.0, 360.0)
            val chroma = r.nextDouble(0.0, ThemeChoice.MAX_CHROMA)
            val p = SeedPalettes(hue, chroma)
            assertReadable("tom ${"%.1f".format(hue)} intensidade ${"%.3f".format(chroma)} claro", p.light())
            assertReadable("tom ${"%.1f".format(hue)} intensidade ${"%.3f".format(chroma)} escuro", p.dark())
        }
    }

    /** O tom de cada peça é a claridade L* pedida (é ela que garante o contraste), e o tom da cor fica o mesmo. */
    @Test fun aClaridadeEOTomSaoOsPedidos() {
        val r = Random(7)
        repeat(300) {
            val hue = r.nextDouble(0.0, 360.0)
            val chroma = r.nextDouble(0.02, 0.2)
            for (t in listOf(10, 20, 30, 40, 50, 60, 70, 80, 90, 95)) {
                val argb = Seed.tone(hue, chroma, t.toDouble())
                assertEquals("claridade do tom $t", t.toDouble(), Seed.lstar(argb), 0.6)
                val (h, c) = Seed.hueChroma(argb)
                // Bem perto do preto e do branco quase não sobra cor; ali o tom não conta.
                if (c > 0.03) {
                    val d = abs(((h - hue + 540) % 360) - 180)
                    assertTrue("tom $t: pedido ${"%.1f".format(hue)}, saiu ${"%.1f".format(h)}", d < 6.0)
                }
            }
        }
    }

    /** O gerador refaz o Gelo quase igual à paleta feita à mão (as duas ficam na mesma família). */
    @Test fun oGeradorRefazOGelo() {
        val made = CryoPalette.light
        val gen = ThemeColor.GELO.palettes.light()
        for ((a, b) in listOf(made.primary to gen.primary, made.primaryContainer to gen.primaryContainer, made.onPrimaryContainer to gen.onPrimaryContainer)) {
            assertEquals(Seed.lstar(a.toArgb()), Seed.lstar(b.toArgb()), 1.0)
            assertEquals(Seed.hueChroma(a.toArgb()).first, Seed.hueChroma(b.toArgb()).first, 6.0)
        }
    }

    /** O Gelo é a paleta de sempre (DS-COR): escolher o Gelo não muda nada para quem já usa. */
    @Test fun oGeloEhAPaletaDeSempre() {
        assertEquals(CryoPalette.light, CryoPalette.scheme(ThemeChoice.Preset(ThemeColor.GELO), dark = false))
        assertEquals(CryoPalette.dark, CryoPalette.scheme(ThemeChoice.Preset(ThemeColor.GELO), dark = true))
        assertEquals(CryoPalette.light.primary, themeColors(ThemeChoice.Preset(ThemeColor.GELO), dark = false, ctx = null).scheme.primary)
    }

    /**
     * RF-TEM-02: o verde e o vermelho do dinheiro, os tons de prioridade, o calendário de calor e o dourado não dependem da
     * escolha de cor (o tema só troca o esquema do Material, a profundidade e as ilustrações).
     */
    @Test fun oSignificadoNaoMuda() {
        val gelo = themeColors(ThemeChoice.Preset(ThemeColor.GELO), dark = false, ctx = null)
        for (color in ThemeColor.entries) {
            val t = themeColors(ThemeChoice.Preset(color), dark = false, ctx = null)
            // O erro (vermelho de aviso do Material) é o mesmo em todas as cores.
            assertEquals(gelo.scheme.error, t.scheme.error)
            assertEquals(gelo.scheme.errorContainer, t.scheme.errorContainer)
        }
        // As cores de dinheiro e de marca são fixas (CryoColors): as mesmas para qualquer escolha.
        assertEquals(Color(0xFF1B6D2F), CryoPalette.lightExt.income)
        assertEquals(Color(0xFFB3261E), CryoPalette.lightExt.expense)
        assertEquals(Color(0xFFF0A81E), CryoPalette.lightExt.gold)
    }

    /** A cor livre guardada num número volta igual (o seletor reabre onde a pessoa deixou). */
    @Test fun aCorLivreVoltaIgual() {
        val r = Random(3)
        repeat(200) {
            val hue = (r.nextInt(0, 3600)) / 10.0
            val chroma = r.nextInt(0, (ThemeChoice.MAX_CHROMA * 1000).toInt() + 1) / 1000.0
            val back = ThemeChoice.unpackCustom(ThemeChoice.packCustom(hue, chroma))
            assertEquals(hue, back.hue, 1e-9)
            assertEquals(chroma, back.chroma, 1e-9)
        }
    }

    /** Quem nunca escolheu fica com o que já tinha: a chave antiga ligada = papel de parede; desligada = Gelo. */
    @Test fun quemNuncaEscolheuFicaComoEstava() {
        assertEquals(ThemeChoice.Wallpaper, ThemeChoice.read("", ThemeChoice.DEFAULT_CUSTOM, legacyDynamic = true))
        assertEquals(ThemeChoice.Preset(ThemeColor.GELO), ThemeChoice.read("", ThemeChoice.DEFAULT_CUSTOM, legacyDynamic = false))
        assertEquals(ThemeChoice.Preset(ThemeColor.ROSA), ThemeChoice.read("rosa", ThemeChoice.DEFAULT_CUSTOM, legacyDynamic = true))
        assertEquals(ThemeChoice.Wallpaper, ThemeChoice.read("wallpaper", 0, legacyDynamic = false))
        // Uma chave de uma versão futura que esta não conhece cai no que já era.
        assertEquals(ThemeChoice.Preset(ThemeColor.GELO), ThemeChoice.read("aurora", 0, legacyDynamic = false))
        val custom = ThemeChoice.read("custom", ThemeChoice.packCustom(123.4, 0.111), legacyDynamic = true)
        assertEquals(ThemeChoice.Custom(123.4, 0.111), custom)
    }

    /** RF-ICO-02: a cor pronta mais parecida com uma cor livre (o ícone da cor livre). */
    @Test fun aCorProntaMaisParecida() {
        for (color in ThemeColor.entries) assertEquals(color, ThemeColor.nearest(color.hue, color.chroma))
        assertEquals(ThemeColor.GRAFITE, ThemeColor.nearest(30.0, 0.01))
        assertEquals(ThemeColor.ROSA, ThemeColor.nearest(355.0, 0.16))
        assertEquals(ThemeColor.OCEANO, ThemeColor.nearest(262.0, 0.15))
    }
}
