// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.domain.AppLocale
import io.github.h3yk0.cryo.domain.Calculator
import io.github.h3yk0.cryo.domain.Calculator.Key
import io.github.h3yk0.cryo.domain.Calculator.Op
import io.github.h3yk0.cryo.domain.Calculator.Problem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale
import kotlin.random.Random

/** RF-CAL-03 e RF-CAL-04 (2.0, LA2): as regras da calculadora do campo de valor, sem Android. */
class CalculatorTest {
    @Before fun setUp() = AppLocale.reset()

    /** O resultado em centésimos (o que vai para o campo), ou falha se a conta não puder ser usada. */
    private fun cents(expr: String, fractionDigits: Int = 2): Long {
        val r = Calculator.evaluate(expr, fractionDigits)
        assertTrue("$expr: ${r.problem}", r.usable)
        return r.cents!!
    }

    /** Digita as teclas como a pessoa digitaria: "32,50+18,9" vira as teclas 3, 2, vírgula, 5, 0, +, 1, 8, vírgula, 9. */
    private fun type(keys: String, from: String = ""): String = keys.fold(from) { e, c ->
        Calculator.press(
            e,
            when (c) {
                in '0'..'9' -> Key.Digit(c - '0')
                ',' -> Key.Point
                '+' -> Key.Sign(Op.PLUS)
                '-' -> Key.Sign(Op.MINUS)
                '*' -> Key.Sign(Op.TIMES)
                '/' -> Key.Sign(Op.DIVIDE)
                '%' -> Key.Percent
                '<' -> Key.Delete
                'C' -> Key.Clear
                else -> error("tecla $c")
            },
        )
    }

    @Test fun oExemploDoPrd() {
        val e = type("32,50+18,90")
        assertEquals("32.50+18.90", e)
        assertEquals(5_140L, cents(e))
    }

    /** Vezes e dividido antes de mais e menos; do mesmo nível, da esquerda para a direita. */
    @Test fun aOrdemDasContas() {
        assertEquals(1_400L, cents("2+3*4"))
        assertEquals(800L, cents("10-4/2"))
        assertEquals(2_600L, cents("2*3+4*5"))
        assertEquals(5_000L, cents("100/4*2"))
        assertEquals(500L, cents("10-3-2"))
        assertEquals(2_000L, cents("100/10/0.5"))
    }

    /** A porcentagem como no celular: depois de + ou −, uma parte do que veio antes; depois de × ou ÷, o número ÷ 100. */
    @Test fun porcentagemComoNoCelular() {
        assertEquals(11_000L, cents("100+10%"))
        assertEquals(9_000L, cents("100-10%"))
        assertEquals(500L, cents("50*10%"))
        assertEquals(50_000L, cents("50/10%"))
        assertEquals(10L, cents("10%"))
        // A parte é de tudo o que veio antes: 200 − 50 = 150, e 10% de 150 = 15.
        assertEquals(16_500L, cents("200-50+10%"))
        // Depois do ×, a porcentagem é só o número: 3 × 0,10 = 0,30.
        assertEquals(230L, cents("2+3*10%"))
        // A gorjeta: 86,40 + 10%.
        assertEquals(9_504L, cents("86.40+10%"))
    }

    /** Os números exatos (sem os erros do Double) e o arredondamento no centavo, para cima a partir da metade. */
    @Test fun arredondaNoCentavo() {
        assertEquals(333L, cents("10/3"))
        assertEquals(667L, cents("20/3"))
        assertEquals(1_000L, cents("10/3*3"))
        assertEquals(30L, cents("0.1+0.2"))
        // Em Double, 1,005 é 1,00499999...: arredondava para 1,00. Exato, a metade sobe: 1,01.
        assertEquals(101L, cents("1.005*1"))
        assertEquals(1L, cents("0.005"))
        assertEquals(Problem.ZERO, Calculator.evaluate("0.004", 2).problem)
    }

    /** No iene e no won (sem centavos), o resultado é arredondado na unidade e guardado em centésimos (DAD-01). */
    @Test fun ieneEWonNaUnidade() {
        assertEquals(3_300L, cents("100/3", fractionDigits = 0))
        assertEquals(125_100L, cents("1250.6", fractionDigits = 0))
        assertEquals(11_000L, cents("100+10%", fractionDigits = 0))
        assertEquals(Problem.ZERO, Calculator.evaluate("0.4", 0).problem)
    }

