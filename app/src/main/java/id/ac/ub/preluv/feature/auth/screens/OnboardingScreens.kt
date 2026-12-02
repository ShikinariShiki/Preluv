package id.ac.ub.preluv.feature.auth.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.feature.auth.AuthUiState
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.components.PreLuvSquircleMark
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography
import kotlinx.coroutines.launch

/**
 * 3-step Onboarding pager with manual swipe disabled (arrow-only fluid spring transitions).
 * Step 3 directly presents the Pic 1 Create Account screen without an intermediate Mulai/Masuk gateway.
 */
@Composable
fun OnboardingPagerScreen(
    uiState: AuthUiState,
    onPageChanged: (Int) -> Unit,
    onSkipToExplore: () -> Unit,
    onContinueWithGoogle: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitSignUp: () -> Unit,
    onDirectLogin: () -> Unit,
    onNavigateToRecovery: () -> Unit,
) {
    val pagerState = rememberPagerState(
        initialPage = uiState.onboardingPage.coerceIn(0, 2),
        pageCount = { 3 },
    )
    val scope = rememberCoroutineScope()

    val slideSpring = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = 280f,
    )

    fun animateToStep(target: Int) {
        scope.launch {
            pagerState.animateScrollToPage(
                page = target.coerceIn(0, 2),
                animationSpec = slideSpring,
            )
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    HorizontalPager(
        state = pagerState,
        userScrollEnabled = false,
        modifier = Modifier.fillMaxSize(),
    ) { page ->
        when (page) {
            0 -> OnbStepOneScreen(
                onSkip = onSkipToExplore,
                onNext = { animateToStep(1) },
            )
            1 -> OnbStepTwoScreen(
                onSkip = onSkipToExplore,
                onBack = { animateToStep(0) },
                onNext = { animateToStep(2) },
            )
            else -> AuthCreateAccountScreen(
                uiState = uiState,
                onBackClick = { animateToStep(1) },
                onSkipClick = onSkipToExplore,
                onContinueWithGoogle = onContinueWithGoogle,
                onFirstNameChange = onFirstNameChange,
                onLastNameChange = onLastNameChange,
                onEmailChange = onEmailChange,
                onPasswordChange = onPasswordChange,
                onSubmitSignUp = onSubmitSignUp,
                onNavigateToLogin = onDirectLogin,
                onNavigateToRecovery = onNavigateToRecovery,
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
    val strings = PreLuvStrings.current
    val stageBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF07241B), Color(0xFF0E5E46)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF0E6B50), Color(0xFF169B74)))
    }

    OnboardingArchedScaffold(
        stageBrush = stageBrush,
        stepCounter = "01 / 03",
        headline = strings.onboardingTitle1,
        subtitle = strings.onboardingBody1,
        activeDot = 0,
        topBar = {
            OnboardingTopBar(
                brandColor = Color.White,
                skipFg = Color.White.copy(alpha = 0.92f),
                onSkip = onSkip,
            )
        },
        stageContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(254.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(226.dp)
                        .clip(CircleShape)
                        .background(Color(0x18FFFFFF)),
                )
                CollageGarmentCard(
                    modifier = Modifier
                        .offset(x = (-82).dp, y = 12.dp)
                        .rotate(-8f)
                        .size(width = 124.dp, height = 166.dp),
                    stageColor = Color(0xFFF3E8D8),
                    accentColor = Color(0xFF8C5A3C),
                    fabricColor = Color(0xFFA47148),
                    collarColor = Color(0xFF6B3E26),
                )
                CollageGarmentCard(
                    modifier = Modifier
                        .offset(x = 82.dp, y = 12.dp)
                        .rotate(8f)
                        .size(width = 124.dp, height = 166.dp),
                    stageColor = Color(0xFFF2EFE9),
                    accentColor = Color(0xFF9E8A6E),
                    fabricColor = Color(0xFFD6C7B2),
                    collarColor = Color(0xFF8C775C),
                )
                Box(
                    modifier = Modifier.size(width = 158.dp, height = 214.dp),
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
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xDD111315),
                    ) {
                        Text(
                            text = "Rp45.000",
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        },
        bottomActions = {
            OnboardingNavigationRow(
                onBack = null,
                onNext = onNext,
            )
        },
    )
}

