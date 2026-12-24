package com.outstanding.essencesuperalarm.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.ui.components.DotMatrixHeaderTitle
import com.outstanding.essencesuperalarm.ui.components.DotMatrixTimeDisplay
import com.outstanding.essencesuperalarm.ui.theme.NothingBlack
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import kotlinx.coroutines.delay

@Composable
fun TimerScreen() {
    var totalSeconds by remember { mutableIntStateOf(300) } // 5 minutes default
    var secondsLeft by remember { mutableIntStateOf(300) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, secondsLeft) {
        if (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        } else if (secondsLeft == 0) {
            isRunning = false
        }
    }

    val minutes = secondsLeft / 60
    val secs = secondsLeft % 60
    val formatted = String.format("%02d:%02d", minutes, secs)

    val palette = LocalAppPalette.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.screenBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            DotMatrixHeaderTitle(
                text = "TIMER",
                modifier = Modifier.padding(top = 16.dp)
            )

            // Timer Progress Circle
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { if (totalSeconds > 0) secondsLeft.toFloat() / totalSeconds else 0f },
                    modifier = Modifier.fillMaxSize(),
                    color = NothingRedAccent,
                    strokeWidth = 10.dp,
                    trackColor = NothingCardBg
                )

                DotMatrixTimeDisplay(
                    timeString = formatted,
                    amPm = "",
                    dotSize = 5.dp,
                    dotSpacing = 2.5.dp
                )
            }

            // Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        isRunning = false
                        secondsLeft = totalSeconds
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NothingCardBg),
                    modifier = Modifier.size(70.dp),
                    shape = CircleShape
                ) {
                    Text("Reset", color = NothingTextWhite, fontSize = 12.sp)
                }

                Button(
                    onClick = { isRunning = !isRunning },
                    colors = ButtonDefaults.buttonColors(containerColor = NothingRedAccent),
                    modifier = Modifier.size(70.dp),
                    shape = CircleShape
                ) {
                    Text(if (isRunning) "PAUSE" else "START", color = NothingTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
