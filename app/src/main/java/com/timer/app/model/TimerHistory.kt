package com.timer.app.model

import java.time.LocalDateTime

data class TimerHistory(
    val id: Long = 0,
    val timerId: Long,
    val triggeredAt: LocalDateTime,
    val dismissedAt: LocalDateTime? = null
)
