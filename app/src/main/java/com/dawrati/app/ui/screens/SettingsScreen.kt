package com.dawrati.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dawrati.app.BuildConfig
import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.model.TrackingMode
import com.dawrati.app.ui.components.DawratiCard
import com.dawrati.app.ui.theme.DawratiColors
import java.time.DayOfWeek

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onSendTestNotification: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onClearAllData: () -> Unit
) {
    val arDigits = settings.useArabicIndicDigits
    var showTimePicker by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DawratiColors.Background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "الإعدادات",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = DawratiColors.TextPrimary
            )
        }

        // Cycle Settings
        item {
            DawratiCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "إعدادات الدورة",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DawratiColors.RoseDeep
                    )

                    SettingsStepperRow(
                        label = "طول الدورة الافتراضي",
                        valueText = ArabicFormat.formatDayCount(settings.defaultCycleLength, arDigits),
                        onDec = {
                            if (settings.defaultCycleLength > 21) {
                                onUpdateSettings(settings.copy(defaultCycleLength = settings.defaultCycleLength - 1))
                            }
                        },
                        onInc = {
                            if (settings.defaultCycleLength < 45) {
                                onUpdateSettings(settings.copy(defaultCycleLength = settings.defaultCycleLength + 1))
                            }
                        }
                    )

                    SettingsStepperRow(
                        label = "مدة الحيض الافتراضية",
                        valueText = ArabicFormat.formatDayCount(settings.defaultPeriodLength, arDigits),
                        onDec = {
                            if (settings.defaultPeriodLength > 2) {
                                onUpdateSettings(settings.copy(defaultPeriodLength = settings.defaultPeriodLength - 1))
                            }
                        },
                        onInc = {
                            if (settings.defaultPeriodLength < 12) {
                                onUpdateSettings(settings.copy(defaultPeriodLength = settings.defaultPeriodLength + 1))
                            }
                        }
                    )

                    SettingsSwitchRow(
                        title = "التعلم التلقائي من السجل",
                        subtitle = "حساب متوسط دورتك تلقائياً كلما سجلتِ دورات جديدة",
                        checked = settings.autoLearnAverage,
                        onCheckedChange = { onUpdateSettings(settings.copy(autoLearnAverage = it)) }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "وضع التطبيق",
                            style = MaterialTheme.typography.labelLarge,
                            color = DawratiColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TrackingMode.entries.forEach { mode ->
                                val selected = settings.trackingMode == mode
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateSettings(settings.copy(trackingMode = mode)) },
                                    label = {
                                        Text(
                                            if (mode == TrackingMode.TRACK_PERIOD) "تتبع الدورة" else "التخطيط للحمل"
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (mode == TrackingMode.TRYING_TO_CONCEIVE) {
                                            DawratiColors.TealFertile
                                        } else {
                                            DawratiColors.RosePrimary
                                        },
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Notifications Settings
        item {
            DawratiCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "الإشعارات الذكية",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DawratiColors.TealFertile
                    )

                    SettingsSwitchRow(
                        title = "تفعيل الإشعارات",
                        subtitle = "تنبيهات الدورة القادمة وأيام التبويض",
                        checked = settings.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) onRequestNotificationPermission()
                            onUpdateSettings(settings.copy(notificationsEnabled = enabled))
                        }
                    )

                    if (settings.notificationsEnabled) {
                        SettingsSwitchRow(
                            title = "تنبيهات أيام التبويض",
                            subtitle = "إشعار صريح بأسماء الأيام (مثل: الثلاثاء والأربعاء والخميس)",
                            checked = settings.notifyOvulationDays,
                            onCheckedChange = { onUpdateSettings(settings.copy(notifyOvulationDays = it)) }
                        )

                        SettingsSwitchRow(
                            title = "تذكير تسجيل نهاية الدورة",
                            subtitle = "يسألك بلطف لو مرت الأيام المعتادة ولم تسجلي «انتهت الدورة»",
                            checked = settings.notifyPeriodEndCheckIn,
                            onCheckedChange = { onUpdateSettings(settings.copy(notifyPeriodEndCheckIn = it)) }
                        )

                        SettingsSwitchRow(
                            title = "الوضع السري للإشعارات",
                            subtitle = "إخفاء التفاصيل الحساسة واستبدالها بعبارة «تذكير شخصي»",
                            checked = settings.discreetNotifications,
                            onCheckedChange = { onUpdateSettings(settings.copy(discreetNotifications = it)) }
                        )

                        // Days before period chips
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "تذكير قبل موعد الدورة بـ:",
                                style = MaterialTheme.typography.labelLarge,
                                color = DawratiColors.TextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2, 3).forEach { days ->
                                    FilterChip(
                                        selected = settings.remindDaysBeforePeriod == days,
                                        onClick = { onUpdateSettings(settings.copy(remindDaysBeforePeriod = days)) },
                                        label = { Text(ArabicFormat.formatDayCount(days, arDigits)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DawratiColors.TealSoft,
                                            selectedLabelColor = DawratiColors.TealFertile
                                        )
                                    )
                                }
                            }
                        }

                        // Reminder time row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTimePicker = true }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = DawratiColors.TealFertile)
                                Column {
                                    Text("وقت إرسال التذكير", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "اضغطي لتغيير الساعة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DawratiColors.TextSecondary
                                    )
                                }
                            }
                            Text(
                                text = ArabicFormat.formatTime(settings.reminderHour, settings.reminderMinute, arDigits),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DawratiColors.TealFertile
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onRequestNotificationPermission()
                                onSendTestNotification()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إرسال إشعار تجريبي الآن")
                        }
                    }
                }
            }
        }

        // Calendar Preferences
        item {
            DawratiCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "التقويم والعرض",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DawratiColors.TextPrimary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("بداية الأسبوع", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY).forEach { dow ->
                                FilterChip(
                                    selected = settings.firstDayOfWeek == dow,
                                    onClick = { onUpdateSettings(settings.copy(firstDayOfWeek = dow)) },
                                    label = { Text(ArabicFormat.weekdayName(dow)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DawratiColors.RoseSoft,
                                        selectedLabelColor = DawratiColors.RoseDeep
                                    )
                                )
                            }
                        }
                    }
                    SettingsSwitchRow(
                        title = "استخدام الأرقام العربية الهندية (١٢٣)",
                        subtitle = "عند الإيقاف تظهر الأرقام القياسية (123)",
                        checked = settings.useArabicIndicDigits,
                        onCheckedChange = { onUpdateSettings(settings.copy(useArabicIndicDigits = it)) }
                    )
                }
            }
        }

        // Privacy, PIN & Backup
        item {
            DawratiCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "الخصوصية والنسخ الاحتياطي",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DawratiColors.PlumLuteal
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = DawratiColors.PlumLuteal)
                            Column {
                                Text("قفل التطبيق برمز سري", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = if (settings.pinCode != null) "مفعل (4 أرقام)" else "غير مفعل",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DawratiColors.TextSecondary
                                )
                            }
                        }
                        if (settings.pinCode != null) {
                            TextButton(onClick = { onUpdateSettings(settings.copy(pinCode = null)) }) {
                                Text("إلغاء القفل", color = DawratiColors.Danger)
                            }
                        } else {
                            TextButton(onClick = {
                                pinInput = ""
                                showPinDialog = true
                            }) {
                                Text("تعيين رمز")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExportBackup,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تصدير نسخة")
                        }
                        OutlinedButton(
                            onClick = onImportBackup,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("استيراد نسخة")
                        }
                    }

                    TextButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = DawratiColors.Danger, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("مسح جميع البيانات", color = DawratiColors.Danger, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Privacy pledge & version
        item {
            DawratiCard(containerColor = DawratiColors.SurfaceAlt, borderColor = DawratiColors.RoseBorder) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = DawratiColors.RosePrimary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "خصوصيتك أولاً — دورتي ${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DawratiColors.TextPrimary
                        )
                        Text(
                            text = "جميع بياناتك الصحية وتواريخك محفوظة محلياً على جهازك فقط. لا توجد حسابات، ولا خوادم خارجية، ولا إعلانات، ولا تتبع. يمكنكِ عمل نسخة احتياطية JSON في أي وقت.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DawratiColors.TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        val state = rememberTimePickerState(
            initialHour = settings.reminderHour,
            initialMinute = settings.reminderMinute
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("اختاري وقت التذكير اليومي") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateSettings(settings.copy(reminderHour = state.hour, reminderMinute = state.minute))
                        showTimePicker = false
                    }
                ) { Text("حفظ", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("إلغاء") }
            }
        )
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("تعيين رمز سري (4 أرقام)") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) pinInput = it },
                    label = { Text("الرمز السري") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.length == 4) {
                            onUpdateSettings(settings.copy(pinCode = pinInput))
                            showPinDialog = false
                        }
                    },
                    enabled = pinInput.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = DawratiColors.RosePrimary)
                ) { Text("حفظ القفل") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("مسح كل البيانات نهائياً؟") },
            text = { Text("سيتم حذف جميع الدورات والأعراض والإعدادات من الجهاز. يُنصح بتصدير نسخة احتياطية أولاً.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAllData()
                        showClearConfirm = false
                    }
                ) { Text("مسح نهائي", color = DawratiColors.Danger, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = DawratiColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = DawratiColors.TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = DawratiColors.RosePrimary
            )
        )
    }
}

@Composable
private fun SettingsStepperRow(
    label: String,
    valueText: String,
    onDec: () -> Unit,
    onInc: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = DawratiColors.TextPrimary)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onDec) {
                Icon(Icons.Rounded.Remove, contentDescription = "إنقاص", tint = DawratiColors.RosePrimary)
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DawratiColors.RoseDeep
            )
            IconButton(onClick = onInc) {
                Icon(Icons.Rounded.Add, contentDescription = "زيادة", tint = DawratiColors.RosePrimary)
            }
        }
    }
}
