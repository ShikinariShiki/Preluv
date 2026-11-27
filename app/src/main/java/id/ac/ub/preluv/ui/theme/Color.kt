package id.ac.ub.preluv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Dual-mode V3 color tokens matching DESIGN.md Section 3 and exports/PreLuv-Tokens.variables.json.
 * Cool Porcelain (Light) + Obsidian Elevation (Dark) + Alpine Emerald primary accent.
 */
@Immutable
data class PreLuvColorScheme(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val stage: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val actionPrimary: Color,
    val actionPrimaryFg: Color,
    val actionSelected: Color,
    val actionSelectedFg: Color,
    val inkDark: Color,
    val inkDarkFg: Color,
    val borderSubtle: Color,
    val borderControl: Color,
    val statusReservedBg: Color,
    val statusReservedFg: Color,
    val statusErrorBg: Color,
    val statusErrorFg: Color,
    val statusClosedBg: Color,
    val statusClosedFg: Color,
    val chatIn: Color,
    val chatInFg: Color,
    val chatOut: Color,
    val chatOutFg: Color,
    val chipBg: Color,
    val glassSurface: Color,
    val glassActiveTab: Color,
    val glassBorder: Color,
    val dangerSolid: Color,
    val dangerSolidFg: Color,
)

val PreLuvLightPalette = PreLuvColorScheme(
    isDark = false,
    background = Color(0xFFF5F6F8),
    surface = Color(0xFFFFFFFF),
    stage = Color(0xFFECEFF3),
    textPrimary = Color(0xFF111315),
    textSecondary = Color(0xFF5B6470),
    actionPrimary = Color(0xFF0E6B50),
    actionPrimaryFg = Color(0xFFFFFFFF),
    actionSelected = Color(0xFFE6F4EF),
    actionSelectedFg = Color(0xFF0B5842),
    inkDark = Color(0xFF111315),
    inkDarkFg = Color(0xFFFFFFFF),
    borderSubtle = Color(0x1A111315),
    borderControl = Color(0xFF85909E),
    statusReservedBg = Color(0xFFFEF3C7),
    statusReservedFg = Color(0xFF854D0E),
    statusErrorBg = Color(0xFFFEE2E2),
    statusErrorFg = Color(0xFF991B1B),
    statusClosedBg = Color(0xFFE8ECEF),
    statusClosedFg = Color(0xFF475467),
    chatIn = Color(0xFFEAECEF),
    chatInFg = Color(0xFF111315),
    chatOut = Color(0xFF0E6B50),
    chatOutFg = Color(0xFFFFFFFF),
    chipBg = Color(0xFFECEFF3),
    glassSurface = Color(0xB8F9FAFC),
    glassActiveTab = Color(0xE6FFFFFF),
    glassBorder = Color(0xEBFFFFFF),
    dangerSolid = Color(0xFF991B1B),
    dangerSolidFg = Color(0xFFFFFFFF),
)

val PreLuvDarkPalette = PreLuvColorScheme(
    isDark = true,
    background = Color(0xFF0B0D10),
    surface = Color(0xFF151920),
    stage = Color(0xFF1F252F),
    textPrimary = Color(0xFFF4F6F9),
    textSecondary = Color(0xFF9AA4B2),
    actionPrimary = Color(0xFF16A377),
    actionPrimaryFg = Color(0xFF061510),
    actionSelected = Color(0xFF123D31),
    actionSelectedFg = Color(0xFF86EFAC),
    inkDark = Color(0xFFF4F6F9),
    inkDarkFg = Color(0xFF0B0D10),
    borderSubtle = Color(0x1FFFFFFF),
    borderControl = Color(0xFF64748B),
    statusReservedBg = Color(0xFF3B2B0B),
    statusReservedFg = Color(0xFFFCD34D),
    statusErrorBg = Color(0xFF3F1519),
    statusErrorFg = Color(0xFFFCA5A5),
    statusClosedBg = Color(0xFF232934),
    statusClosedFg = Color(0xFF94A3B8),
    chatIn = Color(0xFF222833),
    chatInFg = Color(0xFFF4F6F9),
    chatOut = Color(0xFF16A377),
    chatOutFg = Color(0xFF051912),
    chipBg = Color(0xFF1B222C),
    glassSurface = Color(0x9E28313D),
    glassActiveTab = Color(0xD1384352),
    glassBorder = Color(0x44FFFFFF),
    dangerSolid = Color(0xFFDC2626),
    dangerSolidFg = Color(0xFFFFFFFF),
)

val LocalPreLuvColors = staticCompositionLocalOf { PreLuvLightPalette }

/**
 * Convenience theme-aware color accessor (`PreLuvColors.current` or `PreLuvColors.Background` inside Composable).
 */
object PreLuvColors {
    val current: PreLuvColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalPreLuvColors.current

    val Background: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.background
    val Surface: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.surface
    val Stage: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.stage
    val TextPrimary: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.textPrimary
    val TextSecondary: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.textSecondary
    val ActionPrimary: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.actionPrimary
    val ActionPrimaryFg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.actionPrimaryFg
    val ActionSelected: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.actionSelected
    val ActionSelectedFg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.actionSelectedFg
    val InkDark: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.inkDark
    val InkDarkFg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.inkDarkFg
    val BorderSubtle: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.borderSubtle
    val BorderControl: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.borderControl
    val StatusReservedBg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.statusReservedBg
    val StatusReservedFg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.statusReservedFg
    val StatusErrorBg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.statusErrorBg
    val StatusErrorFg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.statusErrorFg
    val StatusClosedBg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.statusClosedBg
    val StatusClosedFg: Color
        @Composable @ReadOnlyComposable get() = LocalPreLuvColors.current.statusClosedFg
}
