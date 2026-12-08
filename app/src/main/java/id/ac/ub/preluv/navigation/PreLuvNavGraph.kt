package id.ac.ub.preluv.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.ac.ub.preluv.core.i18n.LocalPreLuvStrings
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.LocalAppPreferences
import id.ac.ub.preluv.core.session.PendingAuthAction
import id.ac.ub.preluv.feature.buyer.BuyerStubEntry
import id.ac.ub.preluv.feature.seller.buildSellerGraph
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvBrandLockup
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvNavTab
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Function signature used by Auth, Seller, Buyer, and Admin feature modules to register their routes.
 */
typealias ModuleGraphContributor =
    NavGraphBuilder.(navController: NavHostController, sessionProvider: AuthSessionProvider) -> Unit

@Composable
fun PreLuvNavHost(
    sessionProvider: AuthSessionProvider,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = PreLuvRoutes.ONBOARDING,
    authGraphBuilder: ModuleGraphContributor? = null,
    buyerGraphBuilder: ModuleGraphContributor? = null,
    sellerGraphBuilder: ModuleGraphContributor? = null,
    adminGraphBuilder: ModuleGraphContributor? = null,
) {
    val colors = PreLuvColors.current
    val appPreferences = LocalAppPreferences.current

    LaunchedEffect(sessionProvider) {
        val refreshed = sessionProvider.refreshSession().getOrNull() ?: sessionProvider.sessionState.value
        val userId = refreshed.userId
        val hasSetup = !userId.isNullOrBlank() &&
            (appPreferences.hasCompletedSetup(userId) || !refreshed.homeDistrictCode.isNullOrBlank())
        if (refreshed.isAuthenticated && hasSetup) {
            navController.navigate(PreLuvRoutes.BUYER_HOME) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        authGraph(navController, sessionProvider, authGraphBuilder)
        buyerGraph(navController, sessionProvider, buyerGraphBuilder)
        sellerGraph(navController, sessionProvider, sellerGraphBuilder)
        adminGraph(navController, sessionProvider, adminGraphBuilder)
    }
}

fun NavGraphBuilder.authGraph(
    navController: NavHostController,
    sessionProvider: AuthSessionProvider,
    customBuilder: ModuleGraphContributor? = null,
) {
    if (customBuilder != null) {
        customBuilder(navController, sessionProvider)
        return
    }
    composable(PreLuvRoutes.ONBOARDING) {
        val strings = LocalPreLuvStrings.current
        CoreModuleStubScreen(
            badgeText = "PreLuv Malang",
            title = strings.onboardingTitle1,
            description = strings.onboardingBody1,
            primaryActionLabel = strings.continueAsGuest,
            onPrimaryAction = {
                navController.navigate(PreLuvRoutes.BUYER_HOME) {
                    popUpTo(navController.graph.id) { inclusive = true }
                    launchSingleTop = true
                }
            },
            secondaryActionLabel = strings.signInCta,
            onSecondaryAction = { navController.navigate(PreLuvRoutes.AUTH_WELCOME) },
        )
    }
    composable(PreLuvRoutes.AUTH_WELCOME) {
        val strings = LocalPreLuvStrings.current
        CoreModuleStubScreen(
            badgeText = strings.createAccountTitle,
            title = strings.loginTitle,
            description = strings.loginSubtitle,
            primaryActionLabel = strings.continueAsGuest,
            onPrimaryAction = { navController.navigate(PreLuvRoutes.BUYER_HOME) },
            secondaryActionLabel = strings.back,
            onSecondaryAction = { navController.popBackStack() },
        )
    }
}

fun NavGraphBuilder.buyerGraph(
    navController: NavHostController,
    sessionProvider: AuthSessionProvider,
    customBuilder: ModuleGraphContributor? = null,
) {
    if (customBuilder != null) {
        customBuilder(navController, sessionProvider)
        return
    }
    composable(PreLuvRoutes.BUYER_HOME) {
        val session by sessionProvider.sessionState.collectAsStateWithLifecycle()
        BuyerStubEntry(
            session = session,
            onNavigateTab = { tab ->
                navController.navigateToBottomTab(
                    tab = tab,
                    isAuthenticated = session.isAuthenticated,
                    isAdmin = session.isAdmin,
                    onRequireAuth = { pending ->
                        sessionProvider.setPendingAction(pending)
                        navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                    },
                )
            },
            onOpenAuth = { navController.navigate(PreLuvRoutes.AUTH_WELCOME) },
        )
    }
}

fun NavGraphBuilder.sellerGraph(
    navController: NavHostController,
    sessionProvider: AuthSessionProvider,
    customBuilder: ModuleGraphContributor? = null,
) {
    if (customBuilder != null) {
        customBuilder(navController, sessionProvider)
        return
    }
    buildSellerGraph(
        navController = navController,
        sessionProvider = sessionProvider,
    )
}

fun NavGraphBuilder.adminGraph(
    navController: NavHostController,
    sessionProvider: AuthSessionProvider,
    customBuilder: ModuleGraphContributor? = null,
) {
    if (customBuilder != null) {
        customBuilder(navController, sessionProvider)
        return
    }
    composable(PreLuvRoutes.ACCOUNT_HOME) {
        val session by sessionProvider.sessionState.collectAsStateWithLifecycle()
        AccountStubScreen(
            isAdmin = session.isAdmin,
            isAuthenticated = session.isAuthenticated,
            onOpenAdmin = { navController.navigate(PreLuvRoutes.ADMIN_DASHBOARD) },
            onOpenAuth = { navController.navigate(PreLuvRoutes.AUTH_WELCOME) },
            onNavigateTab = { tab ->
                navController.navigateToBottomTab(
                    tab = tab,
                    isAuthenticated = session.isAuthenticated,
                    isAdmin = session.isAdmin,
                    onRequireAuth = { pending ->
                        sessionProvider.setPendingAction(pending)
                        navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                    },
                )
            },
        )
    }
    composable(PreLuvRoutes.ADMIN_DASHBOARD) {
        val strings = LocalPreLuvStrings.current
        CoreModuleStubScreen(
            badgeText = strings.navAdmin,
            title = strings.adminPanelLabel,
            description = strings.brandTagline,
            primaryActionLabel = strings.back,
            onPrimaryAction = { navController.navigate(PreLuvRoutes.BUYER_HOME) },
        )
    }
}

/**
 * Navigates between bottom bar destinations without reloading or flashing when reselecting
 * the current tab. Invokes [onReselectCurrentTab] on reselect except for [PreLuvNavTab.Akun].
 */
fun NavHostController.navigateToBottomTab(
    tab: PreLuvNavTab,
    isAuthenticated: Boolean,
    isAdmin: Boolean,
    onRequireAuth: (PendingAuthAction) -> Unit = {},
    onReselectCurrentTab: () -> Unit = {},
) {
    val destination = when (tab) {
        PreLuvNavTab.Jelajah -> PreLuvRoutes.BUYER_HOME
        PreLuvNavTab.Pesan -> PreLuvRoutes.BUYER_CHAT_LIST
        PreLuvNavTab.Jual -> PreLuvRoutes.SELLER_HOME
        PreLuvNavTab.Akun -> PreLuvRoutes.ACCOUNT_HOME
        PreLuvNavTab.Admin -> if (isAdmin) PreLuvRoutes.ADMIN_DASHBOARD else PreLuvRoutes.ACCOUNT_HOME
    }

    val requiresAuth = tab == PreLuvNavTab.Pesan || tab == PreLuvNavTab.Jual || tab == PreLuvNavTab.Admin
    if (requiresAuth && !isAuthenticated) {
        onRequireAuth(PendingAuthAction(targetRoute = destination))
        return
    }

    val safeDestination = if (destination == PreLuvRoutes.BUYER_CHAT_LIST && graph.findNode(destination) == null) {
        PreLuvRoutes.BUYER_HOME
    } else {
        destination
    }

    if (currentDestination?.route == safeDestination) {
        if (tab != PreLuvNavTab.Akun) {
            onReselectCurrentTab()
        }
        return
    }

    navigate(safeDestination) {
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun CoreModuleStubScreen(
    badgeText: String,
    title: String,
    description: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    val colors = PreLuvColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .padding(PreLuvSpacing.Lg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        PreLuvBrandLockup(showTagline = true)
        Spacer(modifier = Modifier.height(PreLuvSpacing.Xl))
        PreLuvStatusPill(text = badgeText, tone = PreLuvStatusTone.Available)
        Spacer(modifier = Modifier.height(PreLuvSpacing.Md))
        Text(text = title, style = PreLuvTypography.ScreenTitle, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))
        Text(text = description, style = PreLuvTypography.Body, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(PreLuvSpacing.Xl))
        PreLuvButton(
            text = primaryActionLabel,
            onClick = onPrimaryAction,
            fillMaxWidth = true,
            variant = PreLuvButtonVariant.Primary,
        )
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(PreLuvSpacing.Md))
            PreLuvButton(
                text = secondaryActionLabel,
                onClick = onSecondaryAction,
                fillMaxWidth = true,
                variant = PreLuvButtonVariant.Outline,
            )
        }
    }
}

