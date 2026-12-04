// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.view.ViewGroup
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.SampleData
import io.github.h3yk0.cryo.data.SettingsRepository
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.ui.components.Festive
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import kotlin.math.roundToInt

/**
 * RNF-ACS-02 (issue #10, LA2 da 1.9, ERR-080) no app de verdade, num celular pequeno: o Cryo desenha de borda a borda e o
 * Android não encolhe a tela quando o teclado abre. O teste toca no campo e abre um teclado simulado (o Android avisa a
 * tela da altura dele), como no celular.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "+w360dp-h640dp-xhdpi")
class KeyboardTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val app get() = rule.activity.application as CryoApp

    @Before fun setUp() {
        Festive.enabled = false
        io.github.h3yk0.cryo.data.GuideStore(ApplicationProvider.getApplicationContext<android.app.Application>()).enabled = false
        runBlocking {
            val r = app.real
            r.settings.clear()
            SettingsRepository(app, sandbox = true).clear()
            io.github.h3yk0.cryo.notify.AlertState(app).reminderAsked = true
            markMonthClosedSeen(app)
            SampleData.fill(r.repo, midMonthDay())
            r.settings.setDefaultAccount(r.repo.loadOnce().accounts.first().id)
            r.settings.setOnboardingDone(true)
        }
        waitFor { rule.onAllNodesWithContentDescription(Res.s(R.string.prf_open)).fetchSemanticsNodes().isNotEmpty() }
    }

    @After fun tearDown() {
        runBlocking { app.real.settings.clear() }
    }

    private fun waitFor(ms: Long = 10_000, condition: () -> Boolean) = rule.waitUntil(ms) {
        ShadowLooper.idleMainLooper()
        condition()
    }

    /** O teclado abre (ou fecha, com 0) com [height] de altura: o Android avisa a tela pelas "insets", como no celular. */
    private fun keyboard(height: Dp) {
        val view = rule.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val px = (height.value * view.resources.displayMetrics.density).roundToInt()
        val insets = WindowInsetsCompat.Builder()
            .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, px))
            .setVisible(WindowInsetsCompat.Type.ime(), px > 0)
            .build()
        rule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, insets) }
        rule.waitForIdle()
    }

    /**
     * ERR-080: tocar no "Anotar por frase" e abrir o teclado deixa o campo acima do teclado. Antes a lista do Início ia até o
     * fim da tela, por baixo do teclado: para ela o campo já estava à vista, e ele ficava escondido atrás do teclado.
     */
    @Test fun anotarPorFraseFicaAcimaDoTeclado() {
        val field = rule.onNode(hasSetTextAction())
        field.performClick()
        rule.waitForIdle()
        val keyboard = 320.dp
        keyboard(keyboard)
        val top = rule.onRoot().getBoundsInRoot().bottom - keyboard
        waitFor { field.getBoundsInRoot().bottom <= top }
        assertTrue("o campo ficou atrás do teclado", field.getBoundsInRoot().bottom <= top)
    }
}
