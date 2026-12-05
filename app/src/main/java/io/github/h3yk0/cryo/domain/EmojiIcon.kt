// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import java.text.BreakIterator

/**
 * Um emoji do teclado como ícone da categoria (RF-AJU-16, DAD-19). Fica guardado no próprio campo do ícone, como
 * "emoji:" e o emoji: o banco e o backup não mudam, e as versões antigas, que não conhecem a chave, mostram o ícone
 * padrão. Tudo aqui é regra pura (sem Android): o desenho fica com o `CategoryBadge`.
 */
object EmojiIcon {
    const val PREFIX = "emoji:"

    /** Um emoji só ocupa poucos caracteres (as famílias com o "juntador" chegam perto de 11); mais que isso não é um. */
    const val MAX = 24

    /** O "B" da prévia 2: quanto a claridade do emoji clareia a cor (0 = silhueta pura, 1 = o branco some de vez). */
    const val TONE = 0.62f

    /**
     * A chave guardada para [emoji], ou null quando não há emoji que sirva. ERR-094: só um emoji de verdade (veja
     * [isSingleEmoji]); antes qualquer letra, número ou ponto virava "ícone".
     */
    fun key(emoji: String): String? {
        val e = emoji.trim()
        return if (e.isEmpty() || e.length > MAX || !isSingleEmoji(e)) null else PREFIX + e
    }

    /**
     * Um emoji só, do jeito que o teclado de emojis dá (Unicode TR51): um pictograma (com ou sem o seletor de emoji e o
     * tom de pele), uma bandeira (duas letras regionais), uma bandeira com etiquetas (a da Inglaterra), uma tecla (o
     * número num quadrado) ou vários deles ligados pelo juntador (a família). Letra, número, ponto, ideograma ou dois
     * emojis soltos não são.
     */
    fun isSingleEmoji(text: String): Boolean {
        val cps = text.codePoints().toArray()
        var i = 0
        while (true) {
            i = element(cps, i)
            if (i < 0) return false
            if (i == cps.size) return true
            // Depois de um emoji, só o juntador seguido de outro emoji (a família, a bandeira do arco-íris).
            if (cps[i] != ZWJ || i + 1 == cps.size) return false
            i++
        }
    }

    /** Lê um emoji a partir de [start]; devolve onde ele termina, ou -1 quando ali não começa um emoji. */
    private fun element(cps: IntArray, start: Int): Int {
        if (start >= cps.size) return -1
        val c = cps[start]
        var i = start + 1
        // A tecla: 0 a 9, # ou *, o seletor (opcional) e o quadrado da tecla. Sozinhos, o número e o # não são emoji.
        if (c in '0'.code..'9'.code || c == '#'.code || c == '*'.code) {
            if (i < cps.size && cps[i] == VS_EMOJI) i++
            return if (i < cps.size && cps[i] == KEYCAP) i + 1 else -1
        }
        // A bandeira: duas letras regionais (uma sozinha é só uma letra num quadrado).
        if (c in RI_FIRST..RI_LAST) return if (i < cps.size && cps[i] in RI_FIRST..RI_LAST) i + 1 else -1
        if (!isPictographic(c)) return -1
        if (i < cps.size && (cps[i] == VS_EMOJI || cps[i] == VS_TEXT)) i++
        if (i < cps.size && cps[i] in TONE_FIRST..TONE_LAST) i++
        if (i < cps.size && (cps[i] == VS_EMOJI || cps[i] == VS_TEXT)) i++
        // As etiquetas (as bandeiras da Inglaterra, da Escócia e do País de Gales): as letras de etiqueta e o fim.
        if (i < cps.size && cps[i] in TAG_FIRST..TAG_LAST) {
            while (i < cps.size && cps[i] in TAG_FIRST..TAG_LAST) i++
            return if (i < cps.size && cps[i] == TAG_END) i + 1 else -1
        }
        return i
    }

