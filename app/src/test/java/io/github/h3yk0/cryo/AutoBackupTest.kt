// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.AutoBackupRunner
import io.github.h3yk0.cryo.data.Backup
import io.github.h3yk0.cryo.data.BackupErrors
import io.github.h3yk0.cryo.data.BackupFrequency
import io.github.h3yk0.cryo.data.BackupPlaces
import io.github.h3yk0.cryo.data.BackupPolicy
import io.github.h3yk0.cryo.data.BackupProtection
import io.github.h3yk0.cryo.data.BackupRecovery
import io.github.h3yk0.cryo.data.BackupStorage
import io.github.h3yk0.cryo.data.BackupCrypto
import io.github.h3yk0.cryo.data.BackupStatus
import io.github.h3yk0.cryo.data.BackupTarget
import io.github.h3yk0.cryo.data.BackupTargetState
import io.github.h3yk0.cryo.data.FolderMode
import io.github.h3yk0.cryo.data.FolderPlan
import io.github.h3yk0.cryo.data.PlaceCheck
import io.github.h3yk0.cryo.data.SafBackupStorage
import io.github.h3yk0.cryo.data.SafFiles
import io.github.h3yk0.cryo.data.Vault
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Layouts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Backup automático de ponta a ponta: grava de verdade através de um provedor de documentos (como a pasta do celular ou uma nuvem). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class)
class AutoBackupTest {
    private lateinit var ctx: Context
    private lateinit var c: AppContainer
    private lateinit var dir: File
    private lateinit var runner: AutoBackupRunner
    private lateinit var recoveryDir: File
    private lateinit var recovery: BackupRecovery
    private val zone = ZoneId.of("America/Sao_Paulo")
    private var now = LocalDateTime.of(2026, 10, 2, 22, 0).atZone(zone).toInstant().toEpochMilli()
    private val hour = 3_600_000L
    private val tree get() = DocumentsContract.buildTreeDocumentUri(TestDocsProvider.AUTHORITY, TestDocsProvider.ROOT)

    @Before fun setUp() = runBlocking {
        ctx = ApplicationProvider.getApplicationContext()
        c = AppContainer(ApplicationProvider.getApplicationContext())
        c.repo.ensureSeeded()
        dir = File(ctx.cacheDir, "docs-${System.nanoTime()}")
        TestDocsProvider.install(dir)
        c.autoBackup.clear()
        recoveryDir = File(ctx.cacheDir, "rec-${System.nanoTime()}")
        recovery = BackupRecovery(recoveryDir)
        runner = AutoBackupRunner(c.repo, c.autoBackup, SafBackupStorage(ctx), recovery, clock = { now }, zone = { zone })
    }

    @After fun tearDown() { Vault.softwareWrapForTests = false }

    /** Um runner novo sobre os mesmos ajustes e a mesma pasta de cópias: é o que acontece quando o app abre de novo. */
    private fun restart(storage: BackupStorage = SafBackupStorage(ctx), protection: BackupProtection? = null) =
        AutoBackupRunner(c.repo, c.autoBackup, storage, BackupRecovery(recoveryDir), clock = { now }, zone = { zone }, protection = protection)

    private suspend fun addExpense(cents: Long, day: Int = 1): Long {
        val acc = c.repo.loadOnce().accounts.firstOrNull()?.id ?: c.repo.saveAccount(Account(name = "Conta", initialBalance = 100_000, color = 0))
        return c.repo.saveTx(Tx(type = TxType.EXPENSE, amount = cents, date = LocalDate.of(2026, 10, day), accountId = acc, description = "Gasto $cents"))
    }

    private fun names() = dir.list()!!.sorted()
    private fun copies() = names().filter(BackupPolicy::isCopy)

    @Test fun regras() {
        val day = 24 * hour
        assertTrue(BackupPolicy.isDue(null, BackupFrequency.DAILY, now))
        assertFalse(BackupPolicy.isDue(now - 22 * hour, BackupFrequency.DAILY, now))
        assertTrue(BackupPolicy.isDue(now - 23 * hour, BackupFrequency.DAILY, now)) // uma hora de folga
        assertFalse(BackupPolicy.isDue(now - 6 * day, BackupFrequency.WEEKLY, now))
        assertTrue(BackupPolicy.isDue(now - 7 * day, BackupFrequency.WEEKLY, now))
        assertFalse(BackupPolicy.isDue(now - 20 * day, BackupFrequency.MONTHLY, now))
        assertTrue(BackupPolicy.isDue(now - 30 * day, BackupFrequency.MONTHLY, now))

        val name = BackupPolicy.copyName(LocalDateTime.of(2026, 10, 2, 3, 4, 5))
        assertEquals("cryo-backup-2026-10-02-030405.json", name)
        assertTrue(BackupPolicy.isCopy(name))
        assertFalse(BackupPolicy.isCopy("cryo-backup-2026-10-02.json")) // backup manual: nunca é apagado
        assertFalse(BackupPolicy.isCopy("cryo-backup.json"))
        val names = listOf(
            "cryo-backup-2026-09-30-030000.json", "notas.txt", "cryo-backup-2026-10-02-030000.json",
            "cryo-backup-2026-10-01-030000.json", "cryo-backup-2026-09-01.json",
        )
        assertEquals(listOf("cryo-backup-2026-09-30-030000.json"), BackupPolicy.toPrune(names, 2))
        assertTrue(BackupPolicy.toPrune(names, 0).isEmpty())
    }

    /**
     * ERR-096: a arrumação das telas vai no backup (RF-ORG-04). Mudar só ela também faz o backup automático gravar na
     * próxima vez, e o arquivo sai com a arrumação nova (antes a impressão digital só via os dados e respondia "nada
     * mudou"). Sem mudança nenhuma, continua sem gravar cópia igual.
     */
    @Test fun mudarSoAArrumacaoTambemGrava() = runBlocking {
        addExpense(1_000)
        var arrangement = mapOf(Layouts.INSIGHTS to "fluxo,-calendario")
        val withLayouts = AutoBackupRunner(c.repo, c.autoBackup, SafBackupStorage(ctx), recovery, clock = { now }, zone = { zone }, layouts = { arrangement })
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        fun saved() = Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).layouts

        assertEquals(BackupStatus.WRITTEN, withLayouts.run(force = false).single().status)
        assertEquals(arrangement, saved())
        now += 25 * hour
        assertEquals("nada mudou", BackupStatus.UNCHANGED, withLayouts.run(force = false).single().status)

