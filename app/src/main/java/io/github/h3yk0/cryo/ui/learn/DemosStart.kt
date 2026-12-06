// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Calculator
import io.github.h3yk0.cryo.domain.CardMath
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.PhraseParser
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SampleScale
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.CalculatorContent
import io.github.h3yk0.cryo.ui.components.Source
import io.github.h3yk0.cryo.ui.components.calcMark
import io.github.h3yk0.cryo.ui.screens.TourExamples
import io.github.h3yk0.cryo.ui.tx.QuickConfirmContent
import io.github.h3yk0.cryo.ui.tx.TxDraft
import io.github.h3yk0.cryo.ui.tx.TxForm
import io.github.h3yk0.cryo.ui.tx.parseContext

/*
 * RF-GUI-09 (2.0, LA5): as demonstrações das lições de "Começar" com cena própria: anotar por frase (a da prévia
 * aprovada pelo Hanry em 05/12/2026, com os mesmos tempos) e a calculadora do campo de valor. Cada uma é um roteiro
 * (os passos com as legendas, a câmera, o dedo e os toques) e uma cena que só depende do instante.
 */

/** O lançamento "salvo" pela demonstração, só na memória (id negativo: nunca o de uma linha do banco). */
private fun TxDraft.demoTx(input: DemoInput, id: Long): Tx {
    val card = (source as? Source.Card)?.id
    return Tx(
        id = id, type = type, amount = amount, date = date, description = description.trim(), categoryId = categoryId,
        accountId = (source as? Source.Acc)?.id, cardId = card,
        invoiceYm = card?.let { input.l.card[it] }?.let { CardMath.invoiceFor(it, date).key() },
    )
}

/* ====================================== Anotar por frase ====================================== */

/**
 * PHRASE: a frase do almoço (a mesma do passeio, na língua e na moeda da pessoa) escrita no campo do Início, a folha
 * "Confira o lançamento" com o que o Cryo entendeu (a categoria aprendida com os lançamentos da pessoa) e o gasto
 * entrando nas últimas movimentações, com o saldo de depois.
 */
