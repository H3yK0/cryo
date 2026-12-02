// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.h3yk0.cryo.data.AppIcons
import io.github.h3yk0.cryo.data.AppIcons.Icon
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.domain.Festivity
import io.github.h3yk0.cryo.ui.theme.ThemeChoice
import io.github.h3yk0.cryo.ui.theme.ThemeColor
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * RF-ICO-01 a 04 (1.8, LA10): os 12 ícones existem e se desenham; só um atalho fica ligado por vez; o ícone acompanha a
 * cor do tema (a cor livre usa a pronta mais parecida, as cores do papel de parede deixam como está); o de época só com a
 * chave dele, durante a data, e depois volta.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class AppIconsTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private val ctx get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    @After fun tearDown() {
        runCatching { AppIcons.apply(ctx, Icon.GELO) }
    }

    /** Os atalhos de abertura que aparecem no menu de apps (os ligados). */
    private fun launchers(): List<String> = ctx.packageManager
        .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(ctx.packageName), 0)
        .map { it.activityInfo.name.substringAfterLast('.') }

    /** RF-ICO-01: os 12 atalhos existem no manifesto, cada um com o seu ícone; de saída só o Gelo está ligado. */
    @Test fun dozeAtalhosESoOGeloLigado() {
        val pm = ctx.packageManager
        for (icon in Icon.entries) {
            val info = pm.getActivityInfo(ComponentName(ctx, "io.github.h3yk0.cryo.${icon.alias}"), PackageManager.MATCH_DISABLED_COMPONENTS)
            assertNotNull(icon.key, info)
            assertEquals("${icon.key} abre o app", "io.github.h3yk0.cryo.MainActivity", info.targetActivity)
            val mip = ctx.resources.getIdentifier(if (icon == Icon.GELO) "ic_launcher" else "ic_launcher_${icon.key}", "mipmap", ctx.packageName)
            assertTrue("o ícone ${icon.key} existe", mip != 0)
            assertEquals("o atalho ${icon.key} usa o ícone dele", mip, info.icon)
        }
        assertEquals(listOf("LauncherGelo"), launchers())
        assertEquals(Icon.GELO, AppIcons.current(ctx))
    }

    /** RF-ICO-01: trocar liga só o ícone novo (o menu de apps nunca fica com dois, nem com nenhum). */
    @Test fun trocarLigaSoUm() {
        assertTrue(AppIcons.apply(ctx, Icon.ROSA))
        assertEquals(Icon.ROSA, AppIcons.current(ctx))
        assertEquals(listOf("LauncherRosa"), launchers())
        // Trocar para o mesmo não faz nada.
        assertEquals(false, AppIcons.apply(ctx, Icon.ROSA))
        assertTrue(AppIcons.apply(ctx, Icon.NATAL))
        assertEquals(listOf("LauncherNatal"), launchers())
        // O de época não conta como "o comum": a festa acaba e o ícone volta para o Rosa.
        assertEquals(Icon.ROSA, AppIcons.plain(ctx))
        assertTrue(AppIcons.apply(ctx, Icon.GELO))
        assertEquals(listOf("LauncherGelo"), launchers())
    }

    /** RF-ICO-02: o ícone acompanha a cor do tema; a cor livre usa a pronta mais parecida; papel de parede e chave desligada: fica. */
    @Test fun acompanhaACorDoTema() {
        for (color in ThemeColor.entries) {
            assertEquals(color.key, AppIcons.forTheme(ThemeChoice.Preset(color), followTheme = true, plain = Icon.GELO).key)
        }
        assertEquals(Icon.ROSA, AppIcons.forTheme(ThemeChoice.Custom(357.0, 0.16), followTheme = true, plain = Icon.GELO))
        assertEquals(Icon.GRAFITE, AppIcons.forTheme(ThemeChoice.Custom(120.0, 0.01), followTheme = true, plain = Icon.GELO))
        assertEquals(Icon.MENTA, AppIcons.forTheme(ThemeChoice.Wallpaper, followTheme = true, plain = Icon.MENTA))
        assertEquals(Icon.MENTA, AppIcons.forTheme(ThemeChoice.Preset(ThemeColor.ROSA), followTheme = false, plain = Icon.MENTA))
    }

    /** RF-ICO-04: o ícone de época só com a chave ligada e durante a data; depois volta ao da cor do tema. */
    @Test fun iconeDeEpoca() {
        val rosa = ThemeChoice.Preset(ThemeColor.ROSA)
        fun on(day: LocalDate, chave: Boolean) = AppIcons.wanted(rosa, true, chave, Festivity.on(day), Icon.GELO)
        assertEquals(Icon.ROSA, on(LocalDate.of(2026, 12, 10), chave = false))
        assertEquals(Icon.NATAL, on(LocalDate.of(2026, 12, 1), chave = true))
        assertEquals(Icon.NATAL, on(LocalDate.of(2026, 12, 26), chave = true))
        assertEquals(Icon.REVEILLON, on(LocalDate.of(2026, 12, 27), chave = true))
        assertEquals(Icon.REVEILLON, on(LocalDate.of(2027, 1, 6), chave = true))
        assertEquals(Icon.ROSA, on(LocalDate.of(2027, 1, 7), chave = true))
        assertEquals(Icon.ROSA, on(LocalDate.of(2026, 11, 30), chave = true))
    }

    /** O acerto com os ajustes (o que roda quando a pessoa sai do app e no aviso da manhã). */
    @Test fun acertoComOsAjustes() {
        val s = AppSettings(themeColor = "lavanda", iconFollowsTheme = true)
        assertTrue(AppIcons.sync(ctx, s, LocalDate.of(2026, 11, 20)))
        assertEquals(Icon.LAVANDA, AppIcons.current(ctx))
        // Ícone de época ligado, no Natal: o da festa. Passou o Réveillon: volta ao Lavanda.
        assertTrue(AppIcons.sync(ctx, s.copy(festiveIcon = true), LocalDate.of(2026, 12, 20)))
        assertEquals(Icon.NATAL, AppIcons.current(ctx))
        assertTrue(AppIcons.sync(ctx, s.copy(festiveIcon = true), LocalDate.of(2027, 1, 10)))
        assertEquals(Icon.LAVANDA, AppIcons.current(ctx))
        // Com as cores do papel de parede, fica o que estava.
        AppIcons.sync(ctx, s.copy(themeColor = "wallpaper"), LocalDate.of(2027, 1, 10))
        assertEquals(Icon.LAVANDA, AppIcons.current(ctx))
    }

    /** RF-ICO-01 e DS-ICO-06: os 12 selos (o ícone como aparece dentro do app) se desenham; a imagem é para conferir. */
    @OptIn(ExperimentalLayoutApi::class)
    @Test fun osDozeSelosSeDesenham() {
        rule.setContent {
            FlowRow(
                Modifier.background(Color.White).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp), maxItemsInEachRow = 4,
            ) {
                Icon.entries.forEach { icon ->
                    Column(Modifier.width(80.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(painterResource(icon.badge), null, Modifier.size(72.dp))
                        Text(icon.key, color = Color.Black)
                    }
                }
            }
        }
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("screenshots/143_icones.png")
    }
}
