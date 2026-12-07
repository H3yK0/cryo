// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.Manifest
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.database.MatrixCursor
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.provider.DocumentsContract.Document
import android.provider.DocumentsContract.Root
import android.provider.DocumentsProvider
import org.robolectric.Robolectric
import java.io.File
import java.io.FileNotFoundException

/**
 * Um "app de arquivos" de mentira, guardando tudo numa pasta temporária. Funciona como a pasta do celular
 * ou um app de nuvem no seletor do Android, para testar o backup automático de ponta a ponta.
 */
class TestDocsProvider : DocumentsProvider() {
    companion object {
        const val AUTHORITY = "io.github.h3yk0.cryo.testdocs"
        const val ROOT = "root"
        lateinit var dir: File

        /** Simula disco cheio ou nuvem fora do ar: o arquivo abre, mas gravar nele falha. */
        @Volatile var failWrites = false

        /**
         * ERR-090: a gravação que cai no meio **depois** de o "wt" apagar o conteúdo (é o que acontece de verdade com o
         * disco cheio ou a nuvem que cai): as próximas [truncateFails] aberturas para gravar apagam o arquivo e falham.
         * [truncateFailsOnly]: só no arquivo com esse nome.
         */
        @Volatile var truncateFails = 0
        @Volatile var truncateFailsOnly: String? = null

        /**
         * ERR-107: a gravação que para no meio **sem erro nenhum** (o app da nuvem aceitou tudo e guardou só a metade): as
         * próximas [halfWrites] aberturas para gravar deixam no arquivo só a primeira metade do que for gravado. A metade
         * chega ao arquivo na próxima vez que ele for aberto (ou com [settleAll]), como quando o app termina de enviar.
         */
        @Volatile var halfWrites = 0
        private val pending = java.util.concurrent.ConcurrentHashMap<File, File>()

        /** Faz chegar aos arquivos as gravações pela metade que ainda não chegaram ([halfWrites]). */
        fun settleAll() {
            pending.keys.toList().forEach(::settle)
        }

        private fun settle(f: File) {
            val tmp = pending.remove(f) ?: return
            val all = tmp.readBytes()
            f.writeBytes(all.copyOf(all.size / 2))
            tmp.delete()
        }

        fun install(folder: File) {
            dir = folder.also { it.mkdirs() }
            failWrites = false
            truncateFails = 0
            truncateFailsOnly = null
            halfWrites = 0
            pending.values.forEach { it.delete() }
            pending.clear()
            val info = ProviderInfo().apply {
                authority = AUTHORITY
                exported = true
                grantUriPermissions = true
                readPermission = Manifest.permission.MANAGE_DOCUMENTS
                writePermission = Manifest.permission.MANAGE_DOCUMENTS
            }
            Robolectric.buildContentProvider(TestDocsProvider::class.java).create(info)
        }
    }

    private val docCols = arrayOf(
        Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE,
        Document.COLUMN_SIZE, Document.COLUMN_LAST_MODIFIED, Document.COLUMN_FLAGS,
    )

    private fun file(id: String): File = if (id == ROOT) dir else File(dir, id.removePrefix("$ROOT/"))

    private fun row(c: MatrixCursor, id: String) {
        val f = file(id)
        if (!f.exists()) throw FileNotFoundException(id)
        val flags = if (f.isDirectory) Document.FLAG_DIR_SUPPORTS_CREATE else Document.FLAG_SUPPORTS_WRITE or Document.FLAG_SUPPORTS_DELETE
        c.addRow(arrayOf(id, if (id == ROOT) "Backups" else f.name, if (f.isDirectory) Document.MIME_TYPE_DIR else "application/json", f.length(), f.lastModified(), flags))
    }

    override fun onCreate() = true

    override fun queryRoots(projection: Array<out String>?): Cursor =
        MatrixCursor(arrayOf(Root.COLUMN_ROOT_ID, Root.COLUMN_DOCUMENT_ID, Root.COLUMN_TITLE, Root.COLUMN_FLAGS)).apply {
            addRow(arrayOf(ROOT, ROOT, "Teste", Root.FLAG_SUPPORTS_CREATE or Root.FLAG_SUPPORTS_IS_CHILD))
        }

    override fun queryDocument(documentId: String, projection: Array<out String>?): Cursor =
        MatrixCursor(docCols).also { row(it, documentId) }

    override fun queryChildDocuments(parentDocumentId: String, projection: Array<out String>?, sortOrder: String?): Cursor {
        val parent = file(parentDocumentId)
        if (!parent.isDirectory) throw FileNotFoundException(parentDocumentId)
        return MatrixCursor(docCols).also { c -> parent.listFiles()?.sortedBy { it.name }?.forEach { row(c, "$ROOT/${it.name}") } }
    }

    override fun openDocument(documentId: String, mode: String, signal: CancellationSignal?): ParcelFileDescriptor {
        val f = file(documentId)
        if (!f.parentFile!!.isDirectory) throw FileNotFoundException(documentId)
        settle(f)
        if (mode.contains('w') && halfWrites > 0) {
            halfWrites--
            if (!f.exists() || mode.contains('t')) f.writeBytes(ByteArray(0))
            val tmp = File.createTempFile("meia-", ".tmp", dir.parentFile)
            pending[f] = tmp
            return ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.parseMode("wt"))
        }
        if (failWrites && mode.contains('w')) return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
        if (mode.contains('w') && truncateFails > 0 && (truncateFailsOnly == null || f.name == truncateFailsOnly)) {
            truncateFails--
            if (mode.contains('t')) f.writeBytes(ByteArray(0))
            return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
        }
        return ParcelFileDescriptor.open(f, ParcelFileDescriptor.parseMode(mode))
    }

    override fun createDocument(parentDocumentId: String, mimeType: String, displayName: String): String {
        val parent = file(parentDocumentId)
        if (!parent.isDirectory) throw FileNotFoundException(parentDocumentId)
        var f = File(parent, displayName)
        var n = 1
        while (f.exists()) f = File(parent, displayName.replace(".json", " (${n++}).json"))
        f.createNewFile()
        return "$ROOT/${f.name}"
    }

    override fun deleteDocument(documentId: String) {
        pending.remove(file(documentId))?.delete() // a metade que ainda não tinha chegado vai junto
        if (!file(documentId).delete()) throw FileNotFoundException(documentId)
    }

    override fun isChildDocument(parentDocumentId: String, documentId: String): Boolean =
        documentId == parentDocumentId || documentId.startsWith("$parentDocumentId/")
}
