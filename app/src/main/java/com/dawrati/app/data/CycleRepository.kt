package com.dawrati.app.data

import android.content.Context
import com.dawrati.app.model.AppSettings
import com.dawrati.app.model.DailyLog
import com.dawrati.app.model.DawratiDatabase
import com.dawrati.app.model.FlowLevel
import com.dawrati.app.model.Mood
import com.dawrati.app.model.PeriodCycle
import com.dawrati.app.model.Symptom
import com.dawrati.app.model.TrackingMode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Local-first offline JSON repository with atomic writes and full backup export/import.
 * No internet, no accounts, no cloud tracking — 100% on-device privacy.
 */
class CycleRepository(private val context: Context) {

    private val dataFile = File(context.filesDir, "dawrati_data.json")
    private val tempFile = File(context.filesDir, "dawrati_data.tmp")

    @Synchronized
    fun load(): DawratiDatabase {
        if (!dataFile.exists()) return DawratiDatabase()
        return try {
            val content = dataFile.readText(Charsets.UTF_8)
            fromJson(content)
        } catch (_: Exception) {
            DawratiDatabase()
        }
    }

    @Synchronized
    fun save(db: DawratiDatabase) {
        val json = toJson(db)
        tempFile.writeText(json, Charsets.UTF_8)
        if (!tempFile.renameTo(dataFile)) {
            dataFile.writeText(json, Charsets.UTF_8)
            tempFile.delete()
        }
    }

    fun exportJson(db: DawratiDatabase): String = toJson(db, pretty = true)

    fun importJson(jsonString: String): DawratiDatabase {
        val parsed = fromJson(jsonString)
        save(parsed)
        return parsed
    }

    @Synchronized
    fun clearAll() {
        if (dataFile.exists()) dataFile.delete()
        if (tempFile.exists()) tempFile.delete()
    }

    private fun toJson(db: DawratiDatabase, pretty: Boolean = false): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", LocalDate.now().toString())

        val cyclesArr = JSONArray()
        db.cycles.sortedBy { it.startDate }.forEach { cycle ->
            val obj = JSONObject()
            obj.put("id", cycle.id)
            obj.put("startDate", cycle.startDate.toString())
            if (cycle.endDate != null) obj.put("endDate", cycle.endDate.toString())
            obj.put("note", cycle.note)
            cyclesArr.put(obj)
        }
        root.put("cycles", cyclesArr)

        val logsObj = JSONObject()
        db.logs.forEach { (date, log) ->
            if (log.hasAnyContent) {
                val obj = JSONObject()
                obj.put("flow", log.flow.key)
                obj.put("symptoms", JSONArray(log.symptoms.map { it.key }))
                obj.put("moods", JSONArray(log.moods.map { it.key }))
                obj.put("waterGlasses", log.waterGlasses)
                if (log.temperatureC != null) obj.put("temperatureC", log.temperatureC)
                if (log.weightKg != null) obj.put("weightKg", log.weightKg)
                obj.put("note", log.note)
                logsObj.put(date.toString(), obj)
            }
        }
        root.put("logs", logsObj)

        val s = db.settings
        val sObj = JSONObject().apply {
            put("defaultCycleLength", s.defaultCycleLength)
            put("defaultPeriodLength", s.defaultPeriodLength)
            put("autoLearnAverage", s.autoLearnAverage)
            put("trackingMode", s.trackingMode.key)
            put("notificationsEnabled", s.notificationsEnabled)
            put("remindDaysBeforePeriod", s.remindDaysBeforePeriod)
            put("notifyOvulationDays", s.notifyOvulationDays)
            put("notifyPeriodEndCheckIn", s.notifyPeriodEndCheckIn)
            put("reminderHour", s.reminderHour)
            put("reminderMinute", s.reminderMinute)
            put("discreetNotifications", s.discreetNotifications)
            put("firstDayOfWeek", s.firstDayOfWeek.name)
            put("useArabicIndicDigits", s.useArabicIndicDigits)
            if (s.pinCode != null) put("pinCode", s.pinCode)
            put("onboardingCompleted", s.onboardingCompleted)
        }
        root.put("settings", sObj)

