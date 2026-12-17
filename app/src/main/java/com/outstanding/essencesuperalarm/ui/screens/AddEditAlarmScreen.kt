package com.outstanding.essencesuperalarm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.ui.components.DotMatrixTimeDisplay
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite

@Composable
fun AddEditAlarmScreen(
    initialAlarm: Alarm? = null,
    onSaveAlarm: (Alarm) -> Unit,
    onNavigateToMissionSelect: () -> Unit,
    onNavigateToRingtoneSelect: () -> Unit,
    onBackClicked: () -> Unit
) {
    var hour by remember { mutableIntStateOf(initialAlarm?.hour ?: 6) }
    var minute by remember { mutableIntStateOf(initialAlarm?.minute ?: 30) }
    var label by remember { mutableStateOf(initialAlarm?.label ?: "Wake Up") }
    var isVibrate by remember { mutableStateOf(initialAlarm?.isVibrate ?: true) }
    var repeatDays by remember { mutableStateOf(initialAlarm?.repeatDays ?: setOf(2, 3, 4, 5, 6)) }
    var ringtoneName by remember { mutableStateOf(initialAlarm?.ringtoneName ?: "Nothing Ringtone 01") }
    val missionConfig = initialAlarm?.missionConfig ?: MissionConfig()

    val formattedTime = remember(hour, minute) {
        val h = if (hour % 12 == 0) 12 else hour % 12
        String.format("%02d:%02d", h, minute)
    }
    val amPm = remember(hour) { if (hour >= 12) "PM" else "AM" }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NothingBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = NothingTextWhite
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (initialAlarm == null) "NEW ALARM" else "EDIT ALARM",
                    color = NothingTextWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Interactive Time Picker Box (Matching Screenshot 1 Middle)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NothingCardBg),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Previous numbers (visual wheel effect)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                text = String.format("%02d   %02d", (hour - 1 + 24) % 24, (minute - 1 + 60) % 60),
                                color = NothingTextSecondary.copy(alpha = 0.4f),
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Active Dot Matrix Time Display with Hour/Minute Increment Taps
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(NothingDarkSurface)
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .clickable {
                                        hour = (hour + 1) % 24
                                    }
                            ) {
                                DotMatrixTimeDisplay(
                                    timeString = formattedTime,
                                    amPm = amPm,
                                    dotSize = 5.dp,
                                    dotSpacing = 2.5.dp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Next numbers
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                text = String.format("%02d   %02d", (hour + 1) % 24, (minute + 1) % 60),
                                color = NothingTextSecondary.copy(alpha = 0.4f),
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Minute Selector Slider buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { hour = (hour + 1) % 24 },
                                colors = ButtonDefaults.buttonColors(containerColor = NothingDarkSurface),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("+1 HR", color = NothingTextWhite, fontSize = 12.sp)
                            }
                            Button(
                                onClick = { minute = (minute + 5) % 60 },
                                colors = ButtonDefaults.buttonColors(containerColor = NothingDarkSurface),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("+5 MIN", color = NothingTextWhite, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Settings List Card Container
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NothingCardBg),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column {
                        // Repeat Days Picker
                        RepeatDaysSelectorRow(
                            selectedDays = repeatDays,
                            onDaysChanged = { repeatDays = it }
                        )

                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(NothingDarkSurface))

                        // Mission Selector Row
                        SettingOptionRow(
                            icon = Icons.Default.Psychology,
                            title = "Mission / Task",
                            value = missionConfig.getSummaryText(),
                            valueColor = NothingRedAccent,
                            onClick = onNavigateToMissionSelect
                        )

                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(NothingDarkSurface))

                        // Alarm Sound
                        SettingOptionRow(
                            icon = Icons.Default.MusicNote,
                            title = "Alarm sound",
                            value = ringtoneName,
                            onClick = onNavigateToRingtoneSelect
                        )

                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(NothingDarkSurface))

                        // Vibration Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Vibration, contentDescription = null, tint = NothingTextWhite)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("Vibration", color = NothingTextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            }
                            Switch(
                                checked = isVibrate,
                                onCheckedChange = { isVibrate = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = NothingTextWhite,
                                    checkedTrackColor = NothingRedAccent,
                                    uncheckedThumbColor = NothingTextSecondary,
                                    uncheckedTrackColor = NothingDarkSurface
                                )
                            )
                        }

                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(NothingDarkSurface))

                        // Label Edit
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Label, contentDescription = null, tint = NothingTextWhite)
                            Spacer(modifier = Modifier.width(16.dp))
                            OutlinedTextField(
                                value = label,
                                onValueChange = { label = it },
                                label = { Text("Label") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NothingRedAccent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = NothingTextWhite,
                                    unfocusedTextColor = NothingTextWhite
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Save Button
            Button(
                onClick = {
                    val newAlarm = (initialAlarm ?: Alarm()).copy(
                        hour = hour,
                        minute = minute,
                        label = label,
                        isVibrate = isVibrate,
                        repeatDays = repeatDays,
                        ringtoneName = ringtoneName,
                        missionConfig = missionConfig,
                        isEnabled = true
                    )
                    onSaveAlarm(newAlarm)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NothingTextWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "SAVE",
                    color = NothingBlack,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

@Composable
fun SettingOptionRow(
    icon: ImageVector,
    title: String,
    value: String,
    valueColor: Color = NothingTextSecondary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = title, tint = NothingTextWhite)
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, color = NothingTextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, color = valueColor, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = NothingTextSecondary)
        }
    }
}

@Composable
fun RepeatDaysSelectorRow(
    selectedDays: Set<Int>,
    onDaysChanged: (Set<Int>) -> Unit
) {
    val dayLabels = listOf(
        Pair(2, "M"), Pair(3, "T"), Pair(4, "W"), Pair(5, "T"),
        Pair(6, "F"), Pair(7, "S"), Pair(1, "S")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.DateRange, contentDescription = "Repeat", tint = NothingTextWhite)
            Spacer(modifier = Modifier.width(16.dp))
            Text("Repeat Days", color = NothingTextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dayLabels.forEach { (dayInt, label) ->
                val isSelected = selectedDays.contains(dayInt)
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) NothingRedAccent else NothingDarkSurface)
                        .clickable {
                            val newSet = selectedDays.toMutableSet()
                            if (isSelected) newSet.remove(dayInt) else newSet.add(dayInt)
                            onDaysChanged(newSet)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = NothingTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
