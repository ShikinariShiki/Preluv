package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Anti-pill metadata renderer:
 * - compact = true renders clean plain dot + text inline metadata with zero box clutter.
 * - compact = false renders flat 5dp hairline micro-badges with muted text.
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

    if (compact) {
        FlowRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            cleaned.forEachIndexed { index, label ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(colors.textSecondary.copy(alpha = 0.5f)),
                        )
                    }
                    Text(
                        text = label,
                        style = PreLuvTypography.Caption,
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
        return
    }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        cleaned.forEach { label ->
            Surface(
                shape = RoundedCornerShape(PreLuvRadius.MicroBadge),
                color = Color.Transparent,
                border = BorderStroke(0.85.dp, colors.borderSubtle),
            ) {
                Text(
                    text = label,
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
