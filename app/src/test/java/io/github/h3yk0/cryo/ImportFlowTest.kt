// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.hasScrollAction
import androidx.core.app.ActivityOptionsCompat
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.importer.BalanceCheck
import io.github.h3yk0.cryo.importer.ImportPlanner
import io.github.h3yk0.cryo.importer.PdfText
import io.github.h3yk0.cryo.importer.RowFlag
import io.github.h3yk0.cryo.importer.SampleFiles
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.ImportModel
import io.github.h3yk0.cryo.ui.screens.ImportScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
import java.io.File
import java.time.LocalDate

/** A importação de extratos usada como uma pessoa usaria: escolher o arquivo, conferir, ajustar e importar. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class ImportFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private lateinit var vm: ImportModel
    private lateinit var dir: File
    private val today = LocalDate.of(2026, 10, 3)
    private var nubank = 0L
    private var roxo = 0L
    private val settings = AppSettings(onboardingDone = true, dynamicColor = false)

    /** Faz o papel do seletor de arquivos do Android. */
    private var answer: Uri? = null
    private val registry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
            val uri = if (contract is ActivityResultContracts.OpenDocument) answer else null
            dispatchResult(requestCode, if (uri != null) Activity.RESULT_OK else Activity.RESULT_CANCELED, Intent().setData(uri))
        }
    }

    @Before fun setUp() {
        // Os extratos de exemplo só entram no modo de teste: estes testes rodam nele (banco de dados de teste).
        c = AppContainer(ApplicationProvider.getApplicationContext(), sandbox = true)
        runBlocking {
            c.repo.ensureSeeded()
            nubank = c.repo.saveAccount(Account(name = "Nubank", type = AccountType.CHECKING, initialBalance = 123456, color = Palette.pick(2)))
            c.repo.saveAccount(Account(name = "Carteira", type = AccountType.CASH, color = Palette.pick(9), sortOrder = 1))
            roxo = c.repo.saveCard(CreditCard(name = "Roxo", limitAmount = 500000, closingDay = 3, dueDay = 10, color = Palette.pick(2), payAccountId = nubank))
            // Lançada à mão um dia depois da compra do extrato: deve aparecer como "parece repetida".
            c.repo.saveTx(Tx(type = TxType.EXPENSE, amount = 1850, date = today.minusDays(24), description = "Padaria", accountId = nubank))
            c.settings.setDefaultAccount(nubank)
        }
        dir = File(ApplicationProvider.getApplicationContext<android.content.Context>().cacheDir, "import-${System.nanoTime()}")
        TestDocsProvider.install(dir)
        vm = ImportModel(c, today = { today }, pdfPages = { _, pw ->
            pdfText?.let { return@ImportModel listOf(it) }
            if (pw != "1234") throw PdfText.PasswordNeeded()
            listOf("Extrato da conta\n01/10/2026 PADARIA CENTRAL -12,50\n02/10/2026 PIX RECEBIDO ANA 50,00")
        })
        waitFor(10_000) { c.repo.snapshot.value?.accounts?.size == 2 }
    }

    private fun file(s: SampleFiles.Sample): Uri {
        File(dir, s.name).writeBytes(s.bytes)
        return DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "${TestDocsProvider.ROOT}/${s.name}")
    }

    private fun show() {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                val owner = remember { object : ActivityResultRegistryOwner { override val activityResultRegistry = registry } }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides settings, LocalNav provides navigator,
                    LocalActivityResultRegistryOwner provides owner,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { ImportScreen(model = vm) }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun pick(s: SampleFiles.Sample) {
        answer = file(s)
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.step == ImportModel.Step.Review }
        rule.waitForIdle()
    }

    /** Espera algo acontecer, deixando a tela (e o que o ViewModel manda para ela) andar enquanto isso. */
    private fun waitFor(ms: Long, condition: () -> Boolean) = rule.waitUntil(ms) {
        ShadowLooper.idleMainLooper()
        condition()
    }

    /** O texto que o "PDF" do teste devolve (sem ele, vale o PDF com senha de sempre). */
    private var pdfText: String? = null

    /** Um extrato inventado que diz o saldo de antes (R$ 500,00) e o do fim (R$ 566,55). */
    private val pdfComSaldo = """
        01 DE OUTUBRO DE 2026 a 03 DE OUTUBRO DE 2026
        Saldo inicial 500,00
        Total de entradas +90,00
        Total de saídas -23,45
        Saldo final do período 566,55
        Movimentações
        01 OUT 2026 Total de entradas
        Transferência recebida pelo Pix FULANO DE TAL 90,00
        Total de saídas
        Compra no débito MERCEARIA EXEMPLO 23,45
    """.trimIndent()

    private fun pickPdf() {
        answer = file(SampleFiles.Sample("extrato.pdf", "application/pdf", "PDF", "%PDF-1.7 de teste".toByteArray()))
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.step == ImportModel.Step.Review }
    }

    private fun imported() = runBlocking { c.repo.loadOnce().txs.filter { it.importKey != null } }

    private fun exists(text: String) = rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    @Test fun ofxDaContaConfereImportaEReconheceNaSegundaVez() {
        show()
        captureScreenRoboImage("screenshots/37_importar_inicio.png")
        pick(SampleFiles.ofx(today))

        val rows = vm.rows
        assertEquals(13, rows.size)
        assertEquals(nubank, vm.target?.accountId)
        val padaria = rows.single { it.line.description.startsWith("Padaria") }
        assertEquals(RowFlag.LOOKS_DUPLICATE, padaria.flag)
        assertEquals(RowFlag.INVOICE_PAYMENT, rows.single { it.line.description.startsWith("Pagamento") }.flag)
        assertEquals(11, vm.selectedCount)
        assertTrue(exists("Ficaram desmarcadas: 1 parece repetida, 1 pagamento de fatura"))
        captureScreenRoboImage("screenshots/38_importar_conferencia.png")

        rule.onNodeWithText("Importar 11 movimentações").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Done }
        val txs = imported()
        assertEquals(11, txs.size)
        assertTrue(txs.all { it.accountId == nubank && it.cardId == null })
        assertEquals(420000L, txs.single { it.description.startsWith("Salário") }.amount)
        assertTrue(exists("11 movimentações importadas"))
        assertTrue(exists("Saldo no fim do extrato"))
        captureScreenRoboImage("screenshots/43_importar_pronto.png")

        // RF-IMP-24 / ERR-054: o OFX traz o saldo do próprio período; o Cryo deduz quanto havia antes e acerta sozinho
        // o saldo inicial da conta (sem criar lançamento).
        val st = vm.statement!!
        fun conta() = runBlocking { c.repo.loadOnce().accounts.single { it.id == nubank } }
        fun gap() = runBlocking { BalanceCheck.gap(st, c.repo.loadOnce(), nubank, today) }
        val auto = (vm.step as ImportModel.Step.Done).shift
        // O exemplo foi feito para esta conta: o saldo de antes que o OFX deixa deduzir é o mesmo do Cryo, então não
        // há nada a acertar sozinho (o acerto automático com diferença está nos testes do PDF, logo abaixo).
        assertEquals(st.opening!! - 123456L, auto)
        assertEquals(0L, auto)
        assertEquals(123456L, conta().initialBalance)
        assertTrue(exists("Saldo antes do extrato"))
        // Sobra só o que ficou desmarcado e não está no Cryo (o pagamento de fatura): aí é com o botão, um toque.
        val falta = gap()!!
        assertTrue("o exemplo precisa ter diferença para o teste valer", falta != 0L)
        assertTrue(exists("Saldo no Cryo no mesmo dia"))
        rule.onNodeWithText("Acertar o saldo").performScrollTo().performClick()
        waitFor(10_000) { gap() == 0L && (vm.step as ImportModel.Step.Done).shift == auto + falta }
        assertEquals("o acerto não cria movimentação", 11, imported().size)
        waitFor(10_000) { exists("Confere com o banco") }
        captureScreenRoboImage("screenshots/101_importar_saldo_confere.png")
        // "Desfazer o acerto" devolve a conta como estava (o automático e o do botão).
        rule.onNodeWithText("Desfazer o acerto").performScrollTo().performClick()
        waitFor(10_000) { conta().initialBalance == 123456L && (vm.step as ImportModel.Step.Done).shift == 0L }

        // O mesmo arquivo de novo: nada entra em dobro.
        rule.onNodeWithText("Importar outro arquivo").performClick()
        pick(SampleFiles.ofx(today))
        assertEquals(11, vm.rows.count { it.flag == RowFlag.IMPORTED_BEFORE })
        assertEquals(0, vm.selectedCount)
        assertTrue(exists("Marque o que quer importar"))
    }

    /**
     * RF-IMP-24 / ERR-054: o extrato diz quanto havia na conta antes dele; o Cryo passa a partir do mesmo ponto sozinho
     * e o saldo fecha com o banco, sem a pessoa fazer conta. A tela mostra as etapas e o que foi acertado; dá para
     * desfazer só o acerto, e desfazer a importação leva o acerto junto.
     */
    @Test fun pdfComSaldoInicialAcertaOSaldoSozinho() {
        pdfText = pdfComSaldo
        fun conta() = runBlocking { c.repo.loadOnce().accounts.single { it.id == nubank } }
        fun saldo() = runBlocking { Ledger(c.repo.loadOnce(), today).balance(nubank) }
        val inicialAntes = conta().initialBalance
        val saldoAntes = saldo() // o Cryo achava que havia isto na conta; o banco diz R$ 500,00 antes do extrato
        show()
        pickPdf()
        assertEquals(listOf(9000L, -2345L), vm.rows.map { it.signed })
        rule.onNodeWithText("Importar 2 movimentações").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Done }

        val done = vm.step as ImportModel.Step.Done
        assertEquals("o acerto é o que o banco tinha antes menos o que o Cryo tinha", 50000L - saldoAntes, done.shift)
        assertEquals("o saldo do Cryo é o saldo final do extrato", 56655L, saldo())
        assertEquals("nenhum lançamento a mais", 2, imported().size)
        rule.waitForIdle()
        assertTrue(exists("Saldo antes do extrato"))
        assertTrue(exists("Confere com o banco"))
        assertTrue(exists("O Cryo acertou o saldo inicial desta conta"))
        captureScreenRoboImage("screenshots/102_importar_saldo_automatico.png")

        // Desfazer só o acerto: a conta volta ao que era e a diferença aparece com o botão.
        rule.onNodeWithText("Desfazer o acerto").performScrollTo().performClick()
        waitFor(10_000) { conta().initialBalance == inicialAntes }
        waitFor(10_000) { exists("Acertar o saldo") }
        rule.onNodeWithText("Acertar o saldo").performScrollTo().performClick()
        waitFor(10_000) { saldo() == 56655L && (vm.step as ImportModel.Step.Done).shift == 50000L - saldoAntes }

        // Desfazer a importação leva o acerto junto.
        vm.undo()
        waitFor(10_000) { (vm.step as? ImportModel.Step.Done)?.undone == true }
        assertEquals(inicialAntes, conta().initialBalance)
        assertEquals(saldoAntes, saldo())
    }

    /**
     * RF-IMP-24: quem importou numa versão que ainda não lia o saldo não precisa apagar nada: basta abrir o mesmo
     * extrato de novo. Tudo aparece como "já importado" e o Cryo acerta o saldo de partida sozinho, ali mesmo.
     */
    @Test fun reabrirExtratoJaImportadoAcertaOSaldo() {
        pdfText = pdfComSaldo
        fun conta() = runBlocking { c.repo.loadOnce().accounts.single { it.id == nubank } }
        fun saldo() = runBlocking { Ledger(c.repo.loadOnce(), today).balance(nubank) }
        show()
        pickPdf()
        rule.onNodeWithText("Importar 2 movimentações").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Done }
        val shift = (vm.step as ImportModel.Step.Done).shift
        assertTrue(shift != 0L)
        // Como numa versão antiga: as movimentações entraram, mas o saldo inicial ficou como estava.
        runBlocking { c.repo.shiftBalance(nubank, -shift) }
        assertEquals(123456L, conta().initialBalance)

        rule.onNodeWithText("Importar outro arquivo").performScrollTo().performClick()
        rule.waitForIdle()
        pickPdf()
        assertTrue(vm.rows.all { it.flag == RowFlag.IMPORTED_BEFORE })
        waitFor(10_000) { vm.reviewShift == shift }
        assertEquals(123456L + shift, conta().initialBalance)
        assertEquals(56655L, saldo())
        assertEquals("nada entrou em dobro", 2, imported().size)
        rule.waitForIdle()
        assertTrue(exists("O Cryo acertou o saldo inicial desta conta"))
        assertTrue(exists("Confere com o banco"))
        captureScreenRoboImage("screenshots/103_reabrir_extrato_acerta_saldo.png")
        // E dá para desfazer ali mesmo.
        rule.onNodeWithText("Desfazer o acerto").performScrollTo().performClick()
        waitFor(10_000) { conta().initialBalance == 123456L && vm.reviewShift == 0L }
    }

    @Test fun desfazerTiraTudoQueEntrou() {
        show()
        pick(SampleFiles.csvAccount(today))
        assertEquals(13, vm.rows.size)
        rule.onNodeWithText("Importar", substring = true).performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Done }
        assertTrue(imported().isNotEmpty())
        rule.onNodeWithText("Desfazer importação").performScrollTo().performClick()
        waitFor(10_000) { (vm.step as? ImportModel.Step.Done)?.undone == true }
        assertTrue(imported().isEmpty())
        assertTrue(exists("Importação desfeita"))
    }

    /**
     * ERR-093: os lançamentos do extrato e o acerto do saldo entram de uma vez só. Uma falha de verdade do banco no meio
     * (a conta não aceita ser gravada, na hora do acerto) não deixa nada pela metade: nada entra e a pessoa pode tentar
     * de novo sem nada em dobro. O desfazer também tira os dois juntos, ou nenhum.
     */
    @Test fun importacaoEDesfazerGravamTudoOuNada() {
        pdfText = pdfComSaldo
        fun conta() = runBlocking { c.repo.loadOnce().accounts.single { it.id == nubank } }
        val inicialAntes = conta().initialBalance
        val sql = c.db.openHelper.writableDatabase
        fun quebrarAConta() = sql.execSQL("CREATE TRIGGER falha_simulada BEFORE INSERT ON accounts BEGIN SELECT RAISE(ABORT, 'falha simulada'); END")
        fun consertarAConta() = sql.execSQL("DROP TRIGGER falha_simulada")
        show()
        pickPdf()

        quebrarAConta()
        rule.onNodeWithText("Importar 2 movimentações").performClick()
        waitFor(10_000) { !vm.busy }
        assertEquals("o acerto falhou: nenhum lançamento pode ficar", 0, imported().size)
        assertEquals(inicialAntes, conta().initialBalance)
        assertEquals(ImportModel.Step.Review, vm.step)

        consertarAConta()
        rule.onNodeWithText("Importar 2 movimentações").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Done }
        val shift = (vm.step as ImportModel.Step.Done).shift
        assertTrue("o exemplo precisa ter acerto para o teste valer", shift != 0L)
        assertEquals("nada em dobro", 2, imported().size)
        assertEquals(inicialAntes + shift, conta().initialBalance)

        // O desfazer que falha no meio não tira só um pedaço.
        quebrarAConta()
        vm.undo()
        waitFor(10_000) { !vm.busy }
        assertFalse((vm.step as ImportModel.Step.Done).undone)
        assertEquals("o desfazer falhou: os lançamentos continuam", 2, imported().size)
        assertEquals("e o acerto também", inicialAntes + shift, conta().initialBalance)

        consertarAConta()
        vm.undo()
        waitFor(10_000) { (vm.step as? ImportModel.Step.Done)?.undone == true }
        assertEquals(0, imported().size)
        assertEquals(inicialAntes, conta().initialBalance)
    }

    @Test fun faturaDoCartaoViraOsSinaisESeparaPagamentoDeEstorno() {
        show()
        pick(SampleFiles.csvCard(today))
        val t = vm.target!!
        assertEquals(roxo, t.cardId)
        assertTrue(vm.autoInverted)
        val rows = vm.rows
        assertEquals(8, rows.size)
        val pay = rows.single { it.line.description == "Pagamento recebido" }
        assertEquals(RowFlag.CARD_CREDIT, pay.flag)
        assertFalse(pay.selected)
        val refund = rows.single { it.line.description.startsWith("Estorno") }
        assertEquals(TxType.INCOME, refund.type)
        assertTrue(refund.selected)
        assertEquals(TxType.EXPENSE, rows.single { it.line.description == "Spotify" }.type)
        assertTrue(exists("o Cryo já virou os sinais"))
        captureScreenRoboImage("screenshots/39_importar_fatura.png")

        rule.onNodeWithText("Importar 7 movimentações").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Done }
        val txs = imported()
        assertEquals(7, txs.size)
        assertTrue(txs.all { it.cardId == roxo && it.accountId == null && it.invoiceYm == t.invoiceYm })
        assertEquals(TxType.INCOME, txs.single { it.description.startsWith("Estorno") }.type)
    }

    @Test fun pagamentoDeFaturaNaContaViraPagamentoDoCartao() {
        show()
        pick(SampleFiles.ofx(today))
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Pagamento Fatura Cartão"))
        rule.onNodeWithText("Pagamento Fatura Cartão").performClick()
        waitFor(5_000) { exists("É o pagamento de qual cartão?") }
        rule.onNodeWithText("Roxo").performClick()
        rule.waitForIdle()
        captureScreenRoboImage("screenshots/40_importar_linha.png")
        rule.onNodeWithText("Pronto").performScrollTo().performClick()
        waitFor(5_000) { vm.rows.single { it.flag == RowFlag.INVOICE_PAYMENT }.selected }
        assertEquals(12, vm.selectedCount)

        rule.onNodeWithText("Importar 12 movimentações").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Done }
        val payment = imported().single { it.type == TxType.CARD_PAYMENT }
        assertEquals(roxo, payment.cardId)
        assertEquals(nubank, payment.accountId)
        assertEquals(125000L, payment.amount)
        val card = runBlocking { c.repo.loadOnce().cards.single() }
        assertEquals(ImportPlanner.paidInvoice(card, today.minusDays(15)), payment.invoiceYm)
        assertEquals(null, payment.categoryId)
    }

    @Test fun marcarTodasAvisaPagamentoDeFaturaSemCartao() {
        show()
        pick(SampleFiles.ofx(today))
        assertEquals(0, vm.selectedUnpairedPayments)
        rule.onNodeWithContentDescription("Mais opções").performClick()
        rule.onNodeWithText("Marcar todas").performClick()
        waitFor(5_000) { vm.selectedCount == 13 }
        // Sem o cartão escolhido, o pagamento entraria como gasto comum: o Cryo avisa.
        assertEquals(1, vm.selectedUnpairedPayments)
        assertTrue(exists("1 pagamento de fatura marcado vai entrar como gasto comum"))

        // Escolhendo o cartão, ele vira pagamento do cartão e o aviso some.
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Pagamento Fatura Cartão"))
        rule.onNodeWithText("Pagamento Fatura Cartão").performClick()
        waitFor(5_000) { exists("É o pagamento de qual cartão?") }
        rule.onNodeWithText("Roxo").performClick()
        rule.onNodeWithText("Pronto").performScrollTo().performClick()
        waitFor(5_000) { vm.selectedUnpairedPayments == 0 }
        assertEquals(13, vm.selectedCount)
    }

    @Test fun marcarTodasNaFaturaAvisaPagamentoSemConta() {
        show()
        pick(SampleFiles.csvCard(today))
        rule.onNodeWithContentDescription("Mais opções").performClick()
        rule.onNodeWithText("Marcar todas").performClick()
        waitFor(5_000) { vm.selectedUnpairedPayments == 1 }
        assertTrue(exists("1 pagamento da fatura marcado vai entrar como crédito no cartão, sem sair de nenhuma conta"))
    }

    @Test fun colunasQueOCryoNaoEntendeuAPessoaEscolhe() {
        // Nomes de coluna que o Cryo não conhece e um cabeçalho do banco antes da tabela: ele não tem certeza e pergunta.
        val csv = "Banco Exemplo\nExtrato de conta\nPeríodo: 01/09/2026 a 30/09/2026\n\nDia;Histórico;Entrou;Saiu\n" +
            "01/10/2026;PADARIA;;12,50\n02/10/2026;PIX DA ANA;50,00;\n03/10/2026;MERCADO;;80,00\n"
        show()
        answer = file(SampleFiles.Sample("estranho.csv", "text/csv", "CSV", csv.toByteArray()))
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Columns }
        rule.waitForIdle()

        fun chip(text: String, group: Int) = rule.onAllNodes(hasText(text, substring = true) and hasClickAction())[group]
        chip("Dia", 0).performClick()
        chip("Histórico", 1).performClick()
        rule.onNodeWithText("Entradas e saídas").performClick()
        rule.waitForIdle()
        chip("Entrou", 2).performScrollTo().performClick()
        chip("Saiu", 3).performScrollTo().performClick()
        // A prévia ("Como vai ficar") fica depois do Identificador (RF-IMP-26): rolar até ela.
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(Res.s(R.string.import_como_vai_ficar)))
        waitFor(5_000) { exists("Mercado") }
        captureScreenRoboImage("screenshots/41_importar_colunas.png")

        rule.onNodeWithText("Continuar").performClick()
        waitFor(10_000) { vm.step == ImportModel.Step.Review }
        assertEquals(listOf(-1250L, 5000L, -8000L), vm.rows.map { it.signed })
    }

    /**
     * RF-IMP-26 (LA3 da 1.9, ERR-083): "Escolher colunas" mostra o Identificador. A coluna que o Cryo achou vem escolhida e
     * ganha o rótulo no "Começo do arquivo"; "Nenhuma" tira a escolha. Antes ela ficava escondida: a pessoa não via, não
     * trocava nem tirava a coluna.
     */
    @Test fun identificadorAchadoVemEscolhidoEDaParaTirar() {
        // Colunas conhecidas, mas o Cryo não leu nenhuma data ("ontem"): ele pergunta, com o que achou já escolhido.
        val csv = "Data;Valor;Código da transação;Descrição\nontem;12,50;abc-1;Padaria\nontem;30,00;abc-2;Mercado\n"
        show()
        answer = file(SampleFiles.Sample("estranho.csv", "text/csv", "CSV", csv.toByteArray()))
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Columns }
        rule.waitForIdle()
        assertEquals(2, (vm.step as ImportModel.Step.Columns).guess?.id)
        val label = Res.s(R.string.import_identificador)
        fun labels(): Int {
            rule.onNode(hasScrollToIndexAction()).performScrollToIndex(0) // o "Começo do arquivo" fica no alto
            rule.waitForIdle()
            assertTrue(exists(Res.s(R.string.import_comeco_arquivo)))
            return rule.onAllNodesWithText(label).fetchSemanticsNodes().size
        }
        // O rótulo da coluna no "Começo do arquivo" e a coluna escolhida na linha do Identificador (o último grupo).
        assertEquals(1, labels())
        rule.onNodeWithText(Res.s(R.string.import_identificador_opcional)).performScrollTo()
        rule.onAllNodes(hasText("Código da transação", substring = true) and hasClickAction()).onLast().assertIsSelected()
        rule.onNodeWithText(Res.s(R.string.tx_nenhuma)).assertIsNotSelected()
        // "Nenhuma" tira a escolha (e o rótulo).
        rule.onNodeWithText(Res.s(R.string.tx_nenhuma)).performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(Res.s(R.string.tx_nenhuma)).assertIsSelected()
        assertEquals(0, labels())
    }

    @Test fun identificadorEscolhidoPelaPessoaVaiParaAImportacao() {
        // Nomes que o Cryo não conhece: nada vem escolhido no Identificador ("Nenhuma"); a pessoa escolhe a coluna.
        val csv = "Dia;Histórico;Entrou;Saiu;Protocolo\n01/10/2026;PADARIA;;12,50;P-1\n02/10/2026;PIX DA ANA;50,00;;P-2\n"
        show()
        answer = file(SampleFiles.Sample("estranho.csv", "text/csv", "CSV", csv.toByteArray()))
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Columns }
        rule.waitForIdle()
        fun chip(text: String, group: Int) = rule.onAllNodes(hasText(text, substring = true) and hasClickAction())[group]
        chip("Dia", 0).performClick()
        chip("Histórico", 1).performClick()
        rule.onNodeWithText("Entradas e saídas").performClick()
        rule.waitForIdle()
        chip("Entrou", 2).performScrollTo().performClick()
        chip("Saiu", 3).performScrollTo().performClick()
        rule.onNodeWithText(Res.s(R.string.tx_nenhuma)).performScrollTo().assertIsSelected()
        rule.onAllNodes(hasText("Protocolo", substring = true) and hasClickAction()).onLast().performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(Res.s(R.string.tx_nenhuma)).assertIsNotSelected()
        rule.onNodeWithText("Continuar").performClick()
        waitFor(10_000) { vm.step == ImportModel.Step.Review }
        assertEquals(listOf("P-1", "P-2"), vm.statement!!.lines.map { it.id })
    }

    @Test fun pdfComSenhaPedeASenhaAteAcertar() {
        show()
        answer = file(SampleFiles.Sample("extrato.pdf", "application/pdf", "PDF", "%PDF-1.7 de teste".toByteArray()))
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.step is ImportModel.Step.Password }
        rule.onNode(hasSetTextAction()).performTextInput("0000")
        rule.onNodeWithText("Abrir o PDF").performClick()
        waitFor(10_000) { (vm.step as? ImportModel.Step.Password)?.retry == true }
        rule.waitForIdle()
        captureScreenRoboImage("screenshots/42_importar_senha.png")
        rule.onNode(hasSetTextAction()).performTextReplacement("1234")
        rule.onNodeWithText("Abrir o PDF").performClick()
        waitFor(10_000) { vm.step == ImportModel.Step.Review }
        assertEquals(listOf(-1250L, 5000L), vm.rows.map { it.signed })
    }

    @Test fun arquivoQueNaoEExtratoExplicaOQueFazer() {
        c.dev.enabled = true // o relatório da leitura só fica guardado com o modo desenvolvedor ligado
        show()
        answer = file(SampleFiles.Sample("pagina.html", "text/html", "HTML", "<html><body><p>Acesse o internet banking</p></body></html>".toByteArray()))
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.error != null }
        assertTrue(exists("página da internet"))
        assertEquals(ImportModel.Step.Pick, vm.step)
        // O relatório (modo desenvolvedor) guarda o motivo.
        assertNotNull(c.lastImport.value?.message)
        c.dev.enabled = false
    }

    /**
     * RF-IMP-25 (LA6 da 1.9, ERR-082): o CSV de um período sem movimentações (só o nome das colunas, como o do Nubank) não
     * abre mais "Escolher colunas", onde nenhuma escolha dava certo: a mensagem diz o que fazer, na tela de escolher o
     * arquivo. O PDF que diz o mesmo saldo no começo e no fim, sem lançamentos, também.
     */
    @Test fun arquivoSemMovimentacoesExplicaOQueFazer() {
        show()
        answer = file(SampleFiles.Sample("extrato-vazio.csv", "text/csv", "CSV", "Data,Valor,Identificador,Descrição\n".toByteArray()))
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.error != null }
        assertEquals(ImportModel.Step.Pick, vm.step)
        assertEquals(Res.s(R.string.importer_so_nome_colunas), vm.error)
        assertTrue(exists(Res.s(R.string.importer_so_nome_colunas)))

        pdfText = "01 DE OUTUBRO DE 2026 a 03 DE OUTUBRO DE 2026\nSaldo inicial 500,00\nSaldo final do período 500,00\n" +
            "Movimentações\nNão houve movimentações no período."
        answer = file(SampleFiles.Sample("extrato.pdf", "application/pdf", "PDF", "%PDF-1.7 de teste".toByteArray()))
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor(10_000) { vm.error == Res.s(R.string.importer_periodo_sem_movimentacoes) }
        assertEquals(ImportModel.Step.Pick, vm.step)
        waitFor(5_000) { exists(Res.s(R.string.importer_periodo_sem_movimentacoes)) }
    }

    /**
     * RF-DEV-06 (LA5 da 1.9, ERR-084): com o modo desenvolvedor, o relatório de uma leitura que não deu certo leva o começo
     * do arquivo (antes, só o motivo); o botão do relatório aparece na mensagem de erro e em "Escolher colunas".
     */
    @Test fun relatorioDaLeituraQueNaoDeuCertoLevaOComecoDoArquivo() {
        c.dev.enabled = true // o relatório da leitura só existe com o modo desenvolvedor ligado
        try {
            show()
            // O arquivo sem movimentações.
            answer = file(SampleFiles.Sample("extrato-vazio.csv", "text/csv", "CSV", "Data,Valor,Identificador,Descrição\n".toByteArray()))
            rule.onNodeWithText("Escolher arquivo").performClick()
            waitFor(10_000) { vm.error != null && c.lastImport.value?.preview != null }
            val empty = c.lastImport.value!!
            assertEquals(listOf("Data,Valor,Identificador,Descrição"), empty.preview!!.lines)
            assertEquals(listOf("Data", "Valor", "Identificador", "Descrição"), empty.preview!!.columns)
            assertTrue(empty.text(anonymous = true, appVersion = "1.9").contains("1 | Data,Valor,Identificador,Descrição"))
            waitFor(5_000) { exists(Res.s(R.string.import_ver_relatorio_leitura)) }

            // O arquivo que pede as colunas: o relatório leva o começo dele, e o botão aparece em "Escolher colunas".
            val csv = "Banco Exemplo\nDia;Histórico;Entrou;Saiu\n01/10/2026;PIX DA MARIA;;12,50\n"
            answer = file(SampleFiles.Sample("estranho.csv", "text/csv", "CSV", csv.toByteArray()))
            rule.onNodeWithText("Escolher arquivo").performClick()
            waitFor(10_000) { vm.step is ImportModel.Step.Columns && c.lastImport.value?.preview?.totalLines == 3 }
            val anon = c.lastImport.value!!.text(anonymous = true, appVersion = "1.9")
            assertTrue(anon.contains("3 | 99/99/9999;PIX DA XXXXX;;99,99"))
            assertFalse(anon.contains("MARIA"))
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(Res.s(R.string.import_ver_relatorio_leitura)))
            assertTrue(exists(Res.s(R.string.import_ver_relatorio_leitura)))
        } finally {
            c.dev.enabled = false
        }
    }

    @Test fun jsonDeTesteEExemplosSoNoModoDeTeste() {
        show()
        // Com os dados de verdade: o JSON de teste e os extratos de exemplo são recusados, mesmo com o modo desenvolvedor.
        val real = ImportModel(AppContainer(ApplicationProvider.getApplicationContext()), today = { today })
        c.dev.enabled = true
        val json = SampleFiles.json(today)
        real.openBytes(json.name, json.bytes)
        waitFor(10_000) { real.error != null }
        assertTrue(real.error!!.contains("não parece um extrato"))
        val ofx = SampleFiles.ofx(today)
        real.openBytes(ofx.name, ofx.bytes)
        waitFor(10_000) { real.error?.contains("exemplo") == true }
        assertEquals(ImportModel.Step.Pick, real.step)

        // No modo de teste, os dois entram.
        vm.openBytes(json.name, json.bytes)
        waitFor(10_000) { vm.step == ImportModel.Step.Review }
        assertEquals(13, vm.rows.size)
        c.dev.enabled = false
    }
}
