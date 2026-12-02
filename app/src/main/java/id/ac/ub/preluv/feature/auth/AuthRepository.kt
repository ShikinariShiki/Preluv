package id.ac.ub.preluv.feature.auth

import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.config.SupabaseConfig
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.UserRole
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.core.session.UserPreferredMode
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

enum class RecoveryRequestMode(val labelId: String, val labelEn: String) {
    RESEND_VERIFICATION("Verifikasi Email", "Email Verification"),
    PASSWORD_RESET("Atur Ulang Sandi", "Reset Password");

    val label: String
        get() = labelId
}

data class SignUpOutcome(
    val confirmationSent: Boolean,
    val session: AuthSessionState,
    val message: String,
)

data class GoogleAuthOutcome(
    val launchedOAuth: Boolean,
    val session: AuthSessionState? = null,
    val oAuthUrl: String? = null,
    val message: String,
)

data class PendingListingPreview(
    val listingId: String,
    val title: String,
    val priceIdr: Int,
    val sizeLabel: String,
    val availability: AvailabilityStatus,
    val warningMessage: String? = null,
) {
    val isAvailable: Boolean
        get() = availability == AvailabilityStatus.AVAILABLE
}

interface AuthRepository {
    val isSupabaseConfigured: Boolean

    val googleWebClientId: String
        get() = ""

    suspend fun signInWithEmail(email: String, password: String): Result<AuthSessionState>

    suspend fun signUpWithEmail(
        fullName: String,
        email: String,
        password: String,
    ): Result<SignUpOutcome>

    suspend fun signInWithGoogle(
        idToken: String? = null,
        nonce: String? = null,
    ): Result<GoogleAuthOutcome>

    suspend fun sendRecoveryLink(
        email: String,
        mode: RecoveryRequestMode,
    ): Result<String>

    suspend fun updateHomeDistrict(district: DistrictOption): Result<AuthSessionState>

    suspend fun updatePreferredMode(mode: UserPreferredMode): Result<AuthSessionState> =
        Result.success(AuthSessionState(preferredMode = mode.code))

    suspend fun verifyPendingListingAvailability(listingId: String): Result<PendingListingPreview>

    suspend fun refreshSession(): Result<AuthSessionState>

    suspend fun signOut(): Result<Unit>
}

/**
 * Auth and Profile repository backed by Supabase Auth + Postgrest with safe offline fallback
 * when local.properties lacks Supabase credentials.
 */
