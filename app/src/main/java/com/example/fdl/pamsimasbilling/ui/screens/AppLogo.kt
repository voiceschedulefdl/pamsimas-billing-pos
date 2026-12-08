package com.example.fdl.pamsimasbilling.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AppLogo(
    ukuran: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    val primaryBlue = Color(0xFF3498DB)
    val lightBlue = Color(0xFFEBF5FF)

    Box(
        modifier = modifier
            .size(ukuran)
            .clip(CircleShape)
            .background(lightBlue)
            .border(2.dp, primaryBlue.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ukuran * 0.55f)) {
            val path = Path().apply {
                moveTo(size.width / 2f, 0f)
                cubicTo(
                    size.width * 0.1f, size.height * 0.5f,
                    0f, size.height * 0.75f,
                    0f, size.height * 0.85f
                )
                cubicTo(
                    0f, size.height,
                    size.width * 0.22f, size.height,
                    size.width / 2f, size.height
                )
                cubicTo(
                    size.width * 0.78f, size.height,
                    size.width, size.height,
                    size.width, size.height * 0.85f
                )
                cubicTo(
                    size.width, size.height * 0.75f,
                    size.width * 0.9f, size.height * 0.5f,
                    size.width / 2f, 0f
                )
                close()
            }
            drawPath(path, color = primaryBlue)
        }
    }
}