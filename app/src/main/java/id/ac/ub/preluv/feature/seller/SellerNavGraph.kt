package id.ac.ub.preluv.feature.seller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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

/**
 * Registers all Modul 1 Seller screens onto the shared PreLuv NavGraphBuilder
 * using a lifecycle-aware shared SellerViewModel.
 */
val SellerGraphContributor: ModuleGraphContributor = { navController, sessionProvider ->
    buildSellerGraph(
        navController = navController,
        sessionProvider = sessionProvider,
    )
}

fun NavGraphBuilder.buildSellerGraph(
    navController: NavHostController,
    sessionProvider: AuthSessionProvider,
    repositoryOverride: SellerDataSource? = null,
) {
    composable(PreLuvRoutes.SELLER_HOME) { entry ->
        val sellerViewModel = sharedSellerViewModel(navController, entry, sessionProvider, repositoryOverride)
        val session by sessionProvider.sessionState.collectAsStateWithLifecycle()

        LaunchedEffect(session.userId, session.isAuthenticated) {
            sellerViewModel.loadSellerData()
        }

        SellerScreen(
            viewModel = sellerViewModel,
            session = session,
            onAddProduct = {
                sellerViewModel.resetForm()
                navController.navigate(PreLuvRoutes.SELLER_CREATE)
            },
            onEditProduct = { product ->
                if (sellerViewModel.canEditListing(product)) {
                    sellerViewModel.loadProductForEditById(product.listingId, fallbackProduct = product)
                    navController.navigate(PreLuvRoutes.SELLER_CREATE)
                }
            },
            onContinueDraft = { product ->
                sellerViewModel.loadProductForEditById(product.listingId, fallbackProduct = product)
                navController.navigate(PreLuvRoutes.SELLER_CREATE)
            },
            onManageOrder = {
                sellerViewModel.loadOrdersAndOffers()
                navController.navigate(PreLuvRoutes.SELLER_ORDERS)
            },
            onOpenOffers = {
                sellerViewModel.loadOrdersAndOffers()
                navController.navigate(PreLuvRoutes.SELLER_OFFERS)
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
                    onReselectCurrentTab = {
                        sellerViewModel.loadSellerData()
                    },
                )
            },
        )
    }

    composable(PreLuvRoutes.SELLER_CREATE) { entry ->
        val sellerViewModel = sharedSellerViewModel(navController, entry, sessionProvider, repositoryOverride)
        SellerProductFormScreen(
            onNext = { navController.navigate(PreLuvRoutes.SELLER_CREATE_SIZE) },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    composable(
        route = PreLuvRoutes.SELLER_EDIT,
        arguments = listOf(navArgument("listingId") { type = NavType.StringType }),
    ) { entry ->
        val listingId = entry.arguments?.getString("listingId").orEmpty()
        val sellerViewModel = sharedSellerViewModel(navController, entry, sessionProvider, repositoryOverride)

        LaunchedEffect(listingId) {
            if (listingId.isNotBlank()) {
                sellerViewModel.loadProductForEditById(listingId)
            }
        }

        SellerProductFormScreen(
            onNext = { navController.navigate(PreLuvRoutes.SELLER_CREATE_SIZE) },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    composable(PreLuvRoutes.SELLER_CREATE_SIZE) { entry ->
        val sellerViewModel = sharedSellerViewModel(navController, entry, sessionProvider, repositoryOverride)
        SellerProductSizeScreen(
            onNext = { navController.navigate(PreLuvRoutes.SELLER_CREATE_PHOTO) },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    composable(PreLuvRoutes.SELLER_CREATE_PHOTO) { entry ->
        val sellerViewModel = sharedSellerViewModel(navController, entry, sessionProvider, repositoryOverride)
        SellerPhotoUploadScreen(
            onNext = { navController.navigate(PreLuvRoutes.SELLER_CREATE_PREVIEW) },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    composable(PreLuvRoutes.SELLER_CREATE_PREVIEW) { entry ->
        val sellerViewModel = sharedSellerViewModel(navController, entry, sessionProvider, repositoryOverride)
        SellerPreviewScreen(
            onNext = {
                val popped = navController.popBackStack(PreLuvRoutes.SELLER_HOME, inclusive = false)
                if (!popped) {
                    navController.navigate(PreLuvRoutes.SELLER_HOME) {
                        launchSingleTop = true
                    }
                }
            },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    composable(PreLuvRoutes.SELLER_ORDERS) { entry ->
        val sellerViewModel = sharedSellerViewModel(navController, entry, sessionProvider, repositoryOverride)
        LaunchedEffect(Unit) {
            sellerViewModel.loadOrdersAndOffers()
        }
        SellerOrdersScreen(
            onBack = { navController.popBackStack() },
            onViewOffers = { navController.navigate(PreLuvRoutes.SELLER_OFFERS) },
            viewModel = sellerViewModel,
        )
    }

    composable(PreLuvRoutes.SELLER_OFFERS) { entry ->
        val sellerViewModel = sharedSellerViewModel(navController, entry, sessionProvider, repositoryOverride)
        LaunchedEffect(Unit) {
            sellerViewModel.loadOrdersAndOffers()
        }
        SellerOffersScreen(
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }
}

@Composable
private fun sharedSellerViewModel(
    navController: NavHostController,
    currentEntry: NavBackStackEntry,
    sessionProvider: AuthSessionProvider,
    repositoryOverride: SellerDataSource?,
): SellerViewModel {
    val owner = remember(currentEntry, navController) {
        runCatching { navController.getBackStackEntry(PreLuvRoutes.SELLER_HOME) }
            .getOrElse { currentEntry }
    }
    val repository = remember(sessionProvider, repositoryOverride) {
        repositoryOverride ?: SellerRepository(sessionProvider = sessionProvider)
    }
    val factory = remember(repository) {
        SellerViewModelFactory(repository = repository)
    }
    return viewModel(viewModelStoreOwner = owner, factory = factory)
}

class SellerViewModelFactory(
    private val repository: SellerDataSource,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SellerViewModel::class.java)) {
            return SellerViewModel(repository = repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
