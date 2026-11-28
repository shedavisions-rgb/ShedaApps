package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DailyLogSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HealthGuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AuraCycleTheme
import com.example.ui.theme.PlumDark
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CycleViewModel
import com.example.ui.viewmodel.NavTab
import com.example.util.NotificationHelper
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createNotificationChannel(this)

        setContent {
            AuraCycleTheme {
                AuraCycleApp()
            }
        }
    }
}

@Composable
fun AuraCycleApp(viewModel: CycleViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Request POST_NOTIFICATIONS permission on Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Handle toast/snackbar notifications
    LaunchedEffect(uiState.notificationMessage) {
        uiState.notificationMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearNotificationMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                // 1. Today
                NavigationBarItem(
                    selected = uiState.activeTab == NavTab.TODAY,
                    onClick = { viewModel.setActiveTab(NavTab.TODAY) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.activeTab == NavTab.TODAY) Icons.Filled.Spa else Icons.Outlined.Spa,
                            contentDescription = "Today"
                        )
                    },
                    label = {
                        Text(
                            text = "Today",
                            fontWeight = if (uiState.activeTab == NavTab.TODAY) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PlumDark,
                        selectedTextColor = PlumDark,
                        indicatorColor = RoseContainer,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_today")
                )

                // 2. Calendar
                NavigationBarItem(
                    selected = uiState.activeTab == NavTab.CALENDAR,
                    onClick = { viewModel.setActiveTab(NavTab.CALENDAR) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.activeTab == NavTab.CALENDAR) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth,
                            contentDescription = "Calendar"
                        )
                    },
                    label = {
                        Text(
                            text = "Calendar",
                            fontWeight = if (uiState.activeTab == NavTab.CALENDAR) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PlumDark,
                        selectedTextColor = PlumDark,
                        indicatorColor = RoseContainer,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_calendar")
                )

                // 3. Food & Tips
                NavigationBarItem(
                    selected = uiState.activeTab == NavTab.HEALTH_GUIDE,
                    onClick = { viewModel.setActiveTab(NavTab.HEALTH_GUIDE) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.activeTab == NavTab.HEALTH_GUIDE) Icons.Filled.Restaurant else Icons.Outlined.Restaurant,
                            contentDescription = "Food & Tips"
                        )
                    },
                    label = {
                        Text(
                            text = "Food & Tips",
                            fontWeight = if (uiState.activeTab == NavTab.HEALTH_GUIDE) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PlumDark,
                        selectedTextColor = PlumDark,
                        indicatorColor = RoseContainer,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_food_tips")
                )

                // 4. Patterns / Insights
                NavigationBarItem(
                    selected = uiState.activeTab == NavTab.ANALYTICS,
                    onClick = { viewModel.setActiveTab(NavTab.ANALYTICS) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.activeTab == NavTab.ANALYTICS) Icons.Filled.Insights else Icons.Outlined.Insights,
                            contentDescription = "Patterns"
                        )
                    },
                    label = {
                        Text(
                            text = "Patterns",
                            fontWeight = if (uiState.activeTab == NavTab.ANALYTICS) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PlumDark,
                        selectedTextColor = PlumDark,
                        indicatorColor = RoseContainer,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_patterns")
                )

                // 5. Settings
                NavigationBarItem(
                    selected = uiState.activeTab == NavTab.SETTINGS,
                    onClick = { viewModel.setActiveTab(NavTab.SETTINGS) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.activeTab == NavTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                            contentDescription = "Settings"
                        )
                    },
                    label = {
                        Text(
                            text = "Settings",
                            fontWeight = if (uiState.activeTab == NavTab.SETTINGS) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PlumDark,
                        selectedTextColor = PlumDark,
                        indicatorColor = RoseContainer,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = uiState.activeTab, label = "tab_crossfade") { tab ->
                when (tab) {
                    NavTab.TODAY -> HomeScreen(
                        uiState = uiState,
                        onLogPeriodStart = { viewModel.logPeriodStart(LocalDate.now()) },
                        onLogPeriodEnd = { viewModel.logPeriodEnd(LocalDate.now()) },
                        onOpenLoggingSheet = {
                            viewModel.selectDate(LocalDate.now())
                            viewModel.setLoggingSheetOpen(true)
                        },
                        onUpdateWater = { date, glasses -> viewModel.updateWaterIntake(date, glasses) },
                        onNavigateToHealthGuide = { viewModel.setActiveTab(NavTab.HEALTH_GUIDE) },
                        onTriggerApproachingAlert = { viewModel.triggerApproachingPeriodAlert(context) }
                    )
                    NavTab.CALENDAR -> CalendarScreen(
                        uiState = uiState,
                        onSelectDate = { date -> viewModel.selectDate(date) },
                        onOpenLoggingSheet = { viewModel.setLoggingSheetOpen(true) },
                        onSaveCycle = { cycle -> viewModel.saveCycleEntry(cycle) },
                        onDeleteCycle = { id -> viewModel.deleteCycle(id) }
                    )
                    NavTab.HEALTH_GUIDE -> HealthGuideScreen(
                        uiState = uiState
                    )
                    NavTab.ANALYTICS -> AnalyticsScreen(
                        uiState = uiState
                    )
                    NavTab.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        onSaveSettings = { settings -> viewModel.updateSettings(settings) },
                        onTriggerTestNotification = { ctx -> viewModel.triggerTestNotification(ctx) },
                        onTriggerApproachingAlert = { ctx -> viewModel.triggerApproachingPeriodAlert(ctx) },
                        onTriggerPhaseTipAlert = { ctx -> viewModel.triggerPhaseTipAlert(ctx) },
                        onTriggerDailyCheckinAlert = { ctx -> viewModel.triggerDailyLogReminder(ctx) }
                    )
                }
            }

            // Daily Log Modal Bottom Sheet
            if (uiState.isLoggingSheetOpen) {
                DailyLogSheet(
                    date = uiState.selectedDate,
                    currentLog = uiState.selectedDateLog,
                    onDismiss = { viewModel.setLoggingSheetOpen(false) },
                    onSave = { log -> viewModel.saveDailyLog(log) },
                    onDelete = { dateStr -> viewModel.deleteDailyLog(dateStr) }
                )
            }
        }
    }
}
