// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.widget

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.github.h3yk0.cryo.CryoApp
import io.github.h3yk0.cryo.MainActivity
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.WidgetPrefs
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.WidgetBar
import io.github.h3yk0.cryo.domain.WidgetContent
import io.github.h3yk0.cryo.domain.WidgetContents
import io.github.h3yk0.cryo.domain.WidgetLine
import io.github.h3yk0.cryo.notify.Reminders
import io.github.h3yk0.cryo.ui.theme.CryoPalette
import io.github.h3yk0.cryo.ui.theme.SeedPalettes
import io.github.h3yk0.cryo.ui.theme.ThemeChoice
import io.github.h3yk0.cryo.ui.theme.ThemeColor
import io.github.h3yk0.cryo.ui.theme.themeChoice
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.glance.layout.ContentScale
import java.time.LocalDate

/**
 * RF-WID-01..07 (1.7, LA9): o widget do Cryo na tela inicial. Ele se arruma pelo tamanho (pequeno: o número; médio: o
 * número e duas linhas; grande: as linhas escolhidas e o botão "Lançar"), mostra sempre os dados de verdade (nunca o modo
 * de teste) e os valores mesmo com o bloqueio (RF-WID-04: pôr o widget na tela é escolher a conveniência).
 */
class CryoWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Responsive(setOf(SMALL, SQUARE, BAND, WIDE, LARGE, TALL))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }.getOrDefault(0)
        val content = WidgetData.load(context, widgetId)
        val look = WidgetData.look(context)
        provideContent { WidgetTheme { WidgetUi(content, look) } }
    }

    companion object {
        // RF-WID-08: o 2×1, o 2×2, o 4×1, o 4×2 e o 4×4 (e um mais alto, com mais linhas).
        val SMALL = DpSize(110.dp, 56.dp)
        val SQUARE = DpSize(140.dp, 130.dp)
        val BAND = DpSize(250.dp, 56.dp)
        val WIDE = DpSize(250.dp, 120.dp)
        val LARGE = DpSize(250.dp, 230.dp)
        val TALL = DpSize(250.dp, 320.dp)
    }
}

/** O Android chama este recebedor para pôr, atualizar e tirar o widget. */
class CryoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CryoWidget()

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        runCatching { WidgetPrefs(context).remove(appWidgetIds) }
    }
}

/** RF-WID-03: os números do widget, sempre dos dados de verdade. Nada aqui pode derrubar o widget nem o app. */
object WidgetData {
    suspend fun load(context: Context, widgetId: Int): WidgetContent {
        val config = runCatching { WidgetPrefs(context).config(widgetId) }.getOrDefault(io.github.h3yk0.cryo.domain.WidgetConfig())
        return runCatching {
            val app = context.applicationContext as CryoApp
            WidgetContents.of(Ledger(app.real.repo.loadOnce(), LocalDate.now()), config)
        }.getOrElse { emptyContent(config) }
    }

    /** RF-WID-09: a cor do tema dos ajustes de verdade. */
    suspend fun look(context: Context): WidgetLook = runCatching {
        val app = context.applicationContext as CryoApp
        WidgetLook.of(app.real.settings.current().themeChoice(), context)
    }.getOrDefault(WidgetLook.GELO)

    fun emptyContent(config: io.github.h3yk0.cryo.domain.WidgetConfig) = WidgetContent(
        Res.s(R.string.app_name), null, 0, Res.s(R.string.widget_empty), emptyList(), emptyList(), emptyList(), config, empty = true,
    )
}

/** RF-WID-03: atualiza os widgets que estão na tela (quando algo muda no app). Sem widget nenhum, não faz nada. */
object WidgetUpdates {
    /** Quantas vezes os widgets foram mandados refazer: os testes conferem que a troca de língua refaz o widget (ERR-076). */
    internal val requests = java.util.concurrent.atomic.AtomicInteger()

    suspend fun refresh(context: Context) {
        requests.incrementAndGet()
        runCatching {
            if (GlanceAppWidgetManager(context).getGlanceIds(CryoWidget::class.java).isNotEmpty()) CryoWidget().updateAll(context)
        }
    }
}

/** RF-WID-06: as cores do papel de parede no Android 12+; antes disso, as do Cryo (claro e escuro com o sistema). */
@Composable
internal fun WidgetTheme(content: @Composable () -> Unit) {
    if (Build.VERSION.SDK_INT >= 31) GlanceTheme(content = content)
    else GlanceTheme(colors = ColorProviders(light = CryoPalette.light, dark = CryoPalette.dark), content = content)
}

/**
 * RF-WID-08 e RF-WID-09 (1.8, LA11): as duas cores do degradê do widget, da cor do tema. As claridades (26 e 46) deixam o
 * texto branco com contraste de 4,5:1 ou mais nos dois cantos. O mesmo degradê no claro e no escuro, como o widget do clima.
 */
