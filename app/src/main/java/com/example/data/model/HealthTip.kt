package com.example.data.model

data class HealthTip(
    val id: String,
    val phase: CyclePhase,
    val category: TipCategory,
    val title: String,
    val summary: String,
    val detailedAdvice: String,
    val items: List<String> = emptyList(), // Foods, exercises, or hacks
    val tag: String = ""
)

enum class TipCategory(val displayName: String, val iconName: String) {
    NUTRITION("Food & Nutrition", "Restaurant"),
    THINGS_TO_DO("Things To Do", "SelfImprovement"),
    CRAMP_RELIEF("Comfort & Relief", "Spa"),
    WORKOUT("Movement & Fitness", "FitnessCenter"),
    MIND_HORMONES("Hormones & Mind", "Psychology")
}
