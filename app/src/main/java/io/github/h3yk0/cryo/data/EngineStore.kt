// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import android.content.Context
import io.github.h3yk0.cryo.domain.engine.EngineOptions
import io.github.h3yk0.cryo.domain.engine.TxKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * O pouco que o motor financeiro guarda (RF-SEG-02): as recorrências que a pessoa disse que não são recorrentes, como
 * **HMAC-SHA256** da chave (nunca a descrição), a inflação que ela informou para comparar o rendimento e (1.6, RF-PRV-10)
 * as duas chaves da previsão do fim do mês. O resto do motor fica só na memória. No modo de teste, um arquivo separado.
 * Também guarda, só em HMAC, o que a pessoa confirmou na importação: as contas fixas (RF-CFX-04) e as transferências entre
 * as contas dela, com os documentos dela (RF-IMP-27).
 */
class EngineStore(ctx: Context, sandbox: Boolean, private val vault: Vault) {
    private val prefs = ctx.getSharedPreferences(if (sandbox) "cryo_engine_teste" else "cryo_engine", Context.MODE_PRIVATE)

    private val _options = MutableStateFlow(read())
    val options: StateFlow<EngineOptions> = _options

    /** O código guardado para uma recorrência (o mesmo que o motor confere ao filtrar). */
    fun hash(key: String): String = vault.hmac(PREFIX + key)

    fun dismiss(key: String) = update(prefs.getStringSet(DISMISSED, emptySet()).orEmpty() + hash(key))

    fun undismiss(key: String) = update(prefs.getStringSet(DISMISSED, emptySet()).orEmpty() - hash(key))

    /** Inflação ao ano informada pela pessoa (0,045 = 4,5%), ou null. */
    var inflation: Double?
        get() = prefs.getFloat(INFLATION, -1f).takeIf { it >= 0f }?.toDouble()
        set(v) {
            prefs.edit().apply { if (v == null) remove(INFLATION) else putFloat(INFLATION, v.toFloat()) }.apply()
            _inflation.value = v
        }

    private val _inflation = MutableStateFlow(inflation)
    val inflationFlow: StateFlow<Double?> = _inflation

    /**
     * As entradas avulsas na previsão por cenários do motor. Null = o Cryo decide sozinho (liga com avulsas em 2 dos 3
     * últimos meses). Desde 21/11/2026 o fim do mês da tela é o real (RF-PRV-10, sem cenários) e esta escolha saiu da tela;
     * fica só para o motor e para os testes.
     */
    var extraIncome: Boolean?
        get() = if (prefs.contains(EXTRA)) prefs.getBoolean(EXTRA, false) else null
        set(v) {
            prefs.edit().apply { if (v == null) remove(EXTRA) else putBoolean(EXTRA, v) }.apply()
            _options.value = read()
        }

    /**
     * RF-CFX-04: a conta fixa que a pessoa já confirmou para uma descrição de extrato ("DEB AUT CIA ENERG" = Luz). Como nas
     * recorrências, fica só o HMAC da descrição normalizada, nunca o texto.
     */
    fun billAlias(description: String): Long? {
        val key = TxKey.of(description)
        if (key.isEmpty()) return null
        return prefs.getLong(BILL + billCode(key), -1L).takeIf { it >= 0 }
    }

    fun learnBill(description: String, billId: Long) {
        val key = TxKey.of(description)
        if (key.isNotEmpty()) prefs.edit().putLong(BILL + billCode(key), billId).apply()
    }

    /**
     * RNF-EST-03 (ERR-088): Planejar › Contas fixas pergunta pelo apelido de cada lançamento dos últimos meses, e cada código
     * é uma ida ao cofre do Android. Por isso o código de cada descrição só é pedido ao cofre uma vez enquanto o app está
     * aberto. A lembrança fica só na memória e tem limite; guarda só descrições, que já estão no banco. Nada novo é gravado
     * (RF-SEG-02), e os documentos (RF-IMP-27) nunca entram nela.
     */
    private val billCodes = object : LinkedHashMap<String, String>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > CODES
    }

    private fun billCode(key: String): String {
        synchronized(billCodes) { billCodes[key] }?.let { return it }
        // A ida ao cofre fica fora da trava: duas threads com a mesma descrição só fazem a mesma conta duas vezes.
        val code = vault.hmac(BILL_PREFIX + key)
        synchronized(billCodes) { billCodes[key] = code }
        return code
    }

    /**
     * RF-IMP-27: a conta que a pessoa confirmou para uma descrição de transferência entre as contas dela, ou
     * [io.github.h3yk0.cryo.importer.OwnTransfers.NOT_OWN] quando ela disse que não é. Só o HMAC da descrição normalizada.
     */
    fun ownAlias(description: String): Long? {
        val key = TxKey.of(description)
        if (key.isEmpty()) return null
        return prefs.getLong(OWN + vault.hmac(OWN_PREFIX + key), Long.MIN_VALUE).takeIf { it != Long.MIN_VALUE }
    }

    fun learnOwn(description: String, accountId: Long) {
        val key = TxKey.of(description)
        if (key.isNotEmpty()) prefs.edit().putLong(OWN + vault.hmac(OWN_PREFIX + key), accountId).apply()
    }

    /**
     * RF-IMP-27: os números de documento que a pessoa confirmou como dela (o CPF que aparece numa transferência para a
     * outra conta dela). Só o HMAC: o número nunca fica guardado.
     */
    fun isMyDocument(document: String): Boolean =
        vault.hmac(DOC_PREFIX + document) in prefs.getStringSet(DOCS, emptySet()).orEmpty()

    fun learnDocuments(documents: Collection<String>) {
        if (documents.isEmpty()) return
        val set = prefs.getStringSet(DOCS, emptySet()).orEmpty()
        val more = documents.map { vault.hmac(DOC_PREFIX + it) }
        if (!set.containsAll(more)) prefs.edit().putStringSet(DOCS, HashSet(set + more)).apply()
    }

    private fun update(set: Set<String>) {
        prefs.edit().putStringSet(DISMISSED, set).apply()
        _options.value = read(set)
    }

    private fun read(set: Set<String> = prefs.getStringSet(DISMISSED, emptySet()).orEmpty()) =
        EngineOptions(dismissed = HashSet(set), extraIncome = if (prefs.contains(EXTRA)) prefs.getBoolean(EXTRA, false) else null)

    fun clear() {
        prefs.edit().clear().apply()
        synchronized(billCodes) { billCodes.clear() }
        _options.value = EngineOptions()
        _inflation.value = null
    }

    private companion object {
        const val DISMISSED = "dismissed"
        const val INFLATION = "inflation"
        const val EXTRA = "extra_income"
        const val PREFIX = "recorrencia:"
        const val BILL = "bill."
        const val BILL_PREFIX = "contafixa:"
        const val OWN = "own."
        const val OWN_PREFIX = "propria:"
        const val DOCS = "own_docs"
        const val DOC_PREFIX = "documento:"

        /** Quantas descrições a lembrança guarda: cobre os ~4 meses que Contas fixas olha, mesmo com extrato importado. */
        const val CODES = 2_048
    }
}
