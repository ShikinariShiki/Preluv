package id.ac.ub.preluv.feature.auth.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.feature.auth.AuthUiState
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Pic 1 Create Account screen used directly as Onboarding Step 3 and for direct signup/auth entry.
 * Features expressive emerald-porcelain textured header, elevated card, Google Account Selector CTA,
 * side-by-side First & Last Name inputs, Email, split Password + Eye box, and Policy/Terms copy.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AuthCreateAccountScreen(
    uiState: AuthUiState,
    onBackClick: (() -> Unit)?,
    onSkipClick: (() -> Unit)? = null,
    onContinueWithGoogle: () -> Unit,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitSignUp: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToRecovery: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEnglish = strings.language == PreLuvLanguage.EN

    var activeLegalDialog by remember { mutableStateOf<String?>(null) }

    val headerTitle = if (isEnglish) "Create an\naccount" else "Buat akun\nPreLuv"
    val skipLabel = if (isEnglish) "Skip" else "Lewati"
    val googleLabel = if (isEnglish) "Sign in with Google" else "Masuk dengan Google"
    val orLabel = if (isEnglish) "or" else "atau"
    val firstNamePlaceholder = if (isEnglish) "First Name" else "Nama Depan"
    val lastNamePlaceholder = if (isEnglish) "Last Name" else "Nama Belakang"
    val emailPlaceholder = if (isEnglish) "Email" else "Email"
    val passwordPlaceholder = if (isEnglish) "Password" else "Kata Sandi"
    val ctaLabel = if (isEnglish) "Create account" else "Buat akun"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ExpressiveEmeraldHeader(
            title = headerTitle,
            onBackClick = onBackClick,
            trailingActionLabel = if (onSkipClick != null) skipLabel else null,
            onTrailingActionClick = onSkipClick,
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = colors.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!uiState.errorMessage.isNullOrBlank()) {
                    AuthFeedbackBanner(message = uiState.errorMessage, isError = true)
                }

                if (!uiState.signUpConfirmationMessage.isNullOrBlank()) {
                    AuthFeedbackBanner(
                        message = uiState.signUpConfirmationMessage,
                        isError = false,
                    )
                    PreLuvButton(
                        text = if (isEnglish) "Open Link Recovery" else "Buka Pemulihan Link",
                        onClick = onNavigateToRecovery,
                        variant = PreLuvButtonVariant.Outline,
                        fillMaxWidth = true,
                    )
                }

                Pic1GoogleButton(
                    text = googleLabel,
                    onClick = onContinueWithGoogle,
                    loading = uiState.isGoogleLoading,
                )

                AuthOrDivider(
                    label = orLabel,
                    modifier = Modifier.padding(vertical = 2.dp),
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Pic1SoftInputField(
                            value = uiState.signUpFirstName,
                            onValueChange = onFirstNameChange,
                            placeholder = firstNamePlaceholder,
                            isError = uiState.signUpNameError != null,
                            shape = RoundedCornerShape(
                                topStart = 14.dp,
                                bottomStart = 14.dp,
                                topEnd = 4.dp,
                                bottomEnd = 4.dp,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            autofillTypes = listOf(AutofillType.PersonFirstName),
                            modifier = Modifier.weight(1f),
                        )
                        Pic1SoftInputField(
                            value = uiState.signUpLastName,
                            onValueChange = onLastNameChange,
                            placeholder = lastNamePlaceholder,
                            isError = false,
                            shape = RoundedCornerShape(
                                topStart = 4.dp,
                                bottomStart = 4.dp,
                                topEnd = 14.dp,
                                bottomEnd = 14.dp,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            autofillTypes = listOf(AutofillType.PersonLastName),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (!uiState.signUpNameError.isNullOrBlank()) {
                        Text(
                            text = uiState.signUpNameError,
                            style = PreLuvTypography.Caption,
                            color = colors.statusErrorFg,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }

                    Pic1SoftInputField(
                        value = uiState.signUpEmail,
                        onValueChange = onEmailChange,
                        placeholder = emailPlaceholder,
                        isError = uiState.signUpEmailError != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                        autofillTypes = listOf(AutofillType.EmailAddress),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!uiState.signUpEmailError.isNullOrBlank()) {
                        Text(
                            text = uiState.signUpEmailError,
                            style = PreLuvTypography.Caption,
                            color = colors.statusErrorFg,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }

                    Pic1PasswordFieldWithEye(
                        password = uiState.signUpPassword,
                        onPasswordChange = onPasswordChange,
                        placeholder = passwordPlaceholder,
                        isError = uiState.signUpPasswordError != null,
                        imeAction = ImeAction.Done,
                        onDone = onSubmitSignUp,
                    )
                    if (!uiState.signUpPasswordError.isNullOrBlank()) {
                        Text(
                            text = uiState.signUpPasswordError,
                            style = PreLuvTypography.Caption,
                            color = colors.statusErrorFg,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                PreLuvButton(
                    text = ctaLabel,
                    onClick = onSubmitSignUp,
                    variant = PreLuvButtonVariant.Primary,
                    loading = uiState.isSubmitting,
                    fillMaxWidth = true,
                )

                // Concise Privacy Policy & Terms copy matching Pic 1
                Column(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = if (isEnglish) {
                            "Signing up for a PreLuv account means you agree to the"
                        } else {
                            "Dengan mendaftar di PreLuv, kamu menyetujui"
                        },
                        style = PreLuvTypography.Caption,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isEnglish) "Privacy Policy" else "Kebijakan Privasi",
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.Underline,
                            ),
                            color = colors.textPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { activeLegalDialog = "privacy" }
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                        )
                        Text(
                            text = if (isEnglish) "and" else "dan",
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = if (isEnglish) "Terms of Service" else "Ketentuan Layanan",
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.Underline,
                            ),
                            color = colors.textPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { activeLegalDialog = "terms" }
                                .padding(horizontal = 2.dp, vertical = 2.dp),
                        )
                    }
                }

                // Bottom "Have an account? Log in here" link
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onNavigateToLogin)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isEnglish) "Have an account?" else "Sudah punya akun?",
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Medium),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = if (isEnglish) "Log in here" else "Masuk di sini",
                        style = PreLuvTypography.Body.copy(
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline,
                        ),
                        color = colors.actionPrimary,
                    )
                }
            }
        }
    }

    if (activeLegalDialog != null) {
        val isPrivacy = activeLegalDialog == "privacy"
        AlertDialog(
            onDismissRequest = { activeLegalDialog = null },
            containerColor = colors.surface,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = {
                Text(
                    text = when {
                        isPrivacy && isEnglish -> "Privacy Policy"
                        isPrivacy -> "Kebijakan Privasi"
                        isEnglish -> "Terms of Service"
                        else -> "Ketentuan Layanan"
                    },
                    style = PreLuvTypography.SectionTitle,
                )
            },
            text = {
                Text(
                    text = when {
                        isPrivacy && isEnglish ->
                            "PreLuv only stores your display name, email, Malang district preference, and listings so campus buyers and sellers can coordinate safe local meetups."
                        isPrivacy ->
                            "PreLuv hanya menyimpan nama, email, pilihan kecamatan Malang, serta iklan yang kamu pasang agar pembeli dan penjual sekitar kampus bisa mengatur COD dengan aman."
                        isEnglish ->
                            "Listings must show honest garment measurements and condition photos. Meetups happen directly around Malang campus areas without hidden platform fees."
                        else ->
                            "Setiap barang perlu mencantumkan ukuran asli dan foto kondisi apa adanya. Transaksi dilakukan langsung lewat COD di sekitar Malang tanpa biaya tersembunyi."
                    },
                    style = PreLuvTypography.Body,
                )
            },
            confirmButton = {
                TextButton(onClick = { activeLegalDialog = null }) {
                    Text(
                        text = strings.close,
                        color = colors.actionPrimary,
                        style = PreLuvTypography.Control,
                    )
                }
            },
        )
    }
}

