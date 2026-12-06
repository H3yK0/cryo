// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.tx

import io.github.h3yk0.cryo.ui.components.CategoryBadge
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.FinanceRepository
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.CardMath
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.DebtMath
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.ParsedEntry
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.capFirst
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.domain.ymOf
import io.github.h3yk0.cryo.domain.normalized
import io.github.h3yk0.cryo.ui.components.AccountChips
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.ui.components.AmountField
import io.github.h3yk0.cryo.ui.components.demoMark
import io.github.h3yk0.cryo.ui.components.guideTarget
import io.github.h3yk0.cryo.ui.components.CategoryGrid
import io.github.h3yk0.cryo.ui.components.DateChooser
import io.github.h3yk0.cryo.ui.components.FieldLabel
import io.github.h3yk0.cryo.ui.components.Segmented
import io.github.h3yk0.cryo.ui.components.groupedRow
import io.github.h3yk0.cryo.ui.components.MoneyText
import io.github.h3yk0.cryo.ui.components.NoteIcon
import io.github.h3yk0.cryo.ui.components.Source
import io.github.h3yk0.cryo.ui.components.SourceChips
import io.github.h3yk0.cryo.ui.components.Stepper
import io.github.h3yk0.cryo.ui.components.typeLabel
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import java.time.LocalDate
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.screens.receiptMessage

/** Rascunho de lançamento: tudo o que o formulário edita, antes de salvar. */
@Stable
class TxDraft(
    type: TxType = TxType.EXPENSE,
    amount: Long = 0,
    description: String = "",
    categoryId: Long? = null,
    source: Source? = null,
    toAccountId: Long? = null,
    installments: Int = 1,
    date: LocalDate = LocalDate.now(),
    note: String = "",
    investmentId: Long? = null,
    goalId: Long? = null,
    debtId: Long? = null,
    val original: Tx? = null,
    invoiceYm: Int? = null,
) {
    /**
     * RF-CAR-10: a fatura em que o lançamento do cartão entra (ou, no pagamento, a fatura que ele quita). null = o Cryo
     * decide pela data. Ao editar, começa na fatura em que o lançamento **já está** (ERR-044: mexer na categoria de uma
     * compra importada não pode mudá-la de fatura); só volta a seguir a data quando a pessoa muda a data, o cartão ou o tipo.
     */
    var invoiceYm by mutableStateOf(invoiceYm)

    private var typeState by mutableStateOf(type)
    var type: TxType
        get() = typeState
        set(v) { if (v != typeState) invoiceYm = null; typeState = v }
    var amount by mutableLongStateOf(amount)
    var description by mutableStateOf(description)
    var categoryId by mutableStateOf(categoryId)
    private var sourceState by mutableStateOf(source)
    var source: Source?
        get() = sourceState
        set(v) { if (v != sourceState && typeState != TxType.CARD_PAYMENT) invoiceYm = null; sourceState = v }
    var toAccountId by mutableStateOf(toAccountId)
    var installments by mutableIntStateOf(installments)
    private var dateState by mutableStateOf(date)
    var date: LocalDate
        get() = dateState
        set(v) { if (v != dateState && typeState != TxType.CARD_PAYMENT) invoiceYm = null; dateState = v }
    var note by mutableStateOf(note)
    var investmentId by mutableStateOf(investmentId)
    var goalId by mutableStateOf(goalId)
    var debtId by mutableStateOf(debtId)

    val isEditing get() = original != null

    /** A fatura deste lançamento do cartão: a escolhida; senão a da parcela (que não segue a data); senão a da data. */
    fun invoiceFor(card: CreditCard): java.time.YearMonth {
        invoiceYm?.let { return ymOf(it) }
        val o = original
        if (o != null && o.installmentTotal > 1 && o.cardId == card.id && o.invoiceYm != null) return ymOf(o.invoiceYm)
        return CardMath.invoiceFor(card, date)
    }

    /** O que falta preencher (null = pode salvar). */
    fun problem(): String? = when {
        amount <= 0 -> Res.s(R.string.tx_informe_valor)
        type == TxType.EXPENSE && source == null -> Res.s(R.string.tx_escolha_onde_saiu_dinheiro)
        // RF-CAR-07: a receita pode entrar numa conta ou num cartão (estorno, que diminui a fatura).
        type == TxType.INCOME && source == null -> Res.s(R.string.tx_escolha_qual_conta_entrou)
        type == TxType.TRANSFER && (source !is Source.Acc || toAccountId == null) -> Res.s(R.string.tx_escolha_duas_contas)
        type == TxType.TRANSFER && (source as? Source.Acc)?.id == toAccountId -> Res.s(R.string.tx_contas_precisam_ser_diferentes)
        (type == TxType.INVEST_IN || type == TxType.INVEST_OUT) && investmentId == null -> Res.s(R.string.tx_escolha_investimento)
        (type == TxType.GOAL_IN || type == TxType.GOAL_OUT) && goalId == null -> Res.s(R.string.tx_escolha_meta)
        type == TxType.DEBT_IN && debtId == null -> Res.s(R.string.tx_escolha_divida)
        // RF-DIV-12 (2.0): "Emprestei" e "Recebi de volta" sempre ligados a quem deve, numa conta.
        (type == TxType.LEND_OUT || type == TxType.LEND_IN) && debtId == null -> Res.s(R.string.tx_escolha_quem_deve)
        type == TxType.EXPENSE && debtId != null && source !is Source.Acc -> Res.s(R.string.tx_pagamentos_dividas_saem_conta)
        (type == TxType.INVEST_IN || type == TxType.INVEST_OUT || type == TxType.GOAL_IN || type == TxType.GOAL_OUT ||
            type == TxType.CARD_PAYMENT || type == TxType.DEBT_IN || type == TxType.LEND_OUT || type == TxType.LEND_IN) &&
            source !is Source.Acc -> Res.s(R.string.tx_escolha_conta)
        else -> null
    }

    companion object {
        fun fromParsed(p: ParsedEntry) = TxDraft(
            type = p.type, amount = p.amount ?: 0, description = p.description, categoryId = p.categoryId,
            source = p.cardId?.let { Source.Card(it) } ?: p.accountId?.let { Source.Acc(it) },
            toAccountId = p.toAccountId, installments = p.installments, date = p.date,
            investmentId = p.investmentId, goalId = p.goalId, debtId = p.debtId,
        )

        fun fromTx(t: Tx) = TxDraft(
            type = t.type, amount = t.amount, description = t.description, categoryId = t.categoryId,
            // ERR-043: o crédito no cartão (estorno importado) continua no cartão ao editar; antes ele abria sem origem,
            // o formulário exigia uma conta e o estorno saía da fatura para virar receita da conta.
            source = if ((t.type == TxType.EXPENSE || t.type == TxType.INCOME) && t.cardId != null) Source.Card(t.cardId) else t.accountId?.let { Source.Acc(it) },
            toAccountId = t.toAccountId, installments = 1, date = t.date, note = t.note,
            investmentId = t.investmentId, goalId = t.goalId, debtId = t.debtId, original = t,
            invoiceYm = if (t.cardId != null) t.invoiceYm else null,
        )
    }
}

