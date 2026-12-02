package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import id.ac.ub.preluv.core.i18n.LocalPreLuvStrings
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Unclipped bottom sheet wrapper with concentric 24dp top corners and 20dp uniform padding.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreLuvOverlaySheet(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PreLuvColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = PreLuvRadius.Sheet, topEnd = PreLuvRadius.Sheet),
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(PreLuvRadius.Pill))
                    .background(colors.borderControl.copy(alpha = 0.45f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.ScreenMargin),
        ) {
            OverlayHeaderRow(title = title, onDismissRequest = onDismissRequest)
            content()
            Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))
        }
    }
}

/**
 * Unclipped modal dialog wrapper with concentric 24dp corners and 20dp padding.
 */
@Composable
fun PreLuvOverlayDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = PreLuvColors.current
    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(PreLuvRadius.Large),
            color = colors.surface,
            contentColor = colors.textPrimary,
            border = BorderStroke(1.dp, colors.borderSubtle),
            shadowElevation = 16.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PreLuvSpacing.Lg),
                verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.ScreenMargin),
            ) {
                OverlayHeaderRow(title = title, onDismissRequest = onDismissRequest)
                content()
            }
        }
    }
}

@Composable
private fun OverlayHeaderRow(
    title: String,
    onDismissRequest: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = LocalPreLuvStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = PreLuvTypography.SectionTitle,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        IconButton(
            onClick = onDismissRequest,
            modifier = Modifier
                .size(PreLuvSpacing.MinTouchTarget)
                .clip(CircleShape),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.stage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = PreLuvHairlineIcons.Close,
                    contentDescription = strings.close,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
