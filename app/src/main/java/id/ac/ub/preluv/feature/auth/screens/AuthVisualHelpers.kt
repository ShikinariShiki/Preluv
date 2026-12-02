package id.ac.ub.preluv.feature.auth.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Expressive textured emerald-porcelain header replicating Pic 1's warm editorial composition
 * adapted to PreLuv V3 Light and Dark tokens.
 */
@Composable
internal fun ExpressiveEmeraldHeader(
    title: String,
    onBackClick: (() -> Unit)? = null,
    trailingActionLabel: String? = null,
    onTrailingActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current

    val baseGradient = if (colors.isDark) {
        listOf(Color(0xFF07231A), Color(0xFF0D4A37))
    } else {
        listOf(Color(0xFF0C5F47), Color(0xFF148564))
    }
    val warmSandBlob = if (colors.isDark) Color(0x55C4A25E) else Color(0xB8E0C07C)
    val freshJadeBlob = if (colors.isDark) Color(0x5E16A377) else Color(0xCC35C28E)
    val grainColor = if (colors.isDark) Color(0x16FFFFFF) else Color(0x1EFFFFFF)
    val grainShadow = Color(0x1206140F)

    // Precompute deterministic grain coordinates once so Canvas drawing stays allocation-free.
    val grainPoints = remember {
        var seed = 0x5F3759DF
        List(160) {
            seed = seed * 1664525 + 1013904223
            val x = ((seed ushr 16) and 0x7FFF) / 32767f
            seed = seed * 1664525 + 1013904223
            val y = ((seed ushr 16) and 0x7FFF) / 32767f
            seed = seed * 1664525 + 1013904223
            val light = (seed and 1) == 0
            Triple(x, y, light)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(214.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(brush = Brush.verticalGradient(baseGradient))

            // Left warm sand organic arc matching Pic 1's left accent sweep
            drawOval(
                color = warmSandBlob,
                topLeft = Offset(-w * 0.24f, h * 0.28f),
                size = Size(w * 0.54f, h * 0.98f),
            )

            // Right alpine jade organic arc matching Pic 1's right green sweep
            drawOval(
                color = freshJadeBlob,
                topLeft = Offset(w * 0.64f, h * 0.44f),
                size = Size(w * 0.56f, h * 0.88f),
            )

            // Fine tactile paper grain stipple
            val dotRadius = 0.85.dp.toPx()
            for ((nx, ny, isLight) in grainPoints) {
                drawCircle(
                    color = if (isLight) grainColor else grainShadow,
                    radius = dotRadius,
                    center = Offset(nx * w, ny * h),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBackClick != null) {
                    Surface(
                        onClick = onBackClick,
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = Color(0x28FFFFFF),
                        border = BorderStroke(1.dp, Color(0x42FFFFFF)),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = PreLuvHairlineIcons.ArrowLeft,
                                contentDescription = strings.back,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.size(40.dp))
                }

                if (!trailingActionLabel.isNullOrBlank() && onTrailingActionClick != null) {
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTrailingActionClick)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = trailingActionLabel,
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(40.dp))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = title,
                style = PreLuvTypography.Display.copy(
                    fontSize = 31.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.weight(0.6f))
        }
    }
}

/**
 * Soft filled input field modeled on Pic 1 with true placeholder behavior, dark/light contrast,
 * paired corner geometry, and native Android Autofill registration.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun Pic1SoftInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    autofillTypes: List<AutofillType> = emptyList(),
) {
    val colors = PreLuvColors.current
    var isFocused by remember { mutableStateOf(false) }

    val autofill = LocalAutofill.current
    val autofillTree = LocalAutofillTree.current
    val autofillNode = remember(autofillTypes) {
        if (autofillTypes.isNotEmpty()) {
            AutofillNode(
                autofillTypes = autofillTypes,
                onFill = onValueChange,
            )
        } else {
            null
        }
    }

    if (autofillNode != null) {
        DisposableEffect(autofillNode) {
            autofillTree += autofillNode
            onDispose {}
        }
    }

    val containerBg = if (colors.isDark) colors.stage else Color(0xFFF2F4F7)
    val borderColor = when {
        isError -> colors.statusErrorFg
        isFocused -> colors.actionPrimary
        colors.isDark -> colors.borderSubtle
        else -> Color.Transparent
    }
    val borderWidth = if (isError || isFocused) 1.35.dp else 1.dp

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(containerBg)
            .border(borderWidth, borderColor, shape)
            .onGloballyPositioned { coordinates ->
                autofillNode?.boundingBox = coordinates.boundsInWindow()
            }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = PreLuvTypography.Body.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Normal,
            ),
            cursorBrush = SolidColor(colors.actionPrimary),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = placeholder }
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                    if (autofillNode != null) {
                        if (focusState.isFocused) {
                            autofill?.requestAutofillForNode(autofillNode)
                        } else {
                            autofill?.cancelAutofillForNode(autofillNode)
                        }
                    }
                },
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = PreLuvTypography.Body,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

/**
 * Pic 1 split password input with an adjacent square-ish eye toggle box and zero custom password pills,
 * allowing Android/Google Autofill to suggest strong passwords natively.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun Pic1PasswordFieldWithEye(
    password: String,
    onPasswordChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean = false,
    imeAction: ImeAction = ImeAction.Done,
    onDone: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    var isVisible by remember { mutableStateOf(false) }

    val inputShape = RoundedCornerShape(
        topStart = 14.dp,
        bottomStart = 14.dp,
        topEnd = 4.dp,
        bottomEnd = 4.dp,
    )
    val eyeShape = RoundedCornerShape(
        topStart = 4.dp,
        bottomStart = 4.dp,
        topEnd = 14.dp,
        bottomEnd = 14.dp,
    )
    val eyeBg = if (colors.isDark) colors.stage else Color(0xFFF2F4F7)
    val eyeBorder = if (colors.isDark) BorderStroke(1.dp, colors.borderSubtle) else null

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Pic1SoftInputField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = placeholder,
            shape = inputShape,
            isError = isError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
            autofillTypes = listOf(AutofillType.Password),
            modifier = Modifier.weight(1f),
        )

        Surface(
            onClick = { isVisible = !isVisible },
            modifier = Modifier.size(width = 56.dp, height = 54.dp),
            shape = eyeShape,
            color = eyeBg,
            border = eyeBorder,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isVisible) PreLuvHairlineIcons.EyeOff else PreLuvHairlineIcons.Eye,
                    contentDescription = if (isVisible) strings.hidePassword else strings.showPassword,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * Full-width Sign in with Google button modeled on Pic 1.
 */
@Composable
internal fun Pic1GoogleButton(
    text: String,
    onClick: () -> Unit,
    loading: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val fill = if (colors.isDark) colors.stage else colors.surface
    val border = if (colors.isDark) colors.borderControl.copy(alpha = 0.55f) else colors.borderControl.copy(alpha = 0.35f)

    Surface(
        onClick = { if (!loading) onClick() },
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp),
        shape = RoundedCornerShape(28.dp),
        color = fill,
        border = BorderStroke(1.dp, border),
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
                    color = colors.actionPrimary,
                )
            } else {
                GoogleGVectorMark(modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun AuthOrDivider(
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = colors.borderSubtle,
        )
        Text(
            text = label,
            style = PreLuvTypography.Caption,
            color = colors.textSecondary,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = colors.borderSubtle,
        )
    }
}

@Composable
internal fun AuthTopHeader(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm)
            .height(52.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBackClick,
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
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
            style = PreLuvTypography.SectionTitle,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.size(44.dp))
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
        val collar = Path().apply {
            moveTo(w * 0.35f, h * 0.16f)
            lineTo(w * 0.50f, h * 0.27f)
            lineTo(w * 0.65f, h * 0.16f)
        }
        drawPath(
            collar,
            collarColor,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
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

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.24f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isError) PreLuvHairlineIcons.Close else PreLuvHairlineIcons.Check,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp),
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
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
