package id.ac.ub.preluv.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import id.ac.ub.preluv.core.i18n.LocalPreLuvStrings
import id.ac.ub.preluv.core.i18n.preLuvStringsFor
import id.ac.ub.preluv.core.session.AppPreferences
import id.ac.ub.preluv.core.session.LocalAppPreferences
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.core.session.PreLuvThemeMode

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
fun resolveDarkTheme(
    themeMode: PreLuvThemeMode?,
    fallbackDarkTheme: Boolean = isSystemInDarkTheme(),
): Boolean = when (themeMode) {
    PreLuvThemeMode.LIGHT -> false
    PreLuvThemeMode.DARK -> true
    PreLuvThemeMode.SYSTEM -> isSystemInDarkTheme()
    null -> fallbackDarkTheme
}

@Composable
fun PreLuvTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: PreLuvThemeMode? = null,
    language: PreLuvLanguage = PreLuvLanguage.ID,
    appPreferences: AppPreferences? = null,
    content: @Composable () -> Unit,
) {
    val effectiveDark = resolveDarkTheme(themeMode = themeMode, fallbackDarkTheme = darkTheme)
    val palette = if (effectiveDark) PreLuvDarkPalette else PreLuvLightPalette
    val strings = preLuvStringsFor(language)

    val providers = buildList {
        add(LocalPreLuvColors provides palette)
        add(LocalPreLuvStrings provides strings)
        if (appPreferences != null) {
            add(LocalAppPreferences provides appPreferences)
        }
    }.toTypedArray()

    CompositionLocalProvider(*providers) {
        MaterialTheme(
            colorScheme = palette.toMaterialColorScheme(),
            typography = PreLuvMaterialTypography,
            shapes = PreLuvShapes,
            content = content,
        )
    }
}
