package com.dawrati.app.data

import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.CyclePhase
import com.dawrati.app.model.CyclePrediction
import com.dawrati.app.model.CycleStats
import com.dawrati.app.model.DailyLog
import com.dawrati.app.model.DayVisualStatus
import com.dawrati.app.model.PeriodCycle
import com.dawrati.app.model.PredictedWindow
import com.dawrati.app.model.RegularityStatus
import com.dawrati.app.model.Symptom
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Smart menstrual cycle calculation engine.
 * - Uses weighted rolling averages from recent valid cycles (18..60 days)
 * - Calculates ovulation at (nextPeriod - 14 days), clamped safely for very short cycles
 * - Exposes a 6-day fertile window and a highlighted 3-day peak ovulation window
 * - Computes regularity metrics and generates multi-month calendar projections
 */
object CycleCalculator {

    private const val MIN_VALID_CYCLE_DAYS = 18
    private const val MAX_VALID_CYCLE_DAYS = 60
    private const val MIN_VALID_PERIOD_DAYS = 1
    private const val MAX_VALID_PERIOD_DAYS = 15
    private const val FUTURE_WINDOWS_COUNT = 8

    fun sortCyclesAscending(cycles: List<PeriodCycle>): List<PeriodCycle> =
        cycles.sortedBy { it.startDate }

    fun calculateCycleLengths(cycles: List<PeriodCycle>): List<Pair<LocalDate, Int>> {
        val sorted = sortCyclesAscending(cycles)
        if (sorted.size < 2) return emptyList()
        val result = mutableListOf<Pair<LocalDate, Int>>()
        for (i in 1 until sorted.size) {
            val prev = sorted[i - 1]
            val curr = sorted[i]
            val length = ChronoUnit.DAYS.between(prev.startDate, curr.startDate).toInt()
            if (length in MIN_VALID_CYCLE_DAYS..MAX_VALID_CYCLE_DAYS) {
                result.add(prev.startDate to length)
            }
        }
        return result
    }

    fun calculateStats(
        cycles: List<PeriodCycle>,
        logs: Map<LocalDate, DailyLog>,
        settings: AppSettings
    ): CycleStats {
        val sorted = sortCyclesAscending(cycles)
        val lengthPairs = calculateCycleLengths(sorted)
        val recentLengths = lengthPairs.takeLast(6).map { it.second }

        val effectiveCycleAvg = if (settings.autoLearnAverage && recentLengths.isNotEmpty()) {
            // Weighted average giving higher weight to more recent cycles
            var weightedSum = 0.0
            var totalWeight = 0.0
            recentLengths.forEachIndexed { idx, len ->
                val weight = (idx + 1).toDouble()
                weightedSum += len * weight
                totalWeight += weight
            }
            (weightedSum / totalWeight).roundToInt().coerceIn(21, 45)
        } else {
            settings.defaultCycleLength.coerceIn(21, 45)
        }

        val completedPeriodLengths = sorted
            .filter { it.endDate != null }
            .map { it.durationDays() }
            .filter { it in MIN_VALID_PERIOD_DAYS..MAX_VALID_PERIOD_DAYS }
            .takeLast(6)

        val effectivePeriodAvg = if (settings.autoLearnAverage && completedPeriodLengths.isNotEmpty()) {
            completedPeriodLengths.average().roundToInt().coerceIn(2, 12)
        } else {
            settings.defaultPeriodLength.coerceIn(2, 12)
        }

        val shortest = lengthPairs.minOfOrNull { it.second }
        val longest = lengthPairs.maxOfOrNull { it.second }
        val spread = if (shortest != null && longest != null) longest - shortest else null

        val regularity = when {
            lengthPairs.size < 2 -> RegularityStatus.NEED_DATA
            else -> {
                val values = lengthPairs.takeLast(6).map { it.second.toDouble() }
                val mean = values.average()
                val variance = values.map { (it - mean) * (it - mean) }.average()
                val stdDev = sqrt(variance)
                val recentSpread = (values.max() - values.min()).roundToInt()
                when {
                    recentSpread <= 2 && stdDev <= 1.2 -> RegularityStatus.VERY_REGULAR
                    recentSpread <= 4 && stdDev <= 2.2 -> RegularityStatus.REGULAR
                    recentSpread <= 7 -> RegularityStatus.SLIGHTLY_IRREGULAR
                    else -> RegularityStatus.IRREGULAR
                }
            }
        }

        val symptomCounts = mutableMapOf<Symptom, Int>()
        logs.values.forEach { log ->
            log.symptoms.forEach { symptom ->
                symptomCounts[symptom] = (symptomCounts[symptom] ?: 0) + 1
            }
        }
        val topSymptoms = symptomCounts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }

