package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography

@Composable
internal fun SellerTopHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            onClick = onBack,
            modifier = Modifier
                .size(42.dp)
                .align(Alignment.CenterStart),
            shape = RoundedCornerShape(12.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.borderSubtle),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = PreLuvHairlineIcons.ArrowLeft,
                    contentDescription = strings.back,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Text(
            text = title,
            style = PreLuvTypography.ScreenTitle.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Clean minimal segmented linear step indicator replacing pill-slop step rows.
 */
@Composable
internal fun SellerStepProgressBar(
    currentStep: Int,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN

    val stepLabel = when (currentStep) {
        1 -> strings.sellerStepBasics
        2 -> strings.sellerStepSize
        3 -> strings.sellerStepPhotos
        else -> strings.sellerStepPreview
    }
    val stepCounter = if (isEn) {
        "Step $currentStep of 3 · $stepLabel"
    } else {
        "Langkah $currentStep dari 3 · $stepLabel"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stepCounter,
            style = PreLuvTypography.Caption.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            ),
            color = colors.textSecondary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (step in 1..3) {
                val active = step <= currentStep
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (active) colors.actionPrimary else colors.borderSubtle),
                )
            }
        }
    }
}

/**
 * Clean inline tabular metadata line (e.g. "Kemeja · Label L · Klojen") without stacked pill chrome.
 */
@Composable
internal fun SellerInlineMetaText(
    parts: List<String>,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val cleaned = parts.map { it.trim() }.filter { it.isNotEmpty() }
    if (cleaned.isEmpty()) return
    Text(
        text = cleaned.joinToString(" · "),
        style = PreLuvTypography.Caption.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        ),
        color = colors.textSecondary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

internal fun formatChestMeasurementLabel(chestCm: Double): String {
    val formatted = if (chestCm % 1.0 == 0.0) chestCm.toInt().toString() else chestCm.toString()
    return "LD $formatted cm"
}
