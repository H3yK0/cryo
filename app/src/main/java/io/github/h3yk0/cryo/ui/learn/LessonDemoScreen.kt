// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.LessonDemoData
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.domain.engine.EngineRunner
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalGuideSpots
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.rememberToday
import io.github.h3yk0.cryo.ui.components.showLesson
import io.github.h3yk0.cryo.ui.components.titleRes
import io.github.h3yk0.cryo.voice.VoiceEngineKind
import io.github.h3yk0.cryo.voice.VoiceSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * RF-GUI-10: o que uma demonstração recebe, lido uma vez, quando ela abre: os dados da pessoa (com o que falta, só na
 * memória), o dia e os ajustes. A mesma demonstração fica até a pessoa sair, mesmo que algo seja gravado por trás.
 */
class DemoInput(
    val data: LessonDemoData.Data,
    val today: LocalDate,
    val settings: AppSettings,
    /** O ouvido que a pessoa usa (o nome dele aparece na folha de voz da demonstração). */
    val voice: VoiceEngineKind = VoiceEngineKind.WHISPER,
    /**
     * As sugestões das contas fixas que a pessoa deixou para depois em Orçamentos ("Agora não", RF-ORC-09): a cena dos
     * orçamentos mostra o mesmo cartão que a tela.
     */
    val budgetDismissed: Map<Long, Int> = emptyMap(),
) {
    /** As contas dos dados da demonstração. */
    val l: Ledger = Ledger(data.s, today)

    /** Os mesmos dados com o que a demonstração "salvou" ([change]: só na memória; o banco nunca vê). */
    fun with(change: (Snapshot) -> Snapshot): DemoInput = DemoInput(data.copy(s = change(data.s)), today, settings, voice, budgetDismissed)
}

/**
 * Os dados com o lançamento [tx] no lugar em que o banco o poria (do mais novo para o mais antigo; no mesmo dia, o novo
 * primeiro, como o id mais alto do banco).
 */
fun Snapshot.plusTx(tx: Tx): Snapshot {
    val i = txs.indexOfFirst { !it.date.isAfter(tx.date) }.let { if (it < 0) txs.size else it }
    return copy(txs = txs.take(i) + tx + txs.drop(i))
}

/** RF-GUI-09: as lições que têm demonstração e como cada uma é montada. */
object LessonDemos {
    private val builders: Map<Lesson, (DemoInput) -> Demo> = mapOf(
        Lesson.PHRASE to ::phraseDemo,
        Lesson.VOICE to ::voiceDemo,
        Lesson.EDIT to ::editDemo,
        Lesson.CALCULATOR to ::calculatorDemo,
        Lesson.CATEGORIES to ::categoriesDemo,
        Lesson.CARD to ::cardDemo,
        Lesson.BILLS to ::billsDemo,
        Lesson.BUDGETS to ::budgetsDemo,
        Lesson.MONTH to ::monthDemo,
        Lesson.SIMULATE to ::simulateDemo,
        Lesson.RECEIVABLES to ::receivablesDemo,
    )

    /** A lição [l] tem demonstração (sem ela, "Me mostra como" não aparece e a lista abre a tela, como antes). */
    fun has(l: Lesson): Boolean = l in builders

    /**
     * Monta a demonstração de [l]. Por trás, nunca no desenho: a categoria aprendida e a simulação passam por todos os
     * lançamentos da pessoa.
     */
    fun build(l: Lesson, input: DemoInput): Demo? = builders[l]?.invoke(input)
}

/**
 * TELA-DEMO (`learn/demo/{lesson}`): a demonstração de uma lição. Abre pela lista de "Aprender o Cryo" e pelo "Me mostra
 * como" da dica do dia (RF-GUI-11); o X e o Voltar fecham, e o "Ir para" do fim abre a tela da lição, com o destaque.
 */
@Composable
fun LessonDemoScreen(lessonName: String) {
    val nav = LocalNav.current
    val lesson = remember(lessonName) { Lesson.entries.firstOrNull { it.name == lessonName } }
    // Um nome que não existe (um atalho antigo) ou uma lição sem demonstração: volta para onde estava.
    if (lesson == null || !LessonDemos.has(lesson)) {
        LaunchedEffect(Unit) { nav.back() }
        return
    }
    val c = LocalContainer.current
    val spots = LocalGuideSpots.current
    val settings = LocalSettings.current
    val today = rememberToday()
    val context = LocalContext.current
    val demo by produceState<Demo?>(null, lesson) {
        val s = c.repo.snapshot.filterNotNull().first()
        val make = {
            // O ouvido da pessoa (lê o processador uma vez: sempre por trás, como o resto da montagem).
            val voice = VoiceSettings(context).engine
            val data = LessonDemoData.of(lesson, s, settings.defaultAccountId, today)
            LessonDemos.build(lesson, DemoInput(data, today, settings, voice, c.budgetBills.dismissed()))
        }
        // Nas imagens dos testes, na hora (como o motor), para a cena já sair no primeiro quadro que se espera.
        value = if (EngineRunner.inline) make() else withContext(Dispatchers.Default) { make() }
    }
    val title = Res.s(lesson.titleRes())
    val close: () -> Unit = { nav.back() }
    val d = demo
    if (d == null) {
        // Enquanto monta (um instante): a barra de cima, para dar para sair, e o palco vazio.
        Scaffold(topBar = { DemoTopBar(title, close, null) }, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { pad ->
            Box(Modifier.fillMaxSize().padding(pad))
        }
        return
    }
    DemoPlayer(
        d, title, onClose = close,
        // RF-GUI-11: "Ir para" fecha a demonstração e abre a tela da lição, com o destaque no ponto dela.
        onGo = { nav.back(); showLesson(lesson, nav, spots) },
    )
}
