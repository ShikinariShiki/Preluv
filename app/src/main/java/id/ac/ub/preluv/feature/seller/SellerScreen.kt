package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.components.PreLuvNavTab
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerScreen(
    viewModel: SellerViewModel,
    session: AuthSessionState,
    onAddProduct: () -> Unit,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    modifier: Modifier = Modifier,
    onEditProduct: (ProductDto) -> Unit = {},
    onManageOrder: (ProductDto) -> Unit = {},
    onOpenOffers: () -> Unit = {},
    onArchiveProduct: (ProductDto) -> Unit = {},
    onContinueDraft: (ProductDto) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN

    var productToArchive by remember { mutableStateOf<ProductDto?>(null) }

    val pendingOffers = remember(state.incomingOffers) {
        state.incomingOffers.filter { it.status.equals(OfferStatus.PENDING.dbValue, ignoreCase = true) }
    }
    val ordersByListing = remember(state.codOrders) {
        state.codOrders.associateBy { it.listingId }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Jual,
                showAdminTab = session.isAdmin,
                onTabSelected = onNavigateTab,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Header: Title + Inline metadata + Sell CTA
            val sellerDisplayName = session.displayName?.ifBlank { null }
                ?: state.headerInfo.sellerName.ifBlank { null }
                ?: if (isEn) "PreLuv Seller" else "Penjual PreLuv"
            val sellerDistrict = DistrictOption.displayLabel(session.homeDistrictCode).ifBlank {
                state.headerInfo.districtLabel.ifBlank { "" }
            }
            val countText = if (isEn) "${state.listings.size} Listings" else "${state.listings.size} Listing"

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = strings.sellerDashboardTitle,
                        style = PreLuvTypography.ScreenTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                        ),
                        color = colors.textPrimary,
                    )
                    SellerInlineMetaText(
                        parts = listOfNotNull(
                            sellerDisplayName,
                            sellerDistrict.takeIf { it.isNotBlank() },
                            countText,
                        ),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    onClick = onAddProduct,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.actionPrimary,
                    contentColor = colors.actionPrimaryFg,
                    modifier = Modifier.height(44.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            tint = colors.actionPrimaryFg,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = strings.navSell,
                            style = PreLuvTypography.Control.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            ),
                            color = colors.actionPrimaryFg,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Clean underline tab bar (zero pill-slop)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    SellerTabFilter.entries.forEach { tab ->
                        val isSelected = tab == state.selectedTab
                        val tabLabel = if (isEn) {
                            when (tab) {
                                SellerTabFilter.TERSEDIA -> strings.listingAvailable
                                SellerTabFilter.DIPESAN -> strings.listingReserved
                                SellerTabFilter.DRAF -> "Draft"
                                SellerTabFilter.TERJUAL -> strings.listingSold
                                SellerTabFilter.ARSIP -> "Archived"
                            }
                        } else {
                            tab.label
                        }
                        Column(
                            modifier = Modifier
                                .clickable { viewModel.selectTab(tab) }
                                .padding(top = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = tabLabel,
                                style = PreLuvTypography.Control.copy(
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) colors.textPrimary else colors.textSecondary,
                                modifier = Modifier.padding(bottom = 10.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (isSelected) colors.actionPrimary else Color.Transparent),
                            )
                        }
                    }
                }
                HorizontalDivider(color = colors.borderSubtle, thickness = 1.dp)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Real dynamic incoming offer banner: ONLY shown when actual pending offers exist
            if (pendingOffers.isNotEmpty()) {
                CodOfferNotificationBanner(
                    pendingOffers = pendingOffers,
                    isEn = isEn,
                    onOpenOffers = onOpenOffers,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Action feedback banner
            state.actionMessage?.let { msg ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.actionSelected,
                    border = BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.3f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = msg,
                            style = PreLuvTypography.Caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                            color = colors.actionSelectedFg,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { viewModel.clearActionMessage() },
                            modifier = Modifier.size(24.dp),
                        ) {
                            Icon(
                                imageVector = PreLuvHairlineIcons.Close,
                                contentDescription = strings.close,
                                tint = colors.actionSelectedFg,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Error banner
            state.errorMessage?.let { msg ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.statusErrorBg,
                    border = BorderStroke(1.dp, colors.statusErrorFg.copy(alpha = 0.3f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = colors.statusErrorFg,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = msg,
                            style = PreLuvTypography.Body,
                            color = colors.statusErrorFg,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = { viewModel.clearErrorMessage() },
                            modifier = Modifier.size(24.dp),
                        ) {
                            Icon(
                                imageVector = PreLuvHairlineIcons.Close,
                                contentDescription = strings.close,
                                tint = colors.statusErrorFg,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Listings content
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = colors.actionPrimary)
                    }
                }

                state.filteredListings.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                        ) {
                            Text(
                                text = if (state.listings.isEmpty()) {
                                    if (isEn) "No listings yet" else "Belum ada pakaian yang dijual"
                                } else {
                                    if (isEn) "No items in this tab" else "Belum ada produk di tab ${state.selectedTab.label}"
                                },
                                style = PreLuvTypography.SectionTitle,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = if (isEn) {
                                    "List unworn clothes from your closet for nearby students."
                                } else {
                                    "Jual pakaian preloved yang jarang dipakai ke teman sekitar kampus."
                                },
                                style = PreLuvTypography.Body,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))
                            PreLuvButton(
                                text = strings.sellerNewListing,
                                leadingIcon = Icons.Outlined.Add,
                                onClick = onAddProduct,
                                variant = PreLuvButtonVariant.Primary,
                                shape = RoundedCornerShape(12.dp),
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 108.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            items = state.filteredListings,
                            key = { product -> product.listingId },
                        ) { product ->
                            val categoryName = resolveCategoryName(product.categoryId, state.categories)
                            val productPhotoUrl = state.listingPhotosMap[product.listingId]
                            val chestWidthCm = state.listingChestWidthMap[product.listingId]
                            val photoCount = state.listingPhotoCountMap[product.listingId] ?: 0
                            val activeOrder = ordersByListing[product.listingId]

                            when {
                                product.availabilityStatus.equals(
                                    AvailabilityStatus.AVAILABLE.dbValue,
                                    ignoreCase = true,
                                ) -> {
                                    AvailableProductCard(
                                        product = product,
                                        categoryName = categoryName,
                                        photoUrl = productPhotoUrl,
                                        chestWidthCm = chestWidthCm,
                                        isEn = isEn,
                                        onEdit = {
                                            if (viewModel.canEditListing(product)) {
                                                onEditProduct(product)
                                            }
                                        },
                                        onArchive = {
                                            if (viewModel.canArchiveListing(product)) {
                                                productToArchive = product
                                            }
                                        },
                                    )
                                }

                                product.availabilityStatus.equals(
                                    AvailabilityStatus.RESERVED.dbValue,
                                    ignoreCase = true,
                                ) -> {
                                    ReservedProductCard(
                                        product = product,
                                        categoryName = categoryName,
                                        photoUrl = productPhotoUrl,
                                        order = activeOrder,
                                        isEn = isEn,
                                        onManage = { onManageOrder(product) },
                                    )
                                }

                                product.availabilityStatus.equals(
                                    AvailabilityStatus.DRAFT.dbValue,
                                    ignoreCase = true,
                                ) -> {
                                    DraftProductCard(
                                        product = product,
                                        categoryName = categoryName,
                                        photoUrl = productPhotoUrl,
                                        photoCount = photoCount,
                                        isEn = isEn,
                                        onContinue = { onContinueDraft(product) },
                                    )
                                }

                                else -> {
                                    SoldOrOtherProductCard(
                                        product = product,
                                        categoryName = categoryName,
                                        photoUrl = productPhotoUrl,
                                        isEn = isEn,
                                        onRestore = {
                                            viewModel.restoreListing(product)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dark-aware Archive Confirmation Dialog
        productToArchive?.let { targetProduct ->
            BasicAlertDialog(
                onDismissRequest = { productToArchive = null },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isEn) "Archive Listing?" else "Archive Listing?",
                                style = PreLuvTypography.ScreenTitle.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                ),
                                color = colors.textPrimary,
                            )
                            Surface(
                                onClick = { productToArchive = null },
                                modifier = Modifier.size(34.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = colors.stage,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = PreLuvHairlineIcons.Close,
                                        contentDescription = strings.close,
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.statusErrorBg,
                            border = BorderStroke(1.dp, colors.statusErrorFg.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = if (isEn) {
                                        "${targetProduct.title} will be hidden from the public catalog."
                                    } else {
                                        "${targetProduct.title} akan disembunyikan dari katalog publik."
                                    },
                                    style = PreLuvTypography.Body.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                    ),
                                    color = colors.statusErrorFg,
                                )
                                Text(
                                    text = if (isEn) {
                                        "You can reactivate it anytime from the Archived tab."
                                    } else {
                                        "Listing dapat diaktifkan kembali kapan saja dari tab Archive."
                                    },
                                    style = PreLuvTypography.Caption.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                    ),
                                    color = colors.textSecondary,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PreLuvButton(
                                text = strings.cancel,
                                onClick = { productToArchive = null },
                                variant = PreLuvButtonVariant.Outline,
                                modifier = Modifier.weight(1f),
                            )
                            PreLuvButton(
                                text = if (isEn) "Archive" else "Ya, Archive",
                                onClick = {
                                    viewModel.archiveListing(targetProduct)
                                    onArchiveProduct(targetProduct)
                                    productToArchive = null
                                },
                                variant = PreLuvButtonVariant.Danger,
                                modifier = Modifier.weight(1.2f),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun resolveCategoryName(categoryId: String, categories: List<CategoryDto>): String? {
    return categories.firstOrNull { it.categoryId == categoryId }?.label
        ?: categories.firstOrNull { it.categoryId == categoryId }?.name
}

@Composable
private fun AvailableProductCard(
    product: ProductDto,
    categoryName: String?,
    photoUrl: String?,
    chestWidthCm: Double?,
    isEn: Boolean,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                ProductThumbnail(imageUrl = photoUrl, contentDescription = product.title)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = product.title,
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PreLuvStatusPill(
                            text = strings.listingAvailable,
                            tone = PreLuvStatusTone.Available,
                        )
                    }
                    Text(
                        text = formatRupiah(product.priceIdr),
                        style = PreLuvTypography.SectionTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        ),
                        color = colors.actionPrimary,
                    )
                    SellerInlineMetaText(
                        parts = listOfNotNull(
                            categoryName,
                            product.sizeLabel.takeIf { it.isNotBlank() }?.let { "Label $it" },
                            chestWidthCm?.let(::formatChestMeasurementLabel),
                            DistrictOption.displayLabel(product.districtCode).takeIf { it.isNotBlank() },
                        ),
                    )
                }
            }

            if (product.moderationStatus.equals(ModerationStatus.REJECTED.dbValue, ignoreCase = true)) {
                ModerationRejectionBanner(note = product.moderationNote, isEn = isEn)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PreLuvButton(
                    text = strings.edit,
                    onClick = onEdit,
                    variant = PreLuvButtonVariant.Outline,
                    modifier = Modifier.weight(1f),
                )
                PreLuvButton(
                    text = if (isEn) "Archive" else "Archive",
                    onClick = onArchive,
                    variant = PreLuvButtonVariant.DangerSoft,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ReservedProductCard(
    product: ProductDto,
    categoryName: String?,
    photoUrl: String?,
    order: SellerOrderItem?,
    isEn: Boolean,
    onManage: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                ProductThumbnail(
                    imageUrl = photoUrl ?: order?.coverPhotoUrl,
                    contentDescription = product.title,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = product.title,
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PreLuvStatusPill(
                            text = strings.listingReserved,
                            tone = PreLuvStatusTone.Reserved,
                        )
                    }
                    Text(
                        text = formatRupiah(order?.agreedPriceIdr ?: product.priceIdr),
                        style = PreLuvTypography.SectionTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        ),
                        color = colors.textPrimary,
                    )
                    val metaParts = if (order != null) {
                        listOfNotNull(
                            categoryName,
                            "COD ${order.buyerName}",
                            order.meetingPlace.takeIf { it.isNotBlank() },
                        )
                    } else {
                        listOfNotNull(
                            categoryName,
                            product.sizeLabel.takeIf { it.isNotBlank() }?.let { "Label $it" },
                            DistrictOption.displayLabel(product.districtCode).takeIf { it.isNotBlank() },
                        )
                    }
                    SellerInlineMetaText(parts = metaParts)
                }
            }

            PreLuvButton(
                text = if (isEn) "Manage Order" else "Kelola Pesanan",
                onClick = onManage,
                variant = PreLuvButtonVariant.Secondary,
                fillMaxWidth = true,
            )
        }
    }
}

@Composable
private fun DraftProductCard(
    product: ProductDto,
    categoryName: String?,
    photoUrl: String?,
    photoCount: Int,
    isEn: Boolean,
    onContinue: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductThumbnail(imageUrl = photoUrl, contentDescription = product.title)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = product.title,
                    style = PreLuvTypography.SectionTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                SellerInlineMetaText(
                    parts = listOfNotNull(
                        categoryName,
                        if (isEn) "Draft" else "Draft",
                        if (photoCount > 0) {
                            if (isEn) "$photoCount photos" else "$photoCount foto"
                        } else {
                            product.sizeLabel.takeIf { it.isNotBlank() }?.let { "Label $it" }
                        },
                    ),
                )
            }

            PreLuvButton(
                text = strings.next,
                onClick = onContinue,
                variant = PreLuvButtonVariant.Outline,
            )
        }
    }
}

@Composable
private fun CodOfferNotificationBanner(
    pendingOffers: List<SellerOfferItem>,
    isEn: Boolean,
    onOpenOffers: () -> Unit,
) {
    val colors = PreLuvColors.current
    val firstBuyer = pendingOffers.first().buyerName
    val bannerText = when {
        pendingOffers.size == 1 && isEn -> "1 incoming COD offer from $firstBuyer"
        pendingOffers.size == 1 -> "1 tawaran COD masuk dari $firstBuyer"
        isEn -> "${pendingOffers.size} incoming COD offers ($firstBuyer & others)"
        else -> "${pendingOffers.size} tawaran COD masuk ($firstBuyer & lainnya)"
    }

    Surface(
        onClick = onOpenOffers,
        shape = RoundedCornerShape(14.dp),
        color = colors.actionSelected,
        border = BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = bannerText,
                style = PreLuvTypography.Body.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                ),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isEn) "Open" else "Buka",
                style = PreLuvTypography.Control.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                ),
                color = colors.actionSelectedFg,
            )
        }
    }
}

