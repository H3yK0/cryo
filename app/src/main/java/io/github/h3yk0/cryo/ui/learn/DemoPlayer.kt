// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.learn

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.annotation.VisibleForTesting
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PanToolAlt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.Motion
import io.github.h3yk0.cryo.ui.components.animationsOn
import io.github.h3yk0.cryo.ui.components.motion

/*
 * DS-COMP-32 (2.0, LA5): o tocador das demonstrações do "Aprender o Cryo" (RF-GUI-09 e 13).
 *
 * O palco mostra a cena (as peças de verdade das telas, desenhadas no instante da linha do tempo) atrás de uma câmera que
 * aproxima e desliza; por cima, o dedo de mentira. Embaixo, a barrinha dos passos, a legenda e os controles.
 *
 * Antes de tocar, a cena é medida uma vez em cada instante que a câmera e o dedo usam, sem aparecer: a câmera sabe para
 * onde olhar mesmo antes de a peça chegar à tela, e o filme anda igual do começo ao fim, em qualquer língua e tamanho.
 *
 * A linha do tempo anda com o relógio dos quadros do Compose (`withFrameMillis`), nunca com `delay()`: os testes controlam
 * o relógio e a mesma hora dá sempre o mesmo quadro. Ela termina (DS-MOV-10): no fim, a cena para no último quadro e
 * espera. Com as animações desligadas ou com o leitor de tela, os passos ficam parados (RF-GUI-13).
 */

/** A proporção da cena: uma tela de celular em pé (a da prévia aprovada, 393 × 852 dp). */
private const val SCENE_ASPECT = 852f / 393f

/** "Voltar um passo" logo no começo de um passo (até aqui, em ms) volta para o passo anterior, como num vídeo. */
private const val BACK_GRACE = 600

/** O máximo que a linha do tempo anda num quadro: um engasgo do celular atrasa o filme em vez de pular um toque. */
private const val MAX_STEP = 50L

/** Quantos quadros a medida espera por um instante antes de seguir com o que tem (nunca trava a demonstração). */
private const val PROBE_PATIENCE = 8

/**
 * Para os testes: a cena fica na árvore de acessibilidade, para conferir o que ela mostra (os dados da pessoa, os valores
 * escondidos). No app, a cena é lida como uma imagem só (RF-GUI-13).
 */
@VisibleForTesting
internal var demoSceneSemantics = false

/**
 * Para os testes: recebe o estado de cada tocador que nasce, para pôr a cena num instante exato (as imagens de cada passo)
 * e conferir onde a linha do tempo está. No app, ninguém escuta.
 */
@VisibleForTesting
internal var demoStateForTests: ((DemoState) -> Unit)? = null

/**
 * Para os testes: recebe a medida de cada demonstração (onde cada peça estava em cada instante do roteiro), para conferir
 * que a câmera, o dedo e os destaques acham a peça que procuram. No app, ninguém escuta.
 */
@VisibleForTesting
internal var demoProbeForTests: ((Demo, DemoProbe) -> Unit)? = null

/** O estado do tocador: o instante, se toca e o passo do modo parado. Sobrevive a girar o celular. */
@Stable
class DemoState internal constructor(val demo: Demo) {
    /** O instante da linha do tempo, em ms (de 0 ao fim). */
    var time by mutableIntStateOf(0)
        internal set

    /** Tocando (false = pausado ou no fim). */
    var playing by mutableStateOf(true)
        internal set

    /** O passo mostrado no modo parado (RF-GUI-13). */
    var stillStep by mutableIntStateOf(0)
        internal set

    /** Muda a cada pulo (voltar, ver de novo, um passo da barrinha): o relógio recomeça dali. */
    internal var jumps by mutableIntStateOf(0)
        private set

    /** A demonstração chegou ao fim (a cena para no último quadro). */
    val ended: Boolean get() = time >= demo.total

    /** O passo da legenda: no modo parado, o escolhido; tocando, o do instante. */
    fun step(still: Boolean): Int = if (still) stillStep.coerceIn(0, demo.steps.lastIndex) else demo.stepAt(time)

