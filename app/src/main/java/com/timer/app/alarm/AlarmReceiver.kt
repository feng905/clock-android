package com.timer.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.timer.app.R
import com.timer.app.data.local.TimerDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()

        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON" -> {
                rescheduleAll(context, pendingResult)
                return
            }
        }

        val timerId = intent.getLongExtra(AlarmScheduler.EXTRA_TIMER_ID, -1)
        if (timerId == -1L) {
            pendingResult.finish()
            return
        }

        val timerName = intent.getStringExtra(EXTRA_TIMER_NAME).orEmpty()
        val timerNote = intent.getStringExtra(EXTRA_TIMER_NOTE).orEmpty()

        if (timerName.isNotEmpty()) {
            showNotification(context, timerId.toInt(), timerName, timerNote)
            launchAlarmActivity(context, timerId, timerName, timerNote)
            rescheduleNext(context, timerId, pendingResult)
        } else {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val dao = TimerDatabase.getInstance(context).timerDao()
                    val timer = dao.getTimerById(timerId)
                    if (timer != null) {
                        withContext(Dispatchers.Main) {
                            showNotification(context, timer.id.toInt(), timer.name, timer.note)
                            launchAlarmActivity(context, timer.id, timer.name, timer.note)
                        }
                        AlarmScheduler(context).schedule(timer)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private fun rescheduleAll(context: Context, pendingResult: PendingResult) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = TimerDatabase.getInstance(context).timerDao()
                val scheduler = AlarmScheduler(context)
                val timers = dao.getEnabledTimersSuspend()
                timers.forEach { scheduler.schedule(it) }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun rescheduleNext(context: Context, timerId: Long, pendingResult: PendingResult) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = TimerDatabase.getInstance(context).timerDao()
                val timer = dao.getTimerById(timerId)
                if (timer != null) {
                    AlarmScheduler(context).schedule(timer)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun launchAlarmActivity(
        context: Context,
        timerId: Long,
        name: String,
        note: String
    ) {
        val alarmIntent = Intent(context, AlarmActivity::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_TIMER_ID, timerId)
            putExtra(AlarmActivity.EXTRA_TIMER_NAME, name)
            putExtra(AlarmActivity.EXTRA_TIMER_NOTE, note)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(alarmIntent)
    }

    private fun showNotification(
        context: Context,
        id: Int,
        title: String,
        text: String
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannel(notificationManager)

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val fullScreenIntent = Intent(context, AlarmActivity::class.java).apply {
            putExtra(AlarmScheduler.EXTRA_TIMER_ID, id.toLong())
            putExtra(AlarmActivity.EXTRA_TIMER_NAME, title)
            putExtra(AlarmActivity.EXTRA_TIMER_NOTE, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val fullScreenPendingIntent = android.app.PendingIntent.getActivity(
            context, id, fullScreenIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text.ifBlank { "闹钟响了！" })
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setSound(alarmSound)
            .setDefaults(NotificationCompat.DEFAULT_VIBRATE)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .build()

        notificationManager.notify(id, notification)
    }

    private fun createChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                "闹钟提醒",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "周期性闹钟提醒"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    audioAttributes
                )
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "timer_reminder"
        const val EXTRA_TIMER_NAME = "timer_name"
        const val EXTRA_TIMER_NOTE = "timer_note"
    }
}