data class WidgetLook(val start: Int, val end: Int) {
    companion object {
        fun of(p: SeedPalettes) = WidgetLook(
            io.github.h3yk0.cryo.ui.theme.Seed.tone(p.hue, p.chroma * 0.8, 26.0),
            io.github.h3yk0.cryo.ui.theme.Seed.tone(p.hue, p.chroma, 46.0),
        )

        /** O Gelo (o padrão e o dos aparelhos sem as cores do papel de parede). */
        val GELO: WidgetLook by lazy { of(ThemeColor.GELO.palettes) }

        /** A cor do tema escolhida nos ajustes de verdade; as do papel de parede, pela cor principal dele (Android 12+). */
        fun of(choice: ThemeChoice, context: Context): WidgetLook = runCatching {
            when (choice) {
                is ThemeChoice.Preset -> of(choice.color.palettes)
                is ThemeChoice.Custom -> of(choice.palettes)
                ThemeChoice.Wallpaper -> if (Build.VERSION.SDK_INT >= 31) {
                    val (h, c) = io.github.h3yk0.cryo.ui.theme.Seed.hueChroma(
                        androidx.compose.material3.dynamicLightColorScheme(context).primary.toArgb(),
                    )
                    of(SeedPalettes(h, c))
                } else GELO
            }
        }.getOrDefault(GELO)
    }
}

private val white = androidx.glance.unit.ColorProvider(Color.White)
private val whiteSoft = androidx.glance.unit.ColorProvider(Color.White.copy(alpha = 0.82f))
private val whiteFaint = androidx.glance.unit.ColorProvider(Color.White.copy(alpha = 0.28f))

/** RF-WID-08: os desenhos do widget, pelo tamanho (o 2×1, o 2×2, o 4×1, o 4×2 e o 4×4). */
internal enum class WidgetShape { TINY, SQUARE, BAND, WIDE, LARGE }

internal fun widgetShape(widthDp: Float, heightDp: Float): WidgetShape = when {
    heightDp >= 190 && widthDp >= 200 -> WidgetShape.LARGE
    widthDp >= 200 && heightDp >= 100 -> WidgetShape.WIDE
    widthDp >= 200 -> WidgetShape.BAND
    heightDp >= 100 -> WidgetShape.SQUARE
    else -> WidgetShape.TINY
}

/**
 * Quanto cabe no 4×4 (RF-WID-06: nada cortado). O topo (o número, o nome, o segundo número) e o botão "Lançar" têm
 * altura certa; o que sobra vai para as linhas, na ordem em que aparecem (contas, orçamentos, metas), só as que cabem.
 */
internal data class WidgetFit(val entry: Boolean, val bills: Int, val budgets: Int, val goals: Int, val noBills: Boolean)

internal fun widgetFit(c: WidgetContent, heightDp: Float): WidgetFit {
    val entry = WidgetLine.ENTRY in c.config.lines && !c.empty
    // O topo: 14 + 38 (o número) + 18 (o nome) + 8 + 34 (o segundo número) + 10, e embaixo 14.
    var left = heightDp - (14 + 38 + 18 + 8 + 34 + 10 + 14) - if (entry) 46 else 0
    fun take(have: Int, rowH: Int): Int {
        val n = minOf(have, (left / rowH).toInt().coerceAtLeast(0))
        left -= n * rowH
        return n
    }
    val bills = take(c.bills.size, 22)
    val noBills = WidgetLine.BILLS in c.config.lines && c.bills.isEmpty() && !c.empty && left >= 18
    if (noBills) left -= 18
    val budgets = take(c.budgets.size, 30)
    val goals = take(c.goals.size, 30)
    return WidgetFit(entry, bills, budgets, goals, noBills)
}

/** O número grande: inteiro quando cabe, resumido ("R$ 4,5 mil") quando o espaço é pouco. */
private fun big(value: Long, sign: Int, roomy: Boolean): String {
    val full = (if (sign > 0 && value > 0) "+ " else "") + Money.format(value)
    return if (roomy || full.length <= 9) full else Money.compact(value)
}

