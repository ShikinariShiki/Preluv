package id.ac.ub.preluv.feature.buyer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.ui.components.GlassCircleIconButton
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun BuyerTopHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = PreLuvColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassCircleIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Kembali",
                onClick = onBack,
            )
            Text(
                text = title,
                style = PreLuvTypography.ScreenTitle,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(PreLuvSpacing.Sm))
            trailingContent()
        }
    }
}

@Composable
internal fun BuyerFeedbackBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val bg = if (isError) colors.statusErrorBg else colors.actionSelected
    val fg = if (isError) colors.statusErrorFg else colors.actionSelectedFg
    val icon = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PreLuvRadius.Card))
            .clickable(onClick = onDismiss),
        shape = RoundedCornerShape(PreLuvRadius.Card),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(PreLuvSpacing.Md),
            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = PreLuvTypography.Caption,
                color = fg,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
internal fun BuyerFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    solidEmeraldWhenSelected: Boolean = false,
) {
    val colors = PreLuvColors.current
    val bgColor = when {
        selected && solidEmeraldWhenSelected -> colors.actionPrimary
        selected -> colors.actionSelected
        else -> colors.surface
    }
    val fgColor = when {
        selected && solidEmeraldWhenSelected -> colors.actionPrimaryFg
        selected -> colors.actionSelectedFg
        else -> colors.textSecondary
    }
    val borderColor = when {
        selected && solidEmeraldWhenSelected -> colors.actionPrimary
        selected -> colors.actionPrimary
        else -> colors.borderSubtle
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(PreLuvRadius.Pill))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                color = fgColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun BuyerAvatarCircle(
    displayName: String,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    showOnlineDot: Boolean = false,
) {
    val colors = PreLuvColors.current
    val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(colors.actionSelected),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                color = colors.actionSelectedFg,
            )
        }
        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(colors.actionPrimary),
            )
        }
    }
}

/**
 * Renders 4:5 or thumbnail garment photo via Coil with graceful offline/failed fallback
 * so defect notes and garment titles remain readable even when network loading fails (ITEM-2).
 */
