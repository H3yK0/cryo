// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.importer.ImportPlanner
import io.github.h3yk0.cryo.importer.ImportRow
import io.github.h3yk0.cryo.importer.ImportTarget
import io.github.h3yk0.cryo.importer.OwnHints
import io.github.h3yk0.cryo.importer.OwnSignal
import io.github.h3yk0.cryo.importer.OwnTransfers
import io.github.h3yk0.cryo.importer.RowFlag
import io.github.h3yk0.cryo.importer.StatementLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

/**
 * RF-IMP-27 (LA15 da 1.9): a transferência entre as contas da pessoa, na importação. Os sinais (o documento e a descrição
 * que ela confirmou, o nome do Perfil, o nome da outra conta), o que não conta como sinal, a linha que entra como
 * transferência e o outro lado que já estava no Cryo. Tudo com dados inventados (nenhum extrato de verdade, PRC-06).
 */
class OwnTransferTest {
    private val nubank = Account(1, "Nubank", color = 0)
    private val itau = Account(2, "Itaú", color = 0)
    private val mercadoPago = Account(3, "Mercado Pago", color = 0)
    private val carteira = Account(4, "Carteira", AccountType.CASH, color = 0)
    private val corrente = Account(5, "Conta corrente", color = 0)
    private val antiga = Account(6, "Inter", color = 0, archived = true)
    private val accounts = listOf(nubank, itau, mercadoPago, carteira, corrente, antiga)
    private val here = ImportTarget(accountId = 1)
    private val day = LocalDate.of(2026, 11, 10)
    private val named = OwnHints(profileName = "Hanry Franco")

    @Before fun strings() = JvmStrings.install()

    private fun row(i: Int, desc: String, amount: Long, flag: RowFlag = RowFlag.NONE, date: LocalDate = day) =
        ImportRow(i, StatementLine(date, desc, amount), if (amount < 0) TxType.EXPENSE else TxType.INCOME, abs(amount), null, "k$i", flag)

    private fun mark(vararg rows: ImportRow, hints: OwnHints = OwnHints(), target: ImportTarget = here, accs: List<Account> = accounts) =
        OwnTransfers.mark(rows.toList(), target, accs, hints)

    private fun one(desc: String, amount: Long = -50000, hints: OwnHints = OwnHints()) = mark(row(0, desc, amount), hints = hints).single()

    /** Os números de documento que o extrato traz: o CPF inteiro ou com parte escondida e o CNPJ, no formato que vira HMAC. */
    @Test fun documentosDoExtrato() {
        assertEquals(listOf("***123456**"), OwnTransfers.documents("Transferência enviada pelo Pix - HANRY - •••.123.456-•• - ITAÚ UNIBANCO"))
        assertEquals(listOf("***456789**"), OwnTransfers.documents("TED 341 ***.456.789-** HANRY"))
        assertEquals(listOf("12345678909"), OwnTransfers.documents("PIX ENVIADO CPF 123.456.789-09"))
        assertEquals(listOf("12345678909"), OwnTransfers.documents("PIX 12345678909"))
        assertEquals(listOf("12345678000190"), OwnTransfers.documents("TED 12.345.678/0001-90 EMPRESA"))
        // Só asteriscos não identificam ninguém; o código comprido da operação e um valor não são documento.
        assertTrue(OwnTransfers.documents("PIX ***.***.***-** ANA").isEmpty())
        assertTrue(OwnTransfers.documents("PIX E1234567890123456789 ANA").isEmpty())
        assertTrue(OwnTransfers.documents("PIX 123456789012345 ANA").isEmpty())
        assertTrue(OwnTransfers.documents("COMPRA 1.234,56 MERCADO").isEmpty())
    }

    /** O documento que a pessoa já confirmou como dela traz a pergunta; o nome da conta no texto diz qual é. */
    @Test fun documentoConfirmadoPergunta() {
        val hints = OwnHints(profileName = "Hanry Franco", isMine = { it == "***123456**" })
        val r = one("Transferência enviada pelo Pix - •••.123.456-•• - ITAÚ UNIBANCO", hints = hints)
        assertTrue(r.asksOwn)
        assertEquals(setOf(OwnSignal.DOCUMENT, OwnSignal.ACCOUNT_NAME), r.own!!.signals)
        assertEquals(2L, r.own!!.accountId)
        assertFalse("só entra como transferência depois do \"Sim\"", r.isOwnTransfer)
        // O documento de outra pessoa: sem pergunta (o nome da conta sozinho, com o Perfil preenchido, não basta).
        assertNull(one("Transferência enviada pelo Pix - •••.999.888-•• - ITAÚ UNIBANCO", hints = hints).own)
    }

