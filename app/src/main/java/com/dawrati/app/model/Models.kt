package com.dawrati.app.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.util.UUID

data class PeriodCycle(
    val id: String = UUID.randomUUID().toString(),
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val note: String = ""
) {
    val isActive: Boolean get() = endDate == null

    fun durationDays(today: LocalDate = LocalDate.now()): Int {
        val end = endDate ?: today
        val diff = java.time.temporal.ChronoUnit.DAYS.between(startDate, end).toInt() + 1
        return diff.coerceAtLeast(1)
    }
}

enum class FlowLevel(val key: String, val labelAr: String, val level: Int) {
    NONE("none", "بدون", 0),
    SPOTTING("spotting", "تنقيط", 1),
    LIGHT("light", "خفيف", 2),
    MEDIUM("medium", "متوسط", 3),
    HEAVY("heavy", "غزير", 4);

    companion object {
        fun fromKey(key: String?): FlowLevel = entries.find { it.key == key } ?: NONE
    }
}

enum class Symptom(val key: String, val labelAr: String, val emoji: String) {
    CRAMPS("cramps", "تقلصات", "😣"),
    HEADACHE("headache", "صداع", "🤕"),
    BLOATING("bloating", "انتفاخ", "🫧"),
    FATIGUE("fatigue", "إرهاق", "😴"),
    BACK_PAIN("back_pain", "ألم ظهر", "💢"),
    BREAST_TENDERNESS("breast_tenderness", "ألم صدر", "💗"),
    NAUSEA("nausea", "غثيان", "🤢"),
    ACNE("acne", "حب شباب", "✨"),
    CRAVINGS("cravings", "شهية زائدة", "🍫"),
    INSOMNIA("insomnia", "أرق", "🌙"),
    DIZZINESS("dizziness", "دوخة", "💫"),
    DISCHARGE("discharge", "إفرازات تبويض", "💧");

    companion object {
        fun fromKey(key: String): Symptom? = entries.find { it.key == key }
    }
}

enum class Mood(val key: String, val labelAr: String, val emoji: String) {
    HAPPY("happy", "سعيدة", "😊"),
    CALM("calm", "هادئة", "😌"),
    ENERGETIC("energetic", "نشيطة", "🌟"),
    ANXIOUS("anxious", "متوترة", "😰"),
    SAD("sad", "حزينة", "😢"),
    IRRITABLE("irritable", "عصبية", "😤"),
    MOOD_SWINGS("mood_swings", "تقلب مزاج", "🎭"),
    TIRED("tired", "مرهقة", "🥱");

    companion object {
        fun fromKey(key: String): Mood? = entries.find { it.key == key }
    }
}

data class DailyLog(
    val date: LocalDate,
    val flow: FlowLevel = FlowLevel.NONE,
    val symptoms: Set<Symptom> = emptySet(),
    val moods: Set<Mood> = emptySet(),
    val waterGlasses: Int = 0,
    val temperatureC: Double? = null,
    val weightKg: Double? = null,
    val note: String = ""
) {
    val hasAnyContent: Boolean
        get() = flow != FlowLevel.NONE ||
            symptoms.isNotEmpty() ||
            moods.isNotEmpty() ||
            waterGlasses > 0 ||
            temperatureC != null ||
            weightKg != null ||
            note.isNotBlank()
}

enum class TrackingMode(val key: String, val labelAr: String, val descriptionAr: String) {
    TRACK_PERIOD("period", "تتبع الدورة الشهرية", "حساب موعد الدورة وأيام التبويض والاهتمام بالصحة"),
    TRYING_TO_CONCEIVE("ttc", "التخطيط للحمل", "التركيز على أيام الخصوبة العالية وذروة التبويض");

    companion object {
        fun fromKey(key: String?): TrackingMode = entries.find { it.key == key } ?: TRACK_PERIOD
    }
}

data class AppSettings(
    val defaultCycleLength: Int = 28,
    val defaultPeriodLength: Int = 5,
    val autoLearnAverage: Boolean = true,
    val trackingMode: TrackingMode = TrackingMode.TRACK_PERIOD,
    val notificationsEnabled: Boolean = true,
    val remindDaysBeforePeriod: Int = 2,
    val notifyOvulationDays: Boolean = true,
    val notifyPeriodEndCheckIn: Boolean = true,
    val reminderHour: Int = 9,
    val reminderMinute: Int = 0,
    val discreetNotifications: Boolean = false,
    val firstDayOfWeek: DayOfWeek = DayOfWeek.SATURDAY,
    val useArabicIndicDigits: Boolean = false,
    val pinCode: String? = null,
    val onboardingCompleted: Boolean = false
)

