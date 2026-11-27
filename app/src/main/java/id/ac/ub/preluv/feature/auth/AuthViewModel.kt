package id.ac.ub.preluv.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.core.session.PendingAuthAction
import id.ac.ub.preluv.navigation.PreLuvRoutes
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val onboardingPage: Int = 0,
    val loginEmail: String = "",
    val loginPassword: String = "",
    val loginEmailError: String? = null,
    val loginPasswordError: String? = null,
    val signUpName: String = "",
    val signUpEmail: String = "",
    val signUpPassword: String = "",
    val signUpNameError: String? = null,
    val signUpEmailError: String? = null,
    val signUpPasswordError: String? = null,
    val signUpConfirmationMessage: String? = null,
    val recoveryEmail: String = "",
    val recoveryEmailError: String? = null,
    val recoveryMode: RecoveryRequestMode = RecoveryRequestMode.RESEND_VERIFICATION,
    val recoveryStatusMessage: String? = null,
    val isSubmitting: Boolean = false,
    val isGoogleLoading: Boolean = false,
    val isCheckingPendingListing: Boolean = false,
    val errorMessage: String? = null,
    val pendingAction: PendingAuthAction? = null,
    val pendingListingPreview: PendingListingPreview? = null,
    val pendingActionWarning: String? = null,
    val session: AuthSessionState = AuthSessionState(),
    val isSupabaseConfigured: Boolean = false,
)

sealed interface AuthNavigationEvent {
    data class NavigateTo(
        val route: String,
        val popUpToRoute: String? = null,
        val inclusive: Boolean = false,
    ) : AuthNavigationEvent

    data class OpenOAuthUrl(val url: String) : AuthNavigationEvent
}

/**
 * Coordinates Onboarding, Welcome Gateway (AUTH-0), Email Sign-In/Sign-Up (AUTH-1),
 * and Expired Link / Pending Action Recovery (AUTH-2) with UDF + StateFlow.
 */
