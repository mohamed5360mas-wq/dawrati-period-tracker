package com.dawrati.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.model.CyclePrediction
import com.dawrati.app.model.PeriodCycle
import com.dawrati.app.model.RegularityStatus
import com.dawrati.app.ui.components.ArabicDatePickerDialog
import com.dawrati.app.ui.components.CycleLengthsBarChart
import com.dawrati.app.ui.components.DawratiCard
import com.dawrati.app.ui.components.SectionHeader
import com.dawrati.app.ui.theme.DawratiColors
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun StatsHistoryScreen(
    cycles: List<PeriodCycle>,
    prediction: CyclePrediction,
    settings: AppSettings,
    onAddCycle: (startDate: LocalDate, endDate: LocalDate?) -> Unit,
    onUpdateCycle: (PeriodCycle) -> Unit,
    onDeleteCycle: (String) -> Unit
) {
    val arDigits = settings.useArabicIndicDigits
    val stats = prediction.stats
    val sortedDesc = remember(cycles) { cycles.sortedByDescending { it.startDate } }

    var showAddStartPicker by remember { mutableStateOf(false) }
    var pendingNewStart by remember { mutableStateOf<LocalDate?>(null) }
    var showAddEndPicker by remember { mutableStateOf(false) }

    var cycleToEditStart by remember { mutableStateOf<PeriodCycle?>(null) }
    var cycleToEditEnd by remember { mutableStateOf<PeriodCycle?>(null) }
    var cycleToDelete by remember { mutableStateOf<PeriodCycle?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DawratiColors.Background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "السجل والإحصائيات",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DawratiColors.TextPrimary
                )
                Button(
                    onClick = { showAddStartPicker = true },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DawratiColors.RosePrimary)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة دورة")
                }
            }
        }

        // Regularity card
        item {
            val (bg, fg) = when (stats.regularity) {
                RegularityStatus.VERY_REGULAR, RegularityStatus.REGULAR -> DawratiColors.SuccessSoft to DawratiColors.Success
                RegularityStatus.SLIGHTLY_IRREGULAR -> DawratiColors.WarningSoft to DawratiColors.Warning
                RegularityStatus.IRREGULAR -> DawratiColors.RoseSoft to DawratiColors.Danger
                RegularityStatus.NEED_DATA -> DawratiColors.PlumSoft to DawratiColors.PlumLuteal
            }
            DawratiCard(containerColor = bg, borderColor = fg.copy(alpha = 0.25f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(fg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (stats.regularity == RegularityStatus.VERY_REGULAR || stats.regularity == RegularityStatus.REGULAR) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.TrendingUp
                            },
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "انتظام الدورة: ${stats.regularity.labelAr}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = fg
                        )
                        Text(
                            text = stats.regularity.descriptionAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DawratiColors.TextPrimary
                        )
                    }
                }
            }
        }

        // KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        title = "متوسط طول الدورة",
                        value = ArabicFormat.formatDayCount(stats.averageCycleLength, arDigits),
                        color = DawratiColors.RosePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "متوسط مدة الحيض",
                        value = ArabicFormat.formatDayCount(stats.averagePeriodLength, arDigits),
                        color = DawratiColors.RoseDeep,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        title = "أقصر دورة",
                        value = stats.shortestCycleLength?.let { ArabicFormat.formatDayCount(it, arDigits) } ?: "—",
                        color = DawratiColors.TealFertile,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "أطول دورة",
                        value = stats.longestCycleLength?.let { ArabicFormat.formatDayCount(it, arDigits) } ?: "—",
                        color = DawratiColors.PlumLuteal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Cycle Length Chart
        if (stats.cycleLengthsHistory.isNotEmpty()) {
            item {
                DawratiCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "رسم طول الدورات السابقة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DawratiColors.TextPrimary
                        )
                        CycleLengthsBarChart(
                            history = stats.cycleLengthsHistory,
                            average = stats.averageCycleLength,
                            useArabicIndicDigits = arDigits
                        )
                    }
                }
            }
        }

        // Most Frequent Symptoms
        if (stats.topSymptoms.isNotEmpty()) {
            item {
                val maxCount = stats.topSymptoms.first().second.coerceAtLeast(1)
                DawratiCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "أكثر الأعراض تكراراً",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DawratiColors.TextPrimary
                        )
                        stats.topSymptoms.forEach { (symptom, count) ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${symptom.emoji} ${symptom.labelAr}", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = "${ArabicFormat.formatInt(count, arDigits)} مرة",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DawratiColors.RoseDeep
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { count.toFloat() / maxCount.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = DawratiColors.RosePrimary,
                                    trackColor = DawratiColors.RoseSoft
                                )
                            }
                        }
                    }
                }
            }
        }

        // History Section Header
        item {
            SectionHeader(
                title = "سجل الدورات (${ArabicFormat.formatInt(sortedDesc.size, arDigits)})",
                subtitle = "يمكنك تعديل أو حذف أي دورة بالضغط على الأيقونات"
            )
        }

        if (sortedDesc.isEmpty()) {
            item {
                DawratiCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = DawratiColors.RosePrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "لا توجد دورات مسجلة بعد",
                            style = MaterialTheme.typography.titleMedium,
                            color = DawratiColors.TextPrimary
                        )
                        Text(
                            text = "سجلي دورتك الحالية من الرئيسية أو اضغطي «إضافة دورة» لإدخال تواريخ سابقة.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DawratiColors.TextSecondary
                        )
                    }
                }
            }
        } else {
            itemsIndexed(sortedDesc, key = { _, c -> c.id }) { index, cycle ->
                // Calculate distance to the chronologically next cycle (index - 1 in desc list)
                val nextCycle = if (index > 0) sortedDesc[index - 1] else null
                val cycleLen = nextCycle?.let {
                    ChronoUnit.DAYS.between(cycle.startDate, it.startDate).toInt()
                }

                DawratiCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DawratiColors.RoseSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = DawratiColors.RosePrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ArabicFormat.formatDateWithYear(cycle.startDate, arDigits),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DawratiColors.TextPrimary
                            )
                            val endInfo = if (cycle.endDate != null) {
                                "حتى ${ArabicFormat.formatDayMonth(cycle.endDate, arDigits)} (${ArabicFormat.formatDayCount(cycle.durationDays(), arDigits)})"
                            } else {
                                "مستمرة الآن (اليوم ${ArabicFormat.formatInt(cycle.durationDays(), arDigits)})"
                            }
                            Text(
                                text = endInfo,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DawratiColors.TextSecondary
                            )
                            if (cycleLen != null) {
                                Text(
                                    text = "طول الدورة: ${ArabicFormat.formatDayCount(cycleLen, arDigits)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DawratiColors.TealFertile
                                )
                            }
                        }
                        IconButton(onClick = { cycleToEditStart = cycle }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "تعديل", tint = DawratiColors.TextSecondary)
                        }
                        IconButton(onClick = { cycleToDelete = cycle }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = DawratiColors.Danger)
                        }
                    }
                }
            }
        }

        // Helpful Arabic Wellness Guide
        item {
            Spacer(modifier = Modifier.height(6.dp))
            DawratiCard(containerColor = DawratiColors.PlumSoft, borderColor = Color(0xFFDFD2EE)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = DawratiColors.PlumLuteal)
                        Text(
                            text = "معلومات طبية سريعة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DawratiColors.PlumLuteal
                        )
                    }
                    Text(
                        text = "• طول الدورة الطبيعي يتراوح بين 21 و35 يوماً، ومدة الحيض المعتادة بين 3 و7 أيام.\n" +
                            "• يحدث التبويض غالباً قبل بداية الدورة القادمة بحوالي 14 يوماً.\n" +
                            "• استشيري الطبيبة لو لاحظتِ تغيراً كبيراً مفاجئاً، أو ألم شديد جداً، أو نزيف غير معتاد.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DawratiColors.TextPrimary
                    )
                }
            }
        }
    }

    // Add Cycle Dialogs
    if (showAddStartPicker) {
        ArabicDatePickerDialog(
            initialDate = LocalDate.now().minusDays(28),
            title = "تاريخ بداية الدورة السابقة",
            onDismiss = { showAddStartPicker = false },
            onConfirm = { picked ->
                pendingNewStart = picked
                showAddStartPicker = false
                showAddEndPicker = true
            }
        )
    }

    if (showAddEndPicker && pendingNewStart != null) {
        val start = pendingNewStart!!
        ArabicDatePickerDialog(
            initialDate = start.plusDays((stats.averagePeriodLength - 1).coerceAtLeast(1).toLong()),
            title = "تاريخ انتهاء هذه الدورة",
            onDismiss = {
                onAddCycle(start, null)
                pendingNewStart = null
                showAddEndPicker = false
            },
            onConfirm = { pickedEnd ->
                val validEnd = if (pickedEnd.isBefore(start)) start else pickedEnd
                onAddCycle(start, validEnd)
                pendingNewStart = null
                showAddEndPicker = false
            }
        )
    }

    // Edit Cycle Start / End
    cycleToEditStart?.let { target ->
        ArabicDatePickerDialog(
            initialDate = target.startDate,
            title = "تعديل تاريخ بداية الدورة",
            onDismiss = { cycleToEditStart = null },
            onConfirm = { newStart ->
                val updatedEnd = if (target.endDate != null && target.endDate.isBefore(newStart)) {
                    newStart
                } else {
                    target.endDate
                }
                val updated = target.copy(startDate = newStart, endDate = updatedEnd)
                cycleToEditStart = null
                cycleToEditEnd = updated
            }
        )
    }

    cycleToEditEnd?.let { target ->
        ArabicDatePickerDialog(
            initialDate = target.endDate ?: target.startDate.plusDays((stats.averagePeriodLength - 1).toLong()),
            title = "تعديل تاريخ انتهاء الدورة",
            onDismiss = {
                onUpdateCycle(target)
                cycleToEditEnd = null
            },
            onConfirm = { newEnd ->
                val validEnd = if (newEnd.isBefore(target.startDate)) target.startDate else newEnd
                onUpdateCycle(target.copy(endDate = validEnd))
                cycleToEditEnd = null
            }
        )
    }

    // Confirm Delete
    cycleToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { cycleToDelete = null },
            title = { Text("حذف الدورة؟") },
            text = {
                Text("هل أنتِ متأكدة من حذف دورة ${ArabicFormat.formatDateWithYear(target.startDate, arDigits)}؟ سيتم إعادة حساب التوقعات تلقائياً.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCycle(target.id)
                        cycleToDelete = null
                    }
                ) {
                    Text("حذف", color = DawratiColors.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { cycleToDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun StatKpiCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    DawratiCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = DawratiColors.TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = color
            )
        }
    }
}
