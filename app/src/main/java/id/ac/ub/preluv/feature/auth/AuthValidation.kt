package id.ac.ub.preluv.feature.auth

import id.ac.ub.preluv.ui.components.PasswordStrengthTier
import id.ac.ub.preluv.ui.components.evaluatePasswordStrength

data class EmailValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
)

data class PasswordValidationResult(
    val isValid: Boolean,
    val strength: PasswordStrengthTier,
    val errorMessage: String? = null,
)

/**
 * Pure Kotlin validators for Auth forms so validation logic runs identically on Android and JVM tests.
 */
object AuthValidation {
    private val EmailRegex = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
    )

    fun validateEmail(rawEmail: String): EmailValidationResult {
        val trimmed = rawEmail.trim()
        return when {
            trimmed.isEmpty() -> EmailValidationResult(
                isValid = false,
                errorMessage = "Email wajib diisi",
            )
            !EmailRegex.matches(trimmed) -> EmailValidationResult(
                isValid = false,
                errorMessage = "Format email tidak valid",
            )
            else -> EmailValidationResult(isValid = true)
        }
    }

    fun validateFirstName(rawFirstName: String): String? {
        val trimmed = rawFirstName.trim()
        return when {
            trimmed.isEmpty() -> "Nama depan wajib diisi"
            trimmed.length < 2 -> "Nama minimal 2 karakter"
            else -> null
        }
    }

    fun validateFullName(rawName: String): String? {
        val trimmed = rawName.trim()
        return when {
            trimmed.isEmpty() -> "Nama lengkap wajib diisi"
            trimmed.length < 2 -> "Nama minimal 2 karakter"
            else -> null
        }
    }

    fun validateSignInPassword(rawPassword: String): PasswordValidationResult {
        val strength = evaluatePasswordStrength(rawPassword)
        return if (rawPassword.isBlank()) {
            PasswordValidationResult(
                isValid = false,
                strength = strength,
                errorMessage = "Kata sandi wajib diisi",
            )
        } else {
            PasswordValidationResult(
                isValid = true,
                strength = strength,
            )
        }
    }

    fun validateSignUpPassword(rawPassword: String): PasswordValidationResult {
        val strength = evaluatePasswordStrength(rawPassword)
        return when (strength) {
            PasswordStrengthTier.Empty -> PasswordValidationResult(
                isValid = false,
                strength = strength,
                errorMessage = "Kata sandi wajib diisi",
            )
            PasswordStrengthTier.Weak -> PasswordValidationResult(
                isValid = false,
                strength = strength,
                errorMessage = "Gunakan minimal 8 karakter dan hindari sandi pasaran",
            )
            PasswordStrengthTier.Fair,
            PasswordStrengthTier.Strong,
            -> PasswordValidationResult(
                isValid = true,
                strength = strength,
            )
        }
    }
}
