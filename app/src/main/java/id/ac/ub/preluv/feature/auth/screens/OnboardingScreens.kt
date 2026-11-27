package id.ac.ub.preluv.feature.auth.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvSquircleMark
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography
import kotlinx.coroutines.launch

/**
 * Page 03 Row 1: ONB-1 Temukan Gaya, ONB-2 Ukur Asli, ONB-3 Tawar & COD.
 */
@Composable
fun OnboardingPagerScreen(
    currentPage: Int,
    onPageChanged: (Int) -> Unit,
    onSkipToExplore: () -> Unit,
    onStartAuthGateway: () -> Unit,
    onDirectLogin: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = currentPage.coerceIn(0, 2), pageCount = { 3 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        when (page) {
            0 -> OnbStepOneScreen(
                onSkip = onSkipToExplore,
                onNext = {
                    scope.launch { pagerState.animateScrollToPage(1) }
                },
            )
            1 -> OnbStepTwoScreen(
                onSkip = onSkipToExplore,
                onNext = {
                    scope.launch { pagerState.animateScrollToPage(2) }
                },
            )
            else -> OnbStepThreeScreen(
                onStartNow = onStartAuthGateway,
                onAlreadyHaveAccount = onDirectLogin,
            )
        }
    }
}

@Composable
private fun OnbStepOneScreen(
    onSkip: () -> Unit,
    onNext: () -> Unit,
) {
    val colors = PreLuvColors.current
    val stageBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF07271D), Color(0xFF0E6B50)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF0E6B50), Color(0xFF169B74)))
    }

    OnboardingArchedScaffold(
        stageBrush = stageBrush,
        stepLabel = "Langkah 01",
        headline = "Temukan Gaya Kampusmu",
        subtitle = "Pakaian preloved pilihan mahasiswa Malang dalam kondisi terkurasi.",
        activeDot = 0,
        topBar = {
            OnboardingTopBar(
                brandColor = Color.White,
                showSkip = true,
                skipBg = Color(0x24FFFFFF),
                skipBorder = Color(0x44FFFFFF),
                skipFg = Color.White,
                onSkip = onSkip,
            )
        },
        stageContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .clip(CircleShape)
                        .background(Color(0x18FFFFFF)),
                )
                // Left tilted corduroy card
                CollageGarmentCard(
                    modifier = Modifier
                        .offset(x = (-82).dp, y = 12.dp)
                        .rotate(-8f)
                        .size(width = 126.dp, height = 170.dp),
                    stageColor = Color(0xFFF3E8D8),
                    accentColor = Color(0xFF8C5A3C),
                    fabricColor = Color(0xFFA47148),
                    collarColor = Color(0xFF6B3E26),
                )
                // Right tilted cardigan card
                CollageGarmentCard(
                    modifier = Modifier
                        .offset(x = 82.dp, y = 12.dp)
                        .rotate(8f)
                        .size(width = 126.dp, height = 170.dp),
                    stageColor = Color(0xFFF2EFE9),
                    accentColor = Color(0xFF9E8A6E),
                    fabricColor = Color(0xFFD6C7B2),
                    collarColor = Color(0xFF8C775C),
                )
                // Center hero flanel card
                Box(
                    modifier = Modifier
                        .size(width = 160.dp, height = 218.dp),
                ) {
                    CollageGarmentCard(
                        modifier = Modifier.fillMaxSize(),
                        stageColor = Color(0xFFE7F2EE),
                        accentColor = Color(0xFF0E6B50),
                        fabricColor = Color(0xFF3E7CB1),
                        collarColor = Color(0xFF1D3557),
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        shape = RoundedCornerShape(PreLuvRadius.Pill),
                        color = Color(0xDD111315),
                    ) {
                        Text(
                            text = "Rp45.000",
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        },
        bottomActions = {
            OnboardingArrowNextButton(onClick = onNext)
        },
    )
}

