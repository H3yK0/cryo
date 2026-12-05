// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/* ------------------------------------------------------------------
 * Modelo de dados do Cryo.
 * Todos os valores em dinheiro são guardados em CENTAVOS (Long),
 * assim R$ 12,34 = 1234. Isso evita erros de arredondamento.
 * ------------------------------------------------------------------ */

enum class AccountType { CHECKING, SAVINGS, CASH, BENEFIT, OTHER }

enum class CategoryKind { EXPENSE, INCOME }

/**
 * Tipos de movimentação:
 * - EXPENSE: saída (de uma conta OU de um cartão de crédito)
 * - INCOME: entrada em uma conta (ou estorno no cartão)
 * - TRANSFER: de uma conta (accountId) para outra (toAccountId)
 * - CARD_PAYMENT: pagamento de fatura (accountId -> cardId)
 * - INVEST_IN / INVEST_OUT: aporte e resgate de investimento
 * - GOAL_IN / GOAL_OUT: guardar e retirar dinheiro de uma meta/caixinha
 * - DEBT_IN: dinheiro emprestado que entrou numa conta (aumenta a dívida, não é receita)
 * - LEND_OUT (2.0, "Emprestei"): dinheiro que saiu de uma conta para alguém que fica devendo (DAD-18, RF-DIV-13)
 * - LEND_IN (2.0, "Recebi de volta"): o que essa pessoa devolveu, entrando numa conta
 *
 * O pagamento de uma dívida é uma EXPENSE comum com debtId preenchido:
 * assim ele entra no "Saiu" do mês, nas categorias e na previsão como qualquer gasto.
 * Já emprestar não é gasto e receber de volta não é renda (o dinheiro continua sendo da pessoa, só está com outra,
 * como numa caixinha): LEND_OUT e LEND_IN ficam fora do "Saiu", do "Entrou" e dos orçamentos, ligados pelo debtId.
 * Os tipos novos entram sempre no fim (o banco guarda o nome, e as versões antigas nunca leem um backup da versão 3).
 */
enum class TxType { EXPENSE, INCOME, TRANSFER, CARD_PAYMENT, INVEST_IN, INVEST_OUT, GOAL_IN, GOAL_OUT, DEBT_IN, LEND_OUT, LEND_IN }

enum class InvestmentKind { SAVINGS, FIXED_INCOME, TREASURY, STOCKS, REITS, FUNDS, CRYPTO, PENSION, OTHER }

/** Empréstimo, financiamento, cartão ou cheque especial, acordo, pessoa (amigo/família), outra. */
enum class DebtKind { LOAN, FINANCING, CARD, AGREEMENT, PERSON, OTHER }

/**
 * O lado da dívida (2.0, DAD-18): [I_OWE] = eu devo (tudo o que existia até a 1.9); [OWED_TO_ME] = me devem ("Me devem",
 * RF-DIV-10): alguém pegou dinheiro meu e vai devolver.
 */
enum class DebtSide { I_OWE, OWED_TO_ME }

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: AccountType = AccountType.CHECKING,
    val initialBalance: Long = 0,
    val color: Int,
    val includeInTotal: Boolean = true,
    val archived: Boolean = false,
    val sortOrder: Int = 0,
)

@Entity(tableName = "cards")
data class CreditCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val limitAmount: Long,
    val closingDay: Int,
    val dueDay: Int,
    val color: Int,
    val payAccountId: Long? = null,
    val archived: Boolean = false,
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: CategoryKind,
    val icon: String,
    val color: Int,
    /** Palavras (separadas por vírgula) que ajudam o registro por frase a reconhecer a categoria. */
    val keywords: String = "",
    val archived: Boolean = false,
    val sortOrder: Int = 0,
)

@Entity(
    tableName = "transactions",
    indices = [
        Index("date"), Index("accountId"), Index("cardId"), Index("categoryId"),
        Index("installmentGroup"), Index("billId"), Index("investmentId"), Index("goalId"), Index("debtId"),
        Index("importKey"),
    ],
)
data class Tx(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TxType,
    /** Sempre positivo, em centavos. */
    val amount: Long,
    val date: LocalDate,
    val description: String = "",
    val categoryId: Long? = null,
    val accountId: Long? = null,
    val toAccountId: Long? = null,
    val cardId: Long? = null,
    /** Fatura do cartão (ano*100 + mês de vencimento). */
    val invoiceYm: Int? = null,
    val installmentGroup: String? = null,
    val installmentNumber: Int = 0,
    val installmentTotal: Int = 0,
    val investmentId: Long? = null,
    val goalId: Long? = null,
    val billId: Long? = null,
    val billYm: Int? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    /** Dívida ligada a este lançamento (pagamento ou dinheiro emprestado). */
    val debtId: Long? = null,
    /** Marca de quem veio de um extrato importado (para não importar a mesma movimentação duas vezes). */
    val importKey: String? = null,
)

@Entity(tableName = "investments")
data class Investment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: InvestmentKind = InvestmentKind.FIXED_INCOME,
    val color: Int,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

/** Rendimento (positivo) ou desvalorização (negativo) registrado ao atualizar o valor de um investimento. */
@Entity(tableName = "investment_yields", indices = [Index("investmentId")])
data class InvestmentYield(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val investmentId: Long,
    val date: LocalDate,
    val amount: Long,
    val note: String = "",
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val target: Long,
    val deadline: LocalDate? = null,
    /** Só para backups lidos por versões antigas (até a 1.6): o app não mostra mais emoji (RF-ILU-01). */
    val emoji: String = "",
    val color: Int,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    /** DAD-14: a ilustração da meta ([io.github.h3yk0.cryo.domain.GoalArt]); nula = a do emoji antigo, ou o alvo. */
    val art: String? = null,
)

