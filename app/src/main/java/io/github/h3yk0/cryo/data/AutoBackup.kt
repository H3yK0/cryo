// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.OpenableColumns
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.h3yk0.cryo.domain.Snapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.FileNotFoundException
import java.io.IOException
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/*
 * Backup automático.
 *
 * O Cryo não tem permissão de internet. Ele grava o arquivo de backup por meio do seletor de arquivos do Android
 * (Storage Access Framework): numa pasta do celular ou num arquivo de um app de nuvem (Google Drive, OneDrive,
 * Nextcloud...). Quem envia o arquivo para a internet é o app da nuvem.
 *
 * Regras de segurança (para um backup nunca destruir outro):
 * - Só se substitui ou apaga o que este celular gravou. Um arquivo que já estava no lugar, ou que outro celular ou
 *   app alterou depois, só é substituído depois que a pessoa confere e decide (ao escolher o lugar).
 * - Sem nada cadastrado, nada é gravado. Se as movimentações caem para menos da metade de repente, o backup
 *   automático pausa; o "Fazer backup agora" confirma que foi de propósito.
 * - Antes de gravar, a impressão digital do último backup é apagada: se a gravação falhar no meio (ou o app for
 *   fechado), a próxima conferência grava de novo em vez de achar que "nada mudou".
 * - Nenhum backup anterior se perde numa gravação que cai no meio (ERR-090): na pasta, o novo vai primeiro ao lado e é
 *   conferido; na nuvem, o que está lá é guardado inteiro neste celular ([BackupRecovery]) antes de ser substituído, e
 *   a cópia só sai quando o novo é lido de volta inteiro.
 */

enum class BackupFrequency(val days: Long, private val labelRes: Int) {
    DAILY(1, R.string.backup_freq_daily),
    WEEKLY(7, R.string.backup_freq_weekly),
    MONTHLY(30, R.string.backup_freq_monthly);

    /** Na língua do app, na hora de mostrar. */
    val label: String get() = Res.s(labelRes)
}

/** Na pasta: sempre o mesmo arquivo, ou um arquivo novo a cada backup. */
enum class FolderMode { REPLACE, COPIES }

enum class BackupTarget { FOLDER, CLOUD }

/** Um destino do backup e como foi o último. */
data class BackupTargetState(
    val uri: String? = null,
    /** Nome para mostrar na tela (ex.: "Documents/Cryo · no celular"). */
    val name: String = "",
    /** Quando o último arquivo foi gravado (é também a data escrita dentro dele, em "exportedAt"). */
    val lastAt: Long? = null,
    /** Impressão digital dos dados do último arquivo gravado (para não gravar cópias iguais). */
    val lastHash: String? = null,
    /** Quantas movimentações o último arquivo gravado tinha (para notar se muita coisa sumiu de repente). */
    val lastTxCount: Int? = null,
    /** Arquivos da pasta que o backup automático gravou neste celular: só esses podem ser substituídos ou apagados. */
    val owned: Set<String> = emptySet(),
    /** Data escrita no último cryo-backup.json (ou arquivo da nuvem) que este celular gravou. */
    val singleAt: Long? = null,
    /** Tentativas de gravar desde o último sucesso (se uma falhou no meio, o arquivo pode estar com essa data dentro). */
    val attempts: Set<Long> = emptySet(),
    /**
     * A pessoa conferiu o lugar e decidiu usá-lo: impressão digital do começo do arquivo que ela viu (vazio se não
     * havia arquivo; [BackupPolicy.ANY] se não deu para ler). Só esse conteúdo pode ser substituído no primeiro backup.
     */
    val adoptHead: String? = null,
    /** Quando foi a última conferência que achou tudo igual (nada para gravar). */
    val checkedAt: Long? = null,
    /** Por que o último backup não foi salvo (falha, ou o Cryo segurou para proteger um arquivo). */
    val lastError: String? = null,
    val lastErrorAt: Long? = null,
) {
    val isSet: Boolean get() = uri != null
    val adopting: Boolean get() = adoptHead != null
}

data class AutoBackupSettings(
    val enabled: Boolean = false,
    val frequency: BackupFrequency = BackupFrequency.DAILY,
    val folderMode: FolderMode = FolderMode.COPIES,
    /** Quantas cópias guardar na pasta (0 = todas). */
    val keep: Int = 10,
    val folder: BackupTargetState = BackupTargetState(),
    val cloud: BackupTargetState = BackupTargetState(),
) {
    val hasTarget: Boolean get() = folder.isSet || cloud.isSet
    val hasProblem: Boolean get() = folder.lastError != null || cloud.lastError != null
    fun target(t: BackupTarget) = if (t == BackupTarget.FOLDER) folder else cloud

    /** Neste destino cada backup apaga o anterior? Na nuvem sempre; na pasta, se for "substituir sempre o mesmo". */
    fun overwrites(t: BackupTarget): Boolean = t == BackupTarget.CLOUD || folderMode == FolderMode.REPLACE
}

/* ============================== Ajustes guardados ============================== */

