package com.timer.app.ui.settings

import android.content.Context
import android.content.SharedPreferences

class SettingsStore(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("timer_settings", Context.MODE_PRIVATE)

    var notificationEnabled: Boolean
        get() = prefs.getBoolean("notification_enabled", true)
        set(value) = prefs.edit().putBoolean("notification_enabled", value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var volume: Float
        get() = prefs.getFloat("alarm_volume", 0.7f)
        set(value) = prefs.edit().putFloat("alarm_volume", value).apply()

    var ringtoneName: String
        get() = prefs.getString("ringtone_name", null)
            ?: run {
                val defaultUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
                if (defaultUri != null) {
                    val ringtone = android.media.RingtoneManager.getRingtone(context, defaultUri)
                    ringtone?.getTitle(context) ?: "默认闹钟铃声"
                } else {
                    "默认闹钟铃声"
                }
            }
        set(value) = prefs.edit().putString("ringtone_name", value).apply()

    var ringtoneUri: String
        get() = prefs.getString("ringtone_uri", null) ?: ""
        set(value) = prefs.edit().putString("ringtone_uri", value).apply()

    var snoozeMinutes: Int
        get() = prefs.getInt("snooze_minutes", 5)
        set(value) = prefs.edit().putInt("snooze_minutes", value).apply()
}
