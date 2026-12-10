// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.LruCache
import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CarRepair
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.ChildFriendly
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Icecream
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.LocalPizza
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.EmojiIcon
import io.github.h3yk0.cryo.domain.Res

/** Um ícone de categoria do Cryo: a chave guardada (DAD-19), o desenho e o nome que o leitor de tela lê. */
class CategoryIcon(val key: String, val vector: ImageVector, @StringRes val label: Int)

/** Um grupo da folha "Escolher o ícone" (RF-AJU-15): os ícones de sempre primeiro, depois os novos. */
class CategoryIconGroup(@StringRes val title: Int, val icons: List<CategoryIcon>)

/**
 * Os ícones das categorias (RF-AJU-15), na ordem da prévia 1 aprovada: os 37 de sempre e os 47 novos (os 46 da prévia e o
 * do Cashback), em 10 grupos. Todos da família que o app já usa (Material, arredondados): nenhuma biblioteca nova.
 */
object CategoryIcons {
    private fun i(key: String, vector: ImageVector, @StringRes label: Int) = CategoryIcon(key, vector, label)

    val groups: List<CategoryIconGroup> = listOf(
        CategoryIconGroup(
            R.string.icon_group_home, listOf(
                i("home", Icons.Rounded.Home, R.string.icon_home), i("bolt", Icons.Rounded.Bolt, R.string.icon_bolt),
                i("water", Icons.Rounded.WaterDrop, R.string.icon_water), i("wifi", Icons.Rounded.Wifi, R.string.icon_wifi),
                i("phone", Icons.Rounded.PhoneAndroid, R.string.icon_phone), i("build", Icons.Rounded.Build, R.string.icon_build),
                i("apartment", Icons.Rounded.Apartment, R.string.icon_apartment), i("chair", Icons.Rounded.Chair, R.string.icon_chair),
                i("cleaning", Icons.Rounded.CleaningServices, R.string.icon_cleaning),
                i("flame", Icons.Rounded.LocalFireDepartment, R.string.icon_flame), i("tv", Icons.Rounded.Tv, R.string.icon_tv),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_food, listOf(
                i("restaurant", Icons.Rounded.Restaurant, R.string.icon_restaurant), i("cart", Icons.Rounded.ShoppingCart, R.string.icon_cart),
                i("coffee", Icons.Rounded.LocalCafe, R.string.icon_coffee), i("fastfood", Icons.Rounded.Fastfood, R.string.icon_fastfood),
                i("pizza", Icons.Rounded.LocalPizza, R.string.icon_pizza), i("delivery", Icons.Rounded.DeliveryDining, R.string.icon_delivery),
                i("bakery", Icons.Rounded.BakeryDining, R.string.icon_bakery), i("bar", Icons.Rounded.LocalBar, R.string.icon_bar),
                i("icecream", Icons.Rounded.Icecream, R.string.icon_icecream),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_transport, listOf(
                i("car", Icons.Rounded.DirectionsCar, R.string.icon_car), i("bus", Icons.Rounded.DirectionsBus, R.string.icon_bus),
                i("gas", Icons.Rounded.LocalGasStation, R.string.icon_gas), i("flight", Icons.Rounded.Flight, R.string.icon_flight),
                i("taxi", Icons.Rounded.LocalTaxi, R.string.icon_taxi), i("parking", Icons.Rounded.LocalParking, R.string.icon_parking),
                i("toll", Icons.Rounded.Toll, R.string.icon_toll), i("moto", Icons.Rounded.TwoWheeler, R.string.icon_moto),
                i("bike", Icons.Rounded.PedalBike, R.string.icon_bike), i("train", Icons.Rounded.Train, R.string.icon_train),
                i("car_repair", Icons.Rounded.CarRepair, R.string.icon_car_repair),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_health, listOf(
                i("health", Icons.Rounded.MedicalServices, R.string.icon_health), i("fitness", Icons.Rounded.FitnessCenter, R.string.icon_fitness),
                i("spa", Icons.Rounded.Spa, R.string.icon_spa), i("pharmacy", Icons.Rounded.LocalPharmacy, R.string.icon_pharmacy),
                i("medication", Icons.Rounded.Medication, R.string.icon_medication), i("therapy", Icons.Rounded.Psychology, R.string.icon_therapy),
                i("haircut", Icons.Rounded.ContentCut, R.string.icon_haircut), i("wellness", Icons.Rounded.SelfImprovement, R.string.icon_wellness),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_family, listOf(
                i("baby", Icons.Rounded.ChildFriendly, R.string.icon_baby), i("pets", Icons.Rounded.Pets, R.string.icon_pets),
                i("child", Icons.Rounded.ChildCare, R.string.icon_child), i("toys", Icons.Rounded.Toys, R.string.icon_toys),
                i("elderly", Icons.Rounded.Elderly, R.string.icon_elderly),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_fun, listOf(
                i("movie", Icons.Rounded.Movie, R.string.icon_movie), i("game", Icons.Rounded.SportsEsports, R.string.icon_game),
                i("subscriptions", Icons.Rounded.Subscriptions, R.string.icon_subscriptions), i("music", Icons.Rounded.MusicNote, R.string.icon_music),
                i("streaming", Icons.Rounded.LiveTv, R.string.icon_streaming), i("sports", Icons.Rounded.SportsSoccer, R.string.icon_sports),
                i("beach", Icons.Rounded.BeachAccess, R.string.icon_beach), i("hotel", Icons.Rounded.Hotel, R.string.icon_hotel),
                i("theater", Icons.Rounded.TheaterComedy, R.string.icon_theater), i("party", Icons.Rounded.Celebration, R.string.icon_party),
                i("casino", Icons.Rounded.Casino, R.string.icon_casino),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_shopping, listOf(
                i("shopping", Icons.Rounded.ShoppingBag, R.string.icon_shopping), i("gift", Icons.Rounded.CardGiftcard, R.string.icon_gift),
                i("clothes", Icons.Rounded.Checkroom, R.string.icon_clothes), i("devices", Icons.Rounded.Devices, R.string.icon_devices),
                i("jewelry", Icons.Rounded.Diamond, R.string.icon_jewelry), i("shipping", Icons.Rounded.LocalShipping, R.string.icon_shipping),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_work, listOf(
                i("school", Icons.Rounded.School, R.string.icon_school), i("work", Icons.Rounded.Work, R.string.icon_work),
                i("laptop", Icons.Rounded.Laptop, R.string.icon_laptop), i("book", Icons.AutoMirrored.Rounded.MenuBook, R.string.icon_book),
                i("language", Icons.Rounded.Translate, R.string.icon_language),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_money, listOf(
                i("receipt", Icons.Rounded.Receipt, R.string.icon_receipt), i("money", Icons.Rounded.Payments, R.string.icon_money),
                i("savings", Icons.Rounded.Savings, R.string.icon_savings), i("sell", Icons.Rounded.Sell, R.string.icon_sell),
                i("trending", Icons.AutoMirrored.Rounded.TrendingUp, R.string.icon_trending), i("undo", Icons.AutoMirrored.Rounded.Undo, R.string.icon_undo),
                i("redeem", Icons.Rounded.Redeem, R.string.icon_redeem), i("debt", Icons.Rounded.RequestQuote, R.string.icon_debt),
                i("volunteer", Icons.Rounded.VolunteerActivism, R.string.icon_volunteer), i("bank", Icons.Rounded.AccountBalance, R.string.icon_bank),
                i("insurance", Icons.Rounded.HealthAndSafety, R.string.icon_insurance), i("percent", Icons.Rounded.Percent, R.string.icon_percent),
                i("card", Icons.Rounded.CreditCard, R.string.icon_card), i("church", Icons.Rounded.Church, R.string.icon_church),
                i("exchange", Icons.Rounded.CurrencyExchange, R.string.icon_exchange),
            ),
        ),
        CategoryIconGroup(
            R.string.icon_group_other, listOf(
                i("star", Icons.Rounded.Star, R.string.icon_star), i("more", Icons.Rounded.MoreHoriz, R.string.icon_more),
                i("heart", Icons.Rounded.Favorite, R.string.icon_heart),
            ),
        ),
    )

    val all: List<CategoryIcon> = groups.flatMap { it.icons }
    private val byKey: Map<String, CategoryIcon> = all.associateBy { it.key }

    fun of(key: String): CategoryIcon? = byKey[key]
}

/** O desenho de um ícone do Cryo; uma chave que o app não conhece (de uma versão futura, ou um emoji) fica com os três pontinhos. */
fun categoryIcon(key: String): ImageVector = CategoryIcons.of(key)?.vector ?: Icons.Rounded.MoreHoriz

/** O nome do ícone para o leitor de tela: o do ícone do Cryo, ou o próprio emoji (o leitor de tela diz o nome dele). */
fun categoryIconLabel(key: String): String? = EmojiIcon.of(key) ?: CategoryIcons.of(key)?.let { Res.s(it.label) }

/**
 * Os moldes dos emojis (RF-AJU-16, DS-COMP-30): o emoji desenhado pela fonte do próprio celular, recortado rente e
 * passado pelo filtro B ([EmojiIcon.toneAlpha]). O molde é branco com a transparência do filtro: a cor entra na hora de
 * pintar (o `tint`), então o mesmo molde serve para qualquer categoria. Só na memória, os 48 últimos.
 */
internal object EmojiMasks {
    private const val PX = 160
    private val NONE = Bitmap.createBitmap(1, 1, Bitmap.Config.ALPHA_8).asImageBitmap()
    private val cache = LruCache<String, ImageBitmap>(48)

    /** O molde do emoji, ou null quando o celular não sabe desenhá-lo (aí fica o ícone padrão). */
    fun of(emoji: String): ImageBitmap? {
        val hit = cache.get(emoji)
        if (hit != null) return hit.takeIf { it !== NONE }
        val made = runCatching { render(emoji) }.getOrNull()
        cache.put(emoji, made ?: NONE)
        return made
    }

    private fun render(emoji: String): ImageBitmap? {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = PX * 0.75f }
        if (!paint.hasGlyph(emoji)) return null
        val src = Bitmap.createBitmap(PX, PX, Bitmap.Config.ARGB_8888)
        Canvas(src).drawText(emoji, (PX - paint.measureText(emoji)) / 2f, PX * 0.78f, paint)
        val px = IntArray(PX * PX)
        src.getPixels(px, 0, PX, 0, 0, PX, PX)
        src.recycle()
        // Recorte rente: só o que aparece de verdade (a sobra em volta deixaria o emoji menor que os ícones).
        var l = PX; var t = PX; var r = -1; var b = -1
        for (y in 0 until PX) for (x in 0 until PX) if ((px[y * PX + x] ushr 24) > 8) {
            if (x < l) l = x
            if (x > r) r = x
            if (y < t) t = y
            if (y > b) b = y
        }
        if (r < 0) return null
        val w = r - l + 1
        val h = b - t + 1
        val side = maxOf(w, h)
        val ox = (side - w) / 2
        val oy = (side - h) / 2
        val out = IntArray(side * side)
        var visible = false
        for (y in 0 until h) for (x in 0 until w) {
            val a = EmojiIcon.toneAlpha(px[(t + y) * PX + (l + x)])
            if (a > 0) { out[(oy + y) * side + (ox + x)] = (a shl 24) or 0xFFFFFF; visible = true }
        }
        if (!visible) return null
        return Bitmap.createBitmap(out, side, side, Bitmap.Config.ARGB_8888).asImageBitmap()
    }
}

/** Quanto do círculo o emoji ocupa: o mesmo que os ícones do Material ocupam de verdade (55% do círculo × 84% da caixa). */
private const val EMOJI_SCALE = 0.55f * 0.84f

/**
 * O ícone da categoria (DS-COMP-30), em todo lugar onde ele aparece: um ícone do Cryo é o [IconBadge] de sempre; um emoji
 * é o molde no filtro B, na mesma cor e no mesmo círculo. Sem molde possível, o ícone padrão.
 */
@Composable
fun CategoryBadge(icon: String, color: Color, size: Dp = 40.dp, contentDescription: String? = null) {
    val emoji = EmojiIcon.of(icon)
    val mask = if (emoji != null) remember(emoji) { EmojiMasks.of(emoji) } else null
    if (mask == null) {
        IconBadge(categoryIcon(if (emoji != null) "more" else icon), color, size, contentDescription)
        return
    }
    val painter = remember(mask) { BitmapPainter(mask, filterQuality = FilterQuality.High) }
    BadgeCircle(color, size) {
        Icon(painter, contentDescription, tint = color.forBadge(), modifier = Modifier.size(size * EMOJI_SCALE))
    }
}

/**
 * A folha "Escolher o ícone" (RF-AJU-15 e 16, DS-COMP-31): no alto, "Usar um emoji"; depois os 10 grupos. Tocar num ícone
 * escolhe e fecha; nada é guardado aqui (o "Salvar" é do cadastro da categoria).
 */
@Composable
fun IconPickerSheet(selected: String, color: Color, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    CryoSheet(onDismissRequest = onDismiss) {
        LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp)) {
            item(key = "title") { IconPickerTitle() }
            item(key = "emoji") { EmojiChoice(selected, color, onPick) }
            CategoryIcons.groups.forEach { g ->
                item(key = "group-${g.title}") { IconGroupBlock(g, selected, color, onPick) }
            }
        }
    }
}

/** O título da folha "Escolher o ícone" (também na demonstração do "Aprender o Cryo", RF-GUI-09). */
@Composable
internal fun IconPickerTitle() {
    Text(Res.s(R.string.icon_pick_title), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

/**
 * Um grupo da folha "Escolher o ícone": o nome do grupo e os ícones dele, com o escolhido [selected] marcado. Também na
 * demonstração do "Aprender o Cryo" (RF-GUI-09): cada ícone fica marcado com a chave dele ("icon_cart"...).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IconGroupBlock(g: CategoryIconGroup, selected: String, color: Color, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            Res.s(g.title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 18.dp, bottom = 8.dp).semantics { heading() },
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            g.icons.forEach { ic -> IconChoice(ic, ic.key == selected, color) { onPick(ic.key) } }
        }
    }
}

@Composable
private fun IconChoice(icon: CategoryIcon, selected: Boolean, color: Color, onClick: () -> Unit) {
    val label = Res.s(icon.label)
    Box(
        Modifier
            .demoMark("icon_${icon.key}")
            .clip(CircleShape)
            .then(if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(3.dp),
    ) { IconBadge(icon.vector, color, 42.dp) }
}

/**
 * "Usar um emoji" (RF-AJU-16): o campo fica com o último emoji digitado; a prévia mostra como ele fica na categoria. Também
 * na demonstração do "Aprender o Cryo" (RF-GUI-09), marcado como "emoji".
 */
@Composable
internal fun EmojiChoice(selected: String, color: Color, onPick: (String) -> Unit) {
    val current = EmojiIcon.of(selected).orEmpty()
    var open by rememberSaveable { mutableStateOf(current.isNotEmpty()) }
    var typed by rememberSaveable { mutableStateOf(current) }
    // O teclado só abre sozinho quando a pessoa toca em "Usar um emoji" (abrir a folha não deve chamar o teclado).
    var focusNow by remember { mutableStateOf(false) }
    val key = EmojiIcon.key(typed)
    Column(Modifier.fillMaxWidth().padding(top = 12.dp).demoMark("emoji").depthCard(RoundedCornerShape(16.dp))) {
        Row(
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button) { open = !open; focusNow = open }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.EmojiEmotions, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(Res.s(R.string.icon_emoji_use), style = MaterialTheme.typography.titleMedium)
                Text(
                    Res.s(R.string.icon_emoji_sub), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (open) {
            val focus = remember { FocusRequester() }
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                // ERR-094: letra, número ou ponto não viram ícone; o campo diz por quê e o botão continua apagado.
                val notEmoji = typed.isNotEmpty() && key == null
                OutlinedTextField(
                    typed, { typed = EmojiIcon.lastGrapheme(it) },
                    label = { Text(Res.s(R.string.prf_emoji_label)) }, singleLine = true,
                    isError = notEmoji,
                    supportingText = if (notEmoji) ({ Text(Res.s(R.string.icon_emoji_not)) }) else null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.weight(1f).focusRequester(focus),
                )
                Spacer(Modifier.width(12.dp))
                if (key != null) CategoryBadge(key, color, 56.dp, contentDescription = typed)
                else IconBadge(Icons.Rounded.EmojiEmotions, color, 56.dp)
            }
            CryoButton(
                onClick = { key?.let(onPick) }, enabled = key != null,
                modifier = Modifier.fillMaxWidth().padding(14.dp),
            ) { Text(Res.s(R.string.icon_emoji_confirm)) }
            LaunchedEffect(focusNow) { if (focusNow) runCatching { focus.requestFocus() } }
        }
    }
}
