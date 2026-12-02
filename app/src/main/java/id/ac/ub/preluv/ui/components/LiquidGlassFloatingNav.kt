package id.ac.ub.preluv.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.core.i18n.LocalPreLuvStrings
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

enum class PreLuvNavTab(
    val label: String,
    val icon: ImageVector,
) {
    Jelajah("Jelajah", PreLuvHairlineIcons.Compass),
    Pesan("Pesan", PreLuvHairlineIcons.Message),
    Jual("Jual", PreLuvHairlineIcons.PlusCircle),
    Akun("Akun", PreLuvHairlineIcons.User),
    Admin("Admin", PreLuvHairlineIcons.Shield),
}

private fun PreLuvNavTab.localizedLabel(strings: PreLuvStrings): String = when (this) {
    PreLuvNavTab.Jelajah -> strings.navExplore
    PreLuvNavTab.Pesan -> strings.navMessages
    PreLuvNavTab.Jual -> strings.navSell
    PreLuvNavTab.Akun -> strings.navAccount
    PreLuvNavTab.Admin -> strings.navAdmin
}

/**
 * Fluid translucent liquid glass floating bottom navigation island inspired by Pic 11.
 * Features a layered frosted capsule, specular hairline rim gradient, live refraction bloom,
 * and a spring-physics frosted lens bubble that tracks pointer drag and hover before snapping.
 */
