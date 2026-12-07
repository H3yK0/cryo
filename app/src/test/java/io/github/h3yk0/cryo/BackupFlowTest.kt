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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.core.app.ActivityOptionsCompat
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.h3yk0.cryo.data.AppSettings
import io.github.h3yk0.cryo.data.AutoBackupRunner
import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.data.BackupCrypto
import io.github.h3yk0.cryo.data.BackupErrors
import io.github.h3yk0.cryo.data.BackupPolicy
import io.github.h3yk0.cryo.data.BackupStatus
import io.github.h3yk0.cryo.data.BackupStorage
import io.github.h3yk0.cryo.data.BackupTarget
import io.github.h3yk0.cryo.data.SafBackupStorage
import io.github.h3yk0.cryo.data.ThemeMode
import io.github.h3yk0.cryo.data.Vault
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Navigator
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.screens.AutoBackupScreen
import io.github.h3yk0.cryo.ui.screens.SettingsScreen
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import kotlinx.coroutines.launch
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
import java.io.File
import java.io.IOException
import java.time.LocalDate

/** O backup automático usado como uma pessoa usaria: escolher a pasta, escolher a nuvem, restaurar ou desistir. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = TestApp::class, qualifiers = "+w393dp-h852dp-xxhdpi")
class BackupFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var c: AppContainer
    private lateinit var dir: File
    private val settings = AppSettings(onboardingDone = true, defaultAccountId = 1, dynamicColor = false)
    private val tree get() = DocumentsContract.buildTreeDocumentUri(TestDocsProvider.AUTHORITY, TestDocsProvider.ROOT)
    private fun doc(name: String) = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "${TestDocsProvider.ROOT}/$name")

    /** Faz o papel do seletor de arquivos do Android: devolve o lugar que a pessoa "escolheu". */
    private var answerFolder: Uri? = null
    private var answerFile: Uri? = null
    private val registry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
            val uri = when (contract) {
                is ActivityResultContracts.OpenDocumentTree -> answerFolder
                is ActivityResultContracts.CreateDocument -> answerFile
                else -> null
            }
            dispatchResult(requestCode, if (uri != null) Activity.RESULT_OK else Activity.RESULT_CANCELED, Intent().setData(uri))
        }
    }

    @Before fun setUp() {
        c = AppContainer(ApplicationProvider.getApplicationContext())
        runBlocking {
            seed(c, LocalDate.now())
            c.autoBackup.clear()
        }
        dir = File(ApplicationProvider.getApplicationContext<android.content.Context>().cacheDir, "flow-${System.nanoTime()}")
        TestDocsProvider.install(dir)
        c.backupRecovery.all().forEach { c.backupRecovery.remove(it) }
        rule.waitUntil(10_000) { (c.repo.snapshot.value?.txs?.size ?: 0) > 50 }
    }

    private fun show(screen: @Composable () -> Unit = { AutoBackupScreen() }) {
        rule.setContent {
            CryoTheme(mode = ThemeMode.LIGHT, dynamicColor = false) {
                val nav = rememberNavController()
                val navigator = remember { Navigator(nav) }
                val owner = remember { object : ActivityResultRegistryOwner { override val activityResultRegistry = registry } }
                CompositionLocalProvider(
                    LocalContainer provides c, LocalSettings provides settings, LocalNav provides navigator,
                    LocalActivityResultRegistryOwner provides owner,
                ) {
                    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) { screen() }
                }
            }
        }
        rule.waitForIdle()
    }

    private fun current() = runBlocking { c.autoBackup.current() }
    private fun txCount() = runBlocking { c.repo.loadOnce().txs.size }

    @Test fun escolherPastaVaziaJaFazOPrimeiroBackup() {
        show()
        answerFolder = tree
        rule.onNodeWithText("Escolher pasta").performScrollTo().performClick()
        rule.waitUntil(10_000) { current().folder.lastAt != null }

        val st = current()
        assertTrue(st.enabled)
        assertEquals(1, dir.list()!!.count(BackupPolicy::isCopy))
        val copy = dir.listFiles()!!.first { BackupPolicy.isCopy(it.name) }
        assertEquals(txCount(), Backup.import(copy.readText()).snapshot.txs.size)
        rule.waitUntil(5_000) { rule.onAllNodesWithTextExists("Último backup: hoje") }
        captureScreenRoboImage("screenshots/34_fluxo_pasta_escolhida.png")
    }

    @Test fun celularNovoRestauraDaNuvem() {
        // o arquivo na nuvem tem tudo do celular antigo
        val full = txCount()
        File(dir, "cryo-backup.json").writeText(runBlocking { Backup.export(c.repo.loadOnce()) })
        // celular novo: só a conta criada no início
        runBlocking {
            c.repo.eraseAll()
            c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
        }
        show()
        answerFile = doc("cryo-backup.json")
        rule.onNodeWithText("Escolher na nuvem").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTextExists("Já existe um backup aqui") }
        captureScreenRoboImage("screenshots/35_fluxo_backup_encontrado.png")
        assertFalse(current().cloud.isSet) // nada muda até a pessoa decidir

        rule.onNodeWithText("Restaurar este backup").performClick()
        rule.waitUntil(15_000) { current().cloud.lastAt != null }
        assertEquals(full, txCount())
        assertEquals(full, Backup.import(File(dir, "cryo-backup.json").readText()).snapshot.txs.size)
        assertTrue(current().enabled)
    }

    @Test fun desistirNaoMudaNada() {
        File(dir, "cryo-backup.json").writeText(runBlocking { Backup.export(c.repo.loadOnce()) })
        val before = File(dir, "cryo-backup.json").readText()
        runBlocking {
            c.repo.eraseAll()
            c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
        }
        show()
        answerFile = doc("cryo-backup.json")
        rule.onNodeWithText("Escolher na nuvem").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTextExists("Já existe um backup aqui") }
        rule.onNodeWithText("Cancelar").performClick()
        rule.waitForIdle()

        assertFalse(current().cloud.isSet)
        assertEquals(0, txCount())
        assertEquals(before, File(dir, "cryo-backup.json").readText()) // o backup bom continua lá
    }

    @Test fun substituirPeloCelularQuandoAPessoaQuer() {
        File(dir, "cryo-backup.json").writeText(runBlocking { Backup.export(c.repo.loadOnce()) })
        runBlocking {
            c.repo.eraseAll()
            c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
        }
        show()
        answerFile = doc("cryo-backup.json")
        rule.onNodeWithText("Escolher na nuvem").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTextExists("Já existe um backup aqui") }
        rule.onNodeWithText("Substituir pelos dados deste celular").performClick()
        rule.waitUntil(10_000) { current().cloud.lastAt != null }
        assertEquals(0, Backup.import(File(dir, "cryo-backup.json").readText()).snapshot.txs.size)
    }

    @Test fun backupQueNaoDaParaLerPedeConfirmacao() {
        val newer = runBlocking { Backup.export(c.repo.loadOnce()) }.replace("\"version\": ${Backup.VERSION}", "\"version\": 99")
        File(dir, "cryo-backup.json").writeText(newer)
        show()
        answerFile = doc("cryo-backup.json")
        rule.onNodeWithText("Escolher na nuvem").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTextExists("versão mais nova do Cryo") }
        captureScreenRoboImage("screenshots/36_fluxo_backup_ilegivel.png")
        rule.onNodeWithText("Cancelar").performClick()
        rule.waitForIdle()
        assertFalse(current().cloud.isSet)
        assertEquals(newer, File(dir, "cryo-backup.json").readText())
    }

    @Test fun passarASubstituirConfereOArquivoQueJaEstaNaPasta() {
        val all = txCount()
        val older = runBlocking { c.repo.loadOnce().let { it.copy(txs = it.txs.take(10)) } }
        File(dir, BackupPolicy.SINGLE_NAME).writeText(Backup.export(older)) // de outro celular, com menos dados
        runBlocking {
            c.autoBackup.setTarget(io.github.h3yk0.cryo.data.BackupTarget.FOLDER, tree.toString(), "Backups")
            c.autoBackup.setEnabled(true)
        }
        show()
        rule.onNodeWithText("Substituir sempre o mesmo arquivo").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTextExists("Já existe um backup aqui") }
        rule.onNodeWithText("Cancelar").performClick()
        rule.waitForIdle()
        assertEquals(io.github.h3yk0.cryo.data.FolderMode.COPIES, current().folderMode) // nada mudou
        assertEquals(10, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)

        rule.onNodeWithText("Substituir sempre o mesmo arquivo").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTextExists("Já existe um backup aqui") }
        rule.onNodeWithText("Substituir pelos dados deste celular").performClick()
        rule.waitUntil(10_000) { current().folder.lastAt != null }
        assertEquals(io.github.h3yk0.cryo.data.FolderMode.REPLACE, current().folderMode)
        assertEquals(all, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
        assertTrue(BackupPolicy.SINGLE_NAME in current().folder.owned)
    }

    /** Rola a tela até o texto (os itens da lista que estão fora da tela ainda não existem na árvore). */
    private fun scrollTo(text: String) {
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(text))
    }

    private fun dialogWith(text: String) =
        rule.onAllNodes(hasText(text) and hasAnyAncestor(isDialog()), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** O botão de dentro da janela de confirmação (a tela atrás pode ter um botão com o mesmo nome). */
    private fun confirm(label: String) = rule.onNode(hasText(label) and hasAnyAncestor(isDialog()), useUnmergedTree = true).performClick()

    /**
     * ERR-097 (auditoria do backup 6): a gravação na nuvem não terminou e a cópia de antes ficou guardada neste celular.
     * Ajustes › Backup automático mostra a cópia mesmo sem a nuvem (o arquivo da nuvem nem existe mais), e dá para
     * restaurar dali, com a confirmação de sempre.
     */
    @Test fun copiaGuardadaNoCelularRestauraSemANuvem() {
        val full = txCount()
        val bytes = runBlocking { Backup.export(c.repo.loadOnce()) }.toByteArray()
        c.backupRecovery.save(doc("nuvem.json").toString(), "cryo-backup.json · Nuvem", bytes, at = System.currentTimeMillis() - 3_600_000, base = null)
        runBlocking {
            c.repo.eraseAll()
            c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
        }
        assertFalse(File(dir, "nuvem.json").exists())
        show()
        // A lista de cópias é lida por trás: espera ela chegar (o cartão fica no fim da tela, fora da árvore até rolar).
        rule.waitUntil(10_000) { runCatching { scrollTo("Descartar") }.isSuccess }
        captureScreenRoboImage("screenshots/175_backup_copia_no_celular.png")

        rule.onNodeWithText("Restaurar").performClick()
        // A pergunta abre depois de o backup ser lido (por trás); o rodapé da tela também fala em "Restaurar backup".
        rule.waitUntil(10_000) { dialogWith("Restaurar backup?") }
        confirm("Restaurar")
        rule.waitUntil(15_000) { txCount() == full }
        assertNotNull("a cópia continua guardada até um backup novo ser conferido", c.backupRecovery.find(doc("nuvem.json").toString()))
    }

    /** ERR-097 (auditoria do backup 6): a cópia guardada neste celular pode ser salva em outro lugar (os mesmos bytes) e descartada. */
    @Test fun copiaGuardadaNoCelularSalvaEDescarta() {
        val bytes = runBlocking { Backup.export(c.repo.loadOnce()) }.toByteArray()
        c.backupRecovery.save(doc("nuvem.json").toString(), "cryo-backup.json · Nuvem", bytes, at = System.currentTimeMillis() - 3_600_000, base = null)
        show()
        // A lista de cópias é lida por trás: espera ela chegar (o cartão fica no fim da tela, fora da árvore até rolar).
        rule.waitUntil(10_000) { runCatching { scrollTo("Descartar") }.isSuccess }

        answerFile = doc("salva.json")
        rule.onNodeWithText("Salvar uma cópia").performClick()
        rule.waitUntil(10_000) { File(dir, "salva.json").length() == bytes.size.toLong() }
        assertTrue(bytes.contentEquals(File(dir, "salva.json").readBytes()))

        rule.onNodeWithText("Descartar").performClick()
        rule.waitUntil(10_000) { dialogWith("Descartar a cópia?") }
        confirm("Descartar")
        rule.waitUntil(10_000) { c.backupRecovery.all().isEmpty() }
        rule.waitUntil(10_000) { !rule.onAllNodesWithTextExists("Cópia guardada neste celular") }
        assertTrue("salvar em outro lugar não depende da cópia", bytes.contentEquals(File(dir, "salva.json").readBytes()))
    }

    /**
     * ERR-097 (auditoria do backup 6): o cryo-backup.json da pasta ficou pela metade (a substituição caiu no meio), com o
     * backup inteiro ao lado. Passar a substituir sempre o mesmo arquivo oferece o backup do lado, explicando o que
     * aconteceu; restaurado, o cryo-backup.json volta inteiro e o do lado não é apagado.
     */
    @Test fun pastaComOArquivoDanificadoOfereceOBackupAoLado() {
        val full = txCount()
        val json = runBlocking { Backup.export(c.repo.loadOnce()) }
        val side = "cryo-backup-2026-12-04-221500-new.json"
        File(dir, side).writeText(json)
        File(dir, BackupPolicy.SINGLE_NAME).writeText(json.take(json.length / 3))
        runBlocking {
            c.repo.eraseAll()
            c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
            c.autoBackup.setTarget(io.github.h3yk0.cryo.data.BackupTarget.FOLDER, tree.toString(), "Backups")
            c.autoBackup.setEnabled(true)
        }
        show()
        rule.onNodeWithText("Substituir sempre o mesmo arquivo").performScrollTo().performClick()
        rule.waitUntil(10_000) { rule.onAllNodesWithTextExists("está danificado") }
        assertTrue(rule.onAllNodesWithTextExists(side))
        captureScreenRoboImage("screenshots/176_backup_ao_lado.png")

        rule.onNodeWithText("Restaurar este backup").performClick()
        rule.waitUntil(15_000) { current().folder.lastAt != null }
        assertEquals(full, txCount())
        assertEquals(io.github.h3yk0.cryo.data.FolderMode.REPLACE, current().folderMode)
        assertEquals(full, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
        assertEquals("o backup do lado continua lá", json, File(dir, side).readText())
    }

    /**
     * ERR-102 (auditoria do backup 7): a confirmação "Descartar a cópia?" estava aberta quando um backup guardou uma cópia
     * mais nova no lugar (e, na segunda vez, quando um backup usou a cópia). Confirmar não apaga a cópia de agora: a
     * tela avisa que ela mudou e continua mostrando a de agora. Sem nada no meio, o descarte funciona.
     */
    @Test fun descartarUmaCopiaQueMudouNaoApagaADeAgora() {
        val uri = doc("nuvem.json").toString()
        val first = runBlocking { Backup.export(c.repo.loadOnce(), exportedAt = System.currentTimeMillis() - 7_200_000) }.toByteArray()
        c.backupRecovery.save(uri, "cryo-backup.json · Nuvem", first, at = System.currentTimeMillis() - 7_200_000, base = null)
        val said = java.util.Collections.synchronizedList(mutableListOf<String>())
        val job = c.appScope.launch { c.messages.collect { said += it.text } }
        val changed = "A cópia mudou enquanto você decidia"
        show()
        rule.waitUntil(10_000) { runCatching { scrollTo("Descartar") }.isSuccess }

        rule.onNodeWithText("Descartar").performClick()
        rule.waitUntil(10_000) { dialogWith("Descartar a cópia?") }
        // Nesse meio-tempo, um backup guardou uma cópia mais nova no lugar da que a pessoa está vendo.
        val newer = runBlocking { Backup.export(c.repo.loadOnce(), exportedAt = System.currentTimeMillis()) }.toByteArray()
        c.backupRecovery.save(uri, "cryo-backup.json · Nuvem", newer, at = System.currentTimeMillis() - 3_600_000, base = null)
        confirm("Descartar")
        rule.waitUntil(10_000) { said.any { it.startsWith(changed) } }
        assertTrue("a cópia mais nova continua guardada", newer.contentEquals(c.backupRecovery.find(uri)?.let { c.backupRecovery.bytes(it) }))

        // De novo: agora um backup usa a cópia (e cai) enquanto a confirmação está aberta.
        said.clear()
        rule.waitUntil(10_000) { runCatching { scrollTo("Descartar") }.isSuccess }
        rule.onNodeWithText("Descartar").performClick()
        rule.waitUntil(10_000) { dialogWith("Descartar a cópia?") }
        c.backupRecovery.protecting(uri) { }
        confirm("Descartar")
        rule.waitUntil(10_000) { said.any { it.startsWith(changed) } }
        assertNotNull("a cópia continua guardada", c.backupRecovery.find(uri))

        // Sem nada no meio, a cópia sai.
        rule.waitUntil(10_000) { runCatching { scrollTo("Descartar") }.isSuccess }
        rule.onNodeWithText("Descartar").performClick()
        rule.waitUntil(10_000) { dialogWith("Descartar a cópia?") }
        confirm("Descartar")
        rule.waitUntil(10_000) { c.backupRecovery.all().isEmpty() }
        job.cancel()
    }

    /**
     * ERR-103 (auditoria do backup 7): o cryo-backup.json da pasta está trancado com uma senha que este celular não abre (a
     * senha mudou), e o backup novo, com a senha de agora, ficou inteiro ao lado. Antes, a tela só pedia para substituir
     * e escondia o backup do lado; agora oferece restaurá-lo, sem tirar o aviso da senha (e o botão de seguir diz que
     * substitui). Seguimento (reauditoria do backup 10): o aviso nunca promete que o arquivo trancado está inteiro (sem a
     * senha, ninguém conferiu o conteúdo); "inteiro" é só o backup do lado, que foi aberto e lido.
     */
    @Test fun pastaComOutraSenhaOfereceOBackupAoLadoComOAviso() {
        Vault.softwareWrapForTests = true
        try {
            assertTrue(c.backupProtection.enable("senha de agora".toCharArray(), iterations = 1_000))
            val full = txCount()
            val now = System.currentTimeMillis()
            val side = "cryo-backup-2026-12-05-221500-new.json"
            File(dir, side).writeText(c.backupProtection.seal(runBlocking { Backup.export(c.repo.loadOnce(), exportedAt = now) }, now))
            val oldKey = BackupCrypto.deriveKey("senha antiga".toCharArray(), BackupCrypto.newSalt(), iterations = 1_000)
            val before = now - 86_400_000
            File(dir, BackupPolicy.SINGLE_NAME).writeText(BackupCrypto.encrypt(runBlocking { Backup.export(c.repo.loadOnce(), exportedAt = before) }, oldKey, before))
            runBlocking {
                c.repo.eraseAll()
                c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
                c.autoBackup.setTarget(io.github.h3yk0.cryo.data.BackupTarget.FOLDER, tree.toString(), "Backups")
                c.autoBackup.setEnabled(true)
            }
            show()
            rule.onNodeWithText("Substituir sempre o mesmo arquivo").performScrollTo().performClick()
            rule.waitUntil(10_000) { rule.onAllNodesWithTextExists("senha que este celular não abre") }
            assertTrue("sem a senha, o aviso diz que não dá para conferir o arquivo", rule.onAllNodesWithTextExists("sem ela não dá para conferir se ele está inteiro"))
            assertTrue(rule.onAllNodesWithTextExists(side))
            assertTrue("seguir substitui o arquivo da outra senha", rule.onAllNodesWithTextExists("Substituir pelos dados deste celular"))

            rule.onNodeWithText("Restaurar este backup").performClick()
            rule.waitUntil(15_000) { current().folder.lastAt != null }
            assertEquals(full, txCount())
        } finally {
            c.backupProtection.disable()
            Vault.softwareWrapForTests = false
        }
    }

    /**
     * ERR-103 (seguimento, reauditoria do backup 10): o cryo-backup.json da pasta está trancado com uma senha que este
     * celular não abre, e não há backup ao lado. Bem formado não quer dizer inteiro: sem a senha, ninguém conferiu o
     * conteúdo. O aviso diz isso (nunca promete que o arquivo está bom), "Cancelar" deixa o arquivo como estava, e ele só
     * é substituído quando a pessoa escolhe "Substituir".
     */
    @Test fun arquivoDeOutraSenhaSoESubstituidoPelaEscolhaDaPessoa() {
        val otherKey = BackupCrypto.deriveKey("senha de outro celular".toCharArray(), BackupCrypto.newSalt(), iterations = 1_000)
        val at = System.currentTimeMillis() - 86_400_000
        val theirs = BackupCrypto.encrypt(runBlocking { Backup.export(c.repo.loadOnce(), exportedAt = at) }, otherKey, at)
        val file = File(dir, BackupPolicy.SINGLE_NAME).apply { writeText(theirs) }
        runBlocking {
            c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
            c.autoBackup.setEnabled(true)
        }
        show()
        rule.onNodeWithText("Substituir sempre o mesmo arquivo").performScrollTo().performClick()
        rule.waitUntil(10_000) { dialogWith("Usar este lugar?") }
        assertTrue(
            "o aviso não promete que o arquivo trancado está inteiro",
            rule.onAllNodes(hasText("Sem essa senha, não dá para conferir se ele está inteiro", substring = true) and hasAnyAncestor(isDialog()), useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty(),
        )
        confirm("Cancelar")
        rule.waitUntil(10_000) { !dialogWith("Usar este lugar?") }
        assertEquals("cancelar deixa o arquivo como estava", theirs, file.readText())

        rule.onNodeWithText("Substituir sempre o mesmo arquivo").performScrollTo().performClick()
        rule.waitUntil(10_000) { dialogWith("Usar este lugar?") }
        confirm("Substituir")
        rule.waitUntil(15_000) { current().folder.lastAt != null }
        assertEquals("só com a escolha da pessoa o arquivo vira o backup deste celular", txCount(), Backup.import(file.readText()).snapshot.txs.size)
    }

    /**
     * ERR-104 (reauditoria do backup 10): outro celular grava o backup dele na nuvem bem no meio da gravação deste. A
     * gravação deste cai, e o arquivo fica com o do outro.
     */
    private class OtherPhoneWrites(private val inner: BackupStorage, private val file: File, private val theirs: String) : BackupStorage by inner {
        // Só a primeira gravação cai: se o Cryo tentasse devolver a cópia sozinho depois (o comportamento antigo), a
        // segunda gravação passaria e apagaria o backup do outro celular, e o teste veria.
        private var armed = true

        override fun overwrite(uri: Uri, json: String) {
            if (!armed) return inner.overwrite(uri, json)
            armed = false
            inner.overwrite(uri, json.take(json.length / 2))
            file.writeText(theirs)
            throw IOException("a nuvem caiu no meio")
        }
    }

    /** A nuvem num arquivo vazio, com o primeiro backup deste celular já gravado lá (os bytes dele). */
    private fun cloudWithOurBackup(cloud: File): ByteArray {
        cloud.writeText("")
        runBlocking {
            c.autoBackup.setTarget(BackupTarget.CLOUD, doc(cloud.name).toString(), "Nuvem")
            c.autoBackup.setEnabled(true)
            assertEquals(BackupStatus.WRITTEN, c.backupRunner.run(force = true).single().status)
        }
        return cloud.readBytes()
    }

    /** O que a tela disse (as mensagens rápidas), para conferir o resultado de um botão. */
    private fun listen(): Pair<MutableList<String>, kotlinx.coroutines.Job> {
        val said = java.util.Collections.synchronizedList(mutableListOf<String>())
        return said to c.appScope.launch { c.messages.collect { said += it.text } }
    }

    private fun kept(uri: Uri): ByteArray? = c.backupRecovery.find(uri.toString())?.let { c.backupRecovery.bytes(it) }

    /** Rola a lista até o texto (os itens fora da tela não estão na árvore). */
    private fun scrollToText(t: String) {
        rule.waitUntil(10_000) { rule.onAllNodes(hasScrollToNodeAction()).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText(t))
        rule.waitForIdle()
    }

    /**
     * ERR-107 (a revisão de todos os pontos de gravação pela regra única, REC-03): o backup salvo à mão em Ajustes, e a
     * planilha, só dizem que salvaram depois de lidos de volta, inteiros e iguais. Antes, uma gravação que parava no meio
     * sem erro nenhum (o app da nuvem aceitou tudo e guardou só a metade) mostrava "Backup salvo", e a pessoa ficava com
     * um backup quebrado achando que tinha um bom. O arquivo pela metade (o começo do que foi gravado) sai.
     */
    @Test fun backupSalvoAMaoSoDizSalvoDepoisDeLerDeVolta() {
        show { SettingsScreen() }
        val (said, job) = listen()
        try {
            answerFile = doc("meu-backup.json")
            TestDocsProvider.halfWrites = 1
            scrollToText("Salvar uma cópia agora")
            rule.onNodeWithText("Salvar uma cópia agora").performClick()
            rule.waitUntil(10_000) { said.isNotEmpty() }
            assertEquals(listOf("Não foi possível salvar o arquivo"), said.toList())
            TestDocsProvider.settleAll()
            assertFalse("o backup pela metade não fica na pasta com cara de bom", File(dir, "meu-backup.json").exists())

            // De novo, inteiro: aí sim, e o arquivo abre com tudo.
            said.clear()
            rule.onNodeWithText("Salvar uma cópia agora").performClick()
            rule.waitUntil(10_000) { said.isNotEmpty() }
            assertEquals(listOf("Backup salvo"), said.toList())
            assertEquals(txCount(), Backup.import(File(dir, "meu-backup.json").readText()).snapshot.txs.size)

            // A planilha também só diz que exportou com o arquivo inteiro.
            said.clear()
            answerFile = doc("planilha.csv")
            TestDocsProvider.halfWrites = 1
            scrollToText("Exportar planilha (CSV)")
            rule.onNodeWithText("Exportar planilha (CSV)").performClick()
            rule.waitUntil(10_000) { said.isNotEmpty() }
            assertEquals(listOf("Não foi possível salvar o arquivo"), said.toList())
            said.clear()
            rule.onNodeWithText("Exportar planilha (CSV)").performClick()
            rule.waitUntil(10_000) { said.isNotEmpty() }
            assertEquals(listOf("Planilha exportada"), said.toList())
        } finally {
            job.cancel()
        }
    }

    /**
     * ERR-104 (reauditoria do backup 10): enquanto este celular substituía o backup da nuvem, outro celular gravou o dele
     * lá. Nada volta sozinho por cima do backup do outro: a cópia de antes fica guardada neste celular, e dá para salvá-la
     * em outro lugar (os mesmos bytes, conferidos lidos de volta). "Fazer backup agora" não passa por cima da decisão que
     * espera, e "Conferir e decidir" mostra o que está na nuvem antes de qualquer gravação (desistir não muda nada).
     */
    @Test fun conflitoNaNuvemSalvaACopiaEmOutroLugar() {
        val cloudUri = doc("nuvem.json")
        val cloud = File(dir, "nuvem.json")
        val ours = cloudWithOurBackup(cloud)
        // O outro celular tem menos movimentações (outro conteúdo, e a data de agora).
        val theirs = runBlocking { c.repo.loadOnce().let { Backup.export(it.copy(txs = it.txs.take(10))) } }
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val other = AutoBackupRunner(c.repo, c.autoBackup, OtherPhoneWrites(SafBackupStorage(ctx), cloud, theirs), c.backupRecovery)
        val r = runBlocking { other.run(force = true) }.single()
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals(BackupErrors.CLOUD_CONFLICT, r.message)
        assertEquals("o backup do outro celular ficou como está", theirs, cloud.readText())
        assertTrue("a cópia é o backup de antes, byte a byte", ours.contentEquals(kept(cloudUri)))

        val (said, job) = listen()
        show()
        // A cópia é lida por trás: espera ela chegar (o cartão fica no fim da tela, fora da árvore até rolar).
        rule.waitUntil(10_000) { runCatching { scrollTo("Salvar uma cópia") }.isSuccess }
        scrollTo("Conferir e decidir")
        assertTrue("a nuvem diz o que houve", rule.onAllNodesWithTextExists("o arquivo da nuvem mudou"))
        scrollTo("Descartar")
        captureScreenRoboImage("screenshots/202_backup_conflito_nuvem.png")

        // Salvar a cópia em outro lugar: só diz "Cópia salva." depois de ler de volta os mesmos bytes.
        answerFile = doc("outro-lugar.json")
        rule.onNodeWithText("Salvar uma cópia").performClick()
        rule.waitUntil(10_000) { "Cópia salva." in said }
        assertTrue(ours.contentEquals(File(dir, "outro-lugar.json").readBytes()))
        assertEquals(theirs, cloud.readText())
        assertTrue("salvar em outro lugar não descarta a cópia", ours.contentEquals(kept(cloudUri)))

        // "Fazer backup agora" não passa por cima da decisão que espera.
        said.clear()
        scrollTo("Fazer backup agora")
        rule.onNodeWithText("Fazer backup agora").performClick()
        rule.waitUntil(10_000) { BackupErrors.CHANGED_CLOUD in said }
        assertEquals(theirs, cloud.readText())
        assertTrue(ours.contentEquals(kept(cloudUri)))

        // "Conferir e decidir" mostra o backup do outro celular antes de gravar qualquer coisa; desistir não muda nada.
        scrollTo("Conferir e decidir")
        rule.onNodeWithText("Conferir e decidir").performClick()
        rule.waitUntil(10_000) { dialogWith("Já existe um backup aqui") }
        assertTrue("seguir substituiria o backup da nuvem, e o botão diz isso", dialogWith("Substituir pelos dados deste celular"))
        confirm("Cancelar")
        rule.waitForIdle()
        assertEquals(theirs, cloud.readText())
        assertTrue(ours.contentEquals(kept(cloudUri)))
        assertEquals(cloudUri.toString(), current().cloud.uri)
        assertNotNull("a decisão continua esperando", current().cloud.lastError)
        job.cancel()
    }

    /**
     * ERR-104 (reauditoria do backup 10): a gravação na nuvem caiu depois de esvaziar o arquivo. A cópia de antes fica
     * neste celular e o destino espera a pessoa: nem o backup sozinho nem "Fazer backup agora" gravam naquele arquivo (a
     * nuvem pode ter recusado por um motivo que ainda vale, e outro celular pode gravar lá). "Conferir e decidir" lê o
     * arquivo inteiro, vê que não há nada a proteger lá e retoma o backup; conferido o backup novo, a cópia sai.
     */
    @Test fun conferirEDecidirRetomaOBackup() {
        val cloudUri = doc("nuvem.json")
        val cloud = File(dir, "nuvem.json")
        val ours = cloudWithOurBackup(cloud)
        TestDocsProvider.truncateFails = 1
        val r = runBlocking { c.backupRunner.run(force = true) }.single()
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, r.message)
        assertEquals("o \"wt\" esvaziou a nuvem", 0L, cloud.length())
        assertTrue(ours.contentEquals(kept(cloudUri)))
        assertEquals(BackupStatus.HELD, runBlocking { c.backupRunner.run(force = false) }.single().status)
        assertEquals("o backup sozinho não grava", 0L, cloud.length())

        val (said, job) = listen()
        show()
        rule.waitUntil(10_000) { runCatching { scrollTo("Salvar uma cópia") }.isSuccess }

        // "Fazer backup agora" não passa por cima da pausa: a nuvem continua vazia e a cópia, guardada.
        scrollTo("Fazer backup agora")
        rule.onNodeWithText("Fazer backup agora").performClick()
        rule.waitUntil(10_000) { BackupErrors.KEPT_ON_PHONE in said }
        assertEquals(0L, cloud.length())
        assertTrue(ours.contentEquals(kept(cloudUri)))

        // "Conferir e decidir": o arquivo está vazio (nada a proteger lá), e o backup é retomado na hora.
        said.clear()
        scrollTo("Conferir e decidir")
        rule.onNodeWithText("Conferir e decidir").performClick()
        rule.waitUntil(15_000) { current().cloud.lastError == null && cloud.length() > 0 }
        assertEquals(txCount(), Backup.import(cloud.readText()).snapshot.txs.size)
        rule.waitUntil(10_000) { c.backupRecovery.all().isEmpty() }
        rule.waitUntil(10_000) { "Backup feito na nuvem" in said }
        rule.waitUntil(10_000) { !rule.onAllNodesWithTextExists("Conferir e decidir") }
        assertFalse(rule.onAllNodesWithTextExists("Salvar uma cópia"))
        job.cancel()
    }

    private fun androidx.compose.ui.test.junit4.ComposeTestRule.onAllNodesWithTextExists(text: String): Boolean =
        onAllNodes(androidx.compose.ui.test.hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()
}
