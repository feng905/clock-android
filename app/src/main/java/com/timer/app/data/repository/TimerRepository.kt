package com.timer.app.data.repository

import com.timer.app.data.local.TimerDao
import com.timer.app.data.local.TimerEntity
import com.timer.app.data.local.TimerHistoryEntity
import com.timer.app.model.RepeatType
import kotlinx.coroutines.flow.Flow

class TimerRepository(private val timerDao: TimerDao) {

    fun getAllTimers(): Flow<List<TimerEntity>> = timerDao.getAllTimers()

    fun getTimersByType(type: RepeatType): Flow<List<TimerEntity>> =
        timerDao.getTimersByType(type.name)

    fun getEnabledTimers(): Flow<List<TimerEntity>> = timerDao.getEnabledTimers()

    suspend fun getTimerById(id: Long): TimerEntity? = timerDao.getTimerById(id)

    suspend fun insertTimer(timer: TimerEntity): Long = timerDao.insertTimer(timer)

    suspend fun updateTimer(timer: TimerEntity) = timerDao.updateTimer(timer)

    suspend fun setEnabled(id: Long, enabled: Boolean) = timerDao.setEnabled(id, enabled)

    suspend fun deleteTimer(id: Long) {
        timerDao.deleteHistoryForTimer(id)
        timerDao.deleteTimer(id)
    }

    fun getHistoryForTimer(timerId: Long): Flow<List<TimerHistoryEntity>> =
        timerDao.getHistoryForTimer(timerId)

    suspend fun getRecentHistory(timerId: Long, limit: Int = 10): List<TimerHistoryEntity> =
        timerDao.getRecentHistory(timerId, limit)

    suspend fun recordTrigger(timerId: Long) {
        timerDao.insertHistory(
            TimerHistoryEntity(timerId = timerId, triggeredAt = System.currentTimeMillis())
        )
    }
}
