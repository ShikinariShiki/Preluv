package id.ac.ub.preluv.feature.auth.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

@Composable
internal fun AuthTopHeader(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm)
            .height(56.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBackClick,
            modifier = Modifier.size(PreLuvSpacing.MinTouchTarget),
            shape = CircleShape,
            color = colors.surface,
            border = BorderStroke(1.dp, colors.borderSubtle),
            shadowElevation = 2.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Text(
            text = title,
            style = PreLuvTypography.SectionTitle,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.size(PreLuvSpacing.MinTouchTarget))
    }
}

@Composable
internal fun GoogleAuthPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    brightSurface: Boolean = true,
) {
    val colors = PreLuvColors.current
    val fill = if (brightSurface || !colors.isDark) Color.White else colors.stage
    val borderColor = if (brightSurface && colors.isDark) null else colors.borderControl
    val labelColor = if (brightSurface || !colors.isDark) Color(0xFF111315) else colors.textPrimary

    Surface(
        onClick = { if (!loading) onClick() },
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = fill,
        border = borderColor?.let { BorderStroke(1.25.dp, it) },
        shadowElevation = if (colors.isDark) 0.dp else 3.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = labelColor,
                )
            } else {
                GoogleGVectorMark(modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun DarkEmailPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val container = if (colors.isDark) Color(0xFF23302B) else Color(0xFF111315)
    val border = if (colors.isDark) BorderStroke(1.dp, Color(0x22FFFFFF)) else null

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = container,
        border = border,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Email,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = PreLuvTypography.Control,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GoogleGVectorMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokePx = size.minDimension * 0.16f
        val inset = strokePx / 2f
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 205f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt),
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 50f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt),
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.5f, size.height * 0.5f),
            end = Offset(size.width - inset, size.height * 0.5f),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
internal fun AuthGatewayDoodleBand(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val primaryStroke = if (isDark) Color(0x26FFFFFF) else Color(0x220E6B50)
    val softStroke = if (isDark) Color(0x18FFFFFF) else Color(0x160E6B50)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(144.dp),
    ) {
        val w = size.width
        val h = size.height
        val stroke = 2.6.dp.toPx()
        val soft = 2.1.dp.toPx()

        drawCircle(
            color = primaryStroke,
            radius = 28.dp.toPx(),
            center = Offset(w * 0.16f, h * 0.62f),
            style = Stroke(width = stroke),
        )
        drawCircle(
            color = primaryStroke,
            radius = 18.dp.toPx(),
            center = Offset(w * 0.85f, h * 0.25f),
            style = Stroke(width = soft),
        )
        rotate(degrees = -14f, pivot = Offset(w * 0.48f, h * 0.22f)) {
            drawOval(
                color = softStroke,
                topLeft = Offset(w * 0.43f, h * 0.14f),
                size = Size(32.dp.toPx(), 20.dp.toPx()),
                style = Stroke(width = soft),
            )
        }

        // Cross
        val cx = w * 0.28f
        val cy = h * 0.22f
        val arm = 10.dp.toPx()
        rotate(degrees = 16f, pivot = Offset(cx, cy)) {
            drawLine(primaryStroke, Offset(cx - arm, cy), Offset(cx + arm, cy), stroke, StrokeCap.Round)
            drawLine(primaryStroke, Offset(cx, cy - arm), Offset(cx, cy + arm), stroke, StrokeCap.Round)
        }

        // Zig-zag stitch
        val zig = Path().apply {
            moveTo(w * 0.56f, h * 0.36f)
            lineTo(w * 0.59f, h * 0.22f)
            lineTo(w * 0.62f, h * 0.38f)
            lineTo(w * 0.65f, h * 0.18f)
        }
        drawPath(zig, primaryStroke, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Starburst
        val sx = w * 0.72f
        val sy = h * 0.64f
        val sr = 12.dp.toPx()
        drawLine(primaryStroke, Offset(sx - sr, sy), Offset(sx + sr, sy), soft, StrokeCap.Round)
        drawLine(primaryStroke, Offset(sx, sy - sr), Offset(sx, sy + sr), soft, StrokeCap.Round)
        drawLine(primaryStroke, Offset(sx - sr * 0.7f, sy - sr * 0.7f), Offset(sx + sr * 0.7f, sy + sr * 0.7f), soft, StrokeCap.Round)
        drawLine(primaryStroke, Offset(sx + sr * 0.7f, sy - sr * 0.7f), Offset(sx - sr * 0.7f, sy + sr * 0.7f), soft, StrokeCap.Round)

        // Mini hanger line art
        val hx = w * 0.46f
        val hy = h * 0.68f
        val hanger = Path().apply {
            moveTo(hx, hy - 10.dp.toPx())
            cubicTo(hx - 4.dp.toPx(), hy - 10.dp.toPx(), hx - 4.dp.toPx(), hy - 4.dp.toPx(), hx, hy - 3.dp.toPx())
            lineTo(hx - 14.dp.toPx(), hy + 8.dp.toPx())
            lineTo(hx + 14.dp.toPx(), hy + 8.dp.toPx())
            close()
        }
        drawPath(hanger, softStroke, style = Stroke(soft, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun GarmentIllustrationCanvas(
    accentColor: Color,
    fabricColor: Color,
    collarColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val shirtPath = Path().apply {
            moveTo(w * 0.34f, h * 0.16f)
            lineTo(w * 0.14f, h * 0.28f)
            lineTo(w * 0.08f, h * 0.56f)
            lineTo(w * 0.23f, h * 0.60f)
            lineTo(w * 0.27f, h * 0.42f)
            lineTo(w * 0.27f, h * 0.86f)
            lineTo(w * 0.73f, h * 0.86f)
            lineTo(w * 0.73f, h * 0.42f)
            lineTo(w * 0.77f, h * 0.60f)
            lineTo(w * 0.92f, h * 0.56f)
            lineTo(w * 0.86f, h * 0.28f)
            lineTo(w * 0.66f, h * 0.16f)
            cubicTo(w * 0.58f, h * 0.23f, w * 0.42f, h * 0.23f, w * 0.34f, h * 0.16f)
            close()
        }
        drawPath(path = shirtPath, color = fabricColor)
        drawPath(
            path = shirtPath,
            color = accentColor.copy(alpha = 0.32f),
            style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round),
        )
        // Collar and center placket detail
        val collar = Path().apply {
            moveTo(w * 0.35f, h * 0.16f)
            lineTo(w * 0.50f, h * 0.27f)
            lineTo(w * 0.65f, h * 0.16f)
        }
        drawPath(collar, collarColor, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(
            color = collarColor.copy(alpha = 0.65f),
            start = Offset(w * 0.50f, h * 0.28f),
            end = Offset(w * 0.50f, h * 0.84f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
internal fun AuthFeedbackBanner(
    message: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val bg = if (isError) colors.statusErrorBg else colors.actionSelected
    val fg = if (isError) colors.statusErrorFg else colors.actionSelectedFg
    val icon = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PreLuvRadius.Medium),
        color = bg,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
            )
        }
    }
}

@Composable
internal fun AuthClickableTextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PreLuvColors.current.actionPrimary,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PreLuvSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(PreLuvRadius.Pill))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = PreLuvTypography.Control,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