    /** O nome do Perfil pelo primeiro e pelo último nome: o banco escreve o nome inteiro, o Perfil pode ter só dois. */
    @Test fun nomeDoPerfilPergunta() {
        val r = one("PIX ENVIADO HANRY DA SILVA FRANCO", hints = named)
        assertEquals(setOf(OwnSignal.PROFILE_NAME), r.own!!.signals)
        assertNull("sem o nome de uma conta, a pessoa escolhe qual", r.own!!.accountId)
        assertTrue(r.asksOwn)
        assertNotNull(one("PIX ENVIADO HANRY DA SILVA FRANCO", hints = OwnHints("Hanry da Silva Franco")).own)
        // Só o primeiro nome no Perfil, sozinho, não basta; outra pessoa com o mesmo sobrenome também não.
        assertNull(one("PIX ENVIADO HANRY DA SILVA FRANCO", hints = OwnHints("Hanry")).own)
        assertNull(one("PIX ENVIADO MARIA FRANCO", hints = named).own)
    }

    /** O primeiro nome do Perfil junto do nome de outra conta dela. */
    @Test fun primeiroNomeComONomeDaContaPergunta() {
        val r = one("PIX RECEBIDO HANRY - MERCADO PAGO IP", amount = 30000, hints = named)
        assertEquals(setOf(OwnSignal.ACCOUNT_NAME, OwnSignal.FIRST_NAME), r.own!!.signals)
        assertEquals(3L, r.own!!.accountId)
        assertEquals(TxType.INCOME, r.type)
        // Com o Perfil preenchido, o nome da conta sozinho não basta (o Mercado Pago também é loja).
        assertNull(one("PIX ENVIADO MERCADO PAGO", hints = named).own)
    }

    /** Com o Perfil sem nome, o nome de outra conta precisa vir com uma palavra de transferência. */
    @Test fun semNomeNoPerfilPrecisaDaPalavraDeTransferencia() {
        val r = one("PIX ENVIADO MERCADOPAGO") // o nome grudado também vale
        assertEquals(setOf(OwnSignal.ACCOUNT_NAME), r.own!!.signals)
        assertEquals(3L, r.own!!.accountId)
        assertEquals(2L, one("TED ITAU UNIBANCO 0341").own!!.accountId)
        // Compra numa loja que tem o nome de uma conta: sem palavra de transferência, sem pergunta.
        assertNull(one("COMPRA MERCADOPAGO*LOJA", amount = -4590).own)
    }

    /** Nome de conta vago, a carteira de dinheiro e a conta arquivada não servem de sinal. */
    @Test fun nomeVagoCarteiraEContaArquivadaNaoContam() {
        assertNull(one("PIX ENVIADO CONTA CORRENTE").own)
        assertNull(one("PIX ENVIADO CARTEIRA").own)
        assertNull(one("TED ENVIADA INTER").own)
    }

    /** Alguns bancos põem o nome do titular em tudo: aí o nome não diz nada. O documento confirmado continua valendo. */
    @Test fun oNomeDoTitularEmTodasAsLinhasNaoConta() {
        val hints = OwnHints(profileName = "Hanry Franco", isMine = { it == "12345678909" })
        val rows = (0 until 10).map { i -> row(i, "COMPRA LOJA $i HANRY FRANCO", -1000L - i) } +
            row(10, "PIX ENVIADO HANRY FRANCO CPF 123.456.789-09", -50000)
        val marked = mark(*rows.toTypedArray(), hints = hints)
        assertTrue(marked.take(10).all { it.own == null })
        assertEquals(setOf(OwnSignal.DOCUMENT), marked[10].own!!.signals)
        // Num extrato curto, o nome em poucas linhas continua sendo sinal.
        val short = mark(row(0, "PIX ENVIADO HANRY FRANCO", -50000), row(1, "PADARIA", -1250), hints = named)
        assertNotNull(short[0].own)
        assertNull(short[1].own)
    }

