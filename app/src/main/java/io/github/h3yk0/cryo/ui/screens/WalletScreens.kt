// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.runtime.LaunchedEffect
import io.github.h3yk0.cryo.domain.CashWallet
import io.github.h3yk0.cryo.ui.components.ToneNotice
import io.github.h3yk0.cryo.ui.components.keyboardSpace
import io.github.h3yk0.cryo.ui.components.TileButton
import io.github.h3yk0.cryo.domain.AccountStatement
import io.github.h3yk0.cryo.domain.TxSearch
import io.github.h3yk0.cryo.domain.ymOf
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.ym
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import io.github.h3yk0.cryo.ui.components.FlatItem
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.ExperimentalMaterial3Api
import io.github.h3yk0.cryo.domain.Num
import kotlin.math.roundToInt
import io.github.h3yk0.cryo.domain.engine.Returns
import io.github.h3yk0.cryo.ui.components.rememberEngine
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RequestQuote
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Investment
import io.github.h3yk0.cryo.data.db.InvestmentKind
import io.github.h3yk0.cryo.data.db.InvestmentYield
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.Invoice
import io.github.h3yk0.cryo.domain.InvoiceStatus
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.AccountChips
import io.github.h3yk0.cryo.ui.components.AmountField
import io.github.h3yk0.cryo.ui.components.ColorChooser
import io.github.h3yk0.cryo.ui.components.ConfirmDialog
import io.github.h3yk0.cryo.ui.components.CryoCard
import io.github.h3yk0.cryo.ui.components.CryoListRow
import io.github.h3yk0.cryo.ui.components.CryoSection
import io.github.h3yk0.cryo.ui.components.HeroBlock
import io.github.h3yk0.cryo.ui.components.SectionPadding
import io.github.h3yk0.cryo.ui.components.ShortcutItem
import io.github.h3yk0.cryo.ui.components.Shortcuts
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.DateChooser
import io.github.h3yk0.cryo.ui.components.EmptyState
import io.github.h3yk0.cryo.ui.components.FieldLabel
import io.github.h3yk0.cryo.ui.components.IconBadge
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.MoneyText
import io.github.h3yk0.cryo.ui.components.MonthSelector
import io.github.h3yk0.cryo.ui.components.Pill
import io.github.h3yk0.cryo.ui.components.SectionTitle
import io.github.h3yk0.cryo.ui.components.Stepper
import io.github.h3yk0.cryo.ui.components.SwitchRow
import io.github.h3yk0.cryo.ui.components.TxRow
import io.github.h3yk0.cryo.ui.components.Depth
import io.github.h3yk0.cryo.ui.components.depthCard
import io.github.h3yk0.cryo.ui.components.groupedRow
import io.github.h3yk0.cryo.ui.components.UsageBar
import io.github.h3yk0.cryo.ui.components.accountIcon
import io.github.h3yk0.cryo.ui.components.rememberLedger
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import io.github.h3yk0.cryo.ui.tx.LoadingBox
import java.time.LocalDate
import java.time.YearMonth
import io.github.h3yk0.cryo.ui.components.BottomBarSurface
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoSheet
import io.github.h3yk0.cryo.ui.components.noTabSwipe
import io.github.h3yk0.cryo.ui.components.ArrangeGroup
import io.github.h3yk0.cryo.ui.components.ArrangeSheet
import io.github.h3yk0.cryo.ui.components.Block
import io.github.h3yk0.cryo.ui.components.OrganizeButton
import io.github.h3yk0.cryo.ui.components.arranged
import androidx.compose.foundation.layout.ColumnScope
import io.github.h3yk0.cryo.ui.components.demoMark

/* =============================== Carteira =============================== */

/**
 * TELA-CARTEIRA: a Carteira completa (RF-INI-14). Na 1.4 deixou de ser aba: abre pelo patrimônio e pelas seções do Início.
 * Direção 2.0: o patrimônio em destaque e seções planas com linhas (DS-DIR-01). Desde a 1.9 (RF-PLA-02, LA16), só o
 * patrimônio, as contas e os cartões: os investimentos e as dívidas foram para Planejar, e as linhas deles no patrimônio
 * levam até lá.
 */
