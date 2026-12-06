// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.CreditCard

/**
 * RF-GUI-10: os dados de uma demonstração do "Aprender o Cryo". São os da pessoa (as contas, os cartões, as categorias e
 * os lançamentos dela), completados com os de exemplo **só quando falta o que a lição precisa**: sem conta ativa, a conta
 * principal dos exemplos; sem cartão ativo, o cartão dos exemplos (para simular uma compra parcelada). Os de exemplo
 * seguem a moeda e a escala da pessoa (`SampleScale`) e têm ids negativos, que nunca colidem com os do banco (o Room
 * começa em 1). Regra pura: nada daqui vai para o banco; a demonstração só mostra.
 */
object LessonDemoData {
    /** Os ids dos dados de exemplo (negativos: o banco nunca os usa). */
    const val SAMPLE_ACCOUNT = -1L
    const val SAMPLE_CARD = -2L

    /** O que uma lição precisa nos dados para a demonstração fazer sentido. */
    enum class Need { ACCOUNT, CARD }

    fun needs(l: Lesson): Set<Need> = when (l) {
        Lesson.SIMULATE, Lesson.CARD -> setOf(Need.ACCOUNT, Need.CARD)
        else -> setOf(Need.ACCOUNT)
    }

    /**
     * Os dados da demonstração de [l]: [s] com o que falta. [account] é a conta em que a demonstração lança (a principal
     * da pessoa, se ainda está ativa; senão a primeira ativa; senão a dos exemplos) e [card], o cartão (o primeiro ativo;
     * sem nenhum, o dos exemplos; null quando a lição não precisa de cartão e a pessoa não tem).
     */
    data class Data(val s: Snapshot, val account: Long, val card: Long?, val samples: Set<Need>)

    fun of(l: Lesson, s: Snapshot, defaultAccountId: Long?): Data {
        val needs = needs(l)
        val samples = HashSet<Need>()
        var accounts = s.accounts
        val active = accounts.filter { !it.archived }
        val account = when {
            defaultAccountId != null && active.any { it.id == defaultAccountId } -> defaultAccountId
            active.isNotEmpty() -> active.minWith(compareBy<Account>({ it.sortOrder }, { it.id })).id
            else -> {
                samples += Need.ACCOUNT
                accounts = accounts + Account(
                    id = SAMPLE_ACCOUNT, name = Res.s(R.string.wallet_conta_principal), type = AccountType.CHECKING,
                    initialBalance = SampleScale.m(150_000), color = Palette.pick(3),
                )
                SAMPLE_ACCOUNT
            }
        }
        var cards = s.cards
        val activeCard = cards.firstOrNull { !it.archived }?.id
        val card = when {
            activeCard != null -> activeCard
            Need.CARD in needs -> {
                samples += Need.CARD
                cards = cards + CreditCard(
                    id = SAMPLE_CARD, name = Res.s(R.string.sample_roxo), limitAmount = SampleScale.m(350_000),
                    closingDay = 3, dueDay = 10, color = Palette.pick(2), payAccountId = account,
                )
                SAMPLE_CARD
            }
            else -> null
        }
        val out = if (samples.isEmpty()) s else s.copy(accounts = accounts, cards = cards)
        return Data(out, account, card, samples)
    }
}
