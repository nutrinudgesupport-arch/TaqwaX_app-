package com.taqwax.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

/**
 * TaqwaX Theme — Premium dark Islamic-inspired design system
 *
 * Usage:
 *   TaqwaXTheme.colors.primary
 *   TaqwaXTheme.typography.displayLarge
 *   TaqwaXTheme.shapes.card
 */

// Material 3 dark color scheme mapped to TaqwaX palette
private val TaqwaXDarkColorScheme = darkColorScheme(
    primary = Emerald600,
    onPrimary = Color.White,
    primaryContainer = Emerald950,
    onPrimaryContainer = Emerald200,
    secondary = Teal600,
    onSecondary = Color.White,
    secondaryContainer = Teal800,
    onSecondaryContainer = Teal400,
    tertiary = Gold500,
    onTertiary = Color.Black,
    tertiaryContainer = Gold700,
    onTertiaryContainer = Gold300,
    background = DarkBackground,
    onBackground = Neutral100,
    surface = DarkSurface,
    onSurface = Neutral100,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = Neutral400,
    error = Coral500,
    onError = Color.White,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Coral300,
    outline = DarkSurfaceBorder,
    outlineVariant = Neutral700,
    scrim = Color(0xCC000000),
    inverseSurface = Neutral100,
    inverseOnSurface = Neutral900,
    inversePrimary = Emerald800,
    surfaceTint = Emerald600,
)

@Composable
fun TaqwaXTheme(
    colors: TaqwaXColorScheme = TaqwaXColorScheme(),
    typography: TaqwaXTypography = TaqwaXTypography(),
    shapes: TaqwaXShapes = TaqwaXShapes(),
    content: @Composable () -> Unit,
) {
    // System bars
    val systemUiController = rememberSystemUiController()
    SideEffect {
        systemUiController.setStatusBarColor(
            color = Color.Transparent,
            darkIcons = false,
        )
        systemUiController.setNavigationBarColor(
            color = Color.Transparent,
            darkIcons = false,
        )
    }

    CompositionLocalProvider(
        LocalTaqwaXColors provides colors,
        LocalTaqwaXTypography provides typography,
        LocalTaqwaXShapes provides shapes,
    ) {
        MaterialTheme(
            colorScheme = TaqwaXDarkColorScheme,
            typography = typography.toMaterial3Typography(),
            shapes = shapes.toMaterial3Shapes(),
            content = content,
        )
    }
}

/**
 * Accessor object for TaqwaX design tokens.
 *
 * Use instead of MaterialTheme for app-specific tokens:
 *   TaqwaXTheme.colors.primary
 *   TaqwaXTheme.typography.displayLarge
 *   TaqwaXTheme.shapes.card
 */
object TaqwaXTheme {
    val colors: TaqwaXColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalTaqwaXColors.current

    val typography: TaqwaXTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalTaqwaXTypography.current

    val shapes: TaqwaXShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalTaqwaXShapes.current
}
