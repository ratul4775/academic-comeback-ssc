package com.academiccomeback.ssc.model

enum class StageKey(val shortLabel: String, val fullLabel: String) {
    BASIC("বেসিক", "বেসিক ধারণা"),
    SHORT_KQ("ক, খ", "সংক্ষিপ্ত প্রশ্ন (ক, খ)"),
    COMPREHENSION("অনুধাবন", "অনুধাবনমূলক প্রশ্ন"),
    CREATIVE_GD("গ, ঘ", "সৃজনশীল প্রশ্ন (গ, ঘ)")
}

data class ChapterProgress(
    val basic: Boolean = false,
    val shortKq: Boolean = false,
    val comprehension: Boolean = false,
    val creativeGd: Boolean = false
) {
    fun completedCount(): Int =
        (if (basic) 1 else 0) +
            (if (shortKq) 1 else 0) +
            (if (comprehension) 1 else 0) +
            (if (creativeGd) 1 else 0)
}

data class Chapter(
    val id: String,
    val number: String,
    val title: String,
    val estimatedMinutes: Int,
    val tips: String
)

data class Subject(
    val id: String,
    val name: String,
    val shortName: String,
    val chapters: List<Chapter>
)

data class StudyNote(
    val id: String,
    val subjectName: String,
    val chapterTitle: String,
    val partLabel: String,
    val blurtingSummary: String,
    val missedPoints: String,
    val imagePath: String? = null,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class RevisionTask(
    val id: String,
    val noteId: String,
    val subjectName: String,
    val chapterTitle: String,
    val partLabel: String,
    val intervalLabel: String, // "15min", "1d", "3d", "7d", "14d", "30d"
    val dueAtMs: Long,
    val completed: Boolean = false,
    val imagePath: String? = null,
    val blurtingSummary: String = "",
    val missedPoints: String = ""
)

data class StudyMethod(
    val id: String,
    val name: String,
    val origin: String, // "জাপানি", "চাইনিজ", "বিশ্বব্যাপী"
    val tagline: String,
    val bestFor: String,
    val animKey: String,
    val durationHint: String,
    val steps: List<String>,
    val sscTip: String
)

data class ExerciseItem(
    val id: String,
    val name: String,
    val category: String, // "হোম ওয়ার্কআউট", "ইয়োগা", "জলাইন ও ফেস"
    val animKey: String,
    val durationSec: Int,
    val repsText: String,
    val benefit: String,
    val steps: List<String>,
    val noEquipmentNote: String
)

data class AppSettings(
    val examTitle: String = "SSC EXAM",
    val examTargetMs: Long = System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000,
    val totalCountdownDays: Int = 90,
    val quickRevisionMinutes: Int = 15,
    val dailyStudyAlarmEnabled: Boolean = true,
    val dailyStudyAlarmHour: Int = 6,
    val dailyStudyAlarmMinute: Int = 30,
    val dailyWorkoutAlarmEnabled: Boolean = true,
    val dailyWorkoutAlarmHour: Int = 17,
    val dailyWorkoutAlarmMinute: Int = 0,
    val studyStreak: Int = 1,
    val lastActiveDay: String = "",
    val completedWorkoutsToday: Set<String> = emptySet(),
    val workoutDay: String = ""
)
