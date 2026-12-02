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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.i18n.LocalPreLuvStrings
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

enum class PasswordStrengthTier {
    Empty,
    Weak,
    Fair,
    Strong,
}

private val CommonWeakPasswords = setOf(
    "123456",
    "12345678",
    "123456789",
    "password",
    "qwerty",
    "preluv123",
)

fun evaluatePasswordStrength(password: String): PasswordStrengthTier {
    if (password.isEmpty()) return PasswordStrengthTier.Empty
    if (password.length < 8 || password.lowercase() in CommonWeakPasswords) {
        return PasswordStrengthTier.Weak
    }
    val hasUpper = password.any { it.isUpperCase() }
    val hasLower = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }
    val score = listOf(hasUpper, hasLower, hasDigit, hasSymbol).count { it }
    return when {
        password.length >= 10 && score >= 3 -> PasswordStrengthTier.Strong
        score >= 2 -> PasswordStrengthTier.Fair
        else -> PasswordStrengthTier.Weak
    }
}

/**
 * Clean password field with hairline visibility toggle, peeking-eyes privacy status,
 * monospace character input, and outline-only strength feedback.
 */
@Composable
fun PeekingEyesPasswordBar(
    password: String,
    onPasswordChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Kata Sandi",
    suggestedPassword: String = "PrLv-84kM-29xA",
    showSuggestionPill: Boolean = false,
    onApplySuggestion: ((String) -> Unit)? = null,
) {
    val colors = PreLuvColors.current
    val strings = LocalPreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN
    var isPasswordVisible by remember { mutableStateOf(false) }
    val strength = remember(password) { evaluatePasswordStrength(password) }

    val (outlineColor, strengthLabel, strengthColor) = when (strength) {
        PasswordStrengthTier.Empty -> Triple(colors.borderControl, null, colors.textSecondary)
        PasswordStrengthTier.Weak -> Triple(
            colors.statusErrorFg,
            if (isEn) "Too short or common" else "Terlalu pendek atau mudah ditebak",
            colors.statusErrorFg,
        )
        PasswordStrengthTier.Fair -> Triple(
            colors.statusReservedFg,
            if (isEn) "Good, add a symbol to strengthen" else "Cukup baik, tambah simbol agar lebih kuat",
            colors.statusReservedFg,
        )
        PasswordStrengthTier.Strong -> Triple(
            colors.actionPrimary,
            if (isEn) "Strong password" else "Sandi kuat",
            colors.actionPrimary,
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showSuggestionPill) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = PreLuvSpacing.MinTouchTarget)
                    .clip(RoundedCornerShape(PreLuvRadius.Control))
                    .clickable {
                        onPasswordChange(suggestedPassword)
                        onApplySuggestion?.invoke(suggestedPassword)
                    },
                shape = RoundedCornerShape(PreLuvRadius.Control),
                color = colors.actionSelected,
                border = BorderStroke(0.85.dp, colors.actionSelectedFg.copy(alpha = 0.2f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isEn) "Use: $suggestedPassword" else "Pakai: $suggestedPassword",
                        style = PreLuvTypography.Control,
                        color = colors.actionSelectedFg,
                    )
                    Icon(
                        imageVector = PreLuvHairlineIcons.Copy,
                        contentDescription = if (isEn) "Use suggested password" else "Pakai saran kata sandi",
                        tint = colors.actionSelectedFg,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = PreLuvTypography.Control,
                color = colors.textPrimary,
            )
            if (strengthLabel != null) {
                Text(
                    text = strengthLabel,
                    style = PreLuvTypography.Caption,
                    color = strengthColor,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PeekingEyePair(isPeeking = isPasswordVisible)
                    Text(
                        text = if (isPasswordVisible) strings.passwordVisible else strings.passwordProtected,
                        style = PreLuvTypography.Caption,
                        color = colors.textSecondary,
                    )
                }
            }
        }

        PreLuvTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = strings.passwordPlaceholder,
            textStyle = PreLuvTypography.MonospaceInput,
            outlineColorOverride = outlineColor,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(
                    onClick = { isPasswordVisible = !isPasswordVisible },
                    modifier = Modifier.size(PreLuvSpacing.MinTouchTarget),
                ) {
                    Icon(
                        imageVector = if (isPasswordVisible) {
                            PreLuvHairlineIcons.Eye
                        } else {
                            PreLuvHairlineIcons.EyeOff
                        },
                        contentDescription = if (isPasswordVisible) strings.hidePassword else strings.showPassword,
                        tint = colors.actionPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
        )
    }
}

@Composable
private fun PeekingEyePair(isPeeking: Boolean) {
    val colors = PreLuvColors.current
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(2) {
            Surface(
                modifier = Modifier.size(15.dp),
                shape = CircleShape,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderControl),
            ) {
                Box(contentAlignment = if (isPeeking) Alignment.Center else Alignment.BottomCenter) {
                    if (isPeeking) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(colors.textPrimary),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 4.dp)
                                .size(width = 7.dp, height = 1.5.dp)
                                .clip(RoundedCornerShape(PreLuvRadius.MicroBadge))
                                .background(colors.textSecondary),
                        )
                    }
                }
            }
        }
    }
}
