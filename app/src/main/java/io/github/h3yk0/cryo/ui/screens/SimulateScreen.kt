// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.screens

import io.github.h3yk0.cryo.ui.components.CategoryBadge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.CardMath
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.GeneralBudget
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.PurchaseSim
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.SimBudget
import io.github.h3yk0.cryo.domain.SimPurchase
import io.github.h3yk0.cryo.domain.SimResult
import io.github.h3yk0.cryo.domain.capFirst
import io.github.h3yk0.cryo.domain.ym
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.AmountField
import io.github.h3yk0.cryo.ui.components.CategoryGrid
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.Expandable
import io.github.h3yk0.cryo.ui.components.FieldLabel
import io.github.h3yk0.cryo.ui.components.GroupTitle
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.MonthSelector
import io.github.h3yk0.cryo.ui.components.Source
import io.github.h3yk0.cryo.ui.components.SourceChips
import io.github.h3yk0.cryo.ui.components.Stepper
import io.github.h3yk0.cryo.ui.components.demoMark
import io.github.h3yk0.cryo.ui.components.depthCard
import io.github.h3yk0.cryo.ui.components.rememberLedger
import io.github.h3yk0.cryo.ui.components.typingColors
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import io.github.h3yk0.cryo.ui.theme.CryoTone
import io.github.h3yk0.cryo.ui.tx.LoadingBox
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

/**
 * TELA-SIMULAR, RF-SIM-01..04 (1.9, pedido do Hanry, LA10: "uma calculadora interna para saber se vale a pena comprar ou
 * não"). A pessoa anota as compras que pensa fazer e liga ou desliga cada uma; o Cryo responde na hora, numa frase, se
 * cabe, e mostra o porquê (o fim de cada mês com e sem as compras, os orçamentos, as faturas, quanto o parcelado custa a
 * mais). **Nada é guardado** (decisão do Hanry, 03/12/2026): a lista vive enquanto a tela existe (sobrevive a girar o
 * celular e a ir ao formulário e voltar); quando a pessoa decide, a compra vira um lançamento ou uma conta fixa pelo
 * formulário já preenchido, e só ali algo é salvo.
 */
@Composable
fun SimulateScreen(
    /** Só para os testes e as imagens: as compras com que a tela começa (no app ela sempre abre vazia). */
    initial: List<SimPurchase> = emptyList(),
) {
    val nav = LocalNav.current
    val settings = LocalSettings.current
    val hide = settings.hideValues
    val l = rememberLedger() ?: return LoadingBox()
    val main = settings.defaultAccountId?.takeIf { l.account[it]?.archived == false } ?: l.activeAccounts.firstOrNull()?.id
    // As compras em texto (SimPurchase.encode), para sobreviver a girar o celular; e as que já foram mandadas a um formulário.
    var saved by rememberSaveable { mutableStateOf(initial.map { it.encode() }) }
    var sentTo by rememberSaveable { mutableStateOf(listOf<String>()) } // "chave:L" (lançamento) ou "chave:F" (conta fixa)
    var nextKey by rememberSaveable { mutableIntStateOf((initial.maxOfOrNull { it.key } ?: 0) + 1) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    val purchases = remember(saved) { saved.mapNotNull(SimPurchase::decode) }
    fun put(p: SimPurchase) {
        val list = purchases.toMutableList()
        val i = list.indexOfFirst { it.key == p.key }
        if (i >= 0) list[i] = p else list += p
        saved = list.map { it.encode() }
    }
    fun remove(p: SimPurchase) {
        saved = purchases.filter { it.key != p.key }.map { it.encode() }
        sentTo = sentTo.filterNot { it.startsWith("${p.key}:") }
    }
    // RF-SIM-03: mandar para o formulário desliga a compra aqui (quando ela é salva lá, já conta como de verdade; se a
    // pessoa desistir, é só ligar de novo).
    fun send(p: SimPurchase, bill: Boolean) {
        put(p.copy(on = false))
        sentTo = sentTo.filterNot { it.startsWith("${p.key}:") } + "${p.key}:${if (bill) "F" else "L"}"
        editing = null
        nav.go(if (bill) Routes.billEdit(preset = p) else Routes.txNew(preset = p))
    }
    fun money(v: Long) = if (hide) Money.HIDDEN else Money.format(v)

    // A conta é feita fora da linha principal, num livro-caixa próprio (os do app não são feitos para duas linhas).
    val result by produceState<SimResult?>(null, l, purchases, main) {
        value = withContext(Dispatchers.Default) { PurchaseSim.run(Ledger(l.s, l.today), purchases, main) }
    }

    Scaffold(
        topBar = { CryoTopBar(Res.s(R.string.sim_title), onBack = nav::back) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                CryoButton(
                    onClick = { editing = SimPurchase(nextKey, "", 0L, l.today.ym(), accountId = main).encode(); nextKey++ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) { Text(Res.s(R.string.sim_add)) }
            }
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "resposta") { AnswerCard(result, purchases, l.today, ::money) }
            if (purchases.isNotEmpty()) item(key = "titulo") { GroupTitle(Res.s(R.string.sim_list_title)) }
            items(purchases, key = { "p" + it.key }) { p ->
                val sent = sentTo.firstOrNull { it.startsWith("${p.key}:") }?.endsWith(":F")
                PurchaseRow(p, l, sent, ::money, onToggle = { put(p.copy(on = it)) }, onOpen = { editing = p.encode() })
            }
            val r = result
            if (r != null && !r.empty && purchases.any { it.counts }) item(key = "porque") { WhyCard(r, l, ::money) }
        }
    }

    val open = editing?.let(SimPurchase::decode)
    if (open != null) {
        PurchaseSheet(
            initial = open, isNew = purchases.none { it.key == open.key }, l = l, main = main,
            onDone = { put(it); editing = null },
            onRemove = { remove(it); editing = null },
            onLaunch = { send(it, bill = false) },
            onBill = { send(it, bill = true) },
            onDismiss = { editing = null },
        )
    }
}

