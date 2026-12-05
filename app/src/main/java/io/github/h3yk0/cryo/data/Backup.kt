// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data

import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.AccountType
import io.github.h3yk0.cryo.data.db.Bill
import io.github.h3yk0.cryo.data.db.Budget
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.data.db.DebtAdjustment
import io.github.h3yk0.cryo.data.db.DebtKind
import io.github.h3yk0.cryo.data.db.DebtSide
import io.github.h3yk0.cryo.data.db.Goal
import io.github.h3yk0.cryo.data.db.Investment
import io.github.h3yk0.cryo.data.db.InvestmentKind
import io.github.h3yk0.cryo.data.db.InvestmentYield
import io.github.h3yk0.cryo.data.db.Tx
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Snapshot
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** Cópia de segurança em JSON (tudo) e exportação em CSV (planilhas). */
object Backup {
    /**
     * 1 = Cryo 1.0; 2 = Cryo 1.1 (dívidas); 3 = Cryo 2.0 ("Me devem", DAD-18: o lado da dívida e os lançamentos
     * "Emprestei" e "Recebi de volta"). As versões antigas recusam o backup novo ("feito por uma versão mais nova") em vez
     * de ler um "me deve" como se fosse dívida.
     */
    const val VERSION = 3

    /** O maior backup que o Cryo lê (64 MB de texto; 50 mil movimentações dão uns 20 MB). Acima disso não é um backup. */
    const val MAX_BYTES = 64 * 1024 * 1024

    private fun JSONObject.optLongOrNull(k: String): Long? = if (isNull(k) || !has(k)) null else getLong(k)
    private fun JSONObject.optIntOrNull(k: String): Int? = if (isNull(k) || !has(k)) null else getInt(k)
    private fun JSONObject.optStr(k: String): String? = if (isNull(k) || !has(k)) null else getString(k)
    private fun <T> JSONArray.mapObj(f: (JSONObject) -> T): List<T> = (0 until length()).map { f(getJSONObject(it)) }
    private fun <T> List<T>.toJson(f: (T) -> JSONObject) = JSONArray().also { arr -> forEach { arr.put(f(it)) } }
    private fun Any?.orNull(): Any = this ?: JSONObject.NULL

