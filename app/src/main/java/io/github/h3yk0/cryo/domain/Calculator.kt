// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

/**
 * RF-CAL-03 (2.0, LA2): a calculadora do campo de valor. Regra pura, sem Android: a folha (`CalculatorSheet`) só manda as
 * teclas e mostra o que sai daqui.
 *
 * A conta fica guardada do jeito que foi digitada, num texto curto e sempre igual em qualquer língua: os números com o
 * ponto ("32.50"), a porcentagem colada ("10%") e os sinais `+ - * /` ("32.50+18.90"). É esse texto que a folha guarda ao
 * girar o celular; a tela mostra a conta no jeito da língua ([parts]).
 *
 * As contas usam [BigDecimal], com os números exatos: em Double, 0,1 + 0,2 dá 0,30000000000000004 e um centavo podia
 * sumir no arredondamento.
 */
object Calculator {
    /** Os quatro sinais. [code] é o caractere guardado no texto da conta. */
    enum class Op(val code: Char) { PLUS('+'), MINUS('-'), TIMES('*'), DIVIDE('/') }

    /** As teclas da folha (RF-CAL-02). */
    sealed interface Key {
        data class Digit(val d: Int) : Key { init { require(d in 0..9) } }
        data object Point : Key
        data class Sign(val op: Op) : Key
        data object Percent : Key
        data object Delete : Key
        data object Clear : Key
    }

    /** Um pedaço da conta, para a tela: um número (como foi digitado, com o ponto) ou um sinal. */
    sealed interface Part {
        data class Number(val text: String, val percent: Boolean) : Part
        data class Sign(val op: Op) : Part
    }

    /** Por que o resultado não pode ir para o campo. */
    enum class Problem { EMPTY, NEGATIVE, ZERO, DIVIDE_BY_ZERO, TOO_BIG }

    /**
     * O resultado da conta. [cents]: em centésimos, já arredondado no centavo (na unidade, nas moedas sem centavos); null
     * quando não há número para mostrar (conta vazia, divisão por zero, grande demais). [problem] = null: pode ir para o
     * campo.
     */
    data class Result(val cents: Long?, val problem: Problem?) {
        val usable: Boolean get() = problem == null && cents != null
    }

    /** O campo de valor aceita até 12 algarismos (`AmountField`); a calculadora não deixa um número passar disso. */
    const val MAX_INT_DIGITS = 12

    /** Casas depois da vírgula de cada número: sobra para uma taxa ("1,0575") e nunca vira um número sem fim. */
    const val MAX_FRACTION_DIGITS = 6

    /** O tamanho máximo do texto da conta: dá para umas dez parcelas somadas, e a linha da conta nunca fica sem fim. */
    const val MAX_LENGTH = 80

    /** O maior valor que o campo aceita, em unidades da moeda sem os centavos: 12 algarismos digitados. */
    private val FIELD_MAX_MINOR = BigDecimal("999999999999")

    /** As divisões guardam 34 algarismos (como o decimal de 128 bits): 10 ÷ 3 × 3 volta a dar 10 no centavo. */
    private val MC = MathContext(34, RoundingMode.HALF_EVEN)

    private fun isSign(c: Char) = c == '+' || c == '-' || c == '*' || c == '/'

    /** O número que está sendo digitado (o pedaço depois do último sinal), ou "" quando a conta termina num sinal. */
    private fun lastNumber(expr: String): String {
        val i = expr.indexOfLast(::isSign)
        return expr.substring(i + 1)
    }

    /**
     * A conta que a folha mostra ao abrir: o valor que já estava no campo (RF-CAL-02), sem as casas quando é redondo
     * (R$ 1.300,00 → "1300"; R$ 32,50 → "32.50"); vazia quando o campo está zerado.
     */
    fun start(cents: Long, fractionDigits: Int = AppLocale.fractionDigits): String {
        if (cents <= 0L) return ""
        val units = BigDecimal.valueOf(cents).movePointLeft(2)
        val whole = units.stripTrailingZeros().scale() <= 0
        val text = if (whole) units.setScale(0, RoundingMode.UNNECESSARY).toPlainString()
        else units.setScale(fractionDigits.coerceIn(1, 2), RoundingMode.HALF_UP).toPlainString()
        return if (text.length <= MAX_LENGTH) text else ""
    }

