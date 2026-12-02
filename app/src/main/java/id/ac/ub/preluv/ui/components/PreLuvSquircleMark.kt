package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.i18n.LocalPreLuvStrings
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Vector squircle emblem of PreLuv (hanger silhouette + heart leaf + obsidian pin) bound to V3 tokens.
 */
@Composable
fun PreLuvSquircleMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val colors = PreLuvColors.current
    val cornerRadius = (size.value * 0.28f).coerceAtLeast(6f).dp

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(colors.stage),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val s = this.size.minDimension / 96f
            val strokePx = (4.2f * s).coerceAtLeast(1.5f)

            val hangerPath = Path().apply {
                moveTo(48f * s, 37f * s)
                cubicTo(35f * s, 37f * s, 22f * s, 44.8f * s, 18.5f * s, 52.8f * s)
                cubicTo(16.8f * s, 56.7f * s, 19.6f * s, 60.5f * s, 23.8f * s, 60.5f * s)
                lineTo(31.5f * s, 60.5f * s)
                cubicTo(35.2f * s, 60.5f * s, 37.8f * s, 62.6f * s, 40.4f * s, 66.2f * s)
                lineTo(48f * s, 76.5f * s)
                lineTo(55.6f * s, 66.2f * s)
                cubicTo(58.2f * s, 62.6f * s, 60.8f * s, 60.5f * s, 64.5f * s, 60.5f * s)
                lineTo(72.2f * s, 60.5f * s)
                cubicTo(76.4f * s, 60.5f * s, 79.2f * s, 56.7f * s, 77.5f * s, 52.8f * s)
                cubicTo(74f * s, 44.8f * s, 61f * s, 37f * s, 48f * s, 37f * s)
                close()
            }
            drawPath(path = hangerPath, color = colors.actionSelected)
            drawPath(
                path = hangerPath,
                color = colors.actionPrimary,
                style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            val hookPath = Path().apply {
                moveTo(48f * s, 18f * s)
                cubicTo(43.5f * s, 18f * s, 40f * s, 21.2f * s, 40f * s, 25.2f * s)
                cubicTo(40f * s, 28.4f * s, 42.3f * s, 30.8f * s, 45.4f * s, 31.8f * s)
                lineTo(48f * s, 32.8f * s)
                lineTo(48f * s, 37f * s)
            }
            drawPath(
                path = hookPath,
                color = colors.actionPrimary,
                style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )

            val heartPath = Path().apply {
                moveTo(48f * s, 45f * s)
                cubicTo(42.2f * s, 45f * s, 37.5f * s, 49.4f * s, 37.5f * s, 54.6f * s)
                cubicTo(37.5f * s, 61.5f * s, 45.2f * s, 66.8f * s, 48f * s, 69.2f * s)
                cubicTo(50.8f * s, 66.8f * s, 58.5f * s, 61.5f * s, 58.5f * s, 54.6f * s)
                cubicTo(58.5f * s, 49.4f * s, 53.8f * s, 45f * s, 48f * s, 45f * s)
                close()
            }
            drawPath(path = heartPath, color = colors.actionPrimary)

            drawCircle(
                color = colors.inkDark,
                radius = 3f * s,
                center = Offset(54f * s, 22.5f * s),
            )
        }
    }
}

@Composable
fun PreLuvBrandLockup(
    modifier: Modifier = Modifier,
    markSize: Dp = 36.dp,
    showTagline: Boolean = false,
) {
    val colors = PreLuvColors.current
    val strings = LocalPreLuvStrings.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PreLuvSquircleMark(size = markSize)
        Column {
            Text(
                text = "PreLuv",
                style = PreLuvTypography.SectionTitle,
                color = colors.textPrimary,
            )
            if (showTagline) {
                Text(
                    text = strings.brandTagline,
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                )
            }
        }
    }
}
