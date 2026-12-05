// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import androidx.annotation.StringRes
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind

/** Paleta usada para categorias, contas, cartões, metas e investimentos (boa leitura no claro e no escuro). */
object Palette {
    val colors: List<Int> = listOf(
        0xFFE53935, 0xFFD81B60, 0xFF8E24AA, 0xFF5E35B1, 0xFF3949AB, 0xFF1E88E5, 0xFF039BE5, 0xFF00ACC1,
        0xFF00897B, 0xFF43A047, 0xFF7CB342, 0xFFC0CA33, 0xFFFDD835, 0xFFFFB300, 0xFFFB8C00, 0xFFF4511E,
        0xFF6D4C41, 0xFF757575, 0xFF546E7A, 0xFF26A69A,
    ).map { it.toInt() }

    fun pick(i: Int): Int = colors[((i % colors.size) + colors.size) % colors.size]
}

/**
 * Uma das 15 categorias sugeridas (RF-AJU-15, a prévia 3 aprovada). [anchor] é o ícone da categoria de sempre que ela
 * acompanha: ela entra logo depois dela (para quem instala e para quem a põe pelo + em Ajustes › Categorias).
 */
class SuggestedCategory(
    val kind: CategoryKind,
    val icon: String,
    val color: Long,
    val anchor: String,
    @StringRes val name: Int,
    @StringRes val keywords: Int,
) {
    /** A categoria pronta, na língua do app, no lugar [order]. */
    fun category(order: Int) = Category(
        name = Res.s(name), kind = kind, icon = icon, color = color.toInt(), keywords = Res.s(keywords), sortOrder = order,
    )
}

object DefaultData {
    private fun c(name: String, kind: CategoryKind, icon: String, color: Long, keywords: String, order: Int) =
        Category(name = name, kind = kind, icon = icon, color = color.toInt(), keywords = keywords, sortOrder = order)

    const val DEBT_ICON = "debt"

    /** O ícone de "Outros" (a categoria que fica quando nenhuma palavra-chave serve). */
    const val MORE_ICON = "more"

    /**
     * Categoria usada nos pagamentos de dívidas (também criada na atualização para a versão 1.1 e nos backups antigos,
     * no lugar 16 de sempre). Quem instala desde a 2.0 a tem no lugar [order] da lista nova.
     */
    fun debtCategory(order: Int = 16) = c(
        Res.s(R.string.cat_debt_name), CategoryKind.EXPENSE, DEBT_ICON, 0xFFB23A48,
        Res.s(R.string.cat_debt_keywords),
        order,
    )

    /**
     * As 15 sugeridas (RF-AJU-15), na ordem da prévia 3: é a ordem da seção "Categorias sugeridas". As palavras-chave
     * delas são as mais específicas, e nas instalações novas elas saem da categoria de sempre (nenhuma fica repetida
     * no mesmo tipo: `CategoryIconsTest`).
     */
    val suggestions: List<SuggestedCategory> = run {
        val e = CategoryKind.EXPENSE
        val i = CategoryKind.INCOME
        listOf(
            SuggestedCategory(e, "pharmacy", 0xFF43A047, "health", R.string.cat_pharmacy_name, R.string.cat_pharmacy_keywords),
            SuggestedCategory(e, "coffee", 0xFF6D4C41, "restaurant", R.string.cat_coffee_name, R.string.cat_coffee_keywords),
            SuggestedCategory(e, "delivery", 0xFFE53935, "restaurant", R.string.cat_delivery_name, R.string.cat_delivery_keywords),
            SuggestedCategory(e, "bar", 0xFF8E24AA, "restaurant", R.string.cat_bar_name, R.string.cat_bar_keywords),
            SuggestedCategory(e, "fitness", 0xFF00897B, "health", R.string.cat_fitness_name, R.string.cat_fitness_keywords),
            SuggestedCategory(e, "clothes", 0xFFD81B60, "shopping", R.string.cat_clothes_name, R.string.cat_clothes_keywords),
            SuggestedCategory(e, "child", 0xFFFB8C00, "pets", R.string.cat_child_name, R.string.cat_child_keywords),
            SuggestedCategory(e, "gas", 0xFF546E7A, "car", R.string.cat_gas_name, R.string.cat_gas_keywords),
            SuggestedCategory(e, "parking", 0xFF3949AB, "car", R.string.cat_parking_name, R.string.cat_parking_keywords),
            SuggestedCategory(e, "taxi", 0xFFFDD835, "car", R.string.cat_taxi_name, R.string.cat_taxi_keywords),
            SuggestedCategory(e, "insurance", 0xFF1E88E5, "receipt", R.string.cat_insurance_name, R.string.cat_insurance_keywords),
            SuggestedCategory(e, "phone", 0xFF00ACC1, "bolt", R.string.cat_phone_name, R.string.cat_phone_keywords),
            SuggestedCategory(i, "apartment", 0xFF43A047, "trending", R.string.cat_rent_in_name, R.string.cat_rent_in_keywords),
            SuggestedCategory(i, "exchange", 0xFF00897B, "trending", R.string.cat_cashback_name, R.string.cat_cashback_keywords),
            SuggestedCategory(i, "party", 0xFFF4511E, "work", R.string.cat_bonus_name, R.string.cat_bonus_keywords),
        )
    }

