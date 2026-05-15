package com.timer.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TimerDao {

    @Query("SELECT * FROM timers ORDER BY hour ASC, minute ASC")
    fun getAllTimers(): Flow<List<TimerEntity>>

    @Query("SELECT * FROM timers WHERE repeatType = :type ORDER BY hour ASC, minute ASC")
    fun getTimersByType(type: String): Flow<List<TimerEntity>>

    @Query("SELECT * FROM timers WHERE isEnabled = 1 ORDER BY hour ASC, minute ASC")
    fun getEnabledTimers(): Flow<List<TimerEntity>>

    @Query("SELECT * FROM timers WHERE isEnabled = 1 ORDER BY hour ASC, minute ASC")
    suspend fun getEnabledTimersSuspend(): List<TimerEntity>

    @Query("SELECT * FROM timers WHERE id = :id")
    suspend fun getTimerById(id: Long): TimerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimer(timer: TimerEntity): Long

    @Update
    suspend fun updateTimer(timer: TimerEntity)

    @Query("UPDATE timers SET isEnabled = :enabled, updatedAt = :timestamp WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM timers WHERE id = :id")
    suspend fun deleteTimer(id: Long)

    @Query("SELECT * FROM timer_history WHERE timerId = :timerId ORDER BY triggeredAt DESC")
    fun getHistoryForTimer(timerId: Long): Flow<List<TimerHistoryEntity>>

    @Query("SELECT * FROM timer_history WHERE timerId = :timerId ORDER BY triggeredAt DESC LIMIT :limit")
    suspend fun getRecentHistory(timerId: Long, limit: Int = 10): List<TimerHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: TimerHistoryEntity)

    @Query("DELETE FROM timer_history WHERE timerId = :timerId")
    suspend fun deleteHistoryForTimer(timerId: Long)
}
