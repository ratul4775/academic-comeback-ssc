package com.academiccomeback.ssc.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.academiccomeback.ssc.MainActivity
import com.academiccomeback.ssc.storage.OfflineStore

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "REVISION ALERT"
        val body = intent.getStringExtra("body") ?: "আগের পড়াটি একবার রিভাইজ দাও!"
        val channelId = intent.getStringExtra("channelId") ?: NotificationHelper.CHANNEL_STUDY
        val notifId = intent.getIntExtra("notifId", (System.currentTimeMillis() and 0x7FFFFFFF).toInt())

        NotificationHelper.createChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setVibrate(longArrayOf(0, 250, 150, 250))
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, notification)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val store = OfflineStore(context)
            val s = store.loadSettings()
            NotificationHelper.scheduleDailyAlarms(context, s)
            val now = System.currentTimeMillis()
            store.loadRevisions()
                .filter { !it.completed && it.dueAtMs > now }
                .forEach { NotificationHelper.scheduleRevisionAlarm(context, it) }
        }
    }
}
