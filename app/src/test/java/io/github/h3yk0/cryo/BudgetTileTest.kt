// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.BudgetUsage
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Num
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.predict.CategoryOutlook
import io.github.h3yk0.cryo.ui.components.TileRow
import io.github.h3yk0.cryo.ui.screens.BudgetTile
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

/**
 * ERR-118 (RF-ORC-11, RF-PRV-08): no bloco de cada orçamento, "Fecha o mês perto de X" e "Chance de passar: Y%" aparecem
 * inteiros, com o bloco lado a lado com outro (a largura de sempre, 393 dp), nas 14 línguas e com os valores escondidos. O
 * subtítulo do bloco parava em duas linhas: a primeira frase já ocupava as duas, e a chance de passar nunca aparecia (o
 * valor saía com reticências: "R$ 612,39…"), justo quando o bloco ficava no tom de atenção por causa dela.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class BudgetTileTest {
    @get:Rule val rule = createComposeRule()

    private fun whole(image: String? = null) {
        val cats = DefaultData.categories().filter { it.kind == CategoryKind.EXPENSE }
        val first = cats[0].copy(id = 1)
        val second = cats[1].copy(id = 2)
        val third = cats[2].copy(id = 3)
        // O limite de 20 mil, 12,3 mil gastos e o fim do mês perto de 23,4 mil: a chance de passar é de 62%.
        val usage = BudgetUsage(first, 2_000_000, 1_234_500)
        val outlook = CategoryOutlook(first.id, 2_000_000, 1_234_500, 1_900_000, 2_345_600, 2_800_000, 0.62)
        val draw = @androidx.compose.runtime.Composable {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TileRow(
                            first = { m -> BudgetTile(usage, false, null, outlook, m, onClick = {}) },
                            // O vizinho com o aviso de ritmo, uma linha só.
                            second = { m -> BudgetTile(BudgetUsage(second, 50_000, 30_000), false, 25, null, m, onClick = {}) },
                        )
                        TileRow(
                            first = { m -> BudgetTile(usage.copy(category = third), true, null, outlook.copy(categoryId = third.id), m, onClick = {}) },
                        )
                    }
                }
            }
        }
        rule.setContent { draw() }
        if (image != null) rule.onRoot().captureRoboImage("screenshots/$image.png")
        val risk = Res.s(R.string.budget_tile_risk, Num.percent(62))
        val nodes = rule.onAllNodesWithText(risk, substring = true, useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals("os dois blocos com a chance de passar", 2, nodes.size)
        val closes = listOf(Money.format(2_345_600), Money.HIDDEN).map { Res.s(R.string.budget_tile_close, it) }
        nodes.forEachIndexed { i, n ->
            assertEquals(listOf("${closes[i]}\n$risk"), n.config[SemanticsProperties.Text].map { it.text })
            val layouts = mutableListOf<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            val layout = layouts.single()
            val cut = (0 until layout.lineCount).filter { layout.isLineEllipsized(it) }
            assertEquals("${closes[i]} / $risk: linhas cortadas com reticências", emptyList<Int>(), cut)
            assertFalse("${closes[i]} / $risk: passa da altura da caixa", layout.didOverflowHeight)
            // A chance de passar começa na sua própria linha e chega inteira até a última.
            val text = layout.layoutInput.text.text
            assertEquals("${closes[i]} / $risk: a última linha termina no fim do texto", text.length, layout.getLineEnd(layout.lineCount - 1))
            assertTrue("$risk numa linha própria", layout.getLineForOffset(text.indexOf(risk)) > 0)
            // Cada linha cabe na largura do texto no bloco. A ação de semântica refaz o texto na largura máxima, e o
            // `hasVisualOverflow` dela diz que passa sempre que o texto é mais estreito que o bloco: por isso, linha a linha.
            for (k in 0 until layout.lineCount) {
                val w = layout.getLineRight(k) - layout.getLineLeft(k)
                assertTrue("${closes[i]} / $risk: a linha $k não cabe (${n.size.width} < $w)", n.size.width + 1 >= w)
            }
        }
    }

    @Test fun portugues() = whole("119b_orcamento_bloco_chance")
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
    @Config(qualifiers = "+ar-rSA-ldrtl") @Test fun arabe() = whole("119c_orcamento_bloco_chance_arabe")
    @Config(qualifiers = "+iw-rIL-ldrtl") @Test fun hebraico() = whole()
}
