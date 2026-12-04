// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Hanry Franco
package io.github.h3yk0.cryo.domain.engine

import io.github.h3yk0.cryo.R
import io.github.h3yk0.cryo.data.db.TxType
import io.github.h3yk0.cryo.domain.AppLocale
import io.github.h3yk0.cryo.domain.Dates
import io.github.h3yk0.cryo.domain.Insight
import io.github.h3yk0.cryo.domain.Ledger
import io.github.h3yk0.cryo.domain.Money
import io.github.h3yk0.cryo.domain.Num
import io.github.h3yk0.cryo.domain.Res
import io.github.h3yk0.cryo.domain.Snapshot
import io.github.h3yk0.cryo.domain.insights
import io.github.h3yk0.cryo.domain.ym
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.roundToInt

/** O que a pessoa escolheu nas telas do motor (não muda os dados, só a conta). */
data class EngineOptions(
    val debtExtra: Long = 0,
    val strategy: PayoffStrategy = PayoffStrategy.AVALANCHE,
    /** Rendimento ao mês usado nas metas (0 = sem rendimento). */
    val goalYield: Double = 0.0,
    /** Chaves (hash, RF-SEG-02) das recorrências que a pessoa disse que não são recorrentes. */
    val dismissed: Set<String> = emptySet(),
    /** RF-PRV-10 (1.6): contar as entradas avulsas na previsão do mês (null = o Cryo decide pelos 3 últimos meses). */
    val extraIncome: Boolean? = null,
)

/** Uma percepção com nota de importância (RF-MOT-11). [topic] evita duas frases sobre a mesma coisa. */
/**
 * Uma percepção já escrita. [hidden] é a mesma frase com os valores escondidos (ERR-077): com "Esconder valores" ligado,
 * a central de avisos mostra esta, nunca a de valores à vista.
 */
data class RankedInsight(val text: String, val positive: Boolean?, val score: Double, val topic: String, val hidden: String = text)

/** Tudo o que o motor calculou para um dia e uma fotografia dos dados. */
data class EngineReport(
    val today: LocalDate,
    val recurrences: List<Recurrence>,
    val outlook: MonthOutlook,
    val projection: Projection,
    val anomalies: List<Anomaly>,
    val health: Health,
    val pace: List<PaceAlert>,
    val budgetSuggestions: List<BudgetSuggestion>,
    val debtRates: List<DebtRate>,
    val payoff: PayoffPlan?,
    val returns: Map<Long, InvestReturn>,
    val portfolio: InvestReturn?,
    val goals: Map<Long, GoalOutlook>,
    val insights: List<RankedInsight>,
    /** RF-PRV-06: como cada categoria deve fechar o mês (com a chance de passar do limite). */
    val categories: List<io.github.h3yk0.cryo.domain.predict.CategoryOutlook> = emptyList(),
    /** RF-PRV-07: rentabilidade no tempo, sobe e desce e projeção de cada investimento, e da carteira inteira. */
    val investOutlook: Map<Long, io.github.h3yk0.cryo.domain.predict.InvestOutlook> = emptyMap(),
    val portfolioOutlook: io.github.h3yk0.cryo.domain.predict.InvestOutlook? = null,
    /** RF-MOT-17 (1.6): o saldo até 31/12 (deste ano, ou do que vem a partir de outubro), com os orçamentos planejados. */
    val year: Projection? = null,
    /** RF-MOT-16 (1.6): no ritmo de agora, as metas cabem? */
    val goalForecast: GoalForecast? = null,
) {
    /** Assinaturas e outras saídas que se repetem, ativas, por mês. */
    val monthlyRecurringExpense: Long
        get() = recurrences.filter { it.type == TxType.EXPENSE && it.status != RecurrenceStatus.ENDED }.sumOf { it.monthlyAmount }
}

/**
 * RF-MOT: o motor financeiro. Puro Kotlin, sem Android e sem rede (RF-SEG): recebe a fotografia dos dados e devolve tudo
 * calculado. Os sorteios usam uma semente tirada dos próprios dados: os mesmos dados dão sempre o mesmo resultado.
 */
