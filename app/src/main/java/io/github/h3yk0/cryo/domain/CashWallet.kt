// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Tx
import java.time.LocalDate

/**
 * RF-CON-10 (LA14 da 1.9, ERR-081): a carteira de dinheiro (a conta do tipo Dinheiro) nunca fica negativa.
 *
 * É o dinheiro que a pessoa tem na mão: "entrou, soma; saiu, tira". Um gasto maior que o dinheiro anotado deixa a carteira
 * em zero, e o que passou é dinheiro que não estava no Cryo (o gasto continua contando inteiro no mês: foi um gasto de
 * verdade). A conta é feita na ordem do tempo: carteira com 0, gasto de 50 → 0; saque de 100 → 100; gasto de 30 → 70.
 * No mesmo dia, as entradas vêm antes das saídas: o Cryo não guarda a hora, e na dúvida o dinheiro que entrou no dia já
 * estava lá. Contas de banco continuam podendo ficar negativas (cheque especial, RF-CON-02).
 *
 * O saldo inicial não é cortado no zero: ele é a base da conta, e quem acertou o saldo da carteira antes da 1.9 (o acerto
 * mexia no saldo inicial, às vezes deixando-o negativo) continua com o acerto valendo. O corte vale depois de cada
 * lançamento. Regra pura, sem Android.
 */
object CashWallet {
    fun isCash(a: Account?): Boolean = a?.type == AccountType.CASH

    /** Um lançamento da carteira: o efeito no saldo, o saldo logo depois e quanto passou do dinheiro que havia (0 = coube). */
    data class Step(val tx: Tx, val effect: Long, val balanceAfter: Long, val missing: Long)

    /**
     * Os lançamentos da carteira [accountId], na ordem da conta (do mais antigo ao mais novo; no mesmo dia, as entradas
     * primeiro e depois as saídas, cada grupo na ordem em que foi lançado), cada um com o saldo depois dele, começando de
     * [initial]. Com [until], só os lançamentos até esse dia (o saldo de hoje não conta os agendados).
     */
    fun steps(initial: Long, txs: List<Tx>, accountId: Long, until: LocalDate? = null): List<Step> {
        val mine = ArrayList<Pair<Tx, Long>>()
        for (t in txs) {
            if (t.accountId != accountId && t.toAccountId != accountId) continue
            if (until != null && t.date.isAfter(until)) continue
            mine += t to AccountStatement.effect(t, accountId)
        }
        mine.sortWith(compareBy({ it.first.date }, { if (it.second >= 0) 0 else 1 }, { it.first.id }))
        var b = initial
        val out = ArrayList<Step>(mine.size)
        for ((t, e) in mine) {
            b += e
            var missing = 0L
            if (b < 0) {
                // Só uma saída pode "faltar": o que passou do dinheiro que havia, nunca mais que o próprio lançamento.
                missing = minOf(-b, maxOf(0L, -e))
                b = 0
            }
            out += Step(t, e, b, missing)
        }
        return out
    }

    /** O saldo da carteira depois dos lançamentos até [until] (nunca abaixo de zero). */
    fun balance(initial: Long, txs: List<Tx>, accountId: Long, until: LocalDate? = null): Long =
        steps(initial, txs, accountId, until).lastOrNull()?.balanceAfter ?: maxOf(0L, initial)

    /**
     * Corrigir o saldo da carteira para [target] (Editar conta): o saldo inicial que dá esse saldo hoje, ou null quando os
     * lançamentos anotados não deixam (a carteira ficou vazia e depois entrou mais do que [target]: nenhum saldo inicial
     * chega lá). Então o acerto é uma saída de hoje ([adjustment]).
     *
     * A conta: com o corte depois de cada lançamento, o saldo final é o maior entre "saldo inicial + tudo o que entrou e
     * saiu" e "o que entrou a mais desde o ponto mais baixo" (a fórmula de Lindley). O segundo não depende do saldo inicial:
     * é o menor saldo possível.
     */
    fun initialFor(target: Long, txs: List<Tx>, accountId: Long, until: LocalDate): Long? {
        if (target < 0) return null
        val effects = steps(0, txs, accountId, until).map { it.effect }
        if (effects.isEmpty()) return target
        var sum = 0L
        var lowest = Long.MAX_VALUE
        for (e in effects) { sum += e; if (sum < lowest) lowest = sum }
        val minimum = sum - lowest
        return if (target >= minimum) target - sum else null
    }

    /**
     * O valor da saída "Ajuste do saldo" de hoje que deixa a carteira com [target] quando nenhum saldo inicial chega lá
     * ([initialFor] devolveu null): a diferença entre o saldo de agora e o novo (o dinheiro que saiu sem ser anotado).
     */
    fun adjustment(current: Long, target: Long): Long = maxOf(0L, current - maxOf(0L, target))
}