@Composable
private fun OnbStepTwoScreen(
    onSkip: () -> Unit,
    onNext: () -> Unit,
) {
    val colors = PreLuvColors.current
    val stageBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0B2D22), Color(0xFF144838)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFBEEAD9), Color(0xFFEAF8F2)))
    }

    OnboardingArchedScaffold(
        stageBrush = stageBrush,
        stepLabel = "Langkah 02",
        headline = "Ukuran Asli, Tanpa Tebak",
        subtitle = "Cek ukuran sentimeter datar dan foto sudut cacat sebelum menawar.",
        activeDot = 1,
        topBar = {
            OnboardingTopBar(
                brandColor = colors.textPrimary,
                showSkip = true,
                skipBg = colors.surface,
                skipBorder = colors.borderSubtle,
                skipFg = colors.textPrimary,
                onSkip = onSkip,
            )
        },
        stageContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp),
                contentAlignment = Alignment.Center,
            ) {
                CollageGarmentCard(
                    modifier = Modifier
                        .rotate(-3f)
                        .size(width = 186.dp, height = 224.dp),
                    stageColor = Color(0xFFE7F2EE),
                    accentColor = Color(0xFF0E6B50),
                    fabricColor = Color(0xFF2D6A4F),
                    collarColor = Color(0xFF1B4332),
                )

                // Floating chip: Lebar Dada 52 cm
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 8.dp, y = 32.dp)
                        .rotate(-6f),
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = colors.actionPrimary,
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Straighten,
                            contentDescription = null,
                            tint = colors.actionPrimaryFg,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Lebar Dada 52 cm",
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.actionPrimaryFg,
                        )
                    }
                }

                // Floating chip: Panjang 69 cm
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .rotate(5f),
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = "Panjang 69 cm",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }

                // Floating chip: Info Cacat Terbuka
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 12.dp, y = (-20).dp)
                        .rotate(3f),
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = colors.statusReservedBg,
                    shadowElevation = 4.dp,
                ) {
                    Text(
                        text = "Info Cacat Terbuka",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                        color = colors.statusReservedFg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        },
        bottomActions = {
            OnboardingArrowNextButton(onClick = onNext)
        },
    )
}

@Composable
private fun OnbStepThreeScreen(
    onStartNow: () -> Unit,
    onAlreadyHaveAccount: () -> Unit,
) {
    val colors = PreLuvColors.current
    val stageBrush = Brush.verticalGradient(listOf(Color(0xFF09110E), Color(0xFF103D2F)))

    OnboardingArchedScaffold(
        stageBrush = stageBrush,
        stepLabel = "Langkah 03",
        headline = "Tawar & COD Dekat Kampus",
        subtitle = "Ajukan harga lewat chat lalu cek fisik langsung di gerbang kampus.",
        activeDot = 2,
        topBar = {
            OnboardingTopBar(
                brandColor = Color.White,
                showSkip = false,
                skipBg = Color.Transparent,
                skipBorder = Color.Transparent,
                skipFg = Color.White,
                onSkip = {},
            )
        },
        stageContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(258.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DealStackPreviewCard(
                    modifier = Modifier.rotate(-3f),
                    brush = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFFCD34D))),
                    avatarLabel = "B",
                    avatarBg = Color(0xFF78350F),
                    subtitle = "Bella",
                    subtitleColor = Color(0xFF451A03),
                    title = "Tawar Rp40.000",
                    titleColor = Color(0xFF111315),
                    pillText = "Ajukan",
                    pillBg = Color(0xFF111315),
                    pillFg = Color.White,
                )
                DealStackPreviewCard(
                    modifier = Modifier.rotate(2.5f),
                    brush = Brush.horizontalGradient(listOf(Color(0xFFECEFF3), Color(0xFFFFFFFF))),
                    avatarLabel = "R",
                    avatarBg = Color(0xFF0E6B50),
                    subtitle = "Rizqi",
                    subtitleColor = Color(0xFF5B6470),
                    title = "COD Gerbang UB",
                    titleColor = Color(0xFF111315),
                    pillText = "Diterima",
                    pillBg = Color(0xFFE6F4EF),
                    pillFg = Color(0xFF0B5842),
                )
                DealStackPreviewCard(
                    modifier = Modifier.rotate(-1.8f),
                    brush = Brush.horizontalGradient(listOf(Color(0xFF0E6B50), Color(0xFF16A377))),
                    avatarLabel = null,
                    avatarBg = Color(0x26FFFFFF),
                    subtitle = "Aman di area kampus",
                    subtitleColor = Color(0xFFD1FAE5),
                    title = "Cek Fisik Langsung",
                    titleColor = Color.White,
                    pillText = "Deal",
                    pillBg = Color.White,
                    pillFg = Color(0xFF0B5842),
                )
            }
        },
        bottomActions = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PreLuvButton(
                    text = "Mulai Sekarang",
                    onClick = onStartNow,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                )
                AuthClickableTextLink(
                    text = "Sudah punya akun? Masuk",
                    onClick = onAlreadyHaveAccount,
                    color = colors.actionPrimary,
                )
            }
        },
    )
}