private val Context.autoBackupStore by preferencesDataStore(
    "auto_backup",
    // Arquivo de ajustes estragado: começa de novo em vez de travar o app.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class AutoBackupStore(private val context: Context) {
    private object K {
        val enabled = booleanPreferencesKey("enabled")
        val frequency = stringPreferencesKey("frequency")
        val mode = stringPreferencesKey("folder_mode")
        val keep = intPreferencesKey("keep")
    }

    private class TargetKeys(prefix: String) {
        val uri = stringPreferencesKey("${prefix}_uri")
        val name = stringPreferencesKey("${prefix}_name")
        val lastAt = longPreferencesKey("${prefix}_last_at")
        val hash = stringPreferencesKey("${prefix}_hash")
        val txCount = intPreferencesKey("${prefix}_tx_count")
        val owned = stringSetPreferencesKey("${prefix}_owned")
        val singleAt = longPreferencesKey("${prefix}_single_at")
        val attempts = stringSetPreferencesKey("${prefix}_attempts")
        val adoptHead = stringPreferencesKey("${prefix}_adopt_head")
        val checkedAt = longPreferencesKey("${prefix}_checked_at")
        val error = stringPreferencesKey("${prefix}_error")
        val errorAt = longPreferencesKey("${prefix}_error_at")
        val history = listOf(lastAt, hash, txCount, owned, singleAt, attempts, adoptHead, checkedAt, error, errorAt)
    }

    private val folderKeys = TargetKeys("folder")
    private val cloudKeys = TargetKeys("cloud")
    private fun keys(t: BackupTarget) = if (t == BackupTarget.FOLDER) folderKeys else cloudKeys

    private fun Preferences.target(k: TargetKeys) = BackupTargetState(
        uri = this[k.uri], name = this[k.name] ?: "", lastAt = this[k.lastAt], lastHash = this[k.hash],
        lastTxCount = this[k.txCount], owned = this[k.owned] ?: emptySet(), singleAt = this[k.singleAt],
        attempts = this[k.attempts]?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet(), adoptHead = this[k.adoptHead],
        checkedAt = this[k.checkedAt], lastError = this[k.error], lastErrorAt = this[k.errorAt],
    )

    private fun Preferences.settings() = AutoBackupSettings(
        enabled = this[K.enabled] ?: false,
        frequency = this[K.frequency]?.let { runCatching { BackupFrequency.valueOf(it) }.getOrNull() } ?: BackupFrequency.DAILY,
        folderMode = this[K.mode]?.let { runCatching { FolderMode.valueOf(it) }.getOrNull() } ?: FolderMode.COPIES,
        keep = this[K.keep] ?: 10,
        folder = target(folderKeys),
        cloud = target(cloudKeys),
    )

    val flow: Flow<AutoBackupSettings> = context.autoBackupStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it.settings() }

    suspend fun current(): AutoBackupSettings = flow.first()

    /** Como [current], mas devolve nulo se não der para ler (para nunca agir com base em ajustes vazios por engano). */
    suspend fun currentOrNull(): AutoBackupSettings? = runCatching { context.autoBackupStore.data.first().settings() }.getOrNull()

    suspend fun clear() = context.autoBackupStore.edit { it.clear() }
    suspend fun setEnabled(v: Boolean) = context.autoBackupStore.edit { it[K.enabled] = v }
    suspend fun setFrequency(f: BackupFrequency) = context.autoBackupStore.edit { it[K.frequency] = f.name }
    suspend fun setFolderMode(m: FolderMode) = context.autoBackupStore.edit { it[K.mode] = m.name }
    suspend fun setKeep(n: Int) = context.autoBackupStore.edit { it[K.keep] = n.coerceAtLeast(0) }

    /** Troca (ou tira, com uri nulo) o destino. O histórico do destino antigo é zerado. */
    suspend fun setTarget(t: BackupTarget, uri: String?, name: String) = context.autoBackupStore.edit { p ->
        val k = keys(t)
        k.history.forEach { p.remove(it) }
        if (uri == null) {
            p.remove(k.uri); p.remove(k.name)
        } else {
            p[k.uri] = uri; p[k.name] = name
        }
    }

    /** A pessoa conferiu o lugar e decidiu usá-lo; [head]: impressão digital do que ela viu (ver [BackupTargetState.adoptHead]). */
    suspend fun adopt(t: BackupTarget, head: String) = context.autoBackupStore.edit { it[keys(t).adoptHead] = head }

    /** Vai gravar: esquece a impressão digital, para uma gravação interrompida nunca passar por "nada mudou". */
    suspend fun markWriting(t: BackupTarget, at: Long) = context.autoBackupStore.edit { p ->
        val k = keys(t)
        p.remove(k.hash)
        p[k.attempts] = ((p[k.attempts] ?: emptySet()) + at.toString()).sortedBy { it.toLongOrNull() ?: 0 }.takeLast(50).toSet()
    }

    /** [single]: o arquivo gravado foi o cryo-backup.json da pasta ou o arquivo da nuvem. */
    suspend fun recordWritten(t: BackupTarget, at: Long, hash: String, txCount: Int, owned: Set<String>? = null, single: Boolean = false) =
        context.autoBackupStore.edit { p ->
            val k = keys(t)
            p[k.lastAt] = at; p[k.hash] = hash; p[k.txCount] = txCount
            if (owned != null) p[k.owned] = owned
            if (single) p[k.singleAt] = at
            listOf(k.error, k.errorAt, k.checkedAt, k.attempts, k.adoptHead).forEach { p.remove(it) }
        }

    suspend fun recordUnchanged(t: BackupTarget, at: Long) = context.autoBackupStore.edit { p ->
        val k = keys(t)
        p[k.checkedAt] = at; p.remove(k.error); p.remove(k.errorAt)
    }

    /** O Cryo segurou o backup (para proteger um arquivo). */
    suspend fun recordHeld(t: BackupTarget, at: Long, message: String) = context.autoBackupStore.edit { p ->
        val k = keys(t)
        p[k.error] = message; p[k.errorAt] = at
    }

    /** Não deu para gravar: o próximo backup grava de novo, mesmo que os dados não mudem. */
    suspend fun recordFailure(t: BackupTarget, at: Long, message: String) = context.autoBackupStore.edit { p ->
        val k = keys(t)
        p[k.error] = message; p[k.errorAt] = at; p.remove(k.hash)
        // "Substituir o que estiver lá" sem ter conseguido ler vale só para a tentativa logo depois da decisão.
        if (p[k.adoptHead] == BackupPolicy.ANY) p.remove(k.adoptHead)
    }
}

/* ================================ Regras (puras) ================================ */

/** O que fazer na pasta neste backup. */
sealed interface FolderPlan {
    /** Já existe um cryo-backup.json que não foi gravado por este celular: não substituir sem a pessoa decidir. */
    data object HoldForeign : FolderPlan

    /** Gravar [name]; depois apagar [prune]. [owned]: os arquivos deste celular que ficam na pasta. */
    data class Write(val name: String, val prune: List<String>, val owned: Set<String>) : FolderPlan
}

object BackupPolicy {
    /** Nome do arquivo quando o backup substitui sempre o mesmo. */
    const val SINGLE_NAME = "cryo-backup.json"
    private const val HOUR = 3_600_000L
    private const val DAY = 24 * HOUR
    private val COPY = Regex("""cryo-backup-\d{4}-\d{2}-\d{2}-\d{6}\.json""")
    private val SIDE = Regex("""cryo-backup-\d{4}-\d{2}-\d{2}-\d{6}-new( \(\d+\))?\.json""")
    private val STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss")
    private val EXPORTED_AT = Regex(""""exportedAt"\s*:\s*(\d+)""")

    /** Nome de uma cópia: a data e a hora no nome fazem a ordem alfabética ser a ordem do tempo. */
    fun copyName(now: LocalDateTime): String = "cryo-backup-${now.format(STAMP)}.json"

    /** Nome no formato das cópias automáticas. */
    fun isCopy(name: String): Boolean = COPY.matches(name)

    /**
     * ERR-090: o backup novo gravado ao lado do cryo-backup.json antes de substituí-lo (some quando a substituição dá
     * certo; se ela cair no meio, é a cópia inteira que fica na pasta). Não é uma cópia: nunca entra na conta das cópias.
     */
    fun sideName(now: LocalDateTime): String = "cryo-backup-${now.format(STAMP)}-new.json"

    /** Um backup novo que ficou ao lado (o app de arquivos pode ter acrescentado " (1)" ao nome). */
    fun isSide(name: String): Boolean = SIDE.matches(name)

    /** Qualquer backup do Cryo: o automático, as cópias e os salvos à mão (ex.: "cryo-backup-2026-10-02.json"). */
    fun isCryoFile(name: String): Boolean = name.startsWith("cryo-backup") && name.endsWith(".json")

    /** Cópias a apagar para ficar só com as [keep] mais novas (0 = guardar todas). */
    fun toPrune(names: Collection<String>, keep: Int): List<String> =
        if (keep <= 0) emptyList() else names.filter(::isCopy).sortedDescending().drop(keep)

    /**
     * Decide o que gravar e o que apagar na pasta. Só entram na conta os arquivos que este celular gravou ([owned]):
     * backups de outro celular, salvos à mão ou de antes nunca são apagados, nem substituídos sem [adopt]
     * (a pessoa acabou de conferir o lugar e decidir).
     */
    fun planFolder(
        names: Collection<String>,
        mode: FolderMode,
        keep: Int,
        owned: Set<String>,
        now: LocalDateTime,
        adopt: Boolean,
    ): FolderPlan {
        val mine = names.filter { it in owned }.toSet()
        return when (mode) {
            FolderMode.REPLACE ->
                if (SINGLE_NAME in names && SINGLE_NAME !in owned && !adopt) FolderPlan.HoldForeign
                else FolderPlan.Write(SINGLE_NAME, emptyList(), mine + SINGLE_NAME)
            FolderMode.COPIES -> {
                val name = copyName(now)
                val all = mine + name
                val prune = toPrune(all, keep)
                FolderPlan.Write(name, prune, all - prune.toSet())
            }
        }
    }

