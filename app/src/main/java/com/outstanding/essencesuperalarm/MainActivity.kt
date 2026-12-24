package com.outstanding.essencesuperalarm

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.outstanding.essencesuperalarm.alarm.AlarmScheduler
import com.outstanding.essencesuperalarm.alarm.LockScreenPermissionHelper
import com.outstanding.essencesuperalarm.data.model.Alarm
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.data.repository.AlarmRepository
import com.outstanding.essencesuperalarm.data.repository.RingtoneRepository
import com.outstanding.essencesuperalarm.ui.screens.AboutDeveloperScreen
import com.outstanding.essencesuperalarm.ui.screens.AddEditAlarmScreen
import com.outstanding.essencesuperalarm.ui.screens.AppInfoScreen
import com.outstanding.essencesuperalarm.ui.screens.MainAlarmScreen
import com.outstanding.essencesuperalarm.ui.screens.MissionSelectScreen
import com.outstanding.essencesuperalarm.ui.screens.ObjectScanSelectScreen
import com.outstanding.essencesuperalarm.ui.screens.RingtoneSelectScreen
import com.outstanding.essencesuperalarm.ui.theme.AppThemeManager
import com.outstanding.essencesuperalarm.ui.theme.AppThemeMode
import com.outstanding.essencesuperalarm.ui.theme.EssenceSuperAlarmTheme
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AppScreen {
    MAIN_LIST,
    ADD_EDIT_ALARM,
    MISSION_SELECT,
    OBJECT_SCAN_SELECT,
    RINGTONE_SELECT,
    ABOUT_DEVELOPER,
    APP_INFO,
}

class MainActivity : ComponentActivity() {

    private lateinit var repository: AlarmRepository
    private lateinit var ringtoneRepository: RingtoneRepository
    private lateinit var scheduler: AlarmScheduler
    private var shouldShowFullScreenPrompt by mutableStateOf(false)
    private var activeThemeMode by mutableStateOf(AppThemeMode.DARK)
    private var wallpaperRefreshTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        activeThemeMode = AppThemeManager.applyActivityTheme(this)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AppThemeManager.applyWindowWallpaperFlags(this, activeThemeMode)

        repository = AlarmRepository.getInstance(this)
        ringtoneRepository = RingtoneRepository.getInstance(this)
        scheduler = AlarmScheduler(this)

        requestRequiredPermissions()
        refreshFullScreenIntentPermission()

        setContent {
            LaunchedEffect(activeThemeMode, wallpaperRefreshTick) {
                if (activeThemeMode == AppThemeMode.TRANSPARENT) {
                    val isLight = withContext(Dispatchers.IO) {
                        AppThemeManager.isWallpaperLight(
                            context = this@MainActivity,
                            isLockScreen = false,
                        )
                    }
                    AppThemeManager.applySystemBarAppearance(
                        activity = this@MainActivity,
                        isLightBackground = isLight,
                    )
                }
            }

            EssenceSuperAlarmTheme(themeMode = activeThemeMode) {
                val palette = LocalAppPalette.current
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = palette.screenBackground,
                ) {
                    EssenceSuperAlarmApp(
                        repository = repository,
                        ringtoneRepository = ringtoneRepository,
                        scheduler = scheduler,
                        currentThemeMode = activeThemeMode,
                        onThemeModeSelected = { newMode ->
                            changeThemeMode(newMode)
                        },
                        needsFullScreenPermission = shouldShowFullScreenPrompt,
                        onRequestFullScreenPermission = { openFullScreenIntentSettings() },
                        onDismissFullScreenPermission = { dismissFullScreenIntentPrompt() },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        repository.clearExpiredSkipOnce()
        refreshFullScreenIntentPermission()
        val storedMode = AppThemeManager.getThemeMode(this)
        if (storedMode != activeThemeMode) {
            restartWithCurrentTheme()
            return
        }
        if (activeThemeMode == AppThemeMode.TRANSPARENT) {
            AppThemeManager.alignWallpaperToScreen(this)
            wallpaperRefreshTick++
        }
    }

    private fun changeThemeMode(newMode: AppThemeMode) {
        if (newMode == activeThemeMode) return
        AppThemeManager.setThemeMode(this, newMode)
        activeThemeMode = newMode
        restartWithCurrentTheme()
    }

    private fun restartWithCurrentTheme() {
        val restartIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION,
            )
        }
        startActivity(restartIntent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
        finish()
    }

    private fun refreshFullScreenIntentPermission() {
        shouldShowFullScreenPrompt = LockScreenPermissionHelper.checkAndSyncShouldPrompt(this)
    }

    private fun dismissFullScreenIntentPrompt() {
        LockScreenPermissionHelper.markPromptHandled(this)
        shouldShowFullScreenPrompt = false
    }

    private fun openFullScreenIntentSettings() {
        LockScreenPermissionHelper.markPromptHandled(this)
        shouldShowFullScreenPrompt = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    Uri.parse("package:$packageName")
                )
                startActivity(intent)
            } catch (_: Exception) {
                val fallback = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$packageName")
                )
                startActivity(fallback)
            }
        }
    }

    private fun requestRequiredPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.CAMERA)
        }

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsToRequest.toTypedArray(),
                101
            )
        }
    }
}

