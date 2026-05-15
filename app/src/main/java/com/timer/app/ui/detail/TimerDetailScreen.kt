package com.timer.app.ui.detail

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timer.app.data.local.TimerEntity
import com.timer.app.data.local.TimerHistoryEntity
import com.timer.app.ui.theme.Error
import com.timer.app.ui.theme.Primary
import com.timer.app.ui.theme.TabInactive
import com.timer.app.ui.theme.TextSecondary
import com.timer.app.ui.theme.TextTertiary
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TimerDetailScreen(
    uiState: DetailUiState,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onViewAllHistory: (Long) -> Unit
) {
    val timer = uiState.timer ?: return
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(top = statusBarTop)
    ) {
        DetailNavBar(onBack = onBack, onEdit = { onEdit(timer.id) })

        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeroCard(timer, uiState.countdown, onToggle)
            NextReminderCard(timer, uiState.countdown)
            HistorySection(
                history = uiState.history,
                onViewAll = { onViewAllHistory(timer.id) }
            )
            DeleteButton(onDelete)
            Spacer(modifier = Modifier.height(16.dp + navBarBottom))
        }
    }
}

@Composable
private fun DetailNavBar(onBack: () -> Unit, onEdit: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onBack)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = Color(0xFF2C2C2C),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("返回", color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        TextButton(onClick = onEdit) {
            Icon(Icons.Outlined.Edit, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("编辑", color = Primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun HeroCard(
    timer: TimerEntity,
    countdown: Triple<Long, Long, Long>,
    onToggle: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Primary),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Switch(
                    checked = timer.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Color.White.copy(alpha = 0.4f),
                        uncheckedTrackColor = Color.White.copy(alpha = 0.4f),
                        checkedThumbColor = Color.White,
                        uncheckedThumbColor = Color.White
                    ),
                    modifier = Modifier.height(30.dp)
                )
            }

            Text(
                text = timer.name,
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Repeat,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatRepeatSummary(timer),
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun NextReminderCard(
    timer: TimerEntity,
    countdown: Triple<Long, Long, Long>
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder(enabled = true),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "下次提醒",
                color = TextSecondary,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp
            )
            Text(
                text = formatNextDateTime(timer),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CountdownBlock(countdown.first, "小时", Modifier.weight(1f))
                CountdownBlock(countdown.second, "分钟", Modifier.weight(1f))
                CountdownBlock(countdown.third, "秒", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CountdownBlock(value: Long, unit: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = TabInactive,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Text(
                text = String.format("%02d", value),
                color = Primary,
                style = MaterialTheme.typography.displaySmall,
                letterSpacing = (-0.5).sp
            )
            Text(unit, color = TextTertiary, fontWeight = FontWeight.Medium, fontSize = 11.sp)
        }
    }
}

@Composable
private fun HistorySection(
    history: List<TimerHistoryEntity>,
    onViewAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "提醒记录",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "查看全部",
                color = Primary,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                modifier = Modifier.clickable(onClick = onViewAll)
            )
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = CardDefaults.outlinedCardBorder(enabled = true)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                history.take(3).forEachIndexed { index, record ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color.White)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                formatHistoryDate(record.triggeredAt),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            "已提醒",
                            color = Color(0xFF5A9E6F),
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }

                if (history.isEmpty()) {
                    Text(
                        "暂无记录",
                        color = TextTertiary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeleteButton(onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = CardDefaults.outlinedCardBorder(enabled = true),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDelete)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Delete, contentDescription = null, tint = Error, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("删除提醒", color = Error, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}

private fun formatRepeatSummary(timer: TimerEntity): String {
    val timeStr = String.format("%02d:%02d", timer.hour, timer.minute)
    return when (timer.repeatType) {
        com.timer.app.model.RepeatType.DAILY -> "每天 $timeStr"
        com.timer.app.model.RepeatType.WEEKLY -> "每周 $timeStr"
        com.timer.app.model.RepeatType.MONTHLY -> "每月 $timeStr"
        com.timer.app.model.RepeatType.CUSTOM -> "自定义 $timeStr"
    }
}

private fun formatNextDateTime(timer: TimerEntity): String {
    val now = LocalDateTime.now()
    val target = java.time.LocalTime.of(timer.hour, timer.minute)

    val next = when (timer.repeatType) {
        com.timer.app.model.RepeatType.DAILY -> {
            val today = LocalDateTime.of(now.toLocalDate(), target)
            if (today.isAfter(now)) today else LocalDateTime.of(now.toLocalDate().plusDays(1), target)
        }
        else -> {
            val today = LocalDateTime.of(now.toLocalDate(), target)
            if (today.isAfter(now)) today else LocalDateTime.of(now.toLocalDate().plusDays(1), target)
        }
    }

    val daysUntil = java.time.temporal.ChronoUnit.DAYS.between(now.toLocalDate(), next.toLocalDate())
    val dayLabel = when {
        daysUntil == 0L -> "今天"
        daysUntil == 1L -> "明天"
        else -> ""
    }
    val weekDay = when (next.dayOfWeek) {
        java.time.DayOfWeek.MONDAY -> "周一"
        java.time.DayOfWeek.TUESDAY -> "周二"
        java.time.DayOfWeek.WEDNESDAY -> "周三"
        java.time.DayOfWeek.THURSDAY -> "周四"
        java.time.DayOfWeek.FRIDAY -> "周五"
        java.time.DayOfWeek.SATURDAY -> "周六"
        java.time.DayOfWeek.SUNDAY -> "周日"
    }
    val timeStr = DateTimeFormatter.ofPattern("HH:mm").format(next)

    return buildString {
        if (dayLabel.isNotEmpty()) append(dayLabel).append(" ")
        append(weekDay).append(" ").append(timeStr)
    }
}

private fun formatHistoryDate(timestamp: Long): String {
    val dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault())
    val now = LocalDateTime.now()
    val daysDiff = java.time.temporal.ChronoUnit.DAYS.between(dateTime.toLocalDate(), now.toLocalDate())

    return when {
        daysDiff == 0L -> "今天 " + DateTimeFormatter.ofPattern("HH:mm").format(dateTime)
        daysDiff == 1L -> "昨天 " + DateTimeFormatter.ofPattern("HH:mm").format(dateTime)
        else -> DateTimeFormatter.ofPattern("M月d日 HH:mm").format(dateTime)
    }
}
