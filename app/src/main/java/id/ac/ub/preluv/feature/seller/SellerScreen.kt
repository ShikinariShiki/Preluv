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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DistrictOption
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
import androidx.compose.ui.layout.ContentScale

/**
 * Layar utama "Produk Saya" (SELL-1) sesuai presisi desain SELL-1 Produk Saya (Light Mode).
 */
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

    // State dialog konfirmasi arsip
    var productToArchive by remember { mutableStateOf<ProductDto?>(null) }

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
            // CHIPS INFO PENJUAL: [Nama Seller] [Kecamatan] [X Listing]
            // Rapi, fleksibel, responsif tanpa teks bertumpuk
            // ==========================================
            val sellerDisplayName: String = session.displayName?.ifBlank { null }
                ?: state.headerInfo.sellerName.ifBlank { null }
                ?: "Puri Retno Nurlingga"
            val sellerDistrict: String = DistrictOption.displayLabel(session.homeDistrictCode).ifBlank {
                state.headerInfo.districtLabel.ifBlank { "Lowokwaru" }
            }
            val countText: String = "${state.listings.size} Listing"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SellerInfoChip(text = sellerDisplayName)
                SellerInfoChip(text = sellerDistrict)
                SellerInfoChip(text = countText)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ==========================================
            // TAB FILTER: Tersedia | Dipesan | Draf | Terjual | Arsip
            // Horizontal scrollable agar tidak terpotong pada layar sempit
            // ==========================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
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

                state.filteredListings.isEmpty() -> {
                    // Empty state bersih sesuai referensi desain PreLuv jika seller belum memiliki produk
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
                                text = if (state.listings.isEmpty()) "Belum Ada Pakaian" else "Tab ${state.selectedTab.label} Kosong",
                                tone = PreLuvStatusTone.Closed,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (state.listings.isEmpty()) "Belum ada produk yang dijual" else "Belum ada produk di tab ${state.selectedTab.label}",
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
                }

                else -> {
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
                            val productPhotoUrl = state.listingPhotosMap[product.listingId]
                            when {
                                product.availabilityStatus.equals(
                                    AvailabilityStatus.AVAILABLE.dbValue,
                                    ignoreCase = true
                                ) -> {
                                    AvailableProductCard(
                                        product = product,
                                        categoryName = categoryName,
                                        photoUrl = productPhotoUrl,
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
                                        photoUrl = productPhotoUrl,
                                        onRestore = {
                                            viewModel.restoreListing(product)
                                        },
                                    )
                                }
                            }
                        }

                        // Banner Notifikasi Tawaran COD Masuk jika ada
                        item(key = "cod_offer_notification_banner") {
                            CodOfferNotificationBanner(onOpenOffers = onOpenOffers)
                        }
                    }
                }
            }
        }

        // ==========================================
        // OVERLAY DIALOG: KONFIRMASI ARSIPKAN LISTING
        // Mengikuti 100% presisi visual PNG Arsipkan Listing
        // ==========================================
        productToArchive?.let { targetProduct ->
            BasicAlertDialog(
                onDismissRequest = { productToArchive = null },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp),
                    shadowElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Header Dialog: Judul + Tombol X
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Arsipkan Listing?",
                                style = PreLuvTypography.ScreenTitle.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                ),
                                color = Color.Black,
                            )
                            IconButton(
                                onClick = { productToArchive = null },
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(Color(0xFFF1F5F9), shape = CircleShape),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        // Banner Merah Lembut Sesuai PNG
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFFDE8E8),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "${targetProduct.title} akan disembunyikan dari katalog publik.",
                                    style = PreLuvTypography.Body.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                    ),
                                    color = Color(0xFF8B1D1D),
                                )
                                Text(
                                    text = "Listing dapat diterbitkan ulang kapan saja melalui tab Draf.",
                                    style = PreLuvTypography.Caption.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                    ),
                                    color = Color(0xFF555555),
                                )
                            }
                        }

                        // Baris Tombol Aksi: [Batal] & [Ya, Arsipkan]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Tombol Batal
                            Surface(
                                onClick = { productToArchive = null },
                                shape = RoundedCornerShape(PreLuvRadius.Pill),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, Color(0xFF64748B)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Batal",
                                        style = PreLuvTypography.Control.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                        ),
                                        color = Color(0xFF1E293B),
                                    )
                                }
                            }

                            // Tombol Ya, Arsipkan (Merah Tua Gelap Presisi PNG)
                            Surface(
                                onClick = {
                                    viewModel.archiveListing(targetProduct)
                                    onArchiveProduct(targetProduct)
                                    productToArchive = null
                                },
                                shape = RoundedCornerShape(PreLuvRadius.Pill),
                                color = Color(0xFF8E1B1B),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(46.dp),
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Ya, Arsipkan",
                                        style = PreLuvTypography.Control.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                        ),
                                        color = Color.White,
                                    )
                                }
                            }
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
    photoUrl: String? = null,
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
                ProductThumbnail(imageUrl = photoUrl, contentDescription = product.title)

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
 * Kartu Produk Status "Terjual", "Diarsipkan", atau status lainnya.
 */
@Composable
private fun SoldOrOtherProductCard(
    product: ProductDto,
    categoryName: String?,
    photoUrl: String? = null,
    onRestore: (() -> Unit)? = null,
) {
    val colors = PreLuvColors.current
    val isArchived = product.availabilityStatus.equals(AvailabilityStatus.ARCHIVED.dbValue, ignoreCase = true)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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
                            text = if (isArchived) "Diarsipkan" else product.availabilityStatus.replaceFirstChar { it.uppercase() },
                            tone = when {
                                product.availabilityStatus.equals(AvailabilityStatus.SOLD.dbValue, ignoreCase = true) -> PreLuvStatusTone.Sold
                                isArchived -> PreLuvStatusTone.Closed
                                else -> PreLuvStatusTone.Closed
                            },
                        )
                    }
                }
            }

            if (isArchived && onRestore != null) {
                PreLuvButton(
                    text = "Aktifkan Kembali",
                    onClick = onRestore,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                )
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
