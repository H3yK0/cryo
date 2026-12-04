// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.WeakHashMap

/**
 * RNF-EST-02 (LA13 da 1.9, ERR-073): a fonte única de "este arquivo de ajustes mudou".
 *
 * Os ajustes que ficam fora do banco (o horário do lembrete, a voz, o orçamento pela renda...) moram em arquivos de
 * preferências. Antes, cada classe que lia um arquivo tinha o próprio contador de mudanças: uma tela que olhava uma cópia
 * não ficava sabendo da mudança feita por outra cópia (o horário escolhido não aparecia até sair e voltar). Aqui o aviso vem
 * do próprio Android, que chama o ouvinte do arquivo a cada mudança, venha ela de qualquer cópia: as telas observam este
 * número e se redesenham na hora.
 *
 * O Android devolve sempre o mesmo objeto para o mesmo arquivo (dentro do processo), então a chave é o próprio objeto
 * (o arquivo de preferências não redefine `equals`). As chaves são "de leve": no app o Android segura o objeto o tempo
 * todo; nos testes, cada teste tem os seus e os de antes podem sair da memória.
 */
object PrefsWatch {
    private val flows = WeakHashMap<SharedPreferences, MutableStateFlow<Int>>()

    // O Android guarda os ouvintes só "de leve": sem esta referência forte (enquanto o arquivo existir), o ouvinte sumiria
    // na próxima limpeza da memória e as telas deixariam de saber das mudanças.
    private val listeners = WeakHashMap<SharedPreferences, SharedPreferences.OnSharedPreferenceChangeListener>()

    /** Um número que sobe a cada mudança no arquivo (as telas leem os valores de novo quando ele muda). */
    @Synchronized
    fun changes(prefs: SharedPreferences): StateFlow<Int> = flows.getOrPut(prefs) {
        val flow = MutableStateFlow(0)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> flow.value = flow.value + 1 }
        listeners[prefs] = listener
        prefs.registerOnSharedPreferenceChangeListener(listener)
        flow
    }

    /**
     * Apaga tudo do arquivo avisando as telas em qualquer Android. O `clear()` do Android só avisa os ouvintes a partir do
     * Android 11; do 8 ao 10 a tela aberta continuaria mostrando o que foi apagado ("Apagar todos os dados"). Tirar chave
     * por chave avisa sempre.
     */
    fun clearAll(prefs: SharedPreferences) {
        val e = prefs.edit()
        for (k in prefs.all.keys) e.remove(k)
        e.apply()
    }
}
