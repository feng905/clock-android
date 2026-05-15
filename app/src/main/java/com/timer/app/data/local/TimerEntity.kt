package com.timer.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.timer.app.model.IconStyle
import com.timer.app.model.RepeatType

@Entity(
    tableName = "timers",
    indices = [Index("isEnabled")]
)
data class TimerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val repeatType: RepeatType,
    val weekDays: String = "",
    val monthDays: String = "",
    val customRule: String = "",
    val hour: Int,
    val minute: Int,
    val ringtoneName: String = "默认铃声",
    val ringtoneUri: String = "",
    val note: String = "",
    val iconStyle: IconStyle = IconStyle.GREEN,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
