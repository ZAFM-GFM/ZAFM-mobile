package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.navigation.rememberReduceMotion
import com.example.ui.theme.NeuTheme

/**
 * Displays one of ZAFM Worship's custom circular die-cut emblem stickers using Coil 2 AsyncImage
 * with a soft emerald-gold halo ring, crisp elevation, and optional subtle breathing motion.
 */
@Composable
fun WorshipSticker(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    imageScale: Float = 1.26f,
    animateFloatMotion: Boolean = false
) {
    val reduceMotion = rememberReduceMotion()
    val gold = NeuTheme.colors.goldHighlight
    val isDark = NeuTheme.colors.isDark

    val floatOffsetY = if (animateFloatMotion && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "sticker_float")
        val offset by transition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sticker_float_y"
        )
        offset
    } else {
        0f
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }

    Box(
        modifier = modifier
            .size(size)
            .aspectRatio(1f)
            .graphicsLayer {
                translationY = floatOffsetY
            }
            .shadow(
                elevation = if (isDark) 12.dp else 8.dp,
                shape = CircleShape,
                ambientColor = gold.copy(alpha = 0.25f),
                spotColor = Color(0xFF0B4E20).copy(alpha = 0.30f)
            )
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF1A3A24), Color(0xFF0D2114))
                    } else {
                        listOf(Color(0xFFFFFFFF), Color(0xFFF3EFE4))
                    }
                )
            )
            .border(
                width = if (size >= 72.dp) 2.5.dp else 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        gold,
                        Color(0xFFFFF1C1),
                        gold.copy(alpha = 0.72f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .graphicsLayer {
                    scaleX = imageScale
                    scaleY = imageScale
                }
        )
    }
}
