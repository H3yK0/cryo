// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.BudgetMove
import io.github.h3yk0.cryo.domain.BudgetUsage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * RF-ORC-04: as escolhas que a folha "Remanejar só neste mês" já traz (JVM puro): para onde (a que passou do limite), de
 * onde (a de mais folga) e quanto (o que passou, arredondado para cima, sem passar da folga). A folha e a demonstração do
 * painel do mês (RF-GUI-09) usam as mesmas regras, sobre a lista do `Ledger.budgetUsages` (a que mais apertou primeiro).
 */
class BudgetMoveTest {
    private fun cat(id: Long) = Category(id = id, name = "G$id", kind = CategoryKind.EXPENSE, icon = "cart", color = 0)
    private fun use(id: Long, limit: Long, spent: Long) = BudgetUsage(cat(id), limit, spent)

    @Test fun paraOndeVaiAQuePassouDoLimite() {
        val u = listOf(use(1, 10_000, 13_000), use(2, 10_000, 11_000), use(3, 10_000, 2_000))
        assertEquals("a primeira da lista que passou", 1L, BudgetMove.to(u))
        assertEquals("a que a pessoa tocou no painel vale", 3L, BudgetMove.to(u, preset = 3))
        assertNull("nenhuma passou: a pessoa escolhe", BudgetMove.to(listOf(use(1, 10_000, 9_000), use(2, 10_000, 10_000))))
    }

    @Test fun deOndeSaiDaQueTemMaisFolga() {
        val u = listOf(use(1, 10_000, 13_000), use(2, 50_000, 10_000), use(3, 60_000, 30_000), use(4, 5_000, 5_000))
        assertEquals("a de mais folga", 2L, BudgetMove.from(u, to = 1))
        assertEquals("nunca a que recebe: a de mais folga depois dela", 3L, BudgetMove.from(u, to = 2))
        assertNull("sem folga em nenhuma outra", BudgetMove.from(listOf(use(1, 10_000, 13_000), use(4, 5_000, 5_000)), to = 1))
    }

    @Test fun quantoCobreOQuePassouArredondadoParaCima() {
        val u = listOf(use(1, 80_000, 87_490), use(2, 60_000, 21_748))
        assertEquals(7_490L, BudgetMove.need(u, 1))
        assertEquals("o que passou, arredondado para cima (dez unidades da moeda)", 8_000L, BudgetMove.amount(u, from = 2, to = 1))
        assertEquals(
            "num valor redondo, o próprio valor",
            8_000L, BudgetMove.amount(listOf(use(1, 80_000, 88_000), use(2, 60_000, 0)), from = 2, to = 1),
        )
        assertEquals(
            "nunca mais que a folga de onde sai",
            5_000L, BudgetMove.amount(listOf(use(1, 80_000, 88_000), use(2, 5_000, 0)), from = 2, to = 1),
        )
        assertEquals(
            "a que recebe não passou: nada a passar",
            0L, BudgetMove.amount(listOf(use(1, 80_000, 70_000), use(2, 60_000, 0)), from = 2, to = 1),
        )
        assertEquals("sem para onde, nada", 0L, BudgetMove.need(u, null))
        assertEquals("de uma que já passou, nada", 0L, BudgetMove.amount(listOf(use(1, 80_000, 88_000), use(2, 1_000, 2_000)), 2, 1))
    }
}
