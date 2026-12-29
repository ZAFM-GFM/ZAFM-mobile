package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zafm.worship.R
import com.example.ui.components.ZafmLogoBadge
import com.example.ui.navigation.rememberReduceMotion
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NeuTheme
import com.example.ui.theme.PlayfairDisplayFontFamily

/**
 * Full-bleed atmospheric ZAFM launch splash screen inspired by the sunrise-cross worship aesthetic.
 */
@Composable
fun ZafmSplashScreen(modifier: Modifier = Modifier) {
    val reduceMotion = rememberReduceMotion()
    val gold = NeuTheme.colors.goldHighlight
    val lime = NeuTheme.colors.limeAccent
    val infinite = rememberInfiniteTransition(label = "splash_loader")
    val spinAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_spin"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Golden sunrise mountains & cross backdrop
        val sunrisePreview = if (LocalInspectionMode.current) {
            painterResource(id = R.drawable.img_worship_sunrise)
        } else {
            null
        }
        AsyncImage(
            model = R.drawable.img_worship_sunrise,
            contentDescription = null,
            placeholder = sunrisePreview,
            error = sunrisePreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Deep forest emerald top & bottom atmospheric gradient vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xD8042612),
                            Color(0x55083B1B),
                            Color(0x380A3316),
                            Color(0xD4031F0E),
                            Color(0xF602180B)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 28.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Unobstructed floating ZAFM crest illuminated by warm radial glow
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(210.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                gold.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        )
                    )
                }
                ZafmLogoBadge(size = 152.dp)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.splash_title),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 36.sp,
                        lineHeight = 41.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.splash_tagline),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = LoraFontFamily,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Delicate glowing emerald-to-lime circular loader arc
                Canvas(modifier = Modifier.size(46.dp)) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.20f),
                        style = Stroke(width = 4.dp.toPx())
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                lime,
                                gold,
                                Color.White
                            )
                        ),
                        startAngle = if (reduceMotion) -90f else spinAngle,
                        sweepAngle = 210f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.splash_loading),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}
