// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.importer

import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.MatchLevel
import io.github.h3yk0.cryo.domain.normalized
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** RF-IMP-27: por que o Cryo acha que a linha vai para (ou vem de) outra conta da pessoa. */
enum class OwnSignal {
    /** A pessoa já confirmou esta descrição (só o HMAC dela fica guardado). */
    REMEMBERED,
    /** Um número de documento que a pessoa já confirmou como dela (só o HMAC dele fica guardado). */
    DOCUMENT,
    /** O nome completo do Perfil. */
    PROFILE_NAME,
    /** O primeiro nome do Perfil, junto do nome de outra conta dela. */
    FIRST_NAME,
    /** O nome de outra conta dela. */
    ACCOUNT_NAME,
}

/**
 * RF-IMP-27: a linha parece uma transferência entre as contas da pessoa (LA15 da 1.9, o primeiro tijolo da UPIE).
 * [accountId]: a outra conta (a confirmada antes para esta descrição, ou a que aparece nela); null = a pessoa escolhe.
 */
data class OwnTransfer(val accountId: Long?, val signals: Set<OwnSignal>) {
    /** Confirmada antes: entra como transferência sem perguntar de novo (dá para mudar na folha da linha). */
    val remembered: Boolean get() = OwnSignal.REMEMBERED in signals
}

/**
 * O que o Cryo sabe da pessoa para reconhecer as transferências entre as contas dela. O texto nunca fica guardado:
 * a descrição e o documento confirmados viram HMAC (RF-SEG-02), e aqui só chegam as perguntas "isto já foi confirmado?".
 */
class OwnHints(
    /** O nome do Perfil, ou vazio. */
    val profileName: String = "",
    /** A conta confirmada para uma descrição ([OwnTransfers.NOT_OWN] = a pessoa disse que não é), ou null. */
    val alias: (String) -> Long? = { null },
    /** O documento (já no formato de [OwnTransfers.documents]) foi confirmado como dela? */
    val isMine: (String) -> Boolean = { false },
)

/**
 * RF-IMP-27: a transferência para outra conta da pessoa, na importação. Uma transferência sai de uma conta e entra na
 * outra: não conta como gasto nem como renda. Como receita, o mesmo dinheiro contaria duas vezes (gasto numa conta,
 * renda na outra).
 */
object OwnTransfers {
    /** Guardado para uma descrição quando a pessoa disse "Não": a pergunta não volta para ela. */
    const val NOT_OWN = -2L

    /**
     * Um sinal (o nome ou o documento) que aparece em mais que isto das linhas do mesmo extrato é a identificação do
     * titular (alguns bancos põem o nome dele em tudo), e não o destino da movimentação: ele não conta nesse extrato.
     */
    private const val TOO_COMMON = 0.4

    /**
     * Palavras de transferência nas línguas do app e as siglas dos bancos (Pix, TED, UPI, NEFT...). Só pesam quando o
     * Perfil está sem nome: aí o nome de uma conta sozinho não basta ("COMPRA MERCADOLIVRE" é compra, "PIX ENVIADO
     * MERCADO LIVRE" pode ser a conta da pessoa). Comparadas palavra por palavra, sem `\b` (o do Java e o do Android
     * tratam as letras fora do latim de jeitos diferentes); nas escritas sem espaço entre as palavras, por trecho.
     */
    private val TRANSFER_WORDS = setOf(
        "pix", "ted", "doc", "tef", "enviado", "enviada", "recebido", "recebida", "wire", "xfer", "zelle", "upi", "neft",
        "imps", "rtgs", "virement", "vir", "uberweisung", "ueberweisung", "umbuchung", "bonifico", "giroconto", "traspaso",
    )
    private val TRANSFER_PARTS by lazy {
        listOf("перевод", "переказ", "تحويل", "העברה", "振込", "振替", "送金", "이체", "송금", "转账", "转帐", "汇款", "स्थानांतरण", "ट्रांसफ़र", "ट्रांसफर")
            .map(::words)
    }

    private fun hasTransferWord(plain: String): Boolean =
        plain.split(' ').any { w -> w in TRANSFER_WORDS || w.startsWith("transf") || w.startsWith("trasf") } ||
            TRANSFER_PARTS.any { plain.contains(it) }

    /** Nomes de conta que não dizem qual é a conta ("Conta corrente", "Banco", "Principal"): não servem de sinal. */
    private val VAGUE = setOf(
        "conta", "contas", "corrente", "banco", "principal", "minha", "meu", "pessoal", "digital", "carteira", "dinheiro",
        "nova", "novo", "antiga", "antigo", "cc", "cp", "pf", "pj", "de", "da", "do", "e",
        "bank", "account", "checking", "main", "my", "personal", "wallet", "cash", "new", "old", "the",
        "cuenta", "cartera", "compte", "konto", "girokonto", "conto",
    )