        return CycleStats(
            totalCycles = sorted.size,
            averageCycleLength = effectiveCycleAvg,
            averagePeriodLength = effectivePeriodAvg,
            shortestCycleLength = shortest,
            longestCycleLength = longest,
            variabilityDays = spread,
            regularity = regularity,
            cycleLengthsHistory = lengthPairs.takeLast(12),
            topSymptoms = topSymptoms
        )
    }

    fun predict(
        cycles: List<PeriodCycle>,
        logs: Map<LocalDate, DailyLog>,
        settings: AppSettings,
        today: LocalDate = LocalDate.now()
    ): CyclePrediction {
        val sorted = sortCyclesAscending(cycles)
        val stats = calculateStats(sorted, logs, settings)
        val cycleLen = stats.averageCycleLength
        val periodLen = stats.averagePeriodLength

        if (sorted.isEmpty()) {
            return CyclePrediction(
                hasData = false,
                activePeriod = null,
                latestCycle = null,
                cycleDay = null,
                daysUntilNextPeriod = null,
                nextPeriodDate = null,
                nextPeriodRangeStart = null,
                nextPeriodRangeEnd = null,
                ovulationDay = null,
                fertileStart = null,
                fertileEnd = null,
                peakOvulationDays = emptyList(),
                daysUntilOvulation = null,
                effectiveCycleLength = cycleLen,
                effectivePeriodLength = periodLen,
                currentPhase = CyclePhase.UNKNOWN,
                futureWindows = emptyList(),
                stats = stats,
                isLate = false,
                daysLate = 0
            )
        }

        val latest = sorted.last()
        val active = sorted.lastOrNull { it.isActive }
        val cycleDay = ChronoUnit.DAYS.between(latest.startDate, today).toInt() + 1

        // Compute predicted luteal phase safely (14 days normally; shorter only if cycle < 24 days)
        val lutealLength = if (cycleLen < 24) (cycleLen - 10).coerceAtLeast(10) else 14

        val nextPeriod = latest.startDate.plusDays(cycleLen.toLong())
        val daysUntilNext = ChronoUnit.DAYS.between(today, nextPeriod).toInt()
        val isLate = daysUntilNext < 0
        val daysLate = if (isLate) abs(daysUntilNext) else 0

        // Range margin widens gracefully when cycles vary more
        val margin = when (stats.regularity) {
            RegularityStatus.VERY_REGULAR -> 1L
            RegularityStatus.REGULAR -> 1L
            RegularityStatus.SLIGHTLY_IRREGULAR -> 2L
            RegularityStatus.IRREGULAR -> 3L
            RegularityStatus.NEED_DATA -> 2L
        }

        // Current cycle ovulation & fertile window
        val currentOvulation = nextPeriod.minusDays(lutealLength.toLong())
        val currentFertileStart = currentOvulation.minusDays(4)
        val currentFertileEnd = currentOvulation.plusDays(1)
        val currentPeakDays = listOf(
            currentOvulation.minusDays(2),
            currentOvulation.minusDays(1),
            currentOvulation
        )

        // Build future windows starting from the current cycle so calendar shows both current & upcoming months
        val windows = mutableListOf<PredictedWindow>()
        for (i in 0 until FUTURE_WINDOWS_COUNT) {
            val start = latest.startDate.plusDays((cycleLen * (i + 1)).toLong())
            val end = start.plusDays((periodLen - 1).toLong())
            // Ovulation for the cycle leading up to this start date
            val ov = start.minusDays(lutealLength.toLong())
            windows.add(
                PredictedWindow(
                    cycleStart = start,
                    cycleEndPredicted = end,
                    ovulationDay = ov,
                    fertileStart = ov.minusDays(4),
                    fertileEnd = ov.plusDays(1),
                    peakOvulationDays = listOf(ov.minusDays(2), ov.minusDays(1), ov)
                )
            )
        }

        // For the home summary card, show current cycle's ovulation if it hasn't passed yet,
        // otherwise show next cycle's upcoming ovulation so the user always sees actionable upcoming days!
        val displayOvulation = if (!currentFertileEnd.isBefore(today)) currentOvulation else windows.getOrNull(1)?.ovulationDay ?: currentOvulation
        val displayFertileStart = if (!currentFertileEnd.isBefore(today)) currentFertileStart else displayOvulation.minusDays(4)
        val displayFertileEnd = if (!currentFertileEnd.isBefore(today)) currentFertileEnd else displayOvulation.plusDays(1)
        val displayPeakDays = listOf(
            displayOvulation.minusDays(2),
            displayOvulation.minusDays(1),
            displayOvulation
        )
        val daysUntilOv = ChronoUnit.DAYS.between(today, displayOvulation).toInt()

        // Current phase determination
        val currentPhase = when {
            active != null -> CyclePhase.MENSTRUAL
            latest.endDate != null && !today.isAfter(latest.endDate) && !today.isBefore(latest.startDate) -> CyclePhase.MENSTRUAL
            today == currentOvulation || today == currentOvulation.minusDays(1) -> CyclePhase.OVULATION
            !today.isBefore(currentFertileStart) && !today.isAfter(currentFertileEnd) -> CyclePhase.FERTILE
            today.isBefore(currentFertileStart) -> CyclePhase.FOLLICULAR
            else -> CyclePhase.LUTEAL
        }

        return CyclePrediction(
            hasData = true,
            activePeriod = active,
            latestCycle = latest,
            cycleDay = cycleDay.coerceAtLeast(1),
            daysUntilNextPeriod = daysUntilNext,
            nextPeriodDate = nextPeriod,
            nextPeriodRangeStart = nextPeriod.minusDays(margin),
            nextPeriodRangeEnd = nextPeriod.plusDays(margin),
            ovulationDay = displayOvulation,
            fertileStart = displayFertileStart,
            fertileEnd = displayFertileEnd,
            peakOvulationDays = displayPeakDays,
            daysUntilOvulation = daysUntilOv,
            effectiveCycleLength = cycleLen,
            effectivePeriodLength = periodLen,
            currentPhase = currentPhase,
            futureWindows = windows,
            stats = stats,
            isLate = isLate,
            daysLate = daysLate
        )
    }

    fun getDayStatus(
        date: LocalDate,
        cycles: List<PeriodCycle>,
        prediction: CyclePrediction,
        today: LocalDate = LocalDate.now()
    ): DayVisualStatus {
        // 1. Check recorded periods first (highest priority)
        for (cycle in cycles) {
            val end = cycle.endDate ?: run {
                val expectedEnd = cycle.startDate.plusDays((prediction.effectivePeriodLength - 1).toLong())
                if (today.isAfter(expectedEnd)) today else expectedEnd
            }
            if (!date.isBefore(cycle.startDate) && !date.isAfter(end)) {
                return DayVisualStatus.RECORDED_PERIOD
            }
        }

        // 2. Check predicted periods & ovulation/fertility windows
        for (w in prediction.futureWindows) {
            if (!date.isBefore(w.cycleStart) && !date.isAfter(w.cycleEndPredicted)) {
                return DayVisualStatus.PREDICTED_PERIOD
            }
            if (date == w.ovulationDay) {
                return DayVisualStatus.OVULATION_PEAK
            }
            if (date in w.peakOvulationDays) {
                return DayVisualStatus.PEAK_WINDOW_DAY
            }
            if (!date.isBefore(w.fertileStart) && !date.isAfter(w.fertileEnd)) {
                return DayVisualStatus.FERTILE
            }
        }

        return DayVisualStatus.NONE
    }

    fun getCycleDayForDate(
        date: LocalDate,
        cycles: List<PeriodCycle>,
        prediction: CyclePrediction
    ): Int? {
        val sorted = sortCyclesAscending(cycles)
        if (sorted.isEmpty()) return null
        val prevCycle = sorted.lastOrNull { !it.startDate.isAfter(date) } ?: return null
        val diff = ChronoUnit.DAYS.between(prevCycle.startDate, date).toInt() + 1
        return if (diff <= prediction.effectiveCycleLength + 20) diff else null
    }
}
