package com.outstanding.essencesuperalarm.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 5x7 Matrix patterns for digits and symbols
object DotMatrixPatterns {
    val DIGITS: Map<Char, Array<IntArray>> = mapOf(
        '0' to arrayOf(
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 1, 1),
            intArrayOf(1, 0, 1, 0, 1),
            intArrayOf(1, 1, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 1, 1, 1, 0)
        ),
        '1' to arrayOf(
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 1, 1, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 1, 1, 1, 0)
        ),
        '2' to arrayOf(
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 0, 0, 0, 1),
            intArrayOf(0, 0, 1, 1, 0),
            intArrayOf(0, 1, 0, 0, 0),
            intArrayOf(1, 0, 0, 0, 0),
            intArrayOf(1, 1, 1, 1, 1)
        ),
        '3' to arrayOf(
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 0, 0, 0, 1),
            intArrayOf(0, 0, 1, 1, 0),
            intArrayOf(0, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 1, 1, 1, 0)
        ),
        '4' to arrayOf(
            intArrayOf(0, 0, 0, 1, 0),
            intArrayOf(0, 0, 1, 1, 0),
            intArrayOf(0, 1, 0, 1, 0),
            intArrayOf(1, 0, 0, 1, 0),
            intArrayOf(1, 1, 1, 1, 1),
            intArrayOf(0, 0, 0, 1, 0),
            intArrayOf(0, 0, 0, 1, 0)
        ),
        '5' to arrayOf(
            intArrayOf(1, 1, 1, 1, 1),
            intArrayOf(1, 0, 0, 0, 0),
            intArrayOf(1, 1, 1, 1, 0),
            intArrayOf(0, 0, 0, 0, 1),
            intArrayOf(0, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 1, 1, 1, 0)
        ),
        '6' to arrayOf(
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(1, 0, 0, 0, 0),
            intArrayOf(1, 1, 1, 1, 0),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 1, 1, 1, 0)
        ),
        '7' to arrayOf(
            intArrayOf(1, 1, 1, 1, 1),
            intArrayOf(0, 0, 0, 0, 1),
            intArrayOf(0, 0, 0, 1, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 1, 0, 0, 0),
            intArrayOf(0, 1, 0, 0, 0),
            intArrayOf(0, 1, 0, 0, 0)
        ),
        '8' to arrayOf(
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 1, 1, 1, 0)
        ),
        '9' to arrayOf(
            intArrayOf(0, 1, 1, 1, 0),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 1, 1, 1, 1),
            intArrayOf(0, 0, 0, 0, 1),
            intArrayOf(1, 0, 0, 0, 1),
            intArrayOf(0, 1, 1, 1, 0)
        ),
        ':' to arrayOf(
            intArrayOf(0, 0, 0, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 0, 0, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 0, 1, 0, 0),
            intArrayOf(0, 0, 0, 0, 0)
        )
    )
}

@Composable
fun DotMatrixDigit(
    char: Char,
    activeColor: Color = Color.White,
    inactiveColor: Color = Color(0xFF222222),
    dotSize: Dp = 4.dp,
    dotSpacing: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    val pattern = DotMatrixPatterns.DIGITS[char] ?: DotMatrixPatterns.DIGITS['0']!!
    val rows = 7
    val cols = pattern[0].size

    val totalWidth = (dotSize * cols) + (dotSpacing * (cols - 1))
    val totalHeight = (dotSize * rows) + (dotSpacing * (rows - 1))

    Canvas(
        modifier = modifier
            .width(totalWidth)
            .height(totalHeight)
    ) {
        val dotRadiusPx = dotSize.toPx() / 2f
        val dotSpacingPx = dotSpacing.toPx()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val isActive = pattern[r][c] == 1
                val cx = (c * (dotSize.toPx() + dotSpacingPx)) + dotRadiusPx
                val cy = (r * (dotSize.toPx() + dotSpacingPx)) + dotRadiusPx

                drawCircle(
                    color = if (isActive) activeColor else inactiveColor,
                    radius = dotRadiusPx,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

@Composable
fun DotMatrixTimeDisplay(
    timeString: String, // e.g. "06:30"
    amPm: String = "AM",
    activeColor: Color = Color.White,
    dotSize: Dp = 4.5.dp,
    dotSpacing: Dp = 2.5.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        for (char in timeString) {
            DotMatrixDigit(
                char = char,
                activeColor = activeColor,
                dotSize = dotSize,
                dotSpacing = dotSpacing,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }
        Text(
            text = amPm,
            color = activeColor.copy(alpha = 0.9f),
            fontSize = (dotSize.value * 3.5).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(start = 6.dp)
        )
    }
}

@Composable
fun DotMatrixHeaderTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.White
) {
    Text(
        text = text.uppercase(),
        color = color,
        fontSize = 24.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Monospace,
        letterSpacing = 4.sp,
        modifier = modifier
    )
}