        return if (pretty) root.toString(2) else root.toString()
    }

    private fun fromJson(raw: String): DawratiDatabase {
        val root = JSONObject(raw)

        val cycles = mutableListOf<PeriodCycle>()
        val cyclesArr = root.optJSONArray("cycles") ?: JSONArray()
        for (i in 0 until cyclesArr.length()) {
            val obj = cyclesArr.getJSONObject(i)
            val start = runCatching { LocalDate.parse(obj.getString("startDate")) }.getOrNull() ?: continue
            val endStr = obj.optString("endDate", "")
            val end = if (endStr.isNotBlank()) runCatching { LocalDate.parse(endStr) }.getOrNull() else null
            val validEnd = if (end != null && !end.isBefore(start)) end else null
            cycles.add(
                PeriodCycle(
                    id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                    startDate = start,
                    endDate = validEnd,
                    note = obj.optString("note", "")
                )
            )
        }

        val logs = mutableMapOf<LocalDate, DailyLog>()
        val logsObj = root.optJSONObject("logs")
        if (logsObj != null) {
            val keys = logsObj.keys()
            while (keys.hasNext()) {
                val dateKey = keys.next()
                val date = runCatching { LocalDate.parse(dateKey) }.getOrNull() ?: continue
                val obj = logsObj.getJSONObject(dateKey)
                val symArr = obj.optJSONArray("symptoms") ?: JSONArray()
                val symptoms = buildSet {
                    for (j in 0 until symArr.length()) {
                        Symptom.fromKey(symArr.optString(j))?.let { add(it) }
                    }
                }
                val moodArr = obj.optJSONArray("moods") ?: JSONArray()
                val moods = buildSet {
                    for (j in 0 until moodArr.length()) {
                        Mood.fromKey(moodArr.optString(j))?.let { add(it) }
                    }
                }
                val temp = if (obj.has("temperatureC") && !obj.isNull("temperatureC")) {
                    obj.optDouble("temperatureC")
                } else null
                val weight = if (obj.has("weightKg") && !obj.isNull("weightKg")) {
                    obj.optDouble("weightKg")
                } else null

                val log = DailyLog(
                    date = date,
                    flow = FlowLevel.fromKey(obj.optString("flow")),
                    symptoms = symptoms,
                    moods = moods,
                    waterGlasses = obj.optInt("waterGlasses", 0).coerceIn(0, 25),
                    temperatureC = temp,
                    weightKg = weight,
                    note = obj.optString("note", "")
                )
                if (log.hasAnyContent) logs[date] = log
            }
        }

        val sObj = root.optJSONObject("settings")
        val settings = if (sObj != null) {
            val firstDay = runCatching {
                DayOfWeek.valueOf(sObj.optString("firstDayOfWeek", DayOfWeek.SATURDAY.name))
            }.getOrDefault(DayOfWeek.SATURDAY)
            val pin = sObj.optString("pinCode", "").takeIf { it.length == 4 }
            AppSettings(
                defaultCycleLength = sObj.optInt("defaultCycleLength", 28).coerceIn(21, 45),
                defaultPeriodLength = sObj.optInt("defaultPeriodLength", 5).coerceIn(2, 12),
                autoLearnAverage = sObj.optBoolean("autoLearnAverage", true),
                trackingMode = TrackingMode.fromKey(sObj.optString("trackingMode")),
                notificationsEnabled = sObj.optBoolean("notificationsEnabled", true),
                remindDaysBeforePeriod = sObj.optInt("remindDaysBeforePeriod", 2).coerceIn(1, 5),
                notifyOvulationDays = sObj.optBoolean("notifyOvulationDays", true),
                notifyPeriodEndCheckIn = sObj.optBoolean("notifyPeriodEndCheckIn", true),
                reminderHour = sObj.optInt("reminderHour", 9).coerceIn(0, 23),
                reminderMinute = sObj.optInt("reminderMinute", 0).coerceIn(0, 59),
                discreetNotifications = sObj.optBoolean("discreetNotifications", false),
                firstDayOfWeek = firstDay,
                useArabicIndicDigits = sObj.optBoolean("useArabicIndicDigits", false),
                pinCode = pin,
                onboardingCompleted = sObj.optBoolean("onboardingCompleted", cycles.isNotEmpty())
            )
        } else {
            AppSettings(onboardingCompleted = cycles.isNotEmpty())
        }

        return DawratiDatabase(
            cycles = cycles.sortedBy { it.startDate },
            logs = logs,
            settings = settings
        )
    }
}
