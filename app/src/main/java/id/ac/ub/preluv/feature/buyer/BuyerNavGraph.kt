package id.ac.ub.preluv.feature.buyer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.navigation.ModuleGraphContributor
import id.ac.ub.preluv.navigation.PreLuvRoutes
import id.ac.ub.preluv.navigation.navigateToBottomTab

object BuyerRoutes {
    const val DEFECT_PHOTO = "buyer/defect/{listingId}"
    const val COD_SUMMARY = "buyer/cod/{agreementId}"
    const val SWAP_PREVIEW = "buyer/swap/{listingId}"

    fun defectPhoto(listingId: String): String = "buyer/defect/$listingId"
    fun codSummary(agreementId: String): String = "buyer/cod/$agreementId"
    fun swapPreview(listingId: String): String = "buyer/swap/$listingId"
}

/**
 * Registers all 8 Modul 2 Buyer screens and 8 overlays onto the shared PreLuv NavGraphBuilder.
 */
val BuyerGraphContributor: ModuleGraphContributor = { navController, sessionProvider ->
    buildBuyerGraph(
        navController = navController,
        sessionProvider = sessionProvider,
    )
}

fun NavGraphBuilder.buildBuyerGraph(
    navController: NavHostController,
    sessionProvider: AuthSessionProvider,
    repositoryOverride: BuyerRepository? = null,
) {
    composable(PreLuvRoutes.BUYER_HOME) { entry ->
        val viewModel = sharedBuyerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val session by sessionProvider.sessionState.collectAsStateWithLifecycle()
        BuyerNavigationCollector(navController = navController, viewModel = viewModel)

        BuyerCatalogScreen(
            uiState = uiState,
            showAdminTab = session.isAdmin,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onSelectCategory = viewModel::selectCategoryChip,
            onOpenFilterSheet = viewModel::openFilterSheet,
            onResetFilters = viewModel::resetFilters,
            onOpenTourGuide = { viewModel.openTourGuide(1) },
            onOpenFavorites = { navController.navigate(PreLuvRoutes.BUYER_FAVORITES) },
            onOpenDetail = { listingId ->
                navController.navigate(PreLuvRoutes.buyerDetail(listingId))
            },
            onToggleFavorite = viewModel::onToggleFavorite,
            onNavigateTab = { tab ->
                navController.navigateToBottomTab(
                    tab = tab,
                    isAuthenticated = session.isAuthenticated,
                    isAdmin = session.isAdmin,
                    onRequireAuth = { pending ->
                        sessionProvider.setPendingAction(pending)
                        navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                    },
                    onReselectCurrentTab = viewModel::refreshAll,
                )
            },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        BuyerModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(
        route = PreLuvRoutes.BUYER_DETAIL,
        arguments = listOf(navArgument("listingId") { type = NavType.StringType }),
    ) { entry ->
        val listingId = entry.arguments?.getString("listingId").orEmpty()
        val viewModel = sharedBuyerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        BuyerNavigationCollector(navController = navController, viewModel = viewModel)

        LaunchedEffect(listingId) {
            if (listingId.isNotBlank()) {
                viewModel.loadItemDetail(listingId)
            }
        }

        BuyerItemDetailScreen(
            listingId = listingId,
            uiState = uiState,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onBack = { navController.popBackStack() },
            onToggleFavorite = viewModel::onToggleFavorite,
            onOpenDefectPhoto = { id ->
                navController.navigate(BuyerRoutes.defectPhoto(id))
            },
            onOpenChat = viewModel::openChatFromDetail,
            onOpenOfferSheet = viewModel::openOfferSheetForDetail,
            onOpenReportSheet = { detail ->
                viewModel.openReportListingSheet(detail.listingId, detail.product.title)
            },
            onOpenSwapPreview = { id ->
                navController.navigate(BuyerRoutes.swapPreview(id))
            },
            onManageOwnListing = { id ->
                val editRoute = PreLuvRoutes.sellerEdit(id)
                if (navController.graph.findNode(PreLuvRoutes.SELLER_EDIT) != null) {
                    navController.navigate(editRoute)
                } else {
                    navController.navigate(PreLuvRoutes.SELLER_HOME)
                }
            },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        BuyerModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(
        route = BuyerRoutes.DEFECT_PHOTO,
        arguments = listOf(navArgument("listingId") { type = NavType.StringType }),
    ) { entry ->
        val listingId = entry.arguments?.getString("listingId").orEmpty()
        val viewModel = sharedBuyerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        BuyerNavigationCollector(navController = navController, viewModel = viewModel)

        LaunchedEffect(listingId) {
            if (uiState.selectedDetail?.listingId != listingId && listingId.isNotBlank()) {
                viewModel.loadItemDetail(listingId)
            }
        }

        BuyerDefectPhotoScreen(
            listingId = listingId,
            uiState = uiState,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onBack = { navController.popBackStack() },
            onOpenReport = { detail ->
                viewModel.openReportListingSheet(detail.listingId, detail.product.title)
            },
        )
        BuyerModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(PreLuvRoutes.BUYER_FAVORITES) { entry ->
        val viewModel = sharedBuyerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val session by sessionProvider.sessionState.collectAsStateWithLifecycle()
        BuyerNavigationCollector(navController = navController, viewModel = viewModel)

        LaunchedEffect(Unit) {
            viewModel.refreshAll()
        }

        BuyerFavoritesScreen(
            uiState = uiState,
            showAdminTab = session.isAdmin,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onBack = { navController.popBackStack() },
            onOpenDetail = { id ->
                navController.navigate(PreLuvRoutes.buyerDetail(id))
            },
            onRemoveFavorite = viewModel::removeFavorite,
            onNavigateTab = { tab ->
                navController.navigateToBottomTab(
                    tab = tab,
                    isAuthenticated = session.isAuthenticated,
                    isAdmin = session.isAdmin,
                    onRequireAuth = { pending ->
                        sessionProvider.setPendingAction(pending)
                        navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                    },
                    onReselectCurrentTab = viewModel::refreshAll,
                )
            },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        BuyerModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(PreLuvRoutes.BUYER_CHAT_LIST) { entry ->
        val viewModel = sharedBuyerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val session by sessionProvider.sessionState.collectAsStateWithLifecycle()
        BuyerNavigationCollector(navController = navController, viewModel = viewModel)

        LaunchedEffect(Unit) {
            viewModel.refreshAll()
        }

        BuyerChatListScreen(
            uiState = uiState,
            showAdminTab = session.isAdmin,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onOpenThread = { convId ->
                navController.navigate(PreLuvRoutes.buyerChat(convId))
            },
            onOpenCod = { agreementId ->
                navController.navigate(BuyerRoutes.codSummary(agreementId))
            },
            onNavigateTab = { tab ->
                navController.navigateToBottomTab(
                    tab = tab,
                    isAuthenticated = session.isAuthenticated,
                    isAdmin = session.isAdmin,
                    onRequireAuth = { pending ->
                        sessionProvider.setPendingAction(pending)
                        navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                    },
                    onReselectCurrentTab = viewModel::refreshAll,
                )
            },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        BuyerModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(
        route = PreLuvRoutes.BUYER_CHAT,
        arguments = listOf(navArgument("conversationId") { type = NavType.StringType }),
    ) { entry ->
        val conversationId = entry.arguments?.getString("conversationId").orEmpty()
        val viewModel = sharedBuyerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        BuyerNavigationCollector(navController = navController, viewModel = viewModel)

        LaunchedEffect(conversationId) {
            if (conversationId.isNotBlank()) {
                viewModel.loadConversation(conversationId)
            }
        }

        BuyerChatScreen(
            uiState = uiState,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onBack = { navController.popBackStack() },
            onInputChange = viewModel::updateChatInput,
            onSendMessage = viewModel::sendChatMessage,
            onRetryMessage = viewModel::retryFailedMessage,
            onOpenOfferSheet = { viewModel.openOfferSheetFromChat() },
            onCancelOffer = viewModel::cancelOffer,
            onOpenCodSummary = { agreementId ->
                navController.navigate(BuyerRoutes.codSummary(agreementId))
            },
            onOpenReportSheet = viewModel::openReportListingSheet,
            onDismissFeedback = viewModel::dismissFeedback,
        )
        BuyerModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(
        route = BuyerRoutes.COD_SUMMARY,
        arguments = listOf(navArgument("agreementId") { type = NavType.StringType }),
    ) { entry ->
        val agreementId = entry.arguments?.getString("agreementId").orEmpty()
        val viewModel = sharedBuyerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        BuyerNavigationCollector(navController = navController, viewModel = viewModel)

        LaunchedEffect(agreementId) {
            if (agreementId.isNotBlank()) {
                viewModel.loadCodSummary(agreementId)
            }
        }

        BuyerCodSummaryScreen(
            agreementId = agreementId,
            uiState = uiState,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onBack = { navController.popBackStack() },
            onConfirmCompleted = viewModel::confirmCodCompleted,
            onOpenCancelDialog = viewModel::openCancelCodDialog,
            onOpenPaymentSim = { summary ->
                viewModel.openPaymentSimulationSheet(
                    listingId = summary.product.listingId,
                    productTitle = summary.product.title,
                    amountIdr = summary.agreement.agreedPriceIdr,
                    coverPhotoPath = summary.coverPhoto?.objectPath,
                )
            },
            onDismissFeedback = viewModel::dismissFeedback,
        )
        BuyerModuleOverlays(viewModel = viewModel, uiState = uiState)
    }

    composable(
        route = BuyerRoutes.SWAP_PREVIEW,
        arguments = listOf(navArgument("listingId") { type = NavType.StringType }),
    ) { entry ->
        val listingId = entry.arguments?.getString("listingId").orEmpty()
        val viewModel = sharedBuyerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        BuyerNavigationCollector(navController = navController, viewModel = viewModel)

        BuyerSwapScreen(
            targetListingId = listingId,
            uiState = uiState,
            resolvePhotoUrl = viewModel::resolvePhotoUrl,
            onBack = { navController.popBackStack() },
            onSelectCandidate = viewModel::selectSwapCandidate,
            onSendProposalToChat = viewModel::sendSwapProposalToChat,
        )
        BuyerModuleOverlays(viewModel = viewModel, uiState = uiState)
    }
}

@Composable
private fun sharedBuyerViewModel(
    navController: NavHostController,
    currentEntry: NavBackStackEntry,
    sessionProvider: AuthSessionProvider,
    repositoryOverride: BuyerRepository?,
): BuyerViewModel {
    val owner = remember(currentEntry, navController) {
        runCatching { navController.getBackStackEntry(PreLuvRoutes.BUYER_HOME) }
            .getOrElse { currentEntry }
    }
    val repository = remember(sessionProvider, repositoryOverride) {
        repositoryOverride ?: DefaultBuyerRepository.create(sessionProvider = sessionProvider)
    }
    val factory = remember(repository, sessionProvider) {
        BuyerViewModelFactory(
            repository = repository,
            sessionProvider = sessionProvider,
        )
    }
    return viewModel(viewModelStoreOwner = owner, factory = factory)
}

@Composable
private fun BuyerNavigationCollector(
    navController: NavHostController,
    viewModel: BuyerViewModel,
) {
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is BuyerNavigationEvent.NavigateTo -> {
                    navController.navigate(event.route) {
                        launchSingleTop = true
                    }
                }
                BuyerNavigationEvent.RequireAuthGateway -> {
                    navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                }
            }
        }
    }
}

@Composable
private fun BuyerModuleOverlays(
    viewModel: BuyerViewModel,
    uiState: BuyerUiState,
) {
    BuyerOverlayHost(
        overlay = uiState.overlay,
        categories = uiState.categories,
        isSubmitting = uiState.isSubmitting,
        resolvePhotoUrl = viewModel::resolvePhotoUrl,
        onDismiss = viewModel::closeOverlay,
        onSetTourStep = viewModel::setTourStep,
        onUpdateFilterDraft = viewModel::updateFilterDraft,
        onApplyFilterSheet = viewModel::applyFilterSheet,
        onResetFilters = viewModel::resetFilters,
        onUpdateOfferSheet = viewModel::updateOfferSheet,
        onSubmitOfferSheet = viewModel::submitOfferSheet,
        onUpdatePaymentSim = viewModel::updatePaymentSimulation,
        onUpdateReportSheet = viewModel::updateReportSheet,
        onSubmitReportSheet = viewModel::submitReportListing,
        onUpdateCancelCodReason = viewModel::updateCancelCodReason,
        onConfirmCancelCod = viewModel::confirmCancelCodDialog,
    )
}