@Composable
fun WalletScreen() {
    val l = rememberLedger() ?: return LoadingBox()
    val nav = LocalNav.current
    val walletLayout = LocalSettings.current.layout(io.github.h3yk0.cryo.domain.Layouts.WALLET)
    var organizing by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { CryoTopBar(Res.s(R.string.wallet_carteira), onBack = nav::back) }, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(bottom = 32.dp)) {
            // RF-ORG (1.7, LA8): as partes da Carteira são blocos que a pessoa arruma (os arquivados ficam no fim).
            arranged(walletLayout, listOf(
                Block("patrimonio", Res.s(R.string.home_net_worth)) { item(key = "patrimonio") { WalletWorthCard(l) } },
                Block("contas", Res.s(R.string.home_accounts)) { item(key = "contas") { WalletAccountsSection(l) } },
                Block("cartoes", Res.s(R.string.wallet_cartoes_credito)) { item(key = "cartoes") { WalletCardsSection(l) } },
            ))

            val archived = l.s.accounts.count { it.archived } + l.s.cards.count { it.archived } + l.s.investments.count { it.archived }
            if (archived > 0) {
                item {
                    CryoSection(Res.s(R.string.wallet_arquivados_2, archived), onClick = { nav.go(Routes.WALLET_ARCHIVE) }, divider = false) {
                        Text(
                            Res.s(R.string.wallet_contas_cartoes_investimentos_que_2),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item(key = "organizar") { OrganizeButton(Modifier.padding(horizontal = Depth.Margin, vertical = 12.dp)) { organizing = true } }
        }
    }
    if (organizing) {
        ArrangeSheet(listOf(ArrangeGroup(io.github.h3yk0.cryo.domain.Layouts.WALLET, null, listOf(
            "patrimonio" to Res.s(R.string.home_net_worth),
            "contas" to Res.s(R.string.home_accounts),
            "cartoes" to Res.s(R.string.wallet_cartoes_credito),
        ))), onDismiss = { organizing = false })
    }
}

/*
 * As três partes da Carteira, separadas da tela para as demonstrações do "Aprender o Cryo" (RF-GUI-09) desenharem as
 * mesmas peças com os dados delas. Os toques passam pelo navegador da tela (na demonstração, um que não leva a lugar
 * nenhum); cada linha de conta e de cartão fica marcada para a câmera e o dedo da demonstração (`demoMark`).
 */

/** O patrimônio, o destaque da tela (DS-PROF-02), num cartão. */
@Composable
internal fun WalletWorthCard(l: Ledger) {
    val nav = LocalNav.current
    Column(Modifier.fillMaxWidth().padding(horizontal = Depth.Margin, vertical = 6.dp).depthCard().padding(18.dp)) {
        Text(Res.s(R.string.home_net_worth), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        MoneyText(l.netWorth, style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(12.dp))
        WorthLine(Res.s(R.string.home_accounts), l.totalBalance)
        // RF-PLA-02 (1.9): o patrimônio continua somando tudo; o que mora em Planejar abre a parte de lá
        // (empilhada, para o Voltar trazer de volta à Carteira, RF-GES-04).
        WorthLine(Res.s(R.string.home_investments), l.totalInvestments) { nav.go(Routes.plan(3)) }
        WorthLine(Res.s(R.string.home_goals), l.totalGoals) { nav.go(Routes.plan(2)) }
        // RF-DIV-10 (2.0): o que te devem é seu, só está com outra pessoa; a linha abre "Me devem".
        if (l.totalReceivables != 0L) WorthLine(Res.s(R.string.debt_a_receber), l.totalReceivables) { nav.go(Routes.plan(4, owed = true)) }
        WorthLine(Res.s(R.string.wallet_cartoes_pagar), -l.s.cards.sumOf { l.cardOutstanding(it.id) })
        if (l.totalDebts != 0L) WorthLine(Res.s(R.string.home_shortcut_debts), -l.totalDebts) { nav.go(Routes.plan(4)) }
    }
}

/** As contas à vista, com o saldo de cada uma ("walletAcc<id>"), o "+ Nova" e, com duas ou mais, "Transferir entre contas". */
@Composable
internal fun WalletAccountsSection(l: Ledger) {
    val nav = LocalNav.current
    CryoSection(Res.s(R.string.home_accounts), action = { AddButton(Res.s(R.string.wallet_nova)) { nav.go(Routes.accountEdit()) } }) {
        if (l.activeAccounts.isEmpty()) {
            Text(Res.s(R.string.wallet_nenhuma_conta_ainda), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        l.activeAccounts.forEach { a ->
            val b = l.balance(a.id)
            CryoListRow(
                a.name, Modifier.demoMark("walletAcc${a.id}"),
                subtitle = accountTypeName(a.type) + if (!a.includeInTotal) Res.s(R.string.wallet_fora_total) else "",
                leading = { IconBadge(accountIcon(a.type), Color(a.color)) },
                trailing = { MoneyText(b, style = MaterialTheme.typography.titleSmall, color = if (b < 0) CryoTheme.colors.expense else Color.Unspecified) },
                onClick = { nav.go(Routes.account(a.id)) },
            )
        }
        if (l.activeAccounts.size >= 2) {
            TextButton(onClick = { nav.go(Routes.txNew(TxType.TRANSFER)) }, contentPadding = PaddingValues(horizontal = 0.dp)) {
                Icon(Icons.Rounded.SwapHoriz, null); Spacer(Modifier.width(8.dp)); Text(Res.s(R.string.wallet_transferir_entre_contas))
            }
        }
    }
}

/**
 * Os cartões à vista, cada um com a fatura que pede atenção (a situação e o valor) e o limite usado ("walletCard<id>"), e
 * o "+ Novo".
 */
@Composable
internal fun WalletCardsSection(l: Ledger) {
    val nav = LocalNav.current
    CryoSection(Res.s(R.string.wallet_cartoes_credito), action = { AddButton(Res.s(R.string.wallet_novo)) { nav.go(Routes.cardEdit()) } }) {
        if (l.activeCards.isEmpty()) {
            Text(Res.s(R.string.wallet_nenhum_cartao_cadastrado), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        l.activeCards.forEach { c ->
            val inv = l.focusInvoice(c)
            val st = inv.status(l.today)
            CryoListRow(
                c.name, Modifier.demoMark("walletCard${c.id}"),
                subtitle = invoiceStatusText(st, inv.due, l),
                leading = { IconBadge(Icons.Rounded.CreditCard, Color(c.color)) },
                trailing = { MoneyText(if (st == InvoiceStatus.OPEN) inv.total else inv.remaining, style = MaterialTheme.typography.titleSmall) },
                onClick = { nav.go(Routes.card(c.id)) },
            ) {
                Spacer(Modifier.height(8.dp))
                UsageBar((c.limitAmount - l.availableLimit(c)).toFloat() / c.limitAmount.coerceAtLeast(1), height = 6.dp, baseColor = Color(c.color))
            }
        }
    }
}

/* ====================== Planejar › Investimentos (1.9) ====================== */

/**
 * RF-PLA-01 (1.9, LA16): a parte Investimentos de Planejar (até a 1.8, um bloco da Carteira). O total de hoje com o que
 * rendeu, o rendimento da carteira ao ano (RF-MOT-09) e onde ela pode chegar se continuar como foi (RF-PRV-07); depois cada
 * investimento, o botão de um novo e os arquivados.
 */
@Composable
internal fun InvestmentsPart(l: Ledger) {
    val nav = LocalNav.current
    val hide = LocalSettings.current.hideValues
    val archived = l.s.investments.count { it.archived }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (l.activeInvestments.isEmpty()) {
            item(key = "vazio") {
                EmptyState(Icons.AutoMirrored.Rounded.TrendingUp, Res.s(R.string.plan_inv_empty_title), Res.s(R.string.wallet_cadastre_onde_seu_dinheiro))
            }
        } else {
            item(key = "total") {
                FlatItem {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Text(Res.s(R.string.wallet_total_investido_hoje), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            MoneyText(l.totalInvestments, style = MaterialTheme.typography.headlineSmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Res.s(R.string.home_yield), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            MoneyText(
                                l.totalYield, signed = true, style = MaterialTheme.typography.titleMedium,
                                color = if (l.totalYield >= 0) CryoTheme.colors.income else CryoTheme.colors.expense,
                            )
                        }
                    }
                    // RF-MOT-09: a carteira toda, ao ano, contando cada aporte e resgate na sua data.
                    val portfolio = remember(l) { Returns.of(l, null) }
                    portfolio?.annual?.let {
                        Text(
                            Res.s(R.string.engine_return_portfolio, Num.percent1(it)), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    // RF-PRV-07: onde a carteira pode estar, se continuar como foi (o mais provável dos cenários).
                    rememberEngine()?.portfolioOutlook?.horizons?.lastOrNull()?.let { h ->
                        Text(
                            Res.s(R.string.prv_inv_portfolio, h.years, if (hide) Money.HIDDEN else Money.format(h.mid)),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            items(l.activeInvestments, key = { "i${it.id}" }) { i ->
                val y = l.yieldOf(i.id)
                FlatItem(onClick = { nav.go(Routes.investment(i.id)) }) {
                    CryoListRow(
                        i.name,
                        subtitle = investmentKindName(i.kind),
                        leading = { IconBadge(Icons.AutoMirrored.Rounded.TrendingUp, Color(i.color)) },
                        trailing = {
                            Column(horizontalAlignment = Alignment.End) {
                                MoneyText(l.investmentValue(i.id), style = MaterialTheme.typography.titleSmall)
                                if (y != 0L) MoneyText(y, signed = true, style = MaterialTheme.typography.bodySmall, color = if (y > 0) CryoTheme.colors.income else CryoTheme.colors.expense)
                            }
                        },
                    )
                }
            }
        }
        item(key = "novo") {
            CryoButton(onClick = { nav.go(Routes.investmentEdit()) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(8.dp)); Text(Res.s(R.string.wallet_novo_investimento))
            }
        }
        // Os arquivados continuam juntos na Carteira (contas, cartões e investimentos), com o histórico.
        if (archived > 0) {
            item(key = "arquivados") {
                TileButton(Res.s(R.string.wallet_arquivados_2, archived), Icons.Rounded.Inventory2) { nav.go(Routes.WALLET_ARCHIVE) }
            }
        }
    }
}

/** "+ Nova" / "+ Novo" no título de uma seção. */
@Composable
private fun AddButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick) { Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(4.dp)); Text(label) }
}

/* ============================ Itens arquivados ============================ */

/** Contas, cartões e investimentos arquivados: continuam com o histórico e podem voltar quando quiser. */
@Composable
fun WalletArchiveScreen() {
    val l = rememberLedger() ?: return LoadingBox()
    val nav = LocalNav.current
    val c = LocalContainer.current
    val accounts = l.s.accounts.filter { it.archived }
    val cards = l.s.cards.filter { it.archived }
    val investments = l.s.investments.filter { it.archived }

    Scaffold(topBar = { CryoTopBar(Res.s(R.string.wallet_arquivados), onBack = nav::back) }, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (accounts.isEmpty() && cards.isEmpty() && investments.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Rounded.Inventory2, Res.s(R.string.wallet_nada_arquivado),
                        Res.s(R.string.wallet_contas_cartoes_investimentos_que),
                    )
                }
                return@LazyColumn
            }
            item {
                Text(
                    Res.s(R.string.wallet_itens_arquivados_nao_aparecem),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )
            }
            if (accounts.isNotEmpty()) {
                item { SectionTitle(Res.s(R.string.home_accounts)) }
                items(accounts, key = { "a${it.id}" }) { a ->
                    ArchivedRow(
                        icon = accountIcon(a.type), color = Color(a.color), title = a.name, subtitle = accountTypeName(a.type),
                        value = l.balance(a.id), onClick = { nav.go(Routes.account(a.id)) },
                        onRestore = {
                            c.launch {
                                c.repo.saveAccount(a.copy(archived = false))
                                c.message(Res.s(R.string.wallet_conta_restaurada, a.name), Res.s(R.string.wallet_desfazer)) { c.repo.saveAccount(a.copy(archived = true)) }
                            }
                        },
                    )
                }
            }
            if (cards.isNotEmpty()) {
                item { SectionTitle(Res.s(R.string.wallet_cartoes_credito)) }
                items(cards, key = { "c${it.id}" }) { card ->
                    val owed = l.cardOutstanding(card.id)
                    ArchivedRow(
                        icon = Icons.Rounded.CreditCard, color = Color(card.color), title = card.name,
                        subtitle = if (owed > 0) Res.s(R.string.wallet_ainda_ha_fatura_pagar) else Res.s(R.string.wallet_sem_fatura_aberto),
                        value = if (owed > 0) owed else null, onClick = { nav.go(Routes.card(card.id)) },
                        onRestore = {
                            c.launch {
                                c.repo.saveCard(card.copy(archived = false))
                                c.message(Res.s(R.string.wallet_cartao_restaurado, card.name), Res.s(R.string.wallet_desfazer)) { c.repo.saveCard(card.copy(archived = true)) }
                            }
                        },
                    )
                }
            }
            if (investments.isNotEmpty()) {
                item { SectionTitle(Res.s(R.string.home_investments)) }
                items(investments, key = { "i${it.id}" }) { i ->
                    ArchivedRow(
                        icon = Icons.AutoMirrored.Rounded.TrendingUp, color = Color(i.color), title = i.name,
                        subtitle = investmentKindName(i.kind), value = l.investmentValue(i.id),
                        onClick = { nav.go(Routes.investment(i.id)) },
                        onRestore = {
                            c.launch {
                                c.repo.saveInvestment(i.copy(archived = false))
                                c.message(Res.s(R.string.wallet_restaurado, i.name), Res.s(R.string.wallet_desfazer)) { c.repo.saveInvestment(i.copy(archived = true)) }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchivedRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    subtitle: String,
    value: Long?,
    onClick: () -> Unit,
    onRestore: () -> Unit,
) {
    CryoListRow(
        title, Modifier.padding(horizontal = SectionPadding), subtitle = subtitle,
        leading = { IconBadge(icon, color.copy(alpha = 0.6f)) },
        trailing = {
            FilledTonalButton(onClick = onRestore, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                Icon(Icons.Rounded.Unarchive, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(Res.s(R.string.wallet_restaurar))
            }
        },
        onClick = onClick,
    ) { if (value != null) MoneyText(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 52.dp)) }
}

@Composable
private fun WorthLine(label: String, value: Long, onClick: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        MoneyText(value, style = MaterialTheme.typography.bodyMedium)
        // A setinha diz que a linha leva a outra tela (DS-EXP).
        if (onClick != null) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

fun accountTypeName(t: AccountType) = when (t) {
    AccountType.CHECKING -> Res.s(R.string.wallet_conta_corrente)
    AccountType.SAVINGS -> Res.s(R.string.wallet_poupanca)
    AccountType.CASH -> Res.s(R.string.wallet_dinheiro)
    AccountType.BENEFIT -> Res.s(R.string.wallet_vale_refeicao_alimentacao)
    AccountType.OTHER -> Res.s(R.string.wallet_outra)
}

fun investmentKindName(k: InvestmentKind) = when (k) {
    InvestmentKind.SAVINGS -> Res.s(R.string.wallet_poupanca)
    InvestmentKind.FIXED_INCOME -> Res.s(R.string.wallet_renda_fixa_cdb_lci)
    InvestmentKind.TREASURY -> Res.s(R.string.wallet_tesouro_direto)
    InvestmentKind.STOCKS -> Res.s(R.string.wallet_acoes)
    InvestmentKind.REITS -> Res.s(R.string.wallet_fundos_imobiliarios)
    InvestmentKind.FUNDS -> Res.s(R.string.wallet_fundos_investimento)
    InvestmentKind.CRYPTO -> Res.s(R.string.wallet_criptomoedas)
    InvestmentKind.PENSION -> Res.s(R.string.wallet_previdencia)
    InvestmentKind.OTHER -> Res.s(R.string.wallet_outro)
}

/* ========================= Folha de valor genérica ========================= */

/** Folha simples para ações com dinheiro: pagar fatura, aportar, resgatar, guardar... */
@Composable
fun MoneyActionSheet(
    title: String,
    subtitle: String?,
    initialAmount: Long,
    l: Ledger,
    accountLabel: String?,
    initialAccount: Long?,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (amount: Long, accountId: Long?, date: LocalDate) -> Unit,
    amountLabel: String = Res.s(R.string.amount_label),
    showDate: Boolean = true,
    allowZero: Boolean = false,
    /** RF-FIX-11: com os três, a folha ganha a chave "não mexer no saldo de nenhuma conta" (pago por fora). */
    offLabel: String? = null,
    offHint: String? = null,
    onConfirmOff: ((amount: Long, date: LocalDate) -> Unit)? = null,
) {
    var amount by remember { mutableLongStateOf(initialAmount) }
    // ERR-111 (RF-CON-06): a conta que vem escolhida é sempre uma das que a folha mostra. A conta do cartão, da conta fixa
    // ou a principal pode ter sido arquivada: as escolhas só mostram as contas à vista, então ela viria escolhida sem a
    // pessoa ver nenhuma marcada, e o pagamento sairia de uma conta escondida (o saldo à vista não mudava).
    val main = LocalSettings.current.defaultAccountId
    var acc by remember { mutableStateOf(l.sheetAccount(initialAccount, main)) }
    var date by remember { mutableStateOf(l.today) }
    var off by remember { mutableStateOf(false) }
    CryoSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 20.dp).padding(bottom = 28.dp),
        ) {
            MoneyActionContent(
                title, subtitle, l,
                amount = amount, onAmount = { amount = it }, amountLabel = amountLabel,
                accountLabel = accountLabel, acc = acc, onAcc = { acc = it },
                offLabel = offLabel.takeIf { onConfirmOff != null }, offHint = offHint, off = off, onOff = { off = it },
                showDate = showDate, date = date, onDate = { date = it },
                confirmLabel = confirmLabel,
                canConfirm = (amount > 0 || allowZero && amount == 0L) && (off || accountLabel == null || acc != null),
                onConfirm = { if (off && onConfirmOff != null) onConfirmOff(amount, date) else onConfirm(amount, acc, date) },
                onDismiss = onDismiss,
            )
        }
    }
}

/**
 * ERR-111 (RF-CON-06): a conta que a folha de valor traz escolhida, sempre uma das que ela mostra: [initial] (a do
 * cartão, da conta fixa, da dívida) se ainda está à vista; senão a principal ([main]); senão a primeira à vista.
 */
internal fun Ledger.sheetAccount(initial: Long?, main: Long?): Long? =
    activeAccount(initial) ?: activeAccount(main) ?: activeAccounts.firstOrNull()?.id

/**
 * O que a folha de valor mostra (o título, o valor, a conta, a chave "pago por fora", a data e os botões), sem guardar
 * nada: a `MoneyActionSheet` guarda os campos, e as demonstrações de "Me devem" e do cartão (RF-GUI-09) desenham estas
 * mesmas peças no instante do filme, com o valor e o botão de confirmar marcados para o dedo. [offLabel] null = sem a
 * chave.
 */
@Composable
internal fun ColumnScope.MoneyActionContent(
    title: String, subtitle: String?, l: Ledger,
    amount: Long, onAmount: (Long) -> Unit, amountLabel: String,
    accountLabel: String?, acc: Long?, onAcc: (Long) -> Unit,
    offLabel: String?, offHint: String?, off: Boolean, onOff: (Boolean) -> Unit,
    showDate: Boolean, date: LocalDate, onDate: (LocalDate) -> Unit,
    confirmLabel: String, canConfirm: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit,
    /** RF-GUI-10: só nas demonstrações, com "Esconder valores": o valor aparece escondido (ninguém digita na cena). */
    hideAmount: Boolean = false,
) {
    Text(title, style = MaterialTheme.typography.titleLarge)
    if (subtitle != null) {
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Spacer(Modifier.height(16.dp))
    AmountField(amount, onAmount, label = amountLabel, modifier = Modifier.demoMark("actionAmount"), hidden = hideAmount)
    if (accountLabel != null && !off) {
        FieldLabel(accountLabel)
        AccountChips(l.activeAccounts, acc, onAcc)
    }
    if (offLabel != null) {
        Spacer(Modifier.height(8.dp))
        SwitchRow(offLabel, off, onOff, offHint)
    }
    if (showDate) {
        FieldLabel(Res.s(R.string.wallet_data))
        DateChooser(date, l.today, onDate)
    }
    Spacer(Modifier.height(20.dp))
    CryoButton(
        onClick = onConfirm, enabled = canConfirm,
        modifier = Modifier.fillMaxWidth().height(56.dp).demoMark("actionConfirm"),
    ) { Icon(Icons.Rounded.Check, null); Spacer(Modifier.width(8.dp)); Text(confirmLabel) }
    Spacer(Modifier.height(8.dp))
    OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text(Res.s(R.string.wallet_cancelar)) }
}

/* ================================ Conta ================================ */

@Composable
fun AccountDetailScreen(id: Long) {
    val l = rememberLedger() ?: return LoadingBox()
    val nav = LocalNav.current
    val a = l.account[id] ?: return LoadingBox()
    // RF-CON-08 (1.6, LA2): o extrato da conta, como o do banco: por mês, agrupado por dia, com o saldo depois de cada
    // lançamento e o saldo no fim de cada dia.
    var ymKey by rememberSaveable { mutableStateOf(l.today.ym().key()) }
    val ym = ymOf(ymKey)
    var filter by rememberSaveable { mutableStateOf(0) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val days = remember(l, ymKey) { AccountStatement.month(l, id, ym) }
    val shown = remember(days, filter, query) {
        days.map { d ->
            d.copy(lines = d.lines.filter { line ->
                val t = line.tx
                val okType = when (filter) {
                    1 -> t.type == TxType.EXPENSE
                    2 -> t.type == TxType.INCOME
                    3 -> t.type != TxType.EXPENSE && t.type != TxType.INCOME
                    else -> true
                }
                okType && TxSearch.matches(t, query, t.categoryId?.let { l.category[it]?.name })
            })
        }.filter { it.lines.isNotEmpty() }
    }
    Scaffold(
        topBar = {
            CryoTopBar(a.name, onBack = nav::back, actions = {
                IconButton(onClick = { searching = !searching; if (!searching) query = "" }) {
                    Icon(if (searching) Icons.Rounded.Close else Icons.Rounded.Search, if (searching) Res.s(R.string.txs_fechar_busca) else Res.s(R.string.txs_buscar))
                }
                IconButton(onClick = { nav.go(Routes.import(account = id)) }) { Icon(Icons.Rounded.UploadFile, Res.s(R.string.wallet_importar_extrato_desta_conta)) }
                IconButton(onClick = { nav.go(Routes.accountEdit(id)) }) { Icon(Icons.Rounded.Edit, Res.s(R.string.wallet_editar_conta)) }
            })
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).keyboardSpace(), contentPadding = PaddingValues(bottom = 32.dp)) {
            item {
                HeroBlock {
                    Text(Res.s(R.string.wallet_saldo_atual), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    MoneyText(l.balance(id), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(accountTypeName(a.type), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            item {
                Shortcuts(
                    listOf(
                        ShortcutItem(Res.s(R.string.wallet_despesa), Icons.Rounded.Remove) { nav.go(Routes.txNew(TxType.EXPENSE, account = id)) },
                        ShortcutItem(Res.s(R.string.wallet_receita), Icons.Rounded.Add) { nav.go(Routes.txNew(TxType.INCOME, account = id)) },
                        ShortcutItem(Res.s(R.string.home_shortcut_transfer), Icons.Rounded.SwapHoriz) { nav.go(Routes.txNew(TxType.TRANSFER, account = id)) },
                        ShortcutItem(Res.s(R.string.home_shortcut_import), Icons.Rounded.UploadFile) { nav.go(Routes.import(account = id)) },
                    ),
                    Modifier.padding(vertical = 12.dp),
                )
            }
            // RF-CON-09 (1.8, LA4): os cartões pagos por esta conta e "Adicionar cartão de crédito", já com ela para pagar a fatura.
            item(key = "cartoes_da_conta") {
                val cards = l.activeCards.filter { it.payAccountId == id }
                Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (cards.isNotEmpty()) {
                        SectionTitle(Res.s(R.string.acc_cards_title))
                        cards.forEach { card ->
                            val inv = l.focusInvoice(card)
                            val st = inv.status(l.today)
                            CryoListRow(
                                card.name,
                                subtitle = invoiceStatusText(st, inv.due, l),
                                leading = { IconBadge(Icons.Rounded.CreditCard, Color(card.color)) },
                                trailing = { MoneyText(if (st == InvoiceStatus.OPEN) inv.total else inv.remaining, style = MaterialTheme.typography.titleSmall) },
                                onClick = { nav.go(Routes.card(card.id)) },
                            )
                        }
                    }
                    TileButton(Res.s(R.string.acc_add_card), Icons.Rounded.CreditCard, subtitle = Res.s(R.string.acc_add_card_sub)) {
                        nav.go(Routes.cardEdit(account = id))
                    }
                }
            }
            item { SectionTitle(Res.s(R.string.acc_extrato), Modifier.padding(horizontal = 16.dp)) }
            if (searching) {
                item {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        label = { Text(Res.s(R.string.txs_buscar_nome_valor)) },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }
            item {
                MonthSelector(
                    Dates.monthYear(ym, l.today),
                    onPrev = { ymKey = ym.minusMonths(1).key() }, onNext = { ymKey = ym.plusMonths(1).key() },
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
            item {
                Row(
                    Modifier.fillMaxWidth().noTabSwipe().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(R.string.txs_tudo, R.string.txs_saidas, R.string.txs_entradas, R.string.txs_transferencias_outros).forEachIndexed { i, res ->
                        FilterChip(selected = filter == i, onClick = { filter = i }, label = { Text(Res.s(res)) })
                    }
                }
            }
            if (shown.isEmpty()) {
                item {
                    Text(
                        if (query.isNotBlank()) Res.s(R.string.txs_nada_encontrado) else Res.s(R.string.wallet_nada_por_aqui_ainda),
                        Modifier.padding(horizontal = 20.dp, vertical = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            shown.forEach { day ->
                item(key = "d${day.date}") { AccountDayHeader(day, l) }
                itemsIndexed(day.lines, key = { _, line -> line.tx.id }) { i, line ->
                    TxRow(
                        line.tx, l, onClick = { nav.go(Routes.txEdit(line.tx.id)) }, showSource = false,
                        balanceAfter = line.balanceAfter, missing = line.missing, modifier = Modifier.groupedRow(i, day.lines.size),
                    )
                }
            }
        }
    }
}

/** RF-CON-08: o dia e o saldo da conta no fim dele (previsto, num dia que ainda não chegou). */
@Composable
private fun AccountDayHeader(day: AccountStatement.Day, l: Ledger) {
    val hide = LocalSettings.current.hideValues
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            Dates.dayHeader(day.date, l.today), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f).semantics { heading() },
        )
        Text(
            Res.s(R.string.acc_fim_do_dia, if (hide) Money.HIDDEN else Money.format(day.endBalance)),
            style = MaterialTheme.typography.labelLarge,
            color = if (day.endBalance < 0) CryoTheme.colors.expense else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun AccountEditorScreen(id: Long?) {
    val l = rememberLedger() ?: return LoadingBox()
    val c = LocalContainer.current
    val nav = LocalNav.current
    val settings = LocalSettings.current
    val existing = id?.let { l.account[it] }
    val currentBalance = existing?.let { l.balance(it.id) } ?: 0L
    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var type by rememberSaveable { mutableStateOf(existing?.type ?: AccountType.CHECKING) }
    var balance by rememberSaveable { mutableLongStateOf(kotlin.math.abs(currentBalance)) }
    var negative by rememberSaveable { mutableStateOf(currentBalance < 0) }
    var color by rememberSaveable { mutableIntStateOf(existing?.color ?: Palette.pick(l.s.accounts.size + 5)) }
    var inTotal by rememberSaveable { mutableStateOf(existing?.includeInTotal ?: true) }
    var isDefault by rememberSaveable { mutableStateOf(existing != null && settings.defaultAccountId == existing.id) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    // RF-CON-10 (LA14 da 1.9, ERR-081): a carteira de dinheiro nunca fica negativa, então não tem a escolha de negativo. Ao
    // virar carteira, o campo mostra o saldo dela pela regra da carteira.
    val cash = type == AccountType.CASH
    val cashNow = remember(l, cash) { existing?.takeIf { cash }?.let { CashWallet.balance(it.initialBalance, l.s.txs, it.id, l.today) } }
    LaunchedEffect(cash) {
        if (cash && negative) { negative = false; balance = cashNow ?: 0L }
    }
    val target = if (negative && !cash) -balance else balance
    // Corrigir o saldo da carteira: o saldo inicial que chega ao saldo novo; quando nenhum chega (a carteira ficou vazia e
    // depois entrou mais do que o saldo novo), uma saída "Ajuste do saldo" hoje, avisada antes de salvar.
    val cashChange = cash && existing != null && cashNow != null && target != cashNow
    val cashInitial = remember(l, cashChange, target) { if (cashChange) CashWallet.initialFor(target, l.s.txs, existing!!.id, l.today) else null }
    val cashAdjust = if (cashChange && cashInitial == null) CashWallet.adjustment(cashNow!!, target) else 0L

    EditorScaffold(
        title = if (existing == null) Res.s(R.string.wallet_nova_conta) else Res.s(R.string.wallet_editar_conta),
        canSave = name.isNotBlank(),
        onSave = {
            val initial = when {
                existing == null -> target
                cash -> cashInitial ?: existing.initialBalance
                // Conta de banco: o saldo inicial que, com os lançamentos até hoje, dá o saldo novo (a soma de sempre).
                else -> target - l.s.txs.sumOf { t -> if (t.date.isAfter(l.today)) 0L else AccountStatement.effect(t, existing.id) }
            }
            val acc = (existing ?: Account(name = name, color = color)).copy(
                name = name.trim(), type = type, initialBalance = initial, color = color, includeInTotal = inTotal,
            )
            val adjust = cashAdjust
            c.launch {
                val newId = c.repo.saveAccount(acc)
                if (adjust > 0) {
                    c.repo.saveTx(Tx(type = TxType.EXPENSE, amount = adjust, date = l.today, description = Res.s(R.string.wallet_cash_adjust_name), accountId = newId))
                }
                if (isDefault) c.settings.setDefaultAccount(newId) else if (settings.defaultAccountId == existing?.id) c.settings.setDefaultAccount(null)
            }
            nav.back()
        },
        onDelete = existing?.let { { confirmDelete = true } },
    ) {
        OutlinedTextField(
            name, { name = it }, label = { Text(Res.s(R.string.wallet_nome_conta)) }, singleLine = true, placeholder = { Text(Res.s(R.string.wallet_ex_nubank_carteira_caixa)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth(),
        )
        FieldLabel(Res.s(R.string.wallet_tipo))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccountType.entries.forEach { t ->
                FilterChip(selected = type == t, onClick = { type = t }, label = { Text(accountTypeName(t)) })
            }
        }
        FieldLabel(if (existing == null) Res.s(R.string.wallet_saldo_atual) else Res.s(R.string.wallet_saldo_atual_corrigir))
        AmountField(balance, { balance = it }, label = if (negative && !cash) Res.s(R.string.wallet_saldo_negativo) else Res.s(R.string.wallet_saldo))
        if (cash) {
            Text(
                Res.s(R.string.wallet_cash_rule), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )
            if (cashAdjust > 0) {
                val hide = settings.hideValues
                ToneNotice(
                    Icons.Rounded.Info,
                    Res.s(R.string.wallet_cash_adjust_note, if (hide) Money.HIDDEN else Money.format(target), if (hide) Money.HIDDEN else Money.format(cashAdjust)),
                    CryoTheme.tones.info, Modifier.padding(top = 10.dp),
                )
            }
        } else {
            SwitchRow(Res.s(R.string.wallet_saldo_esta_negativo), negative, { negative = it }, Res.s(R.string.wallet_use_se_conta_estiver))
        }
        FieldLabel(Res.s(R.string.wallet_cor))
        ColorChooser(color) { color = it }
        Spacer(Modifier.height(8.dp))
        SwitchRow(Res.s(R.string.wallet_somar_saldo_total), inTotal, { inTotal = it }, Res.s(R.string.wallet_desligue_para_contas_que))
        SwitchRow(Res.s(R.string.wallet_conta_principal), isDefault, { isDefault = it }, Res.s(R.string.wallet_usada_quando_voce_nao))
        if (existing != null) {
            SwitchRow(Res.s(R.string.wallet_arquivar_conta), existing.archived, { v ->
                c.launch { c.repo.saveAccount(existing.copy(archived = v)) }
            }, Res.s(R.string.wallet_some_das_listas_mas))
        }
    }
    if (confirmDelete && existing != null) {
        ConfirmDialog(
            Res.s(R.string.wallet_apagar_conta), Res.s(R.string.wallet_so_possivel_apagar_contas),
            Res.s(R.string.wallet_apagar), onConfirm = {
                confirmDelete = false
                c.launch {
                    if (c.repo.deleteAccount(existing)) c.message(Res.s(R.string.wallet_conta_apagada)) else c.message(Res.s(R.string.wallet_esta_conta_tem_movimentacoes))
                }
                nav.back()
            }, onDismiss = { confirmDelete = false },
        )
    }
}

/** Estrutura padrão das telas de cadastro: barra superior, conteúdo rolável e botão Salvar fixo embaixo. */
@Composable
fun EditorScaffold(
    title: String,
    canSave: Boolean,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null,
    saveLabel: String = Res.s(R.string.wallet_salvar),
    content: @Composable () -> Unit,
) {
    val nav = LocalNav.current
    Scaffold(
        topBar = {
            CryoTopBar(title, onBack = nav::back, actions = {
                if (onDelete != null) TextButton(onClick = onDelete) { Text(Res.s(R.string.wallet_apagar), color = MaterialTheme.colorScheme.error) }
            })
        },
        bottomBar = {
            BottomBarSurface {
                CryoButton(
                    onClick = onSave, enabled = canSave,
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(16.dp).height(56.dp),
                ) { Icon(Icons.Rounded.Check, null); Spacer(Modifier.width(8.dp)); Text(saveLabel) }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}

/* ================================ Cartão ================================ */

@Composable
fun CardDetailScreen(id: Long) {
    val l = rememberLedger() ?: return LoadingBox()
    val nav = LocalNav.current
    val c = LocalContainer.current
    val card = l.card[id] ?: return LoadingBox()
    var ymKey by rememberSaveable { mutableStateOf(l.focusInvoice(card).ym.let { it.year * 100 + it.monthValue }) }
    val ym = YearMonth.of(ymKey / 100, ymKey % 100)
    val inv = l.invoice(card, ym)
    val st = inv.status(l.today)
    var paying by rememberSaveable { mutableStateOf(false) }
    var adjusting by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CryoTopBar(Res.s(R.string.home_card_title, card.name), onBack = nav::back, actions = {
                CardBarActions(onImport = { nav.go(Routes.import(card = id)) }, onEdit = { nav.go(Routes.cardEdit(id)) })
            })
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(bottom = 32.dp)) {
            item {
                MonthSelector(
                    invoiceTitle(ym, l.today),
                    onPrev = { ymKey = ym.minusMonths(1).let { it.year * 100 + it.monthValue } },
                    onNext = { ymKey = ym.plusMonths(1).let { it.year * 100 + it.monthValue } },
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
            item { InvoiceHero(inv, st, onPay = { paying = true }) }
            item { CardLimit(card, used = card.limitAmount - l.availableLimit(card), available = l.availableLimit(card)) }
            item {
                CardActions(
                    onBuy = { nav.go(Routes.txNew(TxType.EXPENSE, card = id, invoice = ymKey)) },
                    onRefund = { nav.go(Routes.txNew(TxType.INCOME, card = id, invoice = ymKey)) },
                    onAdjust = { adjusting = true },
                )
            }
            item { SectionTitle(Res.s(R.string.wallet_compras_desta_fatura), Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) }
            if (inv.items.isEmpty()) {
                item { Text(Res.s(R.string.wallet_nenhuma_compra_nesta_fatura), Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            val purchases = inv.items.sortedByDescending { it.date }
            itemsIndexed(purchases, key = { _, t -> t.id }) { i, t -> TxRow(t, l, onClick = { nav.go(Routes.txEdit(t.id)) }, showDate = true, modifier = Modifier.groupedRow(i, purchases.size)) }
            val payments = l.s.txs.filter { it.type == TxType.CARD_PAYMENT && it.cardId == id && it.invoiceYm == ymKey }
            if (payments.isNotEmpty()) {
                item { SectionTitle(Res.s(R.string.wallet_pagamentos), Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) }
                itemsIndexed(payments, key = { _, t -> "p${t.id}" }) { i, t -> TxRow(t, l, onClick = { nav.go(Routes.txEdit(t.id)) }, showDate = true, modifier = Modifier.groupedRow(i, payments.size)) }
            }
        }
    }
    if (adjusting) {
        MoneyActionSheet(
            title = Res.s(R.string.card_adjust_title), subtitle = Res.s(R.string.card_adjust_hint),
            initialAmount = inv.total.coerceAtLeast(0), l = l, accountLabel = null, initialAccount = null,
            confirmLabel = Res.s(R.string.card_adjust), amountLabel = Res.s(R.string.card_adjust_amount),
            showDate = false, allowZero = true,
            onDismiss = { adjusting = false },
            onConfirm = { amount, _, _ ->
                adjusting = false
                c.launch {
                    // O ajuste fica dentro do período da fatura (o dia antes do fechamento), ou hoje se ela ainda está aberta.
                    val day = minOf(l.today, inv.closing.minusDays(1))
                    val made = c.repo.adjustInvoice(card, ym, inv.total, amount, day)
                    if (made == null) c.message(Res.s(R.string.card_adjust_same))
                    else c.message(Res.s(R.string.card_adjust_done, Money.format(amount)), Res.s(R.string.wallet_desfazer)) { c.repo.deleteTx(made) }
                }
            },
        )
    }
    if (paying) {
        MoneyActionSheet(
            title = Res.s(R.string.wallet_pagar_fatura), subtitle = Res.s(R.string.wallet_fatura, Dates.monthInSentence(ym), card.name),
            initialAmount = (inv.total - inv.paid).coerceAtLeast(0), l = l, accountLabel = Res.s(R.string.wallet_pagar_com_conta),
            initialAccount = card.payAccountId ?: LocalSettings.current.defaultAccountId, confirmLabel = Res.s(R.string.wallet_confirmar_pagamento),
            onDismiss = { paying = false },
            onConfirm = { amount, acc, date ->
                paying = false
                c.launch {
                    c.repo.payInvoice(card, ym, amount, acc!!, date)
                    c.message(Res.s(R.string.wallet_pagamento_registrado, Money.format(amount)))
                }
            },
        )
    }
}

/*
 * As peças da tela do cartão, separadas dela para a demonstração do cartão (RF-GUI-09) desenhar as mesmas, com os dados
 * dela; os toques e as marcas para o dedo vêm de quem chama.
 */

/** O nome da fatura do mês [ym] no seletor da tela do cartão ("Fatura de dezembro"; o ano só quando não é o de hoje). */
internal fun invoiceTitle(ym: YearMonth, today: LocalDate): String = Res.s(R.string.wallet_fatura_2, Dates.monthYearInSentence(ym, today))

/** Os botões da barra de cima da tela do cartão: importar a fatura e editar o cartão. */
@Composable
internal fun CardBarActions(onImport: () -> Unit, onEdit: () -> Unit) {
    IconButton(onClick = onImport) { Icon(Icons.Rounded.UploadFile, Res.s(R.string.wallet_importar_fatura_deste_cartao)) }
    IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, Res.s(R.string.wallet_editar_cartao)) }
}

/**
 * O alto da fatura (DS-COMP-19): o total, a situação, quando fecha e quando vence, o que já foi pago e o "Pagar fatura"
 * enquanto o total passa do que foi pago ([payModifier] marca o botão).
 */
@Composable
internal fun InvoiceHero(inv: Invoice, st: InvoiceStatus, onPay: () -> Unit, modifier: Modifier = Modifier, payModifier: Modifier = Modifier) {
    HeroBlock(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Res.s(R.string.wallet_total_fatura), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.weight(1f))
            val (pc, pt) = when (st) {
                InvoiceStatus.OPEN -> MaterialTheme.colorScheme.secondary to Res.s(R.string.wallet_aberta)
                InvoiceStatus.CLOSED -> CryoTheme.colors.warning to Res.s(R.string.wallet_fechada)
                InvoiceStatus.PAID -> CryoTheme.colors.income to Res.s(R.string.wallet_paga)
                InvoiceStatus.OVERDUE -> CryoTheme.colors.expense to Res.s(R.string.wallet_vencida)
                InvoiceStatus.EMPTY -> MaterialTheme.colorScheme.outline to Res.s(R.string.wallet_sem_gastos)
            }
            Pill(pt, pc, MaterialTheme.colorScheme.surface)
        }
        MoneyText(inv.total, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(
            Res.s(R.string.wallet_fecha_vence, Dates.short(inv.closing), Dates.short(inv.due)),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        if (inv.paid > 0) {
            // ERR-109 (RF-INI-04): com "Esconder valores", a linha fica (a pessoa vê que pagou uma parte), sem os
            // valores; o leitor de tela diz "Valor escondido" (ACS-04), como o MoneyText.
            val hide = LocalSettings.current.hideValues
            fun line(paid: String, left: String) = Res.s(R.string.wallet_pago, paid) + if (inv.remaining > 0) Res.s(R.string.wallet_falta, left) else ""
            val said = Res.s(R.string.common_valor_escondido)
            Text(
                if (hide) line(Money.HIDDEN, Money.HIDDEN) else line(Money.format(inv.paid), Money.format(inv.remaining)),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.semantics { if (hide) contentDescription = line(said, said) },
            )
        }
        if (inv.remaining > 0 && st != InvoiceStatus.OPEN || (st == InvoiceStatus.OPEN && inv.total > inv.paid)) {
            Spacer(Modifier.height(12.dp))
            CryoButton(onClick = onPay, modifier = Modifier.fillMaxWidth().then(payModifier)) { Text(Res.s(R.string.wallet_pagar_fatura)) }
        }
    }
}

/**
 * O limite do cartão: quanto está usado (as compras e as parcelas que ainda vão cair, menos o que foi pago), a barra e o
 * que está disponível. [ratio] é o que a barra mostra (a demonstração a faz descer junto com o pagamento).
 */
@Composable
internal fun CardLimit(
    card: CreditCard, used: Long, available: Long, modifier: Modifier = Modifier,
    ratio: Float = used.toFloat() / card.limitAmount.coerceAtLeast(1),
) {
    val hide = LocalSettings.current.hideValues
    Column(modifier.padding(horizontal = SectionPadding, vertical = 12.dp)) {
        Row {
            Text(Res.s(R.string.wallet_limite_usado), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            MoneyText(used, style = MaterialTheme.typography.labelLarge)
            Text(Res.s(R.string.amount_of_total, if (hide) Money.HIDDEN else Money.format(card.limitAmount)), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.height(8.dp))
        UsageBar(ratio, baseColor = Color(card.color))
        Text(
            Res.s(R.string.wallet_disponivel_parcelas_futuras_ja, if (hide) Money.HIDDEN else Money.format(available)),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

/** RF-CAR-07 e RF-CAR-11: além da compra, o estorno (crédito na fatura) e o acerto do total com o do banco. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun CardActions(onBuy: () -> Unit, onRefund: () -> Unit, onAdjust: () -> Unit) {
    FlowRow(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton(onClick = onBuy) {
            Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(6.dp)); Text(Res.s(R.string.wallet_nova_compra))
        }
        OutlinedButton(onClick = onRefund) { Text(Res.s(R.string.card_refund)) }
        OutlinedButton(onClick = onAdjust) { Text(Res.s(R.string.card_adjust)) }
    }
}

@Composable
fun CardEditorScreen(id: Long?, presetAccount: Long? = null) {
    val l = rememberLedger() ?: return LoadingBox()
    val c = LocalContainer.current
    val nav = LocalNav.current
    val existing = id?.let { l.card[it] }
    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var limit by rememberSaveable { mutableLongStateOf(existing?.limitAmount ?: 0L) }
    var closing by rememberSaveable { mutableIntStateOf(existing?.closingDay ?: 3) }
    var due by rememberSaveable { mutableIntStateOf(existing?.dueDay ?: 10) }
    var color by rememberSaveable { mutableIntStateOf(existing?.color ?: Palette.pick(l.s.cards.size + 2)) }
    // RF-CON-09 (1.8): aberto de dentro de uma conta, o cartão novo já vem com ela para pagar a fatura (dá para trocar).
    // ERR-111 (RF-CON-06): a conta de pagamento arquivada não vem escolhida (as escolhas só mostram as contas à vista).
    var payAcc by rememberSaveable { mutableStateOf(l.activeAccount(existing?.payAccountId) ?: l.activeAccount(presetAccount) ?: l.activeAccounts.firstOrNull()?.id) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    EditorScaffold(
        title = if (existing == null) Res.s(R.string.wallet_novo_cartao) else Res.s(R.string.wallet_editar_cartao),
        canSave = name.isNotBlank() && limit > 0,
        onSave = {
            val card = (existing ?: CreditCard(name = name, limitAmount = limit, closingDay = closing, dueDay = due, color = color))
                .copy(name = name.trim(), limitAmount = limit, closingDay = closing, dueDay = due, color = color, payAccountId = payAcc)
            c.launch { c.repo.saveCard(card) }
            nav.back()
        },
        onDelete = existing?.let { { confirmDelete = true } },
    ) {
        OutlinedTextField(
            name, { name = it }, label = { Text(Res.s(R.string.wallet_nome_cartao)) }, singleLine = true, placeholder = { Text(Res.s(R.string.wallet_ex_nubank_inter)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), modifier = Modifier.fillMaxWidth(),
        )
        FieldLabel(Res.s(R.string.wallet_limite_total))
        AmountField(limit, { limit = it }, label = Res.s(R.string.wallet_limite))
        FieldLabel(Res.s(R.string.wallet_datas_fatura))
        Stepper(closing, { closing = it }, 1..31, Res.s(R.string.wallet_dia_que_fecha))
        Stepper(due, { due = it }, 1..31, Res.s(R.string.wallet_dia_que_vence))
        Text(
            Res.s(R.string.wallet_compras_feitas_partir_dia),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FieldLabel(Res.s(R.string.wallet_conta_usada_para_pagar))
        AccountChips(l.activeAccounts, payAcc, { payAcc = it })
        FieldLabel(Res.s(R.string.wallet_cor))
        ColorChooser(color) { color = it }
        if (existing != null) {
            Spacer(Modifier.height(8.dp))
            SwitchRow(Res.s(R.string.wallet_arquivar_cartao), existing.archived, { v -> c.launch { c.repo.saveCard(existing.copy(archived = v)) } }, Res.s(R.string.wallet_para_cartoes_cancelados))
        }
    }
    if (confirmDelete && existing != null) {
        ConfirmDialog(
            Res.s(R.string.wallet_apagar_cartao), Res.s(R.string.wallet_so_possivel_apagar_cartoes),
            Res.s(R.string.wallet_apagar), onConfirm = {
                confirmDelete = false
                c.launch { if (c.repo.deleteCard(existing)) c.message(Res.s(R.string.wallet_cartao_apagado)) else c.message(Res.s(R.string.wallet_este_cartao_tem_compras)) }
                nav.back()
            }, onDismiss = { confirmDelete = false },
        )
    }
}

/* ============================= Investimento ============================= */

@Composable
fun InvestmentDetailScreen(id: Long) {
    val l = rememberLedger() ?: return LoadingBox()
    val nav = LocalNav.current
    val c = LocalContainer.current
    val inv = l.investment[id] ?: return LoadingBox()
    var action by rememberSaveable { mutableStateOf<String?>(null) }
    val value = l.investmentValue(id)
    val invested = l.invested(id)
    val y = l.yieldOf(id)
    Scaffold(
        topBar = {
            CryoTopBar(inv.name, onBack = nav::back, actions = {
                IconButton(onClick = { nav.go(Routes.investmentEdit(id)) }) { Icon(Icons.Rounded.Edit, Res.s(R.string.wallet_editar_investimento)) }
            })
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(bottom = 32.dp)) {
            item {
                HeroBlock {
                    Text(Res.s(R.string.wallet_valor_atual), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    MoneyText(value, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(6.dp))
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(Res.s(R.string.wallet_voce_colocou), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            MoneyText(invested, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(Res.s(R.string.home_yield), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MoneyText(y, signed = true, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                if (invested > 0) {
                                    Text(
                                        "  (${io.github.h3yk0.cryo.domain.Num.decimal(y * 100.0 / invested)}%)",
                                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { ReturnCard(l, id) }
            item { InvestOutlookCard(l, id) }
            item {
                FlowRow(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { action = "in" }) { Text(Res.s(R.string.wallet_aportar)) }
                    FilledTonalButton(onClick = { action = "out" }, enabled = value > 0) { Text(Res.s(R.string.wallet_resgatar)) }
                    FilledTonalButton(onClick = { action = "update" }) { Text(Res.s(R.string.wallet_atualizar_valor)) }
                }
            }
            item {
                Text(
                    Res.s(R.string.wallet_dica_vez_quando_olhe),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            item { SectionTitle(Res.s(R.string.wallet_historico), Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) }
            val hist = l.investmentHistory(id)
            if (hist.isEmpty()) item { Text(Res.s(R.string.wallet_sem_movimentacoes_ainda), Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(hist.size) { i ->
                Box(Modifier.groupedRow(i, hist.size)) {
                when (val h = hist[i]) {
                    is Tx -> TxRow(h, l, onClick = { nav.go(Routes.txEdit(h.id)) }, showDate = true)
                    is InvestmentYield -> YieldRow(h, onDelete = {
                        c.launch { c.repo.deleteYield(h); c.message(Res.s(R.string.wallet_atualizacao_removida)) }
                    })
                }
                }
            }
        }
    }
    when (action) {
        "in", "out" -> MoneyActionSheet(
            title = if (action == "in") Res.s(R.string.wallet_aportar_2, inv.name) else Res.s(R.string.wallet_resgatar_2, inv.name),
            subtitle = if (action == "in") Res.s(R.string.wallet_dinheiro_sai_conta_escolhida) else Res.s(R.string.wallet_dinheiro_volta_para_conta),
            initialAmount = 0, l = l, accountLabel = if (action == "in") Res.s(R.string.wallet_sai_conta) else Res.s(R.string.wallet_entra_conta),
            initialAccount = LocalSettings.current.defaultAccountId, confirmLabel = if (action == "in") Res.s(R.string.wallet_aportar) else Res.s(R.string.wallet_resgatar),
            onDismiss = { action = null },
            onConfirm = { amount, acc, date ->
                val type = if (action == "in") TxType.INVEST_IN else TxType.INVEST_OUT
                action = null
                c.launch {
                    c.repo.saveTx(Tx(type = type, amount = amount, date = date, description = if (type == TxType.INVEST_IN) Res.s(R.string.wallet_aporte) else Res.s(R.string.wallet_resgate), accountId = acc, investmentId = id))
                    c.message(if (type == TxType.INVEST_IN) Res.s(R.string.wallet_aporte_registrado) else Res.s(R.string.wallet_resgate_registrado))
                }
            },
        )
        "update" -> MoneyActionSheet(
            title = Res.s(R.string.wallet_atualizar_valor), subtitle = Res.s(R.string.wallet_quanto_vale_hoje_veja),
            initialAmount = value.coerceAtLeast(0), l = l, accountLabel = null, initialAccount = null,
            confirmLabel = Res.s(R.string.wallet_atualizar), amountLabel = Res.s(R.string.wallet_valor_atual),
            onDismiss = { action = null },
            onConfirm = { amount, _, date ->
                action = null
                c.launch {
                    c.repo.updateInvestmentValue(inv, value, amount, date)
                    val diff = amount - value
                    c.message(if (diff >= 0) Res.s(R.string.wallet_rendimento_registrado, Money.format(diff)) else Res.s(R.string.wallet_desvalorizacao_registrada, Money.format(-diff)))
                }
            },
        )
    }
}

@Composable
private fun YieldRow(y: InvestmentYield, onDelete: () -> Unit) {
    var ask by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(Icons.Rounded.Savings, if (y.amount >= 0) CryoTheme.colors.income else CryoTheme.colors.expense)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(if (y.amount >= 0) Res.s(R.string.wallet_rendimento) else Res.s(R.string.wallet_desvalorizacao), style = MaterialTheme.typography.bodyLarge)
            Text(Dates.full(y.date), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        MoneyText(y.amount, signed = true, style = MaterialTheme.typography.titleSmall, color = if (y.amount >= 0) CryoTheme.colors.income else CryoTheme.colors.expense)
        TextButton(onClick = { ask = true }) { Text(Res.s(R.string.wallet_remover)) }
    }
    if (ask) ConfirmDialog(Res.s(R.string.wallet_remover_atualizacao), Res.s(R.string.wallet_valor_investimento_volta_ao), Res.s(R.string.wallet_remover), { ask = false; onDelete() }, { ask = false })
}

@Composable
fun InvestmentEditorScreen(id: Long?) {
    val l = rememberLedger() ?: return LoadingBox()
    val c = LocalContainer.current
    val nav = LocalNav.current
    val existing = id?.let { l.investment[it] }
    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var kind by rememberSaveable { mutableStateOf(existing?.kind ?: InvestmentKind.FIXED_INCOME) }
    var color by rememberSaveable { mutableIntStateOf(existing?.color ?: Palette.pick(l.s.investments.size + 4)) }
    var initial by rememberSaveable { mutableLongStateOf(0L) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    EditorScaffold(
        title = if (existing == null) Res.s(R.string.wallet_novo_investimento) else Res.s(R.string.wallet_editar_investimento),
        canSave = name.isNotBlank(),
        onSave = {
            val i = (existing ?: Investment(name = name, color = color)).copy(name = name.trim(), kind = kind, color = color)
            c.launch {
                val newId = c.repo.saveInvestment(i)
                if (existing == null && initial > 0) {
                    c.repo.saveTx(Tx(type = TxType.INVEST_IN, amount = initial, date = l.today, description = Res.s(R.string.wallet_saldo_inicial), investmentId = newId))
                }
            }
            nav.back()
        },
        onDelete = existing?.let { { confirmDelete = true } },
    ) {
        OutlinedTextField(
            name, { name = it }, label = { Text(Res.s(R.string.wallet_nome)) }, singleLine = true, placeholder = { Text(Res.s(R.string.wallet_ex_tesouro_selic_cdb)) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), modifier = Modifier.fillMaxWidth(),
        )
        FieldLabel(Res.s(R.string.wallet_tipo))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InvestmentKind.entries.forEach { k -> FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(investmentKindName(k)) }) }
        }
        if (existing == null) {
            FieldLabel(Res.s(R.string.wallet_quanto_ja_tem_investido))
            AmountField(initial, { initial = it }, label = Res.s(R.string.wallet_valor_atual))
            Text(
                Res.s(R.string.wallet_esse_valor_nao_sai),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FieldLabel(Res.s(R.string.wallet_cor))
        ColorChooser(color) { color = it }
        if (existing != null) {
            Spacer(Modifier.height(8.dp))
            SwitchRow(Res.s(R.string.wallet_arquivar), existing.archived, { v -> c.launch { c.repo.saveInvestment(existing.copy(archived = v)) } }, Res.s(R.string.wallet_para_investimentos_encerrados))
        }
    }
    if (confirmDelete && existing != null) {
        ConfirmDialog(
            Res.s(R.string.wallet_apagar_investimento),
            Res.s(R.string.wallet_aportes_resgates_dele_tambem),
            Res.s(R.string.wallet_apagar), onConfirm = {
                confirmDelete = false
                c.launch { c.repo.deleteInvestment(existing); c.message(Res.s(R.string.wallet_investimento_apagado)) }
                nav.back(); nav.back()
            }, onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
fun EmptyWallet() {
    EmptyState(Icons.Rounded.Savings, Res.s(R.string.wallet_nada_aqui), Res.s(R.string.wallet_cadastre_suas_contas_para))
}


/**
 * RF-MOT-09: quanto o investimento rende ao ano de verdade (TIR com as datas de cada aporte e resgate) e, se a pessoa
 * informou a inflação, quanto rende acima dela. Sem internet não há índice: a inflação é digitada pela pessoa.
 */
@OptIn(ExperimentalMaterial3Api::class)
/**
 * RF-PRV-07: o investimento "se continuar como foi": a rentabilidade do próprio investimento, o sobe e desce e onde ele
 * pode estar em 1, 3 e 5 anos com os aportes de sempre. É o passado projetado, nunca promessa (o texto diz isso).
 */
@Composable
private fun InvestOutlookCard(l: Ledger, id: Long) {
    val o = rememberEngine()?.investOutlook?.get(id) ?: return
    val hide = LocalSettings.current.hideValues
    fun money(v: Long) = if (hide) Money.HIDDEN else Money.format(v)
    FlatItem(Modifier.padding(horizontal = 16.dp)) {
        Text(Res.s(R.string.prv_inv_title), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (o.horizons.isEmpty()) {
            Text(Res.s(R.string.prv_inv_wait), style = MaterialTheme.typography.bodyMedium)
        } else {
            Text(
                Res.s(R.string.prv_inv_month, Num.percent1(o.monthly)), style = MaterialTheme.typography.titleMedium,
                color = if (o.monthly >= 0) CryoTheme.colors.income else CryoTheme.colors.expense,
            )
            o.volatility?.let {
                Text(
                    Res.s(R.string.prv_inv_swing, Num.percent1(it), Num.percent1(o.maxDrawdown)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            o.horizons.forEach { h ->
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(Res.p(R.plurals.prv_inv_years, h.years, h.years), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    MoneyText(h.mid, style = MaterialTheme.typography.titleSmall)
                }
                Text(
                    Res.s(R.string.engine_between_80, money(h.low), money(h.high)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (o.contribution > 0) Res.s(R.string.prv_inv_contrib, money(o.contribution)) else Res.s(R.string.prv_inv_no_contrib),
                style = MaterialTheme.typography.bodySmall,
            )
            // A chance de ter mais do que o dinheiro que a pessoa colocou (sem nenhum rendimento) no prazo mais longo.
            val far = o.horizons.last()
            val principal = (l.invested(id) + o.contribution * far.years * 12L).coerceAtLeast(0L)
            Text(
                Res.s(R.string.prv_inv_chance, far.years, money(principal), Num.percent((far.chanceOf(principal) * 100).roundToInt())),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Text(
            Res.s(R.string.prv_inv_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun ReturnCard(l: Ledger, id: Long) {
    val c = LocalContainer.current
    val r = remember(l, id) { Returns.of(l, id) } ?: return
    val inflation by c.engineStore.inflationFlow.collectAsState()
    var editing by remember { mutableStateOf(false) }
    FlatItem(Modifier.padding(horizontal = 16.dp)) {
        Text(Res.s(R.string.engine_return_title), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val annual = r.annual
        if (annual == null) {
            Text(Res.s(R.string.engine_return_wait), style = MaterialTheme.typography.bodyMedium)
        } else {
            Text(
                Res.s(R.string.engine_return_year, Num.percent1(annual)), style = MaterialTheme.typography.titleMedium,
                color = if (annual >= 0) CryoTheme.colors.income else CryoTheme.colors.expense,
            )
            val inf = inflation
            if (inf != null) {
                val real = r.real(inf) ?: 0.0
                Text(
                    Res.s(if (real >= 0) R.string.engine_return_above else R.string.engine_return_below, Num.percent1(kotlin.math.abs(real)), Num.percent1(inf)),
                    style = MaterialTheme.typography.bodyMedium, color = if (real >= 0) CryoTheme.colors.income else CryoTheme.colors.warning,
                )
            }
            TextButton(onClick = { editing = true }, contentPadding = PaddingValues(0.dp)) {
                Text(if (inf == null) Res.s(R.string.engine_inflation_compare) else Res.s(R.string.engine_inflation_change))
            }
        }
        Text(Res.s(R.string.engine_return_how), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (editing) {
        var text by remember { mutableStateOf(inflation?.let { Num.decimal(it * 100, 1) } ?: "") }
        CryoSheet(onDismissRequest = { editing = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
                Text(Res.s(R.string.engine_inflation_title), style = MaterialTheme.typography.titleLarge)
                Text(Res.s(R.string.engine_inflation_help), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
                OutlinedTextField(
                    text, { t -> text = t.filter { it.isDigit() || it == ',' || it == '.' }.take(6) },
                    label = { Text(Res.s(R.string.engine_inflation_label)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                CryoButton(
                    onClick = {
                        val v = text.replace(',', '.').toDoubleOrNull()
                        c.engineStore.inflation = v?.takeIf { it in 0.0..100.0 }?.div(100)
                        editing = false
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) { Text(Res.s(R.string.engine_save)) }
                if (inflation != null) {
                    TextButton(onClick = { c.engineStore.inflation = null; editing = false }, modifier = Modifier.fillMaxWidth()) { Text(Res.s(R.string.engine_inflation_remove)) }
                }
            }
        }
    }
}
