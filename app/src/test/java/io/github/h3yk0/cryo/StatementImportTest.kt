// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.importer.BalanceCheck
import io.github.h3yk0.cryo.importer.Cell
import io.github.h3yk0.cryo.importer.Columns
import io.github.h3yk0.cryo.importer.ImportPlanner
import io.github.h3yk0.cryo.importer.ImportReport
import io.github.h3yk0.cryo.importer.ImportTarget
import io.github.h3yk0.cryo.importer.JsonStatement
import io.github.h3yk0.cryo.importer.PdfStatement
import io.github.h3yk0.cryo.importer.PdfText
import io.github.h3yk0.cryo.importer.RowFlag
import io.github.h3yk0.cryo.importer.SampleFiles
import io.github.h3yk0.cryo.importer.Statement
import io.github.h3yk0.cryo.importer.StatementFormat
import io.github.h3yk0.cryo.importer.StatementLine
import io.github.h3yk0.cryo.importer.StatementReader
import io.github.h3yk0.cryo.importer.StatementReader.Result
import io.github.h3yk0.cryo.importer.Values
import io.github.h3yk0.cryo.importer.Xlsx
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** Leitura de extratos de cada formato, com arquivos parecidos com os dos bancos brasileiros. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class)
class StatementImportTest {
    private val today = LocalDate.of(2026, 10, 3)
    private fun d(day: Int, month: Int = 10, year: Int = 2026) = LocalDate.of(year, month, day)

    private fun read(text: String, allowJson: Boolean = false, charset: java.nio.charset.Charset = Charsets.UTF_8): Result =
        StatementReader.read(text.toByteArray(charset), today, allowJson) { _, _ -> error("não é PDF") }

    private fun ok(r: Result): Statement {
        assertTrue("esperava sucesso, veio $r", r is Result.Ok)
        return (r as Result.Ok).statement
    }

    /* ------------------------------------ valores ------------------------------------ */

    @Test fun valoresNoJeitoBrasileiro() {
        assertEquals(123456L, Values.amount("R$ 1.234,56"))
        assertEquals(-123456L, Values.amount("-1.234,56"))
        assertEquals(-123456L, Values.amount("1.234,56-"))
        assertEquals(-123456L, Values.amount("(1.234,56)"))
        assertEquals(-1250L, Values.amount("12,50 D"))
        assertEquals(1250L, Values.amount("12,50 C"))
        assertEquals(-1000L, Values.amount("−R$ 10,00"))
        assertEquals(-1000L, Values.amount("R$ -10,00"))
        assertEquals(123456L, Values.amount("1234.56"))
        assertEquals(123400L, Values.amount("1.234")) // milhar
        assertEquals(150L, Values.amount("1.5"))
        assertEquals(123456L, Values.amount("1,234.56"))
        assertEquals(123400L, Values.amount("1,234", decimalComma = false))
        assertNull(Values.amount("abc"))
        assertNull(Values.amount(""))
        assertEquals(true, Values.guessDecimalComma(listOf("1.234,56", "-12,50", "300")))
        assertEquals(false, Values.guessDecimalComma(listOf("1234.56", "-12.50")))
    }

    @Test fun datasNoJeitoBrasileiro() {
        assertEquals(d(1), Values.date("01/10/2026"))
        assertEquals(d(1), Values.date("1/10/26"))
        assertEquals(d(1), Values.date("2026-10-01"))
        assertEquals(d(1), Values.date("2026-10-01T12:30:00"))
        assertEquals(d(1), Values.date("01.10.2026"))
        assertEquals(d(1), Values.date("01/10", reference = today))
        assertNull(Values.date("01/10"))
        assertEquals(d(1), Values.date("01 OUT 2026"))
        assertEquals(d(1), Values.date("1 de outubro de 2026"))
        assertEquals(d(5, 2), Values.date("05 FEV", reference = today))
        assertNull(Values.date("31/02/2026"))
        assertNull(Values.date("10.00"))
        assertEquals(d(1), Values.ofxDate("20261001120000[-3:BRT]"))
        assertEquals(LocalDate.of(2026, 10, 1), Values.excelDate(46296.0))
    }

    @Test fun textoUtf8OuWindows1252() {
        assertEquals("Água" to "UTF-8", Values.decode("Água".toByteArray(Charsets.UTF_8)))
        assertEquals("Água" to "UTF-8", Values.decode(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + "Água".toByteArray()))
        assertEquals("Água" to "Windows-1252", Values.decode("Água".toByteArray(Charsets.ISO_8859_1)))
        assertEquals("Compra Padaria Pao", Values.prettify("COMPRA  PADARIA PAO"))
        assertEquals("PIX Enviado", Values.prettify("PIX ENVIADO"))
        assertEquals("Uber *Trip", Values.prettify("Uber *Trip")) // já tem minúsculas: fica como está
        assertEquals("Padaria Pão de Ouro", Values.prettify("PADARIA PÃO DE OURO"))
        assertEquals("Uber *Trip", Values.prettify("UBER *TRIP"))
        assertEquals("De Olho no Preço", Values.prettify("DE OLHO NO PREÇO"))
        assertTrue(Values.isBalanceOrTotal("SALDO ANTERIOR"))
        assertTrue(Values.isBalanceOrTotal("Total da fatura"))
        assertFalse(Values.isBalanceOrTotal("Total Distribuidora Ltda"))
    }

    /* -------------------------------------- OFX -------------------------------------- */

    private val ofxSgml = """
        OFXHEADER:100
        DATA:OFXSGML
        VERSION:102
        ENCODING:USASCII
        CHARSET:1252

        <OFX>
        <SIGNONMSGSRSV1><SONRS><STATUS><CODE>0<SEVERITY>INFO</STATUS><DTSERVER>20261003120000[-3:BRT]<LANGUAGE>POR<FI><ORG>Banco Teste<FID>001</FI></SONRS></SIGNONMSGSRSV1>
        <BANKMSGSRSV1><STMTTRNRS><TRNUID>1<STATUS><CODE>0<SEVERITY>INFO</STATUS>
        <STMTRS><CURDEF>BRL<BANKACCTFROM><BANKID>0001<ACCTID>12345-6<ACCTTYPE>CHECKING</BANKACCTFROM>
        <BANKTRANLIST><DTSTART>20261001<DTEND>20261003
        <STMTTRN><TRNTYPE>DEBIT<DTPOSTED>20261001120000[-3:BRT]<TRNAMT>-25.90<FITID>A1<CHECKNUM>1<MEMO>COMPRA PADARIA PAO DOURADO</STMTTRN>
        <STMTTRN><TRNTYPE>CREDIT<DTPOSTED>20261002<TRNAMT>3500.00<FITID>A2<MEMO>SALARIO EMPRESA X</STMTTRN>
        <STMTTRN><TRNTYPE>DEBIT<DTPOSTED>20261003<TRNAMT>150,00<FITID>A3<NAME>PIX ENVIADO<MEMO>PIX ENVIADO MARIA ÁGUA</STMTTRN>
        <STMTTRN><TRNTYPE>DEBIT<TRNAMT>-1.00<FITID>A4<MEMO>SEM DATA</STMTTRN>
        </BANKTRANLIST>
        <LEDGERBAL><BALAMT>1234.56<DTASOF>20261003</LEDGERBAL>
        </STMTRS></STMTTRNRS></BANKMSGSRSV1></OFX>
    """.trimIndent()

    @Test fun ofxAntigoDeConta() {
        val st = ok(read(ofxSgml, charset = Charsets.ISO_8859_1)) // bancos gravam em Windows-1252
        assertEquals(StatementFormat.OFX, st.format)
        assertFalse(st.isCard)
        assertEquals(listOf(-2590L, 350000L, -15000L), st.lines.map { it.amount })
        assertEquals(listOf(d(1), d(2), d(3)), st.lines.map { it.date })
        assertEquals(listOf("A1", "A2", "A3"), st.lines.map { it.id })
        assertEquals("Compra Padaria Pao Dourado", st.lines[0].description)
        assertEquals("PIX Enviado Maria Água", st.lines[2].description)
        assertEquals(1, st.skipped.size)
        assertEquals("Banco Teste · conta 12345-6", st.accountHint)
        assertEquals(123456L, st.balance)
        assertTrue(st.notes.any { it.contains("Windows-1252") })
    }

    @Test fun ofxNovoDeCartao() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <?OFX OFXHEADER="200" VERSION="220" SECURITY="NONE" OLDFILEUID="NONE" NEWFILEUID="NONE"?>
            <OFX><CREDITCARDMSGSRSV1><CCSTMTTRNRS><CCSTMTRS><CURDEF>BRL</CURDEF><CCACCTFROM><ACCTID>4111</ACCTID></CCACCTFROM>
            <BANKTRANLIST>
            <STMTTRN><TRNTYPE>DEBIT</TRNTYPE><DTPOSTED>20260915</DTPOSTED><TRNAMT>-89.90</TRNAMT><FITID>c1</FITID><MEMO>Netflix</MEMO></STMTTRN>
            <STMTTRN><TRNTYPE>CREDIT</TRNTYPE><DTPOSTED>20260920</DTPOSTED><TRNAMT>500.00</TRNAMT><FITID>c2</FITID><NAME>Pagamento &amp; recebido</NAME></STMTTRN>
            </BANKTRANLIST></CCSTMTRS></CCSTMTTRNRS></CREDITCARDMSGSRSV1></OFX>
        """.trimIndent()
        val st = ok(read(xml))
        assertTrue(st.isCard)
        assertEquals(listOf(-8990L, 50000L), st.lines.map { it.amount })
        assertEquals("Pagamento & recebido", st.lines[1].description)
        assertTrue(st.notes.first().contains("XML"))
    }

    /* -------------------------------------- CSV -------------------------------------- */

    @Test fun csvDaContaNubank() {
        val csv = """
            Data,Valor,Identificador,Descrição
            01/10/2026,-25.90,6512a0c1-0000,Compra no débito - PADARIA
            02/10/2026,3500.00,6512a0c1-0001,"Transferência recebida pelo Pix - EMPRESA X, LTDA"
        """.trimIndent()
        val st = ok(read(csv))
        assertEquals(StatementFormat.CSV, st.format)
        assertEquals(listOf(-2590L, 350000L), st.lines.map { it.amount })
        assertEquals("6512a0c1-0000", st.lines[0].id)
        assertEquals("Transferência recebida pelo Pix - EMPRESA X, LTDA", st.lines[1].description)
        assertTrue(st.notes.any { it.contains("vírgula") })
    }

    @Test fun csvDaFaturaNubank() {
        val csv = "date,title,amount\n2026-09-15,Netflix,39.90\n2026-09-20,Uber *Trip,25.50\n2026-09-25,Pagamento recebido,-500.00\n"
        val st = ok(read(csv))
        assertTrue(st.isCard)
        assertEquals(listOf(3990L, 2550L, -50000L), st.lines.map { it.amount })
        // compras positivas: ao importar num cartão, o Cryo sugere inverter os sinais
        assertTrue(ImportPlanner.suggestInvert(st, ImportTarget(cardId = 1)))
        assertFalse(ImportPlanner.suggestInvert(st, ImportTarget(accountId = 1)))
    }

    @Test fun csvComCabecalhoDepoisDoNomeDoBanco() {
        val csv = """
            Extrato de conta corrente
            Agência: 1234-5;Conta: 98765-4
            Período: 01/10/2026 a 03/10/2026

