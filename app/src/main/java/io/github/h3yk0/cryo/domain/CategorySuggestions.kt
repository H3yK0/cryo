// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain

import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.SuggestedCategory
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind

/**
 * As "Categorias sugeridas" de Ajustes › Categorias (RF-AJU-15), em regra pura: quais aparecem e onde cada uma entra.
 * Para quem já usa, nada entra sozinho: é a pessoa que toca no +.
 */
object CategorySuggestions {
    /**
     * As sugeridas de [kind] que a pessoa ainda não tem, na ordem da prévia. Some a que já tem uma categoria do mesmo
     * tipo, mesmo arquivada, com o mesmo nome (sem acento nem maiúsculas) ou com o mesmo ícone.
     */
    fun missing(all: List<Category>, kind: CategoryKind): List<SuggestedCategory> {
        val same = all.filter { it.kind == kind }
        val names = same.mapTo(HashSet()) { key(it.name) }
        val icons = same.mapTo(HashSet()) { it.icon }
        return DefaultData.suggestions.filter { s -> s.kind == kind && s.icon !in icons && key(Res.s(s.name)) !in names }
    }

    /**
     * O lugar da sugerida na lista: o mesmo da categoria de sempre que ela acompanha (a tela ordena pelo lugar e depois
     * pela ordem de criação, então ela aparece logo depois); sem ela, logo antes de "Outros"; sem as duas, no fim, como
     * uma categoria criada pela pessoa.
     */
    fun orderFor(s: SuggestedCategory, all: List<Category>): Int {
        val same = all.filter { it.kind == s.kind && !it.archived }
        same.firstOrNull { it.icon == s.anchor }?.let { return it.sortOrder }
        same.firstOrNull { it.icon == DefaultData.MORE_ICON }?.let { return it.sortOrder - 1 }
        return END
    }

    /** A categoria que o + põe: o nome, o ícone, a cor e as palavras-chave na língua do app, no lugar certo. */
    fun categoryFor(s: SuggestedCategory, all: List<Category>): Category = s.category(orderFor(s, all))

    /** O lugar das categorias criadas pela pessoa (o cadastro usa o mesmo). */
    const val END = 100

    /**
     * RF-AJU-15, opção A (aprovada pelo Hanry em 04/12/2026): no empate de palavra-chave, ganha a categoria sugerida.
     * Quem já usa e põe uma sugerida pelo + tem a mesma palavra também numa categoria de hoje ("uber" no Transporte e em
     * "App de transporte e táxi"); as categorias da pessoa não mudam, então a escolha acontece aqui. A sugerida é
     * reconhecida pelo ícone; entre duas que não são sugeridas (ou duas sugeridas), [challenger] não passa na frente e
     * vale a ordem da lista, como antes.
     */
    fun winsTie(challenger: Category, holder: Category?): Boolean =
        holder != null && challenger.icon in ICONS && holder.icon !in ICONS

    private val ICONS: Set<String> by lazy { DefaultData.suggestions.mapTo(HashSet()) { it.icon } }

    private fun key(name: String) = name.normalized().trim()
}