object FinanceEngine {
    /** RF-MOT-17: cenários da projeção do ano (metade da dos próximos meses: o período é maior e a faixa já estabiliza). */
    const val YEAR_SCENARIOS = 200

    fun seedOf(s: Snapshot, today: LocalDate): Long {
        var h = Rng.mix(0x43727930L, today.toEpochDay())
        for (t in s.txs) {
            h = Rng.mix(h, t.id)
            h = Rng.mix(h, t.amount)
            h = Rng.mix(h, t.date.toEpochDay())
        }
        h = Rng.mix(h, s.accounts.sumOf { it.initialBalance })
        return Rng.mix(h, (s.bills.size * 31 + s.debts.size * 7 + s.cards.size).toLong())
    }

    /**
     * [hasher] transforma a chave de uma recorrência no código guardado quando a pessoa a esconde (no app, HMAC com a chave do
     * cofre: RF-SEG-02); [EngineOptions.dismissed] traz esses códigos.
     */
    fun run(s: Snapshot, today: LocalDate, options: EngineOptions = EngineOptions(), hasher: (String) -> String = { it }): EngineReport {
        // O motor usa o seu próprio livro-caixa: o das telas guarda cálculos em mapas que não são feitos para duas threads.
        val l = Ledger(s, today)
        val seed = seedOf(s, today)
        val all = Recurrences.detect(s.txs, today)
        val recurrences = if (options.dismissed.isEmpty()) all else all.filter { hasher(it.key) !in options.dismissed }
        // RF-PRV: a previsão do mês vem do previsor novo (1.8); a da 1.5 ([Outlook.month]) fica como régua nos testes.
        val outlook = io.github.h3yk0.cryo.domain.predict.Forecaster.month(l, recurrences, seed, extraIncome = options.extraIncome)
        val projection = Projections.project(l, recurrences, Rng.mix(seed, 1))
        val anomalies = Anomalies.find(l, recurrences)
        val health = HealthScore.of(l)
        // RF-PRV-06: as categorias vêm do previsor da 1.8, e o aviso de ritmo usa esse número.
        val categories = io.github.h3yk0.cryo.domain.predict.CategoryForecasts.of(l, recurrences, Rng.mix(seed, 3))
        val pace = Pacing.alerts(l, categories.associateBy { it.categoryId })
        // RF-MOT-17 e RF-MOT-16 (1.6): o ano (com o orçamento planejado, RF-PRV-11) e as metas a partir dele.
        val year = Projections.project(
            l, recurrences, Rng.mix(seed, 5), scenarios = YEAR_SCENARIOS,
            until = YearOutlooks.until(today), budgetPace = categories.associate { it.categoryId to it.mid },
        )
        val goalForecast = GoalForecasts.of(l, year)
        val suggestions = Pacing.suggestions(l)
        val rates = DebtPlanner.rates(l)
        val payoff = DebtPlanner.plan(l, options.debtExtra, options.strategy)
        val returns = l.s.investments.filter { !it.archived }.mapNotNull { inv -> Returns.of(l, inv.id)?.let { inv.id to it } }.toMap()
        val portfolio = Returns.of(l, null)
        val goals = l.activeGoals.associate { it.id to GoalPlanner.of(l, it, Rng.mix(seed, 2), options.goalYield) }
        val report = EngineReport(
            today, recurrences, outlook, projection, anomalies, health, pace, suggestions, rates, payoff, returns, portfolio, goals,
            insights = emptyList(),
            categories = categories,
            investOutlook = l.activeInvestments.mapNotNull { inv ->
                io.github.h3yk0.cryo.domain.predict.InvestForecasts.of(l, inv.id, Rng.mix(seed, 4))?.let { inv.id to it }
            }.toMap(),
            portfolioOutlook = io.github.h3yk0.cryo.domain.predict.InvestForecasts.of(l, null, Rng.mix(seed, 4)),
            year = year,
            goalForecast = goalForecast,
        )
        return report.copy(insights = Ranking.rank(l, report))
    }
}