    /** Marca de "substituir o que estiver lá" (quando não deu para ler o arquivo antes de a pessoa decidir). */
    const val ANY = "*"

    /** A data escrita no começo de um backup do Cryo. */
    fun exportedAt(head: String): Long? = EXPORTED_AT.find(head.take(400))?.groupValues?.get(1)?.toLongOrNull()

    /**
     * Pode substituir este arquivo? Sim se estiver vazio, se for o que a pessoa viu e decidiu substituir, ou se ainda for
     * o último que este celular gravou (ou tentou gravar). Se outro celular ou app gravou nele depois, a data é outra.
     */
    fun stillOurs(head: String, s: BackupTargetState): Boolean {
        if (head.isBlank()) return true
        if (s.adoptHead != null && (s.adoptHead == ANY || s.adoptHead == hash(head))) return true
        val at = exportedAt(head) ?: return false
        return at == s.singleAt || at in s.attempts
    }

    /**
     * ERR-104 (auditoria do backup 7): [text] é um backup inteiro do Cryo que este celular não gravou nem tentou gravar?
     * A data de dentro não é a do último backup deste celular, nem de uma tentativa dele (inclusive a desta vez,
     * [attempt]), e o arquivo está inteiro (um JSON completo do Cryo: aberto ou trancado). A marca de "a pessoa decidiu
     * substituir" não conta: ela vale para o que estava lá antes, e o que estava lá antes é a própria cópia guardada.
     * Sem data (vazio, a metade de uma gravação) não é um backup inteiro: pode receber a cópia de volta.
     */
    fun othersBackup(text: String, s: BackupTargetState, attempt: Long): Boolean {
        if (text.isBlank()) return false
        val at = exportedAt(text) ?: return false
        if (at == attempt || at == s.singleAt || at in s.attempts) return false
        return runCatching { JSONObject(text).optString("app") == "Cryo" }.getOrDefault(false)
    }

    /** Está na hora? Uma hora de folga para o horário não escorregar um pouco a cada dia. */
    fun isDue(lastAt: Long?, frequency: BackupFrequency, now: Long): Boolean =
        lastAt == null || now - lastAt >= frequency.days * DAY - HOUR

    fun hash(text: String): String =
        MessageDigest.getInstance(Res.s(R.string.backup_sha_256)).digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    /** Impressão digital só dos dados (sem a hora do backup). */
    fun dataHash(s: Snapshot): String = hash(Backup.export(s, exportedAt = 0))

    /**
     * A impressão digital do que o backup automático grava: os dados e a arrumação das telas (que vai junto desde a 1.7,
     * RF-ORG-04), sem a hora. ERR-096: só com os dados, mudar só a arrumação nunca fazia gravar ("nada mudou") e a cópia
     * ficava com a arrumação antiga. Sem arrumação nenhuma, é a mesma de [dataHash].
     */
    fun backupHash(s: Snapshot, layouts: Map<String, String>): String = hash(Backup.export(s, exportedAt = 0, layouts = layouts))

    /** Sem nada cadastrado não há o que proteger, e um backup vazio poderia substituir um bom. */
    fun hasData(s: Snapshot): Boolean =
        s.txs.isNotEmpty() || s.accounts.isNotEmpty() || s.cards.isNotEmpty() || s.goals.isNotEmpty() ||
            s.bills.isNotEmpty() || s.debts.isNotEmpty() || s.investments.isNotEmpty()

    /**
     * Sumiu muita coisa desde o último backup (ex.: "Apagar todos os dados" sem querer)? Então o backup automático
     * pausa, para não trocar nem empurrar para fora os backups bons; só o "Fazer backup agora" grava.
     */
    fun shrankTooMuch(lastCount: Int?, nowCount: Int): Boolean =
        lastCount != null && lastCount >= 20 && nowCount * 2 < lastCount
}

/* ============================== Gravação dos arquivos ============================== */

/** Um arquivo dentro da pasta do backup. */
data class FolderFile(val name: String, val uri: Uri, val modified: Long)

interface BackupStorage {
    /** Os arquivos da pasta. */
    fun list(treeUri: Uri): List<FolderFile>
    /** Cria o arquivo [name] na pasta e grava. Se a gravação falhar, apaga o arquivo criado (nada de backup vazio). */
    fun create(treeUri: Uri, name: String, json: String): Uri
    /** Substitui o conteúdo de um arquivo que já existe (na pasta ou na nuvem). */
    fun overwrite(uri: Uri, json: String)
    fun delete(uri: Uri)
    fun read(uri: Uri): String?
    /** Só o começo do arquivo (para conferir a data dentro dele sem ler tudo). */
    fun readStart(uri: Uri): String?
    /**
     * ERR-097 (auditoria do backup 6): o arquivo inteiro, byte a byte (para guardar a cópia exatamente como está: um
     * backup trancado continua trancado). Null se for maior que um backup pode ser.
     */
    fun readBytes(uri: Uri): ByteArray?
    /** Substitui o conteúdo pelos bytes de uma cópia guardada ([readBytes]). */
    fun overwriteBytes(uri: Uri, bytes: ByteArray)
}

/** Ler e gravar um arquivo escolhido pelo seletor de arquivos do Android. */
object SafFiles {
    /**
     * "wt" apaga o conteúdo anterior antes de gravar. Nem toda nuvem aceita esse modo (e cada uma recusa de um
     * jeito), então tenta "w" em seguida; se "w" também falhar, o erro dele é o que vale.
     */
    fun write(resolver: ContentResolver, uri: Uri, text: String) = writeBytes(resolver, uri, text.toByteArray(Charsets.UTF_8))

    fun writeBytes(resolver: ContentResolver, uri: Uri, bytes: ByteArray) {
        val out = try {
            resolver.openOutputStream(uri, "wt")
        } catch (e: Exception) {
            null
        } ?: resolver.openOutputStream(uri, "w") ?: throw IOException(Res.s(R.string.backup_nao_foi_possivel_abrir))
        out.use { it.write(bytes); it.flush() }
    }

    /** O texto do arquivo, ou null se não abriu ou é maior que um backup pode ser (um arquivo enorme não estoura a memória). */
    fun read(resolver: ContentResolver, uri: Uri): String? =
        readBytes(resolver, uri, Backup.MAX_BYTES)?.toString(Charsets.UTF_8)

    /** O arquivo inteiro, ou null se for maior que [max] bytes (não lê o resto: um arquivo enorme não estoura a memória). */
    fun readBytes(resolver: ContentResolver, uri: Uri, max: Int): ByteArray? {
        val input = resolver.openInputStream(uri) ?: throw FileNotFoundException(Res.s(R.string.backup_nao_foi_possivel_abrir))
        return input.use {
            val out = java.io.ByteArrayOutputStream()
            val buf = ByteArray(64 * 1024)
            var total = 0
            while (true) {
                val n = it.read(buf)
                if (n < 0) break
                total += n
                if (total > max) return null
                out.write(buf, 0, n)
            }
            out.toByteArray()
        }
    }

