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
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.app.ActivityOptionsCompat
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.Vault
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.importer.OwnTransfers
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
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.time.LocalDate

/**
 * RF-IMP-27 (LA15 da 1.9): a transferência entre as contas da pessoa, de ponta a ponta na importação. A pergunta na
 * linha, o "Sim" que vira transferência (com a conta escolhida na folha), o "Não" que fica guardado, a resposta que vale
 * no próximo extrato, o extrato da outra conta que mostra que já está no Cryo e o lançamento que já estava lá virando a
 * transferência (com o desfazer). Só HMAC guardado (RF-SEG-02). Extratos inventados (PRC-06).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class OwnTransferFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private lateinit var c: AppContainer
    private lateinit var vm: ImportModel
    private lateinit var dir: File
    private val today = LocalDate.of(2026, 11, 26)
    private val day = LocalDate.of(2026, 11, 10)
    private var nubank = 0L
    private var itau = 0L
    private val settings = AppSettings(onboardingDone = true, dynamicColor = false)
    private val pix = "PIX ENVIADO HANRY FRANCO CPF 123.456.789-09"

    /** Faz o papel do seletor de arquivos do Android. */
    private var answer: Uri? = null
    private val registry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
            val uri = if (contract is ActivityResultContracts.OpenDocument) answer else null
            dispatchResult(requestCode, if (uri != null) Activity.RESULT_OK else Activity.RESULT_CANCELED, Intent().setData(uri))
        }
    }

    @Before fun setUp() {
        c = AppContainer(app, sandbox = true)
        runBlocking {
            c.repo.eraseAll()
            c.repo.ensureSeeded()
            nubank = c.repo.saveAccount(Account(name = "Nubank", type = AccountType.CHECKING, color = Palette.pick(2)))
            itau = c.repo.saveAccount(Account(name = "Itaú", type = AccountType.CHECKING, color = Palette.pick(5), sortOrder = 1))
            c.settings.setDefaultAccount(nubank)
            c.settings.setName("Hanry Franco")
        }
        c.engineStore.clear()
        dir = File(app.cacheDir, "own-${System.nanoTime()}")
        TestDocsProvider.install(dir)
        vm = ImportModel(c, today = { today })
        waitFor { c.repo.snapshot.value?.accounts?.size == 2 }
    }

    // Os ajustes (DataStore) não zeram entre os testes: o nome do Perfil não pode vazar para os outros.
    @After fun tearDown() {
        runBlocking { c.settings.setName("") }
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

    private fun waitFor(ms: Long = 10_000, condition: () -> Boolean) = rule.waitUntil(ms) {
        ShadowLooper.idleMainLooper()
        condition()
    }

    private fun exists(text: String) = rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    /** Uma linha do OFX inventado: o identificador, o dia de novembro, o valor ("-500.00") e a descrição. */
    private fun ln(id: String, day: Int, amount: String, desc: String) =
        "<STMTTRN><TRNTYPE>${if (amount.startsWith("-")) "DEBIT" else "CREDIT"}<DTPOSTED>202611%02d<TRNAMT>$amount<FITID>$id<MEMO>$desc</STMTTRN>".format(day)

    /** Escolhe um extrato OFX inventado com estas linhas e espera a conferência. */
    private fun pick(name: String, vararg lines: String) {
        val ofx = """
            OFXHEADER:100
            DATA:OFXSGML
            VERSION:102
            ENCODING:USASCII
            CHARSET:1252

            <OFX>
            <BANKMSGSRSV1><STMTTRNRS><TRNUID>1<STATUS><CODE>0<SEVERITY>INFO</STATUS>
            <STMTRS><CURDEF>BRL<BANKACCTFROM><BANKID>0001<ACCTID>12345-6<ACCTTYPE>CHECKING</BANKACCTFROM>
            <BANKTRANLIST><DTSTART>20261101<DTEND>20261126
            ${lines.joinToString("\n")}
            </BANKTRANLIST>
            </STMTRS></STMTTRNRS></BANKMSGSRSV1></OFX>
        """.trimIndent()
        File(dir, name).writeBytes(ofx.toByteArray())
        answer = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "${TestDocsProvider.ROOT}/$name")
        if (vm.step is ImportModel.Step.Done) {
            rule.onNodeWithText(Res.s(R.string.import_importar_outro_arquivo)).performScrollTo().performClick()
            rule.waitForIdle()
        }
        rule.onNodeWithText("Escolher arquivo").performClick()
        waitFor { vm.step == ImportModel.Step.Review && !vm.planning }
        rule.waitForIdle()
    }

    private fun importNow() {
        rule.onNodeWithText(Res.p(R.plurals.import_button, vm.selectedCount, vm.selectedCount)).performClick()
        waitFor { vm.step is ImportModel.Step.Done }
        rule.waitForIdle()
    }

    private fun txs() = runBlocking { c.repo.loadOnce().txs }

    /** A linha que começa assim (o leitor arruma as maiúsculas da descrição: "Pix Enviado Hanry Franco"). */
    private fun rowOf(start: String) = vm.rows.single { it.line.description.startsWith(start, ignoreCase = true) }

    /** Escolhe a conta na folha da linha e confirma. */
    private fun chooseInSheet(name: String) {
        waitFor { exists(Res.s(R.string.import_own_which)) }
        rule.onAllNodes(hasText(name) and hasClickAction()).onLast().performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(Res.s(R.string.import_pronto)).performScrollTo().performClick()
        rule.waitForIdle()
    }

    /**
     * A pergunta aparece na linha; o "Sim" sem conta sugerida abre a folha para escolher; a linha entra como
     * transferência (sem categoria, fora dos gastos); fica só o HMAC da descrição e do documento; e no próximo extrato a
     * mesma descrição entra sozinha, enquanto o documento confirmado traz a pergunta numa descrição nova.
     */
    @Test fun perguntaNaLinhaESimViraTransferencia() {
        show()
        pick("nubank.ofx", ln("N1", 10, "-500.00", pix), ln("N2", 11, "-12.50", "PADARIA CENTRAL"))
        val row = rowOf("PIX ENVIADO")
        assertTrue(row.asksOwn)
        assertEquals(1, vm.ownQuestions)
        assertTrue(exists(Res.s(R.string.import_own_banner)))
        assertTrue(exists(Res.s(R.string.import_own_ask_to_any)))
        captureScreenRoboImage("screenshots/149_importar_transferencia_pergunta.png")

        rule.onNodeWithText(Res.s(R.string.import_own_yes)).performClick()
        waitFor { exists(Res.s(R.string.import_own_which)) }
        // PRI-05: a folha diz por que o Cryo achou que é transferência.
        assertTrue(exists(Res.s(R.string.import_own_sig_name)))
        rule.onAllNodes(hasText("Itaú") and hasClickAction()).onLast().performScrollTo().performClick()
        rule.waitForIdle()
        captureScreenRoboImage("screenshots/150_importar_transferencia_conta.png")
        rule.onNodeWithText(Res.s(R.string.import_pronto)).performScrollTo().performClick()
        waitFor { vm.rows.single { it.index == row.index }.isOwnTransfer }
        assertEquals(itau, vm.rows.single { it.index == row.index }.ownTo)
        assertEquals(0, vm.ownQuestions)
        assertTrue(exists(Res.s(R.string.import_own_to, "Itaú")))

        importNow()
        val t = txs().single { it.importKey?.endsWith("N1") == true }
        assertEquals(TxType.TRANSFER, t.type)
        assertEquals(nubank, t.accountId)
        assertEquals(itau, t.toAccountId)
        assertNull("transferência não tem categoria", t.categoryId)
        assertEquals(50000L, t.amount)
        assertEquals(TxType.EXPENSE, txs().single { it.importKey?.endsWith("N2") == true }.type)

        // RF-SEG-02: guardado só o HMAC da descrição e do documento; nada do nome nem do CPF em texto.
        val prefs = app.getSharedPreferences("cryo_engine_teste", 0).all
        val dump = prefs.toString()
        assertFalse(dump, dump.contains("hanry", ignoreCase = true) || dump.contains("franco", ignoreCase = true))
        assertFalse(dump, dump.contains("12345678909") || dump.contains("123.456"))
        assertEquals(1, (prefs["own_docs"] as Set<*>).size)
        assertEquals(itau, c.engineStore.ownAlias(pix))
        assertTrue(c.engineStore.isMyDocument("12345678909"))

        // O próximo extrato: a mesma descrição entra sozinha; o documento confirmado, numa descrição nova, pergunta.
        pick("nubank-2.ofx", ln("N3", 24, "-300.00", pix), ln("N4", 25, "-80.00", "TED ENVIADA 123.456.789-09"))
        val again = rowOf("PIX ENVIADO")
        assertTrue(again.isOwnTransfer)
        assertFalse(again.asksOwn)
        assertEquals(itau, again.ownTo)
        assertTrue(rowOf("TED").asksOwn)
        assertEquals(1, vm.ownQuestions)
    }

    /**
     * ERR-093: aprender a resposta (o HMAC passa pelo cofre do Android) vem depois de gravar. Se o cofre falha nessa
     * hora, a importação continua gravada e a tela diz isso, com o desfazer. Antes ela dizia "não consegui importar nada"
     * e um segundo toque em "Importar" punha tudo em dobro.
     */
    @Test fun falhaAoAprenderNaoEscondeAImportacao() {
        show()
        pick("nubank.ofx", ln("N1", 10, "-500.00", pix), ln("N2", 11, "-12.50", "PADARIA CENTRAL"))
        rule.onNodeWithText(Res.s(R.string.import_own_yes)).performClick()
        chooseInSheet("Itaú")
        waitFor { rowOf("PIX ENVIADO").isOwnTransfer }
        val count = txs().size
        Vault.onHmac = { throw IllegalStateException("cofre fora do ar") }
        try {
            rule.onNodeWithText(Res.p(R.plurals.import_button, 2, 2)).performClick()
            waitFor { !vm.busy }
        } finally {
            Vault.onHmac = null
        }
        assertTrue("a importação gravada aparece como feita", vm.step is ImportModel.Step.Done)
        assertEquals(count + 2, txs().size)
        rule.waitForIdle()
        assertTrue(exists("2 movimentações importadas"))
        rule.onNodeWithText("Desfazer importação").performScrollTo().performClick()
        waitFor { (vm.step as? ImportModel.Step.Done)?.undone == true }
        assertEquals(count, txs().size)
    }

    /** "Não": a linha entra como antes, a resposta fica guardada (só o HMAC) e a pergunta não volta no próximo extrato. */
    @Test fun naoFicaGuardadoEAPerguntaNaoVolta() {
        show()
        pick("nubank.ofx", ln("N1", 10, "-500.00", "PIX ENVIADO HANRY FRANCO"))
        assertTrue(vm.rows.single().asksOwn)
        rule.onNodeWithText(Res.s(R.string.import_own_no)).performClick()
        waitFor { !vm.rows.single().asksOwn }
        assertFalse(vm.rows.single().isOwnTransfer)
        assertTrue(vm.rows.single().selected)
        importNow()
        assertEquals(TxType.EXPENSE, txs().single { it.importKey?.endsWith("N1") == true }.type)
        assertEquals(OwnTransfers.NOT_OWN, c.engineStore.ownAlias("PIX ENVIADO HANRY FRANCO"))

        pick("nubank-2.ofx", ln("N5", 24, "-200.00", "PIX ENVIADO HANRY FRANCO"))
        assertNull(vm.rows.single().own)
        assertEquals(0, vm.ownQuestions)
        assertFalse(exists(Res.s(R.string.import_own_banner)))
    }

    /**
     * O extrato da outra conta, depois: a entrada que é a mesma transferência aparece como "Já está no Cryo:
     * transferência de Nubank para Itaú" e fica desmarcada (o dinheiro não entra de novo como renda).
     */
    @Test fun oExtratoDaOutraContaMostraQueJaEstaNoCryo() {
        runBlocking {
            c.repo.saveTx(Tx(type = TxType.TRANSFER, amount = 50000, date = day, description = pix, accountId = nubank, toAccountId = itau, importKey = "a$nubank|ofx.id:N1"))
            c.settings.setDefaultAccount(itau)
        }
        waitFor { c.repo.snapshot.value?.txs?.any { it.type == TxType.TRANSFER } == true }
        show()
        pick("itau.ofx", ln("I1", 10, "500.00", "PIX RECEBIDO HANRY FRANCO"), ln("I2", 12, "-40.00", "FARMACIA"))
        assertEquals(itau, vm.target?.accountId)
        val row = rowOf("PIX")
        assertEquals(RowFlag.LOOKS_DUPLICATE, row.flag)
        assertEquals(TxType.TRANSFER, row.match?.type)
        assertFalse(row.selected)
        assertNull("já está no Cryo: sem pergunta", row.own)
        assertTrue(exists(Res.s(R.string.import_ja_esta_transferencia, "Nubank", "Itaú")))
    }

    /**
     * O outro lado já estava no Cryo como renda comum (o extrato do Itaú veio antes, sem a pergunta): ao dizer que a saída
     * do Nubank foi para o Itaú, aquele lançamento vira a transferência, sem criar outro; o desfazer o devolve como era.
     */
    @Test fun oLancamentoQueJaEstavaViraATransferenciaEDesfazerDevolve() {
        val salario = runBlocking { c.repo.loadOnce().categories.first { it.kind == CategoryKind.INCOME } }
        val before = Tx(
            type = TxType.INCOME, amount = 50000, date = day.plusDays(1), description = "PIX RECEBIDO HANRY",
            accountId = itau, categoryId = salario.id, importKey = "a$itau|ofx.id:I1",
        )
        val id = runBlocking { c.repo.saveTx(before) }
        waitFor { c.repo.snapshot.value?.txs?.any { it.id == id } == true }
        show()
        pick("nubank.ofx", ln("N1", 10, "-500.00", "PIX ENVIADO HANRY FRANCO"), ln("N2", 11, "-12.50", "PADARIA CENTRAL"))
        rule.onNodeWithText(Res.s(R.string.import_own_yes)).performClick()
        chooseInSheet("Itaú")
        val row = rowOf("PIX")
        assertEquals(id, row.ownOther?.id)
        assertTrue(exists(Res.s(R.string.import_own_other, Dates.short(day.plusDays(1)))))

        val count = txs().size
        importNow()
        assertEquals("o lançamento que já estava vira a transferência; só a padaria é nova", count + 1, txs().size)
        val converted = txs().single { it.id == id }
        assertEquals(TxType.TRANSFER, converted.type)
        assertEquals(nubank, converted.accountId)
        assertEquals(itau, converted.toAccountId)
        assertNull(converted.categoryId)
        assertTrue("nada novo com a chave da linha do Nubank", txs().none { it.importKey?.endsWith("N1") == true })
        assertTrue(exists("2 movimentações importadas"))

        rule.onNodeWithText("Desfazer importação").performScrollTo().performClick()
        waitFor { (vm.step as? ImportModel.Step.Done)?.undone == true }
        assertEquals(count, txs().size)
        val back = txs().single { it.id == id }
        assertEquals(before.copy(id = id, createdAt = back.createdAt), back)
    }
}
