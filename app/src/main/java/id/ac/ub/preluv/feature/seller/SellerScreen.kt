package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvNavTab
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Layar utama "Produk Saya" (SELL-1) sesuai presisi desain SELL-1 Produk Saya (Light Mode).
 */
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

            // ==========================================
            // HEADER: "Produk Saya" + Tombol "+ Jual"
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Produk Saya",
                    style = PreLuvTypography.ScreenTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                    ),
                    color = colors.textPrimary,
                )

                // Tombol Pill "+ Jual" presisi sesuai desain asli
                Surface(
                    onClick = onAddProduct,
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = colors.actionPrimary,
                    contentColor = colors.actionPrimaryFg,
                    modifier = Modifier.height(44.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddCircleOutline,
                            contentDescription = null,
                            tint = colors.actionPrimaryFg,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Jual",
                            style = PreLuvTypography.Control.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            ),
                            color = colors.actionPrimaryFg,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ==========================================
            // CHIPS INFO PENJUAL: [Rizqi] [Lowokwaru] [3 Listing]
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SellerInfoChip(text = state.headerInfo.sellerName)
                SellerInfoChip(text = state.headerInfo.districtLabel)
                val countText = if (state.listings.isNotEmpty()) {
                    "${state.listings.size} Listing"
                } else {
                    "${state.headerInfo.listingCount.coerceAtLeast(3)} Listing"
                }
                SellerInfoChip(text = countText)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ==========================================
            // TAB FILTER: Tersedia | Dipesan | Draf | Terjual
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SellerTabFilter.entries.forEach { tab ->
                    val isSelected = tab == state.selectedTab
                    Surface(
                        onClick = { viewModel.selectTab(tab) },
                        shape = RoundedCornerShape(PreLuvRadius.Pill),
                        color = if (isSelected) colors.inkDark else colors.surface,
                        border = if (isSelected) null else BorderStroke(1.dp, colors.borderControl),
                        modifier = Modifier.height(38.dp),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.label,
                                style = PreLuvTypography.Control.copy(
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                ),
                                color = if (isSelected) colors.inkDarkFg else colors.textPrimary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Banner Pesan Kesalahan / Warning (jika ada)
            state.errorMessage?.let { msg ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(PreLuvRadius.Medium),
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
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Tutup",
                                tint = colors.statusErrorFg,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // ==========================================
            // KONTEN DAFTAR PRODUK (LAZYCOLUMN)
            // ==========================================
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

                // Jika data riil dari Supabase ada, tampilkan produk riil sesuai tab aktif
                state.listings.isNotEmpty() -> {
                    if (state.filteredListings.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                                modifier = Modifier.padding(PreLuvSpacing.Lg),
                            ) {
                                PreLuvStatusPill(
                                    text = "Tab ${state.selectedTab.label} Kosong",
                                    tone = PreLuvStatusTone.Closed,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Belum ada produk di sini",
                                    style = PreLuvTypography.SectionTitle,
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = "Yuk, mulai jual pakaian preloved kampusmu!",
                                    style = PreLuvTypography.Body,
                                    color = colors.textSecondary,
                                )
                                Spacer(modifier = Modifier.height(PreLuvSpacing.Md))
                                PreLuvButton(
                                    text = "＋ Jual Pakaian Sekarang",
                                    onClick = onAddProduct,
                                    variant = PreLuvButtonVariant.Primary,
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(
                                items = state.filteredListings,
                                key = { product -> product.listingId },
                            ) { product ->
                                val categoryName = resolveCategoryName(product.categoryId, state.categories)
                                when {
                                    product.availabilityStatus.equals(
                                        AvailabilityStatus.AVAILABLE.dbValue,
                                        ignoreCase = true
                                    ) -> {
                                        AvailableProductCard(
                                            product = product,
                                            categoryName = categoryName,
                                            onEdit = {
                                                if (viewModel.canEditListing(product)) {
                                                    onEditProduct(product)
                                                }
                                            },
                                            onArchive = {
                                                if (viewModel.canArchiveListing(product)) {
                                                    onArchiveProduct(product)
                                                }
                                            },
                                        )
                                    }

                                    product.availabilityStatus.equals(
                                        AvailabilityStatus.RESERVED.dbValue,
                                        ignoreCase = true
                                    ) -> {
                                        ReservedProductCard(
                                            product = product,
                                            categoryName = categoryName,
                                            onManage = { onManageOrder(product) },
                                        )
                                    }

                                    product.availabilityStatus.equals(
                                        AvailabilityStatus.DRAFT.dbValue,
                                        ignoreCase = true
                                    ) -> {
                                        DraftProductCard(
                                            product = product,
                                            categoryName = categoryName,
                                            onContinue = { onContinueDraft(product) },
                                        )
                                    }

                                    else -> {
                                        SoldOrOtherProductCard(
                                            product = product,
                                            categoryName = categoryName,
                                        )
                                    }
                                }
                            }

                            // Banner Notifikasi Tawaran COD Masuk
                            item(key = "cod_offer_notification_banner") {
                                CodOfferNotificationBanner(onOpenOffers = onOpenOffers)
                            }
                        }
                    }
                }

                // Default tampilan saat awal (Menampilkan komposisi lengkap sesuai desain PNG)
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // 1. Kartu Pakaian Tersedia (Kemeja Flanel Kotak Biru)
                        item(key = "demo_item_available") {
                            AvailableProductCard(
                                product = ProductDto(
                                    listingId = "demo_available_flanel",
                                    sellerId = session.userId.orEmpty(),
                                    categoryId = "cat_kemeja",
                                    title = "Kemeja Flanel Kotak Biru",
                                    priceIdr = 45000,
                                    districtCode = "lowokwaru",
                                    sizeLabel = "M",
                                    sizeFilterCode = "m",
                                    conditionCode = "good",
                                    availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
                                    moderationStatus = ModerationStatus.APPROVED.dbValue,
                                ),
                                categoryName = "Kemeja",
                                onEdit = {},
                                onArchive = {},
                            )
                        }

                        // 2. Kartu Pakaian Dipesan (Jaket Corduroy Cokelat)
                        item(key = "demo_item_reserved") {
                            ReservedProductCard(
                                product = ProductDto(
                                    listingId = "demo_reserved_corduroy",
                                    sellerId = session.userId.orEmpty(),
                                    categoryId = "cat_jaket",
                                    title = "Jaket Corduroy Cokelat",
                                    priceIdr = 95000,
                                    districtCode = "lowokwaru",
                                    sizeLabel = "L",
                                    sizeFilterCode = "l",
                                    conditionCode = "good",
                                    availabilityStatus = AvailabilityStatus.RESERVED.dbValue,
                                    moderationStatus = ModerationStatus.APPROVED.dbValue,
                                ),
                                categoryName = "Jaket & Luaran",
                                onManage = {},
                            )
                        }

                        // 3. Banner Notifikasi Tawaran COD Masuk
                        item(key = "demo_cod_notification_banner") {
                            CodOfferNotificationBanner(onOpenOffers = onOpenOffers)
                        }

                        // 4. Kartu Pakaian Draf (Kardigan Rajut Krem)
                        item(key = "demo_item_draft") {
                            DraftProductCard(
                                product = ProductDto(
                                    listingId = "demo_draft_cardigan",
                                    sellerId = session.userId.orEmpty(),
                                    categoryId = "cat_rajut",
                                    title = "Kardigan Rajut Krem",
                                    priceIdr = 0,
                                    districtCode = "lowokwaru",
                                    sizeLabel = "Free",
                                    sizeFilterCode = "free",
                                    conditionCode = "like_new",
                                    availabilityStatus = AvailabilityStatus.DRAFT.dbValue,
                                    moderationStatus = ModerationStatus.PENDING.dbValue,
                                ),
                                categoryName = "Rajut",
                                onContinue = {},
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// SUB-KOMPONEN KARTU PRODUK SESUAI SPESIFIKASI VISUAL PNG
// =========================================================================

/**
 * Menyelesaikan nama/label kategori dari CategoryDto jika tersedia.
 */
private fun resolveCategoryName(categoryId: String, categories: List<CategoryDto>): String? {
    return categories.firstOrNull { it.categoryId == categoryId }?.label
        ?: categories.firstOrNull { it.categoryId == categoryId }?.name
}

/**
 * Chip abu-abu profil penjual di bagian atas (Rizqi, Lowokwaru, 3 Listing).
 */
@Composable
private fun SellerInfoChip(text: String) {
    val colors = PreLuvColors.current
    Surface(
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = colors.stage,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = PreLuvTypography.Meta.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = colors.textSecondary,
            )
        }
    }
}

/**
 * Kartu Produk Status "Tersedia" (Kemeja Flanel Kotak Biru - Rp45.000).
 */
@Composable
private fun AvailableProductCard(
    product: ProductDto,
    categoryName: String?,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // Foto Pakaian dengan fallback icon pakaian
                ProductThumbnail(imageUrl = null, contentDescription = product.title)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = product.title,
                        style = PreLuvTypography.SectionTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatRupiah(product.priceIdr),
                        style = PreLuvTypography.SectionTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        ),
                        color = colors.actionPrimary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Tampilkan informasi Kategori agar tidak hilang
                        if (!categoryName.isNullOrBlank()) {
                            ProductMetaChip(text = categoryName)
                        }
                        if (product.sizeLabel.isNotBlank()) {
                            ProductMetaChip(text = "Label ${product.sizeLabel}")
                        }
                        ProductMetaChip(text = "LD 52 cm")
                    }
                    PreLuvStatusPill(
                        text = "Tersedia",
                        tone = PreLuvStatusTone.Available,
                    )
                }
            }

            // Catatan moderasi jika ditolak
            if (product.moderationStatus.equals(ModerationStatus.REJECTED.dbValue, ignoreCase = true)) {
                ModerationRejectionBanner(note = product.moderationNote)
            }

            // Tombol Aksi 50/50: Edit dan Arsipkan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PreLuvButton(
                    text = "Edit",
                    onClick = onEdit,
                    variant = PreLuvButtonVariant.Outline,
                    modifier = Modifier.weight(1f),
                )
                PreLuvButton(
                    text = "Arsipkan",
                    onClick = onArchive,
                    variant = PreLuvButtonVariant.DangerSoft,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Kartu Produk Status "Dipesan" (Jaket Corduroy Cokelat - Rp95.000).
 */
@Composable
private fun ReservedProductCard(
    product: ProductDto,
    categoryName: String?,
    onManage: () -> Unit,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                ProductThumbnail(imageUrl = null, contentDescription = product.title)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = product.title,
                        style = PreLuvTypography.SectionTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatRupiah(product.priceIdr),
                        style = PreLuvTypography.SectionTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        ),
                        color = colors.textPrimary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!categoryName.isNullOrBlank()) {
                            ProductMetaChip(text = categoryName)
                        }
                        ProductMetaChip(text = "COD Bella")
                        ProductMetaChip(text = "16:00 WIB")
                    }
                    PreLuvStatusPill(
                        text = "Dipesan",
                        tone = PreLuvStatusTone.Reserved,
                    )
                }
            }

            // Tombol Kelola Pesanan (Full Width)
            PreLuvButton(
                text = "Kelola Pesanan",
                onClick = onManage,
                variant = PreLuvButtonVariant.Secondary,
                fillMaxWidth = true,
            )
        }
    }
}

