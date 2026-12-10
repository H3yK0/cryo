// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtKind
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.DebtMath
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.PurchaseSim
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SampleScale
import io.github.h3yk0.cryo.domain.SimPurchase
import io.github.h3yk0.cryo.domain.SimResult
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.predict.MonthEnd
import io.github.h3yk0.cryo.domain.predict.MonthEnds
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.AccountChips
import io.github.h3yk0.cryo.ui.components.ColorChooser
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.EmptyState
import io.github.h3yk0.cryo.ui.components.FieldLabel
import io.github.h3yk0.cryo.ui.components.GroupTitle
import io.github.h3yk0.cryo.ui.components.MonthSelector
import io.github.h3yk0.cryo.ui.components.SectionTitle
import io.github.h3yk0.cryo.ui.components.Segmented
import io.github.h3yk0.cryo.ui.components.Source
import io.github.h3yk0.cryo.ui.components.digitScale
import io.github.h3yk0.cryo.ui.screens.AnswerCard
import io.github.h3yk0.cryo.ui.screens.IOweList
import io.github.h3yk0.cryo.ui.screens.MoneyActionContent
import io.github.h3yk0.cryo.ui.screens.MonthEndCard
import io.github.h3yk0.cryo.ui.screens.PlanParts
import io.github.h3yk0.cryo.ui.screens.PurchaseRow
import io.github.h3yk0.cryo.ui.screens.PurchaseSheetContent
import io.github.h3yk0.cryo.ui.screens.ReceivableCard
import io.github.h3yk0.cryo.ui.screens.ReceivableHero
import io.github.h3yk0.cryo.ui.screens.ReceivableTopFields
import io.github.h3yk0.cryo.ui.screens.WhyCard
import io.github.h3yk0.cryo.ui.screens.receiptMessage
import kotlin.math.roundToInt

/*
 * RF-GUI-09 (2.0, LA5): as demonstrações das lições de Planejar com cena própria: simular uma compra (a da prévia
 * aprovada pelo Hanry em 05/12/2026, com os mesmos tempos) e "Me devem" (anotar quem te deve, o "Recebi" e a linha
 * própria no fim do mês). Como as de "Começar", cada uma é um roteiro e uma cena que só depende do instante; o que a
 * demonstração "salva" fica só na memória (ids negativos), e o banco nunca vê.
 */

/** Os algarismos que a pessoa digita num campo de valor para chegar a [cents] (o campo anda da direita para a esquerda). */
internal fun digitsOf(cents: Long): String = (cents / digitScale()).toString()

/** O valor do campo depois de digitar os [n] primeiros algarismos de [digits] (0 = o campo vazio). */
internal fun valueOf(digits: String, n: Int): Long =
    if (n <= 0) 0L else digits.substring(0, n.coerceAtMost(digits.length)).toLong() * digitScale()

/** Quantas teclas de uma sequência que começa em [start], uma a cada [step] ms, já foram tocadas no instante [t]. */
internal fun pressed(t: Int, start: Int, step: Int, count: Int): Int =
    if (t < start) 0 else ((t - start) / step + 1).coerceAtMost(count)

/* ====================================== Simular compras ====================================== */

/**
 * SIMULATE: "Simular" no Início, a tela de verdade (vazia, como sempre abre), a folha da compra (a geladeira, no valor
 * redondo maior que cabe no mês da pessoa, em 10 vezes no cartão), a resposta na hora e a chave que desliga e liga a
 * compra para comparar. A conta é a mesma da tela (`PurchaseSim.run`), feita uma vez, quando a demonstração é montada.
 */
