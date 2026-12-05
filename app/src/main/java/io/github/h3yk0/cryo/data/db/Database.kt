// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.AutoMigration
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.domain.normalized
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class Converters {
    @TypeConverter fun dateToLong(d: LocalDate?): Long? = d?.toEpochDay()
    @TypeConverter fun longToDate(v: Long?): LocalDate? = v?.let(LocalDate::ofEpochDay)
}

@Dao
interface CryoDao {
    // ---------- leitura reativa (a tela se atualiza sozinha) ----------
    @Query("SELECT * FROM accounts ORDER BY sortOrder, id") fun accounts(): Flow<List<Account>>
    @Query("SELECT * FROM cards ORDER BY id") fun cards(): Flow<List<CreditCard>>
    @Query("SELECT * FROM categories ORDER BY sortOrder, id") fun categories(): Flow<List<Category>>
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC") fun txs(): Flow<List<Tx>>
    @Query("SELECT * FROM investments ORDER BY id") fun investments(): Flow<List<Investment>>
    @Query("SELECT * FROM investment_yields ORDER BY date DESC, id DESC") fun yields(): Flow<List<InvestmentYield>>
    @Query("SELECT * FROM goals ORDER BY id") fun goals(): Flow<List<Goal>>
    @Query("SELECT * FROM bills ORDER BY dueDay, name") fun bills(): Flow<List<Bill>>
    @Query("SELECT * FROM budgets") fun budgets(): Flow<List<Budget>>
    @Query("SELECT * FROM debts ORDER BY id") fun debts(): Flow<List<Debt>>
    @Query("SELECT * FROM debt_adjustments ORDER BY date DESC, id DESC") fun debtAdjustments(): Flow<List<DebtAdjustment>>
    @Query("SELECT * FROM budget_adjustments ORDER BY ym, id") fun budgetAdjustments(): Flow<List<BudgetAdjustment>>
    @Query("SELECT * FROM no_spend_days ORDER BY date") fun noSpendDays(): Flow<List<NoSpendDay>>
    @Query("SELECT * FROM bill_skips ORDER BY ym, billId") fun billSkips(): Flow<List<BillSkip>>

    // ---------- leitura única (lembretes e backup) ----------
    @Query("SELECT * FROM accounts ORDER BY sortOrder, id") suspend fun accountsOnce(): List<Account>
    @Query("SELECT * FROM cards ORDER BY id") suspend fun cardsOnce(): List<CreditCard>
    @Query("SELECT * FROM categories ORDER BY sortOrder, id") suspend fun categoriesOnce(): List<Category>
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC") suspend fun txsOnce(): List<Tx>
    @Query("SELECT * FROM investments ORDER BY id") suspend fun investmentsOnce(): List<Investment>
    @Query("SELECT * FROM investment_yields ORDER BY date DESC, id DESC") suspend fun yieldsOnce(): List<InvestmentYield>
    @Query("SELECT * FROM goals ORDER BY id") suspend fun goalsOnce(): List<Goal>
    @Query("SELECT * FROM bills ORDER BY dueDay, name") suspend fun billsOnce(): List<Bill>
    @Query("SELECT * FROM bills WHERE id = :id") suspend fun billById(id: Long): Bill?
    @Query("SELECT * FROM budgets") suspend fun budgetsOnce(): List<Budget>
    @Query("SELECT * FROM debts ORDER BY id") suspend fun debtsOnce(): List<Debt>
    @Query("SELECT * FROM debt_adjustments ORDER BY date DESC, id DESC") suspend fun debtAdjustmentsOnce(): List<DebtAdjustment>
    @Query("SELECT * FROM budget_adjustments ORDER BY ym, id") suspend fun budgetAdjustmentsOnce(): List<BudgetAdjustment>
    @Query("SELECT * FROM no_spend_days ORDER BY date") suspend fun noSpendDaysOnce(): List<NoSpendDay>
    @Query("SELECT * FROM bill_skips ORDER BY ym, billId") suspend fun billSkipsOnce(): List<BillSkip>

