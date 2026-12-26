package com.dawrati.app.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.dawrati.app.R
import com.dawrati.app.data.CycleCalculator
import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.ArabicFormat
import com.dawrati.app.model.CyclePrediction
import com.dawrati.app.model.DawratiDatabase
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object NotificationHelper {

    const val CHANNEL_PERIOD = "dawrati_period_channel"
    const val CHANNEL_OVULATION = "dawrati_ovulation_channel"
    const val CHANNEL_GENERAL = "dawrati_general_channel"

    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_CHANNEL = "extra_channel"
    const val EXTRA_NOTIF_ID = "extra_notif_id"

    private const val ID_PERIOD_BEFORE = 1001
    private const val ID_PERIOD_DAY = 1002
    private const val ID_FERTILE_START = 2001
    private const val ID_OVULATION_WINDOW = 2002
    private const val ID_OVULATION_PEAK = 2003
    private const val ID_NEXT_PERIOD_BEFORE = 3001
    private const val ID_NEXT_OVULATION_WINDOW = 3002
    private const val ID_PERIOD_END_CHECKIN = 4001
    private const val ID_TEST = 9001

    private val allScheduledIds = listOf(
        ID_PERIOD_BEFORE,
        ID_PERIOD_DAY,
        ID_FERTILE_START,
        ID_OVULATION_WINDOW,
        ID_OVULATION_PEAK,
        ID_NEXT_PERIOD_BEFORE,
        ID_NEXT_OVULATION_WINDOW,
        ID_PERIOD_END_CHECKIN
    )

    fun createChannels(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val periodChannel = NotificationChannel(
            CHANNEL_PERIOD,
            context.getString(R.string.notif_channel_period_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_period_desc)
            enableVibration(true)
        }

        val ovulationChannel = NotificationChannel(
            CHANNEL_OVULATION,
            context.getString(R.string.notif_channel_ovulation_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_ovulation_desc)
            enableVibration(true)
        }

        val generalChannel = NotificationChannel(
            CHANNEL_GENERAL,
            context.getString(R.string.notif_channel_general_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notif_channel_general_desc)
        }

        nm.createNotificationChannel(periodChannel)
        nm.createNotificationChannel(ovulationChannel)
        nm.createNotificationChannel(generalChannel)
    }

    fun cancelAll(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        allScheduledIds.forEach { id ->
            val intent = Intent(context, NotificationReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.cancel(pi)
            pi.cancel()
        }
    }

    fun rescheduleAll(context: Context, db: DawratiDatabase) {
        createChannels(context)
        cancelAll(context)

        val settings = db.settings
        if (!settings.notificationsEnabled) return

        val today = LocalDate.now()
        val prediction = CycleCalculator.predict(db.cycles, db.logs, settings, today)
        if (!prediction.hasData) return

        scheduleForPrediction(context, prediction, settings, today)
    }

    private fun scheduleForPrediction(
        context: Context,
        prediction: CyclePrediction,
        settings: AppSettings,
        today: LocalDate
    ) {
        val reminderTime = LocalTime.of(settings.reminderHour, settings.reminderMinute)
        val discreet = settings.discreetNotifications
        val arDigits = settings.useArabicIndicDigits

        // 1. Period reminder X days before next expected period
        prediction.nextPeriodDate?.let { nextDate ->
            val beforeDate = nextDate.minusDays(settings.remindDaysBeforePeriod.toLong())
            val title = if (discreet) "تذكير دورتي" else "اقتراب موعد الدورة المتوقعة 💗"
            val rangeStart = prediction.nextPeriodRangeStart
            val rangeEnd = prediction.nextPeriodRangeEnd
            val rangeText = if (rangeStart != null && rangeEnd != null) {
                " (النطاق المتوقع: ${ArabicFormat.formatInt(rangeStart.dayOfMonth, arDigits)} - ${ArabicFormat.formatDayMonth(rangeEnd, arDigits)})"
            } else ""
            val body = if (discreet) {
                "لديك تذكير شخصي قادم بعد ${ArabicFormat.formatDayCount(settings.remindDaysBeforePeriod, arDigits)}."
            } else {
                "متوقع أن تبدأ دورتك يوم ${ArabicFormat.formatFullDate(nextDate, arDigits)}$rangeText. استعدي برفق."
            }
            scheduleIfFuture(context, ID_PERIOD_BEFORE, beforeDate, reminderTime, CHANNEL_PERIOD, title, body)

            // 2. Exact expected period day
            val dayTitle = if (discreet) "تذكير اليوم" else "اليوم موعد الدورة المتوقع"
            val dayBody = if (discreet) {
                "لديك تذكير شخصي اليوم في تطبيق دورتي."
            } else {
                "اليوم ${ArabicFormat.formatFullDate(nextDate, arDigits)} هو الموعد المتوقع. اضغطي «بدأت الدورة» لو بدأت."
            }
            scheduleIfFuture(context, ID_PERIOD_DAY, nextDate, reminderTime, CHANNEL_PERIOD, dayTitle, dayBody)
        }

        // 3. Fertile & Ovulation alerts (with explicit Arabic weekday names!)
        if (settings.notifyOvulationDays) {
            val peakDays = prediction.peakOvulationDays
            val peakWeekdayNames = ArabicFormat.joinArabicList(
                peakDays.map { ArabicFormat.weekdayName(it.dayOfWeek) }
            )

            prediction.fertileStart?.let { fertileStart ->
                val title = if (discreet) "تحديث شخصي" else "بدأت أيام الخصوبة العالية 🌿"
                val body = if (discreet) {
                    "لديك ملاحظة مجدولة اليوم في دورتي."
                } else {
                    "بدأت فترة الخصوبة المتوقعة. أيام التبويض الذهبية هي: $peakWeekdayNames."
                }
                scheduleIfFuture(context, ID_FERTILE_START, fertileStart, reminderTime, CHANNEL_OVULATION, title, body)
            }

            if (peakDays.isNotEmpty()) {
                val firstPeakDay = peakDays.first()
                val title = if (discreet) "تذكير دورتي" else "أيام التبويض بدأت اليوم ✨"
                val body = if (discreet) {
                    "لديك فترة مميزة خلال الأيام القادمة في دورتي."
                } else {
                    "$peakWeekdayNames هي أيام التبويض والأعلى خصوبة لديكِ! (الذروة المتوقعة: ${ArabicFormat.formatFullDate(prediction.ovulationDay ?: firstPeakDay, arDigits)})."
                }
                scheduleIfFuture(context, ID_OVULATION_WINDOW, firstPeakDay, reminderTime, CHANNEL_OVULATION, title, body)
            }

            prediction.ovulationDay?.let { ovDay ->
                val title = if (discreet) "تذكير اليوم" else "يوم التبويض المتوقع اليوم ✨"
                val body = if (discreet) {
                    "تذكير شخصي مجدول لليوم."
                } else {
                    "اليوم ${ArabicFormat.formatFullDate(ovDay, arDigits)} هو ذروة التبويض المتوقعة في دورتك."
                }
                scheduleIfFuture(context, ID_OVULATION_PEAK, ovDay, reminderTime, CHANNEL_OVULATION, title, body)
            }
        }

        // 4. Period-end check-in if a period is currently active
        val active = prediction.activePeriod
        if (settings.notifyPeriodEndCheckIn && active != null) {
            val checkInDate = active.startDate.plusDays(prediction.effectivePeriodLength.toLong())
            val title = if (discreet) "تذكير تسجيل" else "هل انتهت الدورة؟"
            val daysElapsed = prediction.effectivePeriodLength + 1
            val body = if (discreet) {
                "لا تنسي تحديث سجلك اليوم في دورتي."
            } else {
                "مرت ${ArabicFormat.formatDayCount(daysElapsed, arDigits)} تقريباً على البداية — اضغطي «انتهت الدورة» لو انتهت."
            }
            scheduleIfFuture(
                context,
                ID_PERIOD_END_CHECKIN,
                if (checkInDate.isBefore(today)) today.plusDays(1) else checkInDate,
                reminderTime,
                CHANNEL_GENERAL,
                title,
                body
            )
        }

        // 5. Also pre-schedule the following cycle's reminders so the user never misses a beat
        prediction.futureWindows.getOrNull(1)?.let { nextWin ->
            val beforeDate = nextWin.cycleStart.minusDays(settings.remindDaysBeforePeriod.toLong())
            val title = if (discreet) "تذكير دورتي" else "اقتراب موعد الدورة المتوقعة 💗"
            val body = if (discreet) {
                "لديك تذكير شخصي قادم."
            } else {
                "متوقع أن تبدأ دورتك القادمة يوم ${ArabicFormat.formatFullDate(nextWin.cycleStart, arDigits)}."
            }
            scheduleIfFuture(context, ID_NEXT_PERIOD_BEFORE, beforeDate, reminderTime, CHANNEL_PERIOD, title, body)

            if (settings.notifyOvulationDays && nextWin.peakOvulationDays.isNotEmpty()) {
                val names = ArabicFormat.joinArabicList(
                    nextWin.peakOvulationDays.map { ArabicFormat.weekdayName(it.dayOfWeek) }
                )
                val ovTitle = if (discreet) "تذكير دورتي" else "أيام التبويض بدأت اليوم ✨"
                val ovBody = if (discreet) {
                    "لديك تذكير شخصي في دورتي."
                } else {
                    "$names هي أيام التبويض والأعلى خصوبة لديكِ."
                }
                scheduleIfFuture(
                    context,
                    ID_NEXT_OVULATION_WINDOW,
                    nextWin.peakOvulationDays.first(),
                    reminderTime,
                    CHANNEL_OVULATION,
                    ovTitle,
                    ovBody
                )
            }
        }
    }

    private fun scheduleIfFuture(
        context: Context,
        requestId: Int,
        date: LocalDate,
        time: LocalTime,
        channelId: String,
        title: String,
        body: String
    ) {
        val triggerDateTime = LocalDateTime.of(date, time)
        val now = LocalDateTime.now()
        if (!triggerDateTime.isAfter(now)) return

        val triggerMillis = triggerDateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_CHANNEL, channelId)
            putExtra(EXTRA_NOTIF_ID, requestId)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
                }
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        }
    }

    fun sendTestNotification(context: Context, prediction: CyclePrediction, settings: AppSettings) {
        createChannels(context)
        val discreet = settings.discreetNotifications
        val title: String
        val body: String
        if (discreet) {
            title = "تذكير دورتي التجريبي"
            body = "الإشعارات تعمل بنجاح وبوضع سري آمن ✨"
        } else if (prediction.hasData && prediction.peakOvulationDays.isNotEmpty()) {
            val names = ArabicFormat.joinArabicList(
                prediction.peakOvulationDays.map { ArabicFormat.weekdayName(it.dayOfWeek) }
            )
            title = "الإشعارات تعمل بنجاح! ✨"
            body = "مثال لتنبيهك: أيام التبويض المتوقعة هي $names."
        } else {
            title = "الإشعارات تعمل بنجاح! 💗"
            body = "سيصلك تنبيه قبل الدورة القادمة وفي أيام التبويض تلقائياً."
        }

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_CHANNEL, CHANNEL_OVULATION)
            putExtra(EXTRA_NOTIF_ID, ID_TEST)
        }
        context.sendBroadcast(intent)
    }
}