    /** A conta depois de uma tecla. Tecla que não faz sentido ali (um sinal no começo, a segunda vírgula) não muda nada. */
    fun press(expr: String, key: Key): String = when (key) {
        Key.Clear -> ""
        Key.Delete -> expr.dropLast(1)
        is Key.Digit -> digit(expr, key.d)
        Key.Point -> point(expr)
        is Key.Sign -> sign(expr, key.op)
        Key.Percent -> percent(expr)
    }

    private fun digit(expr: String, d: Int): String {
        val n = lastNumber(expr)
        if (n.endsWith('%')) return expr // depois do "%", só um sinal
        val c = '0' + d
        if (n == "0") return expr.dropLast(1) + c // sem zero à esquerda: "0" e "5" dá "5"
        val dot = n.indexOf('.')
        if (dot >= 0) {
            if (n.length - dot - 1 >= MAX_FRACTION_DIGITS) return expr
        } else if (n.length >= MAX_INT_DIGITS) return expr
        return if (expr.length < MAX_LENGTH) expr + c else expr
    }

    private fun point(expr: String): String {
        val n = lastNumber(expr)
        if (n.endsWith('%') || '.' in n) return expr
        val add = if (n.isEmpty()) "0." else "."
        return if (expr.length + add.length <= MAX_LENGTH) expr + add else expr
    }

    private fun sign(expr: String, op: Op): String {
        if (expr.isEmpty()) return expr // a conta começa por um número
        val last = expr.last()
        val base = when {
            isSign(last) -> expr.dropLast(1) // trocar o sinal: "5 +" e "×" dá "5 ×"
            last == '.' -> expr.dropLast(1) // "5," e "+" dá "5 +"
            else -> expr
        }
        if (base.isEmpty()) return expr
        return if (base.length < MAX_LENGTH) base + op.code else expr
    }

    private fun percent(expr: String): String {
        val n = lastNumber(expr)
        if (n.isEmpty() || n.endsWith('%')) return expr
        val base = if (n.endsWith('.')) expr.dropLast(1) else expr
        return if (base.length < MAX_LENGTH) "$base%" else expr
    }

    /** Os pedaços da conta, na ordem em que foram digitados. Um sinal no fim também aparece (a pessoa ainda vai digitar). */
    fun parts(expr: String): List<Part> {
        val out = ArrayList<Part>()
        val sb = StringBuilder()
        fun flush() {
            if (sb.isEmpty()) return
            val pct = sb.endsWith('%')
            out += Part.Number(if (pct) sb.substring(0, sb.length - 1) else sb.toString(), pct)
            sb.clear()
        }
        for (c in expr) {
            if (isSign(c)) {
                flush()
                out += Part.Sign(Op.entries.first { it.code == c })
            } else sb.append(c)
        }
        flush()
        return out
    }

