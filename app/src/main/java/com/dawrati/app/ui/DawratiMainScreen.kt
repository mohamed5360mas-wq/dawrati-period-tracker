package com.dawrati.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.dawrati.app.data.CycleCalculator
import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.DailyLog
import com.dawrati.app.model.DawratiDatabase
import com.dawrati.app.model.PeriodCycle
import com.dawrati.app.ui.screens.CalendarScreen
import com.dawrati.app.ui.screens.HomeScreen
import com.dawrati.app.ui.screens.SettingsScreen
import com.dawrati.app.ui.screens.StatsHistoryScreen
import com.dawrati.app.ui.theme.DawratiColors
import java.time.LocalDate

enum class DawratiTab(val labelAr: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Rounded.Home),
    CALENDAR("التقويم", Icons.Rounded.CalendarMonth),
    STATS("السجل", Icons.Rounded.BarChart),
    SETTINGS("الإعدادات", Icons.Rounded.Settings)
}

@Composable
fun DawratiMainScreen(
    db: DawratiDatabase,
    snackbarHostState: SnackbarHostState,
    onStartPeriod: (LocalDate) -> Unit,
    onEndPeriod: (LocalDate) -> Unit,
    onAddCycle: (LocalDate, LocalDate?) -> Unit,
    onUpdateCycle: (PeriodCycle) -> Unit,
    onDeleteCycle: (String) -> Unit,
    onSaveDailyLog: (DailyLog) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onSendTestNotification: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onClearAllData: () -> Unit
) {
    var activeTab by remember { mutableStateOf(DawratiTab.HOME) }
    val today = LocalDate.now()
    val prediction = remember(db) {
        CycleCalculator.predict(db.cycles, db.logs, db.settings, today)
    }

    Scaffold(
        containerColor = DawratiColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = DawratiColors.TextPrimary
            ) {
                DawratiTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { activeTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.labelAr) },
                        label = {
                            Text(
                                text = tab.labelAr,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DawratiColors.RosePrimary,
                            selectedTextColor = DawratiColors.RosePrimary,
                            indicatorColor = DawratiColors.RoseSoft,
                            unselectedIconColor = DawratiColors.TextMuted,
                            unselectedTextColor = DawratiColors.TextMuted
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (activeTab) {
                DawratiTab.HOME -> HomeScreen(
                    prediction = prediction,
                    settings = db.settings,
                    todayLog = db.logs[today] ?: DailyLog(date = today),
                    onStartPeriod = onStartPeriod,
                    onEndPeriod = onEndPeriod,
                    onUpdateTodayLog = onSaveDailyLog,
                    onOpenCalendar = { activeTab = DawratiTab.CALENDAR },
                    onOpenStats = { activeTab = DawratiTab.STATS }
                )

                DawratiTab.CALENDAR -> CalendarScreen(
                    cycles = db.cycles,
                    logs = db.logs,
                    prediction = prediction,
                    settings = db.settings,
                    onStartPeriodOnDate = onStartPeriod,
                    onEndPeriodOnDate = onEndPeriod,
                    onSaveDailyLog = onSaveDailyLog
                )

                DawratiTab.STATS -> StatsHistoryScreen(
                    cycles = db.cycles,
                    prediction = prediction,
                    settings = db.settings,
                    onAddCycle = onAddCycle,
                    onUpdateCycle = onUpdateCycle,
                    onDeleteCycle = onDeleteCycle
                )

                DawratiTab.SETTINGS -> SettingsScreen(
                    settings = db.settings,
                    onUpdateSettings = onUpdateSettings,
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onSendTestNotification = onSendTestNotification,
                    onExportBackup = onExportBackup,
                    onImportBackup = onImportBackup,
                    onClearAllData = onClearAllData
                )
            }
        }
    }
}
