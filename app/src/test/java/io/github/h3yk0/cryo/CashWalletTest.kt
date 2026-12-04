// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.AccountStatement
import io.github.h3yk0.cryo.domain.CashWallet
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Snapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import kotlin.random.Random

/**
 * RF-CON-10 (LA14 da 1.9, ERR-081): a carteira de dinheiro nunca fica negativa. "Entrou, soma; saiu, tira": um gasto maior
 * que o dinheiro anotado deixa a carteira em zero, com a marca do que faltou; o gasto conta inteiro no mês; as contas de
 * banco continuam podendo ficar negativas.
 */
class CashWalletTest {
    init { JvmStrings.install() }

    private val today = LocalDate.of(2026, 12, 15)
    private val dec = YearMonth.of(2026, 12)
    private fun d(day: Int) = LocalDate.of(2026, 12, day)
    private val bank = Account(id = 1, name = "Banco", initialBalance = 0, color = 0)
    private val wallet = Account(id = 2, name = "Carteira", type = AccountType.CASH, initialBalance = 0, color = 0)

    private fun ledger(vararg txs: Tx, accounts: List<Account> = listOf(bank, wallet)) =
        Ledger(Snapshot(accounts = accounts, txs = txs.toList()), today)

    private fun spend(id: Long, v: Long, day: LocalDate, account: Long = 2) =
        Tx(id = id, type = TxType.EXPENSE, amount = v, date = day, accountId = account, description = "Gasto $id")

    /** Saque: do banco para a carteira. */
    private fun withdraw(id: Long, v: Long, day: LocalDate) =
        Tx(id = id, type = TxType.TRANSFER, amount = v, date = day, accountId = 1, toAccountId = 2)

    /** As linhas do extrato da carteira no mês, do mais antigo ao mais novo. */
    private fun lines(l: Ledger) = AccountStatement.month(l, 2, dec).reversed().flatMap { it.lines.reversed() }

    @Test fun carteiraNuncaFicaNegativa() {
        // O exemplo do PRD: carteira com 0, gasto de 50 → 0; saque de 100 → 100; gasto de 30 → 70.
        val l = ledger(spend(1, 5_000, d(1)), withdraw(2, 10_000, d(2)), spend(3, 3_000, d(3)))
        assertEquals(7_000L, l.balance(2))
        // O banco continua podendo ficar negativo: o saque saiu dele (cheque especial, RF-CON-02).
        assertEquals(-10_000L, l.balance(1))
        // O saldo total, o patrimônio e a previsão partem do saldo da carteira, nunca de um negativo dela.
        assertEquals(-3_000L, l.totalBalance)
        assertEquals(l.totalBalance, l.netWorth)
        // O gasto conta inteiro no mês: foi um gasto de verdade, com dinheiro que não estava anotado.
        assertEquals(8_000L, l.monthSummary(dec).expense)
    }

    @Test fun extratoDaCarteiraMostraOQueFaltou() {
        val l = ledger(spend(1, 5_000, d(1)), withdraw(2, 10_000, d(2)), spend(3, 3_000, d(3)))
        val ls = lines(l)
        assertEquals(listOf(1L, 2L, 3L), ls.map { it.tx.id })
        assertEquals(listOf(0L, 10_000L, 7_000L), ls.map { it.balanceAfter })
        assertEquals(listOf(5_000L, 0L, 0L), ls.map { it.missing })
        // O fim do último dia é o saldo da carteira; o saldo antes de cada dia segue a mesma conta.
        assertEquals(l.balance(2), AccountStatement.month(l, 2, dec).first().endBalance)
        assertEquals(0L, AccountStatement.balanceBefore(l, 2, d(2)))
        assertEquals(10_000L, AccountStatement.balanceBefore(l, 2, d(3)))
        // Só o que passou do dinheiro anotado falta: com 20 na carteira, um gasto de 50 deixa faltando 30.
        val partial = lines(ledger(withdraw(1, 2_000, d(1)), spend(2, 5_000, d(2))))
        assertEquals(listOf(0L, 3_000L), partial.map { it.missing })
    }

    @Test fun entrouESaiuOMesmoValorFicaZerado() {
        // O exemplo do Hanry: entrou 50, saiu 50. O saldo fica zerado e a última movimentação do extrato é o gasto.
        val l = ledger(withdraw(1, 5_000, d(1)), spend(2, 5_000, d(2)))
        assertEquals(0L, l.balance(2))
        val last = AccountStatement.month(l, 2, dec).first().lines.first()
        assertEquals(2L, last.tx.id)
        assertEquals(0L, last.balanceAfter)
        assertEquals(0L, last.missing)
    }

    @Test fun noMesmoDiaAEntradaVemAntes() {
        // O gasto foi anotado antes do saque, no mesmo dia: o Cryo não guarda a hora, e o dinheiro do saque já estava lá.
        val l = ledger(spend(1, 3_000, d(5)), withdraw(2, 10_000, d(5)))
        assertEquals(7_000L, l.balance(2))
        val day = AccountStatement.month(l, 2, dec).single()
        assertEquals(listOf(1L, 2L), day.lines.map { it.tx.id }) // na tela, o mais novo da conta primeiro: o gasto
        assertTrue(day.lines.all { it.missing == 0L })
        assertEquals(7_000L, day.endBalance)
    }

