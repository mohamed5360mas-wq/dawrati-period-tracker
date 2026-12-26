package com.dawrati.app.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.ui.components.ArabicDatePickerDialog
import com.dawrati.app.ui.components.DawratiCard
import com.dawrati.app.ui.theme.DawratiColors
import java.time.LocalDate

@Composable
fun OnboardingScreen(
    onComplete: (cycleLength: Int, periodLength: Int, lastStartDate: LocalDate?) -> Unit
) {
    var cycleLength by remember { mutableIntStateOf(28) }
    var periodLength by remember { mutableIntStateOf(5) }
    var lastStartDate by remember { mutableStateOf<LocalDate?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFEDF3), DawratiColors.Background, Color(0xFFF3FBF9))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFFF06A93), DawratiColors.RosePrimary, DawratiColors.RoseDeep))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Spa,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "أهلاً بكِ في دورتي",
            style = MaterialTheme.typography.headlineMedium,
            color = DawratiColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "متتبع الدورة الشهرية والتبويض بضغطة زر واحدة، وبخصوصية كاملة على جهازك بدون حساب أو إنترنت.",
            style = MaterialTheme.typography.bodyLarge,
            color = DawratiColors.TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        DawratiCard {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                StepperSettingRow(
                    title = "متوسط طول الدورة",
                    subtitle = "المدة من أول يوم في الدورة لبداية الدورة التالية (المعتاد 28 يوم)",
                    valueText = ArabicFormat.formatDayCount(cycleLength),
                    onDecrement = { if (cycleLength > 21) cycleLength-- },
                    onIncrement = { if (cycleLength < 45) cycleLength++ }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DawratiColors.Border)
                )

                StepperSettingRow(
                    title = "متوسط مدة الدورة (الحيض)",
                    subtitle = "عدد أيام استمرار الدورة في المعتاد",
                    valueText = ArabicFormat.formatDayCount(periodLength),
                    onDecrement = { if (periodLength > 2) periodLength-- },
                    onIncrement = { if (periodLength < 10) periodLength++ }
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DawratiColors.Border)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "متى بدأت آخر دورة؟ (اختياري)",
                        style = MaterialTheme.typography.titleMedium,
                        color = DawratiColors.TextPrimary
                    )
                    Text(
                        text = "لو أضفتِ التاريخ الآن ستظهر التوقعات وأيام التبويض فوراً، أو تخطي وسجليها بضغطة زر لاحقاً.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DawratiColors.TextSecondary
                    )
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lastStartDate != null) {
                                ArabicFormat.formatFullDate(lastStartDate!!)
                            } else {
                                "اختيار تاريخ آخر دورة"
                            }
                        )
                    }
                    if (lastStartDate != null) {
                        TextButton(
                            onClick = { lastStartDate = null },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("إزالة التاريخ", color = DawratiColors.TextMuted)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Button(
            onClick = { onComplete(cycleLength, periodLength, lastStartDate) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DawratiColors.RosePrimary)
        ) {
            Text(
                text = "ابدئي استخدام دورتي",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { onComplete(28, 5, null) }) {
            Text(
                text = "تخطي الآن والإعداد تلقائياً",
                color = DawratiColors.TextSecondary
            )
        }
    }

    if (showDatePicker) {
        ArabicDatePickerDialog(
            initialDate = lastStartDate ?: LocalDate.now(),
            title = "اختاري تاريخ بداية آخر دورة",
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                lastStartDate = if (picked.isAfter(LocalDate.now())) LocalDate.now() else picked
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun StepperSettingRow(
    title: String,
    subtitle: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = DawratiColors.TextPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = DawratiColors.TextSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = DawratiColors.RoseSoft,
                shape = CircleShape
            ) {
                IconButton(onClick = onDecrement) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "إنقاص",
                        tint = DawratiColors.RoseDeep
                    )
                }
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = DawratiColors.RosePrimary
            )
            Surface(
                color = DawratiColors.RoseSoft,
                shape = CircleShape
            ) {
                IconButton(onClick = onIncrement) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "زيادة",
                        tint = DawratiColors.RoseDeep
                    )
                }
            }
        }
    }
}