    /** O campo aceita até 12 algarismos: o resultado que passa disso não pode ir para ele, e o número não cresce além. */
    @Test fun oLimiteDoCampo() {
        assertEquals(999_999_999_999L, cents("9999999999.99"))
        assertEquals(Problem.TOO_BIG, Calculator.evaluate("9999999999.99+0.01", 2).problem)
        assertNull(Calculator.evaluate("9999999999.99+0.01", 2).cents)
        // Sem centavos, 12 algarismos inteiros.
        assertEquals(99_999_999_999_900L, cents("999999999999", fractionDigits = 0))
        assertEquals(Problem.TOO_BIG, Calculator.evaluate("999999999999+1", 0).problem)
        // O 13º algarismo de um número não entra; o 7º depois da vírgula também não.
        assertEquals("123456789012", type("1234567890123"))
        assertEquals("1.123456", type("1,1234567"))
        // Uma conta enorme não trava nem dá a volta: só não pode ser usada.
        val huge = type("999999999999*999999999999*999999999999*999999999999")
        assertEquals(Problem.TOO_BIG, Calculator.evaluate(huge, 2).problem)
    }

    @Test fun divisaoPorZero() {
        assertEquals(Problem.DIVIDE_BY_ZERO, Calculator.evaluate("5/0", 2).problem)
        assertEquals(Problem.DIVIDE_BY_ZERO, Calculator.evaluate("5/0%", 2).problem)
        assertEquals(Problem.DIVIDE_BY_ZERO, Calculator.evaluate("5/0.", 2).problem)
        assertNull(Calculator.evaluate("5/0", 2).cents)
        assertFalse(Calculator.evaluate("5/0", 2).usable)
    }

    /** Negativo ou zero não vai para o campo (ele só aceita valores acima de zero), mas o número aparece. */
    @Test fun negativoZeroEVazio() {
        val neg = Calculator.evaluate("5-10", 2)
        assertEquals(Problem.NEGATIVE, neg.problem)
        assertEquals(-500L, neg.cents)
        assertEquals(Problem.ZERO, Calculator.evaluate("5-5", 2).problem)
        assertEquals(Problem.ZERO, Calculator.evaluate("0", 2).problem)
        assertEquals(Problem.EMPTY, Calculator.evaluate("", 2).problem)
        assertNull(Calculator.evaluate("", 2).cents)
    }

    /** Um sinal no fim não conta: "32,50 +" mostra 32,50 enquanto a pessoa digita o próximo número. */
    @Test fun sinalNoFimNaoConta() {
        assertEquals(3_250L, cents("32.5+"))
        assertEquals(3_250L, cents("32.5*"))
    }

    @Test fun asTeclas() {
        // Sem zero à esquerda; a vírgula no começo vira "0,".
        assertEquals("5", type("005"))
        assertEquals("0.5", type(",5"))
        assertEquals("5+0.5", type("5+,5"))
        assertEquals("0.05", type("0,05"))
        // A segunda vírgula do mesmo número não entra.
        assertEquals("1.5", type("1,,5"))
        assertEquals("1.55", type("1,5,5"))
        // A conta começa por um número; um sinal depois de outro troca o sinal.
        assertEquals("", type("+*-/%"))
        assertEquals("5*", type("5+*"))
        assertEquals("5-3", type("5+-3"))
        // "5," e um sinal: a vírgula solta some.
        assertEquals("5+", type("5,+"))
        assertEquals("5%", type("5,%"))
        // Porcentagem só depois de um número, uma vez; depois dela, só um sinal.
        assertEquals("5+", type("5+%"))
        assertEquals("10%", type("10%%"))
        assertEquals("10%", type("10%3"))
        assertEquals("10%", type("10%,"))
        assertEquals("10%+3", type("10%+3"))
        // Apagar tira o último caractere; limpar tira tudo.
        assertEquals("32.5", type("32,50<"))
        assertEquals("32+", type("32+1<"))
        assertEquals("10", type("10%<"))
        assertEquals("", type("<<<"))
        assertEquals("", type("32+18C"))
        assertEquals("7", type("32+18C7"))
    }

    @Test fun aContaTemTamanhoMaximo() {
        var e = ""
        repeat(200) { e = type("9+", e) }
        assertTrue(e.length <= Calculator.MAX_LENGTH)
        assertTrue(Calculator.evaluate(e, 2).usable)
    }

