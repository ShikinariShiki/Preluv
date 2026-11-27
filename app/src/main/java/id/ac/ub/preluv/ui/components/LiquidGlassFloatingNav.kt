package id.ac.ub.preluv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvTypography

enum class PreLuvNavTab(
    val label: String,
    val icon: ImageVector,
) {
    Jelajah("Jelajah", Icons.Outlined.Explore),
    Pesan("Pesan", Icons.Outlined.ChatBubbleOutline),
    Jual("Jual", Icons.Outlined.AddCircleOutline),
    Akun("Akun", Icons.Outlined.PersonOutline),
    Admin("Admin", Icons.Outlined.Shield),
}

/**
 * iOS 26 style floating frosted glass navigation island matching Page 01 LiquidGlassIslandNav.
 */
@Composable
fun LiquidGlassFloatingNav(
    activeTab: PreLuvNavTab,
    onTabSelected: (PreLuvNavTab) -> Unit,
    modifier: Modifier = Modifier,
    showAdminTab: Boolean = false,
) {
    val colors = PreLuvColors.current
    val tabs = buildList {
        add(PreLuvNavTab.Jelajah)
        add(PreLuvNavTab.Pesan)
        add(PreLuvNavTab.Jual)
        add(PreLuvNavTab.Akun)
        if (showAdminTab) add(PreLuvNavTab.Admin)
    }

    val specularBrush = if (colors.isDark) {
        Brush.verticalGradient(
            listOf(Color(0xB3323C4A), Color(0x9E242C37)),
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xE0FFFFFF), Color(0xCCF3F5F8)),
        )
    }

    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .shadow(
                elevation = if (colors.isDark) 18.dp else 14.dp,
                shape = RoundedCornerShape(34.dp),
                ambientColor = Color(0x280F172A),
                spotColor = Color(0x280F172A),
            ),
        shape = RoundedCornerShape(34.dp),
        color = Color.Transparent,
        border = BorderStroke(1.1.dp, colors.glassBorder),
    ) {
        Row(
            modifier = Modifier
                .background(specularBrush)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val isActive = tab == activeTab
                val activeFill = if (isActive) {
                    if (colors.isDark) colors.actionSelected else colors.actionSelected
                } else {
                    Color.Transparent
                }
                val fgColor = when {
                    isActive && colors.isDark -> colors.actionPrimary
                    isActive -> colors.actionSelectedFg
                    else -> colors.textPrimary
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(PreLuvRadius.Pill))
                        .background(activeFill)
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 4.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = fgColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = tab.label,
                        style = PreLuvTypography.Caption.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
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
 * Circular iOS 26 Liquid Glass icon button (back arrow, favorite heart, header action).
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
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        shape = CircleShape,
        color = colors.glassSurface,
        border = BorderStroke(1.1.dp, colors.glassBorder),
        shadowElevation = if (colors.isDark) 8.dp else 6.dp,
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
