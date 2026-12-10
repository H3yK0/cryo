// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import io.github.h3yk0.cryo.domain.Spoken
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.CalculatorContent
import io.github.h3yk0.cryo.ui.components.Motion
import io.github.h3yk0.cryo.ui.components.Source
import io.github.h3yk0.cryo.ui.components.calcMark
import io.github.h3yk0.cryo.ui.screens.TourExamples
import io.github.h3yk0.cryo.ui.tx.QuickConfirmContent
import io.github.h3yk0.cryo.ui.tx.TxDraft
import io.github.h3yk0.cryo.ui.tx.TxForm
import io.github.h3yk0.cryo.ui.tx.TypeSheetContent
import io.github.h3yk0.cryo.ui.tx.VoiceFrame
import io.github.h3yk0.cryo.ui.tx.VoiceSheetBody
import io.github.h3yk0.cryo.ui.tx.parseContext
import io.github.h3yk0.cryo.ui.tx.voiceChipLabels
import io.github.h3yk0.cryo.voice.VoicePhase
import io.github.h3yk0.cryo.voice.VoiceUi
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.components.digitScale

/*
 * RF-GUI-09 (2.0, LA5): as demonstrações das lições de "Começar" com cena própria: anotar por frase (a da prévia
 * aprovada pelo Hanry em 05/12/2026, com os mesmos tempos), falar em vez de digitar e a calculadora do campo de valor. Cada uma é um roteiro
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
 * A frase do almoço (a mesma do passeio, na língua e na moeda da pessoa) entendida como no app, com a conta da
 * demonstração como a principal (pode ser a dos exemplos): o lançamento que a frase cria.
 */
private fun lunchDraft(input: DemoInput): TxDraft {
    val parsed = PhraseParser(input.l.parseContext(input.settings.copy(defaultAccountId = input.data.account)))
        .parse(TourExamples.lunchPhrase())
    return TxDraft(
        type = parsed.type, amount = parsed.amount ?: 0, description = parsed.description, categoryId = parsed.categoryId,
        source = parsed.cardId?.let { Source.Card(it) } ?: Source.Acc(parsed.accountId ?: input.data.account),
        installments = parsed.installments, date = parsed.date,
    )
}

/**
 * PHRASE: a frase do almoço (a mesma do passeio, na língua e na moeda da pessoa) escrita no campo do Início, a folha
 * "Confira o lançamento" com o que o Cryo entendeu (a categoria aprendida com os lançamentos da pessoa) e o gasto
 * entrando nas últimas movimentações, com o saldo de depois.
 */
