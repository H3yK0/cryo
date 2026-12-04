// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt

/**
 * RNF-ACS-02 (issue #10, LA2 da 1.9, ERR-080): nenhum campo fica atrás do teclado.
 *
 * O Cryo desenha a tela de borda a borda (o Android 15 em diante exige) e, nesse modo, o Android **não encolhe a tela**
 * quando o teclado abre: o teclado simplesmente cobre a parte de baixo. Uma lista que vai até o fim da tela acha que o campo
 * tocado está à vista (para ela, está) e não rola. Esta peça, posta na lista, reserva embaixo dela só a parte do teclado que
 * cobre a própria lista: o que já fica embaixo dela (a barra de abas, a barra de navegação do Android) não conta duas
 * vezes. Com a lista do tamanho certo, o Compose rola sozinho até o campo tocado, que fica logo acima do teclado.
 *
 * As folhas (`CryoSheet`) não precisam: o Material já as põe acima do teclado. As telas de cadastro também não: o botão
 * Salvar delas sobe com o teclado (`EditorScaffold`), e a lista acaba em cima dele.
 */
fun Modifier.keyboardSpace(): Modifier = composed {
    val density = LocalDensity.current
    val keyboard = WindowInsets.ime.getBottom(density)
    // Quanto da tela fica embaixo desta lista (em pixels); medido depois de cada posicionamento.
    var below by remember { mutableIntStateOf(0) }
    this
        .onGloballyPositioned { c ->
            below = (c.findRootCoordinates().size.height - c.boundsInRoot().bottom).roundToInt().coerceAtLeast(0)
        }
        .padding(bottom = with(density) { (keyboard - below).coerceAtLeast(0).toDp() })
}
