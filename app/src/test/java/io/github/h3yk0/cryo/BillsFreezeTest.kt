// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.os.Looper
import android.util.Base64
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.EngineStore
import io.github.h3yk0.cryo.data.Vault
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.domain.engine.EngineRunner
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.PlanScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.time.LocalDate
import java.time.YearMonth
import java.util.concurrent.atomic.AtomicInteger
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * RNF-EST-03 e ERR-088 (issue #15, item 8): Planejar › Contas fixas travava antes de abrir. As sugestões "isso parece a conta
 * fixa X" (RF-CFX-05) perguntavam ao cofre do Android pelo apelido de cada lançamento dos últimos meses, um HMAC no Keystore
 * por lançamento, na linha principal, durante o desenho da tela. Com os dados de exemplo eram 74 idas ao cofre a cada
 * abertura; com extrato importado, centenas. O cofre de verdade não existe no Robolectric: o teste conta as idas e em que
 * thread elas acontecem ([Vault.onHmac]).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h1600dp-xxhdpi")
class BillsFreezeTest {
    @get:Rule val rule = createComposeRule()

    private val ctx get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val onMain = AtomicInteger()
    private val offMain = AtomicInteger()
    private var wasInline = false

    @Before fun countVault() {
        // Como no celular: a procura por trás (os testes de imagem ligam o modo "na hora", e ele fica ligado).
        wasInline = EngineRunner.inline
        EngineRunner.inline = false
        Vault.onHmac = { if (Looper.myLooper() == Looper.getMainLooper()) onMain.incrementAndGet() else offMain.incrementAndGet() }
    }

    @After fun stopCounting() {
        Vault.onHmac = null
        EngineRunner.inline = wasInline
    }

    @Composable
    private fun Wrap(c: AppContainer, today: LocalDate?, content: @Composable () -> Unit) {
        CryoTheme(dynamicColor = false) {
            val nav = rememberNavController()
            val navigator = remember { Navigator(nav) }
            CompositionLocalProvider(
                LocalContainer provides c, LocalSettings provides AppSettings(onboardingDone = true, defaultAccountId = 1),
                LocalNav provides navigator, LocalFixedToday provides today,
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

    // --- Dados inventados: uma conta fixa e lançamentos que parecem o pagamento dela (como em BillFlowTest). ---

    private val today = LocalDate.of(2026, 11, 20)
    private val account = Account(1, "Nubank", color = 0)
    private val netflix = Bill(1, "Netflix", 5999, dueDay = 12, accountId = 1, startYm = 202601)

    /** Um container de teste com a conta fixa, o pagamento de outubro já ligado e, em novembro, [txs]. */
    private fun withBill(vararg txs: Tx): AppContainer {
        val c = AppContainer(ctx, sandbox = true)
        runBlocking {
            c.repo.eraseAll()
            c.repo.replaceAll(Snapshot(accounts = listOf(account), bills = listOf(netflix), txs = txs.toList()))
        }
        waitData("os dados chegarem") { c.repo.snapshot.value?.txs?.size == txs.size }
        return c
    }

    /** "NETFLIX.COM" com outro valor: o Cryo só acha que parece (PROVÁVEL), então pergunta. */
    private fun likely(id: Long = 10, day: Int = 13) =
        Tx(id, TxType.EXPENSE, 6499, LocalDate.of(2026, 11, day), "NETFLIX.COM", accountId = 1, importKey = "a1|ofx.id:$id")

    /** Lançamentos comuns, que não parecem conta fixa nenhuma: cada um ainda vai ao cofre perguntar pelo apelido. */
    private fun others(n: Int) = (1..n).map { i ->
        Tx(100L + i, TxType.EXPENSE, 1000L + i, LocalDate.of(2026, 11, 1 + i % 19), "Mercado $i", accountId = 1)
    }

    @Test fun abrirContasFixasNaoVaiAoCofreNaLinhaPrincipal() {
        // Os dados de exemplo, os mesmos das imagens: 7 contas fixas e os lançamentos de um ano.
        val c = AppContainer(ctx)
        val day = LocalDate.now()
        runBlocking { seed(c, day) }
        waitData("os dados de exemplo chegarem") { (c.repo.snapshot.value?.txs?.size ?: 0) >= 50 }
        onMain.set(0); offMain.set(0)

        rule.setContent { Wrap(c, null) { PlanScreen(1) } }
        rule.waitForIdle()
        // A tela abre na hora: o mês no topo já está lá, sem esperar a procura.
        assertTrue("a tela de Contas fixas não abriu", shows(Dates.monthYear(YearMonth.from(day), day)))
        // Nenhuma ida ao cofre durante o desenho (antes: 74 idas na linha principal a cada abertura).
        assertEquals("idas ao cofre na linha principal ao abrir Contas fixas", 0, onMain.get())
        // A procura continua indo ao cofre, só que por trás; e nem depois dela a linha principal vai.
        waitFor("a procura terminar por trás") { offMain.get() > 0 }
        rule.waitForIdle()
        assertEquals("idas ao cofre na linha principal depois da procura", 0, onMain.get())
    }

    @Test fun oCartaoDasSugestoesApareceQuandoAContaTermina() {
        val c = withBill(likely(), *others(30).toTypedArray())
        rule.setContent { Wrap(c, today) { PlanScreen(1) } }
        val card = Res.p(R.plurals.cfx_card_title, 1, 1)
        waitFor("o cartão das sugestões aparecer") { shows(card) }
        assertEquals("idas ao cofre na linha principal", 0, onMain.get())
        // No máximo uma ida ao cofre por descrição, mesmo que a lista seja refeita (31 lançamentos).
        assertTrue("o cofre foi chamado ${offMain.get()} vezes", offMain.get() in 1..31)
    }

    @Test fun voltarAContasFixasMostraOCartaoNaHora() {
        val c = withBill(likely(), *others(5).toTypedArray())
        val visible = mutableStateOf(true)
        rule.setContent { Wrap(c, today) { if (visible.value) PlanScreen(1) } }
        val card = Res.p(R.plurals.cfx_card_title, 1, 1)
        waitFor("o cartão das sugestões aparecer") { shows(card) }
        rule.runOnIdle { visible.value = false }
        rule.waitForIdle()
        assertFalse(shows(card))
        onMain.set(0); offMain.set(0)
        // De volta à aba com os mesmos dados: a última procura está na memória, então o cartão vem no primeiro quadro (sem
        // aparecer um instante depois e empurrar a tela) e nada vai ao cofre. Com o relógio parado, a conferência vê
        // exatamente o primeiro quadro.
        rule.mainClock.autoAdvance = false
        rule.runOnUiThread { visible.value = true; androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications() }
        rule.mainClock.advanceTimeByFrame()
        assertTrue("o cartão já no primeiro quadro", shows(card))
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertEquals("idas ao cofre na volta a Contas fixas", 0, onMain.get() + offMain.get())
    }

    @Test fun nasImagensOCartaoJaVemNoPrimeiroQuadro() {
        // Os testes de imagem ligam o modo "na hora" (como o motor): o cartão precisa estar já no primeiro quadro.
        val c = withBill(likely(), *others(5).toTypedArray())
        EngineRunner.inline = true
        rule.mainClock.autoAdvance = false
        rule.setContent { Wrap(c, today) { PlanScreen(1) } }
        assertTrue("o cartão no primeiro quadro", shows(Res.p(R.plurals.cfx_card_title, 1, 1)))
        rule.mainClock.autoAdvance = true
    }

    @Test fun contaFixaCriadaAgoraPerguntaPelosPagamentosDepoisDaConta() {
        // RF-CFX-08: a conta fixa acabou de ser salva; a pergunta espera a procura (que agora roda por trás) e não se perde.
        val c = withBill(likely(), *others(5).toTypedArray())
        c.billReview.value = netflix.id
        rule.setContent { Wrap(c, today) { PlanScreen(1) } }
        waitFor("a folha \"É o pagamento?\" abrir") { shows(Res.s(R.string.cfx_sheet_title)) }
        assertNull("o pedido de conferir foi atendido", c.billReview.value)
        assertEquals(0, onMain.get())
    }

    @Test fun oQueAPessoaResolveNaFolhaSaiNaHora() {
        val c = withBill(likely(), *others(5).toTypedArray())
        rule.setContent { Wrap(c, today) { PlanScreen(1) } }
        waitFor("o cartão das sugestões aparecer") { shows(Res.p(R.plurals.cfx_card_title, 1, 1)) }
        rule.onNodeWithText(Res.s(R.string.cfx_card_button)).performClick()
        waitFor("a folha abrir") { shows(Res.s(R.string.cfx_sheet_title)) }
        rule.onNodeWithText(Res.s(R.string.cfx_yes)).performClick()
        // Ligado: a sugestão sai e, sem mais nenhuma, a folha fecha (como quando a conta era feita durante o desenho).
        waitFor("a folha fechar depois de \"É este\"") { !shows(Res.s(R.string.cfx_sheet_title)) }
        assertEquals(netflix.id, c.repo.snapshot.value!!.txs.single { it.id == 10L }.billId)
        assertEquals(0, onMain.get())
    }

    @Test fun jaPagueiPerguntaPeloCandidatoAntesDeLancar() {
        // "Já paguei" com um lançamento que parece o pagamento: o Cryo pergunta antes (nunca lança um segundo pagamento).
        val c = withBill(likely(), *others(5).toTypedArray())
        rule.setContent { Wrap(c, today) { PlanScreen(1) } }
        waitFor("o cartão das sugestões aparecer") { shows(Res.p(R.plurals.cfx_card_title, 1, 1)) }
        rule.onNodeWithText(Res.s(R.string.debt_paguei)).performClick()
        waitFor("a folha \"É o pagamento?\" abrir") { shows(Res.s(R.string.cfx_sheet_title)) }
        assertTrue("a outra opção (pagar por fora do que foi achado)", shows(Res.s(R.string.cfx_other)))
        assertEquals(0, onMain.get())
    }

    @Test fun cadaDescricaoVaiAoCofreUmaVezSo() {
        val c = AppContainer(ctx, sandbox = true)
        runBlocking { c.repo.eraseAll() }
        c.engineStore.clear()
        offMain.set(0); onMain.set(0)
        val descriptions = List(10) { i -> listOf("NETFLIX.COM", "DEB AUT CIA ENERG", "Mercado da esquina")[i % 3] }
        descriptions.forEach { c.engineStore.billAlias(it) }
        assertEquals("três descrições diferentes, três idas ao cofre", 3, onMain.get() + offMain.get())
        descriptions.forEach { c.engineStore.billAlias(it) }
        c.engineStore.learnBill("DEB AUT CIA ENERG", 2)
        assertEquals("a segunda vez (e o aprender) não voltam ao cofre", 3, onMain.get() + offMain.get())
        // A lembrança é só da memória: outro EngineStore (o app aberto de novo) lê o mesmo apelido, com o mesmo código.
        val again = EngineStore(ctx, true, Vault(ctx, "cryo-teste"))
        assertEquals(2L, again.billAlias("DEB AUT CIA ENERG"))
        // "Apagar todos os dados" esquece também a lembrança.
        c.engineStore.clear()
        assertNull(c.engineStore.billAlias("DEB AUT CIA ENERG"))
        assertEquals("o outro EngineStore e o apagar tudo foram ao cofre de novo, uma vez cada", 5, onMain.get() + offMain.get())
    }

    @Test fun oCodigoDoCofreContinuaOMesmo() {
        // Os apelidos e as recorrências já guardados são HMACs: o Mac reaproveitado precisa dar exatamente o código de antes.
        val v = Vault(ctx, "cryo-teste")
        val first = v.hmac("contafixa:netflix com")
        v.hmac("recorrencia:aluguel")
        assertEquals("o mesmo texto, o mesmo código, com o Mac reaproveitado", first, v.hmac("contafixa:netflix com"))
        assertEquals("e num cofre aberto de novo", first, Vault(ctx, "cryo-teste").hmac("contafixa:netflix com"))
        // A conta de sempre (HMAC-SHA256 com a chave da área privada, que o Robolectric usa no lugar do Keystore).
        val raw = ctx.getSharedPreferences("cryo_vault", android.content.Context.MODE_PRIVATE).getString("cryo-teste.hmac", null)!!
        val mac = Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec(Base64.decode(raw, Base64.NO_WRAP), "HmacSHA256")) }
        val expected = mac.doFinal("contafixa:netflix com".toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
        assertEquals(expected, first)
    }
}