data class SaveResult(
    val alert: String?, val undo: suspend () -> Unit, val summary: String,
    /** RF-MOM: o momento que este lançamento provocou (meta completa, orçamento em 80%/estourado, sequência). */
    val moment: io.github.h3yk0.cryo.ui.components.Moment? = null,
)

/**
 * RF-MOM-01..03: o que este lançamento provocou. [l] é o livro-caixa de antes de salvar; [monthPart] é o que entra no mês
 * da categoria (a primeira parcela, numa compra parcelada no cartão).
 */
internal fun momentAfterSave(d: TxDraft, l: Ledger, monthPart: Long, isNew: Boolean): io.github.h3yk0.cryo.ui.components.Moment? {
    // Meta completa.
    if (isNew && d.type == TxType.GOAL_IN) {
        val g = d.goalId?.let { l.goal[it] }
        if (g != null && g.target > 0) {
            val before = l.goalSaved(g.id)
            if (before < g.target && before + d.amount >= g.target) {
                val since = java.time.Instant.ofEpochMilli(g.createdAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                val months = java.time.temporal.ChronoUnit.MONTHS.between(since.withDayOfMonth(1), l.today.withDayOfMonth(1)).toInt().coerceAtLeast(0)
                return io.github.h3yk0.cryo.ui.components.Moment.GoalDone(g.name, io.github.h3yk0.cryo.domain.GoalArt.forGoal(g), g.color, before + d.amount, months)
            }
        }
    }
    // Orçamento em 80% ou estourado (com o limite deste mês, já remanejado).
    val cat = d.categoryId
    if (d.type == TxType.EXPENSE && cat != null && monthPart > 0 && l.budgetOf(cat) != null) {
        val ym = d.date.ym()
        val limit = l.monthLimit(cat, ym)
        if (limit > 0) {
            val before = l.categorySpent(ym, cat)
            val after = before + monthPart
            val over = before < limit && after >= limit
            val eighty = !over && before * 10 < limit * 8 && after * 10 >= limit * 8
            if (over || eighty) {
                val c = l.category[cat]
                val move = if (over) {
                    // De onde cobrir: a categoria com mais folga neste mês (arredondado para cima, de 10 em 10).
                    val need = (((after - limit) + 999) / 1000) * 1000
                    l.budgetUsages(ym).filter { it.category.id != cat }.map { it to (it.limit - it.spent) }
                        .filter { (_, free) -> free >= need }.maxByOrNull { it.second }
                        ?.let { (u, free) -> io.github.h3yk0.cryo.ui.components.Moment.BudgetMove(u.category.id, u.category.name, free, need) }
                } else null
                return io.github.h3yk0.cryo.ui.components.Moment.Budget(
                    cat, c?.name.orEmpty(), c?.icon.orEmpty(), after, limit, over,
                    (ym.lengthOfMonth() - d.date.dayOfMonth).coerceAtLeast(0), ym.key(), move,
                )
            }
        }
    }
    // Sequência: o primeiro lançamento do dia que fecha um marco (3, 7, 14, 30... dias seguidos).
    if (isNew && d.date == l.today && l.s.txs.none { it.date == l.today } && l.s.noSpendDays.none { it.date == l.today }) {
        val logged = l.s.txs.mapTo(HashSet()) { it.date } + l.s.noSpendDays.map { it.date }
        var n = 1
        var day = l.today.minusDays(1)
        while (day in logged) { n++; day = day.minusDays(1) }
        if (n in io.github.h3yk0.cryo.ui.components.Moment.STREAK_MARKS) return io.github.h3yk0.cryo.ui.components.Moment.Streak(n)
    }
    return null
}

/**
 * RF-LAN-09: o contrário de um gasto ou de uma receita, para o botão "Estornar": mesmo valor, mesma conta ou cartão,
 * data de hoje (no cartão, a fatura de hoje). Não leva o que é só do original: chave de importação, conta fixa, dívida
 * e parcelas. ERR-053: nem a categoria — a de um gasto não serve para uma receita (e vice-versa); com ela, "Mercado"
 * aparecia entre as receitas e a categoria aprendida passava a sugerir categoria de gasto para dinheiro que entra.
 */
fun refundOf(original: Tx, l: Ledger, now: Long = System.currentTimeMillis()): Tx {
    val card = original.cardId?.let { l.card[it] }
    return original.copy(
        id = 0,
        type = if (original.type == TxType.EXPENSE) TxType.INCOME else TxType.EXPENSE,
        date = l.today,
        description = Res.s(R.string.tx_refund_of, original.description).take(120),
        categoryId = null,
        invoiceYm = card?.let { CardMath.invoiceFor(it, l.today).key() },
        importKey = null, billId = null, billYm = null, debtId = null,
        installmentGroup = null, installmentNumber = 0, installmentTotal = 0,
        createdAt = now,
    )
}

/** Grava o rascunho no banco. Devolve um aviso de orçamento (se houver) e como desfazer. */
suspend fun saveDraft(d: TxDraft, repo: FinanceRepository, l: Ledger): SaveResult {
    val o = d.original
    val accId = (d.source as? Source.Acc)?.id
    val cardId = (d.source as? Source.Card)?.id
    val base = (o ?: Tx(type = d.type, amount = d.amount, date = d.date)).copy(
        type = d.type, amount = d.amount, date = d.date, description = d.description.trim(), note = d.note.trim(),
        categoryId = if (d.type == TxType.EXPENSE || d.type == TxType.INCOME) d.categoryId else null,
        accountId = accId,
        toAccountId = if (d.type == TxType.TRANSFER) d.toAccountId else null,
        cardId = if (d.type == TxType.CARD_PAYMENT) o?.cardId else null,
        investmentId = if (d.type == TxType.INVEST_IN || d.type == TxType.INVEST_OUT) d.investmentId else null,
        goalId = if (d.type == TxType.GOAL_IN || d.type == TxType.GOAL_OUT) d.goalId else null,
        debtId = when {
            d.type == TxType.DEBT_IN || d.type == TxType.LEND_OUT || d.type == TxType.LEND_IN -> d.debtId
            d.type == TxType.EXPENSE && d.source is Source.Acc -> d.debtId
            else -> null
        },
    )
    val saved: Tx
    if ((d.type == TxType.EXPENSE || d.type == TxType.INCOME) && cardId != null) {
        // Compra ou estorno no cartão: fica no cartão, na fatura do rascunho (a escolhida, a que já tinha ou a da data).
        val card = l.card[cardId]!!
        val invoice = d.invoiceFor(card)
        saved = if (o == null && d.type == TxType.EXPENSE) {
            repo.saveCardPurchase(base.copy(id = 0), card, d.installments, invoice)
        } else {
            val keepParcel = o != null && d.type == TxType.EXPENSE && o.installmentTotal > 1 && o.cardId == cardId
            val t = base.copy(
                cardId = cardId, accountId = null, invoiceYm = invoice.key(),
                installmentGroup = if (keepParcel) o?.installmentGroup else null,
                installmentNumber = if (keepParcel) o?.installmentNumber ?: 0 else 0,
                installmentTotal = if (keepParcel) o?.installmentTotal ?: 0 else 0,
            )
            t.copy(id = repo.saveTx(t))
        }
    } else {
        val t = base.copy(
            invoiceYm = if (d.type == TxType.CARD_PAYMENT) d.invoiceYm ?: o?.invoiceYm else null,
            installmentGroup = null, installmentNumber = 0, installmentTotal = 0,
        )
        saved = t.copy(id = repo.saveTx(t))
    }

    val alert = if (d.type == TxType.EXPENSE) {
        val added = d.amount - if (o != null && o.categoryId == d.categoryId && o.type == TxType.EXPENSE) o.amount else 0
        val monthPart = if (cardId != null && o == null && d.installments > 1) CardMath.split(d.amount, d.installments).first() else added
        repo.budgetAlert(d.categoryId, d.date, monthPart)
    } else null

    val undo: suspend () -> Unit = if (o != null) {
        { repo.saveTx(o) }
    } else if (saved.installmentGroup != null) {
        { repo.deleteTx(saved, wholeGroup = true) }
    } else {
        { repo.deleteTx(saved) }
    }
    val what = when (d.type) {
        TxType.EXPENSE -> Res.s(R.string.wallet_despesa)
        TxType.INCOME -> Res.s(R.string.wallet_receita)
        else -> typeLabel(d.type)
    }
    // ERR-098: o "Recebi de volta" novo, ou o lançamento que vira um (o crédito do extrato), diz o mesmo que a folha "Recebi".
    val receipt = if (d.type == TxType.LEND_IN && o?.type != TxType.LEND_IN) {
        d.debtId?.let { l.debt[it] }?.let { debt ->
            val r = DebtMath.receiptOf(debt, l.s.txs.filter { it.id != saved.id } + saved, l.s.debtAdjustments, saved, l.today)
            receiptMessage(r.interest, r.left, d.amount, debt.name, future = saved.date.isAfter(l.today))
        }
    } else null
    val summary = when {
        receipt != null -> receipt
        o != null -> Res.s(R.string.tx_alteracoes_salvas)
        saved.debtId != null && d.type == TxType.EXPENSE -> Res.s(R.string.tx_pagamento_divida_registrado, Money.format(d.amount))
        d.type == TxType.DEBT_IN -> Res.s(R.string.debt_somados_divida, Money.format(d.amount))
        d.type == TxType.LEND_OUT -> Res.s(R.string.lend_out_saved, Money.format(d.amount), d.debtId?.let { l.debt[it]?.name }.orEmpty())
        d.type == TxType.LEND_IN -> Res.s(R.string.lend_in_saved, Money.format(d.amount), d.debtId?.let { l.debt[it]?.name }.orEmpty())
        else -> Res.s(R.string.tx_registrada, what, Money.format(d.amount))
    }
    val moment = runCatching {
        val added = if (d.type == TxType.EXPENSE) (if (cardId != null && o == null && d.installments > 1) CardMath.split(d.amount, d.installments).first() else d.amount - if (o != null && o.categoryId == d.categoryId && o.type == TxType.EXPENSE) o.amount else 0) else 0L
        momentAfterSave(d, l, added, isNew = o == null)
    }.getOrNull()
    return SaveResult(alert, undo, summary, moment)
}

/**
 * RF-CAR-10: em qual fatura o lançamento entra. Os chips mostram a sugerida e as vizinhas (o caso de todo dia) e
 * "Outra…" abre a lista com **todas** as faturas do cartão, inclusive as já pagas: quem está pondo o histórico antigo
 * no app precisa alcançar um mês lá atrás. Flexível, mas sempre dizendo em que mês a compra vai cair.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun InvoiceChips(
    label: String,
    card: CreditCard,
    l: Ledger,
    center: java.time.YearMonth,
    selected: java.time.YearMonth,
    today: LocalDate,
    onSelect: (Int) -> Unit,
) {
    var picking by remember { mutableStateOf(false) }
    val months = (listOf(center.minusMonths(1), center, center.plusMonths(1)) + selected).distinct().sorted()
    fun label(ym: java.time.YearMonth) = if (ym.year == today.year) Dates.monthName(ym) else Dates.monthShortYear(ym)
    FieldLabel(label)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        months.forEach { ym ->
            FilterChip(selected = ym == selected, onClick = { onSelect(ym.key()) }, label = { Text(label(ym)) })
        }
        FilterChip(selected = false, onClick = { picking = true }, label = { Text(Res.s(R.string.tx_invoice_other)) })
    }
    if (picking) {
        InvoicePickerSheet(card, l, center, selected, onDismiss = { picking = false }) { picking = false; onSelect(it) }
    }
}

/** A lista de faturas do cartão, da mais antiga que ele tem (ou um ano atrás) até três meses à frente. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InvoicePickerSheet(
    card: CreditCard,
    l: Ledger,
    center: java.time.YearMonth,
    selected: java.time.YearMonth,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit,
) {
    val months = remember(card.id, center, l) {
        val known = l.invoiceMonths(card)
        val from = minOf(known.minOrNull() ?: center, center.minusMonths(12), selected)
        val to = maxOf(center.plusMonths(3), selected)
        generateSequence(from) { it.plusMonths(1) }.takeWhile { !it.isAfter(to) }.toList()
    }
    CryoSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Text(Res.s(R.string.tx_invoice_pick), style = MaterialTheme.typography.titleLarge)
            Text(
                Res.s(R.string.tx_invoice_pick_hint),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            // Abre já perto do mês escolhido: a lista começa um ano atrás e o que interessa costuma estar no fim.
            val state = androidx.compose.foundation.lazy.rememberLazyListState(
                initialFirstVisibleItemIndex = (months.indexOf(selected) - 2).coerceAtLeast(0),
            )
            LazyColumn(Modifier.heightIn(max = 380.dp), state = state) {
                itemsIndexed(months, key = { _, ym -> ym.key() }) { i, ym ->
                    val inv = l.invoice(card, ym)
                    Row(
                        Modifier.fillMaxWidth().groupedRow(i, months.size)
                            .clickable(role = Role.Button) { onPick(ym.key()) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(Dates.monthYearInSentence(ym, l.today).capFirst(), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                Res.s(R.string.wallet_fecha_vence, Dates.short(CardMath.closingDate(card, ym)), Dates.short(CardMath.dueDate(card, ym))),
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (inv.total == 0L) {
                            Text(Res.s(R.string.wallet_sem_gastos), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            MoneyText(inv.total, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (ym == selected) {
                            Icon(Icons.Rounded.Check, null, Modifier.padding(start = 8.dp).size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Formulário completo de lançamento, usado tanto no registro rápido (compacto) quanto na tela de edição.
 */
@Composable
fun TxForm(
    d: TxDraft, l: Ledger, compact: Boolean, modifier: Modifier = Modifier, autoFocusAmount: Boolean = false, lastDate: LocalDate? = null,
    calculatorModifier: Modifier = Modifier,
) {
    val simpleTypes = listOf(TxType.EXPENSE to Res.s(R.string.wallet_despesa), TxType.INCOME to Res.s(R.string.wallet_receita), TxType.TRANSFER to Res.s(R.string.home_shortcut_transfer))
    Column(modifier) {
        if (d.type in simpleTypes.map { it.first } && (d.original == null || d.original.billId == null)) {
            Segmented(simpleTypes, d.type, onSelect = { t ->
                if (t != d.type) {
                    d.type = t
                    d.categoryId = null
                    if (t != TxType.EXPENSE && d.source is Source.Card) d.source = null
                    if (d.source == null) l.activeAccounts.firstOrNull()?.let { d.source = Source.Acc(it.id) }
                }
            })
            Spacer(Modifier.height(12.dp))
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Text(typeLabel(d.type), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                // RF-DIV-12 e PRI-09 (2.0): "Emprestei" e "Recebi de volta" voltam a ser despesa e receita, também ao editar.
                val back = lendBack(d.type)
                if (back != null) {
                    TextButton(onClick = { d.type = back; d.debtId = null }) {
                        Text(Res.s(if (back == TxType.EXPENSE) R.string.tx_voltar_despesa else R.string.tx_voltar_receita))
                    }
                } else if (d.original == null) {
                    TextButton(onClick = {
                        d.type = TxType.EXPENSE
                        if (d.source !is Source.Acc) l.activeAccounts.firstOrNull()?.let { d.source = Source.Acc(it.id) }
                    }) { Text(Res.s(R.string.tx_trocar_para_despesa)) }
                }
            }
        }

        val amountColor = when (d.type) {
            TxType.EXPENSE -> CryoTheme.colors.expense
            TxType.INCOME -> CryoTheme.colors.income
            else -> MaterialTheme.colorScheme.onSurface
        }
        // RF-GUI-12: na tela de lançamento, o botão da calculadora é o ponto da lição dela (o destaque do "Ir para").
        AmountField(
            d.amount, { d.amount = it }, color = amountColor, autoFocus = autoFocusAmount,
            calculatorModifier = (if (compact) Modifier else Modifier.guideTarget(Lesson.CALCULATOR)).then(calculatorModifier),
            modifier = Modifier.demoMark("amount"),
        )

        // Descrição + sugestões do histórico
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = d.description,
            onValueChange = { d.description = it },
            label = { Text(Res.s(R.string.tx_descricao)) },
            placeholder = { Text(if (d.type == TxType.INCOME) Res.s(R.string.plan_ex_salario) else Res.s(R.string.tx_ex_almoco)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )
        if (d.type == TxType.EXPENSE || d.type == TxType.INCOME) {
            val q = d.description.trim().normalized()
            val suggestions = remember(q, d.type, l) {
                if (q.isEmpty()) emptyList() else l.recentDescriptions(d.type, 60)
                    .filter { it.description.normalized().startsWith(q) && it.description.normalized() != q }.take(4)
            }
            if (suggestions.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    suggestions.forEach { s ->
                        AssistChip(
                            onClick = {
                                d.description = s.description
                                if (s.categoryId != null) d.categoryId = s.categoryId
                            },
                            label = { Text(s.description) },
                            leadingIcon = { Icon(Icons.Rounded.History, null, Modifier.size(18.dp)) },
                        )
                    }
                }
            }
        }

        when (d.type) {
            TxType.EXPENSE, TxType.INCOME -> {
                CategorySection(d, l, compact)
                val isDebtCategory = d.categoryId?.let { l.category[it]?.icon } == DefaultData.DEBT_ICON
                if (d.type == TxType.EXPENSE && (d.debtId != null || isDebtCategory)) DebtPicker(d, l)
                FieldLabel(if (d.type == TxType.EXPENSE) Res.s(R.string.plan_pago_com) else Res.s(R.string.plan_recebido_2))
                Box(Modifier.demoMark("source")) {
                    SourceChips(
                        accounts = l.activeAccounts,
                        // RF-CAR-07: o estorno entra no cartão (diminui a fatura). Pagamento de dívida só sai de conta.
                        cards = if (d.debtId == null) l.activeCards else emptyList(),
                        selected = d.source,
                        onSelect = { d.source = it },
                    )
                }
                // RF-DIV-12 (2.0): uma saída que já existe (um Pix que veio do extrato) vira "Emprestei"; uma entrada, "Recebi de
                // volta". Só no lançamento completo, saindo ou entrando numa conta, fora de conta fixa, parcela e dívida.
                if (!compact && d.source is Source.Acc && d.debtId == null && (d.original == null || (d.original.billId == null && d.original.installmentTotal <= 1))) {
                    val lend = if (d.type == TxType.EXPENSE) TxType.LEND_OUT else TxType.LEND_IN
                    TextButton(onClick = { d.type = lend; d.categoryId = null; d.debtId = null }, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Rounded.Handshake, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(Res.s(if (lend == TxType.LEND_OUT) R.string.tx_foi_emprestimo_para_alguem else R.string.tx_foi_emprestimo_que_voltou))
                    }
                }
                val card = (d.source as? Source.Card)?.let { l.card[it.id] }
                if (card != null) {
                    if (d.type == TxType.EXPENSE && d.original == null) {
                        Spacer(Modifier.height(8.dp))
                        Stepper(
                            value = d.installments, onChange = { d.installments = it }, range = 1..24, label = Res.s(R.string.tx_parcelas),
                            format = { if (it == 1) Res.s(R.string.tx_vista) else "${it}x" },
                        )
                    }
                    // RF-CAR-10: o Cryo sugere a fatura pela data; a pessoa pode mudar (o banco fecha em dias que variam).
                    val inv = d.invoiceFor(card)
                    InvoiceChips(Res.s(R.string.tx_invoice_label), card, l, CardMath.invoiceFor(card, d.date), inv, l.today) { d.invoiceYm = it }
                    val per = if (d.type == TxType.EXPENSE && d.installments > 1) Res.s(R.string.tx_1x, d.installments, Money.format(CardMath.split(d.amount, d.installments).last())) else ""
                    Text(
                        Res.s(R.string.tx_entra_fatura_vence, Dates.monthInSentence(inv), Dates.short(CardMath.dueDate(card, inv)), per),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    if (d.type == TxType.INCOME) {
                        Text(Res.s(R.string.card_refund_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (d.type == TxType.EXPENSE && d.original != null && d.original.installmentTotal > 1) {
                        Text(
                            Res.s(R.string.tx_parcela_alteracoes_valem_so, d.original.installmentNumber, d.original.installmentTotal),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            TxType.TRANSFER -> {
                FieldLabel(Res.s(R.string.tx_texto))
                AccountChips(l.activeAccounts, (d.source as? Source.Acc)?.id, { d.source = Source.Acc(it) })
                FieldLabel(Res.s(R.string.tx_para))
                AccountChips(l.activeAccounts, d.toAccountId, { d.toAccountId = it }, exclude = (d.source as? Source.Acc)?.id)
            }
            TxType.INVEST_IN, TxType.INVEST_OUT -> {
                FieldLabel(Res.s(R.string.tx_investimento))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    l.activeInvestments.forEach { i ->
                        FilterChip(selected = d.investmentId == i.id, onClick = { d.investmentId = i.id }, label = { Text(i.name) })
                    }
                }
                if (l.activeInvestments.isEmpty()) NoItemsText(Res.s(R.string.tx_cadastre_investimento_planejar))
                FieldLabel(if (d.type == TxType.INVEST_IN) Res.s(R.string.wallet_sai_conta) else Res.s(R.string.wallet_entra_conta))
                AccountChips(l.activeAccounts, (d.source as? Source.Acc)?.id, { d.source = Source.Acc(it) })
            }
            TxType.GOAL_IN, TxType.GOAL_OUT -> {
                FieldLabel(Res.s(R.string.tx_meta))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    l.activeGoals.forEach { g ->
                        FilterChip(selected = d.goalId == g.id, onClick = { d.goalId = g.id }, label = { Text(g.name) }, leadingIcon = { io.github.h3yk0.cryo.ui.components.GoalBadge(g, 22.dp) })
                    }
                }
                if (l.activeGoals.isEmpty()) NoItemsText(Res.s(R.string.tx_crie_meta_aba_planejar))
                FieldLabel(if (d.type == TxType.GOAL_IN) Res.s(R.string.wallet_sai_conta) else Res.s(R.string.plan_volta_para_conta))
                AccountChips(l.activeAccounts, (d.source as? Source.Acc)?.id, { d.source = Source.Acc(it) })
            }
            TxType.DEBT_IN -> {
                FieldLabel(Res.s(R.string.tx_divida))
                if (l.activeDebts.isEmpty()) {
                    NoItemsText(Res.s(R.string.tx_cadastre_divida_primeiro_planejar))
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        l.activeDebts.forEach { debt ->
                            FilterChip(selected = d.debtId == debt.id, onClick = { d.debtId = debt.id }, label = { Text(debt.name) })
                        }
                    }
                }
                FieldLabel(Res.s(R.string.debt_entrou_conta))
                AccountChips(l.activeAccounts, (d.source as? Source.Acc)?.id, { d.source = Source.Acc(it) })
                Text(
                    Res.s(R.string.tx_dinheiro_emprestado_nao_conta),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            TxType.LEND_OUT, TxType.LEND_IN -> LendSection(d, l)
            TxType.CARD_PAYMENT -> {
                FieldLabel(Res.s(R.string.debt_pago_com_conta))
                AccountChips(l.activeAccounts, (d.source as? Source.Acc)?.id, { d.source = Source.Acc(it) })
                d.original?.cardId?.let { cid ->
                    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CreditCard, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(Res.s(R.string.home_card_title, l.cardName(cid)), style = MaterialTheme.typography.bodyMedium)
                    }
                    // RF-CAR-10: qual fatura este pagamento quita (o Cryo sugere; dá para mudar quando o banco diz outra).
                    (d.invoiceYm ?: d.original.invoiceYm)?.let { paid ->
                        l.card[cid]?.let { pc -> InvoiceChips(Res.s(R.string.tx_invoice_paid_label), pc, l, ymOf(d.original.invoiceYm ?: paid), ymOf(paid), l.today) { d.invoiceYm = it } }
                    }
                }
            }
        }

        FieldLabel(Res.s(R.string.wallet_data))
        DateChooser(d.date, l.today, last = lastDate, onChange = { d.date = it })

        NoteField(d, compact)
    }
}

/**
 * RF-LAN-11 (issue #12): a nota do lançamento. No lançamento completo ela fica sempre à vista; no rápido (a folha), atrás
 * de "Adicionar nota", para a folha continuar curta para quem não usa, e já aberta quando o rascunho tem nota. O campo
 * cresce com o texto: a nota inteira aparece (RF-LAN-11 d).
 */
@Composable
private fun NoteField(d: TxDraft, compact: Boolean) {
    var open by rememberSaveable { mutableStateOf(false) }
    // Abrir pelo botão já põe o cursor no campo (quem tocou em "Adicionar nota" quer escrever).
    var focusNow by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    if (!compact || open || d.note.isNotBlank()) {
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = d.note, onValueChange = { d.note = it }, label = { Text(Res.s(R.string.tx_nota_opcional)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().focusRequester(focus), minLines = 2,
        )
        if (focusNow) LaunchedEffect(Unit) {
            runCatching { focus.requestFocus() }
            focusNow = false
        }
    } else {
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = { open = true; focusNow = true }) {
            Icon(NoteIcon, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(Res.s(R.string.tx_adicionar_nota))
        }
    }
}

@Composable
private fun NoItemsText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** RF-DIV-12 (2.0): o tipo comum para onde "Emprestei" e "Recebi de volta" voltam (null nos outros tipos). */
internal fun lendBack(t: TxType): TxType? = when (t) {
    TxType.LEND_OUT -> TxType.EXPENSE
    TxType.LEND_IN -> TxType.INCOME
    else -> null
}

/**
 * RF-DIV-12 e 13 (2.0): "Emprestei" (para quem, saindo de qual conta) e "Recebi de volta" (de quem, entrando em qual conta).
 * Para emprestar de novo, servem também os que já pagaram tudo e ainda não foram arquivados; para receber, só quem ainda
 * deve. O já escolhido sempre aparece (ao editar um lançamento antigo).
 */
@Composable
private fun LendSection(d: TxDraft, l: Ledger) {
    val out = d.type == TxType.LEND_OUT
    val people = l.s.debts.filter {
        it.side == io.github.h3yk0.cryo.data.db.DebtSide.OWED_TO_ME &&
            (it.id == d.debtId || (!it.archived && (out || !l.debtInfo(it).isPaidOff)))
    }
    FieldLabel(Res.s(if (out) R.string.tx_para_quem else R.string.tx_de_quem))
    if (people.isEmpty()) {
        NoItemsText(Res.s(R.string.tx_anote_quem_deve_primeiro))
    } else {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            people.forEach { p ->
                FilterChip(selected = d.debtId == p.id, onClick = { d.debtId = p.id }, label = { Text(p.name) })
            }
        }
    }
    FieldLabel(if (out) Res.s(R.string.wallet_sai_conta) else Res.s(R.string.wallet_entra_conta))
    AccountChips(l.activeAccounts, (d.source as? Source.Acc)?.id, { d.source = Source.Acc(it) })
    Text(
        Res.s(if (out) R.string.tx_emprestar_nao_e_gasto else R.string.tx_receber_nao_e_renda),
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
private fun CategorySection(d: TxDraft, l: Ledger, compact: Boolean) {
    val kind = if (d.type == TxType.INCOME) CategoryKind.INCOME else CategoryKind.EXPENSE
    val cats = l.categories(kind)
    var expanded by rememberSaveable(compact) { mutableStateOf(!compact || d.categoryId == null) }
    val sel = d.categoryId?.let { l.category[it] }
    if (!expanded && sel != null) {
        FieldLabel(Res.s(R.string.plan_categoria))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.demoMark("category")) {
            CategoryBadge(sel.icon, Color(sel.color), 40.dp)
            Spacer(Modifier.width(12.dp))
            Text(sel.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = { expanded = true }) { Text(Res.s(R.string.onboarding_trocar)) }
        }
    } else {
        FieldLabel(Res.s(R.string.plan_categoria))
        Box(Modifier.demoMark("category")) {
            CategoryGrid(cats, d.categoryId, onSelect = {
                d.categoryId = it.id
                if (it.icon != DefaultData.DEBT_ICON) d.debtId = null
                if (compact) expanded = false
            })
        }
    }
}

/** Liga o gasto a uma dívida: ele passa a diminuir quanto falta pagar. */
@Composable
private fun DebtPicker(d: TxDraft, l: Ledger) {
    val debts = l.activeDebts.filter { !l.debtInfo(it).isPaidOff || it.id == d.debtId }
    FieldLabel(Res.s(R.string.tx_pagamento_qual_divida))
    if (debts.isEmpty()) {
        NoItemsText(Res.s(R.string.tx_nenhuma_divida_aberto_cadastre))
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = d.debtId == null, onClick = { d.debtId = null }, label = { Text(Res.s(R.string.tx_nenhuma)) })
        debts.forEach { debt ->
            FilterChip(
                selected = d.debtId == debt.id,
                onClick = {
                    d.debtId = debt.id
                    if (d.source !is Source.Acc) {
                        (debt.accountId?.takeIf { id -> l.activeAccounts.any { it.id == id } } ?: l.activeAccounts.firstOrNull()?.id)
                            ?.let { d.source = Source.Acc(it) }
                    }
                },
                label = { Text(debt.name) },
            )
        }
    }
}