fun phraseDemo(input: DemoInput): Demo {
    val l = input.l
    val phrase = TourExamples.lunchPhrase()
    // A frase entendida como no app, com a conta da demonstração como a principal (pode ser a dos exemplos).
    val parsed = PhraseParser(l.parseContext(input.settings.copy(defaultAccountId = input.data.account))).parse(phrase)
    val draft = TxDraft(
        type = parsed.type, amount = parsed.amount ?: 0, description = parsed.description, categoryId = parsed.categoryId,
        source = parsed.cardId?.let { Source.Card(it) } ?: Source.Acc(parsed.accountId ?: input.data.account),
        installments = parsed.installments, date = parsed.date,
    )
    val newTx = draft.demoTx(input, -1)
    val after = input.with { it.plusTx(newTx) }

    val tapField = 1700
    val typeA = 2900
    val typeB = 4900
    val tapSend = 6200
    val openA = 6400
    val openB = 7000
    val tapSave = 11300
    val closeA = 11500
    val closeB = 12000
    val steps = listOf(
        DemoStep(Res.s(R.string.demo_phrase_1), 2600, 2000),
        DemoStep(Res.s(R.string.demo_phrase_2), 5600, 5300),
        DemoStep(Res.s(R.string.demo_phrase_3), 7000, 6150),
        DemoStep(Res.s(R.string.demo_phrase_4), 10300, 9800),
        DemoStep(Res.s(R.string.demo_phrase_5, Res.s(R.string.wallet_salvar)), 12000, 11250),
        DemoStep(Res.s(R.string.demo_phrase_6), 15600, 14800),
    )
    val cams = listOf(
        DemoCam(0, null), DemoCam(500, null),
        DemoCam(1300, "phrase", 1.4f, ax = .35f, fit = false), DemoCam(5300, "phrase", 1.4f, ax = .35f, fit = false),
        DemoCam(5900, "phrase", 1.12f), DemoCam(6400, "phrase", 1.12f),
        DemoCam(7200, "sheetView", 1f, ay = .35f),
        DemoCam(7900, "form", 1.1f, ay = .4f), DemoCam(10300, "form", 1.1f, ay = .4f),
        DemoCam(10900, "save", 1.1f), DemoCam(11450, "save", 1.1f),
        DemoCam(12700, "recent", 1f, ay = .75f), DemoCam(15600, "recent", 1f, ay = .75f),
    )
    // O dedo passa pelo valor, pela categoria e pela conta (as marcas do próprio formulário) enquanto a legenda os cita.
    // Na conta, em cima da que o Cryo escolheu (nunca entre duas, o que pareceria um toque em outra).
    val chosen = when (val src = draft.source) {
        is Source.Acc -> "acc${src.id}"
        is Source.Card -> "card${src.id}"
        null -> "source"
    }
    val finger = listOf(
        DemoPt(0, "phrase", .4f, 3.5f, alpha = 0f), DemoPt(900, "phrase", .4f, 3f, alpha = 0f),
        DemoPt(1500, "phrase", .35f, .5f), DemoPt(2100, "phrase", .35f, .5f),
        DemoPt(2700, "phrase", .6f, 2.6f, alpha = 0f),
        DemoPt(5300, "send", .5f, 2.5f, alpha = 0f), DemoPt(5900, "send"), DemoPt(6500, "send"),
        DemoPt(6800, "send", .5f, 1.5f, alpha = 0f),
        DemoPt(7500, "amount", .7f, 1.2f, alpha = 0f), DemoPt(7900, "amount", .6f, .55f), DemoPt(8500, "amount", .6f, .55f),
        DemoPt(8900, "category", .3f, .5f), DemoPt(9300, "category", .3f, .5f),
        DemoPt(9700, chosen, .55f, .55f), DemoPt(10200, chosen, .55f, .55f),
        DemoPt(10900, "save", .6f, .5f), DemoPt(11600, "save", .6f, .5f),
        DemoPt(12100, "save", .7f, 2f, alpha = 0f),
    )
    val saved = Res.s(R.string.tx_registrada, Res.s(R.string.wallet_despesa), Money.format(draft.amount))
    return Demo(Lesson.PHRASE, steps, cams, finger, listOf(tapField, tapSend, tapSave)) { t ->
        val text = if (t >= closeA) "" else typed(phrase, lin(t, typeA, typeB))
        val focused = t in (tapField + 60) until (tapSend + 100)
        val done = t >= closeB - 100
        val glow = if (t < 13000) 1f else lerp(1f, .3f, lin(t, 13000, 15000))
        TabScene(
            input, Routes.HOME,
            overlay = {
                SheetOverlay(sheetAt(t, openA, openB, closeA, closeB)) {
                    QuickConfirmContent(
                        draft, l, Res.s(R.string.quick_confira_lancamento), NoOp, NoOp,
                        formModifier = Modifier.anchor("form"), saveModifier = Modifier.anchor("save"),
                    )
                }
            },
        ) {
            HomeContent(if (done) after else input, text, focused, if (done) newTx else null, glow)
            DemoSnackbar(saved, if (done) seg(t, closeB - 100, closeB + 300) else 0f, Res.s(R.string.wallet_desfazer))
        }
    }
}

/* ================================= A calculadora do campo de valor ================================= */

/**
 * CALCULATOR: "Lançar" no Início, o Novo lançamento de verdade, o botão da calculadora no canto do valor, a conta
 * digitada tecla por tecla (32,50 + 18,90 na escala da moeda da pessoa) e o "Usar" levando o resultado ao campo.
 */
