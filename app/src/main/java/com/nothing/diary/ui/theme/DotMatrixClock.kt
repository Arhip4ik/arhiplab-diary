package com.nothing.diary.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val GLYPHS_5X7: Map<Char, List<String>> = mapOf(
    '0' to listOf(
        "01110",
        "10001",
        "10011",
        "10101",
        "11001",
        "10001",
        "01110"
    ),
    '1' to listOf(
        "00100",
        "01100",
        "00100",
        "00100",
        "00100",
        "00100",
        "01110"
    ),
    '2' to listOf(
        "01110",
        "10001",
        "00001",
        "00110",
        "01000",
        "10000",
        "11111"
    ),
    '3' to listOf(
        "11110",
        "00001",
        "00001",
        "01110",
        "00001",
        "00001",
        "11110"
    ),
    '4' to listOf(
        "00010",
        "00110",
        "01010",
        "10010",
        "11111",
        "00010",
        "00010"
    ),
    '5' to listOf(
        "11111",
        "10000",
        "11110",
        "00001",
        "00001",
        "10001",
        "01110"
    ),
    '6' to listOf(
        "01110",
        "10000",
        "10000",
        "11110",
        "10001",
        "10001",
        "01110"
    ),
    '7' to listOf(
        "11111",
        "00001",
        "00010",
        "00100",
        "01000",
        "01000",
        "01000"
    ),
    '8' to listOf(
        "01110",
        "10001",
        "10001",
        "01110",
        "10001",
        "10001",
        "01110"
    ),
    '9' to listOf(
        "01110",
        "10001",
        "10001",
        "01111",
        "00001",
        "00001",
        "01110"
    ),
    ':' to listOf(
        "000",
        "010",
        "010",
        "000",
        "010",
        "010",
        "000"
    )
)

@Composable
fun DotMatrixClock(
    modifier: Modifier = Modifier,
    dotSize: Dp = 5.dp,
    dotSpacing: Dp = 3.dp,
    onFiveTaps: (() -> Unit)? = null
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var tapCount by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(500L)
        }
    }

    val timeString = remember(now.hour, now.minute) {
        "%02d:%02d".format(now.hour, now.minute)
    }
    val blinkOn = (now.second % 2) == 0
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, dd MMM", Locale("ru"))
    }
    val secString = remember(now.second) {
        ":%02d".format(now.second)
    }

    val clickModifier = if (onFiveTaps != null) {
        modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            val ts = System.currentTimeMillis()
            tapCount = if (ts - lastTapMs <= 1800L) tapCount + 1 else 1
            lastTapMs = ts
            if (tapCount >= 5) {
                tapCount = 0
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onFiveTaps()
            }
        }
    } else {
        modifier
    }

    Column(modifier = clickModifier) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Start
        ) {
            timeString.forEachIndexed { index, ch ->
                val isColon = ch == ':'
                DotMatrixChar(
                    char = ch,
                    dotSize = dotSize,
                    dotSpacing = dotSpacing,
                    activeColor = if (isColon && !blinkOn) NothingDotInactive else NothingWhite,
                    accentColon = isColon && blinkOn
                )
                if (index < timeString.lastIndex) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = secString,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = NothingRed,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = now.format(dateFormatter).uppercase(),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            color = NothingMuted
        )
    }
}

@Composable
private fun DotMatrixChar(
    char: Char,
    dotSize: Dp,
    dotSpacing: Dp,
    activeColor: Color,
    accentColon: Boolean = false
) {
    val grid = GLYPHS_5X7[char] ?: GLYPHS_5X7['0']!!
    val cols = grid.first().length
    val rows = grid.size

    val step = dotSize + dotSpacing
    val totalWidth = step * cols - dotSpacing
    val totalHeight = step * rows - dotSpacing

    Canvas(modifier = Modifier.size(width = totalWidth, height = totalHeight)) {
        val radius = dotSize.toPx() / 2f
        val stepPx = step.toPx()

        for (r in 0 until rows) {
            val rowStr = grid[r]
            for (c in 0 until cols) {
                val isOn = rowStr[c] == '1'
                val color = when {
                    isOn && accentColon -> NothingRed
                    isOn -> activeColor
                    else -> NothingDotInactive
                }
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset(
                        x = c * stepPx + radius,
                        y = r * stepPx + radius
                    )
                )
            }
        }
    }
}