fun simulateDemo(input: DemoInput): Demo {
    val l = input.l
    val main = input.data.account
    // A simulação sempre tem um cartão: o da pessoa ou, sem nenhum, o dos exemplos (LessonDemoData.needs).
    val card = input.data.card ?: input.l.activeCards.firstOrNull()?.id
    val name = Res.s(R.string.demo_sim_item)
    val month = l.today.ym()
    fun purchaseOf(v: Long) = SimPurchase(1, name, v, month, cardId = card, accountId = if (card == null) main else null, installments = if (card == null) 1 else 10)
    // A compra de exemplo: o maior valor redondo que cabe no mês da pessoa (a resposta boa, "Cabe"); se nenhum couber, a
    // menor, e a demonstração mostra o "Não cabe" de verdade (a resposta é sempre a da tela).
    val options = listOf(2_400_00L, 1_800_00L, 1_200_00L, 900_00L).map { SampleScale.m(it) }
    val amount = options.firstOrNull { v -> PurchaseSim.run(Ledger(l.s, l.today), listOf(purchaseOf(v)), main).fits } ?: options.last()
    val purchase = purchaseOf(amount)
    val result = PurchaseSim.run(Ledger(l.s, l.today), listOf(purchase), main)
    val digits = digitsOf(amount)
    val money: (Long) -> String = { if (input.settings.hideValues) Money.HIDDEN else Money.format(it) }

    val tapSim = 1800
    val trA = 2100
    val trB = 2550
    val tapAdd = 3900
    val openA = 4100
    val openB = 4700
    val tapName = 5000
    val nameA = 5200
    val nameB = 6100
    val tapAmount = 6500
    val digitA = 6700
    // Mais algarismos (o peso colombiano, o won) andam mais depressa, para o valor ficar pronto antes do passo terminar.
    val digitStep = minOf(200, 1300 / digits.length.coerceAtLeast(1))
    val tapCard = 8900
    val plusTimes = if (card == null) emptyList() else (0 until 9).map { 9600 + it * 170 }
    val dragA = 12500
    val dragB = 12800
    val flingB = 13200
    val tapThis = 13700
    val closeA = 13900
    val closeB = 14300
    val tapOff = 15500
    val tapOn = 16900
    val steps = listOf(
        DemoStep(Res.s(R.string.demo_home_tap, Res.s(R.string.home_shortcut_simulate)), 2500, 1750),
        DemoStep(Res.s(R.string.demo_tap, Res.s(R.string.sim_add)), 4700, 3850),
        DemoStep(Res.s(R.string.demo_sim_3), 8400, 8000),
        DemoStep(Res.s(R.string.demo_sim_4), 12000, 11000),
        DemoStep(Res.s(R.string.demo_sim_5, Res.s(R.string.sim_add_this)), 14300, 13650),
        DemoStep(Res.s(R.string.demo_sim_6), 18500, 17200),
    )
    val cams = listOf(
        DemoCam(0, null), DemoCam(400, null),
        DemoCam(1200, "sc1", 1.6f), DemoCam(2000, "sc1", 1.6f),
        DemoCam(2600, null), DemoCam(4300, null),
        DemoCam(4900, "name", 1.1f, ay = 1.3f), DemoCam(8200, "name", 1.1f, ay = 1.3f),
        DemoCam(8800, "chips", 1.1f, ay = .9f), DemoCam(11900, "chips", 1.1f, ay = .9f),
        DemoCam(12400, "sheetView", 1f), DemoCam(13300, "sheetView", 1f),
        DemoCam(13600, "addThis", 1.1f), DemoCam(13850, "addThis", 1.1f),
        DemoCam(14800, "answer", 1.05f, ay = .8f), DemoCam(18500, "answer", 1.05f, ay = .8f),
    )
    val chip = card?.let { "card$it" } ?: "acc$main"
    // O dedo (REC-11): chega pelo lado onde vir de baixo passaria por outro botão e, depois do toque, levanta ali mesmo.
    // No "Simular" (entre os outros atalhos) e no chip do cartão (no meio dos outros chips), ele pousa no lugar.
    val finger = buildList {
        add(DemoPt(0, "sc1", .5f, .5f, alpha = 0f)); add(DemoPt(tapSim - 650, "sc1", .5f, .5f, alpha = 0f))
        add(DemoPt(tapSim - 250, "sc1", .5f, .5f)); add(DemoPt(tapSim + 120, "sc1", .5f, .5f))
        add(DemoPt(tapSim + 350, "sc1", .54f, .68f, alpha = 0f))
        // "Adicionar uma compra" fica no pé da tela: vem de baixo e some antes de a folha subir por cima dele.
        add(DemoPt(tapAdd - 900, "add", .6f, 3f, alpha = 0f)); add(DemoPt(tapAdd - 300, "add", .55f, .5f))
        add(DemoPt(tapAdd + 80, "add", .55f, .5f)); add(DemoPt(tapAdd + 300, "add", .58f, .7f, alpha = 0f))
        // O nome pela direita (embaixo dele está o valor); o valor pela esquerda (no canto direito dele, a calculadora).
        add(DemoPt(tapName - 450, "name", 1.08f, .55f, alpha = 0f)); add(DemoPt(tapName - 100, "name", .3f, .55f))
        add(DemoPt(tapName + 250, "name", .3f, .55f)); add(DemoPt(tapName + 500, "name", .36f, .68f, alpha = 0f))
        add(DemoPt(tapAmount - 500, "amount", -.1f, .6f, alpha = 0f)); add(DemoPt(tapAmount - 150, "amount", .4f, .5f))
        add(DemoPt(tapAmount + 250, "amount", .4f, .5f)); add(DemoPt(tapAmount + 500, "amount", .44f, .7f, alpha = 0f))
        add(DemoPt(tapCard - 450, chip, .5f, .5f, alpha = 0f)); add(DemoPt(tapCard - 150, chip, .5f, .5f))
        add(DemoPt(tapCard + 120, chip, .5f, .5f)); add(DemoPt(tapCard + 330, chip, .54f, .68f, alpha = 0f))
        // O "+" das parcelas, no fim da linha, chegando pela borda (em árabe e hebraico, no começo: o lado e o deslocamento
        // espelham sozinhos). Embaixo dele está o "Preço à vista": levanta ali mesmo.
        if (plusTimes.isNotEmpty()) {
            add(DemoPt(tapCard + 330, "stepper", 1f, .5f, dx = 30f, alpha = 0f)); add(DemoPt(plusTimes.first() - 120, "stepper", 1f, .5f, dx = -24f))
            add(DemoPt(plusTimes.last() + 150, "stepper", 1f, .5f, dx = -24f))
            add(DemoPt(plusTimes.last() + 400, "stepper", 1f, .66f, dx = -20f, alpha = 0f))
        }
        // Desce a folha arrastando para cima, como o dedo de alguém (reto e constante; a folha continua sozinha). Ele pousa no
        // nome do mês (um texto, não um botão) e levanta no fim do arrasto, sem passar pelas categorias.
        add(DemoPt(dragA - 400, "sheetView", .5f, .8f, alpha = 0f)); add(DemoPt(dragA - 100, "sheetView", .5f, .8f))
        add(DemoPt(dragA, "sheetView", .5f, .8f, lin = true)); add(DemoPt(dragB, "sheetView", .5f, .3f))
        add(DemoPt(dragB + 250, "sheetView", .54f, .36f, alpha = 0f))
        // "Pôr na simulação" pela direita (embaixo dele estão "Lançar" e "Virar conta fixa"); levanta enquanto a folha desce.
        add(DemoPt(flingB - 50, "addThis", 1.08f, .55f, alpha = 0f)); add(DemoPt(tapThis - 200, "addThis", .55f, .5f))
        add(DemoPt(tapThis + 150, "addThis", .55f, .5f)); add(DemoPt(closeA + 150, "addThis", .58f, .68f, alpha = 0f))
        // A chave da compra pela direita (embaixo dela está "Como cheguei nesse número"): fica nela enquanto desliga e liga.
        add(DemoPt(tapOff - 550, "switch", 1.6f, .5f, alpha = 0f)); add(DemoPt(tapOff - 200, "switch"))
        add(DemoPt(tapOn + 250, "switch")); add(DemoPt(tapOn + 500, "switch", .58f, .7f, alpha = 0f))
    }
    val taps = listOf(tapSim, tapAdd, tapName, tapAmount, tapCard) + plusTimes + listOf(tapThis, tapOff, tapOn)
    // A resposta: o destaque fica enquanto o dedo desliga e liga a compra (é ali que a resposta muda).
    val spots = listOf(DemoSpot("answer", closeB + 300, 18500 + DemoSpot.FADE))
    return Demo(Lesson.SIMULATE, steps, cams, finger, taps, spots) { t ->
        val typedName = typed(name, lin(t, nameA, nameB))
        val amountNow = valueOf(digits, pressed(t, digitA, digitStep, digits.length))
        val onCard = card != null && t >= tapCard + 60
        val parts = 1 + plusTimes.count { t >= it }
        val scroll = when {
            t < dragA -> 0f
            t < flingB -> 1f - (1f - lin(t, dragA, flingB)).let { it * it * it }
            else -> 1f
        }
        val added = t >= closeA
        val on = t !in (tapOff + 60) until (tapOn + 60)
        Box(Modifier.fillMaxSize()) {
            ScreenSwap(
                seg(t, trA, trB),
                from = { TabScene(input, Routes.HOME) { HomeContent(input) } },
                to = { SimulateLook(l, if (added) listOf(purchase.copy(on = on)) else emptyList(), if (added) result else null, money) },
            )
            SheetOverlay(sheetAt(t, openA, openB, closeA, closeB), scroll) {
                val src: Source = if (onCard && card != null) Source.Card(card) else Source.Acc(main)
                val p = SimPurchase(
                    1, typedName.trim(), amountNow, month, cardId = (src as? Source.Card)?.id, accountId = (src as? Source.Acc)?.id,
                    installments = parts,
                )
                PurchaseSheetContent(
                    isNew = true, l = l, p = p,
                    name = typedName, onName = {}, amount = amountNow, onAmount = {},
                    source = src, onSource = {}, parts = parts, onParts = {}, cash = 0L, onCash = {},
                    month = month, onMonth = {}, cat = null, onCat = {},
                    onDone = NoOp, onRemove = NoOp, onLaunch = {}, onBill = {},
                    nameTyping = t in (tapName + 60) until tapAmount,
                )
            }
        }
    }
}