/** RF-SIM-02: a resposta em uma frase, na cor dela (DS-TOM: bom = cabe, alerta = não cabe), com o porquê em uma linha. */
@Composable
internal fun AnswerCard(r: SimResult?, purchases: List<SimPurchase>, today: LocalDate, money: (Long) -> String) {
    val anyOn = purchases.any { it.counts }
    // A conta anterior fica à vista enquanto a nova é feita (um instante); só sem conta nenhuma o cartão diz que está fazendo.
    val t = r?.tightest?.takeIf { anyOn }
    val tone: CryoTone
    val icon = when {
        r == null || t == null -> { tone = CryoTheme.tones.info; Icons.Rounded.Calculate }
        r.fits -> { tone = CryoTheme.tones.good; Icons.Rounded.CheckCircle }
        else -> { tone = CryoTheme.tones.alert; Icons.Rounded.ErrorOutline }
    }
    val title: String
    val lines = ArrayList<String>()
    if (r == null || t == null) {
        title = Res.s(
            when {
                purchases.isEmpty() -> R.string.sim_intro_title
                !anyOn -> R.string.sim_all_off
                else -> R.string.sim_computing
            },
        )
        if (purchases.isEmpty()) lines += Res.s(R.string.sim_intro)
    } else {
        val month = Dates.monthYearInSentence(t.ym, today)
        title = when {
            r.fits && t.with == 0L -> Res.s(R.string.sim_fits_zero, month)
            r.fits -> Res.s(R.string.sim_fits, month, money(t.with))
            else -> Res.s(R.string.sim_no_fit, month, money(-t.with))
        }
        if (r.fits && t.ym == today.ym() && t.perDay > 0) lines += Res.s(R.string.budget_general_per_day, money(t.perDay))
        if (!r.fits && t.without < 0) lines += Res.s(R.string.sim_already, month, money(-t.without))
        r.alternative?.let { n -> lines += Res.p(R.plurals.sim_alternative, n, n) }
        // PRI-05: num mês que vem ainda não há gastos do dia a dia; a frase diz isso em vez de esconder.
        if (t.ym.isAfter(today.ym())) lines += Res.s(R.string.sim_future_note, month)
    }
    Row(
        Modifier.fillMaxWidth().depthCard(shape = MaterialTheme.shapes.extraLarge, color = tone.container).padding(18.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.size(40.dp).depthCard(shape = CircleShape, color = tone.accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = tone.accent, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tone.onContainer, modifier = Modifier.semantics { heading() })
            lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = tone.onContainer.copy(alpha = 0.85f), modifier = Modifier.padding(top = 4.dp)) }
        }
    }
}

/**
 * Uma compra: a categoria, o nome, como e quando (e se já foi mandada a um formulário), o valor e a chave de ligar. A
 * demonstração de "Simular compras" (RF-GUI-09) mostra esta mesma linha.
 */