    /**
     * [exportedAt] fixo (ex.: 0) gera sempre o mesmo texto para os mesmos dados: serve para saber se algo mudou.
     * [testMode]: cópia dos dados de teste (modo desenvolvedor); ela nunca substitui os dados de verdade.
     * [layouts]: RF-ORG-04 (1.7), a arrumação das telas (campo "layout", que as versões antigas ignoram).
     */
    fun export(s: Snapshot, exportedAt: Long = System.currentTimeMillis(), testMode: Boolean = false, layouts: Map<String, String> = emptyMap()): String {
        val root = JSONObject()
        root.put("app", "Cryo")
        root.put("version", VERSION)
        root.put("exportedAt", exportedAt)
        if (testMode) root.put("testMode", true)
        io.github.h3yk0.cryo.domain.Layouts.clean(layouts).takeIf { it.isNotEmpty() }?.let { m ->
            root.put("layout", JSONObject().also { o -> m.toSortedMap().forEach { (k, v) -> o.put(k, v) } })
        }
        root.put("accounts", s.accounts.toJson {
            JSONObject().put("id", it.id).put("name", it.name).put("type", it.type.name)
                .put("initialBalance", it.initialBalance).put("color", it.color).put("includeInTotal", it.includeInTotal)
                .put("archived", it.archived).put("sortOrder", it.sortOrder)
        })
        root.put("cards", s.cards.toJson {
            JSONObject().put("id", it.id).put("name", it.name).put("limitAmount", it.limitAmount)
                .put("closingDay", it.closingDay).put("dueDay", it.dueDay).put("color", it.color)
                .put("payAccountId", it.payAccountId.orNull()).put("archived", it.archived)
        })
        root.put("categories", s.categories.toJson {
            JSONObject().put("id", it.id).put("name", it.name).put("kind", it.kind.name).put("icon", it.icon)
                .put("color", it.color).put("keywords", it.keywords).put("archived", it.archived).put("sortOrder", it.sortOrder)
        })
        root.put("transactions", s.txs.toJson {
            JSONObject().put("id", it.id).put("type", it.type.name).put("amount", it.amount)
                .put("date", it.date.toString()).put("description", it.description)
                .put("categoryId", it.categoryId.orNull()).put("accountId", it.accountId.orNull())
                .put("toAccountId", it.toAccountId.orNull()).put("cardId", it.cardId.orNull())
                .put("invoiceYm", it.invoiceYm.orNull()).put("installmentGroup", it.installmentGroup.orNull())
                .put("installmentNumber", it.installmentNumber).put("installmentTotal", it.installmentTotal)
                .put("investmentId", it.investmentId.orNull()).put("goalId", it.goalId.orNull())
                .put("billId", it.billId.orNull()).put("billYm", it.billYm.orNull()).put("note", it.note)
                .put("createdAt", it.createdAt).put("debtId", it.debtId.orNull())
                // Só aparece em movimentações importadas: o backup de quem não importa nada não muda.
                .apply { it.importKey?.let { k -> put("importKey", k) } }
        })
        root.put("investments", s.investments.toJson {
            JSONObject().put("id", it.id).put("name", it.name).put("kind", it.kind.name).put("color", it.color)
                .put("archived", it.archived).put("createdAt", it.createdAt)
        })
        root.put("yields", s.yields.toJson {
            JSONObject().put("id", it.id).put("investmentId", it.investmentId).put("date", it.date.toString())
                .put("amount", it.amount).put("note", it.note)
        })
        root.put("goals", s.goals.toJson {
            JSONObject().put("id", it.id).put("name", it.name).put("target", it.target)
                .put("deadline", it.deadline?.toString().orNull()).put("emoji", it.emoji).put("color", it.color)
                .put("archived", it.archived).put("createdAt", it.createdAt)
                // DAD-14 (1.7): a ilustração; o emoji fica para as versões antigas que lerem este backup.
                .apply { it.art?.let { a -> put("art", a) } }
        })
        root.put("bills", s.bills.toJson {
            JSONObject().put("id", it.id).put("name", it.name).put("amount", it.amount).put("dueDay", it.dueDay)
                .put("kind", it.kind.name).put("categoryId", it.categoryId.orNull()).put("accountId", it.accountId.orNull())
                .put("cardId", it.cardId.orNull()).put("remind", it.remind).put("remindDaysBefore", it.remindDaysBefore)
                .put("active", it.active).put("startYm", it.startYm).put("createdAt", it.createdAt)
                .put("every", it.every).put("installments", it.installments).put("cashAmount", it.cashAmount).put("endYm", it.endYm)
        })
        root.put("budgets", s.budgets.toJson {
            JSONObject().put("categoryId", it.categoryId).put("limitAmount", it.limitAmount)
        })
        root.put("debts", s.debts.toJson {
            JSONObject().put("id", it.id).put("name", it.name).put("creditor", it.creditor).put("kind", it.kind.name)
                .put("color", it.color).put("initialBalance", it.initialBalance)
                .put("installmentAmount", it.installmentAmount).put("installmentCount", it.installmentCount)
                .put("paidBefore", it.paidBefore).put("dueDay", it.dueDay).put("startYm", it.startYm)
                .put("deadline", it.deadline?.toString().orNull()).put("accountId", it.accountId.orNull())
                .put("remind", it.remind).put("remindDaysBefore", it.remindDaysBefore).put("note", it.note)
                .put("archived", it.archived).put("createdAt", it.createdAt).put("side", it.side.name)
        })
        root.put("debtAdjustments", s.debtAdjustments.toJson {
            JSONObject().put("id", it.id).put("debtId", it.debtId).put("date", it.date.toString())
                .put("amount", it.amount).put("note", it.note).put("createdAt", it.createdAt)
        })
        // DAD-10: campo novo só aparece quando usado (o backup de quem não usa não muda).
        if (s.budgetAdjustments.isNotEmpty()) root.put("budgetAdjustments", s.budgetAdjustments.toJson {
            JSONObject().put("id", it.id).put("ym", it.ym).put("categoryId", it.categoryId).put("amount", it.amount)
                .put("moveGroup", it.moveGroup.orNull()).put("createdAt", it.createdAt)
        })
        if (s.noSpendDays.isNotEmpty()) root.put("noSpendDays", s.noSpendDays.toJson {
            JSONObject().put("date", it.date.toString()).put("createdAt", it.createdAt)
        })
        // DAD-16 (1.6): os meses pulados das contas fixas.
        if (s.billSkips.isNotEmpty()) root.put("billSkips", s.billSkips.toJson {
            JSONObject().put("billId", it.billId).put("ym", it.ym).put("createdAt", it.createdAt)
        })
        return root.toString(1)
    }

