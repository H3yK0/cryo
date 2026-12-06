// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

/**
 * RF-LNG-10: o mesmo "mês de vida" dos exemplos em valores que parecem de verdade em cada moeda (um salário de R$ 4.200
 * vira ¥210.000, ₩2.520.000, ₹84.000). Fatores inteiros, para as contas dos exemplos continuarem batendo; as moedas que
 * não estão aqui ficam com os números do real. Usada pelos dados de exemplo (`SampleData`) e, desde a 2.0, pelas
 * demonstrações das lições (RF-GUI-10), que completam os dados da pessoa com os de exemplo.
 */
object SampleScale {
    private val SCALE = mapOf(
        "MXN" to 4, "UYU" to 8, "CNY" to 2, "HKD" to 2, "TWD" to 8, "INR" to 20, "JPY" to 50, "KRW" to 600,
        "ARS" to 300, "CLP" to 200, "COP" to 1000,
        // 1.6 (RF-LNG-11): rublo, grívnia, shekel e as moedas árabes.
        "RUB" to 20, "UAH" to 5, "ILS" to 3, "SAR" to 3, "AED" to 3, "EGP" to 3,
    )

    /** Um valor dos exemplos (pensado em reais) na moeda do app. Em moedas sem centavos, arredonda para a unidade. */
    fun m(cents: Long): Long {
        val k = SCALE[AppLocale.currency.currencyCode] ?: return cents
        val v = cents * k
        return if (AppLocale.fractionDigits == 0) Math.round(v / 100.0) * 100 else v
    }
}
