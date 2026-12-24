package com.outstanding.essencesuperalarm.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Snooze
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.alarm.SnoozeHelper
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.ui.components.DotMatrixDigit
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingBorder
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun AddEditAlarmScreen(
    initialAlarm: Alarm? = null,
    onDraftUpdated: (Alarm) -> Unit = {},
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
    var snoozeMinutes by remember {
        mutableIntStateOf(
            SnoozeHelper.clampSnoozeMinutes(
                initialAlarm?.snoozeMinutes ?: SnoozeHelper.DEFAULT_SNOOZE_MINUTES
            )
        )
    }
    val ringtoneName = initialAlarm?.ringtoneName ?: "Nothing Ringtone 01"
    val missionConfig = initialAlarm?.missionConfig ?: MissionConfig()

    fun buildCurrentAlarm(): Alarm = (initialAlarm ?: Alarm()).copy(
        hour = hour,
        minute = minute,
        label = label,
        isVibrate = isVibrate,
        repeatDays = repeatDays,
        ringtoneName = ringtoneName,
        missionConfig = missionConfig,
        snoozeMinutes = SnoozeHelper.clampSnoozeMinutes(snoozeMinutes),
        isEnabled = true
    )

    val displayHourStr = remember(hour) {
        val h = if (hour % 12 == 0) 12 else hour % 12
        String.format("%02d", h)
    }
    val prevHourStr = remember(hour) {
        val prevH24 = (hour - 1 + 24) % 24
        val h = if (prevH24 % 12 == 0) 12 else prevH24 % 12
        String.format("%02d", h)
    }
    val nextHourStr = remember(hour) {
        val nextH24 = (hour + 1) % 24
        val h = if (nextH24 % 12 == 0) 12 else nextH24 % 12
        String.format("%02d", h)
    }
    val displayMinuteStr = remember(minute) { String.format("%02d", minute) }
    val prevMinuteStr = remember(minute) { String.format("%02d", (minute - 1 + 60) % 60) }
    val nextMinuteStr = remember(minute) { String.format("%02d", (minute + 1) % 60) }
    val amPm = remember(hour) { if (hour >= 12) "PM" else "AM" }

    val palette = LocalAppPalette.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.screenBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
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
                // Interactive Swipeable Time Picker Box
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
                        SwipeableDotMatrixTimePicker(
                            hourText = displayHourStr,
                            prevHourText = prevHourStr,
                            nextHourText = nextHourStr,
                            minuteText = displayMinuteStr,
                            prevMinuteText = prevMinuteStr,
                            nextMinuteText = nextMinuteStr,
                            amPm = amPm,
                            onHourStep = { delta -> hour = (hour + delta + 24) % 24 },
                            onMinuteStep = { delta -> minute = (minute + delta + 60) % 60 },
                            onToggleAmPm = { hour = (hour + 12) % 24 }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Swipe up or down on hours, minutes, or AM/PM",
                            color = NothingTextSecondary.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Quick step buttons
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
                            onClick = {
                                onDraftUpdated(buildCurrentAlarm())
                                onNavigateToMissionSelect()
                            }
                        )

                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(NothingDarkSurface))

                        // Alarm Sound
                        SettingOptionRow(
                            icon = Icons.Default.MusicNote,
                            title = "Alarm sound",
                            value = ringtoneName,
                            onClick = {
                                onDraftUpdated(buildCurrentAlarm())
                                onNavigateToRingtoneSelect()
                            }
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

                        // Snooze Duration Picker (1–30 min, max 2 times)
                        SnoozeDurationSelectorRow(
                            snoozeMinutes = snoozeMinutes,
                            onSnoozeMinutesChanged = {
                                snoozeMinutes = SnoozeHelper.clampSnoozeMinutes(it)
                            }
                        )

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
                    val newAlarm = buildCurrentAlarm()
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

@Composable
fun SnoozeDurationSelectorRow(
    snoozeMinutes: Int,
    onSnoozeMinutesChanged: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Snooze, contentDescription = "Snooze", tint = NothingTextWhite)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Snooze",
                    color = NothingTextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "$snoozeMinutes min • Max ${SnoozeHelper.MAX_SNOOZE_COUNT}x",
                color = NothingRedAccent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Preset duration chips (5 to 30 min max)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SnoozeHelper.PRESET_MINUTES.forEach { preset ->
                val isSelected = snoozeMinutes == preset
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) NothingRedAccent else NothingDarkSurface)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) NothingRedAccent else NothingBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSnoozeMinutesChanged(preset) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${preset}m",
                        color = NothingTextWhite,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Fine adjustment stepper (-1 / +1 min, clamped to 1..30)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Max ${SnoozeHelper.MAX_SNOOZE_MINUTES} min • ${SnoozeHelper.MAX_SNOOZE_COUNT} snoozes per alarm",
                color = NothingTextSecondary,
                fontSize = 11.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(NothingDarkSurface)
                        .clickable(enabled = snoozeMinutes > SnoozeHelper.MIN_SNOOZE_MINUTES) {
                            onSnoozeMinutesChanged(snoozeMinutes - 1)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease snooze minutes",
                        tint = if (snoozeMinutes > SnoozeHelper.MIN_SNOOZE_MINUTES) {
                            NothingTextWhite
                        } else {
                            NothingTextSecondary.copy(alpha = 0.4f)
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "$snoozeMinutes min",
                    color = NothingTextWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(NothingDarkSurface)
                        .clickable(enabled = snoozeMinutes < SnoozeHelper.MAX_SNOOZE_MINUTES) {
                            onSnoozeMinutesChanged(snoozeMinutes + 1)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase snooze minutes",
                        tint = if (snoozeMinutes < SnoozeHelper.MAX_SNOOZE_MINUTES) {
                            NothingTextWhite
                        } else {
                            NothingTextSecondary.copy(alpha = 0.4f)
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeableDotMatrixTimePicker(
    hourText: String,
    prevHourText: String,
    nextHourText: String,
    minuteText: String,
    prevMinuteText: String,
    nextMinuteText: String,
    amPm: String,
    onHourStep: (Int) -> Unit,
    onMinuteStep: (Int) -> Unit,
    onToggleAmPm: () -> Unit
) {
    val dotSize = 5.dp
    val dotSpacing = 2.5.dp
    val digitHeight = (dotSize * 7) + (dotSpacing * 6)
    val centerPillHeight = digitHeight + 24.dp

    Box(
        modifier = Modifier.width(IntrinsicSize.Max),
        contentAlignment = Alignment.Center
    ) {
        // Dark pill background aligned to the center row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(centerPillHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(NothingDarkSurface)
        )

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Hours wheel column
            TimeWheelColumn(
                prevText = prevHourText,
                nextText = nextHourText,
                centerRowHeight = centerPillHeight,
                onStep = onHourStep
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (ch in hourText) {
                        DotMatrixDigit(
                            char = ch,
                            activeColor = NothingTextWhite,
                            dotSize = dotSize,
                            dotSpacing = dotSpacing,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }

            // Colon separator aligned to center
            Box(
                modifier = Modifier
                    .height(centerPillHeight)
                    .padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                DotMatrixDigit(
                    char = ':',
                    activeColor = NothingTextWhite,
                    dotSize = dotSize,
                    dotSpacing = dotSpacing
                )
            }

            // Minutes wheel column
            TimeWheelColumn(
                prevText = prevMinuteText,
                nextText = nextMinuteText,
                centerRowHeight = centerPillHeight,
                onStep = onMinuteStep
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (ch in minuteText) {
                        DotMatrixDigit(
                            char = ch,
                            activeColor = NothingTextWhite,
                            dotSize = dotSize,
                            dotSpacing = dotSpacing,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // AM / PM wheel column (2-state: AM above, PM below)
            TimeWheelColumn(
                prevText = if (amPm == "PM") "AM" else "",
                nextText = if (amPm == "AM") "PM" else "",
                centerRowHeight = centerPillHeight,
                stepSize = 32.dp,
                onStep = { delta ->
                    if ((amPm == "AM" && delta > 0) || (amPm == "PM" && delta < 0)) {
                        onToggleAmPm()
                    }
                }
            ) {
                Box(
                    modifier = Modifier
                        .clickable { onToggleAmPm() }
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = amPm,
                        color = NothingTextWhite.copy(alpha = 0.9f),
                        fontSize = (dotSize.value * 3.5).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeWheelColumn(
    prevText: String,
    nextText: String,
    centerRowHeight: Dp,
    stepSize: Dp = 32.dp,
    onStep: (Int) -> Unit,
    centerContent: @Composable () -> Unit
) {
    val currentOnStep by rememberUpdatedState(onStep)
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val stepPx = with(density) { stepSize.toPx() }

    var dragOffset by remember { mutableFloatStateOf(0f) }
    var activeAnimJob by remember { mutableStateOf<Job?>(null) }

    fun applyDelta(delta: Float) {
        dragOffset += delta
        while (dragOffset <= -stepPx) {
            dragOffset += stepPx
            currentOnStep(1)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        while (dragOffset >= stepPx) {
            dragOffset -= stepPx
            currentOnStep(-1)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    activeAnimJob?.cancel()
                    applyDelta(delta)
                },
                onDragStopped = { velocity ->
                    activeAnimJob?.cancel()
                    activeAnimJob = scope.launch {
                        if (abs(velocity) > 150f) {
                            val decay = exponentialDecay<Float>(frictionMultiplier = 2.2f)
                            var lastValue = 0f
                            Animatable(0f).animateDecay(velocity, decay) {
                                val delta = value - lastValue
                                lastValue = value
                                applyDelta(delta)
                            }
                        }

                        if (dragOffset <= -stepPx / 2f) {
                            dragOffset += stepPx
                            currentOnStep(1)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        } else if (dragOffset >= stepPx / 2f) {
                            dragOffset -= stepPx
                            currentOnStep(-1)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }

                        val residual = dragOffset
                        if (abs(residual) > 0.5f) {
                            Animatable(residual).animateTo(
                                targetValue = 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                            ) {
                                dragOffset = value
                            }
                        }
                        dragOffset = 0f
                    }
                }
            )
    ) {
        // Previous value above (tap to decrease)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .then(
                    if (prevText.isNotEmpty()) {
                        Modifier.clickable {
                            currentOnStep(-1)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = prevText,
                color = NothingTextSecondary.copy(alpha = 0.45f),
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.graphicsLayer {
                    translationY = dragOffset * 0.35f
                }
            )
        }

        // Active center display
        Box(
            modifier = Modifier
                .height(centerRowHeight)
                .clipToBounds(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    translationY = dragOffset * 0.45f
                },
                contentAlignment = Alignment.Center
            ) {
                centerContent()
            }
        }

        // Next value below (tap to increase)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .then(
                    if (nextText.isNotEmpty()) {
                        Modifier.clickable {
                            currentOnStep(1)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nextText,
                color = NothingTextSecondary.copy(alpha = 0.45f),
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.graphicsLayer {
                    translationY = dragOffset * 0.35f
                }
            )
        }
    }
}