    private fun suggested(icon: String, order: Int) = suggestions.first { it.icon == icon }.category(order)

    /**
     * As categorias de quem instala (e de "Apagar todos os dados"). As 25 de sempre vêm primeiro e na mesma ordem (os
     * números delas no banco continuam os mesmos), depois as 15 sugeridas (2.0, RF-AJU-15); o lugar na tela (`sortOrder`)
     * põe cada sugerida logo depois da que ela acompanha.
     */
    fun categories(): List<Category> {
        val e = CategoryKind.EXPENSE
        val i = CategoryKind.INCOME
        return listOf(
            c(Res.s(R.string.cat_restaurant_name), e, "restaurant", 0xFFF4511E, Res.s(R.string.cat_restaurant_keywords), 0),
            c(Res.s(R.string.cat_cart_name), e, "cart", 0xFF43A047, Res.s(R.string.cat_cart_keywords), 4),
            c(Res.s(R.string.cat_car_name), e, "car", 0xFF1E88E5, Res.s(R.string.cat_car_keywords), 5),
            c(Res.s(R.string.cat_home_name), e, "home", 0xFF6D4C41, Res.s(R.string.cat_home_keywords), 9),
            c(Res.s(R.string.cat_bolt_name), e, "bolt", 0xFFFFB300, Res.s(R.string.cat_bolt_keywords), 10),
            c(Res.s(R.string.cat_health_name), e, "health", 0xFFE53935, Res.s(R.string.cat_health_keywords), 12),
            c(Res.s(R.string.cat_school_name), e, "school", 0xFF3949AB, Res.s(R.string.cat_school_keywords), 15),
            c(Res.s(R.string.cat_movie_name), e, "movie", 0xFF8E24AA, Res.s(R.string.cat_movie_keywords), 16),
            c(Res.s(R.string.cat_shopping_name), e, "shopping", 0xFFD81B60, Res.s(R.string.cat_shopping_keywords), 17),
            c(Res.s(R.string.cat_subscriptions_name), e, "subscriptions", 0xFF5E35B1, Res.s(R.string.cat_subscriptions_keywords), 19),
            c(Res.s(R.string.cat_spa_name), e, "spa", 0xFFEC407A, Res.s(R.string.cat_spa_keywords), 20),
            c(Res.s(R.string.cat_pets_name), e, "pets", 0xFF7CB342, Res.s(R.string.cat_pets_keywords), 21),
            c(Res.s(R.string.cat_volunteer_name), e, "volunteer", 0xFF00897B, Res.s(R.string.cat_volunteer_keywords), 23),
            c(Res.s(R.string.cat_gift_name), e, "gift", 0xFFFB8C00, Res.s(R.string.cat_gift_keywords), 24),
            c(Res.s(R.string.cat_flight_name), e, "flight", 0xFF039BE5, Res.s(R.string.cat_flight_keywords), 25),
            c(Res.s(R.string.cat_receipt_name), e, "receipt", 0xFF546E7A, Res.s(R.string.cat_receipt_keywords), 26),
            debtCategory(28),
            c(Res.s(R.string.cat_more_expense_name), e, MORE_ICON, 0xFF757575, Res.s(R.string.cat_more_expense_keywords), 29),

            c(Res.s(R.string.cat_work_name), i, "work", 0xFF2E7D32, Res.s(R.string.cat_work_keywords), 30),
            c(Res.s(R.string.cat_laptop_name), i, "laptop", 0xFF00ACC1, Res.s(R.string.cat_laptop_keywords), 32),
            c(Res.s(R.string.cat_sell_name), i, "sell", 0xFFC0CA33, Res.s(R.string.cat_sell_keywords), 33),
            c(Res.s(R.string.cat_trending_name), i, "trending", 0xFF3949AB, Res.s(R.string.cat_trending_keywords), 34),
            c(Res.s(R.string.cat_undo_name), i, "undo", 0xFF8E24AA, Res.s(R.string.cat_undo_keywords), 37),
            c(Res.s(R.string.cat_redeem_name), i, "redeem", 0xFFF4511E, Res.s(R.string.cat_redeem_keywords), 38),
            c(Res.s(R.string.cat_more_income_name), i, MORE_ICON, 0xFF757575, Res.s(R.string.cat_more_income_keywords), 39),

            // 2.0 (RF-AJU-15): as 15 sugeridas, cada uma logo depois da que ela acompanha.
            suggested("coffee", 1), suggested("delivery", 2), suggested("bar", 3),
            suggested("gas", 6), suggested("taxi", 7), suggested("parking", 8),
            suggested("phone", 11),
            suggested("pharmacy", 13), suggested("fitness", 14),
            suggested("clothes", 18),
            suggested("child", 22),
            suggested("insurance", 27),
            suggested("party", 31),
            suggested("exchange", 35), suggested("apartment", 36),
        )
    }
}
