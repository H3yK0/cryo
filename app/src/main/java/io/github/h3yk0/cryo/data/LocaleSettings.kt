// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import android.text.format.DateFormat
import io.github.h3yk0.cryo.domain.AppLanguage
import io.github.h3yk0.cryo.domain.AppLocale
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SupportedCurrencies
import io.github.h3yk0.cryo.domain.defaultCurrencyFor
import java.util.Locale

/**
 * Língua e moeda do app (PRD: RF-LNG-02, RF-MOE-02).
 *
 * Ficam num arquivo próprio, lido na hora de abrir o app (antes de qualquer tela), e fora do backup e da transferência para
 * outro celular: no celular novo, o padrão vem do país dele. Vazio = seguir o celular.
 */
object LocaleSettings {
    private const val FILE = "cryo_locale"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_CURRENCY = "currency"
    private const val KEY_PER_APP_SEEN = "per_app_seen"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Língua escolhida em Ajustes, ou null = a do celular. */
    fun chosenLanguage(ctx: Context): AppLanguage? = AppLanguage.forTag(prefs(ctx).getString(KEY_LANGUAGE, null))

    fun setLanguage(ctx: Context, language: AppLanguage?) {
        prefs(ctx).edit().putString(KEY_LANGUAGE, language?.tag.orEmpty()).commit()
    }

    /** Moeda escolhida em Ajustes, ou null = a do país do celular. */
    fun chosenCurrency(ctx: Context): String? = prefs(ctx).getString(KEY_CURRENCY, null)?.takeIf { it in SupportedCurrencies }

    fun setCurrency(ctx: Context, code: String?) {
        prefs(ctx).edit().putString(KEY_CURRENCY, code.orEmpty()).commit()
    }

    /** O que vale agora: a língua do app, o locale para valores e datas, a moeda e o locale das traduções. */
    data class Effective(val language: AppLanguage, val locale: Locale, val currency: String, val resources: Locale)

    /**
     * [system]: o locale do celular (ou o idioma do app escolhido no Android 13+, que o sistema já aplica no contexto).
     * Valores e datas usam o país do celular quando a língua é a mesma (inglês dos EUA ou do Reino Unido, espanhol do México
     * ou da Espanha); as traduções usam a pasta da língua (`values-zh-rCN` para o chinês, `values/` para o português).
     */
    fun effective(ctx: Context, system: Locale): Effective {
        val language = chosenLanguage(ctx) ?: AppLanguage.forLocale(system)
        // O hebraico chega do Android como "iw": compara pelo código novo (RF-LNG-11).
        val sameLanguage = AppLanguage.languageCode(system) == language.code
        val locale = latinDigits(language, if (sameLanguage) system else language.locale)
        val resources = when (language) {
            AppLanguage.PT_BR -> if (sameLanguage) system else language.locale
            AppLanguage.ZH -> language.locale
            else -> locale
        }
        val currency = chosenCurrency(ctx) ?: defaultCurrencyFor(system, language)
        return Effective(language, locale, currency, resources)
    }

    /**
     * RF-LNG-11: no árabe, os números saem com os algarismos 0–9 (os mesmos dos valores, dos extratos e do teclado do celular),
     * não com os arábico-índicos (٠–٩). As outras línguas ficam como estão.
     */
    internal fun latinDigits(language: AppLanguage, locale: Locale): Locale =
        if (language != AppLanguage.AR) locale else Locale.Builder().setLocale(locale).setUnicodeLocaleKeyword("nu", "latn").build()

    /** O locale do celular, como o Android entrega neste contexto (antes de o Cryo trocar a língua). */
    fun systemLocale(base: Context): Locale = base.resources.configuration.locales[0] ?: Locale.getDefault()

    /**
     * RF-LNG-12 (ERR-075): no Android 13 ou mais novo, a língua do Cryo também pode ser escolhida nos Ajustes do Android
     * (Apps › Cryo › Idioma). Antes, uma escolha feita dentro do Cryo vencia para sempre e a página do Android não fazia
     * nada. Agora vale a última escolha: quando a do Android muda, ela passa a ser a do Cryo, e "Padrão do sistema" volta a
     * seguir o celular. Na primeira vez só anota a de agora (nada muda sozinho numa atualização). Nada é escrito na página
     * do Android. Devolve true quando a língua do Cryo mudou.
     */
    fun adoptPerAppLanguage(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) return false
        val tags = runCatching { ctx.getSystemService(LocaleManager::class.java)?.applicationLocales?.toLanguageTags() }.getOrNull() ?: return false
        val p = prefs(ctx)
        val seen = p.getString(KEY_PER_APP_SEEN, null)
        if (seen == tags) return false
        p.edit().putString(KEY_PER_APP_SEEN, tags).commit()
        if (seen == null) return false
        val before = chosenLanguage(ctx)
        val chosen = tags.substringBefore(',').takeIf { it.isNotEmpty() }?.let { AppLanguage.forLocale(Locale.forLanguageTag(it)) }
        setLanguage(ctx, chosen)
        return chosen != before
    }

    /** Um contexto com a língua do app: usado pela Application e pela Activity ao serem criadas. */
    fun wrap(base: Context, system: Locale = systemLocale(base)): Context {
        val e = effective(base, system)
        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList(e.resources))
        return base.createConfigurationContext(config)
    }

    /**
     * Aplica a língua e a moeda às regras sem Android (valores, datas e textos por [Res]) e devolve um contexto com a língua do
     * app. Ao abrir o app e quando a pessoa troca nos Ajustes.
     */
    fun install(base: Context, system: Locale = systemLocale(base)): Context {
        val e = effective(base, system)
        AppLocale.set(e.language, e.locale, e.currency)
        val ctx = wrap(base, system)
        // ERR-058: os números dentro dos textos são formatados com o locale do Cryo, e não com o dos recursos: o Android tira
        // o "-u-nu-latn" do locale dos recursos, e o %d sairia com os algarismos arábico-índicos no árabe.
        Res.text = { id, args -> if (args.isEmpty()) ctx.getString(id) else String.format(AppLocale.locale, ctx.getString(id), *args) }
        Res.plural = { id, n, args ->
            if (args.isEmpty()) ctx.resources.getQuantityString(id, n) else String.format(AppLocale.locale, ctx.resources.getQuantityString(id, n), *args)
        }
        AppLocale.datePattern = { skeleton, locale -> DateFormat.getBestDateTimePattern(locale, skeleton) }
        return ctx
    }
}