    /**
     * Números de documento: o CPF (com ou sem pontos, inteiro ou com parte escondida: "***.456.789-**",
     * "•••.456.789-••") e o CNPJ. Com pelo menos 5 algarismos à vista (só asteriscos não identifica ninguém).
     */
    private val DOC = Regex(
        """(?<![\p{L}\p{N}*•])(?:[\d*•xX]{3}\.[\d*•xX]{3}\.[\d*•xX]{3}-[\d*•xX]{2}|[\d*•]{11}|\d{2}\.\d{3}\.\d{3}/\d{4}-\d{2}|\d{14})(?![\p{L}\p{N}*•])""",
    )

    /** Os documentos de uma descrição, no formato que vira HMAC: só os algarismos, com "*" no lugar do que vem escondido. */
    fun documents(description: String): List<String> =
        DOC.findAll(description).map { m ->
            buildString { for (ch in m.value) if (ch.isDigit()) append(ch) else if (ch in "*•xX") append('*') }
        }.filter { d -> d.count(Char::isDigit) >= 5 }.distinct().toList()

    /**
     * As palavras de um texto, sem acento e sem pontuação, separadas por um espaço. Os sinais que fazem parte da letra
     * nas escritas fora do latim (as vogais do híndi, o ponto do árabe) ficam: sem eles a palavra se partiria.
     */
    private fun words(s: String): String = buildString {
        for (ch in s.normalized()) {
            if (ch.isLetterOrDigit() || ch.category == CharCategory.NON_SPACING_MARK || ch.category == CharCategory.COMBINING_SPACING_MARK) append(ch)
            else if (isNotEmpty() && last() != ' ') append(' ')
        }
    }.trim()

    /** Letras das escritas sem espaço entre as palavras (o kana do japonês e os ideogramas do chinês e do japonês). */
    private fun unspaced(ch: Char): Boolean = ch in '\u3040'..'\u30FF' || Character.isIdeographic(ch.code)

    /** O nome de uma conta como ele apareceria numa descrição, ou null quando o nome é vago demais para servir de sinal. */
    private fun nameKey(name: String): String? {
        val parts = words(name).split(' ').filter { it.isNotEmpty() && it !in VAGUE }
        return parts.joinToString(" ").takeIf { parts.isNotEmpty() && parts.any { it.length >= 3 } }
    }

    /** Os sinais de uma descrição, antes de decidir (a regra de [TOO_COMMON] olha o extrato inteiro). */
    private class Found(val remembered: Long?, val account: Account?, val signals: Set<OwnSignal>, val transferWord: Boolean)

    private fun find(description: String, others: List<Account>, hints: OwnHints): Found? {
        val remembered = hints.alias(description)
        if (remembered == NOT_OWN) return null
        if (remembered != null && others.any { it.id == remembered }) return Found(remembered, null, setOf(OwnSignal.REMEMBERED), false)
        val plain = words(description)
        val text = " $plain "
        val compact = plain.replace(" ", "")
        val signals = HashSet<OwnSignal>()
        if (documents(description).any(hints.isMine)) signals += OwnSignal.DOCUMENT
        // O nome do Perfil pelo primeiro e pelo último nome: o banco escreve o nome inteiro ("HANRY DA SILVA FRANCO") e
        // o Perfil pode ter só dois ("Hanry Franco").
        val name = words(hints.profileName).split(' ').filter { it.length >= 2 }
        if (name.size >= 2 && name.first() != name.last() && text.contains(" ${name.first()} ") && text.contains(" ${name.last()} ")) {
            signals += OwnSignal.PROFILE_NAME
        }
        // A outra conta pelo nome: "Mercado Livre" aparece como "MERCADO LIVRE" ou "MERCADOLIVRE". A carteira de dinheiro
        // fica de fora (o nome dela é vago e o dinheiro em espécie não aparece no extrato do banco).
        // Em japonês e chinês o banco escreve sem espaços ("振込楽天銀行"): ali o nome vale como trecho.
        val account = others.asSequence().filter { it.type != AccountType.CASH }
            .mapNotNull { a -> nameKey(a.name)?.let { a to it } }
            .filter { (_, k) ->
                text.contains(" $k ") || k.length >= 6 && k.contains(' ') && compact.contains(k.replace(" ", "")) ||
                    k.any(::unspaced) && compact.contains(k.replace(" ", ""))
            }
            .maxByOrNull { it.second.length }?.first
        if (account != null) {
            signals += OwnSignal.ACCOUNT_NAME
            val first = name.firstOrNull()?.takeIf { it.length >= 3 }
            if (first != null && text.contains(" $first ")) signals += OwnSignal.FIRST_NAME
        }
        if (signals.isEmpty()) return null
        return Found(null, account, signals, hasTransferWord(plain))
    }

