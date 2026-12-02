// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.FestiveStore
import io.github.h3yk0.cryo.domain.FestivePlanner
import io.github.h3yk0.cryo.domain.Festivity
import io.github.h3yk0.cryo.notify.Sound
import io.github.h3yk0.cryo.notify.Sounds
import io.github.h3yk0.cryo.ui.theme.ArtColors
import io.github.h3yk0.cryo.ui.theme.FestiveColors
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/*
 * RF-FES-01 a 07 (1.8, LA12): as datas festivas no Início. Tudo desenhado pelo próprio app (como o passeio), sem arquivo de
 * animação nem internet; cada animação tem fim (DS-MOV-10); nada pega o toque (os desenhos não têm ação nenhuma) e nada
 * cobre o saldo (os enfeites ficam na beirada de baixo do cabeçalho).
 */

/** Liga e desliga as datas festivas no app todo. Os testes e as imagens da loja desligam (RF-FES-07). */
object Festive {
    @Volatile var enabled: Boolean = true

    /** A hora de agora (os testes trocam para ver o Papai Noel na hora sorteada). */
    @Volatile var clock: () -> LocalTime = { LocalTime.now() }

    /** O nome da faixa dos enfeites nos testes (para conferir que ela fica abaixo do saldo). */
    const val DECOR_TAG = "festive_decor"
}

/** A data festiva de hoje (o dia fixo dos testes, quando houver), ou nenhuma. */
@Composable
fun rememberFestivity(): Festivity? {
    val today = LocalFixedToday.current ?: LocalDate.now()
    return remember(today) { if (Festive.enabled) Festivity.on(today) else null }
}

/** RF-FES-06: as animações das festas andam? A chave delas e o "Remover animações" do Android (não a das animações do app). */
@Composable
fun festiveAnimationsOn(): Boolean {
    val ctx = LocalContext.current
    val on = LocalSettings.current.festiveAnimations
    return remember(ctx, on) { on && systemAnimationsOn(ctx) }
}

/** RF-FES-02 e 03: os enfeites parados, na beirada de baixo do cabeçalho do Início e uns pontinhos pelo fundo. */
@Composable
fun BoxScope.FestiveDecor(f: Festivity) {
    Canvas(Modifier.matchParentSize()) { if (f == Festivity.NATAL) snowDots() else sparkleDots() }
    // A faixa fica dentro da margem de baixo do cabeçalho (24 dp): os enfeites nunca encostam no saldo.
    Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(22.dp).testTag(Festive.DECOR_TAG)) {
        if (f == Festivity.NATAL) christmasRow() else newYearRow()
    }
}

/**
 * RF-FES-02 a 05: o que pode passar por cima do cabeçalho do Início hoje: o Papai Noel (na hora sorteada, no máximo 2 vezes
 * por dia) ou os fogos (na primeira abertura do dia, no Réveillon). Decide uma vez quando o Início aparece e guarda.
 */
@Composable
fun BoxScope.FestiveMoments(f: Festivity) {
    if (!festiveAnimationsOn()) return
    val ctx = LocalContext.current
    val today = LocalFixedToday.current ?: LocalDate.now()
    val sounds = LocalSettings.current.festiveSounds
    var show by remember { mutableStateOf<Festivity?>(null) }
    LaunchedEffect(f, today) {
        val store = FestiveStore(ctx)
        if (FestivePlanner.fireworksDue(f, today, store.fireworksDay)) {
            store.setFireworksDay(today)
            show = Festivity.REVEILLON
            return@LaunchedEffect
        }
        if (f == Festivity.NATAL) {
            val slots = FestivePlanner.santaSlots(today, store.salt)
            val now = Festive.clock()
            val done = store.santaDone(today)
            if (FestivePlanner.santaDue(slots, now, done)) {
                store.setSantaDone(today, FestivePlanner.reached(slots, now))
                show = Festivity.NATAL
            }
        }
    }
    when (show) {
        Festivity.NATAL -> SantaSleigh(Modifier.matchParentSize(), sounds) { show = null }
        Festivity.REVEILLON -> Fireworks(Modifier.matchParentSize(), sounds) { show = null }
        null -> Unit
    }
}

