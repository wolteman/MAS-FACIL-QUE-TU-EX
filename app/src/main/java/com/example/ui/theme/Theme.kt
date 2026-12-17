package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.RoundedCornerShape

@Immutable
data class RateSemanticColors(
    val bcvAccent: Color,
    val bcvContainer: Color,
    val binanceAccent: Color,
    val binanceContainer: Color,
    val euroAccent: Color,
    val euroContainer: Color,
    val averageCard: Color,
    val averageCardContent: Color,
    val averageAccent: Color,
    val keypadSurface: Color,
    val keypadAction: Color
)

private val LightRateColors = RateSemanticColors(
    bcvAccent = BcvBadgeLight,
    bcvContainer = EmeraldContainerLight,
    binanceAccent = BinanceBadgeLight,
    binanceContainer = AmberContainerLight,
    euroAccent = EuroBadgeLight,
    euroContainer = CobaltContainerLight,
    averageCard = AverageCardLight,
    averageCardContent = AverageCardContentLight,
    averageAccent = AverageAccent,
    keypadSurface = SurfaceLight,
    keypadAction = SurfaceVariantLight
)

private val DarkRateColors = RateSemanticColors(
    bcvAccent = BcvBadgeDark,
    bcvContainer = MintContainerDark,
    binanceAccent = BinanceBadgeDark,
    binanceContainer = GoldContainerDark,
    euroAccent = EuroBadgeDark,
    euroContainer = SkyContainerDark,
    averageCard = AverageCardDark,
    averageCardContent = AverageCardContentDark,
    averageAccent = AverageAccent,
    keypadSurface = SurfaceDark,
    keypadAction = SurfaceVariantDark
)

val LocalRateColors = staticCompositionLocalOf { LightRateColors }

private val DarkColorScheme = darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = OnMintDark,
    primaryContainer = MintContainerDark,
    onPrimaryContainer = OnMintContainerDark,
    secondary = GoldSecondaryDark,
    onSecondary = OnGoldDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = SkyTertiaryDark,
    onTertiary = OnSkyDark,
    tertiaryContainer = SkyContainerDark,
    onTertiaryContainer = OnSkyContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = ErrorRedDark
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = OnAmberLight,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = CobaltTertiaryLight,
    onTertiary = OnCobaltLight,
    tertiaryContainer = CobaltContainerLight,
    onTertiaryContainer = OnCobaltContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = ErrorRedLight
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CambioVeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val rateColors = if (darkTheme) DarkRateColors else LightRateColors

    CompositionLocalProvider(LocalRateColors provides rateColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
