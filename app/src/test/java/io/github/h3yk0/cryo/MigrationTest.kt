// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.data.db.CryoDatabase
import io.github.h3yk0.cryo.data.db.Debt
import io.github.h3yk0.cryo.domain.debtCategory
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.LocalDate

/**
 * Quem atualiza não pode perder nada: monta um banco exatamente como o de uma versão antiga
 * (a partir do esquema salvo em app/schemas/...) e abre com a versão atual.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = TestApp::class)
class MigrationTest {
    private val ctx = ApplicationProvider.getApplicationContext<Context>()

    /** Cria um banco vazio exatamente como o da [version] (pelo esquema salvo em app/schemas). */
    private fun createSchema(file: File, version: Int): SQLiteDatabase {
        val schema = JSONObject(File("schemas/io.github.h3yk0.cryo.data.db.CryoDatabase/$version.json").readText()).getJSONObject("database")
        assertEquals(version, schema.getInt("version"))
        file.parentFile?.mkdirs()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        val entities = schema.getJSONArray("entities")
        for (i in 0 until entities.length()) {
            val e = entities.getJSONObject(i)
            val table = e.getString("tableName")
            db.execSQL(e.getString("createSql").replace("\${TABLE_NAME}", table))
            val idx = e.optJSONArray("indices") ?: continue
            for (j in 0 until idx.length()) db.execSQL(idx.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
        }
        val setup = schema.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) db.execSQL(setup.getString(i))
        return db
    }

    @Test fun atualizaDa11Para13SemPerderNada() = runBlocking {
        val file = ctx.getDatabasePath("cryo.db")
        file.delete()
        val db = createSchema(file, 2)
        DefaultData.categories().forEach { c ->
            db.insert(
                "categories", null,
                ContentValues().apply {
                    put("name", c.name); put("kind", c.kind.name); put("icon", c.icon); put("color", c.color)
                    put("keywords", c.keywords); put("archived", 0); put("sortOrder", c.sortOrder)
                },
            )
        }
        db.insert(
            "transactions", null,
            ContentValues().apply {
                put("type", "EXPENSE"); put("amount", 4_200); put("date", LocalDate.of(2026, 10, 1).toEpochDay())
                put("description", "Mercado"); put("installmentNumber", 0); put("installmentTotal", 0)
                put("note", ""); put("createdAt", 0)
            },
        )
        db.version = 2
        db.close()

        val room = CryoDatabase.build(ctx)
        val dao = room.dao()
        val tx = dao.txById(1)!!
        assertEquals(4_200L, tx.amount)
        assertNull(tx.importKey)
        // a coluna nova funciona
        val id = dao.putTx(tx.copy(id = 0, importKey = "id:XYZ"))
        assertEquals("id:XYZ", dao.txById(id)!!.importKey)
        room.close()
    }

    /**
     * DAD-15 (1.5): a conta fixa ganha ritmo, parcelas, preço à vista e prazo. Quem vinha da 1.4 (banco 4) continua com
     * a conta mensal de sempre, e as colunas novas já funcionam.
     */
    /** DAD-16 (1.6): a migração 5→6 só cria a tabela dos meses pulados; nada do que existia muda. */
    @Test fun atualizaDa5Para6ComOsMesesPulados() = runBlocking {
        val file = ctx.getDatabasePath("cryo.db")
        file.delete()
        val db = createSchema(file, 5)
        db.insert(
            "bills", null,
            ContentValues().apply {
                put("name", "Academia"); put("amount", 12_000); put("dueDay", 10); put("kind", "EXPENSE")
                put("remind", 1); put("remindDaysBefore", 1); put("active", 1); put("startYm", 202601); put("createdAt", 0)
                put("every", 1); put("installments", 1); put("cashAmount", 0); put("endYm", 0)
            },
        )
        db.version = 5
        db.close()

        val room = CryoDatabase.build(ctx)
        val bill = room.dao().billsOnce().single()
        assertEquals("Academia", bill.name)
        assertEquals(0, room.dao().billSkipsOnce().size)
        room.dao().putBillSkip(io.github.h3yk0.cryo.data.db.BillSkip(bill.id, 202611))
        assertEquals(listOf(bill.id to 202611), room.dao().billSkipsOnce().map { it.billId to it.ym })
        room.close()
    }

    /**
     * DAD-18 (2.0): a migração 6→7 só ganha o lado da dívida ("Eu devo" ou "Me devem"). Toda dívida de quem vem da 1.9
     * continua em "Eu devo", com os mesmos números, e o lado novo já funciona.
     */
    @Test fun atualizaDa6Para7ComAsDividasEmEuDevo() = runBlocking {
        val file = ctx.getDatabasePath("cryo.db")
        file.delete()
        val db = createSchema(file, 6)
        db.insert(
            "debts", null,
            ContentValues().apply {
                put("name", "Moto"); put("creditor", "Banco"); put("kind", "FINANCING"); put("color", 0)
                put("initialBalance", 500_000); put("installmentAmount", 50_000); put("installmentCount", 12)
                put("paidBefore", 2); put("dueDay", 10); put("startYm", 202612); put("remind", 1); put("remindDaysBefore", 1)
                put("note", ""); put("archived", 0); put("createdAt", 0)
            },
        )
        db.insert(
            "debt_adjustments", null,
            ContentValues().apply { put("debtId", 1); put("date", LocalDate.of(2026, 11, 10).toEpochDay()); put("amount", 1_500); put("note", "Juros") },
        )
        db.version = 6
        db.close()

        val room = CryoDatabase.build(ctx)
        val moto = room.dao().debtsOnce().single()
        assertEquals("Moto", moto.name)
        assertEquals(500_000L, moto.initialBalance)
        assertEquals(io.github.h3yk0.cryo.data.db.DebtSide.I_OWE, moto.side)
        // ERR-098: o ajuste de antes continua igual, com a hora em 0 (só existia em "Eu devo", onde a ordem não conta).
        val adj = room.dao().adjustmentsOfDebt(moto.id).single()
        assertEquals(1_500L, adj.amount)
        assertEquals("Juros", adj.note)
        assertEquals(0L, adj.createdAt)
        val id = room.dao().putDebt(moto.copy(id = 0, name = "Ana", side = io.github.h3yk0.cryo.data.db.DebtSide.OWED_TO_ME))
        assertEquals(io.github.h3yk0.cryo.data.db.DebtSide.OWED_TO_ME, room.dao().debtsOnce().single { it.id == id }.side)
        // Os tipos novos de lançamento ("Emprestei" e "Recebi de volta") vão e voltam pelo banco.
        val lend = io.github.h3yk0.cryo.data.db.Tx(type = io.github.h3yk0.cryo.data.db.TxType.LEND_OUT, amount = 30_000, date = LocalDate.of(2026, 12, 4), debtId = id)
        val txId = room.dao().putTx(lend)
        assertEquals(io.github.h3yk0.cryo.data.db.TxType.LEND_OUT, room.dao().txById(txId)!!.type)
        room.close()
    }

    @Test fun atualizaDa4Para5MantendoAsContasFixasMensais() = runBlocking {
        val file = ctx.getDatabasePath("cryo.db")
        file.delete()
        val db = createSchema(file, 4)
        db.insert(
            "bills", null,
            ContentValues().apply {
                put("name", "Internet"); put("amount", 9_990); put("dueDay", 15); put("kind", "EXPENSE")
                put("remind", 1); put("remindDaysBefore", 1); put("active", 1); put("startYm", 202601); put("createdAt", 0)
            },
        )
        db.version = 4
        db.close()

        val room = CryoDatabase.build(ctx)
        val bills = room.dao().billsOnce()
        assertEquals(1, bills.size)
        val b = bills.single()
        assertEquals("Internet", b.name)
        assertEquals(1, b.every)
        assertEquals(1, b.installments)
        assertEquals(0L, b.cashAmount)
        assertEquals(0, b.endYm)
        // E dá para guardar uma conta anual em 3 parcelas.
        val id = room.dao().putBill(b.copy(id = 0, name = "IPVA", amount = 42_000, every = 12, installments = 3, cashAmount = 120_000, startYm = 202701))
        val ipva = room.dao().billsOnce().single { it.id == id }
        assertEquals(12, ipva.every)
        assertEquals(3, ipva.installments)
        assertEquals(120_000L, ipva.cashAmount)
        room.close()
    }

    private fun createVersion1(file: File) {
        val schema = JSONObject(File("schemas/io.github.h3yk0.cryo.data.db.CryoDatabase/1.json").readText()).getJSONObject("database")
        assertEquals(1, schema.getInt("version"))
        file.parentFile?.mkdirs()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        val entities = schema.getJSONArray("entities")
        for (i in 0 until entities.length()) {
            val e = entities.getJSONObject(i)
            val table = e.getString("tableName")
            db.execSQL(e.getString("createSql").replace("\${TABLE_NAME}", table))
            val idx = e.optJSONArray("indices") ?: continue
            for (j in 0 until idx.length()) db.execSQL(idx.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
        }
        val setup = schema.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) db.execSQL(setup.getString(i))

        // Dados de quem usava a 1.0: as 24 categorias padrão daquela versão e um gasto. São as 25 de sempre menos
        // "Dívidas" (que nasceu na 1.1), sem as sugeridas da 2.0, no lugar que tinham na 1.0: os gastos de 0 a 16, com
        // "Outros gastos" logo depois de "Impostos e taxas", e as receitas de 20 a 26.
        val v10 = DefaultData.categories().take(25).filter { it.icon != DefaultData.DEBT_ICON }
        assertEquals(24, v10.size)
        val expense10 = v10.filter { it.kind == CategoryKind.EXPENSE }
        val income10 = v10.filter { it.kind == CategoryKind.INCOME }
        assertEquals(DefaultData.MORE_ICON, expense10.last().icon)
        (expense10.mapIndexed { i, c -> c to i } + income10.mapIndexed { i, c -> c to 20 + i }).forEach { (c, order) ->
            db.insert(
                "categories", null,
                ContentValues().apply {
                    put("name", c.name); put("kind", c.kind.name); put("icon", c.icon); put("color", c.color)
                    put("keywords", c.keywords); put("archived", 0); put("sortOrder", order)
                },
            )
        }
        db.insert(
            "accounts", null,
            ContentValues().apply {
                put("name", "Conta"); put("type", "CHECKING"); put("initialBalance", 100_000); put("color", 0)
                put("includeInTotal", 1); put("archived", 0); put("sortOrder", 0)
            },
        )
        db.insert(
            "transactions", null,
            ContentValues().apply {
                put("type", "EXPENSE"); put("amount", 2_500); put("date", LocalDate.of(2026, 9, 1).toEpochDay())
                put("description", "Almoço"); put("accountId", 1); put("installmentNumber", 0); put("installmentTotal", 0)
                put("note", ""); put("createdAt", 0)
            },
        )
        db.version = 1
        db.close()
    }

    @Test fun atualizaDa10Para11SemPerderNada() = runBlocking {
        val file = ctx.getDatabasePath("cryo.db")
        file.delete()
        createVersion1(file)

        val room = CryoDatabase.build(ctx)
        val dao = room.dao()
        val tx = dao.txById(1)
        assertNotNull(tx)
        assertEquals(2_500L, tx!!.amount)
        assertEquals("Almoço", tx.description)
        assertNull(tx.debtId)
        assertEquals(1, dao.accountsOnce().size)

        // a categoria de dívidas foi criada, uma vez só, antes de "Outros gastos"
        val cats = dao.categoriesOnce()
        val debtCat = cats.debtCategory()
        assertNotNull(debtCat)
        assertEquals(1, cats.count { it.icon == DefaultData.DEBT_ICON })
        val expense = cats.filter { it.kind == CategoryKind.EXPENSE }.sortedBy { it.sortOrder }
        assertEquals("Outros gastos", expense.last().name)
        assertEquals(debtCat!!.id, expense[expense.size - 2].id)

        // as tabelas novas funcionam
        val id = dao.putDebt(Debt(name = "Teste", color = 0, initialBalance = 1_000, startYm = 202610))
        assertEquals("Teste", dao.debtsOnce().single { it.id == id }.name)
        room.close()

        // abrir de novo não duplica a categoria
        val again = CryoDatabase.build(ctx)
        assertEquals(1, again.dao().categoriesOnce().count { it.icon == DefaultData.DEBT_ICON })
        again.close()
    }

    /** 1.7: banco 3 → 4. As metas ganham a ilustração do emoji que tinham; tudo continua lá; as tabelas novas funcionam. */
    @Test fun atualizaDa16Para17SemPerderNada() = runBlocking {
        val file = ctx.getDatabasePath("cryo.db")
        file.delete()
        val db = createSchema(file, 3)
        db.execSQL("INSERT INTO categories (id, name, kind, icon, color, keywords, archived, sortOrder) VALUES (1, 'Mercado', 'EXPENSE', 'cart', 0, '', 0, 0)")
        db.execSQL("INSERT INTO budgets (categoryId, limitAmount) VALUES (1, 80000)")
        // Emojis guardados pela 1.6 (praia com o seletor de variação, igreja sem) e um que não existe na lista.
        db.insert("goals", null, ContentValues().apply { put("id", 1); put("name", "Praia"); put("target", 400000); put("emoji", "\uD83C\uDFD6\uFE0F"); put("color", 0); put("archived", 0); put("createdAt", 1L) })
        db.insert("goals", null, ContentValues().apply { put("id", 2); put("name", "Casamento"); put("target", 900000); put("emoji", "\u26EA"); put("color", 0); put("archived", 0); put("createdAt", 1L) })
        db.insert("goals", null, ContentValues().apply { put("id", 3); put("name", "Outra"); put("target", 1000); put("emoji", "?"); put("color", 0); put("archived", 0); put("createdAt", 1L) })
        db.version = 3
        db.close()

        val room = CryoDatabase.build(ctx)
        val dao = room.dao()
        val goals = dao.goalsOnce().associateBy { it.id }
        assertEquals("beach", goals[1]!!.art)
        assertEquals("church", goals[2]!!.art)
        assertEquals("target", goals[3]!!.art)
        assertEquals("Praia", goals[1]!!.name)
        assertEquals(80000L, dao.budgetsOnce().single().limitAmount)
        dao.putBudgetAdjustments(listOf(io.github.h3yk0.cryo.data.db.BudgetAdjustment(ym = 202611, categoryId = 1, amount = 5000)))
        dao.putNoSpendDay(io.github.h3yk0.cryo.data.db.NoSpendDay(LocalDate.of(2026, 11, 9)))
        assertEquals(1, dao.budgetAdjustmentsOnce().size)
        assertEquals(LocalDate.of(2026, 11, 9), dao.noSpendDaysOnce().single().date)
        room.close()
    }
}
