// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.PurchaseSim
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SimPurchase
import io.github.h3yk0.cryo.domain.SimResult
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.predict.MonthEnds
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.CryoRoot
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalFixedToday
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.SimulateScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/**
 * RF-SIM-01..04 (1.9, LA10): simular compras. A resposta na hora, com as mesmas contas do app (o que a tela diz é o que a
 * regra `PurchaseSim` calcula); nada gravado enquanto a pessoa simula; "Lançar" e "Virar conta fixa" abrem o formulário
 * já preenchido e só o "Salvar" de lá grava; os dois caminhos de entrada (o atalho do Início e o bloco de Planejar).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class SimulateFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private val day = midMonthDay()
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)

    @Before fun setUp() {
        io.github.h3yk0.cryo.domain.engine.EngineRunner.inline = true
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            c.settings.clear()
            seed(c, day)
        }
        settle()
    }

    /** Espera os dados de exemplo chegarem inteiros à fotografia (ela vem do banco aos poucos). */
    private fun settle() {
        var last = -1
        var since = System.currentTimeMillis()
        rule.waitUntil(15_000) {
            ShadowLooper.idleMainLooper()
            val n = c.repo.snapshot.value?.txs?.size ?: -1
            if (n != last) { last = n; since = System.currentTimeMillis() }
            n > 50 && System.currentTimeMillis() - since > 1_000
        }
    }

    private fun snap(): Snapshot = c.repo.snapshot.value!!
    private fun ledger() = Ledger(snap(), day)
    private fun roxo() = snap().cards.first { it.name == "Roxo" }

    /** O fim deste mês nos dados de exemplo (o número do Início); as compras dos testes são medidas por ele. */
    private fun monthEnd(): Long = MonthEnds.of(ledger()).total.also {
        assertTrue("os dados de exemplo precisam fechar o mês no positivo (fim: $it)", it > 20_000)
    }

    /** Arredonda para baixo, em reais inteiros (as imagens ficam com valores redondos). */
    private fun round(v: Long) = v / 1_000 * 1_000

    /** A tela sozinha, com compras já anotadas (o jeito de começar dos testes e das imagens). */
    private fun show(initial: List<SimPurchase>, content: @Composable () -> Unit = { SimulateScreen(initial) }) {
        rule.setContent { Frame(content) }
        rule.waitForIdle()
    }

    /** O tema, os dados e a navegação em volta da tela (os mesmos em `show` e no teste de girar o celular). */
    @Composable
    private fun Frame(content: @Composable () -> Unit) {
        CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
            val nav = rememberNavController()
            val navigator = remember { Navigator(nav) }
            CompositionLocalProvider(
                LocalContainer provides c, LocalSettings provides settings,
                LocalNav provides navigator, LocalFixedToday provides day,
            ) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { content() }
            }
        }
    }

    /** O app inteiro, aberto na simulação pelo atalho "Simular" do Início. */
    private fun appOnSimulate() {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides settings, LocalFixedToday provides day) {
                    CryoRoot(null)
                }
            }
        }
        rule.waitForIdle()
        waitText("Saldo em contas")
        rule.onNodeWithText(Res.s(R.string.home_shortcut_simulate)).performClick()
        waitText(Res.s(R.string.sim_intro_title))
    }

    private fun waitText(t: String) = rule.waitUntil(15_000) {
        ShadowLooper.idleMainLooper()
        rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    private fun waitGone(t: String) = rule.waitUntil(15_000) {
        ShadowLooper.idleMainLooper()
        rule.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().isEmpty()
    }

    /** Rola a lista que tiver o texto (há mais de uma rolável em algumas telas). */
    private fun scrollTo(text: String) {
        val lists = rule.onAllNodes(hasScrollToNodeAction())
        for (i in 0 until lists.fetchSemanticsNodes().size) {
            runCatching { lists[i].performScrollToNode(hasText(text, substring = true)) }
            if (rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()) return
        }
    }

    /** A frase que a tela tem de mostrar: a mesma regra do cartão da resposta. */
    private fun answer(r: SimResult): String {
        val t = r.tightest!!
        val month = Dates.monthYearInSentence(t.ym, day)
        return when {
            r.fits && t.with == 0L -> Res.s(R.string.sim_fits_zero, month)
            r.fits -> Res.s(R.string.sim_fits, month, Money.format(t.with))
            else -> Res.s(R.string.sim_no_fit, month, Money.format(-t.with))
        }
    }

    private fun counts() = snap().let { it.txs.size to it.bills.size }

    /** A folha "Nova compra": o nome e o valor (em centavos, como o teclado do app). */
    private fun newPurchase(name: String, cents: Long) {
        rule.onNodeWithText(Res.s(R.string.sim_add)).performClick()
        waitText(Res.s(R.string.sim_sheet_new))
        rule.onNode(hasSetTextAction() and hasText(Res.s(R.string.sim_name), substring = true)).performTextInput(name)
        rule.onNode(hasSetTextAction() and hasContentDescription(Res.s(R.string.sim_amount), substring = true))
            .performTextReplacement(cents.toString())
    }

    /* ------------------------------------------------ entrar ------------------------------------------------ */

    /** RF-SIM-04: "Simular" logo depois de "Lançar" no Início; a tela abre vazia, explicando o que faz. */
    @Test fun oAtalhoDoInicioAbreASimulacao() {
        appOnSimulate()
        rule.onNodeWithText(Res.s(R.string.sim_intro), substring = true).assertExists()
        rule.onNodeWithText(Res.s(R.string.sim_add)).assertExists()
    }

    /** RF-SIM-04: em Planejar › Orçamentos, o bloco-botão "Simular uma compra" abre a mesma tela. */
    @Test fun planejarTemOBlocoParaSimular() {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                CompositionLocalProvider(LocalContainer provides c, LocalSettings provides settings, LocalFixedToday provides day) {
                    CryoRoot(null)
                }
            }
        }
        rule.waitForIdle()
        waitText("Saldo em contas")
        rule.onAllNodesWithText(Res.s(R.string.tab_plan))[0].performClick()
        waitText(Res.s(R.string.plan_by_income_title))
        scrollTo(Res.s(R.string.sim_tile_title))
        rule.onNodeWithText(Res.s(R.string.sim_tile_title)).performClick()
        waitText(Res.s(R.string.sim_intro_title))
    }

    /* ------------------------------------------------ a resposta ------------------------------------------------ */

    /** RF-SIM-01 e 02: anotar uma compra pela folha responde na hora, com o número do Início; nada é gravado. */
    @Test fun aCompraAnotadaRespondeNaHoraSemGravarNada() {
        val before = counts()
        appOnSimulate()
        newPurchase("Fone de ouvido", 19_990)
        rule.onNodeWithText(Res.s(R.string.sim_add_this)).performScrollTo().performClick()
        val r = PurchaseSim.run(ledger(), listOf(SimPurchase(1, "Fone de ouvido", 19_990, day.ym(), accountId = 1)), 1L)
        waitText(answer(r))
        rule.onNodeWithText("Fone de ouvido").assertExists()
        // O fim do mês com a compra é o do Início menos o valor dela (à vista, na conta, hoje).
        assertEquals(MonthEnds.of(ledger()).total - 19_990, r.tightest!!.with)
        assertEquals(before, counts())
    }

    /** RF-SIM-01: desligar a compra tira ela da conta; ligar de novo traz a resposta de volta. */
    @Test fun desligarTiraACompraDaConta() {
        val p = SimPurchase(1, "Fone de ouvido", 19_990, day.ym(), accountId = 1)
        show(listOf(p))
        val title = answer(PurchaseSim.run(ledger(), listOf(p), 1L))
        waitText(title)
        val toggle = Res.s(R.string.sim_toggle, "Fone de ouvido")
        rule.onNodeWithContentDescription(toggle).assertIsOn().performClick()
        waitText(Res.s(R.string.sim_all_off))
        rule.onNodeWithContentDescription(toggle).assertIsOff()
        rule.onNodeWithText(Res.s(R.string.insights_como_cheguei_nesse_numero)).assertDoesNotExist()
        rule.onNodeWithContentDescription(toggle).performClick()
        waitText(title)
    }

    /** RF-SIM-02: duas compras que cabem, uma delas parcelada no cartão com o preço à vista (a imagem 159). */
    @Test fun duasComprasQueCabem() {
        val end = monthEnd()
        val headphone = round(end / 6) - 10
        val shoes = round(end * 3 / 2)
        val list = listOf(
            SimPurchase(1, "Fone de ouvido", headphone, day.ym(), accountId = 1, categoryId = snap().categories.first { it.kind == io.github.h3yk0.cryo.data.db.CategoryKind.EXPENSE }.id),
            SimPurchase(2, "Tênis de corrida", shoes, day.ym(), cardId = roxo().id, installments = 6, cashPrice = shoes - 6_000),
        )
        val r = PurchaseSim.run(ledger(), list, 1L)
        assertTrue(r.fits)
        show(list)
        waitText(answer(r))
        rule.onNodeWithText("Tênis de corrida").assertExists()
        captureScreenRoboImage("screenshots/159_simular_cabe.png")
        // O porquê, fechado até a pessoa tocar: o fim de cada mês com e sem as compras e quanto o parcelado custa a mais.
        scrollTo(Res.s(R.string.insights_como_cheguei_nesse_numero))
        rule.onNodeWithText(Res.s(R.string.insights_como_cheguei_nesse_numero)).performClick()
        scrollTo(Res.s(R.string.sim_why_costs))
        rule.onNodeWithText(Res.s(R.string.sim_cost_line, "Tênis de corrida", 6, Money.format(6_000))).assertExists()
        assertTrue(rule.onAllNodesWithText(Res.s(R.string.sim_col_with)).fetchSemanticsNodes().isNotEmpty())
    }

    /**
     * RF-SIM-02: a compra que não cabe diz quanto falta e em que mês, e em quantas parcelas no cartão ela caberia; o porquê
     * mostra o fim do mês sem e com a compra (a imagem 160).
     */
    @Test fun naoCabeDizQuantoFaltaEComoCabe() {
        val end = monthEnd()
        // Um valor que à vista não cabe neste mês, mas cabe parcelado.
        val found = listOf(13, 16, 20, 25, 30).map { f -> round(end * f / 10) }.firstNotNullOfOrNull { a ->
            val p = SimPurchase(1, "Viagem", a, day.ym(), accountId = 1)
            val r = PurchaseSim.run(ledger(), listOf(p), 1L)
            if (!r.fits && r.alternative != null) p to r else null
        }
        assertNotNull("algum valor precisa não caber à vista e caber parcelado", found)
        val (p, r) = found!!
        show(listOf(p))
        waitText(answer(r))
        rule.onNodeWithText(Res.p(R.plurals.sim_alternative, r.alternative!!, r.alternative!!)).assertExists()
        rule.onNodeWithText(Res.s(R.string.insights_como_cheguei_nesse_numero)).performClick()
        waitText(Res.s(R.string.sim_col_without))
        val m = r.months.single()
        rule.onNodeWithText(Money.format(m.without)).assertExists()
        rule.onNodeWithText(Money.format(m.with)).assertExists()
        captureScreenRoboImage("screenshots/160_simular_nao_cabe.png")
    }

    /** A folha de uma compra no cartão em 10x: a fatura em que entra, a parcela e o preço à vista (a imagem 161). */
    @Test fun aFolhaDaCompra() {
        val p = SimPurchase(1, "Geladeira", 300_000, day.ym(), cardId = roxo().id, installments = 10, cashPrice = 270_000)
        show(listOf(p))
        waitText(answer(PurchaseSim.run(ledger(), listOf(p), 1L)))
        rule.onNodeWithText("Geladeira").performClick()
        waitText(Res.s(R.string.sim_sheet_edit))
        rule.onNodeWithText(Res.s(R.string.sim_sheet_hint)).assertExists()
        val card = roxo()
        val inv = io.github.h3yk0.cryo.domain.CardMath.invoiceFor(card, PurchaseSim.dateOf(day, day.ym()))
        val due = io.github.h3yk0.cryo.domain.CardMath.dueDate(card, inv)
        rule.onNodeWithText(
            Res.s(R.string.tx_entra_fatura_vence, Dates.monthInSentence(inv), Dates.short(due), Res.s(R.string.tx_1x, 10, Money.format(30_000))),
        ).assertExists()
        captureScreenRoboImage("screenshots/161_simular_compra.png")
    }

    /**
     * ERR-087: na folha da compra, a forma de pagar sobrevive a girar o celular (e à volta do app que o Android fechou),
     * como o nome, o valor e os outros campos. Antes ela voltava para a conta: o cartão escolhido sumia, e com ele a fatura.
     */
    @Test fun girarOCelularGuardaComoPagar() {
        val p = SimPurchase(1, "Geladeira", 300_000, day.ym(), accountId = 1)
        val restore = StateRestorationTester(rule)
        restore.setContent { Frame { SimulateScreen(listOf(p)) } }
        rule.waitForIdle()
        waitText(answer(PurchaseSim.run(ledger(), listOf(p), 1L)))
        rule.onNodeWithText("Geladeira").performClick()
        waitText(Res.s(R.string.sim_sheet_edit))
        // A linha da fatura só aparece com um cartão escolhido: é ela que mostra a forma de pagar.
        val invoice = Res.s(R.string.tx_entra_fatura_vence, "\u0000", "", "").substringBefore("\u0000")
        assertTrue(rule.onAllNodesWithText(invoice, substring = true).fetchSemanticsNodes().isEmpty())
        rule.onNodeWithText(Res.s(R.string.home_card_title, "Roxo")).performScrollTo().performClick()
        waitText(invoice)

        restore.emulateSavedInstanceStateRestore()
        waitText(Res.s(R.string.sim_sheet_edit))
        waitText(invoice)
    }

    /* ------------------------------------------------ mandar (RF-SIM-03) ------------------------------------------------ */

    /**
     * "Lançar" abre o lançamento já preenchido (o valor, o nome, o cartão e as 10 parcelas); nada é gravado antes do
     * "Salvar" de lá; ao voltar, a compra está desligada aqui (para não contar duas vezes) e marcada como mandada.
     */
    @Test fun lancarAbreOLancamentoPreenchido() {
        val before = counts()
        appOnSimulate()
        newPurchase("Geladeira", 300_000)
        rule.onNodeWithText(Res.s(R.string.home_card_title, "Roxo")).performScrollTo().performClick()
        val more = Res.s(R.string.input_aumentar, Res.s(R.string.tx_parcelas))
        repeat(9) { rule.onNodeWithContentDescription(more).performScrollTo().performClick() }
        rule.onNodeWithText(Res.s(R.string.sim_launch)).performScrollTo().performClick()
        // O formulário de lançamento, preenchido; nada gravado ainda.
        waitText("Geladeira")
        rule.waitUntil(5_000) { rule.onAllNodesWithText(Res.s(R.string.sim_sheet_new)).fetchSemanticsNodes().isEmpty() }
        assertEquals(before, counts())
        rule.onNodeWithText(Res.s(R.string.wallet_salvar)).performClick()
        // De volta à simulação: a compra desligada e marcada.
        waitText(Res.s(R.string.sim_sent_launch))
        waitText(Res.s(R.string.sim_all_off))
        rule.waitUntil(10_000) { snap().txs.count { it.description == "Geladeira" } == 10 }
        val saved = snap().txs.filter { it.description == "Geladeira" }
        assertTrue(saved.all { it.type == TxType.EXPENSE && it.cardId == roxo().id && it.installmentTotal == 10 })
        assertEquals(300_000L, saved.sumOf { it.amount })
        assertEquals(before.second, counts().second)
    }

    /**
     * Carnê na conta não se lança (o formulário só parcela no cartão): a folha explica e "Virar conta fixa" abre a conta
     * fixa já preenchida (o valor de cada parcela, até a última), gravada só no "Salvar".
     */
    @Test fun carneViraContaFixaPreenchida() {
        val before = counts()
        appOnSimulate()
        newPurchase("Curso de inglês", 120_000)
        val more = Res.s(R.string.input_aumentar, Res.s(R.string.sim_parts_account))
        repeat(5) { rule.onNodeWithContentDescription(more).performScrollTo().performClick() }
        rule.onNodeWithText(Res.s(R.string.sim_decided_hint_carne)).performScrollTo().assertExists()
        rule.onNodeWithText(Res.s(R.string.sim_launch)).assertDoesNotExist()
        rule.onNodeWithText(Res.s(R.string.sim_to_bill)).performScrollTo().performClick()
        waitText(Res.s(R.string.plan_nova_conta_fixa))
        waitText("Curso de inglês")
        assertEquals(before, counts())
        // ERR-100: antes do "Salvar", o total e os meses (aqui, o preço inteiro: R$ 1.200,00 divide em 6).
        val seed = Bill(name = "", amount = 20_000, dueDay = day.dayOfMonth, startYm = day.ym().key(), endYm = day.ym().plusMonths(5).key())
        val note = PurchaseSim.billCheckText(PurchaseSim.billCheck(120_000, seed)!!, 120_000, day)
        assertTrue(note, note.endsWith("o preço da compra."))
        rule.onNodeWithText(note).performScrollTo().assertExists()
        rule.onAllNodesWithText(Res.s(R.string.wallet_salvar))[0].performClick()
        waitText(Res.s(R.string.sim_sent_bill))
        rule.waitUntil(10_000) { snap().bills.any { it.name == "Curso de inglês" } }
        val b = snap().bills.single { it.name == "Curso de inglês" }
        assertEquals(20_000L, b.amount)
        assertEquals(day.ym().key(), b.startYm)
        assertEquals(day.ym().plusMonths(5).key(), b.endYm)
        assertEquals(1, b.every)
        assertEquals(1L, b.accountId)
        assertEquals(day.dayOfMonth, b.dueDay)
        assertEquals(before.first, counts().first)
    }

    /**
     * ERR-100 (auditoria do backup 6): R$ 1.200,01 em 6 no carnê. A conta fixa fica com a parcela de sempre (R$ 200,00,
     * ERR-095) e o formulário diz, antes do "Salvar", que ela soma R$ 1.200,00, R$ 0,01 a menos que a compra, e por quê.
     * A frase acompanha o valor que a pessoa digita, e o que ela escolhe é o que fica gravado (PRI-09).
     */
    @Test fun carneComCentavosMostraADiferencaAntesDeSalvar() {
        val before = counts()
        appOnSimulate()
        newPurchase("Curso de inglês", 120_001)
        val more = Res.s(R.string.input_aumentar, Res.s(R.string.sim_parts_account))
        repeat(5) { rule.onNodeWithContentDescription(more).performScrollTo().performClick() }
        rule.onNodeWithText(Res.s(R.string.sim_to_bill)).performScrollTo().performClick()
        waitText(Res.s(R.string.plan_nova_conta_fixa))
        waitText("Curso de inglês")
        val seed = Bill(name = "", amount = 20_000, dueDay = day.dayOfMonth, startYm = day.ym().key(), endYm = day.ym().plusMonths(5).key())
        val less = PurchaseSim.billCheckText(PurchaseSim.billCheck(120_001, seed)!!, 120_001, day)
        assertTrue(less, less.contains("${Money.format(1)} a menos que a compra de ${Money.format(120_001)}"))
        assertTrue(less, less.contains("não se divide em 6 partes iguais"))
        rule.onNodeWithText(less).performScrollTo().assertExists()
        assertEquals("nada gravado antes do Salvar", before, counts())

        // A pessoa põe o centavo: R$ 200,01 por mês passa R$ 0,05 do preço, e a frase diz isso na hora.
        rule.onNode(hasSetTextAction() and hasContentDescription("${Res.s(R.string.amount_label)}:", substring = true))
            .performScrollTo().performTextReplacement("20001")
        val over = PurchaseSim.billCheckText(PurchaseSim.billCheck(120_001, seed.copy(amount = 20_001))!!, 120_001, day)
        assertTrue(over, over.contains("${Money.format(5)} a mais que a compra de ${Money.format(120_001)}"))
        waitText(over)
        assertEquals(before, counts())
        rule.onAllNodesWithText(Res.s(R.string.wallet_salvar))[0].performClick()
        rule.waitUntil(10_000) { snap().bills.any { it.name == "Curso de inglês" } }
        val b = snap().bills.single { it.name == "Curso de inglês" }
        assertEquals("o valor que a pessoa escolheu", 20_001L, b.amount)
        assertEquals(day.ym().plusMonths(5).key(), b.endYm)
    }
}
