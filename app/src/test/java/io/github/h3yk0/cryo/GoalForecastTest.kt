// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.Goal
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.domain.engine.Certainty
import io.github.h3yk0.cryo.domain.engine.GoalFit
import io.github.h3yk0.cryo.domain.engine.GoalForecasts
import io.github.h3yk0.cryo.domain.engine.Projection
import io.github.h3yk0.cryo.domain.predict.EndLine
import io.github.h3yk0.cryo.domain.predict.MonthEnds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/**
 * RF-MOT-16 (1.6, LA8-2): a previsão de metas. A sobra da projeção do saldo é repartida entre as metas, primeiro as de prazo
 * mais perto: sobra que cabe, sobra que não cabe, prioridade pelo prazo, meta sem prazo e sobra negativa.
 */
class GoalForecastTest {
    @Before fun strings() = JvmStrings.install()

    private val today = LocalDate.of(2026, 11, 20)

    /** Uma projeção em que o saldo cresce [perMonth] por mês (por dia, proporcional). */
    private fun projection(perMonth: Long, days: Int = 406): Projection {
        val mid = (0..days).map { i -> 100_000L + (perMonth * i / 30.4375).toLong() }
        return Projection(today, days, 100_000L, mid, mid, mid, emptyList(), today, mid.min(), 0.0, null, 1, Certainty.HIGH)
    }

    private fun ledger(vararg goals: Goal, saved: Map<Long, Long> = emptyMap()) = Ledger(
        Snapshot(
            goals = goals.toList(),
            txs = saved.map { (id, v) -> Tx(id = id, type = TxType.GOAL_IN, amount = v, date = today.minusMonths(1), goalId = id, accountId = 1) },
        ),
        today,
    )

    private fun goal(id: Long, target: Long, deadline: LocalDate?) = Goal(id = id, name = "Meta $id", target = target, deadline = deadline, color = 0)

    @Test fun sobraQueCabe() {
        val goal = goal(1, 600_000, today.plusMonths(6))
        val l = ledger(goal)
        val f = GoalForecasts.of(l, projection(300_000))
        val g = f.items.single()
        assertEquals(GoalFit.ON_TIME, g.fit)
        assertTrue("chega em ${g.eta}", g.eta!! <= YearMonth.from(today).plusMonths(2))
        // R$ 6.000,00 em 7 meses (de novembro a maio, contando este), como na folha da meta (ERR-121).
        assertEquals(85_715L, g.neededMonthly)
        assertEquals(l.goalMonthlyNeeded(goal), g.neededMonthly)
        assertTrue("sobra ${f.surplusMonthly}", kotlin.math.abs(f.surplusMonthly - 300_000L) <= 2_000L)
    }

    /**
     * ERR-121: a previsão conta os meses até o prazo como a folha da meta e o fim do mês (contando este). Antes, a folha
     * dizia "Guarde R$ 300,00 por mês para chegar lá em maio de 2027 (7 meses)" e, logo embaixo, "Faltariam R$ 350,00 por
     * mês para chegar no prazo" (6 meses); o topo de Metas dizia "As metas pedem R$ 350,00 por mês".
     */
    @Test fun aMesmaContaDaFolhaDaMeta() {
        // O exemplo do erro: em 20/11/2026, R$ 2.100,00 até 20/05/2027 são 7 meses de R$ 300,00.
        val example = goal(1, 210_000, today.plusMonths(6))
        val one = ledger(example)
        assertEquals(7, one.goalMonthsLeft(example.deadline!!))
        assertEquals(30_000L, one.goalMonthlyNeeded(example))
        val f = GoalForecasts.of(one, projection(0))
        assertEquals(GoalFit.NO_ROOM, f.items.single().fit)
        assertEquals(30_000L, f.neededMonthly)
        assertEquals(30_000L, f.items.single().neededMonthly)
        // Sem sobra nenhuma, falta o valor por mês inteiro: o mesmo da linha de cima.
        assertEquals(30_000L, f.items.single().shortMonthly)
        assertEquals(-30_000L, MonthEnds.of(one).amount(EndLine.OUT_GOALS))

        val deadlines = listOf(
            today, // o prazo neste mês
            today.withDayOfMonth(30), // o último dia deste mês
            LocalDate.of(2026, 12, 1), // o primeiro dia do mês que vem
            LocalDate.of(2027, 5, 31), // o fim do mês do prazo
            LocalDate.of(2027, 12, 31), // mais de um ano
            LocalDate.of(2026, 9, 10), // já passou
        )
        val months = listOf(1, 1, 2, 7, 14, 1)
        for ((i, d) in deadlines.withIndex()) {
            for (saved in listOf(0L, 50_000L)) {
                val g = goal(1, 210_000, d)
                val l = ledger(g, saved = if (saved > 0) mapOf(1L to saved) else emptyMap())
                assertEquals("prazo $d", months[i], l.goalMonthsLeft(d))
                val needed = l.goalMonthlyNeeded(g)!!
                val item = GoalForecasts.of(l, projection(0)).items.single()
                assertEquals("prazo $d, guardado $saved", needed, item.neededMonthly)
                assertEquals("prazo $d, guardado $saved", needed, item.shortMonthly)
            }
        }

        // Com uma sobra que cobre parte da meta, o que faltaria por mês é a parte do valor por mês que ela não cobre.
        val partial = GoalForecasts.of(one, projection(20_000)).items.single()
        assertTrue("faltaria ${partial.shortMonthly}", partial.shortMonthly in 1 until 30_000)

        // Duas metas: o topo de Metas soma os mesmos valores das folhas.
        val near = goal(1, 210_000, today.plusMonths(6))
        val far = goal(2, 500_000, LocalDate.of(2027, 12, 31))
        val two = ledger(near, far)
        assertEquals(two.goalMonthlyNeeded(near)!! + two.goalMonthlyNeeded(far)!!, GoalForecasts.of(two, projection(0)).neededMonthly)
    }