/**
 * A tela "Simular compras" (TELA-SIMULAR) com as mesmas peças: a resposta ("answer"), a lista das compras com a chave de
 * cada uma ("switch"), o porquê fechado e o "Adicionar uma compra" embaixo ("add"). [r] null = ainda sem compra (o
 * cartão de abertura, como a tela abre).
 */
@Composable
private fun DemoScope.SimulateLook(l: Ledger, purchases: List<SimPurchase>, r: SimResult?, money: (Long) -> String) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CryoTopBar(Res.s(R.string.sim_title), onBack = NoOp)
        ScrolledColumn(0f, Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.anchor("answer")) { AnswerCard(r, purchases, l.today, money) }
                if (purchases.isNotEmpty()) GroupTitle(Res.s(R.string.sim_list_title))
                purchases.forEach { p -> PurchaseRow(p, l, null, money, onToggle = {}, onOpen = NoOp) }
                if (r != null && !r.empty && purchases.any { it.counts }) WhyCard(r, l, money)
            }
        }
        Row(Modifier.fillMaxWidth().padding(16.dp)) {
            CryoButton(onClick = NoOp, modifier = Modifier.fillMaxWidth().height(56.dp).anchor("add")) { Text(Res.s(R.string.sim_add)) }
        }
    }
}

/* ======================================== Me devem ======================================== */

