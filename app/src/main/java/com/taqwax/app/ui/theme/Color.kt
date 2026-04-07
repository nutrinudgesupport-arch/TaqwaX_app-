package com.taqwax.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * TaqwaX Design System — Color Palette
 *
 * A dark, premium Islamic-inspired theme with emerald green as the primary
 * spiritual color, gold for premium accents, and contextual state colors.
 */

// ═══════════════════════════════════════════════════════════
// PRIMARY PALETTE
// ═══════════════════════════════════════════════════════════
val Emerald50 = Color(0xFFECFDF5)
val Emerald100 = Color(0xFFD1FAE5)
val Emerald200 = Color(0xFFA7F3D0)
val Emerald300 = Color(0xFF6EE7B7)
val Emerald400 = Color(0xFF34D399)
val Emerald500 = Color(0xFF10B981)
val Emerald600 = Color(0xFF059669)
val Emerald700 = Color(0xFF047857)
val Emerald800 = Color(0xFF065F46)
val Emerald900 = Color(0xFF064E3B)
val Emerald950 = Color(0xFF022C22)

// ═══════════════════════════════════════════════════════════
// TEAL SECONDARY
// ═══════════════════════════════════════════════════════════
val Teal400 = Color(0xFF2DD4BF)
val Teal500 = Color(0xFF14B8A6)
val Teal600 = Color(0xFF0D9488)
val Teal700 = Color(0xFF0F766E)
val Teal800 = Color(0xFF115E59)

// ═══════════════════════════════════════════════════════════
// GOLD / PREMIUM ACCENT
// ═══════════════════════════════════════════════════════════
val Gold300 = Color(0xFFFCD34D)
val Gold400 = Color(0xFFFBBF24)
val Gold500 = Color(0xFFF59E0B)
val Gold600 = Color(0xFFD97706)
val Gold700 = Color(0xFFB45309)

// ═══════════════════════════════════════════════════════════
// STATE COLORS
// ═══════════════════════════════════════════════════════════
// Protected — Green
val ProtectedGradientStart = Color(0xFF059669)
val ProtectedGradientEnd = Color(0xFF10B981)
val ProtectedGlow = Color(0x3310B981)

// Temptation — Coral / Red
val Coral300 = Color(0xFFFCA5A5)
val Coral400 = Color(0xFFF87171)
val Coral500 = Color(0xFFEF4444)
val Coral600 = Color(0xFFDC2626)
val CoralGradientStart = Color(0xFFEF4444)
val CoralGradientEnd = Color(0xFFF87171)
val CoralGlow = Color(0x33EF4444)

// Weak — Deep dark blue
val DeepNavy = Color(0xFF0F172A)
val SlateBlue = Color(0xFF1E293B)
val WeakGradientStart = Color(0xFF0F172A)
val WeakGradientEnd = Color(0xFF1E293B)

// ═══════════════════════════════════════════════════════════
// NEUTRAL / SURFACE COLORS
// ═══════════════════════════════════════════════════════════
val Neutral50 = Color(0xFFF8FAFC)
val Neutral100 = Color(0xFFF1F5F9)
val Neutral200 = Color(0xFFE2E8F0)
val Neutral300 = Color(0xFFCBD5E1)
val Neutral400 = Color(0xFF94A3B8)
val Neutral500 = Color(0xFF64748B)
val Neutral600 = Color(0xFF475569)
val Neutral700 = Color(0xFF334155)
val Neutral800 = Color(0xFF1E293B)
val Neutral900 = Color(0xFF0F172A)
val Neutral950 = Color(0xFF020617)

// Background & Surface
val DarkBackground = Color(0xFF0A0A0A)
val DarkSurface = Color(0xFF141414)
val DarkSurfaceElevated = Color(0xFF1E1E1E)
val DarkSurfaceHigh = Color(0xFF262626)
val DarkSurfaceBorder = Color(0xFF2A2A2A)

// ═══════════════════════════════════════════════════════════
// SEMANTIC COLORS
// ═══════════════════════════════════════════════════════════
val SemanticSuccess = Color(0xFF22C55E)
val SemanticWarning = Color(0xFFF59E0B)
val SemanticError = Color(0xFFEF4444)
val SemanticInfo = Color(0xFF3B82F6)


/**
 * Custom color scheme for TaqwaX that extends beyond Material 3's defaults.
 */
@Immutable
data class TaqwaXColorScheme(
    // Core
    val primary: Color = Emerald600,
    val primaryDark: Color = Emerald900,
    val primaryLight: Color = Emerald400,
    val primaryContainer: Color = Emerald950,
    val onPrimary: Color = Color.White,

    // Secondary
    val secondary: Color = Teal600,
    val secondaryDark: Color = Teal800,
    val secondaryLight: Color = Teal400,
    val onSecondary: Color = Color.White,

    // Accent / Premium
    val accent: Color = Gold500,
    val accentDark: Color = Gold700,
    val accentLight: Color = Gold300,
    val onAccent: Color = Color.Black,

    // Background & Surface
    val background: Color = DarkBackground,
    val surface: Color = DarkSurface,
    val surfaceElevated: Color = DarkSurfaceElevated,
    val surfaceHigh: Color = DarkSurfaceHigh,
    val surfaceBorder: Color = DarkSurfaceBorder,

    // Text
    val onBackground: Color = Neutral100,
    val onSurface: Color = Neutral100,
    val onSurfaceVariant: Color = Neutral400,
    val onSurfaceDim: Color = Neutral500,
    val textPrimary: Color = Neutral50,
    val textSecondary: Color = Neutral400,
    val textTertiary: Color = Neutral600,

    // States
    val protectedStart: Color = ProtectedGradientStart,
    val protectedEnd: Color = ProtectedGradientEnd,
    val protectedGlow: Color = ProtectedGlow,
    val temptationStart: Color = CoralGradientStart,
    val temptationEnd: Color = CoralGradientEnd,
    val temptationGlow: Color = CoralGlow,
    val weakStart: Color = WeakGradientStart,
    val weakEnd: Color = WeakGradientEnd,
    val coral: Color = Coral500,
    val coralLight: Color = Coral300,

    // Semantic
    val success: Color = SemanticSuccess,
    val warning: Color = SemanticWarning,
    val error: Color = SemanticError,
    val info: Color = SemanticInfo,

    // Misc
    val shimmer: Color = DarkSurfaceElevated,
    val divider: Color = DarkSurfaceBorder,
    val scrim: Color = Color(0xCC000000),
)

val LocalTaqwaXColors = staticCompositionLocalOf { TaqwaXColorScheme() }
