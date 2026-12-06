// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalAppearAnimations
import io.github.h3yk0.cryo.ui.components.DemoMarks
import io.github.h3yk0.cryo.ui.components.LocalDemoMarks
import io.github.h3yk0.cryo.ui.components.LocalDemoScene
import io.github.h3yk0.cryo.ui.components.LocalGuideCount
import io.github.h3yk0.cryo.ui.components.LocalGuideSpots
import java.text.BreakIterator
import kotlin.math.roundToInt

/*
 * RF-GUI-09 (2.0, LA5): as peças de uma demonstração do "Aprender o Cryo".
 *
 * Uma demonstração é uma linha do tempo em milissegundos que termina (DS-MOV-10). Para cada instante, a cena é desenhada
 * de novo com as peças de verdade das telas (os mesmos cartões, campos e botões) e os dados da demonstração; a câmera
 * aproxima a parte que importa e o dedo de mentira toca o que a legenda manda tocar. A câmera e o dedo seguem as peças
 * pelo nome (`anchor`), nunca por coordenadas fixas: funcionam em qualquer língua, moeda, tema e tamanho de tela.
 *
 * Nada aqui grava nem toca de verdade: a cena não recebe toques nem foco, não mexe no destaque do guia nem nos contadores
 * dele (LocalGuideSpots e LocalGuideCount vazios) e as peças dela aparecem já prontas (sem as animações de "aparecer",
 * que andariam num relógio só delas).
 */

/** Um passo do roteiro: a legenda, até quando ele vai e o instante que o resume (o modo parado mostra esse, RF-GUI-13). */
class DemoStep(val caption: String, val end: Int, val still: Int)

/**
 * Um ponto da câmera no instante [t]: a peça para onde ela olha ([anchor]; null = a cena inteira), o zoom ([z]: 1 = a
 * largura da cena na largura do palco) e onde, dentro da peça, fica o centro da vista ([ax] e [ay], de 0 a 1). Com [fit]
 * (o normal), o zoom nunca corta a peça dos lados: ela cabe inteira na largura do palco, com uma folga, e um texto da
 * peça nunca aparece pela metade. Sem ele, um close de propósito numa parte da peça (o começo do campo, onde a frase é
 * escrita; o canto com a calculadora).
 */
class DemoCam(
    val t: Int, val anchor: String?, val z: Float = 1f, val ax: Float = .5f, val ay: Float = .5f, val fit: Boolean = true,
)

/**
 * Um ponto do dedo no instante [t]: em cima de qual peça e onde nela ([ax] e [ay], de 0 a 1; passam de 1 para o dedo
 * chegar de fora), um deslocamento para o lado em dp ([dx]) e se ele aparece ([alpha]). [lin] = o trecho até o próximo
 * ponto é reto e constante (o arrasto); os outros aceleram e freiam, como a mão de alguém.
 */
class DemoPt(
    val t: Int, val anchor: String, val ax: Float = .5f, val ay: Float = .5f, val dx: Float = 0f,
    val alpha: Float = 1f, val lin: Boolean = false,
)

/**
 * Um destaque: um contorno em volta da peça [anchor] do instante [from] ao [to] (ele aparece e some em [DemoSpot.FADE] ms),
 * para mostrar "é aqui" quando o passo não pede um toque (o resultado no campo, a linha nova no fim do mês). A folga em
 * volta da peça é [padX] dos lados e [padY] em cima e embaixo, em dp (numa linha de lista, pouca: não cobre as vizinhas).
 */
class DemoSpot(val anchor: String, val from: Int, val to: Int, val padX: Float = 6f, val padY: Float = 6f) {
    /** Quanto o destaque aparece no instante [t] (de 0 a 1). */
    fun alphaAt(t: Int): Float = if (t !in from..to) 0f else seg(t, from, from + FADE) * (1f - seg(t, to - FADE, to))

    companion object {
        const val FADE = 300
    }
}

/**
 * A demonstração de uma lição: os passos (com as legendas), a câmera, o dedo, os instantes dos toques, os destaques e a
 * cena, desenhada no instante pedido. A cena só pode depender do instante: a mesma hora dá sempre o mesmo quadro (é isso
 * que deixa voltar, pausar e pular para um passo).
 */
class Demo(
    val lesson: Lesson,
    val steps: List<DemoStep>,
    val cams: List<DemoCam>,
    val finger: List<DemoPt>,
    val taps: List<Int>,
    val spots: List<DemoSpot> = emptyList(),
    val scene: @Composable DemoScope.(t: Int) -> Unit,
) {
    init {
        require(steps.isNotEmpty()) { "uma demonstração tem pelo menos um passo" }
    }

    /** Quanto a demonstração dura (o fim do último passo). */
    val total: Int get() = steps.last().end

    /** O passo que está tocando no instante [t]. */
    fun stepAt(t: Int): Int = steps.indexOfFirst { t < it.end }.let { if (it < 0) steps.lastIndex else it }

    /** Onde o passo [i] começa. */
    fun stepStart(i: Int): Int = if (i <= 0) 0 else steps[(i - 1).coerceAtMost(steps.lastIndex)].end

    /** Os instantes em que a câmera e o dedo precisam saber onde as peças estão (medidos antes de tocar). */
    internal val probeTimes: List<Int> by lazy {
        (cams.mapNotNull { k -> k.t.takeIf { k.anchor != null } } + finger.map { it.t } + spots.map { it.from + DemoSpot.FADE })
            .distinct().sorted()
    }
}

