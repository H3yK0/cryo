// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.importer

import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import java.time.LocalDate

/** Descobre o formato do arquivo pelo conteúdo (não pelo nome) e lê as movimentações. */
object StatementReader {
    const val MAX_BYTES = 20 * 1024 * 1024

    sealed interface Result {
        data class Ok(val statement: Statement) : Result

        /** CSV ou planilha em que o Cryo não teve certeza das colunas: a pessoa escolhe. */
        data class NeedsColumns(val table: Table, val format: StatementFormat, val guess: ColumnMap?, val notes: List<String>) : Result

        /** PDF com senha. */
        data object NeedsPassword : Result

        /**
         * RF-IMP-25 (LA6 e LA4 da 1.9, ERR-082): o arquivo não tem movimentação nenhuma. [headerOnly]: só o nome das
         * colunas (o período exportado estava vazio); senão, nenhum lançamento no período (só linhas de saldo, um OFX sem
         * lançamentos, um PDF cujo saldo não mudou). Nunca vira "Escolher colunas": não há o que escolher.
         */
        data class Empty(val format: StatementFormat, val headerOnly: Boolean, val statement: Statement? = null) : Result {
            val message: String get() = Res.s(if (headerOnly) R.string.importer_so_nome_colunas else R.string.importer_periodo_sem_movimentacoes)
        }

        data class Failed(val message: String) : Result
    }

    /**
     * [pdfPages]: tira o texto de cada página de um PDF (no app, o leitor do Android; nos testes, um texto pronto).
     * [columns]: colunas escolhidas pela pessoa (CSV e planilha).
     */
    fun read(
        bytes: ByteArray,
        today: LocalDate,
        allowJson: Boolean,
        password: String? = null,
        columns: ColumnMap? = null,
        pdfPages: (ByteArray, String?) -> List<String>,
    ): Result = try {
        when {
            bytes.isEmpty() -> Result.Failed(Res.s(R.string.importer_arquivo_esta_vazio))
            bytes.size > MAX_BYTES -> Result.Failed(Res.s(R.string.importer_arquivo_grande_demais_mais))
            isPdf(bytes) -> try {
                val st = PdfStatement.parse(pdfPages(bytes, password), today)
                // RF-IMP-25: nenhum lançamento lido, nada deixado de fora além de saldos, e o saldo do começo igual ao do
                // fim: o período não teve movimentação. Sem os dois saldos não dá para saber (pode ser um PDF que o Cryo
                // não leu direito): fica a mensagem de sempre, e o relatório do modo desenvolvedor leva o começo dele.
                if (noMovement(st) && st.opening != null && st.opening == st.balance) Result.Empty(StatementFormat.PDF, headerOnly = false, statement = st)
                else Result.Ok(st)
            } catch (e: PdfText.PasswordNeeded) {
                Result.NeedsPassword
            }
            Xlsx.looksLike(bytes) -> table(Xlsx.read(bytes), StatementFormat.XLSX, listOf(Res.s(R.string.format_xlsx)), columns, today)
            isOldExcel(bytes) -> Result.Failed(
                Res.s(R.string.importer_planilhas_formato_antigo_xls),
            )
            else -> text(bytes, today, allowJson, columns)
        }
    } catch (e: StatementException) {
        Result.Failed(e.message ?: Res.s(R.string.importer_nao_consegui_ler_esse))
    } catch (e: OutOfMemoryError) {
        Result.Failed(Res.s(R.string.importer_arquivo_grande_demais_para))
    } catch (e: Exception) {
        Result.Failed(Res.s(R.string.importer_nao_consegui_ler_esse))
    }

    /**
     * RF-DEV-06 (LA5 da 1.9, ERR-084): o começo do arquivo para o relatório do modo desenvolvedor, quando a leitura não deu
     * certo. Nunca falha: o que não der para ler fica de fora (um PDF sem texto vira um começo vazio).
     */
    fun preview(bytes: ByteArray, password: String?, pdfPages: (ByteArray, String?) -> List<String>): FilePreview? = try {
        when {
            bytes.isEmpty() || bytes.size > MAX_BYTES -> null
            isPdf(bytes) -> {
                val pages = try { pdfPages(bytes, password) } catch (e: Exception) { emptyList() }
                previewOf(StatementFormat.PDF, null, pages.flatMap { it.lines() }, emptyList())
            }
            Xlsx.looksLike(bytes) -> previewOf(StatementFormat.XLSX, null, Xlsx.read(bytes))
            isOldExcel(bytes) -> null
            else -> {
                val (text, encoding) = Values.decode(bytes)
                when {
                    // O OFX costuma vir numa linha só: uma etiqueta por linha mostra a estrutura.
                    Ofx.looksLike(text) -> previewOf(StatementFormat.OFX, encoding, text.split(OFX_TAG).flatMap { it.lines() }, emptyList())
                    JsonStatement.looksLike(text) -> previewOf(StatementFormat.JSON, encoding, text.lines(), emptyList())
                    HtmlTable.hasTable(text) -> previewOf(StatementFormat.HTML, encoding, HtmlTable.read(text))
                    // CSV: as linhas como estão (com os separadores e as aspas), e os nomes das colunas.
                    else -> previewOf(StatementFormat.CSV, encoding, text.lines(), columnsOf(Csv.read(text).first))
                }
            }
        }
    } catch (e: Exception) {
        null
    } catch (e: OutOfMemoryError) {
        null
    }