@Composable
internal fun PurchaseRow(
    p: SimPurchase, l: Ledger, sentToBill: Boolean?, money: (Long) -> String,
    onToggle: (Boolean) -> Unit, onOpen: () -> Unit,
) {
    val cat = p.categoryId?.let { l.category[it] }
    val name = p.name.trim().ifBlank { Res.s(R.string.sim_unnamed) }
    Row(
        Modifier.fillMaxWidth().depthCard(shape = MaterialTheme.shapes.large, color = CryoTheme.depth.card)
            .clickable(role = Role.Button, onClickLabel = Res.s(R.string.sim_edit), onClick = onOpen)
            .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(cat?.icon ?: "cart", cat?.let { Color(it.color) } ?: MaterialTheme.colorScheme.primary, 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(howOf(p, l, money), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (sentToBill != null) {
                Text(
                    Res.s(if (sentToBill) R.string.sim_sent_bill else R.string.sim_sent_launch),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(money(p.amount), style = MaterialTheme.typography.titleSmall, color = if (p.on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
        val desc = Res.s(R.string.sim_toggle, name)
        Switch(
            checked = p.on, onCheckedChange = onToggle,
            modifier = Modifier.padding(start = 8.dp).demoMark("switch").semantics { contentDescription = desc },
        )
    }
}

/** "Roxo · 10x de R$ 120,00 · janeiro": onde, como e quando. */
private fun howOf(p: SimPurchase, l: Ledger, money: (Long) -> String): String {
    val where = p.cardId?.let { l.card[it]?.name } ?: p.accountId?.let { l.account[it]?.name }
    val how = if (p.parts > 1) Res.s(R.string.sim_parts_of, p.parts, money(CardMath.split(p.amount, p.parts).last())) else Res.s(R.string.tx_vista)
    val month = Dates.monthYear(PurchaseSim.dateOf(l.today, p.month).ym(), l.today)
    return listOfNotNull(where, how, month).joinToString(" · ")
}

/** RF-SIM-02: o porquê, fechado (DS-EXP): o fim de cada mês, os orçamentos, as faturas e o custo do parcelado. */
@Composable
internal fun WhyCard(r: SimResult, l: Ledger, money: (Long) -> String) {
    Column(Modifier.fillMaxWidth().depthCard(shape = MaterialTheme.shapes.large, color = CryoTheme.depth.card).padding(horizontal = 16.dp, vertical = 6.dp)) {
        Expandable(Res.s(R.string.insights_como_cheguei_nesse_numero), summary = Res.s(R.string.sim_why_summary)) {
            GroupTitle(Res.s(R.string.sim_why_months))
            CompareTable(r.months.map { m ->
                val label = Dates.monthYear(m.ym, l.today) + if (m == r.tightest && r.months.size > 1) " · " + Res.s(R.string.sim_tightest) else ""
                Triple(label, m.without, m.with)
            }, money)
            Text(Res.s(R.string.sim_months_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
            if (r.budgets.isNotEmpty()) {
                Divider()
                GroupTitle(Res.s(R.string.sim_why_budgets))
                r.budgets.forEach { BudgetLine(it, l, money) }
            }
            if (r.invoices.isNotEmpty()) {
                Divider()
                GroupTitle(Res.s(R.string.sim_why_invoices))
                CompareTable(r.invoices.map { i ->
                    Triple(Res.s(R.string.sim_invoice_row, l.card[i.cardId]?.name.orEmpty(), Dates.monthInSentence(i.ym)), i.before, i.after)
                }, money)
            }
            if (r.costs.isNotEmpty()) {
                Divider()
                GroupTitle(Res.s(R.string.sim_why_costs))
                r.costs.forEach { k ->
                    val name = k.name.ifBlank { Res.s(R.string.sim_unnamed) }
                    Text(
                        if (k.extra > 0) Res.s(R.string.sim_cost_line, name, k.parts, money(k.extra)) else Res.s(R.string.sim_cost_none, name, k.parts),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (k.extra > 0) CryoTheme.colors.warning else CryoTheme.colors.income,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun Divider() = HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

/** Uma tabelinha "sem as compras × com as compras" (o fim dos meses e as faturas). */
@Composable
private fun ColumnScope.CompareTable(rows: List<Triple<String, Long, Long>>, money: (Long) -> String) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Spacer(Modifier.weight(1.3f))
        listOf(R.string.sim_col_without, R.string.sim_col_with).forEach {
            Text(Res.s(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
        }
    }
    rows.forEach { (label, without, with) ->
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label.capFirst(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1.3f))
            Text(money(without), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.End, color = if (without < 0) CryoTheme.colors.expense else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text(money(with), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, color = if (with < 0) CryoTheme.colors.expense else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        }
    }
}

/** O orçamento de uma categoria (ou o Geral) no mês da compra: sem e com as compras, e quanto sobra ou passa. */
@Composable
private fun BudgetLine(b: SimBudget, l: Ledger, money: (Long) -> String) {
    val name = if (b.categoryId == GeneralBudget.ID) Res.s(R.string.budget_general) else l.category[b.categoryId]?.name.orEmpty()
    val over = b.after > b.limit
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(Res.s(R.string.sim_budget_title, name, Dates.monthInSentence(b.ym)).capFirst(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(Res.s(R.string.sim_budget_before, money(b.before), money(b.limit)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            if (over) Res.s(R.string.sim_budget_over, money(b.after), money(b.limit), money(b.after - b.limit))
            else Res.s(R.string.sim_budget_left, money(b.after), money(b.limit), money(b.limit - b.after)),
            style = MaterialTheme.typography.bodySmall, color = if (over) CryoTheme.colors.expense else CryoTheme.colors.income,
        )
    }
}

/**
 * RF-SIM-01 e 03: a folha de uma compra (o nome, o valor, como pagar, as parcelas, o preço à vista, o mês e a categoria) e,
 * quando a pessoa decide, "Lançar" ou "Virar conta fixa" (o formulário já preenchido; nada é salvo aqui).
 */
@Composable
private fun PurchaseSheet(
    initial: SimPurchase, isNew: Boolean, l: Ledger, main: Long?,
    onDone: (SimPurchase) -> Unit, onRemove: (SimPurchase) -> Unit,
    onLaunch: (SimPurchase) -> Unit, onBill: (SimPurchase) -> Unit, onDismiss: () -> Unit,
) {
    val today = l.today
    var name by rememberSaveable(initial.key) { mutableStateOf(initial.name) }
    var amount by rememberSaveable(initial.key) { mutableLongStateOf(initial.amount) }
    var cash by rememberSaveable(initial.key) { mutableLongStateOf(initial.cashPrice) }
    var parts by rememberSaveable(initial.key) { mutableIntStateOf(initial.parts) }
    var monthKey by rememberSaveable(initial.key) { mutableIntStateOf(maxOf(initial.month, today.ym()).let { it.year * 100 + it.monthValue }) }
    var cat by rememberSaveable(initial.key) { mutableStateOf(initial.categoryId) }
    // Como pagar, num número para sobreviver a girar o celular como os outros campos (ERR-087): positivo = conta,
    // negativo = cartão, zero = nenhum.
    var sourceCode by rememberSaveable(initial.key) {
        mutableLongStateOf(
            initial.cardId?.takeIf { l.card[it]?.archived == false }?.let { -it } ?: initial.accountId ?: main ?: 0L,
        )
    }
    val source: Source? = when {
        sourceCode > 0 -> Source.Acc(sourceCode)
        sourceCode < 0 -> Source.Card(-sourceCode)
        else -> null
    }
    val month = YearMonth.of(monthKey / 100, monthKey % 100)
    fun current() = initial.copy(
        name = name.trim(), amount = amount, cashPrice = if (parts > 1) cash else 0L, installments = parts, month = month,
        categoryId = cat, cardId = (source as? Source.Card)?.id, accountId = (source as? Source.Acc)?.id,
        on = if (isNew) true else initial.on,
    )

    CryoSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            PurchaseSheetContent(
                isNew = isNew, l = l, p = current(),
                name = name, onName = { name = it },
                amount = amount, onAmount = { amount = it },
                source = source, onSource = { sourceCode = if (it is Source.Card) -it.id else (it as Source.Acc).id },
                parts = parts, onParts = { parts = it },
                cash = cash, onCash = { cash = it },
                month = month, onMonth = { monthKey = it.year * 100 + it.monthValue },
                cat = cat, onCat = { cat = it },
                onDone = { onDone(current()) }, onRemove = { onRemove(initial) }, onLaunch = onLaunch, onBill = onBill,
            )
        }
    }
}

/**
 * O que a folha de uma compra mostra (RF-SIM-01 e 03), sem guardar nada: a `PurchaseSheet` guarda os campos, e a
 * demonstração de "Simular compras" (RF-GUI-09) desenha estas mesmas peças no instante do filme. [p] é a compra como
 * está agora (para "Lançar" e "Virar conta fixa"). [nameTyping]: só nas demonstrações, o campo do nome com a cor de
 * quando está sendo escrito (a cena não recebe foco de verdade).
 */
@Composable
internal fun ColumnScope.PurchaseSheetContent(
    isNew: Boolean, l: Ledger, p: SimPurchase,
    name: String, onName: (String) -> Unit,
    amount: Long, onAmount: (Long) -> Unit,
    source: Source?, onSource: (Source) -> Unit,
    parts: Int, onParts: (Int) -> Unit,
    cash: Long, onCash: (Long) -> Unit,
    month: YearMonth, onMonth: (YearMonth) -> Unit,
    cat: Long?, onCat: (Long) -> Unit,
    onDone: () -> Unit, onRemove: () -> Unit,
    onLaunch: (SimPurchase) -> Unit, onBill: (SimPurchase) -> Unit,
    nameTyping: Boolean = false,
) {
    val today = l.today
    Text(Res.s(if (isNew) R.string.sim_sheet_new else R.string.sim_sheet_edit), style = MaterialTheme.typography.titleLarge)
    Text(Res.s(R.string.sim_sheet_hint), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
    OutlinedTextField(
        name, onName, label = { Text(Res.s(R.string.sim_name)) }, placeholder = { Text(Res.s(R.string.sim_name_hint)) },
        singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        colors = if (nameTyping) typingColors() else OutlinedTextFieldDefaults.colors(),
        modifier = Modifier.fillMaxWidth().demoMark("name"),
    )
    Spacer(Modifier.height(12.dp))
    AmountField(amount, onAmount, label = Res.s(R.string.sim_amount), modifier = Modifier.demoMark("amount"))

    FieldLabel(Res.s(R.string.sim_pay_with))
    Column(Modifier.demoMark("chips")) {
        SourceChips(l.activeAccounts, l.activeCards, source, onSource)
        val card = (source as? Source.Card)?.let { l.card[it.id] }
        Spacer(Modifier.height(8.dp))
        Stepper(
            parts, onParts, 1..PurchaseSim.MAX_PARTS,
            Res.s(if (card != null) R.string.tx_parcelas else R.string.sim_parts_account),
            modifier = Modifier.demoMark("stepper"),
            format = { if (it == 1) Res.s(R.string.tx_vista) else Res.s(R.string.bill_installments_n, it) },
        )
        if (card != null) {
            val inv = CardMath.invoiceFor(card, PurchaseSim.dateOf(today, month))
            val per = if (parts > 1 && amount > 0) Res.s(R.string.tx_1x, parts, Money.format(CardMath.split(amount, parts).last())) else ""
            Text(
                Res.s(R.string.tx_entra_fatura_vence, Dates.monthInSentence(inv), Dates.short(CardMath.dueDate(card, inv)), per),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
    if (parts > 1) {
        Spacer(Modifier.height(12.dp))
        AmountField(cash, onCash, label = Res.s(R.string.bill_cash_price))
    }

    FieldLabel(Res.s(R.string.sim_month))
    val last = today.ym().plusMonths((PurchaseSim.MONTHS_AHEAD - 1).toLong())
    MonthSelector(
        Dates.monthYear(month, today),
        onPrev = { if (month.isAfter(today.ym())) onMonth(month.minusMonths(1)) },
        onNext = { if (month.isBefore(last)) onMonth(month.plusMonths(1)) },
        nextEnabled = month.isBefore(last),
        prevEnabled = month.isAfter(today.ym()),
    )

    FieldLabel(Res.s(R.string.plan_categoria))
    CategoryGrid(l.categories(CategoryKind.EXPENSE), cat, { onCat(it.id) })

    Spacer(Modifier.height(20.dp))
    CryoButton(onClick = onDone, enabled = amount > 0, modifier = Modifier.fillMaxWidth().height(56.dp).demoMark("addThis")) {
        Text(Res.s(if (isNew) R.string.sim_add_this else R.string.sim_done))
    }
    if (amount > 0) {
        // RF-SIM-03: quando a pessoa decide. O formulário abre preenchido; só lá algo é salvo.
        FieldLabel(Res.s(R.string.sim_decided))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (p.canLaunch) OutlinedButton(onClick = { onLaunch(p) }, modifier = Modifier.weight(1f)) { Text(Res.s(R.string.sim_launch), maxLines = 1, overflow = TextOverflow.Ellipsis) }
            OutlinedButton(onClick = { onBill(p) }, modifier = Modifier.weight(1f)) { Text(Res.s(R.string.sim_to_bill), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
        Text(
            Res.s(if (p.canLaunch) R.string.sim_decided_hint else R.string.sim_decided_hint_carne),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp),
        )
    }
    if (!isNew) {
        TextButton(onClick = onRemove, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)) {
            Text(Res.s(R.string.sim_remove), color = MaterialTheme.colorScheme.error)
        }
    }
}
