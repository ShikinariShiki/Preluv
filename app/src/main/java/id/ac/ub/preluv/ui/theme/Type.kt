package id.ac.ub.preluv.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.R

val AlloFontFamily = FontFamily(
    Font(resId = R.font.allo_regular, weight = FontWeight.Normal),
    Font(resId = R.font.allo_medium, weight = FontWeight.Medium),
    Font(resId = R.font.allo_semibold, weight = FontWeight.SemiBold),
    Font(resId = R.font.allo_bold, weight = FontWeight.Bold),
)

/**
 * Typography scale matched to PreLuv V3 Design System Page 01.
 */
object PreLuvTypography {
    val Display = TextStyle(
        fontFamily = AlloFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
    )
    val ScreenTitle = TextStyle(
        fontFamily = AlloFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
    )
    val Price = TextStyle(
        fontFamily = AlloFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    )
    val SectionTitle = TextStyle(
        fontFamily = AlloFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    )
    val Body = TextStyle(
        fontFamily = AlloFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    )
    val Control = TextStyle(
        fontFamily = AlloFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
    val Meta = TextStyle(
        fontFamily = AlloFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    val Caption = TextStyle(
        fontFamily = AlloFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
    val MonospaceInput = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.4.sp,
    )
}

val PreLuvMaterialTypography = Typography(
    displayLarge = PreLuvTypography.Display,
    headlineMedium = PreLuvTypography.ScreenTitle,
    headlineSmall = PreLuvTypography.Price,
    titleLarge = PreLuvTypography.SectionTitle,
    titleMedium = PreLuvTypography.Control,
    bodyLarge = PreLuvTypography.Body,
    bodyMedium = PreLuvTypography.Meta,
    labelLarge = PreLuvTypography.Control,
    labelMedium = PreLuvTypography.Meta,
    labelSmall = PreLuvTypography.Caption,
)
