package com.walk2earn.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private data class Particle(
    var x: Float,
    var y: Float,
    val color: Color,
    val size: Float,
    val speedY: Float,
    val speedX: Float,
    var rotation: Float,
    val rotationSpeed: Float
)

@Composable
fun ConfettiEffect(onFinished: () -> Unit) {
    val colors = listOf(
        Color(0xFF00FFB2),
        Color(0xFFFFD700),
        Color(0xFFFF5252),
        Color(0xFF00B0FF),
        Color(0xFFE040FB)
    )

    val particles = remember {
        List(150) {
            Particle(
                x = Random.nextFloat() * 1500f,
                y = -Random.nextFloat() * 1000f,
                color = colors.random(),
                size = Random.nextFloat() * 20f + 10f,
                speedY = Random.nextFloat() * 15f + 10f,
                speedX = (Random.nextFloat() - 0.5f) * 10f,
                rotation = Random.nextFloat() * 360f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 15f
            )
        }
    }

    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        val startTime = System.currentTimeMillis()
        while (true) {
            withFrameNanos { _ ->
                val now = System.currentTimeMillis()
                progress = (now - startTime) / 4000f
                particles.forEach { p ->
                    p.y += p.speedY
                    p.x += p.speedX + sin(p.y * 0.01f) * 3f
                    p.rotation += p.rotationSpeed
                }
            }
            if (progress >= 1f) break
        }
        onFinished()
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val currentProgress = progress // Read state to force redraw
        if (currentProgress >= 1f) return@Canvas
        
        particles.forEach { p ->
            rotate(p.rotation, pivot = Offset(p.x, p.y)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(p.x, p.y),
                    size = Size(p.size, p.size * 0.6f)
                )
            }
        }
    }
}
