package com.timer.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.timer.app.data.local.TimerEntity
import com.timer.app.model.RepeatType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun schedule(timer: TimerEntity) {
        if (!timer.isEnabled) {
            cancel(timer.id)
            return
        }

        val nextTrigger = calculateNextTrigger(timer) ?: return

        val pendingIntent = createPendingIntent(timer)
        val triggerMillis = nextTrigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerMillis,
            pendingIntent
        )
    }

    fun cancel(timerId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            timerId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        )
        pendingIntent?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    fun rescheduleAll(timers: List<TimerEntity>) {
        timers.filter { it.isEnabled }.forEach { schedule(it) }
    }

    private fun calculateNextTrigger(timer: TimerEntity): LocalDateTime? {
        val now = LocalDateTime.now()
        val targetTime = LocalTime.of(timer.hour, timer.minute)

        return when (timer.repeatType) {
            RepeatType.DAILY -> {
                val todayTrigger = LocalDateTime.of(now.toLocalDate(), targetTime)
                if (todayTrigger.isAfter(now)) todayTrigger
                else LocalDateTime.of(now.toLocalDate().plusDays(1), targetTime)
            }

            RepeatType.WEEKLY -> {
                val weekDays = parseWeekDays(timer.weekDays)
                if (weekDays.isEmpty()) return null
                findNextWeekDay(now, targetTime, weekDays)
            }

            RepeatType.MONTHLY -> {
                val monthDays = parseMonthDays(timer.monthDays)
                if (monthDays.isEmpty()) return null
                findNextMonthDay(now, targetTime, monthDays)
            }

            RepeatType.CUSTOM -> {
                val todayTrigger = LocalDateTime.of(now.toLocalDate(), targetTime)
                if (todayTrigger.isAfter(now)) todayTrigger
                else LocalDateTime.of(now.toLocalDate().plusDays(1), targetTime)
            }
        }
    }

    private fun findNextWeekDay(
        now: LocalDateTime,
        targetTime: LocalTime,
        weekDays: List<DayOfWeek>
    ): LocalDateTime {
        for (offset in 0..7) {
            val date = now.toLocalDate().plusDays(offset.toLong())
            val trigger = LocalDateTime.of(date, targetTime)
            if (trigger.isAfter(now) && date.dayOfWeek in weekDays) {
                return trigger
            }
        }
        return LocalDateTime.of(now.toLocalDate().plusDays(1), targetTime)
    }

    private fun findNextMonthDay(
        now: LocalDateTime,
        targetTime: LocalTime,
        monthDays: List<Int>
    ): LocalDateTime? {
        for (monthOffset in 0..12) {
            val baseDate = now.toLocalDate().plusMonths(monthOffset.toLong())
            for (day in monthDays.sorted()) {
                val safeDay = minOf(day, baseDate.lengthOfMonth())
                val date = LocalDate.of(baseDate.year, baseDate.month, safeDay)
                val trigger = LocalDateTime.of(date, targetTime)
                if (trigger.isAfter(now)) return trigger
            }
        }
        return null
    }

    private fun createPendingIntent(timer: TimerEntity): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_TRIGGER
            putExtra(EXTRA_TIMER_ID, timer.id)
            putExtra(AlarmReceiver.EXTRA_TIMER_NAME, timer.name)
            putExtra(AlarmReceiver.EXTRA_TIMER_NOTE, timer.note)
        }
        return PendingIntent.getBroadcast(
            context,
            timer.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun parseWeekDays(days: String): List<DayOfWeek> {
        if (days.isBlank()) return emptyList()
        return days.split(",").mapNotNull { runCatching { DayOfWeek.of(it.trim().toInt()) }.getOrNull() }
    }

    private fun parseMonthDays(days: String): List<Int> {
        if (days.isBlank()) return emptyList()
        return days.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    companion object {
        const val ACTION_TRIGGER = "com.timer.app.ALARM_TRIGGER"
        const val EXTRA_TIMER_ID = "timer_id"
    }
}
