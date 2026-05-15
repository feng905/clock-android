package com.timer.app.ui.settings

import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timer.app.ui.theme.Border
import com.timer.app.ui.theme.Primary
import com.timer.app.ui.theme.TextTertiary

@Composable
fun SettingsScreen() {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }

    var notificationEnabled by remember { mutableStateOf(store.notificationEnabled) }
    var vibrationEnabled by remember { mutableStateOf(store.vibrationEnabled) }
    var volume by remember { mutableFloatStateOf(store.volume) }
    var ringtoneName by remember { mutableStateOf(store.ringtoneName) }
    var snoozeMinutes by remember { mutableStateOf(store.snoozeMinutes) }

    val ringtoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.getParcelableExtra<Uri>(
            RingtoneManager.EXTRA_RINGTONE_PICKED_URI
        )
        if (uri != null) {
            val ringtone = RingtoneManager.getRingtone(context, uri)
            val name = ringtone?.getTitle(context) ?: "自定义铃声"
            ringtoneName = name
            store.ringtoneName = name
            store.ringtoneUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = statusBarTop)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "设置",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionLabel("通用")

            SettingsToggleCard(
                title = "闹钟通知",
                subtitle = "允许发送闹钟提醒通知",
                checked = notificationEnabled,
                onCheckedChange = {
                    notificationEnabled = it
                    store.notificationEnabled = it
                }
            )

            SettingsToggleCard(
                title = "振动",
                subtitle = "闹钟响铃时振动",
                checked = vibrationEnabled,
                onCheckedChange = {
                    vibrationEnabled = it
                    store.vibrationEnabled = it
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
            SectionLabel("铃声")

            SettingsNavCard(
                title = "默认铃声",
                subtitle = ringtoneName,
                onClick = {
                    val existingUri = store.ringtoneUri
                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "选择闹钟铃声")
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                        if (existingUri.isNotEmpty()) {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(existingUri))
                        }
                    }
                    ringtoneLauncher.launch(intent)
                }
            )

            VolumeCard(
                volume = volume,
                onVolumeChange = {
                    volume = it
                    store.volume = it
                }
            )

            SettingsNavCard(
                title = "贪睡时间",
                subtitle = "${snoozeMinutes}分钟",
                onClick = {
                    val newMinutes = when (snoozeMinutes) {
                        5 -> 10; 10 -> 15; 15 -> 3; 3 -> 5; else -> 5
                    }
                    snoozeMinutes = newMinutes
                    store.snoozeMinutes = newMinutes
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
            SectionLabel("其他")

            SettingsNavCard(
                title = "通知权限",
                subtitle = "前往系统设置管理通知权限",
                onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    context.startActivity(intent)
                }
            )

            SettingsNavCard(
                title = "闹钟权限",
                subtitle = "允许设置精确闹钟",
                onClick = {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                }
            )

            SettingsNavCard(
                title = "关于",
                subtitle = "周期闹钟 v1.0.0",
                onClick = {}
            )
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = TextTertiary,
        modifier = Modifier.padding(bottom = 4.dp)
    )
}

@Composable
private fun SettingsToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder(enabled = true),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, color = TextTertiary, fontSize = 13.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Primary,
                    uncheckedTrackColor = Color(0xFFD0CCC4),
                    checkedThumbColor = Color.White,
                    uncheckedThumbColor = Color.White
                ),
                modifier = Modifier.height(30.dp)
            )
        }
    }
}

@Composable
private fun SettingsNavCard(
    title: String,
    subtitle: String,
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, color = TextTertiary, fontSize = 13.sp)
            }
            Text("›", fontSize = 20.sp, color = TextTertiary)
        }
    }
}

@Composable
private fun VolumeCard(
    volume: Float,
    onVolumeChange: (Float) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder(enabled = true),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "闹钟音量",
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                colors = SliderDefaults.colors(
                    thumbColor = Primary,
                    activeTrackColor = Primary,
                    inactiveTrackColor = Border
                )
            )
        }
    }
}
