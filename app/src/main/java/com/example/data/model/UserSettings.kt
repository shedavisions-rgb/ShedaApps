package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSettings(
    @PrimaryKey
    val id: Int = 1,
    val userName: String = "Aura User",
    val defaultCycleLength: Int = 28, // 21 - 45 days
    val defaultPeriodLength: Int = 5, // 2 - 10 days
    val lutealPhaseLength: Int = 14, // 10 - 16 days
    val remindPeriodApproaching: Boolean = true,
    val remindDaysBefore: Int = 2,
    val remindOvulation: Boolean = true,
    val remindDailyLog: Boolean = true,
    val remindPhaseTips: Boolean = true,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0
)
