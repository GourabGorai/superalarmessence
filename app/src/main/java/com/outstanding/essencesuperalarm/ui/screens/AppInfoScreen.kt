package com.outstanding.essencesuperalarm.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingBorder
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite

private val AppInfoBodyText = Color(0xFFCCCCCC)
private val AppInfoIconBoxBg = Color(0xFF2C2C2E)

private data class AppFeatureItem(
    val icon: ImageVector,
    val title: String,
    val description: String,
)

private val KeyFeatures = listOf(
    AppFeatureItem(
        icon = Icons.Default.Psychology,
        title = "Smart Wake-Up Missions",
        description = "Math, AI Object Scan with multi-object random selection, Push-Up, Typing, Memory, Trivia Quiz, Shake, Step, and QR/Barcode Scan.",
    ),
    AppFeatureItem(
        icon = Icons.Default.Timer,
        title = "2-Minute Mission Safety Net",
        description = "Alarm audio pauses while you complete your mission and automatically starts ringing again with a warning if time runs out.",
    ),
    AppFeatureItem(
        icon = Icons.Default.Keyboard,
        title = "Emergency Typing Fallback",
        description = "Available on every mission type — accurately type the displayed phrase to dismiss the alarm if you cannot finish the primary task.",
    ),
    AppFeatureItem(
        icon = Icons.Default.AlarmOff,
        title = "Snooze & Skip Once",
        description = "Configurable snooze duration up to 30 minutes (max 2 times) and one-tap Skip Once to bypass just the next scheduled ring.",
    ),
    AppFeatureItem(
        icon = Icons.Default.MusicNote,
        title = "Custom Sounds & Lock-Screen Wake",
        description = "Pick built-in or custom audio ringtones with exact alarm scheduling, full-screen lock-screen wake, and reboot persistence.",
    ),
    AppFeatureItem(
        icon = Icons.Default.Bedtime,
        title = "Timer, Stopwatch & Bedtime",
        description = "Essential timekeeping companions designed in the same minimalist dot-matrix interface.",
    ),
)

private val PermissionsUsed = listOf(
    "Exact Alarms",
    "Notifications",
    "Full-Screen Intent",
    "Camera (Object Scan)",
    "Vibration",
    "Boot Completed",
)

@Composable
fun AppInfoScreen(
    onBackClicked: () -> Unit,
) {
    val context = LocalContext.current
    val appDetails = remember(context) {
        try {
            @Suppress("DEPRECATION")
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            val versionName = info.versionName ?: "1.0"
            val versionCode = info.longVersionCode
            Triple(versionName, versionCode, context.packageName)
        } catch (_: Exception) {
            Triple("1.0", 1L, "com.outstanding.essencesuperalarm")
        }
    }
    val (versionName, versionCode, packageName) = appDetails

    val palette = LocalAppPalette.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.screenBackground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NothingTextWhite,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "APP INFO",
                    color = NothingTextWhite,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 3.sp,
                )
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // App Icon Badge
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(NothingCardBg)
                        .border(1.dp, NothingBorder, RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NothingRedAccent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = "Essence Super Alarm",
                            tint = NothingRedAccent,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Essence Super Alarm",
                    color = NothingTextWhite,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Version $versionName (Build $versionCode)",
                    color = NothingRedAccent,
                    fontSize = 12.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "by Outstanding Koders",
                    color = NothingTextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )

                // OVERVIEW Section
                AppInfoSectionHeader(title = "OVERVIEW", topSpacing = 22.dp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Essence Super Alarm is a minimalist, dot-matrix alarm clock built to make waking up reliable and intentional. Combine customizable wake-up missions and on-device AI object scanning with smart snooze limits, skip-once scheduling, and offline-first privacy.",
                    color = AppInfoBodyText,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.fillMaxWidth(),
                )

                // KEY FEATURES Section
                AppInfoSectionHeader(title = "KEY FEATURES", topSpacing = 18.dp)
                Spacer(modifier = Modifier.height(8.dp))
                KeyFeatures.forEachIndexed { index, feature ->
                    AppInfoFeatureCard(feature = feature)
                    if (index < KeyFeatures.lastIndex) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // PRIVACY & PERMISSIONS Section
                AppInfoSectionHeader(title = "PRIVACY & PERMISSIONS", topSpacing = 18.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NothingDarkSurface)
                        .border(1.dp, NothingBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppInfoIconBoxBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = NothingRedAccent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "100% On-Device & Offline",
                            color = NothingTextWhite,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "No internet permission is requested. Alarms, preferences, and ML Kit object detection run locally on your phone.",
                            color = NothingTextSecondary,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PermissionsUsed.forEach { permission ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NothingCardBg)
                                .border(1.dp, NothingBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = permission,
                                color = NothingTextSecondary,
                                fontSize = 11.5.sp,
                            )
                        }
                    }
                }

                // BUILD DETAILS Section
                AppInfoSectionHeader(title = "BUILD DETAILS", topSpacing = 18.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NothingDarkSurface)
                        .border(1.dp, NothingBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    BuildDetailRow(label = "Package", value = packageName)
                    DetailDivider()
                    BuildDetailRow(label = "Version", value = "$versionName ($versionCode)")
                    DetailDivider()
                    BuildDetailRow(label = "Min Android", value = "Android 11 (API 30)")
                    DetailDivider()
                    BuildDetailRow(label = "Target SDK", value = "API 37")
                    DetailDivider()
                    BuildDetailRow(label = "Stack", value = "Compose • CameraX • ML Kit")
                    DetailDivider()
                    BuildDetailRow(label = "Studio", value = "Outstanding Koders")
                }

                Spacer(modifier = Modifier.height(22.dp))

                // System App Info Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NothingRedAccent)
                        .clickable {
                            try {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    "package:$packageName".toUri(),
                                )
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    "Unable to open system app settings",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "System App Settings",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Open System App Settings",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open Settings",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Essence Super Alarm • Made by Outstanding Koders",
                    color = NothingTextSecondary.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun AppInfoSectionHeader(
    title: String,
    topSpacing: Dp,
) {
    Spacer(modifier = Modifier.height(topSpacing))
    Text(
        text = title,
        color = NothingTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 1.2.sp,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AppInfoFeatureCard(feature: AppFeatureItem) {
    val palette = LocalAppPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .border(1.dp, palette.border.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AppInfoIconBoxBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = null,
                tint = NothingRedAccent,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = feature.title,
                color = NothingTextWhite,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = feature.description,
                color = NothingTextSecondary,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
            )
        }
    }
}

@Composable
private fun BuildDetailRow(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = NothingTextSecondary,
            fontSize = 12.sp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            color = NothingTextWhite,
            fontSize = 11.5.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(
        color = NothingBorder.copy(alpha = 0.5f),
        thickness = 1.dp,
    )
}