@Composable
private fun SoldOrOtherProductCard(
    product: ProductDto,
    categoryName: String?,
    photoUrl: String?,
    isEn: Boolean,
    onRestore: (() -> Unit)? = null,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isArchived = product.availabilityStatus.equals(AvailabilityStatus.ARCHIVED.dbValue, ignoreCase = true)
    val isSold = product.availabilityStatus.equals(AvailabilityStatus.SOLD.dbValue, ignoreCase = true)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProductThumbnail(imageUrl = photoUrl, contentDescription = product.title)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = product.title,
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        PreLuvStatusPill(
                            text = when {
                                isArchived -> if (isEn) "Archived" else "Diarsipkan"
                                isSold -> strings.listingSold
                                else -> product.availabilityStatus.replaceFirstChar { it.uppercase() }
                            },
                            tone = if (isSold) PreLuvStatusTone.Sold else PreLuvStatusTone.Closed,
                        )
                    }
                    Text(
                        text = formatRupiah(product.priceIdr),
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary,
                    )
                    SellerInlineMetaText(
                        parts = listOfNotNull(
                            categoryName,
                            product.sizeLabel.takeIf { it.isNotBlank() }?.let { "Label $it" },
                        ),
                    )
                }
            }

            if (isArchived && onRestore != null) {
                PreLuvButton(
                    text = if (isEn) "Reactivate Listing" else "Aktifkan Kembali",
                    onClick = onRestore,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                )
            }
        }
    }
}

@Composable
private fun ProductThumbnail(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = modifier
            .size(76.dp)
            .clip(RoundedCornerShape(14.dp)),
        color = colors.stage,
    ) {
        if (!imageUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.stage),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                            color = colors.actionPrimary,
                        )
                    }
                },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.stage),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Checkroom,
                            contentDescription = null,
                            tint = colors.textSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(30.dp),
                        )
                    }
                },
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.stage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Checkroom,
                    contentDescription = null,
                    tint = colors.textSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(30.dp),
                )
            }
        }
    }
}

@Composable
private fun ModerationRejectionBanner(
    note: String?,
    isEn: Boolean,
) {
    val colors = PreLuvColors.current
    Surface(
        shape = RoundedCornerShape(PreLuvRadius.Small),
        color = colors.statusErrorBg,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = colors.statusErrorFg,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = if (isEn) {
                    "Rejected: ${note ?: "Item does not meet PreLuv listing rules."}"
                } else {
                    "Ditolak: ${note ?: "Pakaian belum memenuhi aturan listing PreLuv."}"
                },
                style = PreLuvTypography.Caption,
                color = colors.statusErrorFg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