    /** O instante que a cena desenha: no modo parado, o que resume o passo. */
    fun sceneTime(still: Boolean): Int = if (still) demo.steps[step(true)].still else time.coerceIn(0, demo.total)

    /** Pausar e continuar; no fim, ver de novo. */
    fun toggle() { if (ended) replay() else playing = !playing }

    fun replay() = jump(0)

    /** Volta ao começo do passo; logo no começo dele, ao passo anterior. */
    fun back() {
        val i = demo.stepAt(time)
        val start = demo.stepStart(i)
        jump(if (time - start < BACK_GRACE && i > 0) demo.stepStart(i - 1) else start)
    }

    /** Vai para o passo [i] (a barrinha) e toca dali. */
    fun goTo(i: Int) = jump(demo.stepStart(i.coerceIn(0, demo.steps.lastIndex)))

    fun prev() { stillStep = (stillStep - 1).coerceAtLeast(0) }
    fun next() { stillStep = (stillStep + 1).coerceAtMost(demo.steps.lastIndex) }

    internal fun jump(t: Int) {
        time = t.coerceIn(0, demo.total)
        playing = true
        jumps++
    }

    companion object {
        internal fun saver(demo: Demo) = Saver<DemoState, IntArray>(
            save = { intArrayOf(it.time, if (it.playing) 1 else 0, it.stillStep) },
            restore = { a ->
                DemoState(demo).apply {
                    time = a[0].coerceIn(0, demo.total)
                    playing = a[1] == 1
                    stillStep = a[2].coerceIn(0, demo.steps.lastIndex)
                }
            },
        )
    }
}

@Composable
internal fun rememberDemoState(demo: Demo): DemoState = rememberSaveable(demo, saver = DemoState.saver(demo)) { DemoState(demo) }

/**
 * RF-GUI-13: os passos ficam parados com "Animações do app" desligada, com "Remover animações" ligado no Android ou com o
 * leitor de tela (a exploração pelo toque) ligado.
 */
@Composable
internal fun rememberDemoStill(): Boolean {
    val animations = animationsOn()
    val touch = rememberTouchExploration()
    return !animations || touch
}

/** O leitor de tela (a exploração pelo toque do TalkBack) está ligado? Acompanha a mudança com a tela aberta. */
@Composable
private fun rememberTouchExploration(): Boolean {
    val ctx = LocalContext.current
    val am = remember(ctx) { ctx.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager }
    var on by remember(am) { mutableStateOf(am?.isTouchExplorationEnabled == true) }
    DisposableEffect(am) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { on = it }
        am?.addTouchExplorationStateChangeListener(listener)
        onDispose { am?.removeTouchExplorationStateChangeListener(listener) }
    }
    return on
}

/**
 * DS-COMP-32: o tocador inteiro (TELA-DEMO). [title] é o nome da lição; [onClose] fecha (o X e o Voltar); [onGo] é o
 * "Ir para" do fim (RF-GUI-11).
 */