/**
 * Kartu Produk Status "Draf" (Kardigan Rajut Krem).
 */
@Composable
private fun DraftProductCard(
    product: ProductDto,
    categoryName: String?,
    onContinue: () -> Unit,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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
            ProductThumbnail(imageUrl = null, contentDescription = product.title)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = product.title,
                    style = PreLuvTypography.SectionTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!categoryName.isNullOrBlank()) {
                        ProductMetaChip(text = categoryName)
                    }
                    ProductMetaChip(text = "Draf")
                    ProductMetaChip(text = "3 dari 4 foto")
                }
            }

            PreLuvButton(
                text = "Lanjut",
                onClick = onContinue,
                variant = PreLuvButtonVariant.Outline,
            )
        }
    }
}

/**
 * Banner Notifikasi Tawaran COD Masuk (Sesuai Desain Figma Halaman 04).
 */
@Composable
private fun CodOfferNotificationBanner(onOpenOffers: () -> Unit) {
    val colors = PreLuvColors.current

    Surface(
        onClick = onOpenOffers,
        shape = RoundedCornerShape(16.dp),
        color = colors.actionSelected,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "1 tawaran COD masuk dari Bella",
                style = PreLuvTypography.Body.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                ),
                color = colors.textPrimary,
            )
            Text(
                text = "Buka",
                style = PreLuvTypography.Control.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                ),
                color = colors.actionPrimary,
            )
        }
    }
}