data class DawratiDatabase(
    val cycles: List<PeriodCycle> = emptyList(),
    val logs: Map<LocalDate, DailyLog> = emptyMap(),
    val settings: AppSettings = AppSettings()
)

enum class CyclePhase(
    val labelAr: String,
    val pregnancyChanceAr: String,
    val pregnancyLevel: Int,
    val summaryAr: String,
    val tipAr: String
) {
    UNKNOWN(
        labelAr = "جاهزة للبدء",
        pregnancyChanceAr = "—",
        pregnancyLevel = 0,
        summaryAr = "اضغطي زر «بدأت الدورة» عند أول يوم لحساب الموعد القادم وأيام التبويض بدقة.",
        tipAr = "كلما سجلتِ دورات أكثر، أصبحت توقعات التطبيق أدق وأكثر تخصيصاً لكِ."
    ),
    MENSTRUAL(
        labelAr = "فترة الدورة (الحيض)",
        pregnancyChanceAr = "منخفضة جداً",
        pregnancyLevel = 1,
        summaryAr = "أيام الراحة وتجدد بطانة الرحم، تنخفض فيها الهرمونات تدريجياً.",
        tipAr = "اشربي ماءً دافئاً أو مشروبات كالبابونج والينسون، وتناولي أطعمة غنية بالحديد والراحة الكافية."
    ),
    FOLLICULAR(
        labelAr = "المرحلة الجرابية",
        pregnancyChanceAr = "منخفضة إلى متوسطة",
        pregnancyLevel = 2,
        summaryAr = "تبدأ طاقتك ومزاجك في التحسن مع ارتفاع هرمون الإستروجين.",
        tipAr = "وقت ممتاز للنشاط البدني، التخطيط للمهام، وتناول البروتينات والخضروات الطازجة."
    ),
    FERTILE(
        labelAr = "فترة الخصوبة العالية",
        pregnancyChanceAr = "عالية",
        pregnancyLevel = 3,
        summaryAr = "جسمك يستعد للتبويض، وترتفع فرص حدوث الحمل خلال هذه الأيام.",
        tipAr = "تابعي إشارات جسمك مثل زيادة الطاقة أو الإفرازات الشفافة، وحافظي على ترطيب جسمك."
    ),
    OVULATION(
        labelAr = "ذروة التبويض ✨",
        pregnancyChanceAr = "مرتفعة جداً",
        pregnancyLevel = 4,
        summaryAr = "أعلى أيام الخصوبة في الدورة! فرص الحمل تكون في ذروتها اليوم وحوله.",
        tipAr = "قد تلاحظين نشاطاً أعلى أو ألماً بسيطاً بأحد الجانبين. سجلي أعراضك لرفع دقة التوقعات."
    ),
    LUTEAL(
        labelAr = "ما قبل الدورة (الأصفري)",
        pregnancyChanceAr = "منخفضة",
        pregnancyLevel = 1,
        summaryAr = "يرتفع هرمون البروجسترون ثم يبدأ بالانخفاض مع اقتراب الدورة القادمة.",
        tipAr = "قللي الملح والكافيين لتخفيف الانتفاخ، وحافظي على نوم هادئ وتناول المغنيسيوم."
    )
}

enum class RegularityStatus(val labelAr: String, val descriptionAr: String) {
    NEED_DATA(
        "قيد التعلم",
        "سجلي دورتين على الأقل ليحسب التطبيق انتظام دورتك بدقة."
    ),
    VERY_REGULAR(
        "منتظمة جداً ✨",
        "الفرق بين دوراتك قليل جداً، والتوقعات دقيقة للغاية."
    ),
    REGULAR(
        "منتظمة",
        "دوراتك ضمن المدى الطبيعي المنتظم (تباين بسيط لا يتجاوز 4 أيام)."
    ),
    SLIGHTLY_IRREGULAR(
        "تباين متوسط",
        "يوجد اختلاف عدة أيام بين دوراتك، لذلك يظهر نطاق أوسع للموعد المتوقع."
    ),
    IRREGULAR(
        "غير منتظمة",
        "التباين بين دوراتك ملحوظ. يُفضل متابعة السجل ومراجعة الطبيبة عند استمرار ذلك."
    )
}

data class PredictedWindow(
    val cycleStart: LocalDate,
    val cycleEndPredicted: LocalDate,
    val ovulationDay: LocalDate,
    val fertileStart: LocalDate,
    val fertileEnd: LocalDate,
    val peakOvulationDays: List<LocalDate> // Always 3 highlight days (e.g., الثلاثاء، الأربعاء، الخميس)
)

