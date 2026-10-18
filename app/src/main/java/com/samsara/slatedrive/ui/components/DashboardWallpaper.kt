package com.samsara.slatedrive.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.samsara.slatedrive.data.model.WallpaperMode

@Composable
fun DashboardWallpaper(
    mode: WallpaperMode,
    isDark: Boolean,
    isAmoled: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if ((isDark || isAmoled) && mode != WallpaperMode.SOLID_SURFACE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Base subtle gradient for Deep Navy Infotainment mode
                if (mode == WallpaperMode.DEFAULT_DARK_NAVY) {
                    val baseColors = if (isAmoled) {
                        listOf(
                            Color(0xFF0D1B2A),
                            Color(0xFF000000)
                        )
                    } else {
                        listOf(
                            Color(0xFF14233C),
                            Color(0xFF090E1A)
                        )
                    }
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = baseColors,
                            center = Offset(w * 0.75f, h * 0.25f),
                            radius = w * 0.8f
                        )
                    )
                }

                // Refined infotainment wave curves (static, hardware accelerated, zero battery draw)
                val waveAlpha1 = if (isAmoled) 0.25f else 0.35f
                val waveAlpha2 = if (isAmoled) 0.15f else 0.20f

                val wavePath1 = Path().apply {
                    moveTo(w * 0.45f, 0f)
                    cubicTo(
                        w * 0.65f, h * 0.15f,
                        w * 0.80f, h * 0.45f,
                        w, h * 0.25f
                    )
                    lineTo(w, 0f)
                    close()
                }
                drawPath(
                    path = wavePath1,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1E3A8A).copy(alpha = waveAlpha1),
                            if (isAmoled) Color(0xFF000000) else Color(0xFF0F172A).copy(alpha = 0.1f)
                        ),
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w, h * 0.3f)
                    )
                )

                val wavePath2 = Path().apply {
                    moveTo(w * 0.55f, 0f)
                    cubicTo(
                        w * 0.70f, h * 0.25f,
                        w * 0.85f, h * 0.20f,
                        w, h * 0.50f
                    )
                    lineTo(w, 0f)
                    close()
                }
                drawPath(
                    path = wavePath2,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF2563EB).copy(alpha = waveAlpha2),
                            if (isAmoled) Color(0xFF000000) else Color(0xFF0F172A).copy(alpha = 0.05f)
                        ),
                        start = Offset(w * 0.6f, 0f),
                        end = Offset(w, h * 0.5f)
                    )
                )
            }
        }

        content()
    }
}