/** Conta fixa mensal (a pagar) ou recebimento fixo (a receber). */
@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Long,
    val dueDay: Int,
    val kind: CategoryKind = CategoryKind.EXPENSE,
    val categoryId: Long? = null,
    val accountId: Long? = null,
    val cardId: Long? = null,
    val remind: Boolean = true,
    val remindDaysBefore: Int = 1,
    val active: Boolean = true,
    val startYm: Int,
    val createdAt: Long = System.currentTimeMillis(),
    /** RF-CFX-09: de quantos em quantos meses ela vence (1 mensal, 2 bimestral, 3 trimestral, 6 semestral, 12 anual). */
    @ColumnInfo(defaultValue = "1") val every: Int = 1,
    /** RF-CFX-10: em quantas parcelas mensais seguidas se paga cada ciclo (1 = à vista). [amount] é o valor de cada uma. */
    @ColumnInfo(defaultValue = "1") val installments: Int = 1,
    /** RF-CFX-10: o preço à vista, quando parcelado (0 = não informado). A diferença são os juros. */
    @ColumnInfo(defaultValue = "0") val cashAmount: Long = 0,
    /** RF-CFX-11: último mês em que ela vence (0 = sem prazo para acabar). */
    @ColumnInfo(defaultValue = "0") val endYm: Int = 0,
)

/**
 * DAD-12: ajuste do orçamento **só num mês** (1.7): um remanejamento cria duas linhas com o mesmo [moveGroup] (sai de uma
 * categoria, entra na outra); mudar o limite só deste mês cria uma linha sem par. Limite do mês = limite + soma dos ajustes.
 */
@Entity(tableName = "budget_adjustments", indices = [Index("ym")])
data class BudgetAdjustment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ym: Int,
    val categoryId: Long,
    val amount: Long,
    val moveGroup: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * DAD-16 (1.6, RF-FIX-12): o mês ([ym] AAAAMM) em que a conta fixa foi pulada (a academia que não cobra nas férias). Não
 * cria lançamento nenhum: o mês sai da lista, dos avisos, das previstas, da previsão e da projeção.
 */
@Entity(tableName = "bill_skips", primaryKeys = ["billId", "ym"])
data class BillSkip(
    val billId: Long,
    val ym: Int,
    val createdAt: Long = System.currentTimeMillis(),
)

/** DAD-13: um dia que a pessoa confirmou que foi sem gastos (conta na sequência, RF-MOM-03). */
@Entity(tableName = "no_spend_days")
data class NoSpendDay(
    @PrimaryKey val date: LocalDate,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey val categoryId: Long,
    val limitAmount: Long,
)

/**
 * Uma dívida: empréstimo, financiamento, acordo, dinheiro que você deve a alguém...
 *
 * Quanto falta pagar = initialBalance + dinheiro emprestado depois (DEBT_IN)
 *                      + ajustes (juros, descontos) − pagamentos.
 *
 * Desde a 2.0, também o que alguém te deve ([side] = OWED_TO_ME, "Me devem", DAD-18). Aí [creditor] é quem deve,
 * e quanto falta receber = initialBalance + o que você emprestou depois (LEND_OUT) + ajustes − o que voltou (LEND_IN).
 */
@Entity(tableName = "debts")
data class Debt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Com quem é a dívida (banco, loja, pessoa). */
    val creditor: String = "",
    val kind: DebtKind = DebtKind.LOAN,
    val color: Int,
    /** Quanto faltava pagar no dia do cadastro, em centavos. */
    val initialBalance: Long,
    /** Valor de cada parcela (0 = sem parcelas fixas: paga quando puder). */
    val installmentAmount: Long = 0,
    /** Total de parcelas do contrato. */
    val installmentCount: Int = 0,
    /** Parcelas pagas antes de cadastrar a dívida no Cryo. */
    val paidBefore: Int = 0,
    /** Dia do vencimento das parcelas. */
    val dueDay: Int = 10,
    /** Mês (ano*100 + mês) da primeira parcela a pagar acompanhada pelo Cryo. */
    val startYm: Int,
    /** Prazo combinado para quitar (dívidas sem parcelas). */
    val deadline: LocalDate? = null,
    /** Conta usada normalmente para pagar. */
    val accountId: Long? = null,
    val remind: Boolean = true,
    val remindDaysBefore: Int = 1,
    val note: String = "",
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    /** Eu devo ou me devem (2.0, DAD-18). Quem vem da 1.9 fica com "eu devo" (o valor padrão da coluna). */
    @ColumnInfo(defaultValue = "I_OWE") val side: DebtSide = DebtSide.I_OWE,
)

/** Mudança no saldo da dívida sem dinheiro saindo da conta: juros e encargos (+) ou descontos (−). */
@Entity(tableName = "debt_adjustments", indices = [Index("debtId")])
data class DebtAdjustment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val debtId: Long,
    val date: LocalDate,
    val amount: Long,
    val note: String = "",
    /**
     * Quando foi anotado (2.0, ERR-098): em "Me devem", no mesmo dia, vale a ordem em que as coisas foram anotadas
     * ([io.github.h3yk0.cryo.domain.DebtMath.receivableTimeline]). Os ajustes de antes da 2.0 ficam com 0 (só existiam
     * em "Eu devo", onde a ordem não muda nada).
     */
    @ColumnInfo(defaultValue = "0") val createdAt: Long = System.currentTimeMillis(),
)