    /** RF-CAL-02: a conta começa com o valor que já estava no campo, sem as casas quando é redondo; vazia no zero. */
    @Test fun comecaComOValorDoCampo() {
        assertEquals("32.50", Calculator.start(3_250, 2))
        assertEquals("1300", Calculator.start(130_000, 2))
        assertEquals("0.05", Calculator.start(5, 2))
        assertEquals("", Calculator.start(0, 2))
        assertEquals("", Calculator.start(-500, 2))
        assertEquals("1250", Calculator.start(125_000, 0))
        // E dá o mesmo valor de volta, para qualquer valor do campo.
        val rnd = Random(2026)
        repeat(2_000) {
            val c = rnd.nextLong(1, 999_999_999_999L)
            assertEquals(c, cents(Calculator.start(c, 2)))
        }
        // Continuar a conta a partir do valor do campo.
        assertEquals(5_140L, cents(type("+18,90", Calculator.start(3_250, 2))))
    }

    /** RF-CAL-04: a conta no jeito da língua (vírgula ou ponto, milhar, as casas como foram digitadas). */
    @Test fun aContaNoJeitoDaLingua() {
        val pt = Locale.forLanguageTag("pt-BR")
        val en = Locale.forLanguageTag("en-US")
        val de = Locale.forLanguageTag("de-DE")
        assertEquals("1.250,5 + 10%", Calculator.display("1250.5+10%", pt))
        assertEquals("1,250.5 + 10%", Calculator.display("1250.5+10%", en))
        assertEquals("1.250,5 + 10%", Calculator.display("1250.5+10%", de))
        assertEquals("12,", Calculator.display("12.", pt))
        assertEquals("0,50", Calculator.display("0.50", pt))
        assertEquals("8 − 2 × 3 ÷ 4", Calculator.display("8-2*3/4", pt))
        assertEquals("1.234.567,891", Calculator.display("1234567.891", pt))
        assertEquals(',', Calculator.decimalSeparator(pt))
        assertEquals('.', Calculator.decimalSeparator(en))
        // No árabe, o Cryo usa os algarismos 0–9 (RF-LNG-11): a conta também.
        val ar = Locale.Builder().setLanguage("ar").setRegion("SA").setUnicodeLocaleKeyword("nu", "latn").build()
        val shown = Calculator.display("1250.75*3", ar)
        assertTrue(shown, shown.filter { it.isDigit() }.all { it in '0'..'9' })
        assertTrue(shown, shown.filter { it.isDigit() } == "1250753")
    }

    /** Teclas sorteadas nunca quebram a conta: ela continua bem formada e o resultado sai sem erro. */
    @Test fun teclasSorteadasNuncaQuebram() {
        val others = listOf(
            Key.Point, Key.Percent, Key.Delete,
            Key.Sign(Op.PLUS), Key.Sign(Op.MINUS), Key.Sign(Op.TIMES), Key.Sign(Op.DIVIDE),
        )
        val rnd = Random(4_12_2026)
        val number = Regex("""\d{1,12}(\.\d{0,6})?%?""")
        repeat(2_000) {
            var e = ""
            repeat(rnd.nextInt(1, 120)) {
                // Os números mais vezes que o resto, como numa conta de verdade; limpar, raramente.
                val k = when (rnd.nextInt(100)) {
                    0 -> Key.Clear
                    in 1..60 -> Key.Digit(rnd.nextInt(10))
                    else -> others[rnd.nextInt(others.size)]
                }
                e = Calculator.press(e, k)
                assertTrue(e, e.length <= Calculator.MAX_LENGTH)
                val nums = e.split('+', '-', '*', '/')
                // Nunca começa por um sinal nem tem dois sinais seguidos; o último pedaço pode estar vazio (um sinal no fim).
                nums.dropLast(1).forEach { assertTrue("$e: $it", number.matches(it) && !it.endsWith('.')) }
                assertTrue(e, nums.last().isEmpty() || number.matches(nums.last()))
                val r = Calculator.evaluate(e, 2)
                assertTrue(e, r.problem != null || (r.cents ?: 0) > 0)
                Calculator.display(e, Locale.forLanguageTag("pt-BR"))
            }
        }
    }
}