    /** Nome do arquivo, como o seletor mostra (ou null se o provedor não disser). */
    fun displayName(resolver: ContentResolver, uri: Uri): String? = runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null as Bundle?, null)?.use { c ->
            val col = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (col >= 0 && c.moveToFirst()) c.getString(col) else null
        }
    }.getOrNull()

    fun readStart(resolver: ContentResolver, uri: Uri, max: Int = 512): String? =
        resolver.openInputStream(uri)?.use { input ->
            val buf = ByteArray(max)
            var n = 0
            while (n < max) {
                val r = input.read(buf, n, max - n)
                if (r < 0) break
                n += r
            }
            String(buf, 0, n, Charsets.UTF_8)
        }
}

/** Grava pelo seletor de arquivos do Android (pasta do celular ou app de nuvem). */
class SafBackupStorage(private val context: Context) : BackupStorage {
    private val resolver get() = context.contentResolver

    override fun list(treeUri: Uri): List<FolderFile> {
        val parentId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
        val cols = arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_LAST_MODIFIED)
        // Forma de consulta com Bundle: é a que os provedores de documentos (pasta, nuvem) entendem.
        val cursor = resolver.query(childrenUri, cols, null as Bundle?, null) ?: throw FileNotFoundException(Res.s(R.string.backup_pasta_indisponivel))
        return cursor.use { c ->
            // Busca as colunas pelo nome: alguns provedores devolvem mais colunas, ou em outra ordem.
            val idCol = c.getColumnIndex(Document.COLUMN_DOCUMENT_ID)
            val nameCol = c.getColumnIndex(Document.COLUMN_DISPLAY_NAME)
            val modCol = c.getColumnIndex(Document.COLUMN_LAST_MODIFIED)
            if (idCol < 0 || nameCol < 0) throw IOException(Res.s(R.string.backup_pasta_nao_informou_arquivos))
            buildList {
                while (c.moveToNext()) {
                    val id = c.getString(idCol) ?: continue
                    val name = c.getString(nameCol) ?: continue
                    val modified = if (modCol >= 0 && !c.isNull(modCol)) c.getLong(modCol) else 0L
                    add(FolderFile(name, DocumentsContract.buildDocumentUriUsingTree(treeUri, id), modified))
                }
            }
        }
    }

    override fun create(treeUri: Uri, name: String, json: String): Uri {
        val parent = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
        val doc = DocumentsContract.createDocument(resolver, parent, "application/json", name)
            ?: throw IOException(Res.s(R.string.backup_nao_foi_possivel_criar))
        try {
            SafFiles.write(resolver, doc, json)
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, doc) }
            throw e
        }
        return doc
    }

    override fun overwrite(uri: Uri, json: String) = SafFiles.write(resolver, uri, json)

    override fun delete(uri: Uri) {
        if (!DocumentsContract.deleteDocument(resolver, uri)) throw IOException(Res.s(R.string.backup_nao_foi_possivel_apagar))
    }

    override fun read(uri: Uri): String? = SafFiles.read(resolver, uri)

    override fun readStart(uri: Uri): String? = SafFiles.readStart(resolver, uri)

    override fun readBytes(uri: Uri): ByteArray? = SafFiles.readBytes(resolver, uri, Backup.MAX_BYTES)

    override fun overwriteBytes(uri: Uri, bytes: ByteArray) = SafFiles.writeBytes(resolver, uri, bytes)
}

/* ============================== Quem faz o backup ============================== */

enum class BackupStatus {
    WRITTEN, UNCHANGED, NOT_DUE, NOTHING_TO_SAVE,
    /** O Cryo não gravou para proteger um backup (sumiu muita coisa, ou o arquivo não é deste celular). */
    HELD,
    FAILED,
}

data class BackupOutcome(val target: BackupTarget, val status: BackupStatus, val message: String? = null, val fileName: String? = null)

/** Um backup do Cryo que já estava no lugar escolhido, com dados diferentes dos deste celular. */
data class FoundBackup(val restored: Backup.Restored, val currentTxs: Int, val currentAccounts: Int) {
    val txs: Int get() = restored.snapshot.txs.size
    val accounts: Int get() = restored.snapshot.accounts.size
    val exportedAt: Long? get() = restored.exportedAt

    /** O backup tem mais movimentações que o celular: o mais provável é querer restaurar. */
    val richer: Boolean get() = txs > currentTxs
}

/** O que já existe no lugar que a pessoa acabou de escolher. */
sealed interface PlaceCheck {
    /** Nada a proteger: pode usar direto. */
    data object Clear : PlaceCheck

    /**
     * Um backup do Cryo diferente dos dados deste celular. [atRisk]: usar o lugar substituiria esse arquivo. [side]:
     * ERR-097 (auditoria do backup 6), o cryo-backup.json da pasta está danificado e este é o backup inteiro que ficou ao
     * lado dele (o nome do arquivo), de uma substituição que não terminou. [sideLocked]: ERR-103 (auditoria do backup 7),
     * o cryo-backup.json não está danificado, e sim trancado com uma senha que este celular não abre (o aviso da senha
     * continua: se a pessoa seguir, ele é substituído).
     */
    data class HasBackup(val found: FoundBackup, val atRisk: Boolean, val side: String? = null, val sideLocked: Boolean = false) : PlaceCheck

    /** O arquivo que seria substituído não pôde ser lido ou não é um backup do Cryo: a pessoa confirma. */
    data class CantRead(val reason: String) : PlaceCheck

    /** Não deu nem para ver o que tem no lugar. */
    data class Unreachable(val reason: String) : PlaceCheck
}

