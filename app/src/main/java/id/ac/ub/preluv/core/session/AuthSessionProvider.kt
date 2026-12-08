package id.ac.ub.preluv.core.session

import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.ProfileDto
import id.ac.ub.preluv.core.model.UserRole
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Stores guest intent (such as opening chat or saving a favorite) across login flows.
 */
data class PendingAuthAction(
    val targetRoute: String,
    val listingId: String? = null,
)

data class AuthSessionState(
    val isAuthenticated: Boolean = false,
    val isGuest: Boolean = true,
    val userId: String? = null,
    val email: String? = null,
    val displayName: String? = null,
    val avatarUrl: String? = null,
    val role: UserRole = UserRole.USER,
    val homeDistrictCode: String? = null,
    val preferredMode: String? = null,
    val emailVerified: Boolean = false,
    val pendingAction: PendingAuthAction? = null,
) {
    val isAdmin: Boolean
        get() = isAuthenticated && role == UserRole.ADMIN
}

/**
 * Shared session contract exposed by core so auth, buyer, seller, and admin modules coordinate
 * authentication, district preference, and post-login listing availability checks.
 */
interface AuthSessionProvider {
    val sessionState: StateFlow<AuthSessionState>

    suspend fun refreshSession(): Result<AuthSessionState>

    suspend fun checkListingAvailability(listingId: String): Result<AvailabilityStatus>

    fun updateLocalProfile(
        displayName: String? = null,
        homeDistrictCode: String? = null,
        role: UserRole? = null,
        avatarUrl: String? = null,
    )

    fun updatePreferredMode(preferredMode: String?) {}

    fun setPendingAction(action: PendingAuthAction?)

    fun consumePendingAction(): PendingAuthAction?

    suspend fun signOut(): Result<Unit>
}

class DefaultAuthSessionProvider(
    private val clientProvider: () -> SupabaseClient? = { PreLuvSupabaseClient.clientOrNull() },
) : AuthSessionProvider {

    private val _sessionState = MutableStateFlow(AuthSessionState())
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    override suspend fun refreshSession(): Result<AuthSessionState> = runCatching {
        val client = clientProvider()
        if (client == null) {
            val current = _sessionState.value
            val offlineSession = if (current.isAuthenticated) {
                current
            } else {
                AuthSessionState(
                    isAuthenticated = false,
                    isGuest = true,
                    homeDistrictCode = current.homeDistrictCode,
                    preferredMode = current.preferredMode,
                    pendingAction = current.pendingAction,
                )
            }
            _sessionState.value = offlineSession
            return@runCatching offlineSession
        }

        val user = client.auth.currentUserOrNull()
        if (user == null) {
            val guest = AuthSessionState(
                isAuthenticated = false,
                isGuest = true,
                userId = null,
                email = null,
                displayName = null,
                role = UserRole.USER,
                homeDistrictCode = null,
                preferredMode = null,
                emailVerified = false,
                pendingAction = _sessionState.value.pendingAction,
            )
            _sessionState.value = guest
            return@runCatching guest
        }

        val previous = _sessionState.value
        val isSameUser = previous.userId != null && previous.userId == user.id

        val profile = runCatching {
            client.from("profiles")
                .select {
                    filter { eq("user_id", user.id) }
                }
                .decodeSingleOrNull<ProfileDto>()
        }.getOrNull()

        // Never leak a previous account's cached district into a freshly signed-in account.
        val resolvedDistrict = when {
            profile != null -> profile.homeDistrictCode
            isSameUser -> previous.homeDistrictCode
            else -> null
        }

        val resolvedDisplayName = profile?.displayName
            ?: (if (isSameUser) previous.displayName else null)
            ?: user.userMetadata?.get("full_name")?.toString()?.trim('"')?.takeIf { it.isNotBlank() }
            ?: user.userMetadata?.get("display_name")?.toString()?.trim('"')?.takeIf { it.isNotBlank() }
            ?: user.userMetadata?.get("name")?.toString()?.trim('"')?.takeIf { it.isNotBlank() }

        val resolvedAvatarUrl = profile?.avatarUrl
            ?: if (isSameUser) previous.avatarUrl else null

        val updated = AuthSessionState(
            isAuthenticated = true,
            isGuest = false,
            userId = user.id,
            email = user.email,
            displayName = resolvedDisplayName,
            avatarUrl = resolvedAvatarUrl,
            role = UserRole.fromDb(profile?.role),
            homeDistrictCode = resolvedDistrict,
            preferredMode = if (isSameUser) previous.preferredMode else null,
            emailVerified = user.emailConfirmedAt != null || profile?.emailVerifiedAt != null,
            pendingAction = previous.pendingAction,
        )
        _sessionState.value = updated
        updated
    }

    override suspend fun checkListingAvailability(listingId: String): Result<AvailabilityStatus> = runCatching {
        val client = clientProvider()
            ?: return@runCatching AvailabilityStatus.AVAILABLE
        val product = client.from("products")
            .select {
                filter { eq("listing_id", listingId) }
            }
            .decodeSingleOrNull<ProductDto>()
            ?: throw IllegalStateException("Pakaian tidak ditemukan atau sudah dihapus")
        AvailabilityStatus.fromDb(product.availabilityStatus)
    }

    override fun updateLocalProfile(
        displayName: String?,
        homeDistrictCode: String?,
        role: UserRole?,
        avatarUrl: String?,
    ) {
        _sessionState.update { current ->
            current.copy(
                displayName = displayName ?: current.displayName,
                homeDistrictCode = homeDistrictCode ?: current.homeDistrictCode,
                role = role ?: current.role,
                avatarUrl = avatarUrl ?: current.avatarUrl,
            )
        }
    }

    override fun updatePreferredMode(preferredMode: String?) {
        _sessionState.update { current ->
            current.copy(preferredMode = preferredMode)
        }
    }

    override fun setPendingAction(action: PendingAuthAction?) {
        _sessionState.update { it.copy(pendingAction = action) }
    }

    override fun consumePendingAction(): PendingAuthAction? {
        val action = _sessionState.value.pendingAction
        if (action != null) {
            _sessionState.update { it.copy(pendingAction = null) }
        }
        return action
    }

    override suspend fun signOut(): Result<Unit> = runCatching {
        runCatching { clientProvider()?.auth?.signOut() }
        // Clear every cached account and district field so the next login starts fresh.
        _sessionState.value = AuthSessionState()
    }
}