/** RF-WID-01, RF-WID-05, RF-WID-06 e RF-WID-08: o desenho do widget, pelo tamanho que ele tem agora. */
@Composable
internal fun WidgetUi(c: WidgetContent, look: WidgetLook = WidgetLook.GELO) {
    val size = LocalSize.current
    val shape = widgetShape(size.width.value, size.height.value)
    val context = androidx.glance.LocalContext.current
    val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    val density = context.resources.displayMetrics.density
    Box(
        GlanceModifier.fillMaxSize().then(if (Build.VERSION.SDK_INT >= 31) GlanceModifier.cornerRadius(24.dp) else GlanceModifier)
            .clickable(actionStartActivity(open)),
    ) {
        // O fundo: o degradê da cor do tema com um brilho no alto (no Android 8 a 11, já com os cantos redondos).
        Image(
            ImageProvider(gradient(look, size.width.value, size.height.value, density, rounded = Build.VERSION.SDK_INT < 31)), null,
            GlanceModifier.fillMaxSize(), contentScale = ContentScale.FillBounds,
        )
        when (shape) {
            WidgetShape.TINY -> Tiny(c)
            WidgetShape.SQUARE -> Square(c)
            WidgetShape.BAND -> Band(c)
            WidgetShape.WIDE -> Wide(c)
            WidgetShape.LARGE -> Large(c, size.height.value, look)
        }
    }
}

/** O nome do número (ou a dica, quando não há número). */
@Composable
private fun Label(text: String, sizeSp: Int = 13) {
    Text(text, style = TextStyle(color = whiteSoft, fontSize = sizeSp.sp), maxLines = 1)
}

@Composable
private fun MainNumber(c: WidgetContent, sizeSp: Int, roomy: Boolean) {
    val value = c.mainValue
    if (value != null) {
        Text(big(value, c.mainSign, roomy), style = TextStyle(color = white, fontSize = sizeSp.sp, fontWeight = FontWeight.Bold), maxLines = 1)
    }
}

@Composable
private fun Mark(sizeDp: Int) {
    Image(ImageProvider(R.drawable.ic_cryo_mark), null, GlanceModifier.size(sizeDp.dp))
}

/** O segundo número, alinhado à direita: o valor grande e o nome pequeno embaixo. */
@Composable
private fun Second(c: WidgetContent, sizeSp: Int, roomy: Boolean) {
    val s = c.second ?: return
    Column(horizontalAlignment = Alignment.End) {
        Text(big(s.value, 0, roomy), style = TextStyle(color = white, fontSize = sizeSp.sp, fontWeight = FontWeight.Bold), maxLines = 1)
        Text(s.label, style = TextStyle(color = whiteSoft, fontSize = 12.sp), maxLines = 1)
    }
}

/** 2×1: o número e o nome. */
@Composable
private fun Tiny(c: WidgetContent) {
    Column(GlanceModifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Label(c.mainLabel, 11)
        MainNumber(c, 18, roomy = false)
        if (c.mainValue == null) c.mainHint?.let { Label(it, 11) }
    }
}

/** 2×2, como o widget do clima: o número no alto à esquerda, o nome embaixo, o C à direita e o segundo número embaixo à direita. */
@Composable
private fun Square(c: WidgetContent) {
    Column(GlanceModifier.fillMaxSize().padding(14.dp)) {
        Row(GlanceModifier.fillMaxWidth()) {
            Column(GlanceModifier.defaultWeight()) {
                MainNumber(c, 24, roomy = false)
                Label(c.mainLabel, 12)
                if (c.mainValue == null) c.mainHint?.let { Label(it, 11) }
            }
            Mark(26)
        }
        Spacer(GlanceModifier.defaultWeight())
        Row(GlanceModifier.fillMaxWidth()) {
            Spacer(GlanceModifier.defaultWeight())
            Second(c, 18, roomy = false)
        }
    }
}

/** 4×1: uma faixa com o C, o número e o nome à esquerda e o segundo número à direita. */
@Composable
private fun Band(c: WidgetContent) {
    Row(GlanceModifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Mark(28)
        Spacer(GlanceModifier.width(10.dp))
        Column(GlanceModifier.defaultWeight()) {
            MainNumber(c, 20, roomy = true)
            Label(c.mainLabel, 12)
        }
        Second(c, 16, roomy = true)
    }
}

/** As linhas curtas do 4×2 (embaixo à esquerda): as próximas contas, senão os orçamentos e as metas, uma por linha. */
private fun detailLines(c: WidgetContent): List<String> =
    (c.bills.map { it.name + " · " + it.detail } + c.budgets.map { it.name + " · " + it.detail } + c.goals.map { it.name + " · " + it.detail })
        .ifEmpty { listOfNotNull(c.mainHint) }.take(2)

/** 4×2: como o 2×2, com duas linhas de detalhe embaixo à esquerda. */
@Composable
private fun Wide(c: WidgetContent) {
    Column(GlanceModifier.fillMaxSize().padding(16.dp)) {
        Row(GlanceModifier.fillMaxWidth()) {
            Column(GlanceModifier.defaultWeight()) {
                MainNumber(c, 28, roomy = true)
                Label(c.mainLabel)
            }
            Mark(30)
        }
        Spacer(GlanceModifier.defaultWeight())
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Column(GlanceModifier.defaultWeight()) {
                detailLines(c).forEach { Text(it, style = TextStyle(color = whiteSoft, fontSize = 12.sp), maxLines = 1) }
            }
            Second(c, 20, roomy = true)
        }
    }
}

