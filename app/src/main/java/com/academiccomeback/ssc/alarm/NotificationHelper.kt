package com.academiccomeback.ssc.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.academiccomeback.ssc.model.AppSettings
import com.academiccomeback.ssc.model.RevisionTask
import com.academiccomeback.ssc.model.StudyNote
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_STUDY = "study_reminders"
    const val CHANNEL_ALARM = "daily_alarms"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val studyChannel = NotificationChannel(
                CHANNEL_STUDY,
                "রিভিশন রিমাইন্ডার",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "১৫ মিনিট ও ১-৩-৭-৩০ দিনের স্পেসড রিপিটিশন অ্যালার্ম"
                enableVibration(true)
            }
            val alarmChannel = NotificationChannel(
                CHANNEL_ALARM,
                "দৈনিক অ্যালার্ম",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "প্রতিদিনের পড়াশোনা ও ফিটনেস অ্যালার্ম"
                enableVibration(true)
            }
            nm.createNotificationChannel(studyChannel)
            nm.createNotificationChannel(alarmChannel)
        }
    }

    private fun scheduleExactOrInexact(
        context: Context,
        triggerAtMs: Long,
        requestCode: Int,
        title: String,
        body: String,
        channelId: String
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("body", body)
            putExtra("channelId", channelId)
            putExtra("notifId", requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }
        }.onFailure {
            am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }
    }

    fun scheduleRevisionAlarm(context: Context, task: RevisionTask) {
        val label = when (task.intervalLabel) {
            "15min" -> "১৫ মিঃ কুইক রিভিশন"
            "1d" -> "১ম দিন রিভিশন"
            "3d" -> "৩য় দিন রিভিশন"
            "7d" -> "৭ম দিন রিভিশন"
            "14d" -> "১৪তম দিন রিভিশন"
            "30d" -> "৩০তম দিন রিভিশন"
            else -> "রিভিশন অ্যালার্ম"
        }
        scheduleExactOrInexact(
            context = context,
            triggerAtMs = task.dueAtMs,
            requestCode = task.id.hashCode(),
            title = "● $label // ${task.subjectName}",
            body = "${task.chapterTitle} (${task.partLabel}) — গতকালের নোটটি দ্রুত একবার রিভাইজ দাও।",
            channelId = CHANNEL_STUDY
        )
    }

    fun scheduleSpacedRepetitionForNote(
        context: Context,
        note: StudyNote,
        quickMinutes: Int
    ): List<RevisionTask> {
        val now = System.currentTimeMillis()
        val intervals = listOf(
            "15min" to quickMinutes * 60_000L,
            "1d" to 1L * 86_400_000L,
            "3d" to 3L * 86_400_000L,
            "7d" to 7L * 86_400_000L,
            "14d" to 14L * 86_400_000L,
            "30d" to 30L * 86_400_000L
        )
        return intervals.map { (label, delayMs) ->
            val task = RevisionTask(
                id = "rev_${note.id}_$label",
                noteId = note.id,
                subjectName = note.subjectName,
                chapterTitle = note.chapterTitle,
                partLabel = note.partLabel,
                intervalLabel = label,
                dueAtMs = now + delayMs,
                completed = false,
                imagePath = note.imagePath,
                blurtingSummary = note.blurtingSummary,
                missedPoints = note.missedPoints
            )
            scheduleRevisionAlarm(context, task)
            task
        }
    }

    fun scheduleQuickReminder(
        context: Context,
        subjectName: String,
        chapterTitle: String,
        minutes: Int
    ) {
        val triggerMs = System.currentTimeMillis() + minutes * 60_000L
        scheduleExactOrInexact(
            context = context,
            triggerAtMs = triggerMs,
            requestCode = (subjectName + chapterTitle + minutes).hashCode(),
            title = "● ${minutes}M QUICK REVISION",
            body = "$subjectName — \"$chapterTitle\" এর নোটের ছবিটা একবার দেখে নাও!",
            channelId = CHANNEL_STUDY
        )
    }

    fun scheduleDailyAlarms(context: Context, settings: AppSettings) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        fun setDaily(reqCode: Int, enabled: Boolean, hour: Int, min: Int, title: String, body: String) {
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("title", title)
                putExtra("body", body)
                putExtra("channelId", CHANNEL_ALARM)
                putExtra("notifId", reqCode)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (!enabled) {
                am.cancel(pi)
                return
            }
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, min)
                set(Calendar.SECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            am.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        }

        setDaily(
            reqCode = 9001,
            enabled = settings.dailyStudyAlarmEnabled,
            hour = settings.dailyStudyAlarmHour,
            min = settings.dailyStudyAlarmMinute,
            title = "● STUDY MISSION // START",
            body = "আজকের SSC টার্গেট শুরু করো — মাত্র ৫ মিনিট কাইজেন দিয়ে বসে যাও।"
        )
        setDaily(
            reqCode = 9002,
            enabled = settings.dailyWorkoutAlarmEnabled,
            hour = settings.dailyWorkoutAlarmHour,
            min = settings.dailyWorkoutAlarmMinute,
            title = "● FITNESS & JAWLINE // 15 MIN",
            body = "হোম ওয়ার্কআউট, ইয়োগা ও জলাইন ব্যায়াম করে মন ও শরীর সতেজ করো।"
        )
    }
}