/** RF-FES-02: o Papai Noel com o trenó e duas renas atravessando o alto, em uns 4 segundos, com os sininhos. */
@Composable
fun SantaSleigh(modifier: Modifier, sound: Boolean, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (sound) Sounds.warmUpFestive(ctx)
        kotlinx.coroutines.delay(300)
        if (sound) Sounds.playFestive(ctx, Sound.FES_BELLS)
        t.animateTo(1f, tween(SANTA_MS, easing = LinearEasing))
        onDone()
    }
    Canvas(modifier) {
        val k = 1.dp.toPx() * 0.8f
        val groupW = 150f * k
        val x = -groupW + (size.width + groupW * 1.15f) * t.value
        val y = 58.dp.toPx() + sin(t.value * PI * 3).toFloat() * 6.dp.toPx()
        val px = if (rtl) size.width - x - groupW else x
        translate(px, y) {
            scale(if (rtl) -k else k, k, pivot = Offset.Zero) { if (rtl) translate(-150f, 0f) { santa(t.value) } else santa(t.value) }
        }
    }
}

/** RF-FES-03: os fogos do Réveillon, quatro estouros em uns 3 segundos, com os estalinhos. */
@Composable
fun Fireworks(modifier: Modifier, sound: Boolean, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (sound) Sounds.warmUpFestive(ctx)
        kotlinx.coroutines.delay(250)
        if (sound) Sounds.playFestive(ctx, Sound.FES_POP)
        t.animateTo(1f, tween(FIREWORKS_MS, easing = LinearEasing))
        onDone()
    }
    Canvas(modifier) { fireworks(t.value) }
}

private const val SANTA_MS = 4000
private const val FIREWORKS_MS = 3000

/* ============================== os desenhos ============================== */

private fun DrawScope.snowDots() {
    val r = Random(25)
    repeat(22) {
        drawCircle(FestiveColors.snow.copy(alpha = 0.18f + r.nextFloat() * 0.22f), (1.2f + r.nextFloat() * 1.8f) * density, Offset(r.nextFloat() * size.width, r.nextFloat() * size.height * 0.92f))
    }
}

private fun DrawScope.sparkleDots() {
    val r = Random(31)
    repeat(16) {
        val c = FestiveColors.spark[it % FestiveColors.spark.size].copy(alpha = 0.45f)
        star4(Offset(r.nextFloat() * size.width, r.nextFloat() * size.height * 0.9f), (2f + r.nextFloat() * 2.5f) * density, c)
    }
}

/** Uma estrelinha de quatro pontas. */
private fun DrawScope.star4(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r); quadraticTo(c.x, c.y, c.x + r, c.y); quadraticTo(c.x, c.y, c.x, c.y + r)
        quadraticTo(c.x, c.y, c.x - r, c.y); quadraticTo(c.x, c.y, c.x, c.y - r); close()
    }
    drawPath(p, color)
}