@Composable
internal fun BuyerGarmentStageImage(
    imageUrl: String?,
    title: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = PreLuvRadius.Card,
    isDefectView: Boolean = false,
) {
    val colors = PreLuvColors.current
    val context = LocalContext.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(colors.stage),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isNullOrBlank()) {
            SampleGarmentIllustration(
                title = title,
                isDefectView = isDefectView,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    SampleGarmentIllustration(
                        title = title,
                        isDefectView = isDefectView,
                        modifier = Modifier.fillMaxSize(),
                    )
                },
                error = {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(PreLuvSpacing.Md),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BrokenImage,
                            contentDescription = "Foto gagal dimuat",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = "Foto tidak tersedia",
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun SampleGarmentIllustration(
    title: String,
    isDefectView: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val lower = title.lowercase(Locale.ROOT)
    val isPants = lower.contains("celana") || lower.contains("chino") || lower.contains("rok")
    val isPlaid = lower.contains("flanel") || lower.contains("kotak")
    val isDenim = lower.contains("denim") || lower.contains("jaket")
    val isKnit = lower.contains("rajut") || lower.contains("kardigan") || lower.contains("sweater")

    val fabricColor = when {
        isDefectView -> Color(0xFF334763)
        isPlaid -> Color(0xFF283A52)
        isDenim -> Color(0xFF374352)
        isKnit -> Color(0xFFE7DFD1)
        isPants -> Color(0xFF6B705C)
        lower.contains("sage") -> Color(0xFFA3B899)
        else -> Color(0xFF6C757D)
    }
    val strokeColor = if (colors.isDark) Color(0x40FFFFFF) else Color(0x33111315)

    Canvas(modifier = modifier.padding(14.dp)) {
        val w = size.width
        val h = size.height

        if (isDefectView) {
            // Zoomed denim/flannel cuff seam with subtle highlight ring for ITEM-2 preview
            drawRect(
                color = fabricColor,
                topLeft = Offset(w * 0.08f, h * 0.14f),
                size = Size(w * 0.84f, h * 0.72f),
            )
            drawLine(
                color = Color(0x4DFFFFFF),
                start = Offset(w * 0.08f, h * 0.62f),
                end = Offset(w * 0.92f, h * 0.56f),
                strokeWidth = 3.dp.toPx(),
            )
            drawCircle(
                color = Color(0xFFF59E0B),
                radius = w * 0.14f,
                center = Offset(w * 0.64f, h * 0.50f),
                style = Stroke(width = 2.5.dp.toPx()),
            )
            return@Canvas
        }

        if (isPants) {
            val pantsPath = Path().apply {
                moveTo(w * 0.30f, h * 0.10f)
                lineTo(w * 0.70f, h * 0.10f)
                lineTo(w * 0.74f, h * 0.90f)
                lineTo(w * 0.55f, h * 0.90f)
                lineTo(w * 0.50f, h * 0.44f)
                lineTo(w * 0.45f, h * 0.90f)
                lineTo(w * 0.26f, h * 0.90f)
                close()
            }
            drawPath(pantsPath, color = fabricColor)
            drawPath(pantsPath, color = strokeColor, style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round))
            drawLine(
                color = strokeColor,
                start = Offset(w * 0.30f, h * 0.17f),
                end = Offset(w * 0.70f, h * 0.17f),
                strokeWidth = 1.5.dp.toPx(),
            )
            return@Canvas
        }

        val shirtPath = Path().apply {
            moveTo(w * 0.36f, h * 0.12f)
            lineTo(w * 0.14f, h * 0.24f)
            lineTo(w * 0.08f, h * 0.62f)
            lineTo(w * 0.22f, h * 0.65f)
            lineTo(w * 0.27f, h * 0.39f)
            lineTo(w * 0.27f, h * 0.88f)
            lineTo(w * 0.73f, h * 0.88f)
            lineTo(w * 0.73f, h * 0.39f)
            lineTo(w * 0.78f, h * 0.65f)
            lineTo(w * 0.92f, h * 0.62f)
            lineTo(w * 0.86f, h * 0.24f)
            lineTo(w * 0.64f, h * 0.12f)
            cubicTo(w * 0.56f, h * 0.19f, w * 0.44f, h * 0.19f, w * 0.36f, h * 0.12f)
            close()
        }
        clipPath(shirtPath) {
            drawRect(fabricColor)
            if (isPlaid) {
                val gridColor = Color(0x2EFFFFFF)
                val darkBand = Color(0x380F172A)
                for (i in 1..6) {
                    val x = w * (i / 7f)
                    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 2.dp.toPx())
                    val y = h * (i / 7f)
                    drawLine(darkBand, Offset(0f, y), Offset(w, y), strokeWidth = 4.dp.toPx())
                }
            } else if (isKnit) {
                for (i in 2..8) {
                    val y = h * (i / 10f)
                    drawLine(Color(0x18111315), Offset(0f, y), Offset(w, y), strokeWidth = 1.5.dp.toPx())
                }
            }
        }
        drawPath(shirtPath, color = strokeColor, style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round))
        // Collar and button placket
        val collar = Path().apply {
            moveTo(w * 0.36f, h * 0.12f)
            lineTo(w * 0.50f, h * 0.23f)
            lineTo(w * 0.64f, h * 0.12f)
        }
        drawPath(collar, color = strokeColor, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
        drawLine(
            color = strokeColor,
            start = Offset(w * 0.50f, h * 0.23f),
            end = Offset(w * 0.50f, h * 0.86f),
            strokeWidth = 1.5.dp.toPx(),
        )
    }
}

internal fun availabilityStatusTone(status: AvailabilityStatus): PreLuvStatusTone = when (status) {
    AvailabilityStatus.AVAILABLE -> PreLuvStatusTone.Available
    AvailabilityStatus.RESERVED -> PreLuvStatusTone.Reserved
    AvailabilityStatus.SOLD -> PreLuvStatusTone.Sold
    AvailabilityStatus.DRAFT,
    AvailabilityStatus.ARCHIVED,
    -> PreLuvStatusTone.Closed
}

internal fun formatCmValue(valueCm: Double): String =
    if (valueCm % 1.0 == 0.0) {
        "${valueCm.toInt()} cm"
    } else {
        "$valueCm cm"
    }

internal fun formatCodTimestamp(isoString: String): String {
    return runCatching {
        val instant = Instant.parse(isoString)
        val zoned = instant.atZone(ZoneId.of("Asia/Jakarta"))
        val formatter = DateTimeFormatter.ofPattern("d MMM yyyy, HH.mm 'WIB'", Locale.forLanguageTag("id-ID"))
        zoned.format(formatter)
    }.getOrElse { isoString }
}

