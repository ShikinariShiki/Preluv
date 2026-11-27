package id.ac.ub.preluv.feature.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.feature.auth.screens.AuthLoginScreen
import id.ac.ub.preluv.feature.auth.screens.AuthRecoveryScreen
import id.ac.ub.preluv.feature.auth.screens.AuthSignUpScreen
import id.ac.ub.preluv.feature.auth.screens.AuthWelcomeScreen
import id.ac.ub.preluv.feature.auth.screens.DistrictPickerScreen
import id.ac.ub.preluv.feature.auth.screens.OnboardingPagerScreen
import id.ac.ub.preluv.navigation.ModuleGraphContributor
import id.ac.ub.preluv.navigation.PreLuvRoutes

val authGraphContributor: ModuleGraphContributor = { navController, sessionProvider ->
    buildAuthGraph(navController = navController, sessionProvider = sessionProvider)
}

/**
 * Registers all 6 Auth & Onboarding routes (ONB-1..3, AUTH-0, AUTH-1, AUTH-2, AUTH-3)
 * onto the shared PreLuv NavGraphBuilder without modifying core navigation files directly.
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

        OnboardingPagerScreen(
            currentPage = uiState.onboardingPage,
            onPageChanged = authViewModel::setOnboardingPage,
            onSkipToExplore = {
                navController.navigateSafe(
                    route = PreLuvRoutes.BUYER_HOME,
                    popUpToRoute = PreLuvRoutes.ONBOARDING,
                    inclusive = true,
                )
            },
            onStartAuthGateway = {
                navController.navigate(PreLuvRoutes.AUTH_WELCOME)
            },
            onDirectLogin = {
                navController.navigate(PreLuvRoutes.AUTH_LOGIN)
            },
        )
    }

    composable(PreLuvRoutes.AUTH_WELCOME) { entry ->
        val authViewModel = sharedAuthViewModel(
            navController = navController,
            currentEntry = entry,
            sessionProvider = sessionProvider,
            repositoryFactory = repositoryFactory,
        )
        val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
        AuthNavigationCollector(navController = navController, viewModel = authViewModel)

        AuthWelcomeScreen(
            isGoogleLoading = uiState.isGoogleLoading,
            errorMessage = uiState.errorMessage,
            onBackClick = { navController.popBackStack() },
            onContinueWithGoogle = { authViewModel.triggerGoogleSignIn() },
            onContinueWithEmail = { navController.navigate(PreLuvRoutes.AUTH_LOGIN) },
            onNavigateToSignUp = { navController.navigate(PreLuvRoutes.AUTH_SIGNUP) },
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
        AuthNavigationCollector(navController = navController, viewModel = authViewModel)

        AuthLoginScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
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

    composable(PreLuvRoutes.AUTH_SIGNUP) { entry ->
        val authViewModel = sharedAuthViewModel(
            navController = navController,
            currentEntry = entry,
            sessionProvider = sessionProvider,
            repositoryFactory = repositoryFactory,
        )
        val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
        AuthNavigationCollector(navController = navController, viewModel = authViewModel)

        AuthSignUpScreen(
            uiState = uiState,
            onBackClick = { navController.popBackStack() },
            onNameChange = authViewModel::onSignUpNameChange,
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
            onSelectDistrict = profileViewModel::selectDistrict,
            onSaveDistrict = profileViewModel::saveDistrictAndStart,
        )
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
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(event.url))
                    runCatching { context.startActivity(intent) }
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
    val target = if (graph.findNode(route) != null || route.startsWith("buyer/detail/") && graph.findNode(PreLuvRoutes.BUYER_DETAIL) != null) {
        route
    } else {
        PreLuvRoutes.BUYER_HOME
    }

    navigate(target) {
        launchSingleTop = true
        if (popUpToRoute != null && graph.findNode(popUpToRoute) != null) {
            popUpTo(popUpToRoute) {
                this.inclusive = inclusive
            }
        }
    }
}