            Data;Lançamento;Detalhes;Nº documento;Valor;Tipo Lançamento
            01/10/2026;Saldo Anterior;;;1.000,00;C
            01/10/2026;Pix - Enviado;Maria;123;150,00;D
            02/10/2026;Pix - Recebido;João;124;1.234,56;C
            03/10/2026;Tarifa;;125;12,90;D
        """.trimIndent()
        val st = ok(read(csv, charset = Charsets.ISO_8859_1))
        assertEquals(listOf(-15000L, 123456L, -1290L), st.lines.map { it.amount })
        assertEquals("Pix - Enviado Maria", st.lines[0].description)
        assertEquals(1, st.skipped.size) // saldo anterior
        assertTrue(st.notes.any { it.contains("ponto e vírgula") })
        assertTrue(st.notes.any { it.startsWith("Cabeçalho na linha 5") })
    }

    @Test fun csvComEntradasESaidasSeparadas() {
        val csv = "Data;Descrição;Entrada;Saída;Saldo\n01/10/2026;Salário;3.000,00;;3.000,00\n02/10/2026;Mercado;;250,30;2.749,70\n"
        val st = ok(read(csv))
        assertEquals(listOf(300000L, -25030L), st.lines.map { it.amount })
    }

    @Test fun csvSemCabecalho() {
        val st = ok(read("01/10/2026;PADARIA;-12,50\n02/10/2026;SALARIO;3.000,00\n"))
        assertEquals(listOf(-1250L, 300000L), st.lines.map { it.amount })
        assertEquals("Padaria", st.lines[0].description)
    }

    @Test fun csvQueOCryoNaoEntendePedeAsColunas() {
        val r = read("nome;quantidade\nbanana;3\nmaçã;5\n")
        assertTrue(r is Result.NeedsColumns)
        r as Result.NeedsColumns
        assertEquals("nome", r.table[0][0].text)
        assertEquals(listOf("Coluna 1", "Coluna 2"), Columns.headers(r.table, null))
    }

    /* ----------------------- RF-IMP-25: arquivo sem movimentações (ERR-082) ----------------------- */

    /**
     * ERR-082 (LA6 da 1.9, achado pelo Hanry): o CSV do Nubank de um período sem movimentações só tem o nome das colunas,
     * e o Cryo abria "Escolher colunas", onde nenhuma escolha dava certo. Agora a leitura diz que o arquivo não tem
     * movimentações e pede para exportar de novo. Arquivos inventados no mesmo formato (o de verdade nunca entra, ERR-010).
     */
    @Test fun arquivoSoComONomeDasColunas() {
        val csvs = listOf(
            "Data,Valor,Identificador,Descrição\n", // o do Nubank
            "Data,Valor,Identificador,Descrição", // sem a quebra de linha no fim
            "\uFEFFData;Valor;Identificador;Descrição\r\n\r\n", // com BOM e linhas em branco
            "Banco Exemplo\nPeríodo: 01/09/2026 a 30/09/2026\n\nDia;Histórico;Entrou;Saiu\n", // o período tem datas
            "Päivämäärä;Summa;Kuvaus\n", // colunas que o Cryo não conhece
        )
        for (csv in csvs) {
            val r = read(csv)
            assertEquals(csv, Result.Empty(StatementFormat.CSV, headerOnly = true), r)
            assertEquals(Res.s(R.string.importer_so_nome_colunas), (r as Result.Empty).message)
        }
        // A planilha também, com o nome do banco e o período antes do cabeçalho.
        val xlsx = Xlsx.write(
            listOf(listOf("Banco Teste - Extrato"), listOf("Período: outubro de 2026"), emptyList(), listOf("Data", "Histórico", "Valor (R$)", "Saldo (R$)")),
        )
        assertEquals(Result.Empty(StatementFormat.XLSX, headerOnly = true), StatementReader.read(xlsx, today, false) { _, _ -> emptyList() })
        // E o ".xls" que, por dentro, é uma página com a tabela.
        assertEquals(
            Result.Empty(StatementFormat.HTML, headerOnly = true),
            read("<html><body><table><tr><th>Data</th><th>Histórico</th><th>Valor</th></tr></table></body></html>"),
        )
        // A tela "Escolher colunas" usa a mesma regra (aberta com um arquivo assim, ela diz o mesmo).
        assertEquals(Result.Empty(StatementFormat.CSV, headerOnly = true), StatementReader.emptyTable(listOf(listOf(Cell("Data"), Cell("Valor"))), StatementFormat.CSV, null))
    }

    @Test fun periodoSemMovimentacoes() {
        // Só linhas de saldo e de valor zero: o período não teve movimentação.
        val saldos = read("Data;Descrição;Valor\n01/10/2026;Saldo anterior;1.000,00\n02/10/2026;Tarifa;0,00\n03/10/2026;Saldo do dia;1.000,00\n")
        assertTrue("veio $saldos", saldos is Result.Empty && !saldos.headerOnly)
        assertEquals(Res.s(R.string.importer_periodo_sem_movimentacoes), (saldos as Result.Empty).message)
        // Linhas sem número nenhum também não são movimentação.
        assertEquals(Result.Empty(StatementFormat.CSV, headerOnly = false), read("nome;cor\nbanana;amarela\nmaçã;vermelha\n"))
        // O OFX sem nenhum lançamento (o saldo vai junto, para o relatório do modo desenvolvedor).
        val ofx = read(
            "OFXHEADER:100\n<OFX><BANKMSGSRSV1><STMTTRNRS><STMTRS><BANKTRANLIST><DTSTART>20261001<DTEND>20261003</BANKTRANLIST>" +
                "<LEDGERBAL><BALAMT>1234.56<DTASOF>20261003</LEDGERBAL></STMTRS></STMTTRNRS></BANKMSGSRSV1></OFX>",
        )
        assertTrue("veio $ofx", ofx is Result.Empty && ofx.format == StatementFormat.OFX && !ofx.headerOnly)
        assertEquals(123456L, (ofx as Result.Empty).statement?.balance)
        // O PDF com o mesmo saldo no começo e no fim, sem nenhum lançamento (o resumo do topo não é movimentação).
        val pdf = "%PDF-1.7".toByteArray()
        val semMov = "01 DE OUTUBRO DE 2026 a 03 DE OUTUBRO DE 2026\nSaldo inicial 500,00\nTotal de entradas +0,00\n" +
            "Total de saídas -0,00\nSaldo final do período 500,00\nMovimentações\nNão houve movimentações no período."
        val rp = StatementReader.read(pdf, today, false) { _, _ -> listOf(semMov) }
        assertTrue("veio $rp", rp is Result.Empty && rp.format == StatementFormat.PDF && !rp.headerOnly)
    }

    @Test fun semCertezaDeQueEstaVazioFicaComoAntes() {
        // Um PDF sem os dois saldos, ou com saldos diferentes, pode ser um que o Cryo não leu direito: continua a mensagem
        // de sempre ("Não encontrei movimentações"), e o relatório do modo desenvolvedor leva o começo dele (RF-DEV-06).
        val pdf = "%PDF-1.7".toByteArray()
        assertTrue(ok(StatementReader.read(pdf, today, false) { _, _ -> listOf("Extrato da conta\nConta corrente\nNada por aqui") }).lines.isEmpty())
        val diferentes = "01 DE OUTUBRO DE 2026 a 03 DE OUTUBRO DE 2026\nSaldo inicial 500,00\nSaldo final do período 566,55\nMovimentações"
        assertTrue(ok(StatementReader.read(pdf, today, false) { _, _ -> listOf(diferentes) }).lines.isEmpty())
        // Valores que o Cryo não entendeu continuam pedindo as colunas: uma data que não é data...
        assertTrue(read("Data;Valor\nontem;12,50\n") is Result.NeedsColumns)
        // ... e uma linha deixada de fora por outro motivo não deixa o arquivo passar por vazio.
        assertTrue(read("Data;Descrição;Valor\n01/10/2026;Saldo anterior;1.000,00\nsem data;Padaria;12,50\n") is Result.NeedsColumns)
    }

    @Test fun colunasEscolhidasPelaPessoa() {
        // a pessoa diz qual coluna é o quê: vale o que ela escolheu
        val csv = "quando;o que;quanto\n01/10/2026;Padaria;-12,50\n"
        val map = io.github.h3yk0.cryo.importer.ColumnMap(headerRow = 0, date = 0, description = 1, amount = 2)
        val st = ok(StatementReader.read(csv.toByteArray(), today, false, columns = map) { _, _ -> emptyList() })
        assertEquals(-1250L, st.lines.single().amount)
    }

    /* ------------------------------------- planilha ------------------------------------- */

    @Test fun planilhaXlsx() {
        val bytes = Xlsx.write(
            listOf(
                listOf("Banco Teste - Extrato"),
                listOf("Período: outubro de 2026"),
                emptyList(),
                listOf("Data", "Histórico", "Valor (R$)", "Saldo (R$)"),
                listOf(d(1), "COMPRA MERCADO EXTRA", -230.45, 769.55),
                listOf(d(2), "PIX RECEBIDO JOAO", 100, 869.55),
                listOf(d(3), "Saldo do dia", null, 869.55),
            ),
        )
        assertTrue(Xlsx.looksLike(bytes))
        val st = ok(StatementReader.read(bytes, today, false) { _, _ -> emptyList() })
        assertEquals(StatementFormat.XLSX, st.format)
        assertEquals(listOf(-23045L, 10000L), st.lines.map { it.amount })
        assertEquals(listOf(d(1), d(2)), st.lines.map { it.date })
        assertEquals("Compra Mercado Extra", st.lines[0].description)
        // o mesmo conteúdo gera sempre o mesmo arquivo
        assertTrue(bytes.contentEquals(Xlsx.write(listOf(listOf("Banco Teste - Extrato"), listOf("Período: outubro de 2026"), emptyList(),
            listOf("Data", "Histórico", "Valor (R$)", "Saldo (R$)"), listOf(d(1), "COMPRA MERCADO EXTRA", -230.45, 769.55),
            listOf(d(2), "PIX RECEBIDO JOAO", 100, 869.55), listOf(d(3), "Saldo do dia", null, 869.55)))))
    }

    @Test fun planilhaAntigaEPaginaDaInternet() {
        val xls = byteArrayOf(0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte(), 0xA1.toByte(), 0xB1.toByte(), 0x1A, 0xE1.toByte(), 0, 0)
        val r = StatementReader.read(xls, today, false) { _, _ -> emptyList() }
        assertTrue((r as Result.Failed).message.contains(".xls"))
        assertTrue((read("<html><table><tr><td>1</td></tr></table></html>") as Result.Failed).message.contains("Não encontrei uma tabela"))
        assertTrue((read("<html><body>Acesse o internet banking</body></html>") as Result.Failed).message.contains("página da internet"))
        assertTrue((read("") as Result.Failed).message.contains("vazio"))
    }

    /* --------------------------------------- JSON --------------------------------------- */

    @Test fun jsonDeTestes() {
        val json = """{"cryoImport":1,"card":true,"account":"Cartão de teste","transactions":[
            {"date":"2026-10-01","description":"Padaria","amount":-12.5,"id":"t1"},
            {"date":"02/10/2026","description":"Estorno","amount":"30,00"},
            {"date":"ontem","description":"Data ruim","amount":-1},
            {"date":"2026-10-03","description":"Sem valor"}
        ]}"""
        assertTrue((read(json) as Result.Failed).message.contains("não parece um extrato")) // só no modo desenvolvedor
        val st = ok(read(json, allowJson = true))
        assertEquals(StatementFormat.JSON, st.format)
        assertTrue(st.isCard)
        assertEquals("Cartão de teste", st.accountHint)
        assertEquals(listOf(-1250L, 3000L), st.lines.map { it.amount })
        assertEquals(2, st.skipped.size)
        // o que o Cryo gera é lido de volta igual
        val again = JsonStatement.parse(JsonStatement.write(st.lines, "Cartão de teste", true))
        assertEquals(st.lines.map { Triple(it.date, it.amount, it.id) }, again.lines.map { Triple(it.date, it.amount, it.id) })
        assertTrue((read("""{"app":"Cryo","version":2}""", allowJson = true) as Result.Failed).message.contains("Restaurar backup"))
    }

    /* ---------------------------------------- PDF ---------------------------------------- */

    @Test fun pdfDeContaComSinais() {
        val text = """
            Extrato de conta - Outubro de 2026
            Data Histórico Valor Saldo
            01/10 SALDO ANTERIOR 1.000,00
            01/10 PIX ENVIADO MARIA -150,00 850,00
            02/10 SALARIO EMPRESA X 3.000,00 3.850,00
            03/10 COMPRA CARTAO PADARIA -12,50 3.837,50
        """.trimIndent()
        val st = PdfStatement.parse(listOf(text), today)
        assertEquals(listOf(-15000L, 300000L, -1250L), st.lines.map { it.amount })
        assertEquals(listOf(d(1), d(2), d(3)), st.lines.map { it.date })
        assertEquals("PIX Enviado Maria", st.lines[0].description)
        assertFalse(st.isCard)
    }

    @Test fun pdfAgrupadoPorDia() {
        val text = """
            01 OUT 2026 Total de entradas + 100,00
            Transferência recebida pelo Pix
            FULANO DE TAL
            100,00
            Total de saídas - 50,00
            Compra no débito
            PADARIA PAO
            50,00
            02 OUT 2026 Total de saídas - 20,00
            Pagamento de boleto
            CONTA DE LUZ
            20,00
        """.trimIndent()
        val st = PdfStatement.parse(listOf(text), today)
        assertEquals(listOf(10000L, -5000L, -2000L), st.lines.map { it.amount })
        assertEquals(listOf(d(1), d(1), d(2)), st.lines.map { it.date })
        assertEquals("Transferência recebida pelo Pix FULANO DE TAL", st.lines[0].description)
    }

    /**
     * ERR-049/050/051: extrato de conta no formato que agrupa o dia em "Total de entradas" e "Total de saídas", com
     * CNPJ na mesma linha do valor e o cabeçalho do período repetido a cada página. Inventado, no molde dos PDFs
     * brasileiros (o extrato de verdade que mostrou os três defeitos nunca entra no repositório, PRC-06).
     */
    @Test fun pdfComSecoesPorDiaCnpjEQuebraDePagina() {
        val text = """
            01 DE NOVEMBRO DE 2026 a 13 DE NOVEMBRO DE 2026
            Saldo inicial 10,00
            Rendimento líquido +0,00
            Saldo final do período
            Total de entradas +1.300,00
            R$ 1.144,05
            Total de saídas -165,95
            Saldo final do período 1.144,05
            Movimentações
            03 NOV 2026 Total de entradas
            Transferência recebida pelo Pix FULANO DE TAL - 123.456.789-00 90,00
            Total de saídas
            Compra no débito PADARIA EXEMPLO 23,45
            04 NOV 2026 Total de entradas
            Transferência Recebida EMPRESA EXEMPLO LTDA - 11.222.333/0001-44 1.200,00
            Total de saídas
            Transferência enviada pelo Pix LOJA EXEMPLO LTDA - 12.345.678/0001-49 - 87,50
            01 DE NOVEMBRO DE 2026 a 13 DE NOVEMBRO DE 2026
            Pagamento de boleto efetuado EMPRESA EXEMPLO 45,00
            05 NOV 2026 Total de entradas
            Crédito em conta 10,00
            Total de saídas
            Débito em conta 10,00
        """.trimIndent()
        val st = PdfStatement.parse(listOf(text), today)
        assertFalse(st.isCard)
        // ERR-049: o fim do CNPJ ("/0001-49") não vira parte do valor (lia 49.087,50 no lugar de 87,50).
        // ERR-051: a seção do dia manda; o traço solto do texto ("LTDA - 87,50") não inverte o sinal.
        assertEquals(listOf(9000L, -2345L, 120000L, -8750L, -4500L, 1000L, -1000L), st.lines.map { it.amount })
        // ERR-050: o cabeçalho do período que se repete a cada página não é o dia das movimentações seguintes.
        assertEquals(
            listOf(d(3, 11), d(3, 11), d(4, 11), d(4, 11), d(4, 11), d(5, 11), d(5, 11)),
            st.lines.map { it.date },
        )
        // E a soma bate com o que o banco diz (entradas - saídas).
        assertEquals(130000L - 16595L, st.lines.sumOf { it.amount })
        // RF-IMP-24 / ERR-054: o saldo do começo e o do fim do extrato são lidos, e a leitura fecha com eles.
        assertEquals(1000L, st.opening)
        assertEquals(114405L, st.balance)
        assertEquals(0L, st.readGap)
        // Uma linha a menos no arquivo: a leitura deixa de fechar, pelo valor exato que faltou.
        val semUma = PdfStatement.parse(listOf(text.replace("Compra no débito PADARIA EXEMPLO 23,45", "")), today)
        assertEquals(-2345L, semUma.readGap)
    }

    /**
     * ERR-055: no celular o texto do PDF não chega como no computador. O rótulo vem numa linha e o valor em outra, ou
     * todos os rótulos primeiro e todos os valores depois. Os saldos são lidos nos três formatos (o terceiro está em
     * [pdfComSecoesPorDiaCnpjEQuebraDePagina]), e as movimentações também. Inventado.
     */
    @Test fun pdfComRotuloEValorEmLinhasSeparadas() {
        val movs = """
            Movimentações
            03 NOV 2026 Total de entradas + 90,00
            Transferência recebida pelo Pix FULANO DE TAL - •••.456.789-•• - BANCO EXEMPLO (0001) Agência: 1 Conta:
            1234567-8
            90,00
            Total de saídas - 23,45
            Compra no débito PADARIA EXEMPLO
            23,45
        """.trimIndent()
        val umEmbaixoDoOutro = """
            VALORES EM R$
            01 DE NOVEMBRO DE 2026 a 15 DE NOVEMBRO DE 2026
            Saldo final do período
            R$ 566,55
            Saldo inicial
            500,00
            Rendimento líquido
            +0,00
            Total de entradas
            +90,00
            Total de saídas
            -23,45
            Saldo final do período
            566,55
        """.trimIndent() + "\n" + movs
        val rotulosDepoisValores = """
            a
            01 DE NOVEMBRO DE 2026 15 DE NOVEMBRO DE 2026 VALORES EM R$
            Saldo final do período
            R$ 566,55
            Saldo inicial
            Rendimento líquido
            Total de entradas
            Total de saídas
            Saldo final do período
            500,00
            +0,00
            +90,00
            -23,45
            566,55
        """.trimIndent() + "\n" + movs
        val dia = LocalDate.of(2026, 11, 16)
        for ((nome, text) in listOf("um embaixo do outro" to umEmbaixoDoOutro, "rótulos e depois valores" to rotulosDepoisValores)) {
            val st = PdfStatement.parse(listOf(text), dia)
            assertEquals(nome, listOf(9000L, -2345L), st.lines.map { it.amount })
            assertEquals(nome, 50000L, st.opening)
            assertEquals(nome, 56655L, st.balance)
            assertEquals(nome, 0L, st.readGap)
        }
        // Um texto qualquer entre os rótulos e os valores: melhor não ler o saldo do que ler o valor errado.
        val baguncado = rotulosDepoisValores.replace("Saldo final do período\n500,00", "Saldo final do período\nCentral de atendimento\n500,00")
        assertNull(PdfStatement.parse(listOf(baguncado), dia).opening)
    }

    /**
     * RF-IMP-24: o OFX só diz o saldo de um dia. Quando esse dia está dentro do período listado, o Cryo deduz quanto
     * havia antes (saldo menos tudo o que o arquivo lista) e o acerto fica automático também no OFX.
     */
    @Test fun ofxDeduzOSaldoDeAntesQuandoOSaldoEDoPeriodo() {
        val sample = String(SampleFiles.ofx(today).bytes, Charsets.ISO_8859_1)
        val st = ok(read(sample, charset = Charsets.ISO_8859_1))
        assertEquals(today, st.balanceDate)
        assertEquals(st.balance!! - st.lines.sumOf { it.amount }, st.opening)
        assertEquals(0L, st.readGap)
        // Saldo de um dia depois do fim da lista: pode ter havido movimento no meio. Não deduz (fica o botão).
        val depois = ok(read(sample.replace(Regex("<DTASOF>\\d{8}"), "<DTASOF>20261120"), charset = Charsets.ISO_8859_1))
        assertEquals(st.balance, depois.balance)
        assertNull(depois.opening)
        assertEquals(LocalDate.of(2026, 11, 20), depois.balanceDate)
    }

    /**
     * RF-IMP-24 / ERR-054: o extrato só traz o que se mexeu no período; o que já estava na conta antes é o saldo
     * inicial. O Cryo compara o saldo do banco com o seu **no mesmo dia** e a diferença é o que falta acertar.
     */
    @Test fun saldoDoBancoContraOCryoNoMesmoDia() {
        val st = Statement(
            StatementFormat.PDF,
            listOf(StatementLine(d(3), "Pix recebido", 9000), StatementLine(d(15), "Mercado", -2500)),
            balance = 7500, opening = 1000,
        )
        assertEquals(0L, st.readGap)
        val conta = Account(1, "Conta", color = 0) // criada zerada: o que havia antes do extrato não está no Cryo
        val s = Snapshot(
            accounts = listOf(conta),
            txs = listOf(
                Tx(1, TxType.INCOME, 9000, d(3), "Pix recebido", accountId = 1),
                Tx(2, TxType.EXPENSE, 2500, d(15), "Mercado", accountId = 1),
                Tx(3, TxType.EXPENSE, 4000, d(16), "Lançado à mão depois do extrato", accountId = 1),
            ),
        )
        assertEquals(d(15), BalanceCheck.endDate(st))
        assertEquals(6500L, BalanceCheck.cryoBalance(s, 1, d(15)))
        assertEquals("faltam os R$ 10,00 que já estavam na conta", 1000L, BalanceCheck.gap(st, s, 1, d(20)))
        // O acerto automático é exatamente o que o banco tinha na véspera menos o que o Cryo tinha; só existe quando o
        // arquivo diz o saldo do começo, e não depende de quais linhas a pessoa importou.
        assertEquals(1000L, BalanceCheck.autoShift(st, s, 1))
        assertEquals(1000L, BalanceCheck.autoShift(st, s.copy(txs = emptyList()), 1))
        assertNull(BalanceCheck.autoShift(st.copy(opening = null), s, 1))
        assertNull(BalanceCheck.autoShift(st.copy(isCard = true), s, 1))
        // Depois do acerto (saldo inicial + diferença), o Cryo mostra o saldo do banco; o gasto de depois continua valendo.
        val acertado = s.copy(accounts = listOf(conta.copy(initialBalance = 1000)))
        assertEquals(0L, BalanceCheck.gap(st, acertado, 1, d(20)))
        assertEquals("já acertado: importar de novo não mexe em nada", 0L, BalanceCheck.autoShift(st, acertado, 1))
        assertEquals(7500L - 4000L, io.github.h3yk0.cryo.domain.Ledger(acertado, d(20)).balance(1))
        // Sem saldo no arquivo, ou numa fatura de cartão, não há o que comparar.
        assertNull(BalanceCheck.gap(st.copy(balance = null), s, 1, d(20)))
        assertNull(BalanceCheck.gap(st.copy(isCard = true), s, 1, d(20)))
        assertNull("sem os dois saldos não dá para conferir a leitura", st.copy(opening = null).readGap)
        // O rendimento que o banco soma por fora das movimentações não é erro de leitura.
        assertEquals(0L, st.copy(balance = 7512, extra = 12).readGap)
    }

    /**
     * ERR-052: a seção ("Créditos", "Débitos", "Total de saídas") só decide o sinal de quem **não tem marca forte**.
     * O resumo no topo de muitos extratos ("Débitos 250,00") parece um título de seção e ficava valendo até o fim:
     * com a regra do ERR-051 ("a seção manda sempre"), um salário marcado com "C" ou "+" virava saída. Inventado.
     */
    @Test fun pdfMarcaForteDoBancoVenceASecao() {
        val comLetras = """
            EXTRATO DE CONTA CORRENTE
            Período: 01/11/2026 a 30/11/2026
            Créditos 3.500,00
            Débitos 250,00
            Data Histórico Valor
            05/11/2026 SALARIO EMPRESA EXEMPLO 3.500,00 C
            06/11/2026 COMPRA MERCADO EXEMPLO 150,00 D
            07/11/2026 PIX ENVIADO FULANO DE TAL 100,00 D
        """.trimIndent()
        assertEquals(listOf(350000L, -15000L, -10000L), PdfStatement.parse(listOf(comLetras), today).lines.map { it.amount })

        val comSinais = """
            EXTRATO DE CONTA CORRENTE
            Período: 01/11/2026 a 30/11/2026
            Débitos 250,00
            Data Histórico Valor
            05/11/2026 SALARIO EMPRESA EXEMPLO +3.500,00
            06/11/2026 COMPRA MERCADO EXEMPLO -150,00
            07/11/2026 PIX ENVIADO FULANO DE TAL 100,00-
        """.trimIndent()
        assertEquals(listOf(350000L, -15000L, -10000L), PdfStatement.parse(listOf(comSinais), today).lines.map { it.amount })
    }

    @Test fun pdfDeFaturaSemSinais() {
        val text = """
            Fatura do cartão - vencimento 10/10/2026
            15/09 NETFLIX 39,90
            20/09 UBER TRIP 25,50
            22/09 PAGAMENTO RECEBIDO 500,00
            Total da fatura 65,40
        """.trimIndent()
        val st = PdfStatement.parse(listOf(text), today)
        assertTrue(st.isCard)
        assertEquals(listOf(-3990L, -2550L, 50000L), st.lines.map { it.amount })
        assertEquals(d(15, 9), st.lines[0].date)
    }

    @Test fun pdfComSenhaEPdfSemTexto() {
        val bytes = "%PDF-1.7 ...".toByteArray()
        val pages: (ByteArray, String?) -> List<String> = { _, pw -> if (pw != "1234") throw PdfText.PasswordNeeded() else listOf("01/10/2026 PADARIA -12,50") }
        assertEquals(Result.NeedsPassword, StatementReader.read(bytes, today, false, pdfPages = pages))
        assertEquals(Result.NeedsPassword, StatementReader.read(bytes, today, false, password = "errada", pdfPages = pages))
        assertEquals(-1250L, ok(StatementReader.read(bytes, today, false, password = "1234", pdfPages = pages)).lines.single().amount)
        val empty = StatementReader.read(bytes, today, false) { _, _ -> listOf("   ") }
        assertTrue((empty as Result.Failed).message.contains("foto"))
    }

    /* ----------------------------------- conferência ----------------------------------- */

    private val categories = DefaultData.categories().mapIndexed { i, c -> c.copy(id = i + 1L) }
    private fun catId(name: String) = categories.first { it.name == name }.id
    private val account = Account(id = 1, name = "Conta", color = 0)
    private val card = CreditCard(id = 7, name = "Roxo", limitAmount = 500000, closingDay = 3, dueDay = 10, color = 0)

    @Test fun conferenciaComCategoriasERepetidas() {
        val st = ok(read(ofxSgml, charset = Charsets.ISO_8859_1))
        val existing = listOf(
            // lançado à mão um dia depois: parece repetida
            Tx(id = 50, type = TxType.EXPENSE, amount = 2590, date = d(2), description = "padaria", accountId = 1),
            // já importada antes (mesmo identificador do banco)
            Tx(id = 51, type = TxType.INCOME, amount = 350000, date = d(2), description = "Salário", accountId = 1, importKey = "a1|ofx.id:A2"),
        )
        val snap = Snapshot(accounts = listOf(account), categories = categories, txs = existing)
        val rows = ImportPlanner.plan(st, ImportTarget(accountId = 1), snap, emptyMap(), invert = false)
        assertEquals(listOf(RowFlag.LOOKS_DUPLICATE, RowFlag.IMPORTED_BEFORE, RowFlag.NONE), rows.map { it.flag })
        assertEquals(listOf(false, false, true), rows.map { it.selected })
        assertEquals(50L, rows[0].match?.id)
        assertEquals(catId("Café e lanches"), rows[0].categoryId) // a padaria, na categoria sugerida da 2.0 (RF-AJU-15)
        assertEquals(catId("Salário"), rows[1].categoryId)
        assertEquals(listOf(TxType.EXPENSE, TxType.INCOME, TxType.EXPENSE), rows.map { it.type })
        assertEquals("a1|ofx.id:A3", rows[2].key)

        val tx = ImportPlanner.toTx(rows[2], ImportTarget(accountId = 1), null, now = 0)
        assertEquals(1L, tx.accountId)
        assertEquals(15000L, tx.amount)
        assertEquals("a1|ofx.id:A3", tx.importKey)
    }

    @Test fun faturaNoCartao() {
        val csv = "date,title,amount\n2026-09-15,Netflix,39.90\n2026-09-20,Uber *Trip,25.50\n2026-09-25,Pagamento recebido,-500.00\n2026-09-25,Pagamento recebido,-500.00\n"
        val st = ok(read(csv))
        val invoice = ImportPlanner.defaultInvoice(st, card)
        assertEquals(202610, invoice) // fecha dia 3, vence dia 10: compras até 02/10 vencem em outubro
        val target = ImportTarget(cardId = 7, invoiceYm = invoice)
        val snap = Snapshot(cards = listOf(card), categories = categories)
        val rows = ImportPlanner.plan(st, target, snap, emptyMap(), invert = true)
        assertEquals(listOf(TxType.EXPENSE, TxType.EXPENSE, TxType.INCOME, TxType.INCOME), rows.map { it.type })
        assertEquals(listOf(RowFlag.NONE, RowFlag.NONE, RowFlag.CARD_CREDIT, RowFlag.CARD_CREDIT), rows.map { it.flag })
        assertEquals(catId("Assinaturas"), rows[0].categoryId)
        assertEquals(catId("App de transporte e táxi"), rows[1].categoryId) // a categoria sugerida da 2.0 (RF-AJU-15)
        assertNotEquals(rows[2].key, rows[3].key) // duas linhas iguais continuam sendo duas
        val tx = ImportPlanner.toTx(rows[0], target.copy(invoiceYm = 202611), card, now = 0)
        assertEquals(7L, tx.cardId)
        assertNull(tx.accountId)
        assertEquals(202611, tx.invoiceYm) // a fatura escolhida vale para todas
        // sem fatura escolhida: cada compra vai para a fatura da sua data (15/09 fecha em 03/10, vence em outubro)
        val byDate = ImportPlanner.toTx(rows[0], target.copy(invoiceYm = null), card, now = 0)
        assertEquals(202610, byDate.invoiceYm)
    }

    @Test fun pagamentoDeFaturaNaConta() {
        val csv = "Data;Descrição;Valor\n05/10/2026;PAGAMENTO FATURA CARTAO;-500,00\n06/10/2026;PAGTO FATURA NUBANK;-300,00\n"
        val st = ok(read(csv))
        // o pagamento já registrado no Cryo (fatura do cartão) é reconhecido
        val paid = Tx(id = 60, type = TxType.CARD_PAYMENT, amount = 50000, date = d(5), accountId = 1, cardId = 7, invoiceYm = 202610)
        val snap = Snapshot(accounts = listOf(account), cards = listOf(card), categories = categories, txs = listOf(paid))
        val rows = ImportPlanner.plan(st, ImportTarget(accountId = 1), snap, emptyMap(), invert = false)
        assertEquals(listOf(RowFlag.LOOKS_DUPLICATE, RowFlag.INVOICE_PAYMENT), rows.map { it.flag })
        assertTrue(rows.none { it.selected })
    }

    @Test fun estornoNoCartaoEntraEPagamentoFicaDeFora() {
        val csv = "date,title,amount\n2026-09-15,Netflix,39.90\n2026-09-20,Estorno Netflix,-39.90\n2026-09-25,Pagamento recebido,-500.00\n"
        val st = ok(read(csv))
        val rows = ImportPlanner.plan(st, ImportTarget(cardId = 7, invoiceYm = 202610), Snapshot(cards = listOf(card), categories = categories), emptyMap(), invert = true)
        assertEquals(listOf(TxType.EXPENSE, TxType.INCOME, TxType.INCOME), rows.map { it.type })
        assertEquals(listOf(RowFlag.NONE, RowFlag.NONE, RowFlag.CARD_CREDIT), rows.map { it.flag })
        assertEquals(listOf(true, true, false), rows.map { it.selected })
        assertEquals(catId("Reembolsos"), rows[1].categoryId)
    }

    @Test fun pagamentoDeFaturaViraPagamentoDoCartao() {
        // fecha dia 3, vence dia 10: pagar em 05/10 quita a fatura de outubro; em 02/10 (antes de fechar), a de setembro
        assertEquals(202610, ImportPlanner.paidInvoice(card, d(5)))
        assertEquals(202609, ImportPlanner.paidInvoice(card, d(2)))
        // fecha dia 25 e vence dia 5 do mês seguinte: pagar em 03/11 quita a que vence em novembro
        val late = card.copy(closingDay = 25, dueDay = 5)
        assertEquals(202611, ImportPlanner.paidInvoice(late, d(3, 11)))

        val conta = ok(read("Data;Descrição;Valor\n05/10/2026;PAGAMENTO FATURA CARTAO;-500,00\n"))
        val row = ImportPlanner.plan(conta, ImportTarget(accountId = 1), Snapshot(accounts = listOf(account), cards = listOf(card), categories = categories), emptyMap(), false)
            .single().copy(pairedId = 7, selected = true)
        val tx = ImportPlanner.toTx(row, ImportTarget(accountId = 1), null, now = 0, cards = mapOf(7L to card))
        assertEquals(TxType.CARD_PAYMENT, tx.type)
        assertEquals(1L, tx.accountId)
        assertEquals(7L, tx.cardId)
        assertEquals(202610, tx.invoiceYm)
        assertNull(tx.categoryId)

        val fatura = ok(read("date,title,amount\n2026-10-05,Pagamento recebido,-500.00\n"))
        val credit = ImportPlanner.plan(fatura, ImportTarget(cardId = 7, invoiceYm = 202611), Snapshot(cards = listOf(card), categories = categories), emptyMap(), invert = true)
            .single().copy(pairedId = 1)
        val pay = ImportPlanner.toTx(credit, ImportTarget(cardId = 7, invoiceYm = 202611), card, now = 0)
        assertEquals(TxType.CARD_PAYMENT, pay.type)
        assertEquals(1L, pay.accountId)
        assertEquals(202610, pay.invoiceYm) // o pagamento é da fatura que fechou antes dele, não da fatura do arquivo
        // sem dizer de onde saiu, continua sendo só um crédito no cartão
        assertEquals(TxType.INCOME, ImportPlanner.toTx(credit.copy(pairedId = null), ImportTarget(cardId = 7, invoiceYm = 202611), card, now = 0).type)
    }

    @Test fun relatorioAnonimoNaoMostraNadaDaPessoa() {
        assertEquals("PIX ENVIADO XXXX XXXXX 99/99/9999 -9.999,99", ImportReport.anonymize("PIX ENVIADO JOAO SILVA 01/10/2026 -1.234,56"))
        assertEquals("Saldo anterior", ImportReport.anonymize("Saldo anterior"))
        assertEquals("arquivo.ofx", ImportReport.anonymousName("Extrato Joao Silva 2026.ofx"))
        assertEquals("arquivo", ImportReport.anonymousName("extrato"))

        val st = Statement(
            StatementFormat.OFX,
            listOf(StatementLine(d(1), "PADARIA DO JOAO", -1250, "ABC123", "<MEMO>PADARIA DO JOAO")),
            listOf(io.github.h3yk0.cryo.importer.SkippedLine("SALDO ANTERIOR 1.000,00", "linha de saldo ou total")),
            accountHint = "Banco 260 · conta 1234-5", balance = 100000, notes = listOf("Formato OFX (SGML)"),
        )
        val r = ImportReport("joao-silva.ofx", 2048, java.time.LocalDateTime.of(2026, 10, 3, 10, 0), st, imported = 1)
        val anon = r.text(anonymous = true, appVersion = "1.3")
        listOf("JOAO", "joao", "1234-5", "12,50", "ABC123", "1.000,00").forEach { assertFalse("vazou: $it", anon.contains(it)) }
        assertTrue(anon.contains("arquivo.ofx"))
        assertTrue(anon.contains("− R$ 99,99 · XXXXXXX DO XXXX · id XXX999"))
        assertTrue(anon.contains("linha de saldo ou total: SALDO ANTERIOR 9.999,99"))
        assertTrue(anon.contains("Formato OFX (SGML)"))
        val full = r.text(anonymous = false, appVersion = "1.3")
        assertTrue(full.contains("PADARIA DO JOAO"))
        assertTrue(full.contains("joao-silva.ofx"))
        assertTrue(full.contains("Importadas depois da conferência: 1"))
    }

    /**
     * RF-DEV-06 (LA5 da 1.9, ERR-084): quando a leitura falha, pede as colunas ou não acha movimentações, o relatório leva o
     * começo do arquivo (antes, só o motivo). Na versão anônima, letras e números trocados: nada da pessoa sai dali.
     */
    @Test fun relatorioLevaOComecoDoArquivo() {
        val at = java.time.LocalDateTime.of(2026, 10, 3, 9, 0)
        val csv = "Banco Exemplo\nDia;Histórico;Entrou;Saiu\n01/10/2026;PIX DA MARIA SOUZA;;12,50\n02/10/2026;SALARIO;3.000,00;\n"
        val p = StatementReader.preview(csv.toByteArray(), null) { _, _ -> error("não é PDF") }!!
        assertEquals(StatementFormat.CSV, p.format)
        assertEquals("UTF-8", p.encoding)
        assertEquals(4, p.totalLines)
        assertEquals("01/10/2026;PIX DA MARIA SOUZA;;12,50", p.lines[2])
        val r = ImportReport.of("extrato maria.csv", csv.length.toLong(), at, null, "O Cryo pediu para escolher as colunas", p)
        val full = r.text(anonymous = false, appVersion = "1.9")
        assertTrue(full.contains(Res.s(R.string.report_comeco_arquivo, 4, 4)))
        assertTrue(full.contains("3 | 01/10/2026;PIX DA MARIA SOUZA;;12,50"))
        assertTrue(full.contains(Res.s(R.string.report_formato, "CSV")))
        val anon = r.text(anonymous = true, appVersion = "1.9")
        listOf("MARIA", "SOUZA", "Exemplo", "12,50", "3.000", "maria").forEach { assertFalse("vazou: $it", anon.contains(it)) }
        assertTrue(anon.contains("3 | 99/99/9999;PIX DA XXXXX XXXXX;;99,99"))
        assertTrue(anon.contains("2 | Dia;Histórico;"))

        // O CSV só com o nome das colunas: as colunas aparecem, e os nomes comuns continuam na versão anônima.
        val header = StatementReader.preview("Data,Valor,Identificador,Descrição\n".toByteArray(), null) { _, _ -> error("x") }!!
        assertEquals(listOf("Data", "Valor", "Identificador", "Descrição"), header.columns)
        assertTrue(
            ImportReport.of("a.csv", 35, at, null, "vazio", header).text(true, "1.9")
                .contains(Res.s(R.string.report_colunas, "Data | Valor | Identificador | Descrição")),
        )

        // O PDF: o texto das páginas, linha a linha; sem texto (foto) ou com senha, um começo vazio, sem erro.
        val pdf = "%PDF-1.7".toByteArray()
        val pp = StatementReader.preview(pdf, null) { _, _ -> listOf("Extrato da conta\n\n01 OUT 2026 PIX RECEBIDO JOAO 50,00") }!!
        assertEquals(listOf("Extrato da conta", "01 OUT 2026 PIX RECEBIDO JOAO 50,00"), pp.lines)
        assertTrue(ImportReport.of("a.pdf", 8, at, null, "x", pp).text(true, "1.9").contains("2 | 99 OUT 9999 PIX RECEBIDO XXXX 99,99"))
        assertTrue(StatementReader.preview(pdf, null) { _, _ -> listOf("   ") }!!.lines.isEmpty())
        val locked = StatementReader.preview(pdf, null) { _, _ -> throw PdfText.PasswordNeeded() }!!
        assertTrue(locked.lines.isEmpty())
        assertTrue(ImportReport.of("a.pdf", 8, at, null, "x", locked).text(false, "1.9").contains(Res.s(R.string.report_comeco_vazio)))

        // O OFX numa linha só: uma etiqueta por linha; as etiquetas continuam na versão anônima, o conteúdo não.
        val ofx = "OFXHEADER:100\n<OFX><BANKMSGSRSV1><STMTTRNRS><STMTRS><BANKTRANLIST><STMTTRN><TRNTYPE>DEBIT<TRNAMT>-12.50" +
            "<MEMO>PIX MARIA</STMTTRN></BANKTRANLIST></STMTRS></STMTTRNRS></BANKMSGSRSV1></OFX>"
        val po = StatementReader.preview(ofx.toByteArray(), null) { _, _ -> error("x") }!!
        assertEquals(StatementFormat.OFX, po.format)
        assertTrue(po.lines.containsAll(listOf("<STMTTRN>", "<TRNAMT>-12.50", "<MEMO>PIX MARIA")))
        val anonOfx = ImportReport.of("a.ofx", 1, at, null, "x", po).text(true, "1.9")
        assertTrue(anonOfx.contains("<TRNAMT>-99.99"))
        assertTrue(anonOfx.contains("<MEMO>PIX XXXXX"))
        assertFalse(anonOfx.contains("MARIA"))

        // A planilha: as células de cada linha, e as colunas.
        val px = StatementReader.preview(Xlsx.write(listOf(listOf("Data", "Histórico", "Valor"), listOf(d(1), "PADARIA", -12.5))), null) { _, _ -> emptyList() }!!
        assertEquals(StatementFormat.XLSX, px.format)
        assertEquals(listOf("Data", "Histórico", "Valor"), px.columns)
        assertEquals("Data | Histórico | Valor", px.lines[0])
        assertEquals(2, px.totalLines)

        // Um arquivo grande: só o começo fica guardado, e o relatório diz quantas linhas faltaram.
        val big = (1..500).joinToString("\n") { "linha $it;texto" }
        val pb = StatementReader.preview(big.toByteArray(), null) { _, _ -> error("x") }!!
        assertEquals(500, pb.totalLines)
        assertEquals(io.github.h3yk0.cryo.importer.FilePreview.MAX_LINES, pb.lines.size)
        assertTrue(ImportReport.of("a.csv", 1, at, null, "x", pb).text(false, "1.9").contains(Res.s(R.string.report_mais, 440)))
        // Nada a mostrar de um arquivo vazio.
        assertNull(StatementReader.preview(ByteArray(0), null) { _, _ -> error("x") })
    }

    @Test fun arquivosDeExemploSaoLidosDoJeitoCerto() {
        val ofx = ok(StatementReader.read(SampleFiles.ofx(today).bytes, today, false) { _, _ -> emptyList() })
        assertEquals(13, ofx.lines.size)
        assertFalse(ofx.isCard)
        assertEquals(123456L + ofx.lines.sumOf { it.amount }, ofx.balance)
        assertEquals("Padaria Pão de Ouro", ofx.lines[2].description) // Windows-1252 com acento
        assertEquals(13, ok(StatementReader.read(SampleFiles.csvAccount(today).bytes, today, false) { _, _ -> emptyList() }).lines.size)
        val card = ok(StatementReader.read(SampleFiles.csvCard(today).bytes, today, false) { _, _ -> emptyList() })
        assertEquals(8, card.lines.size)
        assertTrue(card.isCard)
        val xlsx = ok(StatementReader.read(SampleFiles.xlsx(today).bytes, today, false) { _, _ -> emptyList() })
        assertEquals(ofx.lines.map { it.amount }, xlsx.lines.map { it.amount })
        assertEquals(ofx.lines.map { it.date }, xlsx.lines.map { it.date })
        assertEquals(2, xlsx.skipped.count { it.reason.contains("saldo") })
        val json = ok(StatementReader.read(SampleFiles.json(today).bytes, today, allowJson = true) { _, _ -> emptyList() })
        assertEquals(ofx.lines.map { it.amount }, json.lines.map { it.amount })
        val pdf = PdfStatement.parse(listOf(SampleFiles.pdfLines(today).joinToString("\n")), today)
        assertEquals(ofx.lines.map { it.amount }, pdf.lines.map { it.amount })
        assertEquals(ofx.lines.map { it.date }, pdf.lines.map { it.date })
    }

    @Test fun chaveDaImportacaoEDeCadaContaOuCartao() {
        val csv = "Data;Descrição;Valor;Identificador\n01/10/2026;TARIFA;-10,00;000000\n02/10/2026;TARIFA;-10,00;000000\n"
        val st = ok(read(csv))
        val rows = ImportPlanner.plan(st, ImportTarget(accountId = 1), Snapshot(categories = categories), emptyMap(), false)
        // o banco repetiu o identificador: as duas linhas continuam sendo duas
        assertEquals(listOf("a1|csv.id:000000", "a1|csv.id:000000#1"), rows.map { it.key })
        // o mesmo identificador em outra conta não é "já importada"
        val other = Tx(id = 70, type = TxType.EXPENSE, amount = 99900, date = d(20, 8), description = "Outra coisa", accountId = 2, importKey = "a2|csv.id:000000")
        val again = ImportPlanner.plan(st, ImportTarget(accountId = 1), Snapshot(categories = categories, txs = listOf(other)), emptyMap(), false)
        assertEquals(listOf(RowFlag.NONE, RowFlag.NONE), again.map { it.flag })
        // na mesma conta, sim (as duas, cada uma pela sua chave)
        val mine = rows.mapIndexed { i, r -> ImportPlanner.toTx(r, ImportTarget(accountId = 1), null, now = 0).copy(id = 80L + i) }
        val third = ImportPlanner.plan(st, ImportTarget(accountId = 1), Snapshot(categories = categories, txs = mine), emptyMap(), false)
        assertEquals(listOf(RowFlag.IMPORTED_BEFORE, RowFlag.IMPORTED_BEFORE), third.map { it.flag })
    }

    @Test fun pagamentoImportadoPelaFaturaNaoEntraDeNovoPeloExtratoDaConta() {
        // pela fatura do cartão, "Pagamento recebido" virou pagamento saindo da conta 1
        val fatura = ok(read("date,title,amount\n2026-10-05,Pagamento recebido,-500.00\n"))
        val credit = ImportPlanner.plan(fatura, ImportTarget(cardId = 7, invoiceYm = 202611), Snapshot(cards = listOf(card), categories = categories), emptyMap(), invert = true)
            .single().copy(pairedId = 1)
        val paid = ImportPlanner.toTx(credit, ImportTarget(cardId = 7, invoiceYm = 202611), card, now = 0).copy(id = 90)
        // depois, o extrato da conta traz o mesmo pagamento (um dia depois): parece repetido
        val conta = ok(read("Data;Descrição;Valor\n06/10/2026;PAGAMENTO FATURA CARTAO;-500,00\n"))
        val row = ImportPlanner.plan(conta, ImportTarget(accountId = 1), Snapshot(accounts = listOf(account), cards = listOf(card), categories = categories, txs = listOf(paid)), emptyMap(), false).single()
        assertEquals(RowFlag.LOOKS_DUPLICATE, row.flag)
        assertEquals(90L, row.match?.id)
        assertFalse(row.selected)
    }

    @Test fun mesmoPeriodoEmOutroFormatoPareceRepetidoMasOCafezinhoDeTodoDiaNao() {
        val ofx = ok(read(ofxSgml, charset = Charsets.ISO_8859_1))
        val target = ImportTarget(accountId = 1)
        val first = ImportPlanner.plan(ofx, target, Snapshot(categories = categories), emptyMap(), false)
        val saved = first.mapIndexed { i, r -> ImportPlanner.toTx(r, target, null, now = 0).copy(id = 100L + i) }
        // o mesmo extrato, agora em CSV (sem identificador): cada linha parece repetida
        val csv = ofx.lines.joinToString("\n", prefix = "Data;Descrição;Valor\n") {
            "${it.date.dayOfMonth.toString().padStart(2, '0')}/${it.date.monthValue.toString().padStart(2, '0')}/${it.date.year};${it.description};${io.github.h3yk0.cryo.domain.Money.format(it.amount, symbol = false)}"
        }
        val fromCsv = ok(read(csv))
        val rows = ImportPlanner.plan(fromCsv, target, Snapshot(categories = categories, txs = saved), emptyMap(), false)
        assertTrue(rows.all { it.flag == RowFlag.LOOKS_DUPLICATE })
        // OFX do dia seguinte, com um café igual ao de ontem: identificadores diferentes, então é outro café
        val cafe = { day: Int, id: String -> "<STMTTRN><TRNTYPE>DEBIT<DTPOSTED>202610${day.toString().padStart(2, '0')}<TRNAMT>-5.00<FITID>$id<MEMO>CAFE DA ESQUINA</STMTTRN>" }
        val day1 = ok(read("OFXHEADER:100\n<OFX><BANKMSGSRSV1><STMTTRNRS><STMTRS><BANKTRANLIST>${cafe(1, "C1")}</BANKTRANLIST></STMTRS></STMTTRNRS></BANKMSGSRSV1></OFX>"))
        val day2 = ok(read("OFXHEADER:100\n<OFX><BANKMSGSRSV1><STMTTRNRS><STMTRS><BANKTRANLIST>${cafe(2, "C2")}</BANKTRANLIST></STMTRS></STMTTRNRS></BANKMSGSRSV1></OFX>"))
        val cafe1 = ImportPlanner.toTx(ImportPlanner.plan(day1, target, Snapshot(categories = categories), emptyMap(), false).single(), target, null, now = 0).copy(id = 200)
        assertEquals(RowFlag.NONE, ImportPlanner.plan(day2, target, Snapshot(categories = categories, txs = listOf(cafe1)), emptyMap(), false).single().flag)
    }

    @Test fun datasSemAnoNaViradaDoAno() {
        val jan = LocalDate.of(2027, 1, 5)
        // fatura de janeiro com compras de dezembro: o ano vem do vencimento e dezembro é do ano anterior
        val pdf = PdfStatement.parse(listOf("Fatura do cartão - vencimento 10/01/2027\nPagamento mínimo 50,00\n05/12 LOJA CENTRO 100,00\n03/01 PADARIA 20,00"), jan)
        assertEquals(listOf(LocalDate.of(2026, 12, 5), LocalDate.of(2027, 1, 3)), pdf.lines.map { it.date })
        // CSV sem ano nenhum, importado no começo de janeiro
        val st = ok(StatementReader.read("Data;Descrição;Valor\n28/12;MERCADO;-50,00\n02/01;FARMACIA;-30,00\n".toByteArray(), jan, false) { _, _ -> emptyList() })
        assertEquals(listOf(LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 2)), st.lines.map { it.date })
        assertEquals(LocalDate.of(2026, 12, 28), Values.date("28/12", jan))
        assertEquals(LocalDate.of(2027, 1, 20), Values.date("20/01", jan)) // pouco depois da referência: mesmo ano
    }

    @Test fun linhaDeResumoNaoViraCabecalho() {
        val csv = "Data: 03/10/2026;Créditos: R\$ 5.230,00;Débitos: R\$ 4.100,00\n" +
            "Data;Descrição;Valor\n01/10/2026;PIX RECEBIDO ANA;50,00\n02/10/2026;PADARIA;-12,50\n"
        val st = ok(read(csv))
        assertEquals(listOf(5000L, -1250L), st.lines.map { it.amount })
        assertEquals(listOf("PIX Recebido Ana", "Padaria"), st.lines.map { it.description })
        val anon = ImportReport.of("Extrato Maria.Souza", 100, java.time.LocalDateTime.of(2026, 10, 3, 9, 0), st, null).text(true, "1.3")
        assertFalse(anon.contains("Souza"))
        assertFalse(anon.contains("5.230"))
        assertTrue(anon.contains("arquivo"))
    }

    @Test fun notasDoRelatorioAnonimoNaoMostramOQueVeioDoArquivo() {
        val st = Statement(StatementFormat.CSV, emptyList(), notes = listOf("Descrição: \"Pagamentos da Maria\"", "Datas sem ano: ano tirado de \"05/10/2026\""))
        val anon = ImportReport.of("a.csv", 1, java.time.LocalDateTime.of(2026, 10, 3, 9, 0), st, null).text(true, "1.3")
        assertTrue(anon.contains("Descrição: \"Pagamentos da Xxxxx\""))
        assertTrue(anon.contains("\"99/99/9999\""))
    }

    @Test fun pdfDeContaSemSinaisNaoConfundeFaturaNemCompraNoCredito() {
        val text = """
            Extrato do período
            01/10/2026 PIX RECEBIDO ANA 50,00
            02/10/2026 PAGAMENTO DE FATURA CARTAO 1.250,00
            03/10/2026 COMPRA CREDITO LOJA 100,00
            04/10/2026 PAGAMENTO RECEBIDO 10,00
        """.trimIndent()
        val st = PdfStatement.parse(listOf(text), today)
        assertEquals(listOf(5000L, -125000L, -10000L, 1000L), st.lines.map { it.amount })
        assertFalse(st.isCard)
    }

    @Test fun pdfQueMarcaSoAsEntradasTrataOResto() {
        // Banco que põe "+" (ou "C") só nas entradas: o que vem sem sinal é saída, mesmo sem palavra de compra.
        val plus = """
            Extrato de conta - Outubro de 2026
            01/10 SALARIO EMPRESA X +3.000,00
            02/10 PADARIA PAO 12,50
            03/10 TED JOAO +200,00
            04/10 MERCADO BOM 80,00
        """.trimIndent()
        val st = PdfStatement.parse(listOf(plus), today)
        assertEquals(listOf(300000L, -1250L, 20000L, -8000L), st.lines.map { it.amount })
        assertTrue(st.notes.contains("Só as entradas têm sinal no PDF (o resto é saída)"))

        val credit = "Extrato de conta\n01/10/2026 SALARIO EMPRESA X 3.000,00 C\n02/10/2026 PADARIA PAO 12,50"
        assertEquals(listOf(300000L, -1250L), PdfStatement.parse(listOf(credit), today).lines.map { it.amount })

        // Com saídas marcadas no mesmo PDF, continua valendo a regra de antes: sem sinal é entrada.
        val both = "Extrato de conta\n01/10/2026 PIX ENVIADO MARIA -150,00\n02/10/2026 TED JOAO +200,00\n03/10/2026 REEMBOLSO LOJA 30,00"
        assertEquals(listOf(-15000L, 20000L, 3000L), PdfStatement.parse(listOf(both), today).lines.map { it.amount })
    }

    @Test fun xlsQueNaVerdadeEPaginaComTabela() {
        val html = """
            <html><head><meta charset="utf-8"><style>td { font-size: 10px }</style></head><body>
            <table>
              <tr><td colspan="4">Banco Exemplo - Extrato</td></tr>
              <tr><th>Data</th><th>Hist&oacute;rico</th><th>Valor</th><th>Saldo</th></tr>
              <tr><td>01/10/2026</td><td>PIX RECEBIDO&nbsp;ANA</td><td>50,00</td><td>1.050,00</td></tr>
              <tr><td>02/10/2026</td><td>COMPRA <b>PADARIA</b></td><td>-12,50</td><td>1.037,50</td>
              <tr><td>02/10/2026</td><td>SALDO DO DIA</td><td></td><td>1.037,50</td></tr>
            </table></body></html>
        """.trimIndent()
        val st = ok(read(html))
        assertEquals(StatementFormat.HTML, st.format)
        assertEquals(listOf(5000L, -1250L), st.lines.map { it.amount })
        assertEquals(listOf("PIX Recebido Ana", "Compra Padaria"), st.lines.map { it.description })
    }

    @Test fun extratoDeExemploEReconhecido() {
        assertTrue(SampleFiles.isSample(ok(StatementReader.read(SampleFiles.ofx(today).bytes, today, false) { _, _ -> emptyList() })))
        assertTrue(SampleFiles.isSample(ok(StatementReader.read(SampleFiles.csvCard(today).bytes, today, false) { _, _ -> emptyList() })))
        assertTrue(SampleFiles.isSample(ok(StatementReader.read(SampleFiles.xlsx(today).bytes, today, false) { _, _ -> emptyList() })))
        assertFalse(SampleFiles.isSample(ok(read(ofxSgml, charset = Charsets.ISO_8859_1))))
    }

    @Test fun copiaDoModoDeTesteFicaMarcada() {
        val snap = Snapshot(accounts = listOf(account), categories = categories)
        assertTrue(io.github.h3yk0.cryo.data.Backup.import(io.github.h3yk0.cryo.data.Backup.export(snap, exportedAt = 1, testMode = true)).testMode)
        assertFalse(io.github.h3yk0.cryo.data.Backup.import(io.github.h3yk0.cryo.data.Backup.export(snap, exportedAt = 1)).testMode)
    }

    @Test fun categoriaAprendidaComVoce() {
        val st = ok(read("Data;Descrição;Valor\n01/10/2026;LOJA DO ZE;-40,00\n"))
        val learned = mapOf("loja" to catId("Pets"))
        val rows = ImportPlanner.plan(st, ImportTarget(accountId = 1), Snapshot(categories = categories), learned, invert = false)
        assertEquals(catId("Pets"), rows.single().categoryId)
        assertEquals(catId("Compras"), ImportPlanner.plan(st, ImportTarget(accountId = 1), Snapshot(categories = categories), emptyMap(), false).single().categoryId)
        val other = ok(read("Data;Descrição;Valor\n01/10/2026;ABC XYZ 123;-40,00\n"))
        val unknown = ImportPlanner.plan(other, ImportTarget(accountId = 1), Snapshot(categories = categories), emptyMap(), invert = false)
        assertEquals(catId("Outros gastos"), unknown.single().categoryId)
    }

    /* --------------------------- revisão final (antes do APK de teste) --------------------------- */

    @Test fun pdfComSaldoNegativoNaColunaAoLado() {
        // Conta no cheque especial: o "-" do saldo (coluna ao lado) não é do valor da movimentação.
        val text = """
            Extrato de conta - Outubro de 2026
            Data Histórico Valor Saldo
            01/10 SALDO ANTERIOR -1.200,00
            05/10 PIX RECEBIDO ANA 50,00 -1.150,00
            06/10 PADARIA -12,50 -1.162,50
            07/10 TARIFA PACOTE 9,90- -1.172,40
        """.trimIndent()
        val st = PdfStatement.parse(listOf(text), today)
        assertEquals(listOf(5000L, -1250L, -990L), st.lines.map { it.amount })
    }

    @Test fun pdfSemSinaisComSaldoNegativoContinuaPelasPalavras() {
        // Só o saldo anterior e o total têm sinal: as movimentações continuam sem sinal, decididas pelas palavras.
        val text = """
            Extrato do período
            01/10/2026 SALDO ANTERIOR -350,00
            02/10/2026 PAGAMENTO DE FATURA CARTAO 1.250,00
            03/10/2026 COMPRA CREDITO LOJA 100,00
            04/10/2026 PIX RECEBIDO ANA 50,00
            Total de saídas -1.350,00
        """.trimIndent()
        val st = PdfStatement.parse(listOf(text), today)
        assertEquals(listOf(-125000L, -10000L, 5000L), st.lines.map { it.amount })
        assertTrue(st.notes.contains("Sem sinais no PDF: entradas e saídas pelas palavras"))
    }

    @Test fun faturaComValorEmDolarNomeDoTitularEParcelaEmColunas() {
        // Fatura no jeito do C6: valor em dólar antes do valor em reais, nome de quem tem o cartão e a parcela à parte.
        val csv = "Data de Compra;Nome no Cartão;Final do Cartão;Categoria;Descrição;Parcela;Valor (em US$);Cotação (em R$);Valor (em R$)\n" +
            "15/08/2026;MARIA S SOUZA;1234;Departamento;LOJA X;2/3;0;0;100,00\n" +
            "20/09/2026;MARIA S SOUZA;1234;Restaurante;PADARIA;Única;0;0;12,50\n" +
            "21/09/2026;MARIA S SOUZA;1234;Serviços;NETFLIX.COM;Única;7,99;5,60;44,74\n"
        val st = ok(read(csv))
        assertEquals(listOf(10000L, 1250L, 4474L), st.lines.map { it.amount })
        assertEquals(listOf("Loja X - Parcela 2/3", "Padaria", "Netflix.com"), st.lines.map { it.description })
    }

    @Test fun mesmaLinhaEmOutraFaturaEOutraParcela() {
        // Banco que repete a data, a descrição e o valor da compra original em cada parcela (sem o número da parcela).
        val st = ok(read("date,title,amount\n2026-08-15,Loja X,100.00\n"))
        val snap = Snapshot(cards = listOf(card), categories = categories)
        val oct = ImportTarget(cardId = 7, invoiceYm = 202610)
        val first = ImportPlanner.plan(st, oct, snap, emptyMap(), invert = true).single()
        val withSaved = snap.copy(txs = listOf(ImportPlanner.toTx(first, oct, card, now = 0).copy(id = 300)))
        // A mesma fatura de novo: já importada.
        assertEquals(RowFlag.IMPORTED_BEFORE, ImportPlanner.plan(st, oct, withSaved, emptyMap(), invert = true).single().flag)
        // A fatura de novembro com a linha igual: é a parcela seguinte, e entra marcada.
        val nov = ImportPlanner.plan(st, oct.copy(invoiceYm = 202611), withSaved, emptyMap(), invert = true).single()
        assertEquals(RowFlag.NONE, nov.flag)
        assertTrue(nov.selected)
    }

    @Test fun pdfEDepoisPlanilhaDoMesmoPeriodoPareceRepetido() {
        val target = ImportTarget(accountId = 1)
        val pdf = PdfStatement.parse(listOf("Extrato de conta\n05/10/2026 PIX ENVIADO MARIA -150,00\n06/10/2026 PADARIA PAO -12,50"), today)
        val saved = ImportPlanner.plan(pdf, target, Snapshot(categories = categories), emptyMap(), false)
            .mapIndexed { i, r -> ImportPlanner.toTx(r, target, null, now = 0).copy(id = 400L + i) }
        // O mesmo período em CSV, com as descrições escritas de outro jeito: não entra de novo sem aviso.
        val csv = ok(read("Data;Lançamento;Detalhes;Valor\n05/10/2026;Pix enviado;Maria;-150,00\n06/10/2026;Compra no débito;Padaria Pão;-12,50\n"))
        val rows = ImportPlanner.plan(csv, target, Snapshot(categories = categories, txs = saved), emptyMap(), false)
        assertEquals(listOf(RowFlag.LOOKS_DUPLICATE, RowFlag.LOOKS_DUPLICATE), rows.map { it.flag })
        assertEquals(listOf(400L, 401L), rows.map { it.match?.id })
    }

    @Test fun faturaDeVerdadeComOsMesmosLugaresDosExemplosNaoEExemplo() {
        // Um mês de pouco uso, só com lugares que também aparecem nos exemplos, mas com os valores de verdade.
        val csv = "date,title,amount\n2026-09-02,Spotify,21.90\n2026-09-05,Netflix.Com,55.90\n2026-09-08,iFood,38.40\n" +
            "2026-09-10,Uber *Trip,17.35\n2026-09-12,Uber *Trip,22.10\n2026-09-25,Pagamento recebido,-900.00\n"
        assertFalse(SampleFiles.isSample(ok(read(csv))))
    }

    @Test fun ofxPulaLinhasDeSaldoEValorZero() {
        val trn = { type: String, amt: String, id: String, memo: String ->
            "<STMTTRN><TRNTYPE>$type<DTPOSTED>20261001<TRNAMT>$amt<FITID>$id<MEMO>$memo</STMTTRN>"
        }
        val ofx = "OFXHEADER:100\n<OFX><BANKMSGSRSV1><STMTTRNRS><STMTRS><BANKTRANLIST>" +
            trn("OTHER", "0.00", "S0", "SALDO ANTERIOR") + trn("DEBIT", "-12.50", "P1", "PADARIA") + trn("OTHER", "1500.00", "S1", "S A L D O") +
            "</BANKTRANLIST></STMTRS></STMTTRNRS></BANKMSGSRSV1></OFX>"
        val st = ok(read(ofx))
        assertEquals(listOf(-1250L), st.lines.map { it.amount })
        assertEquals(2, st.skipped.size)
    }

    /* ------------------- repetidas: a mesma fatura e o pareamento (auditoria da 1.6, ERR-062) ------------------- */

    private fun cardPlan(lines: List<StatementLine>, txs: List<Tx>, invoiceYm: Int? = 202612) = ImportPlanner.plan(
        Statement(StatementFormat.CSV, lines, isCard = true), ImportTarget(cardId = 7, invoiceYm = invoiceYm),
        Snapshot(accounts = listOf(account), cards = listOf(card), categories = categories, txs = txs), emptyMap(), invert = true,
    )

    /** ERR-062: a mesma fatura sozinha não faz duas compras de mesmo valor virarem uma; ela só vale para a parcela. */
    @Test fun mesmaFaturaSoValeParaParcela() {
        val farmacia = Tx(id = 50, type = TxType.EXPENSE, amount = 8000, date = d(5, 11), description = "Farmácia", cardId = 7, invoiceYm = 202612)
        // O restaurante 14 dias depois, mesmo valor, mesma fatura: é outra compra (antes saía desmarcada como repetida).
        val other = cardPlan(listOf(StatementLine(d(19, 11), "RESTAURANTE SABOR", 8000)), listOf(farmacia)).single()
        assertEquals(RowFlag.NONE, other.flag)
        assertTrue(other.selected)
        // Lançada à mão 5 dias antes do banco, e não é parcela: também é nova.
        assertEquals(RowFlag.NONE, cardPlan(listOf(StatementLine(d(10, 11), "AMAZON US", 8000)), listOf(farmacia)).single().flag)
        // Até 3 dias continua parecida (a regra de sempre).
        assertEquals(RowFlag.LOOKS_DUPLICATE, cardPlan(listOf(StatementLine(d(7, 11), "PADARIA", 8000)), listOf(farmacia)).single().flag)
        // A parcela 2/3 do Cryo, com o banco mostrando a data da compra (20/10): é a mesma, e a parecida é a 2/3 (a desta
        // fatura), não a 1/3 (que tem a mesma data da linha, mas é de outra fatura).
        val tv1 = Tx(id = 60, type = TxType.EXPENSE, amount = 10000, date = d(20, 10), description = "TV", cardId = 7, invoiceYm = 202611, installmentGroup = "g", installmentNumber = 1, installmentTotal = 3)
        val tv2 = tv1.copy(id = 61, date = d(20, 11), invoiceYm = 202612, installmentNumber = 2)
        val parcel = cardPlan(listOf(StatementLine(d(20, 10), "LOJA TV - Parcela 2/3", 10000)), listOf(tv1, tv2)).single()
        assertEquals(RowFlag.LOOKS_DUPLICATE, parcel.flag)
        assertEquals(61L, parcel.match?.id)
    }

    /** ERR-062: cada linha fica com a parecida de data mais perto, e não com a primeira que aparece no arquivo. */
    @Test fun cadaLinhaFicaComAParecidaDeDataMaisPerto() {
        // A fatura tem as duas compras de R$ 80; à mão, só o restaurante (19/11).
        val rest = Tx(id = 51, type = TxType.EXPENSE, amount = 8000, date = d(19, 11), description = "Restaurante", cardId = 7, invoiceYm = 202612)
        val rows = cardPlan(listOf(StatementLine(d(5, 11), "FARMACIA", 8000), StatementLine(d(19, 11), "RESTAURANTE", 8000)), listOf(rest))
        assertEquals(listOf(RowFlag.NONE, RowFlag.LOOKS_DUPLICATE), rows.map { it.flag })
        assertEquals(51L, rows[1].match?.id)
        // Na conta, dentro de 3 dias: Uber (10/11) e Padaria (12/11) no extrato; à mão, só a padaria.
        val pad = Tx(id = 52, type = TxType.EXPENSE, amount = 2500, date = d(12, 11), description = "Padaria", accountId = 1)
        val acc = ImportPlanner.plan(
            Statement(StatementFormat.CSV, listOf(StatementLine(d(10, 11), "UBER", -2500), StatementLine(d(12, 11), "PADARIA", -2500))),
            ImportTarget(accountId = 1), Snapshot(accounts = listOf(account), categories = categories, txs = listOf(pad)), emptyMap(), invert = false,
        )
        assertEquals(listOf(RowFlag.NONE, RowFlag.LOOKS_DUPLICATE), acc.map { it.flag })
        assertEquals(listOf(true, false), acc.map { it.selected })
        // Duas à mão e as duas no extrato: cada linha com a sua.
        val farm = rest.copy(id = 53, date = d(5, 11), description = "Farmácia")
        val both = cardPlan(listOf(StatementLine(d(5, 11), "FARMACIA", 8000), StatementLine(d(19, 11), "RESTAURANTE", 8000)), listOf(rest, farm))
        assertEquals(listOf(53L, 51L), both.map { it.match?.id })
    }

    /** Os outros casos do relatório da auditoria: o que já era certo continua certo. */
    @Test fun repetidasNosOutrosCasosDaAuditoria() {
        // Duas compras novas de mesmo valor no mesmo arquivo, nada no Cryo: as duas entram.
        val two = cardPlan(listOf(StatementLine(d(5, 11), "FARMACIA", 8000), StatementLine(d(19, 11), "RESTAURANTE", 8000)), emptyList())
        assertEquals(listOf(RowFlag.NONE, RowFlag.NONE), two.map { it.flag })
        // Estorno (entrada no cartão) do mesmo valor de uma compra: o sinal é outro, não casa.
        val farmacia = Tx(id = 50, type = TxType.EXPENSE, amount = 8000, date = d(5, 11), description = "Farmácia", cardId = 7, invoiceYm = 202612)
        assertEquals(RowFlag.NONE, cardPlan(listOf(StatementLine(d(6, 11), "ESTORNO FARMACIA", -8000)), listOf(farmacia)).single().flag)
        // Outra conta: o gasto à mão é da conta 2, o extrato é da conta 1.
        val other = ImportPlanner.plan(
            Statement(StatementFormat.CSV, listOf(StatementLine(d(5, 11), "FARMACIA", -8000))), ImportTarget(accountId = 1),
            Snapshot(accounts = listOf(account), categories = categories, txs = listOf(farmacia.copy(cardId = null, invoiceYm = null, accountId = 2))), emptyMap(), invert = false,
        )
        assertEquals(RowFlag.NONE, other.single().flag)
        // Arquivos que se sobrepõem (de 01 a 10/11 e depois de 05 a 15/11, mesmo formato): o que já entrou é reconhecido.
        val target = ImportTarget(accountId = 1)
        val first = Statement(StatementFormat.CSV, listOf(StatementLine(d(1, 11), "MERCADO", -9000), StatementLine(d(5, 11), "POSTO", -15000)))
        val saved = ImportPlanner.plan(first, target, Snapshot(accounts = listOf(account), categories = categories), emptyMap(), false)
            .mapIndexed { i, r -> ImportPlanner.toTx(r, target, null, now = 0).copy(id = 700L + i) }
        val second = Statement(StatementFormat.CSV, listOf(StatementLine(d(5, 11), "POSTO", -15000), StatementLine(d(9, 11), "FARMACIA", -4000)))
        val again = ImportPlanner.plan(second, target, Snapshot(accounts = listOf(account), categories = categories, txs = saved), emptyMap(), false)
        assertEquals(listOf(RowFlag.IMPORTED_BEFORE, RowFlag.NONE), again.map { it.flag })
        assertEquals(701L, again[0].match?.id)
    }
}