    /**
     * Marca as linhas que parecem transferência entre as contas da pessoa (só no extrato de uma conta). A descrição já
     * confirmada entra sozinha; o resto ganha a pergunta. Um sinal forte basta (o documento confirmado, o nome completo do
     * Perfil); o nome de outra conta precisa vir com o primeiro nome do Perfil, ou, com o Perfil sem nome, com uma palavra
     * de transferência ("Pix", "TED", "transferência").
     */
    fun mark(rows: List<ImportRow>, target: ImportTarget, accounts: List<Account>, hints: OwnHints): List<ImportRow> {
        val here = target.accountId ?: return rows
        val others = accounts.filter { !it.archived && it.id != here }
        if (others.isEmpty() || rows.isEmpty()) return rows
        fun open(r: ImportRow) = r.flag == RowFlag.NONE && r.pairedId == null && !r.canBeInvoicePayment &&
            (r.type == TxType.EXPENSE || r.type == TxType.INCOME) && r.bill?.level != MatchLevel.CERTAIN
        val found = HashMap<Int, Found>()
        for (r in rows) if (open(r)) find(r.line.description, others, hints)?.let { found[r.index] = it }
        // O nome ou o documento em quase todas as linhas é o titular do extrato, não o destino.
        val limit = maxOf(3, (rows.size * TOO_COMMON).toInt())
        val commonName = found.values.count { OwnSignal.PROFILE_NAME in it.signals || OwnSignal.FIRST_NAME in it.signals } > limit
        val commonDoc = found.values.count { OwnSignal.DOCUMENT in it.signals } > limit
        val unnamed = words(hints.profileName).isEmpty()
        return rows.map { r ->
            val f = found[r.index] ?: return@map r
            if (f.remembered != null) {
                return@map r.copy(own = OwnTransfer(f.remembered, f.signals), ownTo = f.remembered, bill = null, payBill = false)
            }
            val signals = f.signals.filterTo(HashSet()) { s ->
                !(commonName && (s == OwnSignal.PROFILE_NAME || s == OwnSignal.FIRST_NAME)) && !(commonDoc && s == OwnSignal.DOCUMENT)
            }
            val ask = OwnSignal.DOCUMENT in signals || OwnSignal.PROFILE_NAME in signals || OwnSignal.FIRST_NAME in signals ||
                unnamed && OwnSignal.ACCOUNT_NAME in signals && f.transferWord
            if (!ask) r else r.copy(own = OwnTransfer(f.account?.id, signals), bill = null, payBill = false)
        }
    }

    /**
     * O outro lado que já está no Cryo: na outra conta, uma entrada (para uma saída daqui) ou uma saída (para uma entrada
     * daqui) comum, do mesmo valor, até 3 dias de distância. Ela vira a transferência ao importar, para o mesmo dinheiro
     * não contar duas vezes (a pessoa importou antes o extrato da outra conta, quando a pergunta não veio ou foi "Não").
     * Cada lançamento serve a uma linha só, escolhida pela data mais perto, nunca pela ordem do arquivo (ERR-062).
     */
    fun pairOthers(rows: List<ImportRow>, txs: List<Tx>, target: ImportTarget): List<ImportRow> {
        if (target.accountId == null || rows.none { it.ownTo != null }) return rows.map { if (it.ownOther != null) it.copy(ownOther = null) else it }
        class Cand(val row: Int, val tx: Tx, val days: Long)
        val pairs = ArrayList<Cand>()
        for (r in rows) {
            val to = r.ownTo ?: continue
            // ERR-092: só a linha que vai entrar reserva o outro lado. Uma desmarcada que ficasse com ele (a data mais perto)
            // deixava a marcada sem o outro lado: ela entrava como uma transferência nova e o lançamento que já estava na
            // outra conta continuava lá, com a entrada contada duas vezes.
            if (!r.selected) continue
            val wanted = if (r.type == TxType.EXPENSE) TxType.INCOME else TxType.EXPENSE
            for (t in txs) {
                if (t.accountId != to || t.cardId != null || t.type != wanted || t.amount != r.amount) continue
                if (t.billId != null || t.debtId != null || t.goalId != null || t.investmentId != null || t.installmentGroup != null) continue
                val days = abs(ChronoUnit.DAYS.between(t.date, r.line.date))
                if (days <= 3) pairs += Cand(r.index, t, days)
            }
        }
        pairs.sortWith(compareBy<Cand>({ it.days }, { it.row }, { it.tx.id }))
        val other = HashMap<Int, Tx>()
        val used = HashSet<Long>()
        for (p in pairs) if (p.row !in other && p.tx.id !in used) {
            other[p.row] = p.tx
            used += p.tx.id
        }
        return rows.map { r -> other[r.index].let { o -> if (r.ownOther == o) r else r.copy(ownOther = o) } }
    }

    /** De onde sai e para onde vai: a saída daqui vai para a outra conta; a entrada daqui vem dela. */
    fun ends(row: ImportRow, target: ImportTarget): Pair<Long?, Long?> =
        if (row.type == TxType.EXPENSE) target.accountId to row.ownTo else row.ownTo to target.accountId

    /** O outro lado que já estava no Cryo, virado na transferência (continua com a data, a descrição e a marca dele). */
    fun convert(row: ImportRow, target: ImportTarget, other: Tx): Tx {
        val (from, to) = ends(row, target)
        return other.copy(type = TxType.TRANSFER, accountId = from, toAccountId = to, cardId = null, categoryId = null, billId = null, billYm = null)
    }
}
