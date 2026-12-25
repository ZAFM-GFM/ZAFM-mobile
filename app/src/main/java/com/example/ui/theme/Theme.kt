package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NeumorphicColors(
    val surface: Color,
    val lightShadow: Color,
    val darkShadow: Color,
    val insetShadow: Color,
    val goldAccent: Color,
    val emeraldAccent: Color,
    val brandStart: Color,
    val brandEnd: Color,
    val canopyDark: Color,
    val goldHighlight: Color,
    val limeAccent: Color,
    val limeInk: Color,
    val numberBadgeBg: Color,
    val isDark: Boolean
)

val LocalNeumorphicColors = staticCompositionLocalOf {
    NeumorphicColors(
        surface = NeuLightCanvas,
        lightShadow = NeuLightHighlight,
        darkShadow = NeuLightShadow,
        insetShadow = NeuLightInsetShade,
        goldAccent = RadiantGoldLight,
        emeraldAccent = EmeraldPrimaryLight,
        brandStart = ZafmBrandStart,
        brandEnd = ZafmBrandEnd,
        canopyDark = ZafmCanopyDark,
        goldHighlight = ZafmGoldHighlight,
        limeAccent = ZafmLimeAccent,
        limeInk = ZafmLimeInk,
        numberBadgeBg = ZafmBadgeMintLight,
        isDark = false
    )
}

private val LightNeumorphicColors = NeumorphicColors(
    surface = NeuLightCanvas,
    lightShadow = NeuLightHighlight,
    darkShadow = NeuLightShadow,
    insetShadow = NeuLightInsetShade,
    goldAccent = RadiantGoldLight,
    emeraldAccent = EmeraldPrimaryLight,
    brandStart = ZafmBrandStart,
    brandEnd = ZafmBrandEnd,
    canopyDark = ZafmCanopyDark,
    goldHighlight = ZafmGoldHighlight,
    limeAccent = ZafmLimeAccent,
    limeInk = ZafmLimeInk,
    numberBadgeBg = ZafmBadgeMintLight,
    isDark = false
)

private val DarkNeumorphicColors = NeumorphicColors(
    surface = NeuDarkCanvas,
    lightShadow = NeuDarkHighlight,
    darkShadow = NeuDarkShadow,
    insetShadow = NeuDarkInsetShade,
    goldAccent = RadiantGoldDark,
    emeraldAccent = EmeraldPrimaryDark,
    brandStart = Color(0xFF106A2E),
    brandEnd = Color(0xFF062E14),
    canopyDark = ZafmCanopyDark,
    goldHighlight = ZafmGoldHighlight,
    limeAccent = ZafmLimeAccent,
    limeInk = ZafmLimeInk,
    numberBadgeBg = ZafmBadgeMintDark,
    isDark = true
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = RadiantGoldDark,
    onSecondary = OnRadiantGoldDark,
    secondaryContainer = RadiantGoldContainerDark,
    onSecondaryContainer = OnRadiantGoldContainerDark,
    tertiary = HeartCrimsonDark,
    onTertiary = OnHeartCrimsonDark,
    tertiaryContainer = HeartCrimsonContainerDark,
    onTertiaryContainer = OnHeartCrimsonContainerDark,
    background = NeuDarkCanvas,
    onBackground = NeuDarkInk,
    surface = NeuDarkCanvas,
    onSurface = NeuDarkInk,
    surfaceVariant = Color(0xFF1D2921),
    onSurfaceVariant = NeuDarkInkMuted,
    surfaceContainerLowest = NeuDarkCanvas,
    surfaceContainerLow = Color(0xFF162019),
    surfaceContainer = NeuDarkCanvas,
    surfaceContainerHigh = Color(0xFF1D2921),
    surfaceContainerHighest = Color(0xFF243329),
    outline = NeuDarkOutline,
    outlineVariant = NeuDarkOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = RadiantGoldLight,
    onSecondary = OnRadiantGoldLight,
    secondaryContainer = RadiantGoldContainerLight,
    onSecondaryContainer = OnRadiantGoldContainerLight,
    tertiary = HeartCrimsonLight,
    onTertiary = OnHeartCrimsonLight,
    tertiaryContainer = HeartCrimsonContainerLight,
    onTertiaryContainer = OnHeartCrimsonContainerLight,
    background = NeuLightCanvas,
    onBackground = NeuLightInk,
    surface = NeuLightCanvas,
    onSurface = NeuLightInk,
    surfaceVariant = Color(0xFFE1E8DF),
    onSurfaceVariant = NeuLightInkMuted,
    surfaceContainerLowest = NeuLightCanvas,
    surfaceContainerLow = Color(0xFFEEF3ED),
    surfaceContainer = NeuLightCanvas,
    surfaceContainerHigh = Color(0xFFE2E9E1),
    surfaceContainerHighest = Color(0xFFD9E2D7),
    outline = NeuLightOutline,
    outlineVariant = NeuLightOutlineVariant
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

object NeuTheme {
    val colors: NeumorphicColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNeumorphicColors.current
}

@Composable
fun ZafmHymnsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val neuColors = if (darkTheme) DarkNeumorphicColors else LightNeumorphicColors

    CompositionLocalProvider(LocalNeumorphicColors provides neuColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