/**
 * RECEIVABLES: em Planejar › Dívidas, "Me devem"; o cadastro de verdade (a Ana, que te deve 200 na escala da moeda da
 * pessoa), "Emprestei agora" × "É de antes", o "Salvar" que põe a Ana na lista, o "Recebi" com metade de volta e, em
 * Análises, a linha própria do fim do mês ("Emprestei e recebi de volta"), que não é gasto nem renda (RF-DIV-13).
 */
fun receivablesDemo(input: DemoInput): Demo {
    val l = input.l
    val acc = input.data.account
    val hide = input.settings.hideValues
    val name = Res.s(R.string.demo_recv_name)
    val lent = SampleScale.m(200_00)
    val back = SampleScale.m(100_00)
    // O que a demonstração "salva", como o cadastro e o "Recebi" gravariam (createReceivable e receiveBack), só na memória.
    val debtId = -50L
    val debt = Debt(
        id = debtId, name = name, kind = DebtKind.PERSON, color = Palette.pick(l.s.debts.size * 3 + 2), initialBalance = 0,
        startYm = DebtMath.suggestedStart(l.today, 10).key(), accountId = acc, remindDaysBefore = 0, side = DebtSide.OWED_TO_ME,
    )
    // A ordem em que foram anotados (no mesmo dia, os juros seguem a hora, ERR-098): primeiro o empréstimo, depois a volta.
    val at = System.currentTimeMillis()
    val lendOut = Tx(
        id = -51, type = TxType.LEND_OUT, amount = lent, date = l.today, description = Res.s(R.string.recv_desc_out, name),
        accountId = acc, debtId = debtId, createdAt = at,
    )
    val lendIn = Tx(
        id = -52, type = TxType.LEND_IN, amount = back, date = l.today, description = Res.s(R.string.recv_desc_in, name),
        accountId = acc, debtId = debtId, createdAt = at + 1,
    )
    val in1 = input.with { it.copy(debts = it.debts + debt).plusTx(lendOut) }
    val in2 = in1.with { it.plusTx(lendIn) }
    val receipt = DebtMath.receiptOf(debt, in2.l.s.txs, in2.l.s.debtAdjustments, lendIn, l.today)
    val received = receiptMessage(receipt.interest, receipt.left, back, name, future = false)
    val end = MonthEnds.of(in2.l)
    val lentDigits = digitsOf(lent)
    val backDigits = digitsOf(back)

    val tapOwed = 1600
    val sideA = 1700
    val sideB = 2100
    val scrollA = 2700
    val scrollB = 3200
    val tapNew = 3500
    val edA = 3700
    val edB = 4150
    val tapName = 4650
    val nameA = 4800
    val nameB = 5300
    val tapAmount = 5700
    val digitA = 5850
    val digitStep = minOf(180, 900 / lentDigits.length.coerceAtLeast(1))
    val tapBefore = 7600
    val tapNow = 8700
    val tapSave = 10500
    val backA = 10700
    val backB = 11150
    val toastA = 11150
    val toastB = 11550
    val toastC = 12300
    val toastD = 12600
    val tapReceive = 13000
    val openA = 13200
    val openB = 13800
    val tapField = 14150
    // O valor sugerido (tudo o que falta) apagado tecla por tecla e o que voltou digitado no lugar.
    val delA = 14300
    val delStep = 90
    val typeA = delA + lentDigits.length * delStep + 200
    val typeStep = minOf(160, 1000 / backDigits.length.coerceAtLeast(1))
    val typeEnd = typeA + (backDigits.length - 1) * typeStep
    val tapConfirm = typeEnd + 700
    val closeA = tapConfirm + 200
    val closeB = closeA + 450
    val step5 = closeB + 1100
    val tapTab = step5 + 500
    val fadeA = tapTab + 100
    val fadeB = fadeA + 400
    val total = fadeB + 2700
    val steps = listOf(
        DemoStep(
            Res.s(R.string.demo_recv_1, Res.s(R.string.tab_plan), Res.s(R.string.home_shortcut_debts), Res.s(R.string.debt_me_devem)),
            2700, 2300,
        ),
        DemoStep(Res.s(R.string.demo_recv_2, Res.s(R.string.recv_new)), 7000, 6800),
        DemoStep(Res.s(R.string.demo_recv_3, Res.s(R.string.recv_emprestei_agora), Res.s(R.string.recv_e_de_antes)), 9800, 9400),
        DemoStep(Res.s(R.string.demo_recv_4, Res.s(R.string.wallet_salvar), Res.s(R.string.debt_me_devem)), 12400, 12000),
        DemoStep(Res.s(R.string.demo_recv_5, Res.s(R.string.recv_recebi)), step5, closeB + 700),
        DemoStep(Res.s(R.string.demo_recv_6), total, fadeB + 1600),
    )
    val card = "recv$debtId"
    val receive = "receive$debtId"
    val cams = listOf(
        DemoCam(0, null), DemoCam(500, null),
        // "Eu devo | Me devem" na largura inteira (um zoom cortaria o título e a fileira das partes).
        DemoCam(1100, "owed0", 1f, ax = 1f), DemoCam(2300, "owed0", 1f, ax = 1f),
        DemoCam(2900, null),
        DemoCam(3300, "recvNew", 1.25f), DemoCam(3650, "recvNew", 1.25f),
        DemoCam(4300, "recvName", 1.15f, ay = 1.4f), DemoCam(6900, "recvName", 1.15f, ay = 1.4f),
        DemoCam(7300, "recvHint", 1.1f, ay = 1.2f), DemoCam(9600, "recvHint", 1.1f, ay = 1.2f),
        DemoCam(10000, "save", 1.1f), DemoCam(10550, "save", 1.1f),
        DemoCam(11300, card, 1.1f), DemoCam(13000, card, 1.15f),
        DemoCam(13900, "sheetView", 1f, ay = .3f),
        DemoCam(14200, "actionAmount", 1.25f), DemoCam(typeEnd + 300, "actionAmount", 1.25f),
        DemoCam(tapConfirm - 300, "actionConfirm", 1.15f), DemoCam(tapConfirm + 100, "actionConfirm", 1.15f),
        DemoCam(closeB + 200, null), DemoCam(step5 + 300, null),
        DemoCam(fadeB + 300, "end_lent", 1f), DemoCam(total, "end_lent", 1f),
    )
    // "É aqui": a pessoa nova na lista e a linha própria do fim do mês (até o fim e no quadro parado do fim).
    val spots = listOf(
        DemoSpot(card, toastA + 100, 12600),
        DemoSpot("end_lent", fadeB + 400, total + DemoSpot.FADE, padX = 8f, padY = 2f),
    )
    // O dedo (REC-11): chega pelo lado onde vir de baixo passaria por outro botão e, depois do toque, levanta ali mesmo. O
    // "Anotar quem me deve" (sem nada embaixo), o "Salvar" e a aba Análises (no pé da tela) ele toca vindo de baixo.
    val finger = listOf(
        DemoPt(0, "owed1", 1.15f, .55f, alpha = 0f), DemoPt(900, "owed1", 1.15f, .55f, alpha = 0f),
        // O dedo fica em "Me devem" até o lado novo entrar (o quadro do passo mostra o toque e o resultado).
        DemoPt(1400, "owed1", .5f, .5f), DemoPt(2250, "owed1", .5f, .5f),
        DemoPt(2500, "owed1", .56f, .7f, alpha = 0f),
        DemoPt(2900, "recvNew", .6f, 2.5f, alpha = 0f), DemoPt(3300, "recvNew", .5f, .5f), DemoPt(3650, "recvNew", .5f, .5f),
        DemoPt(3900, "recvNew", .56f, .72f, alpha = 0f),
        // O nome pela direita (embaixo dele está o valor); o valor pela esquerda (no canto direito dele, a calculadora).
        DemoPt(tapName - 400, "recvName", 1.08f, .55f, alpha = 0f), DemoPt(tapName - 100, "recvName", .3f, .55f),
        DemoPt(tapName + 150, "recvName", .3f, .55f), DemoPt(tapName + 400, "recvName", .36f, .68f, alpha = 0f),
        DemoPt(tapAmount - 400, "recvAmount", -.1f, .6f, alpha = 0f), DemoPt(tapAmount - 100, "recvAmount", .4f, .5f),
        DemoPt(tapAmount + 200, "recvAmount", .4f, .5f), DemoPt(tapAmount + 450, "recvAmount", .44f, .7f, alpha = 0f),
        // "É de antes" pela direita e "Emprestei agora" pela esquerda: embaixo deles vêm o texto e os chips das contas.
        DemoPt(tapBefore - 450, "recvNow1", 1.15f, .55f, alpha = 0f), DemoPt(tapBefore - 150, "recvNow1", .5f, .5f),
        DemoPt(tapBefore + 150, "recvNow1", .5f, .5f), DemoPt(tapBefore + 400, "recvNow1", .56f, .7f, alpha = 0f),
        DemoPt(tapNow - 450, "recvNow0", -.15f, .55f, alpha = 0f), DemoPt(tapNow - 150, "recvNow0", .5f, .5f),
        DemoPt(tapNow + 150, "recvNow0", .5f, .5f), DemoPt(tapNow + 400, "recvNow0", .56f, .7f, alpha = 0f),
        DemoPt(tapSave - 600, "save", .55f, 2.4f, alpha = 0f), DemoPt(tapSave - 200, "save", .55f, .5f),
        DemoPt(tapSave + 150, "save", .55f, .5f), DemoPt(tapSave + 400, "save", .6f, .75f, alpha = 0f),
        // O "Recebi" pela direita (embaixo dele está o "Anotar quem me deve"); some antes de a folha subir por cima dele.
        DemoPt(tapReceive - 450, receive, 1.6f, .5f, alpha = 0f), DemoPt(tapReceive - 150, receive, .5f, .5f),
        DemoPt(tapReceive + 120, receive, .5f, .5f), DemoPt(tapReceive + 350, receive, .56f, .7f, alpha = 0f),
        // O valor da folha pela esquerda (no canto direito, a calculadora; embaixo, os chips das contas).
        DemoPt(tapField - 350, "actionAmount", -.1f, .6f, alpha = 0f), DemoPt(tapField - 100, "actionAmount", .4f, .5f),
        DemoPt(tapField + 150, "actionAmount", .4f, .5f), DemoPt(tapField + 400, "actionAmount", .44f, .7f, alpha = 0f),
        // "Registrar" pela direita (embaixo dele está o "Cancelar"); levanta enquanto a folha desce.
        DemoPt(tapConfirm - 450, "actionConfirm", 1.08f, .55f, alpha = 0f), DemoPt(tapConfirm - 150, "actionConfirm", .55f, .5f),
        DemoPt(tapConfirm + 150, "actionConfirm", .55f, .5f), DemoPt(tapConfirm + 400, "actionConfirm", .58f, .68f, alpha = 0f),
        // A aba Análises, de baixo (por cima dela fica o aviso com o "Desfazer").
        DemoPt(tapTab - 600, "tab3", .5f, 2.2f, alpha = 0f), DemoPt(tapTab - 200, "tab3", .5f, .45f),
        DemoPt(tapTab + 150, "tab3", .5f, .45f), DemoPt(tapTab + 400, "tab3", .54f, .7f, alpha = 0f),
    )
    val taps = listOf(tapOwed, tapNew, tapName, tapAmount, tapBefore, tapNow, tapSave, tapReceive, tapField, tapConfirm, tapTab)
    val title = Res.s(R.string.recv_new)
    return Demo(Lesson.RECEIVABLES, steps, cams, finger, taps, spots) { t ->
        val after = if (t >= closeA + 100) in2 else in1
        val fade = seg(t, fadeA, fadeB)
        Box(Modifier.fillMaxSize()) {
            if (t < backA) {
                ScreenSwap(
                    seg(t, edA, edB),
                    from = {
                        TabScene(input, Routes.PLAN) {
                            DebtsLook(input.l, hide, t >= tapOwed + 60, seg(t, sideA, sideB), null, "new", seg(t, scrollA, scrollB))
                        }
                    },
                    to = {
                        ReceivableEditorLook(
                            title, l, acc, debt.color, typed(name, lin(t, nameA, nameB)), t in (tapName + 60) until tapAmount,
                            valueOf(lentDigits, pressed(t, digitA, digitStep, lentDigits.length)),
                            lentNow = t !in (tapBefore + 60) until (tapNow + 60),
                        )
                    },
                )
            } else {
                ScreenSwap(
                    seg(t, backA, backB), back = true,
                    from = { ReceivableEditorLook(title, l, acc, debt.color, name, false, lent, lentNow = true) },
                    to = {
                        TabScene(
                            after, if (fade >= .5f) Routes.INSIGHTS else Routes.PLAN,
                            overlay = {
                                SheetOverlay(sheetAt(t, openA, openB, closeA, closeB)) {
                                    val removed = pressed(t, delA, delStep, lentDigits.length)
                                    val typedBack = pressed(t, typeA, typeStep, backDigits.length)
                                    val amount = if (typedBack > 0) valueOf(backDigits, typedBack) else valueOf(lentDigits, lentDigits.length - removed)
                                    MoneyActionContent(
                                        Res.s(R.string.recv_recebi_de, name), Res.s(R.string.recv_falta_receber_valor, Money.format(lent)), in1.l,
                                        amount = amount, onAmount = {}, amountLabel = Res.s(R.string.amount_label),
                                        accountLabel = Res.s(R.string.debt_entrou_conta), acc = acc, onAcc = {},
                                        offLabel = null, offHint = null, off = false, onOff = {},
                                        showDate = true, date = l.today, onDate = {},
                                        confirmLabel = Res.s(R.string.debt_registrar), canConfirm = amount > 0, onConfirm = NoOp, onDismiss = NoOp,
                                    )
                                }
                            },
                        ) {
                            TabFade(
                                fade,
                                from = { DebtsLook(after.l, hide, true, 1f, "d$debtId", "d$debtId", 1f) },
                                to = { InsightsLook(after.l, end) },
                            )
                            when {
                                t < toastD -> DemoSnackbar(
                                    Res.s(R.string.recv_anotado), if (t < toastC) seg(t, toastA, toastB) else 1f - seg(t, toastC, toastD),
                                )
                                t >= closeB -> DemoSnackbar(
                                    received, if (t < fadeA - 300) seg(t, closeB, closeB + 400) else 1f - seg(t, fadeA - 300, fadeA),
                                    Res.s(R.string.wallet_desfazer),
                                )
                            }
                        }
                    },
                )
            }
        }
    }
}

