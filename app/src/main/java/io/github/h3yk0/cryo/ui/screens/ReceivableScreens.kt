// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.Palette
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtAdjustment
import io.github.h3yk0.cryo.data.db.DebtKind
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.DebtInfo
import io.github.h3yk0.cryo.domain.DebtMath
import io.github.h3yk0.cryo.domain.DebtOverview
import io.github.h3yk0.cryo.domain.DebtState
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.dayClamped
import io.github.h3yk0.cryo.domain.key
import io.github.h3yk0.cryo.domain.ymOf
import io.github.h3yk0.cryo.ui.LocalNav
import io.github.h3yk0.cryo.ui.Routes
import io.github.h3yk0.cryo.ui.components.AccountChips
import io.github.h3yk0.cryo.ui.components.AmountField
import io.github.h3yk0.cryo.ui.components.Banner
import io.github.h3yk0.cryo.ui.components.ColorChooser
import io.github.h3yk0.cryo.ui.components.ConfirmDialog
import io.github.h3yk0.cryo.ui.components.CryoButton
import io.github.h3yk0.cryo.ui.components.CryoCard
import io.github.h3yk0.cryo.ui.components.CryoTopBar
import io.github.h3yk0.cryo.ui.components.DatePickerDialogField
import io.github.h3yk0.cryo.ui.components.EmptyState
import io.github.h3yk0.cryo.ui.components.FieldLabel
import io.github.h3yk0.cryo.ui.components.FlatItem
import io.github.h3yk0.cryo.ui.components.HeroBlock
import io.github.h3yk0.cryo.ui.components.IconBadge
import io.github.h3yk0.cryo.ui.components.LocalContainer
import io.github.h3yk0.cryo.ui.components.LocalSettings
import io.github.h3yk0.cryo.ui.components.MoneyText
import io.github.h3yk0.cryo.ui.components.MonthSelector
import io.github.h3yk0.cryo.ui.components.Pill
import io.github.h3yk0.cryo.ui.components.SectionTitle
import io.github.h3yk0.cryo.ui.components.Segmented
import io.github.h3yk0.cryo.ui.components.Stepper
import io.github.h3yk0.cryo.ui.components.SwitchRow
import io.github.h3yk0.cryo.ui.components.TxRow
import io.github.h3yk0.cryo.ui.components.UsageBar
import io.github.h3yk0.cryo.ui.components.groupedRow
import io.github.h3yk0.cryo.ui.theme.CryoTheme
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt
import androidx.compose.material3.OutlinedTextFieldDefaults
import io.github.h3yk0.cryo.ui.components.demoMark
import io.github.h3yk0.cryo.ui.components.typingColors

/*
 * "Me devem" (2.0, LA3; RF-DIV-10..14, DAD-18): o outro lado das dívidas. A conta é a mesma das dívidas (DebtMath, com os
 * tipos de cada lado) e as peças da tela também; muda o que cada número quer dizer e as ações ("Recebi", "Emprestei mais").
 * Emprestar não é gasto e receber de volta não é renda (RF-DIV-13): o dinheiro continua da pessoa, só está com outra.
 */

private fun shown(v: Long, hide: Boolean) = if (hide) Money.HIDDEN else Money.format(v)

/** O combinado, numa linha: as parcelas, a data ou "Quando puder" (RF-DIV-10). */
private fun agreementOf(info: DebtInfo, hide: Boolean): String {
    val d = info.debt
    return when {
        info.hasInstallments -> Res.s(R.string.recv_por_mes_dia, shown(d.installmentAmount, hide), d.dueDay)
        d.deadline != null -> Res.s(R.string.recv_combinado_para, Dates.short(d.deadline))
        else -> Res.s(R.string.recv_quando_puder)
    }
}

/** O que já voltou: as parcelas recebidas ou o valor. */
private fun progressOf(info: DebtInfo, hide: Boolean): String =
    if (info.hasInstallments) Res.s(R.string.recv_parcelas_recebidas, info.installmentsPaid, info.installmentsTotal)
    else Res.s(R.string.recv_ja_voltou, shown(info.paid, hide))

/**
 * Como está quem me deve (RF-DIV-10): atrasado, perto do dia combinado ou em dia. O atraso aqui é para a pessoa cobrar,
 * não um alarme do dinheiro dela: fica no tom de atenção, e o vermelho continua sendo das dívidas dela (DS-PSI).
 */
