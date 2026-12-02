// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.AccountDetailScreen
import io.github.h3yk0.cryo.ui.screens.CardEditorScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** RF-CON-09 (1.8, LA4): "Adicionar cartão de crédito" dentro da conta abre o cartão novo já com ela para pagar a fatura. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class AccountCardTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun adicionarCartaoDentroDaConta() {
        val c = AppContainer(ApplicationProvider.getApplicationContext())
        val day = LocalDate.now()
        runBlocking { seed(c, day) }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.accounts?.size ?: 0) > 1 }
        // Uma conta que não é a primeira: a escolha não pode ser só o padrão do cartão novo.
        val account = c.repo.snapshot.value!!.accounts.filter { !it.archived }[1]
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides AppSettings(onboardingDone = true, dynamicColor = false),
                    LocalNav provides navigator, LocalFixedToday provides day,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                        NavHost(nav, startDestination = "conta") {
                            composable("conta") { AccountDetailScreen(account.id) }
                            composable(
                                Routes.CARD_EDIT,
                                arguments = listOf(navArgument("id") { type = NavType.LongType }, navArgument("account") { type = NavType.LongType; defaultValue = 0L }),
                            ) { e -> CardEditorScreen(e.arguments!!.getLong("id").takeIf { it > 0 }, e.arguments!!.getLong("account").takeIf { it > 0 }) }
                        }
                    }
                }
            }
        }
        rule.waitUntil(10_000) { rule.onAllNodesWithText("Adicionar cartão de crédito").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("Adicionar cartão de crédito").performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithText("Novo cartão").fetchSemanticsNodes().isNotEmpty() }
        assertTrue("a conta de pagamento já vem escolhida", rule.onAllNodes(hasText(account.name) and isSelected()).fetchSemanticsNodes().isNotEmpty())
    }
}
