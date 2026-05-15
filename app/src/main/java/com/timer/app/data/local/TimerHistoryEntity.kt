package com.timer.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "timer_history",
    foreignKeys = [
        ForeignKey(
            entity = TimerEntity::class,
            parentColumns = ["id"],
            childColumns = ["timerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("timerId")]
)
data class TimerHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timerId: Long,
    val triggeredAt: Long,
    val dismissedAt: Long? = null
)