fun calculatorDemo(input: DemoInput): Demo {
    val l = input.l
    val a = SampleScale.m(32_50)
    val b = SampleScale.m(18_90)
    // As teclas da conta, tiradas do próprio texto da calculadora ("32.50" → 3, 2, vírgula, 5, 0).
    fun keysOf(cents: Long): List<Calculator.Key> = Calculator.start(cents).map { ch ->
        if (ch.isDigit()) Calculator.Key.Digit(ch - '0') else Calculator.Key.Point
    }
    val keys = keysOf(a) + Calculator.Key.Sign(Calculator.Op.PLUS) + keysOf(b)
    val exprs = keys.runningFold("") { e, k -> Calculator.press(e, k) }
    val full = exprs.last()
    val sum = Calculator.evaluate(full).cents ?: (a + b)
    val empty = TxDraft(type = TxType.EXPENSE, date = l.today, source = Source.Acc(input.data.account))
    val filled = TxDraft(type = TxType.EXPENSE, amount = sum, date = l.today, source = Source.Acc(input.data.account))

    val tapNew = 1800
    val trA = 2100
    val trB = 2550
    val tapCalc = 4300
    val openA = 4500
    val openB = 5100
    val keyA = 5800
    val keyStep = 360
    val keyTimes = keys.indices.map { keyA + it * keyStep }
    val lastKey = keyTimes.last()
    val tapUse = lastKey + 1400
    val closeA = tapUse + 200
    val closeB = closeA + 500
    val end = closeB + 3500
    val steps = listOf(
        DemoStep(Res.s(R.string.demo_home_tap, Res.s(R.string.home_shortcut_new)), 2500, 1750),
        DemoStep(Res.s(R.string.demo_calc_2), 5300, 4250),
        // A conta da legenda sempre da esquerda para a direita (em árabe e hebraico, como no teclado da calculadora).
        DemoStep(Res.s(R.string.demo_calc_3, "⁦" + Calculator.display(full) + "⁩"), lastKey + 600, lastKey + 300),
        DemoStep(Res.s(R.string.demo_tap, Res.s(R.string.calc_use, Money.format(sum))), closeB, tapUse - 50),
        DemoStep(Res.s(R.string.demo_calc_5), end, closeB + 2000),
    )
    val cams = listOf(
        DemoCam(0, null), DemoCam(400, null),
        DemoCam(1200, "sc0", 1.6f), DemoCam(2000, "sc0", 1.6f),
        DemoCam(2600, null),
        DemoCam(3300, "amount", 1.3f, ax = .62f), DemoCam(4500, "amount", 1.3f, ax = .62f),
        DemoCam(5300, "sheetView", 1f, ay = .5f), DemoCam(lastKey + 100, "sheetView", 1f, ay = .5f),
        DemoCam(lastKey + 500, "calc_display", 1.25f), DemoCam(lastKey + 900, "calc_display", 1.25f),
        DemoCam(tapUse - 300, "calc_use", 1.2f), DemoCam(tapUse + 100, "calc_use", 1.2f),
        DemoCam(closeB + 400, "amount", 1.3f, ax = .5f), DemoCam(end, "amount", 1.3f, ax = .5f),
    )
    val finger = buildList {
        add(DemoPt(0, "sc0", .5f, 4f, alpha = 0f)); add(DemoPt(800, "sc0", .5f, 3f, alpha = 0f))
        add(DemoPt(1500, "sc0", .5f, .45f)); add(DemoPt(2050, "sc0", .5f, .45f))
        add(DemoPt(2400, "sc0", .6f, 1.5f, alpha = 0f))
        add(DemoPt(3400, "calc", .5f, 2.5f, alpha = 0f)); add(DemoPt(4000, "calc", .5f, .5f)); add(DemoPt(4450, "calc", .5f, .5f))
        add(DemoPt(4800, "calc", .5f, 2f, alpha = 0f))
        val first = calcMark(keys.first())
        add(DemoPt(keyA - 400, first, .5f, 1.8f, alpha = 0f))
        keys.forEachIndexed { i, k ->
            val m = calcMark(k)
            add(DemoPt(keyTimes[i] - 140, m))
            add(DemoPt(keyTimes[i] + 60, m))
        }
        add(DemoPt(lastKey + 400, calcMark(keys.last()), .6f, 1.6f, alpha = 0f))
        add(DemoPt(tapUse - 500, "calc_use", .5f, 2f, alpha = 0f)); add(DemoPt(tapUse - 200, "calc_use", .5f, .5f))
        add(DemoPt(tapUse + 150, "calc_use", .5f, .5f)); add(DemoPt(tapUse + 500, "calc_use", .6f, 2f, alpha = 0f))
    }
    val taps = listOf(tapNew, tapCalc) + keyTimes + tapUse
    // O resultado já no campo: o destaque fica até o fim (e no quadro parado do fim).
    val spots = listOf(DemoSpot("amount", closeB + 300, end + DemoSpot.FADE))
    val label = Res.s(R.string.amount_label)
    return Demo(Lesson.CALCULATOR, steps, cams, finger, taps, spots) { t ->
        val d = if (t >= closeA) filled else empty
        val typedKeys = keyTimes.count { t >= it }
        Box(Modifier.fillMaxSize()) {
            ScreenSwap(
                seg(t, trA, trB),
                from = { TabScene(input, Routes.HOME) { HomeContent(input) } },
                to = {
                    val problem = d.problem()
                    EditorScene(Res.s(R.string.tx_novo_lancamento), canSave = problem == null, problem = problem) {
                        TxForm(d, l, compact = false, calculatorModifier = Modifier.anchor("calc"))
                        Spacer(Modifier.height(24.dp))
                    }
                },
            )
            SheetOverlay(sheetAt(t, openA, openB, closeA, closeB)) {
                CalculatorContent(exprs[typedKeys], label, onKey = {}, onUse = {})
            }
        }
    }
}
