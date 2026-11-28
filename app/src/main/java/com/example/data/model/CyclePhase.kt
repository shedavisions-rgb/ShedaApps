package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseFollicularBg
import com.example.ui.theme.PhaseFollicularBorder
import com.example.ui.theme.PhaseLuteal
import com.example.ui.theme.PhaseLutealBg
import com.example.ui.theme.PhaseLutealBorder
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseMenstrualBg
import com.example.ui.theme.PhaseMenstrualBorder
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PhaseOvulationBg
import com.example.ui.theme.PhaseOvulationBorder

enum class CyclePhase(
    val title: String,
    val subtitle: String,
    val hormoneStatus: String,
    val energyLevel: String,
    val summary: String,
    val primaryColor: Color,
    val bgColor: Color,
    val borderColor: Color
) {
    MENSTRUAL(
        title = "Menstrual Phase",
        subtitle = "Rest, Replenish & Reset",
        hormoneStatus = "Estrogen & Progesterone are at their lowest",
        energyLevel = "Low • Inward Focus",
        summary = "Your body is shedding the uterine lining. Prioritize gentle rest, warmth, iron replenishment, and nourishing comforting foods.",
        primaryColor = PhaseMenstrual,
        bgColor = PhaseMenstrualBg,
        borderColor = PhaseMenstrualBorder
    ),
    FOLLICULAR(
        title = "Follicular Phase",
        subtitle = "Awakening & High Energy",
        hormoneStatus = "Estrogen is steadily rising, FSH increases",
        energyLevel = "High • Creative & Vibrant",
        summary = "Follicles mature and energy surges. You feel curious, sociable, and vibrant. Great time for cardio, strength building, and starting new projects.",
        primaryColor = PhaseFollicular,
        bgColor = PhaseFollicularBg,
        borderColor = PhaseFollicularBorder
    ),
    OVULATORY(
        title = "Ovulatory Phase",
        subtitle = "Peak Fertility & Radiance",
        hormoneStatus = "LH surge & Peak Estrogen level",
        energyLevel = "Peak • Confident & Magnetic",
        summary = "An egg is released. Peak fertility window. Communication, social connection, and strength are at their absolute peak. Stay hydrated and fuel with antioxidants.",
        primaryColor = PhaseOvulation,
        bgColor = PhaseOvulationBg,
        borderColor = PhaseOvulationBorder
    ),
    LUTEAL(
        title = "Luteal Phase",
        subtitle = "Nurture, Calm & Ground",
        hormoneStatus = "Progesterone peaks then gently declines",
        energyLevel = "Moderate to Low • Reflective",
        summary = "Progesterone warms the body and stimulates appetite. You may experience PMS, cravings, or mood shifts. Fuel with magnesium, complex carbs, and soothing herbal teas.",
        primaryColor = PhaseLuteal,
        bgColor = PhaseLutealBg,
        borderColor = PhaseLutealBorder
    )
}
