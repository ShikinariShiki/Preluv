package id.ac.ub.preluv.feature.auth.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.feature.auth.AuthUiState
import id.ac.ub.preluv.ui.components.GlassCircleIconButton
import id.ac.ub.preluv.ui.components.PeekingEyesPasswordBar
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvSquircleMark
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.components.PreLuvTextField
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Page 03 Row 1 AUTH-1 Masuk dengan Email.
 */
@Composable
fun AuthLoginScreen(
    uiState: AuthUiState,
    onBackClick: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitSignIn: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onNavigateToSignUp: () -> Unit,
) {
    val colors = PreLuvColors.current
    val heroBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF07271D), Color(0xFF0E6B50)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF0E6B50), Color(0xFF169B74)))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroBrush)
                .statusBarsPadding()
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md)
                .padding(bottom = 36.dp),
        ) {
            GlassCircleIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Kembali",
                onClick = onBackClick,
                size = 48.dp,
                iconTint = Color.White,
                modifier = Modifier.align(Alignment.TopStart),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PreLuvSquircleMark(size = 56.dp)
                Text(
                    text = "PreLuv",
                    style = PreLuvTypography.Price.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp),
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
            color = colors.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Masuk dengan Email",
                        style = PreLuvTypography.ScreenTitle,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Gunakan email kampus yang terdaftar.",
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PreLuvStatusPill(
                        text = "1 Akun Beli & Jual",
                        tone = PreLuvStatusTone.Available,
                    )
                }

                if (!uiState.errorMessage.isNullOrBlank()) {
                    AuthFeedbackBanner(message = uiState.errorMessage, isError = true)
                }

                PreLuvTextField(
                    value = uiState.loginEmail,
                    onValueChange = onEmailChange,
                    label = "Email",
                    placeholder = "bella.ub@student.ac.id",
                    errorText = uiState.loginEmailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                PeekingEyesPasswordBar(
                    password = uiState.loginPassword,
                    onPasswordChange = onPasswordChange,
                    label = "Kata Sandi",
                    showSuggestionPill = false,
                )
                if (!uiState.loginPasswordError.isNullOrBlank()) {
                    Text(
                        text = uiState.loginPasswordError,
                        style = PreLuvTypography.Caption,
                        color = colors.statusErrorFg,
                    )
                }

                PreLuvButton(
                    text = "Masuk",
                    onClick = onSubmitSignIn,
                    variant = PreLuvButtonVariant.Primary,
                    loading = uiState.isSubmitting,
                    fillMaxWidth = true,
                )

                AuthClickableTextLink(
                    text = "Lupa sandi?",
                    onClick = onForgotPasswordClick,
                    color = colors.actionPrimary,
                )

                Spacer(modifier = Modifier.height(4.dp))

                PreLuvButton(
                    text = "Belum punya akun? Daftar",
                    onClick = onNavigateToSignUp,
                    variant = PreLuvButtonVariant.Outline,
                    fillMaxWidth = true,
                )
            }
        }
    }
}

/**
 * Page 03 Row 1 AUTH-1 Daftar dengan Email.
 */
@Composable
fun AuthSignUpScreen(
    uiState: AuthUiState,
    onBackClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitSignUp: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToRecovery: () -> Unit,
) {
    val colors = PreLuvColors.current
    val heroBrush = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color(0xFF07271D), Color(0xFF0E6B50)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF0E6B50), Color(0xFF169B74)))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroBrush)
                .statusBarsPadding()
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md)
                .padding(bottom = 32.dp),
        ) {
            GlassCircleIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Kembali",
                onClick = onBackClick,
                size = 48.dp,
                iconTint = Color.White,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Text(
                text = "PreLuv",
                style = PreLuvTypography.Price.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 4.dp),
            )
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp),
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
            color = colors.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Daftar dengan Email",
                    style = PreLuvTypography.ScreenTitle,
                    color = colors.textPrimary,
                )

                if (!uiState.errorMessage.isNullOrBlank()) {
                    AuthFeedbackBanner(message = uiState.errorMessage, isError = true)
                }

                if (!uiState.signUpConfirmationMessage.isNullOrBlank()) {
                    AuthFeedbackBanner(
                        message = uiState.signUpConfirmationMessage,
                        isError = false,
                    )
                    PreLuvButton(
                        text = "Buka Pemulihan Tautan",
                        onClick = onNavigateToRecovery,
                        variant = PreLuvButtonVariant.Secondary,
                        fillMaxWidth = true,
                    )
                }

                PreLuvTextField(
                    value = uiState.signUpName,
                    onValueChange = onNameChange,
                    label = "Nama Lengkap",
                    placeholder = "Bella Putri",
                    errorText = uiState.signUpNameError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                )

                PreLuvTextField(
                    value = uiState.signUpEmail,
                    onValueChange = onEmailChange,
                    label = "Email Kampus",
                    placeholder = "bella.ub@student.ac.id",
                    errorText = uiState.signUpEmailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions.Default,
                )

                PeekingEyesPasswordBar(
                    password = uiState.signUpPassword,
                    onPasswordChange = onPasswordChange,
                    label = "Kata Sandi",
                    suggestedPassword = "PrLv-84kM-29xA",
                    showSuggestionPill = true,
                )
                if (!uiState.signUpPasswordError.isNullOrBlank()) {
                    Text(
                        text = uiState.signUpPasswordError,
                        style = PreLuvTypography.Caption,
                        color = colors.statusErrorFg,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                PreLuvButton(
                    text = "Buat Akun",
                    onClick = onSubmitSignUp,
                    variant = PreLuvButtonVariant.Primary,
                    loading = uiState.isSubmitting,
                    fillMaxWidth = true,
                )

                AuthClickableTextLink(
                    text = "Sudah punya akun? Masuk",
                    onClick = onNavigateToLogin,
                    color = colors.actionPrimary,
                )
            }
        }
    }
}