    /**
     * ERR-121: guardar a parte do mês não muda o valor por mês. Antes, com R$ 2.100,00 até maio e os R$ 300,00 de novembro
     * já guardados, a folha passava a dizer R$ 257,15 (de novo em 7 meses, como se faltasse guardar outra vez neste mês),
     * o topo de Metas também, e no dia 1º de dezembro tudo voltava a R$ 300,00.
     */
    @Test fun oValorPorMesNaoMudaDepoisDeGuardarAParteDoMes() {
        val g = goal(1, 210_000, today.plusMonths(6))
        val deposit = Tx(id = 1, type = TxType.GOAL_IN, amount = 30_000, date = today, goalId = 1, accountId = 1)
        fun at(day: LocalDate, vararg txs: Tx) = Ledger(Snapshot(goals = listOf(g), txs = txs.toList()), day)
        val before = at(today)
        val after = at(today, deposit)
        assertEquals(30_000L, before.goalMonthlyNeeded(g))
        assertEquals(30_000L, after.goalMonthlyNeeded(g))
        // No último dia de novembro e no dia 1º de dezembro, com a parte de novembro guardada: o mesmo valor, agora em 6 meses.
        assertEquals(30_000L, at(LocalDate.of(2026, 11, 30), deposit).goalMonthlyNeeded(g))
        val december = at(LocalDate.of(2026, 12, 1), deposit)
        assertEquals(30_000L, december.goalMonthlyNeeded(g))
        assertEquals(6, december.goalMonthsLeft(g.deadline!!))
        // A previsão (o topo de Metas e o "Faltariam" da folha): sem sobra, os meses que faltam pedem o mesmo valor.
        val f = GoalForecasts.of(after, projection(0))
        assertEquals(30_000L, f.neededMonthly)
        assertEquals(30_000L, f.items.single().shortMonthly)
        // O fim do mês: a parte de novembro já foi guardada (nada pendente); dezembro conta com o mesmo valor.
        val november = MonthEnds.of(after)
        assertEquals(-30_000L, november.amount(EndLine.OUT_GOALS))
        assertEquals(0L, november.item(EndLine.OUT_GOALS)!!.pending)
        assertEquals(-30_000L, MonthEnds.of(before).item(EndLine.OUT_GOALS)!!.pending)
        assertEquals(-30_000L, MonthEnds.at(after, YearMonth.of(2026, 12)).amount(EndLine.OUT_GOALS))
    }

    @Test fun sobraQueNaoCabe() {
        val g = GoalForecasts.of(ledger(goal(1, 3_000_000, today.plusMonths(6))), projection(300_000)).items.single()
        assertEquals(GoalFit.LATE, g.fit)
        assertTrue(g.monthsLate >= 3)
        assertTrue(g.shortMonthly > 0)
    }

    @Test fun prioridadePeloPrazo() {
        val near = goal(1, 600_000, today.plusMonths(3))
        val far = goal(2, 900_000, today.plusMonths(4))
        val items = GoalForecasts.of(ledger(far, near), projection(300_000)).items
        assertEquals(listOf(1L, 2L), items.map { it.goal.id })
        assertEquals(GoalFit.ON_TIME, items[0].fit)
        // A de 4 meses fica com o que sobra depois da de 3 meses: não cabe toda.
        assertEquals(GoalFit.LATE, items[1].fit)
    }

    @Test fun metaSemPrazoFicaComODepois() {
        val items = GoalForecasts.of(ledger(goal(1, 600_000, today.plusMonths(3)), goal(2, 600_000, null)), projection(300_000)).items
        val open = items.first { it.goal.id == 2L }
        assertEquals(GoalFit.NO_DEADLINE, open.fit)
        assertTrue(open.eta!! > items.first { it.goal.id == 1L }.eta!!)
    }

    @Test fun sobraNegativaNaoCabeNada() {
        val g = GoalForecasts.of(ledger(goal(1, 100_000, today.plusMonths(6))), projection(-50_000)).items.single()
        assertEquals(GoalFit.NO_ROOM, g.fit)
    }

    @Test fun metaJaCompleta() {
        val g = GoalForecasts.of(ledger(goal(1, 100_000, today.plusMonths(6)), saved = mapOf(1L to 100_000L)), projection(10_000)).items.single()
        assertEquals(GoalFit.DONE, g.fit)
    }
}
