// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import android.content.Context
import java.time.LocalDate

/**
 * RF-FES-02 e 03 (1.8): o que as datas festivas guardam no aparelho: só o sorteio da pessoa (um número), quantas horas
 * sorteadas de hoje o Papai Noel já usou e o dia dos últimos fogos. Nada de dados de dinheiro, fora do backup.
 */
class FestiveStore(context: Context) {
    private val p = context.applicationContext.getSharedPreferences("cryo_festive", Context.MODE_PRIVATE)

    /** O sorteio desta instalação (o Papai Noel não passa na mesma hora para todo mundo). */
    val salt: Long
        get() = p.getLong("salt", 0L).takeIf { it != 0L } ?: java.security.SecureRandom().nextLong().let { v ->
            val s = if (v == 0L) 1L else v
            p.edit().putLong("salt", s).apply()
            s
        }

    /** Quantas horas sorteadas de [day] já foram usadas pelo Papai Noel. */
    fun santaDone(day: LocalDate): Int = if (p.getLong("santa_day", Long.MIN_VALUE) == day.toEpochDay()) p.getInt("santa_done", 0) else 0

    fun setSantaDone(day: LocalDate, done: Int) = p.edit().putLong("santa_day", day.toEpochDay()).putInt("santa_done", done).apply()

    /** O dia dos últimos fogos. */
    val fireworksDay: LocalDate?
        get() = p.getLong("fireworks_day", Long.MIN_VALUE).takeIf { it != Long.MIN_VALUE }?.let(LocalDate::ofEpochDay)

    fun setFireworksDay(day: LocalDate) = p.edit().putLong("fireworks_day", day.toEpochDay()).apply()

    fun clear() = p.edit().clear().apply()
}