/**
 * RF-MOT-13: guarda o último resultado. Com os mesmos dados (o mesmo objeto), o mesmo dia, as mesmas escolhas e a mesma
 * língua e moeda, devolve o que já calculou; senão calcula de novo (fora da linha principal: quem chama decide a thread).
 * Uma conta por vez.
 *
 * ERR-074 (LA1 e LA13 da 1.9): o resultado traz as percepções já escritas, na língua e na moeda daquela hora. Antes a
 * língua e a moeda não entravam na conferência: depois de trocar a língua (ou a moeda), a central de avisos continuava
 * na língua de antes até o app ser fechado, porque os dados eram os mesmos. Agora a marca de [AppLocale.signature] entra
 * na conferência, e o resultado de outra língua não serve nem para mostrar enquanto recalcula.
 */
class EngineRunner(private val hasher: (String) -> String = { it }) {
    private val mutex = Mutex()

    /** O último resultado e o que ele usou (um objeto só, para nunca misturar a chave de um com o resultado de outro). */
    private class Last(val s: Snapshot, val today: LocalDate, val options: EngineOptions, val locale: String, val report: EngineReport)

    @Volatile private var last: Last? = null

    /** Quantas vezes o motor calculou de verdade (os testes conferem o cache). */
    @Volatile var computations: Int = 0
        private set

    /** O último resultado, se for para os mesmos dados e na mesma língua e moeda; senão null (a tela mostra o anterior enquanto recalcula). */
    fun cached(s: Snapshot, today: LocalDate, options: EngineOptions, locale: String = AppLocale.signature): EngineReport? {
        val k = last ?: return null
        return if (k.s === s && k.today == today && k.options == options && k.locale == locale) k.report else null
    }

    /** O último resultado, de quaisquer dados, desde que na língua e na moeda de agora (os textos dele vêm prontos). */
    val latest: EngineReport? get() = last?.takeIf { it.locale == AppLocale.signature }?.report

    suspend fun run(s: Snapshot, today: LocalDate, options: EngineOptions): EngineReport = mutex.withLock { runLocked(s, today, options) }

    /** Para os testes de tela, que precisam do resultado já na primeira composição. */
    fun runBlocking(s: Snapshot, today: LocalDate, options: EngineOptions): EngineReport = synchronized(this) { runLocked(s, today, options) }

    private fun runLocked(s: Snapshot, today: LocalDate, options: EngineOptions): EngineReport {
        // A marca é lida antes da conta: se a língua mudar no meio, o resultado fica marcado com a de antes e é refeito.
        val locale = AppLocale.signature
        cached(s, today, options, locale)?.let { return it }
        val r = FinanceEngine.run(s, today, options, hasher)
        computations++
        last = Last(s, today, options, locale, r)
        return r
    }

    companion object {
        /** Nos testes de tela (Robolectric), o motor roda na hora, para as imagens já saírem com o resultado. */
        @Volatile var inline: Boolean = false
    }
}

/** RF-MOT-11: as percepções candidatas, cada uma com uma nota (dinheiro envolvido × certeza × novidade). */
internal object Ranking {
    /** Um valor em centavos dentro da frase: sai formatado na frase de sempre e como [Money.HIDDEN] na escondida. */
    private class Cents(val v: Long)

    private fun write(res: Int, args: Array<out Any>, hide: Boolean): String =
        Res.s(res, *Array(args.size) { i -> (args[i] as? Cents)?.let { if (hide) Money.HIDDEN else Money.format(it.v) } ?: args[i] })

    /** A percepção com as duas frases (ERR-077): a dos valores e a dos valores escondidos. */
    private fun insight(positive: Boolean?, score: Double, topic: String, res: Int, vararg args: Any) =
        RankedInsight(write(res, args, false), positive, score, topic, write(res, args, true))

    /** Nota: log do valor (em unidades da moeda) × certeza × novidade. */
    private fun score(impact: Long, certainty: Double, novelty: Double = 1.0) = log10(1.0 + abs(impact) / 100.0) * certainty * novelty