@Composable
fun EssenceSuperAlarmApp(
    repository: AlarmRepository,
    ringtoneRepository: RingtoneRepository,
    scheduler: AlarmScheduler,
    currentThemeMode: AppThemeMode = AppThemeMode.DARK,
    onThemeModeSelected: (AppThemeMode) -> Unit = {},
    needsFullScreenPermission: Boolean = false,
    onRequestFullScreenPermission: () -> Unit = {},
    onDismissFullScreenPermission: () -> Unit = {}
) {
    var currentScreen by remember { mutableStateOf(AppScreen.MAIN_LIST) }
    var editingAlarm by remember { mutableStateOf<Alarm?>(null) }
    var currentDraftAlarm by remember { mutableStateOf<Alarm?>(null) }

    val alarms by repository.alarms.collectAsState()
    val customRingtones by ringtoneRepository.customRingtones.collectAsState()
    val context = LocalContext.current

    BackHandler(enabled = currentScreen != AppScreen.MAIN_LIST) {
        currentScreen = when (currentScreen) {
            AppScreen.MAIN_LIST -> AppScreen.MAIN_LIST
            AppScreen.ADD_EDIT_ALARM -> AppScreen.MAIN_LIST
            AppScreen.MISSION_SELECT -> AppScreen.ADD_EDIT_ALARM
            AppScreen.OBJECT_SCAN_SELECT -> AppScreen.MISSION_SELECT
            AppScreen.RINGTONE_SELECT -> AppScreen.ADD_EDIT_ALARM
            AppScreen.ABOUT_DEVELOPER -> AppScreen.MAIN_LIST
            AppScreen.APP_INFO -> AppScreen.MAIN_LIST
        }
    }

    when (currentScreen) {
        AppScreen.MAIN_LIST -> {
            MainAlarmScreen(
                alarms = alarms,
                needsFullScreenPermission = needsFullScreenPermission,
                onRequestFullScreenPermission = onRequestFullScreenPermission,
                onDismissFullScreenPermission = onDismissFullScreenPermission,
                onToggleAlarm = { id, isEnabled ->
                    repository.toggleAlarm(id, isEnabled)
                    val alarm = repository.getAlarmById(id)
                    alarm?.let {
                        if (isEnabled) scheduler.schedule(it) else scheduler.cancel(it.id)
                    }
                },
                onToggleSkipOnce = { alarm ->
                    if (alarm.hasActiveSkip()) {
                        repository.clearSkipOnce(alarm.id)
                        val updated = repository.getAlarmById(alarm.id)
                        if (updated != null && updated.isEnabled) {
                            scheduler.schedule(updated)
                        }
                        Toast.makeText(
                            context,
                            "Skip cancelled • Alarm will ring as scheduled",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (alarm.isEnabled) {
                        val now = System.currentTimeMillis()
                        val skipTargetMs = AlarmScheduler.calculateNextTriggerTime(
                            hour = alarm.hour,
                            minute = alarm.minute,
                            repeatDays = alarm.repeatDays,
                            fromTimeMs = now
                        )
                        repository.setSkipOnce(alarm.id, skipTargetMs)
                        val updated = repository.getAlarmById(alarm.id)
                        if (updated != null) {
                            scheduler.schedule(updated)
                            val nextTriggerMs = AlarmScheduler.calculateTriggerTimeForAlarm(updated, now)
                            val skippedLabel = AlarmScheduler.formatShortDayLabel(skipTargetMs, now)
                            val nextLabel = AlarmScheduler.formatShortDayLabel(nextTriggerMs, now)
                            Toast.makeText(
                                context,
                                "Skipping $skippedLabel • Next ring: $nextLabel",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                onDeleteAlarm = { id ->
                    scheduler.cancel(id)
                    repository.deleteAlarm(id)
                },
                onAlarmClicked = { alarm ->
                    editingAlarm = alarm
                    currentDraftAlarm = alarm
                    currentScreen = AppScreen.ADD_EDIT_ALARM
                },
                onAddAlarmClicked = {
                    editingAlarm = null
                    currentDraftAlarm = Alarm()
                    currentScreen = AppScreen.ADD_EDIT_ALARM
                },
                onOpenDeveloperDetails = {
                    currentScreen = AppScreen.ABOUT_DEVELOPER
                },
                onOpenAppInfo = {
                    currentScreen = AppScreen.APP_INFO
                },
                currentThemeMode = currentThemeMode,
                onThemeModeSelected = onThemeModeSelected,
            )
        }

        AppScreen.ADD_EDIT_ALARM -> {
            AddEditAlarmScreen(
                initialAlarm = currentDraftAlarm,
                onDraftUpdated = { draft ->
                    currentDraftAlarm = draft
                },
                onSaveAlarm = { savedAlarm ->
                    val previous = editingAlarm
                    val scheduleChanged = previous != null && (
                        previous.hour != savedAlarm.hour ||
                            previous.minute != savedAlarm.minute ||
                            previous.repeatDays != savedAlarm.repeatDays
                        )
                    val alarmToSave = if (previous == null || scheduleChanged) {
                        savedAlarm.copy(skipOnce = false, skippedTriggerTimeMs = 0L)
                    } else {
                        savedAlarm
                    }
                    repository.addOrUpdateAlarm(alarmToSave)
                    if (alarmToSave.isEnabled) {
                        scheduler.schedule(alarmToSave)
                    } else {
                        scheduler.cancel(alarmToSave.id)
                    }
                    currentScreen = AppScreen.MAIN_LIST
                },
                onNavigateToMissionSelect = {
                    currentScreen = AppScreen.MISSION_SELECT
                },
                onNavigateToRingtoneSelect = {
                    currentScreen = AppScreen.RINGTONE_SELECT
                },
                onBackClicked = {
                    currentScreen = AppScreen.MAIN_LIST
                }
            )
        }

        AppScreen.MISSION_SELECT -> {
            MissionSelectScreen(
                currentMission = currentDraftAlarm?.missionConfig ?: MissionConfig(),
                onMissionSelected = { selectedConfig ->
                    currentDraftAlarm = currentDraftAlarm?.copy(missionConfig = selectedConfig)
                    currentScreen = AppScreen.ADD_EDIT_ALARM
                },
                onNavigateToObjectScanSelect = {
                    currentScreen = AppScreen.OBJECT_SCAN_SELECT
                },
                onBackClicked = {
                    currentScreen = AppScreen.ADD_EDIT_ALARM
                }
            )
        }

        AppScreen.OBJECT_SCAN_SELECT -> {
            ObjectScanSelectScreen(
                currentSelectedObjects = currentDraftAlarm?.missionConfig?.getResolvedTargetObjects()
                    ?: listOf("Coffee"),
                currentSavePhotoToGallery = currentDraftAlarm?.missionConfig?.saveScannedPhotoToGallery ?: false,
                onObjectsSelected = { selectedObjs, savePhotoToGallery ->
                    val normalized = selectedObjs.ifEmpty { listOf("Coffee") }
                    val updatedConfig = (currentDraftAlarm?.missionConfig ?: MissionConfig()).copy(
                        type = com.outstanding.essencesuperalarm.data.model.MissionType.OBJECT_SCAN,
                        targetObject = normalized.first(),
                        targetObjects = normalized,
                        saveScannedPhotoToGallery = savePhotoToGallery
                    )
                    currentDraftAlarm = currentDraftAlarm?.copy(missionConfig = updatedConfig)
                    currentScreen = AppScreen.ADD_EDIT_ALARM
                },
                onBackClicked = {
                    currentScreen = AppScreen.MISSION_SELECT
                }
            )
        }

        AppScreen.RINGTONE_SELECT -> {
            RingtoneSelectScreen(
                currentRingtoneName = currentDraftAlarm?.ringtoneName ?: "Nothing Ringtone 01",
                currentRingtoneUri = currentDraftAlarm?.ringtoneUri ?: "default",
                customRingtones = customRingtones,
                onAddCustomSound = { uri ->
                    val addedSound = ringtoneRepository.addCustomSoundFromUri(uri)
                    if (addedSound != null) {
                        currentDraftAlarm = currentDraftAlarm?.copy(
                            ringtoneName = addedSound.name,
                            ringtoneUri = addedSound.uriOrPath
                        )
                    }
                },
                onDeleteCustomSound = { id ->
                    ringtoneRepository.deleteCustomRingtone(id)
                },
                onRingtoneSelected = { name, uriOrPath ->
                    currentDraftAlarm = currentDraftAlarm?.copy(
                        ringtoneName = name,
                        ringtoneUri = uriOrPath
                    )
                    currentScreen = AppScreen.ADD_EDIT_ALARM
                },
                onBackClicked = {
                    currentScreen = AppScreen.ADD_EDIT_ALARM
                }
            )
        }

        AppScreen.ABOUT_DEVELOPER -> {
            AboutDeveloperScreen(
                onBackClicked = {
                    currentScreen = AppScreen.MAIN_LIST
                }
            )
        }

        AppScreen.APP_INFO -> {
            AppInfoScreen(
                onBackClicked = {
                    currentScreen = AppScreen.MAIN_LIST
                }
            )
        }
    }
}
