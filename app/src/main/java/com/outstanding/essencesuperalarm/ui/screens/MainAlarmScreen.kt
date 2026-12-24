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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.alarm.AlarmScheduler
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.MissionType
import com.outstanding.essencesuperalarm.ui.components.DotMatrixHeaderTitle
import com.outstanding.essencesuperalarm.ui.components.DotMatrixTimeDisplay
import com.outstanding.essencesuperalarm.ui.theme.AppThemeMode
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingBorder
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAlarmScreen(
    alarms: List<Alarm>,
    needsFullScreenPermission: Boolean = false,
    onRequestFullScreenPermission: () -> Unit = {},
    onDismissFullScreenPermission: () -> Unit = {},
    onToggleAlarm: (String, Boolean) -> Unit,
    onToggleSkipOnce: (Alarm) -> Unit = {},
    onDeleteAlarm: (String) -> Unit,
    onAlarmClicked: (Alarm) -> Unit,
    onAddAlarmClicked: () -> Unit,
    onOpenDeveloperDetails: () -> Unit = {},
    onOpenAppInfo: () -> Unit = {},
    currentThemeMode: AppThemeMode = AppThemeMode.DARK,
    onThemeModeSelected: (AppThemeMode) -> Unit = {},
) {
    val palette = LocalAppPalette.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Alarm, 1=Timer, 2=Stopwatch, 3=Bedtime
    var showSettingsSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = palette.screenBackground,
        bottomBar = {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = onAddAlarmClicked,
                    containerColor = NothingRedAccent,
                    contentColor = NothingTextWhite,
                    shape = CircleShape,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Alarm",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> AlarmListContent(
                    alarms = alarms,
                    needsFullScreenPermission = needsFullScreenPermission,
                    onRequestFullScreenPermission = onRequestFullScreenPermission,
                    onDismissFullScreenPermission = onDismissFullScreenPermission,
                    onToggleAlarm = onToggleAlarm,
                    onToggleSkipOnce = onToggleSkipOnce,
                    onDeleteAlarm = onDeleteAlarm,
                    onAlarmClicked = onAlarmClicked,
                    onSettingsClicked = { showSettingsSheet = true }
                )
                1 -> TimerScreen()
                2 -> StopwatchScreen()
                3 -> BedtimeScreen()
            }
        }
    }

    if (showSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = sheetState,
            containerColor = palette.sheetBackground,
            contentColor = NothingTextWhite
        ) {
            SettingsBottomSheetContent(
                currentThemeMode = currentThemeMode,
                onThemeModeSelected = { mode ->
                    showSettingsSheet = false
                    onThemeModeSelected(mode)
                },
                onAppInfoClicked = {
                    showSettingsSheet = false
                    onOpenAppInfo()
                },
                onDeveloperDetailsClicked = {
                    showSettingsSheet = false
                    onOpenDeveloperDetails()
                }
            )
        }
    }
}

@Composable
fun AlarmListContent(
    alarms: List<Alarm>,
    needsFullScreenPermission: Boolean,
    onRequestFullScreenPermission: () -> Unit,
    onDismissFullScreenPermission: () -> Unit,
    onToggleAlarm: (String, Boolean) -> Unit,
    onToggleSkipOnce: (Alarm) -> Unit = {},
    onDeleteAlarm: (String) -> Unit,
    onAlarmClicked: (Alarm) -> Unit,
    onSettingsClicked: () -> Unit = {}
) {
    val palette = LocalAppPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header (Dot matrix title & Settings gear)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DotMatrixHeaderTitle(text = "ALARM")

            IconButton(
                onClick = onSettingsClicked,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.cardBackground)
                    .border(
                        width = if (palette.isTransparent) 1.dp else 0.dp,
                        color = if (palette.isTransparent) palette.border else Color.Transparent,
                        shape = CircleShape,
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = NothingTextWhite
                )
            }
        }

        if (needsFullScreenPermission) {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (palette.isTransparent) 1.dp else 0.dp,
                        color = if (palette.isTransparent) palette.border else Color.Transparent,
                        shape = RoundedCornerShape(18.dp),
                    ),
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = NothingRedAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Allow Lock-Screen Alarms",
                                color = NothingTextWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Enable full-screen display so alarms & missions open over the lock screen.",
                                color = NothingTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onRequestFullScreenPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = NothingRedAccent),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Allow",
                            color = NothingTextWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismissFullScreenPermission,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss lock-screen permission prompt",
                            tint = NothingTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (alarms.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No alarms configured.\nTap '+' to create your first alarm!",
                    color = NothingTextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(alarms) { alarm ->
                    AlarmCardItem(
                        alarm = alarm,
                        onToggle = { isChecked -> onToggleAlarm(alarm.id, isChecked) },
                        onToggleSkipOnce = { onToggleSkipOnce(alarm) },
                        onDelete = { onDeleteAlarm(alarm.id) },
                        onClick = { onAlarmClicked(alarm) }
                    )
                }
            }
        }
    }
}

