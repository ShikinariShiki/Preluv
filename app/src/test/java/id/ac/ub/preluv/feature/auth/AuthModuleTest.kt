package id.ac.ub.preluv.feature.auth

import id.ac.ub.preluv.core.config.SupabaseConfig
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.UserRole
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.core.session.DefaultAuthSessionProvider
import id.ac.ub.preluv.core.session.PendingAuthAction
import id.ac.ub.preluv.navigation.PreLuvRoutes
import id.ac.ub.preluv.ui.components.PasswordStrengthTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthModuleTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun emailValidationRejectsBlankAndMalformedAndAcceptsCampusAddresses() {
        val emptyResult = AuthValidation.validateEmail("   ")
        assertFalse(emptyResult.isValid)
        assertEquals("Email wajib diisi", emptyResult.errorMessage)

        val invalidResult = AuthValidation.validateEmail("bella.ub@")
        assertFalse(invalidResult.isValid)
        assertEquals("Format email tidak valid", invalidResult.errorMessage)

        val validResult = AuthValidation.validateEmail("  bella.ub@student.ac.id ")
        assertTrue(validResult.isValid)
        assertNull(validResult.errorMessage)
    }

    @Test
    fun passwordStrengthAndSignUpValidationClassifyWeakAndSuggestedPassphrases() {
        val empty = AuthValidation.validateSignUpPassword("")
        assertFalse(empty.isValid)
        assertEquals(PasswordStrengthTier.Empty, empty.strength)

        val weak = AuthValidation.validateSignUpPassword("preluv123")
        assertFalse(weak.isValid)
        assertEquals(PasswordStrengthTier.Weak, weak.strength)

        val suggested = AuthValidation.validateSignUpPassword("PrLv-84kM-29xA")
        assertTrue(suggested.isValid)
        assertEquals(PasswordStrengthTier.Strong, suggested.strength)
        assertNull(suggested.errorMessage)
    }

    @Test
    fun auth2PendingListingCheckWarnsWhenUnavailableAndResumesWhenAvailable() = runTest(testDispatcher) {
        val sessionProvider = FakeAuthSessionProvider(
            initialState = AuthSessionState(
                isAuthenticated = true,
                isGuest = false,
                userId = "user-1",
                email = "bella.ub@student.ac.id",
                homeDistrictCode = DistrictOption.LOWOKWARU.code,
                pendingAction = PendingAuthAction(
                    targetRoute = PreLuvRoutes.buyerDetail("listing-reserved"),
                    listingId = "listing-reserved",
                ),
            ),
            listingStatuses = mutableMapOf(
                "listing-reserved" to AvailabilityStatus.RESERVED,
                "listing-open" to AvailabilityStatus.AVAILABLE,
            ),
        )
        val repository = SupabaseAuthRepository(
            config = SupabaseConfig("", "", ""),
            sessionProvider = sessionProvider,
            clientProvider = { null },
        )
        val viewModel = AuthViewModel(repository = repository, sessionProvider = sessionProvider)

        viewModel.resumePendingActionFromRecovery()

        val reservedState = viewModel.uiState.value
        assertNotNull(reservedState.pendingActionWarning)
        assertTrue(reservedState.pendingActionWarning!!.contains("Dipesan"))
        assertNotNull(sessionProvider.sessionState.value.pendingAction)

        sessionProvider.setPendingAction(
            PendingAuthAction(
                targetRoute = PreLuvRoutes.buyerDetail("listing-open"),
                listingId = "listing-open",
            ),
        )
        val emittedEvents = mutableListOf<AuthNavigationEvent>()
        val collectJob = launch(testDispatcher) {
            viewModel.events.collect { emittedEvents.add(it) }
        }

        viewModel.resumePendingActionFromRecovery()
        collectJob.cancel()

        assertNull(viewModel.uiState.value.pendingActionWarning)
        assertNull(sessionProvider.sessionState.value.pendingAction)
        val nav = emittedEvents.firstOrNull() as? AuthNavigationEvent.NavigateTo
        assertEquals(PreLuvRoutes.buyerDetail("listing-open"), nav?.route)
    }

    @Test
    fun auth3DistrictSelectionSupportsAllFiveMalangDistrictsAndPersistsToSession() = runTest(testDispatcher) {
        val sessionProvider = DefaultAuthSessionProvider(clientProvider = { null })
        val repository = SupabaseAuthRepository(
            config = SupabaseConfig("", "", ""),
            sessionProvider = sessionProvider,
            clientProvider = { null },
        )
        val profileViewModel = ProfileViewModel(
            repository = repository,
            sessionProvider = sessionProvider,
        )

        assertEquals(5, profileViewModel.uiState.value.districts.size)
        assertEquals(
            listOf(
                DistrictOption.LOWOKWARU,
                DistrictOption.KLOJEN,
                DistrictOption.SUKUN,
                DistrictOption.BLIMBING,
                DistrictOption.KEDUNGKANDANG,
            ),
            profileViewModel.uiState.value.districts.map { it.option },
        )

        profileViewModel.selectDistrict(DistrictOption.KLOJEN)
        assertEquals(DistrictOption.KLOJEN, profileViewModel.uiState.value.selectedDistrict)

        val navEventDeferred = mutableListOf<AuthNavigationEvent>()
        val job = launch(testDispatcher) {
            navEventDeferred.add(profileViewModel.events.first())
        }
        profileViewModel.saveDistrictAndStart()
        job.join()

        assertEquals("klojen", sessionProvider.sessionState.value.homeDistrictCode)
        assertEquals("klojen", profileViewModel.uiState.value.lastSavedDistrictCode)
        val nav = navEventDeferred.firstOrNull() as? AuthNavigationEvent.NavigateTo
        assertEquals(PreLuvRoutes.BUYER_HOME, nav?.route)
    }

    @Test
    fun offlineSignUpReturnsConfirmationFeedbackAndRecoveryLinkSucceeds() = runTest(testDispatcher) {
        val sessionProvider = DefaultAuthSessionProvider(clientProvider = { null })
        val repository = SupabaseAuthRepository(
            config = SupabaseConfig("", "", ""),
            sessionProvider = sessionProvider,
            clientProvider = { null },
        )
        val viewModel = AuthViewModel(repository = repository, sessionProvider = sessionProvider)

        viewModel.onSignUpNameChange("Bella Putri")
        viewModel.onSignUpEmailChange("bella.ub@student.ac.id")
        viewModel.onSignUpPasswordChange("PrLv-84kM-29xA")
        viewModel.submitEmailSignUp()

        val afterSignUp = viewModel.uiState.value
        assertNotNull(afterSignUp.signUpConfirmationMessage)
        assertEquals("bella.ub@student.ac.id", afterSignUp.recoveryEmail)

        viewModel.onRecoveryModeChange(RecoveryRequestMode.PASSWORD_RESET)
        viewModel.submitRecoveryLink()

        assertNotNull(viewModel.uiState.value.recoveryStatusMessage)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun googleOAuthCallbackResumesPostAuthRoutingWhenSessionAuthenticates() = runTest(testDispatcher) {
        val sessionProvider = FakeAuthSessionProvider(
            initialState = AuthSessionState(),
            listingStatuses = mutableMapOf(),
        )
        val repository = object : AuthRepository {
            override val isSupabaseConfigured: Boolean = true
            override suspend fun signInWithEmail(email: String, password: String): Result<AuthSessionState> =
                Result.failure(UnsupportedOperationException())

            override suspend fun signUpWithEmail(
                fullName: String,
                email: String,
                password: String,
            ): Result<SignUpOutcome> = Result.failure(UnsupportedOperationException())

            override suspend fun signInWithGoogle(idToken: String?): Result<GoogleAuthOutcome> =
                Result.success(
                    GoogleAuthOutcome(
                        launchedOAuth = true,
                        session = null,
                        oAuthUrl = null,
                        message = "Mengalihkan ke masuk Google.",
                    ),
                )

            override suspend fun sendRecoveryLink(
                email: String,
                mode: RecoveryRequestMode,
            ): Result<String> = Result.failure(UnsupportedOperationException())

            override suspend fun updateHomeDistrict(district: DistrictOption): Result<AuthSessionState> =
                Result.failure(UnsupportedOperationException())

            override suspend fun verifyPendingListingAvailability(listingId: String): Result<PendingListingPreview> =
                Result.failure(UnsupportedOperationException())

            override suspend fun refreshSession(): Result<AuthSessionState> =
                sessionProvider.refreshSession()

            override suspend fun signOut(): Result<Unit> =
                sessionProvider.signOut()
        }
        val viewModel = AuthViewModel(repository = repository, sessionProvider = sessionProvider)
        val emittedEvents = mutableListOf<AuthNavigationEvent>()
        val collectJob = launch(testDispatcher) {
            viewModel.events.collect { emittedEvents.add(it) }
        }

        viewModel.triggerGoogleSignIn()

        assertNull(viewModel.uiState.value.errorMessage)
        assertTrue(emittedEvents.none { it is AuthNavigationEvent.OpenOAuthUrl })

        sessionProvider.emitSession(
            AuthSessionState(
                isAuthenticated = true,
                isGuest = false,
                userId = "google-user-1",
                email = "kevin.ub@student.ac.id",
                displayName = "Kevin",
                homeDistrictCode = null,
                emailVerified = true,
            ),
        )
        collectJob.cancel()

        assertFalse(viewModel.uiState.value.isGoogleLoading)
        assertNull(viewModel.uiState.value.errorMessage)
        val nav = emittedEvents.lastOrNull() as? AuthNavigationEvent.NavigateTo
        assertEquals(PreLuvRoutes.DISTRICT_PICKER, nav?.route)
    }

    private class FakeAuthSessionProvider(
        initialState: AuthSessionState,
        private val listingStatuses: MutableMap<String, AvailabilityStatus>,
    ) : AuthSessionProvider {
        private val _sessionState = MutableStateFlow(initialState)
        override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

        fun emitSession(state: AuthSessionState) {
            _sessionState.value = state
        }

        override suspend fun refreshSession(): Result<AuthSessionState> =
            Result.success(_sessionState.value)

        override suspend fun checkListingAvailability(listingId: String): Result<AvailabilityStatus> =
            Result.success(listingStatuses[listingId] ?: AvailabilityStatus.ARCHIVED)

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
            val current = _sessionState.value.pendingAction
            if (current != null) {
                _sessionState.update { it.copy(pendingAction = null) }
            }
            return current
        }

        override suspend fun signOut(): Result<Unit> {
            _sessionState.value = AuthSessionState()
            return Result.success(Unit)
        }
    }
}
