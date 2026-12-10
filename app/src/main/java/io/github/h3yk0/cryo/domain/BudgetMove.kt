// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

/**
 * RF-ORC-04: o que a folha "Remanejar só neste mês" traz escolhido quando abre. Regras puras: a folha de verdade (no painel
 * do mês, RF-ORC-06), os dados da demonstração do painel (`LessonDemoData`, RF-GUI-10) e a demonstração (RF-GUI-09) usam
 * as mesmas, para a demonstração mostrar exatamente o que a folha traria.
 *
 * - Para onde ([to]): a categoria pedida (o "Trazer de outra categoria" da folha da categoria) ou a primeira que passou do
 *   limite, na ordem de `Ledger.budgetUsages` (a que mais apertou, pela fração do limite);
 * - De onde ([from]): a que tem mais livre, fora a de destino;
 * - Quanto ([amount]): o que passou do limite, arredondado para cima em 10 unidades da moeda, até o que a outra tem livre
 *   (sem nada passado, zero: a pessoa digita).
 */
object BudgetMove {
    /** Para onde a folha leva o limite quando abre ([preset]: a categoria pedida). */
    fun to(usages: List<BudgetUsage>, preset: Long? = null): Long? =
        preset ?: usages.firstOrNull { it.remaining < 0 }?.category?.id

    /** De onde a folha tira o limite quando abre (ou quando o destino muda). */
    fun from(usages: List<BudgetUsage>, to: Long?): Long? =
        usages.filter { it.category.id != to && it.remaining > 0 }.maxByOrNull { it.remaining }?.category?.id

    /** Quanto passou do limite na categoria [to] (zero quando ela ainda está dentro). */
    fun need(usages: List<BudgetUsage>, to: Long?): Long =
        usages.firstOrNull { it.category.id == to }?.let { -it.remaining }?.coerceAtLeast(0) ?: 0L

    /** Quanto a folha sugere passar de [from] para [to]. */
    fun amount(usages: List<BudgetUsage>, from: Long?, to: Long?): Long {
        val need = need(usages, to)
        val free = usages.firstOrNull { it.category.id == from }?.remaining?.coerceAtLeast(0) ?: 0L
        return if (need > 0) ((minOf(need, free) + 999) / 1000 * 1000).coerceAtMost(free) else 0L
    }
}
