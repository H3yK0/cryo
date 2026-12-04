// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Abre o app de verdade (Application + Activity), passa pelas boas-vindas e registra um gasto falando/digitando. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "+w393dp-h852dp-xxhdpi")
class AppFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    /** RF-GUI-07: o guia fica desligado nos fluxos (uma dica por cima mudaria o que estes testes procuram na tela). */
    @org.junit.Before fun guideOff() {
        io.github.h3yk0.cryo.data.GuideStore(androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()).enabled = false
    }

    private fun back() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
    }

    private fun waitText(t: String, ms: Long = 8000) =
        rule.waitUntil(ms) { rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty() }

    @Test fun primeiroUsoERegistroRapido() {
        // Os ajustes ficam num DataStore que o Robolectric não zera entre testes: começa do zero de propósito.
        runBlocking { (rule.activity.application as CryoApp).real.settings.clear() }
        waitText("Bem-vindo ao Cryo")
        rule.onNodeWithText("Começar").performClick()
        // RF-TOUR-02, RF-TOUR-05: o passeio vem depois das boas-vindas; o Voltar do celular volta uma página e, na
        // primeira, às boas-vindas.
        waitText("Registre em segundos")
        rule.onNodeWithText("Próximo").performClick()
        waitText("Saiba como o mês vai terminar")
        back()
        waitText("Registre em segundos")
        back()
        waitText("Bem-vindo ao Cryo")
        rule.onNodeWithText("Começar").performClick()
        waitText("Registre em segundos")
        // "Pular" vai direto ao cadastro da conta.
        rule.onNodeWithText("Pular").performClick()
        waitText("Sua conta principal")
        rule.onNodeWithText("Continuar").performClick()
        waitText("Cartão de crédito")
        rule.onNodeWithText("Pular").performClick()
        waitText("Tudo pronto!")
        rule.onNodeWithText("Ir para o Cryo").performClick()
        waitText("Saldo em contas")
        // RF-AVI-11: na primeira abertura vem a pergunta do horário do lembrete, numa folha por cima do Início. Como uma
        // pessoa, o teste responde antes de usar o Início ("Salvar" guarda o horário sugerido; ERR-085: só ele guarda).
        waitText("Quando eu te lembro de anotar?")
        rule.onNodeWithText("Salvar").performClick()
        rule.waitUntil(8000) { rule.onAllNodesWithText("Quando eu te lembro de anotar?").fetchSemanticsNodes().isEmpty() }
        assertTrue(io.github.h3yk0.cryo.notify.AlertState(rule.activity).reminderAsked)

        rule.onNode(hasSetTextAction() and hasText("Ex.: almoço 25 no débito")).performTextInput("almoço 32,50 no débito")
        rule.onNodeWithContentDescription("Registrar").performClick()
        waitText("Confira o lançamento")
        rule.onRoot().captureRoboImage("screenshots/20_fluxo_inicio.png")
        rule.onNodeWithText("Salvar").performClick()

        val app = rule.activity.application as CryoApp
        rule.waitUntil(8000) { !app.container.repo.snapshot.value?.txs.isNullOrEmpty() }
        val tx = app.container.repo.snapshot.value!!.txs.single()
        assertEquals(3250L, tx.amount)
        assertEquals("Almoço", tx.description)
        assertEquals(java.time.LocalDate.now(), tx.date)

        rule.onNodeWithText("Extrato").performClick()
        waitText("Extrato")
        waitText("Almoço")
        rule.onRoot().captureRoboImage("screenshots/21_fluxo_movimentos.png")
    }
}
