package com.timer.app

import android.app.Application
import com.timer.app.data.local.TimerDatabase
import com.timer.app.data.repository.TimerRepository

class TimerApplication : Application() {
    val database by lazy { TimerDatabase.getInstance(this) }
    val repository by lazy { TimerRepository(database.timerDao()) }
}