@Composable
private fun OnbStepTwoScreen(
    onSkip: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEnglish = strings.language == PreLuvLanguage.EN

    val stageBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0B2A20), Color(0xFF144636)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFC8EEDF), Color(0xFFEDF8F3)))
    }

    OnboardingArchedScaffold(
        stageBrush = stageBrush,
        stepCounter = "02 / 03",
        headline = strings.onboardingTitle2,
        subtitle = strings.onboardingBody2,
        activeDot = 1,
        topBar = {
            OnboardingTopBar(
                brandColor = colors.textPrimary,
                skipFg = colors.textSecondary,
                onSkip = onSkip,
            )
        },
        stageContent = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(254.dp),
                contentAlignment = Alignment.Center,
            ) {
                CollageGarmentCard(
                    modifier = Modifier
                        .rotate(-3f)
                        .size(width = 182.dp, height = 220.dp),
                    stageColor = Color(0xFFE7F2EE),
                    accentColor = Color(0xFF0E6B50),
                    fabricColor = Color(0xFF2D6A4F),
                    collarColor = Color(0xFF1B4332),
                )

                // Architectural 6dp measurement specs (zero pill slop)
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 12.dp, y = 30.dp)
                        .rotate(-4f),
                    shape = RoundedCornerShape(6.dp),
                    color = colors.actionPrimary,
                ) {
                    Text(
                        text = if (isEnglish) "Chest 52 cm" else "Lebar Dada 52 cm",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.actionPrimaryFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-10).dp, y = (-6).dp)
                        .rotate(3f),
                    shape = RoundedCornerShape(6.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Text(
                        text = if (isEnglish) "Length 69 cm" else "Panjang 69 cm",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 16.dp, y = (-20).dp)
                        .rotate(2f),
                    shape = RoundedCornerShape(6.dp),
                    color = colors.statusReservedBg,
                    border = BorderStroke(1.dp, colors.statusReservedFg.copy(alpha = 0.25f)),
                ) {
                    Text(
                        text = if (isEnglish) "Honest wear notes" else "Info kondisi jujur",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.statusReservedFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        },
        bottomActions = {
            OnboardingNavigationRow(
                onBack = onBack,
                onNext = onNext,
            )
        },
    )
}

@Composable
private fun OnboardingArchedScaffold(
    stageBrush: Brush,
    stepCounter: String,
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
                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                color = colors.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, top = 46.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stepCounter,
                        style = PreLuvTypography.Caption.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                        ),
                        color = colors.actionPrimary,
                    )

                    Text(
                        text = headline,
                        style = PreLuvTypography.Display.copy(fontSize = 26.sp, lineHeight = 32.sp),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = subtitle,
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(3) { idx ->
                            val isSelected = idx == activeDot
                            val barWidth by animateDpAsState(
                                targetValue = if (isSelected) 24.dp else 7.dp,
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
                                label = "onboarding_dot_$idx",
                            )
                            Box(
                                modifier = Modifier
                                    .width(barWidth)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (isSelected) colors.actionPrimary
                                        else colors.borderControl.copy(alpha = 0.35f),
                                    ),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    bottomActions()
                }
            }

            PreLuvSquircleMark(
                size = 62.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-31).dp),
            )
        }
    }
}

@Composable
private fun OnboardingTopBar(
    brandColor: Color,
    skipFg: Color,
    onSkip: () -> Unit,
) {
    val strings = PreLuvStrings.current
    val skipText = if (strings.language == PreLuvLanguage.EN) "Skip" else "Lewati"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm)
            .height(48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(modifier = Modifier.width(64.dp))
        Text(
            text = "PreLuv",
            style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
            color = brandColor,
        )
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 64.dp, minHeight = 40.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSkip)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                text = skipText,
                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                color = skipFg,
            )
        }
    }
}

@Composable
private fun OnboardingNavigationRow(
    onBack: (() -> Unit)?,
    onNext: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Surface(
                onClick = onBack,
                modifier = Modifier.size(width = 56.dp, height = 52.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.stage,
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
        }

        Surface(
            onClick = onNext,
            modifier = Modifier.size(width = 72.dp, height = 52.dp),
            shape = RoundedCornerShape(16.dp),
            color = colors.actionPrimary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = PreLuvHairlineIcons.ArrowRight,
                    contentDescription = strings.next,
                    tint = colors.actionPrimaryFg,
                    modifier = Modifier.size(21.dp),
                )
            }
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
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(2.dp, Color.White),
        shadowElevation = 6.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .clip(RoundedCornerShape(14.dp))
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
