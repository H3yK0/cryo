// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import java.security.MessageDigest
import java.util.Properties

/**
 * ERR-097 (auditoria do backup 6): a cópia de segurança do backup da nuvem, guardada neste celular **antes** de o
 * arquivo da nuvem ser substituído.
 *
 * Na nuvem o Cryo só tem acesso ao arquivo escolhido (o seletor do Android não deixa gravar outro ao lado), e o "wt"
 * esvazia o arquivo antes de gravar: se a gravação cair no meio (a nuvem saiu do ar, o app foi fechado, o celular
 * desligou), o backup de lá fica vazio ou pela metade. Antes, a cópia anterior ficava só na memória e se perdia com o
 * app fechado. Agora os bytes do arquivo (exatamente como estavam: um backup trancado com a senha continua trancado,
 * nada é aberto para ser guardado) vão para `noBackupFilesDir/backup-recovery/` (fora de qualquer backup do Android),
 * gravados por inteiro e conferidos, e só então a nuvem é tocada.
 *
 * A cópia só sai quando o backup novo é lido de volta inteiro (ou quando a anterior volta inteira para a nuvem). Até
 * lá, ela é a marca de que há uma substituição pendente: o próximo backup não a troca pelo que estiver na nuvem (que
 * pode ser a metade de uma gravação), e Ajustes › Backup automático a oferece (salvar em outro lugar ou restaurar),
 * mesmo sem a nuvem e mesmo depois de reabrir o app.
 *
 * Cada arquivo da nuvem tem a sua cópia (o nome vem de uma impressão digital do endereço): trocar de arquivo nunca
 * apaga a cópia de outro. Os arquivos são gravados num nome provisório e só depois renomeados (a troca é inteira ou
 * nada), e a descrição (`.meta`) só aparece depois que os bytes foram conferidos: uma cópia pela metade nunca é tomada
 * por boa.
 */
class BackupRecovery(private val dir: File) {
    /** Uma cópia guardada, já conferida (os bytes batem com a impressão digital guardada junto). */
    data class Copy(
        /** O arquivo da nuvem de onde ela veio. */
        val uri: String,
        /** Nome para mostrar (ex.: "cryo-backup.json · Google Drive"). */
        val name: String,
        /** Quando foi guardada. */
        val savedAt: Long,
        /**
         * O último backup conferido nesse destino quando a cópia foi guardada ([BackupTargetState.singleAt]). Se outro
         * backup foi conferido depois disso, a substituição já terminou e a cópia sobrou de um app fechado antes de
         * apagá-la ([stale]).
         */
        val base: Long?,
        val size: Int,
        val sha256: String,
        internal val key: String,
        internal val file: String,
    )

    private val _version = MutableStateFlow(0)

    /** Muda a cada cópia guardada ou apagada: a tela de Ajustes acompanha na hora (RNF-EST-02). */
    val version: StateFlow<Int> = _version

    /** A cópia conferida deste arquivo da nuvem, se houver. */
    @Synchronized
    fun find(uri: String): Copy? = load(keyOf(uri))?.takeIf { it.uri == uri }

    /**
     * A cópia que o backup está usando agora (enquanto grava na nuvem): ela só aparece em Ajustes se sobrar depois
     * (a gravação não terminou, ou o app foi fechado no meio, e aí esta marca, que fica só na memória, já não existe).
     */
    @PublishedApi @Volatile internal var inFlight: String? = null

    /** Roda [block] com a cópia de [uri] marcada como em uso ([inFlight]); no fim, a tela confere de novo. */
    inline fun <T> protecting(uri: String, block: () -> T): T {
        inFlight = keyFor(uri)
        try {
            return block()
        } finally {
            inFlight = null
            bump()
        }
    }

    @PublishedApi internal fun bump() { _version.value++ }

    /** As cópias que Ajustes oferece: todas as conferidas, menos a que um backup está usando neste momento. */
    fun offered(): List<Copy> = all().filter { it.key != inFlight }

    /** Todas as cópias conferidas (a mais nova primeiro), mesmo de um destino que já saiu. */
    @Synchronized
    fun all(): List<Copy> =
        (dir.listFiles { f -> f.name.endsWith(META) }?.toList() ?: emptyList())
            .mapNotNull { load(it.name.removeSuffix(META)) }
            .sortedByDescending { it.savedAt }

    /** Os bytes da cópia, conferidos de novo (null se o arquivo sumiu ou não bate mais com a impressão digital). */
    @Synchronized
    fun bytes(c: Copy): ByteArray? = runCatching { File(dir, c.file).readBytes() }.getOrNull()
        ?.takeIf { it.size == c.size && sha256(it) == c.sha256 }