/** O que a cena recebe: o jeito de marcar as peças que a câmera e o dedo seguem. */
class DemoScope internal constructor(internal val anchors: DemoAnchors) {
    /** Marca esta peça da cena com o nome [name] (único na cena). */
    fun Modifier.anchor(name: String): Modifier = this.then(Modifier.onGloballyPositioned { anchors.coords[name] = it })
}

/** Onde cada peça marcada está agora, em pixels da cena (sem a câmera). */
internal class DemoAnchors {
    val coords = HashMap<String, LayoutCoordinates>()
    var root: LayoutCoordinates? = null

    fun sceneRect(name: String): Rect? {
        val c = coords[name] ?: return null
        val r = root ?: return null
        return if (c.isAttached && r.isAttached) r.localBoundingBoxOf(c, clipBounds = false) else null
    }

    /** Todas as peças que estão na cena agora. */
    fun all(): Map<String, Rect> = coords.keys.mapNotNull { n -> sceneRect(n)?.let { n to it } }.toMap()
}

/** Onde cada peça estava em cada instante do roteiro (em pixels da cena), medido antes de tocar. */
internal class DemoProbe(private val samples: Map<Int, Map<String, Rect>>) {
    fun rect(name: String, t: Int): Rect? = samples[t]?.get(name)
}

/* ------------------------------------------ a matemática ------------------------------------------ */

/** Acelera e freia (cúbica), de 0 a 1. */
internal fun ease(x: Float): Float {
    val p = x.coerceIn(0f, 1f)
    return if (p < .5f) 4 * p * p * p else 1 - (-2 * p + 2).let { it * it * it } / 2
}

/** Quanto do trecho de [a] a [b] já passou no instante [t], acelerando e freando. */
fun seg(t: Int, a: Int, b: Int): Float = if (b <= a) (if (t >= b) 1f else 0f) else ease((t - a).toFloat() / (b - a))

/** Quanto do trecho de [a] a [b] já passou no instante [t], em ritmo constante. */
fun lin(t: Int, a: Int, b: Int): Float = if (b <= a) (if (t >= b) 1f else 0f) else ((t - a).toFloat() / (b - a)).coerceIn(0f, 1f)

/** Do valor [a] ao [b] na fração [p]. */
fun lerp(a: Float, b: Float, p: Float) = a + (b - a) * p

/**
 * O pedaço de [text] já "digitado" na fração [fraction], de letra inteira em letra inteira (um emoji ou um caractere com
 * acento nunca sai pela metade).
 */
fun typed(text: String, fraction: Float): String {
    if (fraction >= 1f) return text
    if (fraction <= 0f || text.isEmpty()) return ""
    val bi = BreakIterator.getCharacterInstance().apply { setText(text) }
    val bounds = generateSequence(bi.first()) { bi.next().takeIf { n -> n != BreakIterator.DONE } }.toList()
    val n = ((bounds.size - 1) * fraction).roundToInt()
    return text.substring(0, bounds[n])
}

/** Uma vista da câmera: a escala e o deslocamento que levam a cena para o palco. */
internal class DemoView(val s: Float, val tx: Float, val ty: Float) {
    fun map(p: Offset) = Offset(p.x * s + tx, p.y * s + ty)
}

/** Quanto da largura do palco a peça pode ocupar com o zoom (o resto é a folga dos dois lados). */
private const val CAM_FIT = .94f

/** O deslocamento que nunca mostra o que fica fora da cena (e centraliza quando ela é menor que o palco). */
private fun clampT(v: Float, view: Float, content: Float) = if (content <= view) (view - content) / 2 else v.coerceIn(view - content, 0f)

/**
 * A vista da câmera no instante [t], num palco de [w] × [h] pixels, para uma cena de [sw] × [sh]. Entre dois pontos da
 * câmera ela desliza acelerando e freando; um ponto sem peça (ou com uma peça que não estava na cena) mostra a cena
 * inteira. Em árabe e hebraico, o lugar dentro da peça espelha (a cena já vem espelhada pelo próprio Android).
 */
