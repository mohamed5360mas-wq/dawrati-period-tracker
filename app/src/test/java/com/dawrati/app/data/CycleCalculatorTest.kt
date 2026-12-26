package com.dawrati.app.data

import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.model.CyclePhase
import com.dawrati.app.model.PeriodCycle
import com.dawrati.app.model.RegularityStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CycleCalculatorTest {

    @Test
    fun emptyDatabase_returnsNoData() {
        val pred = CycleCalculator.predict(
            cycles = emptyList(),
            logs = emptyMap(),
            settings = AppSettings(),
            today = LocalDate.of(2026, 12, 1)
        )
        assertFalse(pred.hasData)
        assertEquals(CyclePhase.UNKNOWN, pred.currentPhase)
    }

    @Test
    fun singleCycle_predictsNextPeriodAndOvulationDays() {
        val start = LocalDate.of(2026, 12, 1)
        val pred = CycleCalculator.predict(
            cycles = listOf(PeriodCycle(startDate = start)),
            logs = emptyMap(),
            settings = AppSettings(defaultCycleLength = 28, defaultPeriodLength = 5),
            today = LocalDate.of(2026, 12, 2)
        )

        assertTrue(pred.hasData)
        assertEquals(LocalDate.of(2026, 12, 29), pred.nextPeriodDate)
        assertEquals(LocalDate.of(2026, 12, 15), pred.ovulationDay)
        assertEquals(3, pred.peakOvulationDays.size)
        assertEquals(
            listOf(
                LocalDate.of(2026, 12, 13),
                LocalDate.of(2026, 12, 14),
                LocalDate.of(2026, 12, 15)
            ),
            pred.peakOvulationDays
        )
        assertEquals(CyclePhase.MENSTRUAL, pred.currentPhase)
    }

    @Test
    fun multipleRegularCycles_learnsAverageAndMarksVeryRegular() {
        val cycles = listOf(
            PeriodCycle(startDate = LocalDate.of(2026, 9, 1), endDate = LocalDate.of(2026, 9, 5)),
            PeriodCycle(startDate = LocalDate.of(2026, 10, 1), endDate = LocalDate.of(2026, 10, 5)),
            PeriodCycle(startDate = LocalDate.of(2026, 10, 31), endDate = LocalDate.of(2026, 11, 4))
        )
        val pred = CycleCalculator.predict(
            cycles = cycles,
            logs = emptyMap(),
            settings = AppSettings(defaultCycleLength = 28, autoLearnAverage = true),
            today = LocalDate.of(2026, 11, 10)
        )

        assertEquals(30, pred.effectiveCycleLength)
        assertEquals(5, pred.effectivePeriodLength)
        assertEquals(LocalDate.of(2026, 11, 30), pred.nextPeriodDate)
        assertEquals(LocalDate.of(2026, 11, 16), pred.ovulationDay)
        assertEquals(RegularityStatus.VERY_REGULAR, pred.stats.regularity)
        assertEquals(CyclePhase.FOLLICULAR, pred.currentPhase)
    }

    @Test
    fun irregularCycles_widensPredictionRange() {
        val cycles = listOf(
            PeriodCycle(startDate = LocalDate.of(2026, 7, 1), endDate = LocalDate.of(2026, 7, 5)),
            PeriodCycle(startDate = LocalDate.of(2026, 7, 25), endDate = LocalDate.of(2026, 7, 29)), // 24 days
            PeriodCycle(startDate = LocalDate.of(2026, 8, 29), endDate = LocalDate.of(2026, 9, 2)), // 35 days
            PeriodCycle(startDate = LocalDate.of(2026, 9, 26), endDate = LocalDate.of(2026, 9, 30)) // 28 days
        )
        val pred = CycleCalculator.predict(
            cycles = cycles,
            logs = emptyMap(),
            settings = AppSettings(autoLearnAverage = true),
            today = LocalDate.of(2026, 10, 5)
        )

        assertEquals(RegularityStatus.IRREGULAR, pred.stats.regularity)
        assertNotNull(pred.nextPeriodRangeStart)
        assertNotNull(pred.nextPeriodRangeEnd)
        assertEquals(
            6L,
            java.time.temporal.ChronoUnit.DAYS.between(pred.nextPeriodRangeStart, pred.nextPeriodRangeEnd)
        )
    }

    @Test
    fun arabicFormat_joinsWeekdaysCorrectly() {
        val joined = ArabicFormat.joinArabicList(listOf("الثلاثاء", "الأربعاء", "الخميس"))
        assertEquals("الثلاثاء، الأربعاء والخميس", joined)
    }
}
