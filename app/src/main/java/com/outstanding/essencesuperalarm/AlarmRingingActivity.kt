package com.outstanding.essencesuperalarm

import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.outstanding.essencesuperalarm.alarm.AlarmScheduler
import com.outstanding.essencesuperalarm.alarm.AlarmService
import com.outstanding.essencesuperalarm.alarm.MissionTimeoutHelper
import com.outstanding.essencesuperalarm.alarm.SnoozeHelper
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.AlarmGreetingHelper
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.data.model.MissionType
import com.outstanding.essencesuperalarm.data.repository.AlarmRepository
import com.outstanding.essencesuperalarm.ui.components.DotMatrixTimeDisplay
import com.outstanding.essencesuperalarm.ui.missions.MissionExecutionScreen
import com.outstanding.essencesuperalarm.ui.theme.AppThemeManager
import com.outstanding.essencesuperalarm.ui.theme.AppThemeMode
import com.outstanding.essencesuperalarm.ui.theme.EssenceSuperAlarmTheme
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class AlarmRingingActivity : ComponentActivity() {

    private var alarmId: String = ""
    private var activeAlarmState by mutableStateOf<Alarm?>(null)
    private var isExecutingMission by mutableStateOf(false)
    private var isMissionCompleted by mutableStateOf(false)
    private var isMissionTimeoutWarning by mutableStateOf(false)
    private var missionDeadlineElapsedMs by mutableLongStateOf(0L)
    private var missionRemainingSeconds by mutableIntStateOf(MissionTimeoutHelper.MISSION_TIMEOUT_SECONDS)
    private var snoozeUsedCount by mutableIntStateOf(0)
    private var activeThemeMode by mutableStateOf(AppThemeMode.DARK)
    private var isKeyguardLocked by mutableStateOf(false)
    private var lockScreenWallpaperBitmap by mutableStateOf<Bitmap?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        activeThemeMode = AppThemeManager.applyActivityTheme(this)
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
        AppThemeManager.applyWindowWallpaperFlags(this, activeThemeMode)
        isKeyguardLocked = AppThemeManager.isDeviceLocked(this)
        loadAlarmFromIntent(intent)

        if (savedInstanceState != null) {
            isExecutingMission = savedInstanceState.getBoolean(STATE_EXECUTING_MISSION, false)
            isMissionCompleted = savedInstanceState.getBoolean(STATE_MISSION_COMPLETED, false)
            isMissionTimeoutWarning = savedInstanceState.getBoolean(STATE_MISSION_TIMEOUT_WARNING, false)
            missionDeadlineElapsedMs = savedInstanceState.getLong(STATE_MISSION_DEADLINE_MS, 0L)
            snoozeUsedCount = savedInstanceState.getInt(STATE_SNOOZE_USED_COUNT, 0)
            missionRemainingSeconds = if (isExecutingMission && missionDeadlineElapsedMs > 0L) {
                MissionTimeoutHelper.calculateRemainingSeconds(
                    deadlineElapsedMs = missionDeadlineElapsedMs,
                    nowElapsedMs = SystemClock.elapsedRealtime()
                )
            } else {
                MissionTimeoutHelper.MISSION_TIMEOUT_SECONDS
            }
        } else {
            isMissionTimeoutWarning = intent.getBooleanExtra(AlarmScheduler.EXTRA_MISSION_TIMEOUT, false)
            snoozeUsedCount = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0)
        }

        setContent {
            LaunchedEffect(activeThemeMode, isKeyguardLocked) {
                if (activeThemeMode == AppThemeMode.TRANSPARENT) {
                    val (isLight, lockBitmap) = withContext(Dispatchers.IO) {
                        val light = AppThemeManager.isWallpaperLight(
                            context = this@AlarmRingingActivity,
                            isLockScreen = isKeyguardLocked,
                        )
                        val bitmap = if (isKeyguardLocked) {
                            AppThemeManager.loadLockScreenWallpaperBitmap(this@AlarmRingingActivity)
                        } else {
                            null
                        }
                        light to bitmap
                    }
                    AppThemeManager.applySystemBarAppearance(
                        activity = this@AlarmRingingActivity,
                        isLightBackground = isLight,
                    )
                    lockScreenWallpaperBitmap = lockBitmap
                } else {
                    lockScreenWallpaperBitmap = null
                }
            }

            EssenceSuperAlarmTheme(themeMode = activeThemeMode) {
                val palette = LocalAppPalette.current

                // In-activity countdown while performing the mission (paired with AlarmManager fallback)
                LaunchedEffect(isExecutingMission, isMissionCompleted, missionDeadlineElapsedMs) {
                    if (!isExecutingMission || isMissionCompleted || missionDeadlineElapsedMs <= 0L) {
                        return@LaunchedEffect
                    }
                    while (true) {
                        val remaining = MissionTimeoutHelper.calculateRemainingSeconds(
                            deadlineElapsedMs = missionDeadlineElapsedMs,
                            nowElapsedMs = SystemClock.elapsedRealtime()
                        )
                        missionRemainingSeconds = remaining
                        if (remaining <= 0) {
                            handleMissionTimeout()
                            break
                        }
                        delay(250L)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (palette.isTransparent) {
                        val bitmap = lockScreenWallpaperBitmap
                        if (isKeyguardLocked && bitmap != null && !bitmap.isRecycled) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    activeAlarmState?.let { alarm ->
                        AlarmRingingContent(
                            alarm = alarm,
                            isExecutingMission = isExecutingMission,
                            isMissionCompleted = isMissionCompleted,
                            isMissionTimeoutWarning = isMissionTimeoutWarning,
                            missionRemainingSeconds = missionRemainingSeconds,
                            snoozeUsedCount = snoozeUsedCount,
                            onStartMission = { startMissionWithAudioPaused() },
                            onSnoozeClicked = { snoozeAlarm() },
                            onStopDirectClicked = { dismissAlarmFully() },
                            onMissionCompleted = { completeMissionAndDismiss() },
                            onMissionFailed = { scheduleReAlarm() },
                            onDoneAfterSuccess = { finish() }
                        )
                    }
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

    override fun onResume() {
        super.onResume()
        isKeyguardLocked = AppThemeManager.isDeviceLocked(this)
        if (activeThemeMode == AppThemeMode.TRANSPARENT) {
            AppThemeManager.alignWallpaperToScreen(this)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_EXECUTING_MISSION, isExecutingMission)
        outState.putBoolean(STATE_MISSION_COMPLETED, isMissionCompleted)
        outState.putBoolean(STATE_MISSION_TIMEOUT_WARNING, isMissionTimeoutWarning)
        outState.putLong(STATE_MISSION_DEADLINE_MS, missionDeadlineElapsedMs)
        outState.putInt(STATE_SNOOZE_USED_COUNT, snoozeUsedCount)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        isKeyguardLocked = AppThemeManager.isDeviceLocked(this)
        val shouldResumeActiveMission = intent.getBooleanExtra(AlarmScheduler.EXTRA_RESUME_MISSION, false)
        if (shouldResumeActiveMission && isExecutingMission && !isMissionCompleted) {
            return
        }

        setIntent(intent)
        loadAlarmFromIntent(intent)
        isExecutingMission = false
        isMissionCompleted = false
        missionDeadlineElapsedMs = 0L
        missionRemainingSeconds = MissionTimeoutHelper.MISSION_TIMEOUT_SECONDS
        isMissionTimeoutWarning = intent.getBooleanExtra(AlarmScheduler.EXTRA_MISSION_TIMEOUT, false)
        snoozeUsedCount = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, 0)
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

    private fun startMissionWithAudioPaused() {
        val alarm = activeAlarmState
        if (alarm == null || alarm.missionConfig.type == MissionType.NONE) {
            dismissAlarmFully()
            return
        }

        val label = alarm.label
        // 1. Pause ringtone and vibration while keeping AlarmService alive during the mission
        val pauseIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_PAUSE_FOR_MISSION
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, snoozeUsedCount)
        }
        ContextCompat.startForegroundService(this, pauseIntent)

        // 2. Schedule an exact AlarmManager re-alarm fallback in case the app is backgrounded or screen sleeps
        AlarmScheduler(this).scheduleReAlarm(
            alarmId = alarmId,
            delaySeconds = MissionTimeoutHelper.MISSION_TIMEOUT_SECONDS,
            alarmLabel = label,
            isMissionTimeout = true,
            snoozeCount = snoozeUsedCount
        )

        // 3. Start the 2-minute in-activity countdown and enter the mission screen
        missionDeadlineElapsedMs = SystemClock.elapsedRealtime() + MissionTimeoutHelper.MISSION_TIMEOUT_MS
        missionRemainingSeconds = MissionTimeoutHelper.MISSION_TIMEOUT_SECONDS
        isMissionTimeoutWarning = false
        isExecutingMission = true
    }

    private fun handleMissionTimeout() {
        if (!isExecutingMission || isMissionCompleted) return

        val label = activeAlarmState?.label ?: "Alarm"
        // Cancel the AlarmManager fallback so it does not double-fire
        AlarmScheduler(this).cancelReAlarm(alarmId)

        missionDeadlineElapsedMs = 0L
        missionRemainingSeconds = 0
        isExecutingMission = false
        isMissionTimeoutWarning = true

        // Immediately resume alarm audio, vibration, and timeout notification
        val resumeAlarmIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_START_ALARM
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_ALARM_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_MISSION_TIMEOUT, true)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_COUNT, snoozeUsedCount)
        }
        ContextCompat.startForegroundService(this, resumeAlarmIntent)
    }

    private fun completeMissionAndDismiss() {
        AlarmScheduler(this).cancelReAlarm(alarmId)
        missionDeadlineElapsedMs = 0L
        isMissionTimeoutWarning = false
        stopAlarmSoundAndReschedule()
        isExecutingMission = false
        isMissionCompleted = true
    }

    private fun snoozeAlarm() {
        if (!SnoozeHelper.canSnooze(snoozeUsedCount)) {
            Toast.makeText(
                this,
                "Snooze limit reached (${SnoozeHelper.MAX_SNOOZE_COUNT}/${SnoozeHelper.MAX_SNOOZE_COUNT})",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val label = activeAlarmState?.label ?: "Alarm"
        val durationMinutes = SnoozeHelper.clampSnoozeMinutes(
            activeAlarmState?.snoozeMinutes ?: SnoozeHelper.DEFAULT_SNOOZE_MINUTES
        )
        val nextCount = SnoozeHelper.nextSnoozeCount(snoozeUsedCount)
        snoozeUsedCount = nextCount
        missionDeadlineElapsedMs = 0L
        isMissionTimeoutWarning = false

        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_SNOOZE
        }
        startService(serviceIntent)

        val scheduler = AlarmScheduler(this)
        scheduler.scheduleReAlarm(
            alarmId = alarmId,
            delaySeconds = durationMinutes * 60,
            alarmLabel = label,
            isMissionTimeout = false,
            snoozeCount = nextCount
        )

        val remaining = SnoozeHelper.remainingSnoozes(nextCount)
        Toast.makeText(
            this,
            "Snoozed for $durationMinutes min ($remaining/${SnoozeHelper.MAX_SNOOZE_COUNT} left)",
            Toast.LENGTH_SHORT
        ).show()
        finish()
    }

    private fun scheduleReAlarm() {
        val label = activeAlarmState?.label ?: "Alarm"
        missionDeadlineElapsedMs = 0L
        isMissionTimeoutWarning = false

        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP_ALARM
        }
        startService(serviceIntent)

        val scheduler = AlarmScheduler(this)
        scheduler.scheduleReAlarm(
            alarmId = alarmId,
            delaySeconds = 30,
            alarmLabel = label,
            isMissionTimeout = false,
            snoozeCount = snoozeUsedCount
        )
        finish()
    }

    private fun stopAlarmSoundAndReschedule() {
        val serviceIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP_ALARM
        }
        startService(serviceIntent)

        activeAlarmState?.let {
            val repository = AlarmRepository.getInstance(this)
            repository.clearSkipOnce(it.id)
            if (it.repeatDays.isNotEmpty()) {
                val scheduler = AlarmScheduler(this)
                scheduler.schedule(it.copy(skipOnce = false, skippedTriggerTimeMs = 0L))
            }
        }
    }

    private fun dismissAlarmFully() {
        AlarmScheduler(this).cancelReAlarm(alarmId)
        missionDeadlineElapsedMs = 0L
        isMissionTimeoutWarning = false
        stopAlarmSoundAndReschedule()
        finish()
    }

    companion object {
        private const val STATE_EXECUTING_MISSION = "state_executing_mission"
        private const val STATE_MISSION_COMPLETED = "state_mission_completed"
        private const val STATE_MISSION_TIMEOUT_WARNING = "state_mission_timeout_warning"
        private const val STATE_MISSION_DEADLINE_MS = "state_mission_deadline_ms"
        private const val STATE_SNOOZE_USED_COUNT = "state_snooze_used_count"
    }
}