class AuthViewModel(
    private val repository: AuthRepository,
    private val sessionProvider: AuthSessionProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            session = sessionProvider.sessionState.value,
            pendingAction = sessionProvider.sessionState.value.pendingAction,
            recoveryEmail = sessionProvider.sessionState.value.email.orEmpty(),
            isSupabaseConfigured = repository.isSupabaseConfigured,
        ),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AuthNavigationEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<AuthNavigationEvent> = _events.asSharedFlow()

    private var awaitingOAuthCallback: Boolean = false

    init {
        viewModelScope.launch {
            sessionProvider.sessionState.collect { session ->
                _uiState.update { state ->
                    state.copy(
                        session = session,
                        pendingAction = session.pendingAction,
                        recoveryEmail = state.recoveryEmail.ifBlank { session.email.orEmpty() },
                    )
                }
                if (awaitingOAuthCallback && session.isAuthenticated) {
                    awaitingOAuthCallback = false
                    _uiState.update { it.copy(isGoogleLoading = false, errorMessage = null) }
                    handlePostAuthRouting(session)
                }
            }
        }
    }

    fun setOnboardingPage(page: Int) {
        _uiState.update { it.copy(onboardingPage = page.coerceIn(0, 2)) }
    }

    fun onLoginEmailChange(value: String) {
        _uiState.update {
            it.copy(loginEmail = value, loginEmailError = null, errorMessage = null)
        }
    }

    fun onLoginPasswordChange(value: String) {
        _uiState.update {
            it.copy(loginPassword = value, loginPasswordError = null, errorMessage = null)
        }
    }

    fun onSignUpNameChange(value: String) {
        _uiState.update {
            it.copy(signUpName = value, signUpNameError = null, errorMessage = null)
        }
    }

    fun onSignUpEmailChange(value: String) {
        _uiState.update {
            it.copy(
                signUpEmail = value,
                signUpEmailError = null,
                errorMessage = null,
                signUpConfirmationMessage = null,
            )
        }
    }

    fun onSignUpPasswordChange(value: String) {
        _uiState.update {
            it.copy(signUpPassword = value, signUpPasswordError = null, errorMessage = null)
        }
    }

    fun onRecoveryEmailChange(value: String) {
        _uiState.update {
            it.copy(
                recoveryEmail = value,
                recoveryEmailError = null,
                recoveryStatusMessage = null,
                errorMessage = null,
            )
        }
    }

    fun onRecoveryModeChange(mode: RecoveryRequestMode) {
        _uiState.update {
            it.copy(recoveryMode = mode, recoveryStatusMessage = null, errorMessage = null)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun submitEmailSignIn() {
        val current = _uiState.value
        val emailCheck = AuthValidation.validateEmail(current.loginEmail)
        val passwordCheck = AuthValidation.validateSignInPassword(current.loginPassword)

        if (!emailCheck.isValid || !passwordCheck.isValid) {
            _uiState.update {
                it.copy(
                    loginEmailError = emailCheck.errorMessage,
                    loginPasswordError = passwordCheck.errorMessage,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = repository.signInWithEmail(current.loginEmail, current.loginPassword)
            result.fold(
                onSuccess = { authenticatedSession ->
                    _uiState.update {
                        it.copy(isSubmitting = false, session = authenticatedSession)
                    }
                    handlePostAuthRouting(authenticatedSession)
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal masuk. Periksa email dan kata sandi kamu.",
                        )
                    }
                },
            )
        }
    }

    fun submitEmailSignUp() {
        val current = _uiState.value
        val nameError = AuthValidation.validateFullName(current.signUpName)
        val emailCheck = AuthValidation.validateEmail(current.signUpEmail)
        val passwordCheck = AuthValidation.validateSignUpPassword(current.signUpPassword)

        if (nameError != null || !emailCheck.isValid || !passwordCheck.isValid) {
            _uiState.update {
                it.copy(
                    signUpNameError = nameError,
                    signUpEmailError = emailCheck.errorMessage,
                    signUpPasswordError = passwordCheck.errorMessage,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    signUpConfirmationMessage = null,
                )
            }
            val result = repository.signUpWithEmail(
                fullName = current.signUpName,
                email = current.signUpEmail,
                password = current.signUpPassword,
            )
            result.fold(
                onSuccess = { outcome ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            session = outcome.session,
                            recoveryEmail = current.signUpEmail.trim(),
                            signUpConfirmationMessage = if (outcome.confirmationSent) outcome.message else null,
                        )
                    }
                    if (!outcome.confirmationSent) {
                        handlePostAuthRouting(outcome.session)
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Pendaftaran gagal. Coba beberapa saat lagi.",
                        )
                    }
                },
            )
        }
    }

    fun triggerGoogleSignIn(idToken: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleLoading = true, errorMessage = null) }
            val result = repository.signInWithGoogle(idToken)
            result.fold(
                onSuccess = { outcome ->
                    _uiState.update { it.copy(isGoogleLoading = false) }
                    when {
                        outcome.session != null && outcome.session.isAuthenticated -> {
                            awaitingOAuthCallback = false
                            handlePostAuthRouting(outcome.session)
                        }
                        outcome.launchedOAuth -> {
                            awaitingOAuthCallback = true
                            if (!outcome.oAuthUrl.isNullOrBlank()) {
                                _events.emit(AuthNavigationEvent.OpenOAuthUrl(outcome.oAuthUrl))
                            }
                        }
                        else -> {
                            awaitingOAuthCallback = false
                            _uiState.update { it.copy(errorMessage = outcome.message) }
                        }
                    }
                },
                onFailure = { err ->
                    awaitingOAuthCallback = false
                    _uiState.update {
                        it.copy(
                            isGoogleLoading = false,
                            errorMessage = err.message ?: "Masuk dengan Google gagal dijalankan.",
                        )
                    }
                },
            )
        }
    }

    fun submitRecoveryLink() {
        val current = _uiState.value
        val emailCheck = AuthValidation.validateEmail(current.recoveryEmail)
        if (!emailCheck.isValid) {
            _uiState.update { it.copy(recoveryEmailError = emailCheck.errorMessage) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    errorMessage = null,
                    recoveryStatusMessage = null,
                )
            }
            val result = repository.sendRecoveryLink(current.recoveryEmail, current.recoveryMode)
            result.fold(
                onSuccess = { msg ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            recoveryStatusMessage = msg,
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal mengirim ulang tautan pemulihan.",
                        )
                    }
                },
            )
        }
    }

    fun checkPendingListingStatus() {
        val listingId = sessionProvider.sessionState.value.pendingAction?.listingId
        if (listingId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    pendingListingPreview = null,
                    pendingActionWarning = null,
                    isCheckingPendingListing = false,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingPendingListing = true,
                    pendingActionWarning = null,
                )
            }
            val result = repository.verifyPendingListingAvailability(listingId)
            result.fold(
                onSuccess = { preview ->
                    _uiState.update {
                        it.copy(
                            isCheckingPendingListing = false,
                            pendingListingPreview = preview,
                            pendingActionWarning = preview.warningMessage,
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isCheckingPendingListing = false,
                            pendingActionWarning = err.message
                                ?: "Listing tujuan sudah tidak ditemukan atau dihapus.",
                        )
                    }
                },
            )
        }
    }

    fun resumePendingActionFromRecovery() {
        val pending = sessionProvider.sessionState.value.pendingAction
        if (pending == null) {
            viewModelScope.launch {
                _events.emit(AuthNavigationEvent.NavigateTo(PreLuvRoutes.BUYER_HOME))
            }
            return
        }

        val listingId = pending.listingId
        if (listingId.isNullOrBlank()) {
            val consumed = sessionProvider.consumePendingAction()
            viewModelScope.launch {
                _events.emit(
                    AuthNavigationEvent.NavigateTo(consumed?.targetRoute ?: PreLuvRoutes.BUYER_HOME),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingPendingListing = true, pendingActionWarning = null) }
            val result = repository.verifyPendingListingAvailability(listingId)
            result.fold(
                onSuccess = { preview ->
                    if (preview.isAvailable) {
                        val consumed = sessionProvider.consumePendingAction()
                        _uiState.update {
                            it.copy(
                                isCheckingPendingListing = false,
                                pendingListingPreview = preview,
                                pendingActionWarning = null,
                            )
                        }
                        _events.emit(
                            AuthNavigationEvent.NavigateTo(
                                consumed?.targetRoute ?: PreLuvRoutes.buyerDetail(listingId),
                            ),
                        )
                    } else {
                        _uiState.update {
                            it.copy(
                                isCheckingPendingListing = false,
                                pendingListingPreview = preview,
                                pendingActionWarning = preview.warningMessage
                                    ?: "Listing sudah tidak tersedia.",
                            )
                        }
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isCheckingPendingListing = false,
                            pendingActionWarning = err.message
                                ?: "Gagal memeriksa ketersediaan listing.",
                        )
                    }
                },
            )
        }
    }

    private suspend fun handlePostAuthRouting(session: AuthSessionState) {
        val pending = session.pendingAction
        if (pending != null) {
            val listingId = pending.listingId
            if (!listingId.isNullOrBlank()) {
                val previewResult = repository.verifyPendingListingAvailability(listingId)
                val preview = previewResult.getOrNull()
                if (preview == null || !preview.isAvailable) {
                    val warning = preview?.warningMessage
                        ?: previewResult.exceptionOrNull()?.message
                        ?: "Listing pada aksi sebelumnya sudah tidak tersedia."
                    _uiState.update {
                        it.copy(
                            pendingListingPreview = preview,
                            pendingActionWarning = warning,
                        )
                    }
                    _events.emit(AuthNavigationEvent.NavigateTo(PreLuvRoutes.AUTH_RECOVERY))
                    return
                }
            }
        }

        if (session.homeDistrictCode.isNullOrBlank()) {
            _events.emit(AuthNavigationEvent.NavigateTo(PreLuvRoutes.DISTRICT_PICKER))
            return
        }

        val consumed = sessionProvider.consumePendingAction()
        val destination = consumed?.targetRoute ?: PreLuvRoutes.BUYER_HOME
        _events.emit(
            AuthNavigationEvent.NavigateTo(
                route = destination,
                popUpToRoute = PreLuvRoutes.ONBOARDING,
                inclusive = true,
            ),
        )
    }

    companion object {
        fun factory(
            repository: AuthRepository,
            sessionProvider: AuthSessionProvider,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(repository, sessionProvider) as T
            }
        }
    }
}