    // ---------- gravação ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putAccount(a: Account): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putAccounts(a: List<Account>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putCard(c: CreditCard): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putCards(c: List<CreditCard>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putCategory(c: Category): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putCategories(c: List<Category>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putTx(t: Tx): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putTxs(t: List<Tx>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putInvestment(i: Investment): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putInvestments(i: List<Investment>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putYield(y: InvestmentYield): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putYields(y: List<InvestmentYield>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putGoal(g: Goal): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putGoals(g: List<Goal>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putBill(b: Bill): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putBills(b: List<Bill>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putBudget(b: Budget)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putBudgets(b: List<Budget>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putDebt(d: Debt): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putDebts(d: List<Debt>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putDebtAdjustment(a: DebtAdjustment): Long
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putDebtAdjustments(a: List<DebtAdjustment>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putBudgetAdjustments(a: List<BudgetAdjustment>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putNoSpendDay(d: NoSpendDay)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putNoSpendDays(d: List<NoSpendDay>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putBillSkip(s: BillSkip)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putBillSkips(s: List<BillSkip>)

    // ---------- exclusão ----------
    @Query("DELETE FROM transactions WHERE id = :id") suspend fun deleteTx(id: Long)
    @Query("DELETE FROM transactions WHERE id IN (:ids)") suspend fun deleteTxs(ids: List<Long>)
    @Query("DELETE FROM transactions WHERE installmentGroup = :group") suspend fun deleteTxGroup(group: String)
    @Query("DELETE FROM transactions WHERE billId = :billId AND billYm = :ym") suspend fun deleteBillPayment(billId: Long, ym: Int)
    @Query("DELETE FROM accounts WHERE id = :id") suspend fun deleteAccount(id: Long)
    @Query("DELETE FROM cards WHERE id = :id") suspend fun deleteCard(id: Long)
    @Query("DELETE FROM categories WHERE id = :id") suspend fun deleteCategory(id: Long)
    @Query("DELETE FROM investments WHERE id = :id") suspend fun deleteInvestment(id: Long)
    @Query("DELETE FROM investment_yields WHERE investmentId = :id") suspend fun deleteYieldsOf(id: Long)
    @Query("DELETE FROM investment_yields WHERE id = :id") suspend fun deleteYield(id: Long)
    @Query("DELETE FROM transactions WHERE investmentId = :id") suspend fun deleteTxsOfInvestment(id: Long)
    @Query("DELETE FROM goals WHERE id = :id") suspend fun deleteGoal(id: Long)
    @Query("DELETE FROM transactions WHERE goalId = :id") suspend fun deleteTxsOfGoal(id: Long)
    @Query("DELETE FROM bills WHERE id = :id") suspend fun deleteBill(id: Long)
    @Query("UPDATE transactions SET billId = NULL, billYm = NULL WHERE billId = :id") suspend fun unlinkBill(id: Long)
    @Query("UPDATE transactions SET billId = :billId, billYm = :ym WHERE id = :id") suspend fun setBill(id: Long, billId: Long?, ym: Int?)
    @Query("DELETE FROM budgets WHERE categoryId = :id") suspend fun deleteBudget(id: Long)
    @Query("DELETE FROM debts WHERE id = :id") suspend fun deleteDebt(id: Long)
    @Query("DELETE FROM debt_adjustments WHERE debtId = :id") suspend fun deleteAdjustmentsOf(id: Long)
    @Query("DELETE FROM debt_adjustments WHERE id = :id") suspend fun deleteDebtAdjustment(id: Long)
    @Query("UPDATE transactions SET debtId = NULL WHERE debtId = :id") suspend fun unlinkDebt(id: Long)
    @Query("DELETE FROM budget_adjustments WHERE moveGroup = :group") suspend fun deleteBudgetMove(group: String)
    @Query("DELETE FROM budget_adjustments WHERE id = :id") suspend fun deleteBudgetAdjustment(id: Long)
    @Query("DELETE FROM budget_adjustments WHERE categoryId = :id") suspend fun deleteBudgetAdjustmentsOf(id: Long)
    @Query("DELETE FROM no_spend_days WHERE date = :date") suspend fun deleteNoSpendDay(date: LocalDate)
    @Query("DELETE FROM bill_skips WHERE billId = :billId AND ym = :ym") suspend fun deleteBillSkip(billId: Long, ym: Int)
    @Query("DELETE FROM bill_skips WHERE billId = :billId") suspend fun deleteBillSkipsOf(billId: Long)

    // ---------- consultas auxiliares ----------
    @Query("SELECT COUNT(*) FROM transactions WHERE accountId = :id OR toAccountId = :id") suspend fun countTxForAccount(id: Long): Int
    @Query("SELECT COUNT(*) FROM transactions WHERE cardId = :id") suspend fun countTxForCard(id: Long): Int
    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :id") suspend fun countTxForCategory(id: Long): Int
    @Query("SELECT COUNT(*) FROM categories") suspend fun categoryCount(): Int
    @Query("SELECT * FROM transactions WHERE id = :id") suspend fun txById(id: Long): Tx?
    @Query("SELECT * FROM debts WHERE id = :id") suspend fun debtById(id: Long): Debt?
    @Query("SELECT * FROM transactions WHERE debtId = :id") suspend fun txsOfDebt(id: Long): List<Tx>
    @Query("SELECT * FROM debt_adjustments WHERE debtId = :id") suspend fun adjustmentsOfDebt(id: Long): List<DebtAdjustment>
    @Query("SELECT id FROM transactions WHERE billId = :billId AND billYm = :ym LIMIT 1") suspend fun billPaymentId(billId: Long, ym: Int): Long?
    @Query(
        "SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE type = 'EXPENSE' AND categoryId = :cat AND date BETWEEN :start AND :end",
    )
    suspend fun categorySpent(cat: Long, start: LocalDate, end: LocalDate): Long

    @Query("DELETE FROM accounts") suspend fun clearAccounts()
    @Query("DELETE FROM cards") suspend fun clearCards()
    @Query("DELETE FROM categories") suspend fun clearCategories()
    @Query("DELETE FROM transactions") suspend fun clearTxs()
    @Query("DELETE FROM investments") suspend fun clearInvestments()
    @Query("DELETE FROM investment_yields") suspend fun clearYields()
    @Query("DELETE FROM goals") suspend fun clearGoals()
    @Query("DELETE FROM bills") suspend fun clearBills()
    @Query("DELETE FROM budgets") suspend fun clearBudgets()
    @Query("DELETE FROM debts") suspend fun clearDebts()
    @Query("DELETE FROM debt_adjustments") suspend fun clearDebtAdjustments()
    @Query("DELETE FROM budget_adjustments") suspend fun clearBudgetAdjustments()
    @Query("DELETE FROM no_spend_days") suspend fun clearNoSpendDays()
    @Query("DELETE FROM bill_skips") suspend fun clearBillSkips()
}

/**
 * Versão 1 → 2 (Cryo 1.1): o Room cria as tabelas de dívidas e a coluna debtId sozinho
 * (AutoMigration, comparando os esquemas salvos em app/schemas). Depois disso, aqui
 * adicionamos a categoria "Dívidas e empréstimos" para quem já usava o app.
 */
class Migration1To2 : AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) = DebtCategorySeed.ensure(db)
}

object DebtCategorySeed {
    /** Adiciona a categoria de dívidas se ainda não existir nenhuma parecida. */
    fun ensure(db: SupportSQLiteDatabase) {
        var exists = false
        db.query("SELECT name, icon FROM categories WHERE kind = 'EXPENSE'").use { c ->
            while (c.moveToNext()) {
                if (c.getString(1) == DefaultData.DEBT_ICON || c.getString(0).normalized().contains("divida")) exists = true
            }
        }
        if (exists) return
        val cat = DefaultData.debtCategory()
        db.execSQL("UPDATE categories SET sortOrder = sortOrder + 1 WHERE kind = 'EXPENSE' AND sortOrder >= ${cat.sortOrder}")
        db.insert(
            "categories", SQLiteDatabase.CONFLICT_NONE,
            ContentValues().apply {
                put("name", cat.name)
                put("kind", cat.kind.name)
                put("icon", cat.icon)
                put("color", cat.color)
                put("keywords", cat.keywords)
                put("archived", 0)
                put("sortOrder", cat.sortOrder)
            },
        )
    }
}

/** Versão 3 → 4: as metas que já existiam ganham a ilustração do emoji que tinham (DAD-14, RF-ILU-03). */
class Migration3To4 : AutoMigrationSpec {
    override fun onPostMigrate(db: SupportSQLiteDatabase) {
        val arts = ArrayList<Pair<Long, String>>()
        db.query("SELECT id, emoji FROM goals").use { c ->
            while (c.moveToNext()) arts += c.getLong(0) to io.github.h3yk0.cryo.domain.GoalArt.fromLegacy(c.getString(1)).key
        }
        arts.forEach { (id, art) -> db.execSQL("UPDATE goals SET art = ? WHERE id = ?", arrayOf<Any>(art, id)) }
    }
}

@Database(
    entities = [
        Account::class, CreditCard::class, Category::class, Tx::class, Investment::class,
        InvestmentYield::class, Goal::class, Bill::class, Budget::class, Debt::class, DebtAdjustment::class,
        BudgetAdjustment::class, NoSpendDay::class, BillSkip::class,
    ],
    version = 7,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2, spec = Migration1To2::class),
        // Versão 2 → 3 (Cryo 1.3): coluna importKey nas movimentações (importação de extratos).
        AutoMigration(from = 2, to = 3),
        // Versão 3 → 4 (Cryo 1.7): remanejar o orçamento só no mês, dias sem gastos e a ilustração das metas (DAD-12..14).
        AutoMigration(from = 3, to = 4, spec = Migration3To4::class),
        // Versão 4 → 5 (Cryo 1.5): a conta fixa ganha ritmo, parcelas, preço à vista e prazo (DAD-15). As colunas nascem
        // com o valor de sempre (mensal, uma parcela, sem prazo): quem já usa não vê diferença nenhuma.
        AutoMigration(from = 4, to = 5),
        // Versão 5 → 6 (Cryo 1.6): os meses pulados das contas fixas (DAD-16, RF-FIX-12). Só cria a tabela nova.
        AutoMigration(from = 5, to = 6),
        // Versão 6 → 7 (Cryo 2.0): o lado da dívida, "eu devo" ou "me devem" (DAD-18, RF-DIV-10). A coluna nasce com
        // "eu devo": as dívidas de quem já usa continuam como estão. Os tipos "Emprestei" e "Recebi de volta" não mudam
        // o esquema (o tipo é guardado pelo nome).
        AutoMigration(from = 6, to = 7),
    ],
)
@TypeConverters(Converters::class)
abstract class CryoDatabase : RoomDatabase() {
    abstract fun dao(): CryoDao

    companion object {
        const val NAME = "cryo.db"

        /** Banco do modo de teste (modo desenvolvedor): fica separado dos dados de verdade. */
        const val TEST_NAME = "cryo-teste.db"

        fun build(context: Context, name: String = NAME): CryoDatabase =
            Room.databaseBuilder(context, CryoDatabase::class.java, name).build()
    }
}
