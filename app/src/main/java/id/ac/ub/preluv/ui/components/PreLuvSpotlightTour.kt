package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography
import kotlin.math.roundToInt

@Immutable
data class PreLuvSpotlightStep(
    val id: String,
    val title: String,
    val body: String,
    val targetRect: Rect? = null,
    val cornerRadius: Dp = 12.dp,
)

/**
 * First-time darkened spotlight tour overlay with a rounded clear cutout, directional
 * tooltip arrow, step counter, skip action, and primary advance/finish button.
 */
@Composable
fun PreLuvSpotlightTour(
    steps: List<PreLuvSpotlightStep>,
    currentStepIndex: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (steps.isEmpty()) return
    val safeIndex = currentStepIndex.coerceIn(0, steps.lastIndex)
    val step = steps[safeIndex]
    val isLastStep = safeIndex == steps.lastIndex
    val colors = PreLuvColors.current
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val cutoutPaddingPx = with(density) { 6.dp.toPx() }
        val cutoutRadiusPx = with(density) { step.cornerRadius.toPx() }

        val targetRect = step.targetRect
        val paddedRect = targetRect?.let { rect ->
            Rect(
                left = (rect.left - cutoutPaddingPx).coerceAtLeast(0f),
                top = (rect.top - cutoutPaddingPx).coerceAtLeast(0f),
                right = (rect.right + cutoutPaddingPx).coerceAtMost(screenWidthPx),
                bottom = (rect.bottom + cutoutPaddingPx).coerceAtMost(screenHeightPx),
            )
        }

        // Darkened scrim with BlendMode.Clear rounded spotlight cutout
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(alpha = 0.99f),
        ) {
            drawRect(color = Color.Black.copy(alpha = 0.72f))
            if (paddedRect != null) {
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(paddedRect.left, paddedRect.top),
                    size = Size(paddedRect.width, paddedRect.height),
                    cornerRadius = CornerRadius(cutoutRadiusPx, cutoutRadiusPx),
                    blendMode = BlendMode.Clear,
                )
            }
        }

        val arrowHeightDp = 10.dp
        val arrowWidthDp = 18.dp
        val arrowHeightPx = with(density) { arrowHeightDp.toPx() }
        val arrowWidthPx = with(density) { arrowWidthDp.toPx() }
        val marginPx = with(density) { PreLuvSpacing.ScreenMargin.toPx() }
        val maxCardWidthPx = with(density) { 320.dp.toPx() }.coerceAtMost(screenWidthPx - marginPx * 2f)

        val placeBelow = paddedRect == null || paddedRect.center.y < screenHeightPx * 0.52f
        val cardLeftPx = if (paddedRect != null) {
            (paddedRect.center.x - maxCardWidthPx / 2f)
                .coerceIn(marginPx, (screenWidthPx - maxCardWidthPx - marginPx).coerceAtLeast(marginPx))
        } else {
            (screenWidthPx - maxCardWidthPx) / 2f
        }

        val arrowCenterOffsetPx = if (paddedRect != null) {
            (paddedRect.center.x - cardLeftPx)
                .coerceIn(arrowWidthPx, (maxCardWidthPx - arrowWidthPx).coerceAtLeast(arrowWidthPx))
        } else {
            maxCardWidthPx / 2f
        }

        val cardTopPx = when {
            paddedRect == null -> screenHeightPx * 0.36f
            placeBelow -> (paddedRect.bottom + arrowHeightPx + with(density) { 6.dp.toPx() })
                .coerceAtMost(screenHeightPx - with(density) { 210.dp.toPx() })
            else -> (paddedRect.top - arrowHeightPx - with(density) { 188.dp.toPx() })
                .coerceAtLeast(with(density) { 48.dp.toPx() })
        }

        Column(
            modifier = Modifier
                .offset { IntOffset(cardLeftPx.roundToInt(), cardTopPx.roundToInt()) }
                .widthIn(max = with(density) { maxCardWidthPx.toDp() }),
        ) {
            if (paddedRect != null && placeBelow) {
                SpotlightArrow(
                    pointingUp = true,
                    centerX = arrowCenterOffsetPx,
                    arrowWidth = arrowWidthDp,
                    arrowHeight = arrowHeightDp,
                    fillColor = colors.surface,
                )
            }

            Surface(
                shape = RoundedCornerShape(PreLuvRadius.Card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
                shadowElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(PreLuvSpacing.ScreenMargin),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = step.title,
                            style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = PreLuvSpacing.Sm),
                        )
                        Text(
                            text = "Lewati >",
                            style = PreLuvTypography.Control,
                            color = colors.textSecondary,
                            modifier = Modifier
                                .clickable(onClick = onSkip)
                                .padding(vertical = 2.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))

                    Text(
                        text = step.body,
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary,
                        maxLines = 3,
                    )

                    Spacer(modifier = Modifier.height(PreLuvSpacing.Lg))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${safeIndex + 1}/${steps.size}",
                            style = PreLuvTypography.Meta,
                            color = colors.textSecondary,
                        )
                        Button(
                            onClick = if (isLastStep) onFinish else onNext,
                            shape = RoundedCornerShape(PreLuvRadius.Control),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.actionPrimary,
                                contentColor = colors.actionPrimaryFg,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = if (isLastStep) "Selesai" else ">",
                                style = PreLuvTypography.Control,
                            )
                        }
                    }
                }
            }

            if (paddedRect != null && !placeBelow) {
                SpotlightArrow(
                    pointingUp = false,
                    centerX = arrowCenterOffsetPx,
                    arrowWidth = arrowWidthDp,
                    arrowHeight = arrowHeightDp,
                    fillColor = colors.surface,
                )
            }
        }
    }
}

@Composable
private fun SpotlightArrow(
    pointingUp: Boolean,
    centerX: Float,
    arrowWidth: Dp,
    arrowHeight: Dp,
    fillColor: Color,
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(arrowHeight),
    ) {
        val halfW = arrowWidth.toPx() / 2f
        val h = size.height
        val path = Path().apply {
            if (pointingUp) {
                moveTo(centerX, 0f)
                lineTo(centerX + halfW, h)
                lineTo(centerX - halfW, h)
            } else {
                moveTo(centerX - halfW, 0f)
                lineTo(centerX + halfW, 0f)
                lineTo(centerX, h)
            }
            close()
        }
        drawPath(path = path, color = fillColor)
    }
}
