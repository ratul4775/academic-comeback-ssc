package com.academiccomeback.ssc.storage

import android.content.Context
import android.net.Uri
import com.academiccomeback.ssc.model.AppSettings
import com.academiccomeback.ssc.model.ChapterProgress
import com.academiccomeback.ssc.model.RevisionTask
import com.academiccomeback.ssc.model.StudyNote
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OfflineStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("academic_comeback_store", Context.MODE_PRIVATE)

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun loadSettings(): AppSettings {
        val raw = prefs.getString("settings", null)
        val today = todayKey()
        val settings = if (raw.isNullOrBlank()) {
            AppSettings(lastActiveDay = today, workoutDay = today)
        } else {
            runCatching {
                val o = JSONObject(raw)
                val workoutsArr = o.optJSONArray("completedWorkoutsToday") ?: JSONArray()
                val workouts = mutableSetOf<String>()
                for (i in 0 until workoutsArr.length()) {
                    workouts.add(workoutsArr.getString(i))
                }
                AppSettings(
                    examTitle = o.optString("examTitle", "SSC EXAM"),
                    examTargetMs = o.optLong("examTargetMs", System.currentTimeMillis() + 90L * 86400_000L),
                    totalCountdownDays = o.optInt("totalCountdownDays", 90),
                    quickRevisionMinutes = o.optInt("quickRevisionMinutes", 15),
                    dailyStudyAlarmEnabled = o.optBoolean("dailyStudyAlarmEnabled", true),
                    dailyStudyAlarmHour = o.optInt("dailyStudyAlarmHour", 6),
                    dailyStudyAlarmMinute = o.optInt("dailyStudyAlarmMinute", 30),
                    dailyWorkoutAlarmEnabled = o.optBoolean("dailyWorkoutAlarmEnabled", true),
                    dailyWorkoutAlarmHour = o.optInt("dailyWorkoutAlarmHour", 17),
                    dailyWorkoutAlarmMinute = o.optInt("dailyWorkoutAlarmMinute", 0),
                    studyStreak = o.optInt("studyStreak", 1),
                    lastActiveDay = o.optString("lastActiveDay", today),
                    completedWorkoutsToday = workouts,
                    workoutDay = o.optString("workoutDay", today)
                )
            }.getOrElse { AppSettings(lastActiveDay = today, workoutDay = today) }
        }

        val adjusted = if (settings.workoutDay != today) {
            settings.copy(workoutDay = today, completedWorkoutsToday = emptySet())
        } else {
            settings
        }
        val finalSettings = if (adjusted.lastActiveDay != today) {
            adjusted.copy(studyStreak = adjusted.studyStreak + 1, lastActiveDay = today)
        } else adjusted
        saveSettings(finalSettings)
        return finalSettings
    }

    fun saveSettings(s: AppSettings) {
        val o = JSONObject().apply {
            put("examTitle", s.examTitle)
            put("examTargetMs", s.examTargetMs)
            put("totalCountdownDays", s.totalCountdownDays)
            put("quickRevisionMinutes", s.quickRevisionMinutes)
            put("dailyStudyAlarmEnabled", s.dailyStudyAlarmEnabled)
            put("dailyStudyAlarmHour", s.dailyStudyAlarmHour)
            put("dailyStudyAlarmMinute", s.dailyStudyAlarmMinute)
            put("dailyWorkoutAlarmEnabled", s.dailyWorkoutAlarmEnabled)
            put("dailyWorkoutAlarmHour", s.dailyWorkoutAlarmHour)
            put("dailyWorkoutAlarmMinute", s.dailyWorkoutAlarmMinute)
            put("studyStreak", s.studyStreak)
            put("lastActiveDay", s.lastActiveDay)
            put("workoutDay", s.workoutDay)
            put("completedWorkoutsToday", JSONArray(s.completedWorkoutsToday.toList()))
        }
        prefs.edit().putString("settings", o.toString()).apply()
    }

    fun loadProgress(): Map<String, ChapterProgress> {
        val raw = prefs.getString("progress", null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            val map = mutableMapOf<String, ChapterProgress>()
            o.keys().forEach { key ->
                val c = o.getJSONObject(key)
                map[key] = ChapterProgress(
                    basic = c.optBoolean("basic", false),
                    shortKq = c.optBoolean("shortKq", false),
                    comprehension = c.optBoolean("comprehension", false),
                    creativeGd = c.optBoolean("creativeGd", false)
                )
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun saveProgress(map: Map<String, ChapterProgress>) {
        val o = JSONObject()
        map.forEach { (k, v) ->
            o.put(
                k,
                JSONObject().apply {
                    put("basic", v.basic)
                    put("shortKq", v.shortKq)
                    put("comprehension", v.comprehension)
                    put("creativeGd", v.creativeGd)
                }
            )
        }
        prefs.edit().putString("progress", o.toString()).apply()
    }

    fun loadNotes(): List<StudyNote> {
        val raw = prefs.getString("notes", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                StudyNote(
                    id = o.getString("id"),
                    subjectName = o.getString("subjectName"),
                    chapterTitle = o.getString("chapterTitle"),
                    partLabel = o.optString("partLabel", "অংশ ১"),
                    blurtingSummary = o.optString("blurtingSummary", ""),
                    missedPoints = o.optString("missedPoints", ""),
                    imagePath = o.optString("imagePath").ifBlank { null },
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveNotes(notes: List<StudyNote>) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("subjectName", n.subjectName)
                    put("chapterTitle", n.chapterTitle)
                    put("partLabel", n.partLabel)
                    put("blurtingSummary", n.blurtingSummary)
                    put("missedPoints", n.missedPoints)
                    put("imagePath", n.imagePath ?: "")
                    put("createdAtMs", n.createdAtMs)
                }
            )
        }
        prefs.edit().putString("notes", arr.toString()).apply()
    }

    fun loadRevisions(): List<RevisionTask> {
        val raw = prefs.getString("revisions", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                RevisionTask(
                    id = o.getString("id"),
                    noteId = o.getString("noteId"),
                    subjectName = o.getString("subjectName"),
                    chapterTitle = o.getString("chapterTitle"),
                    partLabel = o.optString("partLabel", "অংশ ১"),
                    intervalLabel = o.optString("intervalLabel", "15min"),
                    dueAtMs = o.getLong("dueAtMs"),
                    completed = o.optBoolean("completed", false),
                    imagePath = o.optString("imagePath").ifBlank { null },
                    blurtingSummary = o.optString("blurtingSummary", ""),
                    missedPoints = o.optString("missedPoints", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveRevisions(list: List<RevisionTask>) {
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("noteId", t.noteId)
                    put("subjectName", t.subjectName)
                    put("chapterTitle", t.chapterTitle)
                    put("partLabel", t.partLabel)
                    put("intervalLabel", t.intervalLabel)
                    put("dueAtMs", t.dueAtMs)
                    put("completed", t.completed)
                    put("imagePath", t.imagePath ?: "")
                    put("blurtingSummary", t.blurtingSummary)
                    put("missedPoints", t.missedPoints)
                }
            )
        }
        prefs.edit().putString("revisions", arr.toString()).apply()
    }

    fun copyUriToOfflineNotes(uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "notes").apply { if (!exists()) mkdirs() }
            val dest = File(dir, "note_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            dest.absolutePath
        }.getOrNull()
    }

    fun resetAll() {
        prefs.edit().clear().apply()
    }
}
