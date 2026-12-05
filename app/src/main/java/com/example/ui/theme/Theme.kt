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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class EthioExtraColors(
    val isDark: Boolean,
    val glassSurface: Color,
    val cardBorder: Color,
    val accentBlue: Color,
    val accentPurple: Color,
    val success: Color,
    val warning: Color,
    val heroGradientStart: Color,
    val heroGradientMid: Color,
    val heroGradientEnd: Color
)

private val DarkExtraColors = EthioExtraColors(
    isDark = true,
    glassSurface = Color(0xCC111936),
    cardBorder = NavyBorder,
    accentBlue = ElectricBlue,
    accentPurple = NeonPurple,
    success = EmeraldMint,
    warning = AmberGold,
    heroGradientStart = Color(0xFF0A122E),
    heroGradientMid = Color(0xFF172554),
    heroGradientEnd = Color(0xFF2E1065)
)

private val LightExtraColors = EthioExtraColors(
    isDark = false,
    glassSurface = Color(0xE6FFFFFF),
    cardBorder = LightBorder,
    accentBlue = PrimaryBlueLight,
    accentPurple = SecondaryPurpleLight,
    success = Color(0xFF059669),
    warning = Color(0xFFD97706),
    heroGradientStart = Color(0xFF0F172A),
    heroGradientMid = Color(0xFF1E3A8A),
    heroGradientEnd = Color(0xFF4C1D95)
)

val LocalEthioColors = staticCompositionLocalOf { DarkExtraColors }

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = Color(0xFF041326),
    primaryContainer = DeepBlueContainer,
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = NeonPurple,
    onSecondary = Color(0xFF1D0738),
    secondaryContainer = DeepPurpleContainer,
    onSecondaryContainer = Color(0xFFE9D5FF),
    tertiary = CyanGlow,
    onTertiary = Color(0xFF031B24),
    background = DeepNavyBg,
    onBackground = TextPrimaryDark,
    surface = NavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = DeepNavyBg,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavySurfaceElevated,
    surfaceContainerHigh = NavySurfaceHighest,
    outline = NavyBorder,
    outlineVariant = Color(0xFF1E294E),
    error = RoseCoral,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlueLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = SecondaryPurpleLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = TertiaryCyanLight,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFF),
    surfaceContainer = Color(0xFFEEF2FC),
    surfaceContainerHigh = Color(0xFFE2E8F8),
    outline = LightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFE11D48),
    onError = Color.White
)

val EthioShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EthioGeniusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalEthioColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = EthioShapes,
            content = content
        )
    }
}