/**
 * Clean Email + Google Login screen aligned with Pic 1 hierarchy and PreLuv V3 Light/Dark tokens.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AuthLoginScreen(
    uiState: AuthUiState,
    onBackClick: () -> Unit,
    onContinueWithGoogle: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitSignIn: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onNavigateToSignUp: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEnglish = strings.language == PreLuvLanguage.EN

    val headerTitle = if (isEnglish) "Welcome\nback" else "Masuk ke\nPreLuv"
    val googleLabel = if (isEnglish) "Sign in with Google" else "Masuk dengan Google"
    val orLabel = if (isEnglish) "or" else "atau"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        ExpressiveEmeraldHeader(
            title = headerTitle,
            onBackClick = onBackClick,
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-24).dp),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = colors.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!uiState.errorMessage.isNullOrBlank()) {
                    AuthFeedbackBanner(message = uiState.errorMessage, isError = true)
                }

                Pic1GoogleButton(
                    text = googleLabel,
                    onClick = onContinueWithGoogle,
                    loading = uiState.isGoogleLoading,
                )

                AuthOrDivider(
                    label = orLabel,
                    modifier = Modifier.padding(vertical = 2.dp),
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Pic1SoftInputField(
                        value = uiState.loginEmail,
                        onValueChange = onEmailChange,
                        placeholder = strings.emailLabel,
                        isError = uiState.loginEmailError != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                        autofillTypes = listOf(AutofillType.EmailAddress),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!uiState.loginEmailError.isNullOrBlank()) {
                        Text(
                            text = uiState.loginEmailError,
                            style = PreLuvTypography.Caption,
                            color = colors.statusErrorFg,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }

                    Pic1PasswordFieldWithEye(
                        password = uiState.loginPassword,
                        onPasswordChange = onPasswordChange,
                        placeholder = strings.passwordLabel,
                        isError = uiState.loginPasswordError != null,
                        imeAction = ImeAction.Done,
                        onDone = onSubmitSignIn,
                    )
                    if (!uiState.loginPasswordError.isNullOrBlank()) {
                        Text(
                            text = uiState.loginPasswordError,
                            style = PreLuvTypography.Caption,
                            color = colors.statusErrorFg,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.forgotPassword,
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.actionPrimary,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onForgotPasswordClick)
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                        )
                    }
                }

                PreLuvButton(
                    text = strings.signInCta,
                    onClick = onSubmitSignIn,
                    variant = PreLuvButtonVariant.Primary,
                    loading = uiState.isSubmitting,
                    fillMaxWidth = true,
                )

                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onNavigateToSignUp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isEnglish) "New to PreLuv?" else "Belum punya akun?",
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Medium),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = if (isEnglish) "Create account" else "Buat akun",
                        style = PreLuvTypography.Body.copy(
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline,
                        ),
                        color = colors.actionPrimary,
                    )
                }
            }
        }
    }
}