@Composable
private fun AccountStubScreen(
    isAdmin: Boolean,
    isAuthenticated: Boolean,
    onOpenAdmin: () -> Unit,
    onOpenAuth: () -> Unit,
    onNavigateTab: (PreLuvNavTab) -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = LocalPreLuvStrings.current
    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Akun,
                showAdminTab = isAdmin,
                onTabSelected = onNavigateTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(PreLuvSpacing.Lg),
            contentAlignment = Alignment.CenterStart,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
            ) {
                PreLuvStatusPill(
                    text = if (isAuthenticated) strings.activeAccount else strings.guestMode,
                    tone = if (isAuthenticated) PreLuvStatusTone.Available else PreLuvStatusTone.Closed,
                )
                Text(
                    text = strings.profileTitle,
                    style = PreLuvTypography.ScreenTitle,
                    color = colors.textPrimary,
                )
                Text(
                    text = strings.brandTagline,
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
                if (!isAuthenticated) {
                    PreLuvButton(
                        text = strings.signInCta,
                        onClick = onOpenAuth,
                        fillMaxWidth = true,
                    )
                }
                if (isAdmin) {
                    PreLuvButton(
                        text = strings.adminPanelLabel,
                        onClick = onOpenAdmin,
                        fillMaxWidth = true,
                        variant = PreLuvButtonVariant.Dark,
                    )
                }
            }
        }
    }
}
