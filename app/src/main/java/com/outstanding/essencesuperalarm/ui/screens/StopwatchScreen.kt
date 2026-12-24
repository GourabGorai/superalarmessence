package com.outstanding.essencesuperalarm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.ui.components.DotMatrixHeaderTitle
import com.outstanding.essencesuperalarm.ui.components.DotMatrixTimeDisplay
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite
import kotlinx.coroutines.delay

@Composable
fun StopwatchScreen() {
    var elapsedMillis by remember { mutableLongStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        val startTime = System.currentTimeMillis() - elapsedMillis
        while (isRunning) {
            elapsedMillis = System.currentTimeMillis() - startTime
            delay(10L)
        }
    }

    val totalSecs = elapsedMillis / 1000
    val minutes = totalSecs / 60
    val seconds = totalSecs % 60
    val millis = (elapsedMillis % 1000) / 10

    val formatted = String.format("%02d:%02d", minutes, seconds)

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
                text = "STOPWATCH",
                modifier = Modifier.padding(top = 16.dp)
            )

            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    DotMatrixTimeDisplay(
                        timeString = formatted,
                        amPm = "",
                        dotSize = 5.dp,
                        dotSpacing = 2.5.dp
                    )
                    Text(
                        text = String.format(".%02d", millis),
                        color = NothingRedAccent,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        isRunning = false
                        elapsedMillis = 0L
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NothingCardBg),
                    modifier = Modifier.size(70.dp),
                    shape = CircleShape
                ) {
                    Text("RESET", color = NothingTextWhite, fontSize = 11.sp)
                }

                Button(
                    onClick = { isRunning = !isRunning },
                    colors = ButtonDefaults.buttonColors(containerColor = NothingRedAccent),
                    modifier = Modifier.size(70.dp),
                    shape = CircleShape
                ) {
                    Text(if (isRunning) "STOP" else "START", color = NothingTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
