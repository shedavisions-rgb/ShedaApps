package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CycleEntry
import com.example.ui.components.CalendarMonthView
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseMenstrualBg
import com.example.ui.theme.PhaseMenstrualBorder
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PlumDark
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CycleUiState
import com.example.util.CycleCalculator
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(
    uiState: CycleUiState,
    onSelectDate: (LocalDate) -> Unit,
    onOpenLoggingSheet: () -> Unit,
    onSaveCycle: (CycleEntry) -> Unit,
    onDeleteCycle: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var isAddCycleDialogOpen by remember { mutableStateOf(false) }

    val selectedDate = uiState.selectedDate
    val selectedDateLog = uiState.selectedDateLog
    val selectedDayStatus = CycleCalculator.getDayStatus(selectedDate, uiState.cycles, uiState.settings)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .testTag("calendar_screen_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cycle Calendar",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                )

                Button(
                    onClick = { isAddCycleDialogOpen = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RosePrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("add_past_period_btn")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Period", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Calendar Month View
        item {
            CalendarMonthView(
                currentMonth = currentMonth,
                selectedDate = selectedDate,
                cycles = uiState.cycles,
                logs = uiState.allLogs,
                settings = uiState.settings,
                onPreviousMonth = { currentMonth = currentMonth.minusMonths(1) },
                onNextMonth = { currentMonth = currentMonth.plusMonths(1) },
                onSelectDate = onSelectDate
            )
        }

        // Selected Date Detail Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("selected_date_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            val statusDesc = when (selectedDayStatus) {
                                CycleCalculator.DayStatus.LOGGED_PERIOD -> "🌸 Logged Period Day"
                                CycleCalculator.DayStatus.PREDICTED_PERIOD -> "📅 Predicted Period Day"
                                CycleCalculator.DayStatus.OVULATION_DAY -> "✨ Ovulation Day (Peak Fertility)"
                                CycleCalculator.DayStatus.FERTILE_WINDOW -> "🌿 Fertile Window"
                                CycleCalculator.DayStatus.REGULAR_DAY -> "Normal Cycle Day"
                            }
                            Text(
                                text = statusDesc,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = when (selectedDayStatus) {
                                        CycleCalculator.DayStatus.LOGGED_PERIOD -> PhaseMenstrual
                                        CycleCalculator.DayStatus.OVULATION_DAY -> PhaseOvulation
                                        else -> TextSecondary
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        Button(
                            onClick = onOpenLoggingSheet,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.testTag("log_day_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (selectedDateLog != null) "Edit Log" else "Log Day")
                        }
                    }

                    if (selectedDateLog != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFAF5F7))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (selectedDateLog.flow != "None") {
                                    Text("• Flow: ${selectedDateLog.flow}", style = MaterialTheme.typography.bodySmall.copy(color = TextDark))
                                }
                                if (selectedDateLog.moods.isNotBlank()) {
                                    Text("• Mood: ${selectedDateLog.moods}", style = MaterialTheme.typography.bodySmall.copy(color = TextDark))
                                }
                                if (selectedDateLog.symptoms.isNotBlank()) {
                                    Text("• Symptoms: ${selectedDateLog.symptoms}", style = MaterialTheme.typography.bodySmall.copy(color = TextDark))
                                }
                                if (selectedDateLog.waterGlasses > 0) {
                                    Text("• Water: ${selectedDateLog.waterGlasses} glasses", style = MaterialTheme.typography.bodySmall.copy(color = TextDark))
                                }
                                if (selectedDateLog.notes.isNotBlank()) {
                                    Text("• Note: \"${selectedDateLog.notes}\"", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section Title: Historical Tracked Periods
        item {
            Text(
                text = "Tracked Cycles History",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )
        }

        if (uiState.cycles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No periods logged yet", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Tap 'Add Period' to log your last cycle start date", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                    }
                }
            }
        } else {
            items(uiState.cycles) { cycle ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PhaseMenstrualBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = PhaseMenstrual, modifier = Modifier.size(20.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "${cycle.startDate} ${if (cycle.endDate != null) "to ${cycle.endDate}" else "(Ongoing)"}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                                )
                                Text(
                                    text = "Period: ${cycle.periodLength} days • Cycle: ${cycle.cycleLength} days",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }
                        }

                        IconButton(onClick = { onDeleteCycle(cycle.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Cycle", tint = Color(0xFFC62828), modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Add Past Cycle Dialog
    if (isAddCycleDialogOpen) {
        var startInput by remember { mutableStateOf(LocalDate.now().minusDays(14).toString()) }
        var endInput by remember { mutableStateOf(LocalDate.now().minusDays(10).toString()) }
        var periodLengthInput by remember { mutableStateOf("5") }
        var cycleLengthInput by remember { mutableStateOf("28") }

        AlertDialog(
            onDismissRequest = { isAddCycleDialogOpen = false },
            title = { Text("Log Past Period", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = startInput,
                        onValueChange = { startInput = it },
                        label = { Text("Start Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = endInput,
                        onValueChange = { endInput = it },
                        label = { Text("End Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = periodLengthInput,
                            onValueChange = { periodLengthInput = it },
                            label = { Text("Period (days)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = cycleLengthInput,
                            onValueChange = { cycleLengthInput = it },
                            label = { Text("Cycle (days)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pLen = periodLengthInput.toIntOrNull() ?: 5
                        val cLen = cycleLengthInput.toIntOrNull() ?: 28
                        onSaveCycle(
                            CycleEntry(
                                startDate = startInput.trim(),
                                endDate = if (endInput.isNotBlank()) endInput.trim() else null,
                                cycleLength = cLen,
                                periodLength = pLen
                            )
                        )
                        isAddCycleDialogOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                ) {
                    Text("Save Period")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddCycleDialogOpen = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
