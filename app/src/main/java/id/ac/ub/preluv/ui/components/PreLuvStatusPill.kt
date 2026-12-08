package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvTypography

enum class PreLuvStatusTone {
    Available,
    Approved,
    Reserved,
    Pending,
    Error,
    Rejected,
    Closed,
    Sold,
    Dark,
}

/**
 * Quiet flat typographic status tag (6dp radius, hairline border, zero dot/capsule slop).
 * Keeps existing function signature so all feature modules stay source and binary compatible.
 */
@Composable
fun PreLuvStatusPill(
    text: String,
    tone: PreLuvStatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val (bgColor, fgColor, borderColor) = when (tone) {
        PreLuvStatusTone.Available,
        PreLuvStatusTone.Approved,
        -> Triple(
            colors.actionSelected.copy(alpha = if (colors.isDark) 0.55f else 0.65f),
            colors.actionSelectedFg,
            colors.actionSelectedFg.copy(alpha = 0.22f),
        )

        PreLuvStatusTone.Reserved,
        PreLuvStatusTone.Pending,
        -> Triple(
            colors.statusReservedBg.copy(alpha = if (colors.isDark) 0.62f else 0.72f),
            colors.statusReservedFg,
            colors.statusReservedFg.copy(alpha = 0.26f),
        )

        PreLuvStatusTone.Error,
        PreLuvStatusTone.Rejected,
        -> Triple(
            colors.statusErrorBg.copy(alpha = if (colors.isDark) 0.62f else 0.72f),
            colors.statusErrorFg,
            colors.statusErrorFg.copy(alpha = 0.28f),
        )

        PreLuvStatusTone.Closed,
        PreLuvStatusTone.Sold,
        -> Triple(
            colors.statusClosedBg.copy(alpha = if (colors.isDark) 0.68f else 0.78f),
            colors.statusClosedFg,
            colors.borderSubtle,
        )

        PreLuvStatusTone.Dark -> Triple(
            colors.inkDark,
            colors.inkDarkFg,
            colors.borderSubtle,
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(PreLuvRadius.MicroBadge),
        color = bgColor,
        border = BorderStroke(0.85.dp, borderColor),
    ) {
        Text(
            text = text,
            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Medium),
            color = fgColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
