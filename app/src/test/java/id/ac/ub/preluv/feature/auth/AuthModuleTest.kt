package id.ac.ub.preluv.feature.auth

import id.ac.ub.preluv.core.config.SupabaseConfig
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.UserRole
import id.ac.ub.preluv.core.session.AppPreferences
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.core.session.DefaultAuthSessionProvider
import id.ac.ub.preluv.core.session.PendingAuthAction
import id.ac.ub.preluv.core.session.UserPreferredMode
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
    fun passwordStrengthAndSignUpValidationClassifyWeakAndStrongPassphrases() {
        val empty = AuthValidation.validateSignUpPassword("")
        assertFalse(empty.isValid)
        assertEquals(PasswordStrengthTier.Empty, empty.strength)

        val weak = AuthValidation.validateSignUpPassword("preluv123")
        assertFalse(weak.isValid)
        assertEquals(PasswordStrengthTier.Weak, weak.strength)

        val strong = AuthValidation.validateSignUpPassword("Malang!2026Ab")
        assertTrue(strong.isValid)
        assertEquals(PasswordStrengthTier.Strong, strong.strength)
        assertNull(strong.errorMessage)
    }

    @Test
    fun splitFirstAndLastNameSignUpCombinesCleanlyAndValidatesInput() = runTest(testDispatcher) {
        val sessionProvider = DefaultAuthSessionProvider(clientProvider = { null })
        val repository = SupabaseAuthRepository(
            config = SupabaseConfig("", "", ""),
            sessionProvider = sessionProvider,
            clientProvider = { null },
        )
        val viewModel = AuthViewModel(repository = repository, sessionProvider = sessionProvider)

        viewModel.onSignUpFirstNameChange("Raka")
        viewModel.onSignUpLastNameChange("Pratama")
        viewModel.onSignUpEmailChange("raka.ub@student.ac.id")
        viewModel.onSignUpPasswordChange("Malang!2026Ab")
        viewModel.submitEmailSignUp()

        assertEquals("Raka Pratama", viewModel.uiState.value.signUpName)
        assertNull(viewModel.uiState.value.signUpNameError)
        assertEquals("Raka Pratama", sessionProvider.sessionState.value.displayName)
        assertNotNull(viewModel.uiState.value.signUpConfirmationMessage)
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
    fun auth3DistrictSelectionSupportsAllFiveMalangDistrictsAndRolePreference() = runTest(testDispatcher) {
        val sessionProvider = DefaultAuthSessionProvider(clientProvider = { null })
        val repository = SupabaseAuthRepository(
            config = SupabaseConfig("", "", ""),
            sessionProvider = sessionProvider,
            clientProvider = { null },
        )
        val appPreferences = AppPreferences(context = null)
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

        profileViewModel.selectPreferredMode(UserPreferredMode.SELLER)
        profileViewModel.selectDistrict(DistrictOption.KLOJEN)
        assertEquals(DistrictOption.KLOJEN, profileViewModel.uiState.value.selectedDistrict)

        val navEventDeferred = mutableListOf<AuthNavigationEvent>()
        val job = launch(testDispatcher) {
            navEventDeferred.add(profileViewModel.events.first())
        }
        profileViewModel.saveDistrictAndStart(appPreferences)
        job.join()

        assertEquals("klojen", sessionProvider.sessionState.value.homeDistrictCode)
        assertEquals("seller", sessionProvider.sessionState.value.preferredMode)
        assertEquals(UserPreferredMode.SELLER, appPreferences.preferredMode.value)
        assertEquals("klojen", profileViewModel.uiState.value.lastSavedDistrictCode)
        val nav = navEventDeferred.firstOrNull() as? AuthNavigationEvent.NavigateTo
        assertEquals(PreLuvRoutes.SELLER_HOME, nav?.route)
    }

    @Test
    fun cleanSignOutClearsCachedDistrictAndSessionStateCompletely() = runTest(testDispatcher) {
        val sessionProvider = DefaultAuthSessionProvider(clientProvider = { null })
        sessionProvider.updateLocalProfile(
            displayName = "Kevin",
            homeDistrictCode = DistrictOption.BLIMBING.code,
            role = UserRole.USER,
        )
        sessionProvider.updatePreferredMode(UserPreferredMode.BUYER.code)
        sessionProvider.setPendingAction(PendingAuthAction(targetRoute = PreLuvRoutes.SELLER_HOME))

        assertEquals("blimbing", sessionProvider.sessionState.value.homeDistrictCode)

        sessionProvider.signOut().getOrThrow()

        val afterSignOut = sessionProvider.sessionState.value
        assertFalse(afterSignOut.isAuthenticated)
        assertTrue(afterSignOut.isGuest)
        assertNull(afterSignOut.userId)
        assertNull(afterSignOut.email)
        assertNull(afterSignOut.displayName)
        assertNull(afterSignOut.homeDistrictCode)
        assertNull(afterSignOut.preferredMode)
        assertNull(afterSignOut.pendingAction)
    }

    @Test
    fun nativeGoogleCredentialSuccessForwardsTokenAndNonceToAccountSetup() = runTest(testDispatcher) {
        val sessionProvider = FakeAuthSessionProvider(
            initialState = AuthSessionState(),
            listingStatuses = mutableMapOf(),
        )
        var capturedToken: String? = null
        var capturedNonce: String? = null
        val repository = object : AuthRepository {
            override val isSupabaseConfigured: Boolean = true
            override suspend fun signInWithEmail(email: String, password: String): Result<AuthSessionState> =
                Result.failure(UnsupportedOperationException())

            override suspend fun signUpWithEmail(
                fullName: String,
                email: String,
                password: String,
            ): Result<SignUpOutcome> = Result.failure(UnsupportedOperationException())

            override suspend fun signInWithGoogle(
                idToken: String?,
                nonce: String?,
            ): Result<GoogleAuthOutcome> {
                capturedToken = idToken
                capturedNonce = nonce
                val authSession = AuthSessionState(
                    isAuthenticated = true,
                    isGuest = false,
                    userId = "google-id-token-user",
                    email = "kevin@ub.ac.id",
                    displayName = "Kevin",
                    homeDistrictCode = null,
                    emailVerified = true,
                )
                sessionProvider.emitSession(authSession)
                return Result.success(
                    GoogleAuthOutcome(
                        launchedOAuth = false,
                        session = authSession,
                        message = "Berhasil masuk dengan Google.",
                    ),
                )
            }

            override suspend fun sendRecoveryLink(
                email: String,
                mode: RecoveryRequestMode,
            ): Result<String> = Result.failure(UnsupportedOperationException())

            override suspend fun updateHomeDistrict(district: DistrictOption): Result<AuthSessionState> =
                Result.failure(UnsupportedOperationException())

            override suspend fun verifyPendingListingAvailability(listingId: String): Result<PendingListingPreview> =
                Result.failure(UnsupportedOperationException())

            override suspend fun refreshSession(): Result<AuthSessionState> = sessionProvider.refreshSession()
            override suspend fun signOut(): Result<Unit> = sessionProvider.signOut()
        }

        val viewModel = AuthViewModel(repository = repository, sessionProvider = sessionProvider)
        val emittedEvents = mutableListOf<AuthNavigationEvent>()
        val collectJob = launch(testDispatcher) {
            viewModel.events.collect { emittedEvents.add(it) }
        }

        // Cancelled picker clears loading silently with no error
        viewModel.setGoogleLoading(true)
        viewModel.onGoogleCredentialOutcome(GoogleCredentialOutcome.Cancelled)
        assertFalse(viewModel.uiState.value.isGoogleLoading)
        assertNull(viewModel.uiState.value.errorMessage)

        // Successful ID token passes nonce and transitions smoothly to Account Setup
        viewModel.onGoogleCredentialOutcome(
            GoogleCredentialOutcome.Success(
                idToken = "mock-google-jwt",
                rawNonce = "nonce-123",
                displayName = "Kevin",
                email = "kevin@ub.ac.id",
            ),
        )
        collectJob.cancel()

        assertEquals("mock-google-jwt", capturedToken)
        assertEquals("nonce-123", capturedNonce)
        val nav = emittedEvents.lastOrNull() as? AuthNavigationEvent.NavigateTo
        assertEquals(PreLuvRoutes.DISTRICT_PICKER, nav?.route)
    }

    @Test
    fun malangLocationResolverMatchesGeocodedTextAndNearestCoordinates() {
        assertEquals(DistrictOption.LOWOKWARU, MalangLocationResolver.resolveDistrictFromText("Ketawanggede, Lowokwaru, Kota Malang"))
        assertEquals(DistrictOption.KEDUNGKANDANG, MalangLocationResolver.resolveDistrictFromText("Sawojajar, Malang"))
        assertEquals(DistrictOption.SUKUN, MalangLocationResolver.resolveDistrictFromText("Dieng, Pisang Candi"))
        assertEquals(DistrictOption.BLIMBING, MalangLocationResolver.resolveDistrictFromText("Arjosari, Malang"))
        assertEquals(DistrictOption.KLOJEN, MalangLocationResolver.resolveDistrictFromText("Oro-oro Dowo, Klojen"))

        // Coordinate checks across all 5 Malang districts
        assertEquals(DistrictOption.LOWOKWARU, MalangLocationResolver.nearestMalangDistrict(-7.9522, 112.6137))
        assertEquals(DistrictOption.KLOJEN, MalangLocationResolver.nearestMalangDistrict(-7.9826, 112.6308))
        assertEquals(DistrictOption.SUKUN, MalangLocationResolver.nearestMalangDistrict(-8.0010, 112.6180))
        assertEquals(DistrictOption.BLIMBING, MalangLocationResolver.nearestMalangDistrict(-7.9370, 112.6510))
        assertEquals(DistrictOption.KEDUNGKANDANG, MalangLocationResolver.nearestMalangDistrict(-7.9770, 112.6620))

        // Far coordinate outside Kota Malang reports distance > 25 km
        val (_, farDistance) = MalangLocationResolver.nearestMalangDistrictWithDistance(-6.2088, 106.8456)
        assertTrue(farDistance > 25.0)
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
        viewModel.onSignUpPasswordChange("Malang!2026Ab")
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

            override suspend fun signInWithGoogle(
                idToken: String?,
                nonce: String?,
            ): Result<GoogleAuthOutcome> =
                Result.success(
                    GoogleAuthOutcome(
                        launchedOAuth = true,
                        session = null,
                        oAuthUrl = null,
                        message = "Membuka halaman masuk Google.",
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
