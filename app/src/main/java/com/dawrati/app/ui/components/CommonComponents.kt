package com.dawrati.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.ui.theme.DawratiColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun DawratiCard(
    modifier: Modifier = Modifier,
    containerColor: Color = DawratiColors.Surface,
    borderColor: Color = DawratiColors.Border,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DawratiColors.TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DawratiColors.TextSecondary
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun CycleLengthsBarChart(
    history: List<Pair<LocalDate, Int>>,
    average: Int,
    useArabicIndicDigits: Boolean,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) return
    val maxVal = (history.maxOf { it.second }.coerceAtLeast(average) + 4).toFloat()
    val minVal = 10f
    val range = (maxVal - minVal).coerceAtLeast(10f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(horizontal = 4.dp)
        ) {
            val chartHeight = size.height - 14.dp.toPx()
            val barCount = history.size
            val slotWidth = size.width / barCount
            val barWidth = (slotWidth * 0.52f).coerceIn(14.dp.toPx(), 36.dp.toPx())

            // Average dashed line
            val avgNorm = ((average - minVal) / range).coerceIn(0.05f, 0.95f)
            val avgY = chartHeight * (1f - avgNorm)
            drawLine(
                color = DawratiColors.TealFertile.copy(alpha = 0.65f),
                start = Offset(0f, avgY),
                end = Offset(size.width, avgY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
            )

            history.forEachIndexed { index, (_, length) ->
                val norm = ((length - minVal) / range).coerceIn(0.12f, 1f)
                val barHeight = chartHeight * norm
                val left = index * slotWidth + (slotWidth - barWidth) / 2f
                val top = chartHeight - barHeight
                val isClose = kotlin.math.abs(length - average) <= 2
                drawRoundRect(
                    color = if (isClose) DawratiColors.RosePrimary else DawratiColors.PlumLuteal,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            history.forEach { (startDate, len) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = ArabicFormat.formatInt(len, useArabicIndicDigits),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = DawratiColors.TextPrimary
                    )
                    Text(
                        text = ArabicFormat.monthName(startDate.monthValue).take(5),
                        style = MaterialTheme.typography.labelMedium,
                        color = DawratiColors.TextMuted,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(16.dp)
                    .height(3.dp)
                    .background(DawratiColors.TealFertile, RoundedCornerShape(2.dp))
            )
            Text(
                text = "الخط المتقطع يوضح متوسطك (${ArabicFormat.formatDayCount(average, useArabicIndicDigits)})",
                style = MaterialTheme.typography.labelMedium,
                color = DawratiColors.TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArabicDatePickerDialog(
    initialDate: LocalDate,
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val initialMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        val picked = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onConfirm(picked)
                    } else {
                        onConfirm(initialDate)
                    }
                }
            ) {
                Text("تأكيد", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    ) {
        DatePicker(
            state = state,
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
            }
        )
    }
}