    private val OFX_TAG = Regex("(?=<[A-Za-z/])")

    private fun previewOf(format: StatementFormat, encoding: String?, all: List<String>, columns: List<String>): FilePreview {
        val kept = all.map { it.trim() }.filter { it.isNotEmpty() }
        return FilePreview(format, encoding, kept.size, columns, kept.take(FilePreview.MAX_LINES).map { it.take(FilePreview.MAX_LINE) })
    }

    /** Planilha e página com tabela: as células de cada linha separadas por " | ". */
    private fun previewOf(format: StatementFormat, encoding: String?, table: Table): FilePreview =
        previewOf(format, encoding, table.map { r -> r.joinToString(" | ") { it.text.trim() }.trim(' ', '|') }, columnsOf(table))

    private fun columnsOf(table: Table): List<String> =
        Columns.detect(table)?.takeIf { it.headerRow >= 0 }?.let { Columns.headers(table, it) }.orEmpty()

    private fun isPdf(bytes: ByteArray): Boolean = String(bytes, 0, minOf(bytes.size, 1024), Charsets.ISO_8859_1).contains("%PDF-")

    private fun isOldExcel(bytes: ByteArray): Boolean =
        bytes.size > 8 && bytes[0] == 0xD0.toByte() && bytes[1] == 0xCF.toByte() && bytes[2] == 0x11.toByte() && bytes[3] == 0xE0.toByte()

    private fun text(bytes: ByteArray, today: LocalDate, allowJson: Boolean, columns: ColumnMap?): Result {
        val (text, encoding) = Values.decode(bytes)
        if (text.isBlank()) return Result.Failed(Res.s(R.string.importer_arquivo_esta_vazio))
        if (Ofx.looksLike(text)) {
            val st = Ofx.parse(text, encoding)
            // RF-IMP-25: um OFX sem nenhum lançamento (ou só com saldos e valores zero): o período estava vazio.
            return if (noMovement(st)) Result.Empty(StatementFormat.OFX, headerOnly = false, statement = st) else Result.Ok(st)
        }
        if (JsonStatement.looksLike(text)) {
            if (text.contains("\"app\"") && text.contains("\"Cryo\"")) {
                return Result.Failed(Res.s(R.string.importer_este_arquivo_backup_cryo))
            }
            return if (allowJson) Result.Ok(JsonStatement.parse(text))
            else Result.Failed(Res.s(R.string.importer_esse_arquivo_nao_parece))
        }
        if (HtmlTable.hasTable(text)) {
            // O ".xls" de muitos bancos é, por dentro, uma página com uma tabela.
            return table(HtmlTable.read(text), StatementFormat.HTML, listOf(Res.s(R.string.importer_tabela_html_excel_muitos), Res.s(R.string.importer_codificacao, encoding)), columns, today)
        }
        if (text.trimStart().startsWith("<")) {
            return Result.Failed(Res.s(R.string.importer_esse_arquivo_pagina_internet))
        }
        val (table, sep) = Csv.read(text)
        val sepName = when (sep) { ';' -> Res.s(R.string.importer_ponto_virgula); ',' -> Res.s(R.string.importer_virgula); '\t' -> Res.s(R.string.importer_tabulacao); else -> "\"$sep\"" }
        return table(table, StatementFormat.CSV, listOf(Res.s(R.string.importer_csv_separado_por, sepName), Res.s(R.string.importer_codificacao, encoding)), columns, today)
    }

    /** RF-IMP-25: a tabela sem nenhuma linha de movimentação (também para a tela "Escolher colunas"); null = há o que ler. */
    fun emptyTable(table: Table, format: StatementFormat, map: ColumnMap?): Result.Empty? =
        if (Columns.noMovementRows(table, map)) Result.Empty(format, headerOnly = Columns.onlyHeader(table, map)) else null

    /** Nenhum lançamento lido e nada deixado de fora além do que não é movimentação (saldos, totais, valor zero). */
    private fun noMovement(st: Statement): Boolean = st.lines.isEmpty() && st.skipped.all { it.notMovement }

    private fun table(table: Table, format: StatementFormat, notes: List<String>, columns: ColumnMap?, today: LocalDate): Result {
        if (table.none { row -> row.count { !it.isBlank } >= 2 }) return Result.Failed(Res.s(R.string.importer_nao_encontrei_tabela_movimentacoes))
        val map = columns ?: Columns.detect(table)
        // RF-IMP-25 (LA6 da 1.9, ERR-082): nenhuma linha com valor ou data (o CSV do Nubank de um período vazio só tem o
        // nome das colunas). Antes, o Cryo abria "Escolher colunas", onde nenhuma escolha dava certo.
        emptyTable(table, format, map)?.let { return it }
        if (map == null || !map.isValid) return Result.NeedsColumns(table, format, map, notes)
        val st = Columns.build(table, map, format, today, notes)
        // Só linhas de saldo ("Saldo anterior", "Saldo do dia") ou de valor zero: o período não teve movimentação.
        if (st.skipped.isNotEmpty() && noMovement(st)) return Result.Empty(format, headerOnly = false, statement = st)
        // Colunas adivinhadas que não renderam nada: melhor a pessoa escolher.
        if (columns == null && st.lines.isEmpty()) return Result.NeedsColumns(table, format, map, notes)
        return Result.Ok(st)
    }
}
