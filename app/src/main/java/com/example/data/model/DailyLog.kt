package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey
    val date: String, // ISO YYYY-MM-DD
    val flow: String = "None", // None, Spotting, Light, Medium, Heavy
    val moods: String = "", // Comma separated: "Happy,Calm,Anxious,Irritable,Fatigued,Sad"
    val symptoms: String = "", // Comma separated: "Cramps,Headache,Bloating,Tender Breasts,Backache,Acne,Cravings"
    val cervicalMucus: String = "None", // None, Dry, Sticky, Creamy, EggWhite, Watery
    val intimacy: String = "None", // None, Protected, Unprotected, HighLibido
    val waterGlasses: Int = 0, // 0 - 12 glasses
    val sleepHours: Float = 7.0f,
    val temperature: Float? = null, // Basal Body Temp e.g. 36.6 or 98.0
    val notes: String = ""
) {
    fun getMoodList(): List<String> = if (moods.isBlank()) emptyList() else moods.split(",").map { it.trim() }
    fun getSymptomList(): List<String> = if (symptoms.isBlank()) emptyList() else symptoms.split(",").map { it.trim() }
}