@Composable
fun DemoPlayer(demo: Demo, title: String, onClose: () -> Unit, onGo: () -> Unit, modifier: Modifier = Modifier) {
    val state = rememberDemoState(demo)
    LaunchedEffect(state) { demoStateForTests?.invoke(state) }
    val still = rememberDemoStill()
    var probe by remember(demo) { mutableStateOf<DemoProbe?>(null) }
    val ready = probe != null

    // O leitor de tela ligado (ou desligado) no meio: o passo continua o mesmo.
    var wasStill by rememberSaveable { mutableStateOf(still) }
    LaunchedEffect(still) {
        if (still == wasStill) return@LaunchedEffect
        if (still) state.stillStep = demo.stepAt(state.time) else state.goTo(state.stillStep)
        wasStill = still
    }

    // A linha do tempo: anda com o relógio dos quadros e para no fim (DS-MOV-10).
    LaunchedEffect(state, ready, still, state.playing, state.jumps) {
        if (!ready || still || !state.playing) return@LaunchedEffect
        if (state.ended) { state.playing = false; return@LaunchedEffect }
        var last = withFrameMillis { it }
        while (state.time < demo.total) {
            val now = withFrameMillis { it }
            state.time = (state.time + (now - last).coerceIn(0L, MAX_STEP)).toInt().coerceAtMost(demo.total)
            last = now
        }
        state.playing = false
    }

    // Saiu do app (ou a tela apagou): a demonstração pausa e espera a pessoa voltar.
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, state) {
        val observer = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP && !state.ended) state.playing = false }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }

    val step by remember(state, still) { derivedStateOf { state.step(still) } }
    val ended by remember(state) { derivedStateOf { state.ended } }
    val n = demo.steps.size

    Scaffold(
        modifier = modifier,
        topBar = { DemoTopBar(title, onClose, Res.s(R.string.learn_count, step + 1, n)) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            DemoStage(
                demo, state, still, probe,
                onMeasured = { probe = it; demoProbeForTests?.invoke(demo, it) },
                onTap = { if (ready && !still) state.toggle() },
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
            )
            StepBar(demo, state, still, step) { i -> if (still) state.stillStep = i else state.goTo(i) }
            Caption(demo, step)
            Box(
                Modifier.fillMaxWidth().navigationBarsPadding().heightIn(min = 88.dp).padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    still -> SideBySide(
                        first = { m ->
                            OutlinedButton(onClick = state::prev, enabled = step > 0, modifier = m.heightIn(min = 52.dp)) {
                                Text(Res.s(R.string.demo_prev))
                            }
                        },
                        second = { m ->
                            if (step < n - 1) {
                                CryoButton(onClick = state::next, modifier = m.heightIn(min = 52.dp)) { Text(Res.s(R.string.demo_next)) }
                            } else GoButton(onGo, m)
                        },
                    )
                    ended -> SideBySide(
                        first = { m ->
                            OutlinedButton(onClick = state::replay, modifier = m.heightIn(min = 52.dp)) {
                                Icon(Icons.Rounded.Replay, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(Res.s(R.string.demo_replay))
                            }
                        },
                        second = { m -> GoButton(onGo, m) },
                    )
                    else -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        IconButton(onClick = state::back, enabled = ready) {
                            // Em árabe e hebraico os passos andam para a esquerda: voltar aponta para a direita, como o
                            // "Anterior" do modo parado (o "tocar" continua apontando para a direita, como em todo lugar).
                            val mirror = LocalLayoutDirection.current == LayoutDirection.Rtl
                            Icon(
                                Icons.Rounded.SkipPrevious, Res.s(R.string.demo_back),
                                Modifier.graphicsLayer { if (mirror) scaleX = -1f },
                            )
                        }
                        FilledTonalIconButton(onClick = state::toggle, enabled = ready, modifier = Modifier.size(56.dp)) {
                            if (state.playing) Icon(Icons.Rounded.Pause, Res.s(R.string.demo_pause))
                            else Icon(Icons.Rounded.PlayArrow, Res.s(R.string.demo_play))
                        }
                        IconButton(onClick = state::replay, enabled = ready) {
                            Icon(Icons.Rounded.Replay, Res.s(R.string.demo_replay))
                        }
                    }
                }
            }
        }
    }
}

/**
 * A barra de cima do tocador: fechar, o nome da lição e o passo ("2 de 6"; [counter] null enquanto a demonstração é
 * montada). O leitor de tela não lê o passo aqui: a legenda já o diz.
 */
@Composable
internal fun DemoTopBar(title: String, onClose: () -> Unit, counter: String?) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, Res.s(R.string.demo_close)) } },
        actions = {
            if (counter != null) {
                Text(
                    counter, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 16.dp).clearAndSetSemantics { },
                )
            }
        },
    )
}

/** O "Ir para" do fim (RF-GUI-11): o mesmo nome do cartão da dica. */
@Composable
private fun GoButton(onGo: () -> Unit, modifier: Modifier) {
    CryoButton(onClick = onGo, modifier = modifier.heightIn(min = 52.dp)) {
        Text(Res.s(R.string.guide_go))
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(18.dp))
    }
}

/**
 * Dois botões lado a lado, cada um com metade da largura; se o texto de um deles não cabe na metade (a fonte grande), um
 * embaixo do outro, com a largura toda e o principal ([second]) em cima. Nada é cortado.
 */
