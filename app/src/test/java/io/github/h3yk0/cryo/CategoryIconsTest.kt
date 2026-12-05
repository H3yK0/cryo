// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo

import io.github.h3yk0.cryo.data.DefaultData
import io.github.h3yk0.cryo.data.SuggestedCategory
import io.github.h3yk0.cryo.data.db.Category
import io.github.h3yk0.cryo.data.db.CategoryKind
import io.github.h3yk0.cryo.domain.Bucket
import io.github.h3yk0.cryo.domain.CategorySuggestions
import io.github.h3yk0.cryo.domain.IncomePlanner
import io.github.h3yk0.cryo.domain.ParseContext
import io.github.h3yk0.cryo.domain.PhraseParser
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.normalized
import io.github.h3yk0.cryo.importer.CategoryGuesser
import io.github.h3yk0.cryo.ui.components.CategoryIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import java.time.LocalDate
import javax.xml.parsers.DocumentBuilderFactory

/**
 * RF-AJU-15 (2.0, LA4): os ícones da folha "Escolher o ícone" e as 15 categorias sugeridas, sem Android. Os textos das
 * 14 línguas vêm direto dos `strings.xml`, como o app os leria.
 */
class CategoryIconsTest {
    @Before fun setUp() = JvmStrings.install()

    /** Os 37 ícones de antes da 2.0: as categorias de quem já usa continuam com eles. */
    private val old = listOf(
        "home", "bolt", "water", "wifi", "phone", "build", "restaurant", "cart", "coffee", "car", "bus", "gas", "flight",
        "health", "fitness", "spa", "baby", "pets", "movie", "game", "subscriptions", "shopping", "gift", "school", "work",
        "laptop", "receipt", "money", "savings", "sell", "trending", "undo", "redeem", "debt", "volunteer", "star", "more",
    )

    /** As categorias de sempre (o nome dos textos "cat_X_name" e "cat_X_keywords"), na ordem em que são criadas. */
    private val oldExpense = listOf(
        "restaurant", "cart", "car", "home", "bolt", "health", "school", "movie", "shopping", "subscriptions", "spa", "pets",
        "volunteer", "gift", "flight", "receipt", "debt", "more_expense",
    )
    private val oldIncome = listOf("work", "laptop", "sell", "trending", "undo", "redeem", "more_income")

    private val langs = listOf("", "-en", "-es", "-fr", "-de", "-it", "-ja", "-ko", "-zh-rCN", "-hi", "-ru", "-uk", "-ar", "-iw")

    /** Os textos de cada língua ("" = português), como o Android os entrega (sem as barras de escape). */
    private val strings: Map<String, Map<String, String>> by lazy {
        langs.associateWith { l ->
            val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(File("src/main/res/values$l/strings.xml"))
            val nodes = doc.documentElement.getElementsByTagName("string")
            (0 until nodes.length).associate { i ->
                val e = nodes.item(i) as Element
                e.getAttribute("name") to e.textContent.replace("\\'", "'").replace("\\\"", "\"")
            }
        }
    }

    private fun nameOf(id: Int): String =
        R.string::class.java.fields.firstOrNull { it.getInt(null) == id }?.name ?: error("texto $id não existe")

    /** "cat_pharmacy_name" → "pharmacy": o nome dos textos de uma sugerida. */
    private fun keyOf(s: SuggestedCategory): String = nameOf(s.name).removePrefix("cat_").removeSuffix("_name")

    private fun words(text: String): List<String> = text.split(',').map { it.trim().normalized() }.filter { it.isNotEmpty() }

    @Test fun cadaIconeUmaVezNumGrupoSo() {
        val keys = CategoryIcons.groups.flatMap { g -> g.icons.map { it.key } }
        assertEquals(10, CategoryIcons.groups.size)
        assertEquals("cada ícone uma vez só", keys.size, keys.toSet().size)
        assertEquals(84, keys.size) // os 37 de antes e os 47 novos
        assertEquals(keys, CategoryIcons.all.map { it.key })
        // Nenhum desenho repetido com outro nome.
        val vectors = CategoryIcons.all.map { it.vector.name }
        assertEquals(vectors.toString(), vectors.size, vectors.toSet().size)
        // Os ícones de antes continuam todos lá, e cada grupo começa por eles.
        for (k in old) assertNotNull(k, CategoryIcons.of(k))
        for (g in CategoryIcons.groups) {
            val flags = g.icons.map { it.key in old }
            assertEquals(nameOf(g.title), flags.sortedDescending(), flags)
        }
        assertNull(CategoryIcons.of("emoji:🍕"))
        assertNull(CategoryIcons.of("nao-existe"))
    }

