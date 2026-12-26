package com.example.ui.theme

import android.graphics.Paint as AndroidPaint
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.navigation.rememberReduceMotion

/**
 * Draws a sculpted, soft extruded neumorphic surface with dual light/dark ambient shadows.
 * Caches native Paint objects across frames to keep scrolling silky smooth on API 24–37+.
 */
@Composable
fun Modifier.neumorphicRaised(
    cornerRadius: Dp = 18.dp,
    offset: Dp = 5.dp,
    blurRadius: Dp = 11.dp,
    surfaceColor: Color = NeuTheme.colors.surface,
    lightShadowColor: Color = NeuTheme.colors.lightShadow,
    darkShadowColor: Color = NeuTheme.colors.darkShadow
): Modifier {
    val isDark = NeuTheme.colors.isDark
    val lightAlpha = if (isDark) 0.70f else 0.94f
    val darkAlpha = if (isDark) 0.86f else 0.76f
    val lightPaint = remember { AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG) }
    val darkPaint = remember { AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG) }

    return this.drawBehind {
        val radiusPx = cornerRadius.toPx()
        val offsetPx = offset.toPx()
        val blurPx = blurRadius.toPx()
        val surfaceArgb = surfaceColor.toArgb()

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas

            // Top-left bright highlight shadow
            lightPaint.color = surfaceArgb
            lightPaint.setShadowLayer(
                blurPx,
                -offsetPx,
                -offsetPx,
                lightShadowColor.copy(alpha = lightAlpha).toArgb()
            )
            nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, radiusPx, radiusPx, lightPaint)

            // Bottom-right cool ambient shadow
            darkPaint.color = surfaceArgb
            darkPaint.setShadowLayer(
                blurPx,
                offsetPx,
                offsetPx,
                darkShadowColor.copy(alpha = darkAlpha).toArgb()
            )
            nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, radiusPx, radiusPx, darkPaint)
        }

        // Subtle convex face sheen for unmistakable tactile depth
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    lightShadowColor.copy(alpha = if (isDark) 0.14f else 0.44f),
                    surfaceColor,
                    darkShadowColor.copy(alpha = if (isDark) 0.17f else 0.09f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )

        // Crisp subtle top-left rim highlight fading to soft bottom-right edge
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    lightShadowColor.copy(alpha = if (isDark) 0.28f else 0.80f),
                    Color.Transparent,
                    darkShadowColor.copy(alpha = if (isDark) 0.28f else 0.15f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Draws a sculpted circular extruded neumorphic medallion (used for logo frames and icon wells).
 * Caches native Paint objects across frames to eliminate GC churn during scroll and animations.
 */
@Composable
fun Modifier.neumorphicCircleRaised(
    offset: Dp = 5.dp,
    blurRadius: Dp = 12.dp,
    surfaceColor: Color = NeuTheme.colors.surface,
    lightShadowColor: Color = NeuTheme.colors.lightShadow,
    darkShadowColor: Color = NeuTheme.colors.darkShadow
): Modifier {
    val isDark = NeuTheme.colors.isDark
    val lightAlpha = if (isDark) 0.72f else 0.96f
    val darkAlpha = if (isDark) 0.86f else 0.78f
    val lightPaint = remember { AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG) }
    val darkPaint = remember { AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG) }

    return this.drawBehind {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f
        val offsetPx = offset.toPx()
        val blurPx = blurRadius.toPx()
        val surfaceArgb = surfaceColor.toArgb()

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas

            lightPaint.color = surfaceArgb
            lightPaint.setShadowLayer(
                blurPx,
                -offsetPx,
                -offsetPx,
                lightShadowColor.copy(alpha = lightAlpha).toArgb()
            )
            nativeCanvas.drawCircle(cx, cy, radius, lightPaint)

            darkPaint.color = surfaceArgb
            darkPaint.setShadowLayer(
                blurPx,
                offsetPx,
                offsetPx,
                darkShadowColor.copy(alpha = darkAlpha).toArgb()
            )
            nativeCanvas.drawCircle(cx, cy, radius, darkPaint)
        }

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    lightShadowColor.copy(alpha = if (isDark) 0.16f else 0.46f),
                    surfaceColor,
                    darkShadowColor.copy(alpha = if (isDark) 0.18f else 0.11f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            radius = radius
        )

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    lightShadowColor.copy(alpha = if (isDark) 0.30f else 0.82f),
                    Color.Transparent,
                    darkShadowColor.copy(alpha = if (isDark) 0.28f else 0.15f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            radius = (radius - 0.5.dp.toPx()).coerceAtLeast(1f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

/**
 * Draws a soft recessed/pressed neumorphic well (for search inputs, segmented tracks, and inset slots).
 */
@Composable
fun Modifier.neumorphicInset(
    cornerRadius: Dp = 16.dp,
    surfaceColor: Color = NeuTheme.colors.surface,
    lightShadowColor: Color = NeuTheme.colors.lightShadow,
    darkShadowColor: Color = NeuTheme.colors.insetShadow
): Modifier {
    val isDark = NeuTheme.colors.isDark

    return this.drawWithContent {
        val radiusPx = cornerRadius.toPx()

        // Slight concave base tone
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    darkShadowColor.copy(alpha = if (isDark) 0.48f else 0.26f),
                    surfaceColor,
                    lightShadowColor.copy(alpha = if (isDark) 0.09f else 0.52f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )

        // Draw child content on top of recessed well
        drawContent()

        // Refined inner top-left shadow lip & bottom-right highlight lip
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    darkShadowColor.copy(alpha = if (isDark) 0.72f else 0.54f),
                    Color.Transparent,
                    lightShadowColor.copy(alpha = if (isDark) 0.24f else 0.88f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            topLeft = Offset(0.6.dp.toPx(), 0.6.dp.toPx()),
            size = Size(
                (size.width - 1.2.dp.toPx()).coerceAtLeast(0f),
                (size.height - 1.2.dp.toPx()).coerceAtLeast(0f)
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = 1.25.dp.toPx())
        )
    }
}

/**
 * Adds a silky spring press-scale micro-interaction to sculpted cards, chips, and icon buttons.
 * Uses graphicsLayer so press feedback never triggers relayouts and automatically honors
 * system "Remove animations" accessibility settings.
 */
@Composable
fun Modifier.neuPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.968f
): Modifier {
    val reduceMotion = rememberReduceMotion()
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reduceMotion) pressedScale else 1f,
        animationSpec = if (reduceMotion) {
            tween(0)
        } else {
            spring(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "neu_press_scale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