@Composable
fun AlarmRingingContent(
    alarm: Alarm,
    isExecutingMission: Boolean,
    isMissionCompleted: Boolean,
    isMissionTimeoutWarning: Boolean = false,
    missionRemainingSeconds: Int = MissionTimeoutHelper.MISSION_TIMEOUT_SECONDS,
    snoozeUsedCount: Int = 0,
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
                remainingSeconds = missionRemainingSeconds,
                totalTimeoutSeconds = MissionTimeoutHelper.MISSION_TIMEOUT_SECONDS,
                onCompleted = onMissionCompleted,
                onCancelled = onMissionFailed
            )
        }
        else -> {
            val palette = LocalAppPalette.current
            val hasMission = alarm.missionConfig.type != MissionType.NONE
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = palette.screenBackground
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
                        Spacer(modifier = Modifier.height(if (isMissionTimeoutWarning) 8.dp else 24.dp))

                        if (isMissionTimeoutWarning) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(NothingRedAccent.copy(alpha = 0.16f))
                                    .border(1.dp, NothingRedAccent, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Time Expired Warning",
                                    tint = NothingRedAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "TIME'S UP • ALARM RINGING",
                                    color = NothingRedAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.2.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        Text(
                            text = if (isMissionTimeoutWarning) "WARNING" else "ALARM",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 4.sp,
                            color = if (isMissionTimeoutWarning) NothingRedAccent else NothingTextWhite
                        )

                        Spacer(modifier = Modifier.height(20.dp))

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
                                .background(palette.cardBackground)
                                .border(
                                    width = if (palette.isTransparent) 1.dp else 0.dp,
                                    color = if (palette.isTransparent) palette.border else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = alarm.label,
                                color = NothingTextWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (snoozeUsedCount > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (SnoozeHelper.canSnooze(snoozeUsedCount)) {
                                    "Snoozed $snoozeUsedCount/${SnoozeHelper.MAX_SNOOZE_COUNT} • ${SnoozeHelper.formatRemainingLabel(snoozeUsedCount)}"
                                } else {
                                    "Snooze limit reached (${SnoozeHelper.MAX_SNOOZE_COUNT}/${SnoozeHelper.MAX_SNOOZE_COUNT})"
                                },
                                color = if (SnoozeHelper.canSnooze(snoozeUsedCount)) NothingTextSecondary else NothingRedAccent,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (!isMissionTimeoutWarning && hasMission) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Sound pauses for 2 min while doing your mission",
                                color = NothingTextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Middle Warning Card (on timeout) or Pulsing Ring Visualizer
                    if (isMissionTimeoutWarning && hasMission) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, NothingRedAccent.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
                            colors = CardDefaults.cardColors(containerColor = palette.cardBackground),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Mission not completed in 2 minutes",
                                    color = NothingTextWhite,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "The alarm sound has started ringing again. Tap below to pause audio and complete your ${alarm.missionConfig.type.title} mission.",
                                    color = NothingTextSecondary,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    } else {
                        PulsingDotRingVisualizer()
                    }

                    // Bottom Buttons
                    if (isMissionTimeoutWarning && hasMission) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Button(
                                onClick = onStartMission,
                                colors = ButtonDefaults.buttonColors(containerColor = NothingRedAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = NothingTextWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "COMPLETE MISSION",
                                    color = NothingTextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "${alarm.missionConfig.type.title} • Audio pauses for 02:00",
                                color = NothingTextSecondary,
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            val effectiveSnoozeMin = SnoozeHelper.clampSnoozeMinutes(alarm.snoozeMinutes)
                            val canSnooze = SnoozeHelper.canSnooze(snoozeUsedCount)
                            if (canSnooze) {
                                TextButton(onClick = onSnoozeClicked) {
                                    Text(
                                        text = "Snooze $effectiveSnoozeMin min (${SnoozeHelper.formatRemainingLabel(snoozeUsedCount)})",
                                        color = NothingTextSecondary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            } else {
                                Text(
                                    text = "Snooze limit reached (${SnoozeHelper.MAX_SNOOZE_COUNT}/${SnoozeHelper.MAX_SNOOZE_COUNT}) • Complete mission to dismiss",
                                    color = NothingRedAccent,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    } else {
                        val effectiveSnoozeMin = SnoozeHelper.clampSnoozeMinutes(alarm.snoozeMinutes)
                        val canSnooze = SnoozeHelper.canSnooze(snoozeUsedCount)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Snooze Button (max 30 min, max 2 times per alarm)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (canSnooze) palette.cardBackground else palette.surface
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = when {
                                                !canSnooze -> NothingRedAccent.copy(alpha = 0.4f)
                                                palette.isTransparent -> palette.border
                                                else -> Color.Transparent
                                            },
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Button(
                                        onClick = onSnoozeClicked,
                                        enabled = canSnooze,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Transparent,
                                            disabledContainerColor = Color.Transparent
                                        ),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = "zZ",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (canSnooze) NothingTextWhite else NothingTextSecondary.copy(alpha = 0.45f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (canSnooze) "Snooze" else "No Snooze",
                                    color = if (canSnooze) NothingTextWhite else NothingTextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (canSnooze) {
                                        "$effectiveSnoozeMin min • ${SnoozeHelper.formatRemainingLabel(snoozeUsedCount)}"
                                    } else {
                                        SnoozeHelper.formatRemainingLabel(snoozeUsedCount)
                                    },
                                    color = if (canSnooze) NothingTextSecondary else NothingRedAccent,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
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
                                            if (hasMission) {
                                                onStartMission()
                                            } else {
                                                onStopDirectClicked()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = if (hasMission) Icons.Default.PlayArrow else Icons.Default.Stop,
                                            contentDescription = if (hasMission) "Complete Mission" else "Stop Alarm",
                                            tint = NothingTextWhite,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (hasMission) "Task" else "Stop",
                                    color = NothingTextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (hasMission) {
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
}

@Composable
fun AlarmCompletionSuccessPage(
    alarm: Alarm,
    onDoneClicked: () -> Unit
) {
    val palette = LocalAppPalette.current
    val greeting = AlarmGreetingHelper.getGreetingForHour(alarm.hour)
    val successGreen = Color(0xFF4CAF50)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.screenBackground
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (palette.isTransparent) 1.dp else 0.dp,
                            color = if (palette.isTransparent) palette.border else Color.Transparent,
                            shape = RoundedCornerShape(24.dp),
                        ),
                    colors = CardDefaults.cardColors(containerColor = palette.cardBackground),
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
                                .background(palette.surface)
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