    /**
     * Guarda [bytes] como a cópia do arquivo [uri] (no lugar da que houver para ele), gravada por inteiro e conferida.
     * Lança uma exceção se não conseguir: aí quem chama não pode tocar no arquivo da nuvem.
     */
    @Synchronized
    fun save(uri: String, name: String, bytes: ByteArray, at: Long, base: Long?): Copy {
        if (!dir.isDirectory && !dir.mkdirs()) throw IOException("recovery dir")
        val key = keyOf(uri)
        var n = 0
        var file: File
        do {
            file = File(dir, "$key-$at${if (n == 0) "" else "-$n"}$BIN")
            n++
        } while (file.exists())
        writeDurably(file, bytes)
        val copy = Copy(uri, name, at, base, bytes.size, sha256(bytes), key, file.name)
        try {
            // Conferida no disco antes de valer: só então a descrição aparece (e a cópia passa a existir).
            if (bytes(copy) == null) throw IOException("recovery check")
            val meta = Properties().apply {
                setProperty("uri", uri)
                setProperty("name", name)
                setProperty("savedAt", at.toString())
                base?.let { setProperty("base", it.toString()) }
                setProperty("size", bytes.size.toString())
                setProperty("sha256", copy.sha256)
                setProperty("file", file.name)
            }
            val text = java.io.StringWriter().also { meta.store(it, null) }.toString()
            writeDurably(File(dir, key + META), text.toByteArray(Charsets.UTF_8))
        } catch (e: Exception) {
            file.delete()
            throw e
        }
        // A cópia anterior deste mesmo arquivo (e o que sobrou de uma gravação interrompida) sai agora.
        dir.listFiles { f -> f.name.startsWith("$key-") && f.name != file.name }?.forEach { it.delete() }
        _version.value++
        return copy
    }

    /** Apaga a cópia deste arquivo da nuvem (a descrição primeiro: dali em diante ela não existe mais). */
    @Synchronized
    fun remove(uri: String) = removeKey(keyOf(uri))

    @Synchronized
    fun remove(c: Copy) = removeKey(c.key)

    private fun removeKey(key: String) {
        val meta = File(dir, key + META)
        val had = meta.exists()
        if (had && !meta.delete()) throw IOException("recovery remove")
        dir.listFiles { f -> f.name.startsWith("$key-") }?.forEach { it.delete() }
        if (had) _version.value++
    }

    private fun load(key: String): Copy? = runCatching {
        val p = Properties().apply { File(dir, key + META).reader(Charsets.UTF_8).use { load(it) } }
        val copy = Copy(
            uri = p.getProperty("uri") ?: return null,
            name = p.getProperty("name").orEmpty(),
            savedAt = p.getProperty("savedAt")?.toLongOrNull() ?: return null,
            base = p.getProperty("base")?.toLongOrNull(),
            size = p.getProperty("size")?.toIntOrNull() ?: return null,
            sha256 = p.getProperty("sha256") ?: return null,
            key = key,
            file = p.getProperty("file")?.takeIf { it.startsWith("$key-") && !it.contains('/') } ?: return null,
        )
        copy.takeIf { bytes(it) != null }
    }.getOrNull()

    /** Grava num nome provisório, força a ida ao disco e só então troca pelo nome de verdade (inteiro ou nada). */
    private fun writeDurably(target: File, bytes: ByteArray) {
        val tmp = File(dir, target.name + ".tmp")
        try {
            FileOutputStream(tmp).use { out ->
                out.write(bytes)
                out.flush()
                out.fd.sync()
            }
            if (!tmp.renameTo(target)) throw IOException("recovery rename")
        } finally {
            tmp.delete()
        }
        // A troca de nome também precisa chegar ao disco (sem isso, desligar o celular logo depois poderia desfazê-la).
        runCatching { FileChannel.open(dir.toPath(), StandardOpenOption.READ).use { it.force(true) } }
    }

    companion object {
        private const val META = ".meta"
        private const val BIN = ".bin"

        /** Pasta das cópias: fora de qualquer backup do Android, só deste celular. */
        fun dirIn(noBackupFilesDir: File) = File(noBackupFilesDir, "backup-recovery")

        /**
         * A substituição que essa cópia protegia já terminou: um backup foi conferido no destino depois de ela ser
         * guardada (o app fechou entre conferir e apagar a cópia). Trocar o destino zera o histórico ([singleAt] nulo):
         * aí a cópia continua valendo (na dúvida, guardar).
         */
        fun stale(c: Copy, singleAt: Long?): Boolean = singleAt != null && singleAt != c.base

        @PublishedApi internal fun keyFor(uri: String) = keyOf(uri)

        private fun keyOf(uri: String) = sha256(uri.toByteArray(Charsets.UTF_8)).take(16)

        private fun sha256(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }
    }
}
