package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CycleEntry
import com.example.data.model.DailyLog
import com.example.data.model.UserSettings
import com.example.ui.theme.FertileTeal
import com.example.ui.theme.FertileTealBg
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseMenstrualBg
import com.example.ui.theme.PhaseMenstrualBorder
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PlumDark
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import com.example.util.CycleCalculator
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarMonthView(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    cycles: List<CycleEntry>,
    logs: List<DailyLog>,
    settings: UserSettings,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    val firstDayOfMonth = currentMonth.atDay(1)
    val dayOfWeekOffset = (firstDayOfMonth.dayOfWeek.value - 1) // 0 for Monday, 6 for Sunday
    val daysInMonth = currentMonth.lengthOfMonth()

    val logDates = logs.associateBy { it.date }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("calendar_month_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Month & Year Header with Nav Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${currentMonth.year}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                )

                Row {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier.testTag("prev_month_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous Month",
                            tint = PlumDark
                        )
                    }
                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.testTag("next_month_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Month",
                            tint = PlumDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Day of Week Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                daysOfWeek.forEach { dayName ->
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Days Grid (6 rows x 7 cols)
            val totalCells = ((dayOfWeekOffset + daysInMonth + 6) / 7) * 7
            val rows = totalCells / 7

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNumber = cellIndex - dayOfWeekOffset + 1

                        if (dayNumber in 1..daysInMonth) {
                            val cellDate = currentMonth.atDay(dayNumber)
                            val isSelected = cellDate.isEqual(selectedDate)
                            val isToday = cellDate.isEqual(today)
                            val status = CycleCalculator.getDayStatus(cellDate, cycles, settings)
                            val hasLog = logDates.containsKey(cellDate.toString())

                            DayCell(
                                dayNumber = dayNumber,
                                isToday = isToday,
                                isSelected = isSelected,
                                status = status,
                                hasLog = hasLog,
                                onClick = { onSelectDate(cellDate) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            // Empty cell spacer
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Color Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = PhaseMenstrual, label = "Period")
                LegendItem(color = PhaseMenstrualBorder, label = "Predicted")
                LegendItem(color = FertileTeal, label = "Fertile")
                LegendItem(color = PhaseOvulation, label = "Ovulation")
            }
        }
    }
}

@Composable
private fun DayCell(
    dayNumber: Int,
    isToday: Boolean,
    isSelected: Boolean,
    status: CycleCalculator.DayStatus,
    hasLog: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when (status) {
        CycleCalculator.DayStatus.LOGGED_PERIOD -> PhaseMenstrual
        CycleCalculator.DayStatus.PREDICTED_PERIOD -> PhaseMenstrualBg
        CycleCalculator.DayStatus.OVULATION_DAY -> PhaseOvulation
        CycleCalculator.DayStatus.FERTILE_WINDOW -> FertileTealBg
        CycleCalculator.DayStatus.REGULAR_DAY -> Color.Transparent
    }

    val textColor = when (status) {
        CycleCalculator.DayStatus.LOGGED_PERIOD,
        CycleCalculator.DayStatus.OVULATION_DAY -> Color.White
        CycleCalculator.DayStatus.PREDICTED_PERIOD -> PhaseMenstrual
        CycleCalculator.DayStatus.FERTILE_WINDOW -> FertileTeal
        CycleCalculator.DayStatus.REGULAR_DAY -> TextDark
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, PlumDark, CircleShape)
                } else if (isToday) {
                    Modifier.border(1.5.dp, RosePrimary, CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayNumber.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected || isToday || status != CycleCalculator.DayStatus.REGULAR_DAY)
                        FontWeight.Bold
                    else
                        FontWeight.Normal,
                    color = textColor,
                    fontSize = 13.sp
                )
            )

            if (hasLog) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(if (textColor == Color.White) Color.White else RosePrimary)
                )
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.size(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                color = TextSecondary
            )
        )
    }
}
