package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycle_entries")
data class CycleEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val startDate: String, // ISO YYYY-MM-DD
    val endDate: String? = null, // ISO YYYY-MM-DD
    val cycleLength: Int = 28, // days
    val periodLength: Int = 5, // days
    val notes: String = ""
)
