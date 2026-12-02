package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

enum class PreLuvButtonVariant {
    Primary,
    Dark,
    Secondary,
    Outline,
    Ghost,
    Danger,
    DangerSoft,
    Glass,
}

/**
 * Shared 48dp minimum touch-target action button with crisp 12dp architectural corners.
 */
@Composable
fun PreLuvButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: PreLuvButtonVariant = PreLuvButtonVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    fillMaxWidth: Boolean = false,
    leadingIcon: ImageVector? = null,
    shape: Shape = RoundedCornerShape(PreLuvRadius.Control),
) {
    val colors = PreLuvColors.current

    val (containerColor, contentColor, borderColor) = when (variant) {
        PreLuvButtonVariant.Primary -> Triple(colors.actionPrimary, colors.actionPrimaryFg, null)
        PreLuvButtonVariant.Dark -> Triple(colors.inkDark, colors.inkDarkFg, null)
        PreLuvButtonVariant.Secondary -> Triple(colors.actionSelected, colors.actionSelectedFg, colors.actionSelectedFg.copy(alpha = 0.16f))
        PreLuvButtonVariant.Outline -> Triple(Color.Transparent, colors.textPrimary, colors.borderControl)
        PreLuvButtonVariant.Ghost -> Triple(Color.Transparent, colors.actionPrimary, null)
        PreLuvButtonVariant.Danger -> Triple(colors.dangerSolid, colors.dangerSolidFg, null)
        PreLuvButtonVariant.DangerSoft -> Triple(colors.statusErrorBg, colors.statusErrorFg, colors.statusErrorFg.copy(alpha = 0.2f))
        PreLuvButtonVariant.Glass -> Triple(colors.glassSurface, colors.textPrimary, colors.glassBorder)
    }

    val effectiveModifier = modifier
        .let { if (fillMaxWidth) it.fillMaxWidth() else it }
        .defaultMinSize(minHeight = PreLuvSpacing.MinTouchTarget)

    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = effectiveModifier,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = colors.statusClosedBg,
            disabledContentColor = colors.statusClosedFg,
        ),
        border = borderColor?.let { BorderStroke(1.dp, it) },
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = if (enabled) contentColor else colors.statusClosedFg,
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = PreLuvTypography.Control,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