class AutoBackupRunner(
    private val repo: FinanceRepository,
    private val store: AutoBackupStore,
    private val storage: BackupStorage,
    /** ERR-097 (auditoria do backup 6): onde fica a cópia do backup da nuvem enquanto ele é substituído. */
    private val recovery: BackupRecovery,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
    /** Falso no modo de teste: os dados de exemplo nunca vão para os lugares de backup de verdade. */
    val enabled: Boolean = true,
    /** RF-SEG-03: com a proteção ligada, os backups saem trancados com a senha (e são abertos com a chave guardada). */
    private val protection: BackupProtection? = null,
    /** RF-ORG-04 (1.7): a arrumação das telas, que vai junto no backup. */
    private val layouts: suspend () -> Map<String, String> = { emptyMap() },
) {
    private val mutex = Mutex()

    /**
     * [force]: grava agora, mesmo fora do horário, sem mudanças ou depois de sumir muita coisa ("Fazer backup agora").
     * Nunca substitui um arquivo que não é deste celular: isso só depois que a pessoa confere o lugar ([adopt]).
     * [only]: só um destino.
     */
    suspend fun run(force: Boolean, only: BackupTarget? = null): List<BackupOutcome> {
        if (!enabled) return emptyList()
        return mutex.withLock { withContext(Dispatchers.IO) { runLocked(force, only) } }
    }

    /**
     * A pessoa conferiu o lugar e decidiu usá-lo: guarda a impressão digital do arquivo que ela viu, que o primeiro
     * backup pode substituir (e só ele: se outro conteúdo aparecer lá depois, o Cryo segura de novo).
     */
    suspend fun adopt(t: BackupTarget, uri: Uri, mode: FolderMode) = withContext(Dispatchers.IO) {
        val head = try {
            val file = when {
                t == BackupTarget.CLOUD -> uri
                mode == FolderMode.REPLACE -> storage.list(uri).firstOrNull { it.name == BackupPolicy.SINGLE_NAME }?.uri
                else -> null
            }
            val text = file?.let { storage.readStart(it) }.orEmpty()
            if (text.isBlank()) "" else BackupPolicy.hash(text)
        } catch (e: Exception) {
            BackupPolicy.ANY
        }
        store.adopt(t, head)
    }

    /**
     * ERR-102 (auditoria do backup 7): o "Descartar" da cópia guardada neste celular ([BackupRecovery.discard]). Espera a
     * vez, como uma substituição: com um backup em andamento, só descarta depois que ele termina, e só se a cópia ainda
     * for a que a pessoa viu (o backup pode tê-la usado de novo, devolvido para a nuvem ou trocado por uma mais nova).
     */
    suspend fun discard(copy: BackupRecovery.Copy): BackupRecovery.Discard =
        mutex.withLock { withContext(Dispatchers.IO) { recovery.discard(copy) } }

    private suspend fun runLocked(force: Boolean, only: BackupTarget?): List<BackupOutcome> {
        val st = store.current()
        if (!force && !st.enabled) return emptyList()
        val targets = BackupTarget.entries.filter { (only == null || it == only) && st.target(it).isSet }
        if (targets.isEmpty()) return emptyList()
        val now = clock()
        // Depois de um problema, tenta de novo na próxima conferência, sem esperar o dia/semana/mês.
        val due = targets.filter {
            val s = st.target(it)
            force || s.lastError != null || BackupPolicy.isDue(s.lastAt, st.frequency, now)
        }
        if (due.isEmpty()) return targets.map { BackupOutcome(it, BackupStatus.NOT_DUE) }

        val snap = try {
            repo.loadOnce()
        } catch (e: Exception) {
            return due.map { BackupOutcome(it, BackupStatus.FAILED, BackupErrors.READ_DATA) }
        }
        if (!BackupPolicy.hasData(snap)) return due.map { BackupOutcome(it, BackupStatus.NOTHING_TO_SAVE) }
        val arrangement = runCatching { layouts() }.getOrDefault(emptyMap())
        // A impressão digital é sempre do que vai aberto no arquivo (os dados e a arrumação das telas, ERR-096): ligar ou
        // desligar a senha não faz gravar cópia igual à toa.
        val hash = BackupPolicy.backupHash(snap, arrangement)
        val json = try {
            Backup.export(snap, exportedAt = now, layouts = arrangement).let { protection?.seal(it, now) ?: it }
        } catch (e: BackupProtection.Unavailable) {
            // RF-SEG-03: a proteção está ligada e o cofre não abriu. Sem senha nada é gravado; a pessoa é avisada.
            return due.map { t ->
                runCatching { store.recordFailure(t, now, BackupErrors.PROTECTION) }
                BackupOutcome(t, BackupStatus.FAILED, BackupErrors.PROTECTION)
            }
        }
        val localNow = LocalDateTime.ofInstant(Instant.ofEpochMilli(now), zone())
        return due.map { t -> backupOne(t, st, force, snap, hash, json, now, localNow) }
    }

    private suspend fun backupOne(
        t: BackupTarget,
        st: AutoBackupSettings,
        force: Boolean,
        snap: Snapshot,
        hash: String,
        json: String,
        now: Long,
        localNow: LocalDateTime,
    ): BackupOutcome {
        val state = st.target(t)
        return try {
            if (!force && state.lastHash == hash) {
                store.recordUnchanged(t, now)
                return BackupOutcome(t, BackupStatus.UNCHANGED)
            }
            if (!force && BackupPolicy.shrankTooMuch(state.lastTxCount, snap.txs.size)) {
                return held(t, now, BackupErrors.shrank(state.lastTxCount ?: 0, snap.txs.size))
            }
            val uri = Uri.parse(state.uri)
            when (t) {
                BackupTarget.FOLDER -> {
                    val files = storage.list(uri)
                    when (val plan = BackupPolicy.planFolder(files.map { it.name }, st.folderMode, st.keep, state.owned, localNow, state.adopting)) {
                        FolderPlan.HoldForeign -> held(t, now, BackupErrors.FOREIGN)
                        is FolderPlan.Write -> {
                            val existing = files.firstOrNull { it.name == plan.name }
                            if (existing != null && plan.name == BackupPolicy.SINGLE_NAME && !stillOurs(existing.uri, state)) {
                                return held(t, now, BackupErrors.CHANGED_FOLDER)
                            }
                            store.markWriting(t, now)
                            // ERR-090: substituir nunca deixa a pasta sem uma cópia inteira (o novo vai ao lado primeiro).
                            // Auditoria do backup 6: o arquivo novo também é lido de volta antes de as antigas e as que
                            // ficaram ao lado saírem (uma gravação que para no meio sem erro nenhum não apaga nada).
                            val side = if (existing != null) replaceSafely(uri, existing, json, localNow) else {
                                createConfirmed(uri, plan.name, json)
                                null
                            }
                            // Só apaga as antigas depois que a nova foi gravada; se não conseguir apagar, tenta da próxima vez.
                            val kept = plan.prune.filterNot { n ->
                                val f = files.firstOrNull { it.name == n }
                                f == null || runCatching { storage.delete(f.uri) }.isSuccess
                            }
                            // O que sobrou de uma substituição que caiu no meio sai agora (e o que não deu para apagar fica
                            // marcado como deste celular, para sair numa próxima vez).
                            val leftovers = cleanSides(files, state) + listOfNotNull(side)
                            store.recordWritten(t, now, hash, snap.txs.size, plan.owned + kept + leftovers, single = plan.name == BackupPolicy.SINGLE_NAME)
                            BackupOutcome(t, BackupStatus.WRITTEN, fileName = plan.name)
                        }
                    }
                }
                BackupTarget.CLOUD -> {
                    if (!stillOurs(uri, state)) return held(t, now, BackupErrors.CHANGED_CLOUD)
                    val key = checkNotNull(state.uri)
                    // ERR-097 (auditoria do backup 6): na nuvem o Cryo só tem acesso a este arquivo (o seletor não deixa
                    // gravar outro ao lado) e o "wt" o esvazia antes de gravar. Antes de tocar nele, o que está lá vai
                    // inteiro para uma cópia neste celular ([BackupRecovery]), gravada e conferida; se não der para ler
                    // ou guardar, nada é mudado. A cópia só sai depois que o backup novo é lido de volta inteiro. Se
                    // houver uma cópia de uma substituição que não terminou, é ela que vale (o que está na nuvem pode
                    // ser a metade daquela gravação), a menos que um backup tenha sido conferido depois dela.
                    // Enquanto grava, a cópia não aparece em Ajustes (só se sobrar depois).
                    recovery.protecting(key) {
                        var copy = recovery.find(key)
                        if (copy != null && BackupRecovery.stale(copy, state.singleAt)) {
                            recovery.remove(copy)
                            copy = null
                        }
                        if (copy == null) {
                            val before = try {
                                storage.readBytes(uri)
                            } catch (e: Exception) {
                                throw CheckFailed(e)
                            } ?: throw CantPreserve(null) // maior que qualquer backup: não dá para guardar a cópia
                            // A conferência vale para os bytes que vão ser guardados (outro celular pode ter gravado entre as leituras).
                            if (!BackupPolicy.stillOurs(String(before, 0, minOf(before.size, 512), Charsets.UTF_8), state)) {
                                return held(t, now, BackupErrors.CHANGED_CLOUD)
                            }
                            if (!isBlank(before)) {
                                copy = try {
                                    recovery.save(key, state.name, before, now, state.singleAt)
                                } catch (e: Exception) {
                                    throw CantPreserve(e)
                                }
                            }
                        }
                        store.markWriting(t, now)
                        try {
                            storage.overwrite(uri, json)
                            confirm(uri, json)
                        } catch (e: Exception) {
                            if (copy == null) throw e
                            // Devolve a cópia ao arquivo da nuvem; se nem isso der, ela continua guardada neste celular.
                            // ERR-104: se agora a nuvem tem um backup inteiro de outro celular, nada é gravado por cima.
                            when (putBack(uri, copy, state, now)) {
                                PutBack.DONE -> recovery.remove(copy)
                                PutBack.CONFLICT -> throw CloudConflict(e)
                                PutBack.FAILED -> throw KeptOnPhone(e)
                            }
                            throw e
                        }
                        store.recordWritten(t, now, hash, snap.txs.size, single = true)
                        // ERR-102: sai exatamente a cópia que este backup usou. Se não der para apagar agora, ela sai na
                        // próxima vez (um backup foi conferido depois dela).
                        copy?.let { used -> runCatching { recovery.remove(used) } }
                        BackupOutcome(t, BackupStatus.WRITTEN)
                    }
                }
            }
        } catch (e: Exception) {
            val msg = BackupErrors.message(e, t)
            runCatching { store.recordFailure(t, now, msg) }
            BackupOutcome(t, BackupStatus.FAILED, msg)
        }
    }

    /**
     * ERR-090: substituir um arquivo da pasta sem nunca ficar sem uma cópia inteira. O "wt" apaga o conteúdo antes de
     * gravar; se a gravação cai no meio (disco cheio, o app de arquivos fechou), o arquivo fica vazio ou pela metade e a
     * cópia anterior se perde. Por isso o novo é gravado primeiro ao lado ([BackupPolicy.sideName]) e conferido; só então
     * o arquivo de sempre é substituído (e conferido). Se essa parte falhar, o novo continua inteiro na pasta, e o próximo
     * backup arruma. Devolve o nome do novo se ele não pôde ser apagado no fim (sai numa próxima vez).
     */
    private fun replaceSafely(tree: Uri, existing: FolderFile, json: String, localNow: LocalDateTime): String? {
        val name = BackupPolicy.sideName(localNow)
        val side = createConfirmed(tree, name, json)
        storage.overwrite(existing.uri, json)
        confirm(existing.uri, json)
        return if (runCatching { storage.delete(side) }.isSuccess) null else name
    }

    /**
     * ERR-097 (auditoria do backup 6): cria o arquivo e lê de volta. Se ele não ficou inteiro (mesmo sem erro nenhum na
     * gravação), é apagado (acabou de ser criado por este celular) e nada mais acontece neste backup.
     */
    private fun createConfirmed(tree: Uri, name: String, json: String): Uri {
        val doc = storage.create(tree, name, json)
        try {
            confirm(doc, json)
        } catch (e: Exception) {
            runCatching { storage.delete(doc) }
            throw e
        }
        return doc
    }

    /** ERR-090: o arquivo ficou inteiro? Lê de volta e compara com o que foi gravado. */
    private fun confirm(uri: Uri, json: String) {
        if (storage.read(uri) != json) throw IOException(Res.s(R.string.backup_nao_consegui_gravar_sem))
    }

    /** O que aconteceu ao devolver a cópia para a nuvem ([putBack]). */
    private enum class PutBack { DONE, CONFLICT, FAILED }

    /**
     * ERR-097 (auditoria do backup 6): devolve a cópia guardada ao arquivo da nuvem e confere. Se o arquivo ainda está
     * igual a ela (a nuvem recusou antes de mexer nele), nem grava.
     *
     * ERR-104 (auditoria do backup 7): antes de gravar, olha o que está lá agora. Antes, qualquer diferença fazia
     * devolver a cópia por cima: se, depois da falha, a nuvem mostrasse um backup inteiro que outro celular gravou nesse
     * meio-tempo, ele era apagado. Agora isso é um conflito ([CONFLICT]): nada é gravado, a cópia continua guardada neste
     * celular e a pessoa decide em Ajustes › Backup automático. Só o que não é um backup inteiro de outro celular (o
     * arquivo vazio que o "wt" deixou, a metade desta gravação, uma tentativa anterior deste celular) recebe a cópia.
     * Num provedor sem gravação condicional (o seletor do Android não tem), ainda sobra uma janela pequena entre olhar e
     * gravar: é o limite do que dá para fazer daqui.
     */
    private fun putBack(uri: Uri, copy: BackupRecovery.Copy, state: BackupTargetState, attempt: Long): PutBack {
        val bytes = recovery.bytes(copy) ?: return PutBack.FAILED
        val current = try {
            storage.readBytes(uri)
        } catch (e: Exception) {
            return PutBack.FAILED
        }
        if (current != null && current.contentEquals(bytes)) return PutBack.DONE
        if (current != null && BackupPolicy.othersBackup(String(current, Charsets.UTF_8), state, attempt)) return PutBack.CONFLICT
        return try {
            storage.overwriteBytes(uri, bytes)
            if (storage.readBytes(uri)?.contentEquals(bytes) == true) PutBack.DONE else PutBack.FAILED
        } catch (e: Exception) {
            PutBack.FAILED
        }
    }

    /** Um arquivo vazio, ou só com espaços: não há o que guardar. */
    private fun isBlank(b: ByteArray) = b.all { it == 0x20.toByte() || it == 0x0A.toByte() || it == 0x0D.toByte() || it == 0x09.toByte() }

    /** ERR-097 (auditoria do backup 6): não deu para guardar neste celular a cópia do que está na nuvem; nada foi mudado. */
    class CantPreserve(cause: Throwable?) : IOException(cause)

    /** ERR-097 (auditoria do backup 6): a gravação na nuvem não terminou e a cópia anterior ficou guardada neste celular. */
    class KeptOnPhone(cause: Throwable) : IOException(cause)

    /**
     * ERR-104 (auditoria do backup 7): a gravação na nuvem não terminou e, nesse meio-tempo, outro celular (ou app) pôs lá
     * um backup inteiro. Ele ficou como estava, e a cópia anterior ficou guardada neste celular para a pessoa decidir.
     */
    class CloudConflict(cause: Throwable) : IOException(cause)

    /**
     * ERR-090: apaga os backups novos que ficaram ao lado de substituições que caíram no meio, se forem deste celular (a
     * data dentro deles é de uma tentativa deste celular, ou o nome já estava marcado como dele). Devolve os que não deu
     * para apagar.
     */
    private fun cleanSides(files: List<FolderFile>, state: BackupTargetState): Set<String> =
        files.filter { BackupPolicy.isSide(it.name) && (it.name in state.owned || runCatching { ownSide(it.uri, state) }.getOrDefault(false)) }
            .filterNot { runCatching { storage.delete(it.uri) }.isSuccess }
            .mapTo(HashSet()) { it.name }

    /**
     * ERR-097 (auditoria do backup 6): o arquivo ao lado é deste celular? Vazio (não há o que perder) ou com a data de uma
     * tentativa deste celular. Nunca pela marca de "a pessoa decidiu substituir" ([BackupTargetState.adoptHead]): ela vale
     * só para o cryo-backup.json que a pessoa viu; com "substituir o que estiver lá" (o arquivo não abriu), ela apagaria
     * o backup que outro celular deixou ao lado.
     */
    private fun ownSide(uri: Uri, s: BackupTargetState): Boolean {
        val head = storage.readStart(uri).orEmpty()
        if (head.isBlank()) return true
        val at = BackupPolicy.exportedAt(head) ?: return false
        return at == s.singleAt || at in s.attempts
    }

    /** Não deu para conferir o arquivo antes de substituir (ex.: nuvem sem conexão). */
    class CheckFailed(cause: Throwable) : IOException(cause)

    private fun stillOurs(uri: Uri, s: BackupTargetState): Boolean {
        val head = try {
            storage.readStart(uri)
        } catch (e: Exception) {
            throw CheckFailed(e)
        }
        return BackupPolicy.stillOurs(head.orEmpty(), s)
    }

    private suspend fun held(t: BackupTarget, now: Long, msg: String): BackupOutcome {
        store.recordHeld(t, now, msg)
        return BackupOutcome(t, BackupStatus.HELD, msg)
    }

    /**
     * Antes de passar a usar um lugar: o que já existe nele? Assim nenhum backup é substituído sem a pessoa decidir,
     * e dá para restaurar dali mesmo (ex.: celular novo apontando para a nuvem do celular antigo).
     * [mode]: como a pasta vai ser usada (no "substituir sempre o mesmo", o cryo-backup.json que já estiver lá corre risco).
     */
    suspend fun inspect(t: BackupTarget, uri: Uri, mode: FolderMode): PlaceCheck = withContext(Dispatchers.IO) {
        val atRisk: Uri?
        val others: List<Uri>
        var sides: List<FolderFile> = emptyList()
        if (t == BackupTarget.CLOUD) {
            atRisk = uri
            others = emptyList()
        } else {
            val files = try {
                storage.list(uri)
            } catch (e: Exception) {
                return@withContext PlaceCheck.Unreachable(BackupErrors.CANT_OPEN_FOLDER)
            }
            atRisk = if (mode == FolderMode.REPLACE) files.firstOrNull { it.name == BackupPolicy.SINGLE_NAME }?.uri else null
            // O nome tem a data e a hora: em ordem alfabética, o mais novo vem primeiro.
            sides = files.filter { BackupPolicy.isSide(it.name) }.sortedByDescending { it.name }
            others = files.filter { BackupPolicy.isCryoFile(it.name) && it.uri != atRisk }
                .sortedWith(compareByDescending<FolderFile> { it.modified }.thenByDescending { it.name })
                .take(3).map { it.uri }
        }
        val current = repo.loadOnce()
        val currentHash = BackupPolicy.dataHash(current)
        fun differs(r: Backup.Restored) = BackupPolicy.hasData(r.snapshot) && BackupPolicy.dataHash(r.snapshot) != currentHash
        fun found(r: Backup.Restored, risk: Boolean) = PlaceCheck.HasBackup(FoundBackup(r, current.txs.size, current.accounts.size), risk)

        if (atRisk != null) {
            var damaged: String? = null
            var locked = false
            val text = try {
                storage.read(atRisk)
            } catch (e: Exception) {
                damaged = BackupErrors.CANT_READ
                null
            }
            if (!text.isNullOrBlank()) {
                when (val p = parse(text)) {
                    is Parsed.Ok -> if (differs(p.restored)) return@withContext found(p.restored, true)
                    is Parsed.Broken -> damaged = p.reason
                    // Protegido com outra senha (ou de outro aparelho): restaurar é por Ajustes, que pede a senha.
                    // ERR-103 (auditoria do backup 7): o aviso continua, mas antes a procura olha o backup inteiro ao lado
                    // (antes, parava aqui e escondia o backup do lado).
                    Parsed.Locked -> locked = true
                    // Na nuvem, o seletor do Android já perguntou se podia substituir esse arquivo; na pasta, não.
                    Parsed.NotCryo -> if (t == BackupTarget.FOLDER) return@withContext PlaceCheck.CantRead(BackupErrors.NOT_CRYO)
                }
            }
            if (damaged != null || locked || text.isNullOrBlank()) {
                // ERR-097 (auditoria do backup 6): o cryo-backup.json não abre ou ficou vazio (a substituição caiu no
                // meio, o "wt" já o tinha esvaziado), mas o backup novo pode ter ficado inteiro ao lado: ele é oferecido
                // para restaurar, com a pessoa decidindo (nada é apagado nem substituído sem ela). ERR-103: o mesmo
                // quando ele está trancado com uma senha que este celular não abre (a senha mudou no meio do caminho);
                // aí ele é um backup inteiro, e seguir por aqui o substitui (atRisk: o botão diz "Substituir").
                for (f in sides) {
                    val r = runCatching { storage.read(f.uri) }.getOrNull()?.let { (parse(it) as? Parsed.Ok)?.restored } ?: continue
                    if (differs(r)) {
                        return@withContext PlaceCheck.HasBackup(
                            FoundBackup(r, current.txs.size, current.accounts.size), atRisk = locked, side = f.name, sideLocked = locked,
                        )
                    }
                    break // o mais novo é igual a este celular: nada a restaurar
                }
                if (locked) return@withContext PlaceCheck.CantRead(BackupErrors.LOCKED)
                if (damaged != null) return@withContext PlaceCheck.CantRead(damaged)
            }
        }
        for (u in others) {
            val text = runCatching { storage.read(u) }.getOrNull() ?: continue
            val restored = (parse(text) as? Parsed.Ok)?.restored ?: continue
            if (differs(restored)) return@withContext found(restored, false)
            break // o backup mais novo é igual a este celular: nada a oferecer
        }
        PlaceCheck.Clear
    }

    private sealed interface Parsed {
        data class Ok(val restored: Backup.Restored) : Parsed
        data class Broken(val reason: String) : Parsed
        data object NotCryo : Parsed
        data object Locked : Parsed
    }

    private fun parse(raw: String): Parsed = try {
        // Protegido com senha: abre com a chave deste aparelho; se não abrir, é de outra senha. ERR-103 (auditoria do
        // backup 7): a menos que esteja cortado no meio ou mexido, e aí é um backup danificado, não "de outra senha".
        val text = if (BackupCrypto.isEncrypted(raw)) {
            if (!BackupCrypto.wellFormed(raw)) return Parsed.Broken(BackupErrors.DAMAGED)
            when (val opened = protection?.key()?.let { BackupCrypto.openWithKey(raw, it) }) {
                is BackupCrypto.Opened.Ok -> opened.json
                BackupCrypto.Opened.Damaged -> return Parsed.Broken(BackupErrors.DAMAGED)
                BackupCrypto.Opened.OtherKey, null -> return Parsed.Locked
            }
        } else raw
        // Uma cópia dos dados de teste (modo desenvolvedor) nunca é oferecida para restaurar nem é substituída sozinha.
        Backup.import(text).let { if (it.testMode) Parsed.NotCryo else Parsed.Ok(it) }
    } catch (e: Exception) {
        val text = raw
        when {
            // O começo do arquivo diz que é do Cryo: é um backup, só que não deu para ler.
            !text.take(300).contains("\"Cryo\"") -> Parsed.NotCryo
            e is Backup.NewerVersion -> Parsed.Broken(BackupErrors.NEWER)
            else -> Parsed.Broken(BackupErrors.DAMAGED)
        }
    }
}