@Composable
internal fun receivableStatusLook(info: DebtInfo, today: LocalDate): StatusLook {
    val c = CryoTheme.colors
    val tones = CryoTheme.tones
    val neutral = MaterialTheme.colorScheme.surfaceContainerHighest
    val onNeutral = MaterialTheme.colorScheme.onSurface
    val due = info.nextDue
    val soon = due != null && ChronoUnit.DAYS.between(today, due) in 0..3
    return when {
        info.state == DebtState.PAID_OFF -> StatusLook(Res.s(R.string.recv_recebido), c.incomeContainer, c.onIncomeContainer)
        info.state == DebtState.OVERDUE -> StatusLook(
            if (info.hasInstallments) plural(R.plurals.debt_overdue_installments, info.overdueCount) else Res.s(R.string.recv_passou_dia),
            tones.attention.container, tones.attention.onContainer,
        )
        info.state == DebtState.PAID_THIS_MONTH -> StatusLook(Res.s(R.string.recv_parcela_mes_voltou), c.incomeContainer, c.onIncomeContainer)
        soon -> StatusLook(Res.s(R.string.recv_dia_combinado, Dates.relative(due!!, today)), tones.info.container, tones.info.onContainer)
        info.state == DebtState.UPCOMING -> StatusLook(Res.s(R.string.debt_proxima, due?.let { Dates.short(it) }), neutral, onNeutral)
        else -> StatusLook(Res.s(R.string.recv_em_dia), neutral, onNeutral)
    }
}

/* ================================ Lista ================================ */