    /** [exportedAt]: quando o backup foi salvo (nulo se o arquivo não disser). [testMode]: cópia dos dados de teste. */
    data class Restored(
        val snapshot: Snapshot,
        val version: Int,
        val exportedAt: Long? = null,
        val testMode: Boolean = false,
        /** RF-ORG-04 (1.7): a arrumação das telas que veio no backup (vazio nos backups antigos). */
        val layouts: Map<String, String> = emptyMap(),
    )

    /** Backup de uma versão mais nova do Cryo (a mensagem é a de cada língua; quem precisa saber o motivo olha o tipo). */
    class NewerVersion : IllegalArgumentException(Res.s(R.string.backup_newer_version))

    /** RF-SEG-04: o arquivo é protegido com senha; quem chama pede a senha e abre com [BackupCrypto]. */
    class PasswordNeeded : IllegalArgumentException(Res.s(R.string.sec_password_needed))

    /** Lê um backup (de qualquer versão do Cryo). Lança exceção com mensagem amigável se o arquivo não for do Cryo. */
    fun import(json: String): Restored {
        if (BackupCrypto.isEncrypted(json)) throw PasswordNeeded()
        val root = try { JSONObject(json) } catch (e: Exception) { throw IllegalArgumentException(Res.s(R.string.backup_invalid_file)) }
        if (root.optString("app") != "Cryo") throw IllegalArgumentException(Res.s(R.string.backup_not_cryo_file))
        val version = root.optInt("version", 1)
        if (version > VERSION) throw NewerVersion()
        // Um arquivo estragado ou mexido à mão (tipo que não existe, data torta, campo faltando) vira uma mensagem que a
        // pessoa entende, nunca o texto cru do erro; e o que foi lido passa por [checked] antes de chegar ao app.
        val snapshot = try {
            checked(read(root))
        } catch (e: Exception) {
            throw IllegalArgumentException(Res.s(R.string.backup_invalid_file))
        }
        // RF-ORG-04: a arrumação é só um ajuste de tela; se vier estragada, fica de fora (os dados continuam valendo).
        val layouts = runCatching {
            root.optJSONObject("layout")?.let { o -> o.keys().asSequence().associateWith { k -> o.optString(k) } }.orEmpty()
        }.getOrDefault(emptyMap()).let { io.github.h3yk0.cryo.domain.Layouts.clean(it) }
        return Restored(snapshot, version, root.optLong("exportedAt", 0L).takeIf { it > 0 }, root.optBoolean("testMode", false), layouts)
    }

    private fun money(v: Long, signed: Boolean = false): Long {
        require(v <= io.github.h3yk0.cryo.domain.Money.MAX_CENTS && v >= (if (signed) -io.github.h3yk0.cryo.domain.Money.MAX_CENTS else 0L))
        return v
    }

    /** Mês no formato AAAAMM de verdade (o resto do app monta datas com ele). */
    private fun ym(v: Int): Int {
        require(v / 100 in 1970..2200 && v % 100 in 1..12)
        return v
    }

    private fun day(d: LocalDate): LocalDate {
        require(d.year in 1970..2200)
        return d
    }