/** 4×4: o mesmo topo, as linhas escolhidas (contas, orçamentos, metas) e o "Lançar". */
@Composable
private fun Large(c: WidgetContent, heightDp: Float, look: WidgetLook) {
    val fit = widgetFit(c, heightDp)
    val context = androidx.glance.LocalContext.current
    Column(GlanceModifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(GlanceModifier.fillMaxWidth()) {
            Column(GlanceModifier.defaultWeight()) {
                MainNumber(c, 30, roomy = true)
                Label(c.mainLabel)
            }
            Mark(32)
        }
        Spacer(GlanceModifier.height(8.dp))
        Row(GlanceModifier.fillMaxWidth()) {
            Spacer(GlanceModifier.defaultWeight())
            Second(c, 20, roomy = true)
        }
        if (fit.bills + fit.budgets + fit.goals > 0 || fit.noBills) Spacer(GlanceModifier.height(10.dp))
        c.bills.take(fit.bills).forEach { b ->
            Row(GlanceModifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(b.name + " · " + b.detail, GlanceModifier.defaultWeight(), style = TextStyle(color = white, fontSize = 13.sp), maxLines = 1)
                Text(Money.format(b.amount), style = TextStyle(color = white, fontSize = 13.sp, fontWeight = FontWeight.Medium), maxLines = 1)
            }
        }
        if (fit.noBills) Text(Res.s(R.string.widget_no_bills), style = TextStyle(color = whiteSoft, fontSize = 12.sp), maxLines = 1)
        c.budgets.take(fit.budgets).forEach { BarRow(it) }
        c.goals.take(fit.goals).forEach { BarRow(it) }
        if (fit.entry) {
            Spacer(GlanceModifier.defaultWeight())
            // RF-WID-05: "Lançar" abre o registro por frase (passa pelo bloqueio, como sempre). Branco, com o texto na cor.
            val entry = Intent(context, MainActivity::class.java).putExtra(Reminders.EXTRA_OPEN, "entry")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            Box(
                pill(GlanceModifier.fillMaxWidth().height(40.dp)).clickable(actionStartActivity(entry)),
                contentAlignment = Alignment.Center,
            ) {
                Text(Res.s(R.string.widget_entry), style = TextStyle(color = androidx.glance.unit.ColorProvider(Color(look.start)), fontSize = 14.sp, fontWeight = FontWeight.Bold))
            }
        }
    }
}

/** O botão branco arredondado (no Android 8 a 11 o Glance não arredonda: a forma pronta). */
private fun pill(m: GlanceModifier): GlanceModifier =
    if (Build.VERSION.SDK_INT >= 31) m.cornerRadius(20.dp).background(Color.White) else m.background(ImageProvider(R.drawable.widget_button_bg))

@Composable
private fun BarRow(b: WidgetBar) {
    Column(GlanceModifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(b.name, GlanceModifier.defaultWeight(), style = TextStyle(color = white, fontSize = 13.sp), maxLines = 1)
            Text(b.detail, style = TextStyle(color = whiteSoft, fontSize = 12.sp), maxLines = 1)
        }
        Spacer(GlanceModifier.height(3.dp))
        LinearProgressIndicator(
            progress = b.ratio.coerceIn(0f, 1f), modifier = GlanceModifier.fillMaxWidth().height(6.dp),
            color = white, backgroundColor = whiteFaint,
        )
    }
}

/**
 * O fundo do widget como imagem: o degradê do canto de cima à esquerda (mais fundo) ao de baixo à direita, com um brilho
 * suave no alto. Pequeno (no máximo 320 px de largura): o Android estica sem perder a suavidade.
 */
internal fun gradient(look: WidgetLook, widthDp: Float, heightDp: Float, density: Float, rounded: Boolean): android.graphics.Bitmap {
    val scale = (320f / (widthDp * density)).coerceAtMost(1f) * density
    val w = (widthDp * scale).toInt().coerceAtLeast(8)
    val h = (heightDp * scale).toInt().coerceAtLeast(8)
    val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    paint.shader = android.graphics.LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), look.start, look.end, android.graphics.Shader.TileMode.CLAMP)
    val r = 24f * scale
    if (rounded) canvas.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), r, r, paint) else canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    paint.shader = android.graphics.RadialGradient(
        w * 0.22f, 0f, maxOf(w, h) * 0.75f, Color.White.copy(alpha = 0.16f).toArgb(), 0, android.graphics.Shader.TileMode.CLAMP,
    )
    if (rounded) canvas.drawRoundRect(0f, 0f, w.toFloat(), h.toFloat(), r, r, paint) else canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
    return bmp
}
