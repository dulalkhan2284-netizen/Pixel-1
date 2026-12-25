package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.*

@Composable
fun PostImageRenderer(imageName: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        when (imageName) {
            "mesh_pink_purple" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val brush = Brush.radialGradient(
                        colors = listOf(PinkNeon, PurpleNeon, BgDark),
                        center = Offset(size.width * 0.3f, size.height * 0.2f),
                        radius = size.width * 0.9f
                    )
                    drawRect(brush = brush)

                    // Draw secondary glowing orb
                    drawCircle(
                        color = BlueNeon.copy(alpha = 0.3f),
                        radius = size.width * 0.4f,
                        center = Offset(size.width * 0.8f, size.height * 0.8f)
                    )
                }
            }
            "nebula_dark" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Deep galactic background
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(BgDark, Color(0xFF150A2E), BgDark)
                        )
                    )

                    // Star clouds
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(BlueNeon.copy(alpha = 0.4f), Color.Transparent),
                            radius = size.width * 0.6f
                        ),
                        center = Offset(size.width * 0.4f, size.height * 0.5f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(PinkNeon.copy(alpha = 0.4f), Color.Transparent),
                            radius = size.width * 0.5f
                        ),
                        center = Offset(size.width * 0.7f, size.height * 0.4f)
                    )

                    // Stars
                    val stars = listOf(
                        Offset(0.2f, 0.2f), Offset(0.35f, 0.15f), Offset(0.1f, 0.45f),
                        Offset(0.8f, 0.15f), Offset(0.9f, 0.35f), Offset(0.75f, 0.6f),
                        Offset(0.25f, 0.8f), Offset(0.15f, 0.7f), Offset(0.85f, 0.82f),
                        Offset(0.5f, 0.25f), Offset(0.48f, 0.72f), Offset(0.62f, 0.12f)
                    )
                    for (star in stars) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.8f),
                            radius = 2f + (0..4).random().toFloat(),
                            center = Offset(star.x * size.width, star.y * size.height)
                        )
                    }
                }
            }
            "grid_synthwave" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Dark retro background
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(BgDark, Color(0xFF1C0D3A))
                        )
                    )

                    // Glowing neon sun
                    drawCircle(
                        brush = Brush.verticalGradient(
                            colors = listOf(PinkNeon, PurpleNeon, Color.Transparent)
                        ),
                        radius = size.width * 0.35f,
                        center = Offset(size.width / 2, size.height * 0.45f)
                    )

                    // Horizon
                    val horizonY = size.height * 0.6f
                    drawLine(
                        color = BlueNeon,
                        start = Offset(0f, horizonY),
                        end = Offset(size.width, horizonY),
                        strokeWidth = 3f
                    )

                    // Grid lines (vertical perspective)
                    val linesCount = 8
                    for (i in 0..linesCount) {
                        val startX = (size.width / linesCount) * i
                        drawLine(
                            color = BlueNeon.copy(alpha = 0.6f),
                            start = Offset(startX, horizonY),
                            end = Offset((startX - (size.width / 2)) * 3f + (size.width / 2), size.height),
                            strokeWidth = 2f
                        )
                    }

                    // Grid lines (horizontal)
                    var currentY = horizonY
                    var gap = 15f
                    while (currentY < size.height) {
                        drawLine(
                            color = BlueNeon.copy(alpha = 0.4f),
                            start = Offset(0f, currentY),
                            end = Offset(size.width, currentY),
                            strokeWidth = 1.5f
                        )
                        gap *= 1.3f
                        currentY += gap
                    }
                }
            }
            "green_aurora" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(BgDark, Color(0xFF04181F), BgDark)
                        )
                    )

                    // Aurora sweeps
                    val path1 = Path().apply {
                        moveTo(0f, size.height * 0.2f)
                        cubicTo(
                            size.width * 0.3f, size.height * 0.1f,
                            size.width * 0.7f, size.height * 0.35f,
                            size.width, size.height * 0.25f
                        )
                        lineTo(size.width, size.height * 0.4f)
                        cubicTo(
                            size.width * 0.7f, size.height * 0.5f,
                            size.width * 0.3f, size.height * 0.25f,
                            0f, size.height * 0.35f
                        )
                        close()
                    }

                    drawPath(
                        path = path1,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF00FFCC).copy(alpha = 0.5f), Color(0xFF00FF66).copy(alpha = 0.2f))
                        )
                    )

                    val path2 = Path().apply {
                        moveTo(0f, size.height * 0.38f)
                        cubicTo(
                            size.width * 0.4f, size.height * 0.45f,
                            size.width * 0.6f, size.height * 0.2f,
                            size.width, size.height * 0.35f
                        )
                        lineTo(size.width, size.height * 0.5f)
                        cubicTo(
                            size.width * 0.6f, size.height * 0.35f,
                            size.width * 0.4f, size.height * 0.6f,
                            0f, size.height * 0.53f
                        )
                        close()
                    }

                    drawPath(
                        path = path2,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF00FFA6).copy(alpha = 0.4f), PurpleNeon.copy(alpha = 0.2f))
                        )
                    )
                }
            }
            // Preset 5: Neon Fusion
            "preset_neon_fusion" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(PurpleNeon, PinkNeon, BlueNeon)
                        )
                    )
                }
            }
            // Preset 6: Sunset Cyber
            "preset_sunset_cyber" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFF416C), Color(0xFFFF4B2B))
                        )
                    )
                }
            }
            // Preset 7: Glitch Matrix
            "preset_glitch_matrix" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(color = Color(0xFF050510))
                    val step = (size.width / 15).toInt()
                    for (i in 0..15) {
                        val h = (50..300).random().toFloat()
                        drawRect(
                            color = Color(0xFF00FFCC).copy(alpha = 0.3f),
                            topLeft = Offset((i * step).toFloat(), (size.height * 0.3f) + (-50..50).random()),
                            size = Size(10f, h)
                        )
                    }
                }
            }
            // Fallback colorful gradient
            else -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Seed-based custom generation derived from imageName string hash
                    val hash = imageName.hashCode()
                    val c1 = Color(((hash and 0xFF0000) or 0x660000) or 0xBB)
                    val c2 = Color(((hash and 0x00FF00) or 0x004400) or 0xBB)
                    val c3 = Color(((hash and 0x0000FF) or 0x000088) or 0xBB)

                    drawRect(
                        brush = Brush.sweepGradient(
                            colors = listOf(c1, c2, c3, c1)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PixelAvatarRenderer(avatarUrl: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        when (avatarUrl) {
            "avatar_gradient_pink" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(PinkNeon, Color(0xFFFF85E2))
                        )
                    )
                }
            }
            "avatar_gradient_purple" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(PurpleNeon, Color(0xFFC795FF))
                        )
                    )
                }
            }
            "avatar_gradient_blue" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(BlueNeon, Color(0xFF8CE6FF))
                        )
                    )
                }
            }
            "avatar_gradient_green" -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF00FF8C), Color(0xFF5CFFD6))
                        )
                    )
                }
            }
            else -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(PinkNeon, BlueNeon)
                        )
                    )
                }
            }
        }
    }
}