/**
 * A parte Dívidas de Planejar (`plan?tab=4`) com as mesmas peças: a barra de cima, a fileira das cinco partes
 * ("part0"... "part4"), "Eu devo | Me devem" ("owed0" e "owed1") e a lista do lado escolhido. [sideP] vai de "Eu devo"
 * (0) a "Me devem" (1), com o lado novo entrando pelo lado do toque, como no app; a lista de "Me devem" rola de
 * [focusFrom] a [focusTo] (as chaves de [ReceivablesLook]) enquanto [focusP] vai de 0 a 1.
 */
@Composable
private fun DemoScope.DebtsLook(
    l: Ledger, hide: Boolean, owed: Boolean, sideP: Float, focusFrom: String?, focusTo: String?, focusP: Float,
) {
    Column(Modifier.fillMaxSize()) {
        CryoTopBar(Res.s(R.string.tab_plan))
        PlanParts(4, {}, partModifier = { Modifier.anchor("part$it") })
        Segmented(
            listOf(false to Res.s(R.string.debt_eu_devo), true to Res.s(R.string.debt_me_devem)), owed, {},
            Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp), itemModifier = { Modifier.anchor("owed$it") },
        )
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            ScreenSwap(sideP, from = { IOweList(l) }, to = { ReceivablesLook(l, hide, focusFrom, focusTo, focusP) })
        }
    }
}

