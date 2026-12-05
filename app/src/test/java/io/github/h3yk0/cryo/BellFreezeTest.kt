// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.os.Looper
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.InboxStore
import io.github.h3yk0.cryo.data.Vault
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.domain.Inbox
import io.github.h3yk0.cryo.domain.InboxItem
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Num
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.engine.EngineRunner
import io.github.h3yk0.cryo.domain.predict.MonthEnds
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.HomeScreen
import io.github.h3yk0.cryo.ui.screens.InboxScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.atomic.AtomicInteger

/**
 * RNF-EST-03 e ERR-089 (LA1 da 2.0, a mesma causa do ERR-088): o Início perguntava ao cofre do Android, durante o desenho, se
 * cada aviso da central já tinha sido visto (RF-INI-19/20: o "visto" é só o HMAC da chave do aviso), uma ida ao cofre por
 * aviso e por pergunta, em três passadas (o número do sino, a bolinha das percepções e o destaque), de novo a cada vez que os
 * dados ou o motor mudavam; e a central, ao abrir, dava tudo por visto na linha principal. Com os dados de exemplo eram 5 idas
 * a cada abertura do Início, mais com mais avisos. Agora, durante o desenho, só a lembrança responde ([InboxStore.seenKnown])
 * e o que falta vai ao cofre por trás ([InboxStore.prepare]). O cofre de verdade não existe no Robolectric: o teste conta as
 * idas e em que thread elas acontecem ([Vault.onHmac]).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h1600dp-xxhdpi")
class BellFreezeTest {
    @get:Rule val rule = createComposeRule()

    private val ctx get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val onMain = AtomicInteger()
    private val offMain = AtomicInteger()
    private val day = midMonthDay()
    private var wasInline = false

    @Before fun setUp() {
        // Como no celular: o motor e o sino por trás (os testes de imagem ligam o modo "na hora", e ele fica ligado).
        wasInline = EngineRunner.inline
        EngineRunner.inline = false
        Vault.onHmac = { if (Looper.myLooper() == Looper.getMainLooper()) onMain.incrementAndGet() else offMain.incrementAndGet() }
    }

    @After fun tearDown() {
        Vault.onHmac = null
        EngineRunner.inline = wasInline
    }

    @Composable
    private fun Wrap(c: AppContainer, content: @Composable () -> Unit) {
        CryoTheme(dynamicColor = false) {
            val nav = rememberNavController()
            val navigator = remember { Navigator(nav) }
            CompositionLocalProvider(
                LocalContainer provides c, LocalSettings provides AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false),
                LocalNav provides navigator, LocalFixedToday provides day,
            ) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { content() }
            }
        }
    }

    private fun waitFor(what: String, timeout: Long = 10_000, ok: () -> Boolean) {
        try {
            rule.waitUntil(timeout) { ShadowLooper.idleMainLooper(); ok() }
        } catch (e: Throwable) {
            throw AssertionError("não aconteceu: $what", e)
        }
    }

    /** Espera os dados gravados chegarem ao snapshot (antes de qualquer tela: não usa o relógio do Compose). */
    private fun waitData(what: String, ok: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!ok()) {
            if (System.currentTimeMillis() > deadline) throw AssertionError("não aconteceu: $what")
            ShadowLooper.idleMainLooper()
            Thread.sleep(20)
        }
    }

    private fun shows(text: String) = rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    /** Os dados de exemplo (os mesmos das imagens) e uma conta fixa vencida, para o sino e o destaque terem o que mostrar. */
    private fun sample(): AppContainer {
        val c = AppContainer(ctx)
        c.inbox.clear()
        runBlocking { seed(c, day) }
        waitData("os dados de exemplo chegarem") { (c.repo.snapshot.value?.txs?.size ?: 0) >= 50 }
        val due = day.minusDays(2).takeIf { it.monthValue == day.monthValue } ?: day
        runBlocking {
            c.repo.saveBill(Bill(name = BILL, amount = 45_000, dueDay = due.dayOfMonth, startYm = day.year * 100 + day.monthValue, accountId = c.repo.snapshot.value!!.accounts.first().id))
        }
        waitData("a conta fixa vencida chegar") { c.repo.snapshot.value?.bills?.any { it.name == BILL } == true }
        return c
    }

    /** Os avisos como o Início os monta agora (com o resultado do motor, se ele já terminou). */
    private fun items(c: AppContainer): List<InboxItem> {
        val l = Ledger(c.repo.snapshot.value!!, day)
        return Inbox.items(l, c.engine.latest, MonthEnds.of(l), hide = false)
    }

    /** Quantos códigos de "visto" estão guardados no arquivo (lido direto, sem ir ao cofre). */
    private fun storedSeen() =
        ctx.getSharedPreferences("cryo_inbox", android.content.Context.MODE_PRIVATE).getStringSet("seen", emptySet()).orEmpty().size

    @Test fun abrirOInicioNaoVaiAoCofreNaLinhaPrincipal() {
        val c = sample()
        onMain.set(0); offMain.set(0)

        rule.setContent { Wrap(c) { HomeScreen() } }
        rule.waitForIdle()
        // O Início abre na hora: o saldo já está lá, sem esperar o sino.
        assertTrue("o Início não abriu", shows(Res.s(R.string.home_balance)))
        // Nenhuma ida ao cofre durante o desenho (antes: 5 idas na linha principal a cada abertura, com os dados de exemplo).
        assertEquals("idas ao cofre na linha principal ao abrir o Início", 0, onMain.get())
        // O destaque (a conta vencida) chega quando a conta do sino termina; e nem depois dela a linha principal vai ao cofre.
        waitFor("o destaque aparecer") { shows(BILL) }
        rule.waitForIdle()
        assertEquals("idas ao cofre na linha principal depois da conta do sino", 0, onMain.get())
        assertTrue("a conta do sino foi ao cofre por trás", offMain.get() > 0)
    }

    @Test fun oNumeroDoSinoChegaPorTras() {
        val c = sample()
        rule.setContent { Wrap(c) { HomeScreen() } }
        waitFor("o destaque aparecer") { shows(BILL) }
        waitFor("o motor terminar") { c.engine.latest != null }
        rule.waitForIdle()
        assertEquals(0, onMain.get())
        // O número do sino é o das regras de sempre (RF-INI-19), com os avisos que a tela mostra agora.
        val n = Inbox.unseenImportant(items(c), c.inbox.seen())
        assertTrue("a conta vencida conta no sino", n > 0)
        val expected = Res.s(R.string.inbox_open_count, Num.int(n.toLong()))
        waitFor("o sino mostrar $n") { rule.onAllNodes(hasContentDescription(expected)).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun voltarAoInicioMostraOSinoNaHora() {
        val c = sample()
        val visible = mutableStateOf(true)
        rule.setContent { Wrap(c) { if (visible.value) HomeScreen() } }
        waitFor("o destaque aparecer") { shows(BILL) }
        rule.runOnIdle { visible.value = false }
        rule.waitForIdle()
        assertFalse(shows(BILL))
        onMain.set(0); offMain.set(0)
        // De volta ao Início (outra aba e voltar): os códigos já estão na lembrança, então o destaque vem no primeiro quadro,
        // sem aparecer um instante depois (nada pisca nem empurra a tela) e sem ir ao cofre. Com o relógio parado, a
        // conferência vê exatamente o primeiro quadro.
        rule.mainClock.autoAdvance = false
        rule.runOnUiThread { visible.value = true; Snapshot.sendApplyNotifications() }
        rule.mainClock.advanceTimeByFrame()
        assertTrue("o destaque já no primeiro quadro", shows(BILL))
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertEquals("idas ao cofre na volta ao Início", 0, onMain.get() + offMain.get())
    }

    @Test fun dispensarODestaqueNaoVaiAoCofre() {
        val c = sample()
        rule.setContent { Wrap(c) { HomeScreen() } }
        waitFor("o destaque aparecer") { shows(BILL) }
        rule.waitForIdle()
        onMain.set(0)
        // DS-PSI-06: o × dá o destaque por visto. O código dele já está na lembrança (o destaque só aparece depois dele).
        rule.onNode(hasContentDescription(Res.s(R.string.inbox_dismiss))).performClick()
        rule.waitForIdle()
        assertFalse("o destaque sumiu na hora", shows(BILL))
        assertEquals("idas ao cofre na linha principal ao dispensar", 0, onMain.get())
        val key = items(c).first { it.text.contains(BILL) }.key
        assertEquals("guardado como visto", true, c.inbox.seenKnown(listOf(key))[key])
    }

    @Test fun aCentralDaTudoPorVistoPorTras() {
        val c = sample()
        onMain.set(0); offMain.set(0)
        rule.setContent { Wrap(c) { InboxScreen() } }
        rule.waitForIdle()
        assertTrue("a central mostra a conta vencida", shows(BILL))
        assertEquals("idas ao cofre na linha principal ao abrir a central", 0, onMain.get())
        // RF-INI-19: abrir a central dá tudo por visto (o sino zera), só que por trás.
        waitFor("os avisos serem dados por vistos") { storedSeen() > 0 }
        rule.waitForIdle()
        assertEquals("idas ao cofre na linha principal depois de dar por visto", 0, onMain.get())
        waitFor("o sino zerar") { Inbox.unseenImportant(items(c), c.inbox.seen()) == 0 }
    }

    @Test fun cadaAvisoVaiAoCofreUmaVezSo() {
        val vault = Vault(ctx, "cryo-teste")
        val keys = listOf("bill:1:202612", "budget:3:202612", "insight:month")
        // O código guardado é o de sempre (o HMAC de "inbox:" + a chave): os vistos de antes da 2.0 continuam valendo.
        val expected = keys.take(2).map { vault.hmac("inbox:$it") }.toSet()
        val store = InboxStore(ctx, true) { vault.hmac(it) }
        store.clear()
        onMain.set(0); offMain.set(0)
        fun calls() = onMain.get() + offMain.get()

        assertEquals("sem código na lembrança, nada a responder (e nada de cofre)", emptyMap<String, Boolean>(), store.seenKnown(keys))
        assertEquals(0, calls())
        store.prepare(keys)
        assertEquals("três avisos, três idas ao cofre", 3, calls())
        assertEquals(keys.associateWith { false }, store.seenKnown(keys))
        store.prepare(keys)
        store.markSeen(keys.take(2), today = 20_000)
        store.seen()(keys[2])
        assertEquals("de novo, o visto e a pergunta não voltam ao cofre", 3, calls())
        assertEquals(mapOf(keys[0] to true, keys[1] to true, keys[2] to false), store.seenKnown(keys))
        val stored = ctx.getSharedPreferences("cryo_inbox_teste", android.content.Context.MODE_PRIVATE)
            .getStringSet("seen", emptySet()).orEmpty().map { it.substringBefore('|') }.toSet()
        assertEquals("no arquivo, só os códigos de sempre", expected, stored)

        // A lembrança é só da memória: outro InboxStore (o app aberto de novo) pergunta ao cofre e lê os mesmos vistos.
        val again = InboxStore(ctx, true) { vault.hmac(it) }
        again.prepare(keys)
        assertEquals(mapOf(keys[0] to true, keys[1] to true, keys[2] to false), again.seenKnown(keys))
        assertEquals(6, calls())
        // "Apagar todos os dados" esquece os vistos e a lembrança.
        store.clear()
        assertEquals(emptyMap<String, Boolean>(), store.seenKnown(keys))
        store.prepare(keys)
        assertEquals(keys.associateWith { false }, store.seenKnown(keys))
        assertEquals(9, calls())
    }

    @Test fun nasImagensOSinoJaVemNoPrimeiroQuadro() {
        // Os testes de imagem ligam o modo "na hora" (como o motor): o destaque precisa estar já no primeiro quadro.
        val c = sample()
        EngineRunner.inline = true
        rule.mainClock.autoAdvance = false
        rule.setContent { Wrap(c) { HomeScreen() } }
        assertTrue("o destaque no primeiro quadro", shows(BILL))
        rule.mainClock.autoAdvance = true
    }

    private companion object {
        const val BILL = "Condomínio"
    }
}