object BackupErrors {
    val FOREIGN: String get() = Res.s(R.string.backup_err_foreign)
    val CHANGED_FOLDER: String get() = Res.s(R.string.backup_err_changed_folder)
    val CHANGED_CLOUD: String get() = Res.s(R.string.backup_err_changed_cloud)
    val CANT_READ: String get() = Res.s(R.string.backup_err_cant_read)
    val NEWER: String get() = Res.s(R.string.backup_err_newer)
    val DAMAGED: String get() = Res.s(R.string.backup_err_damaged)
    val NOT_CRYO: String get() = Res.s(R.string.backup_err_not_cryo)
    val LOCKED: String get() = Res.s(R.string.sec_backup_locked_found)
    val CANT_OPEN_FOLDER: String get() = Res.s(R.string.backup_err_cant_open_folder)
    val READ_DATA: String get() = Res.s(R.string.backup_err_read_data)
    val PROTECTION: String get() = Res.s(R.string.sec_protection_unavailable)
    val CANT_CHECK: String get() = Res.s(R.string.backup_err_cant_check)
    val CANT_PRESERVE: String get() = Res.s(R.string.backup_err_cant_preserve)
    val KEPT_ON_PHONE: String get() = Res.s(R.string.backup_err_kept_on_phone)
    val CLOUD_CONFLICT: String get() = Res.s(R.string.backup_err_cloud_conflict)

