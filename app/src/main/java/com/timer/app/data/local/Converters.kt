package com.timer.app.data.local

import androidx.room.TypeConverter
import com.timer.app.model.IconStyle
import com.timer.app.model.RepeatType

class Converters {

    @TypeConverter
    fun fromRepeatType(value: RepeatType): String = value.name

    @TypeConverter
    fun toRepeatType(value: String): RepeatType = RepeatType.valueOf(value)

    @TypeConverter
    fun fromIconStyle(value: IconStyle): String = value.name

    @TypeConverter
    fun toIconStyle(value: String): IconStyle = IconStyle.valueOf(value)
}
