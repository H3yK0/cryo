// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.domain.EmojiIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Test

/** RF-AJU-16 e DAD-19 (2.0, LA4): o emoji como ícone da categoria, em regra pura (sem Android). */
class EmojiIconTest {
    @Test fun guardaELeOEmoji() {
        for (e in listOf("🍕", "☕", "👍🏽", "🇧🇷", "👨‍👩‍👧", "❤️")) {
            val key = EmojiIcon.key(e)
            assertEquals("emoji:$e", key)
            assertEquals(e, EmojiIcon.of(key!!))
            assertTrue(EmojiIcon.isEmoji(key))
        }
        // Os espaços das pontas não entram na chave.
        assertEquals("emoji:🍕", EmojiIcon.key("  🍕 "))
    }

    @Test fun recusaOQueNaoEUmEmoji() {
        assertNull(EmojiIcon.key(""))
        assertNull(EmojiIcon.key("   "))
        assertNull(EmojiIcon.key("🍕 🍔"))
        assertNull(EmojiIcon.key("🍕\n🍔"))
        assertNull(EmojiIcon.key("\u0007"))
        assertNull(EmojiIcon.key("🍕".repeat(13))) // 26 caracteres: mais do que um emoji ocupa
    }

    /**
     * ERR-094: só um emoji de verdade vira ícone. Letra, número, ponto, acento, ideograma, seta ou dois emojis soltos
     * não viram (antes, qualquer texto curto sem espaço virava "ícone"); os emojis do teclado, todos, inclusive o tom de
     * pele, as bandeiras, a tecla, a família, as bandeiras com etiquetas e um emoji mais novo que o Java (U+1FAE9).
     */
    @Test fun soAceitaEmoji() {
        val notEmoji = listOf(
            "A", ".", "1", "é", "中", "AB", "ab", "!", "→", "#", "*", "a🍕", "🍕a", "🍕🍔", "🏽", "🇧", "️", "⃣",
            "‍", "🍕‍", "‍🍕", "1️", "🏴󠁧",
        )
        for (t in notEmoji) {
            assertNull(t, EmojiIcon.key(t))
            assertNull(t, EmojiIcon.of(EmojiIcon.PREFIX + t))
        }
        val emoji = listOf(
            "🍕", "👍🏽", "🇧🇷", "👨‍👩‍👧", "❤️", "❤", "#️⃣", "1️⃣", "1⃣", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", "🏳️‍🌈", "🧑🏽‍💻", "❤️‍🔥", "🐻‍❄️", "☺️",
            "©️", "🕵🏽‍♀️", "🫩",
        )
        for (e in emoji) assertEquals(e, EmojiIcon.of(EmojiIcon.key(e) ?: error("recusou $e")))
    }

    /** A tabela dos pictogramas é a do Java 21 (Unicode 15), ponto a ponto, com o espaço guardado para os emojis novos. */
    @Test fun tabelaIgualADoJava() {
        val java = runCatching { Character::class.java.getMethod("isExtendedPictographic", Int::class.javaPrimitiveType) }.getOrNull()
        Assume.assumeTrue("só com o Java 21 ou mais novo", java != null)
        val wrong = (0..0x10FFFF).filter { (java!!.invoke(null, it) as Boolean) != EmojiIcon.isPictographic(it) }
        assertEquals(emptyList<String>(), wrong.take(10).map { "U+%04X".format(it) })
    }

    @Test fun osIconesDoCryoNaoSaoEmoji() {
        for (k in listOf("restaurant", "pharmacy", "more", "debt", "", "emoji:", "emoji: 🍕", "emoji:🍕 🍔", "Emoji:🍕")) {
            assertNull(k, EmojiIcon.of(k))
            assertFalse(k, EmojiIcon.isEmoji(k))
        }
        // Uma chave estragada (grande demais) não vira emoji: o app mostra o ícone padrão.
        assertNull(EmojiIcon.of("emoji:" + "🍕".repeat(13)))
    }

    @Test fun ficaComOUltimoEmojiDigitado() {
        assertEquals("🍕", EmojiIcon.lastGrapheme("🍕"))
        assertEquals("🍔", EmojiIcon.lastGrapheme("🍕🍔"))
        assertEquals("🍔", EmojiIcon.lastGrapheme("🍕 🍔  "))
        // Um emoji feito de vários caracteres conta como um só: o tom de pele, a bandeira e a família.
        assertEquals("👍🏽", EmojiIcon.lastGrapheme("🍕👍🏽"))
        assertEquals("🇧🇷", EmojiIcon.lastGrapheme("🍕🇧🇷"))
        assertEquals("👨‍👩‍👧", EmojiIcon.lastGrapheme("🍕👨‍👩‍👧"))
        assertEquals("❤️", EmojiIcon.lastGrapheme("🍕❤️"))
        assertEquals("", EmojiIcon.lastGrapheme(""))
        assertEquals("", EmojiIcon.lastGrapheme("   "))
        // O que o campo guarda sempre vira uma chave que serve.
        for (typed in listOf("🍕", "abc🍔", "🇧🇷", "👨‍👩‍👧", "🍕👍🏽")) {
            val g = EmojiIcon.lastGrapheme(typed)
            assertEquals(g, EmojiIcon.of(EmojiIcon.key(g)!!))
        }
    }

    @Test fun filtroB() {
        // O escuro fica com a cor inteira; o branco, quase transparente; o que era transparente continua.
        assertEquals(255, EmojiIcon.toneAlpha(0xFF000000.toInt()))
        assertEquals(97, EmojiIcon.toneAlpha(0xFFFFFFFF.toInt()))
        assertEquals(0, EmojiIcon.toneAlpha(0x00FFFFFF))
        assertEquals(0, EmojiIcon.toneAlpha(0x00000000))
        assertEquals(128, EmojiIcon.toneAlpha(0x80000000.toInt()))
        assertEquals(176, EmojiIcon.toneAlpha(0xFF808080.toInt()))
        // Transparência = 1 − 0,62 × a claridade: quanto mais claro o ponto, mais transparente, nunca mais opaco.
        var last = 256
        for (v in 0..255) {
            val a = EmojiIcon.toneAlpha((0xFF shl 24) or (v shl 16) or (v shl 8) or v)
            assertTrue("$v", a <= last)
            assertTrue("$v", a in 0..255)
            last = a
        }
        // O verde pesa mais que o vermelho, e o vermelho mais que o azul (a claridade que o olho vê).
        val red = EmojiIcon.toneAlpha(0xFFFF0000.toInt())
        val green = EmojiIcon.toneAlpha(0xFF00FF00.toInt())
        val blue = EmojiIcon.toneAlpha(0xFF0000FF.toInt())
        assertTrue(green < red && red < blue)
    }
}