    fun message(e: Throwable, t: BackupTarget): String {
        val where = if (t == BackupTarget.FOLDER) Res.s(R.string.backup_pasta_3) else Res.s(R.string.backup_arquivo)
        return when {
            e is SecurityException || e.cause is SecurityException -> Res.s(R.string.backup_cryo_perdeu_permissao_para, where)
            e is AutoBackupRunner.KeptOnPhone -> KEPT_ON_PHONE
            e is AutoBackupRunner.CloudConflict -> CLOUD_CONFLICT
            e is AutoBackupRunner.CantPreserve -> CANT_PRESERVE
            e is AutoBackupRunner.CheckFailed -> CANT_CHECK
            e is FileNotFoundException || e is IllegalArgumentException ->
                if (t == BackupTarget.FOLDER) Res.s(R.string.backup_pasta_nao_existe_mais) else Res.s(R.string.backup_arquivo_nao_existe_mais)
            else -> Res.s(R.string.backup_nao_consegui_gravar_sem)
        }
    }

    fun shrank(before: Int, now: Int): String =
        Res.s(R.string.backup_movimentacoes_cairam_para_desde, before, now)
}

/* ============================== Nomes e permissões ============================== */

object BackupPlaces {
    private val known = mapOf(
        "com.android.externalstorage.documents" to Res.s(R.string.backup_celular_3),
        "com.android.providers.downloads.documents" to Res.s(R.string.backup_downloads),
        "com.google.android.apps.docs.storage" to Res.s(R.string.backup_google_drive),
        "com.microsoft.skydrive.content.StorageAccessProvider" to "OneDrive",
        "org.nextcloud.documents" to "Nextcloud",
        "com.owncloud.android.providers" to "ownCloud",
        "com.dropbox.product.android.dbapp.document_provider.documents" to "Dropbox",
    )