@Composable
internal fun SideBySide(
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
    gap: Dp = 12.dp,
) {
    Layout(content = { first(Modifier); second(Modifier) }) { ms, c ->
        val g = gap.roundToPx()
        val w = c.maxWidth
        val half = (w - g) / 2
        val fits = ms.all { it.maxIntrinsicWidth(Constraints.Infinity) <= half }
        if (fits) {
            val p = ms.map { it.measure(Constraints(minWidth = half, maxWidth = half, maxHeight = c.maxHeight)) }
            val h = p.maxOf { it.height }
            layout(w, h) {
                p[0].placeRelative(0, (h - p[0].height) / 2)
                p[1].placeRelative(half + g, (h - p[1].height) / 2)
            }
        } else {
            val p = ms.map { it.measure(Constraints(minWidth = w, maxWidth = w)) }
            layout(w, p[0].height + g + p[1].height) {
                p[1].placeRelative(0, 0)
                p[0].placeRelative(0, p[1].height + g)
            }
        }
    }
}

/**
 * O palco: o cartão com a cena em miniatura, a câmera e o dedo. A cena não recebe toques nem foco; um toque no palco pausa
 * e continua, como num vídeo. Para o leitor de tela, o palco é uma imagem só (RF-GUI-13).
 */
@Composable
private fun DemoStage(
    demo: Demo,
    state: DemoState,
    still: Boolean,
    probe: DemoProbe?,
    onMeasured: (DemoProbe) -> Unit,
    onTap: () -> Unit,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(28.dp)
    val description = Res.s(R.string.demo_scene)
    BoxWithConstraints(
        modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .then(
                if (demoSceneSemantics) Modifier.semantics { contentDescription = description }
                else Modifier.clearAndSetSemantics { contentDescription = description; role = Role.Image },
            ),
    ) {
        val density = LocalDensity.current
        // A cena tem a largura do celular da pessoa (entre 360 e 412 dp) e a proporção de uma tela em pé.
        val sceneW = LocalConfiguration.current.screenWidthDp.coerceIn(360, 412).dp
        val sceneH = sceneW * SCENE_ASPECT
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        val swPx = with(density) { sceneW.toPx() }
        val shPx = with(density) { sceneH.toPx() }
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val anchors = remember(demo) { DemoAnchors() }
        val scope = remember(anchors) { DemoScope(anchors) }

        if (probe == null) DemoMeasure(demo, sceneW, sceneH, onMeasured)

        // A cena aparece quando a medida termina (um instante), para a câmera já começar no lugar certo.
        val shown by animateFloatAsState(if (probe != null) 1f else 0f, motion(tween(Motion.SHORT)), label = "demoShown")
        SceneBox(
            sceneW, sceneH, anchors,
            Modifier.graphicsLayer {
                val v = demoView(demo, state.sceneTime(still), w, h, swPx, shPx, probe, rtl)
                transformOrigin = TransformOrigin(0f, 0f)
                scaleX = v.s
                scaleY = v.s
                translationX = v.tx
                translationY = v.ty
                alpha = shown
            },
        ) { SceneAt(demo, scope, state, still) }

        if (probe != null) DemoFinger(demo, state, still, anchors, probe, swPx, shPx, rtl, Modifier.matchParentSize())

        // Nada da cena recebe o toque: o palco fica com todos (e um toque pausa ou continua).
        Box(
            Modifier.matchParentSize().pointerInput(onTap) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    down.consume()
                    val up = waitForUpOrCancellation(PointerEventPass.Initial)
                    if (up != null) { up.consume(); onTap() }
                }
            },
        )
    }
}

/** A cena no instante de agora: só esta parte se desenha de novo a cada quadro. */
@Composable
private fun SceneAt(demo: Demo, scope: DemoScope, state: DemoState, still: Boolean) {
    val t = state.sceneTime(still)
    demo.scene(scope, t)
}

/**
 * A caixa da cena: o tamanho de uma tela de celular, presa no canto de cima à esquerda do palco (também em árabe e
 * hebraico, para a câmera fazer a mesma conta; o conteúdo continua espelhado). Ela não deixa o foco entrar e não sabe das
 * barras do sistema (o cabeçalho do Início não ganha o espaço da barra de status de verdade).
 */