/**
 * "Me devem" com as mesmas peças da lista de verdade (`ReceivablesList`): o total, cada pessoa no cartão dela (com o
 * "Recebi"), os recebidos fechados e o "Anotar quem me deve" ("recvNew"); sem ninguém, o convite do começo. A lista rola
 * sozinha até a peça de [from] e de [to] (null = o começo, "new" = o botão, "d<id>" = o cartão daquela pessoa), para o
 * que a demonstração mostra estar sempre inteiro à vista, com qualquer número de pessoas.
 */
@Composable
private fun DemoScope.ReceivablesLook(l: Ledger, hide: Boolean, from: String?, to: String?, p: Float) {
    val ov = l.receivableOverview
    val closed = l.s.debts.count { it.side == DebtSide.OWED_TO_ME && (it.archived || l.debtInfo(it).isPaidOff) }
    val empty = ov.open.isEmpty() && closed == 0
    val head = 1 + if (ov.open.isNotEmpty()) 1 else 0
    val last = head + ov.open.size + (if (closed > 0) 1 else 0)
    fun indexOf(key: String?): Int? = when {
        key == null -> null
        empty -> 0
        key == "new" -> last
        else -> ov.open.indexOfFirst { "d${it.debt.id}" == key }.takeIf { it >= 0 }?.let { it + head }
    }
    ListFocusColumn(indexOf(from), indexOf(to), p, Modifier.fillMaxSize()) {
        if (empty) {
            EmptyState(Icons.Rounded.Handshake, Res.s(R.string.recv_empty_title), Res.s(R.string.recv_empty_text)) {
                CryoButton(onClick = NoOp, modifier = Modifier.anchor("recvNew")) { Text(Res.s(R.string.recv_new)) }
            }
        } else {
            ReceivableHero(ov, hide)
            if (ov.open.isNotEmpty()) SectionTitle(Res.s(R.string.recv_aberto))
            ov.open.forEach { info -> ReceivableCard(info, l, hide, onReceive = NoOp) }
            if (closed > 0) {
                TextButton(onClick = NoOp, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.ExpandMore, null)
                    Spacer(Modifier.width(8.dp))
                    Text(Res.s(R.string.recv_recebidos, closed))
                }
            }
            CryoButton(onClick = NoOp, modifier = Modifier.fillMaxWidth().height(52.dp).anchor("recvNew")) {
                Icon(Icons.Rounded.Add, null)
                Spacer(Modifier.width(8.dp))
                Text(Res.s(R.string.recv_new))
            }
        }
    }
}