internal fun demoView(demo: Demo, t: Int, w: Float, h: Float, sw: Float, sh: Float, probe: DemoProbe?, rtl: Boolean): DemoView {
    val base = w / sw
    val zFit = minOf(1f, (h / sh) / base)
    fun target(k: DemoCam): Triple<Float, Float, Float> {
        val r = k.anchor?.let { probe?.rect(it, k.t) } ?: return Triple(sw / 2, sh / 2, zFit)
        val ax = if (rtl) 1f - k.ax else k.ax
        // A peça inteira na largura do palco (nunca menos que a largura da cena: o zoom só diminui até o normal).
        val z = if (k.fit && r.width > 0f) minOf(k.z, maxOf(1f, CAM_FIT * sw / r.width)) else k.z
        return Triple(r.left + ax * r.width, r.top + k.ay * r.height, z)
    }
    val cams = demo.cams
    val (cx, cy, z) = when {
        cams.isEmpty() -> Triple(sw / 2, sh / 2, zFit)
        else -> {
            val i = cams.indexOfLast { it.t <= t }.coerceAtLeast(0)
            if (i >= cams.lastIndex || t < cams[0].t) target(cams[i]) else {
                val p = seg(t, cams[i].t, cams[i + 1].t)
                val a0 = target(cams[i])
                val a1 = target(cams[i + 1])
                Triple(lerp(a0.first, a1.first, p), lerp(a0.second, a1.second, p), lerp(a0.third, a1.third, p))
            }
        }
    }
    val s = base * z
    return DemoView(s, clampT(w / 2 - cx * s, w, sw * s), clampT(h / 2 - cy * s, h, sh * s))
}

/* --------------------------------------------- a cena --------------------------------------------- */

private val NoCount: (String) -> Unit = {}

/**
 * RF-GUI-09 e 13: o que vale dentro da cena. O texto não passa de 100% (a cena é uma tela de celular em miniatura e não
 * caberia), as peças aparecem já prontas, o guia não destaca nem conta nada e as peças sabem que estão numa demonstração
 * ([LocalDemoScene]: o cabeçalho do Início, por exemplo, não mexe na barra de status de verdade) e nada leva a outra
 * tela ([Navigator.None]).
 */
@Composable
internal fun DemoSceneLocals(anchors: DemoAnchors, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    // As partes marcadas dentro das peças de verdade (`Modifier.demoMark`) entram nas mesmas marcas da cena.
    val marks = remember(anchors) { DemoMarks { name -> Modifier.onGloballyPositioned { anchors.coords[name] = it } } }
    CompositionLocalProvider(
        LocalDensity provides Density(d.density, minOf(1f, d.fontScale)),
        LocalAppearAnimations provides false,
        LocalGuideSpots provides null,
        LocalGuideCount provides NoCount,
        LocalDemoScene provides true,
        LocalDemoMarks provides marks,
        // As peças de verdade leem o navegador; na cena ele não leva a lugar nenhum.
        LocalNav provides Navigator.None,
        content = content,
    )
}

/**
 * A folha que sobe de baixo, do jeito da `CryoSheet` (a mesma forma, cor, alça e margens), para a cena mostrar o conteúdo
 * de uma folha de verdade sem abrir uma janela. [open] vai de 0 (fechada) a 1 (aberta); [scroll], de 0 (o começo do
 * conteúdo) a 1 (o fim). A medida e a rolagem saem numa passada só: a mesma hora dá sempre o mesmo quadro.
 */
@Composable
fun DemoScope.SheetOverlay(open: Float, scroll: Float = 0f, content: @Composable ColumnScope.() -> Unit) {
    if (open <= 0f) return
    Box(Modifier.fillMaxSize()) {
        val scrim = BottomSheetDefaults.ScrimColor
        Box(Modifier.fillMaxSize().background(scrim.copy(alpha = scrim.alpha * open.coerceIn(0f, 1f))))
        Surface(
            shape = BottomSheetDefaults.ExpandedShape, color = BottomSheetDefaults.ContainerColor,
            tonalElevation = BottomSheetDefaults.Elevation,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(top = 40.dp)
                .graphicsLayer { translationY = (1f - open.coerceIn(0f, 1f)) * size.height },
        ) {
            Column {
                BottomSheetDefaults.DragHandle(Modifier.align(Alignment.CenterHorizontally))
                ScrolledColumn(scroll, Modifier.fillMaxWidth().clipToBounds().anchor("sheetView")) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), content = content)
                }
            }
        }
    }
}

/**
 * Uma coluna que mostra só o que cabe, rolada na fração [scroll] (0 = o começo, 1 = o fim). Mede e posiciona na mesma
 * passada (sem guardar a altura num estado), para o quadro de cada instante sair certo já da primeira vez.
 */
@Composable
internal fun ScrolledColumn(scroll: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val inner = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        val placeables = measurables.map { it.measure(inner) }
        val contentH = placeables.sumOf { it.height }
        val w = placeables.maxOfOrNull { it.width }?.coerceIn(constraints.minWidth, constraints.maxWidth) ?: constraints.minWidth
        val h = contentH.coerceIn(constraints.minHeight, constraints.maxHeight)
        val shift = ((contentH - h).coerceAtLeast(0) * scroll.coerceIn(0f, 1f)).roundToInt()
        layout(w, h) {
            var y = -shift
            placeables.forEach { it.placeRelative(0, y); y += it.height }
        }
    }
}

/** Para as peças da cena que pedem um "onClick": nada acontece (a cena não recebe toques). */
internal val NoOp: () -> Unit = {}
