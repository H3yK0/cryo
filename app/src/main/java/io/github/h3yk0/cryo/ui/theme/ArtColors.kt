// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * RF-ILU-02: as cores das ilustrações (ui/components/Art.kt). São as do ícone (DS-ICO): o degradê azul, o dourado e o
 * azul-gelo, mais o verde e o vermelho de sinal. Ficam no tema porque são da marca: as ilustrações ficam iguais no claro e no
 * escuro (o azulejo tem fundo próprio).
 *
 * RF-TEM-04 (1.8, LA10): o azul (o azulejo, o fundo fundo, a tinta e o gelo) segue a cor do tema, como o ícone; o dourado, o
 * verde, o vermelho e o âmbar são significado e não mudam (RF-TEM-02).
 */

object ArtColors {
    /** As cores da marca (o tema Gelo). */
    val GELO = ArtPalette(
        tileTop = Color(0xFF2AB2D3),
        tileBottom = Color(0xFF0A4F66),
        deep = Color(0xFF0A4F66),
        ink = Color(0xFF0B3446),
        ice = Color(0xFFD9F4FF),
        iceMid = Color(0xFF9FDDF5),
    )

    /**
     * O tema do app, para o que se desenha fora das telas (a figurinha e a cor dos avisos). O [CryoApp] troca quando a
     * pessoa muda a cor.
     */
    @Volatile var app: ArtPalette = GELO

    private val drawing = ThreadLocal<ArtPalette?>()

    /** Desenha [block] com as cores [palette] (as telas passam a do tema delas, que pode ser a prévia de outra cor). */
    fun <T> with(palette: ArtPalette, block: () -> T): T {
        val old = drawing.get()
        drawing.set(palette)
        try {
            return block()
        } finally {
            drawing.set(old)
        }
    }

    private val p: ArtPalette get() = drawing.get() ?: app

    val tileTop: Color get() = p.tileTop
    val tileBottom: Color get() = p.tileBottom
    val deep: Color get() = p.deep
    val ink: Color get() = p.ink
    val ice: Color get() = p.ice
    val iceMid: Color get() = p.iceMid
    val goldLight = Color(0xFFFFE08A)
    val gold = Color(0xFFF0A81E)
    val goldDeep = Color(0xFFB9780A)
    val red = Color(0xFFFF6B5B)
    val redDeep = Color(0xFFD63B30)
    val green = Color(0xFF5BD48A)
    val greenDeep = Color(0xFF239B57)
    val amber = Color(0xFFFFB547)
}

/** As cores das ilustrações do tema em uso nesta parte da tela. */
val LocalArtPalette = staticCompositionLocalOf { ArtColors.GELO }

/**
 * RF-FES-02 e 03 (1.8, LA12): as cores das datas festivas (os enfeites, o Papai Noel e os fogos). São da festa, não do tema:
 * ficam iguais em qualquer cor e no claro e no escuro (o cabeçalho do Início, onde aparecem, é sempre escuro o bastante).
 */
object FestiveColors {
    val pine = Color(0xFF2E8B57)
    val pineDark = Color(0xFF1B5E3A)
    val trunk = Color(0xFF7A4A2A)
    val red = Color(0xFFE23B44)
    val redDeep = Color(0xFFA61B29)
    val snow = Color(0xFFF7F3EE)
    val skin = Color(0xFFF6C9A8)
    val sack = Color(0xFF9A6A3A)
    val reindeer = Color(0xFF8B5A3C)
    val antler = Color(0xFFD9B98C)
    val heart = Color(0xFFFF6B8A)
    val heartDeep = Color(0xFFE23B5F)
    val violet = Color(0xFFB48CFF)
    val spark = listOf(Color(0xFFFFD866), Color(0xFFFF9EC7), Color(0xFF9FE7FF), Color(0xFFFFFFFF), Color(0xFFB9F3A1))
}
