// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.foundation.layout.fillMaxSize
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.ui.components.DatePickerDialogField
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

/**
 * ERR-120 (RNF-ACS-01, DS-COMP): o calendário do app (o `DatePickerDialogField`: "Outra data" no lançamento, o prazo
 * da meta, o vencimento da dívida, a data de "Me devem"...) mostra no alto a data escolhida inteira, numa linha só, nas
 * 14 línguas. O título do Material corta o que não cabe, sem reticências: em português, "30 de set. de 2027" saía "30
 * de set. de" (o ano sumia) em todo calendário do app, com qualquer dia de dois algarismos.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class DatePickerHeadlineTest {
    @get:Rule val rule = createComposeRule()

    /** 30 de setembro: o dia de dois algarismos e o mês de nome abreviado mais comprido na maioria das línguas. */
    private val date = LocalDate.of(2027, 9, 30)

    private fun whole(image: String? = null) {
        var locale: Locale? = null
        rule.setContent {
            locale = LocalConfiguration.current.locales[0]
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    DatePickerDialogField(date, onDismiss = {}, onPick = {})
                }
            }
        }
        rule.waitForIdle()
        // A data como o Material a escreve no título (o mesmo formato e a mesma língua da janela).
        val millis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val text = checkNotNull(DatePickerDefaults.dateFormatter().formatDate(millis, checkNotNull(locale)))
        rule.waitUntil(5_000) { rule.onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        if (image != null) captureScreenRoboImage("screenshots/$image.png")
        val node = rule.onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().single()
        assertEquals(listOf(text), node.config[SemanticsProperties.Text].map { it.text })
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val layout = layouts.single()
        assertEquals("$text numa linha só", 1, layout.lineCount)
        assertFalse("$text cortado com reticências", layout.isLineEllipsized(0))
        // O título do Material corta sem reticências: a linha só leva o que coube ("30 de set. de "), e o resto some.
        assertEquals("$text: a linha não leva a data inteira", text.length, layout.getLineEnd(0))
        val w = layout.getLineRight(0) - layout.getLineLeft(0)
        assertTrue("$text não cabe no título (${node.size.width} < $w)", node.size.width + 1 >= w)
    }

    @Test fun portugues() = whole("203_calendario_titulo")
    @Config(qualifiers = "+en-rUS") @Test fun ingles() = whole()
    @Config(qualifiers = "+es-rMX") @Test fun espanhol() = whole()
    @Config(qualifiers = "+fr-rFR") @Test fun frances() = whole()
    @Config(qualifiers = "+de-rDE") @Test fun alemao() = whole()
    @Config(qualifiers = "+it-rIT") @Test fun italiano() = whole()
    @Config(qualifiers = "+ja-rJP") @Test fun japones() = whole()
    @Config(qualifiers = "+ko-rKR") @Test fun coreano() = whole()
    @Config(qualifiers = "+zh-rCN") @Test fun chines() = whole()
    @Config(qualifiers = "+hi-rIN") @Test fun hindi() = whole()
    @Config(qualifiers = "+ru-rRU") @Test fun russo() = whole()
    @Config(qualifiers = "+uk-rUA") @Test fun ucraniano() = whole()
    @Config(qualifiers = "+ar-rSA-ldrtl") @Test fun arabe() = whole("203b_calendario_titulo_arabe")
    @Config(qualifiers = "+iw-rIL-ldrtl") @Test fun hebraico() = whole()

    /** Com a fonte do celular no dobro (o calendário é uma janela do app: a letra cresce com ela), a data continua inteira. */
    @Config(fontScale = 2.0f) @Test fun fonteGrande() = whole("203c_calendario_titulo_fonte_grande")
}
