package com.timer.app.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timer.app.data.local.TimerEntity
import com.timer.app.model.RepeatType
import com.timer.app.ui.theme.Border
import com.timer.app.ui.theme.Primary
import com.timer.app.ui.theme.TextSecondary
import com.timer.app.ui.theme.TextTertiary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    timers: List<TimerEntity> = emptyList(),
    onTimerClick: (Long) -> Unit = {}
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val today = LocalDate.now()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = statusBarTop)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "日历",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Primary,
                modifier = Modifier.clickable { selectedDate = today; currentMonth = YearMonth.now() }
            ) {
                Text(
                    "今天",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        MonthNavigation(
            currentMonth = currentMonth,
            onPrev = { currentMonth = currentMonth.minusMonths(1) },
            onNext = { currentMonth = currentMonth.plusMonths(1) }
        )

        WeekDayHeader()

        CalendarGrid(
            currentMonth = currentMonth,
            selectedDate = selectedDate,
            today = today,
            timers = timers,
            onDateSelected = { selectedDate = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        val dayTimers = getTimersForDate(timers, selectedDate)
        DateSectionHeader(selectedDate, dayTimers.size)

        if (dayTimers.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(dayTimers, key = { it.id }) { timer ->
                    CalendarTimerCard(timer, onClick = { onTimerClick(timer.id) })
                }
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "当天没有闹钟",
                    color = TextTertiary,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun MonthNavigation(
    currentMonth: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrev) {
            Text("‹", fontSize = 22.sp, color = TextSecondary)
        }
        Text(
            "${currentMonth.year}年${currentMonth.monthValue}月",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        IconButton(onClick = onNext) {
            Text("›", fontSize = 22.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun WeekDayHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        val days = listOf("日", "一", "二", "三", "四", "五", "六")
        days.forEach { day ->
            Text(
                day,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(36.dp)
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    timers: List<TimerEntity>,
    onDateSelected: (LocalDate) -> Unit
) {
    val firstDay = currentMonth.atDay(1)
    val dayOfWeekOffset = firstDay.dayOfWeek.value % 7 // Sun=0, Mon=1...Sat=6
    val daysInMonth = currentMonth.lengthOfMonth()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        var dayCounter = 1
        for (week in 0..5) {
            if (dayCounter > daysInMonth) break
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                for (dow in 0..6) {
                    val dayNum = if (week == 0 && dow < dayOfWeekOffset) {
                        null
                    } else if (dayCounter > daysInMonth) {
                        null
                    } else {
                        dayCounter++
                    }

                    val date = dayNum?.let { currentMonth.atDay(it) }
                    val isSelected = date == selectedDate
                    val isToday = date == today
                    val hasAlarms = date != null && getTimersForDate(timers, date).isNotEmpty()

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Primary else Color.Transparent)
                            .clickable(enabled = date != null) { if (date != null) onDateSelected(date) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayNum != null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "$dayNum",
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = when {
                                        isSelected -> Color.White
                                        isToday -> Primary
                                        else -> MaterialTheme.colorScheme.onBackground
                                    },
                                    textAlign = TextAlign.Center
                                )
                                if (hasAlarms && !isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(Primary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateSectionHeader(date: LocalDate, count: Int) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Border)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val dayOfWeek = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.CHINESE)
            Text(
                "${date.monthValue}月${date.dayOfMonth}日 $dayOfWeek",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "${count}个闹钟",
                fontSize = 13.sp,
                color = TextTertiary
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun CalendarTimerCard(
    timer: TimerEntity,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder(enabled = true),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(timer.iconStyle.backgroundColor)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    timer.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    formatTimerSchedule(timer),
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

private fun formatTimerSchedule(timer: TimerEntity): String {
    val timeStr = String.format("%02d:%02d", timer.hour, timer.minute)
    return when (timer.repeatType) {
        RepeatType.DAILY -> "$timeStr · 每天"
        RepeatType.WEEKLY -> {
            val days = timer.weekDays.split(",")
                .mapNotNull { runCatching { DayOfWeek.of(it.trim().toInt()) }.getOrNull() }
            val dayNames = days.map {
                when (it) {
                    DayOfWeek.MONDAY -> "一"
                    DayOfWeek.TUESDAY -> "二"
                    DayOfWeek.WEDNESDAY -> "三"
                    DayOfWeek.THURSDAY -> "四"
                    DayOfWeek.FRIDAY -> "五"
                    DayOfWeek.SATURDAY -> "六"
                    DayOfWeek.SUNDAY -> "日"
                }
            }
            "$timeStr · 每周${dayNames.joinToString("")}"
        }
        RepeatType.MONTHLY -> "$timeStr · 每月${timer.monthDays}日"
        RepeatType.CUSTOM -> "$timeStr · 自定义"
    }
}

private fun getTimersForDate(timers: List<TimerEntity>, date: LocalDate): List<TimerEntity> {
    return timers.filter { timer ->
        if (!timer.isEnabled) return@filter false
        when (timer.repeatType) {
            RepeatType.DAILY -> true
            RepeatType.WEEKLY -> {
                val days = timer.weekDays.split(",")
                    .mapNotNull { runCatching { DayOfWeek.of(it.trim().toInt()) }.getOrNull() }
                date.dayOfWeek in days
            }
            RepeatType.MONTHLY -> {
                val monthDays = timer.monthDays.split(",").mapNotNull { it.trim().toIntOrNull() }
                date.dayOfMonth in monthDays
            }
            RepeatType.CUSTOM -> true
        }
    }
}