fun phraseDemo(input: DemoInput): Demo {
    val l = input.l
    val phrase = TourExamples.lunchPhrase()
    val draft = lunchDraft(input)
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
    // O dedo aponta o valor, a categoria e a conta (as marcas do próprio formulário) enquanto a legenda os cita. Ele
    // nunca desliza de uma peça para a outra por cima do resto do formulário (pareceria um toque no que está no
    // caminho): levanta em cada uma e pousa na seguinte, de dentro dela. Na conta, em cima da que o Cryo escolheu
    // (nunca entre duas, o que pareceria um toque em outra). O campo e a setinha ele toca chegando pelo lado.
    val chosen = when (val src = draft.source) {
        is Source.Acc -> "acc${src.id}"
        is Source.Card -> "card${src.id}"
        null -> "source"
    }
    val finger = listOf(
        DemoPt(0, "phrase", 1.1f, .55f, alpha = 0f), DemoPt(900, "phrase", 1.1f, .55f, alpha = 0f),
        DemoPt(1500, "phrase", .35f, .5f), DemoPt(2100, "phrase", .35f, .5f),
        DemoPt(2500, "phrase", .42f, .95f, alpha = 0f),
        DemoPt(5300, "send", 1.8f, .55f, alpha = 0f), DemoPt(5900, "send"), DemoPt(6500, "send"),
        DemoPt(6800, "send", .58f, .95f, alpha = 0f),
        DemoPt(7500, "amount", .66f, .92f, alpha = 0f), DemoPt(7900, "amount", .6f, .55f), DemoPt(8500, "amount", .6f, .55f),
        DemoPt(8700, "amount", .64f, .9f, alpha = 0f),
        DemoPt(8750, "category", .36f, .95f, alpha = 0f), DemoPt(8950, "category", .3f, .5f), DemoPt(9300, "category", .3f, .5f),
        DemoPt(9500, "category", .36f, .9f, alpha = 0f),
        DemoPt(9550, chosen, .6f, .95f, alpha = 0f), DemoPt(9750, chosen, .55f, .55f), DemoPt(10200, chosen, .55f, .55f),
        DemoPt(10400, chosen, .58f, .7f, alpha = 0f),
        // O "Salvar" fica no pé da folha: o dedo vem de baixo, onde não há nada.
        DemoPt(10500, "save", .6f, 1.8f, alpha = 0f), DemoPt(10900, "save", .6f, .5f), DemoPt(11600, "save", .6f, .5f),
        // O dedo sai junto com a folha, antes de ela acabar de descer (fechada, o "Salvar" não está mais na cena).
        DemoPt(closeB - 100, "save", .7f, 2f, alpha = 0f),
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

/* ====================================== Falar em vez de digitar ====================================== */

/**
 * Quanto um cartãozinho do que foi entendido já saltou [ms] milissegundos depois de aparecer: a mesma mola da folha de
 * voz (amortecimento 0,45 e rigidez 420), calculada na mão para a mesma hora dar sempre o mesmo quadro. Passa um pouco
 * de 1 no salto e assenta.
 */
private fun chipPop(ms: Int): Float {
    if (ms <= 0) return 0f
    if (ms >= 1500) return 1f
    val s = ms / 1000f
    val w0 = sqrt(420f)
    val z = .45f
    val wd = w0 * sqrt(1 - z * z)
    return 1f - exp(-z * w0 * s) * (cos(wd * s) + (z * w0 / wd) * sin(wd * s))
}

/**
 * VOICE: o botão do meio da barra (o da voz ou o "+", como a pessoa escolheu, RF-ALC-05), a folha de voz de verdade com
 * a frase do almoço (a mesma do passeio e da frase, na língua e na moeda da pessoa) "ouvida" palavra por palavra (o eco
 * que respira com a voz, um anel a cada sílaba e os cartõezinhos do que o Cryo entende saltando conforme as palavras
 * chegam), o "Salvar" levando o gasto às últimas movimentações e, no fim, o outro gesto do mesmo botão abrindo o campo de
 * escrever. Com a voz, tocar ouve e segurar escreve; com o "+", o contrário: o dedo segura (o anel em volta dele enche)
 * onde a pessoa seguraria.
 */
fun voiceDemo(input: DemoInput): Demo {
    val l = input.l
    val writes = input.settings.barWrites
    val phrase = TourExamples.lunchPhrase()
    // A frase entendida como na folha de verdade (Spoken), com a conta da demonstração como a principal.
    val pctx = l.parseContext(input.settings.copy(defaultAccountId = input.data.account))
    val words = phrase.split(' ').filter { it.isNotBlank() }
    // O que já foi "ouvido" depois de cada palavra e o que o Cryo entende disso: a folha de verdade entende a cada pedaço,
    // e cada cartãozinho salta quando a palavra que o trouxe chega.
    val heard = (0..words.size).map { n -> words.take(n).joinToString(" ") }
    val entriesAt = heard.map { h -> if (h.isBlank()) emptyList() else Spoken.entries(h, pctx).take(1) }
    val labelsAt = entriesAt.map { voiceChipLabels(it.firstOrNull(), pctx) }
    val draft = entriesAt.last().firstOrNull()?.let { TxDraft.fromParsed(it) } ?: TxDraft(type = TxType.EXPENSE, date = l.today)
    if (draft.source == null) draft.source = Source.Acc(input.data.account)
    val drafts = listOf(draft)
    val newTx = draft.demoTx(input, -1)
    val after = input.with { it.plusTx(newTx) }

    // Com a voz, o toque é rápido; com o "+", segurar leva um pouco mais (o anel em volta do dedo enche nesse tempo).
    val gestureA = 2900
    val listenTap = if (writes) gestureA + 900 else gestureA + 300
    val openA = listenTap + 200
    val openB = openA + 600
    val listenAt = openB + 300
    val speakA = listenAt + 500
    val wordAt = words.indices.map { speakA + 150 + it * 520 }
    val speakB = (wordAt.lastOrNull() ?: speakA) + 600
    val doneAt = speakB + 700
    val step2End = speakB + 150
    val step3End = doneAt + 2800
    val tapSave = step3End + 900
    val closeA = tapSave + 200
    val closeB = closeA + 500
    val step4End = closeB + 2300
    val gestureB = step4End + 600
    val typeTap = if (writes) gestureB + 300 else gestureB + 900
    val typeA = typeTap + 200
    val typeB = typeA + 600
    val end = typeB + 2600

    // Um anel a cada sílaba enquanto a pessoa fala, cada um com a força da sua sílaba (um sorteio fixo: o mesmo quadro sempre).
    val rings = buildList {
        var s = speakA + 60
        var k = 0
        while (s < speakB - 150) {
            val h = ((k * 7919 + 13) % 97) / 96f
            add(s to (.35f + .6f * h))
            s += 190 + (80 * h).toInt()
            k++
        }
    }
    // O volume da voz: sobe quando a fala começa, oscila como as sílabas e cai quando ela termina.
    fun level(t: Int): Float {
        val env = seg(t, speakA, speakA + 200) * (1f - seg(t, speakB - 250, speakB + 50))
        val wobble = .5f + .5f * sin(t / 47f) * sin(t / 113f + 1.3f)
        return (.06f + .74f * env * wobble).coerceIn(0f, 1f)
    }
    fun heardAt(t: Int) = wordAt.count { t >= it }
    fun uiAt(t: Int): VoiceUi {
        val phase = when {
            t < listenAt -> VoicePhase.STARTING
            t < speakB + 100 -> VoicePhase.LISTENING
            t < doneAt -> VoicePhase.THINKING
            else -> VoicePhase.DONE
        }
        val syllables = rings.count { t >= it.first }
        return VoiceUi(
            phase, level = level(t), syllables = syllables, strength = rings.getOrNull(syllables - 1)?.second ?: 0f,
            text = heard[heardAt(t)],
        )
    }
    // Desde quando o cartãozinho [label] está à vista com [n] palavras ouvidas (ele salta a partir dali).
    fun chipStart(label: String, n: Int): Int {
        var k = n
        while (k > 1 && label in labelsAt[k - 1]) k--
        return wordAt[k - 1] + 120
    }
    fun frameAt(t: Int): VoiceFrame {
        val n = heardAt(t)
        return VoiceFrame(
            word = { i -> wordAt.getOrNull(i)?.let { Motion.Emphasized.transform(lin(t, it, it + 450)) } ?: 1f },
            rings = rings.filter { t >= it.first && t < it.first + 1100 }
                .map { (s, f) -> LinearOutSlowInEasing.transform((t - s) / 1100f) to f },
            chip = { label -> if (n == 0) 1f else chipPop(t - chipStart(label, n)) },
            shrink = FastOutSlowInEasing.transform(lin(t, doneAt, doneAt + 400)),
        )
    }

    val steps = listOf(
        DemoStep(Res.s(if (writes) R.string.demo_voice_1w else R.string.demo_voice_1), 2700, 1900),
        DemoStep(Res.s(if (writes) R.string.demo_voice_2w else R.string.demo_voice_2), step2End, speakB - 100),
        DemoStep(Res.s(R.string.demo_voice_3), step3End, step3End - 700),
        DemoStep(Res.s(R.string.demo_phrase_5, Res.s(R.string.wallet_salvar)), step4End, step4End - 600),
        DemoStep(Res.s(if (writes) R.string.demo_voice_5w else R.string.demo_voice_5), end, end - 800),
    )
    val cams = listOf(
        DemoCam(0, null), DemoCam(500, null),
        // A barra inteira (o botão "no meio" dela): a cena na largura do palco, presa embaixo.
        DemoCam(1200, "mic", 1f, ay = .2f), DemoCam(openA, "mic", 1f, ay = .2f),
        DemoCam(listenAt, "sheetView", 1f, ay = .45f), DemoCam(doneAt, "sheetView", 1f, ay = .45f),
        DemoCam(doneAt + 600, "sheetView", 1f, ay = .5f), DemoCam(step3End, "sheetView", 1f, ay = .5f),
        DemoCam(tapSave - 400, "voice_save", 1.1f), DemoCam(closeA, "voice_save", 1.1f),
        DemoCam(closeB + 500, "recent", 1f, ay = .75f), DemoCam(step4End, "recent", 1f, ay = .75f),
        DemoCam(gestureB - 200, "mic", 1f, ay = .2f), DemoCam(typeA, "mic", 1f, ay = .2f),
        DemoCam(typeB + 200, "sheetView", 1f, ay = .5f), DemoCam(end, "sheetView", 1f, ay = .5f),
    )
    // O dedo chega por baixo ao botão do meio (no pé da tela, onde não há nada), toca (ou segura), sai e volta para o
    // "Salvar" e, no fim, para o botão de novo. No "Salvar" ele chega pelo lado e levanta ali mesmo: de baixo, passaria
    // por cima do "Falar de novo".
    val finger = listOf(
        DemoPt(0, "mic", .5f, 3f, alpha = 0f), DemoPt(gestureA - 700, "mic", .5f, 2.4f, alpha = 0f),
        DemoPt(gestureA - 100, "mic", .5f, .55f), DemoPt(listenTap + 250, "mic", .5f, .55f),
        DemoPt(listenTap + 650, "mic", .65f, 2f, alpha = 0f),
        DemoPt(tapSave - 800, "voice_save", 1.08f, .55f, alpha = 0f),
        DemoPt(tapSave - 150, "voice_save", .6f, .5f), DemoPt(tapSave + 250, "voice_save", .6f, .5f),
        DemoPt(tapSave + 650, "voice_save", .66f, .92f, alpha = 0f),
        DemoPt(gestureB - 700, "mic", .5f, 2.4f, alpha = 0f),
        DemoPt(gestureB - 100, "mic", .5f, .55f), DemoPt(typeTap + 250, "mic", .5f, .55f),
        DemoPt(typeTap + 650, "mic", .65f, 2f, alpha = 0f),
    )
    val holds = if (writes) listOf(DemoHold(gestureA, listenTap)) else listOf(DemoHold(gestureB, typeTap))
    val spots = listOf(
        DemoSpot("mic", 700, 2700, padX = 6f, round = true),
        DemoSpot("voice_words", doneAt + 150, doneAt + 1350),
        DemoSpot("voice_chips", doneAt + 1450, step3End - 100),
        DemoSpot("type_field", typeB + 300, end + DemoSpot.FADE),
    )
    val savedMsg = Res.s(R.string.tx_registrada, Res.s(R.string.wallet_despesa), Money.format(draft.amount))
    val placeholder = Res.s(R.string.quick_ex_almoco_25_debito)
    return Demo(Lesson.VOICE, steps, cams, finger, listOf(listenTap, tapSave, typeTap), spots, holds) { t ->
        val ui = uiAt(t)
        val done = ui.phase == VoicePhase.DONE
        val saved = t >= closeB - 100
        val glow = if (t < closeB + 1200) 1f else lerp(1f, .3f, lin(t, closeB + 1200, step4End))
        TabScene(
            input, Routes.HOME,
            overlay = {
                SheetOverlay(sheetAt(t, openA, openB, closeA, closeB)) {
                    VoiceSheetBody(
                        ui = ui, kind = input.voice, entries = entriesAt[heardAt(t)], drafts = if (done) drafts else emptyList(),
                        pctx = pctx, onMic = NoOp, onFinish = NoOp, onAgain = NoOp, onCancel = NoOp, onAdjust = NoOp,
                        onEntry = {}, onSave = NoOp, frame = frameAt(t),
                    )
                }
                SheetOverlay(sheetAt(t, typeA, typeB)) {
                    TypeSheetContent(canSend = false, onSend = NoOp) { DemoTypeField(placeholder, focused = t >= typeB - 150) }
                }
            },
        ) {
            HomeContent(if (saved) after else input, extra = if (saved) newTx else null, glow = glow)
            val snack = if (saved) seg(t, closeB - 100, closeB + 300) * (1f - seg(t, step4End - 300, step4End + 100)) else 0f
            DemoSnackbar(savedMsg, snack, Res.s(R.string.wallet_desfazer))
        }
    }
}

/**
 * O campo da folha "Escrever o lançamento" numa cena: o mesmo campo contornado, com o exemplo cinza e, quando [focused],
 * a borda acesa e o cursor no começo, como logo depois de abrir (com o teclado subindo). Não recebe toques nem foco.
 */
@Composable
private fun DemoTypeField(placeholder: String, focused: Boolean) {
    val primary = MaterialTheme.colorScheme.primary
    Box(contentAlignment = Alignment.CenterStart) {
        OutlinedTextField(
            value = "", onValueChange = {}, readOnly = true, singleLine = true,
            placeholder = { Text(placeholder) },
            colors = if (focused) OutlinedTextFieldDefaults.colors(unfocusedBorderColor = primary) else OutlinedTextFieldDefaults.colors(),
            modifier = Modifier.fillMaxWidth(),
        )
        if (focused) Box(Modifier.padding(start = 16.dp).size(2.dp, 22.dp).background(primary))
    }
}

/* ================================= Corrigir ou apagar um lançamento ================================= */

/**
 * O valor do campo depois de cada tecla, para levar [from] a [to] no campo de valor do app (o "caixa eletrônico": cada
 * algarismo entra pela direita e o apagar tira o último): apaga o que vem depois do começo em comum e digita o resto.
 * De 13,07 para 15,07: apaga três vezes (1,30; 0,13; 0,01) e digita 5, 0 e 7 (0,15; 1,50; 15,07). No iene e no won,
 * cada algarismo é uma unidade, como no campo.
 */
internal fun amountKeystrokes(from: Long, to: Long): List<Long> {
    val scale = digitScale()
    fun digits(v: Long) = if (v == 0L) "" else (v / scale).toString()
    val a = digits(from)
    val b = digits(to)
    val common = a.commonPrefixWith(b).length
    val out = ArrayList<Long>()
    for (n in a.length - 1 downTo common) out += (a.take(n).toLongOrNull() ?: 0L) * scale
    for (n in common + 1..b.length) out += b.take(n).toLong() * scale
    return out
}

/**
 * O lançamento que a demonstração de EDIT corrige e apaga: o gasto comum mais recente da pessoa no mês (sem parcelas,
 * sem conta fixa e sem dívida, como o que ela mais corrige), com os dados de [input]. Com "Esconder valores", ou sem um
 * gasto assim no mês, o almoço do passeio, só na memória: o editor mostra o valor sendo mudado, e com os valores
 * escondidos ele nunca é um valor da pessoa (RF-GUI-10).
 */
internal fun editTarget(input: DemoInput): Pair<DemoInput, Tx> {
    val mine = if (input.settings.hideValues) null else input.l.monthTxs(input.today.ym()).firstOrNull {
        it.type == TxType.EXPENSE && !it.date.isAfter(input.today) && it.installmentGroup == null && it.billId == null &&
            it.debtId == null
    }
    if (mine != null) return input to mine
    val lunch = lunchDraft(input).demoTx(input, -1)
    return input.with { it.plusTx(lunch) } to lunch
}

/** O valor corrigido na demonstração: o de antes mais 2 (na escala da moeda da pessoa), como um engano de digitação. */
internal fun editedAmount(amount: Long): Long = amount + SampleScale.m(2_00)

/**
 * EDIT: a aba Extrato com os lançamentos da pessoa, o toque no lançamento ([editTarget]), o Editar lançamento de verdade
 * com o valor corrigido tecla por tecla e o "Salvar alterações"; depois a lixeira, a janela "Apagar lançamento?", a linha
 * saindo da lista e o "Desfazer" da mensagem de baixo trazendo o lançamento de volta.
 */
fun editDemo(input: DemoInput): Demo {
    val (base, target) = editTarget(input)
    val edited = target.copy(amount = editedAmount(target.amount))
    val after = base.with { s -> s.copy(txs = s.txs.map { if (it.id == target.id) edited else it }) }
    // O valor em cada tecla, e o formulário de cada um (o mesmo lançamento aberto, como no editor de verdade).
    val amounts = listOf(target.amount) + amountKeystrokes(target.amount, edited.amount)
    val drafts = amounts.map { a -> TxDraft.fromTx(target).also { it.amount = a } }
    val reopened = TxDraft.fromTx(edited)

    val tapTab = 1800
    val fadeA = 2000
    val fadeB = 2400
    val focusA = 3000
    val focusB = 3600
    val tapRow = 4300
    val in1A = 4500
    val in1B = 4950
    val tapAmount = 6000
    val keyA = 6500
    val keys = amounts.size - 1
    val keyStep = (1500 / keys).coerceIn(140, 240)
    val keyTimes = (0 until keys).map { keyA + it * keyStep }
    val lastKey = keyTimes.last()
    val tapSave = lastKey + 1300
    val out1A = tapSave + 200
    val out1B = out1A + 450
    val snack1B = out1B + 300
    // A mensagem "Alterações salvas" fica um pouco à vista antes do passo de apagar.
    val step3End = snack1B + 1050
    val tapRow2 = step3End + 700
    val in2A = tapRow2 + 200
    val in2B = in2A + 450
    val tapDelete = in2B + 900
    val dlgA = tapDelete + 250
    val dlgB = dlgA + 250
    val tapOk = dlgB + 1200
    // A janela fica à vista até o anel do toque no "Apagar" quase sumir: o anel sai junto com ela, sem ficar boiando
    // por cima das categorias de trás.
    val out2A = tapOk + 250
    val out2B = out2A + 450
    val goneA = out2B + 50
    val goneB = goneA + 400
    val snack2B = goneA + 300
    val step4End = snack2B + 400
    val tapUndo = snack2B + 1300
    val backA = tapUndo + 150
    val backB = backA + 450
    val end = backB + 2600
    val steps = listOf(
        DemoStep(Res.s(R.string.demo_edit_1, Res.s(R.string.tab_transactions)), focusA, 2800),
        DemoStep(Res.s(R.string.demo_edit_2), in1B + 300, tapRow - 60),
        DemoStep(Res.s(R.string.demo_edit_3, Res.s(R.string.tx_salvar_alteracoes)), step3End, tapSave - 60),
        DemoStep(Res.s(R.string.demo_edit_4), step4End, tapOk - 60),
        DemoStep(Res.s(R.string.demo_edit_5, Res.s(R.string.wallet_desfazer)), end, tapUndo - 60),
    )
    val cams = listOf(
        DemoCam(0, null), DemoCam(600, null),
        DemoCam(1200, "tab1", 1.6f), DemoCam(2000, "tab1", 1.6f),
        DemoCam(2600, null), DemoCam(focusA, null),
        DemoCam(focusB + 100, "row", 1.15f), DemoCam(tapRow + 100, "row", 1.15f),
        DemoCam(in1B + 100, null),
        DemoCam(tapAmount - 500, "amount", 1.3f), DemoCam(lastKey + 300, "amount", 1.3f),
        // Depois das teclas, a tela inteira: o valor novo em cima e o "Salvar alterações" embaixo.
        DemoCam(lastKey + 800, null), DemoCam(tapSave + 100, null),
        DemoCam(out1B + 200, null), DemoCam(step3End, null),
        DemoCam(tapRow2 - 300, "row", 1.15f), DemoCam(tapRow2 + 100, "row", 1.15f),
        DemoCam(in2B + 100, null),
        // A câmera recua da lixeira logo no toque, enquanto a janela aparece no meio da tela.
        DemoCam(tapDelete - 500, "delete", 1.6f), DemoCam(tapDelete + 60, "delete", 1.6f),
        DemoCam(dlgB + 80, "dialog", 1.2f), DemoCam(tapOk + 100, "dialog", 1.2f),
        DemoCam(out2B + 200, null), DemoCam(snack2B + 300, null),
        // A câmera sai da mensagem devagar (o anel do toque fica no "Desfazer"); a linha volta à vista nos dois
        // enquadramentos. A mensagem é medida antes de começar a sumir: menor, ela deixaria o zoom cortar os lados.
        DemoCam(tapUndo - 500, "snack", 1.1f), DemoCam(tapUndo + 100, "snack", 1.1f),
        DemoCam(backB + 700, "row", 1.1f), DemoCam(end, "row", 1.1f),
    )
    // O dedo chega pelo lado de cada toque e, depois do toque, levanta ali mesmo (a mensagem e a janela ainda estão na
    // tela quando ele sai). De baixo, ele passaria por cima de outra peça: a linha vizinha, o campo da descrição, as abas
    // do tipo embaixo da lixeira, a tela escurecida embaixo da janela, a barra de baixo embaixo da mensagem. Só a aba e o
    // "Salvar alterações", no pé da tela, ele toca vindo de baixo, onde não há nada. Em árabe, o lado espelha sozinho.
    val finger = listOf(
        DemoPt(0, "tab1", .5f, 3f, alpha = 0f), DemoPt(900, "tab1", .5f, 2.4f, alpha = 0f),
        DemoPt(1500, "tab1", .5f, .45f), DemoPt(1950, "tab1", .5f, .45f),
        DemoPt(2300, "tab1", .6f, 1.6f, alpha = 0f),
        DemoPt(focusB, "row", 1.12f, .55f, alpha = 0f), DemoPt(tapRow - 350, "row", .6f, .5f),
        DemoPt(tapRow + 120, "row", .6f, .5f), DemoPt(tapRow + 450, "row", .66f, .9f, alpha = 0f),
        DemoPt(tapAmount - 650, "amount", 1.12f, .62f, alpha = 0f), DemoPt(tapAmount - 250, "amount", .62f, .62f),
        DemoPt(tapAmount + 150, "amount", .62f, .62f), DemoPt(tapAmount + 450, "amount", .68f, .92f, alpha = 0f),
        DemoPt(lastKey + 600, "save", .55f, 2.4f, alpha = 0f), DemoPt(tapSave - 300, "save", .6f, .5f),
        DemoPt(tapSave + 120, "save", .6f, .5f), DemoPt(tapSave + 450, "save", .7f, 2f, alpha = 0f),
        DemoPt(tapRow2 - 650, "row", 1.12f, .55f, alpha = 0f), DemoPt(tapRow2 - 250, "row", .6f, .5f),
        DemoPt(tapRow2 + 120, "row", .6f, .5f), DemoPt(tapRow2 + 450, "row", .66f, .9f, alpha = 0f),
        DemoPt(tapDelete - 650, "delete", 2.2f, .55f, alpha = 0f), DemoPt(tapDelete - 250, "delete", .5f, .5f),
        DemoPt(tapDelete + 120, "delete", .5f, .5f), DemoPt(tapDelete + 450, "delete", .58f, .95f, alpha = 0f),
        DemoPt(tapOk - 650, "dlg_ok", 1.6f, .55f, alpha = 0f), DemoPt(tapOk - 250, "dlg_ok", .5f, .5f),
        DemoPt(tapOk + 100, "dlg_ok", .5f, .5f), DemoPt(tapOk + 320, "dlg_ok", .58f, .95f, alpha = 0f),
        DemoPt(tapUndo - 650, "undo", 1.6f, .55f, alpha = 0f), DemoPt(tapUndo - 250, "undo", .5f, .5f),
        DemoPt(tapUndo + 100, "undo", .5f, .5f), DemoPt(tapUndo + 400, "undo", .58f, .95f, alpha = 0f),
    )
    val taps = listOf(tapTab, tapRow, tapAmount, tapSave, tapRow2, tapDelete, tapOk, tapUndo)
    val spots = listOf(
        // A linha marcada é a que aparece (a margem dos lados fica por fora da marca): o contorno, um pouco por fora dela.
        DemoSpot("row", focusB, tapRow + 150, padX = 3f, padY = 3f),
        DemoSpot("amount", keyA - 300, lastKey + 600),
    )
    val savedMsg = Res.s(R.string.tx_alteracoes_salvas)
    val deletedMsg = Res.s(R.string.tx_lancamento_apagado)
    return Demo(Lesson.EDIT, steps, cams, finger, taps, spots) { t ->
        when {
            // A aba Extrato: o Início apaga e o Extrato aparece (DS-MOV-03); a lista rola até o lançamento, se precisar.
            t < in1A -> TabScene(base, if (t < tapTab) Routes.HOME else Routes.TXS) {
                TabFade(
                    seg(t, fadeA, fadeB),
                    from = { HomeContent(base) },
                    to = { ExtratoContent(base, target, focus = seg(t, focusA, focusB)) },
                )
            }
            // O lançamento aberto: o valor muda a cada tecla.
            t < out1A -> ScreenSwap(
                seg(t, in1A, in1B),
                from = { ExtratoTab(base, target, focus = 1f) },
                to = { EditTxScene(drafts[keyTimes.count { t >= it }], base) },
            )
            // "Salvar alterações": de volta ao Extrato com o valor novo, a linha acesa e a mensagem de baixo.
            t < in2A -> ScreenSwap(
                seg(t, out1A, out1B), back = true,
                from = { EditTxScene(drafts.last(), base) },
                to = {
                    val snack = if (t < step3End) seg(t, out1B, snack1B) else 1f - seg(t, step3End, step3End + 300)
                    val glow = if (t < step3End) 1f else 1f - lin(t, step3End, tapRow2 - 400)
                    ExtratoTab(after, edited, glow = glow, focus = 1f, snack = savedMsg, snackP = snack)
                },
            )
            // De novo no lançamento: a lixeira e a janela "Apagar lançamento?".
            t < out2A -> ScreenSwap(
                seg(t, in2A, in2B),
                from = { ExtratoTab(after, edited, focus = 1f) },
                to = { EditTxScene(reopened, after, dialog = seg(t, dlgA, dlgB)) },
            )
            // "Apagar": a linha sai da lista; "Desfazer" a traz de volta, acesa.
            else -> ScreenSwap(
                seg(t, out2A, out2B), back = true,
                from = { EditTxScene(reopened, after, dialog = 1f - seg(t, tapOk + 200, tapOk + 450)) },
                to = {
                    val shown = when {
                        t < goneA -> 1f
                        t < backA -> 1f - seg(t, goneA, goneB)
                        else -> seg(t, backA, backB)
                    }
                    // Depois do "Desfazer", a mensagem ainda fica um instante: o anel do toque some antes dela, sem ficar
                    // por cima do "Lançar", que desce para o lugar dela.
                    val snack = if (t < tapUndo + 250) seg(t, goneA, snack2B) else 1f - seg(t, tapUndo + 250, tapUndo + 600)
                    val glow = if (t < backA) 0f else if (t < backB + 600) 1f else lerp(1f, .3f, lin(t, backB + 600, end))
                    ExtratoTab(
                        after, edited, glow = glow, deleted = t in goneA until backA, shown = shown, focus = 1f,
                        snack = deletedMsg, snackP = snack,
                    )
                },
            )
        }
    }
}

/**
 * A aba Extrato de uma cena ([ExtratoContent], com a barra de baixo) e a mensagem de baixo [snack] subindo conforme
 * [snackP], com o "Desfazer" (marcados como "snack" e "undo"); o botão "Lançar" sobe junto, como no app.
 */
@Composable
private fun DemoScope.ExtratoTab(
    input: DemoInput, target: Tx, glow: Float = 0f, deleted: Boolean = false, shown: Float = 1f, focus: Float = 0f,
    snack: String? = null, snackP: Float = 0f,
) {
    val p = if (snack == null) 0f else snackP.coerceIn(0f, 1f)
    TabScene(input, Routes.TXS) {
        ExtratoContent(input, target, glow, deleted, shown, focus, lift = p)
        DemoSnackbar(
            snack.orEmpty(), p, Res.s(R.string.wallet_desfazer),
            modifier = Modifier.anchor("snack"), actionModifier = Modifier.anchor("undo"),
        )
    }
}

/**
 * O Editar lançamento de verdade numa cena: a barra de cima com o estornar e a lixeira ("delete"), o formulário com o
 * lançamento ([draft]) e o "Salvar alterações"; com [dialog] acima de 0, a janela "Apagar lançamento?" por cima.
 */
@Composable
private fun DemoScope.EditTxScene(draft: TxDraft, input: DemoInput, dialog: Float = 0f) {
    val problem = draft.problem()
    EditorScene(
        Res.s(R.string.tx_editar_lancamento), saveLabel = Res.s(R.string.tx_salvar_alteracoes),
        canSave = problem == null, problem = problem,
        actions = {
            IconButton(onClick = NoOp) { Icon(Icons.AutoMirrored.Rounded.Undo, Res.s(R.string.tx_refund)) }
            IconButton(onClick = NoOp, modifier = Modifier.anchor("delete")) { Icon(Icons.Rounded.Delete, Res.s(R.string.wallet_apagar)) }
        },
        overlay = {
            DemoDialog(
                dialog, Res.s(R.string.tx_apagar_lancamento), Res.s(R.string.tx_voce_podera_desfazer_logo),
                confirm = Res.s(R.string.wallet_apagar), dismiss = Res.s(R.string.wallet_cancelar),
            )
        },
    ) {
        TxForm(draft, input.l, compact = false, lastDate = input.settings.lastTxDate)
        Spacer(Modifier.height(24.dp))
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
    // O dedo nunca passa por cima de outra peça (REC-11). O "Lançar" é o primeiro atalho: o dedo chega pela borda da tela,
    // do lado dele (de baixo, passaria pelo campo de frase). O botão da calculadora fica no canto do campo do valor: o dedo
    // chega por fora do campo (de baixo, passaria pela descrição). No teclado, toda tecla tem vizinhas: ele pousa na
    // primeira ali mesmo, vai de tecla em tecla como quem digita e, depois da última, levanta ali mesmo (embaixo dela fica
    // o "Usar"). Depois de cada toque, levanta onde tocou. Em árabe e hebraico, os lados espelham sozinhos.
    val finger = buildList {
        add(DemoPt(0, "sc0", -1.3f, .5f, alpha = 0f)); add(DemoPt(800, "sc0", -1.3f, .5f, alpha = 0f))
        add(DemoPt(1500, "sc0", .5f, .45f)); add(DemoPt(2050, "sc0", .5f, .45f))
        add(DemoPt(2400, "sc0", .56f, .85f, alpha = 0f))
        add(DemoPt(3400, "calc", 2.6f, .55f, alpha = 0f)); add(DemoPt(4000, "calc", .5f, .5f)); add(DemoPt(4450, "calc", .5f, .5f))
        add(DemoPt(4800, "calc", .54f, .68f, alpha = 0f))
        val first = calcMark(keys.first())
        add(DemoPt(keyA - 400, first, .5f, .5f, alpha = 0f))
        keys.forEachIndexed { i, k ->
            val m = calcMark(k)
            add(DemoPt(keyTimes[i] - 140, m))
            add(DemoPt(keyTimes[i] + 60, m))
        }
        add(DemoPt(lastKey + 400, calcMark(keys.last()), .54f, .66f, alpha = 0f))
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
