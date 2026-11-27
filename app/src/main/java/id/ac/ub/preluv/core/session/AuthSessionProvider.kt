package id.ac.ub.preluv.core.session

import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.DistrictOption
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
 * Stores the guest intent (e.g., open chat or favorite on a listing) across AUTH-1/AUTH-2 login flow.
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
    val role: UserRole = UserRole.USER,
    val homeDistrictCode: String? = null,
    val emailVerified: Boolean = false,
    val pendingAction: PendingAuthAction? = null,
) {
    val isAdmin: Boolean
        get() = isAuthenticated && role == UserRole.ADMIN
}

/**
 * Shared session contract exposed by core so auth, buyer, seller, and admin modules coordinate
 * authentication, district preference (AUTH-3), and post-login listing availability checks (AUTH-2).
 */
interface AuthSessionProvider {
    val sessionState: StateFlow<AuthSessionState>

    suspend fun refreshSession(): Result<AuthSessionState>

    suspend fun checkListingAvailability(listingId: String): Result<AvailabilityStatus>

    fun updateLocalProfile(
        displayName: String? = null,
        homeDistrictCode: String? = null,
        role: UserRole? = null,
    )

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
            val guest = AuthSessionState(
                isAuthenticated = false,
                isGuest = true,
                homeDistrictCode = _sessionState.value.homeDistrictCode ?: DistrictOption.LOWOKWARU.code,
                pendingAction = _sessionState.value.pendingAction,
            )
            _sessionState.value = guest
            return@runCatching guest
        }

        val user = client.auth.currentUserOrNull()
        if (user == null) {
            val guest = AuthSessionState(
                isAuthenticated = false,
                isGuest = true,
                homeDistrictCode = _sessionState.value.homeDistrictCode,
                pendingAction = _sessionState.value.pendingAction,
            )
            _sessionState.value = guest
            return@runCatching guest
        }

        val profile = runCatching {
            client.from("profiles")
                .select {
                    filter { eq("user_id", user.id) }
                }
                .decodeSingleOrNull<ProfileDto>()
        }.getOrNull()

        val updated = AuthSessionState(
            isAuthenticated = true,
            isGuest = false,
            userId = user.id,
            email = user.email,
            displayName = profile?.displayName,
            role = UserRole.fromDb(profile?.role),
            homeDistrictCode = profile?.homeDistrictCode ?: _sessionState.value.homeDistrictCode,
            emailVerified = user.emailConfirmedAt != null || profile?.emailVerifiedAt != null,
            pendingAction = _sessionState.value.pendingAction,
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
    ) {
        _sessionState.update { current ->
            current.copy(
                displayName = displayName ?: current.displayName,
                homeDistrictCode = homeDistrictCode ?: current.homeDistrictCode,
                role = role ?: current.role,
            )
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
        clientProvider()?.auth?.signOut()
        _sessionState.value = AuthSessionState(
            isAuthenticated = false,
            isGuest = true,
            homeDistrictCode = _sessionState.value.homeDistrictCode,
        )
    }
}
