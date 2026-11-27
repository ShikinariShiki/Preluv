package id.ac.ub.preluv.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private fun PreLuvColorScheme.toMaterialColorScheme() = if (isDark) {
    darkColorScheme(
        primary = actionPrimary,
        onPrimary = actionPrimaryFg,
        primaryContainer = actionSelected,
        onPrimaryContainer = actionSelectedFg,
        secondary = inkDark,
        onSecondary = inkDarkFg,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = stage,
        onSurfaceVariant = textSecondary,
        outline = borderControl,
        outlineVariant = borderSubtle,
        error = statusErrorFg,
        onError = statusErrorBg,
        errorContainer = statusErrorBg,
        onErrorContainer = statusErrorFg,
    )
} else {
    lightColorScheme(
        primary = actionPrimary,
        onPrimary = actionPrimaryFg,
        primaryContainer = actionSelected,
        onPrimaryContainer = actionSelectedFg,
        secondary = inkDark,
        onSecondary = inkDarkFg,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = stage,
        onSurfaceVariant = textSecondary,
        outline = borderControl,
        outlineVariant = borderSubtle,
        error = statusErrorFg,
        onError = actionPrimaryFg,
        errorContainer = statusErrorBg,
        onErrorContainer = statusErrorFg,
    )
}

@Composable
fun PreLuvTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) PreLuvDarkPalette else PreLuvLightPalette
    CompositionLocalProvider(LocalPreLuvColors provides palette) {
        MaterialTheme(
            colorScheme = palette.toMaterialColorScheme(),
            typography = PreLuvMaterialTypography,
            shapes = PreLuvShapes,
            content = content,
        )
    }
}
