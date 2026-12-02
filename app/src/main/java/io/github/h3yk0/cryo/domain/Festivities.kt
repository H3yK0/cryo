// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay

/**
 * RF-FES-01 (1.8, LA12): as datas festivas. É uma lista: outras datas entram aqui (com as línguas e regiões em que valem),
 * sem mexer no resto. As primeiras valem para todas as línguas e regiões: o Natal (1 a 26 de dezembro) e o Réveillon
 * (27 de dezembro a 6 de janeiro).
 */
enum class Festivity(val key: String, val from: MonthDay, val to: MonthDay) {
    NATAL("natal", MonthDay.of(12, 1), MonthDay.of(12, 26)),
    REVEILLON("reveillon", MonthDay.of(12, 27), MonthDay.of(1, 6));

    /** Este dia está dentro da data? (O Réveillon atravessa a virada do ano.) */
    fun contains(day: LocalDate): Boolean {
        val d = MonthDay.from(day)
        return if (!from.isAfter(to)) !d.isBefore(from) && !d.isAfter(to) else !d.isBefore(from) || !d.isAfter(to)
    }

    /** O primeiro dia desta data festiva que vale para [day] (o Réveillon de 3 de janeiro começou no ano anterior). */
    fun start(day: LocalDate): LocalDate {
        val thisYear = from.atYear(day.year)
        return if (thisYear.isAfter(day)) from.atYear(day.year - 1) else thisYear
    }

    companion object {
        /**
         * A data festiva de [day], ou nenhuma. [language] e [region] ficam para as datas de um lugar só (as de agora valem em
         * todo lugar).
         */
        @Suppress("UNUSED_PARAMETER")
        fun on(day: LocalDate, language: String = "", region: String = ""): Festivity? = entries.firstOrNull { it.contains(day) }

        fun of(key: String?): Festivity? = entries.firstOrNull { it.key == key }
    }
}

/**
 * RF-FES-02 e RF-FES-03 (1.8): quando as animações das datas festivas aparecem. Regra pura: o mesmo dia, a mesma pessoa e
 * a mesma hora dão a mesma resposta.
 *
 * - O **Papai Noel** passa no máximo [SANTA_PER_DAY] vezes por dia, em horas sorteadas (entre [FIRST] e [LAST]; o sorteio
 *   muda a cada dia e de pessoa para pessoa, pelo [salt] guardado no aparelho). Ele passa na primeira vez que o Início
 *   aparece depois de uma hora sorteada; se a pessoa só abre o app depois das duas, ele passa uma vez só.
 * - Os **fogos** do Réveillon saem na primeira abertura do dia.
 */
object FestivePlanner {
    const val SANTA_PER_DAY = 2
    val FIRST: LocalTime = LocalTime.of(9, 0)
    val LAST: LocalTime = LocalTime.of(21, 30)

    /** As horas sorteadas do dia, em ordem. */
    fun santaSlots(day: LocalDate, salt: Long): List<LocalTime> {
        val r = java.util.Random(day.toEpochDay() * 1_000_003L + salt)
        val span = (LAST.toSecondOfDay() - FIRST.toSecondOfDay()).toLong()
        return List(SANTA_PER_DAY) { LocalTime.ofSecondOfDay(FIRST.toSecondOfDay() + (r.nextDouble() * span).toLong()) }.sorted()
    }

    /** Quantas horas sorteadas já chegaram até [now]. */
    fun reached(slots: List<LocalTime>, now: LocalTime): Int = slots.count { !now.isBefore(it) }

    /** O Papai Noel passa agora? [done] = quantas horas sorteadas de hoje já foram usadas (a passagem gasta todas as que chegaram). */
    fun santaDue(slots: List<LocalTime>, now: LocalTime, done: Int): Boolean = reached(slots, now) > done

    /** Os fogos saem agora? Só no Réveillon e uma vez por dia (na primeira abertura). */
    fun fireworksDue(festivity: Festivity?, today: LocalDate, lastDay: LocalDate?): Boolean =
        festivity == Festivity.REVEILLON && lastDay != today
}