    /**
     * O resultado da conta (RF-CAL-03): × e ÷ antes de + e −, da esquerda para a direita, como na calculadora do celular.
     *
     * A porcentagem também como no celular: depois de + ou −, ela é uma parte de tudo o que veio antes (100 + 10% = 110;
     * 100 − 10% = 90); depois de × ou ÷, ou sozinha, ela é só o número dividido por 100 (50 × 10% = 5; 50 ÷ 10% = 500).
     * Um sinal no fim é ignorado: "32,50 +" mostra 32,50 enquanto a pessoa digita o próximo número.
     */
    fun evaluate(expr: String, fractionDigits: Int = AppLocale.fractionDigits): Result {
        val parts = parts(expr).let { if (it.lastOrNull() is Part.Sign) it.dropLast(1) else it }
        if (parts.isEmpty()) return Result(null, Problem.EMPTY)
        var total = BigDecimal.ZERO // a soma dos trechos já fechados (cada trecho é uma sequência de × e ÷)
        var term = BigDecimal.ZERO // o trecho de agora
        var negative = false // o sinal do trecho de agora
        var op: Op? = null
        for (p in parts) {
            if (p is Part.Sign) { op = p.op; continue }
            val n = p as Part.Number
            val raw = n.text.toBigDecimalOrNull() ?: return Result(null, Problem.EMPTY)
            when (op) {
                null -> term = if (n.percent) raw.movePointLeft(2) else raw
                Op.PLUS, Op.MINUS -> {
                    total = if (negative) total - term else total + term
                    negative = op == Op.MINUS
                    term = if (n.percent) total.multiply(raw).movePointLeft(2) else raw
                }
                Op.TIMES -> term = term.multiply(if (n.percent) raw.movePointLeft(2) else raw)
                Op.DIVIDE -> {
                    val d = if (n.percent) raw.movePointLeft(2) else raw
                    if (d.signum() == 0) return Result(null, Problem.DIVIDE_BY_ZERO)
                    term = term.divide(d, MC)
                }
            }
        }
        total = if (negative) total - term else total + term
        val fd = fractionDigits.coerceIn(0, 2)
        val minor = total.setScale(fd, RoundingMode.HALF_UP).movePointRight(fd) // em unidades sem casas: centavos, ou ienes
        if (minor.abs() > FIELD_MAX_MINOR) return Result(null, Problem.TOO_BIG)
        val cents = minor.toLong() * pow10(2 - fd)
        return when {
            cents < 0L -> Result(cents, Problem.NEGATIVE)
            cents == 0L -> Result(0L, Problem.ZERO)
            else -> Result(cents, null)
        }
    }

    private fun pow10(n: Int): Long { var r = 1L; repeat(n) { r *= 10 }; return r }

    /**
     * Um número da conta no jeito da língua (RF-CAL-04): a vírgula ou o ponto, o separador de milhar e as casas como foram
     * digitadas ("1250.5" → "1.250,5" em português, "1,250.5" em inglês; "12." → "12,").
     */
    fun formatNumber(text: String, locale: Locale = AppLocale.locale): String {
        val dot = text.indexOf('.')
        val intPart = if (dot >= 0) text.substring(0, dot) else text
        val frac = if (dot >= 0) text.substring(dot + 1) else null
        val nf = NumberFormat.getIntegerInstance(locale).apply { isGroupingUsed = true }
        val head = intPart.toBigIntegerOrNull()?.let { synchronized(nf) { nf.format(it) } } ?: intPart
        if (frac == null) return head
        val sym = DecimalFormatSymbols.getInstance(locale)
        val zero = sym.zeroDigit
        val tail = if (zero == '0') frac else frac.map { if (it in '0'..'9') zero + (it - '0') else it }.joinToString("")
        return head + sym.decimalSeparator + tail
    }

    /** O separador decimal da língua (a tecla da vírgula mostra este). */
    fun decimalSeparator(locale: Locale = AppLocale.locale): Char = DecimalFormatSymbols.getInstance(locale).decimalSeparator

    /** O sinal de cada operação, como as calculadoras mostram (o menos de verdade, "−", e não o hífen). */
    fun symbol(op: Op): String = when (op) {
        Op.PLUS -> "+"
        Op.MINUS -> "−"
        Op.TIMES -> "×"
        Op.DIVIDE -> "÷"
    }

    /** A conta inteira no jeito da língua, com espaços em volta dos sinais ("32,50 + 18,90"). */
    fun display(expr: String, locale: Locale = AppLocale.locale): String =
        parts(expr).joinToString(" ") { p ->
            when (p) {
                is Part.Number -> formatNumber(p.text, locale) + if (p.percent) "%" else ""
                is Part.Sign -> symbol(p.op)
            }
        }
}