/** A fileira do Natal na beirada do cabeçalho: pinheiros, um bastão de doce, presentes e balas. */
private fun DrawScope.christmasRow() {
    val h = size.height
    val u = h / 26f
    fun pine(cx: Float, s: Float) {
        val base = h
        drawRect(FestiveColors.trunk, Offset(cx - 1.6f * u * s, base - 4f * u * s), Size(3.2f * u * s, 4f * u * s))
        for (i in 0..2) {
            val w = (11f - i * 2.6f) * u * s
            val top = base - (8f + i * 5.5f) * u * s - 6f * u * s
            val bottom = base - (3f + i * 5.5f) * u * s
            drawPath(Path().apply { moveTo(cx, top); lineTo(cx + w, bottom); lineTo(cx - w, bottom); close() }, if (i % 2 == 0) FestiveColors.pine else FestiveColors.pineDark)
        }
        star4(Offset(cx, base - 25.5f * u * s), 2.6f * u * s, ArtColors.gold)
    }
    fun present(x: Float, w: Float, hh: Float, color: Color) {
        drawRoundRect(color, Offset(x, h - hh), Size(w, hh), androidx.compose.ui.geometry.CornerRadius(1.5f * u))
        drawRect(ArtColors.gold, Offset(x + w / 2 - 1.2f * u, h - hh), Size(2.4f * u, hh))
        drawRect(ArtColors.gold, Offset(x, h - hh * 0.62f), Size(w, 2f * u))
        drawCircle(ArtColors.gold, 2.2f * u, Offset(x + w / 2 - 2f * u, h - hh - 1.2f * u))
        drawCircle(ArtColors.gold, 2.2f * u, Offset(x + w / 2 + 2f * u, h - hh - 1.2f * u))
    }
    fun cane(x: Float) {
        val p = Path().apply { moveTo(x, h); lineTo(x, h - 16f * u); cubicTo(x, h - 22f * u, x + 8f * u, h - 22f * u, x + 8f * u, h - 16f * u) }
        drawPath(p, FestiveColors.snow, style = androidx.compose.ui.graphics.drawscope.Stroke(3.2f * u, cap = StrokeCap.Round))
        drawPath(p, FestiveColors.red, style = androidx.compose.ui.graphics.drawscope.Stroke(3.2f * u, cap = StrokeCap.Round,
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2.4f * u, 2.4f * u))))
    }
    fun candy(cx: Float, color: Color) {
        val r = 3.2f * u
        drawPath(Path().apply { moveTo(cx - r, h - r); lineTo(cx - r * 2.1f, h - r * 1.8f); lineTo(cx - r * 2.1f, h - r * 0.2f); close() }, color)
        drawPath(Path().apply { moveTo(cx + r, h - r); lineTo(cx + r * 2.1f, h - r * 1.8f); lineTo(cx + r * 2.1f, h - r * 0.2f); close() }, color)
        drawCircle(color, r, Offset(cx, h - r))
        drawCircle(FestiveColors.snow.copy(alpha = 0.6f), r * 0.4f, Offset(cx - r * 0.3f, h - r * 1.3f))
    }
    // Longe dos cantos arredondados do cabeçalho (que cortariam o que fica na beirada).
    val w = size.width
    pine(w * 0.10f, 0.7f)
    candy(w * 0.18f, FestiveColors.red)
    pine(w * 0.60f, 0.75f)
    present(w * 0.645f, 10f * u, 9f * u, FestiveColors.red)
    cane(w * 0.715f)
    pine(w * 0.78f, 1f)
    present(w * 0.83f, 9f * u, 7f * u, FestiveColors.pine)
    candy(w * 0.885f, ArtColors.gold)
    pine(w * 0.925f, 0.62f)
}

/** A fileira do Réveillon: corações, um abraço, presentes e estrelinhas. */
private fun DrawScope.newYearRow() {
    val h = size.height
    val u = h / 26f
    fun heart(cx: Float, s: Float, color: Color) {
        val r = 3.4f * u * s
        val top = h - 13f * u * s
        drawCircle(color, r, Offset(cx - r * 0.85f, top))
        drawCircle(color, r, Offset(cx + r * 0.85f, top))
        drawPath(Path().apply { moveTo(cx - r * 1.8f, top + r * 0.4f); lineTo(cx, top + r * 3.1f); lineTo(cx + r * 1.8f, top + r * 0.4f); close() }, color)
    }
    fun hug(cx: Float) {
        // Duas pessoinhas abraçadas: as cabeças juntas e os braços cruzando.
        val a = FestiveColors.violet
        val b = FestiveColors.heart
        drawRoundRect(a, Offset(cx - 9f * u, h - 12f * u), Size(8f * u, 12f * u), androidx.compose.ui.geometry.CornerRadius(4f * u))
        drawRoundRect(b, Offset(cx + 1f * u, h - 12f * u), Size(8f * u, 12f * u), androidx.compose.ui.geometry.CornerRadius(4f * u))
        drawCircle(FestiveColors.skin, 3.4f * u, Offset(cx - 4.4f * u, h - 15.5f * u))
        drawCircle(FestiveColors.skin, 3.4f * u, Offset(cx + 4.6f * u, h - 15.5f * u))
        drawLine(b, Offset(cx + 2f * u, h - 9f * u), Offset(cx - 6f * u, h - 7f * u), 2.4f * u, StrokeCap.Round)
        drawLine(a, Offset(cx - 2f * u, h - 9.5f * u), Offset(cx + 6f * u, h - 7.5f * u), 2.4f * u, StrokeCap.Round)
    }
    fun present(x: Float, w: Float, hh: Float, color: Color) {
        drawRoundRect(color, Offset(x, h - hh), Size(w, hh), androidx.compose.ui.geometry.CornerRadius(1.5f * u))
        drawRect(ArtColors.gold, Offset(x + w / 2 - 1.2f * u, h - hh), Size(2.4f * u, hh))
        drawCircle(ArtColors.gold, 2.2f * u, Offset(x + w / 2, h - hh - 1.2f * u))
    }
    val w = size.width
    heart(w * 0.10f, 0.8f, FestiveColors.heart)
    star4(Offset(w * 0.18f, h - 10f * u), 3f * u, ArtColors.gold)
    heart(w * 0.61f, 0.7f, FestiveColors.heartDeep)
    present(w * 0.66f, 10f * u, 9f * u, FestiveColors.violet)
    hug(w * 0.77f)
    present(w * 0.84f, 9f * u, 7f * u, FestiveColors.red)
    heart(w * 0.91f, 0.9f, FestiveColors.heart)
}

