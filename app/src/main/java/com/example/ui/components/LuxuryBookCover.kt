package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentIce
import com.example.ui.theme.PlayfairDisplayFontFamily
import java.io.File
import kotlin.math.abs

private data class CoverPalette(
    val top: Color,
    val bottom: Color,
    val accent: Color
)

private val CoverPalettes = listOf(
    CoverPalette(Color(0xFF10243D), Color(0xFF06101E), Color(0xFFC6A96C)),
    CoverPalette(Color(0xFF1E1B33), Color(0xFF0B0E1D), Color(0xFF7DD3FC)),
    CoverPalette(Color(0xFF0F2B2E), Color(0xFF061518), Color(0xFFD6B97A)),
    CoverPalette(Color(0xFF2B1C25), Color(0xFF100B14), Color(0xFFE0C892)),
    CoverPalette(Color(0xFF162742), Color(0xFF081221), Color(0xFF8CD9FF)),
    CoverPalette(Color(0xFF24201A), Color(0xFF0E0D10), Color(0xFFC6A96C))
)

private fun seedDrawableRes(coverKey: String): Int? = when (coverKey) {
    "seed_cover_1" -> R.drawable.cover_seed_1
    "seed_cover_2" -> R.drawable.cover_seed_2
    "seed_cover_3" -> R.drawable.cover_seed_3
    "seed_cover_4" -> R.drawable.cover_seed_4
    else -> null
}

@Composable
fun LuxuryBookCover(
    title: String,
    author: String,
    genre: String,
    coverKey: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    showDetails: Boolean = true
) {
    val shape = RoundedCornerShape(cornerRadius)
    val localFile = coverKey?.takeIf { it.startsWith("/") }?.let { File(it) }?.takeIf { it.exists() }
    val seedRes = coverKey?.let(::seedDrawableRes)

    Box(
        modifier = modifier
            .aspectRatio(2f / 3f)
            .clip(shape)
            .border(
                width = 1.dp,
                color = AccentGold.copy(alpha = 0.28f),
                shape = shape
            )
    ) {
        when {
            localFile != null -> {
                AsyncImage(
                    model = localFile,
                    contentDescription = "$title muqovasi",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                SpineOverlay()
            }

            seedRes != null -> {
                Image(
                    painter = painterResource(id = seedRes),
                    contentDescription = "$title muqovasi",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                SpineOverlay()
            }

            else -> {
                val palette = CoverPalettes[abs(title.hashCode()) % CoverPalettes.size]
                ProceduralLuxuryCover(
                    title = title,
                    author = author,
                    genre = genre,
                    palette = palette,
                    showDetails = showDetails
                )
            }
        }
    }
}

@Composable
private fun SpineOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0f to Color.Black.copy(alpha = 0.42f),
                    0.08f to Color.White.copy(alpha = 0.08f),
                    0.14f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.20f)
                )
            )
    )
}

@Composable
private fun ProceduralLuxuryCover(
    title: String,
    author: String,
    genre: String,
    palette: CoverPalette,
    showDetails: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.top, palette.bottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Spine shadow
            drawRect(
                brush = Brush.horizontalGradient(
                    0f to Color.Black.copy(alpha = 0.45f),
                    0.09f to Color.White.copy(alpha = 0.07f),
                    0.16f to Color.Transparent
                ),
                size = Size(w * 0.2f, h)
            )
            // Subtle foil frame
            val inset = w * 0.09f
            drawRect(
                color = palette.accent.copy(alpha = 0.36f),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                style = Stroke(width = 1.2f)
            )
            // Decorative diamond crest
            val cx = w / 2f
            val cy = h * 0.32f
            val r = w * 0.14f
            drawLine(
                color = palette.accent.copy(alpha = 0.45f),
                start = Offset(cx, cy - r),
                end = Offset(cx + r, cy),
                strokeWidth = 1.2f
            )
            drawLine(
                color = palette.accent.copy(alpha = 0.45f),
                start = Offset(cx + r, cy),
                end = Offset(cx, cy + r),
                strokeWidth = 1.2f
            )
            drawLine(
                color = palette.accent.copy(alpha = 0.45f),
                start = Offset(cx, cy + r),
                end = Offset(cx - r, cy),
                strokeWidth = 1.2f
            )
            drawLine(
                color = palette.accent.copy(alpha = 0.45f),
                start = Offset(cx - r, cy),
                end = Offset(cx, cy - r),
                strokeWidth = 1.2f
            )
            drawCircle(
                color = AccentIce.copy(alpha = 0.25f),
                radius = r * 0.26f,
                center = Offset(cx, cy)
            )
        }

        if (showDetails) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = genre.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = palette.accent.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        color = Color(0xFFF8FAFC),
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = author,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                        color = palette.accent.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
