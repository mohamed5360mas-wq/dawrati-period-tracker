package com.dawrati.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.model.CyclePhase
import com.dawrati.app.model.CyclePrediction
import com.dawrati.app.ui.theme.DawratiColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CycleProgressRing(
    prediction: CyclePrediction,
    useArabicIndicDigits: Boolean,
    modifier: Modifier = Modifier,
    ringSize: Dp = 250.dp
) {
    val cycleLen = prediction.effectiveCycleLength.coerceAtLeast(21)
    val periodLen = prediction.effectivePeriodLength.coerceIn(2, 12)
    val dayProgress = if (prediction.hasData && prediction.cycleDay != null) {
        ((prediction.cycleDay - 1).toFloat() / cycleLen.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = dayProgress,
        animationSpec = tween(durationMillis = 750),
        label = "cycleProgress"
    )

    val phaseColor = when (prediction.currentPhase) {
        CyclePhase.MENSTRUAL -> DawratiColors.RosePrimary
        CyclePhase.FERTILE -> DawratiColors.TealFertile
        CyclePhase.OVULATION -> DawratiColors.OvulationGold
        CyclePhase.LUTEAL -> DawratiColors.PlumLuteal
        CyclePhase.FOLLICULAR -> DawratiColors.RoseDeep
        CyclePhase.UNKNOWN -> DawratiColors.RosePrimary
    }

    val phaseBgColor = when (prediction.currentPhase) {
        CyclePhase.MENSTRUAL -> DawratiColors.RoseSoft
        CyclePhase.FERTILE -> DawratiColors.TealSoft
        CyclePhase.OVULATION -> DawratiColors.OvulationGoldSoft
        CyclePhase.LUTEAL -> DawratiColors.PlumSoft
        CyclePhase.FOLLICULAR -> DawratiColors.RoseSoft
        CyclePhase.UNKNOWN -> DawratiColors.RoseSoft
    }

    // Approximate segment sweeps around 360°
    val periodSweep = (periodLen.toFloat() / cycleLen.toFloat()) * 360f
    val ovCenterDay = (cycleLen - 14).coerceAtLeast(periodLen + 2)
    val fertileStartDay = (ovCenterDay - 4).coerceAtLeast(periodLen + 1)
    val fertileEndDay = (ovCenterDay + 1).coerceAtMost(cycleLen - 2)
    val fertileStartAngle = -90f + ((fertileStartDay - 1).toFloat() / cycleLen.toFloat()) * 360f
    val fertileSweep = ((fertileEndDay - fertileStartDay + 1).toFloat() / cycleLen.toFloat()) * 360f
    val ovAngleDeg = -90f + ((ovCenterDay - 0.5f) / cycleLen.toFloat()) * 360f

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val strokeWidth = 18.dp.toPx()
            val inset = strokeWidth / 2f + 12.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = arcSize.width / 2f

            // Soft inner backdrop circle
            drawCircle(
                color = Color.White,
                radius = radius - strokeWidth / 2f - 4.dp.toPx(),
                center = center
            )

            // Base full track
            drawArc(
                color = Color(0xFFF3E7EB),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            if (prediction.hasData) {
                // Period segment (Coral Rose)
                drawArc(
                    color = DawratiColors.RosePrimary.copy(alpha = 0.85f),
                    startAngle = -90f,
                    sweepAngle = periodSweep.coerceAtLeast(18f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Fertile window segment (Botanical Teal)
                drawArc(
                    color = DawratiColors.TealBright.copy(alpha = 0.8f),
                    startAngle = fertileStartAngle,
                    sweepAngle = fertileSweep.coerceAtLeast(18f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Ovulation star marker dot on the track
                val ovRad = ovAngleDeg * (PI / 180.0)
                val ovPos = Offset(
                    center.x + (radius * cos(ovRad)).toFloat(),
                    center.y + (radius * sin(ovRad)).toFloat()
                )
                drawCircle(
                    color = DawratiColors.OvulationGold,
                    radius = 7.dp.toPx(),
                    center = ovPos
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = ovPos
                )

                // Current day pointer marker
                val pointerAngle = -90f + (animatedProgress * 360f)
                val rad = pointerAngle * (PI / 180.0)
                val pointerPos = Offset(
                    center.x + (radius * cos(rad)).toFloat(),
                    center.y + (radius * sin(rad)).toFloat()
                )
                drawCircle(
                    color = Color.White,
                    radius = 12.5.dp.toPx(),
                    center = pointerPos
                )
                drawCircle(
                    color = phaseColor,
                    radius = 8.5.dp.toPx(),
                    center = pointerPos
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!prediction.hasData) {
                Text(
                    text = "💗",
                    fontSize = 30.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ابدئي الآن",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DawratiColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "سجلي أول يوم للدورة\nلنحسب لكِ كل شيء",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DawratiColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
            } else {
                val active = prediction.activePeriod
                if (active != null) {
                    val pDay = active.durationDays()
                    Text(
                        text = "الدورة الحالية",
                        style = MaterialTheme.typography.labelMedium,
                        color = DawratiColors.RosePrimary
                    )
                    Text(
                        text = "اليوم ${ArabicFormat.formatInt(pDay, useArabicIndicDigits)}",
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                        color = DawratiColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "المدة المتوقعة ${ArabicFormat.formatDayCount(prediction.effectivePeriodLength, useArabicIndicDigits)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = DawratiColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = if (prediction.isLate) "متأخرة عن الموعد" else "اليوم من الدورة",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (prediction.isLate) DawratiColors.Warning else DawratiColors.TextSecondary
                    )
                    Text(
                        text = if (prediction.isLate) {
                            "+${ArabicFormat.formatInt(prediction.daysLate, useArabicIndicDigits)}"
                        } else {
                            ArabicFormat.formatInt(prediction.cycleDay ?: 1, useArabicIndicDigits)
                        },
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp),
                        color = DawratiColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    val countdownText = when {
                        prediction.isLate -> "متأخرة ${ArabicFormat.formatDayCount(prediction.daysLate, useArabicIndicDigits)}"
                        prediction.daysUntilNextPeriod == 0 -> "اليوم موعدها المتوقع"
                        prediction.daysUntilNextPeriod == 1 -> "الدورة المتوقعة غداً"
                        prediction.daysUntilNextPeriod == 2 -> "باقي يومان للدورة"
                        else -> "باقي ${ArabicFormat.formatDayCount(prediction.daysUntilNextPeriod ?: 0, useArabicIndicDigits)}"
                    }
                    Text(
                        text = countdownText,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (prediction.isLate) DawratiColors.Warning else DawratiColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = phaseBgColor,
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Text(
                        text = prediction.currentPhase.labelAr,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = phaseColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
