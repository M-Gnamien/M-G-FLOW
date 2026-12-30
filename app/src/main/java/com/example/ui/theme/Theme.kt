package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class MgFlowExtendedColors(
    val gold: Color,
    val goldBright: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val navyHero: Color,
    val navyHeroElevated: Color,
    val onNavyHero: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val cardBorder: Color,
    val textTertiary: Color
)

private val LightExtendedColors = MgFlowExtendedColors(
    gold = GoldAccent,
    goldBright = GoldBright,
    goldContainer = GoldSoft,
    onGoldContainer = GoldDark,
    navyHero = NavyDeep,
    navyHeroElevated = NavySurface,
    onNavyHero = PureWhite,
    success = EmeraldSuccess,
    successContainer = EmeraldContainerLight,
    warning = AmberWarning,
    warningContainer = AmberContainerLight,
    danger = CrimsonError,
    dangerContainer = CrimsonContainerLight,
    info = InfoBlue,
    infoContainer = InfoContainerLight,
    cardBorder = OutlineSoftLight,
    textTertiary = TextTertiaryLight
)

private val DarkExtendedColors = MgFlowExtendedColors(
    gold = GoldBright,
    goldBright = GoldBright,
    goldContainer = Color(0xFF33290B),
    onGoldContainer = GoldBright,
    navyHero = NavyPrimary,
    navyHeroElevated = NavyElevated,
    onNavyHero = PureWhite,
    success = EmeraldBright,
    successContainer = EmeraldContainerDark,
    warning = AmberBright,
    warningContainer = AmberContainerDark,
    danger = CrimsonBright,
    dangerContainer = CrimsonContainerDark,
    info = InfoBright,
    infoContainer = InfoContainerDark,
    cardBorder = OutlineDark,
    textTertiary = TextSecondaryDark
)

val LocalMgFlowColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = NavyDeep,
    onPrimary = PureWhite,
    primaryContainer = NavySurface,
    onPrimaryContainer = PureWhite,
    secondary = GoldAccent,
    onSecondary = NavyDeep,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldDark,
    tertiary = EmeraldSuccess,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = EmeraldSuccess,
    background = CanvasLight,
    onBackground = TextPrimaryLight,
    surface = PureWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = Color(0xFFF9FBFD),
    surfaceContainer = SurfaceVariantLight,
    surfaceContainerHigh = OutlineSoftLight,
    surfaceContainerHighest = OutlineLight,
    outline = OutlineLight,
    outlineVariant = OutlineSoftLight,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = CrimsonError
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = NavyDeep,
    primaryContainer = NavyElevated,
    onPrimaryContainer = PureWhite,
    secondary = GoldAccent,
    onSecondary = NavyDeep,
    secondaryContainer = Color(0xFF33290B),
    onSecondaryContainer = GoldBright,
    tertiary = EmeraldBright,
    onTertiary = NavyDeep,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = EmeraldBright,
    background = CanvasDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = CanvasDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceVariantDark,
    surfaceContainerHigh = NavyElevated,
    surfaceContainerHighest = NavyMuted,
    outline = OutlineDark,
    outlineVariant = SurfaceVariantDark,
    error = CrimsonBright,
    onError = Color(0xFF3B0808),
    errorContainer = CrimsonContainerDark,
    onErrorContainer = CrimsonBright
)

val MgFlowShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

object MgFlowTheme {
    val extendedColors: MgFlowExtendedColors
        @Composable get() = LocalMgFlowColors.current
}

@Composable
fun MgFlowAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalMgFlowColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MgFlowTypography,
            shapes = MgFlowShapes,
            content = content
        )
    }
}