    @Test fun cadaIconeComONomeNas14Linguas() {
        for (icon in CategoryIcons.all) assertEquals("icon_${icon.key}", nameOf(icon.label))
        val titles = CategoryIcons.groups.map { nameOf(it.title) }
        assertEquals(
            listOf("home", "food", "transport", "health", "family", "fun", "shopping", "work", "money", "other").map { "icon_group_$it" },
            titles,
        )
        for (l in langs) {
            val s = strings.getValue(l)
            for (name in CategoryIcons.all.map { nameOf(it.label) } + titles) {
                assertTrue("$name em values$l", s[name]?.isNotBlank() == true)
            }
            // Nomes diferentes para ícones diferentes (o leitor de tela diz o nome).
            val labels = CategoryIcons.all.map { s.getValue(nameOf(it.label)).trim().lowercase() }
            assertEquals("values$l: ${labels.groupBy { it }.filterValues { it.size > 1 }.keys}", labels.size, labels.toSet().size)
        }
    }

    @Test fun asQuinzeSugeridas() {
        val sug = DefaultData.suggestions
        assertEquals(15, sug.size)
        assertEquals(12, sug.count { it.kind == CategoryKind.EXPENSE })
        assertEquals(3, sug.count { it.kind == CategoryKind.INCOME })
        assertEquals(15, sug.map { it.icon }.toSet().size)
        assertEquals(
            listOf(
                "pharmacy", "coffee", "delivery", "bar", "fitness", "clothes", "child", "gas", "parking", "taxi", "insurance",
                "phone", "rent_in", "cashback", "bonus",
            ),
            sug.map { keyOf(it) },
        )
        val defaults = DefaultData.categories()
        for (s in sug) {
            assertNotNull(s.icon, CategoryIcons.of(s.icon))
            // A categoria de sempre que ela acompanha existe e é do mesmo tipo.
            assertTrue(s.anchor, defaults.any { it.icon == s.anchor && it.kind == s.kind && it.icon !in sug.map { x -> x.icon } })
            assertEquals("cat_${keyOf(s)}_keywords", nameOf(s.keywords))
        }
    }

    @Test fun sugeridasNas14LinguasSemPalavraRepetida() {
        val sug = DefaultData.suggestions
        val expense = oldExpense + sug.filter { it.kind == CategoryKind.EXPENSE }.map { keyOf(it) }
        val income = oldIncome + sug.filter { it.kind == CategoryKind.INCOME }.map { keyOf(it) }
        // As listas deste teste são as categorias de quem instala (em português, o nome e as palavras-chave).
        val pt = strings.getValue("")
        for (c in DefaultData.categories()) {
            val keys = if (c.kind == CategoryKind.EXPENSE) expense else income
            assertTrue(c.name, keys.any { pt["cat_${it}_name"] == c.name && pt["cat_${it}_keywords"] == c.keywords })
        }
        assertEquals(DefaultData.categories().size, expense.size + income.size)

        for (l in langs) {
            val s = strings.getValue(l)
            for ((kindKeys, kind) in listOf(expense to "gasto", income to "entrada")) {
                // Nomes diferentes no mesmo tipo (senão a sugerida sumiria para quem já usa).
                val names = kindKeys.map { s.getValue("cat_${it}_name").normalized().trim() }
                assertEquals("values$l $kind: $names", names.size, names.toSet().size)
                for (k in kindKeys) assertTrue("cat_${k}_name em values$l", s["cat_${k}_name"]?.isNotBlank() == true)
                // Nenhuma palavra das sugeridas em outra categoria do mesmo tipo (RF-AJU-15).
                for (k in kindKeys.filter { it in sug.map { x -> keyOf(x) } }) {
                    val raw = s.getValue("cat_${k}_keywords").split(',')
                    assertTrue("cat_${k}_keywords em values$l", raw.size >= 2 && raw.all { it.isNotBlank() && it == it.trim() })
                    val mine = words(s.getValue("cat_${k}_keywords"))
                    assertEquals("values$l $k: repetidas dentro dela", mine.size, mine.toSet().size)
                    for (other in kindKeys - k) {
                        val clash = mine.intersect(words(s.getValue("cat_${other}_keywords")).toSet())
                        assertTrue("values$l: $clash em $k e em $other", clash.isEmpty())
                    }
                }
            }
        }
    }