    /** Ex.: "Documents/Cryo · no celular" ou "Backups · Nextcloud". */
    fun describeFolder(context: Context, treeUri: Uri): String {
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
        if (treeUri.authority == "com.android.externalstorage.documents" && docId != null) {
            val volume = docId.substringBefore(':')
            val path = docId.substringAfter(':', "").ifBlank { "pasta principal" }
            return if (volume == "primary") Res.s(R.string.backup_celular_2, path) else Res.s(R.string.backup_cartao_memoria, path)
        }
        val name = docId?.let { queryName(context, DocumentsContract.buildDocumentUriUsingTree(treeUri, it)) } ?: Res.s(R.string.backup_pasta_2)
        return "$name · ${providerName(context, treeUri)}"
    }

    /** Ex.: "cryo-backup.json · Google Drive". */
    fun describeFile(context: Context, uri: Uri): String {
        val name = queryName(context, uri) ?: BackupPolicy.SINGLE_NAME
        return "$name · ${providerName(context, uri)}"
    }

    private fun providerName(context: Context, uri: Uri): String {
        val authority = uri.authority ?: return "nuvem"
        known[authority]?.let { return it }
        return runCatching {
            val pm = context.packageManager
            pm.resolveContentProvider(authority, 0)?.loadLabel(pm)?.toString()
        }.getOrNull() ?: "nuvem"
    }

    private fun queryName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null as Bundle?, null)?.use { c ->
            val col = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (col >= 0 && c.moveToFirst()) c.getString(col)?.takeIf { it.isNotBlank() } else null
        }
    }.getOrNull()

    const val RW = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

    /** Guarda a permissão para usar o lugar depois, mesmo com o app fechado ou após reiniciar o celular. */
    fun keepAccess(context: Context, uri: Uri) = context.contentResolver.takePersistableUriPermission(uri, RW)

    fun releaseAccess(context: Context, uri: String?) {
        if (uri == null) return
        runCatching { context.contentResolver.releasePersistableUriPermission(Uri.parse(uri), RW) }
    }

    /**
     * Ao abrir o app: devolve as permissões de lugares que não são mais usados (ex.: escolha interrompida) e marca os
     * destinos que perderam a permissão (ex.: dados trazidos de outro celular), para a pessoa escolher de novo.
     * Devolve os destinos que acabaram de perder a permissão (para avisar).
     */
    suspend fun audit(context: Context, store: AutoBackupStore, now: Long = System.currentTimeMillis()): List<BackupOutcome> {
        // Sem conseguir ler os ajustes, não mexe em nada (senão devolveria permissões que ainda estão em uso).
        val st = store.currentOrNull() ?: return emptyList()
        val resolver = context.contentResolver
        val grants = resolver.persistedUriPermissions
        val used = setOfNotNull(st.folder.uri, st.cloud.uri)
        grants.filter { it.uri.toString() !in used }.forEach { g ->
            val flags = (if (g.isReadPermission) Intent.FLAG_GRANT_READ_URI_PERMISSION else 0) or
                (if (g.isWritePermission) Intent.FLAG_GRANT_WRITE_URI_PERMISSION else 0)
            runCatching { resolver.releasePersistableUriPermission(g.uri, flags) }
        }
        val writable = grants.filter { it.isWritePermission }.map { it.uri.toString() }.toSet()
        return BackupTarget.entries.mapNotNull { t ->
            val s = st.target(t)
            if (s.uri == null || s.uri in writable || s.lastError != null) return@mapNotNull null
            val msg = BackupErrors.message(SecurityException(), t)
            store.recordFailure(t, now, msg)
            BackupOutcome(t, BackupStatus.FAILED, msg)
        }
    }
}