data class CycleStats(
    val totalCycles: Int,
    val averageCycleLength: Int,
    val averagePeriodLength: Int,
    val shortestCycleLength: Int?,
    val longestCycleLength: Int?,
    val variabilityDays: Int?,
    val regularity: RegularityStatus,
    val cycleLengthsHistory: List<Pair<LocalDate, Int>>,
    val topSymptoms: List<Pair<Symptom, Int>>
)

data class CyclePrediction(
    val hasData: Boolean,
    val activePeriod: PeriodCycle?,
    val latestCycle: PeriodCycle?,
    val cycleDay: Int?,
    val daysUntilNextPeriod: Int?,
    val nextPeriodDate: LocalDate?,
    val nextPeriodRangeStart: LocalDate?,
    val nextPeriodRangeEnd: LocalDate?,
    val ovulationDay: LocalDate?,
    val fertileStart: LocalDate?,
    val fertileEnd: LocalDate?,
    val peakOvulationDays: List<LocalDate>,
    val daysUntilOvulation: Int?,
    val effectiveCycleLength: Int,
    val effectivePeriodLength: Int,
    val currentPhase: CyclePhase,
    val futureWindows: List<PredictedWindow>,
    val stats: CycleStats,
    val isLate: Boolean,
    val daysLate: Int
)

enum class DayVisualStatus {
    NONE,
    RECORDED_PERIOD,
    PREDICTED_PERIOD,
    FERTILE,
    OVULATION_PEAK,
    PEAK_WINDOW_DAY
}

object ArabicFormat {
    private val monthNames = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val arabicIndicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun formatInt(value: Int, useArabicIndic: Boolean): String =
        formatDigits(value.toString(), useArabicIndic)

    fun formatDigits(text: String, useArabicIndic: Boolean): String {
        if (!useArabicIndic) return text
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(arabicIndicDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun weekdayName(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.SATURDAY -> "السبت"
        DayOfWeek.SUNDAY -> "الأحد"
        DayOfWeek.MONDAY -> "الإثنين"
        DayOfWeek.TUESDAY -> "الثلاثاء"
        DayOfWeek.WEDNESDAY -> "الأربعاء"
        DayOfWeek.THURSDAY -> "الخميس"
        DayOfWeek.FRIDAY -> "الجمعة"
    }

    fun weekdayShort(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.SATURDAY -> "سبت"
        DayOfWeek.SUNDAY -> "أحد"
        DayOfWeek.MONDAY -> "إثنين"
        DayOfWeek.TUESDAY -> "ثلاثاء"
        DayOfWeek.WEDNESDAY -> "أربعاء"
        DayOfWeek.THURSDAY -> "خميس"
        DayOfWeek.FRIDAY -> "جمعة"
    }

    fun monthName(monthValue: Int): String = monthNames[(monthValue - 1).coerceIn(0, 11)]

    fun formatDayMonth(date: LocalDate, useArabicIndic: Boolean = false): String {
        return "${formatInt(date.dayOfMonth, useArabicIndic)} ${monthName(date.monthValue)}"
    }

    fun formatFullDate(date: LocalDate, useArabicIndic: Boolean = false): String {
        return "${weekdayName(date.dayOfWeek)} ${formatInt(date.dayOfMonth, useArabicIndic)} ${monthName(date.monthValue)}"
    }

    fun formatDateWithYear(date: LocalDate, useArabicIndic: Boolean = false): String {
        return "${formatInt(date.dayOfMonth, useArabicIndic)} ${monthName(date.monthValue)} ${formatInt(date.year, useArabicIndic)}"
    }

    fun formatMonthYear(year: Int, month: Int, useArabicIndic: Boolean = false): String {
        return "${monthName(month)} ${formatInt(year, useArabicIndic)}"
    }

    fun formatDayCount(days: Int, useArabicIndic: Boolean = false): String {
        val abs = kotlin.math.abs(days)
        val n = formatInt(abs, useArabicIndic)
        return when (abs) {
            0 -> "اليوم"
            1 -> "يوم واحد"
            2 -> "يومان"
            in 3..10 -> "$n أيام"
            else -> "$n يوم"
        }
    }

    fun formatTime(hour: Int, minute: Int, useArabicIndic: Boolean = false): String {
        val period = if (hour < 12) "ص" else "م"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val mm = minute.toString().padStart(2, '0')
        return "${formatInt(displayHour, useArabicIndic)}:${formatDigits(mm, useArabicIndic)} $period"
    }

    fun joinArabicList(items: List<String>): String = when (items.size) {
        0 -> ""
        1 -> items[0]
        2 -> "${items[0]} و${items[1]}"
        else -> items.dropLast(1).joinToString("، ") + " و" + items.last()
    }
}