    @Test fun aOrdemDeQuemInstala() {
        val cats = DefaultData.categories()
        assertEquals(40, cats.size)
        // As 25 de sempre primeiro, na mesma ordem: os números delas no banco não mudam.
        assertEquals(
            listOf(
                "restaurant", "cart", "car", "home", "bolt", "health", "school", "movie", "shopping", "subscriptions", "spa",
                "pets", "volunteer", "gift", "flight", "receipt", "debt", "more", "work", "laptop", "sell", "trending", "undo",
                "redeem", "more",
            ),
            cats.take(25).map { it.icon },
        )
        assertEquals(DefaultData.suggestions.map { it.icon }.toSet(), cats.drop(25).map { it.icon }.toSet())
        // Na tela (pelo lugar e depois pela ordem de criação), cada sugerida logo depois da que ela acompanha.
        fun screen(kind: CategoryKind) = cats.withIndex().filter { it.value.kind == kind }
            .sortedWith(compareBy({ it.value.sortOrder }, { it.index })).map { it.value }
        assertEquals(
            listOf(
                "restaurant", "coffee", "delivery", "bar", "cart", "car", "gas", "taxi", "parking", "home", "bolt", "phone",
                "health", "pharmacy", "fitness", "school", "movie", "shopping", "clothes", "subscriptions", "spa", "pets",
                "child", "volunteer", "gift", "flight", "receipt", "insurance", "debt", "more",
            ),
            screen(CategoryKind.EXPENSE).map { it.icon },
        )
        assertEquals(
            listOf("work", "party", "laptop", "sell", "trending", "exchange", "apartment", "undo", "redeem", "more"),
            screen(CategoryKind.INCOME).map { it.icon },
        )
        for (kind in CategoryKind.entries) {
            val list = screen(kind)
            assertEquals("lugares diferentes", list.size, list.map { it.sortOrder }.toSet().size)
            var anchor: String? = null
            for (c in list) {
                val s = DefaultData.suggestions.firstOrNull { it.icon == c.icon }
                if (s == null) anchor = c.icon else assertEquals(c.icon, s.anchor, anchor)
            }
        }
        // Quem instala já tem as 15: a seção das sugeridas não aparece.
        for (kind in CategoryKind.entries) assertEquals(emptyList<SuggestedCategory>(), CategorySuggestions.missing(cats, kind))
    }

    /** As 25 categorias de quem instalou antes da 2.0, com os lugares de antes (gasto 0 a 17, entrada 20 a 26). */
    private fun oldInstall(): List<Category> {
        val orders = (0..17).toList() + (20..26).toList()
        return DefaultData.categories().take(25).mapIndexed { i, c -> c.copy(id = i + 1L, sortOrder = orders[i]) }
    }