    /**
     * RF-SEG-08: confere o que veio do arquivo. O app inteiro conta com estas regras (valores nunca negativos nem absurdos,
     * meses e datas de verdade): um backup que as quebra travaria o Cryo a cada abertura. Dias de fechamento e vencimento e
     * contadores fora da faixa são acertados; o resto é recusado.
     */
    private fun checked(s: Snapshot): Snapshot = s.copy(
        accounts = s.accounts.map { it.copy(initialBalance = money(it.initialBalance, signed = true)) },
        cards = s.cards.map { it.copy(limitAmount = money(it.limitAmount), closingDay = it.closingDay.coerceIn(1, 31), dueDay = it.dueDay.coerceIn(1, 31)) },
        txs = s.txs.map {
            it.copy(
                amount = money(it.amount), date = day(it.date), invoiceYm = it.invoiceYm?.let(::ym),
                // RF-CFX: 0 sem conta fixa = a pessoa disse que a movimentação não é pagamento de conta fixa.
                billYm = it.billYm?.let { v -> if (v == io.github.h3yk0.cryo.domain.BillMatcher.NOT_A_BILL && it.billId == null) v else ym(v) },
                installmentNumber = it.installmentNumber.coerceIn(0, 999), installmentTotal = it.installmentTotal.coerceIn(0, 999),
            )
        },
        yields = s.yields.map { it.copy(amount = money(it.amount, signed = true), date = day(it.date)) },
        goals = s.goals.map { it.copy(target = money(it.target), deadline = it.deadline?.let(::day)) },
        bills = s.bills.map {
            it.copy(
                amount = money(it.amount), dueDay = it.dueDay.coerceIn(1, 31), startYm = ym(it.startYm),
                remindDaysBefore = it.remindDaysBefore.coerceIn(0, 31), every = it.every.coerceIn(1, 12),
                installments = it.installments.coerceIn(1, 12), cashAmount = money(it.cashAmount),
                endYm = if (it.endYm == 0) 0 else ym(it.endYm),
            )
        },
        budgets = s.budgets.map { it.copy(limitAmount = money(it.limitAmount)) },
        debts = s.debts.map {
            it.copy(
                initialBalance = money(it.initialBalance), installmentAmount = money(it.installmentAmount),
                installmentCount = it.installmentCount.coerceIn(0, 999), paidBefore = it.paidBefore.coerceIn(0, 999),
                dueDay = it.dueDay.coerceIn(1, 31), startYm = ym(it.startYm), deadline = it.deadline?.let(::day),
                remindDaysBefore = it.remindDaysBefore.coerceIn(0, 31),
            )
        },
        debtAdjustments = s.debtAdjustments.map { it.copy(amount = money(it.amount, signed = true), date = day(it.date)) },
        budgetAdjustments = s.budgetAdjustments.map { it.copy(amount = money(it.amount, signed = true), ym = ym(it.ym)) },
        noSpendDays = s.noSpendDays.map { it.copy(date = day(it.date)) },
        billSkips = s.billSkips.map { it.copy(ym = ym(it.ym)) },
    )