@Composable
fun AlarmCardItem(
    alarm: Alarm,
    onToggle: (Boolean) -> Unit,
    onToggleSkipOnce: () -> Unit = {},
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val palette = LocalAppPalette.current
    val isSkippingOnce = alarm.hasActiveSkip()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(
                width = if (palette.isTransparent) 1.dp else 0.dp,
                color = if (palette.isTransparent) palette.border else Color.Transparent,
                shape = RoundedCornerShape(24.dp),
            )
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = palette.cardBackground),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dot Matrix Time
                DotMatrixTimeDisplay(
                    timeString = alarm.getFormattedTime(),
                    amPm = alarm.getAmPm(),
                    activeColor = when {
                        !alarm.isEnabled -> NothingTextSecondary.copy(alpha = 0.5f)
                        isSkippingOnce -> NothingTextWhite.copy(alpha = 0.65f)
                        else -> NothingTextWhite
                    },
                    dotSize = 5.dp,
                    dotSpacing = 2.5.dp
                )

                // Toggle Switch
                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NothingTextWhite,
                        checkedTrackColor = NothingRedAccent,
                        uncheckedThumbColor = NothingTextSecondary,
                        uncheckedTrackColor = palette.surface
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Days summary & Mission indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = alarm.getRepeatDaysSummary(),
                        color = NothingTextSecondary,
                        fontSize = 14.sp
                    )

                    if (alarm.missionConfig.type != MissionType.NONE) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "Task",
                                tint = NothingRedAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Task: ${alarm.missionConfig.type.title}",
                                color = NothingRedAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Alarm",
                        tint = NothingTextSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (alarm.isEnabled) {
                Spacer(modifier = Modifier.height(12.dp))
                SkipOnceChip(
                    alarm = alarm,
                    isSkippingOnce = isSkippingOnce,
                    onClick = onToggleSkipOnce
                )
            }
        }
    }
}