    /** A resposta vale para a próxima vez: o "Sim" entra sozinho; o "Não" não traz a pergunta de volta. */
    @Test fun aRespostaValeParaAProximaVez() {
        val r = one("PIX ENVIADO 10/11 PARA OUTRA CONTA", hints = OwnHints(alias = { 2L }))
        assertTrue("confirmada antes: entra sozinha, sem perguntar", r.isOwnTransfer)
        assertFalse(r.asksOwn)
        assertEquals(2L, r.ownTo)
        assertTrue(r.own!!.remembered)
        // A conta confirmada foi arquivada: o Cryo volta a olhar os sinais (aqui, nenhum).
        assertNull(one("PIX ENVIADO 10/11 PARA OUTRA CONTA", hints = OwnHints(alias = { 6L })).own)
        // "Não" guardado: nem o nome do Perfil traz a pergunta de volta.
        assertNull(one("PIX ENVIADO HANRY FRANCO", hints = OwnHints("Hanry Franco", alias = { OwnTransfers.NOT_OWN })).own)
    }

    /** Só nas linhas comuns do extrato de uma conta: a fatura do cartão e as linhas com outra marca ficam como estão. */
    @Test fun soNasLinhasComunsDoExtratoDeUmaConta() {
        val line = "PIX ENVIADO HANRY FRANCO"
        assertNull(mark(row(0, line, -50000), hints = named, target = ImportTarget(cardId = 1)).single().own)
        for (flag in listOf(RowFlag.LOOKS_DUPLICATE, RowFlag.IMPORTED_BEFORE, RowFlag.INVOICE_PAYMENT)) {
            assertNull(flag.name, mark(row(0, line, -50000, flag), hints = named).single().own)
        }
        // Só a conta de destino, sem outra conta: não há para onde transferir.
        assertNull(mark(row(0, line, -50000), hints = named, accs = listOf(nubank)).single().own)
    }

    /** A linha confirmada entra como transferência: sai daqui para a outra conta, ou vem dela para cá; sem categoria. */
    @Test fun aLinhaEntraComoTransferencia() {
        val out = ImportPlanner.toTx(row(0, "PIX ENVIADO HANRY FRANCO", -50000).copy(ownTo = 2, categoryId = 9), here, null)
        assertEquals(TxType.TRANSFER, out.type)
        assertEquals(1L, out.accountId)
        assertEquals(2L, out.toAccountId)
        assertNull("transferência não tem categoria", out.categoryId)
        assertEquals(50000L, out.amount)
        assertEquals("k0", out.importKey)
        val inn = ImportPlanner.toTx(row(1, "PIX RECEBIDO HANRY FRANCO", 50000).copy(ownTo = 2), here, null)
        assertEquals(TxType.TRANSFER, inn.type)
        assertEquals(2L, inn.accountId)
        assertEquals(1L, inn.toAccountId)
    }

    /**
     * O outro lado que já estava no Cryo (a pessoa importou antes o extrato da outra conta) vira a transferência: o mesmo
     * dinheiro não conta duas vezes. Só uma entrada ou saída comum, do mesmo valor, até 3 dias.
     */
    @Test fun oOutroLadoQueJaEstavaNoCryoViraATransferencia() {
        val entrada = Tx(id = 7, type = TxType.INCOME, amount = 50000, date = day.plusDays(1), description = "PIX RECEBIDO HANRY", accountId = 2, categoryId = 3, importKey = "a2|ofx.id:9")
        val longe = Tx(id = 8, type = TxType.INCOME, amount = 50000, date = day.plusDays(5), accountId = 2)
        val conta = Tx(id = 9, type = TxType.INCOME, amount = 50000, date = day, accountId = 2, billId = 4, billYm = 202611)
        val outroValor = Tx(id = 10, type = TxType.INCOME, amount = 50001, date = day, accountId = 2)
        val saida = Tx(id = 11, type = TxType.EXPENSE, amount = 50000, date = day, accountId = 2)
        val txs = listOf(longe, conta, outroValor, saida, entrada)
        val paired = OwnTransfers.pairOthers(listOf(row(0, "PIX ENVIADO HANRY", -50000).copy(ownTo = 2)), txs, here).single()
        assertEquals(entrada, paired.ownOther)
        val tx = OwnTransfers.convert(paired, here, entrada)
        assertEquals(TxType.TRANSFER, tx.type)
        assertEquals(1L, tx.accountId)
        assertEquals(2L, tx.toAccountId)
        assertNull(tx.categoryId)
        assertEquals("continua o mesmo lançamento (o desfazer o devolve)", 7L, tx.id)
        assertEquals("a2|ofx.id:9", tx.importKey)
        assertEquals(entrada.date, tx.date)
        // A pessoa desfez a escolha: o outro lado volta a ficar como estava.
        assertNull(OwnTransfers.pairOthers(listOf(paired.copy(ownTo = null)), txs, here).single().ownOther)
        // A entrada daqui casa com a saída de lá.
        val back = OwnTransfers.pairOthers(listOf(row(1, "PIX RECEBIDO HANRY", 50000).copy(ownTo = 2)), txs, here).single()
        assertEquals(saida, back.ownOther)
    }

