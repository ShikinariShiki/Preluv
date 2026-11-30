package id.ac.ub.preluv.navigation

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.PendingAuthAction
import id.ac.ub.preluv.feature.buyer.BuyerStubEntry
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import id.ac.ub.preluv.feature.seller.SellerRepository
import id.ac.ub.preluv.feature.seller.SellerScreen
import id.ac.ub.preluv.feature.seller.SellerViewModel
import id.ac.ub.preluv.feature.seller.SellerProductFormScreen
import id.ac.ub.preluv.feature.seller.SellerProductSizeScreen
import id.ac.ub.preluv.feature.seller.SellerPhotoUploadScreen
import id.ac.ub.preluv.feature.seller.SellerPreviewScreen
import id.ac.ub.preluv.feature.seller.SellerOrdersScreen
import id.ac.ub.preluv.feature.seller.SellerOffersScreen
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
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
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
        CoreModuleStubScreen(
            badgeText = "Fase Fondasi",
            title = "PreLuv Kampus Malang",
            description = "Fondasi tema V3, font Allo, dan navigasi modular siap digunakan.",
            primaryActionLabel = "Jelajah Katalog",
            onPrimaryAction = {
                navController.navigate(PreLuvRoutes.BUYER_HOME) {
                    popUpTo(PreLuvRoutes.ONBOARDING) { inclusive = true }
                }
            },
            secondaryActionLabel = "Masuk atau Daftar",
            onSecondaryAction = { navController.navigate(PreLuvRoutes.AUTH_WELCOME) },
        )
    }
    composable(PreLuvRoutes.AUTH_WELCOME) {
        CoreModuleStubScreen(
            badgeText = "Hook Autentikasi",
            title = "Selamat Datang di PreLuv",
            description = "Kaitkan feature/auth ke NavGraphBuilder.authGraph untuk layar Masuk, Daftar, dan Pilih Area.",
            primaryActionLabel = "Lanjut sebagai Tamu",
            onPrimaryAction = { navController.navigate(PreLuvRoutes.BUYER_HOME) },
            secondaryActionLabel = "Kembali",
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

    // Shared SellerViewModel instance for the Seller module (plain instance, not lifecycle aware)
    val sellerViewModel = SellerViewModel(SellerRepository(sessionProvider))

    composable(PreLuvRoutes.SELLER_HOME) {
        val session by sessionProvider.sessionState.collectAsStateWithLifecycle()
        SellerScreen(
            viewModel = sellerViewModel,
            session = session,
            onAddProduct = {
                sellerViewModel.resetForm()
                navController.navigate(PreLuvRoutes.SELLER_CREATE)
            },
            onEditProduct = { product ->
                sellerViewModel.loadProductForEdit(product)
                navController.navigate(PreLuvRoutes.SELLER_CREATE)
            },
            onManageOrder = { navController.navigate(PreLuvRoutes.SELLER_ORDERS) },
            onOpenOffers = { navController.navigate(PreLuvRoutes.SELLER_OFFERS) },
            onNavigateTab = { tab ->
                navController.navigateToBottomTab(
                    tab = tab,
                    isAuthenticated = session.isAuthenticated,
                    isAdmin = session.isAdmin,
                    onRequireAuth = { pending ->
                        sessionProvider.setPendingAction(pending)
                        navController.navigate(PreLuvRoutes.AUTH_WELCOME)
                    }
                )
            }
        )
    }

    // Form Langkah 1 – Jual Pakaian
    composable(PreLuvRoutes.SELLER_CREATE) {
        SellerProductFormScreen(
            onNext = { navController.navigate(PreLuvRoutes.SELLER_CREATE_SIZE) },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    // Form Langkah 2 – Ukuran cm
    composable(PreLuvRoutes.SELLER_CREATE_SIZE) {
        SellerProductSizeScreen(
            onNext = { navController.navigate(PreLuvRoutes.SELLER_CREATE_PHOTO) },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    // Form Langkah 3 – Unggah Foto
    composable(PreLuvRoutes.SELLER_CREATE_PHOTO) {
        SellerPhotoUploadScreen(
            onNext = { navController.navigate(PreLuvRoutes.SELLER_CREATE_PREVIEW) },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    // Form Langkah 4 – Pratinjau & Aturan Konten
    composable(PreLuvRoutes.SELLER_CREATE_PREVIEW) {
        SellerPreviewScreen(
            onNext = {
                navController.popBackStack(PreLuvRoutes.SELLER_HOME, inclusive = false)
            },
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }

    // Kelola Pesanan
    composable(PreLuvRoutes.SELLER_ORDERS) {
        SellerOrdersScreen(
            onBack = { navController.popBackStack() },
            onViewOffers = { navController.navigate(PreLuvRoutes.SELLER_OFFERS) },
            viewModel = sellerViewModel,
        )
    }

    // Tawaran Masuk
    composable(PreLuvRoutes.SELLER_OFFERS) {
        SellerOffersScreen(
            onBack = { navController.popBackStack() },
            viewModel = sellerViewModel,
        )
    }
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
        CoreModuleStubScreen(
            badgeText = "Hook Admin Modul 3",
            title = "Panel Admin PreLuv",
            description = "Kaitkan feature/admin ke NavGraphBuilder.adminGraph untuk kategori, moderasi, laporan, blokir, dan hapus akun.",
            primaryActionLabel = "Kembali ke Beranda",
            onPrimaryAction = { navController.navigate(PreLuvRoutes.BUYER_HOME) },
        )
    }
}

fun NavHostController.navigateToBottomTab(
    tab: PreLuvNavTab,
    isAuthenticated: Boolean,
    isAdmin: Boolean,
    onRequireAuth: (PendingAuthAction) -> Unit = {},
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
                    text = if (isAuthenticated) "Akun Aktif" else "Mode Tamu",
                    tone = if (isAuthenticated) PreLuvStatusTone.Available else PreLuvStatusTone.Closed,
                )
                Text(
                    text = "Akun PreLuv",
                    style = PreLuvTypography.ScreenTitle,
                    color = colors.textPrimary,
                )
                Text(
                    text = "Kelola sesi akun, preferensi kecamatan Malang, dan akses moderasi admin dari layar ini.",
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
                if (!isAuthenticated) {
                    PreLuvButton(
                        text = "Masuk atau Daftar",
                        onClick = onOpenAuth,
                        fillMaxWidth = true,
                    )
                }
                if (isAdmin) {
                    PreLuvButton(
                        text = "Buka Panel Admin",
                        onClick = onOpenAdmin,
                        fillMaxWidth = true,
                        variant = PreLuvButtonVariant.Dark,
                    )
                }
            }
        }
    }
}
