package com.example.ui.theme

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
data class RtExtendedColors(
    val card: Color,
    val soft: Color,
    val line: Color,
    val muted: Color,
    val dangerBg: Color,
    val dangerBorder: Color,
    val dangerText: Color,
    val blue: Color,
    val blueDark: Color,
    val cyan: Color,
    val green: Color,
    val red: Color,
    val amber: Color,
    val orderBadgeBg: Color,
    val orderBadgeText: Color,
    val shopBadgeBg: Color,
    val shopBadgeText: Color,
    val successBg: Color,
    val successText: Color,
    val isDark: Boolean,
)

private val LightExtendedColors = RtExtendedColors(
    card = LightCard,
    soft = LightSoft,
    line = LightLine,
    muted = LightMuted,
    dangerBg = LightDangerBg,
    dangerBorder = LightDangerBorder,
    dangerText = AccentRedDark,
    blue = BrandBlue,
    blueDark = BrandBlueDark,
    cyan = AccentCyan,
    green = AccentGreen,
    red = AccentRed,
    amber = AccentAmber,
    orderBadgeBg = LightOrderBadgeBg,
    orderBadgeText = LightOrderBadgeText,
    shopBadgeBg = LightShopBadgeBg,
    shopBadgeText = LightShopBadgeText,
    successBg = LightSuccessBg,
    successText = LightSuccessText,
    isDark = false,
)

private val DarkExtendedColors = RtExtendedColors(
    card = DarkCard,
    soft = DarkSoft,
    line = DarkLine,
    muted = DarkMuted,
    dangerBg = DarkDangerBg,
    dangerBorder = DarkDangerBorder,
    dangerText = DarkDangerText,
    blue = BrandBlueLight,
    blueDark = BrandBlue,
    cyan = Color(0xFF2DD4BF),
    green = Color(0xFF4ADE80),
    red = Color(0xFFF87171),
    amber = Color(0xFFFBBF24),
    orderBadgeBg = DarkOrderBadgeBg,
    orderBadgeText = DarkOrderBadgeText,
    shopBadgeBg = DarkShopBadgeBg,
    shopBadgeText = DarkShopBadgeText,
    successBg = DarkSuccessBg,
    successText = DarkSuccessText,
    isDark = true,
)

val LocalRtColors = staticCompositionLocalOf { LightExtendedColors }

private val RtLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = LightOrderBadgeBg,
    onPrimaryContainer = BrandNavy,
    secondary = AccentCyan,
    onSecondary = Color.White,
    secondaryContainer = LightShopBadgeBg,
    onSecondaryContainer = AccentTealDark,
    tertiary = AccentAmber,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightText,
    surface = LightCard,
    onSurface = LightText,
    surfaceVariant = LightSoft,
    onSurfaceVariant = LightMuted,
    outline = LightLine,
    outlineVariant = LightLine,
    error = AccentRed,
    onError = Color.White,
    errorContainer = LightDangerBg,
    onErrorContainer = AccentRedDark,
)

private val RtDarkColorScheme = darkColorScheme(
    primary = BrandBlueLight,
    onPrimary = Color.White,
    primaryContainer = DarkOrderBadgeBg,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = DarkShopBadgeBg,
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkCard,
    onSurface = DarkText,
    surfaceVariant = DarkSoft,
    onSurfaceVariant = DarkMuted,
    outline = DarkLine,
    outlineVariant = DarkLine,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = DarkDangerBg,
    onErrorContainer = DarkDangerText,
)

val RtShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun RtTradersTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) RtDarkColorScheme else RtLightColorScheme
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalRtColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = RtShapes,
            content = content,
        )
    }
}
