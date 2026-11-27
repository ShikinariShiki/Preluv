package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
 * High-contrast status badge pill bound strictly to V3 Light/Dark status tokens.
 */
@Composable
fun PreLuvStatusPill(
    text: String,
    tone: PreLuvStatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val (bgColor, fgColor) = when (tone) {
        PreLuvStatusTone.Available,
        PreLuvStatusTone.Approved,
        -> colors.actionSelected to colors.actionSelectedFg

        PreLuvStatusTone.Reserved,
        PreLuvStatusTone.Pending,
        -> colors.statusReservedBg to colors.statusReservedFg

        PreLuvStatusTone.Error,
        PreLuvStatusTone.Rejected,
        -> colors.statusErrorBg to colors.statusErrorFg

        PreLuvStatusTone.Closed,
        PreLuvStatusTone.Sold,
        -> colors.statusClosedBg to colors.statusClosedFg

        PreLuvStatusTone.Dark -> colors.inkDark to colors.inkDarkFg
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(PreLuvRadius.Pill))
            .background(bgColor)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = PreLuvTypography.Caption,
            color = fgColor,
            maxLines = 1,
        )
    }
}