class SupabaseAuthRepository(
    private val config: SupabaseConfig = SupabaseConfig(),
    private val sessionProvider: AuthSessionProvider,
    private val clientProvider: () -> SupabaseClient? = { PreLuvSupabaseClient.clientOrNull(config) },
) : AuthRepository {

    override val isSupabaseConfigured: Boolean
        get() = config.isConfigured

    override val googleWebClientId: String
        get() = config.googleWebClientId

    override suspend fun signInWithEmail(
        email: String,
        password: String,
    ): Result<AuthSessionState> = runCatching {
        val cleanEmail = email.trim()
        val client = clientProvider()
        if (client == null) {
            val userId = "offline-${cleanEmail.lowercase().hashCode()}"
            val sameUser = sessionProvider.sessionState.value.userId == userId
            val displayName = cleanEmail.substringBefore("@").ifBlank { "Pengguna PreLuv" }
                .replaceFirstChar { it.uppercase() }
            sessionProvider.updateLocalProfile(
                displayName = displayName,
                role = UserRole.USER,
            )
            return@runCatching sessionProvider.sessionState.value.copy(
                isAuthenticated = true,
                isGuest = false,
                userId = userId,
                email = cleanEmail,
                displayName = displayName,
                homeDistrictCode = if (sameUser) sessionProvider.sessionState.value.homeDistrictCode else null,
                emailVerified = true,
            )
        }

        client.auth.signInWith(Email) {
            this.email = cleanEmail
            this.password = password
        }
        sessionProvider.refreshSession().getOrThrow()
    }

    override suspend fun signUpWithEmail(
        fullName: String,
        email: String,
        password: String,
    ): Result<SignUpOutcome> = runCatching {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim()
        val client = clientProvider()
        if (client == null) {
            sessionProvider.updateLocalProfile(
                displayName = cleanName,
                role = UserRole.USER,
            )
            val current = sessionProvider.sessionState.value.copy(
                email = cleanEmail,
                displayName = cleanName,
                homeDistrictCode = null,
            )
            return@runCatching SignUpOutcome(
                confirmationSent = true,
                session = current,
                message = "Link verifikasi dikirim ke $cleanEmail (mode lokal).",
            )
        }

        client.auth.signUpWith(Email, redirectUrl = AUTH_REDIRECT_URL) {
            this.email = cleanEmail
            this.password = password
            this.data = buildJsonObject {
                put("display_name", cleanName)
                put("full_name", cleanName)
            }
        }

        val hasActiveSession = client.auth.currentUserOrNull() != null
        val session = if (hasActiveSession) {
            sessionProvider.refreshSession().getOrThrow()
        } else {
            sessionProvider.sessionState.value.copy(
                email = cleanEmail,
                displayName = cleanName,
                homeDistrictCode = null,
                emailVerified = false,
            )
        }

        val message = if (hasActiveSession) {
            "Akun berhasil dibuat."
        } else {
            "Link verifikasi sudah dikirim ke $cleanEmail. Cek kotak masuk email kamu."
        }
        SignUpOutcome(
            confirmationSent = !hasActiveSession,
            session = session,
            message = message,
        )
    }

    override suspend fun signInWithGoogle(
        idToken: String?,
        nonce: String?,
    ): Result<GoogleAuthOutcome> = runCatching {
        val client = clientProvider()
        if (client == null) {
            val offlineState = AuthSessionState(
                isAuthenticated = true,
                isGuest = false,
                userId = "offline-google-user",
                email = "mahasiswa.ub@student.ac.id",
                displayName = "Pengguna Google",
                homeDistrictCode = null,
                emailVerified = true,
                pendingAction = sessionProvider.sessionState.value.pendingAction,
            )
            sessionProvider.updateLocalProfile(displayName = offlineState.displayName)
            return@runCatching GoogleAuthOutcome(
                launchedOAuth = false,
                session = offlineState,
                message = "Masuk Google lokal aktif.",
            )
        }

        if (!idToken.isNullOrBlank()) {
            client.auth.signInWith(IDToken) {
                this.idToken = idToken
                this.provider = Google
                if (!nonce.isNullOrBlank()) {
                    this.nonce = nonce
                }
            }
            val refreshed = sessionProvider.refreshSession().getOrThrow()
            return@runCatching GoogleAuthOutcome(
                launchedOAuth = false,
                session = refreshed,
                message = "Berhasil masuk dengan Google.",
            )
        }

        val oAuthUrl = client.auth.getOAuthUrl(Google, redirectUrl = AUTH_REDIRECT_URL)
        GoogleAuthOutcome(
            launchedOAuth = true,
            oAuthUrl = oAuthUrl,
            message = "Pilih akun Google di jendela masuk.",
        )
    }

    override suspend fun sendRecoveryLink(
        email: String,
        mode: RecoveryRequestMode,
    ): Result<String> = runCatching {
        val cleanEmail = email.trim()
        val client = clientProvider()
        if (client == null) {
            return@runCatching when (mode) {
                RecoveryRequestMode.RESEND_VERIFICATION ->
                    "Link verifikasi baru disiapkan untuk $cleanEmail (mode lokal)."
                RecoveryRequestMode.PASSWORD_RESET ->
                    "Link atur ulang sandi disiapkan untuk $cleanEmail (mode lokal)."
            }
        }

        when (mode) {
            RecoveryRequestMode.RESEND_VERIFICATION -> {
                client.auth.resendEmail(
                    type = OtpType.Email.SIGNUP,
                    email = cleanEmail,
                )
                "Link verifikasi baru dikirim ke $cleanEmail."
            }
            RecoveryRequestMode.PASSWORD_RESET -> {
                client.auth.resetPasswordForEmail(
                    email = cleanEmail,
                    redirectUrl = AUTH_REDIRECT_URL,
                )
                "Link atur ulang sandi dikirim ke $cleanEmail."
            }
        }
    }

    override suspend fun updateHomeDistrict(district: DistrictOption): Result<AuthSessionState> =
        runCatching {
            val client = clientProvider()
            val userId = client?.auth?.currentUserOrNull()?.id
            if (client != null && userId != null) {
                client.from("profiles").update(
                    {
                        set("home_district_code", district.code)
                    },
                ) {
                    filter {
                        eq("user_id", userId)
                    }
                }
            }
            sessionProvider.updateLocalProfile(homeDistrictCode = district.code)
            sessionProvider.sessionState.value.copy(homeDistrictCode = district.code)
        }

    override suspend fun updatePreferredMode(mode: UserPreferredMode): Result<AuthSessionState> =
        runCatching {
            val client = clientProvider()
            val userId = client?.auth?.currentUserOrNull()?.id
            if (client != null && userId != null) {
                // Best-effort remote save so older schemas without preferred_mode still succeed cleanly.
                runCatching {
                    client.from("profiles").update(
                        {
                            set("preferred_mode", mode.code)
                        },
                    ) {
                        filter {
                            eq("user_id", userId)
                        }
                    }
                }
            }
            sessionProvider.updatePreferredMode(mode.code)
            sessionProvider.sessionState.value.copy(preferredMode = mode.code)
        }

    override suspend fun verifyPendingListingAvailability(listingId: String): Result<PendingListingPreview> =
        runCatching {
            val statusResult = sessionProvider.checkListingAvailability(listingId)
            val availability = statusResult.getOrThrow()

            val product = clientProvider()?.let { client ->
                runCatching {
                    client.from("products")
                        .select {
                            filter { eq("listing_id", listingId) }
                        }
                        .decodeSingleOrNull<ProductDto>()
                }.getOrNull()
            }

            val warning = if (availability != AvailabilityStatus.AVAILABLE) {
                "Pakaian ini berstatus ${availability.labelId} dan tidak lagi tersedia untuk aksi baru."
            } else {
                null
            }

            PendingListingPreview(
                listingId = listingId,
                title = product?.title ?: "Kemeja Flanel Kotak Biru",
                priceIdr = product?.priceIdr ?: 45_000,
                sizeLabel = product?.sizeLabel ?: "Label M",
                availability = availability,
                warningMessage = warning,
            )
        }

    override suspend fun refreshSession(): Result<AuthSessionState> =
        sessionProvider.refreshSession()

    override suspend fun signOut(): Result<Unit> =
        sessionProvider.signOut()

    companion object {
        const val AUTH_REDIRECT_URL = "preluv://auth-callback"
    }
}