        arrangement = mapOf(Layouts.INSIGHTS to "calendario,fluxo", Layouts.HOME_TILES to "metas")
        now += 25 * hour
        assertEquals("só a arrumação mudou", BackupStatus.WRITTEN, withLayouts.run(force = false).single().status)
        assertEquals(arrangement, saved())
        now += 25 * hour
        assertEquals(BackupStatus.UNCHANGED, withLayouts.run(force = false).single().status)
    }

    @Test fun pastaComVariasCopias() = runBlocking {
        addExpense(2_500)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.COPIES)
        c.autoBackup.setKeep(2)
        File(dir, "notas.txt").writeText("não mexer")
        File(dir, "cryo-backup-2026-09-01.json").writeText("{}") // um backup manual antigo

        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(1, copies().size)
        assertEquals(BackupStatus.NOT_DUE, runner.run(force = false).single().status) // ainda não deu um dia

        now += 24 * hour
        assertEquals(BackupStatus.UNCHANGED, runner.run(force = false).single().status) // nada mudou: não grava igual
        assertEquals(1, copies().size)
        assertNotNull(c.autoBackup.current().folder.checkedAt)

        addExpense(1_000)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        now += 24 * hour
        addExpense(700)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)

        // guarda só as 2 mais novas; os outros arquivos da pasta continuam lá
        assertEquals(2, copies().size)
        assertTrue("notas.txt" in names() && "cryo-backup-2026-09-01.json" in names())
        val newest = File(dir, copies().last()).readText()
        assertEquals(3, Backup.import(newest).snapshot.txs.size)
        assertNull(c.autoBackup.current().folder.lastError)
        assertEquals(now, c.autoBackup.current().folder.lastAt)
    }

    @Test fun pastaSubstituindoOMesmoArquivo() = runBlocking {
        val ids = listOf(addExpense(1_000), addExpense(2_000), addExpense(3_000))
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        val first = File(dir, BackupPolicy.SINGLE_NAME).length()

        // menos dados: o arquivo novo é menor e não pode sobrar nada do anterior no fim
        ids.drop(1).forEach { id -> c.repo.loadOnce().txs.first { it.id == id }.let { c.repo.deleteTx(it) } }
        now += 25 * hour
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(listOf(BackupPolicy.SINGLE_NAME), names())
        val text = File(dir, BackupPolicy.SINGLE_NAME).readText()
        assertTrue(text.length < first)
        assertTrue(text.trimEnd().endsWith("}"))
        assertEquals(1, JSONObject(text).getJSONArray("transactions").length())
    }

    @Test fun nuvemArquivoUnico() = runBlocking {
        addExpense(4_200)
        File(dir, "cryo-backup.json").createNewFile() // o arquivo criado pelo seletor ("Salvar" na nuvem)
        val doc = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "${TestDocsProvider.ROOT}/cryo-backup.json")
        assertEquals("cryo-backup.json · nuvem", BackupPlaces.describeFile(ctx, doc))
        c.autoBackup.setTarget(BackupTarget.CLOUD, doc.toString(), BackupPlaces.describeFile(ctx, doc))
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFrequency(BackupFrequency.WEEKLY)

        val r = runner.run(force = false).single()
        assertEquals(BackupTarget.CLOUD, r.target)
        assertEquals(BackupStatus.WRITTEN, r.status)
        assertEquals(1, Backup.import(File(dir, "cryo-backup.json").readText()).snapshot.txs.size)

        now += 2 * 24 * hour
        addExpense(100)
        assertEquals(BackupStatus.NOT_DUE, runner.run(force = false).single().status) // semanal
        assertEquals(BackupStatus.WRITTEN, runner.run(force = true).single().status) // "Fazer backup agora"
        assertEquals(2, Backup.import(File(dir, "cryo-backup.json").readText()).snapshot.txs.size)
    }

    @Test fun pastaENuvemJuntas() = runBlocking {
        addExpense(900)
        File(dir, "nuvem.json").createNewFile()
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setTarget(BackupTarget.CLOUD, DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/nuvem.json").toString(), "nuvem.json")
        c.autoBackup.setEnabled(true)
        val r = runner.run(force = false)
        assertEquals(listOf(BackupStatus.WRITTEN, BackupStatus.WRITTEN), r.map { it.status })
        assertEquals(1, copies().size)
        assertTrue(File(dir, "nuvem.json").length() > 0)
    }

    @Test fun semDadosNaoSubstituiBackupBom() = runBlocking {
        File(dir, BackupPolicy.SINGLE_NAME).writeText("""{"app":"Cryo","version":2}""")
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.NOTHING_TO_SAVE, runner.run(force = true).single().status)
        assertEquals("""{"app":"Cryo","version":2}""", File(dir, BackupPolicy.SINGLE_NAME).readText())
    }

    @Test fun desligadoSoFazQuandoPedir() = runBlocking {
        addExpense(500)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        assertTrue(runner.run(force = false).isEmpty())
        assertEquals(BackupStatus.WRITTEN, runner.run(force = true).single().status)
    }

    @Test fun falhaEDepoisVoltaAFuncionar() = runBlocking {
        addExpense(500)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        dir.deleteRecursively() // a pasta foi apagada
        val r = runner.run(force = false).single()
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals("A pasta não existe mais. Escolha outra.", r.message)
        assertEquals(r.message, c.autoBackup.current().folder.lastError)

        dir.mkdirs()
        now += hour
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertNull(c.autoBackup.current().folder.lastError)
        assertEquals(1, copies().size)
    }

    @Test fun seguraQuandoSomeMuitaCoisa() = runBlocking {
        repeat(25) { addExpense(100L + it) }
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(25, c.autoBackup.current().folder.lastTxCount)

        // "Apagar todos os dados" sem querer: sem nada cadastrado, nada é gravado
        c.repo.eraseAll()
        now += 25 * hour
        assertEquals(BackupStatus.NOTHING_TO_SAVE, runner.run(force = false).single().status)

        // refaz o início (conta nova) e lança uma coisa: o backup bom não é substituído sozinho
        addExpense(999)
        val held = runner.run(force = false).single()
        assertEquals(BackupStatus.HELD, held.status)
        assertTrue(held.message!!.contains("de 25 para 1"))
        assertEquals(held.message, c.autoBackup.current().folder.lastError)
        assertEquals(25, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
        assertTrue(BackupPolicy.shrankTooMuch(25, 12))
        assertFalse(BackupPolicy.shrankTooMuch(25, 13))
        assertFalse(BackupPolicy.shrankTooMuch(19, 0)) // pouca coisa: não precisa segurar

        // guardando várias cópias também pausa: senão, dia após dia, as cópias boas sairiam da pasta
        c.autoBackup.setFolderMode(FolderMode.COPIES)
        now += 25 * hour
        assertEquals(BackupStatus.HELD, runner.run(force = false).single().status)
        assertTrue(copies().isEmpty())

        // de volta ao arquivo único: só o "Fazer backup agora" substitui, e aí o aviso some
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = true).single().status)
        assertEquals(1, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
        assertNull(c.autoBackup.current().folder.lastError)
    }

    @Test fun regrasDaPasta() {
        val t = LocalDateTime.of(2026, 10, 2, 3, 0)
        val mine = setOf("cryo-backup-2026-09-30-030000.json", "cryo-backup-2026-10-01-030000.json")
        val folder = mine + setOf("cryo-backup-2026-01-01-030000.json", "cryo-backup.json", "notas.txt") // os outros são de outro celular
        // várias cópias: só as deste celular entram na conta para apagar
        val copies = BackupPolicy.planFolder(folder, FolderMode.COPIES, 2, mine, t, adopt = false) as FolderPlan.Write
        assertEquals("cryo-backup-2026-10-02-030000.json", copies.name)
        assertEquals(listOf("cryo-backup-2026-09-30-030000.json"), copies.prune)
        assertEquals(setOf("cryo-backup-2026-10-01-030000.json", "cryo-backup-2026-10-02-030000.json"), copies.owned)
        // substituir: um cryo-backup.json que não é deste celular só é trocado com "Fazer backup agora"
        assertEquals(FolderPlan.HoldForeign, BackupPolicy.planFolder(folder, FolderMode.REPLACE, 2, mine, t, adopt = false))
        assertTrue(BackupPolicy.planFolder(folder, FolderMode.REPLACE, 2, mine, t, adopt = true) is FolderPlan.Write)
        assertTrue(BackupPolicy.planFolder(folder, FolderMode.REPLACE, 2, mine + "cryo-backup.json", t, adopt = false) is FolderPlan.Write)
        assertTrue(BackupPolicy.planFolder(setOf("notas.txt"), FolderMode.REPLACE, 2, emptySet(), t, adopt = false) is FolderPlan.Write)
    }

    @Test fun copiasDeOutroCelularNuncaSaoApagadas() = runBlocking {
        val foreign = listOf("cryo-backup-2026-01-01-030000.json", "cryo-backup-2026-01-02-030000.json", "cryo-backup-2026-01-03-030000.json")
        foreign.forEach { File(dir, it).writeText("antigo") }
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setKeep(2)
        repeat(4) {
            addExpense(100L + it)
            assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
            now += 24 * hour
        }
        val left = copies()
        assertTrue(left.containsAll(foreign))
        assertEquals(2, (left - foreign.toSet()).size) // as deste celular: só as 2 mais novas
        assertEquals((left - foreign.toSet()).toSet(), c.autoBackup.current().folder.owned)
    }

    @Test fun substituirNaoApagaArquivoDeOutroCelular() = runBlocking {
        File(dir, BackupPolicy.SINGLE_NAME).writeText("de outro celular")
        addExpense(700)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        val r = runner.run(force = false).single()
        assertEquals(BackupStatus.HELD, r.status)
        assertEquals(BackupErrors.FOREIGN, r.message)
        assertEquals("de outro celular", File(dir, BackupPolicy.SINGLE_NAME).readText())

        // nem o "Fazer backup agora" apaga: a pessoa precisa conferir o lugar (escolher a pasta de novo) e decidir
        assertEquals(BackupStatus.HELD, runner.run(force = true).single().status)
        assertEquals("de outro celular", File(dir, BackupPolicy.SINGLE_NAME).readText())
        // conferiu e decidiu substituir (ERR-104: a decisão vale para o conteúdo exato que a pessoa viu)
        runner.adopt(BackupTarget.FOLDER, runner.look(BackupTarget.FOLDER, tree, FolderMode.REPLACE).seen)
        File(dir, "intruso.json").writeText("x") // (outros arquivos não importam)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = true).single().status)
        now += 25 * hour
        addExpense(50)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status) // agora o arquivo é deste celular
        assertEquals(2, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
    }

    @Test fun falhaAoGravarNaoDeixaArquivoVazioERegravaDepois() = runBlocking {
        addExpense(300)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        val good = c.autoBackup.current().folder.lastHash

        // disco cheio: a cópia nova não fica pela metade na pasta
        TestDocsProvider.failWrites = true
        addExpense(400)
        now += 25 * hour
        assertEquals(BackupStatus.FAILED, runner.run(force = false).single().status)
        assertEquals(1, copies().size)
        assertNull(c.autoBackup.current().folder.lastHash)

        // na nuvem: a gravação falhou depois de abrir o arquivo; a próxima conferência grava de novo
        File(dir, "nuvem.json").writeText("")
        c.autoBackup.setTarget(BackupTarget.CLOUD, DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/nuvem.json").toString(), "nuvem.json")
        assertEquals(BackupStatus.FAILED, runner.run(force = true, only = BackupTarget.CLOUD).single().status)
        TestDocsProvider.failWrites = false
        now += hour // ainda não daria um dia, mas depois de uma falha tenta de novo
        val again = runner.run(force = false)
        assertEquals(listOf(BackupStatus.WRITTEN, BackupStatus.WRITTEN), again.map { it.status })
        assertEquals(2, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
        assertNotNull(good)
    }

    /**
     * ERR-090: "substituir sempre o mesmo arquivo" apagava a cópia anterior antes de gravar a nova (o "wt" esvazia o
     * arquivo); se a gravação caísse no meio (disco cheio, o app de arquivos fechou), a pasta ficava sem backup nenhum.
     */
    @Test fun substituirNuncaDeixaAPastaSemCopia() = runBlocking {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        val old = File(dir, BackupPolicy.SINGLE_NAME).readText()

        // 1. Nada consegue gravar: o backup anterior fica inteiro e nada novo sobra na pasta.
        addExpense(2_000)
        now += 25 * hour
        TestDocsProvider.truncateFails = 99
        assertEquals(BackupStatus.FAILED, runner.run(force = false).single().status)
        TestDocsProvider.truncateFails = 0
        assertEquals(old, File(dir, BackupPolicy.SINGLE_NAME).readText())
        assertEquals(listOf(BackupPolicy.SINGLE_NAME), names())

        // 2. Só a substituição do arquivo de sempre cai no meio, depois de esvaziá-lo: o novo, inteiro, ficou ao lado.
        now += hour
        TestDocsProvider.truncateFails = 1
        TestDocsProvider.truncateFailsOnly = BackupPolicy.SINGLE_NAME
        assertEquals(BackupStatus.FAILED, runner.run(force = false).single().status)
        val side = names().filter { it != BackupPolicy.SINGLE_NAME }
        assertEquals(1, side.size)
        assertTrue(side.single(), BackupPolicy.isSide(side.single()))
        assertFalse(BackupPolicy.isCopy(side.single()))
        assertEquals(2, Backup.import(File(dir, side.single()).readText()).snapshot.txs.size)

        // 3. A próxima conferência grava e arruma a pasta: só o arquivo de sempre, com os dados novos.
        TestDocsProvider.truncateFailsOnly = null
        now += hour
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(listOf(BackupPolicy.SINGLE_NAME), names())
        assertEquals(2, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
        assertFalse(c.autoBackup.current().folder.owned.any(BackupPolicy::isSide))
    }

    /**
     * ERR-090: na nuvem só existe o arquivo escolhido; se a gravação cai depois de esvaziá-lo, a cópia anterior fica
     * guardada neste celular. ERR-104 (reauditoria do backup 10): nada volta sozinho para a nuvem (antes, a cópia era
     * devolvida por cima, e o backup seguinte gravava sozinho): nem a conferência seguinte nem o "Fazer backup agora"
     * gravam ali; o destino espera a pessoa conferir o lugar e decidir.
     */
    @Test fun nuvemGuardaACopiaAnteriorSeAGravacaoFalha() = runBlocking {
        addExpense(1_000)
        File(dir, "nuvem.json").writeText("")
        val doc = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/nuvem.json")
        c.autoBackup.setTarget(BackupTarget.CLOUD, doc.toString(), "nuvem.json")
        c.autoBackup.setEnabled(true)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        val old = File(dir, "nuvem.json").readBytes()

        addExpense(2_000)
        now += 25 * hour
        TestDocsProvider.truncateFails = 1
        val failed = runner.run(force = false).single()
        TestDocsProvider.truncateFails = 0
        assertEquals(BackupStatus.FAILED, failed.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, failed.message)
        assertEquals("a nuvem ficou vazia (a gravação caiu depois de esvaziar)", 0, File(dir, "nuvem.json").length())
        assertTrue("a cópia anterior ficou neste celular", old.contentEquals(recovery.bytes(recovery.find(doc.toString())!!)))

        // Nada volta sozinho para a nuvem: nem na conferência seguinte, nem com o "Fazer backup agora".
        val faulty = Faulty(SafBackupStorage(ctx))
        now += hour
        val held = restart(faulty).run(force = false).single()
        assertEquals(BackupStatus.HELD, held.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, held.message)
        assertEquals(BackupStatus.HELD, restart(faulty).run(force = true).single().status)
        assertEquals("nenhuma gravação automática", 0, faulty.writes)
        assertEquals(0, File(dir, "nuvem.json").length())
        assertTrue(old.contentEquals(BackupRecovery(recoveryDir).let { it.bytes(it.find(doc.toString())!!) }))

        // A pessoa confere o lugar e decide: aí sim o backup novo é gravado, e só então a cópia sai.
        val look = runner.look(BackupTarget.CLOUD, doc, FolderMode.COPIES)
        assertEquals(BackupPolicy.NOTHING, look.seen)
        runner.adopt(BackupTarget.CLOUD, look.seen)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(2, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))
    }

    /* ============ ERR-097 (auditoria do backup 6): a cópia de recuperação da nuvem e a cópia ao lado na pasta ============ */

    /** O app fechou no meio da gravação (um erro que ninguém pega, como o processo morrendo ali). */
    private class Killed : Error("o app foi fechado no meio")

    /**
     * Um "app de arquivos" com defeitos de propósito, por cima do de mentira: a leitura inteira que falha, a gravação que
     * grava só a metade sem avisar, o app fechado no meio de uma gravação.
     */
    private class Faulty(private val inner: BackupStorage) : BackupStorage by inner {
        /** A leitura do arquivo inteiro falha (a nuvem sem conexão, o app de arquivos que caiu). */
        var failReads = false
        var partialWrites = 0
        var killOnWrite = false
        /** A gravação termina inteira e, depois, o app de arquivos responde com erro mesmo assim. */
        var errorAfterWrite = 0
        /** Quantas vezes algo foi gravado por cima de um arquivo que já existia (ERR-104: depois de uma falha, zero). */
        var writes = 0
        /** O que foi gravado por cima, na ordem (ERR-104: nunca a cópia guardada de volta). */
        val written = mutableListOf<String>()
        override fun read(uri: Uri): String? = if (failReads) throw IOException("leitura falhou") else inner.read(uri)
        override fun readBytes(uri: Uri): ByteArray? = if (failReads) throw IOException("leitura falhou") else inner.readBytes(uri)
        override fun overwrite(uri: Uri, json: String) {
            writes++
            written += json
            when {
                killOnWrite -> {
                    killOnWrite = false
                    inner.overwrite(uri, json.take(json.length / 2))
                    throw Killed()
                }
                partialWrites > 0 -> {
                    partialWrites--
                    inner.overwrite(uri, json.take(json.length / 2))
                }
                errorAfterWrite > 0 -> {
                    errorAfterWrite--
                    inner.overwrite(uri, json)
                    throw IOException("a nuvem respondeu com erro depois de gravar tudo")
                }
                else -> inner.overwrite(uri, json)
            }
        }
        override fun create(treeUri: Uri, name: String, json: String): Uri =
            if (partialWrites > 0) {
                partialWrites--
                inner.create(treeUri, name, json.take(json.length / 2))
            } else inner.create(treeUri, name, json)
        /** Quantas exclusões ainda falham (o app de arquivos recusou apagar). */
        var failDeletes = 0
        override fun delete(uri: Uri) {
            if (failDeletes > 0) {
                failDeletes--
                throw IOException("não deu para apagar")
            }
            inner.delete(uri)
        }
    }

    /** A nuvem com um backup deste celular gravado (o que tem que sobreviver). */
    private suspend fun cloudWithBackup(r: AutoBackupRunner = runner): Uri {
        addExpense(1_000)
        File(dir, "nuvem.json").writeText("")
        val doc = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/nuvem.json")
        c.autoBackup.setTarget(BackupTarget.CLOUD, doc.toString(), "nuvem.json")
        c.autoBackup.setEnabled(true)
        assertEquals(BackupStatus.WRITTEN, r.run(force = false).single().status)
        addExpense(2_000)
        now += 25 * hour
        return doc
    }

    private fun cloudBytes() = File(dir, "nuvem.json").readBytes()

    /**
     * ERR-097 (auditoria do backup 6): a nuvem que esvazia o arquivo e falha na gravação. Antes a cópia anterior ficava só
     * na memória: a nuvem ficava vazia e nada sobrava. Agora ela fica inteira neste celular, sobrevive a reabrir o app,
     * aparece em Ajustes e só sai depois de um backup novo conferido. ERR-104 (reauditoria do backup 10): esse backup novo
     * não é gravado sozinho; a pessoa confere o lugar e decide.
     */
    @Test fun nuvemGuardaACopiaNoCelularAntesDeSubstituir() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()

        TestDocsProvider.truncateFails = 99
        val r = runner.run(force = false).single()
        TestDocsProvider.truncateFails = 0
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, r.message)
        assertEquals("a nuvem ficou vazia (é o pior caso)", 0, cloudBytes().size)
        val kept = recovery.find(doc.toString())
        assertNotNull("a cópia anterior ficou guardada neste celular", kept)
        assertTrue(old.contentEquals(recovery.bytes(kept!!)))
        assertEquals(1, Backup.import(String(recovery.bytes(kept)!!)).snapshot.txs.size)

        // O app foi fechado e aberto de novo: a cópia continua lá, conferida, e é oferecida (sem precisar da nuvem).
        val reopened = BackupRecovery(recoveryDir)
        assertEquals(listOf(doc.toString()), reopened.offered().map { it.uri })
        assertTrue(old.contentEquals(reopened.bytes(reopened.find(doc.toString())!!)))

        // A próxima conferência não grava sozinha: a cópia continua guardada e o destino espera a pessoa.
        now += hour
        val held = restart().run(force = false).single()
        assertEquals(BackupStatus.HELD, held.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, held.message)
        assertEquals(0, cloudBytes().size)
        assertNotNull(BackupRecovery(recoveryDir).find(doc.toString()))

        // A pessoa confere o lugar e decide: o backup novo é gravado e só então a cópia sai.
        val decided = restart()
        decided.adopt(BackupTarget.CLOUD, decided.look(BackupTarget.CLOUD, doc, FolderMode.COPIES).seen)
        assertEquals(BackupStatus.WRITTEN, decided.run(force = false).single().status)
        assertEquals(2, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))
        assertTrue(BackupRecovery(recoveryDir).all().isEmpty())
    }

    /** ERR-097 (auditoria do backup 6): sem conseguir ler o backup que está na nuvem, nada é gravado (antes, gravava assim mesmo). */
    @Test fun nuvemNaoMexeSeNaoDerParaLerOBackupAnterior() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()
        val faulty = Faulty(SafBackupStorage(ctx)).apply { failReads = true }
        TestDocsProvider.truncateFails = 99 // se tentasse gravar, a nuvem ficaria vazia
        val r = restart(faulty).run(force = false).single()
        TestDocsProvider.truncateFails = 0
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals(BackupErrors.CANT_CHECK, r.message)
        assertEquals(0, faulty.writes)
        assertTrue("o backup da nuvem continua inteiro", old.contentEquals(cloudBytes()))
        assertNull(recovery.find(doc.toString()))
    }

    /** ERR-097 (auditoria do backup 6): sem conseguir guardar a cópia neste celular (sem espaço), a nuvem não é tocada. */
    @Test fun nuvemNaoMexeSeNaoDerParaGuardarACopia() = runBlocking {
        cloudWithBackup()
        val old = cloudBytes()
        recoveryDir.deleteRecursively()
        recoveryDir.writeText("um arquivo no lugar da pasta: nada pode ser guardado ali")
        val faulty = Faulty(SafBackupStorage(ctx))
        val r = restart(faulty).run(force = false).single()
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals(BackupErrors.CANT_PRESERVE, r.message)
        assertEquals(0, faulty.writes)
        assertTrue(old.contentEquals(cloudBytes()))
    }

    /**
     * ERR-097 (auditoria do backup 6): o app fechado no meio da gravação (a nuvem com a metade do arquivo novo). Ao abrir de
     * novo, a cópia guardada é a que vale (nunca a metade que ficou na nuvem). ERR-104 (reauditoria do backup 10): a metade
     * é reconhecida pelo conteúdo (o começo exato da tentativa deste celular, nunca pela data de dentro), e mesmo assim
     * nada é gravado sozinho por cima dela (antes, a cópia voltava sozinha): o destino espera a pessoa decidir.
     */
    @Test fun nuvemAppFechadoNoMeioGuardaACopia() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()
        val faulty = Faulty(SafBackupStorage(ctx)).apply { killOnWrite = true }
        try {
            restart(faulty).run(force = false)
            throw AssertionError("o app devia ter sido fechado no meio")
        } catch (_: Killed) {
        }
        val half = cloudBytes()
        assertTrue("a nuvem ficou com a metade do backup novo", half.isNotEmpty() && !half.contentEquals(old))
        val reopened = BackupRecovery(recoveryDir)
        assertTrue(old.contentEquals(reopened.bytes(reopened.find(doc.toString())!!)))
        assertEquals(1, reopened.offered().size)

        // Reaberto: nada é gravado sozinho por cima da metade (nem a cópia de volta, nem o backup de novo).
        now += hour
        val writes = faulty.writes
        val r = restart(faulty).run(force = false).single()
        assertEquals(BackupStatus.HELD, r.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, r.message)
        assertEquals(BackupStatus.HELD, restart(faulty).run(force = true).single().status)
        assertEquals("nenhuma gravação automática depois da falha", writes, faulty.writes)
        assertTrue("a metade continua lá, como estava", half.contentEquals(cloudBytes()))
        assertTrue(old.contentEquals(BackupRecovery(recoveryDir).let { it.bytes(it.find(doc.toString())!!) }))

        // A pessoa confere o lugar e decide: o backup novo é gravado e só então a cópia sai.
        val decided = restart()
        val look = decided.look(BackupTarget.CLOUD, doc, FolderMode.COPIES)
        assertEquals(BackupPolicy.sha(half), look.seen)
        decided.adopt(BackupTarget.CLOUD, look.seen)
        assertEquals(BackupStatus.WRITTEN, decided.run(force = false).single().status)
        assertEquals(2, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))
    }

    /**
     * ERR-097 (auditoria do backup 6): a nuvem que grava só a metade e não avisa. Antes o Cryo dava por gravado; agora lê
     * de volta e a cópia anterior fica guardada neste celular. ERR-104 (reauditoria do backup 10): nada é devolvido
     * sozinho por cima (antes, a cópia voltava para a nuvem e o backup seguinte gravava sozinho): a metade fica como está
     * até a pessoa conferir e decidir.
     */
    @Test fun nuvemGravacaoPelaMetadeSemErro() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()
        val faulty = Faulty(SafBackupStorage(ctx)).apply { partialWrites = 1 }
        val r = restart(faulty).run(force = false).single()
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, r.message)
        assertEquals("só a gravação do backup novo (nada foi devolvido por cima)", 1, faulty.writes)
        val half = cloudBytes()
        assertTrue("a nuvem ficou com a metade", half.isNotEmpty() && !half.contentEquals(old))
        assertTrue(old.contentEquals(BackupRecovery(recoveryDir).let { it.bytes(it.find(doc.toString())!!) }))

        now += hour
        assertEquals(BackupStatus.HELD, restart(faulty).run(force = false).single().status)
        assertEquals(BackupStatus.HELD, restart(faulty).run(force = true).single().status)
        assertEquals(1, faulty.writes)
        assertTrue(half.contentEquals(cloudBytes()))

        val decided = restart()
        decided.adopt(BackupTarget.CLOUD, decided.look(BackupTarget.CLOUD, doc, FolderMode.COPIES).seen)
        assertEquals(BackupStatus.WRITTEN, decided.run(force = false).single().status)
        assertEquals(2, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))
    }

    /**
     * ERR-097 (auditoria do backup 6): com a cópia guardada esperando, outro celular grava um backup na nuvem. O Cryo
     * não substitui (nem com o botão): a versão do outro fica, e a cópia deste celular também.
     */
    @Test fun nuvemMudadaPorOutroCelularNaoESubstituidaSozinha() = runBlocking {
        val doc = cloudWithBackup()
        TestDocsProvider.truncateFails = 99
        assertEquals(BackupErrors.KEPT_ON_PHONE, runner.run(force = false).single().message)
        TestDocsProvider.truncateFails = 0
        val other = Backup.export(c.repo.loadOnce(), exportedAt = now + 5 * hour)
        File(dir, "nuvem.json").writeText(other)

        now += hour
        val r = restart().run(force = false).single()
        assertEquals(BackupStatus.HELD, r.status)
        assertEquals(BackupErrors.CHANGED_CLOUD, r.message)
        assertEquals(BackupStatus.HELD, restart().run(force = true).single().status)
        assertEquals(other, File(dir, "nuvem.json").readText())
        assertNotNull(BackupRecovery(recoveryDir).find(doc.toString()))
    }

    /** ERR-097 (auditoria do backup 6): um backup trancado com a senha é guardado trancado (nada é aberto para virar cópia). */
    @Test fun nuvemCopiaDeBackupTrancadoContinuaTrancada() = runBlocking {
        Vault.softwareWrapForTests = true
        ctx.getSharedPreferences("cryo_backup_lock_teste", 0).edit().clear().commit()
        val protection = BackupProtection(ctx, sandbox = true, vault = Vault(ctx, "cryo-auditoria-090"))
        assertTrue(protection.enable("senha forte".toCharArray(), iterations = 1_000))
        val locked = AutoBackupRunner(c.repo, c.autoBackup, SafBackupStorage(ctx), recovery, clock = { now }, zone = { zone }, protection = protection)
        val doc = cloudWithBackup(locked)
        val old = cloudBytes()
        assertTrue(BackupCrypto.isEncrypted(String(old)))

        TestDocsProvider.truncateFails = 99
        assertEquals(BackupErrors.KEPT_ON_PHONE, locked.run(force = false).single().message)
        TestDocsProvider.truncateFails = 0
        val kept = recovery.bytes(recovery.find(doc.toString())!!)!!
        assertTrue("exatamente os bytes trancados de antes", old.contentEquals(kept))
        // ERR-104: inclusive a tentativa guardada à parte (o backup novo que ia ser gravado), que também vai trancada.
        val files = recoveryDir.walkTopDown().filter { it.isFile }.toList()
        assertTrue("a cópia e a tentativa estão lá", files.size >= 3)
        files.forEach { f -> assertFalse("${f.name} tem dado aberto", f.readText().contains("Gasto")) }
    }

    /**
     * ERR-097 (auditoria do backup 6): uma cópia que sobrou de uma substituição que já terminou (o app fechou entre conferir
     * o backup novo e apagar a cópia) não toma o lugar do backup mais novo. ERR-104 (reauditoria do backup 10): nada volta
     * sozinho para a nuvem; a cópia que fica guardada depois da falha é a do backup conferido por último, nunca a velha.
     */
    @Test fun nuvemCopiaVelhaNaoVoltaNoLugarDaNova() = runBlocking {
        val doc = cloudWithBackup()
        val newer = cloudBytes()
        val st = c.autoBackup.current().cloud
        recovery.save(doc.toString(), "nuvem.json", "{\"app\":\"Cryo\",\"velho\":true}".toByteArray(), at = now - 50 * hour, base = (st.singleAt ?: 0) - 1)

        TestDocsProvider.truncateFails = 1
        val r = runner.run(force = false).single()
        TestDocsProvider.truncateFails = 0
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, r.message)
        assertEquals("nada foi devolvido sozinho para a nuvem", 0, cloudBytes().size)
        assertTrue(
            "a cópia guardada é a do backup conferido por último, não a velha",
            newer.contentEquals(recovery.bytes(recovery.find(doc.toString())!!)),
        )
    }

    /**
     * ERR-097 (auditoria do backup 6): o cryo-backup.json da pasta danificado (a substituição caiu no meio ou o app fechou),
     * com o backup novo inteiro ao lado. Antes, escolher a pasta só dizia "está danificado" e oferecia substituir; agora o
     * backup ao lado é oferecido para restaurar.
     */
    @Test fun pastaOfereceOBackupInteiroAoLadoDoArquivoDanificado() = runBlocking {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        addExpense(2_000)
        now += 25 * hour
        TestDocsProvider.truncateFails = 1
        TestDocsProvider.truncateFailsOnly = BackupPolicy.SINGLE_NAME
        assertEquals(BackupStatus.FAILED, runner.run(force = false).single().status)
        TestDocsProvider.truncateFailsOnly = null
        val side = names().single(BackupPolicy::isSide)

        // Celular novo (ou dados apagados): o cryo-backup.json está vazio, e o backup inteiro está ao lado.
        c.repo.eraseAll()
        c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
        val empty = runner.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE) as PlaceCheck.HasBackup
        assertEquals(side, empty.side)
        assertEquals(2, empty.found.txs)
        assertFalse("restaurar ou usar a pasta não apaga o backup ao lado", empty.atRisk)

        // O app fechou no meio: o cryo-backup.json ficou com o começo de um backup (não abre).
        val full = File(dir, side).readText()
        File(dir, BackupPolicy.SINGLE_NAME).writeText(full.take(full.length / 3))
        val broken = runner.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE) as PlaceCheck.HasBackup
        assertEquals(side, broken.side)
        assertEquals(2, broken.found.txs)

        // Sem o backup ao lado, continua pedindo confirmação para substituir o danificado.
        File(dir, side).delete()
        assertEquals(PlaceCheck.CantRead(BackupErrors.DAMAGED), runner.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE))
    }

    /**
     * ERR-097 (auditoria do backup 6): as cópias ao lado (e as antigas) só saem depois que o arquivo novo é lido de volta
     * inteiro. Antes, um cryo-backup.json novo gravado pela metade sem erro apagava o único backup inteiro (o do lado).
     */
    @Test fun pastaSoArrumaDepoisDeConferirOArquivoNovo() = runBlocking {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        addExpense(2_000)
        now += 25 * hour
        TestDocsProvider.truncateFails = 1
        TestDocsProvider.truncateFailsOnly = BackupPolicy.SINGLE_NAME
        assertEquals(BackupStatus.FAILED, runner.run(force = false).single().status)
        TestDocsProvider.truncateFailsOnly = null
        val side = names().single(BackupPolicy::isSide)
        val whole = File(dir, side).readText()
        File(dir, BackupPolicy.SINGLE_NAME).delete() // o vazio sumiu (apagado à mão, ou pelo app de arquivos)

        // O cryo-backup.json novo sai pela metade, sem erro: o Cryo confere, apaga o pedaço e não toca no do lado.
        val faulty = Faulty(SafBackupStorage(ctx)).apply { partialWrites = 1 }
        now += hour
        assertEquals(BackupStatus.FAILED, restart(faulty).run(force = false).single().status)
        assertEquals(listOf(side), names())
        assertEquals(whole, File(dir, side).readText())

        // Inteiro, aí sim a pasta é arrumada.
        now += hour
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        assertEquals(listOf(BackupPolicy.SINGLE_NAME), names())
        assertEquals(2, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)

        // Guardando várias cópias: uma cópia nova pela metade não empurra as antigas para fora.
        c.autoBackup.setFolderMode(FolderMode.COPIES)
        c.autoBackup.setKeep(1)
        now += 25 * hour
        addExpense(3_000)
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        val firstCopy = copies().single()
        faulty.partialWrites = 1
        now += 25 * hour
        addExpense(4_000)
        assertEquals(BackupStatus.FAILED, restart(faulty).run(force = false).single().status)
        assertEquals(listOf(firstCopy), copies())
    }

    /**
     * ERR-097 (auditoria do backup 6): o cryo-backup.json não abriu e a pessoa decidiu substituí-lo. Isso vale só para ele:
     * o backup que outro celular deixou ao lado (com outros dados) não é apagado na arrumação. Antes, a marca de
     * "substituir o que estiver lá" também fazia o do lado parecer deste celular. ERR-104 (reauditoria do backup 10): a
     * decisão vale para o conteúdo exato que a pessoa viu, e um arquivo ao lado só é deste celular pelo conteúdo (nunca
     * pelo formato do nome nem pela data).
     */
    @Test fun pastaNaoApagaOBackupQueOutroCelularDeixouAoLado() = runBlocking {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = now - 200 * hour)
        File(dir, BackupPolicy.SINGLE_NAME).writeText("{\"app\":\"Cryo\" ... não abre")
        val side = "cryo-backup-2026-09-20-101010-new.json"
        File(dir, side).writeText(theirs)

        val look = runner.look(BackupTarget.FOLDER, tree, FolderMode.REPLACE)
        assertEquals(BackupPolicy.sha(File(dir, BackupPolicy.SINGLE_NAME).readBytes()), look.seen)
        runner.adopt(BackupTarget.FOLDER, look.seen)

        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(1, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
        assertEquals("o backup do outro celular continua ao lado", theirs, File(dir, side).readText())
    }

    /* ===================== ERR-102 a ERR-104 (auditoria do backup 7, a Maçã) ===================== */

    /**
     * Uma nuvem que para no meio da gravação até o teste deixar seguir: é o "nesse meio-tempo" (a pessoa confirma o
     * descarte enquanto o backup grava). Ao seguir, a gravação esvazia o arquivo e cai, como o "wt" que falha.
     */
    private class Paused(private val inner: BackupStorage) : BackupStorage by inner {
        val writing = CountDownLatch(1)
        val proceed = CountDownLatch(1)
        override fun overwrite(uri: Uri, json: String) {
            writing.countDown()
            check(proceed.await(20, TimeUnit.SECONDS)) { "o teste não deixou a gravação seguir" }
            inner.overwrite(uri, "")
            throw IOException("a nuvem caiu no meio")
        }
    }

    /**
     * ERR-102 (auditoria do backup 7): a pessoa confirma "Descartar" enquanto o backup grava na nuvem (a confirmação
     * estava aberta quando ele começou). Antes, a cópia saía na hora, no meio da gravação: se a nuvem caísse, o único
     * backup inteiro se perdia. Agora o descarte espera a vez do backup e, quando ela chega, a cópia já não é a que a
     * pessoa viu (o backup a usou): nada é apagado. ERR-104 (reauditoria do backup 10): a gravação que cai não devolve
     * nada sozinha para a nuvem; a cópia continua guardada neste celular.
     */
    @Test fun descartarEsperaOBackupQueUsaACopia() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()
        TestDocsProvider.truncateFails = 99
        assertEquals(BackupErrors.KEPT_ON_PHONE, runner.run(force = false).single().message)
        TestDocsProvider.truncateFails = 0
        // A pessoa conferiu o lugar e decidiu continuar (é o que faz o backup voltar a gravar ali)...
        runner.adopt(BackupTarget.CLOUD, runner.look(BackupTarget.CLOUD, doc, FolderMode.COPIES).seen)
        val seen = recovery.offered().single() // ...e, em Ajustes, a confirmação de descartar ficou aberta

        val paused = Paused(SafBackupStorage(ctx))
        val r = AutoBackupRunner(c.repo, c.autoBackup, paused, recovery, clock = { now }, zone = { zone })
        now += hour
        val backup = async(Dispatchers.IO) { r.run(force = false).single() }
        assertTrue("o backup chegou à gravação", paused.writing.await(20, TimeUnit.SECONDS))
        val discard = async(Dispatchers.IO) { r.discard(seen) }
        delay(500)
        assertFalse("o descarte espera o backup terminar", discard.isCompleted)
        assertNotNull("a cópia que protege a gravação continua lá", recovery.find(doc.toString()))

        paused.proceed.countDown()
        assertEquals(BackupStatus.FAILED, backup.await().status)
        assertEquals("nada voltou sozinho para a nuvem", 0, cloudBytes().size)
        assertEquals("o backup usou a cópia: a confirmação antiga não apaga nada", BackupRecovery.Discard.CHANGED, discard.await())
        assertTrue("a única cópia boa continua guardada", old.contentEquals(recovery.bytes(recovery.find(doc.toString())!!)))
    }

    /**
     * ERR-102 (auditoria do backup 7): o descarte só apaga a cópia exata que a pessoa viu. Se um backup a usou nesse
     * meio-tempo (e caiu de novo: ela continua sendo a única cópia boa) ou guardou uma mais nova no lugar, a confirmação
     * antiga não apaga nada. Antes, apagava "a cópia deste arquivo", fosse qual fosse.
     */
    @Test fun descartarSoApagaACopiaQueAPessoaViu() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()
        TestDocsProvider.truncateFails = 99
        assertEquals(BackupErrors.KEPT_ON_PHONE, runner.run(force = false).single().message)
        val seen = recovery.offered().single()

        // A confirmação estava aberta e um backup começou: passou pela cópia e segurou de novo (ERR-104: depois de uma
        // falha, nada é gravado sozinho; a nuvem continua sem o backup), e ela continua sendo a única cópia boa.
        now += hour
        val again = runner.run(force = false).single()
        assertEquals(BackupStatus.HELD, again.status)
        assertEquals(BackupErrors.KEPT_ON_PHONE, again.message)
        TestDocsProvider.truncateFails = 0
        assertEquals(BackupRecovery.Discard.CHANGED, runner.discard(seen))
        val kept = recovery.find(doc.toString())
        assertNotNull("a única cópia boa continua guardada", kept)
        assertTrue(old.contentEquals(recovery.bytes(kept!!)))

        // Uma cópia mais nova tomou o lugar da que a pessoa viu: também não sai.
        val fresh = recovery.offered().single()
        val newer = "{\"app\":\"Cryo\",\"mais nova\":true}".toByteArray()
        recovery.save(doc.toString(), "nuvem.json", newer, at = now + 1, base = fresh.base)
        assertEquals(BackupRecovery.Discard.CHANGED, runner.discard(fresh))
        assertTrue(newer.contentEquals(recovery.bytes(recovery.find(doc.toString())!!)))

        // Um backup em andamento: a cópia que ele está usando nunca sai (nem chamando direto, sem esperar a vez).
        val newest = recovery.offered().single()
        recovery.protecting(doc.toString()) { assertEquals(BackupRecovery.Discard.IN_USE, recovery.discard(newest)) }
        assertNotNull(recovery.find(doc.toString()))

        // A de agora, confirmada sem nada no meio, sai; e a que já saiu responde que já tinha saído.
        val current = recovery.offered().single()
        assertEquals(BackupRecovery.Discard.DONE, runner.discard(current))
        assertNull(recovery.find(doc.toString()))
        assertEquals(BackupRecovery.Discard.GONE, runner.discard(current))
    }

    /** RF-SEG-03: a proteção com senha ligada, para os testes do backup trancado. */
    private fun protectionOn(alias: String): BackupProtection {
        Vault.softwareWrapForTests = true
        ctx.getSharedPreferences("cryo_backup_lock_teste", 0).edit().clear().commit()
        val p = BackupProtection(ctx, sandbox = true, vault = Vault(ctx, alias))
        assertTrue(p.enable("senha forte".toCharArray(), iterations = 1_000))
        return p
    }

    /**
     * A pasta com o backup trancado deste celular e, ao lado, o backup novo (trancado e inteiro) de uma substituição que
     * caiu no meio; depois, os dados do celular apagados (um celular novo, com a mesma senha). Devolve o nome do lado.
     */
    private suspend fun folderWithLockedSide(locked: AutoBackupRunner): String {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, locked.run(force = false).single().status)
        addExpense(2_000)
        now += 25 * hour
        TestDocsProvider.truncateFails = 1
        TestDocsProvider.truncateFailsOnly = BackupPolicy.SINGLE_NAME
        assertEquals(BackupStatus.FAILED, locked.run(force = false).single().status)
        TestDocsProvider.truncateFailsOnly = null
        val side = names().single(BackupPolicy::isSide)
        assertTrue(BackupCrypto.isEncrypted(File(dir, side).readText()))
        c.repo.eraseAll()
        c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
        return side
    }

    /**
     * ERR-103 (auditoria do backup 7): o cryo-backup.json trancado com a senha ficou cortado no meio (o app fechou com o
     * campo "cipher" já gravado e os dados pela metade), com o backup novo inteiro ao lado. Antes, todo backup trancado
     * que não abria era tomado por "protegido com outra senha": a procura parava ali e escondia o backup do lado. Agora o
     * cortado (ou mexido) é "danificado" e o backup do lado é oferecido para restaurar, como num backup aberto.
     */
    @Test fun pastaTrancadaECortadaOfereceOBackupAoLado() = runBlocking {
        val locked = restart(protection = protectionOn("cryo-auditoria-103a"))
        val side = folderWithLockedSide(locked)
        val whole = File(dir, side).readText()
        File(dir, BackupPolicy.SINGLE_NAME).writeText(whole.take(whole.length / 2))
        assertTrue("o começo cortado ainda parece trancado", BackupCrypto.isEncrypted(File(dir, BackupPolicy.SINGLE_NAME).readText()))

        val check = locked.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE) as PlaceCheck.HasBackup
        assertEquals(side, check.side)
        assertEquals(2, check.found.txs)
        assertFalse("não é de outra senha: está danificado", check.sideLocked)
        assertFalse("restaurar ou usar a pasta não apaga o backup ao lado", check.atRisk)

        // Inteiro e com a senha deste celular, mas mexido (um caractere trocado nos dados): também é danificado.
        val env = JSONObject(whole)
        val data = env.getString("data").toCharArray()
        val i = data.size / 2
        data[i] = if (data[i] == 'A') 'B' else 'A'
        File(dir, BackupPolicy.SINGLE_NAME).writeText(env.put("data", String(data)).toString())
        assertEquals(side, (locked.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE) as PlaceCheck.HasBackup).side)

        // Sem o backup ao lado: "danificado" (antes, "protegido com outra senha": a pessoa ia atrás de uma senha que não existe).
        File(dir, side).delete()
        assertEquals(PlaceCheck.CantRead(BackupErrors.DAMAGED), locked.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE))
    }

    /**
     * ERR-103 (auditoria do backup 7): o cryo-backup.json está inteiro, mas trancado com outra senha (a senha mudou no
     * meio do caminho), e o backup novo, com a senha de agora, ficou inteiro ao lado. O aviso da senha continua (se a
     * pessoa seguir, o arquivo é substituído), e o backup do lado é oferecido. Sem ele, fica só o aviso de sempre.
     */
    @Test fun pastaComOutraSenhaTambemOlhaOBackupAoLado() = runBlocking {
        val locked = restart(protection = protectionOn("cryo-auditoria-103b"))
        val side = folderWithLockedSide(locked)
        val otherKey = BackupCrypto.deriveKey("outra senha".toCharArray(), BackupCrypto.newSalt(), iterations = 1_000)
        val at = now - 300 * hour
        File(dir, BackupPolicy.SINGLE_NAME).writeText(BackupCrypto.encrypt(Backup.export(c.repo.loadOnce(), exportedAt = at), otherKey, exportedAt = at))

        val check = locked.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE) as PlaceCheck.HasBackup
        assertEquals(side, check.side)
        assertEquals(2, check.found.txs)
        assertTrue("o aviso da outra senha continua", check.sideLocked)
        assertTrue("seguir por aqui substitui o arquivo da outra senha (o botão diz \"Substituir\")", check.atRisk)

        File(dir, side).delete()
        assertEquals(PlaceCheck.CantRead(BackupErrors.LOCKED), locked.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE))
        // Seguimento (reauditoria do backup 10): bem formado não é conferido. Sem a senha, o aviso não promete que o
        // arquivo trancado está inteiro.
        assertTrue("o aviso não promete que o arquivo trancado está inteiro", BackupErrors.LOCKED.contains("Sem essa senha, não dá para conferir se ele está inteiro"))
    }

    /** A gravação na nuvem cai no meio e, nesse meio-tempo, outro celular grava lá um backup inteiro dele ([theirs]). */
    private class OtherPhoneWrites(private val inner: BackupStorage, private val file: File, private val theirs: String) : BackupStorage by inner {
        /** Gravações depois da que caiu: seria o Cryo gravando de novo, sozinho, por cima do backup do outro celular. */
        var putBacks = 0
        private var first = true
        override fun overwrite(uri: Uri, json: String) {
            if (!first) {
                putBacks++
                inner.overwrite(uri, json)
                return
            }
            first = false
            inner.overwrite(uri, json.take(json.length / 2))
            file.writeText(theirs)
            throw IOException("a nuvem caiu no meio")
        }
    }

    /**
     * ERR-104 (auditoria do backup 7): a gravação na nuvem caiu e, nesse meio-tempo, outro celular gravou lá um backup
     * inteiro. Antes, o Cryo devolvia a cópia de antes por cima e o backup do outro celular se perdia. Agora é um
     * conflito: nada é gravado, a cópia de antes fica neste celular (oferecida em Ajustes) e a pessoa decide; até lá, o
     * backup automático segura (nem o botão substitui).
     */
    @Test fun nuvemDevolverACopiaNaoApagaOBackupDeOutroCelular() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()
        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = now + 3 * hour)
        val storage = OtherPhoneWrites(SafBackupStorage(ctx), File(dir, "nuvem.json"), theirs)
        val r = restart(storage).run(force = false).single()
        assertEquals(BackupStatus.FAILED, r.status)
        assertEquals(BackupErrors.CLOUD_CONFLICT, r.message)
        assertEquals("nada foi gravado por cima do backup do outro celular", 0, storage.putBacks)
        assertEquals(theirs, File(dir, "nuvem.json").readText())
        val reopened = BackupRecovery(recoveryDir)
        assertTrue("a cópia de antes ficou neste celular", old.contentEquals(reopened.bytes(reopened.offered().single())))

        now += hour
        assertEquals(BackupStatus.HELD, restart().run(force = false).single().status)
        assertEquals(BackupStatus.HELD, restart().run(force = true).single().status)
        assertEquals(theirs, File(dir, "nuvem.json").readText())
        assertNotNull(BackupRecovery(recoveryDir).find(doc.toString()))
    }

    /**
     * ERR-104 (auditoria do backup 7 e reauditoria do backup 10): a pessoa conferiu o arquivo e decidiu substituí-lo, e a
     * primeira gravação caiu com outro celular gravando nesse meio-tempo. A decisão valia para o conteúdo exato que ela
     * viu (que é a cópia guardada), não para o backup que chegou depois: ele fica, e o backup automático segura (nem o
     * botão grava). Antes da reauditoria, sem conseguir ler o arquivo, a decisão era "substituir o que estiver lá";
     * agora, sem ler o arquivo inteiro, não há decisão possível.
     */
    @Test fun nuvemConflitoDepoisDeDecidirSubstituirOQueEstivesseLa() = runBlocking {
        addExpense(1_000)
        val before = Backup.export(c.repo.loadOnce(), exportedAt = now - 500 * hour)
        File(dir, "nuvem.json").writeText(before)
        val doc = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/nuvem.json")
        c.autoBackup.setTarget(BackupTarget.CLOUD, doc.toString(), "nuvem.json")
        c.autoBackup.setEnabled(true)
        val seenSha = BackupPolicy.sha(before.toByteArray())
        val look = runner.look(BackupTarget.CLOUD, doc, FolderMode.COPIES)
        assertEquals(seenSha, look.seen)
        runner.adopt(BackupTarget.CLOUD, look.seen)

        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = now + 3 * hour)
        val storage = OtherPhoneWrites(SafBackupStorage(ctx), File(dir, "nuvem.json"), theirs)
        assertEquals(BackupErrors.CLOUD_CONFLICT, restart(storage).run(force = false).single().message)
        assertEquals(0, storage.putBacks)
        assertEquals(theirs, File(dir, "nuvem.json").readText())
        assertEquals("a decisão continua valendo só para o que a pessoa viu", seenSha, c.autoBackup.current().cloud.adoptSha)
        assertEquals("a cópia guardada é a do que estava lá quando a pessoa decidiu", before, BackupRecovery(recoveryDir).let { String(it.bytes(it.find(doc.toString())!!)!!) })

        now += hour
        val held = restart().run(force = false).single()
        assertEquals(BackupStatus.HELD, held.status)
        assertEquals(BackupErrors.CHANGED_CLOUD, held.message)
        assertEquals(BackupStatus.HELD, restart().run(force = true).single().status)
        assertEquals(theirs, File(dir, "nuvem.json").readText())

        // Sem conseguir ler o arquivo inteiro, não há o que decidir: a conferência diz por quê e nada passa a valer.
        val blind = restart(Faulty(SafBackupStorage(ctx)).apply { failReads = true })
        val unread = blind.look(BackupTarget.CLOUD, doc, FolderMode.COPIES)
        assertEquals(PlaceCheck.Unreachable(BackupErrors.CANT_READ), unread.check)
        assertNull(unread.seen)
        blind.adopt(BackupTarget.CLOUD, unread.seen)
        assertEquals(seenSha, c.autoBackup.current().cloud.adoptSha)
        assertEquals(BackupStatus.HELD, restart().run(force = true).single().status)
        assertEquals(theirs, File(dir, "nuvem.json").readText())
    }

    /**
     * ERR-104 (reauditoria do backup 10): o que prova que um arquivo pode ser substituído. Sempre o conteúdo inteiro, lido
     * agora; a data de dentro nunca prova nada (antes, um arquivo com a data do último backup deste celular, ou de uma
     * tentativa dele, contava como dele, fosse qual fosse o resto).
     */
    @Test fun regrasDaProvaPeloConteudo() = runBlocking {
        addExpense(100)
        val mine = Backup.export(c.repo.loadOnce(), exportedAt = 500).toByteArray()
        addExpense(200)
        val sameDate = Backup.export(c.repo.loadOnce(), exportedAt = 500).toByteArray()
        assertFalse(mine.contentEquals(sameDate))
        val sha = BackupPolicy.sha(mine)
        fun proof(remote: ByteArray, s: BackupTargetState, copySha: String? = null, attempt: ByteArray? = null) =
            BackupPolicy.proofOf(remote, s, copySha, { attempt })

        // Um arquivo deste celular: só o conteúdo exato. A mesma data com outro conteúdo é outra coisa.
        assertEquals(BackupPolicy.Proof.MINE, proof(mine, BackupTargetState(lastSha = sha, singleAt = 500)))
        assertNull("a mesma data não prova nada", proof(sameDate, BackupTargetState(lastSha = sha, singleAt = 500)))
        assertEquals("um dos últimos que ele gravou", BackupPolicy.Proof.MINE, proof(mine, BackupTargetState(mine = listOf("outro", sha))))
        assertNull("um byte a mais já é outro arquivo", proof(mine + ' '.code.toByte(), BackupTargetState(lastSha = sha)))

        // A decisão da pessoa: só o que ela viu.
        assertEquals(BackupPolicy.Proof.ADOPTED, proof(sameDate, BackupTargetState(adoptSha = BackupPolicy.sha(sameDate))))
        assertNull("a decisão vale só para o que ela viu", proof(sameDate, BackupTargetState(adoptSha = sha, singleAt = 500)))
        assertEquals(BackupPolicy.Proof.ADOPTED, proof(ByteArray(0), BackupTargetState(adoptSha = BackupPolicy.NOTHING)))
        assertNull("ela viu o lugar vazio; agora tem um backup lá", proof(mine, BackupTargetState(adoptSha = BackupPolicy.NOTHING)))

        // A cópia guardada e o que foi provado logo antes da última tentativa.
        assertEquals(BackupPolicy.Proof.SAME_AS_COPY, proof(mine, BackupTargetState(), copySha = sha))
        assertEquals(BackupPolicy.Proof.PROVEN, proof(mine, BackupTargetState(provenSha = sha)))

        // Vazio: não há o que perder.
        assertEquals(BackupPolicy.Proof.EMPTY, proof(ByteArray(0), BackupTargetState()))
        assertEquals(BackupPolicy.Proof.EMPTY, proof(" \n\t\r".toByteArray(), BackupTargetState()))

        // A metade de uma gravação deste celular: o começo exato da tentativa guardada, nunca a data.
        val half = mine.copyOf(mine.size / 2)
        assertEquals(BackupPolicy.Proof.OUR_PARTIAL, proof(half, BackupTargetState(), attempt = mine))
        assertNull("sem a tentativa guardada, a metade não prova nada", proof(half, BackupTargetState(lastSha = sha, singleAt = 500)))
        assertNull("o começo de outra coisa", proof("{\"app\":\"Outro\"".toByteArray(), BackupTargetState(), attempt = mine))
        assertTrue(BackupPolicy.isStrictPrefix(half, mine))
        assertFalse("o arquivo inteiro não é a metade dele", BackupPolicy.isStrictPrefix(mine, mine))
        assertFalse("vazio não é o começo de nada", BackupPolicy.isStrictPrefix(ByteArray(0), mine))
        assertFalse(BackupPolicy.isStrictPrefix(half.copyOf().also { it[it.size - 1] = (it[it.size - 1] + 1).toByte() }, mine))

        // O que nunca prova: outra senha, outro app, com a data que for.
        val key = BackupCrypto.deriveKey("outra senha".toCharArray(), BackupCrypto.newSalt(), iterations = 1_000)
        val sealed = BackupCrypto.encrypt(String(mine), key, 500).toByteArray()
        assertNull("trancado com outra senha", proof(sealed, BackupTargetState(lastSha = sha, singleAt = 500)))
        assertNull("não é do Cryo", proof("{\"app\":\"Outro\",\"exportedAt\":500}".toByteArray(), BackupTargetState(singleAt = 500)))

        // Quem vem da 1.9: a conferência pelos dados só quando nada mais prova, e só antes do primeiro backup desta versão.
        var asked = 0
        val legacy = BackupTargetState(lastHash = "dados", singleAt = 500)
        assertEquals(BackupPolicy.Proof.LEGACY, BackupPolicy.proofOf(mine, legacy, legacy = { asked++; true }))
        assertNull(BackupPolicy.proofOf(mine, legacy, legacy = { asked++; false }))
        assertNull(BackupPolicy.proofOf(mine, legacy.copy(lastSha = "outro"), legacy = { asked++; true }))
        assertEquals(BackupPolicy.Proof.MINE, BackupPolicy.proofOf(mine, legacy.copy(lastSha = sha), legacy = { asked++; true }))
        assertEquals(2, asked)
    }

    @Test fun arquivoAlteradoPorOutroCelularNaoESubstituido() = runBlocking {
        addExpense(100)
        File(dir, "nuvem.json").writeText("")
        val doc = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/nuvem.json")
        c.autoBackup.setTarget(BackupTarget.CLOUD, doc.toString(), "nuvem.json")
        c.autoBackup.setEnabled(true)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status) // arquivo vazio: nada a proteger

        // outro celular (ou app) grava no mesmo arquivo
        val other = Backup.export(c.repo.loadOnce(), exportedAt = now + 5 * hour)
        File(dir, "nuvem.json").writeText(other)
        addExpense(50)
        now += 25 * hour
        val r = runner.run(force = false).single()
        assertEquals(BackupStatus.HELD, r.status)
        assertEquals(BackupErrors.CHANGED_CLOUD, r.message)
        assertEquals(BackupStatus.HELD, runner.run(force = true).single().status) // nem o botão apaga a versão do outro
        assertEquals(other, File(dir, "nuvem.json").readText())

        // a pessoa conferiu o arquivo de novo e decidiu: grava, e o arquivo volta a ser deste celular
        runner.adopt(BackupTarget.CLOUD, runner.look(BackupTarget.CLOUD, doc, FolderMode.COPIES).seen)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        addExpense(10)
        now += 25 * hour
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)

        // ERR-104: o começo de um arquivo com a data do último backup deste celular não é dele (a data nunca prova nada;
        // antes, a data bastava para ele ser substituído)
        val lastAt = checkNotNull(c.autoBackup.current().cloud.lastAt)
        val fake = "{\n \"app\": \"Cryo\",\n \"version\": ${Backup.VERSION},\n \"exportedAt\": $lastAt,\n \"accou"
        File(dir, "nuvem.json").writeText(fake)
        addExpense(5)
        now += 25 * hour
        val fakeRun = runner.run(force = false).single()
        assertEquals(BackupStatus.HELD, fakeRun.status)
        assertEquals(BackupErrors.CHANGED_CLOUD, fakeRun.message)
        assertEquals(BackupStatus.HELD, runner.run(force = true).single().status)
        assertEquals(fake, File(dir, "nuvem.json").readText())

        // e a metade de verdade de uma gravação deste celular (num arquivo vazio) continua sendo dele, pelo conteúdo: o
        // começo exato da tentativa guardada. A gravação seguinte termina o trabalho.
        File(dir, "nuvem.json").writeText("")
        try {
            restart(Faulty(SafBackupStorage(ctx)).apply { killOnWrite = true }).run(force = false)
            throw AssertionError("o app devia ter sido fechado no meio")
        } catch (_: Killed) {
        }
        assertTrue(File(dir, "nuvem.json").length() > 0)
        assertNull("era vazio: não havia o que guardar", BackupRecovery(recoveryDir).find(doc.toString()))
        now += hour
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        assertEquals(4, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
    }

    /**
     * ERR-104 (reauditoria do backup 10): a decisão da pessoa vale só para o conteúdo exato que ela viu (antes, era o
     * começo do arquivo, ou "o que estiver lá" quando não dava para ler). Uma gravação que falha sem mexer no arquivo não
     * muda isso; se outro conteúdo aparece lá, o Cryo segura (nem o botão grava); se o que ela viu volta, a decisão volta
     * a valer, e some depois do backup gravado.
     */
    @Test fun decisaoValeSoParaOConteudoVisto() = runBlocking {
        addExpense(100)
        val seenText = Backup.export(c.repo.loadOnce(), exportedAt = 1L) // o que a pessoa viu
        File(dir, "nuvem.json").writeText(seenText)
        val doc = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/nuvem.json")
        c.autoBackup.setTarget(BackupTarget.CLOUD, doc.toString(), "nuvem.json")
        c.autoBackup.setEnabled(true)
        val look = runner.look(BackupTarget.CLOUD, doc, FolderMode.COPIES)
        assertEquals(BackupPolicy.sha(seenText.toByteArray()), look.seen)
        runner.adopt(BackupTarget.CLOUD, look.seen)

        // a primeira gravação falha sem mexer no arquivo: ele continua o que ela viu, e uma cópia igual não protege nada
        TestDocsProvider.failWrites = true
        val failed = try {
            runner.run(force = true).single()
        } finally {
            TestDocsProvider.failWrites = false
        }
        assertEquals(BackupStatus.FAILED, failed.status)
        assertEquals(seenText, File(dir, "nuvem.json").readText())
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))

        // enquanto isso, outro celular grava outra coisa no arquivo: a decisão não vale para ela
        val other = Backup.export(c.repo.loadOnce(), exportedAt = 2L)
        File(dir, "nuvem.json").writeText(other)
        now += hour
        val held = runner.run(force = false).single()
        assertEquals(BackupStatus.HELD, held.status)
        assertEquals(BackupErrors.CHANGED_CLOUD, held.message)
        assertEquals(BackupStatus.HELD, runner.run(force = true).single().status)
        assertEquals(other, File(dir, "nuvem.json").readText())

        // o que ela viu voltou: a decisão volta a valer, grava, e depois do backup gravado ela sai
        File(dir, "nuvem.json").writeText(seenText)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(1, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
        assertNull(c.autoBackup.current().cloud.adoptSha)
    }

    /**
     * ERR-104 (reauditoria do backup 10), furo 1: um arquivo que não dá para ler inteiro contava como "pode gravar" (um
     * arquivo maior que o limite de um backup era lido como vazio, e sem conseguir ler a pessoa podia decidir "substituir
     * o que estiver lá"). Agora a leitura que não termina (falhou, a nuvem sem conexão, maior que o limite) não prova
     * nada: nada é gravado, nem com o botão; a conferência do lugar diz o motivo e não deixa decidir sem ver.
     */
    @Test fun leituraQueNaoTerminaNaoGrava() = runBlocking {
        val doc = cloudWithBackup()
        val mine = cloudBytes()

        // A leitura falha (a nuvem sem conexão).
        val blind = Faulty(SafBackupStorage(ctx)).apply { failReads = true }
        TestDocsProvider.truncateFails = 99 // se tentasse gravar, a nuvem ficaria vazia
        try {
            for (force in listOf(false, true)) {
                val r = restart(blind).run(force = force).single()
                assertEquals(BackupStatus.FAILED, r.status)
                assertEquals(BackupErrors.CANT_CHECK, r.message)
            }
        } finally {
            TestDocsProvider.truncateFails = 0
        }
        assertEquals(0, blind.writes)
        assertTrue(mine.contentEquals(cloudBytes()))
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))
        val unread = restart(blind).look(BackupTarget.CLOUD, doc, FolderMode.COPIES)
        assertEquals(PlaceCheck.Unreachable(BackupErrors.CANT_READ), unread.check)
        assertNull("sem ler o arquivo inteiro, não há decisão possível", unread.seen)

        // Maior que um backup pode ser (a leitura para no limite, sem estourar a memória).
        java.io.RandomAccessFile(File(dir, "nuvem.json"), "rw").use { it.setLength(Backup.MAX_BYTES + 1L) }
        val faulty = Faulty(SafBackupStorage(ctx))
        now += hour
        for (force in listOf(false, true)) {
            val r = restart(faulty).run(force = force).single()
            assertEquals(BackupStatus.HELD, r.status)
            assertEquals(BackupErrors.TOO_BIG, r.message)
        }
        assertEquals(0, faulty.writes)
        assertEquals(Backup.MAX_BYTES + 1L, File(dir, "nuvem.json").length())
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))
        val big = restart().look(BackupTarget.CLOUD, doc, FolderMode.COPIES)
        assertEquals(PlaceCheck.Unreachable(BackupErrors.TOO_BIG), big.check)
        assertNull(big.seen)
        restart().adopt(BackupTarget.CLOUD, big.seen)
        assertNull("nada passou a poder ser substituído", c.autoBackup.current().cloud.adoptSha)
        assertEquals(BackupStatus.HELD, restart(faulty).run(force = true).single().status)
        assertEquals(0, faulty.writes)
        assertEquals(Backup.MAX_BYTES + 1L, File(dir, "nuvem.json").length())

        // Na pasta, o cryo-backup.json deste celular trocado por um arquivo enorme: também segura, sem nada ao lado.
        c.autoBackup.setTarget(BackupTarget.CLOUD, null, "")
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        java.io.RandomAccessFile(File(dir, BackupPolicy.SINGLE_NAME), "rw").use { it.setLength(Backup.MAX_BYTES + 1L) }
        addExpense(3_000)
        now += 25 * hour
        val folder = restart(faulty).run(force = true).single()
        assertEquals(BackupStatus.HELD, folder.status)
        assertEquals(BackupErrors.TOO_BIG, folder.message)
        assertEquals(0, faulty.writes)
        assertEquals(Backup.MAX_BYTES + 1L, File(dir, BackupPolicy.SINGLE_NAME).length())
        assertEquals("nada ficou ao lado", listOf(BackupPolicy.SINGLE_NAME), names().filter(BackupPolicy::isCryoFile))
        assertEquals(
            PlaceCheck.Unreachable(BackupErrors.TOO_BIG),
            restart().inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE),
        )
    }

    /**
     * ERR-104 (reauditoria do backup 10), furo 2: a mesma data era tratada como o mesmo conteúdo. Um backup de outro
     * celular com a data exata do último backup deste (ou de uma tentativa dele que falhou) passava por "é deste celular"
     * e era substituído. Agora só o conteúdo inteiro prova: na nuvem e na pasta, nada é gravado por cima, nem com o botão.
     */
    @Test fun mesmaDataComOutroConteudoNaoESubstituida() = runBlocking {
        val doc = cloudWithBackup()
        val file = File(dir, "nuvem.json")
        val at = checkNotNull(c.autoBackup.current().cloud.singleAt)
        // Outro celular, com outros dados, grava um backup com a mesma data de dentro.
        c.repo.saveAccount(Account(name = "Do outro celular", initialBalance = 7_700, color = 0))
        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = at)
        assertEquals(at, Backup.import(theirs).exportedAt)
        file.writeText(theirs)
        val faulty = Faulty(SafBackupStorage(ctx))
        for (force in listOf(false, true)) {
            val r = restart(faulty).run(force = force).single()
            assertEquals(BackupStatus.HELD, r.status)
            assertEquals(BackupErrors.CHANGED_CLOUD, r.message)
        }
        assertEquals(theirs, file.readText())
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))

        // A data de uma tentativa deste celular que falhou também não prova nada.
        restart().let { it.adopt(BackupTarget.CLOUD, it.look(BackupTarget.CLOUD, doc, FolderMode.COPIES).seen) }
        now += hour
        val attemptAt = now
        TestDocsProvider.failWrites = true
        try {
            assertEquals(BackupStatus.FAILED, restart().run(force = true).single().status)
        } finally {
            TestDocsProvider.failWrites = false
        }
        assertEquals(theirs, file.readText())
        c.repo.saveAccount(Account(name = "Mais uma do outro celular", initialBalance = 1, color = 0))
        val theirs2 = Backup.export(c.repo.loadOnce(), exportedAt = attemptAt)
        file.writeText(theirs2)
        now += hour
        for (force in listOf(false, true)) {
            val r = restart(faulty).run(force = force).single()
            assertEquals(BackupStatus.HELD, r.status)
            assertEquals(BackupErrors.CHANGED_CLOUD, r.message)
        }
        assertEquals(theirs2, file.readText())

        // Na pasta ("substituir sempre o mesmo"), a mesma coisa.
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, restart().run(force = true, only = BackupTarget.FOLDER).single().status)
        val folderAt = checkNotNull(c.autoBackup.current().folder.singleAt)
        c.repo.saveAccount(Account(name = "Outra do outro celular", initialBalance = 2, color = 0))
        val theirs3 = Backup.export(c.repo.loadOnce(), exportedAt = folderAt)
        File(dir, BackupPolicy.SINGLE_NAME).writeText(theirs3)
        now += 25 * hour
        for (force in listOf(false, true)) {
            val r = restart(faulty).run(force = force, only = BackupTarget.FOLDER).single()
            assertEquals(BackupStatus.HELD, r.status)
            assertEquals(BackupErrors.CHANGED_FOLDER, r.message)
        }
        assertEquals(theirs3, File(dir, BackupPolicy.SINGLE_NAME).readText())
        assertEquals("nada ficou ao lado", listOf(BackupPolicy.SINGLE_NAME), names().filter(BackupPolicy::isCryoFile))
        assertEquals(0, faulty.writes)
    }

    /** Outro celular grava no arquivo logo depois de o Cryo conferi-lo (entre conferir e gravar). */
    private class WritesAfterCheck(private val inner: BackupStorage, private val file: File, private val theirs: String) : BackupStorage by inner {
        private var armed = true
        var overwrites = 0
        override fun readBytes(uri: Uri): ByteArray? {
            val b = inner.readBytes(uri)
            if (armed) {
                armed = false
                file.writeText(theirs)
            }
            return b
        }
        override fun overwrite(uri: Uri, json: String) {
            overwrites++
            inner.overwrite(uri, json)
        }
    }

    /**
     * ERR-104 (reauditoria do backup 10), furo 3: a corrida entre conferir e gravar. Outro celular grava no arquivo logo
     * depois de o Cryo conferi-lo: o arquivo é lido de novo logo antes de gravar e tem de continuar exatamente igual; se
     * não, nada é gravado por cima (nem depois de a pessoa ter decidido: a decisão valia para o que ela viu). Limite
     * conhecido: o seletor do Android não tem gravação condicional; sobra uma janela pequena entre essa última leitura e
     * a gravação, que a cópia guardada no celular cobre.
     */
    @Test fun outroCelularGravandoEntreConferirEGravar() = runBlocking {
        val doc = cloudWithBackup()
        val file = File(dir, "nuvem.json")
        c.repo.saveAccount(Account(name = "Do outro celular", initialBalance = 1, color = 0))
        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = now + 2 * hour)
        val race = WritesAfterCheck(SafBackupStorage(ctx), file, theirs)
        val r = restart(race).run(force = false).single()
        assertEquals(BackupStatus.HELD, r.status)
        assertEquals(BackupErrors.CHANGED_CLOUD, r.message)
        assertEquals(0, race.overwrites)
        assertEquals(theirs, file.readText())
        assertNull(
            "a cópia de agora sai: o que ela tinha não está mais lá, e nenhuma gravação deste celular falhou",
            BackupRecovery(recoveryDir).find(doc.toString()),
        )
        now += hour
        assertEquals(BackupStatus.HELD, restart().run(force = true).single().status)
        assertEquals(theirs, file.readText())

        // A pessoa confere e decide substituir o que viu; outro celular grava de novo no meio: a decisão não vale para isso.
        val look = restart().look(BackupTarget.CLOUD, doc, FolderMode.COPIES)
        assertEquals(BackupPolicy.sha(theirs.toByteArray()), look.seen)
        restart().adopt(BackupTarget.CLOUD, look.seen)
        val theirs2 = Backup.export(c.repo.loadOnce(), exportedAt = now + 3 * hour)
        val race2 = WritesAfterCheck(SafBackupStorage(ctx), file, theirs2)
        val again = restart(race2).run(force = true).single()
        assertEquals(BackupStatus.HELD, again.status)
        assertEquals(BackupErrors.CHANGED_CLOUD, again.message)
        assertEquals(0, race2.overwrites)
        assertEquals(theirs2, file.readText())

        // Conferido de novo e decidido, sem ninguém gravando no meio: aí sim grava.
        restart().let { it.adopt(BackupTarget.CLOUD, it.look(BackupTarget.CLOUD, doc, FolderMode.COPIES).seen) }
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        assertEquals(2, Backup.import(file.readText()).snapshot.txs.size)

        // Na pasta ("substituir sempre o mesmo"), o mesmo: o novo, que tinha ido para o lado, sai, e o do outro celular fica.
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, restart().run(force = true, only = BackupTarget.FOLDER).single().status)
        val single = File(dir, BackupPolicy.SINGLE_NAME)
        addExpense(3_000)
        now += 25 * hour
        val theirs3 = Backup.export(c.repo.loadOnce(), exportedAt = now - hour)
        val race3 = WritesAfterCheck(SafBackupStorage(ctx), single, theirs3)
        val folder = restart(race3).run(force = false, only = BackupTarget.FOLDER).single()
        assertEquals(BackupStatus.HELD, folder.status)
        assertEquals(BackupErrors.CHANGED_FOLDER, folder.message)
        assertEquals(0, race3.overwrites)
        assertEquals(theirs3, single.readText())
        assertEquals("o novo que foi para o lado saiu", listOf(BackupPolicy.SINGLE_NAME), names().filter(BackupPolicy::isCryoFile))
    }

    /**
     * ERR-104 (reauditoria do backup 10): depois de uma falha que deixou a cópia guardada, nada é gravado sozinho naquele
     * arquivo, esteja ele como estiver (vazio, com a metade da tentativa, com o backup de outro celular, com outro conteúdo
     * e a data da cópia, sem dar para ler, maior que o limite), nem com o botão, nem depois de reabrir o app. A cópia
     * continua a mesma (nunca é trocada pelo que apareceu lá) e inteira, pronta para ir para outro lugar; só a pessoa,
     * conferindo o lugar e decidindo, retoma o backup.
     */
    @Test fun recuperacaoNuncaGravaSozinha() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()
        TestDocsProvider.truncateFails = 1
        try {
            assertEquals(BackupErrors.KEPT_ON_PHONE, runner.run(force = false).single().message)
        } finally {
            TestDocsProvider.truncateFails = 0
        }
        fun kept() = BackupRecovery(recoveryDir).let { r -> r.find(doc.toString())?.let { r.bytes(it) } }
        assertTrue(old.contentEquals(kept()))
        val attempt = checkNotNull(BackupRecovery(recoveryDir).attempt(doc.toString()))
        val copyAt = checkNotNull(Backup.import(String(old)).exportedAt)
        c.repo.saveAccount(Account(name = "Do outro celular", initialBalance = 9, color = 0))
        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = now + 2 * hour).toByteArray()
        val sameDateAsCopy = Backup.export(c.repo.loadOnce(), exportedAt = copyAt).toByteArray()

        val faulty = Faulty(SafBackupStorage(ctx))
        val states = listOf(
            Triple("vazio", ByteArray(0), BackupErrors.KEPT_ON_PHONE),
            Triple("só espaços", " \n".toByteArray(), BackupErrors.KEPT_ON_PHONE),
            Triple("a metade da tentativa", attempt.copyOf(attempt.size / 2), BackupErrors.KEPT_ON_PHONE),
            Triple("a tentativa sem o último byte", attempt.copyOf(attempt.size - 1), BackupErrors.KEPT_ON_PHONE),
            Triple("o backup de outro celular", theirs, BackupErrors.CHANGED_CLOUD),
            Triple("outro conteúdo com a data da cópia", sameDateAsCopy, BackupErrors.CHANGED_CLOUD),
        )
        for ((what, bytes, reason) in states) {
            File(dir, "nuvem.json").writeBytes(bytes)
            for (force in listOf(false, true)) {
                now += hour
                val r = restart(faulty).run(force = force).single()
                assertEquals(what, BackupStatus.HELD, r.status)
                assertEquals(what, reason, r.message)
            }
            assertTrue("$what: o arquivo fica como está", bytes.contentEquals(cloudBytes()))
            assertTrue("$what: a cópia continua a mesma", old.contentEquals(kept()))
        }

        // Sem conseguir ler, ou maior que um backup pode ser: também nada, e a cópia fica.
        val blind = Faulty(SafBackupStorage(ctx)).apply { failReads = true }
        assertEquals(BackupErrors.CANT_CHECK, restart(blind).run(force = true).single().message)
        java.io.RandomAccessFile(File(dir, "nuvem.json"), "rw").use { it.setLength(Backup.MAX_BYTES + 1L) }
        assertEquals(BackupErrors.TOO_BIG, restart(faulty).run(force = true).single().message)
        assertEquals("nenhuma gravação sozinha", 0, faulty.writes + blind.writes)
        assertTrue(old.contentEquals(kept()))
        assertEquals("a cópia abre inteira, pronta para ir para outro lugar", 1, Backup.import(String(old)).snapshot.txs.size)
        assertEquals(listOf(doc.toString()), BackupRecovery(recoveryDir).offered().map { it.uri })

        // Só a pessoa, conferindo o lugar e decidindo, retoma o backup; a cópia sai depois do backup conferido.
        File(dir, "nuvem.json").writeBytes(theirs)
        restart().let { it.adopt(BackupTarget.CLOUD, it.look(BackupTarget.CLOUD, doc, FolderMode.COPIES).seen) }
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        assertNull(kept())
        assertNull(c.autoBackup.current().cloud.lastError)
    }

    /**
     * ERR-104 (reauditoria do backup 10): quando a nuvem já tem exatamente os bytes da cópia guardada, nada é gravado de
     * novo para "devolvê-la". Se a gravação foi recusada antes de mexer no arquivo, só houve aquela tentativa (e a cópia
     * igual ao arquivo não fica). Com a cópia esperando, o arquivo que volta a ser exatamente ela retoma o backup sozinho
     * (o conteúdo é conhecido), com uma gravação só: a do backup novo, nunca a cópia.
     */
    @Test fun nuvemComOsBytesDaCopiaNaoGravaDeNovo() = runBlocking {
        val doc = cloudWithBackup()
        val old = cloudBytes()
        val faulty = Faulty(SafBackupStorage(ctx))
        TestDocsProvider.failWrites = true
        val refused = try {
            restart(faulty).run(force = false).single()
        } finally {
            TestDocsProvider.failWrites = false
        }
        assertEquals(BackupStatus.FAILED, refused.status)
        assertEquals("só a tentativa do backup novo", 1, faulty.writes)
        assertFalse("nunca a cópia de volta", faulty.written.single().toByteArray().contentEquals(old))
        assertTrue(old.contentEquals(cloudBytes()))
        assertNull("a cópia igual ao arquivo não protege nada", BackupRecovery(recoveryDir).find(doc.toString()))
        now += hour
        assertEquals(BackupStatus.WRITTEN, restart(faulty).run(force = false).single().status)
        assertEquals(2, faulty.writes)

        // Com a cópia esperando (a nuvem ficou vazia), o arquivo volta a ser exatamente ela (pelo histórico da nuvem).
        val before = cloudBytes()
        addExpense(3_000)
        now += 25 * hour
        TestDocsProvider.truncateFails = 1
        try {
            assertEquals(BackupErrors.KEPT_ON_PHONE, restart(faulty).run(force = false).single().message)
        } finally {
            TestDocsProvider.truncateFails = 0
        }
        assertEquals(3, faulty.writes)
        File(dir, "nuvem.json").writeBytes(before)
        now += hour
        assertEquals(BackupStatus.WRITTEN, restart(faulty).run(force = false).single().status)
        assertEquals("uma gravação só: a do backup novo", 4, faulty.writes)
        val last = faulty.written.last()
        assertFalse("nunca a cópia de volta", last.toByteArray().contentEquals(before) || last.toByteArray().contentEquals(old))
        assertEquals(last, File(dir, "nuvem.json").readText())
        assertEquals(3, Backup.import(last).snapshot.txs.size)
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))
    }

    /**
     * ERR-104 (reauditoria do backup 10): uma gravação que terminou inteira é sucesso, mesmo que a nuvem (ou a pasta)
     * responda com erro depois, ou só termine de sincronizar mais tarde. Antes, o erro fazia o Cryo "desfazer" a
     * gravação, devolvendo a cópia antiga por cima do backup novo que já estava inteiro lá.
     */
    @Test fun gravacaoInteiraConferidaESucesso() = runBlocking {
        val doc = cloudWithBackup()
        val faulty = Faulty(SafBackupStorage(ctx)).apply { errorAfterWrite = 1 }
        val r = restart(faulty).run(force = false).single()
        assertEquals(BackupStatus.WRITTEN, r.status)
        assertEquals("nada foi gravado por cima depois", 1, faulty.writes)
        assertEquals(2, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
        assertNull("a cópia sai: o backup novo está inteiro lá", BackupRecovery(recoveryDir).find(doc.toString()))
        assertNull(c.autoBackup.current().cloud.lastError)
        addExpense(3_000)
        now += 25 * hour
        assertEquals("o arquivo é deste celular, pelo conteúdo", BackupStatus.WRITTEN, restart().run(force = false).single().status)

        // A nuvem disse que a gravação ficou pela metade (a cópia ficou e o destino pausou), mas depois terminou de
        // sincronizar: o arquivo é exatamente o backup que este celular gravou. A cópia já não protege nada, e o backup segue.
        addExpense(4_000)
        now += 25 * hour
        assertEquals(BackupErrors.KEPT_ON_PHONE, restart(Faulty(SafBackupStorage(ctx)).apply { partialWrites = 1 }).run(force = false).single().message)
        assertNotNull(BackupRecovery(recoveryDir).find(doc.toString()))
        File(dir, "nuvem.json").writeBytes(checkNotNull(BackupRecovery(recoveryDir).attempt(doc.toString())))
        now += hour
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        assertEquals(4, Backup.import(File(dir, "nuvem.json").readText()).snapshot.txs.size)
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))

        // Na pasta ("substituir sempre o mesmo"), o mesmo: o arquivo inteiro é sucesso, e o que foi para o lado sai.
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, restart().run(force = true, only = BackupTarget.FOLDER).single().status)
        addExpense(5_000)
        now += 25 * hour
        val folderFaulty = Faulty(SafBackupStorage(ctx)).apply { errorAfterWrite = 1 }
        assertEquals(BackupStatus.WRITTEN, restart(folderFaulty).run(force = false, only = BackupTarget.FOLDER).single().status)
        assertEquals(1, folderFaulty.writes)
        assertEquals(5, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
        assertEquals(listOf(BackupPolicy.SINGLE_NAME), names().filter(BackupPolicy::isCryoFile))
    }

    /**
     * ERR-104 (reauditoria do backup 10): quem atualiza da 1.9 (ou da 2.0 antes desta correção) não tem a impressão digital
     * do arquivo inteiro, só a dos dados do último backup, sem a data. O arquivo que aquela versão gravou continua sendo
     * reconhecido pelos dados inteiros (o arquivo aberto, com a data zerada, com a arrumação das telas ou sem ela, como a
     * 1.9 calculava; trancado, aberto com a chave deste celular) e o backup segue sem perguntar nada. A data sozinha
     * nunca basta: com a mesma data e outros dados, segura.
     */
    @Test fun backupDa19ContinuaSemPerguntar() = runBlocking {
        addExpense(1_000)
        val doc = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/nuvem.json")
        val file = File(dir, "nuvem.json")
        val at = now - 30 * hour
        /** O que a 1.9 deixou: o arquivo e, nos ajustes, só a impressão digital dos dados (sem a arrumação das telas). */
        suspend fun from19(text: (snap: io.github.h3yk0.cryo.domain.Snapshot) -> String) {
            val snap = c.repo.loadOnce()
            file.writeText(text(snap))
            c.autoBackup.setTarget(BackupTarget.CLOUD, doc.toString(), "nuvem.json")
            c.autoBackup.recordWritten(BackupTarget.CLOUD, at, BackupPolicy.dataHash(snap), snap.txs.size, single = true)
            assertNull(c.autoBackup.current().cloud.lastSha)
        }
        c.autoBackup.setEnabled(true)

        from19 { Backup.export(it, exportedAt = at, layouts = mapOf(Layouts.INSIGHTS to "fluxo,-calendario")) }
        addExpense(2_000)
        val faulty = Faulty(SafBackupStorage(ctx))
        assertEquals(BackupStatus.WRITTEN, restart(faulty).run(force = false).single().status)
        assertEquals(2, Backup.import(file.readText()).snapshot.txs.size)
        assertNotNull("daqui em diante, a prova é o arquivo inteiro", c.autoBackup.current().cloud.lastSha)
        assertNull(BackupRecovery(recoveryDir).find(doc.toString()))

        // Sem a arrumação das telas no arquivo, também.
        from19 { Backup.export(it, exportedAt = at) }
        addExpense(3_000)
        assertEquals(BackupStatus.WRITTEN, restart(faulty).run(force = false).single().status)
        assertEquals(3, Backup.import(file.readText()).snapshot.txs.size)

        // Outro celular gravou por cima, com a mesma data e outros dados: segura, nem o botão grava.
        from19 { Backup.export(it, exportedAt = at) }
        c.repo.saveAccount(Account(name = "Do outro celular", initialBalance = 5, color = 0))
        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = at)
        file.writeText(theirs)
        val writes = faulty.writes
        for (force in listOf(false, true)) {
            val r = restart(faulty).run(force = force).single()
            assertEquals(BackupStatus.HELD, r.status)
            assertEquals(BackupErrors.CHANGED_CLOUD, r.message)
        }
        assertEquals(writes, faulty.writes)
        assertEquals(theirs, file.readText())

        // Trancado com a senha deste celular, como a 1.9 gravava com a proteção ligada: aberto só para conferir.
        Vault.softwareWrapForTests = true
        ctx.getSharedPreferences("cryo_backup_lock_teste", 0).edit().clear().commit()
        val protection = BackupProtection(ctx, sandbox = true, vault = Vault(ctx, "cryo-err104-19"))
        assertTrue(protection.enable("senha forte".toCharArray(), iterations = 1_000))
        from19 { protection.seal(Backup.export(it, exportedAt = at), at) }
        addExpense(4_000)
        assertEquals(BackupStatus.WRITTEN, restart(protection = protection).run(force = false).single().status)
        assertTrue(BackupCrypto.isEncrypted(file.readText()))
        assertNotNull(c.autoBackup.current().cloud.lastSha)
    }

    /**
     * ERR-104 (reauditoria do backup 10): do lado do cryo-backup.json só sai o que tem prova, pelo conteúdo inteiro, de ser
     * deste celular: vazio, um arquivo inteiro que ele gravou, ou o começo exato da tentativa dele que parou no meio.
     * Antes, bastavam o nome no formato do Cryo e a data de dentro: um backup de outro celular deixado ao lado, com a mesma
     * data de um backup deste, era apagado na arrumação.
     */
    @Test fun pastaSoApagaDoLadoComProvaPeloConteudo() = runBlocking {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        val ours = File(dir, BackupPolicy.SINGLE_NAME).readBytes()
        val at = checkNotNull(c.autoBackup.current().folder.singleAt)
        fun side(h: Int, copyNo: Int = 0): String = BackupPolicy.sideName(LocalDateTime.of(2026, 10, 1, h, 0))
            .let { if (copyNo == 0) it else it.removeSuffix(".json") + " ($copyNo).json" }

        // Ao lado: o backup inteiro deste celular, um vazio e a metade da tentativa dele (o app fechou no meio)...
        File(dir, side(1)).writeBytes(ours)
        File(dir, side(2)).writeText("")
        val attempt = Backup.export(c.repo.loadOnce(), exportedAt = at + hour).toByteArray()
        BackupRecovery(recoveryDir).saveAttempt(tree.toString(), attempt)
        File(dir, side(3)).writeBytes(attempt.copyOf(attempt.size / 2))
        // ... e o backup de outro celular, inteiro e pela metade, com a data de dentro do backup deste e o mesmo formato de nome.
        c.repo.saveAccount(Account(name = "Do outro celular", initialBalance = 3, color = 0))
        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = at)
        File(dir, side(4, copyNo = 1)).writeText(theirs)
        File(dir, side(5)).writeText(theirs.take(theirs.length / 2))
        assertTrue(BackupPolicy.isSide(side(4, copyNo = 1)))

        addExpense(2_000)
        now += 25 * hour
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        assertEquals(
            listOf(BackupPolicy.SINGLE_NAME, side(4, copyNo = 1), side(5)).sorted(),
            names().filter(BackupPolicy::isCryoFile).sorted(),
        )
        assertEquals(theirs, File(dir, side(4, copyNo = 1)).readText())
        assertEquals(theirs.take(theirs.length / 2), File(dir, side(5)).readText())
        assertEquals(2, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)

        // Nas próximas vezes também: o que é de outro celular nunca sai.
        addExpense(3_000)
        now += 25 * hour
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        assertEquals(theirs, File(dir, side(4, copyNo = 1)).readText())
        assertTrue(File(dir, side(5)).exists())
    }

    @Test fun voltarASubstituirDepoisDeGuardarCopias() = runBlocking {
        addExpense(100)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        c.autoBackup.setFolderMode(FolderMode.COPIES)
        addExpense(200)
        now += 25 * hour
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        c.autoBackup.setFolderMode(FolderMode.REPLACE) // o cryo-backup.json continua sendo deste celular
        addExpense(300)
        now += 25 * hour
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(3, Backup.import(File(dir, BackupPolicy.SINGLE_NAME).readText()).snapshot.txs.size)
    }

    @Test fun pastaSubstituindoAlteradaPorOutroCelular() = runBlocking {
        addExpense(100)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.REPLACE)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertTrue(BackupPolicy.SINGLE_NAME in c.autoBackup.current().folder.owned)
        File(dir, BackupPolicy.SINGLE_NAME).writeText(Backup.export(c.repo.loadOnce(), exportedAt = 1L)) // sincronizado de outro celular
        addExpense(5)
        now += 25 * hour
        val r = runner.run(force = false).single()
        assertEquals(BackupStatus.HELD, r.status)
        assertEquals(BackupErrors.CHANGED_FOLDER, r.message)
    }

    @Test fun celularNovoEncontraOBackupNaNuvem() = runBlocking {
        repeat(3) { addExpense(1_000L * (it + 1)) }
        val oldPhone = Backup.export(c.repo.loadOnce(), exportedAt = now - 2 * hour)
        File(dir, "cryo-backup.json").writeText(oldPhone)
        val doc = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "${TestDocsProvider.ROOT}/cryo-backup.json")

        // celular novo: só a conta criada no início
        c.repo.eraseAll()
        c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
        val check = runner.inspect(BackupTarget.CLOUD, doc, FolderMode.COPIES) as PlaceCheck.HasBackup
        assertTrue(check.atRisk)
        val found = check.found
        assertEquals(3, found.txs)
        assertEquals(0, found.currentTxs)
        assertEquals(1, found.currentAccounts)
        assertTrue(found.richer)
        assertEquals(now - 2 * hour, found.exportedAt)

        // depois de restaurar, os dados são iguais: não pergunta de novo
        c.repo.replaceAll(found.restored.snapshot)
        assertEquals(PlaceCheck.Clear, runner.inspect(BackupTarget.CLOUD, doc, FolderMode.COPIES))

        // arquivo vazio (recém-criado pelo seletor) ou que não é do Cryo: nada a perguntar
        fun cloud(name: String, text: String): PlaceCheck {
            File(dir, name).writeText(text)
            return runBlocking { runner.inspect(BackupTarget.CLOUD, DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "root/$name"), FolderMode.COPIES) }
        }
        assertEquals(PlaceCheck.Clear, cloud("novo.json", ""))
        assertEquals(PlaceCheck.Clear, cloud("outro.json", """{"nome":"planilha"}"""))
        // backup do Cryo que não dá para ler: não substitui sem a pessoa confirmar
        assertEquals(PlaceCheck.CantRead(BackupErrors.NEWER), cloud("novo-cryo.json", oldPhone.replace("\"version\": ${Backup.VERSION}", "\"version\": 99")))
        assertEquals(PlaceCheck.CantRead(BackupErrors.DAMAGED), cloud("estragado.json", oldPhone.take(120)))
    }

    @Test fun pastaEncontraOBackupMaisNovo() = runBlocking {
        addExpense(100)
        val one = Backup.export(c.repo.loadOnce())
        addExpense(200)
        val two = Backup.export(c.repo.loadOnce())
        fun put(name: String, text: String, ageHours: Int) =
            File(dir, name).apply { writeText(text); setLastModified(now - ageHours * hour) }
        put("cryo-backup-2026-09-01.json", one, 48)
        put("cryo-backup-2026-10-01-030000.json", two, 20)
        put("cryo-backup (1).json", "{ quebrado", 1) // o mais novo está estragado: usa o seguinte
        put("notas.json", one, 0) // não é backup do Cryo pelo nome

        c.repo.eraseAll()
        c.repo.saveAccount(Account(name = "Conta principal", initialBalance = 0, color = 0))
        val copies = runner.inspect(BackupTarget.FOLDER, tree, FolderMode.COPIES) as PlaceCheck.HasBackup
        assertEquals(2, copies.found.txs)
        assertFalse(copies.atRisk) // guardando várias cópias, nada do que já está lá é substituído

        // substituindo sempre o mesmo arquivo: o cryo-backup.json que já está lá é o que corre risco
        put(BackupPolicy.SINGLE_NAME, one, 100)
        val replace = runner.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE) as PlaceCheck.HasBackup
        assertTrue(replace.atRisk)
        assertEquals(1, replace.found.txs)

        // um cryo-backup.json que não é do Cryo: na pasta, ninguém perguntou antes, então pergunta agora
        put(BackupPolicy.SINGLE_NAME, "minhas anotações", 1)
        assertEquals(PlaceCheck.CantRead(BackupErrors.NOT_CRYO), runner.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE))

        // pasta sem backups do Cryo
        listOf("cryo-backup-2026-09-01.json", "cryo-backup-2026-10-01-030000.json", "cryo-backup (1).json", BackupPolicy.SINGLE_NAME)
            .forEach { File(dir, it).delete() }
        assertEquals(PlaceCheck.Clear, runner.inspect(BackupTarget.FOLDER, tree, FolderMode.REPLACE))

        // pasta que sumiu: nem dá para ver o que tem lá
        dir.deleteRecursively()
        assertEquals(PlaceCheck.Unreachable(BackupErrors.CANT_OPEN_FOLDER), runner.inspect(BackupTarget.FOLDER, tree, FolderMode.COPIES))
    }

    /* ============ ERR-106 (a revisão de todos os pontos de gravação pela regra única da área, REC-03) ============ */

    /**
     * ERR-106: guardando várias cópias, a arrumação só apaga uma cópia antiga com prova, pelo conteúdo inteiro lido agora,
     * de que ela ainda é exatamente a que este celular gravou. Outro conteúdo no mesmo nome (de outro aparelho, ou posto
     * pela pessoa), mesmo com a mesma data de dentro, nunca sai, e o Cryo deixa de contá-lo como dele. Antes, o nome
     * bastava para apagar.
     */
    @Test fun copiaAntigaSoSaiComProvaPeloConteudo() = runBlocking {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.COPIES)
        c.autoBackup.setKeep(1)
        val firstAt = now
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        val first = copies().single()
        assertEquals(BackupPolicy.sha(File(dir, first).readBytes()), c.autoBackup.current().folder.copies[first])

        // Outro aparelho (ou a pessoa) pôs no mesmo nome outro backup, com a mesma data de dentro.
        addExpense(9_000)
        val theirs = Backup.export(c.repo.loadOnce(), exportedAt = firstAt)
        File(dir, first).writeText(theirs)

        now += 25 * hour
        addExpense(2_000)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertTrue("o outro conteúdo no nome da cópia antiga continua na pasta", first in names())
        assertEquals(theirs, File(dir, first).readText())
        val second = copies().single { it != first }
        val st = c.autoBackup.current().folder
        assertFalse("o Cryo deixou de contá-la como dele", first in st.owned || first in st.copies)

        // A cópia deste celular, sem mudança nenhuma, sai normalmente quando passa do que guardar; a outra continua.
        now += 25 * hour
        addExpense(3_000)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertFalse("a cópia deste celular, com a prova, saiu", second in names())
        assertEquals(theirs, File(dir, first).readText())
        assertEquals(2, copies().size)
    }

    /**
     * ERR-106: as cópias que a versão anterior gravou (sem a impressão digital guardada) não têm prova pelo conteúdo:
     * nunca saem na arrumação. O Cryo só deixa de contá-las como dele (a pessoa apaga à mão, se quiser).
     */
    @Test fun copiasDeAntesSemProvaNuncaSaem() = runBlocking {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.COPIES)
        c.autoBackup.setKeep(1)
        // Como a 1.9 deixava: a cópia na pasta e o nome dela entre as deste celular, sem a impressão digital.
        val old = "cryo-backup-2026-09-30-030000.json"
        val oldText = Backup.export(c.repo.loadOnce(), exportedAt = now - 72 * hour)
        File(dir, old).writeText(oldText)
        c.autoBackup.recordWritten(BackupTarget.FOLDER, now - 72 * hour, "de antes", 1, owned = setOf(old))

        addExpense(2_000)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals("a cópia de antes continua na pasta", oldText, File(dir, old).readText())
        assertEquals(2, copies().size)
        assertFalse(old in c.autoBackup.current().folder.owned)

        now += 25 * hour
        addExpense(3_000)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        assertEquals(oldText, File(dir, old).readText())
        assertEquals("a de antes e a mais nova deste celular", 2, copies().size)
    }

    /** ERR-106: a cópia deste celular que não deu para apagar agora continua contada e sai na vez seguinte, com a prova. */
    @Test fun copiaQueNaoDeuParaApagarSaiNaProximaVez() = runBlocking {
        addExpense(1_000)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        c.autoBackup.setFolderMode(FolderMode.COPIES)
        c.autoBackup.setKeep(1)
        assertEquals(BackupStatus.WRITTEN, runner.run(force = false).single().status)
        val first = copies().single()

        now += 25 * hour
        addExpense(2_000)
        val faulty = Faulty(SafBackupStorage(ctx)).apply { failDeletes = 1 }
        assertEquals(BackupStatus.WRITTEN, restart(faulty).run(force = false).single().status)
        assertTrue("não deu para apagar agora", first in names())
        assertTrue(first in c.autoBackup.current().folder.owned)

        now += 25 * hour
        addExpense(3_000)
        assertEquals(BackupStatus.WRITTEN, restart().run(force = false).single().status)
        assertEquals("só a mais nova fica", 1, copies().size)
    }

    /**
     * ERR-107: a gravação conferida ([SafFiles.writeConfirmed], a do backup salvo à mão, da planilha e da cópia salva em
     * outro lugar) só diz que salvou com o arquivo inteiro e igual. O arquivo pela metade (o começo do que foi gravado)
     * sai; outro conteúdo que ficou lá nunca é apagado.
     */
    @Test fun gravacaoConferidaSoDizSalvoComOArquivoInteiro() {
        val cr = ctx.contentResolver
        fun docOf(name: String) = DocumentsContract.buildDocumentUri(TestDocsProvider.AUTHORITY, "${TestDocsProvider.ROOT}/$name")
        val bytes = Backup.export(runBlocking { c.repo.loadOnce() }, exportedAt = now).toByteArray(Charsets.UTF_8)

        File(dir, "salvo.json").createNewFile()
        TestDocsProvider.halfWrites = 1
        assertFalse(SafFiles.writeConfirmed(cr, docOf("salvo.json"), bytes))
        TestDocsProvider.settleAll()
        assertFalse("o arquivo pela metade saiu", File(dir, "salvo.json").exists())

        File(dir, "salvo.json").createNewFile()
        assertTrue(SafFiles.writeConfirmed(cr, docOf("salvo.json"), bytes))
        assertTrue(bytes.contentEquals(File(dir, "salvo.json").readBytes()))

        // A gravação nem começou (o arquivo só abriu para leitura) e o que está lá é de outra pessoa: fica como está.
        File(dir, "outro.json").writeText("de outra pessoa")
        TestDocsProvider.failWrites = true
        try {
            assertFalse(SafFiles.writeConfirmed(cr, docOf("outro.json"), bytes))
        } finally {
            TestDocsProvider.failWrites = false
        }
        assertEquals("de outra pessoa", File(dir, "outro.json").readText())
    }

    @Test fun trocarDestinoZeraOHistorico() = runBlocking {
        addExpense(500)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Backups")
        c.autoBackup.setEnabled(true)
        runner.run(force = false)
        assertNotNull(c.autoBackup.current().folder.lastAt)
        c.autoBackup.setTarget(BackupTarget.FOLDER, tree.toString(), "Outra")
        val st = c.autoBackup.current().folder
        assertNull(st.lastAt)
        assertNull(st.lastHash)
        assertTrue("as cópias do destino antigo não contam no novo", st.owned.isEmpty() && st.copies.isEmpty())
        assertEquals("Outra", st.name)
        c.autoBackup.setTarget(BackupTarget.FOLDER, null, "")
        assertFalse(c.autoBackup.current().hasTarget)
    }
}
