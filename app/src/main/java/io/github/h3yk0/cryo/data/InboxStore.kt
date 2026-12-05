// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * RF-INI-19 (pedido do Hanry, LA9): o que a central de avisos já mostrou. Guarda só o código HMAC da chave de cada aviso
 * (RF-SEG-02: nunca o texto, o valor ou o nome) e o dia em que ele foi visto, para esquecer o que é velho (mais de
 * [KEEP_DAYS] dias). Um arquivo por conjunto de dados: o modo de teste tem o seu. [version] muda a cada "visto", para as
 * telas recontarem o sino.
 */
class InboxStore(ctx: Context, sandbox: Boolean, private val hasher: (String) -> String) {
    private val prefs = ctx.getSharedPreferences(if (sandbox) "cryo_inbox_teste" else "cryo_inbox", Context.MODE_PRIVATE)
    val version: StateFlow<Int> get() = PrefsWatch.changes(prefs)

    /**
     * RNF-EST-03 (ERR-089): o código de cada aviso é uma ida ao cofre do Android, e o Início pergunta por todos os avisos a
     * cada vez que se desenha. Por isso cada chave vai ao cofre uma vez só enquanto o app está aberto: a lembrança fica só na
     * memória, com limite, e nada novo é gravado (no arquivo continua só o código, RF-SEG-02).
     */
    private val keyCodes = object : LinkedHashMap<String, String>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > CODES
    }

    private val _known = MutableStateFlow(0)

    /** Muda quando códigos novos entram na lembrança ([prepare]): o Início refaz a conta do sino, só com a memória. */
    val known: StateFlow<Int> = _known

    private fun code(key: String): String {
        synchronized(keyCodes) { keyCodes[key] }?.let { return it }
        // A ida ao cofre fica fora da trava: duas threads com a mesma chave só fazem a mesma conta duas vezes.
        val code = hasher(PREFIX + key)
        synchronized(keyCodes) { keyCodes[key] = code }
        return code
    }

    /** Os códigos vistos (lidos uma vez por chamada: a lista é pequena). */
    private fun seenCodes(): Map<String, Long> = prefs.getStringSet(SEEN, emptySet()).orEmpty().mapNotNull { e ->
        val i = e.lastIndexOf('|')
        if (i <= 0) null else e.substring(0, i) to (e.substring(i + 1).toLongOrNull() ?: 0L)
    }.toMap()

    /**
     * RNF-EST-03: "este aviso já foi visto?" só com a lembrança, sem ir ao cofre (pode ser chamado enquanto a tela se desenha).
     * A chave cujo código ainda não está na lembrança fica de fora da resposta: [prepare] o pede ao cofre, por trás.
     */
    fun seenKnown(keys: Collection<String>): Map<String, Boolean> {
        val stored = seenCodes().keys
        val out = HashMap<String, Boolean>(keys.size * 2)
        synchronized(keyCodes) { for (k in keys) keyCodes[k]?.let { out[k] = it in stored } }
        return out
    }

    /** Pede ao cofre os códigos que faltam na lembrança e avisa por [known]. Vai ao cofre: nunca na linha principal. */
    fun prepare(keys: Collection<String>) {
        var added = false
        for (k in keys) {
            if (synchronized(keyCodes) { keyCodes.containsKey(k) }) continue
            code(k)
            added = true
        }
        if (added) _known.update { it + 1 }
    }

    /** Uma função "este aviso já foi visto?" para as regras ([io.github.h3yk0.cryo.domain.Inbox]). Pode ir ao cofre. */
    fun seen(): (String) -> Boolean {
        val codes = seenCodes().keys
        return { key -> code(key) in codes }
    }

    /**
     * Marca os avisos como vistos hoje ([today] em dias desde 1970) e esquece os vistos há mais de [KEEP_DAYS] dias. Pode ir
     * ao cofre pelas chaves que não estão na lembrança (o destaque do Início sempre está: ele só aparece depois do código).
     */
    fun markSeen(keys: Collection<String>, today: Long) {
        if (keys.isEmpty()) return
        val codes = seenCodes().filterValues { today - it <= KEEP_DAYS }.toMutableMap()
        for (k in keys) codes[code(k)] = today
        prefs.edit().putStringSet(SEEN, codes.map { (c, d) -> "$c|$d" }.toSet()).apply()
    }

    /** "Apagar todos os dados" também esquece os avisos vistos (e a lembrança dos códigos). */
    fun clear() {
        synchronized(keyCodes) { keyCodes.clear() }
        PrefsWatch.clearAll(prefs)
    }

    private companion object {
        const val SEEN = "seen"
        const val PREFIX = "inbox:"
        const val KEEP_DAYS = 90L

        /** Quantas chaves a lembrança guarda: os avisos de um dia são poucas dezenas. */
        const val CODES = 512
    }
}
