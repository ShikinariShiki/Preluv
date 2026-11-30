package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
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
 * Layar utama "Produk Saya" (SELL-1) sesuai desain presisi SELL-1 Produk Saya (Light Mode).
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
                .padding(horizontal = PreLuvSpacing.Lg),
        ) {
            Spacer(modifier = Modifier.height(PreLuvSpacing.Md))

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
                    style = PreLuvTypography.ScreenTitle,
                    color = colors.textPrimary,
                )

                // Tombol Pill "+ Jual" presisi sesuai desain asli
                Surface(
                    onClick = onAddProduct,
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = colors.actionPrimary,
                    contentColor = colors.actionPrimaryFg,
                    modifier = Modifier.height(40.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .border(1.5.dp, colors.actionPrimaryFg, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "+",
                                color = colors.actionPrimaryFg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 12.sp,
                            )
                        }
                        Text(
                            text = "Jual",
                            style = PreLuvTypography.Control,
                            color = colors.actionPrimaryFg,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(PreLuvSpacing.Md))

            // ==========================================
            // CHIPS INFO PENJUAL: [Rizqi] [Lowokwaru] [3 Listing]
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
            ) {
                SellerInfoChip(text = state.headerInfo.sellerName)
                SellerInfoChip(text = state.headerInfo.districtLabel)
                val countText = if (state.listings.isNotEmpty()) {
                    "${state.listings.size} Listing"
                } else {
                    "${state.headerInfo.listingCount} Listing"
                }
                SellerInfoChip(text = countText)
            }

            Spacer(modifier = Modifier.height(PreLuvSpacing.Md))

            // ==========================================
            // TAB FILTER: Tersedia | Dipesan | Draf | Terjual
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
            ) {
                SellerTabFilter.entries.forEach { tab ->
                    val isSelected = tab == state.selectedTab
                    Surface(
                        onClick = { viewModel.selectTab(tab) },
                        shape = RoundedCornerShape(PreLuvRadius.Pill),
                        color = if (isSelected) colors.inkDark else Color.Transparent,
                        border = if (isSelected) null else BorderStroke(1.dp, colors.borderControl),
                        modifier = Modifier.height(36.dp),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tab.label,
                                style = PreLuvTypography.Control,
                                color = if (isSelected) colors.inkDarkFg else colors.textPrimary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(PreLuvSpacing.ScreenMargin))

            // Banner Pesan Kesalahan / Warning (jika ada)
            state.errorMessage?.let { msg ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = PreLuvSpacing.Md),
                    shape = RoundedCornerShape(PreLuvRadius.Medium),
                    color = colors.statusErrorBg,
                    border = BorderStroke(1.dp, colors.statusErrorFg.copy(alpha = 0.3f)),
                ) {
                    Row(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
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
                    // Empty state dengan tombol ajakan bertindak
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
                            when {
                                product.availabilityStatus.equals(
                                    AvailabilityStatus.AVAILABLE.dbValue,
                                    ignoreCase = true
                                ) -> {
                                    AvailableProductCard(
                                        product = product,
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
                                        onManage = { onManageOrder(product) },
                                    )
                                }

                                product.availabilityStatus.equals(
                                    AvailabilityStatus.DRAFT.dbValue,
                                    ignoreCase = true
                                ) -> {
                                    DraftProductCard(
                                        product = product,
                                        onContinue = { onContinueDraft(product) },
                                    )
                                }

                                else -> {
                                    SoldOrOtherProductCard(product = product)
                                }
                            }
                        }

                        // Banner Tawaran COD Masuk (Sesuai Desain Figma Halaman 04)
                        item(key = "cod_offer_notification_banner") {
                            Surface(
                                onClick = onOpenOffers,
                                shape = RoundedCornerShape(PreLuvRadius.Medium),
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
                                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Medium),
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = "Buka",
                                        style = PreLuvTypography.Control,
                                        color = colors.actionPrimary,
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
// SUB-KOMPONEN KARTU PRODUK SESUAI SPESIFIKASI VISUAL DESIGN
// =========================================================================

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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = PreLuvTypography.Meta,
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
    onEdit: () -> Unit,
    onArchive: () -> Unit,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Foto Pakaian dengan fallback shimmer
                ProductThumbnail(imageUrl = null, contentDescription = product.title)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = product.title,
                        style = PreLuvTypography.SectionTitle,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatRupiah(product.priceIdr),
                        style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
                        color = colors.actionPrimary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
    onManage: () -> Unit,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProductThumbnail(imageUrl = null, contentDescription = product.title)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = product.title,
                        style = PreLuvTypography.SectionTitle,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatRupiah(product.priceIdr),
                        style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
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
    onContinue: () -> Unit,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                    style = PreLuvTypography.SectionTitle,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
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
 * Kartu Produk Status "Terjual" atau status lainnya.
 */
@Composable
private fun SoldOrOtherProductCard(product: ProductDto) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                    style = PreLuvTypography.SectionTitle,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatRupiah(product.priceIdr),
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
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

/**
 * Thumbnail foto produk berbentuk persegi rounded dengan fallback shimmer.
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
                        Text(
                            text = "Foto",
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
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
                Text(
                    text = "Foto",
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

/**
 * Chip kecil abu-abu lembut untuk metadata kartu pakaian (Label M, LD 52 cm, COD Bella, dll.).
 */
@Composable
private fun ProductMetaChip(text: String) {
    val colors = PreLuvColors.current
    Surface(
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = colors.stage,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = PreLuvTypography.Caption,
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