    /** Cada lançamento serve a uma linha só, escolhida pela data mais perto, nunca pela ordem do arquivo (ERR-062). */
    @Test fun cadaLancamentoServeAUmaLinhaSoPelaDataMaisPerto() {
        val entrada = Tx(id = 1, type = TxType.INCOME, amount = 10000, date = day.plusDays(2), accountId = 2)
        val rows = listOf(
            row(0, "PIX ENVIADO A", -10000, date = day).copy(ownTo = 2),
            row(1, "PIX ENVIADO B", -10000, date = day.plusDays(2)).copy(ownTo = 2),
        )
        val paired = OwnTransfers.pairOthers(rows, listOf(entrada), here)
        assertNull("a primeira do arquivo não leva o lançamento da outra", paired[0].ownOther)
        assertEquals(entrada, paired[1].ownOther)
    }

    /**
     * ERR-092: uma linha desmarcada (que não vai entrar) não reserva o outro lado, mesmo com a data mais perto: senão a
     * marcada entrava como uma transferência nova e o lançamento da outra conta ficava lá, com a entrada em dobro.
     */
    @Test fun linhaDesmarcadaNaoFicaComOOutroLado() {
        val entrada = Tx(id = 1, type = TxType.INCOME, amount = 10000, date = day, accountId = 2)
        val rows = listOf(
            row(0, "PIX ENVIADO A", -10000, date = day).copy(ownTo = 2, selected = false),
            row(1, "PIX ENVIADO B", -10000, date = day.plusDays(2)).copy(ownTo = 2),
        )
        val paired = OwnTransfers.pairOthers(rows, listOf(entrada), here)
        assertNull("a desmarcada não fica com o lançamento", paired[0].ownOther)
        assertEquals(entrada, paired[1].ownOther)
        // Marcada de novo, ela volta a ficar com o lado da data mais perto, e a outra vira uma transferência nova.
        val again = OwnTransfers.pairOthers(paired.map { it.copy(selected = true) }, listOf(entrada), here)
        assertEquals(entrada, again[0].ownOther)
        assertNull(again[1].ownOther)
    }

    /** As palavras de transferência e os nomes das contas nas outras línguas, inclusive nas escritas sem espaço. */
    @Test fun outrasLinguasEEscritas() {
        fun asks(desc: String, name: String): Boolean =
            mark(row(0, desc, -1000), accs = listOf(nubank, Account(10, name, color = 0))).single().own?.accountId == 10L
        assertTrue(asks("UMBUCHUNG AUF SPARKASSE", "Sparkasse"))
        assertTrue(asks("Überweisung an Sparkasse Köln", "Sparkasse Köln"))
        assertTrue(asks("VIR SEPA VERS BOURSORAMA", "Boursorama"))
        assertTrue(asks("UPI/HDFC BANK/123456", "HDFC Bank"))
        assertTrue(asks("Перевод на Тинькофф", "Тинькофф"))
        assertTrue(asks("Переказ на Монобанк", "Монобанк"))
        assertTrue(asks("ट्रांसफ़र एसबीआई", "एसबीआई"))
        assertTrue(asks("振込楽天銀行", "楽天銀行"))
        assertTrue(asks("转账招商银行", "招商银行"))
        assertTrue(asks("이체 카카오뱅크", "카카오뱅크"))
        // Sem palavra de transferência, o nome da conta sozinho não basta.
        assertFalse(asks("COMPRA SPARKASSE AUTOMAT", "Sparkasse"))
        assertFalse(asks("楽天銀行ATM手数料", "楽天銀行"))
    }
}
