package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CycleEntry
import com.example.data.model.CyclePhase
import com.example.data.model.UserSettings
import com.example.util.CycleCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Aura Cycle", appName)
    }

    @Test
    fun `test cycle status calculation for follicular phase`() {
        val today = LocalDate.of(2026, 8, 20)
        val cycleStart = today.minusDays(6) // Day 7 of cycle (Follicular: days 6-8)
        val cycle = CycleEntry(
            startDate = cycleStart.toString(),
            endDate = cycleStart.plusDays(4).toString(),
            cycleLength = 28,
            periodLength = 5
        )
        val settings = UserSettings()
        val status = CycleCalculator.calculateCycleStatus(cycle, settings, today)

        assertEquals(7, status.currentCycleDay)
        assertEquals(CyclePhase.FOLLICULAR, status.phase)
        assertEquals(22, status.daysUntilNextPeriod)
    }

    @Test
    fun `test cycle status calculation for menstrual phase`() {
        val today = LocalDate.of(2026, 8, 20)
        val cycleStart = today.minusDays(2) // Day 3 of period (Menstrual: days 1-5)
        val cycle = CycleEntry(
            startDate = cycleStart.toString(),
            cycleLength = 28,
            periodLength = 5
        )
        val settings = UserSettings()
        val status = CycleCalculator.calculateCycleStatus(cycle, settings, today)

        assertEquals(3, status.currentCycleDay)
        assertEquals(CyclePhase.MENSTRUAL, status.phase)
        assertEquals(true, status.isPeriodToday)
    }

    @Test
    fun `test cycle status calculation for ovulatory phase`() {
        val today = LocalDate.of(2026, 8, 20)
        val cycleStart = today.minusDays(13) // Day 14 of cycle (Ovulation day)
        val cycle = CycleEntry(
            startDate = cycleStart.toString(),
            cycleLength = 28,
            periodLength = 5
        )
        val settings = UserSettings()
        val status = CycleCalculator.calculateCycleStatus(cycle, settings, today)

        assertEquals(14, status.currentCycleDay)
        assertEquals(CyclePhase.OVULATORY, status.phase)
        assertEquals("Peak", status.conceptionChance)
    }
}
