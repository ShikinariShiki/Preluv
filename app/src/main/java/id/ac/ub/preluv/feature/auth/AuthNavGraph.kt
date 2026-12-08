package id.ac.ub.preluv.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.LocalAppPreferences
import id.ac.ub.preluv.feature.auth.screens.AuthCreateAccountScreen
import id.ac.ub.preluv.feature.auth.screens.AuthLoginScreen
import id.ac.ub.preluv.feature.auth.screens.AuthRecoveryScreen
import id.ac.ub.preluv.feature.auth.screens.DistrictPickerScreen
import id.ac.ub.preluv.feature.auth.screens.OnboardingPagerScreen
import id.ac.ub.preluv.navigation.ModuleGraphContributor
import id.ac.ub.preluv.navigation.PreLuvRoutes
import kotlinx.coroutines.launch

val authGraphContributor: ModuleGraphContributor = { navController, sessionProvider ->
    buildAuthGraph(navController = navController, sessionProvider = sessionProvider)
}

/**
 * Registers Auth & Onboarding routes (Onboarding 3-step pager with Pic 1 Create Account on step 3,
 * direct AUTH_WELCOME/AUTH_SIGNUP mapped to Create Account, Login, Recovery, and Account Setup).
 */
fun NavGraphBuilder.buildAuthGraph(
    navController: NavHostController,
    sessionProvider: AuthSessionProvider,
    repositoryFactory: () -> AuthRepository = { SupabaseAuthRepository(sessionProvider = sessionProvider) },
) {
    composable(PreLuvRoutes.ONBOARDING) { entry ->
        val authViewModel = sharedAuthViewModel(
            navController = navController,
            currentEntry = entry,
            sessionProvider = sessionProvider,
            repositoryFactory = repositoryFactory,
        )
        val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
        val triggerNativeGoogle = rememberGoogleSignInTrigger(authViewModel, uiState.googleWebClientId)
        AuthNavigationCollector(navController = navController, viewModel = authViewModel)

        OnboardingPagerScreen(
            uiState = uiState,
            onPageChanged = authViewModel::setOnboardingPage,
            onSkipToExplore = {
                navController.navigateSafe(
                    route = PreLuvRoutes.BUYER_HOME,
                    popUpToRoute = PreLuvRoutes.ONBOARDING,
                    inclusive = true,
                )
            },
            onContinueWithGoogle = triggerNativeGoogle,
            onFirstNameChange = authViewModel::onSignUpFirstNameChange,
            onLastNameChange = authViewModel::onSignUpLastNameChange,
            onEmailChange = authViewModel::onSignUpEmailChange,
            onPasswordChange = authViewModel::onSignUpPasswordChange,
            onSubmitSignUp = authViewModel::submitEmailSignUp,
            onDirectLogin = {
                navController.navigate(PreLuvRoutes.AUTH_LOGIN)
            },
            onNavigateToRecovery = {
                authViewModel.onRecoveryModeChange(RecoveryRequestMode.RESEND_VERIFICATION)
                navController.navigate(PreLuvRoutes.AUTH_RECOVERY)
            },
        )
    }

    // Old separate Mulai/Masuk gateway removed: AUTH_WELCOME and AUTH_SIGNUP both render Pic 1 Create Account.
    composable(PreLuvRoutes.AUTH_WELCOME) { entry ->
        CreateAccountRoute(
            navController = navController,
            entry = entry,
            sessionProvider = sessionProvider,
            repositoryFactory = repositoryFactory,
        )
    }

    composable(PreLuvRoutes.AUTH_SIGNUP) { entry ->
        CreateAccountRoute(
            navController = navController,
            entry = entry,
            sessionProvider = sessionProvider,
            repositoryFactory = repositoryFactory,
        )
    }

    composable(PreLuvRoutes.AUTH_LOGIN) { entry ->
        val authViewModel = sharedAuthViewModel(
            navController = navController,
            currentEntry = entry,
            sessionProvider = sessionProvider,
            repositoryFactory = repositoryFactory,
        )
        val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
        val triggerNativeGoogle = rememberGoogleSignInTrigger(authViewModel, uiState.googleWebClientId)
        AuthNavigationCollector(navController = navController, viewModel = authViewModel)

        AuthLoginScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
            onContinueWithGoogle = triggerNativeGoogle,
            onEmailChange = authViewModel::onLoginEmailChange,
            onPasswordChange = authViewModel::onLoginPasswordChange,
            onSubmitSignIn = authViewModel::submitEmailSignIn,
            onForgotPasswordClick = {
                authViewModel.onRecoveryModeChange(RecoveryRequestMode.PASSWORD_RESET)
                navController.navigate(PreLuvRoutes.AUTH_RECOVERY)
            },
            onNavigateToSignUp = { navController.navigate(PreLuvRoutes.AUTH_SIGNUP) },
        )
    }

    composable(PreLuvRoutes.AUTH_RECOVERY) { entry ->
        val authViewModel = sharedAuthViewModel(
            navController = navController,
            currentEntry = entry,
            sessionProvider = sessionProvider,
            repositoryFactory = repositoryFactory,
        )
        val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
        AuthNavigationCollector(navController = navController, viewModel = authViewModel)

        AuthRecoveryScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
            onEmailChange = authViewModel::onRecoveryEmailChange,
            onModeChange = authViewModel::onRecoveryModeChange,
            onResendLink = authViewModel::submitRecoveryLink,
            onCheckPendingListing = authViewModel::checkPendingListingStatus,
            onResumePendingAction = authViewModel::resumePendingActionFromRecovery,
            onBackToExplore = {
                navController.navigateSafe(
                    route = PreLuvRoutes.BUYER_HOME,
                    popUpToRoute = PreLuvRoutes.ONBOARDING,
                    inclusive = true,
                )
            },
        )
    }

    composable(PreLuvRoutes.DISTRICT_PICKER) {
        val repository = remember(sessionProvider) { repositoryFactory() }
        val appPreferences = LocalAppPreferences.current
        val profileViewModel: ProfileViewModel = viewModel(
            factory = ProfileViewModel.factory(
                repository = repository,
                sessionProvider = sessionProvider,
            ),
        )
        val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(profileViewModel) {
            profileViewModel.events.collect { event ->
                if (event is AuthNavigationEvent.NavigateTo) {
                    navController.navigateSafe(
                        route = event.route,
                        popUpToRoute = event.popUpToRoute,
                        inclusive = event.inclusive,
                    )
                }
            }
        }

        DistrictPickerScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
            onSelectMode = profileViewModel::selectPreferredMode,
            onSelectDistrict = profileViewModel::selectDistrict,
            onKeepSavedDistrict = { profileViewModel.keepSavedDistrictAndContinue(appPreferences) },
            onLocationDetectionStarted = profileViewModel::onLocationDetectionStarted,
            onLocationDetectionCompleted = profileViewModel::onLocationDetectionCompleted,
            onLocationPermissionDenied = profileViewModel::onLocationPermissionDenied,
            onSaveDistrict = { profileViewModel.saveDistrictAndStart(appPreferences) },
        )
    }
}

