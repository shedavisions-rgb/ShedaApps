package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.DailyLog
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PlumDark
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val FLOW_OPTIONS = listOf("None", "Spotting", "Light", "Medium", "Heavy")
private val MOOD_OPTIONS = listOf(
    "😊 Happy", "😌 Calm", "⚡ Energetic", "🥺 Sensitive",
    "😤 Irritable", "😰 Anxious", "😢 Sad", "😴 Fatigued"
)
private val SYMPTOM_OPTIONS = listOf(
    "🩹 Cramps", "🤕 Headache", "🎈 Bloating", "🍒 Tender Breasts",
    "🦴 Backache", "✨ Acne", "🍫 Cravings", "🌙 Insomnia",
    "🔥 Hot Flashes", "🤢 Nausea"
)
private val MUCUS_OPTIONS = listOf("None", "Dry", "Sticky", "Creamy", "Egg White", "Watery")
private val INTIMACY_OPTIONS = listOf("None", "Protected", "Unprotected", "High Libido")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DailyLogSheet(
    date: LocalDate,
    currentLog: DailyLog?,
    onDismiss: () -> Unit,
    onSave: (DailyLog) -> Unit,
    onDelete: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFlow by remember(currentLog) { mutableStateOf(currentLog?.flow ?: "None") }
    val selectedMoods = remember(currentLog) {
        mutableStateListOf<String>().apply {
            currentLog?.getMoodList()?.let { addAll(it) }
        }
    }
    val selectedSymptoms = remember(currentLog) {
        mutableStateListOf<String>().apply {
            currentLog?.getSymptomList()?.let { addAll(it) }
        }
    }
    var selectedMucus by remember(currentLog) { mutableStateOf(currentLog?.cervicalMucus ?: "None") }
    var selectedIntimacy by remember(currentLog) { mutableStateOf(currentLog?.intimacy ?: "None") }
    var waterGlasses by remember(currentLog) { mutableIntStateOf(currentLog?.waterGlasses ?: 0) }
    var sleepHours by remember(currentLog) { mutableFloatStateOf(currentLog?.sleepHours ?: 7.0f) }
    var tempText by remember(currentLog) { mutableStateOf(currentLog?.temperature?.toString() ?: "") }
    var notesText by remember(currentLog) { mutableStateOf(currentLog?.notes ?: "") }

    val dateFormatted = remember(date) {
        val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d")
        date.format(formatter)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 36.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Wellness Log",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Text(
                        text = dateFormatted,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 1. Period Flow Section
            SectionTitle(title = "Flow Intensity", icon = Icons.Default.WaterDrop)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FLOW_OPTIONS.forEach { flow ->
                    val isSelected = selectedFlow.equals(flow, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) PhaseMenstrual else Color(0xFFF3EBF0))
                            .clickable { selectedFlow = flow }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = flow,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextDark,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Mood Section
            SectionTitle(title = "Mood & Feelings", icon = Icons.Default.Favorite)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MOOD_OPTIONS.forEach { mood ->
                    val cleanMood = mood.substringAfter(" ")
                    val isSelected = selectedMoods.any { it.contains(cleanMood, ignoreCase = true) }
                    ChipItem(
                        text = mood,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelected) {
                                selectedMoods.removeAll { it.contains(cleanMood, ignoreCase = true) }
                            } else {
                                selectedMoods.add(cleanMood)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Symptoms Section
            SectionTitle(title = "Symptoms & Sensations", icon = Icons.Default.Favorite)
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SYMPTOM_OPTIONS.forEach { sym ->
                    val cleanSym = sym.substringAfter(" ")
                    val isSelected = selectedSymptoms.any { it.contains(cleanSym, ignoreCase = true) }
                    ChipItem(
                        text = sym,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelected) {
                                selectedSymptoms.removeAll { it.contains(cleanSym, ignoreCase = true) }
                            } else {
                                selectedSymptoms.add(cleanSym)
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Hydration Section
            SectionTitle(title = "Water Intake", icon = Icons.Default.LocalDrink)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (waterGlasses > 0) waterGlasses-- },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF3EBF0), CircleShape)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "$waterGlasses glasses (${waterGlasses * 250} ml)",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    IconButton(
                        onClick = { if (waterGlasses < 15) waterGlasses++ },
                        modifier = Modifier
                            .size(36.dp)
                            .background(RoseContainer, CircleShape)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp), tint = PlumDark)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Sleep & Rest
            SectionTitle(title = "Sleep (${String.format("%.1f", sleepHours)} hrs)", icon = Icons.Default.Bedtime)
            Slider(
                value = sleepHours,
                onValueChange = { sleepHours = it },
                valueRange = 3f..12f,
                steps = 17,
                colors = SliderDefaults.colors(
                    thumbColor = RosePrimary,
                    activeTrackColor = RosePrimary,
                    inactiveTrackColor = Color(0xFFF0E0E6)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 6. Cervical Mucus & Intimacy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cervical Fluid",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MUCUS_OPTIONS.take(4).forEach { mucus ->
                            val isSel = selectedMucus.equals(mucus, ignoreCase = true)
                            MiniChip(text = mucus, isSelected = isSel, onClick = { selectedMucus = mucus })
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Intimacy",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        INTIMACY_OPTIONS.take(3).forEach { option ->
                            val isSel = selectedIntimacy.equals(option, ignoreCase = true)
                            MiniChip(text = option, isSelected = isSel, onClick = { selectedIntimacy = option })
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 7. Personal Notes
            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                label = { Text("Personal reflections & physical notes") },
                placeholder = { Text("e.g. Took warm chamomile tea, rested after work...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .testTag("log_notes_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RosePrimary,
                    unfocusedBorderColor = Color(0xFFE4D9DF)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (currentLog != null) {
                    TextButton(
                        onClick = { onDelete(currentLog.date) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Delete Log", color = Color(0xFFC62828))
                    }
                }

                Button(
                    onClick = {
                        val formattedDate = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        val log = DailyLog(
                            date = formattedDate,
                            flow = selectedFlow,
                            moods = selectedMoods.joinToString(", "),
                            symptoms = selectedSymptoms.joinToString(", "),
                            cervicalMucus = selectedMucus,
                            intimacy = selectedIntimacy,
                            waterGlasses = waterGlasses,
                            sleepHours = sleepHours,
                            temperature = tempText.toFloatOrNull(),
                            notes = notesText
                        )
                        onSave(log)
                    },
                    modifier = Modifier
                        .weight(2f)
                        .height(50.dp)
                        .testTag("save_log_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RosePrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text("Save Log", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        )
    }
}

@Composable
private fun ChipItem(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) RosePrimary else Color(0xFFF3EBF0))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else TextDark
            )
        )
    }
}

@Composable
private fun MiniChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) RosePrimary else Color(0xFFF3EBF0))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else TextDark,
                fontSize = 10.sp
            )
        )
    }
}
