package com.outstanding.essencesuperalarm.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.data.model.BuiltInRingtones
import com.outstanding.essencesuperalarm.data.model.CustomRingtone
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import java.io.File

@Composable
fun RingtoneSelectScreen(
    currentRingtoneName: String,
    currentRingtoneUri: String,
    customRingtones: List<CustomRingtone>,
    onAddCustomSound: (Uri) -> Unit,
    onDeleteCustomSound: (String) -> Unit,
    onRingtoneSelected: (name: String, uriOrPath: String) -> Unit,
    onBackClicked: () -> Unit
) {
    val context = LocalContext.current
    var selectedName by remember { mutableStateOf(currentRingtoneName) }
    var selectedUri by remember { mutableStateOf(currentRingtoneUri) }

    // Audio Preview Player
    var playingUri by remember { mutableStateOf<String?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopPreview() {
        mediaPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
        playingUri = null
    }

    fun playPreview(uriOrPath: String) {
        stopPreview()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (uriOrPath == "default" || uriOrPath.isEmpty()) {
                    val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    setDataSource(context, defaultUri)
                } else if (uriOrPath.startsWith("/")) {
                    setDataSource(uriOrPath)
                } else if (uriOrPath.startsWith("content://")) {
                    setDataSource(context, Uri.parse(uriOrPath))
                } else { // Built-in simulation fallback
                    val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    setDataSource(context, defaultUri)
                }
                prepare()
                start()
            }
            mediaPlayer = player
            playingUri = uriOrPath
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopPreview()
        }
    }

    // SAF Audio Picker Launcher
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onAddCustomSound(uri)
        }
    }

    val palette = LocalAppPalette.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.screenBackground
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
                IconButton(onClick = {
                    stopPreview()
                    onBackClicked()
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = NothingTextWhite
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ALARM SOUND",
                    color = NothingTextWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Add Custom Sound Button
                item {
                    Button(
                        onClick = { audioPickerLauncher.launch("audio/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = NothingCardBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Custom Sound",
                            tint = NothingRedAccent
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Add Sound From Device",
                            color = NothingTextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 2. Custom Sounds Section
                if (customRingtones.isNotEmpty()) {
                    item {
                        Text(
                            text = "CUSTOM SOUNDS",
                            color = NothingRedAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = NothingCardBg),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column {
                                customRingtones.forEachIndexed { index, customItem ->
                                    val isSelected = selectedName == customItem.name || selectedUri == customItem.uriOrPath
                                    val isPlaying = playingUri == customItem.uriOrPath

                                    RingtoneRowItem(
                                        name = customItem.name,
                                        subtitle = "Custom Sound",
                                        isSelected = isSelected,
                                        isPlaying = isPlaying,
                                        isDeletable = true,
                                        onPlayToggle = {
                                            if (isPlaying) stopPreview() else playPreview(customItem.uriOrPath)
                                        },
                                        onSelect = {
                                            selectedName = customItem.name
                                            selectedUri = customItem.uriOrPath
                                            playPreview(customItem.uriOrPath)
                                        },
                                        onDelete = {
                                            stopPreview()
                                            onDeleteCustomSound(customItem.id)
                                        }
                                    )

                                    if (index < customRingtones.size - 1) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(1.dp)
                                                .background(NothingDarkSurface)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Built-In & System Sounds Section
                item {
                    Text(
                        text = "BUILT-IN RINGTONES",
                        color = NothingTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = NothingCardBg),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column {
                            BuiltInRingtones.list.forEachIndexed { index, builtIn ->
                                val isSelected = selectedName == builtIn.name || (selectedUri == builtIn.uriOrPath && selectedName.isEmpty())
                                val isPlaying = playingUri == builtIn.uriOrPath

                                RingtoneRowItem(
                                    name = builtIn.name,
                                    subtitle = "Default Ringtone",
                                    isSelected = isSelected,
                                    isPlaying = isPlaying,
                                    isDeletable = false,
                                    onPlayToggle = {
                                        if (isPlaying) stopPreview() else playPreview(builtIn.uriOrPath)
                                    },
                                    onSelect = {
                                        selectedName = builtIn.name
                                        selectedUri = builtIn.uriOrPath
                                        playPreview(builtIn.uriOrPath)
                                    },
                                    onDelete = {}
                                )

                                if (index < BuiltInRingtones.list.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(NothingDarkSurface)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Confirm Save Button
            Button(
                onClick = {
                    stopPreview()
                    onRingtoneSelected(selectedName, selectedUri)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NothingTextWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "SELECT SOUND",
                    color = NothingBlack,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun RingtoneRowItem(
    name: String,
    subtitle: String,
    isSelected: Boolean,
    isPlaying: Boolean,
    isDeletable: Boolean,
    onPlayToggle: () -> Unit,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Play / Pause Preview Button
        IconButton(
            onClick = onPlayToggle,
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isPlaying) NothingRedAccent else NothingDarkSurface)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Preview Sound",
                tint = NothingTextWhite,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                color = if (isSelected) NothingRedAccent else NothingTextWhite,
                fontSize = 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = NothingTextSecondary,
                fontSize = 12.sp
            )
        }

        if (isDeletable) {
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete custom sound",
                    tint = NothingTextSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = NothingRedAccent,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