    @Test fun ondeASugeridaEntra() {
        val old = oldInstall()
        fun order(icon: String, cats: List<Category> = old) =
            CategorySuggestions.orderFor(DefaultData.suggestions.first { it.icon == icon }, cats)
        // O mesmo lugar da que ela acompanha (e, por ser criada depois, aparece logo depois dela).
        assertEquals(0, order("coffee"))
        assertEquals(0, order("bar"))
        assertEquals(2, order("gas"))
        assertEquals(2, order("taxi"))
        assertEquals(4, order("phone"))
        assertEquals(5, order("pharmacy"))
        assertEquals(8, order("clothes"))
        assertEquals(11, order("child"))
        assertEquals(15, order("insurance"))
        assertEquals(20, order("party"))
        assertEquals(23, order("exchange"))
        assertEquals(23, order("apartment"))
        // Sem a que ela acompanha (apagada ou arquivada), logo antes de "Outros"; sem as duas, no fim.
        val noFood = old.map { if (it.icon == "restaurant") it.copy(archived = true) else it }
        assertEquals(16, order("coffee", noFood))
        assertEquals(16, order("coffee", old.filter { it.icon != "restaurant" }))
        assertEquals(CategorySuggestions.END, order("coffee", old.filter { it.icon != "restaurant" && it.icon != "more" }))
        assertEquals(CategorySuggestions.END, order("coffee", emptyList()))
        // A entrada procura entre as entradas: o "Outros" das entradas, não o dos gastos.
        assertEquals(25, order("party", old.filter { it.icon != "work" }))

        val cat = CategorySuggestions.categoryFor(DefaultData.suggestions.first { it.icon == "coffee" }, old)
        assertEquals("Café e lanches", cat.name)
        assertEquals("coffee", cat.icon)
        assertEquals(CategoryKind.EXPENSE, cat.kind)
        assertEquals(0xFF6D4C41.toInt(), cat.color)
        assertTrue(cat.keywords.split(',').containsAll(listOf("cafe", "padaria", "lanche")))
        assertEquals(0, cat.sortOrder)
        assertEquals(0L, cat.id)
        assertFalse(cat.archived)
    }

    @Test fun aQueAPessoaJaTemNaoAparece() {
        val old = oldInstall()
        val all = DefaultData.suggestions
        assertEquals(all.filter { it.kind == CategoryKind.EXPENSE }, CategorySuggestions.missing(old, CategoryKind.EXPENSE))
        assertEquals(all.filter { it.kind == CategoryKind.INCOME }, CategorySuggestions.missing(old, CategoryKind.INCOME))

        fun missingWith(extra: Category, kind: CategoryKind = CategoryKind.EXPENSE) =
            CategorySuggestions.missing(old + extra, kind).map { it.icon }
        // O mesmo nome, sem acento nem maiúsculas, mesmo arquivada.
        assertFalse("pharmacy" in missingWith(Category(id = 90, name = " FARMACIA ", kind = CategoryKind.EXPENSE, icon = "cart", color = 0)))
        assertFalse("pharmacy" in missingWith(Category(id = 90, name = "Farmácia", kind = CategoryKind.EXPENSE, icon = "cart", color = 0, archived = true)))
        // O mesmo ícone, com outro nome.
        assertFalse("coffee" in missingWith(Category(id = 90, name = "Cafezinho", kind = CategoryKind.EXPENSE, icon = "coffee", color = 0)))
        // Uma categoria de entrada com o mesmo nome não esconde a de gasto.
        assertTrue("pharmacy" in missingWith(Category(id = 90, name = "Farmácia", kind = CategoryKind.INCOME, icon = "pharmacy", color = 0)))
        // Um emoji não esconde nada.
        assertEquals(12, missingWith(Category(id = 90, name = "Pizza", kind = CategoryKind.EXPENSE, icon = "emoji:🍕", color = 0)).size)
        // Na ordem da prévia, sem as que a pessoa já tem.
        val some = old + all.take(3).mapIndexed { i, s -> s.category(0).copy(id = 100L + i) }
        assertEquals(all.filter { it.kind == CategoryKind.EXPENSE }.drop(3), CategorySuggestions.missing(some, CategoryKind.EXPENSE))
    }

    @Test fun osIconesNovosDeNecessidade() {
        val needs = listOf(
            "apartment", "flame", "cleaning", "taxi", "parking", "toll", "moto", "bike", "train", "car_repair", "pharmacy",
            "medication", "therapy", "child", "elderly", "book", "language", "bank", "insurance", "percent", "card",
        )
        for (k in needs) {
            assertTrue(k, k in IncomePlanner.NEEDS_ICONS)
            assertEquals(k, Bucket.NEEDS, IncomePlanner.bucketOf(k, null))
        }
        for (k in IncomePlanner.NEEDS_ICONS) assertNotNull(k, CategoryIcons.of(k))
        // Um emoji vai para o estilo de vida até a pessoa escolher.
        assertEquals(Bucket.WANTS, IncomePlanner.bucketOf("emoji:🍕", null))
        assertEquals(Bucket.NEEDS, IncomePlanner.bucketOf("emoji:🍕", Bucket.NEEDS))
    }