/**
 * O cadastro de quem me deve (`ReceivableEditorScreen`, ao criar) com as mesmas peças: o começo de verdade
 * (`ReceivableTopFields`: o nome, quanto te deve e "Emprestei agora | É de antes", com as marcas para o dedo), o
 * combinado ("Quando puder", sem data), a conta em que costuma voltar e a cor. O que saiu da conta acompanha o que te
 * devem, como no cadastro enquanto a pessoa não mexe nele.
 */
@Composable
private fun DemoScope.ReceivableEditorLook(
    title: String, l: Ledger, acc: Long, color: Int, name: String, nameTyping: Boolean, balance: Long, lentNow: Boolean,
) {
    val problem = when {
        name.isBlank() -> Res.s(R.string.recv_nome)
        balance <= 0 -> Res.s(R.string.recv_informe_quanto)
        else -> null
    }
    EditorScene(title, canSave = problem == null) {
        ReceivableTopFields(
            creating = true, l = l, name = name, onName = {}, balance = balance, onBalance = {},
            lentNow = lentNow, onLentNow = {}, fromAcc = acc, onFromAcc = {}, lent = balance, onLent = {}, nameTyping = nameTyping,
        )
        FieldLabel(Res.s(R.string.recv_como_combinaram))
        Segmented(listOf(false to Res.s(R.string.recv_quando_puder), true to Res.s(R.string.debt_parcelas_fixas)), false, {})
        FieldLabel(Res.s(R.string.recv_data_combinada))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Res.s(R.string.debt_sem_prazo), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = NoOp) { Text(Res.s(R.string.debt_definir)) }
        }
        FieldLabel(Res.s(R.string.recv_volta_conta_label))
        AccountChips(l.activeAccounts, acc, {})
        FieldLabel(Res.s(R.string.wallet_cor))
        ColorChooser(color) {}
        if (problem != null && name.isNotBlank()) {
            Text(problem, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

/**
 * Análises (TELA-ANALISES) no mês de hoje, só com o que a lição mostra: o seletor do mês e o fim do mês real com o
 * "Como cheguei nesse número" aberto, onde fica a linha "Emprestei e recebi de volta" ("end_lent").
 */
@Composable
private fun InsightsLook(l: Ledger, end: MonthEnd) {
    Column(Modifier.fillMaxSize()) {
        CryoTopBar(Res.s(R.string.tab_insights))
        ScrolledColumn(0f, Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MonthSelector(Dates.monthYear(l.today.ym(), l.today), onPrev = NoOp, onNext = NoOp)
                MonthEndCard(end, open = true)
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

/**
 * Uma lista da cena com as margens e o espaço entre as peças da lista de verdade (16 e 10 dp) que rola sozinha para a peça
 * de índice [to] ficar inteira à vista, vindo da de [from] enquanto [p] vai de 0 a 1 (null = o começo). Mede e posiciona
 * na mesma passada: a mesma hora dá sempre o mesmo quadro. A peça fica encostada embaixo (a lista rola só o que falta);
 * com [centerTo], a de [to] para no meio da lista, quando dá para rolar até lá: a câmera que chega perto dela não pega a
 * barra de baixo.
 */
@Composable
internal fun ListFocusColumn(
    from: Int?, to: Int?, p: Float, modifier: Modifier = Modifier, centerTo: Boolean = false, content: @Composable () -> Unit,
) {
    Layout(content, modifier) { ms, c ->
        val pad = 16.dp.roundToPx()
        val gap = 10.dp.roundToPx()
        val w = c.maxWidth
        val inner = Constraints(maxWidth = (w - 2 * pad).coerceAtLeast(0))
        val ps = ms.map { it.measure(inner) }
        val tops = IntArray(ps.size)
        var y = pad
        ps.forEachIndexed { i, pl -> tops[i] = y; y += pl.height + gap }
        val contentH = (if (ps.isEmpty()) pad else y - gap) + pad
        val h = if (c.hasBoundedHeight) c.maxHeight else contentH
        val most = (contentH - h).coerceAtLeast(0)
        fun shiftFor(i: Int?, center: Boolean = false): Int = when {
            i == null || i !in ps.indices -> 0
            center -> (tops[i] + ps[i].height / 2 - h / 2).coerceIn(0, most)
            else -> (tops[i] + ps[i].height + pad - h).coerceIn(0, most)
        }
        val shift = lerp(shiftFor(from).toFloat(), shiftFor(to, centerTo).toFloat(), p.coerceIn(0f, 1f)).roundToInt()
        layout(w, h) { ps.forEachIndexed { i, pl -> pl.placeRelative(pad, tops[i] - shift) } }
    }
}