    private fun read(root: JSONObject): Snapshot {
        return Snapshot(
            accounts = root.getJSONArray("accounts").mapObj {
                Account(
                    id = it.getLong("id"), name = it.getString("name"), type = AccountType.valueOf(it.getString("type")),
                    initialBalance = it.getLong("initialBalance"), color = it.getInt("color"),
                    includeInTotal = it.optBoolean("includeInTotal", true), archived = it.optBoolean("archived"),
                    sortOrder = it.optInt("sortOrder"),
                )
            },
            cards = root.getJSONArray("cards").mapObj {
                CreditCard(
                    id = it.getLong("id"), name = it.getString("name"), limitAmount = it.getLong("limitAmount"),
                    closingDay = it.getInt("closingDay"), dueDay = it.getInt("dueDay"), color = it.getInt("color"),
                    payAccountId = it.optLongOrNull("payAccountId"), archived = it.optBoolean("archived"),
                )
            },
            categories = root.getJSONArray("categories").mapObj {
                Category(
                    id = it.getLong("id"), name = it.getString("name"), kind = CategoryKind.valueOf(it.getString("kind")),
                    icon = it.getString("icon"), color = it.getInt("color"), keywords = it.optString("keywords"),
                    archived = it.optBoolean("archived"), sortOrder = it.optInt("sortOrder"),
                )
            },
            txs = root.getJSONArray("transactions").mapObj {
                Tx(
                    id = it.getLong("id"), type = TxType.valueOf(it.getString("type")), amount = it.getLong("amount"),
                    date = LocalDate.parse(it.getString("date")), description = it.optString("description"),
                    categoryId = it.optLongOrNull("categoryId"), accountId = it.optLongOrNull("accountId"),
                    toAccountId = it.optLongOrNull("toAccountId"), cardId = it.optLongOrNull("cardId"),
                    invoiceYm = it.optIntOrNull("invoiceYm"), installmentGroup = it.optStr("installmentGroup"),
                    installmentNumber = it.optInt("installmentNumber"), installmentTotal = it.optInt("installmentTotal"),
                    investmentId = it.optLongOrNull("investmentId"), goalId = it.optLongOrNull("goalId"),
                    billId = it.optLongOrNull("billId"), billYm = it.optIntOrNull("billYm"), note = it.optString("note"),
                    createdAt = it.optLong("createdAt"), debtId = it.optLongOrNull("debtId"),
                    importKey = it.optStr("importKey"),
                )
            },
            investments = root.getJSONArray("investments").mapObj {
                Investment(
                    id = it.getLong("id"), name = it.getString("name"), kind = InvestmentKind.valueOf(it.getString("kind")),
                    color = it.getInt("color"), archived = it.optBoolean("archived"), createdAt = it.optLong("createdAt"),
                )
            },
            yields = root.getJSONArray("yields").mapObj {
                InvestmentYield(
                    id = it.getLong("id"), investmentId = it.getLong("investmentId"),
                    date = LocalDate.parse(it.getString("date")), amount = it.getLong("amount"), note = it.optString("note"),
                )
            },
            goals = root.getJSONArray("goals").mapObj {
                Goal(
                    id = it.getLong("id"), name = it.getString("name"), target = it.getLong("target"),
                    deadline = it.optStr("deadline")?.let(LocalDate::parse), emoji = it.optString("emoji"),
                    color = it.getInt("color"), archived = it.optBoolean("archived"), createdAt = it.optLong("createdAt"),
                    // Backups até a 1.6 só têm o emoji: vira a ilustração equivalente (RF-ILU-03).
                    art = it.optStr("art") ?: io.github.h3yk0.cryo.domain.GoalArt.fromLegacy(it.optString("emoji")).key,
                )
            },
            bills = root.getJSONArray("bills").mapObj {
                Bill(
                    id = it.getLong("id"), name = it.getString("name"), amount = it.getLong("amount"),
                    dueDay = it.getInt("dueDay"), kind = CategoryKind.valueOf(it.getString("kind")),
                    categoryId = it.optLongOrNull("categoryId"), accountId = it.optLongOrNull("accountId"),
                    cardId = it.optLongOrNull("cardId"), remind = it.optBoolean("remind", true),
                    remindDaysBefore = it.optInt("remindDaysBefore", 1), active = it.optBoolean("active", true),
                    startYm = it.getInt("startYm"), createdAt = it.optLong("createdAt"),
                    // 1.5: ritmo, parcelas e prazo. Backup antigo não tem: vira a conta mensal de sempre.
                    every = it.optInt("every", 1), installments = it.optInt("installments", 1),
                    cashAmount = it.optLong("cashAmount", 0), endYm = it.optInt("endYm", 0),
                )
            },
            budgets = root.getJSONArray("budgets").mapObj {
                Budget(categoryId = it.getLong("categoryId"), limitAmount = it.getLong("limitAmount"))
            },
            debts = root.optJSONArray("debts")?.mapObj {
                Debt(
                    id = it.getLong("id"), name = it.getString("name"), creditor = it.optString("creditor"),
                    kind = DebtKind.valueOf(it.getString("kind")), color = it.getInt("color"),
                    initialBalance = it.getLong("initialBalance"), installmentAmount = it.optLong("installmentAmount"),
                    installmentCount = it.optInt("installmentCount"), paidBefore = it.optInt("paidBefore"),
                    dueDay = it.optInt("dueDay", 10), startYm = it.getInt("startYm"),
                    deadline = it.optStr("deadline")?.let(LocalDate::parse), accountId = it.optLongOrNull("accountId"),
                    remind = it.optBoolean("remind", true), remindDaysBefore = it.optInt("remindDaysBefore", 1),
                    note = it.optString("note"), archived = it.optBoolean("archived"), createdAt = it.optLong("createdAt"),
                    // DAD-18: os backups até a versão 2 não têm o lado (todas eram "eu devo").
                    side = it.optStr("side")?.let(DebtSide::valueOf) ?: DebtSide.I_OWE,
                )
            }.orEmpty(),
            debtAdjustments = root.optJSONArray("debtAdjustments")?.mapObj {
                DebtAdjustment(
                    id = it.getLong("id"), debtId = it.getLong("debtId"), date = LocalDate.parse(it.getString("date")),
                    // ERR-098: os backups até a versão 2 não têm a hora do ajuste (só havia "Eu devo", onde ela não conta).
                    amount = it.getLong("amount"), note = it.optString("note"), createdAt = it.optLong("createdAt"),
                )
            }.orEmpty(),
            budgetAdjustments = root.optJSONArray("budgetAdjustments")?.mapObj {
                io.github.h3yk0.cryo.data.db.BudgetAdjustment(
                    id = it.getLong("id"), ym = it.getInt("ym"), categoryId = it.getLong("categoryId"), amount = it.getLong("amount"),
                    moveGroup = it.optStr("moveGroup"), createdAt = it.optLong("createdAt"),
                )
            }.orEmpty(),
            noSpendDays = root.optJSONArray("noSpendDays")?.mapObj {
                io.github.h3yk0.cryo.data.db.NoSpendDay(date = LocalDate.parse(it.getString("date")), createdAt = it.optLong("createdAt"))
            }.orEmpty(),
            billSkips = root.optJSONArray("billSkips")?.mapObj {
                io.github.h3yk0.cryo.data.db.BillSkip(billId = it.getLong("billId"), ym = it.getInt("ym"), createdAt = it.optLong("createdAt"))
            }.orEmpty(),
        )
    }