/** "Me devem" na parte Dívidas de Planejar (RF-DIV-10): o total "A receber", cada pessoa num bloco e os "Recebidos". */
@Composable
internal fun ReceivablesList(l: Ledger) {
    val nav = LocalNav.current
    val hide = LocalSettings.current.hideValues
    val ov = l.receivableOverview
    val closed = l.s.debts.filter { it.side == DebtSide.OWED_TO_ME && (it.archived || l.debtInfo(it).isPaidOff) }.map { l.debtInfo(it) }
    var showClosed by rememberSaveable { mutableStateOf(false) }
    var receiving by remember { mutableStateOf<DebtInfo?>(null) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (ov.open.isEmpty() && closed.isEmpty()) {
            item(key = "vazio") {
                EmptyState(Icons.Rounded.Handshake, Res.s(R.string.recv_empty_title), Res.s(R.string.recv_empty_text)) {
                    CryoButton(onClick = { nav.go(Routes.debtEdit(owed = true)) }) { Text(Res.s(R.string.recv_new)) }
                }
            }
            return@LazyColumn
        }
        item(key = "total") { ReceivableHero(ov, hide) }
        if (ov.open.isNotEmpty()) item(key = "aberto") { SectionTitle(Res.s(R.string.recv_aberto)) }
        items(ov.open, key = { it.debt.id }) { info -> ReceivableCard(info, l, hide, onReceive = { receiving = info }) }
        if (closed.isNotEmpty()) {
            item(key = "recebidos") {
                TextButton(onClick = { showClosed = !showClosed }, modifier = Modifier.fillMaxWidth()) {
                    Icon(if (showClosed) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
                    Spacer(Modifier.width(8.dp))
                    Text(Res.s(R.string.recv_recebidos, closed.size))
                }
            }
            if (showClosed) items(closed, key = { "c${it.debt.id}" }) { info -> ClosedReceivableRow(info, hide) }
        }
        item(key = "nova") {
            CryoButton(onClick = { nav.go(Routes.debtEdit(owed = true)) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(8.dp)); Text(Res.s(R.string.recv_new))
            }
        }
    }
    receiving?.let { info -> ReceiveSheet(info, l, onDismiss = { receiving = null }) }
}

@Composable
internal fun ReceivableHero(ov: DebtOverview, hide: Boolean) {
    // Como "Você deve": o número em destaque, sem fundo colorido (calmo, PRI-06).
    val fg = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(Res.s(R.string.debt_a_receber), style = MaterialTheme.typography.labelLarge, color = fg)
        MoneyText(ov.total, style = MaterialTheme.typography.displaySmall, color = fg)
        if (ov.open.isEmpty()) Text(Res.s(R.string.recv_ninguem), style = MaterialTheme.typography.bodyMedium, color = fg)
        if (ov.paidAll > 0) {
            Spacer(Modifier.height(12.dp))
            UsageBar(ov.progress, baseColor = CryoTheme.colors.income, warn = false, height = 8.dp)
            Text(
                Res.s(R.string.recv_ja_voltou_pct, shown(ov.paidAll, hide), (ov.progress * 100).roundToInt()),
                style = MaterialTheme.typography.bodySmall, color = fg, modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (ov.monthlyInstallments > 0 || ov.freeOfDebtYm != null) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = fg.copy(alpha = 0.2f))
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                if (ov.monthlyInstallments > 0) {
                    Column(Modifier.weight(1f)) {
                        Text(Res.s(R.string.debt_parcelas_por_mes), style = MaterialTheme.typography.labelMedium, color = fg)
                        MoneyText(ov.monthlyInstallments, style = MaterialTheme.typography.titleSmall, color = fg)
                    }
                }
                ov.freeOfDebtYm?.let { end ->
                    Column(Modifier.weight(1f)) {
                        Text(Res.s(R.string.recv_tudo_de_volta_em), style = MaterialTheme.typography.labelMedium, color = fg)
                        Text(shortMonthYear(end), style = MaterialTheme.typography.titleSmall, color = fg)
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReceivableCard(info: DebtInfo, l: Ledger, hide: Boolean, onReceive: () -> Unit) {
    val nav = LocalNav.current
    val d = info.debt
    val look = receivableStatusLook(info, l.today)
    // RF-GUI-09: o cartão e o "Recebi" marcados para a demonstração de "Me devem" (fora dela, nada muda).
    FlatItem(Modifier.demoMark("recv${d.id}"), onClick = { nav.go(Routes.debt(d.id)) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.Handshake, Color(d.color))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(d.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    agreementOf(info, hide), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                MoneyText(info.remaining, style = MaterialTheme.typography.titleMedium)
                Text(Res.s(R.string.recv_falta_receber_min), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(10.dp))
        UsageBar(info.progress, baseColor = Color(d.color), warn = false, height = 8.dp)
        Text(
            progressOf(info, hide), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pill(look.text, look.container, look.content)
            Spacer(Modifier.weight(1f))
            if (!info.isPaidOff) {
                FilledTonalButton(
                    onClick = onReceive, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.demoMark("receive${d.id}"),
                ) {
                    Text(Res.s(R.string.recv_recebi))
                }
            }
        }
    }
}

@Composable
private fun ClosedReceivableRow(info: DebtInfo, hide: Boolean) {
    val nav = LocalNav.current
    val d = info.debt
    FlatItem(onClick = { nav.go(Routes.debt(d.id)) }, faded = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.Handshake, Color(d.color).copy(alpha = 0.5f), 36.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(d.name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    when {
                        info.isPaidOff -> info.lastPayment?.let { Res.s(R.string.recv_recebido_em, Dates.full(it)) } ?: Res.s(R.string.recv_recebido)
                        else -> Res.s(R.string.recv_arquivado_faltavam, shown(info.remaining, hide))
                    },
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            MoneyText(info.paidAll, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/* ============================ "Recebi" (folha) ============================ */

/**
 * RF-DIV-12: "Recebi", tudo ou só uma parte, entrando numa conta. Começa com a parcela (ou com tudo o que falta); o que
 * passar do que faltava naquele dia são "Juros combinados", e o saldo de quem deve chega a zero (ERR-098: a conta é a
 * do repositório, a mesma do formulário, FinanceRepository.receiveBack).
 */
@Composable
private fun ReceiveSheet(info: DebtInfo, l: Ledger, onDismiss: () -> Unit) {
    val c = LocalContainer.current
    val settings = LocalSettings.current
    val d = info.debt
    MoneyActionSheet(
        title = Res.s(R.string.recv_recebi_de, d.name),
        subtitle = Res.s(R.string.recv_falta_receber_valor, Money.format(info.remaining)),
        initialAmount = if (info.hasInstallments) info.nextAmount else info.remaining,
        l = l, accountLabel = Res.s(R.string.debt_entrou_conta),
        initialAccount = l.activeAccount(d.accountId) ?: settings.defaultAccountId,
        confirmLabel = Res.s(R.string.debt_registrar),
        onDismiss = onDismiss,
        onConfirm = { amount, acc, date ->
            onDismiss()
            c.launch {
                val r = c.repo.receiveBack(d, amount, acc!!, date, l.today)
                val msg = receiptMessage(r.interest, r.left, amount, d.name, future = date.isAfter(l.today))
                c.message(msg, Res.s(R.string.wallet_desfazer)) { c.repo.undo(r.undo) }
            }
        },
    )
}

/**
 * ERR-098: a mensagem depois de um "Recebi de volta", a mesma na folha "Recebi" e no formulário: os juros, se voltou a
 * mais do que faltava; "Tudo de volta" se zerou; senão, quanto voltou. Com a data no futuro, só quanto (até o dia, a
 * pessoa continua devendo e não vai para os "Recebidos").
 */
internal fun receiptMessage(interest: Long, left: Long, amount: Long, name: String, future: Boolean): String = when {
    future -> Res.s(R.string.lend_in_saved, Money.format(amount), name)
    interest > 0 -> Res.s(R.string.recv_recebido_juros, Money.format(interest))
    left == 0L -> Res.s(R.string.recv_tudo_de_volta_msg)
    else -> Res.s(R.string.lend_in_saved, Money.format(amount), name)
}

/* ================================ Detalhe ================================ */

/** A tela de quem me deve (RF-DIV-12), aberta pela mesma rota das dívidas (`debt/{id}`). */
@Composable
internal fun ReceivableDetailScreen(d: Debt, l: Ledger) {
    val nav = LocalNav.current
    val c = LocalContainer.current
    val settings = LocalSettings.current
    val hide = settings.hideValues
    val info = l.debtInfo(d)
    var action by rememberSaveable { mutableStateOf<String?>(null) }
    val done = info.isPaidOff
    val fg = MaterialTheme.colorScheme.onSurface
    // ERR-111 (RF-CON-06): nunca uma conta arquivada (a folha confere de novo, `MoneyActionSheet`).
    val backAccount = l.activeAccount(d.accountId) ?: l.activeAccount(settings.defaultAccountId)

    Scaffold(
        topBar = {
            CryoTopBar(d.name, onBack = nav::back, actions = {
                IconButton(onClick = { nav.go(Routes.debtEdit(d.id)) }) { Icon(Icons.Rounded.Edit, Res.s(R.string.recv_editar)) }
            })
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(bottom = 32.dp)) {
            item(key = "topo") {
                HeroBlock {
                    if (done) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Celebration, null, tint = fg, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(Res.s(R.string.recv_tudo_de_volta), style = MaterialTheme.typography.labelLarge, color = fg)
                        }
                        MoneyText(info.paidAll, style = MaterialTheme.typography.displaySmall, color = fg)
                        Text(Res.s(R.string.recv_recebidos_total), style = MaterialTheme.typography.bodyMedium, color = fg)
                    } else {
                        Text(Res.s(R.string.recv_falta_receber), style = MaterialTheme.typography.labelLarge, color = fg)
                        MoneyText(info.remaining, style = MaterialTheme.typography.displaySmall, color = fg)
                        Text(agreementOf(info, hide), style = MaterialTheme.typography.bodyMedium, color = fg)
                    }
                    Spacer(Modifier.height(12.dp))
                    UsageBar(info.progress, baseColor = CryoTheme.colors.income, warn = false, height = 8.dp)
                    Text(progressOf(info, hide), style = MaterialTheme.typography.bodySmall, color = fg, modifier = Modifier.padding(top = 4.dp))
                    if (!done && info.hasInstallments) {
                        info.payoffYm?.let {
                            Text(
                                Res.s(R.string.debt_termina, Dates.monthYearInSentence(it, l.today), plural(R.plurals.debt_installments_left, info.installmentsLeft)),
                                style = MaterialTheme.typography.bodyMedium, color = fg, modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                    if (done && !d.archived) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = {
                            c.launch {
                                c.repo.saveDebt(d.copy(archived = true))
                                c.message(Res.s(R.string.recv_arquivado), Res.s(R.string.wallet_desfazer)) { c.repo.saveDebt(d.copy(archived = false)) }
                            }
                            nav.back()
                        }) { Icon(Icons.Rounded.Archive, null, tint = fg); Spacer(Modifier.width(8.dp)); Text(Res.s(R.string.wallet_arquivar), color = fg) }
                    }
                }
            }
            if (d.archived) {
                item(key = "arquivado") {
                    Banner(
                        Icons.Rounded.Archive, Res.s(R.string.recv_arquivado_banner),
                        MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer,
                        Modifier.padding(16.dp),
                    )
                }
            }
            if (info.state == DebtState.OVERDUE) {
                item(key = "atraso") {
                    Banner(
                        Icons.Rounded.Schedule,
                        if (info.hasInstallments) {
                            Res.s(R.string.debt_desde, plural(R.plurals.debt_overdue_installments, info.overdueCount), info.nextDue?.let { Dates.short(it) })
                        } else {
                            Res.s(R.string.recv_prazo_passou)
                        },
                        CryoTheme.tones.attention.container, CryoTheme.tones.attention.onContainer,
                        Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    )
                }
            }
            item(key = "acoes") {
                FlowRow(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (!done) CryoButton(onClick = { action = "receive" }) { Text(Res.s(R.string.recv_recebi)) }
                    FilledTonalButton(onClick = { action = "more" }) { Text(Res.s(R.string.recv_emprestei_mais)) }
                    FilledTonalButton(onClick = { action = "adjust" }) { Text(Res.s(R.string.debt_atualizar_saldo)) }
                    if (d.archived) {
                        OutlinedButton(onClick = { c.launch { c.repo.saveDebt(d.copy(archived = false)); c.message(Res.s(R.string.recv_restaurado)) } }) {
                            Icon(Icons.Rounded.Unarchive, null); Spacer(Modifier.width(8.dp)); Text(Res.s(R.string.wallet_restaurar))
                        }
                    }
                }
            }
            if (info.hasInstallments && !done) {
                item(key = "parcelas-titulo") { SectionTitle(Res.s(R.string.debt_proximas_parcelas), Modifier.padding(horizontal = 16.dp)) }
                item(key = "parcelas") { UpcomingInstallments(info, l, hide) }
            }
            item(key = "info") {
                CryoCard(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    DebtInfoLine(Res.s(R.string.recv_volta_conta), d.accountId?.let { l.accountName(it) } ?: "—")
                    if (!done && (info.hasInstallments || d.deadline != null)) {
                        DebtInfoLine(
                            Res.s(R.string.debt_lembrete),
                            when {
                                !d.remind -> Res.s(R.string.alerts_off)
                                d.remindDaysBefore == 0 -> Res.s(R.string.debt_dia_2)
                                else -> plural(R.plurals.days_before, d.remindDaysBefore)
                            },
                        )
                    }
                    DebtInfoLine(Res.s(R.string.recv_emprestado_total), shown(d.initialBalance + info.borrowed, hide))
                    // ERR-098: o que voltou a mais do que faltava (pela folha ou pelo formulário) aparece aqui.
                    if (info.interest > 0) DebtInfoLine(Res.s(R.string.recv_juros_combinados), shown(info.interest, hide))
                    if (info.adjusted != 0L) {
                        DebtInfoLine(
                            Res.s(R.string.recv_correcoes),
                            if (hide) Money.HIDDEN else (if (info.adjusted > 0) "+ " else "− ") + Money.format(kotlin.math.abs(info.adjusted)),
                        )
                    }
                    if (d.note.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(d.note, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item(key = "historico") { SectionTitle(Res.s(R.string.wallet_historico), Modifier.padding(horizontal = 16.dp)) }
            val hist = l.debtHistory(d.id)
            if (hist.isEmpty()) {
                item(key = "nada") {
                    Text(Res.s(R.string.recv_nada_ainda), Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(hist.size) { i ->
                Box(Modifier.groupedRow(i, hist.size)) {
                    when (val h = hist[i]) {
                        is Tx -> TxRow(h, l, onClick = { nav.go(Routes.txEdit(h.id)) }, showDate = true)
                        is DebtAdjustment -> AdjustmentRow(h, hide, l.today, owed = true, onDelete = {
                            c.launch { c.repo.deleteDebtAdjustment(h); c.message(Res.s(R.string.debt_ajuste_removido)) }
                        })
                    }
                }
            }
        }
    }

    when (action) {
        "receive" -> ReceiveSheet(info, l, onDismiss = { action = null })
        "more" -> MoneyActionSheet(
            title = Res.s(R.string.recv_emprestei_mais_para, d.name),
            subtitle = Res.s(R.string.recv_sai_conta_aumenta),
            initialAmount = 0, l = l, accountLabel = Res.s(R.string.recv_saiu_conta),
            initialAccount = backAccount, confirmLabel = Res.s(R.string.debt_registrar),
            onDismiss = { action = null },
            onConfirm = { amount, acc, date ->
                action = null
                c.launch {
                    val u = c.repo.lendMore(d, amount, acc!!, date)
                    c.message(Res.s(R.string.lend_out_saved, Money.format(amount), d.name), Res.s(R.string.wallet_desfazer)) { c.repo.undo(u) }
                }
            },
        )
        "adjust" -> MoneyActionSheet(
            title = Res.s(R.string.recv_atualizar_quanto_falta),
            subtitle = Res.s(R.string.recv_atualizar_sub),
            initialAmount = info.remaining, l = l, accountLabel = null, initialAccount = null,
            confirmLabel = Res.s(R.string.wallet_atualizar), amountLabel = Res.s(R.string.recv_falta_receber_hoje),
            // Perdoar tudo é uma resposta possível: o zero vale.
            allowZero = true,
            onDismiss = { action = null },
            onConfirm = { amount, _, date ->
                action = null
                val diff = amount - info.outstanding
                c.launch {
                    val u = c.repo.adjustDebt(d, diff, date, if (diff > 0) Res.s(R.string.recv_juros_combinados) else Res.s(R.string.recv_valor_perdoado))
                    if (u.adjustments.isNotEmpty()) {
                        c.message(Res.s(R.string.recv_saldo_atualizado, Money.format(amount)), Res.s(R.string.wallet_desfazer)) { c.repo.undo(u) }
                    }
                }
            },
        )
    }
}

/* ================================ Cadastro ================================ */

/**
 * O começo do cadastro de quem me deve (RF-DIV-11), sem guardar nada: quem é, quanto te deve e, no cadastro, de onde veio
 * o dinheiro ("Emprestei agora", com a conta e quanto saiu, ou "É de antes"). O `ReceivableEditorScreen` guarda os
 * campos, e a demonstração de "Me devem" (RF-GUI-09) desenha estas mesmas peças no instante do filme, com cada uma
 * marcada para o dedo. [nameTyping]: só nas demonstrações, o nome com a cor de quando está sendo escrito.
 */
@Composable
internal fun ReceivableTopFields(
    creating: Boolean, l: Ledger,
    name: String, onName: (String) -> Unit,
    balance: Long, onBalance: (Long) -> Unit,
    lentNow: Boolean, onLentNow: (Boolean) -> Unit,
    fromAcc: Long?, onFromAcc: (Long) -> Unit,
    lent: Long, onLent: (Long) -> Unit,
    nameTyping: Boolean = false,
) {
    OutlinedTextField(
        name, onName, label = { Text(Res.s(R.string.recv_quem_deve)) }, singleLine = true,
        placeholder = { Text(Res.s(R.string.recv_ex_nome)) },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        colors = if (nameTyping) typingColors() else OutlinedTextFieldDefaults.colors(),
        modifier = Modifier.fillMaxWidth().demoMark("recvName"),
    )

    FieldLabel(if (creating) Res.s(R.string.recv_quanto_deve) else Res.s(R.string.recv_falta_receber_hoje))
    AmountField(balance, onBalance, label = Res.s(R.string.recv_falta_receber), color = CryoTheme.colors.income, modifier = Modifier.demoMark("recvAmount"))
    if (!creating) {
        Text(
            Res.s(R.string.recv_se_mudar), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }

    if (creating) {
        FieldLabel(Res.s(R.string.recv_de_onde))
        Segmented(
            listOf(true to Res.s(R.string.recv_emprestei_agora), false to Res.s(R.string.recv_e_de_antes)), lentNow, onLentNow,
            itemModifier = { Modifier.demoMark("recvNow$it") },
        )
        Text(
            if (lentNow) Res.s(R.string.recv_agora_hint) else Res.s(R.string.recv_antes_hint),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp).demoMark("recvHint"),
        )
        if (lentNow) {
            FieldLabel(Res.s(R.string.recv_saiu_conta))
            Box(Modifier.demoMark("recvFrom")) { AccountChips(l.activeAccounts, fromAcc, onFromAcc) }
            Spacer(Modifier.height(8.dp))
            AmountField(lent, onLent, label = Res.s(R.string.recv_quanto_saiu), modifier = Modifier.demoMark("recvLent"))
        }
    }
}

/**
 * RF-DIV-11: anotar (e editar) quem me deve. Quem é; quanto te deve hoje; se o dinheiro saiu agora de uma conta
 * ("Emprestei agora": o Cryo lança a saída) ou se é de antes (só o saldo); o combinado (parcelas, uma data ou sem prazo);
 * o lembrete de cobrar; e a conta em que o dinheiro costuma voltar (a sugestão do "Recebi").
 */
@Composable
internal fun ReceivableEditorScreen(existing: Debt?, l: Ledger) {
    val c = LocalContainer.current
    val nav = LocalNav.current
    val settings = LocalSettings.current
    val info = existing?.let { l.debtInfo(it) }
    val creating = existing == null

    var name by rememberSaveable { mutableStateOf(existing?.name ?: "") }
    var balance by rememberSaveable { mutableLongStateOf(info?.remaining ?: 0L) }
    var balanceTouched by rememberSaveable { mutableStateOf(false) }
    var lentNow by rememberSaveable { mutableStateOf(true) }
    var lent by rememberSaveable { mutableLongStateOf(0L) }
    var lentTouched by rememberSaveable { mutableStateOf(false) }
    val defaultAcc = settings.defaultAccountId?.takeIf { id -> l.activeAccounts.any { it.id == id } } ?: l.activeAccounts.firstOrNull()?.id
    var fromAcc by rememberSaveable { mutableStateOf(defaultAcc) }
    var installments by rememberSaveable { mutableStateOf(existing?.let { it.installmentAmount > 0 } ?: false) }
    var amountEach by rememberSaveable { mutableLongStateOf(existing?.installmentAmount ?: 0L) }
    var eachTouched by rememberSaveable { mutableStateOf(!creating) }
    var count by rememberSaveable { mutableIntStateOf(existing?.installmentCount?.takeIf { it > 0 } ?: 10) }
    var paidBefore by rememberSaveable { mutableIntStateOf(existing?.paidBefore ?: 0) }
    var dueDay by rememberSaveable { mutableIntStateOf(existing?.dueDay ?: 10) }
    var startKey by rememberSaveable { mutableIntStateOf(existing?.startYm ?: DebtMath.suggestedStart(l.today, 10).key()) }
    var startTouched by rememberSaveable { mutableStateOf(!creating) }
    var deadline by rememberSaveable { mutableStateOf(existing?.deadline?.toEpochDay()) }
    // ERR-111 (RF-CON-06): a conta arquivada não vem escolhida (as escolhas só mostram as contas à vista).
    var backAcc by rememberSaveable { mutableStateOf(l.activeAccount(existing?.accountId) ?: defaultAcc) }
    var remind by rememberSaveable { mutableStateOf(existing?.remind ?: true) }
    var remindBefore by rememberSaveable { mutableIntStateOf(existing?.remindDaysBefore ?: 0) }
    var color by rememberSaveable { mutableIntStateOf(existing?.color ?: Palette.pick(l.s.debts.size * 3 + 2)) }
    var note by rememberSaveable { mutableStateOf(existing?.note ?: "") }
    var pickDate by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var confirmArchive by rememberSaveable { mutableStateOf(false) }

    // No cadastro, os valores se acompanham até a pessoa mexer neles: as parcelas dividem o que te devem ("emprestei
    // 1.000 em 10x" = 100 cada), o que te devem soma as parcelas (quando elas vêm primeiro) e o que saiu da conta é o
    // que te devem (com juros combinados, a pessoa muda).
    val left = (count - paidBefore).coerceAtLeast(1)
    if (creating && installments && balanceTouched && !eachTouched) {
        // Arredondada para cima na menor unidade da moeda (no iene e no won, a unidade: o campo só tem inteiros).
        val unit = when (io.github.h3yk0.cryo.domain.AppLocale.fractionDigits) { 0 -> 100L; 1 -> 10L; else -> 1L }
        val each = (balance + left * unit - 1) / (left * unit) * unit
        if (each != amountEach) amountEach = each
    }
    val computed = (count - paidBefore).coerceAtLeast(0).toLong() * amountEach
    if (creating && installments && !balanceTouched && balance != computed) balance = computed
    if (creating && !lentTouched && lent != balance) lent = balance
    if (creating && !startTouched) {
        val s = DebtMath.suggestedStart(l.today, dueDay).key()
        if (s != startKey) startKey = s
    }

    val problem = when {
        name.isBlank() -> Res.s(R.string.recv_nome)
        installments && amountEach <= 0 -> Res.s(R.string.debt_informe_valor_parcela)
        installments && paidBefore >= count -> Res.s(R.string.recv_parcelas_recebidas_menos)
        creating && balance <= 0 -> Res.s(R.string.recv_informe_quanto)
        creating && lentNow && (lent <= 0 || fromAcc == null) -> Res.s(R.string.recv_escolha_conta)
        creating && lentNow && lent > balance -> Res.s(R.string.recv_saiu_mais)
        else -> null
    }

    EditorScaffold(
        title = if (creating) Res.s(R.string.recv_new) else Res.s(R.string.recv_editar),
        canSave = problem == null,
        onSave = {
            val base = (existing ?: Debt(name = name, kind = DebtKind.PERSON, color = color, initialBalance = 0, startYm = startKey, side = DebtSide.OWED_TO_ME)).copy(
                name = name.trim(), color = color,
                installmentAmount = if (installments) amountEach else 0,
                installmentCount = if (installments) count else 0,
                paidBefore = if (installments) paidBefore else 0,
                dueDay = dueDay, startYm = startKey,
                deadline = if (!installments) deadline?.let { LocalDate.ofEpochDay(it) } else null,
                accountId = backAcc, remind = remind, remindDaysBefore = remindBefore, note = note.trim(),
            )
            c.launch {
                if (existing == null) {
                    val out = if (lentNow) lent else 0L
                    c.repo.createReceivable(base.copy(initialBalance = balance - out), out, if (lentNow) fromAcc else null, l.today)
                    c.message(Res.s(R.string.recv_anotado))
                } else {
                    val noHistory = info!!.paid == 0L && info.borrowed == 0L && info.adjusted == 0L
                    when {
                        !balanceTouched -> c.repo.saveDebt(base)
                        noHistory -> c.repo.saveDebt(base.copy(initialBalance = balance))
                        else -> {
                            c.repo.saveDebt(base)
                            val diff = balance - info.outstanding
                            if (diff != 0L) c.repo.adjustDebt(base, diff, l.today, Res.s(R.string.debt_correcao_saldo))
                        }
                    }
                    c.message(Res.s(R.string.recv_atualizado))
                }
            }
            nav.back()
        },
        onDelete = existing?.let { { confirmDelete = true } },
    ) {
        ReceivableTopFields(
            creating, l,
            name = name, onName = { name = it },
            balance = balance, onBalance = { balance = it; balanceTouched = true },
            lentNow = lentNow, onLentNow = { lentNow = it },
            fromAcc = fromAcc, onFromAcc = { fromAcc = it },
            lent = lent, onLent = { lent = it; lentTouched = true },
        )

        FieldLabel(Res.s(R.string.recv_como_combinaram))
        Segmented(listOf(false to Res.s(R.string.recv_quando_puder), true to Res.s(R.string.debt_parcelas_fixas)), installments, { installments = it })
        if (installments) {
            FieldLabel(Res.s(R.string.debt_valor_cada_parcela))
            AmountField(amountEach, { amountEach = it; eachTouched = true }, label = Res.s(R.string.debt_parcela))
            Spacer(Modifier.height(8.dp))
            Stepper(count, { count = it; if (paidBefore >= it) paidBefore = it - 1 }, 1..600, Res.s(R.string.debt_total_parcelas))
            Stepper(paidBefore, { paidBefore = it }, 0..(count - 1).coerceAtLeast(0), Res.s(R.string.recv_ja_recebidas))
            Stepper(dueDay, { dueDay = it }, 1..31, Res.s(R.string.recv_paga_todo_dia))
            FieldLabel(Res.s(R.string.recv_proxima_parcela))
            val start = ymOf(startKey)
            MonthSelector(
                start.dayClamped(dueDay).let { if (it.year != l.today.year) Dates.dayMonthYear(it) else Dates.dayMonth(it) },
                onPrev = { startKey = start.minusMonths(1).key(); startTouched = true },
                onNext = { startKey = start.plusMonths(1).key(); startTouched = true },
            )
            if (amountEach > 0 && count > paidBefore) {
                val end = start.plusMonths((count - paidBefore - 1).toLong())
                Text(
                    Res.s(R.string.debt_termina, Dates.monthYearInSentence(end, l.today), plural(R.plurals.debt_installments_ahead, count - paidBefore)),
                    style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp),
                )
                if (creating && balance != computed) {
                    Text(
                        Res.s(R.string.debt_valor_informado_por_voce, Money.format(computed)),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        } else {
            FieldLabel(Res.s(R.string.recv_data_combinada))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    deadline?.let { Dates.full(LocalDate.ofEpochDay(it)) } ?: Res.s(R.string.debt_sem_prazo),
                    style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).clickable { pickDate = true },
                )
                TextButton(onClick = { pickDate = true }) { Text(if (deadline == null) Res.s(R.string.debt_definir) else Res.s(R.string.debt_mudar)) }
                if (deadline != null) TextButton(onClick = { deadline = null }) { Text(Res.s(R.string.debt_tirar)) }
            }
        }

        // RF-DIV-14: o lembrete só faz sentido com um dia combinado (as parcelas ou a data).
        if (installments || deadline != null) {
            Spacer(Modifier.height(8.dp))
            SwitchRow(Res.s(R.string.recv_lembrar_cobrar), remind, { remind = it }, Res.s(R.string.recv_lembrar_sub))
            if (remind) {
                Stepper(
                    remindBefore, { remindBefore = it }, 0..7, Res.s(R.string.debt_avisar_antes),
                    format = { if (it == 0) Res.s(R.string.debt_dia) else Res.p(R.plurals.count_days, it, it) },
                )
            }
        }

        FieldLabel(Res.s(R.string.recv_volta_conta_label))
        AccountChips(l.activeAccounts, backAcc, { backAcc = it })
        FieldLabel(Res.s(R.string.wallet_cor))
        ColorChooser(color) { color = it }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            note, { note = it }, label = { Text(Res.s(R.string.debt_observacao_opcional)) }, minLines = 2,
            placeholder = { Text(Res.s(R.string.recv_ex_obs)) }, modifier = Modifier.fillMaxWidth(),
        )
        if (problem != null && name.isNotBlank()) {
            Text(problem, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
        }
        if (existing != null) {
            Spacer(Modifier.height(16.dp))
            if (existing.archived) {
                OutlinedButton(onClick = {
                    c.launch { c.repo.saveDebt(existing.copy(archived = false)); c.message(Res.s(R.string.recv_restaurado)) }
                    nav.back()
                }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Rounded.Unarchive, null); Spacer(Modifier.width(8.dp)); Text(Res.s(R.string.wallet_restaurar)) }
            } else {
                OutlinedButton(onClick = { confirmArchive = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Archive, null); Spacer(Modifier.width(8.dp)); Text(Res.s(R.string.wallet_arquivar))
                }
            }
        }
    }

    if (pickDate) {
        DatePickerDialogField(
            deadline?.let { LocalDate.ofEpochDay(it) } ?: l.today.plusMonths(1),
            onDismiss = { pickDate = false }, onPick = { deadline = it.toEpochDay(); pickDate = false },
        )
    }
    if (confirmArchive && existing != null) {
        ConfirmDialog(
            Res.s(R.string.recv_arquivar_titulo),
            if (info!!.remaining > 0) Res.s(R.string.recv_arquivar_texto, Money.format(info.remaining)) else Res.s(R.string.recv_arquivar_texto_zero),
            Res.s(R.string.wallet_arquivar),
            onConfirm = {
                confirmArchive = false
                c.launch {
                    c.repo.saveDebt(existing.copy(archived = true))
                    c.message(Res.s(R.string.recv_arquivado), Res.s(R.string.wallet_desfazer)) { c.repo.saveDebt(existing.copy(archived = false)) }
                }
                nav.back(); nav.back()
            },
            onDismiss = { confirmArchive = false },
        )
    }
    if (confirmDelete && existing != null) {
        ConfirmDialog(
            Res.s(R.string.recv_apagar),
            Res.s(R.string.recv_apagar_texto),
            Res.s(R.string.wallet_apagar),
            onConfirm = {
                confirmDelete = false
                c.launch { c.repo.deleteDebt(existing); c.message(Res.s(R.string.recv_apagado)) }
                nav.back(); nav.back()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