@Composable
private fun SceneBox(w: Dp, h: Dp, anchors: DemoAnchors, modifier: Modifier, content: @Composable () -> Unit) {
    Box(
        Modifier.wrapContentSize(AbsoluteAlignment.TopLeft, unbounded = true).requiredSize(w, h)
            .then(modifier)
            .onGloballyPositioned { anchors.root = it }
            .consumeWindowInsets(WindowInsets.safeDrawing)
            .focusProperties { onEnter = { cancelFocusChange() } }
            .focusGroup()
            .background(MaterialTheme.colorScheme.background),
    ) { DemoSceneLocals(anchors, content) }
}

/**
 * A medida (antes de tocar): desenha a cena, sem aparecer, em cada instante que a câmera e o dedo usam e guarda onde cada
 * peça marcada estava. Um instante por quadro; a marca de posicionamento garante que a medida é a daquele instante.
 */
@Composable
private fun DemoMeasure(demo: Demo, w: Dp, h: Dp, onDone: (DemoProbe) -> Unit) {
    val times = demo.probeTimes
    if (times.isEmpty()) {
        LaunchedEffect(demo) { onDone(DemoProbe(emptyMap())) }
        return
    }
    val anchors = remember(demo) { DemoAnchors() }
    val scope = remember(anchors) { DemoScope(anchors) }
    var i by remember(demo) { mutableIntStateOf(0) }
    // O instante que a cena acabou de posicionar (fora do estado: escrever aqui não desenha nada de novo).
    val placed = remember(demo) { IntArray(1) { Int.MIN_VALUE } }
    val t = times[i.coerceIn(0, times.lastIndex)]
    SceneBox(w, h, anchors, Modifier.graphicsLayer { alpha = 0f }) {
        Box {
            demo.scene(scope, t)
            Layout({}, Modifier) { _, _ -> layout(0, 0) { placed[0] = t } }
        }
    }
    LaunchedEffect(demo) {
        val samples = HashMap<Int, Map<String, Rect>>()
        var k = 0
        var waited = 0
        while (k < times.size) {
            withFrameNanos { }
            if (placed[0] != times[k] && waited < PROBE_PATIENCE) { waited++; continue }
            samples[times[k]] = anchors.all()
            waited = 0
            k++
            if (k < times.size) i = k
        }
        onDone(DemoProbe(samples))
    }
}

/**
 * O dedo de mentira: sempre do mesmo tamanho (por cima da câmera), com o contorno claro e a sombra; encolhe ao tocar e
 * solta um anel na cor do tema, como o "mostrar toques" do Android. Segue a peça viva quando ela está na cena (a folha
 * subindo leva o dedo junto) e, quando não está, o lugar medido antes.
 */