    private const val FORMULA_START = "=+-@\t\r"

    /** CSV com ";" (abre direto no Excel/Planilhas em português). */
    fun csv(s: Snapshot, today: LocalDate): String {
        val l = Ledger(s, today)
        // Um texto que começa com = + - @ (ou tabulação) é lido como fórmula pelo Excel e pelo Planilhas: a descrição de uma
        // movimentação importada de um extrato poderia rodar um comando ao abrir a planilha. Um apóstrofo na frente desarma.
        fun esc(raw: String): String {
            val v = if (raw.isNotEmpty() && raw[0] in FORMULA_START) "'" + raw else raw
            return if (v.contains(';') || v.contains('"') || v.contains('\n') || v.contains('\r')) "\"" + v.replace("\"", "\"\"") + "\"" else v
        }
        fun money(c: Long): String {
            val a = kotlin.math.abs(c)
            return (if (c < 0) "-" else "") + "${a / 100},${(a % 100).toString().padStart(2, '0')}"
        }
        val typeName = mapOf(
            TxType.EXPENSE to Res.s(R.string.wallet_despesa), TxType.INCOME to Res.s(R.string.wallet_receita), TxType.TRANSFER to Res.s(R.string.common_transferencia),
            TxType.CARD_PAYMENT to Res.s(R.string.common_pagamento_fatura), TxType.INVEST_IN to Res.s(R.string.wallet_aporte), TxType.INVEST_OUT to Res.s(R.string.wallet_resgate),
            TxType.GOAL_IN to Res.s(R.string.common_guardado_meta), TxType.GOAL_OUT to Res.s(R.string.common_retirado_meta),
            TxType.DEBT_IN to Res.s(R.string.common_emprestimo_recebido),
            TxType.LEND_OUT to Res.s(R.string.common_emprestei), TxType.LEND_IN to Res.s(R.string.common_recebi_de_volta),
        )
        val sb = StringBuilder("\uFEFF")
        sb.append(Res.s(R.string.backup_data_tipo_descricao_categoria))
        for (t in s.txs.sortedBy { it.date }) {
            val signed = when (t.type) {
                TxType.EXPENSE, TxType.CARD_PAYMENT, TxType.INVEST_IN, TxType.GOAL_IN, TxType.LEND_OUT -> -t.amount
                TxType.TRANSFER -> t.amount
                else -> t.amount
            }
            val dest = when (t.type) {
                TxType.TRANSFER -> l.accountName(t.toAccountId)
                TxType.INVEST_IN, TxType.INVEST_OUT -> t.investmentId?.let { l.investment[it]?.name } ?: ""
                TxType.GOAL_IN, TxType.GOAL_OUT -> t.goalId?.let { l.goal[it]?.name } ?: ""
                TxType.DEBT_IN, TxType.LEND_IN -> l.accountName(t.accountId)
                // RF-DIV-13: para quem foi o empréstimo.
                TxType.LEND_OUT -> t.debtId?.let { l.debt[it]?.name } ?: ""
                else -> ""
            }
            sb.append(
                listOf(
                    t.date.toString(), typeName.getValue(t.type), esc(t.description),
                    esc(t.categoryId?.let { l.category[it]?.name } ?: ""),
                    esc(t.accountId?.let { l.account[it]?.name } ?: ""), esc(dest),
                    esc(t.cardId?.let { l.card[it]?.name } ?: ""),
                    if (t.installmentTotal > 1) "${t.installmentNumber}/${t.installmentTotal}" else "",
                    money(signed), esc(t.note), esc(t.debtId?.let { l.debt[it]?.name } ?: ""),
                ).joinToString(";"),
            ).append('\n')
        }
        return sb.toString()
    }
}
