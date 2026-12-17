package com.outstanding.essencesuperalarm

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.alarm.AlarmScheduler
import com.outstanding.essencesuperalarm.alarm.AlarmService
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.MissionType
import com.outstanding.essencesuperalarm.data.repository.AlarmRepository
import com.outstanding.essencesuperalarm.ui.components.DotMatrixTimeDisplay
import com.outstanding.essencesuperalarm.ui.missions.MissionExecutionScreen
import com.outstanding.essencesuperalarm.ui.theme.EssenceSuperAlarmTheme
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import kotlin.math.cos
import kotlin.math.sin

class AlarmRingingActivity : ComponentActivity() {

    private var alarmId: String = ""
    private var currentAlarm: Alarm? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Wake screen and turn on over keyguard
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        enableEdgeToEdge()

        alarmId = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_ID) ?: ""
        val repository = AlarmRepository.getInstance(this)
        currentAlarm = repository.getAlarmById(alarmId) ?: Alarm(
            label = "Alarm",
            missionConfig = com.outstanding.essencesuperalarm.data.model.MissionConfig(type = MissionType.NONE)
        )

        // Render Compose UI
        setContent {
            EssenceSuperAlarmTheme {
                currentAlarm?.let { alarm ->
                    AlarmRingingContent(
                        alarm = alarm,
                        onSnoozeClicked = { snoozeAlarm() },
                        onStopClicked = { dismissAlarmFully() },
                        onMissionFailed = { scheduleReAlarm() }
                    )
                }
            }
        }

        // Handle back button / gesture
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (currentAlarm?.missionConfig?.type != MissionType.NONE) {
                    scheduleReAlarm()
                } else {
                    dismissAlarmFully()
                }
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        alarmId = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_ID) ?: ""
        val repository = AlarmRepository.getInstance(this)
        currentAlarm = repository.getAlarmById(alarmId) ?: Alarm(
            label = "Alarm",
            missionConfig = com.outstanding.essencesuperalarm.data.model.MissionConfig(type = MissionType.NONE)
        )
    }

    private fun snoozeAlarm() {
        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_SNOOZE
        }
        startService(serviceIntent)

        // Schedule snooze re-alarm
        val scheduler = AlarmScheduler(this)
        scheduler.scheduleReAlarm(alarmId, delaySeconds = (currentAlarm?.snoozeMinutes ?: 10) * 60)
        finish()
    }

    private fun scheduleReAlarm() {
        // Stop audio service & schedule quick re-alarm in 30 seconds
        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP_ALARM
        }
        startService(serviceIntent)

        val scheduler = AlarmScheduler(this)
        scheduler.scheduleReAlarm(alarmId, delaySeconds = 30)
        finish()
    }

    private fun dismissAlarmFully() {
        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP_ALARM
        }
        startService(serviceIntent)

        // Reschedule recurring alarm if enabled
        currentAlarm?.let {
            if (it.repeatDays.isNotEmpty()) {
                val scheduler = AlarmScheduler(this)
                scheduler.schedule(it)
            }
        }
        finish()
    }
}

@Composable
fun AlarmRingingContent(
    alarm: Alarm,
    onSnoozeClicked: () -> Unit,
    onStopClicked: () -> Unit,
    onMissionFailed: () -> Unit
) {
    var isExecutingMission by remember { mutableStateOf(false) }

    if (isExecutingMission && alarm.missionConfig.type != MissionType.NONE) {
        MissionExecutionScreen(
            missionConfig = alarm.missionConfig,
            onCompleted = onStopClicked,
            onCancelled = {
                // If mission was cancelled, schedule re-alarm
                onMissionFailed()
            }
        )
    } else {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = NothingBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(
                        text = "ALARM",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 4.sp,
                        color = NothingTextWhite
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    DotMatrixTimeDisplay(
                        timeString = alarm.getFormattedTime(),
                        amPm = alarm.getAmPm(),
                        dotSize = 6.dp,
                        dotSpacing = 3.dp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(NothingCardBg)
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = alarm.label,
                            color = NothingTextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Middle Pulsing Ring Visualizer (Dot matrix ring matching screenshot 3)
                PulsingDotRingVisualizer()

                // Bottom Buttons: Snooze & Stop
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 30.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Snooze Button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(NothingCardBg)
                                .padding(8.dp)
                                .run {
                                    // Make clickable
                                    this.background(NothingCardBg, CircleShape)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Button(
                                onClick = onSnoozeClicked,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = "zZ",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NothingTextWhite
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Snooze",
                            color = NothingTextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${alarm.snoozeMinutes} min",
                            color = NothingTextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    // Stop / Mission Button
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(NothingRedAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Button(
                                onClick = {
                                    if (alarm.missionConfig.type != MissionType.NONE) {
                                        isExecutingMission = true
                                    } else {
                                        onStopClicked()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stop,
                                    contentDescription = "Stop Alarm",
                                    tint = NothingTextWhite,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (alarm.missionConfig.type != MissionType.NONE) "Task" else "Stop",
                            color = NothingTextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (alarm.missionConfig.type != MissionType.NONE) {
                            Text(
                                text = alarm.missionConfig.type.title,
                                color = NothingRedAccent,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PulsingDotRingVisualizer() {
    Canvas(modifier = Modifier.size(200.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.width / 2.3f
        val dotCount = 48

        for (i in 0 until dotCount) {
            val angleRad = Math.toRadians((i * (360.0 / dotCount)) - 90.0)
            val dx = center.x + radius * cos(angleRad).toFloat()
            val dy = center.y + radius * sin(angleRad).toFloat()

            val isRedSection = i in 0..14
            val dotColor = if (isRedSection) NothingRedAccent else Color.White.copy(alpha = 0.5f)

            drawCircle(
                color = dotColor,
                radius = if (isRedSection) 4f else 3f,
                center = Offset(dx, dy)
            )
        }
    }
}
