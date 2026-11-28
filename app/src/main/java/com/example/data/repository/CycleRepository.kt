package com.example.data.repository

import com.example.data.db.CycleDao
import com.example.data.db.DailyLogDao
import com.example.data.db.UserSettingsDao
import com.example.data.model.CycleEntry
import com.example.data.model.DailyLog
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow

class CycleRepository(
    private val cycleDao: CycleDao,
    private val dailyLogDao: DailyLogDao,
    private val userSettingsDao: UserSettingsDao
) {
    val allCycles: Flow<List<CycleEntry>> = cycleDao.getAllCycles()
    val latestCycle: Flow<CycleEntry?> = cycleDao.getLatestCycle()
    val allLogs: Flow<List<DailyLog>> = dailyLogDao.getAllLogs()
    val settings: Flow<UserSettings?> = userSettingsDao.getSettings()

    suspend fun insertCycle(cycle: CycleEntry): Long = cycleDao.insertCycle(cycle)
    suspend fun updateCycle(cycle: CycleEntry) = cycleDao.updateCycle(cycle)
    suspend fun deleteCycleById(id: Long) = cycleDao.deleteCycleById(id)
    suspend fun getLatestCycleSync(): CycleEntry? = cycleDao.getLatestCycleSync()

    fun getLogForDate(date: String): Flow<DailyLog?> = dailyLogDao.getLogForDate(date)
    suspend fun getLogForDateSync(date: String): DailyLog? = dailyLogDao.getLogForDateSync(date)
    suspend fun saveDailyLog(log: DailyLog) = dailyLogDao.insertOrUpdateLog(log)
    suspend fun deleteDailyLog(date: String) = dailyLogDao.deleteLogByDate(date)

    suspend fun getSettingsSync(): UserSettings {
        var s = userSettingsDao.getSettingsSync()
        if (s == null) {
            s = UserSettings()
            userSettingsDao.insertSettings(s)
        }
        return s
    }

    suspend fun updateSettings(settings: UserSettings) = userSettingsDao.insertSettings(settings)
}