    fun rank(l: Ledger, r: EngineReport, max: Int = 5): List<RankedInsight> {
        val out = ArrayList<RankedInsight>()
        val o = r.outlook
        val today = l.today

        if (o.chanceNegative >= 0.3 && o.base.dayOfMonth < o.base.daysInMonth) {
            val pct = (o.chanceNegative * 100).roundToInt()
            out += insight(false, score(abs(o.low), o.chanceNegative), "month", R.string.engine_ins_chance_red, Num.percent(pct))
        } else if (o.chanceNegative <= 0.1 && o.low > 0 && o.base.dayOfMonth >= 10 && o.certainty != Certainty.LOW) {
            out += insight(true, score(o.mid, 0.6, 0.7), "month", R.string.engine_ins_blue, Cents(o.low), Cents(o.high))
        }
        for (rec in r.recurrences) {
            if (rec.priceChange > 0 && rec.status != RecurrenceStatus.ENDED && !rec.last.isBefore(today.minusDays(45))) {
                out += insight(
                    false, score(rec.priceChange * 12, 0.9), "rec:" + rec.key,
                    R.string.engine_ins_price_up, rec.label, Cents(rec.lastAmount - rec.priceChange), Cents(rec.lastAmount),
                )
            }
            if (rec.type == TxType.INCOME && rec.status == RecurrenceStatus.LATE && rec.billId == null) {
                out += insight(false, score(rec.amount, 0.6), "rec:" + rec.key, R.string.engine_ins_income_late, rec.label, rec.anchorDay)
            }
        }
        for (a in r.anomalies) when (a.kind) {
            AnomalyKind.DUPLICATE -> out += insight(false, score(a.amount, 0.6), "dup:" + a.txId, R.string.engine_ins_duplicate, a.label, Cents(a.amount))
            AnomalyKind.OUTLIER -> out += insight(null, score(a.amount - a.usual, 0.6), "out:" + a.txId, R.string.engine_ins_outlier, a.label, Cents(a.amount), Cents(a.usual))
            AnomalyKind.CATEGORY_HIGH -> out += insight(false, score(a.amount - a.usual, 0.7), "cat:" + a.categoryId, R.string.engine_ins_category_high, a.label, Cents(a.amount), Cents(a.usual))
            AnomalyKind.PRICE_UP -> {} // já entrou pelas recorrências
        }
        for (p in r.pace) {
            val name = l.category[p.categoryId]?.name ?: continue
            out += insight(false, score(p.projected - p.limit, 0.7), "cat:" + p.categoryId, R.string.engine_ins_pace, name, p.crossDay)
        }
        r.projection.firstNegativeMonth?.let { m ->
            if (m != today.ym()) out += insight(false, score(abs(r.projection.tightestMid), 0.6, 0.8), "future", R.string.engine_ins_negative_month, Dates.monthInSentence(m))
        }
        for ((id, g) in r.goals) {
            val goal = l.goal[id] ?: continue
            val deadline = goal.deadline ?: continue
            val eta = g.etaYm ?: continue
            if (!g.done && eta.isAfter(deadline.ym()) && (g.chanceByDeadline ?: 1.0) < 0.5) {
                out += insight(
                    false, score(g.target - g.saved, 0.5, 0.7), "goal:$id",
                    R.string.engine_ins_goal_late, goal.name, Dates.monthInSentence(eta), Dates.monthInSentence(deadline.ym()),
                )
            }
        }
        val subs = r.monthlyRecurringExpense
        if (subs > 0 && r.recurrences.count { it.type == TxType.EXPENSE && it.status != RecurrenceStatus.ENDED } >= 2) {
            out += insight(null, score(subs, 0.4, 0.5), "subs", R.string.engine_ins_recurring_total, Cents(subs))
        }
        // As percepções de antes (comparação com o mês passado) continuam, com nota menor.
        for ((i, ins) in l.insights().withIndex()) out += RankedInsight(ins.text, ins.positive, 0.5 - i * 0.05, ins.topic ?: "classic:$i", ins.hidden)

        return out.sortedByDescending { it.score }.distinctBy { it.topic }.take(max)
    }
}