@Composable
fun LiquidGlassFloatingNav(
    activeTab: PreLuvNavTab,
    onTabSelected: (PreLuvNavTab) -> Unit,
    modifier: Modifier = Modifier,
    showAdminTab: Boolean = false,
) {
    val colors = PreLuvColors.current
    val strings = LocalPreLuvStrings.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val tabs = remember(showAdminTab) {
        buildList {
            add(PreLuvNavTab.Jelajah)
            add(PreLuvNavTab.Pesan)
            add(PreLuvNavTab.Jual)
            add(PreLuvNavTab.Akun)
            if (showAdminTab) add(PreLuvNavTab.Admin)
        }
    }

    val activeIndex = tabs.indexOf(activeTab).coerceAtLeast(0)
    val lensPosition = remember { Animatable(activeIndex.toFloat()) }

    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var hoveredIndex by remember { mutableIntStateOf(-1) }
    var lastHapticSlot by remember { mutableIntStateOf(activeIndex) }

    LaunchedEffect(activeIndex, isDragging) {
        if (!isDragging) {
            lensPosition.animateTo(
                targetValue = activeIndex.toFloat(),
                animationSpec = spring(
                    dampingRatio = 0.74f,
                    stiffness = 440f,
                ),
            )
            lastHapticSlot = activeIndex
        }
    }

    val lensSwell by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.055f
            isPressed -> 1.025f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = 520f,
        ),
        label = "liquidLensSwell",
    )

    val capsuleShape = RoundedCornerShape(34.dp)
    val isDark = colors.isDark

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 20.dp else 14.dp,
                shape = capsuleShape,
                ambientColor = if (isDark) Color(0x66000000) else Color(0x2A0F172A),
                spotColor = if (isDark) Color(0x7A000000) else Color(0x300F172A),
            )
            .clip(capsuleShape)
            .onSizeChanged { containerWidthPx = it.width.toFloat() }
            .pointerInput(tabs) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Move && !isPressed && containerWidthPx > 0f) {
                            val x = event.changes.firstOrNull()?.position?.x ?: continue
                            val inset = 6.dp.toPx()
                            val innerWidth = (containerWidthPx - inset * 2f).coerceAtLeast(1f)
                            val slotWidth = innerWidth / tabs.size
                            val idx = ((x - inset) / slotWidth).toInt().coerceIn(0, tabs.lastIndex)
                            hoveredIndex = idx
                        } else if (event.type == PointerEventType.Exit) {
                            hoveredIndex = -1
                        }
                    }
                }
            }
            .pointerInput(tabs, activeTab) {
                val dragSlopPx = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downX = down.position.x
                    val insetPx = 6.dp.toPx()
                    val innerWidth = (containerWidthPx - insetPx * 2f).coerceAtLeast(1f)
                    val slotWidth = innerWidth / tabs.size
                    val downSlot = ((downX - insetPx) / slotWidth).toInt().coerceIn(0, tabs.lastIndex)

                    isPressed = true
                    var dragging = false
                    var latestX = downX

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                        if (change == null || !change.pressed) {
                            break
                        }
                        latestX = change.position.x
                        if (!dragging && abs(latestX - downX) > dragSlopPx * 0.45f) {
                            dragging = true
                            isDragging = true
                        }
                        if (dragging && slotWidth > 0f) {
                            change.consume()
                            val rawFraction = ((latestX - insetPx) / slotWidth) - 0.5f
                            val clampedFraction = rawFraction.coerceIn(0f, tabs.lastIndex.toFloat())
                            scope.launch {
                                lensPosition.snapTo(clampedFraction)
                            }
                            val nearestSlot = clampedFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                            if (nearestSlot != lastHapticSlot) {
                                lastHapticSlot = nearestSlot
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }
                    }

                    val targetIndex = if (dragging && slotWidth > 0f) {
                        (((latestX - insetPx) / slotWidth) - 0.5f)
                            .roundToInt()
                            .coerceIn(0, tabs.lastIndex)
                    } else {
                        downSlot
                    }

                    isDragging = false
                    isPressed = false

                    scope.launch {
                        lensPosition.animateTo(
                            targetValue = targetIndex.toFloat(),
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = 460f,
                            ),
                        )
                    }

                    onTabSelected(tabs[targetIndex])
                }
            }
            .drawBehind {
                val cornerPx = size.height / 2f
                val cornerRadius = CornerRadius(cornerPx, cornerPx)

                // 1. Layered frosted glass capsule base
                val baseFill = if (isDark) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xDE262D38),
                            Color(0xD4171C23),
                            Color(0xDE10141A),
                        ),
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xEBFFFFFF),
                            Color(0xD9F2F5F9),
                            Color(0xE0E8EEF5),
                        ),
                    )
                }
                drawRoundRect(brush = baseFill, cornerRadius = cornerRadius)

                // 2. Top internal specular frost sheen
                val topSheen = if (isDark) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x2BFFFFFF),
                            Color(0x0BFFFFFF),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.52f,
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x88FFFFFF),
                            Color(0x26FFFFFF),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.5f,
                    )
                }
                drawRoundRect(brush = topSheen, cornerRadius = cornerRadius)

                // 3. Sliding frosted lens geometry
                val horizontalInset = 6.dp.toPx()
                val verticalInset = 5.dp.toPx()
                val innerWidth = (size.width - horizontalInset * 2f).coerceAtLeast(1f)
                val slotWidth = innerWidth / tabs.size
                val lensWidth = (slotWidth * (0.94f + (lensSwell - 1f) * 1.15f))
                    .coerceAtMost(innerWidth)
                val lensHeight = (size.height - verticalInset * 2f) * (1f + (lensSwell - 1f) * 0.45f)
                val lensCenterX = horizontalInset + (lensPosition.value + 0.5f) * slotWidth
                val lensLeft = (lensCenterX - lensWidth / 2f)
                    .coerceIn(horizontalInset * 0.65f, size.width - horizontalInset * 0.65f - lensWidth)
                val lensTop = (size.height - lensHeight) / 2f
                val lensCorner = CornerRadius(lensHeight / 2f, lensHeight / 2f)

                // 4. Subtle light refraction bloom underneath the active lens
                val bloomRadius = slotWidth * 0.92f
                val bloomColors = if (isDark) {
                    listOf(
                        colors.actionPrimary.copy(alpha = if (isDragging) 0.42f else 0.30f),
                        Color(0x24DCE8FF),
                        Color.Transparent,
                    )
                } else {
                    listOf(
                        colors.actionPrimary.copy(alpha = if (isDragging) 0.24f else 0.16f),
                        Color(0x2EFFFFFF),
                        Color.Transparent,
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = bloomColors,
                        center = Offset(lensCenterX, size.height * 0.54f),
                        radius = bloomRadius,
                    ),
                    radius = bloomRadius,
                    center = Offset(lensCenterX, size.height * 0.54f),
                )

                // Optional subtle hover glow for pointer/desktop preview
                if (hoveredIndex in tabs.indices && !isDragging) {
                    val hoverCenterX = horizontalInset + (hoveredIndex + 0.5f) * slotWidth
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (isDark) Color(0x1CFFFFFF) else Color(0x18111315),
                                Color.Transparent,
                            ),
                            center = Offset(hoverCenterX, size.height * 0.5f),
                            radius = slotWidth * 0.65f,
                        ),
                        radius = slotWidth * 0.65f,
                        center = Offset(hoverCenterX, size.height * 0.5f),
                    )
                }

                // 5. Frosted translucent lens bubble fill
                val lensFill = if (isDark) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(if (isDragging) 0x5EFFFFFF else 0x4AFFFFFF),
                            Color(if (isDragging) 0x2EFFFFFF else 0x22FFFFFF),
                            Color(0x18D8E6F2),
                        ),
                        startY = lensTop,
                        endY = lensTop + lensHeight,
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFAFFFFFF),
                            Color(0xD8F8FAFC),
                            Color(0xC4EBF2F0),
                        ),
                        startY = lensTop,
                        endY = lensTop + lensHeight,
                    )
                }
                drawRoundRect(
                    brush = lensFill,
                    topLeft = Offset(lensLeft, lensTop),
                    size = Size(lensWidth, lensHeight),
                    cornerRadius = lensCorner,
                )

                // 6. Specular rim around the sliding lens droplet
                val lensRim = if (isDark) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0x9EFFFFFF),
                            Color(0x28FFFFFF),
                            Color(0x70FFFFFF),
                        ),
                        start = Offset(lensLeft, lensTop),
                        end = Offset(lensLeft + lensWidth, lensTop + lensHeight),
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
                            Color(0x220E6B50),
                            Color(0xE0FFFFFF),
                        ),
                        start = Offset(lensLeft, lensTop),
                        end = Offset(lensLeft + lensWidth, lensTop + lensHeight),
                    )
                }
                drawRoundRect(
                    brush = lensRim,
                    topLeft = Offset(lensLeft, lensTop),
                    size = Size(lensWidth, lensHeight),
                    cornerRadius = lensCorner,
                    style = Stroke(width = 1.dp.toPx()),
                )

                // 7. Outer capsule crisp specular hairline rim gradient (top-left & bottom-right catchlight)
                val outerRim = if (isDark) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0x8CFFFFFF),
                            Color(0x24FFFFFF),
                            Color(0x1CFFFFFF),
                            Color(0x6EFFFFFF),
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height),
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFAFFFFFF),
                            Color(0x26111315),
                            Color(0x1F111315),
                            Color(0xE6FFFFFF),
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height),
                    )
                }
                val strokeHalf = 0.6.dp.toPx()
                drawRoundRect(
                    brush = outerRim,
                    topLeft = Offset(strokeHalf, strokeHalf),
                    size = Size(size.width - strokeHalf * 2f, size.height - strokeHalf * 2f),
                    cornerRadius = CornerRadius(cornerPx - strokeHalf, cornerPx - strokeHalf),
                    style = Stroke(width = 1.15.dp.toPx()),
                )
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val tabLabel = tab.localizedLabel(strings)
                val proximity = (1f - abs(index.toFloat() - lensPosition.value)).coerceIn(0f, 1f)
                val isSelected = tab == activeTab

                val activeColor = if (isDark) Color(0xFFF8FAFC) else colors.actionSelectedFg
                val inactiveColor = if (isDark) Color(0xB3CBD5E1) else colors.textSecondary
                val fgColor = lerp(inactiveColor, activeColor, proximity)
                val iconScale = 1f + 0.08f * proximity

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .semantics {
                            role = Role.Tab
                            selected = isSelected
                            contentDescription = tabLabel
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier
                            .size(21.dp)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            },
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tabLabel,
                        style = PreLuvTypography.Caption.copy(
                            fontSize = 11.sp,
                            fontWeight = if (proximity > 0.55f) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = fgColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Circular Liquid Glass icon button with specular hairline rim for header actions.
 */
@Composable
fun GlassCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconTint: Color? = null,
) {
    val colors = PreLuvColors.current
    val rimBrush = if (colors.isDark) {
        Brush.linearGradient(
            listOf(Color(0x88FFFFFF), Color(0x22FFFFFF), Color(0x66FFFFFF)),
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFAFFFFFF), Color(0x26111315), Color(0xE0FFFFFF)),
        )
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        shape = CircleShape,
        color = colors.glassSurface,
        border = BorderStroke(1.1.dp, rimBrush),
        shadowElevation = if (colors.isDark) 8.dp else 5.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint ?: colors.textPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