/** O Papai Noel, o trenó e duas renas, num quadro de 150 × 60 (virado para a direita). [t] mexe as pernas das renas. */
private fun DrawScope.santa(t: Float) {
    // O rastro de brilho atrás do trenó.
    for (i in 0..5) drawCircle(ArtColors.gold.copy(alpha = 0.55f - i * 0.08f), 2.2f - i * 0.2f, Offset(-6f - i * 9f, 40f + sin((t * 30 + i).toDouble()).toFloat() * 3f))
    val gallop = sin(t * 2 * PI * 7).toFloat()
    for ((cx, rudolph) in listOf(80f to false, 122f to true)) reindeer(cx, gallop, rudolph)
    // As rédeas.
    drawLine(ArtColors.goldDeep, Offset(50f, 30f), Offset(70f, 29f), 1.2f)
    drawLine(ArtColors.goldDeep, Offset(88f, 29f), Offset(112f, 28f), 1.2f)
    // O saco de presentes e o Papai Noel.
    drawCircle(FestiveColors.sack, 8f, Offset(13f, 25f))
    drawCircle(FestiveColors.red, 9f, Offset(28f, 25f))
    drawCircle(FestiveColors.skin, 5f, Offset(30f, 13f))
    drawCircle(FestiveColors.snow, 4.6f, Offset(31f, 17.5f))
    drawPath(Path().apply { moveTo(25f, 10f); lineTo(35f, 10f); lineTo(38f, 2f); close() }, FestiveColors.red)
    drawRect(FestiveColors.snow, Offset(24.5f, 9f), Size(11f, 2.6f))
    drawCircle(FestiveColors.snow, 2f, Offset(38.5f, 2.5f))
    // O braço acenando.
    drawLine(FestiveColors.red, Offset(34f, 22f), Offset(41f, 14f + gallop), 3f, StrokeCap.Round)
    // O trenó: o corpo vermelho com o friso dourado e o patim.
    val sleigh = Path().apply {
        moveTo(4f, 28f); lineTo(50f, 28f); quadraticTo(56f, 28f, 54f, 36f); quadraticTo(52f, 44f, 42f, 44f)
        lineTo(12f, 44f); quadraticTo(4f, 44f, 4f, 36f); close()
    }
    drawPath(sleigh, FestiveColors.redDeep)
    drawLine(ArtColors.gold, Offset(6f, 30f), Offset(50f, 30f), 1.6f)
    val runner = Path().apply { moveTo(6f, 49f); lineTo(48f, 49f); quadraticTo(58f, 49f, 58f, 42f) }
    drawPath(runner, ArtColors.gold, style = androidx.compose.ui.graphics.drawscope.Stroke(2f, cap = StrokeCap.Round))
    drawLine(ArtColors.gold, Offset(14f, 44f), Offset(14f, 49f), 1.6f)
    drawLine(ArtColors.gold, Offset(40f, 44f), Offset(40f, 49f), 1.6f)
}

