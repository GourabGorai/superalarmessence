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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhonelinkRing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.data.model.MissionConfig
import com.outstanding.essencesuperalarm.data.model.MissionType
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite

@Composable
fun MissionSelectScreen(
    currentMission: MissionConfig,
    onMissionSelected: (MissionConfig) -> Unit,
    onNavigateToObjectScanSelect: () -> Unit,
    onBackClicked: () -> Unit
) {
    val categories = listOf("Default", "Popular", "Focus", "Movement")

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
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = NothingTextWhite
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mission",
                    color = NothingTextWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                categories.forEach { category ->
                    val categoryMissions = MissionType.values().filter { it.category == category }
                    if (categoryMissions.isNotEmpty()) {
                        item {
                            Text(
                                text = category,
                                color = NothingTextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                            )

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = NothingCardBg),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    categoryMissions.forEachIndexed { index, missionType ->
                                        val isSelected = currentMission.type == missionType

                                        MissionRowItem(
                                            missionType = missionType,
                                            isSelected = isSelected,
                                            onClick = {
                                                if (missionType == MissionType.OBJECT_SCAN) {
                                                    onNavigateToObjectScanSelect()
                                                } else {
                                                    onMissionSelected(MissionConfig(type = missionType))
                                                }
                                            }
                                        )

                                        if (index < categoryMissions.size - 1) {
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
                }
            }
        }
    }
}

@Composable
fun MissionRowItem(
    missionType: MissionType,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val (icon, iconBg) = getMissionIconAndColor(missionType)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon Container
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = missionType.title,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = missionType.title,
                color = NothingTextWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = missionType.description,
                color = NothingTextSecondary,
                fontSize = 12.sp
            )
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

fun getMissionIconAndColor(type: MissionType): Pair<ImageVector, Color> {
    return when (type) {
        MissionType.NONE -> Pair(Icons.Default.NotificationsOff, Color(0xFF666666))
        MissionType.MATH -> Pair(Icons.Default.Calculate, Color(0xFF5C6BC0))
        MissionType.OBJECT_SCAN -> Pair(Icons.Default.CameraAlt, Color(0xFF26A69A))
        MissionType.PUSH_UP -> Pair(Icons.Default.FitnessCenter, Color(0xFFFF7043))
        MissionType.TYPING -> Pair(Icons.Default.Keyboard, Color(0xFF66BB6A))
        MissionType.MEMORY -> Pair(Icons.Default.GridOn, Color(0xFFFFA726))
        MissionType.TRIVIA -> Pair(Icons.Default.QuestionAnswer, Color(0xFF29B6F6))
        MissionType.SHAKE -> Pair(Icons.Default.PhonelinkRing, Color(0xFFAB47BC))
        MissionType.STEP -> Pair(Icons.Default.DirectionsWalk, Color(0xFFEC407A))
        MissionType.QR_SCAN -> Pair(Icons.Default.QrCodeScanner, Color(0xFF7E57C2))
    }
}
