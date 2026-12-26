package com.zafm.admin.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AdminBrandColors {
    val CanopyDark = Color(0xFF04220F)
    val BrandStart = Color(0xFF0C5B27)
    val BrandEnd = Color(0xFF063216)
    val Gold = Color(0xFFD4A62A)
    val GoldInkLight = Color(0xFF7D5804)
    val LightBg = Color(0xFFF3F6F2)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVar = Color(0xFFE3EAE2)
    val DarkBg = Color(0xFF0D1510)
    val DarkSurface = Color(0xFF131E17)
    val DarkSurfaceVar = Color(0xFF1C2A21)
}

private val AdminLightScheme = lightColorScheme(
    primary = Color(0xFF0B5A27),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCDE9D4),
    onPrimaryContainer = Color(0xFF042410),
    secondary = Color(0xFF8C6509),
    onSecondary = Color.White,
    background = AdminBrandColors.LightBg,
    onBackground = Color(0xFF112016),
    surface = AdminBrandColors.LightSurface,
    onSurface = Color(0xFF112016),
    surfaceVariant = AdminBrandColors.LightSurfaceVar,
    onSurfaceVariant = Color(0xFF47584D),
    outlineVariant = Color(0xFFC6D2C5),
    error = Color(0xFFB3261E),
    onError = Color.White
)

private val AdminDarkScheme = darkColorScheme(
    primary = Color(0xFF66C783),
    onPrimary = Color(0xFF03230F),
    primaryContainer = Color(0xFF0D4D23),
    onPrimaryContainer = Color(0xFFD4F5DC),
    secondary = AdminBrandColors.Gold,
    onSecondary = Color(0xFF281D00),
    background = AdminBrandColors.DarkBg,
    onBackground = Color(0xFFEAF2EC),
    surface = AdminBrandColors.DarkSurface,
    onSurface = Color(0xFFEAF2EC),
    surfaceVariant = AdminBrandColors.DarkSurfaceVar,
    onSurfaceVariant = Color(0xFFA7B8AC),
    outlineVariant = Color(0xFF2B3C31),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

private val AdminShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

private val AdminTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 29.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
)

@Composable
fun ZafmAdminTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) AdminDarkScheme else AdminLightScheme,
        shapes = AdminShapes,
        typography = AdminTypography,
        content = content
    )
}
