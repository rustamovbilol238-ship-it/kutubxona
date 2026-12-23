package com.example.ui.components

import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class Snowflake(
    val startX: Float,
    val startY: Float,
    val radius: Float,
    val speedY: Float,
    val swayAmplitude: Float,
    val swayFreq: Float,
    val phase: Float,
    val alpha: Float
)

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Exception) {
            1f
        }
        scale == 0f
    }
}

/**
 * Lightweight, non-interactive falling snow overlay rendered over the app.
 * Automatically honors reduced-motion settings and user preference toggle.
 */
@Composable
fun SnowOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    flakeCount: Int = 34
) {
    val reducedMotion = rememberReducedMotion()
    if (!enabled || reducedMotion) return

    val flakes = remember(flakeCount) {
        val rng = Random(2026)
        List(flakeCount) {
            Snowflake(
                startX = rng.nextFloat(),
                startY = rng.nextFloat(),
                radius = 1.2f + rng.nextFloat() * 2.3f,
                speedY = 0.018f + rng.nextFloat() * 0.042f,
                swayAmplitude = 0.008f + rng.nextFloat() * 0.018f,
                swayFreq = 0.4f + rng.nextFloat() * 1.1f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.16f + rng.nextFloat() * 0.40f
            )
        }
    }

    var elapsedNanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val origin = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame ->
                elapsedNanos = frame - origin
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val seconds = elapsedNanos / 1_000_000_000f
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        for (flake in flakes) {
            val yFrac = (flake.startY + seconds * flake.speedY) % 1.0f
            val xFrac = (flake.startX + sin(seconds * flake.swayFreq + flake.phase) * flake.swayAmplitude + 1f) % 1.0f
            val x = xFrac * w
            val y = yFrac * h
            drawCircle(
                color = Color(0xFFE2F1FF).copy(alpha = flake.alpha),
                radius = flake.radius * density * 0.65f,
                center = Offset(x, y)
            )
        }
    }
}