    @Test fun aOrdemDaListaNaoMuda() {
        // O banco de dados entrega do mais novo ao mais antigo; a conta da carteira não pode depender disso.
        val txs = listOf(spend(1, 5_000, d(1)), withdraw(2, 10_000, d(2)), spend(3, 3_000, d(3)), spend(4, 8_000, d(3)))
        val forward = ledger(*txs.toTypedArray())
        val backward = ledger(*txs.reversed().toTypedArray())
        assertEquals(forward.balance(2), backward.balance(2))
        assertEquals(lines(forward), lines(backward))
    }

    @Test fun contaDeBancoContinuaPodendoFicarNegativa() {
        val l = ledger(spend(1, 5_000, d(1), account = 1), Tx(id = 2, type = TxType.INCOME, amount = 2_000, date = d(2), accountId = 1))
        assertEquals(-3_000L, l.balance(1))
        assertEquals(listOf(-5_000L, -3_000L), AccountStatement.month(l, 1, dec).reversed().flatMap { it.lines.reversed() }.map { it.balanceAfter })
        assertTrue(AccountStatement.month(l, 1, dec).flatMap { it.lines }.all { it.missing == 0L })
    }

    @Test fun acertoAntigoNoSaldoInicialContinuaValendo() {
        // Antes da 1.9, corrigir o saldo mexia no saldo inicial e às vezes o deixava negativo: o acerto continua valendo.
        val old = wallet.copy(initialBalance = -4_000)
        assertEquals(3_000L, ledger(withdraw(1, 10_000, d(1)), spend(2, 3_000, d(2)), accounts = listOf(bank, old)).balance(2))
        // Sem nenhum lançamento, a carteira também nunca mostra negativo.
        assertEquals(0L, ledger(accounts = listOf(bank, old)).balance(2))
    }

    @Test fun agendadoNaoMexeNoSaldoDeHoje() {
        // Hoje é 15/12; o gasto de 20/12 ainda não aconteceu.
        val l = ledger(withdraw(1, 10_000, d(1)), spend(2, 15_000, d(20)))
        assertEquals(10_000L, l.balance(2))
        val future = AccountStatement.month(l, 2, dec).first { it.date == d(20) }
        assertEquals(0L, future.endBalance)
        assertEquals(5_000L, future.lines.single().missing)
    }

    @Test fun corrigirOSaldoDaCarteira() {
        val txs = listOf(spend(1, 5_000, d(1)), withdraw(2, 10_000, d(2)), spend(3, 3_000, d(3)))
        // Hoje a carteira tem 70. Para 100, basta um saldo inicial de 80 (80 − 50 + 100 − 30).
        assertEquals(8_000L, CashWallet.initialFor(10_000, txs, 2, today))
        assertEquals(10_000L, CashWallet.balance(8_000, txs, 2, today))
        // Para 60, nenhum saldo inicial chega lá (o saque de 100 veio depois de a carteira esvaziar): um ajuste de 10 hoje.
        assertNull(CashWallet.initialFor(6_000, txs, 2, today))
        assertEquals(1_000L, CashWallet.adjustment(7_000, 6_000))
        assertEquals(6_000L, CashWallet.balance(0, txs + spend(4, 1_000, today), 2, today))
        // Sem lançamentos, qualquer saldo vale; negativo, nunca.
        assertEquals(5_000L, CashWallet.initialFor(5_000, emptyList(), 2, today))
        assertNull(CashWallet.initialFor(-1, txs, 2, today))
        assertEquals(0L, CashWallet.adjustment(7_000, 9_000))
    }

    @Test fun corrigirOSaldoChegaAoValorPedido() {
        // Mil carteiras sorteadas (semente fixa): o saldo nunca fica negativo, segue a conta "entrou, soma; saiu, tira" com
        // o corte no zero, e corrigir chega sempre ao valor pedido (pelo saldo inicial ou pelo ajuste de hoje).
        val rnd = Random(81)
        repeat(1_000) { case ->
            val n = rnd.nextInt(0, 12)
            val txs = (1..n).map { i ->
                val day = d(rnd.nextInt(1, 16))
                val v = rnd.nextLong(1, 20_000)
                if (rnd.nextBoolean()) spend(i.toLong(), v, day) else withdraw(i.toLong(), v, day)
            }
            val initial = rnd.nextLong(-5_000, 20_000)
            // A conta feita à mão, na ordem da carteira.
            var b = initial
            for (t in txs.sortedWith(compareBy({ it.date }, { if (it.type == TxType.TRANSFER) 0 else 1 }, { it.id }))) {
                b += if (t.type == TxType.TRANSFER) t.amount else -t.amount
                if (b < 0) b = 0
            }
            val now = CashWallet.balance(initial, txs, 2, today)
            assertEquals("caso $case", if (txs.isEmpty()) maxOf(0L, initial) else b, now)
            assertTrue("caso $case: negativo", now >= 0)
            for (target in listOf(0L, now / 2, now, now + 3_000, rnd.nextLong(0, 30_000))) {
                val init = CashWallet.initialFor(target, txs, 2, today)
                if (init != null) {
                    assertEquals("caso $case, alvo $target", target, CashWallet.balance(init, txs, 2, today))
                } else {
                    val adjust = CashWallet.adjustment(now, target)
                    assertTrue("caso $case, alvo $target: o ajuste é uma saída", adjust > 0)
                    val after = CashWallet.balance(initial, txs + spend(99, adjust, today), 2, today)
                    assertEquals("caso $case, alvo $target (com o ajuste)", target, after)
                }
            }
        }
    }
}
