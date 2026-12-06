// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.db.Account
import io.github.h3yk0.cryo.data.db.CreditCard
import io.github.h3yk0.cryo.domain.AppLanguage
import io.github.h3yk0.cryo.domain.AppLocale
import io.github.h3yk0.cryo.domain.LessonDemoData
import io.github.h3yk0.cryo.domain.LessonDemoData.Need
import io.github.h3yk0.cryo.domain.Lesson
import io.github.h3yk0.cryo.domain.Snapshot
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

/** RF-GUI-10: os dados da demonstração são os da pessoa, completados com os de exemplo só quando falta (JVM puro). */
class LessonDemoDataTest {
    @Before fun setUp() = JvmStrings.install()
    @After fun tearDown() = AppLocale.reset()

    private fun acc(id: Long, archived: Boolean = false, order: Int = 0) = Account(id = id, name = "C$id", color = 0, archived = archived, sortOrder = order)
    private fun card(id: Long, archived: Boolean = false) = CreditCard(id = id, name = "K$id", limitAmount = 100_000, closingDay = 5, dueDay = 12, color = 0, archived = archived)

    /** Com tudo o que a lição precisa, os dados são os da pessoa, sem nada a mais (o mesmo objeto). */
    @Test fun comTudoUsaSoOsDadosDaPessoa() {
        val s = Snapshot(accounts = listOf(acc(1), acc(2)), cards = listOf(card(7)))
        for (l in Lesson.entries) {
            val d = LessonDemoData.of(l, s, defaultAccountId = 2)
            assertSame("$l", s, d.s)
            assertEquals("$l: a conta principal da pessoa", 2L, d.account)
            assertEquals("$l: o cartão da pessoa", 7L, d.card)
            assertTrue("$l", d.samples.isEmpty())
        }
    }

    /** A conta principal arquivada não serve: vale a primeira ativa pela ordem da Carteira. */
    @Test fun aContaPrincipalArquivadaDaLugarAPrimeiraAtiva() {
        val s = Snapshot(accounts = listOf(acc(1, archived = true), acc(2, order = 5), acc(3, order = 1)))
        assertEquals(3L, LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = 1).account)
        assertEquals(3L, LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = null).account)
        assertEquals(3L, LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = 99).account)
    }

    /** Sem conta ativa, a conta principal dos exemplos entra, com id negativo e na escala da moeda. */
    @Test fun semContaEntraADosExemplos() {
        val s = Snapshot(accounts = listOf(acc(1, archived = true)))
        val d = LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = 1)
        assertEquals(LessonDemoData.SAMPLE_ACCOUNT, d.account)
        assertEquals(setOf(Need.ACCOUNT), d.samples)
        val sample = d.s.accounts.single { it.id == LessonDemoData.SAMPLE_ACCOUNT }
        assertEquals("Conta principal", sample.name)
        assertEquals(150_000L, sample.initialBalance)
        // As da pessoa continuam lá, como estavam.
        assertEquals(s.accounts, d.s.accounts.filter { it.id > 0 })
        // Sem cartão e numa lição que não precisa dele, nenhum cartão é inventado.
        assertNull(d.card)
        assertTrue(d.s.cards.isEmpty())
    }

    /** Simular e o cartão precisam de um cartão: sem nenhum ativo, entra o dos exemplos, pago pela conta da demonstração. */
    @Test fun semCartaoEntraODosExemplosSoQuandoALicaoPrecisa() {
        val s = Snapshot(accounts = listOf(acc(4)), cards = listOf(card(9, archived = true)))
        for (l in listOf(Lesson.SIMULATE, Lesson.CARD)) {
            val d = LessonDemoData.of(l, s, defaultAccountId = 4)
            assertEquals("$l", LessonDemoData.SAMPLE_CARD, d.card)
            assertEquals("$l", setOf(Need.CARD), d.samples)
            val sample = d.s.cards.single { it.id == LessonDemoData.SAMPLE_CARD }
            assertEquals(4L, sample.payAccountId)
            assertEquals(350_000L, sample.limitAmount)
        }
        assertNull(LessonDemoData.of(Lesson.PHRASE, s, defaultAccountId = 4).card)
    }

    /** Os valores dos exemplos seguem a escala da moeda (no iene, sem centavos). */
    @Test fun osExemplosSeguemAMoeda() {
        AppLocale.set(AppLanguage.JA, Locale.JAPAN, "JPY")
        val d = LessonDemoData.of(Lesson.SIMULATE, Snapshot(), defaultAccountId = null)
        assertEquals(setOf(Need.ACCOUNT, Need.CARD), d.samples)
        assertEquals(150_000L * 50, d.s.accounts.single().initialBalance)
        assertEquals(350_000L * 50, d.s.cards.single().limitAmount)
        assertTrue(d.s.accounts.single().initialBalance % 100 == 0L)
    }
}