@Composable
private fun CreateAccountRoute(
    navController: NavHostController,
    entry: NavBackStackEntry,
    sessionProvider: AuthSessionProvider,
    repositoryFactory: () -> AuthRepository,
) {
    val authViewModel = sharedAuthViewModel(
        navController = navController,
        currentEntry = entry,
        sessionProvider = sessionProvider,
        repositoryFactory = repositoryFactory,
    )
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val triggerNativeGoogle = rememberGoogleSignInTrigger(authViewModel, uiState.googleWebClientId)
    AuthNavigationCollector(navController = navController, viewModel = authViewModel)

    AuthCreateAccountScreen(
        uiState = uiState,
        onBackClick = { navController.popBackStack() },
        onSkipClick = null,
        onContinueWithGoogle = triggerNativeGoogle,
        onFirstNameChange = authViewModel::onSignUpFirstNameChange,
        onLastNameChange = authViewModel::onSignUpLastNameChange,
        onEmailChange = authViewModel::onSignUpEmailChange,
        onPasswordChange = authViewModel::onSignUpPasswordChange,
        onSubmitSignUp = authViewModel::submitEmailSignUp,
        onNavigateToLogin = { navController.navigate(PreLuvRoutes.AUTH_LOGIN) },
        onNavigateToRecovery = {
            authViewModel.onRecoveryModeChange(RecoveryRequestMode.RESEND_VERIFICATION)
            navController.navigate(PreLuvRoutes.AUTH_RECOVERY)
        },
    )
}

@Composable
private fun rememberGoogleSignInTrigger(
    authViewModel: AuthViewModel,
    webClientId: String,
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    return remember(authViewModel, webClientId, context) {
        {
            scope.launch {
                authViewModel.setGoogleLoading(true)
                val outcome = GoogleSignInHelper.requestGoogleIdToken(
                    context = context,
                    webClientId = webClientId,
                )
                authViewModel.onGoogleCredentialOutcome(outcome)
            }
        }
    }
}

@Composable
private fun sharedAuthViewModel(
    navController: NavHostController,
    currentEntry: NavBackStackEntry,
    sessionProvider: AuthSessionProvider,
    repositoryFactory: () -> AuthRepository,
): AuthViewModel {
    val owner = remember(currentEntry, navController) {
        runCatching { navController.getBackStackEntry(PreLuvRoutes.ONBOARDING) }
            .getOrElse { currentEntry }
    }
    val repository = remember(sessionProvider) { repositoryFactory() }
    return viewModel(
        viewModelStoreOwner = owner,
        factory = AuthViewModel.factory(
            repository = repository,
            sessionProvider = sessionProvider,
        ),
    )
}

@Composable
private fun AuthNavigationCollector(
    navController: NavHostController,
    viewModel: AuthViewModel,
) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is AuthNavigationEvent.NavigateTo -> {
                    navController.navigateSafe(
                        route = event.route,
                        popUpToRoute = event.popUpToRoute,
                        inclusive = event.inclusive,
                    )
                }
                is AuthNavigationEvent.OpenOAuthUrl -> {
                    GoogleSignInHelper.launchInAppGoogleOAuth(context, event.url)
                }
            }
        }
    }
}

private fun NavHostController.navigateSafe(
    route: String,
    popUpToRoute: String? = null,
    inclusive: Boolean = false,
) {
    val target = if (
        graph.findNode(route) != null ||
        (route.startsWith("buyer/detail/") && graph.findNode(PreLuvRoutes.BUYER_DETAIL) != null)
    ) {
        route
    } else {
        PreLuvRoutes.BUYER_HOME
    }

    navigate(target) {
        launchSingleTop = true
        val shouldClearGraph = target == PreLuvRoutes.BUYER_HOME ||
            target == PreLuvRoutes.SELLER_HOME ||
            popUpToRoute == PreLuvRoutes.ONBOARDING
        if (shouldClearGraph) {
            popUpTo(graph.id) {
                this.inclusive = true
            }
        } else if (popUpToRoute != null && graph.findNode(popUpToRoute) != null) {
            popUpTo(popUpToRoute) {
                this.inclusive = inclusive
            }
        }
    }
}
