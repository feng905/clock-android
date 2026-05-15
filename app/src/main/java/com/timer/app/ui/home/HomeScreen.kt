package com.timer.app.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timer.app.data.local.TimerEntity
import com.timer.app.model.RepeatType
import com.timer.app.ui.theme.Error
import com.timer.app.ui.theme.Primary
import com.timer.app.ui.theme.TabInactive
import com.timer.app.ui.theme.TextSecondary
import com.timer.app.ui.theme.TextTertiary
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onFilterChanged: (RepeatType?) -> Unit,
    onToggleTimer: (Long, Boolean) -> Unit,
    onTimerClick: (Long) -> Unit,
    onCreateClick: () -> Unit
) {
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(top = statusBarPadding.calculateTopPadding())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            HeaderRow(
                onSearchClick = { onFilterChanged(null) },
                onBellClick = { /* TODO: notification list */ }
            )
            Spacer(modifier = Modifier.height(16.dp))

            FilterBar(
                selectedFilter = uiState.selectedFilter,
                onFilterChanged = onFilterChanged
            )

            TimerList(
                timers = uiState.timers,
                onToggle = onToggleTimer,
                onClick = onTimerClick
            )
        }

        FloatingActionButton(
            onClick = onCreateClick,
            containerColor = Primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 24.dp,
                    bottom = 100.dp + navBarPadding.calculateBottomPadding()
                )
                .size(56.dp),
            shape = CircleShape
        ) {
            Icon(Icons.Filled.Add, contentDescription = "新建提醒", modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun HeaderRow(
    onSearchClick: () -> Unit,
    onBellClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "我的闹钟",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TabInactive,
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = onSearchClick) {
                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = "搜索",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TabInactive,
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(onClick = onBellClick) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = "通知",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterBar(
    selectedFilter: RepeatType?,
    onFilterChanged: (RepeatType?) -> Unit
) {
    val filters = listOf(null to "全部") + RepeatType.entries.map { it to it.label }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { (type, label) ->
            val isSelected = selectedFilter == type
            val bgColor by animateColorAsState(
                if (isSelected) Primary else TabInactive, label = "filter"
            )
            val textColor by animateColorAsState(
                if (isSelected) Color.White else TextSecondary, label = "text"
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = bgColor,
                modifier = Modifier.clickable { onFilterChanged(type) }
            ) {
                Text(
                    text = label,
                    color = textColor,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
private fun TimerList(
    timers: List<TimerEntity>,
    onToggle: (Long, Boolean) -> Unit,
    onClick: (Long) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(timers, key = { it.id }) { timer ->
            TimerCard(
                timer = timer,
                onToggle = { onToggle(timer.id, it) },
                onClick = { onClick(timer.id) }
            )
        }

        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

@Composable
private fun TimerCard(
    timer: TimerEntity,
    onToggle: (Boolean) -> Unit,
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
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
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
                    Column {
                        Text(
                            text = timer.name,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = formatRepeatInfo(timer),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Switch(
                    checked = timer.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Primary,
                        uncheckedTrackColor = Color(0xFFD0CCC4),
                        checkedThumbColor = Color.White,
                        uncheckedThumbColor = Color.White
                    ),
                    modifier = Modifier.height(30.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = if (timer.isEnabled) TextTertiary else Error,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (timer.isEnabled) formatNextTrigger(timer) else "已暂停",
                        color = if (timer.isEnabled) TextTertiary else Error,
                        fontSize = 12.sp,
                        fontWeight = if (!timer.isEnabled) FontWeight.Medium else FontWeight.Normal
                    )
                }
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "详情",
                    tint = TextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun formatRepeatInfo(timer: TimerEntity): String {
    val timeStr = String.format("%02d:%02d", timer.hour, timer.minute)
    return when (timer.repeatType) {
        RepeatType.DAILY -> "每天 $timeStr"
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
            "每周${dayNames.joinToString("")} $timeStr"
        }
        RepeatType.MONTHLY -> "每月${timer.monthDays}日 $timeStr"
        RepeatType.CUSTOM -> "自定义 $timeStr"
    }
}

private fun formatNextTrigger(timer: TimerEntity): String {
    val now = LocalDateTime.now()
    val next = calculateNext(trigger = timer) ?: return "无下次提醒"

    val daysUntil = ChronoUnit.DAYS.between(now.toLocalDate(), next.toLocalDate())
    val timeStr = DateTimeFormatter.ofPattern("HH:mm").format(next)

    val relative = when {
        daysUntil == 0L -> "今天"
        daysUntil == 1L -> "明天"
        daysUntil < 7L -> {
            when (next.dayOfWeek) {
                DayOfWeek.MONDAY -> "周一"
                DayOfWeek.TUESDAY -> "周二"
                DayOfWeek.WEDNESDAY -> "周三"
                DayOfWeek.THURSDAY -> "周四"
                DayOfWeek.FRIDAY -> "周五"
                DayOfWeek.SATURDAY -> "周六"
                DayOfWeek.SUNDAY -> "周日"
            }
        }
        else -> DateTimeFormatter.ofPattern("M月d日").format(next)
    }
    return "下次提醒: $relative $timeStr"
}

private fun calculateNext(trigger: TimerEntity): LocalDateTime? {
    val now = LocalDateTime.now()
    val targetTime = java.time.LocalTime.of(trigger.hour, trigger.minute)

    return when (trigger.repeatType) {
        RepeatType.DAILY -> {
            val today = LocalDateTime.of(now.toLocalDate(), targetTime)
            if (today.isAfter(now)) today
            else LocalDateTime.of(now.toLocalDate().plusDays(1), targetTime)
        }
        RepeatType.WEEKLY -> {
            val days = trigger.weekDays.split(",")
                .mapNotNull { runCatching { DayOfWeek.of(it.trim().toInt()) }.getOrNull() }
            if (days.isEmpty()) return null
            for (offset in 0..7L) {
                val date = now.toLocalDate().plusDays(offset)
                val candidate = LocalDateTime.of(date, targetTime)
                if (candidate.isAfter(now) && date.dayOfWeek in days) return candidate
            }
            null
        }
        RepeatType.MONTHLY -> {
            val monthDays = trigger.monthDays.split(",").mapNotNull { it.trim().toIntOrNull() }
            if (monthDays.isEmpty()) return null
            for (monthOffset in 0..12L) {
                val base = now.toLocalDate().plusMonths(monthOffset)
                for (day in monthDays.sorted()) {
                    val safeDay = minOf(day, base.lengthOfMonth())
                    val date = java.time.LocalDate.of(base.year, base.month, safeDay)
                    val candidate = LocalDateTime.of(date, targetTime)
                    if (candidate.isAfter(now)) return candidate
                }
            }
            null
        }
        RepeatType.CUSTOM -> {
            val today = LocalDateTime.of(now.toLocalDate(), targetTime)
            if (today.isAfter(now)) today
            else LocalDateTime.of(now.toLocalDate().plusDays(1), targetTime)
        }
    }
}