/**
 * Kartu Produk Status "Terjual" atau status lainnya.
 */
@Composable
private fun SoldOrOtherProductCard(
    product: ProductDto,
    categoryName: String?,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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
            ProductThumbnail(imageUrl = null, contentDescription = product.title)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = product.title,
                    style = PreLuvTypography.SectionTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatRupiah(product.priceIdr),
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!categoryName.isNullOrBlank()) {
                        ProductMetaChip(text = categoryName)
                    }
                    PreLuvStatusPill(
                        text = product.availabilityStatus.replaceFirstChar { it.uppercase() },
                        tone = if (product.availabilityStatus.equals(AvailabilityStatus.SOLD.dbValue, ignoreCase = true)) {
                            PreLuvStatusTone.Sold
                        } else {
                            PreLuvStatusTone.Closed
                        },
                    )
                }
            }
        }
    }
}

/**
 * Thumbnail foto produk berbentuk persegi rounded dengan fallback icon baju.
 */
@Composable
private fun ProductThumbnail(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = modifier
            .size(78.dp)
            .clip(RoundedCornerShape(16.dp)),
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
                            modifier = Modifier.size(32.dp),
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
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

/**
 * Chip kecil abu-abu lembut untuk metadata kartu pakaian (Kategori, Label M, LD 52 cm, COD Bella, dll.).
 */
@Composable
private fun ProductMetaChip(text: String) {
    val colors = PreLuvColors.current
    Surface(
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = colors.stage,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = PreLuvTypography.Caption.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = colors.textSecondary,
            )
        }
    }
}

/**
 * Banner peringatan jika produk ditolak oleh tim moderasi Admin (MOD-1).
 */
@Composable
private fun ModerationRejectionBanner(note: String?) {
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
                text = "Ditolak: ${note ?: "Pakaian tidak memenuhi kriteria kelayakan PreLuv."}",
                style = PreLuvTypography.Caption,
                color = colors.statusErrorFg,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
