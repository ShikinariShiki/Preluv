package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Renders separate micro pill chips without middot separators (Page 01 MetaChips rule).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreLuvMetaChips(
    items: List<String>,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colors = PreLuvColors.current
    val cleaned = items
        .map { it.replace("·", " ").replace("•", " ").trim() }
        .filter { it.isNotEmpty() }

    if (cleaned.isEmpty()) return

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        cleaned.forEach { label ->
            Surface(
                shape = RoundedCornerShape(PreLuvRadius.Pill),
                color = colors.chipBg,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Text(
                    text = label,
                    style = if (compact) PreLuvTypography.Caption else PreLuvTypography.Meta,
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(
                        horizontal = if (compact) 8.dp else 10.dp,
                        vertical = if (compact) 3.dp else 4.dp,
                    ),
                )
            }
        }
    }
}