private fun DrawScope.reindeer(cx: Float, gallop: Float, rudolph: Boolean) {
    val body = FestiveColors.reindeer
    // As pernas (duas para a frente, duas para trás, no galope).
    drawLine(body, Offset(cx - 8f, 36f), Offset(cx - 11f - gallop * 3f, 46f), 2.2f, StrokeCap.Round)
    drawLine(body, Offset(cx - 4f, 36f), Offset(cx - 6f + gallop * 3f, 46f), 2.2f, StrokeCap.Round)
    drawLine(body, Offset(cx + 6f, 36f), Offset(cx + 9f + gallop * 3f, 46f), 2.2f, StrokeCap.Round)
    drawLine(body, Offset(cx + 10f, 36f), Offset(cx + 13f - gallop * 3f, 46f), 2.2f, StrokeCap.Round)
    drawOval(body, Offset(cx - 13f, 26f), Size(26f, 13f))
    // O pescoço, a cabeça, os chifres e o nariz (o da frente é vermelho).
    drawLine(body, Offset(cx + 9f, 30f), Offset(cx + 15f, 22f), 5f, StrokeCap.Round)
    drawCircle(body, 4.6f, Offset(cx + 17f, 20f))
    drawLine(FestiveColors.antler, Offset(cx + 15f, 16f), Offset(cx + 12f, 8f), 1.4f, StrokeCap.Round)
    drawLine(FestiveColors.antler, Offset(cx + 13f, 11f), Offset(cx + 9f, 10f), 1.2f, StrokeCap.Round)
    drawLine(FestiveColors.antler, Offset(cx + 18f, 16f), Offset(cx + 20f, 8f), 1.4f, StrokeCap.Round)
    drawLine(FestiveColors.antler, Offset(cx + 19.5f, 11f), Offset(cx + 23f, 9.5f), 1.2f, StrokeCap.Round)
    drawCircle(if (rudolph) FestiveColors.red else FestiveColors.trunk, 1.8f, Offset(cx + 21.5f, 21f))
    drawCircle(FestiveColors.snow, 0.9f, Offset(cx + 18.5f, 18.5f))
}

/** Os fogos: cada um sobe num fio e estoura em raios que crescem e somem. [t] vai de 0 a 1 em 3 segundos. */
private fun DrawScope.fireworks(t: Float) {
    val bursts = listOf(
        Triple(0.20f, 0.30f, 0.00f), Triple(0.74f, 0.22f, 0.22f), Triple(0.48f, 0.16f, 0.44f), Triple(0.86f, 0.48f, 0.62f),
    )
    val radius = 46.dp.toPx()
    bursts.forEachIndexed { i, (fx, fy, start) ->
        val local = (t - start) / 0.38f
        if (local <= 0f || local >= 1f) return@forEachIndexed
        val center = Offset(size.width * fx, size.height * fy + 30.dp.toPx())
        val color = FestiveColors.spark[i % FestiveColors.spark.size]
        if (local < 0.25f) {
            // A subida: um fio do pé do cabeçalho até o ponto do estouro.
            val k = local / 0.25f
            val from = Offset(center.x, size.height)
            drawLine(color.copy(alpha = 0.8f), from + (center - from) * (k * 0.7f), from + (center - from) * k, 2.dp.toPx(), StrokeCap.Round)
            return@forEachIndexed
        }
        val k = (local - 0.25f) / 0.75f
        val r = radius * (1f - (1f - k) * (1f - k))
        val alpha = (1f - k).coerceIn(0f, 1f)
        val rays = 14
        for (j in 0 until rays) {
            val a = 2 * PI * j / rays + i
            val dir = Offset(cos(a).toFloat(), sin(a).toFloat())
            drawLine(color.copy(alpha = alpha), center + dir * (r * 0.55f), center + dir * r, 2.2.dp.toPx(), StrokeCap.Round)
            drawCircle(FestiveColors.snow.copy(alpha = alpha * 0.9f), 1.4.dp.toPx(), center + dir * (r * 1.06f))
        }
        rotate(k * 40f, center) { star4(center, 5.dp.toPx() * alpha, color.copy(alpha = alpha)) }
    }
}