@Composable
private fun DemoFinger(
    demo: Demo, state: DemoState, still: Boolean, anchors: DemoAnchors, probe: DemoProbe,
    sceneW: Float, sceneH: Float, rtl: Boolean, modifier: Modifier,
) {
    val painter = rememberVectorPainter(Icons.Rounded.PanToolAlt)
    val ring = MaterialTheme.colorScheme.primary
    val hand = MaterialTheme.colorScheme.inverseSurface
    val rim = MaterialTheme.colorScheme.inverseOnSurface
    Spacer(
        modifier.drawBehind {
            val t = state.sceneTime(still)
            val view = demoView(demo, t, size.width, size.height, sceneW, sceneH, probe, rtl)
            val dens = density
            fun point(k: DemoPt): Offset? {
                val r = anchors.sceneRect(k.anchor) ?: probe.rect(k.anchor, k.t) ?: return null
                val ax = if (rtl) 1f - k.ax else k.ax
                val dx = (if (rtl) -k.dx else k.dx) * dens
                return view.map(Offset(r.left + ax * r.width + dx, r.top + k.ay * r.height))
            }
            fun at(time: Int): Pair<Offset, Float>? {
                val list = demo.finger
                if (list.isEmpty()) return null
                val i = list.indexOfLast { it.t <= time }
                if (i < 0) return point(list[0])?.let { it to list[0].alpha }
                if (i == list.lastIndex) return point(list[i])?.let { it to list[i].alpha }
                val k0 = list[i]
                val k1 = list[i + 1]
                val p = if (k0.lin) lin(time, k0.t, k1.t) else seg(time, k0.t, k1.t)
                val p0 = point(k0) ?: return null
                val p1 = point(k1) ?: return p0 to k0.alpha * (1f - p)
                return Offset(lerp(p0.x, p1.x, p), lerp(p0.y, p1.y, p)) to lerp(k0.alpha, k1.alpha, p)
            }
            // Os destaques: um contorno em volta da peça, por baixo do dedo (a peça continua legível por dentro).
            for (spot in demo.spots) {
                val a = spot.alphaAt(t)
                if (a <= 0.01f) continue
                val r = anchors.sceneRect(spot.anchor) ?: probe.rect(spot.anchor, spot.from + DemoSpot.FADE) ?: continue
                val px = spot.padX * dens
                val py = spot.padY * dens
                val tl = view.map(Offset(r.left, r.top))
                val br = view.map(Offset(r.right, r.bottom))
                if (spot.round) {
                    val center = Offset((tl.x + br.x) / 2, (tl.y + br.y) / 2)
                    val radius = maxOf(br.x - tl.x, br.y - tl.y) / 2 + px
                    drawCircle(ring.copy(alpha = .12f * a), radius, center)
                    drawCircle(ring.copy(alpha = .9f * a), radius, center, style = Stroke(2.5f * dens))
                    continue
                }
                val topLeft = Offset(tl.x - px, tl.y - py)
                val size = Size(br.x - tl.x + 2 * px, br.y - tl.y + 2 * py)
                val corner = CornerRadius(minOf(16 * dens, size.height / 2))
                drawRoundRect(ring.copy(alpha = .12f * a), topLeft, size, corner)
                drawRoundRect(ring.copy(alpha = .9f * a), topLeft, size, corner, style = Stroke(2.5f * dens))
            }
            // O anel do toque cresce e some. O contorno claro por baixo dele o deixa à vista também sobre um botão na cor do
            // tema (como o do meio da barra), onde um anel só na cor do tema sumiria.
            if (!still) for (tap in demo.taps) {
                val dt = t - tap
                if (dt !in 0..520) continue
                // O anel fica na peça tocada (ela levando o anel quando desliza) e some junto com ela: se ela já saiu da
                // cena (a janela fechou, a folha desceu, a tela trocou), o anel no lugar dela pareceria um toque no que
                // ficou por baixo (a categoria atrás da janela, a linha da tela nova). E some quando uma camada de cima a
                // cobre (a folha que sobe por cima do botão que a abriu): ali ele pareceria um toque na folha.
                val piece = demo.finger.lastOrNull { it.t <= tap }?.anchor ?: continue
                if (anchors.sceneRect(piece) == null || anchors.covered(piece)) continue
                val p = dt / 520f
                val pos = at(tap)?.first ?: continue
                val r = (12 + 26 * p) * dens
                drawCircle(ring.copy(alpha = .38f * (1 - p)), radius = r, center = pos)
                drawCircle(rim.copy(alpha = .85f * (1 - p)), radius = r, center = pos, style = Stroke(4.5f * dens))
                drawCircle(ring.copy(alpha = .9f * (1 - p)), radius = r, center = pos, style = Stroke(2 * dens))
            }
            val (pos, alpha) = at(t) ?: return@drawBehind
            if (alpha <= 0.01f) return@drawBehind
            // O toque longo aparece também no modo parado (o anel pela metade já diz "segure"); o toque, só tocando.
            val hold = demo.holds.firstOrNull { t in it.from..it.to }
            val pressed = hold != null || (!still && demo.taps.any { t in it - 80..it + 140 })
            if (pressed) drawCircle(ring.copy(alpha = .35f * alpha), radius = 14 * dens, center = pos)
            // O toque longo: um anel em volta do dedo enche enquanto ele segura (como uma contagem até o gesto valer), num
            // trilho claro que o deixa à vista também sobre um botão na cor do tema.
            if (hold != null) {
                val r = 26 * dens
                drawCircle(rim.copy(alpha = .9f * alpha), radius = r, center = pos, style = Stroke(6 * dens))
                drawCircle(ring.copy(alpha = .3f * alpha), radius = r, center = pos, style = Stroke(3.5f * dens))
                drawArc(
                    ring.copy(alpha = alpha), startAngle = -90f, sweepAngle = 360f * hold.fillAt(t), useCenter = false,
                    topLeft = Offset(pos.x - r, pos.y - r), size = Size(2 * r, 2 * r), style = Stroke(3.5f * dens, cap = StrokeCap.Round),
                )
            }
            val s = 50 * dens
            val k = if (pressed) .9f else 1f
            // A ponta do dedo do desenho fica perto de 37% da largura e 6% da altura dele.
            translate(pos.x - .37f * s * k, pos.y - .06f * s * k) {
                scale(k, pivot = Offset.Zero) {
                    translate(0f, 3 * dens) {
                        with(painter) { draw(Size(s, s), alpha = .22f * alpha, colorFilter = ColorFilter.tint(Color.Black)) }
                    }
                    val o = 1.6f * dens
                    for ((ox, oy) in RIM) {
                        translate(ox * o, oy * o) { with(painter) { draw(Size(s, s), alpha = alpha, colorFilter = ColorFilter.tint(rim)) } }
                    }
                    with(painter) { draw(Size(s, s), alpha = alpha, colorFilter = ColorFilter.tint(hand)) }
                }
            }
        },
    )
}

