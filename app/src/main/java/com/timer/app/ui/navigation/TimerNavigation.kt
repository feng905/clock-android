package com.timer.app.ui.navigation

import android.content.Intent
import android.media.RingtoneManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.timer.app.alarm.AlarmScheduler
import com.timer.app.data.repository.TimerRepository
import com.timer.app.ui.calendar.CalendarScreen
import com.timer.app.ui.create.CreateTimerScreen
import com.timer.app.ui.create.CreateTimerViewModel
import com.timer.app.ui.detail.TimerDetailScreen
import com.timer.app.ui.detail.TimerDetailViewModel
import com.timer.app.ui.home.HomeScreen
import com.timer.app.ui.home.HomeViewModel
import com.timer.app.ui.settings.SettingsScreen
import com.timer.app.ui.theme.Primary
import com.timer.app.ui.theme.TextSecondary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun TimerNavigation(repository: TimerRepository, alarmScheduler: AlarmScheduler) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentTab = when (currentRoute) {
        "home" -> 0
        "calendar" -> 1
        "settings" -> 2
        else -> -1
    }

    val showTabBar = currentRoute in listOf("home", "calendar", "settings")

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = navController, startDestination = "home") {

            composable("home") {
                val viewModel: HomeViewModel = viewModel { HomeViewModel(repository) }
                val uiState by viewModel.uiState.collectAsState()

                HomeScreen(
                    uiState = uiState,
                    onFilterChanged = viewModel::selectFilter,
                    onToggleTimer = { id, enabled ->
                        viewModel.toggleTimer(id, enabled)
                        if (!enabled) alarmScheduler.cancel(id)
                    },
                    onTimerClick = { id -> navController.navigate("detail/$id") },
                    onCreateClick = { navController.navigate("create") }
                )
            }

            composable("calendar") {
                val homeViewModel: HomeViewModel = viewModel { HomeViewModel(repository) }
                val homeState by homeViewModel.uiState.collectAsState()
                CalendarScreen(
                    timers = homeState.timers.filter { it.isEnabled },
                    onTimerClick = { id -> navController.navigate("detail/$id") }
                )
            }

            composable("settings") {
                SettingsScreen()
            }

            composable("create") {
                val viewModel: CreateTimerViewModel = viewModel { CreateTimerViewModel(repository) }
                val uiState by viewModel.uiState.collectAsState()

                val ringtoneLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    val uri = result.data?.getParcelableExtra<android.net.Uri>(
                        RingtoneManager.EXTRA_RINGTONE_PICKED_URI
                    )
                    if (uri != null) {
                        val ringtone = RingtoneManager.getRingtone(navController.context, uri)
                        val name = ringtone?.getTitle(navController.context) ?: "自定义铃声"
                        viewModel.setRingtone(name, uri.toString())
                    }
                }

                CreateTimerScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onNameChange = viewModel::setName,
                    onRepeatTypeChange = viewModel::setRepeatType,
                    onWeekDayToggle = viewModel::toggleWeekDay,
                    onHourChange = viewModel::setHour,
                    onMinuteChange = viewModel::setMinute,
                    onNoteChange = viewModel::setNote,
                    onRingtoneClick = {
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "选择闹钟铃声")
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                        }
                        ringtoneLauncher.launch(intent)
                    },
                    onSave = {
                        viewModel.save()
                        val savedId = viewModel.uiState.value.savedId ?: return@CreateTimerScreen
                        scheduleAfterSave(repository, alarmScheduler, savedId)
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = "detail/{timerId}",
                arguments = listOf(navArgument("timerId") { type = NavType.LongType })
            ) { entry ->
                val timerId = entry.arguments?.getLong("timerId") ?: return@composable
                val viewModel: TimerDetailViewModel = viewModel {
                    TimerDetailViewModel(repository, timerId)
                }
                val uiState by viewModel.uiState.collectAsState()
                TimerDetailScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate("edit/$id") },
                    onToggle = { enabled ->
                        viewModel.toggleEnabled(enabled)
                        if (!enabled) alarmScheduler.cancel(timerId)
                        else scheduleAfterSave(repository, alarmScheduler, timerId)
                    },
                    onDelete = {
                        viewModel.delete()
                        alarmScheduler.cancel(timerId)
                        navController.popBackStack()
                    },
                    onViewAllHistory = {}
                )
            }

            composable(
                route = "edit/{timerId}",
                arguments = listOf(navArgument("timerId") { type = NavType.LongType })
            ) { entry ->
                val timerId = entry.arguments?.getLong("timerId") ?: return@composable
                val viewModel: CreateTimerViewModel = viewModel {
                    CreateTimerViewModel(repository).also { it.loadTimer(timerId) }
                }
                val uiState by viewModel.uiState.collectAsState()

                val ringtoneLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    val uri = result.data?.getParcelableExtra<android.net.Uri>(
                        RingtoneManager.EXTRA_RINGTONE_PICKED_URI
                    )
                    if (uri != null) {
                        val ringtone = RingtoneManager.getRingtone(navController.context, uri)
                        val name = ringtone?.getTitle(navController.context) ?: "自定义铃声"
                        viewModel.setRingtone(name, uri.toString())
                    }
                }

                CreateTimerScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onNameChange = viewModel::setName,
                    onRepeatTypeChange = viewModel::setRepeatType,
                    onWeekDayToggle = viewModel::toggleWeekDay,
                    onHourChange = viewModel::setHour,
                    onMinuteChange = viewModel::setMinute,
                    onNoteChange = viewModel::setNote,
                    onRingtoneClick = {
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "选择闹钟铃声")
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                        }
                        ringtoneLauncher.launch(intent)
                    },
                    onSave = {
                        viewModel.save()
                        val savedId = viewModel.uiState.value.savedId ?: return@CreateTimerScreen
                        scheduleAfterSave(repository, alarmScheduler, savedId)
                        navController.popBackStack()
                    }
                )
            }
        }

        if (showTabBar) {
            val navBarPadding = WindowInsets.navigationBars.asPaddingValues()
            BottomTabBar(
                currentTab = currentTab,
                onTabChanged = { tab ->
                    when (tab) {
                        0 -> navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                        1 -> navController.navigate("calendar") {
                            popUpTo("home") { inclusive = false }
                        }
                        2 -> navController.navigate("settings") {
                            popUpTo("home") { inclusive = false }
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = navBarPadding.calculateBottomPadding())
            )
        }
    }
}

@Composable
private fun BottomTabBar(
    currentTab: Int,
    onTabChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        Triple(Icons.Outlined.Notifications, "闹钟", Primary),
        Triple(Icons.Outlined.CalendarMonth, "日历", TextSecondary),
        Triple(Icons.Outlined.Settings, "设置", TextSecondary)
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = CardDefaults.outlinedCardBorder(enabled = true),
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            tabs.forEachIndexed { index, (icon, label, _) ->
                val isSelected = index == currentTab
                val tint = if (isSelected) Primary else TextSecondary

                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTabChanged(index) }
                        .padding(vertical = 4.dp)
                ) {
                    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        color = tint,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

private fun scheduleAfterSave(
    repository: TimerRepository,
    alarmScheduler: AlarmScheduler,
    timerId: Long
) {
    CoroutineScope(Dispatchers.IO).launch {
        val timer = repository.getTimerById(timerId) ?: return@launch
        alarmScheduler.schedule(timer)
    }
}
