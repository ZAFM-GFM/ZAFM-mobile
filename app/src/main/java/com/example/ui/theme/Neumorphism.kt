package com.example.ui.theme

import android.graphics.Paint as AndroidPaint
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draws a sculpted, soft extruded neumorphic surface with dual light/dark ambient shadows.
 * Works reliably on Android API 24–37+ hardware and software canvases without BlurMaskFilter glitches.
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
    val lightAlpha = if (isDark) 0.72f else 0.92f
    val darkAlpha = if (isDark) 0.85f else 0.78f

    return this.drawBehind {
        val radiusPx = cornerRadius.toPx()
        val offsetPx = offset.toPx()
        val blurPx = blurRadius.toPx()

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas

            // Top-left bright highlight shadow
            val lightPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                color = surfaceColor.toArgb()
                setShadowLayer(
                    blurPx,
                    -offsetPx,
                    -offsetPx,
                    lightShadowColor.copy(alpha = lightAlpha).toArgb()
                )
            }
            nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, radiusPx, radiusPx, lightPaint)

            // Bottom-right cool dark shadow
            val darkPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                color = surfaceColor.toArgb()
                setShadowLayer(
                    blurPx,
                    offsetPx,
                    offsetPx,
                    darkShadowColor.copy(alpha = darkAlpha).toArgb()
                )
            }
            nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, radiusPx, radiusPx, darkPaint)
        }

        // Subtle convex face sheen for unmistakable tactile depth
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    lightShadowColor.copy(alpha = if (isDark) 0.14f else 0.42f),
                    surfaceColor,
                    darkShadowColor.copy(alpha = if (isDark) 0.16f else 0.10f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )

        // Crisp subtle top-left rim highlight
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    lightShadowColor.copy(alpha = if (isDark) 0.25f else 0.75f),
                    Color.Transparent,
                    darkShadowColor.copy(alpha = if (isDark) 0.25f else 0.14f)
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
    val lightAlpha = if (isDark) 0.75f else 0.95f
    val darkAlpha = if (isDark) 0.85f else 0.80f

    return this.drawBehind {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f
        val offsetPx = offset.toPx()
        val blurPx = blurRadius.toPx()

        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas

            val lightPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                color = surfaceColor.toArgb()
                setShadowLayer(
                    blurPx,
                    -offsetPx,
                    -offsetPx,
                    lightShadowColor.copy(alpha = lightAlpha).toArgb()
                )
            }
            nativeCanvas.drawCircle(cx, cy, radius, lightPaint)

            val darkPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                color = surfaceColor.toArgb()
                setShadowLayer(
                    blurPx,
                    offsetPx,
                    offsetPx,
                    darkShadowColor.copy(alpha = darkAlpha).toArgb()
                )
            }
            nativeCanvas.drawCircle(cx, cy, radius, darkPaint)
        }

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    lightShadowColor.copy(alpha = if (isDark) 0.16f else 0.45f),
                    surfaceColor,
                    darkShadowColor.copy(alpha = if (isDark) 0.18f else 0.12f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            radius = radius
        )

        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    lightShadowColor.copy(alpha = if (isDark) 0.28f else 0.78f),
                    Color.Transparent,
                    darkShadowColor.copy(alpha = if (isDark) 0.26f else 0.14f)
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
 * Draws a soft recessed/pressed neumorphic well (for search inputs, number readouts, and inset slots).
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

        // Slight recessed base tone
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    darkShadowColor.copy(alpha = if (isDark) 0.44f else 0.22f),
                    surfaceColor,
                    lightShadowColor.copy(alpha = if (isDark) 0.08f else 0.46f)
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
                    darkShadowColor.copy(alpha = if (isDark) 0.68f else 0.52f),
                    Color.Transparent,
                    lightShadowColor.copy(alpha = if (isDark) 0.22f else 0.85f)
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
            size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = 1.25.dp.toPx())
        )
    }
}
