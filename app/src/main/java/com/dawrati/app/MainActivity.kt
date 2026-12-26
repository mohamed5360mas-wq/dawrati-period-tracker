package com.dawrati.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.dawrati.app.data.CycleCalculator
import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.model.DailyLog
import com.dawrati.app.model.DawratiDatabase
import com.dawrati.app.model.PeriodCycle
import com.dawrati.app.notifications.NotificationHelper
import com.dawrati.app.ui.DawratiMainScreen
import com.dawrati.app.ui.screens.OnboardingScreen
import com.dawrati.app.ui.screens.PinLockScreen
import com.dawrati.app.ui.theme.DawratiTheme
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.util.UUID

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as DawratiApp
        val repo = app.repository

        setContent {
            DawratiTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    var db by remember { mutableStateOf(repo.load()) }
                    var unlocked by remember { mutableStateOf(db.settings.pinCode == null) }
                    val snackbarHostState = remember { SnackbarHostState() }
                    val scope = rememberCoroutineScope()

                    fun commit(newDb: DawratiDatabase) {
                        db = newDb
                        repo.save(newDb)
                        NotificationHelper.rescheduleAll(this@MainActivity, newDb)
                    }

                    val notifPermissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { granted ->
                        if (granted) {
                            NotificationHelper.rescheduleAll(this@MainActivity, db)
                        }
                    }

                    fun ensureNotifPermission() {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    }

                    val importLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument()
                    ) { uri: Uri? ->
                        if (uri != null) {
                            try {
                                val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                                if (!text.isNullOrBlank()) {
                                    val restored = repo.importJson(text)
                                    db = restored
                                    NotificationHelper.rescheduleAll(this@MainActivity, restored)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("تمت استعادة النسخة الاحتياطية بنجاح ✓")
                                    }
                                }
                            } catch (_: Exception) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("تعذر قراءة الملف — تأكدي أنه ملف نسخة دورتي JSON")
                                }
                            }
                        }
                    }

                    fun exportBackup() {
                        try {
                            val backupDir = File(cacheDir, "backups").apply { mkdirs() }
                            val file = File(backupDir, "dawrati-backup-${LocalDate.now()}.json")
                            file.writeText(repo.exportJson(db), Charsets.UTF_8)
                            val uri = FileProvider.getUriForFile(
                                this@MainActivity,
                                "${packageName}.fileprovider",
                                file
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية - تطبيق دورتي")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            startActivity(Intent.createChooser(shareIntent, "حفظ أو مشاركة النسخة الاحتياطية"))
                        } catch (_: Exception) {
                            scope.launch {
                                snackbarHostState.showSnackbar("تعذر تصدير النسخة الاحتياطية")
                            }
                        }
                    }

                    fun startPeriod(date: LocalDate) {
                        val previousDb = db
                        val arDigits = db.settings.useArabicIndicDigits
                        val predictedLen = CycleCalculator.predict(db.cycles, db.logs, db.settings).effectivePeriodLength

                        // Close any previously open period automatically so user doesn't get stuck
                        val updatedExisting = db.cycles.map { existing ->
                            if (existing.isActive && existing.startDate.isBefore(date)) {
                                val autoEnd = existing.startDate.plusDays((predictedLen - 1).coerceAtLeast(1).toLong())
                                val clampedEnd = if (autoEnd.isBefore(date)) autoEnd else date.minusDays(1)
                                existing.copy(endDate = if (clampedEnd.isBefore(existing.startDate)) existing.startDate else clampedEnd)
                            } else {
                                existing
                            }
                        }

                        // Avoid duplicating same exact start date
                        val alreadyExists = updatedExisting.any { it.startDate == date }
                        val nextCycles = if (alreadyExists) {
                            updatedExisting
                        } else {
                            (updatedExisting + PeriodCycle(id = UUID.randomUUID().toString(), startDate = date))
                                .sortedBy { it.startDate }
                        }

                        val newDb = db.copy(cycles = nextCycles)
                        commit(newDb)
                        if (newDb.settings.notificationsEnabled) ensureNotifPermission()

                        val nextPred = CycleCalculator.predict(newDb.cycles, newDb.logs, newDb.settings)
                        val peakNames = ArabicFormat.joinArabicList(
                            nextPred.peakOvulationDays.map { ArabicFormat.weekdayName(it.dayOfWeek) }
                        )
                        val msg = if (nextPred.nextPeriodDate != null) {
                            "تم تسجيل البداية ✓ القادمة المتوقعة: ${ArabicFormat.formatFullDate(nextPred.nextPeriodDate, arDigits)} | التبويض: $peakNames"
                        } else {
                            "تم تسجيل بداية الدورة بنجاح ✓"
                        }

                        scope.launch {
                            val res = snackbarHostState.showSnackbar(
                                message = msg,
                                actionLabel = "تراجع",
                                duration = SnackbarDuration.Long
                            )
                            if (res == SnackbarResult.ActionPerformed) commit(previousDb)
                        }
                    }

                    fun endPeriod(endDate: LocalDate) {
                        val previousDb = db
                        val arDigits = db.settings.useArabicIndicDigits
                        val active = db.cycles.filter { it.isActive }.maxByOrNull { it.startDate }
                            ?: db.cycles.maxByOrNull { it.startDate }
                            ?: return
                        val safeEnd = if (endDate.isBefore(active.startDate)) active.startDate else endDate
                        val updatedCycles = db.cycles.map {
                            if (it.id == active.id) it.copy(endDate = safeEnd) else it
                        }
                        val newDb = db.copy(cycles = updatedCycles)
                        commit(newDb)

                        val duration = active.copy(endDate = safeEnd).durationDays()
                        scope.launch {
                            val res = snackbarHostState.showSnackbar(
                                message = "تم تسجيل انتهاء الدورة (${ArabicFormat.formatDayCount(duration, arDigits)}) ✓",
                                actionLabel = "تراجع",
                                duration = SnackbarDuration.Long
                            )
                            if (res == SnackbarResult.ActionPerformed) commit(previousDb)
                        }
                    }

                    fun addCycle(startDate: LocalDate, endDate: LocalDate?) {
                        val newCycle = PeriodCycle(startDate = startDate, endDate = endDate)
                        val nextCycles = (db.cycles.filterNot { it.startDate == startDate } + newCycle)
                            .sortedBy { it.startDate }
                        commit(db.copy(cycles = nextCycles))
                        scope.launch {
                            snackbarHostState.showSnackbar("تمت إضافة الدورة إلى سجلّك وتحديث التوقعات ✓")
                        }
                    }

                    fun updateCycle(updated: PeriodCycle) {
                        val nextCycles = db.cycles.map { if (it.id == updated.id) updated else it }
                            .sortedBy { it.startDate }
                        commit(db.copy(cycles = nextCycles))
                        scope.launch {
                            snackbarHostState.showSnackbar("تم تحديث الدورة ✓")
                        }
                    }

                    fun deleteCycle(id: String) {
                        val previousDb = db
                        commit(db.copy(cycles = db.cycles.filterNot { it.id == id }))
                        scope.launch {
                            val res = snackbarHostState.showSnackbar(
                                message = "تم حذف الدورة",
                                actionLabel = "تراجع"
                            )
                            if (res == SnackbarResult.ActionPerformed) commit(previousDb)
                        }
                    }

                    fun saveDailyLog(log: DailyLog) {
                        val nextLogs = db.logs.toMutableMap()
                        if (log.hasAnyContent) {
                            nextLogs[log.date] = log
                        } else {
                            nextLogs.remove(log.date)
                        }
                        commit(db.copy(logs = nextLogs))
                    }

                    fun updateSettings(newSettings: AppSettings) {
                        commit(db.copy(settings = newSettings))
                    }

                    val pin = db.settings.pinCode
                    when {
                        pin != null && !unlocked -> PinLockScreen(
                            expectedPin = pin,
                            onUnlocked = { unlocked = true }
                        )

                        !db.settings.onboardingCompleted -> OnboardingScreen(
                            onComplete = { cycleLen, periodLen, lastStart ->
                                val initialCycles = if (lastStart != null) {
                                    val expectedEnd = lastStart.plusDays((periodLen - 1).coerceAtLeast(1).toLong())
                                    val end = if (expectedEnd.isBefore(LocalDate.now())) expectedEnd else null
                                    listOf(PeriodCycle(startDate = lastStart, endDate = end))
                                } else emptyList()
                                val updatedSettings = db.settings.copy(
                                    defaultCycleLength = cycleLen,
                                    defaultPeriodLength = periodLen,
                                    onboardingCompleted = true
                                )
                                commit(db.copy(cycles = initialCycles, settings = updatedSettings))
                                if (updatedSettings.notificationsEnabled) ensureNotifPermission()
                            }
                        )

                        else -> DawratiMainScreen(
                            db = db,
                            snackbarHostState = snackbarHostState,
                            onStartPeriod = ::startPeriod,
                            onEndPeriod = ::endPeriod,
                            onAddCycle = ::addCycle,
                            onUpdateCycle = ::updateCycle,
                            onDeleteCycle = ::deleteCycle,
                            onSaveDailyLog = ::saveDailyLog,
                            onUpdateSettings = ::updateSettings,
                            onRequestNotificationPermission = ::ensureNotifPermission,
                            onSendTestNotification = {
                                val pred = CycleCalculator.predict(db.cycles, db.logs, db.settings)
                                NotificationHelper.sendTestNotification(this@MainActivity, pred, db.settings)
                                scope.launch {
                                    snackbarHostState.showSnackbar("تم إرسال إشعار تجريبي ✨")
                                }
                            },
                            onExportBackup = ::exportBackup,
                            onImportBackup = {
                                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onClearAllData = {
                                repo.clearAll()
                                NotificationHelper.cancelAll(this@MainActivity)
                                db = DawratiDatabase(settings = AppSettings(onboardingCompleted = true))
                                scope.launch {
                                    snackbarHostState.showSnackbar("تم مسح جميع البيانات")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
