package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.local.BookEntity
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import kotlin.math.sin

/**
 * Interactive 3D-perspective floating hardcover book showcase for the Hero section.
 * Falls back gracefully to a static balanced arrangement when reduced motion is enabled.
 */
@Composable
fun HeroBooks3D(
    featuredBooks: List<BookEntity>,
    onBookClick: (BookEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = rememberReducedMotion()
    var dragYaw by remember { mutableFloatStateOf(0f) }
    var dragPitch by remember { mutableFloatStateOf(0f) }

    val transition = rememberInfiniteTransition(label = "hero3d")
    val phase by if (reducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "phase"
        )
    }

    val density = LocalDensity.current.density
    val leftBook = featuredBooks.getOrNull(1)
    val rightBook = featuredBooks.getOrNull(2)
    val centerBook = featuredBooks.getOrNull(0)

    Box(
        modifier = modifier
            .height(214.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        dragYaw = 0f
                        dragPitch = 0f
                    },
                    onDragCancel = {
                        dragYaw = 0f
                        dragPitch = 0f
                    }
                ) { _, dragAmount ->
                    dragYaw = (dragYaw + dragAmount.x * 0.14f).coerceIn(-22f, 22f)
                    dragPitch = (dragPitch - dragAmount.y * 0.08f).coerceIn(-12f, 12f)
                }
            }
            .semantics {
                contentDescription = "3D animatsiyalangan tanlangan kitoblar sahnasi"
            },
        contentAlignment = Alignment.Center
    ) {
        // Ambient radial glow behind the floating books
        Box(
            modifier = Modifier
                .width(220.dp)
                .height(170.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            AccentIce.copy(alpha = 0.22f),
                            AccentGold.copy(alpha = 0.10f),
                            Color.Transparent
                        )
                    )
                )
        )

        if (leftBook != null) {
            Box(
                modifier = Modifier
                    .offset(x = (-74).dp, y = (12f + if (reducedMotion) 0f else sin(phase + 1.2f) * 6f).dp)
                    .width(96.dp)
                    .graphicsLayer {
                        cameraDistance = 12f * density
                        rotationY = 26f + dragYaw * 0.6f + if (reducedMotion) 0f else sin(phase) * 5f
                        rotationX = 5f + dragPitch * 0.5f
                        rotationZ = -7f
                        alpha = 0.90f
                    }
                    .clickable { onBookClick(leftBook) }
            ) {
                LuxuryBookCover(
                    title = leftBook.title,
                    author = leftBook.author,
                    genre = leftBook.genre,
                    coverKey = leftBook.coverKey,
                    cornerRadius = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (rightBook != null) {
            Box(
                modifier = Modifier
                    .offset(x = 74.dp, y = (10f + if (reducedMotion) 0f else sin(phase + 2.4f) * 7f).dp)
                    .width(96.dp)
                    .graphicsLayer {
                        cameraDistance = 12f * density
                        rotationY = -26f + dragYaw * 0.6f - if (reducedMotion) 0f else sin(phase) * 5f
                        rotationX = 4f + dragPitch * 0.5f
                        rotationZ = 7f
                        alpha = 0.90f
                    }
                    .clickable { onBookClick(rightBook) }
            ) {
                LuxuryBookCover(
                    title = rightBook.title,
                    author = rightBook.author,
                    genre = rightBook.genre,
                    coverKey = rightBook.coverKey,
                    cornerRadius = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (centerBook != null) {
            Box(
                modifier = Modifier
                    .offset(y = (if (reducedMotion) 0f else sin(phase) * -7f).dp)
                    .width(120.dp)
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        rotationY = dragYaw + if (reducedMotion) 0f else sin(phase * 0.8f) * 10f
                        rotationX = 3f + dragPitch
                        shadowElevation = 24f
                    }
                    .clickable { onBookClick(centerBook) }
            ) {
                LuxuryBookCover(
                    title = centerBook.title,
                    author = centerBook.author,
                    genre = centerBook.genre,
                    coverKey = centerBook.coverKey,
                    cornerRadius = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
