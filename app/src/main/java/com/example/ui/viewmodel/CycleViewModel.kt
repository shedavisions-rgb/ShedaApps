package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.CycleEntry
import com.example.data.model.CyclePhase
import com.example.data.model.DailyLog
import com.example.data.model.HealthTip
import com.example.data.model.UserSettings
import com.example.data.repository.CycleRepository
import com.example.data.repository.HealthTipRepository
import com.example.util.CycleCalculator
import com.example.util.CycleStatus
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class NavTab(val title: String) {
    TODAY("Today"),
    CALENDAR("Calendar"),
    HEALTH_GUIDE("Food & Tips"),
    ANALYTICS("Patterns"),
    SETTINGS("Settings")
}

data class CycleUiState(
    val cycles: List<CycleEntry> = emptyList(),
    val allLogs: List<DailyLog> = emptyList(),
    val latestCycle: CycleEntry? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedDateLog: DailyLog? = null,
    val todayLog: DailyLog? = null,
    val settings: UserSettings = UserSettings(),
    val cycleStatus: CycleStatus = CycleCalculator.calculateCycleStatus(null, UserSettings()),
    val currentPhaseTips: List<HealthTip> = emptyList(),
    val avgCycleLength: Int = 28,
    val avgPeriodLength: Int = 5,
    val activeTab: NavTab = NavTab.TODAY,
    val isLoggingSheetOpen: Boolean = false,
    val notificationMessage: String? = null
)

private data class UiControlState(
    val selectedDate: LocalDate,
    val activeTab: NavTab,
    val isLoggingSheetOpen: Boolean,
    val notificationMessage: String?
)

class CycleViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = CycleRepository(db.cycleDao(), db.dailyLogDao(), db.userSettingsDao())

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _activeTab = MutableStateFlow(NavTab.TODAY)
    private val _isLoggingSheetOpen = MutableStateFlow(false)
    private val _notificationMessage = MutableStateFlow<String?>(null)

    private val _repoDataFlow = combine(
        repository.allCycles,
        repository.allLogs,
        repository.settings
    ) { cycles, logs, settingsFromDb ->
        Triple(cycles, logs, settingsFromDb)
    }

    private val _uiControlFlow = combine(
        _selectedDate,
        _activeTab,
        _isLoggingSheetOpen,
        _notificationMessage
    ) { selectedDate, activeTab, isSheetOpen, notifMsg ->
        UiControlState(selectedDate, activeTab, isSheetOpen, notifMsg)
    }

    val uiState: StateFlow<CycleUiState> = combine(
        _repoDataFlow,
        _uiControlFlow
    ) { repoData, controls ->
        val cycles = repoData.first
        val logs = repoData.second
        val settings = repoData.third ?: UserSettings()

        val latestCycle = cycles.maxByOrNull { it.startDate }
        val today = LocalDate.now()

        val cycleStatus = CycleCalculator.calculateCycleStatus(latestCycle, settings, today)
        val selectedDateStr = CycleCalculator.formatDate(controls.selectedDate)
        val todayDateStr = CycleCalculator.formatDate(today)

        val selectedDateLog = logs.find { it.date == selectedDateStr }
        val todayLog = logs.find { it.date == todayDateStr }

        val (avgCycle, avgPeriod) = CycleCalculator.computeAverages(
            cycles,
            settings.defaultCycleLength,
            settings.defaultPeriodLength
        )

        val phaseTips = HealthTipRepository.getTipsForPhase(cycleStatus.phase)

        CycleUiState(
            cycles = cycles,
            allLogs = logs,
            latestCycle = latestCycle,
            selectedDate = controls.selectedDate,
            selectedDateLog = selectedDateLog,
            todayLog = todayLog,
            settings = settings,
            cycleStatus = cycleStatus,
            currentPhaseTips = phaseTips,
            avgCycleLength = avgCycle,
            avgPeriodLength = avgPeriod,
            activeTab = controls.activeTab,
            isLoggingSheetOpen = controls.isLoggingSheetOpen,
            notificationMessage = controls.notificationMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CycleUiState()
    )

    init {
        viewModelScope.launch {
            // Seed initial default cycle data if empty so user has an instant rich experience
            val existing = repository.getLatestCycleSync()
            if (existing == null) {
                val today = LocalDate.now()
                val pastCycleStart = today.minusDays(8) // Day 8 (Follicular phase)
                val pastCycleEnd = pastCycleStart.plusDays(4)
                repository.insertCycle(
                    CycleEntry(
                        startDate = CycleCalculator.formatDate(pastCycleStart),
                        endDate = CycleCalculator.formatDate(pastCycleEnd),
                        cycleLength = 28,
                        periodLength = 5,
                        notes = "Initial tracked cycle"
                    )
                )

                // Log a sample mood/symptom for day 1
                repository.saveDailyLog(
                    DailyLog(
                        date = CycleCalculator.formatDate(pastCycleStart),
                        flow = "Medium",
                        moods = "Calm, Fatigued",
                        symptoms = "Cramps",
                        waterGlasses = 6,
                        sleepHours = 8.0f,
                        notes = "Stayed cozy with hot ginger tea"
                    )
                )
            }
            repository.getSettingsSync()
        }
    }

    fun setActiveTab(tab: NavTab) {
        _activeTab.value = tab
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun setLoggingSheetOpen(isOpen: Boolean) {
        _isLoggingSheetOpen.value = isOpen
    }

    fun logPeriodStart(date: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            val dateStr = CycleCalculator.formatDate(date)
            val settings = uiState.value.settings
            val newCycle = CycleEntry(
                startDate = dateStr,
                endDate = null,
                cycleLength = settings.defaultCycleLength,
                periodLength = settings.defaultPeriodLength,
                notes = "Logged period"
            )
            repository.insertCycle(newCycle)

            // Update daily log flow to Medium if not already logged
            val currentLog = repository.getLogForDateSync(dateStr) ?: DailyLog(date = dateStr)
            repository.saveDailyLog(currentLog.copy(flow = "Medium"))
            _notificationMessage.value = "Period start logged for ${date.month.name.lowercase().capitalize()} ${date.dayOfMonth}!"
        }
    }

    fun logPeriodEnd(date: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            val latest = repository.getLatestCycleSync()
            if (latest != null && latest.endDate == null) {
                val start = CycleCalculator.parseDate(latest.startDate)
                val duration = java.time.temporal.ChronoUnit.DAYS.between(start, date).toInt() + 1
                val updated = latest.copy(
                    endDate = CycleCalculator.formatDate(date),
                    periodLength = duration.coerceIn(1, 14)
                )
                repository.updateCycle(updated)
                _notificationMessage.value = "Period end logged (${duration} days duration)."
            }
        }
    }

    fun saveCycleEntry(cycle: CycleEntry) {
        viewModelScope.launch {
            if (cycle.id == 0L) {
                repository.insertCycle(cycle)
            } else {
                repository.updateCycle(cycle)
            }
            _notificationMessage.value = "Cycle updated successfully."
        }
    }

    fun deleteCycle(id: Long) {
        viewModelScope.launch {
            repository.deleteCycleById(id)
            _notificationMessage.value = "Cycle removed."
        }
    }

    fun saveDailyLog(log: DailyLog) {
        viewModelScope.launch {
            repository.saveDailyLog(log)
            _isLoggingSheetOpen.value = false
            _notificationMessage.value = "Daily log saved for ${log.date}."
        }
    }

    fun deleteDailyLog(date: String) {
        viewModelScope.launch {
            repository.deleteDailyLog(date)
            _isLoggingSheetOpen.value = false
            _notificationMessage.value = "Log deleted."
        }
    }

    fun updateWaterIntake(date: LocalDate, glasses: Int) {
        viewModelScope.launch {
            val dateStr = CycleCalculator.formatDate(date)
            val current = repository.getLogForDateSync(dateStr) ?: DailyLog(date = dateStr)
            repository.saveDailyLog(current.copy(waterGlasses = glasses.coerceIn(0, 15)))
        }
    }

    fun updateSettings(settings: UserSettings) {
        viewModelScope.launch {
            repository.updateSettings(settings)
            _notificationMessage.value = "Cycle preferences saved."
        }
    }

    fun triggerTestNotification(context: Context) {
        val phase = uiState.value.cycleStatus.phase
        NotificationHelper.sendTestNotification(context, phase)
        _notificationMessage.value = "Test notification sent! Check your notification bar."
    }

    fun triggerApproachingPeriodAlert(context: Context) {
        val days = uiState.value.cycleStatus.daysUntilNextPeriod
        NotificationHelper.sendPeriodApproachingNotification(context, days.coerceAtLeast(1))
        _notificationMessage.value = "Period approaching notification sent!"
    }

    fun triggerDailyLogReminder(context: Context) {
        NotificationHelper.sendDailyLogReminderNotification(context)
        _notificationMessage.value = "Daily check-in notification sent!"
    }

    fun triggerPhaseTipAlert(context: Context) {
        val phase = uiState.value.cycleStatus.phase
        val tip = uiState.value.currentPhaseTips.firstOrNull()
        if (tip != null) {
            NotificationHelper.sendPhaseTipNotification(context, phase, tip.title, tip.summary)
        } else {
            NotificationHelper.sendPhaseTipNotification(context, phase, "Nutritious Eating", "Nourish your body with wholesome meals.")
        }
        _notificationMessage.value = "Cycle health tip notification sent!"
    }

    fun clearNotificationMessage() {
        _notificationMessage.value = null
    }

    private fun String.capitalize(): String =
        replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.ROOT) else it.toString() }
}