@Composable
private fun OnboardingArchedScaffold(
    stageBrush: Brush,
    stepLabel: String,
    headline: String,
    subtitle: String,
    activeDot: Int,
    topBar: @Composable () -> Unit,
    stageContent: @Composable () -> Unit,
    bottomActions: @Composable () -> Unit,
) {
    val colors = PreLuvColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(stageBrush),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(bottom = 44.dp),
            ) {
                topBar()
                Spacer(modifier = Modifier.height(8.dp))
                stageContent()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-28).dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                color = colors.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, top = 46.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(PreLuvRadius.Pill),
                        color = colors.actionSelected,
                    ) {
                        Text(
                            text = stepLabel,
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.actionSelectedFg,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }

                    Text(
                        text = headline,
                        style = PreLuvTypography.Display.copy(fontSize = 27.sp, lineHeight = 33.sp),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = subtitle,
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(3) { idx ->
                            val isSelected = idx == activeDot
                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 24.dp else 8.dp)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(PreLuvRadius.Pill))
                                    .background(
                                        if (isSelected) colors.actionPrimary
                                        else colors.borderControl.copy(alpha = 0.45f),
                                    ),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    bottomActions()
                }
            }

            PreLuvSquircleMark(
                size = 64.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-32).dp),
            )
        }
    }
}

@Composable
private fun OnboardingTopBar(
    brandColor: Color,
    showSkip: Boolean,
    skipBg: Color,
    skipBorder: Color,
    skipFg: Color,
    onSkip: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm)
            .height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.width(72.dp))
        Text(
            text = "PreLuv",
            style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
            color = brandColor,
        )
        if (showSkip) {
            Surface(
                onClick = onSkip,
                modifier = Modifier.defaultMinSize(minWidth = 64.dp, minHeight = 36.dp),
                shape = RoundedCornerShape(PreLuvRadius.Pill),
                color = skipBg,
                border = BorderStroke(1.dp, skipBorder),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Lewati",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                        color = skipFg,
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.width(72.dp))
        }
    }
}

@Composable
private fun OnboardingArrowNextButton(onClick: () -> Unit) {
    val colors = PreLuvColors.current
    Surface(
        onClick = onClick,
        modifier = Modifier.size(width = 68.dp, height = 52.dp),
        shape = RoundedCornerShape(18.dp),
        color = colors.actionPrimary,
        shadowElevation = 6.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = "Lanjut",
                tint = colors.actionPrimaryFg,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun CollageGarmentCard(
    modifier: Modifier = Modifier,
    stageColor: Color,
    accentColor: Color,
    fabricColor: Color,
    collarColor: Color,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Color.White),
        shadowElevation = 10.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(stageColor),
            contentAlignment = Alignment.Center,
        ) {
            GarmentIllustrationCanvas(
                accentColor = accentColor,
                fabricColor = fabricColor,
                collarColor = collarColor,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}

@Composable
private fun DealStackPreviewCard(
    modifier: Modifier = Modifier,
    brush: Brush,
    avatarLabel: String?,
    avatarBg: Color,
    subtitle: String,
    subtitleColor: Color,
    title: String,
    titleColor: Color,
    pillText: String,
    pillBg: Color,
    pillFg: Color,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center,
            ) {
                if (avatarLabel != null) {
                    Text(
                        text = avatarLabel,
                        style = PreLuvTypography.Control,
                        color = Color.White,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Handshake,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subtitle,
                    style = PreLuvTypography.Caption,
                    color = subtitleColor,
                )
                Text(
                    text = title,
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = titleColor,
                )
            }
            Surface(
                shape = RoundedCornerShape(PreLuvRadius.Pill),
                color = pillBg,
            ) {
                Text(
                    text = pillText,
                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                    color = pillFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
    }
}
