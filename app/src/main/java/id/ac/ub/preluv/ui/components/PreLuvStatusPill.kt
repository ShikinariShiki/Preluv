package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
 * Quiet flat micro-badge (6dp radius, hairline border, indicator dot) replacing bubbly status pills.
 * Keeps existing function signature so all feature modules stay source and binary compatible.
 */
@Composable
fun PreLuvStatusPill(
    text: String,
    tone: PreLuvStatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val (bgColor, fgColor, dotColor, borderColor) = when (tone) {
        PreLuvStatusTone.Available,
        PreLuvStatusTone.Approved,
        -> Quad(
            colors.actionSelected.copy(alpha = if (colors.isDark) 0.55f else 0.65f),
            colors.actionSelectedFg,
            colors.actionPrimary,
            colors.actionSelectedFg.copy(alpha = 0.22f),
        )

        PreLuvStatusTone.Reserved,
        PreLuvStatusTone.Pending,
        -> Quad(
            colors.statusReservedBg.copy(alpha = if (colors.isDark) 0.62f else 0.72f),
            colors.statusReservedFg,
            colors.statusReservedFg,
            colors.statusReservedFg.copy(alpha = 0.26f),
        )

        PreLuvStatusTone.Error,
        PreLuvStatusTone.Rejected,
        -> Quad(
            colors.statusErrorBg.copy(alpha = if (colors.isDark) 0.62f else 0.72f),
            colors.statusErrorFg,
            colors.statusErrorFg,
            colors.statusErrorFg.copy(alpha = 0.28f),
        )

        PreLuvStatusTone.Closed,
        PreLuvStatusTone.Sold,
        -> Quad(
            colors.statusClosedBg.copy(alpha = if (colors.isDark) 0.68f else 0.78f),
            colors.statusClosedFg,
            colors.statusClosedFg,
            colors.borderSubtle,
        )

        PreLuvStatusTone.Dark -> Quad(
            colors.inkDark,
            colors.inkDarkFg,
            colors.actionPrimary,
            colors.borderSubtle,
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(PreLuvRadius.MicroBadge),
        color = bgColor,
        border = BorderStroke(0.85.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = text,
                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Medium),
                color = fgColor,
                maxLines = 1,
            )
        }
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)
