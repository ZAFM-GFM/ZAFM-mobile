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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zafm.admin.R

val PlayfairDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val LoraFontFamily = FontFamily(
    Font(R.font.lora, FontWeight.Normal),
    Font(R.font.lora, FontWeight.Medium),
    Font(R.font.lora, FontWeight.SemiBold),
    Font(R.font.lora, FontWeight.Bold)
)

object AdminBrandColors {
    // Deep botanical emerald hierarchy
    val CanopyAbyss = Color(0xFF03190B)
    val CanopyDark = Color(0xFF052712)
    val BrandEnd = Color(0xFF08391A)
    val BrandStart = Color(0xFF0C5B27)
    val EmeraldGlow = Color(0xFF17783A)
    val EmeraldSoft = Color(0xFF5DC47C)

    // Burnished antique gold accents
    val Gold = Color(0xFFD4A62A)
    val GoldSoft = Color(0xFFEBC869)
    val GoldWashLight = Color(0xFFF9F1DB)
    val GoldWashDark = Color(0xFF2B2310)
    val GoldInkLight = Color(0xFF7B5604)

    // Warm alabaster & obsidian-pine canvases
    val LightBg = Color(0xFFF5F3ED)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVar = Color(0xFFECE9E0)
    val LightHairline = Color(0xFFE2DDD0)

    val DarkBg = Color(0xFF0A110C)
    val DarkSurface = Color(0xFF121C15)
    val DarkSurfaceVar = Color(0xFF1A271E)
    val DarkHairline = Color(0xFF243529)

    // Semantic editorial pills
    val LiveBgLight = Color(0xFFDFF4E5)
    val LiveInkLight = Color(0xFF0B5B27)
    val LiveBgDark = Color(0xFF11381E)
    val LiveInkDark = Color(0xFF78E096)

    val DraftBgLight = Color(0xFFFBF1D6)
    val DraftInkLight = Color(0xFF815700)
    val DraftBgDark = Color(0xFF332609)
    val DraftInkDark = Color(0xFFF0CB69)

    val UrgentBgLight = Color(0xFFFCE4E2)
    val UrgentInkLight = Color(0xFF9E1F18)
    val UrgentBgDark = Color(0xFF3D1614)
    val UrgentInkDark = Color(0xFFF5A9A4)

    // Dark SQL terminal card
    val TerminalBg = Color(0xFF0B140E)
    val TerminalBorder = Color(0xFF26402F)
    val TerminalText = Color(0xFFBCE6C8)
}

private val AdminLightScheme = lightColorScheme(
    primary = AdminBrandColors.BrandStart,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4ECDB),
    onPrimaryContainer = Color(0xFF042410),
    secondary = Color(0xFF8C6509),
    onSecondary = Color.White,
    secondaryContainer = AdminBrandColors.GoldWashLight,
    onSecondaryContainer = Color(0xFF473000),
    background = AdminBrandColors.LightBg,
    onBackground = Color(0xFF111E15),
    surface = AdminBrandColors.LightSurface,
    onSurface = Color(0xFF111E15),
    surfaceVariant = AdminBrandColors.LightSurfaceVar,
    onSurfaceVariant = Color(0xFF4C5B50),
    outline = Color(0xFFB5B9AC),
    outlineVariant = AdminBrandColors.LightHairline,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = AdminBrandColors.UrgentBgLight,
    onErrorContainer = AdminBrandColors.UrgentInkLight
)

private val AdminDarkScheme = darkColorScheme(
    primary = AdminBrandColors.EmeraldSoft,
    onPrimary = Color(0xFF04230F),
    primaryContainer = Color(0xFF0F4A23),
    onPrimaryContainer = Color(0xFFD4F5DC),
    secondary = AdminBrandColors.Gold,
    onSecondary = Color(0xFF281D00),
    secondaryContainer = AdminBrandColors.GoldWashDark,
    onSecondaryContainer = AdminBrandColors.GoldSoft,
    background = AdminBrandColors.DarkBg,
    onBackground = Color(0xFFEDF2EE),
    surface = AdminBrandColors.DarkSurface,
    onSurface = Color(0xFFEDF2EE),
    surfaceVariant = AdminBrandColors.DarkSurfaceVar,
    onSurfaceVariant = Color(0xFFA2B2A7),
    outline = Color(0xFF3E5044),
    outlineVariant = AdminBrandColors.DarkHairline,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = AdminBrandColors.UrgentBgDark,
    onErrorContainer = AdminBrandColors.UrgentInkDark
)

private val AdminShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

private val AdminTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = PlayfairDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.5.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.05.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = LoraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.5.sp,
        lineHeight = 25.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.45.sp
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
