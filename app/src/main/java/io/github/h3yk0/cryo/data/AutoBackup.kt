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
 * - ERR-104 (reauditoria do backup 10): nunca gravar por cima sem prova de que pode, e a prova é o conteúdo inteiro,
 *   lido agora ([BackupPolicy.proofOf]): vazio; exatamente o que a pessoa viu e decidiu substituir (ao conferir o lugar);
 *   exatamente um arquivo que este celular gravou ali; ou o começo exato de uma gravação dele que parou no meio. A data
 *   de dentro do arquivo nunca prova nada (só serve para ordenar). Leitura que não termina (falha, sem conexão, maior
 *   que um backup pode ser) não é prova: nada é gravado. Logo antes de gravar, o arquivo é lido de novo e precisa
 *   continuar igual. O seletor do Android não tem gravação condicional: sobra uma janela pequena entre essa leitura e a
 *   gravação, que a cópia inteira guardada antes cobre (isso não é uma proteção absoluta, e o Cryo não diz que é).
 * - Sem nada cadastrado, nada é gravado. Se as movimentações caem para menos da metade de repente, o backup
 *   automático pausa; o "Fazer backup agora" confirma que foi de propósito.
 * - Antes de gravar, a impressão digital do último backup é apagada: se a gravação falhar no meio (ou o app for
 *   fechado), a próxima conferência grava de novo em vez de achar que "nada mudou".
 * - Nenhum backup anterior se perde numa gravação que cai no meio (ERR-090): na pasta, o novo vai primeiro ao lado e é
 *   conferido; na nuvem, o que está lá é guardado inteiro neste celular ([BackupRecovery]) antes de ser substituído, e
 *   a cópia só sai quando o novo é lido de volta inteiro. Depois de uma falha, nada volta sozinho para a nuvem
 *   (ERR-104): a cópia fica no celular e o destino espera a pessoa decidir.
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
    /**
     * Arquivos da pasta que o backup automático gravou neste celular: só esses podem ser substituídos ou apagados, e só com
     * a prova pelo conteúdo (ERR-104, ERR-106). O nome sozinho nunca autoriza nada.
     */
    val owned: Set<String> = emptySet(),
    /**
     * ERR-106: a impressão digital (SHA-256 do arquivo inteiro) de cada cópia que este celular gravou na pasta, pelo nome.
     * Na arrumação, uma cópia antiga só sai se o conteúdo dela, lido na hora, ainda for exatamente esse.
     */
    val copies: Map<String, String> = emptyMap(),
    /**
     * Data escrita no último cryo-backup.json (ou arquivo da nuvem) que este celular gravou. ERR-104: só serve para
     * ordenar (ex.: uma cópia guardada antes dele já sobrou, [BackupRecovery.stale]), nunca de prova de quem gravou.
     */
    val singleAt: Long? = null,
    /**
     * ERR-104 (reauditoria do backup 10): a impressão digital (SHA-256) do arquivo inteiro do último cryo-backup.json
     * (ou arquivo da nuvem) que este celular gravou e conferiu: a prova, pelo conteúdo, de que o arquivo ainda é dele.
     */
    val lastSha: String? = null,
    /** ERR-104: as impressões digitais dos últimos arquivos inteiros que este celular gravou (ou tentou gravar) aqui. */
    val mine: List<String> = emptyList(),
    /**
     * ERR-104: a pessoa conferiu o lugar e decidiu usá-lo. A impressão digital exata (SHA-256 do arquivo inteiro) do que
     * ela viu, ou [BackupPolicy.NOTHING] se não havia arquivo (ou ele estava vazio). Só esse conteúdo, byte a byte, pode
     * ser substituído; se outro aparecer lá depois, o Cryo segura de novo.
     */
    val adoptSha: String? = null,
    /**
     * ERR-104: o conteúdo (não vazio) que foi provado logo antes da última tentativa. Se ela falhou sem mexer no arquivo,
     * ele continua provado (a prova da 1.9, [BackupPolicy.Proof.LEGACY], só dá para refazer antes da primeira tentativa).
     */
    val provenSha: String? = null,
    /** Quando foi a última conferência que achou tudo igual (nada para gravar). */
    val checkedAt: Long? = null,
    /** Por que o último backup não foi salvo (falha, ou o Cryo segurou para proteger um arquivo). */
    val lastError: String? = null,
    val lastErrorAt: Long? = null,
) {
    val isSet: Boolean get() = uri != null
    val adopting: Boolean get() = adoptSha != null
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
        // ERR-106: "sha:nome" de cada cópia gravada na pasta ([BackupTargetState.copies]).
        val copies = stringSetPreferencesKey("${prefix}_copies")
        val singleAt = longPreferencesKey("${prefix}_single_at")
        val sha = stringPreferencesKey("${prefix}_sha")
        val mine = stringPreferencesKey("${prefix}_mine")
        val adoptSha = stringPreferencesKey("${prefix}_adopt_sha")
        val provenSha = stringPreferencesKey("${prefix}_proven_sha")
        // ERR-104: as marcas de antes (a data das tentativas e o começo do arquivo que a pessoa viu) não provam nada pelo
        // conteúdo inteiro; ficam só para serem apagadas.
        val attempts = stringSetPreferencesKey("${prefix}_attempts")
        val adoptHead = stringPreferencesKey("${prefix}_adopt_head")
        val checkedAt = longPreferencesKey("${prefix}_checked_at")
        val error = stringPreferencesKey("${prefix}_error")
        val errorAt = longPreferencesKey("${prefix}_error_at")
        val history = listOf(lastAt, hash, txCount, owned, copies, singleAt, sha, mine, adoptSha, provenSha, attempts, adoptHead, checkedAt, error, errorAt)
    }

    private val folderKeys = TargetKeys("folder")
    private val cloudKeys = TargetKeys("cloud")
    private fun keys(t: BackupTarget) = if (t == BackupTarget.FOLDER) folderKeys else cloudKeys

    private fun Preferences.target(k: TargetKeys) = BackupTargetState(
        uri = this[k.uri], name = this[k.name] ?: "", lastAt = this[k.lastAt], lastHash = this[k.hash],
        lastTxCount = this[k.txCount], owned = this[k.owned] ?: emptySet(), copies = this[k.copies].copyShas(),
        singleAt = this[k.singleAt], lastSha = this[k.sha], mine = this[k.mine].shas(), adoptSha = this[k.adoptSha],
        provenSha = this[k.provenSha], checkedAt = this[k.checkedAt], lastError = this[k.error], lastErrorAt = this[k.errorAt],
    )

    /** A lista de impressões digitais guardada num texto só ("a,b,c"). */
    private fun String?.shas(): List<String> = this?.split(',')?.filter { it.isNotBlank() } ?: emptyList()

    /** ERR-106: as cópias guardadas como "sha:nome" (a impressão digital é hexadecimal, sem ":"), de volta em nome → sha. */
    private fun Set<String>?.copyShas(): Map<String, String> = this.orEmpty().mapNotNull { e ->
        val i = e.indexOf(':')
        if (i <= 0 || i == e.length - 1) null else e.substring(i + 1) to e.substring(0, i)
    }.toMap()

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

    /** A pessoa conferiu o lugar e decidiu usá-lo; [seen]: a impressão digital exata do que ela viu ([BackupTargetState.adoptSha]). */
    suspend fun adopt(t: BackupTarget, seen: String) = context.autoBackupStore.edit { it[keys(t).adoptSha] = seen }

    /**
     * Vai gravar: esquece a impressão digital dos dados (uma gravação interrompida nunca passa por "nada mudou") e anota a
     * do arquivo que vai ser gravado entre os deste celular ([BackupTargetState.mine]). [single]: é o cryo-backup.json da
     * pasta ou o arquivo da nuvem; aí [proven] é o conteúdo que acabou de ser provado ([BackupTargetState.provenSha]).
     */
    suspend fun markWriting(t: BackupTarget, sha: String, single: Boolean, proven: String?) = context.autoBackupStore.edit { p ->
        val k = keys(t)
        p.remove(k.hash)
        p[k.mine] = ((p[k.mine].shas() - sha) + sha).takeLast(MINE_KEEP).joinToString(",")
        if (single) {
            if (proven != null) p[k.provenSha] = proven else p.remove(k.provenSha)
        }
    }

    /**
     * [single]: o arquivo gravado foi o cryo-backup.json da pasta ou o arquivo da nuvem; [sha]: a impressão digital dele,
     * inteiro. [copies]: as cópias deste celular que ficam na pasta, com a impressão digital de cada uma (ERR-106).
     */
    suspend fun recordWritten(
        t: BackupTarget, at: Long, hash: String, txCount: Int, owned: Set<String>? = null, single: Boolean = false, sha: String? = null,
        copies: Map<String, String>? = null,
    ) = context.autoBackupStore.edit { p ->
        val k = keys(t)
        p[k.lastAt] = at; p[k.hash] = hash; p[k.txCount] = txCount
        if (owned != null) p[k.owned] = owned
        if (copies != null) p[k.copies] = copies.map { (name, s) -> "$s:$name" }.toSet()
        if (single) {
            p[k.singleAt] = at
            if (sha != null) p[k.sha] = sha
            p.remove(k.provenSha)
        }
        // A decisão da pessoa valia para o que estava lá antes; as marcas de antes do ERR-104 saem também.
        listOf(k.error, k.errorAt, k.checkedAt, k.adoptSha, k.attempts, k.adoptHead).forEach { p.remove(it) }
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

    /**
     * Não deu para gravar: o próximo backup grava de novo, mesmo que os dados não mudem. A decisão da pessoa
     * ([BackupTargetState.adoptSha]) continua: ela vale só para o conteúdo exato que ela viu, que pode continuar lá.
     */
    suspend fun recordFailure(t: BackupTarget, at: Long, message: String) = context.autoBackupStore.edit { p ->
        val k = keys(t)
        p[k.error] = message; p[k.errorAt] = at; p.remove(k.hash)
    }

    private companion object {
        /** ERR-104: quantas impressões digitais de arquivos deste celular ficam guardadas por destino. */
        const val MINE_KEEP = 20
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
     * (a pessoa acabou de conferir o lugar e decidir). O que sai daqui são só os candidatos: na hora de substituir ou
     * apagar, cada arquivo ainda precisa da prova pelo conteúdo, lido na hora (ERR-104, ERR-106).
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

    /** ERR-104: a marca de "não havia nada" (o arquivo não existia, ou estava vazio) no que a pessoa viu ao conferir o lugar. */
    const val NOTHING = "-"

    /**
     * ERR-104 (reauditoria do backup 10): por que um arquivo pode ser substituído. Sempre pelo conteúdo inteiro, lido
     * agora: os bytes iguais, ou o SHA-256 do arquivo todo. A data de dentro dele nunca é prova (outro celular pode gravar
     * qualquer coisa com qualquer data); ela só serve para ordenar.
     */
    enum class Proof {
        /** Exatamente o que a pessoa viu ao conferir o lugar e decidiu substituir ([BackupTargetState.adoptSha]). */
        ADOPTED,
        /** Exatamente os bytes da cópia guardada neste celular (o arquivo voltou a ser o que estava lá antes). */
        SAME_AS_COPY,
        /** Exatamente um arquivo inteiro que este celular gravou ali ([BackupTargetState.lastSha], [BackupTargetState.mine]). */
        MINE,
        /** O mesmo conteúdo que foi provado logo antes da última tentativa (que falhou sem mexer nele). */
        PROVEN,
        /** Vazio, ou só com espaços: não há o que perder. */
        EMPTY,
        /** O começo exato da última tentativa deste celular: a metade de uma gravação dele que parou no meio. */
        OUR_PARTIAL,
        /**
         * Quem vem da 1.9: o arquivo, aberto e com a data zerada, tem exatamente a impressão digital inteira dos dados do
         * último backup deste celular ([BackupTargetState.lastHash]). Só antes do primeiro backup com esta versão.
         */
        LEGACY,
    }

    /**
     * ERR-104: a prova de que [remote] (o arquivo inteiro, lido agora) pode ser substituído, ou null se não há prova (aí
     * nada é gravado por cima). [copySha]: a cópia guardada neste celular para esse destino, se houver; [attempt]: a última
     * tentativa guardada ([BackupRecovery.attempt]); [legacy]: a conferência da 1.9 (só é chamada se nada mais provar).
     */
    fun proofOf(
        remote: ByteArray,
        s: BackupTargetState,
        copySha: String? = null,
        attempt: () -> ByteArray? = { null },
        legacy: () -> Boolean = { false },
    ): Proof? {
        val blank = isBlank(remote)
        val sha = sha(remote)
        return when {
            s.adoptSha != null && (if (blank) s.adoptSha == NOTHING else s.adoptSha == sha) -> Proof.ADOPTED
            !blank && copySha != null && copySha == sha -> Proof.SAME_AS_COPY
            !blank && (sha == s.lastSha || sha in s.mine) -> Proof.MINE
            !blank && sha == s.provenSha -> Proof.PROVEN
            blank -> Proof.EMPTY
            attempt()?.let { isStrictPrefix(remote, it) } == true -> Proof.OUR_PARTIAL
            s.lastSha == null && s.lastHash != null && legacy() -> Proof.LEGACY
            else -> null
        }
    }

    /** Vazio, ou só com espaços e quebras de linha: não há o que guardar nem o que perder. */
    fun isBlank(b: ByteArray): Boolean =
        b.all { it == 0x20.toByte() || it == 0x0A.toByte() || it == 0x0D.toByte() || it == 0x09.toByte() }

    /** [part] é o começo exato (e menor, e não vazio) de [whole]. */
    fun isStrictPrefix(part: ByteArray, whole: ByteArray): Boolean {
        if (part.isEmpty() || part.size >= whole.size) return false
        for (i in part.indices) if (part[i] != whole[i]) return false
        return true
    }

    /** A impressão digital (SHA-256) do arquivo inteiro. */
    fun sha(b: ByteArray): String =
        MessageDigest.getInstance(Res.s(R.string.backup_sha_256)).digest(b).joinToString("") { "%02x".format(it) }

    /** Está na hora? Uma hora de folga para o horário não escorregar um pouco a cada dia. */
    fun isDue(lastAt: Long?, frequency: BackupFrequency, now: Long): Boolean =
        lastAt == null || now - lastAt >= frequency.days * DAY - HOUR

    fun hash(text: String): String = sha(text.toByteArray(Charsets.UTF_8))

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
    /**
     * ERR-097 (auditoria do backup 6): o arquivo inteiro, byte a byte (para guardar a cópia exatamente como está: um
     * backup trancado continua trancado). Null se for maior que um backup pode ser.
     *
     * ERR-104 (reauditoria do backup 10): é a única leitura que o backup usa para decidir. A leitura só do começo do
     * arquivo (para conferir a data de dentro) e a gravação de bytes (que devolvia a cópia sozinha para a nuvem) saíram:
     * a data nunca prova nada, e nada volta sozinho para a nuvem.
     */
    fun readBytes(uri: Uri): ByteArray?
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

    /**
     * ERR-107: grava [bytes] num arquivo que a pessoa escolheu (o backup salvo à mão, a planilha, a cópia guardada salva em
     * outro lugar) e só devolve true depois de ler de volta e achar o arquivo inteiro e igual: uma gravação que para no
     * meio sem erro nenhum não pode dizer que salvou (e uma inteira é sucesso, mesmo se o app de arquivos respondeu com
     * erro depois). Se não ficou inteiro e o que está lá é vazio ou só o começo do que foi gravado (a prova, pelo
     * conteúdo, de que é a gravação que acabou de falhar), o arquivo pela metade sai, para não ficar um backup quebrado
     * com cara de bom; outro conteúdo, ou sem dar para ler, fica como está.
     */
    fun writeConfirmed(resolver: ContentResolver, uri: Uri, bytes: ByteArray): Boolean {
        runCatching { writeBytes(resolver, uri, bytes) }
        val back = try {
            readBytes(resolver, uri, bytes.size)
        } catch (e: Exception) {
            return false
        }
        if (back != null && back.contentEquals(bytes)) return true
        if (back != null && (BackupPolicy.isBlank(back) || BackupPolicy.isStrictPrefix(back, bytes))) {
            runCatching { DocumentsContract.deleteDocument(resolver, uri) }
        }
        return false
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

    override fun readBytes(uri: Uri): ByteArray? = SafFiles.readBytes(resolver, uri, Backup.MAX_BYTES)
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

    /**
     * O arquivo que seria substituído foi lido inteiro, mas não é um backup do Cryo que dá para abrir aqui (danificado, de
     * uma versão mais nova, trancado com outra senha, ou de outro app): a pessoa confirma, sabendo o motivo.
     */
    data class CantRead(val reason: String) : PlaceCheck

    /**
     * Não deu para ver o que tem no lugar: a pasta não abriu, ou o arquivo que seria substituído não pôde ser lido inteiro
     * (ERR-104: a leitura falhou, a nuvem está sem conexão, ou ele é maior que um backup pode ser). Sem ver, não há o que
     * decidir: nada é substituído.
     */
    data class Unreachable(val reason: String) : PlaceCheck
}

/** O que a pessoa viu ao conferir um lugar ([AutoBackupRunner.look]). */
data class PlaceLook(
    val check: PlaceCheck,
    /**
     * ERR-104 (reauditoria do backup 10): a impressão digital exata (SHA-256 do arquivo inteiro, lido agora) do arquivo
     * que usar o lugar substituiria; [BackupPolicy.NOTHING] se ele não existe ou está vazio; null se não deu para lê-lo
     * inteiro (aí não há decisão possível: nada é substituído).
     */
    val seen: String?,
)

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
     * Nunca substitui um arquivo sem prova de que pode ([BackupPolicy.proofOf]), nem passa por cima de um destino que
     * espera a pessoa decidir: isso só depois que ela confere o lugar ([look] e [adopt]). [only]: só um destino.
     */
    suspend fun run(force: Boolean, only: BackupTarget? = null): List<BackupOutcome> {
        if (!enabled) return emptyList()
        return mutex.withLock { withContext(Dispatchers.IO) { runLocked(force, only) } }
    }

    /**
     * A pessoa conferiu o lugar ([look]) e decidiu usá-lo. ERR-104 (reauditoria do backup 10): guarda a impressão digital
     * exata do arquivo que ela viu ([PlaceLook.seen]), e o backup só substitui esse conteúdo, byte a byte; se outro
     * aparecer lá depois (outro celular gravou), o Cryo segura de novo. Antes, a marca era o começo do arquivo, ou
     * "substituir o que estiver lá" quando não dava para ler. Sem ter lido o arquivo inteiro ([seen] nulo), não há
     * decisão a guardar: nada passa a poder ser substituído.
     */
    suspend fun adopt(t: BackupTarget, seen: String?) {
        if (seen != null) store.adopt(t, seen)
    }

    /**
     * ERR-102 (auditoria do backup 7): o "Descartar" da cópia guardada neste celular ([BackupRecovery.discard]). Espera a
     * vez, como uma substituição: com um backup em andamento, só descarta depois que ele termina, e só se a cópia ainda
     * for a que a pessoa viu (o backup pode tê-la usado de novo ou trocado por uma mais nova).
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
            // ERR-104: "nada mudou" só vale sem um problema esperando a pessoa. Antes, um backup segurado (o arquivo de
            // outro celular, a cópia guardada esperando a decisão) sumia da tela na conferência seguinte se os dados não
            // tivessem mudado, como se estivesse resolvido.
            if (!force && state.lastError == null && state.lastHash == hash) {
                store.recordUnchanged(t, now)
                return BackupOutcome(t, BackupStatus.UNCHANGED)
            }
            if (!force && BackupPolicy.shrankTooMuch(state.lastTxCount, snap.txs.size)) {
                return held(t, now, BackupErrors.shrank(state.lastTxCount ?: 0, snap.txs.size))
            }
            val uri = Uri.parse(state.uri)
            val bytes = json.toByteArray(Charsets.UTF_8)
            when (t) {
                BackupTarget.FOLDER -> toFolder(t, st, state, snap, hash, json, bytes, now, localNow, uri)
                BackupTarget.CLOUD -> toCloud(t, state, snap, hash, json, bytes, now, uri)
            }
        } catch (e: Hold) {
            runCatching { store.recordHeld(t, now, e.reason) }
            BackupOutcome(t, BackupStatus.HELD, e.reason)
        } catch (e: Exception) {
            val msg = BackupErrors.message(e, t)
            runCatching { store.recordFailure(t, now, msg) }
            BackupOutcome(t, BackupStatus.FAILED, msg)
        }
    }

    /** A pasta do celular (ou de um app de arquivos): um arquivo novo a cada backup, ou sempre o mesmo cryo-backup.json. */
    private suspend fun toFolder(
        t: BackupTarget,
        st: AutoBackupSettings,
        state: BackupTargetState,
        snap: Snapshot,
        hash: String,
        json: String,
        bytes: ByteArray,
        now: Long,
        localNow: LocalDateTime,
        uri: Uri,
    ): BackupOutcome {
        val key = checkNotNull(state.uri)
        val files = storage.list(uri)
        val plan = when (val p = BackupPolicy.planFolder(files.map { it.name }, st.folderMode, st.keep, state.owned, localNow, state.adopting)) {
            FolderPlan.HoldForeign -> return held(t, now, BackupErrors.FOREIGN)
            is FolderPlan.Write -> p
        }
        val single = plan.name == BackupPolicy.SINGLE_NAME
        val existing = files.firstOrNull { it.name == plan.name }
        // ERR-104 (reauditoria do backup 10): um arquivo que já existe só é substituído com prova, pelo conteúdo inteiro
        // lido agora, de que pode. Leitura que não termina (falha, maior que um backup pode ser) não é prova.
        val before = existing?.let { f ->
            val b = readForCheck(f.uri) ?: return held(t, now, BackupErrors.TOO_BIG)
            BackupPolicy.proofOf(b, state, attempt = { recovery.attempt(key) }, legacy = { legacyMatch(b, state) })
                ?: return held(t, now, BackupErrors.CHANGED_FOLDER)
            b
        }
        // ERR-104: os arquivos ao lado que são deste celular, pelo conteúdo, antes de a tentativa nova tomar o lugar da anterior.
        val sides = ownSides(files, state, key)
        val sha = BackupPolicy.sha(bytes)
        keepAttempt(key, bytes)
        store.markWriting(t, sha, single, proven = before?.let(::provenOf))
        // ERR-090: substituir nunca deixa a pasta sem uma cópia inteira (o novo vai ao lado primeiro). ERR-097: o arquivo
        // novo é lido de volta antes de qualquer arrumação (uma gravação que para no meio sem erro nenhum não apaga nada).
        if (existing != null) replaceSafely(uri, existing, checkNotNull(before), json, bytes, localNow)
        else createConfirmed(uri, plan.name, json, bytes)
        // Só apaga as antigas depois que a nova foi gravada e lida de volta. ERR-106: e só com prova, pelo conteúdo inteiro
        // lido agora, de que cada uma ainda é exatamente a cópia que este celular gravou (a impressão digital guardada quando
        // ela foi gravada). O nome não basta: outro aparelho, ou a pessoa, pode ter posto outro conteúdo no mesmo nome. As
        // cópias de antes desta versão (sem a impressão digital) nunca saem; o Cryo só deixa de contá-las como dele. O que não
        // der para ler ou apagar agora fica para a próxima vez.
        val retry = plan.prune.filter { n ->
            val f = files.firstOrNull { it.name == n } ?: return@filter false
            val proof = state.copies[n] ?: return@filter false
            pruneCopy(f.uri, proof) == Prune.RETRY
        }
        // O que sobrou ao lado de substituições que não terminaram sai agora, só se ainda for o que foi conferido (o que
        // não der para apagar é conferido de novo, pelo conteúdo, numa próxima vez).
        sides.forEach { (side, sideSha) -> deleteIfSha(side, sideSha) }
        runCatching { recovery.clearAttempt(key) }
        val owned = plan.owned + retry
        val copies = (if (single) state.copies else state.copies + (plan.name to sha)).filterKeys { it in owned }
        store.recordWritten(t, now, hash, snap.txs.size, owned, single = single, sha = sha, copies = copies)
        return BackupOutcome(t, BackupStatus.WRITTEN, fileName = plan.name)
    }

    /** ERR-106: o que aconteceu com uma cópia antiga na arrumação. */
    private enum class Prune { GONE, NOT_OURS, RETRY }

    /**
     * ERR-106: apaga a cópia antiga [uri] só se o conteúdo inteiro, lido agora, ainda for exatamente o que este celular
     * gravou ([sha]). Outro conteúdo (ou maior que um backup pode ser) não é dele: nunca sai, e o Cryo deixa de contá-lo.
     * Leitura ou exclusão que falha fica para a próxima vez. O seletor do Android não apaga "só se continuar igual": a
     * leitura logo antes encurta a janela, não a fecha (a mesma ressalva do ERR-104).
     */
    private fun pruneCopy(uri: Uri, sha: String): Prune {
        val current = try {
            storage.readBytes(uri)
        } catch (e: Exception) {
            return Prune.RETRY
        } ?: return Prune.NOT_OURS
        if (BackupPolicy.sha(current) != sha) return Prune.NOT_OURS
        return if (runCatching { storage.delete(uri) }.isSuccess) Prune.GONE else Prune.RETRY
    }

    /**
     * O arquivo da nuvem. ERR-097 (auditoria do backup 6): o Cryo só tem acesso a este arquivo (o seletor não deixa gravar
     * outro ao lado) e o "wt" o esvazia antes de gravar. Antes de tocar nele, o que está lá vai inteiro para uma cópia
     * neste celular ([BackupRecovery]), gravada e conferida; se não der para ler ou guardar, nada é mudado. A cópia só sai
     * depois que o backup novo é lido de volta inteiro (ou se a nuvem ainda tem exatamente os bytes dela). Enquanto grava,
     * a cópia não aparece em Ajustes (só se sobrar depois).
     *
     * ERR-104 (reauditoria do backup 10): nada é gravado sem prova, pelo conteúdo inteiro, de que pode
     * ([BackupPolicy.proofOf]); o arquivo é lido de novo logo antes de gravar e precisa continuar igual; e, depois de uma
     * falha, nada é gravado sozinho naquele arquivo (nem a cópia de volta, nem o backup de novo): a cópia fica neste
     * celular e o destino espera a pessoa decidir ("Conferir e decidir", ou salvar a cópia em outro lugar). A pausa só
     * acaba sozinha quando o arquivo volta a ter exatamente a cópia, ou exatamente o backup que este celular terminou de
     * gravar. O "Fazer backup agora" não passa por cima dela.
     */
    private suspend fun toCloud(
        t: BackupTarget,
        state: BackupTargetState,
        snap: Snapshot,
        hash: String,
        json: String,
        bytes: ByteArray,
        now: Long,
        uri: Uri,
    ): BackupOutcome {
        val key = checkNotNull(state.uri)
        return recovery.protecting(key) {
            var copy = recovery.find(key)
            if (copy != null && BackupRecovery.stale(copy, state.singleAt)) {
                recovery.remove(copy)
                copy = null
            }
            val prior = lazy(LazyThreadSafetyMode.NONE) { recovery.attempt(key) }
            val remote = readForCheck(uri) ?: return held(t, now, BackupErrors.TOO_BIG)
            val proof = BackupPolicy.proofOf(remote, state, copy?.sha256, { prior.value }, { legacyMatch(remote, state) })
            if (copy != null) {
                // Uma substituição que não terminou: o destino espera a pessoa, a menos que o arquivo prove por si que pode
                // seguir (é a cópia, é o backup que este celular terminou de gravar, ou é o que a pessoa decidiu).
                when (proof) {
                    null -> return held(t, now, BackupErrors.CHANGED_CLOUD)
                    BackupPolicy.Proof.EMPTY, BackupPolicy.Proof.OUR_PARTIAL -> return held(t, now, BackupErrors.KEPT_ON_PHONE)
                    BackupPolicy.Proof.MINE -> if (prior.value?.contentEquals(remote) == true) {
                        // A gravação que não tinha dado para conferir terminou inteira: a cópia já não protege nada.
                        recovery.remove(copy)
                        copy = null
                    }
                    else -> Unit
                }
            } else if (proof == null) {
                return held(t, now, BackupErrors.CHANGED_CLOUD)
            }
            val remoteSha = BackupPolicy.sha(remote)
            var savedNow: BackupRecovery.Copy? = null
            // Vazio, ou só o começo de uma gravação deste celular: não há o que guardar. Com uma cópia já esperando, é ela que
            // continua guardada (uma por destino, nunca trocada sem a pessoa): se a pessoa conferiu o lugar e decidiu
            // substituir outro conteúdo que apareceu lá depois ([BackupPolicy.Proof.ADOPTED]), ele é substituído sem virar
            // cópia, como ela decidiu, e a cópia de antes só sai quando o backup novo for conferido.
            if (copy == null && proof != BackupPolicy.Proof.EMPTY && proof != BackupPolicy.Proof.OUR_PARTIAL) {
                copy = try {
                    recovery.save(key, state.name, remote, now, state.singleAt)
                } catch (e: Exception) {
                    throw CantPreserve(e)
                }
                savedNow = copy
            }
            val sha = BackupPolicy.sha(bytes)
            keepAttempt(key, bytes)
            store.markWriting(t, sha, single = true, proven = provenOf(remote))
            // ERR-104: logo antes de gravar, o arquivo tem de continuar exatamente o que foi conferido. O seletor do Android
            // não tem gravação condicional: sobra uma janela pequena entre esta leitura e a gravação, que a cópia cobre.
            val again = try {
                storage.readBytes(uri)
            } catch (e: Exception) {
                savedNow?.let { runCatching { recovery.remove(it) } }
                throw CheckFailed(e)
            }
            if (again == null || !again.contentEquals(remote)) {
                // Outro celular gravou nesse meio-tempo: nada é gravado por cima. A cópia guardada agora sai (o que ela tem
                // não está mais lá, e nenhuma gravação deste celular falhou); uma cópia de antes continua.
                savedNow?.let { runCatching { recovery.remove(it) } }
                return held(t, now, BackupErrors.CHANGED_CLOUD)
            }
            try {
                storage.overwrite(uri, json)
                confirm(uri, json)
            } catch (e: Exception) {
                // ERR-104: depois de uma falha, nada é gravado sozinho. Só se olha o que ficou lá, para dizer o que houve.
                val after = runCatching { storage.readBytes(uri) }.getOrNull()
                when {
                    // Terminou inteira, só a conferência é que não deu: é sucesso, não um motivo para desfazer.
                    after != null && after.contentEquals(bytes) -> Unit
                    after != null && after.contentEquals(remote) -> {
                        // A nuvem recusou antes de mexer no arquivo: ele continua exatamente como foi conferido, e uma cópia
                        // com os mesmos bytes não protege nada.
                        copy?.let { c -> if (c.sha256 == remoteSha) runCatching { recovery.remove(c) } }
                        throw e
                    }
                    // Era vazio ou só o começo de uma gravação deste celular: não havia o que proteger.
                    copy == null -> throw e
                    // Vazio, pela metade (o começo do que estava sendo gravado) ou sem dar para ler: a cópia fica e o destino pausa.
                    after == null || BackupPolicy.isBlank(after) || BackupPolicy.isStrictPrefix(after, bytes) -> throw KeptOnPhone(e)
                    // Outro conteúdo apareceu enquanto gravava: fica como está, a cópia fica, e a pessoa decide.
                    else -> throw CloudConflict(e)
                }
            }
            store.recordWritten(t, now, hash, snap.txs.size, single = true, sha = sha)
            // ERR-102: sai exatamente a cópia que este backup usou. Se não der para apagar agora, ela sai na próxima vez
            // (um backup foi conferido depois dela).
            val used = copy
            if (used != null) runCatching { recovery.remove(used) }
            runCatching { recovery.clearAttempt(key) }
            BackupOutcome(t, BackupStatus.WRITTEN)
        }
    }

    /**
     * ERR-090: substituir um arquivo da pasta sem nunca ficar sem uma cópia inteira. O "wt" apaga o conteúdo antes de
     * gravar; se a gravação cai no meio (disco cheio, o app de arquivos fechou), o arquivo fica vazio ou pela metade e a
     * cópia anterior se perde. Por isso o novo é gravado primeiro ao lado ([BackupPolicy.sideName]) e conferido; só então
     * o arquivo de sempre é substituído (e conferido). Se essa parte falhar, o novo continua inteiro na pasta, e o próximo
     * backup arruma.
     *
     * ERR-104 (reauditoria do backup 10): logo antes de substituir, o arquivo de sempre é lido de novo e tem de ser
     * exatamente o que foi conferido ([before]). Se mudou (outro celular gravou nesse meio-tempo), nada é gravado por
     * cima, o arquivo ao lado sai e o Cryo segura. A pasta não tem gravação condicional: sobra uma janela pequena entre
     * essa leitura e a gravação, e o novo, inteiro, fica ao lado se algo der errado. Se a gravação der erro mas o arquivo
     * estiver inteiro com o backup novo, é sucesso.
     */
    private fun replaceSafely(tree: Uri, existing: FolderFile, before: ByteArray, json: String, bytes: ByteArray, localNow: LocalDateTime) {
        val sha = BackupPolicy.sha(bytes)
        val side = createConfirmed(tree, BackupPolicy.sideName(localNow), json, bytes)
        val again = try {
            storage.readBytes(existing.uri)
        } catch (e: Exception) {
            deleteIfSha(side, sha)
            throw CheckFailed(e)
        }
        if (again == null || !again.contentEquals(before)) {
            deleteIfSha(side, sha)
            throw Hold(BackupErrors.CHANGED_FOLDER)
        }
        try {
            storage.overwrite(existing.uri, json)
            confirm(existing.uri, json)
        } catch (e: Exception) {
            if (!wroteWhole(existing.uri, bytes)) throw e // o novo, inteiro, continua ao lado
        }
        deleteIfSha(side, sha)
    }

    /**
     * ERR-097 (auditoria do backup 6): cria o arquivo e lê de volta. Se ele não ficou inteiro (mesmo sem erro nenhum na
     * gravação), sai (acabou de ser criado por este celular; ERR-104: só se o que tem nele for o começo do que ele gravou)
     * e nada mais acontece neste backup.
     */
    private fun createConfirmed(tree: Uri, name: String, json: String, bytes: ByteArray): Uri {
        val doc = storage.create(tree, name, json)
        try {
            confirm(doc, json)
        } catch (e: Exception) {
            if (wroteWhole(doc, bytes)) return doc
            deleteIfOurs(doc, bytes)
            throw e
        }
        return doc
    }

    /** ERR-090: o arquivo ficou inteiro? Lê de volta e compara com o que foi gravado. */
    private fun confirm(uri: Uri, json: String) {
        if (storage.read(uri) != json) throw IOException(Res.s(R.string.backup_nao_consegui_gravar_sem))
    }

    /** ERR-104: depois de um erro, o arquivo ficou inteiro com o que foi gravado? (Uma gravação inteira é sucesso.) */
    private fun wroteWhole(uri: Uri, bytes: ByteArray): Boolean =
        runCatching { storage.readBytes(uri)?.contentEquals(bytes) == true }.getOrDefault(false)

    /** ERR-104: o arquivo inteiro, para conferir antes de gravar. Se a leitura falhar, [CheckFailed]; maior que um backup: null. */
    private fun readForCheck(uri: Uri): ByteArray? = try {
        storage.readBytes(uri)
    } catch (e: Exception) {
        throw CheckFailed(e)
    }

    /** ERR-104: o conteúdo que acabou de ser provado ([BackupTargetState.provenSha]); vazio não precisa (é sempre "pode"). */
    private fun provenOf(b: ByteArray): String? = if (BackupPolicy.isBlank(b)) null else BackupPolicy.sha(b)

    /**
     * ERR-104: guarda a tentativa de agora ([BackupRecovery.saveAttempt]). Se não der, a anterior é esquecida (ela não pode
     * servir de prova para esta gravação). O backup segue: uma gravação desta vez que parar no meio só não é reconhecida
     * sozinha, e aí o Cryo segura e a pessoa decide.
     */
    private fun keepAttempt(key: String, bytes: ByteArray) {
        runCatching { recovery.saveAttempt(key, bytes) }.onFailure { runCatching { recovery.clearAttempt(key) } }
    }

    /** ERR-104: apaga [uri] só se o conteúdo inteiro ainda for o que foi conferido ([sha]). Devolve se apagou. */
    private fun deleteIfSha(uri: Uri, sha: String): Boolean = runCatching {
        val current = storage.readBytes(uri) ?: return false
        if (BackupPolicy.sha(current) != sha) return false
        storage.delete(uri)
        true
    }.getOrDefault(false)

    /** ERR-104: apaga [uri] só se ele estiver vazio ou tiver o começo exato (ou tudo) de [bytes], o que este celular gravou. */
    private fun deleteIfOurs(uri: Uri, bytes: ByteArray) {
        runCatching {
            val current = storage.readBytes(uri) ?: return
            if (BackupPolicy.isBlank(current) || current.contentEquals(bytes) || BackupPolicy.isStrictPrefix(current, bytes)) storage.delete(uri)
        }
    }

    /**
     * ERR-090, ERR-097 e ERR-104: os backups novos que ficaram ao lado de substituições que não terminaram e que são deste
     * celular pelo conteúdo inteiro: vazios (não há o que perder), um backup inteiro que ele gravou ou tentou gravar
     * ([BackupTargetState.lastSha], [BackupTargetState.mine]) ou o começo exato da última tentativa dele. Nunca pelo nome
     * nem pela data de dentro: outro celular pode ter deixado ao lado um backup com o mesmo formato de nome e qualquer
     * data. Cada um vem com a impressão digital conferida (só sai se ainda for ela na hora de apagar).
     */
    private fun ownSides(files: List<FolderFile>, state: BackupTargetState, key: String): List<Pair<Uri, String>> {
        val candidates = files.filter { BackupPolicy.isSide(it.name) }
        if (candidates.isEmpty()) return emptyList()
        val attempt = recovery.attempt(key)
        return candidates.mapNotNull { f ->
            val b = runCatching { storage.readBytes(f.uri) }.getOrNull() ?: return@mapNotNull null
            val sha = BackupPolicy.sha(b)
            val ours = BackupPolicy.isBlank(b) || sha == state.lastSha || sha in state.mine ||
                (attempt != null && BackupPolicy.isStrictPrefix(b, attempt))
            if (ours) f.uri to sha else null
        }
    }

    /**
     * ERR-104 (reauditoria do backup 10): o arquivo é o último backup que a 1.9 (ou a 2.0 antes desta correção) gravou
     * neste celular? Essas versões não guardavam a impressão digital do arquivo inteiro, só a dos dados
     * ([BackupTargetState.lastHash], sem a data). Então a conferência é dos dados inteiros: o arquivo aberto (com a chave
     * deste celular, se for trancado), com a data zerada, tem de dar exatamente essa impressão digital (com a arrumação das
     * telas, como desde o ERR-096, ou sem ela, como na 1.9). A data sozinha nunca prova nada.
     */
    private fun legacyMatch(remote: ByteArray, s: BackupTargetState): Boolean = runCatching {
        val want = s.lastHash ?: return false
        var text = String(remote, Charsets.UTF_8)
        if (BackupCrypto.isEncrypted(text)) {
            val key = protection?.key() ?: return false
            text = (BackupCrypto.openWithKey(text, key) as? BackupCrypto.Opened.Ok)?.json ?: return false
        }
        val root = JSONObject(text)
        if (root.optString("app") != "Cryo" || root.optBoolean("testMode", false)) return false
        root.put("exportedAt", 0L)
        if (BackupPolicy.hash(root.toString(1)) == want) return true
        if (!root.has("layout")) return false
        root.remove("layout")
        BackupPolicy.hash(root.toString(1)) == want
    }.getOrDefault(false)

    /** ERR-097 (auditoria do backup 6): não deu para guardar neste celular a cópia do que está na nuvem; nada foi mudado. */
    class CantPreserve(cause: Throwable?) : IOException(cause)

    /**
     * ERR-097 e ERR-104: a gravação na nuvem não terminou; a cópia anterior ficou guardada neste celular e nada mais é
     * gravado nesse arquivo até a pessoa decidir.
     */
    class KeptOnPhone(cause: Throwable) : IOException(cause)

    /**
     * ERR-104: a gravação na nuvem não terminou e, nesse meio-tempo, outro celular (ou app) pôs outro conteúdo lá. Ele
     * ficou como estava, e a cópia anterior ficou guardada neste celular para a pessoa decidir.
     */
    class CloudConflict(cause: Throwable) : IOException(cause)

    /** Não deu para conferir o arquivo antes de substituir (ex.: nuvem sem conexão). */
    class CheckFailed(cause: Throwable) : IOException(cause)

    /** ERR-104: o Cryo segurou o backup no meio do caminho (o arquivo mudou entre conferir e gravar): nada foi gravado por cima. */
    private class Hold(val reason: String) : Exception(reason)

    private suspend fun held(t: BackupTarget, now: Long, msg: String): BackupOutcome {
        store.recordHeld(t, now, msg)
        return BackupOutcome(t, BackupStatus.HELD, msg)
    }

    /**
     * Antes de passar a usar um lugar: o que já existe nele? Assim nenhum backup é substituído sem a pessoa decidir,
     * e dá para restaurar dali mesmo (ex.: celular novo apontando para a nuvem do celular antigo).
     * [mode]: como a pasta vai ser usada (no "substituir sempre o mesmo", o cryo-backup.json que já estiver lá corre risco).
     *
     * ERR-104 (reauditoria do backup 10): o arquivo que seria substituído é lido inteiro, e a impressão digital exata do
     * que a pessoa viu vai junto ([PlaceLook.seen]), para a decisão dela valer só para esse conteúdo ([adopt]). Se não der
     * para lê-lo inteiro (a leitura falhou, a nuvem está sem conexão, ele é maior que um backup pode ser), a resposta é
     * que não deu para ver o lugar ([PlaceCheck.Unreachable], com o motivo): não há o que decidir e nada é substituído.
     */
    suspend fun look(t: BackupTarget, uri: Uri, mode: FolderMode): PlaceLook = withContext(Dispatchers.IO) {
        val atRisk: Uri?
        var others: List<Uri> = emptyList()
        var sides: List<FolderFile> = emptyList()
        if (t == BackupTarget.CLOUD) {
            atRisk = uri
        } else {
            val files = try {
                storage.list(uri)
            } catch (e: Exception) {
                return@withContext PlaceLook(PlaceCheck.Unreachable(BackupErrors.CANT_OPEN_FOLDER), null)
            }
            atRisk = if (mode == FolderMode.REPLACE) files.firstOrNull { it.name == BackupPolicy.SINGLE_NAME }?.uri else null
            // O nome tem a data e a hora: em ordem alfabética, o mais novo vem primeiro.
            sides = files.filter { BackupPolicy.isSide(it.name) }.sortedByDescending { it.name }
            others = files.filter { BackupPolicy.isCryoFile(it.name) && it.uri != atRisk }
                .sortedWith(compareByDescending<FolderFile> { it.modified }.thenByDescending { it.name })
                .take(3).map { it.uri }
        }
        val raw = atRisk?.let { f ->
            try {
                storage.readBytes(f)
            } catch (e: Exception) {
                return@withContext PlaceLook(PlaceCheck.Unreachable(BackupErrors.CANT_READ), null)
            } ?: return@withContext PlaceLook(PlaceCheck.Unreachable(BackupErrors.TOO_BIG), null)
        }
        val seen = if (raw == null || BackupPolicy.isBlank(raw)) BackupPolicy.NOTHING else BackupPolicy.sha(raw)
        PlaceLook(placeCheck(t, raw?.toString(Charsets.UTF_8), atRisk != null, sides, others), seen)
    }

    /** Só o que existe no lugar ([look]). */
    suspend fun inspect(t: BackupTarget, uri: Uri, mode: FolderMode): PlaceCheck = look(t, uri, mode).check

    /** [text]: o arquivo que seria substituído, já lido inteiro ([hasAtRisk]: se existe um). */
    private suspend fun placeCheck(t: BackupTarget, text: String?, hasAtRisk: Boolean, sides: List<FolderFile>, others: List<Uri>): PlaceCheck {
        val current = repo.loadOnce()
        val currentHash = BackupPolicy.dataHash(current)
        fun differs(r: Backup.Restored) = BackupPolicy.hasData(r.snapshot) && BackupPolicy.dataHash(r.snapshot) != currentHash
        fun found(r: Backup.Restored, risk: Boolean) = PlaceCheck.HasBackup(FoundBackup(r, current.txs.size, current.accounts.size), risk)

        if (hasAtRisk) {
            var damaged: String? = null
            var locked = false
            if (!text.isNullOrBlank()) {
                when (val p = parse(text)) {
                    is Parsed.Ok -> if (differs(p.restored)) return found(p.restored, true)
                    is Parsed.Broken -> damaged = p.reason
                    // Protegido com outra senha (ou de outro aparelho): restaurar é por Ajustes, que pede a senha.
                    // ERR-103 (auditoria do backup 7): o aviso continua, mas antes a procura olha o backup inteiro ao lado
                    // (antes, parava aqui e escondia o backup do lado).
                    Parsed.Locked -> locked = true
                    // Na nuvem, o seletor do Android já perguntou se podia substituir esse arquivo; na pasta, não.
                    Parsed.NotCryo -> if (t == BackupTarget.FOLDER) return PlaceCheck.CantRead(BackupErrors.NOT_CRYO)
                }
            }
            if (damaged != null || locked || text.isNullOrBlank()) {
                // ERR-097 (auditoria do backup 6): o cryo-backup.json não abre ou ficou vazio (a substituição caiu no
                // meio, o "wt" já o tinha esvaziado), mas o backup novo pode ter ficado inteiro ao lado: ele é oferecido
                // para restaurar, com a pessoa decidindo (nada é apagado nem substituído sem ela). ERR-103: o mesmo
                // quando ele está trancado com uma senha que este celular não abre (a senha mudou no meio do caminho):
                // ele pode ser um backup bom, mas sem a senha nada do conteúdo foi conferido (o envelope bem formado não
                // prova que os dados estão inteiros), e seguir por aqui o substitui (atRisk: o botão diz "Substituir").
                // O backup do lado só é oferecido depois de aberto e lido inteiro (com a chave deste celular, se trancado).
                for (f in sides) {
                    val r = runCatching { storage.read(f.uri) }.getOrNull()?.let { (parse(it) as? Parsed.Ok)?.restored } ?: continue
                    if (differs(r)) {
                        return PlaceCheck.HasBackup(FoundBackup(r, current.txs.size, current.accounts.size), atRisk = locked, side = f.name, sideLocked = locked)
                    }
                    break // o mais novo é igual a este celular: nada a restaurar
                }
                if (locked) return PlaceCheck.CantRead(BackupErrors.LOCKED)
                if (damaged != null) return PlaceCheck.CantRead(damaged)
            }
        }
        for (u in others) {
            val other = runCatching { storage.read(u) }.getOrNull() ?: continue
            val restored = (parse(other) as? Parsed.Ok)?.restored ?: continue
            if (differs(restored)) return found(restored, false)
            break // o backup mais novo é igual a este celular: nada a oferecer
        }
        return PlaceCheck.Clear
    }

    private sealed interface Parsed {
        data class Ok(val restored: Backup.Restored) : Parsed
        data class Broken(val reason: String) : Parsed
        data object NotCryo : Parsed
        data object Locked : Parsed
    }

    private fun parse(raw: String): Parsed = try {
        // Protegido com senha: abre com a chave deste aparelho. ERR-103 (auditoria do backup 7): o envelope que não fecha
        // (cortado no meio) e, com a senha deste aparelho, o GCM que não confere (mexido) são um backup danificado, não
        // "de outra senha". Com outra senha (outro sal ou outras voltas), ou sem a proteção ligada aqui, ele fica
        // "trancado": bem formado não quer dizer inteiro, e sem a chave ninguém conferiu o conteúdo (nem o sal).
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
    val TOO_BIG: String get() = Res.s(R.string.backup_err_too_big)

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
