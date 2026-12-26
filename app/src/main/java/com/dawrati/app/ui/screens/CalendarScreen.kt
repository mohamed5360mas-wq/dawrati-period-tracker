package com.dawrati.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawrati.app.data.CycleCalculator
import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.model.CyclePrediction
import com.dawrati.app.model.DailyLog
import com.dawrati.app.model.DayVisualStatus
import com.dawrati.app.model.FlowLevel
import com.dawrati.app.model.Mood
import com.dawrati.app.model.PeriodCycle
import com.dawrati.app.model.Symptom
import com.dawrati.app.ui.components.DawratiCard
import com.dawrati.app.ui.theme.DawratiColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    cycles: List<PeriodCycle>,
    logs: Map<LocalDate, DailyLog>,
    prediction: CyclePrediction,
    settings: AppSettings,
    onStartPeriodOnDate: (LocalDate) -> Unit,
    onEndPeriodOnDate: (LocalDate) -> Unit,
    onSaveDailyLog: (DailyLog) -> Unit
) {
    val today = LocalDate.now()
    val arDigits = settings.useArabicIndicDigits
    var displayedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }

    val orderedWeekdays = remember(settings.firstDayOfWeek) {
        val startIdx = settings.firstDayOfWeek.value // 1=Mon..7=Sun
        (0..6).map { offset ->
            val dayVal = ((startIdx - 1 + offset) % 7) + 1
            DayOfWeek.of(dayVal)
        }
    }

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
                    text = "التقويم",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DawratiColors.TextPrimary
                )
                TextButton(onClick = { displayedMonth = YearMonth.from(today) }) {
                    Text("العودة لليوم", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Calendar Card
        item {
            DawratiCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Month navigation header (RTL aware)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = { displayedMonth = displayedMonth.minusMonths(1) }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "الشهر السابق")
                        }
                        Text(
                            text = ArabicFormat.formatMonthYear(displayedMonth.year, displayedMonth.monthValue, arDigits),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = DawratiColors.TextPrimary
                        )
                        IconButton(onClick = { displayedMonth = displayedMonth.plusMonths(1) }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "الشهر التالي")
                        }
                    }

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        orderedWeekdays.forEach { dow ->
                            Text(
                                text = ArabicFormat.weekdayShort(dow),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = DawratiColors.TextSecondary,
                                maxLines = 1
                            )
                        }
                    }

                    // Month days grid
                    val firstOfMonth = displayedMonth.atDay(1)
                    val firstColIndex = orderedWeekdays.indexOf(firstOfMonth.dayOfWeek).coerceAtLeast(0)
                    val totalDays = displayedMonth.lengthOfMonth()
                    val totalCells = ((firstColIndex + totalDays + 6) / 7) * 7

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (rowStart in 0 until totalCells step 7) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                for (col in 0 until 7) {
                                    val cellIndex = rowStart + col
                                    val dayNumber = cellIndex - firstColIndex + 1
                                    if (dayNumber in 1..totalDays) {
                                        val date = displayedMonth.atDay(dayNumber)
                                        val status = CycleCalculator.getDayStatus(date, cycles, prediction, today)
                                        val hasLog = logs[date]?.hasAnyContent == true
                                        CalendarDayCell(
                                            dayNumber = dayNumber,
                                            status = status,
                                            isToday = date == today,
                                            hasLog = hasLog,
                                            useArabicIndicDigits = arDigits,
                                            modifier = Modifier.weight(1f),
                                            onClick = { selectedDate = date }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Legend card
        item {
            DawratiCard(containerColor = DawratiColors.Surface) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "دليل الألوان",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DawratiColors.TextPrimary
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        CalendarLegendItem(DawratiColors.RosePrimary, "دورة مسجلة", modifier = Modifier.weight(1f))
                        CalendarLegendItem(DawratiColors.RoseContainer, "دورة متوقعة", modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        CalendarLegendItem(DawratiColors.TealSoft, "أيام خصوبة", border = DawratiColors.TealBright, modifier = Modifier.weight(1f))
                        CalendarLegendItem(DawratiColors.OvulationGold, "ذروة التبويض ★", modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Upcoming predicted months list
        if (prediction.hasData && prediction.futureWindows.isNotEmpty()) {
            item {
                DawratiCard(containerColor = DawratiColors.TealSoft, borderColor = Color(0xFFBFE7E1)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "التوقعات القادمة (3 أشهر)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DawratiColors.TealFertile
                        )
                        prediction.futureWindows.take(3).forEachIndexed { idx, w ->
                            val peakNames = ArabicFormat.joinArabicList(
                                w.peakOvulationDays.map { ArabicFormat.weekdayName(it.dayOfWeek) }
                            )
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "الدورة القادمة ${if (idx == 0) "" else "(+${ArabicFormat.formatInt(idx + 1, arDigits)})"}: ${ArabicFormat.formatFullDate(w.cycleStart, arDigits)}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = DawratiColors.RoseDeep
                                    )
                                    Text(
                                        text = "أيام التبويض الذهبية: $peakNames • الذروة ${ArabicFormat.formatDayMonth(w.ovulationDay, arDigits)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DawratiColors.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDate?.let { date ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedDate = null },
            sheetState = sheetState,
            containerColor = DawratiColors.Background
        ) {
            DayDetailSheetContent(
                date = date,
                cycles = cycles,
                prediction = prediction,
                initialLog = logs[date] ?: DailyLog(date = date),
                useArabicIndicDigits = arDigits,
                onStartPeriod = {
                    onStartPeriodOnDate(date)
                    selectedDate = null
                },
                onEndPeriod = {
                    onEndPeriodOnDate(date)
                    selectedDate = null
                },
                onSaveLog = { updated ->
                    onSaveDailyLog(updated)
                    selectedDate = null
                }
            )
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    status: DayVisualStatus,
    isToday: Boolean,
    hasLog: Boolean,
    useArabicIndicDigits: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = when (status) {
        DayVisualStatus.RECORDED_PERIOD -> DawratiColors.RosePrimary
        DayVisualStatus.PREDICTED_PERIOD -> DawratiColors.RoseContainer
        DayVisualStatus.OVULATION_PEAK -> DawratiColors.OvulationGold
        DayVisualStatus.PEAK_WINDOW_DAY -> DawratiColors.TealBright.copy(alpha = 0.28f)
        DayVisualStatus.FERTILE -> DawratiColors.TealSoft
        DayVisualStatus.NONE -> Color.Transparent
    }

    val textColor = when (status) {
        DayVisualStatus.RECORDED_PERIOD -> Color.White
        DayVisualStatus.OVULATION_PEAK -> Color.White
        DayVisualStatus.PREDICTED_PERIOD -> DawratiColors.RoseDeep
        DayVisualStatus.PEAK_WINDOW_DAY -> DawratiColors.TealFertile
        DayVisualStatus.FERTILE -> DawratiColors.TealFertile
        DayVisualStatus.NONE -> DawratiColors.TextPrimary
    }

    val shape = CircleShape
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(bgColor)
            .then(
                if (isToday) {
                    Modifier.border(2.dp, DawratiColors.TextPrimary, shape)
                } else if (status == DayVisualStatus.PREDICTED_PERIOD) {
                    Modifier.border(1.dp, DawratiColors.RosePrimary.copy(alpha = 0.55f), shape)
                } else if (status == DayVisualStatus.PEAK_WINDOW_DAY) {
                    Modifier.border(1.dp, DawratiColors.TealFertile.copy(alpha = 0.5f), shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = ArabicFormat.formatInt(dayNumber, useArabicIndicDigits),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isToday || status != DayVisualStatus.NONE) FontWeight.Bold else FontWeight.Medium
                ),
                color = textColor
            )
            if (status == DayVisualStatus.OVULATION_PEAK) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(9.dp)
                )
            } else if (hasLog) {
                Box(
                    modifier = Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(
                            if (status == DayVisualStatus.RECORDED_PERIOD) Color.White else DawratiColors.PlumLuteal
                        )
                )
            }
        }
    }
}

@Composable
private fun CalendarLegendItem(
    color: Color,
    label: String,
    border: Color? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
                .then(if (border != null) Modifier.border(1.dp, border, CircleShape) else Modifier)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = DawratiColors.TextSecondary
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayDetailSheetContent(
    date: LocalDate,
    cycles: List<PeriodCycle>,
    prediction: CyclePrediction,
    initialLog: DailyLog,
    useArabicIndicDigits: Boolean,
    onStartPeriod: () -> Unit,
    onEndPeriod: () -> Unit,
    onSaveLog: (DailyLog) -> Unit
) {
    var flow by remember(date) { mutableStateOf(initialLog.flow) }
    var symptoms by remember(date) { mutableStateOf(initialLog.symptoms) }
    var moods by remember(date) { mutableStateOf(initialLog.moods) }
    var water by remember(date) { mutableIntStateOf(initialLog.waterGlasses) }
    var tempText by remember(date) { mutableStateOf(initialLog.temperatureC?.toString() ?: "") }
    var weightText by remember(date) { mutableStateOf(initialLog.weightKg?.toString() ?: "") }
    var note by remember(date) { mutableStateOf(initialLog.note) }

    val status = CycleCalculator.getDayStatus(date, cycles, prediction)
    val cycleDay = CycleCalculator.getCycleDayForDate(date, cycles, prediction)
    val activePeriod = prediction.activePeriod

    val statusLabel = when (status) {
        DayVisualStatus.RECORDED_PERIOD -> "يوم دورة مسجل"
        DayVisualStatus.PREDICTED_PERIOD -> "يوم دورة متوقع"
        DayVisualStatus.OVULATION_PEAK -> "ذروة التبويض المتوقعة ★"
        DayVisualStatus.PEAK_WINDOW_DAY -> "من أيام التبويض الذهبية"
        DayVisualStatus.FERTILE -> "ضمن فترة الخصوبة العالية"
        DayVisualStatus.NONE -> "يوم عادي"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                text = ArabicFormat.formatFullDate(date, useArabicIndicDigits),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = DawratiColors.TextPrimary
            )
            Text(
                text = buildString {
                    append(statusLabel)
                    if (cycleDay != null) {
                        append("  •  اليوم ${ArabicFormat.formatInt(cycleDay, useArabicIndicDigits)} من الدورة")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = DawratiColors.TextSecondary
            )
        }

        // Quick start / end actions for this date
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onStartPeriod,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DawratiColors.RosePrimary)
            ) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("بدأت هنا", fontSize = 13.sp)
            }
            if (activePeriod != null && !date.isBefore(activePeriod.startDate)) {
                OutlinedButton(
                    onClick = onEndPeriod,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DawratiColors.RoseDeep)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp), tint = DawratiColors.RoseDeep)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("انتهت هنا", color = DawratiColors.RoseDeep, fontSize = 13.sp)
                }
            }
        }

        // Flow selector
        Text("شدة التدفق", style = MaterialTheme.typography.titleMedium, color = DawratiColors.TextPrimary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowLevel.entries.forEach { level ->
                val selected = flow == level
                FilterChip(
                    selected = selected,
                    onClick = { flow = level },
                    label = { Text(level.labelAr) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DawratiColors.RosePrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // Symptoms selector
        Text("الأعراض", style = MaterialTheme.typography.titleMedium, color = DawratiColors.TextPrimary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Symptom.entries.forEach { sym ->
                val selected = sym in symptoms
                FilterChip(
                    selected = selected,
                    onClick = { symptoms = if (selected) symptoms - sym else symptoms + sym },
                    label = { Text("${sym.emoji} ${sym.labelAr}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DawratiColors.RoseSoft,
                        selectedLabelColor = DawratiColors.RoseDeep
                    )
                )
            }
        }

        // Mood selector
        Text("المزاج", style = MaterialTheme.typography.titleMedium, color = DawratiColors.TextPrimary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Mood.entries.forEach { mood ->
                val selected = mood in moods
                FilterChip(
                    selected = selected,
                    onClick = { moods = if (selected) moods - mood else moods + mood },
                    label = { Text("${mood.emoji} ${mood.labelAr}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DawratiColors.PlumSoft,
                        selectedLabelColor = DawratiColors.PlumLuteal
                    )
                )
            }
        }

        // Water counter
        Surface(
            color = DawratiColors.WaterBlueSoft,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "💧 الماء: ${ArabicFormat.formatInt(water, useArabicIndicDigits)} أكواب",
                    style = MaterialTheme.typography.labelLarge,
                    color = DawratiColors.WaterBlue
                )
                Row {
                    IconButton(onClick = { if (water > 0) water-- }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "نقص", tint = DawratiColors.WaterBlue)
                    }
                    IconButton(onClick = { if (water < 20) water++ }) {
                        Icon(Icons.Rounded.Add, contentDescription = "زيادة", tint = DawratiColors.WaterBlue)
                    }
                }
            }
        }

        // Optional BBT temp & weight
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = tempText,
                onValueChange = { tempText = it },
                label = { Text("الحرارة °C") },
                placeholder = { Text("36.6") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("الوزن كجم") },
                placeholder = { Text("60") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("ملاحظات اليوم") },
            placeholder = { Text("أي تفاصيل تهمك تذكرها لاحقاً...") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onSaveLog(
                    DailyLog(
                        date = date,
                        flow = flow,
                        symptoms = symptoms,
                        moods = moods,
                        waterGlasses = water,
                        temperatureC = tempText.trim().replace(',', '.').toDoubleOrNull(),
                        weightKg = weightText.trim().replace(',', '.').toDoubleOrNull(),
                        note = note.trim()
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DawratiColors.RosePrimary)
        ) {
            Text("حفظ تسجيل اليوم", fontWeight = FontWeight.Bold)
        }
    }
}
