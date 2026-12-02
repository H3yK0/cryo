// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.domain.FestivePlanner
import io.github.h3yk0.cryo.domain.Festivity
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * RF-FES-01 a 03 (1.8, LA12): as datas festivas e quando as animações aparecem (JVM puro). O Natal vai de 1 a 26 de
 * dezembro e o Réveillon de 27 de dezembro a 6 de janeiro; o Papai Noel passa no máximo 2 vezes por dia, em horas
 * sorteadas; os fogos saem na primeira abertura de cada dia do Réveillon.
 */
class FestivitiesTest {
    private fun d(y: Int, m: Int, day: Int) = LocalDate.of(y, m, day)

    @Test fun asDatas() {
        assertNull(Festivity.on(d(2026, 11, 30)))
        assertEquals(Festivity.NATAL, Festivity.on(d(2026, 12, 1)))
        assertEquals(Festivity.NATAL, Festivity.on(d(2026, 12, 24)))
        assertEquals(Festivity.NATAL, Festivity.on(d(2026, 12, 26)))
        assertEquals(Festivity.REVEILLON, Festivity.on(d(2026, 12, 27)))
        assertEquals(Festivity.REVEILLON, Festivity.on(d(2026, 12, 31)))
        assertEquals(Festivity.REVEILLON, Festivity.on(d(2027, 1, 1)))
        assertEquals(Festivity.REVEILLON, Festivity.on(d(2027, 1, 6)))
        assertNull(Festivity.on(d(2027, 1, 7)))
        assertNull(Festivity.on(d(2027, 7, 15)))
        // Anos bissextos e a virada não mudam nada.
        assertEquals(Festivity.REVEILLON, Festivity.on(d(2028, 1, 1)))
        assertEquals(Festivity.NATAL, Festivity.on(d(2028, 12, 25)))
    }

    @Test fun ondeComeca() {
        assertEquals(d(2026, 12, 27), Festivity.REVEILLON.start(d(2027, 1, 3)))
        assertEquals(d(2026, 12, 27), Festivity.REVEILLON.start(d(2026, 12, 30)))
        assertEquals(d(2026, 12, 1), Festivity.NATAL.start(d(2026, 12, 20)))
    }

    /** Para todas as línguas e regiões (RF-FES-01): a data não depende da língua nem do país. */
    @Test fun todasAsLinguas() {
        for (lang in listOf("pt", "en", "es", "fr", "de", "it", "ja", "ko", "zh", "hi", "ru", "uk", "ar", "he")) {
            assertEquals(Festivity.NATAL, Festivity.on(d(2026, 12, 10), lang, "XX"))
            assertEquals(Festivity.REVEILLON, Festivity.on(d(2027, 1, 2), lang, "XX"))
        }
    }

    @Test fun horasSorteadas() {
        val day = d(2026, 12, 10)
        val a = FestivePlanner.santaSlots(day, salt = 42)
        assertEquals(FestivePlanner.SANTA_PER_DAY, a.size)
        assertEquals(a.sorted(), a)
        assertTrue(a.all { !it.isBefore(FestivePlanner.FIRST) && !it.isAfter(FestivePlanner.LAST) })
        // O mesmo dia e a mesma pessoa: as mesmas horas. Outra pessoa ou outro dia: outras.
        assertEquals(a, FestivePlanner.santaSlots(day, salt = 42))
        assertTrue(a != FestivePlanner.santaSlots(day, salt = 43))
        assertTrue(a != FestivePlanner.santaSlots(day.plusDays(1), salt = 42))
    }

    /** RF-FES-02: abrindo o app de 10 em 10 minutos o dia inteiro, o Papai Noel passa no máximo 2 vezes. */
    @Test fun noMaximoDuasVezesPorDia() {
        for (salt in 1L..200L) {
            val day = d(2026, 12, 1).plusDays(salt % 26)
            val slots = FestivePlanner.santaSlots(day, salt)
            var done = 0
            var passes = 0
            var t = LocalTime.of(7, 0)
            while (t.isBefore(LocalTime.of(23, 50))) {
                if (FestivePlanner.santaDue(slots, t, done)) {
                    passes++
                    done = FestivePlanner.reached(slots, t)
                }
                t = t.plusMinutes(10)
            }
            assertTrue("salt $salt: $passes passagens", passes in 1..2)
        }
    }

    /** Quem só abre o app de noite, depois das duas horas sorteadas, vê o Papai Noel uma vez só. */
    @Test fun depoisDasDuasHorasUmaVezSo() {
        val slots = listOf(LocalTime.of(10, 0), LocalTime.of(15, 0))
        assertFalse(FestivePlanner.santaDue(slots, LocalTime.of(9, 59), done = 0))
        assertTrue(FestivePlanner.santaDue(slots, LocalTime.of(22, 0), done = 0))
        assertEquals(2, FestivePlanner.reached(slots, LocalTime.of(22, 0)))
        assertFalse(FestivePlanner.santaDue(slots, LocalTime.of(22, 5), done = 2))
        // De manhã depois da primeira hora: passa; de tarde depois da segunda: passa de novo.
        assertTrue(FestivePlanner.santaDue(slots, LocalTime.of(11, 0), done = 0))
        assertFalse(FestivePlanner.santaDue(slots, LocalTime.of(12, 0), done = 1))
        assertTrue(FestivePlanner.santaDue(slots, LocalTime.of(16, 0), done = 1))
    }

    /** RF-FES-03: os fogos só no Réveillon, na primeira abertura de cada dia. */
    @Test fun fogosUmaVezPorDia() {
        val day = d(2026, 12, 31)
        assertTrue(FestivePlanner.fireworksDue(Festivity.REVEILLON, day, lastDay = null))
        assertTrue(FestivePlanner.fireworksDue(Festivity.REVEILLON, day, lastDay = day.minusDays(1)))
        assertFalse(FestivePlanner.fireworksDue(Festivity.REVEILLON, day, lastDay = day))
        assertFalse(FestivePlanner.fireworksDue(Festivity.NATAL, d(2026, 12, 20), lastDay = null))
        assertFalse(FestivePlanner.fireworksDue(null, d(2026, 6, 20), lastDay = null))
    }
}
