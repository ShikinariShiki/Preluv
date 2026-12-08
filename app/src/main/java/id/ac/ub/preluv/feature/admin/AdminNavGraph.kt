package id.ac.ub.preluv.feature.admin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.LocalAppPreferences
import id.ac.ub.preluv.core.session.PendingAuthAction
import id.ac.ub.preluv.core.session.UserPreferredMode
import id.ac.ub.preluv.navigation.ModuleGraphContributor
import id.ac.ub.preluv.navigation.PreLuvRoutes
import id.ac.ub.preluv.navigation.navigateToBottomTab

/**
 * Wires all Modul 3 Admin, Profile, and Safety screens and overlays into PreLuvNavHost.
 */
val AdminGraphContributor: ModuleGraphContributor = { navController, sessionProvider ->
    buildAdminGraph(
        navController = navController,
        sessionProvider = sessionProvider,
    )
}

fun NavGraphBuilder.buildAdminGraph(
    navController: NavHostController,
    sessionProvider: AuthSessionProvider,
    repositoryOverride: AdminRepository? = null,
) {
    composable(PreLuvRoutes.ADMIN_DASHBOARD) {
        val viewModel = rememberAdminViewModel(sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        AdminDashboardScreen(
            uiState = uiState,
            onNavigateTab = { tab ->
                navController.navigateToBottomTab(
                    tab = tab,
                    isAuthenticated = uiState.isAuthenticated,
                    isAdmin = uiState.isAdmin,
                    onRequireAuth = { pending ->
                        sessionProvider.setPendingAction(pending)
                        navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                    },
                    onReselectCurrentTab = viewModel::refreshAll,
                )
            },
            onOpenCategories = { navController.navigate(PreLuvRoutes.ADMIN_CATEGORIES) },
            onOpenModerationQueue = { navController.navigate(PreLuvRoutes.ADMIN_MODERATION) },
            onOpenReportsQueue = { navController.navigate(PreLuvRoutes.ADMIN_REPORTS) },
            onOpenBlocksAndAccount = { navController.navigate(PreLuvRoutes.ADMIN_BLOCKS) },
            onOpenAuth = { navController.navigate(PreLuvRoutes.AUTH_WELCOME) },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        AdminModuleOverlays(
            viewModel = viewModel,
            uiState = uiState,
            onSignedOut = { navigateAfterSignOut(navController) },
        )
    }

    composable(PreLuvRoutes.ADMIN_CATEGORIES) {
        val viewModel = rememberAdminViewModel(sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        AdminCategoriesScreen(
            uiState = uiState,
            onBack = { navController.popBackStack() },
            onOpenCreateCategory = viewModel::openCreateCategorySheet,
            onOpenEditCategory = viewModel::openEditCategorySheet,
            onOpenDeactivateDialog = viewModel::openDeactivateCategoryDialog,
            onReactivateCategory = viewModel::reactivateCategory,
            onDismissFeedback = viewModel::dismissFeedback,
        )
        AdminModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(PreLuvRoutes.ADMIN_MODERATION) {
        val viewModel = rememberAdminViewModel(sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        AdminModerationQueueScreen(
            uiState = uiState,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onBack = { navController.popBackStack() },
            onSelectFilter = viewModel::selectModerationFilter,
            onOpenDetail = { listingId ->
                navController.navigate(PreLuvRoutes.adminModerationDetail(listingId))
            },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        AdminModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(
        route = PreLuvRoutes.ADMIN_MODERATION_DETAIL,
        arguments = listOf(navArgument("listingId") { type = NavType.StringType }),
    ) { backStackEntry ->
        val listingId = backStackEntry.arguments?.getString("listingId").orEmpty()
        val viewModel = rememberAdminViewModel(sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        AdminModerationDetailScreen(
            listingId = listingId,
            uiState = uiState,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onBack = { navController.popBackStack() },
            onApprove = { id ->
                viewModel.approveProduct(id) {
                    navController.popBackStack()
                }
            },
            onOpenRejectSheet = { item ->
                viewModel.openModerationNoteSheet(
                    listingId = item.listingId,
                    productTitle = item.product.title,
                    targetStatus = ModerationStatus.REJECTED,
                )
            },
            onOpenHideSheet = { item ->
                viewModel.openModerationNoteSheet(
                    listingId = item.listingId,
                    productTitle = item.product.title,
                    targetStatus = ModerationStatus.HIDDEN,
                )
            },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        AdminModuleOverlays(
            viewModel = viewModel,
            uiState = uiState,
            onModerationCompleted = { navController.popBackStack() },
        )
    }

    composable(PreLuvRoutes.ADMIN_REPORTS) {
        val viewModel = rememberAdminViewModel(sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        AdminReportsQueueScreen(
            uiState = uiState,
            onBack = { navController.popBackStack() },
            onSelectFilter = viewModel::selectReportFilter,
            onOpenResolveSheet = viewModel::openReportResolutionSheet,
            onJumpToModerationDetail = { listingId ->
                navController.navigate(PreLuvRoutes.adminModerationDetail(listingId))
            },
            onJumpToBlockAccount = { targetId, targetName ->
                viewModel.openBlockAccountDialog(targetId, targetName)
                navController.navigate(PreLuvRoutes.ADMIN_BLOCKS)
            },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        AdminModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(PreLuvRoutes.ACCOUNT_HOME) {
        val viewModel = rememberAdminViewModel(sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val appPreferences = LocalAppPreferences.current
        val prefsState by appPreferences.state.collectAsStateWithLifecycle()

        ProfileHomeScreen(
            uiState = uiState,
            onNavigateTab = { tab ->
                navController.navigateToBottomTab(
                    tab = tab,
                    isAuthenticated = uiState.isAuthenticated,
                    isAdmin = uiState.isAdmin,
                    onRequireAuth = { pending ->
                        sessionProvider.setPendingAction(pending)
                        navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                    },
                )
            },
            onOpenAuth = { navController.navigate(PreLuvRoutes.AUTH_WELCOME) },
            onOpenManageProfile = viewModel::openManageProfileSheet,
            onUploadAvatar = { bytes ->
                viewModel.uploadProfileAvatar(bytes) { publicUrl ->
                    uiState.currentUserId?.let { uid ->
                        appPreferences.setAvatarUrl(uid, publicUrl)
                    }
                }
            },
            onOpenSecurityAndBlocks = { navController.navigate(PreLuvRoutes.ADMIN_BLOCKS) },
            onOpenNotifications = viewModel::openNotificationsSheet,
            onOpenAbout = viewModel::openAboutPreLuvSheet,
            onOpenThemePicker = viewModel::openThemePickerSheet,
            onOpenCodAppointments = {
                val target = if (prefsState.preferredMode == UserPreferredMode.SELLER &&
                    navController.graph.findNode(PreLuvRoutes.SELLER_ORDERS) != null
                ) {
                    PreLuvRoutes.SELLER_ORDERS
                } else {
                    PreLuvRoutes.BUYER_CHAT_LIST
                }
                if (!uiState.isAuthenticated) {
                    sessionProvider.setPendingAction(PendingAuthAction(targetRoute = target))
                    navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                } else if (navController.graph.findNode(target) != null) {
                    navController.navigate(target) {
                        launchSingleTop = true
                    }
                }
            },
            onOpenHelpCenter = viewModel::openHelpCenterSheet,
            onOpenAdminDashboard = { navController.navigate(PreLuvRoutes.ADMIN_DASHBOARD) },
            onOpenDeletionScreen = { navController.navigate(PreLuvRoutes.ADMIN_DELETION) },
            onOpenSignOutConfirm = viewModel::openSignOutConfirmDialog,
            onDismissFeedback = viewModel::dismissFeedback,
        )
        AdminModuleOverlays(
            viewModel = viewModel,
            uiState = uiState,
            onSignedOut = { navigateAfterSignOut(navController) },
        )
    }

    composable(PreLuvRoutes.ADMIN_BLOCKS) {
        val viewModel = rememberAdminViewModel(sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        AdminAccountAndBlocksScreen(
            uiState = uiState,
            showBottomNav = false,
            onBack = { navController.popBackStack() },
            onNavigateTab = {},
            onOpenAdminDashboard = { navController.navigate(PreLuvRoutes.ADMIN_DASHBOARD) },
            onOpenAuth = { navController.navigate(PreLuvRoutes.AUTH_WELCOME) },
            onSignOut = {
                viewModel.signOut {
                    navigateAfterSignOut(navController)
                }
            },
            onOpenBlockDialog = { viewModel.openBlockAccountDialog() },
            onUnblock = viewModel::unblockAccount,
            onOpenDeletionScreen = { navController.navigate(PreLuvRoutes.ADMIN_DELETION) },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        AdminModuleOverlays(
            viewModel = viewModel,
            uiState = uiState,
            onSignedOut = { navigateAfterSignOut(navController) },
        )
    }

    composable(PreLuvRoutes.ADMIN_DELETION) {
        val viewModel = rememberAdminViewModel(sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        AdminAccountDeletionScreen(
            uiState = uiState,
            onBack = { navController.popBackStack() },
            onOpenConfirmDialog = viewModel::openDeletionConfirmDialog,
            onDismissFeedback = viewModel::dismissFeedback,
        )
        AdminModuleOverlays(viewModel = viewModel, uiState = uiState)
    }
}

private fun navigateAfterSignOut(navController: NavHostController) {
    val destination = if (navController.graph.findNode(PreLuvRoutes.ONBOARDING) != null) {
        PreLuvRoutes.ONBOARDING
    } else {
        PreLuvRoutes.AUTH_WELCOME
    }
    navController.navigate(destination) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
private fun rememberAdminViewModel(
    sessionProvider: AuthSessionProvider,
    repositoryOverride: AdminRepository?,
): AdminViewModel {
    val repo = remember(sessionProvider, repositoryOverride) {
        repositoryOverride ?: DefaultAdminRepository.create(sessionProvider = sessionProvider)
    }
    val factory = remember(repo, sessionProvider) {
        AdminViewModelFactory(
            repository = repo,
            sessionProvider = sessionProvider,
        )
    }
    return viewModel(factory = factory)
}

@Composable
private fun AdminModuleOverlays(
    viewModel: AdminViewModel,
    uiState: AdminUiState,
    onModerationCompleted: () -> Unit = {},
    onSignedOut: () -> Unit = {},
) {
    AdminOverlayHost(
        overlay = uiState.overlay,
        uiState = uiState,
        isSubmitting = uiState.isSubmitting,
        onDismiss = viewModel::closeOverlay,
        onUpdateCategoryForm = viewModel::updateCategoryForm,
        onSubmitCategoryForm = viewModel::submitCategoryForm,
        onConfirmSoftDeactivateCategory = viewModel::confirmSoftDeactivateCategory,
        onUpdateModerationNote = viewModel::updateModerationNoteText,
        onSubmitModerationNote = { viewModel.submitModerationNote(onModerationCompleted) },
        onUpdateReportResolution = viewModel::updateReportResolutionText,
        onSubmitReportResolution = viewModel::submitReportResolution,
        onSelectBlockTarget = viewModel::selectBlockTarget,
        onConfirmBlockAccount = viewModel::confirmBlockAccount,
        onConfirmDeletionRequest = viewModel::confirmDeletionRequest,
        onUpdateManageProfile = viewModel::updateManageProfileForm,
        onSaveManageProfile = viewModel::saveManageProfile,
        onToggleNotification = viewModel::toggleNotificationSetting,
        onConfirmSignOut = { viewModel.signOut(onSignedOut = onSignedOut) },
    )
}
