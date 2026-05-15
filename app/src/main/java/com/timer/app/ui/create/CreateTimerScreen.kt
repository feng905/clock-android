package com.timer.app.ui.create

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timer.app.model.RepeatType
import com.timer.app.ui.theme.Border
import com.timer.app.ui.theme.Primary
import com.timer.app.ui.theme.TabInactive
import com.timer.app.ui.theme.TextSecondary

@Composable
fun CreateTimerScreen(
    uiState: CreateTimerUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onRepeatTypeChange: (RepeatType) -> Unit,
    onWeekDayToggle: (Int) -> Unit,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onRingtoneClick: () -> Unit,
    onSave: () -> Unit
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusBarTop)
        ) {
            NavBar(onBack = onBack, onSave = onSave)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))
                TitleSection(editing = uiState.isEditing)
                NameField(uiState.name, onNameChange)
                RepeatTypeSelector(uiState.repeatType, onRepeatTypeChange)
                if (uiState.repeatType == RepeatType.WEEKLY) {
                    WeekDayPicker(uiState.weekDays, onWeekDayToggle)
                }
                TimePicker(uiState.hour, uiState.minute, onHourChange, onMinuteChange)
                RingtoneSelector(uiState.ringtoneName, onRingtoneClick)
                NoteField(uiState.note, onNoteChange)
                Spacer(modifier = Modifier.height(16.dp))
            }

            SaveButton(onSave, bottomPadding = navBarBottom)
        }
    }
}

@Composable
private fun NavBar(onBack: () -> Unit, onSave: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onBack) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = Color(0xFF2C2C2C),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("返回", color = TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        TextButton(onClick = onSave) {
            Text("保存", color = Primary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TitleSection(editing: Boolean) {
    Column {
        Text(
            text = if (editing) "编辑闹钟" else "新建闹钟",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text("设置周期性定时提醒", color = TextSecondary, fontSize = 14.sp)
    }
}

@Composable
private fun NameField(value: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label("闹钟名称")
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text("输入闹钟名称", color = Color(0xFF9A9A9A)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Border,
                focusedBorderColor = Primary,
                cursorColor = Primary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RepeatTypeSelector(selected: RepeatType, onSelect: (RepeatType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label("重复类型")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            RepeatType.entries.forEach { type ->
                val isSelected = type == selected
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Primary else TabInactive,
                    modifier = Modifier.clickable { onSelect(type) }
                ) {
                    Text(
                        text = type.label,
                        color = if (isSelected) Color.White else TextSecondary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekDayPicker(selectedDays: Set<Int>, onToggle: (Int) -> Unit) {
    val dayLabels = listOf("一" to 1, "二" to 2, "三" to 3, "四" to 4, "五" to 5, "六" to 6, "日" to 7)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label("选择星期")
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            dayLabels.forEach { (label, day) ->
                val isSelected = day in selectedDays
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) Primary else TabInactive,
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onToggle(day) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimePicker(
    hour: Int, minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label("提醒时间")
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            NumberInput(
                value = hour,
                range = 0..23,
                onChange = onHourChange,
                modifier = Modifier.weight(1f)
            )
            Text(
                ":",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            NumberInput(
                value = minute,
                range = 0..59,
                onChange = onMinuteChange,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NumberInput(
    value: Int,
    range: IntRange,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = String.format("%02d", value),
        onValueChange = { input ->
            val digits = input.filter { it.isDigit() }
            val parsed = digits.toIntOrNull() ?: return@OutlinedTextField
            if (parsed in range) onChange(parsed)
        },
        textStyle = MaterialTheme.typography.headlineLarge.copy(
            color = MaterialTheme.colorScheme.onBackground
        ),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Border,
            focusedBorderColor = Primary,
            cursorColor = Primary
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

@Composable
private fun RingtoneSelector(name: String, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label("闹钟铃声")
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = ButtonDefaults.outlinedButtonBorder(enabled = true),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(name, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun NoteField(value: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Label("备注")
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text("添加备注...", color = Color(0xFF9A9A9A)) },
            shape = RoundedCornerShape(12.dp),
            minLines = 3,
            maxLines = 5,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Border,
                focusedBorderColor = Primary,
                cursorColor = Primary
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun SaveButton(onSave: () -> Unit, bottomPadding: androidx.compose.ui.unit.Dp = 0.dp) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .padding(bottom = bottomPadding),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onSave,
            shape = RoundedCornerShape(26.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                "保存闹钟",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onBackground
    )
}
