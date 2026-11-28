package com.example.util

import com.example.data.model.CycleEntry
import com.example.data.model.CyclePhase
import com.example.data.model.UserSettings
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

data class CycleStatus(
    val currentCycleDay: Int,
    val totalCycleLength: Int,
    val periodLength: Int,
    val phase: CyclePhase,
    val daysUntilNextPeriod: Int,
    val isPeriodLate: Boolean,
    val isPeriodToday: Boolean,
    val nextPeriodDate: LocalDate,
    val ovulationDate: LocalDate,
    val fertileStartDate: LocalDate,
    val fertileEndDate: LocalDate,
    val conceptionChance: String, // "Low", "Medium", "High", "Peak"
    val progressFraction: Float // 0f to 1f in the cycle
)

object CycleCalculator {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun parseDate(dateStr: String): LocalDate = LocalDate.parse(dateStr, dateFormatter)
    fun formatDate(date: LocalDate): String = date.format(dateFormatter)

    fun calculateCycleStatus(
        latestCycle: CycleEntry?,
        settings: UserSettings,
        today: LocalDate = LocalDate.now()
    ): CycleStatus {
        val cycleLength = if (latestCycle != null && latestCycle.cycleLength > 0) {
            latestCycle.cycleLength
        } else {
            settings.defaultCycleLength
        }

        val periodLength = if (latestCycle != null && latestCycle.periodLength > 0) {
            latestCycle.periodLength
        } else {
            settings.defaultPeriodLength
        }

        val lutealLength = settings.lutealPhaseLength.coerceIn(10, 16)
        val cycleStartDate = if (latestCycle != null) {
            try {
                parseDate(latestCycle.startDate)
            } catch (e: Exception) {
                today.minusDays(5)
            }
        } else {
            // Default sample: period started 5 days ago
            today.minusDays(5)
        }

        val daysSinceStart = ChronoUnit.DAYS.between(cycleStartDate, today).toInt()
        val currentCycleDay = if (daysSinceStart >= 0) (daysSinceStart % cycleLength) + 1 else 1
        val completedCycles = if (daysSinceStart >= 0) daysSinceStart / cycleLength else 0

        val currentCycleOrigin = cycleStartDate.plusDays((completedCycles * cycleLength).toLong())
        val nextPeriodDate = currentCycleOrigin.plusDays(cycleLength.toLong())
        val ovulationDayNumber = (cycleLength - lutealLength).coerceAtLeast(1)
        val ovulationDate = currentCycleOrigin.plusDays((ovulationDayNumber - 1).toLong())
        val fertileStartDate = ovulationDate.minusDays(5)
        val fertileEndDate = ovulationDate.plusDays(1)

        val isPeriodToday = if (latestCycle?.endDate != null) {
            val endDate = try { parseDate(latestCycle.endDate) } catch (_: Exception) { null }
            if (endDate != null) {
                !today.isBefore(cycleStartDate) && !today.isAfter(endDate)
            } else {
                currentCycleDay <= periodLength
            }
        } else {
            currentCycleDay <= periodLength
        }

        val daysUntilNextPeriod = ChronoUnit.DAYS.between(today, nextPeriodDate).toInt()
        val isPeriodLate = daysSinceStart >= cycleLength && !isPeriodToday

        val phase = when {
            isPeriodToday || currentCycleDay <= periodLength -> CyclePhase.MENSTRUAL
            currentCycleDay < ovulationDayNumber - 5 -> CyclePhase.FOLLICULAR
            currentCycleDay in (ovulationDayNumber - 5)..(ovulationDayNumber + 1) -> CyclePhase.OVULATORY
            else -> CyclePhase.LUTEAL
        }

        val conceptionChance = when {
            today.isEqual(ovulationDate) -> "Peak"
            !today.isBefore(fertileStartDate) && !today.isAfter(fertileEndDate) -> "High"
            phase == CyclePhase.FOLLICULAR && currentCycleDay >= ovulationDayNumber - 7 -> "Medium"
            else -> "Low"
        }

        val progress = (currentCycleDay.toFloat() / cycleLength.toFloat()).coerceIn(0f, 1f)

        return CycleStatus(
            currentCycleDay = currentCycleDay,
            totalCycleLength = cycleLength,
            periodLength = periodLength,
            phase = phase,
            daysUntilNextPeriod = daysUntilNextPeriod,
            isPeriodLate = isPeriodLate,
            isPeriodToday = isPeriodToday,
            nextPeriodDate = nextPeriodDate,
            ovulationDate = ovulationDate,
            fertileStartDate = fertileStartDate,
            fertileEndDate = fertileEndDate,
            conceptionChance = conceptionChance,
            progressFraction = progress
        )
    }

    fun computeAverages(cycles: List<CycleEntry>, defaultCycle: Int = 28, defaultPeriod: Int = 5): Pair<Int, Int> {
        if (cycles.isEmpty()) return Pair(defaultCycle, defaultPeriod)
        
        val validCycleLengths = cycles.map { it.cycleLength }.filter { it in 20..50 }
        val validPeriodLengths = cycles.map { it.periodLength }.filter { it in 2..12 }

        val avgCycle = if (validCycleLengths.isNotEmpty()) validCycleLengths.average().toInt() else defaultCycle
        val avgPeriod = if (validPeriodLengths.isNotEmpty()) validPeriodLengths.average().toInt() else defaultPeriod

        return Pair(avgCycle, avgPeriod)
    }

    /**
     * Determines date type for calendar display
     */
    enum class DayStatus {
        LOGGED_PERIOD,
        PREDICTED_PERIOD,
        OVULATION_DAY,
        FERTILE_WINDOW,
        REGULAR_DAY
    }

    fun getDayStatus(
        date: LocalDate,
        cycles: List<CycleEntry>,
        settings: UserSettings
    ): DayStatus {
        // Check if date falls in a logged period
        for (cycle in cycles) {
            try {
                val start = parseDate(cycle.startDate)
                val end = if (cycle.endDate != null) {
                    parseDate(cycle.endDate)
                } else {
                    start.plusDays((cycle.periodLength - 1).toLong())
                }
                if (!date.isBefore(start) && !date.isAfter(end)) {
                    return DayStatus.LOGGED_PERIOD
                }
            } catch (_: Exception) {}
        }

        val latest = cycles.maxByOrNull { it.startDate }
        val (avgCycle, avgPeriod) = computeAverages(cycles, settings.defaultCycleLength, settings.defaultPeriodLength)
        val luteal = settings.lutealPhaseLength

        val baseStart = if (latest != null) {
            try { parseDate(latest.startDate) } catch (_: Exception) { LocalDate.now() }
        } else {
            LocalDate.now().minusDays(5)
        }

        // Project predictions up to 6 cycles forward and 1 backward
        for (i in 0..6) {
            val projectedStart = baseStart.plusDays((i * avgCycle).toLong())
            val projectedEnd = projectedStart.plusDays((avgPeriod - 1).toLong())
            val projectedOvulation = projectedStart.plusDays((avgCycle - luteal - 1).toLong())
            val projectedFertileStart = projectedOvulation.minusDays(5)
            val projectedFertileEnd = projectedOvulation.plusDays(1)

            if (!date.isBefore(projectedStart) && !date.isAfter(projectedEnd)) {
                return DayStatus.PREDICTED_PERIOD
            }
            if (date.isEqual(projectedOvulation)) {
                return DayStatus.OVULATION_DAY
            }
            if (!date.isBefore(projectedFertileStart) && !date.isAfter(projectedFertileEnd)) {
                return DayStatus.FERTILE_WINDOW
            }
        }

        return DayStatus.REGULAR_DAY
    }
}