    /**
     * RF-AJU-15, opção A (aprovada pelo Hanry em 04/12/2026): quem vem da 1.9 ainda tem o "uber" no Transporte e a
     * "cerveja" no Lazer (as palavras que, na 2.0, passaram para as sugeridas). Depois de pôr as sugeridas pelo +, a
     * frase e a linha do extrato escolhem a sugerida no empate, sem mudar as categorias da pessoa.
     */
    @Test fun aSugeridaGanhaOEmpate() {
        val base = DefaultData.categories().take(25).mapIndexed { i, c -> c.copy(id = (i + 1).toLong()) }
        fun sug(icon: String) = DefaultData.suggestions.first { it.icon == icon }
        val transporte = base.first { it.icon == "car" }.let { it.copy(keywords = it.keywords + "," + Res.s(sug("taxi").keywords)) }
        val lazer = base.first { it.icon == "movie" }.let { it.copy(keywords = it.keywords + ",cerveja") }
        val mine = base.map { c -> when (c.icon) { "car" -> transporte; "movie" -> lazer; else -> c } }
        val taxi = CategorySuggestions.categoryFor(sug("taxi"), mine).copy(id = 101)
        val bar = CategorySuggestions.categoryFor(sug("bar"), mine).copy(id = 102)
        val today = LocalDate.of(2026, 12, 4)
        fun phrase(cats: List<Category>, s: String, learned: Map<String, Long> = emptyMap()) = PhraseParser(
            ParseContext(today = today, accounts = emptyList(), cards = emptyList(), categories = cats, learned = learned),
        ).parse(s).categoryId
        fun statement(cats: List<Category>, s: String) = CategoryGuesser(cats, emptyMap()).guess(CategoryKind.EXPENSE, s)

        // Antes de pôr a sugerida: o Transporte e o Lazer, como sempre.
        assertEquals(transporte.id, phrase(mine, "uber 23,90"))
        assertEquals(transporte.id, statement(mine, "UBER *TRIP HELP.UBER.COM"))
        assertEquals(lazer.id, phrase(mine, "cerveja 18"))
        // Com as sugeridas, em qualquer lugar da lista: a sugerida ganha o empate (a ordem não decide mais).
        for (cats in listOf(mine + taxi + bar, listOf(taxi, bar) + mine)) {
            assertEquals(taxi.id, phrase(cats, "uber 23,90"))
            assertEquals(taxi.id, statement(cats, "UBER *TRIP HELP.UBER.COM"))
            // A cerveja veio do Lazer, que não é a categoria que "Bares e baladas" acompanha (a Alimentação).
            assertEquals(bar.id, phrase(cats, "cerveja 18"))
            assertEquals(bar.id, statement(cats, "CERVEJA GELADA LTDA"))
            // O que não empata continua igual: o ônibus é só do Transporte.
            assertEquals(transporte.id, phrase(cats, "ônibus 5,30"))
            // O que a pessoa já fez vem antes: o "uber" que ela lançou no Transporte fica lá até ela corrigir.
            assertEquals(transporte.id, phrase(cats, "uber 23,90", learned = mapOf("uber" to transporte.id)))
            assertEquals(transporte.id, CategoryGuesser(cats, mapOf("uber" to transporte.id)).guess(CategoryKind.EXPENSE, "UBER"))
        }
        // Entre duas que não são sugeridas, vale a ordem da lista, como antes.
        val corridas = Category(id = 200, name = "Corridas", kind = CategoryKind.EXPENSE, icon = "bus", color = 0, keywords = "uber")
        assertEquals(transporte.id, phrase(mine + corridas, "uber 23,90"))
        assertEquals(corridas.id, phrase(listOf(corridas) + mine, "uber 23,90"))
        assertFalse(CategorySuggestions.winsTie(corridas, transporte))
        assertTrue(CategorySuggestions.winsTie(taxi, corridas))
        assertFalse(CategorySuggestions.winsTie(taxi, bar))
        assertFalse(CategorySuggestions.winsTie(taxi, null))
    }
}
