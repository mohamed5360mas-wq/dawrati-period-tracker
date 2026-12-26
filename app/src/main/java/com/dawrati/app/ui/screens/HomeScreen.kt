package com.dawrati.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.model.CyclePhase
import com.dawrati.app.model.CyclePrediction
import com.dawrati.app.model.DailyLog
import com.dawrati.app.model.FlowLevel
import com.dawrati.app.model.Mood
import com.dawrati.app.model.Symptom
import com.dawrati.app.model.TrackingMode
import com.dawrati.app.ui.components.ArabicDatePickerDialog
import com.dawrati.app.ui.components.CycleProgressRing
import com.dawrati.app.ui.components.DawratiCard
import com.dawrati.app.ui.components.SectionHeader
import com.dawrati.app.ui.theme.DawratiColors
import java.time.LocalDate

@Composable
fun HomeScreen(
    prediction: CyclePrediction,
    settings: AppSettings,
    todayLog: DailyLog,
    onStartPeriod: (LocalDate) -> Unit,
    onEndPeriod: (LocalDate) -> Unit,
    onUpdateTodayLog: (DailyLog) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenStats: () -> Unit
) {
    val today = LocalDate.now()
    val arDigits = settings.useArabicIndicDigits
    val activePeriod = prediction.activePeriod

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DawratiColors.Background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header greeting + today's Arabic date + mode pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "دورتي",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DawratiColors.RoseDeep
                    )
                    Text(
                        text = ArabicFormat.formatFullDate(today, arDigits),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DawratiColors.TextSecondary
                    )
                }
                Surface(
                    color = if (settings.trackingMode == TrackingMode.TRYING_TO_CONCEIVE) {
                        DawratiColors.TealSoft
                    } else {
                        DawratiColors.RoseSoft
                    },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (settings.trackingMode == TrackingMode.TRYING_TO_CONCEIVE) {
                                Icons.Rounded.Favorite
                            } else {
                                Icons.Rounded.Spa
                            },
                            contentDescription = null,
                            tint = if (settings.trackingMode == TrackingMode.TRYING_TO_CONCEIVE) {
                                DawratiColors.TealFertile
                            } else {
                                DawratiColors.RosePrimary
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (settings.trackingMode == TrackingMode.TRYING_TO_CONCEIVE) {
                                "التخطيط للحمل"
                            } else {
                                "تتبع الدورة"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (settings.trackingMode == TrackingMode.TRYING_TO_CONCEIVE) {
                                DawratiColors.TealFertile
                            } else {
                                DawratiColors.RoseDeep
                            }
                        )
                    }
                }
            }
        }

        // Hero ring card with 1-tap start/end button
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                border = BorderStroke(1.dp, DawratiColors.RoseBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFFFF4F7),
                                    Color.White
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CycleProgressRing(
                            prediction = prediction,
                            useArabicIndicDigits = arDigits,
                            ringSize = 232.dp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Small legend dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(color = DawratiColors.RosePrimary, label = "الدورة")
                            LegendDot(color = DawratiColors.TealBright, label = "الخصوبة")
                            LegendDot(color = DawratiColors.OvulationGold, label = "التبويض")
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Main 1-TAP Action Button!
                        if (activePeriod == null) {
                            Button(
                                onClick = { onStartPeriod(today) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DawratiColors.RosePrimary,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "بدأت الدورة اليوم",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                )
                            }
                            TextButton(onClick = { showStartDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.EditCalendar,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = DawratiColors.RoseDeep
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "بدأت في يوم آخر؟ اختاري التاريخ",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DawratiColors.RoseDeep
                                )
                            }
                        } else {
                            Button(
                                onClick = { onEndPeriod(today) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DawratiColors.RoseDeep,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "انتهت الدورة اليوم",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    )
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "بدأت ${ArabicFormat.formatDayMonth(activePeriod.startDate, arDigits)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DawratiColors.TextSecondary
                                )
                                Text("•", color = DawratiColors.TextMuted)
                                TextButton(onClick = { showEndDatePicker = true }) {
                                    Text(
                                        text = "تحديد يوم انتهاء آخر",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DawratiColors.RoseDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Predictions section (Next Period + Explicit Ovulation Weekdays Card!)
        if (prediction.hasData) {
            // Next period target card
            item {
                val nextDate = prediction.nextPeriodDate!!
                val rangeStart = prediction.nextPeriodRangeStart!!
                val rangeEnd = prediction.nextPeriodRangeEnd!!

                DawratiCard(
                    containerColor = DawratiColors.RoseSoft,
                    borderColor = DawratiColors.RoseBorder,
                    onClick = onOpenCalendar
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DawratiColors.RosePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الدورة القادمة المتوقعة",
                                style = MaterialTheme.typography.labelLarge,
                                color = DawratiColors.RoseDeep
                            )
                            Text(
                                text = ArabicFormat.formatFullDate(nextDate, arDigits),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = DawratiColors.TextPrimary
                            )
                            Text(
                                text = "النطاق المستهدف: ${ArabicFormat.formatInt(rangeStart.dayOfMonth, arDigits)} - ${ArabicFormat.formatDayMonth(rangeEnd, arDigits)}  •  متوسطك ${ArabicFormat.formatDayCount(prediction.effectiveCycleLength, arDigits)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DawratiColors.TextSecondary
                            )
                        }
                    }
                }
            }

            // Explicit Ovulation Weekdays Highlight Card (Directly fulfills user request!)
            item {
                val peakDays = prediction.peakOvulationDays
                val ovDay = prediction.ovulationDay
                val fertileStart = prediction.fertileStart
                val fertileEnd = prediction.fertileEnd
                val daysUntilOv = prediction.daysUntilOvulation ?: 0

                DawratiCard(
                    containerColor = DawratiColors.TealSoft,
                    borderColor = Color(0xFFBFE7E1),
                    onClick = onOpenCalendar
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DawratiColors.TealFertile),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "أيام التبويض الذهبية",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DawratiColors.TealFertile
                                    )
                                    val statusText = when {
                                        daysUntilOv == 0 -> "اليوم هو ذروة التبويض المتوقع!"
                                        daysUntilOv == 1 -> "أنتِ في أيام التبويض — الذروة غداً ✨"
                                        daysUntilOv == 2 -> "أنتِ في أيام التبويض الذهبية ✨"
                                        daysUntilOv == -1 -> "ضمن نهاية نافذة الخصوبة العالية"
                                        daysUntilOv > 2 -> "بعد ${ArabicFormat.formatDayCount(daysUntilOv, arDigits)}"
                                        else -> "في الدورة القادمة"
                                    }
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DawratiColors.TextSecondary
                                    )
                                }
                            }
                            if (settings.notificationsEnabled && settings.notifyOvulationDays) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = "التنبيه مفعل",
                                    tint = DawratiColors.TealFertile,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Three prominent day pills (e.g., الثلاثاء | الأربعاء | الخميس)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            peakDays.forEach { d ->
                                val isPeak = d == ovDay
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isPeak) DawratiColors.OvulationGold else Color.White,
                                    border = if (isPeak) null else BorderStroke(1.dp, Color(0xFFAADED6))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = ArabicFormat.weekdayName(d.dayOfWeek),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (isPeak) Color.White else DawratiColors.TealFertile,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = ArabicFormat.formatDayMonth(d, arDigits),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isPeak) Color.White.copy(alpha = 0.92f) else DawratiColors.TextSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        if (isPeak) {
                                            Text(
                                                text = "الذروة ★",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (fertileStart != null && fertileEnd != null) {
                            val peakNames = ArabicFormat.joinArabicList(
                                peakDays.map { ArabicFormat.weekdayName(it.dayOfWeek) }
                            )
                            Text(
                                text = "أيام $peakNames هي أعلى أيام التبويض. نافذة الخصوبة الكاملة: ${ArabicFormat.formatDayMonth(fertileStart, arDigits)} – ${ArabicFormat.formatDayMonth(fertileEnd, arDigits)}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DawratiColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // Late period gentle notice if delayed >= 5 days
            if (prediction.isLate && prediction.daysLate >= 5) {
                item {
                    DawratiCard(
                        containerColor = DawratiColors.WarningSoft,
                        borderColor = Color(0xFFF3D5A5)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "تأخرت الدورة ${ArabicFormat.formatDayCount(prediction.daysLate, arDigits)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DawratiColors.Warning
                            )
                            Text(
                                text = "التأخير البسيط طبيعي أحياناً بسبب التوتر أو النوم أو السفر. لو تأخرت أكثر من أسبوع، يمكنك إجراء اختبار حمل منزلي أو استشارة الطبيبة للاطمئنان.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DawratiColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Current Phase & Tips Card
        item {
            val phase = prediction.currentPhase
            DawratiCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = phase.labelAr,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DawratiColors.TextPrimary
                        )
                        if (prediction.hasData) {
                            Surface(
                                color = when (phase) {
                                    CyclePhase.OVULATION -> DawratiColors.OvulationGoldSoft
                                    CyclePhase.FERTILE -> DawratiColors.TealSoft
                                    else -> DawratiColors.SurfaceAlt
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "فرصة الحمل: ${phase.pregnancyChanceAr}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = when (phase) {
                                        CyclePhase.OVULATION -> DawratiColors.OvulationGold
                                        CyclePhase.FERTILE -> DawratiColors.TealFertile
                                        else -> DawratiColors.TextSecondary
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = phase.summaryAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DawratiColors.TextSecondary
                    )
                    Surface(
                        color = DawratiColors.SurfaceAlt,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "💡 نصيحة اليوم: ${phase.tipAr}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DawratiColors.TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Quick Today Log Card (Flow, Mood, Symptoms, Water!)
        item {
            SectionHeader(
                title = "تسجيل سريع لليوم",
                subtitle = "اختاري ما تشعرين به لحفظه في سجلّك"
            )
            DawratiCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Flow quick selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "شدة التدفق",
                            style = MaterialTheme.typography.labelLarge,
                            color = DawratiColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FlowLevel.entries.forEach { level ->
                                val selected = todayLog.flow == level
                                FilterChip(
                                    selected = selected,
                                    onClick = { onUpdateTodayLog(todayLog.copy(flow = level)) },
                                    label = { Text(level.labelAr) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DawratiColors.RosePrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // Mood quick selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "المزاج",
                            style = MaterialTheme.typography.labelLarge,
                            color = DawratiColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Mood.entries.forEach { mood ->
                                val selected = mood in todayLog.moods
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val next = if (selected) todayLog.moods - mood else todayLog.moods + mood
                                        onUpdateTodayLog(todayLog.copy(moods = next))
                                    },
                                    label = { Text("${mood.emoji} ${mood.labelAr}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DawratiColors.PlumSoft,
                                        selectedLabelColor = DawratiColors.PlumLuteal
                                    )
                                )
                            }
                        }
                    }

                    // Quick top symptoms
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "الأعراض",
                            style = MaterialTheme.typography.labelLarge,
                            color = DawratiColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Symptom.entries.forEach { symptom ->
                                val selected = symptom in todayLog.symptoms
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val next = if (selected) todayLog.symptoms - symptom else todayLog.symptoms + symptom
                                        onUpdateTodayLog(todayLog.copy(symptoms = next))
                                    },
                                    label = { Text("${symptom.emoji} ${symptom.labelAr}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DawratiColors.RoseSoft,
                                        selectedLabelColor = DawratiColors.RoseDeep
                                    )
                                )
                            }
                        }
                    }

                    // Water intake counter
                    Surface(
                        color = DawratiColors.WaterBlueSoft,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("💧", fontSize = 20.sp)
                                Column {
                                    Text(
                                        text = "شرب الماء اليوم",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DawratiColors.WaterBlue
                                    )
                                    Text(
                                        text = "${ArabicFormat.formatInt(todayLog.waterGlasses, arDigits)} / ${ArabicFormat.formatInt(8, arDigits)} أكواب",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DawratiColors.TextSecondary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (todayLog.waterGlasses > 0) {
                                            onUpdateTodayLog(todayLog.copy(waterGlasses = todayLog.waterGlasses - 1))
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "نقص كوب", tint = DawratiColors.WaterBlue)
                                }
                                IconButton(
                                    onClick = {
                                        if (todayLog.waterGlasses < 20) {
                                            onUpdateTodayLog(todayLog.copy(waterGlasses = todayLog.waterGlasses + 1))
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "إضافة كوب", tint = DawratiColors.WaterBlue)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick glance mini stats footer card
        if (prediction.hasData) {
            item {
                DawratiCard(onClick = onOpenStats) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                text = ArabicFormat.formatInt(prediction.effectiveCycleLength, arDigits),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = DawratiColors.RosePrimary
                            )
                            Text("متوسط الدورة", style = MaterialTheme.typography.labelMedium, color = DawratiColors.TextSecondary)
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(34.dp)
                                .background(DawratiColors.Border)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                text = ArabicFormat.formatInt(prediction.effectivePeriodLength, arDigits),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = DawratiColors.RoseDeep
                            )
                            Text("أيام الحيض", style = MaterialTheme.typography.labelMedium, color = DawratiColors.TextSecondary)
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(34.dp)
                                .background(DawratiColors.Border)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                text = ArabicFormat.formatInt(prediction.stats.totalCycles, arDigits),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = DawratiColors.TealFertile
                            )
                            Text("دورات مسجلة", style = MaterialTheme.typography.labelMedium, color = DawratiColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showStartDatePicker) {
        ArabicDatePickerDialog(
            initialDate = today,
            title = "اختاري تاريخ بداية الدورة",
            onDismiss = { showStartDatePicker = false },
            onConfirm = { picked ->
                showStartDatePicker = false
                onStartPeriod(picked)
            }
        )
    }

    if (showEndDatePicker && activePeriod != null) {
        ArabicDatePickerDialog(
            initialDate = today,
            title = "اختاري تاريخ انتهاء الدورة",
            onDismiss = { showEndDatePicker = false },
            onConfirm = { picked ->
                showEndDatePicker = false
                onEndPeriod(if (picked.isBefore(activePeriod.startDate)) activePeriod.startDate else picked)
            }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = DawratiColors.TextSecondary
        )
    }
}
