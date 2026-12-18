package com.outstanding.essencesuperalarm.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.MissionType
import com.outstanding.essencesuperalarm.ui.components.DotMatrixHeaderTitle
import com.outstanding.essencesuperalarm.ui.components.DotMatrixTimeDisplay
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite

@Composable
fun MainAlarmScreen(
    alarms: List<Alarm>,
    needsFullScreenPermission: Boolean = false,
    onRequestFullScreenPermission: () -> Unit = {},
    onDismissFullScreenPermission: () -> Unit = {},
    onToggleAlarm: (String, Boolean) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onAlarmClicked: (Alarm) -> Unit,
    onAddAlarmClicked: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Alarm, 1=Timer, 2=Stopwatch, 3=Bedtime

    Scaffold(
        containerColor = NothingBlack,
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
                    onDeleteAlarm = onDeleteAlarm,
                    onAlarmClicked = onAlarmClicked
                )
                1 -> TimerScreen()
                2 -> StopwatchScreen()
                3 -> BedtimeScreen()
            }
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
    onDeleteAlarm: (String) -> Unit,
    onAlarmClicked: (Alarm) -> Unit
) {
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
                onClick = {},
                modifier = Modifier
                    .clip(CircleShape)
                    .background(NothingCardBg)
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
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = NothingDarkSurface),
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
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = NothingCardBg),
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
                    activeColor = if (alarm.isEnabled) NothingTextWhite else NothingTextSecondary.copy(alpha = 0.5f),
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
                        uncheckedTrackColor = NothingDarkSurface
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
                Column {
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
        }
    }
}

@Composable
fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        Triple(0, "Alarm", Icons.Default.Alarm),
        Triple(1, "Timer", Icons.Default.HourglassBottom),
        Triple(2, "Stopwatch", Icons.Default.Timer),
        Triple(3, "Bedtime", Icons.Default.Bedtime)
    )

    NavigationBar(
        containerColor = NothingDarkSurface,
        contentColor = NothingTextWhite,
        tonalElevation = 8.dp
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
