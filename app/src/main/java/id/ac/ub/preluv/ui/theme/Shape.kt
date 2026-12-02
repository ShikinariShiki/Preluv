package id.ac.ub.preluv.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object PreLuvSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val ScreenMargin = 16.dp
    val Lg = 20.dp
    val Xl = 24.dp
    val Xxl = 32.dp
    val Section = 40.dp
    val MinTouchTarget = 48.dp
}

object PreLuvRadius {
    val MicroBadge = 6.dp
    val Small = 10.dp
    val Control = 12.dp
    val Medium = 16.dp
    val Card = 16.dp
    val Large = 24.dp
    val Sheet = 24.dp
    val Pill = 9999.dp
}

val PreLuvShapes = Shapes(
    small = RoundedCornerShape(PreLuvRadius.Small),
    medium = RoundedCornerShape(PreLuvRadius.Medium),
    large = RoundedCornerShape(PreLuvRadius.Large),
)
