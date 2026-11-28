package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserSettings
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PlumDark
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CycleUiState

@Composable
fun SettingsScreen(
    uiState: CycleUiState,
    onSaveSettings: (UserSettings) -> Unit,
    onTriggerTestNotification: (Context) -> Unit,
    onTriggerApproachingAlert: (Context) -> Unit,
    onTriggerPhaseTipAlert: (Context) -> Unit,
    onTriggerDailyCheckinAlert: (Context) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentSettings = uiState.settings

    var userName by remember(currentSettings) { mutableStateOf(currentSettings.userName) }
    var cycleLength by remember(currentSettings) { mutableIntStateOf(currentSettings.defaultCycleLength) }
    var periodLength by remember(currentSettings) { mutableIntStateOf(currentSettings.defaultPeriodLength) }
    var lutealLength by remember(currentSettings) { mutableIntStateOf(currentSettings.lutealPhaseLength) }

    var remindPeriod by remember(currentSettings) { mutableStateOf(currentSettings.remindPeriodApproaching) }
    var remindOvulation by remember(currentSettings) { mutableStateOf(currentSettings.remindOvulation) }
    var remindDailyLog by remember(currentSettings) { mutableStateOf(currentSettings.remindDailyLog) }
    var remindPhaseTips by remember(currentSettings) { mutableStateOf(currentSettings.remindPhaseTips) }
    var reminderHour by remember(currentSettings) { mutableIntStateOf(currentSettings.reminderHour) }

    fun commitChanges() {
        onSaveSettings(
            currentSettings.copy(
                userName = userName.ifBlank { "You" },
                defaultCycleLength = cycleLength,
                defaultPeriodLength = periodLength,
                lutealPhaseLength = lutealLength,
                remindPeriodApproaching = remindPeriod,
                remindOvulation = remindOvulation,
                remindDailyLog = remindDailyLog,
                remindPhaseTips = remindPhaseTips,
                reminderHour = reminderHour
            )
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
            .testTag("settings_screen_content"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Cycle & Notification Settings",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
            )
            Text(
                text = "Customize your menstrual cycle length, period duration, and notification alerts.",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
        }

        // Profile & Name
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Personal Profile",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    )

                    OutlinedTextField(
                        value = userName,
                        onValueChange = {
                            userName = it
                            commitChanges()
                        },
                        label = { Text("Your Name or Preferred Greeting") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("user_name_input"),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RosePrimary,
                            unfocusedBorderColor = Color(0xFFE2D6DC)
                        ),
                        singleLine = true
                    )
                }
            }
        }

        // Cycle Calibration Parameters
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(RoseContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = PlumDark, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Cycle Parameters",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                    }

                    // Cycle Length Stepper
                    StepperRow(
                        title = "Cycle Length",
                        subtitle = "Days from start of one period to start of the next",
                        value = "$cycleLength days",
                        onDecrease = {
                            if (cycleLength > 20) {
                                cycleLength--
                                commitChanges()
                            }
                        },
                        onIncrease = {
                            if (cycleLength < 45) {
                                cycleLength++
                                commitChanges()
                            }
                        }
                    )

                    HorizontalDivider(color = Color(0xFFF3EBF0))

                    // Period Length Stepper
                    StepperRow(
                        title = "Period Duration",
                        subtitle = "Average number of bleeding/flow days",
                        value = "$periodLength days",
                        onDecrease = {
                            if (periodLength > 2) {
                                periodLength--
                                commitChanges()
                            }
                        },
                        onIncrease = {
                            if (periodLength < 12) {
                                periodLength++
                                commitChanges()
                            }
                        }
                    )

                    HorizontalDivider(color = Color(0xFFF3EBF0))

                    // Luteal Phase Length
                    StepperRow(
                        title = "Luteal Phase",
                        subtitle = "Days between ovulation and next period (standard: 14)",
                        value = "$lutealLength days",
                        onDecrease = {
                            if (lutealLength > 10) {
                                lutealLength--
                                commitChanges()
                            }
                        },
                        onIncrease = {
                            if (lutealLength < 16) {
                                lutealLength++
                                commitChanges()
                            }
                        }
                    )
                }
            }
        }

        // Notification Preferences
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(RoseContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = PlumDark, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Smart Notifications",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                    }

                    // Period Approaching Switch
                    NotificationSwitchRow(
                        title = "Period Approaching Alert",
                        subtitle = "Get notified 2 days before your period is expected to prepare supplies & warm drinks",
                        checked = remindPeriod,
                        onCheckedChange = {
                            remindPeriod = it
                            commitChanges()
                        }
                    )

                    HorizontalDivider(color = Color(0xFFF3EBF0))

                    // Phase & Food Tips Switch
                    NotificationSwitchRow(
                        title = "Phase Health & Food Tips",
                        subtitle = "Receive timely nutrition, recipes, and workout suggestions for your active cycle phase",
                        checked = remindPhaseTips,
                        onCheckedChange = {
                            remindPhaseTips = it
                            commitChanges()
                        }
                    )

                    HorizontalDivider(color = Color(0xFFF3EBF0))

                    // Fertile Window Switch
                    NotificationSwitchRow(
                        title = "Fertile Window & Ovulation",
                        subtitle = "Alerts when you enter high fertility and estimated ovulation day",
                        checked = remindOvulation,
                        onCheckedChange = {
                            remindOvulation = it
                            commitChanges()
                        }
                    )

                    HorizontalDivider(color = Color(0xFFF3EBF0))

                    // Daily Check-in Switch
                    NotificationSwitchRow(
                        title = "Daily Evening Wellness Log",
                        subtitle = "Gentle 8:00 PM check-in to log mood, cramps, and water intake",
                        checked = remindDailyLog,
                        onCheckedChange = {
                            remindDailyLog = it
                            commitChanges()
                        }
                    )
                }
            }
        }

        // Test Notifications Interactive Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(RoseContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = PlumDark, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Test Cycle Notifications",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                    }

                    Text(
                        text = "Trigger immediate notifications on this device to experience your cycle alerts in action:",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = { onTriggerApproachingAlert(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("test_approaching_period_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RosePrimary)
                    ) {
                        Icon(imageVector = Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send 'Period Approaching' Notification")
                    }

                    OutlinedButton(
                        onClick = { onTriggerPhaseTipAlert(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("test_phase_tip_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp), tint = RosePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send 'Phase Health & Food Tip' Notification")
                    }

                    OutlinedButton(
                        onClick = { onTriggerDailyCheckinAlert(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("test_daily_checkin_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Spa, contentDescription = null, modifier = Modifier.size(18.dp), tint = RosePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send 'Daily Check-in' Notification")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StepperRow(
    title: String,
    subtitle: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrease,
                modifier = Modifier
                    .size(34.dp)
                    .background(Color(0xFFF3EBF0), CircleShape)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark),
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier
                    .size(34.dp)
                    .background(RoseContainer, CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase", tint = PlumDark, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun NotificationSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = RosePrimary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFD8CCD2)
            )
        )
    }
}