/** As oito direções do contorno do dedo. */
private val RIM = listOf(1f to 0f, -1f to 0f, 0f to 1f, 0f to -1f, 1f to 1f, -1f to -1f, 1f to -1f, -1f to 1f)

/**
 * A barrinha dos passos: um segmento por passo, o de agora enchendo. Tocar num segmento vai para o passo (a área de toque é
 * mais alta que o traço). Em árabe e hebraico, enche da direita para a esquerda.
 */
@Composable
private fun StepBar(demo: Demo, state: DemoState, still: Boolean, step: Int, onPick: (Int) -> Unit) {
    val fill = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        demo.steps.forEachIndexed { i, s ->
            val label = Res.s(R.string.demo_go_step, i + 1)
            Box(
                Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(8.dp))
                    .clickable { onPick(i) }
                    .semantics { contentDescription = label; selected = i == step }
                    .drawBehind {
                        val start = demo.stepStart(i)
                        val p = if (still) (if (i <= step) 1f else 0f) else ((state.time - start).toFloat() / (s.end - start)).coerceIn(0f, 1f)
                        val bh = 4.dp.toPx()
                        val y = (size.height - bh) / 2
                        val r = CornerRadius(bh / 2)
                        drawRoundRect(track, Offset(0f, y), Size(size.width, bh), r)
                        if (p > 0f) {
                            val fw = size.width * p
                            val x = if (layoutDirection == LayoutDirection.Rtl) size.width - fw else 0f
                            drawRoundRect(fill, Offset(x, y), Size(fw, bh), r)
                        }
                    },
            )
        }
    }
}

/**
 * A legenda do passo ("2. Escreva o que gastou..."). A caixa tem a altura da legenda mais comprida, para o palco não pular
 * ao trocar de passo; o leitor de tela lê "Passo 2 de 6: ..." quando o passo muda.
 */
@Composable
private fun Caption(demo: Demo, step: Int) {
    val n = demo.steps.size
    val style = MaterialTheme.typography.titleMedium
    val spoken = Res.s(R.string.demo_caption_a11y, step + 1, n, demo.steps[step].caption)
    Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 10.dp)) {
        demo.steps.forEachIndexed { i, s ->
            Text(Res.s(R.string.demo_caption, i + 1, s.caption), style = style, modifier = Modifier.alpha(0f).clearAndSetSemantics { })
        }
        Text(
            Res.s(R.string.demo_caption, step + 1, demo.steps[step].caption), style = style,
            modifier = Modifier.semantics { contentDescription = spoken; liveRegion = LiveRegionMode.Polite },
        )
    }
}