@Composable
private fun SkipOnceChip(
    alarm: Alarm,
    isSkippingOnce: Boolean,
    onClick: () -> Unit
) {
    val labelText = remember(alarm.skipOnce, alarm.skippedTriggerTimeMs, alarm.hour, alarm.minute, alarm.repeatDays) {
        if (!isSkippingOnce) {
            "Tap to skip once"
        } else {
            val now = System.currentTimeMillis()
            val skippedTargetMs = if (alarm.skippedTriggerTimeMs > 0L) {
                alarm.skippedTriggerTimeMs
            } else {
                AlarmScheduler.calculateNextTriggerTime(alarm.hour, alarm.minute, alarm.repeatDays, now)
            }
            val nextTriggerMs = AlarmScheduler.calculateTriggerTimeForAlarm(alarm, now)
            val skippedDay = AlarmScheduler.formatShortDayLabel(skippedTargetMs, now)
            val nextDay = AlarmScheduler.formatShortDayLabel(nextTriggerMs, now)
            "Skipping $skippedDay • Next: $nextDay"
        }
    }

    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSkippingOnce) NothingRedAccent.copy(alpha = 0.14f) else palette.surface
            )
            .border(
                width = 1.dp,
                color = if (isSkippingOnce) NothingRedAccent.copy(alpha = 0.7f) else palette.border,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AlarmOff,
            contentDescription = if (isSkippingOnce) "Skipping next alarm" else "Skip once",
            tint = if (isSkippingOnce) NothingRedAccent else NothingTextSecondary,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = labelText,
            color = if (isSkippingOnce) NothingTextWhite else NothingTextSecondary,
            fontSize = 12.sp,
            fontWeight = if (isSkippingOnce) FontWeight.SemiBold else FontWeight.Medium,
            fontFamily = FontFamily.Monospace
        )
        if (isSkippingOnce) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Undo skip once",
                tint = NothingTextWhite,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun SettingsBottomSheetContent(
    currentThemeMode: AppThemeMode = AppThemeMode.DARK,
    onThemeModeSelected: (AppThemeMode) -> Unit = {},
    onAppInfoClicked: () -> Unit = {},
    onDeveloperDetailsClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
    ) {
        Text(
            text = "SETTINGS",
            color = NothingTextWhite,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 3.sp,
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "THEME",
            color = NothingTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.5.sp,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ThemeOptionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.DarkMode,
                title = AppThemeMode.DARK.label,
                subtitle = AppThemeMode.DARK.subtitle,
                isSelected = currentThemeMode == AppThemeMode.DARK,
                onClick = { onThemeModeSelected(AppThemeMode.DARK) },
            )
            ThemeOptionCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Wallpaper,
                title = AppThemeMode.TRANSPARENT.label,
                subtitle = AppThemeMode.TRANSPARENT.subtitle,
                isSelected = currentThemeMode == AppThemeMode.TRANSPARENT,
                onClick = { onThemeModeSelected(AppThemeMode.TRANSPARENT) },
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        SettingsSheetOptionCard(
            icon = Icons.Default.Info,
            title = "App Info",
            subtitle = "Version, features & privacy details",
            onClick = onAppInfoClicked,
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsSheetOptionCard(
            icon = Icons.Default.Person,
            title = "Developer Details",
            subtitle = "Gourab Gorai • Outstanding Koders",
            onClick = onDeveloperDetailsClicked,
        )
    }
}

@Composable
private fun ThemeOptionCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current
    val borderColor = if (isSelected) NothingRedAccent else palette.border
    val bgColor = if (isSelected) NothingRedAccent.copy(alpha = 0.14f) else palette.cardBackground

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) NothingRedAccent.copy(alpha = 0.22f) else palette.surface,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) NothingRedAccent else NothingTextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = NothingRedAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            color = NothingTextWhite,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = NothingTextSecondary,
            fontSize = 11.sp,
            lineHeight = 14.sp,
        )
    }
}

@Composable
private fun SettingsSheetOptionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.cardBackground)
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(NothingRedAccent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = NothingRedAccent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = NothingTextWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = NothingTextSecondary,
                fontSize = 12.sp,
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = NothingTextSecondary,
        )
    }
}

@Composable
fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val palette = LocalAppPalette.current
    val items = listOf(
        Triple(0, "Alarm", Icons.Default.Alarm),
        Triple(1, "Timer", Icons.Default.HourglassBottom),
        Triple(2, "Stopwatch", Icons.Default.Timer),
        Triple(3, "Bedtime", Icons.Default.Bedtime)
    )

    NavigationBar(
        containerColor = palette.surface,
        contentColor = NothingTextWhite,
        tonalElevation = if (palette.isTransparent) 0.dp else 8.dp
    ) {
        items.forEach { (index, label, icon) ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NothingBlack,
                    selectedTextColor = NothingTextWhite,
                    indicatorColor = NothingTextWhite,
                    unselectedIconColor = NothingTextSecondary,
                    unselectedTextColor = NothingTextSecondary
                )
            )
        }
    }
}
