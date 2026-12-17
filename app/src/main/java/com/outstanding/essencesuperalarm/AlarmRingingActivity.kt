package com.outstanding.essencesuperalarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.alarm.AlarmScheduler
import com.outstanding.essencesuperalarm.alarm.AlarmService
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.AlarmGreetingHelper
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.data.model.MissionType
import com.outstanding.essencesuperalarm.data.repository.AlarmRepository
import com.outstanding.essencesuperalarm.ui.components.DotMatrixTimeDisplay
import com.outstanding.essencesuperalarm.ui.missions.MissionExecutionScreen
import com.outstanding.essencesuperalarm.ui.theme.EssenceSuperAlarmTheme
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import kotlin.math.cos
import kotlin.math.sin

class AlarmRingingActivity : ComponentActivity() {

    private var alarmId: String = ""
    private var activeAlarmState by mutableStateOf<Alarm?>(null)
    private var isExecutingMission by mutableStateOf(false)
    private var isMissionCompleted by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show directly over the lock screen and wake the screen without forcing device unlock
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        enableEdgeToEdge()
        loadAlarmFromIntent(intent)

        setContent {
            EssenceSuperAlarmTheme {
                activeAlarmState?.let { alarm ->
                    AlarmRingingContent(
                        alarm = alarm,
                        isExecutingMission = isExecutingMission,
                        isMissionCompleted = isMissionCompleted,
                        onStartMission = { isExecutingMission = true },
                        onSnoozeClicked = { snoozeAlarm() },
                        onStopDirectClicked = { dismissAlarmFully() },
                        onMissionCompleted = {
                            stopAlarmSoundAndReschedule()
                            isExecutingMission = false
                            isMissionCompleted = true
                        },
                        onMissionFailed = { scheduleReAlarm() },
                        onDoneAfterSuccess = { finish() }
                    )
                }
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    isMissionCompleted -> finish()
                    activeAlarmState?.missionConfig?.type != MissionType.NONE -> scheduleReAlarm()
                    else -> dismissAlarmFully()
                }
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        loadAlarmFromIntent(intent)
        isExecutingMission = false
        isMissionCompleted = false
    }

    private fun loadAlarmFromIntent(intent: Intent) {
        alarmId = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_ID) ?: ""
        val fallbackLabel = intent.getStringExtra(AlarmScheduler.EXTRA_ALARM_LABEL) ?: "Alarm"
        val repository = AlarmRepository.getInstance(this)
        activeAlarmState = repository.getAlarmById(alarmId) ?: Alarm(
            label = fallbackLabel,
            missionConfig = MissionConfig(type = MissionType.NONE)
        )
    }

    private fun snoozeAlarm() {
        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_SNOOZE
        }
        startService(serviceIntent)

        val scheduler = AlarmScheduler(this)
        scheduler.scheduleReAlarm(alarmId, delaySeconds = (activeAlarmState?.snoozeMinutes ?: 10) * 60)
        finish()
    }

    private fun scheduleReAlarm() {
        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP_ALARM
        }
        startService(serviceIntent)

        val scheduler = AlarmScheduler(this)
        scheduler.scheduleReAlarm(alarmId, delaySeconds = 30)
        finish()
    }

    private fun stopAlarmSoundAndReschedule() {
        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP_ALARM
        }
        startService(serviceIntent)

        activeAlarmState?.let {
            if (it.repeatDays.isNotEmpty()) {
                val scheduler = AlarmScheduler(this)
                scheduler.schedule(it)
            }
        }
    }

    private fun dismissAlarmFully() {
        stopAlarmSoundAndReschedule()
        finish()
    }
}

@Composable
fun AlarmRingingContent(
    alarm: Alarm,
    isExecutingMission: Boolean,
    isMissionCompleted: Boolean,
    onStartMission: () -> Unit,
    onSnoozeClicked: () -> Unit,
    onStopDirectClicked: () -> Unit,
    onMissionCompleted: () -> Unit,
    onMissionFailed: () -> Unit,
    onDoneAfterSuccess: () -> Unit
) {
    when {
        isMissionCompleted -> {
            AlarmCompletionSuccessPage(
                alarm = alarm,
                onDoneClicked = onDoneAfterSuccess
            )
        }
        isExecutingMission && alarm.missionConfig.type != MissionType.NONE -> {
            MissionExecutionScreen(
                missionConfig = alarm.missionConfig,
                onCompleted = onMissionCompleted,
                onCancelled = onMissionFailed
            )
        }
        else -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = NothingBlack
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Header
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(24.dp))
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

                    // Middle Pulsing Ring Visualizer
                    PulsingDotRingVisualizer()

                    // Bottom Buttons: Snooze & Stop/Task
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Snooze Button
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(NothingCardBg),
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
                                            onStartMission()
                                        } else {
                                            onStopDirectClicked()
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
}

@Composable
fun AlarmCompletionSuccessPage(
    alarm: Alarm,
    onDoneClicked: () -> Unit
) {
    val greeting = AlarmGreetingHelper.getGreetingForHour(alarm.hour)
    val successGreen = Color(0xFF4CAF50)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NothingBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Center Success Card
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(successGreen.copy(alpha = 0.16f))
                        .border(1.dp, successGreen.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = successGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TASK COMPLETED",
                        color = successGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = greeting.emoji,
                    fontSize = 64.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = greeting.title.uppercase(),
                    color = NothingTextWhite,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 3.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = greeting.subtitle,
                    color = NothingTextSecondary,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(28.dp))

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
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(NothingDarkSurface)
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            DotMatrixTimeDisplay(
                                timeString = alarm.getFormattedTime(),
                                amPm = alarm.getAmPm(),
                                dotSize = 5.dp,
                                dotSpacing = 2.5.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = alarm.label,
                            color = NothingTextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (alarm.missionConfig.type != MissionType.NONE) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = alarm.missionConfig.getSummaryText(),
                                color = NothingTextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            // Done Button
            Button(
                onClick = onDoneClicked,
                colors = ButtonDefaults.buttonColors(containerColor = NothingTextWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "DONE",
                    color = NothingBlack,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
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
