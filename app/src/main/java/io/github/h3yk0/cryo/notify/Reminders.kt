// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.github.h3yk0.cryo.CryoApp
import io.github.h3yk0.cryo.MainActivity
import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.BillState
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.DebtInfo
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.ym
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

object Reminders {
    const val CHANNEL = "bills"
    const val EXTRA_OPEN = "open"

    /** Verificação diária, por volta das 9h. */
    fun schedule(context: Context) {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(9, 0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val delay = Duration.between(now, next).toMinutes()
        val req = PeriodicWorkRequestBuilder<BillReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("bill-reminders", ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
}

/** Quais contas fixas devem gerar aviso hoje (função pura, testável). */
fun dueReminders(l: Ledger): List<io.github.h3yk0.cryo.domain.BillStatus> {
    val today = l.today
    return (l.billStatuses(today.ym()) + l.billStatuses(today.ym().plusMonths(1)))
        .filter { it.bill.remind && it.bill.kind == CategoryKind.EXPENSE && it.state != BillState.PAID }
        .filter { it.daysUntil == it.bill.remindDaysBefore.toLong() || it.daysUntil == 0L || it.daysUntil == -1L }
}

fun reminderTitle(s: io.github.h3yk0.cryo.domain.BillStatus, today: LocalDate): String =
    "${s.bill.name} ${whenText(s.daysUntil, s.due, today)}"

private fun whenText(daysUntil: Long, due: LocalDate, today: LocalDate) = when {
    daysUntil < 0 -> Res.s(R.string.reminder_venceu_ontem)
    daysUntil == 0L -> Res.s(R.string.reminder_vence_hoje)
    daysUntil == 1L -> Res.s(R.string.reminder_vence_amanha)
    else -> Res.s(R.string.bill_due, Dates.relative(due, today))
}

/** Parcela de dívida que deve gerar aviso hoje. */
data class DebtReminder(val info: DebtInfo, val due: LocalDate, val daysUntil: Long)

/** Quais parcelas de dívidas devem gerar aviso hoje (mesma regra das contas fixas). */
fun debtReminders(l: Ledger): List<DebtReminder> =
    l.debtOverview.open
        .filter { it.debt.remind && it.hasInstallments }
        .mapNotNull { i -> i.nextDue?.let { DebtReminder(i, it, ChronoUnit.DAYS.between(l.today, it)) } }
        .filter { it.daysUntil == it.info.debt.remindDaysBefore.toLong() || it.daysUntil == 0L || it.daysUntil == -1L }

/**
 * RF-DIV-14 (2.0): o dia combinado com quem me deve, com o lembrete de cobrar ligado. A mesma regra das dívidas (os dias
 * antes escolhidos, o próprio dia e o dia seguinte), com parcelas ou com uma data para pagar; sem data, não há aviso.
 */
fun receivableReminders(l: Ledger): List<DebtReminder> =
    l.receivableOverview.open
        .filter { it.debt.remind }
        .mapNotNull { i -> i.nextDue?.let { DebtReminder(i, it, ChronoUnit.DAYS.between(l.today, it)) } }
        .filter { it.daysUntil == it.info.debt.remindDaysBefore.toLong() || it.daysUntil == 0L || it.daysUntil == -1L }

/** "Hoje é o dia combinado com o João" ou "O dia combinado com o João: amanhã". Na tela de bloqueio, nada disso aparece (RF-SEG). */
fun receivableReminderTitle(r: DebtReminder, today: LocalDate): String =
    if (r.daysUntil == 0L) Res.s(R.string.reminder_receivable_today, r.info.debt.name)
    else Res.s(R.string.reminder_receivable_when, r.info.debt.name, Dates.relative(r.due, today))

fun receivableReminderText(r: DebtReminder): String =
    Res.s(R.string.reminder_receivable_text, Money.format(r.info.nextAmount))

fun debtReminderTitle(r: DebtReminder, today: LocalDate): String =
    Res.s(R.string.reminder_parcela, r.info.debt.name, whenText(r.daysUntil, r.due, today))

fun debtReminderText(r: DebtReminder): String =
    Res.s(R.string.reminder_parcela_toque_para_registrar, Money.format(r.info.nextAmount), r.info.installmentsPaid + 1, r.info.installmentsTotal)