    /**
     * Os pictogramas do Unicode (a propriedade Extended_Pictographic), com o espaço que o Unicode já guarda para os
     * emojis que ainda vão sair: um emoji novo no teclado do celular continua servindo sem atualizar o Cryo. A tabela é
     * a mesma do Java 21 (`EmojiIconTest.tabelaIgualADoJava` confere ponto a ponto); o Android antigo não tem essa
     * pergunta, por isso ela fica aqui.
     */
    internal fun isPictographic(cp: Int): Boolean {
        var lo = 0
        var hi = PICTOGRAPHIC.size / 2 - 1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            when {
                cp < PICTOGRAPHIC[2 * mid] -> hi = mid - 1
                cp > PICTOGRAPHIC[2 * mid + 1] -> lo = mid + 1
                else -> return true
            }
        }
        return false
    }

    private const val ZWJ = 0x200D
    private const val VS_TEXT = 0xFE0E
    private const val VS_EMOJI = 0xFE0F
    private const val KEYCAP = 0x20E3
    private const val RI_FIRST = 0x1F1E6
    private const val RI_LAST = 0x1F1FF
    private const val TONE_FIRST = 0x1F3FB
    private const val TONE_LAST = 0x1F3FF
    private const val TAG_FIRST = 0xE0020
    private const val TAG_LAST = 0xE007E
    private const val TAG_END = 0xE007F

    /** As faixas dos pictogramas, aos pares (primeiro e último), em ordem. */
    private val PICTOGRAPHIC = intArrayOf(
        0x00A9, 0x00A9, 0x00AE, 0x00AE, 0x203C, 0x203C, 0x2049, 0x2049, 0x2122, 0x2122,
        0x2139, 0x2139, 0x2194, 0x2199, 0x21A9, 0x21AA, 0x231A, 0x231B, 0x2328, 0x2328,
        0x2388, 0x2388, 0x23CF, 0x23CF, 0x23E9, 0x23F3, 0x23F8, 0x23FA, 0x24C2, 0x24C2,
        0x25AA, 0x25AB, 0x25B6, 0x25B6, 0x25C0, 0x25C0, 0x25FB, 0x25FE, 0x2600, 0x2605,
        0x2607, 0x2612, 0x2614, 0x2685, 0x2690, 0x2705, 0x2708, 0x2712, 0x2714, 0x2714,
        0x2716, 0x2716, 0x271D, 0x271D, 0x2721, 0x2721, 0x2728, 0x2728, 0x2733, 0x2734,
        0x2744, 0x2744, 0x2747, 0x2747, 0x274C, 0x274C, 0x274E, 0x274E, 0x2753, 0x2755,
        0x2757, 0x2757, 0x2763, 0x2767, 0x2795, 0x2797, 0x27A1, 0x27A1, 0x27B0, 0x27B0,
        0x27BF, 0x27BF, 0x2934, 0x2935, 0x2B05, 0x2B07, 0x2B1B, 0x2B1C, 0x2B50, 0x2B50,
        0x2B55, 0x2B55, 0x3030, 0x3030, 0x303D, 0x303D, 0x3297, 0x3297, 0x3299, 0x3299,
        0x1F000, 0x1F0FF, 0x1F10D, 0x1F10F, 0x1F12F, 0x1F12F, 0x1F16C, 0x1F171, 0x1F17E, 0x1F17F,
        0x1F18E, 0x1F18E, 0x1F191, 0x1F19A, 0x1F1AD, 0x1F1E5, 0x1F201, 0x1F20F, 0x1F21A, 0x1F21A,
        0x1F22F, 0x1F22F, 0x1F232, 0x1F23A, 0x1F23C, 0x1F23F, 0x1F249, 0x1F3FA, 0x1F400, 0x1F53D,
        0x1F546, 0x1F64F, 0x1F680, 0x1F6FF, 0x1F774, 0x1F77F, 0x1F7D5, 0x1F7FF, 0x1F80C, 0x1F80F,
        0x1F848, 0x1F84F, 0x1F85A, 0x1F85F, 0x1F888, 0x1F88F, 0x1F8AE, 0x1F8FF, 0x1F90C, 0x1F93A,
        0x1F93C, 0x1F945, 0x1F947, 0x1FAFF, 0x1FC00, 0x1FFFD,
    )

    /** O emoji guardado na chave do ícone, ou null quando a chave é de um ícone do Cryo (ou está estragada). */
    fun of(iconKey: String): String? {
        if (!iconKey.startsWith(PREFIX)) return null
        val e = iconKey.removePrefix(PREFIX)
        return if (key(e) == PREFIX + e) e else null
    }

    fun isEmoji(iconKey: String): Boolean = of(iconKey) != null

    /**
     * O último emoji (o último "caractere que se vê") do que foi digitado: no campo, um emoji novo troca o anterior. Um
     * emoji pode ter vários caracteres por dentro (o tom de pele, a bandeira, a família): conta como um só.
     */
    fun lastGrapheme(text: String): String {
        val s = text.trimEnd()
        if (s.isEmpty()) return ""
        val it = BreakIterator.getCharacterInstance()
        it.setText(s)
        val end = it.last()
        val start = it.previous()
        val g = if (start == BreakIterator.DONE) s else s.substring(start, end)
        return if (g.isBlank()) "" else g
    }

    /**
     * O filtro B (a prévia aprovada): cada ponto do emoji vira a cor do ícone, com a transparência que sobra depois de
     * tirar 0,62 da claridade dele. O escuro fica com a cor inteira; o claro, mais transparente; o que já era
     * transparente continua. [argb] é a cor do ponto sem a transparência multiplicada (como o Android devolve).
     */
    fun toneAlpha(argb: Int): Int {
        val a = (argb ushr 24) and 0xFF
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        val lum = 0.299f * r + 0.587f * g + 0.114f * b
        return Math.round(a - TONE * lum).coerceIn(0, 255)
    }
}
