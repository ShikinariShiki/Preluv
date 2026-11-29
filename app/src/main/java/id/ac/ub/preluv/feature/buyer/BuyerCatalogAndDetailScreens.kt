package id.ac.ub.preluv.feature.buyer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.MeasurementType
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.ui.components.GlassCircleIconButton
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvMetaChips
import id.ac.ub.preluv.ui.components.PreLuvNavTab
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.components.PreLuvTextField
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Screen 1 (SRCH-1..3 Jelajah Katalog) & Screen 2 (SRCH-1 Hasil Kosong).
 */
@Composable
fun BuyerCatalogScreen(
    uiState: BuyerUiState,
    showAdminTab: Boolean,
    resolvePhotoUrl: (String) -> String?,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onResetFilters: () -> Unit,
    onOpenTourGuide: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val districtBadge = DistrictOption.displayLabel(
        uiState.filterState.districtCode ?: uiState.currentDistrictCode ?: DistrictOption.LOWOKWARU.code,
    )

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Jelajah,
                showAdminTab = showAdminTab,
                onTabSelected = onNavigateTab,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = PreLuvSpacing.Lg),
        ) {
            Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))

            // Top user + district + tour + favorites row matching Figma Page 03 Row 2 Screen 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BuyerAvatarCircle(
                        displayName = uiState.currentDisplayName,
                        size = 38.dp,
                        showOnlineDot = uiState.isAuthenticated,
                    )
                    Column {
                        Text(
                            text = uiState.currentDisplayName,
                            style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            maxLines = 1,
                        )
                        Text(
                            text = districtBadge,
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = PreLuvSpacing.MinTouchTarget)
                            .clip(RoundedCornerShape(PreLuvRadius.Pill))
                            .clickable(onClick = onOpenTourGuide),
                        shape = RoundedCornerShape(PreLuvRadius.Pill),
                        color = colors.actionSelected,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = "Panduan",
                                tint = colors.actionSelectedFg,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Panduan",
                                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                color = colors.actionSelectedFg,
                            )
                        }
                    }

                    GlassCircleIconButton(
                        icon = if (uiState.favorites.isNotEmpty()) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = "Buka Favorit",
                        onClick = onOpenFavorites,
                        iconTint = if (uiState.favorites.isNotEmpty()) colors.statusErrorFg else colors.textPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))

            // Search bar + Filter InkDark pill button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreLuvTextField(
                    value = uiState.filterState.query,
                    onValueChange = onSearchQueryChange,
                    placeholder = "Cari kemeja, jaket, flanel...",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = colors.textSecondary,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )

                Surface(
                    onClick = onOpenFilterSheet,
                    modifier = Modifier.defaultMinSize(minHeight = PreLuvSpacing.MinTouchTarget),
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = colors.inkDark,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            tint = colors.inkDarkFg,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Filter",
                            style = PreLuvTypography.Control,
                            color = colors.inkDarkFg,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))

            // Horizontal category chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
            ) {
                item(key = "cat_all") {
                    BuyerFilterChip(
                        label = "Semua",
                        selected = uiState.filterState.categoryId == null,
                        onClick = { onSelectCategory(null) },
                        solidEmeraldWhenSelected = true,
                    )
                }
                items(
                    items = uiState.categories,
                    key = { it.categoryId },
                ) { cat ->
                    BuyerFilterChip(
                        label = cat.label,
                        selected = uiState.filterState.categoryId == cat.categoryId,
                        onClick = { onSelectCategory(cat.categoryId) },
                        solidEmeraldWhenSelected = true,
                    )
                }
            }

            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))
                BuyerFeedbackBanner(
                    message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                    isError = uiState.errorMessage != null,
                    onDismiss = onDismissFeedback,
                )
            }

            Spacer(modifier = Modifier.height(PreLuvSpacing.Md))

            if (uiState.filteredCatalogItems.isEmpty() && !uiState.isLoading) {
                BuyerEmptyCatalogState(
                    filterState = uiState.filterState,
                    categories = uiState.categories,
                    onResetFilters = onResetFilters,
                    onOpenFilterSheet = onOpenFilterSheet,
                    bottomPadding = innerPadding.calculateBottomPadding(),
                )
            } else {
                val fontScale = LocalDensity.current.fontScale
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columns = if (maxWidth < 340.dp || fontScale >= 1.3f) 1 else 2

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            bottom = innerPadding.calculateBottomPadding() + PreLuvSpacing.Lg,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                    ) {
                        itemsIndexed(
                            items = uiState.filteredCatalogItems,
                            key = { _, item -> item.listingId },
                            span = { index, _ ->
                                if (index == 0 && columns == 2 && !uiState.filterState.hasActiveFilters) {
                                    GridItemSpan(2)
                                } else {
                                    GridItemSpan(1)
                                }
                            },
                        ) { index, item ->
                            val isFeatured = index == 0 && columns == 2 && !uiState.filterState.hasActiveFilters
                            CatalogProductCard(
                                item = item,
                                isFeatured = isFeatured,
                                imageUrl = item.coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                                onOpenDetail = { onOpenDetail(item.listingId) },
                                onToggleFavorite = { onToggleFavorite(item.listingId) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogProductCard(
    item: CatalogItem,
    isFeatured: Boolean,
    imageUrl: String?,
    onOpenDetail: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val colors = PreLuvColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PreLuvRadius.Large))
            .clickable(onClick = onOpenDetail),
        shape = RoundedCornerShape(PreLuvRadius.Large),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(if (isFeatured) 1.35f else 0.8f),
            ) {
                BuyerGarmentStageImage(
                    imageUrl = imageUrl,
                    title = item.product.title,
                    cornerRadius = PreLuvRadius.Card,
                    modifier = Modifier.fillMaxSize(),
                )
                GlassCircleIconButton(
                    icon = if (item.isFavorited) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (item.isFavorited) "Hapus dari Favorit" else "Simpan ke Favorit",
                    onClick = onToggleFavorite,
                    iconTint = if (item.isFavorited) colors.statusErrorFg else colors.textPrimary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                )
            }

            if (isFeatured) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.product.title,
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(PreLuvSpacing.Sm))
                    Text(
                        text = formatRupiah(item.product.priceIdr),
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.actionPrimary,
                    )
                }
            } else {
                Text(
                    text = item.product.title,
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatRupiah(item.product.priceIdr),
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.actionPrimary,
                )
            }

            PreLuvMetaChips(
                items = listOf(
                    item.product.sizeLabel,
                    item.districtLabel,
                    item.product.conditionCode,
                ),
                compact = true,
            )
        }
    }
}

/**
 * Screen 2: SRCH-1 Hasil Kosong
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuyerEmptyCatalogState(
    filterState: BuyerFilterState,
    categories: List<id.ac.ub.preluv.core.model.CategoryDto>,
    onResetFilters: () -> Unit,
    onOpenFilterSheet: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    val colors = PreLuvColors.current
    val activeLabels = buildList {
        if (filterState.query.isNotBlank()) add("Kata: ${filterState.query.trim()}")
        filterState.categoryId?.let { id ->
            categories.firstOrNull { it.categoryId == id }?.label?.let { add(it) }
        }
        filterState.sizeFilterCode?.takeIf { it.isNotBlank() }?.let {
            add("Ukuran ${it.uppercase()}")
        }
        filterState.districtCode?.takeIf { it.isNotBlank() }?.let {
            add(DistrictOption.displayLabel(it))
        }
        if (filterState.minPriceIdr != null || filterState.maxPriceIdr != null) {
            val min = filterState.minPriceIdr?.let { formatRupiah(it) } ?: "Rp0"
            val max = filterState.maxPriceIdr?.let { formatRupiah(it) } ?: "Maks"
            add("$min - $max")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomPadding + PreLuvSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
    ) {
        if (activeLabels.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Card),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.Md),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Text(
                        text = "Filter Aktif",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                        color = colors.textSecondary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        activeLabels.forEach { label ->
                            PreLuvStatusPill(text = label, tone = PreLuvStatusTone.Reserved)
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(PreLuvRadius.Large),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.borderSubtle),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PreLuvSpacing.Xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(colors.stage),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(56.dp)) {
                        val w = size.width
                        val h = size.height
                        val hanger = Path().apply {
                            moveTo(w * 0.50f, h * 0.18f)
                            cubicTo(w * 0.38f, h * 0.18f, w * 0.38f, h * 0.34f, w * 0.50f, h * 0.36f)
                            lineTo(w * 0.14f, h * 0.66f)
                            lineTo(w * 0.86f, h * 0.66f)
                            close()
                        }
                        drawPath(
                            path = hanger,
                            color = colors.actionPrimary,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                        drawCircle(
                            color = colors.textSecondary,
                            radius = w * 0.14f,
                            center = Offset(w * 0.72f, h * 0.70f),
                            style = Stroke(width = 2.5.dp.toPx()),
                        )
                    }
                }

                Text(
                    text = "Belum Ada Pakaian Cocok",
                    style = PreLuvTypography.SectionTitle,
                    color = colors.textPrimary,
                )
                Text(
                    text = "Ubah rentang harga, ukuran, atau kecamatan agar hasil pencarian lebih luas.",
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                )

                PreLuvButton(
                    text = "Reset Filter",
                    onClick = onResetFilters,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                )
                PreLuvButton(
                    text = "Ubah Filter",
                    onClick = onOpenFilterSheet,
                    variant = PreLuvButtonVariant.Outline,
                    fillMaxWidth = true,
                )
            }
        }
    }
}

/**
 * Screen 3: ITEM-1..3 Detail Pakaian
 */
@Composable
fun BuyerItemDetailScreen(
    listingId: String,
    uiState: BuyerUiState,
    resolvePhotoUrl: (String) -> String?,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenDefectPhoto: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenOfferSheet: (ItemDetail) -> Unit,
    onOpenReportSheet: (ItemDetail) -> Unit,
    onOpenSwapPreview: (String) -> Unit,
    onManageOwnListing: (String) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val detail = uiState.selectedDetail?.takeIf { it.listingId == listingId }
    var selectedRole by remember(listingId) { mutableStateOf(PhotoRole.FRONT) }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            if (detail != null) {
                Surface(
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (detail.isOwnedByViewer) {
                            PreLuvButton(
                                text = "Kelola Listing",
                                onClick = { onManageOwnListing(detail.listingId) },
                                variant = PreLuvButtonVariant.Dark,
                                fillMaxWidth = true,
                            )
                        } else {
                            GlassCircleIconButton(
                                icon = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Chat Penjual",
                                onClick = { onOpenChat(detail.listingId) },
                            )
                            if (detail.product.swapEnabled) {
                                GlassCircleIconButton(
                                    icon = Icons.Outlined.SwapHoriz,
                                    contentDescription = "Tukar Tambah",
                                    onClick = { onOpenSwapPreview(detail.listingId) },
                                    iconTint = colors.actionPrimary,
                                )
                            }
                            val isAvailable = detail.availabilityStatus == AvailabilityStatus.AVAILABLE
                            PreLuvButton(
                                text = if (isAvailable) "Ajukan Tawaran" else detail.availabilityStatus.labelId,
                                onClick = { onOpenOfferSheet(detail) },
                                variant = PreLuvButtonVariant.Primary,
                                enabled = isAvailable && !uiState.isSubmitting,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (detail == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                BuyerTopHeader(title = "Detail Pakaian", onBack = onBack)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(PreLuvSpacing.Lg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (uiState.isLoading) "Memuat detail pakaian..." else "Pakaian tidak ditemukan.",
                        style = PreLuvTypography.Body,
                        color = colors.textSecondary,
                    )
                }
            }
            return@Scaffold
        }

        val activePhoto = detail.photoForRole(selectedRole) ?: detail.photos.firstOrNull()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            // 4:5 Studio Photo Stage with floating glass controls + right thumbnail rail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f)
                    .background(colors.stage),
            ) {
                BuyerGarmentStageImage(
                    imageUrl = activePhoto?.let { resolvePhotoUrl(it.objectPath) },
                    title = detail.product.title,
                    isDefectView = selectedRole == PhotoRole.DEFECT,
                    cornerRadius = 0.dp,
                    modifier = Modifier.fillMaxSize(),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassCircleIconButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        onClick = onBack,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm)) {
                        GlassCircleIconButton(
                            icon = if (detail.isFavorited) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorit",
                            onClick = { onToggleFavorite(detail.listingId) },
                            iconTint = if (detail.isFavorited) colors.statusErrorFg else colors.textPrimary,
                        )
                        GlassCircleIconButton(
                            icon = Icons.Outlined.Flag,
                            contentDescription = "Laporkan Listing",
                            onClick = { onOpenReportSheet(detail) },
                        )
                    }
                }

                // Vertical 4-angle photo switcher on right side matching Figma Screen 3
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = PreLuvSpacing.Md),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PhotoRole.entries.forEach { role ->
                        val rolePhoto = detail.photoForRole(role)
                        val isSelected = selectedRole == role
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(PreLuvRadius.Small))
                                .clickable {
                                    selectedRole = role
                                },
                            shape = RoundedCornerShape(PreLuvRadius.Small),
                            color = colors.surface,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) colors.actionPrimary else colors.borderSubtle,
                            ),
                        ) {
                            BuyerGarmentStageImage(
                                imageUrl = rolePhoto?.let { resolvePhotoUrl(it.objectPath) },
                                title = detail.product.title,
                                isDefectView = role == PhotoRole.DEFECT,
                                cornerRadius = PreLuvRadius.Small,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.ScreenMargin),
                verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
            ) {
                if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                    BuyerFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }

                Text(
                    text = detail.product.title,
                    style = PreLuvTypography.ScreenTitle,
                    color = colors.textPrimary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = formatRupiah(detail.product.priceIdr),
                        style = PreLuvTypography.Price,
                        color = colors.actionPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PreLuvStatusPill(
                            text = detail.availabilityStatus.labelId,
                            tone = availabilityStatusTone(detail.availabilityStatus),
                        )
                        if (detail.product.swapEnabled) {
                            PreLuvStatusPill(
                                text = "Tukar Tambah",
                                tone = PreLuvStatusTone.Reserved,
                            )
                        }
                    }
                }

                PreLuvMetaChips(
                    items = listOf(
                        detail.categoryLabel,
                        DistrictOption.displayLabel(detail.product.districtCode),
                    ),
                )

                // ITEM-3: Separated factory size_label vs measured cm rows
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Surface(
                        modifier = Modifier.weight(0.38f),
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Column(
                            modifier = Modifier.padding(PreLuvSpacing.Md),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Label Pabrik",
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = detail.product.sizeLabel,
                                style = PreLuvTypography.SectionTitle,
                                color = colors.textPrimary,
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(0.62f),
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = colors.actionSelected,
                    ) {
                        Column(
                            modifier = Modifier.padding(PreLuvSpacing.Md),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Ukuran Terukur (cm)",
                                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                color = colors.actionSelectedFg,
                            )
                            if (detail.measurements.isEmpty()) {
                                Text(
                                    text = "Belum ada ukuran sentimeter",
                                    style = PreLuvTypography.Caption,
                                    color = colors.actionSelectedFg,
                                )
                            } else {
                                detail.measurements.forEach { m ->
                                    val label = MeasurementType.fromDb(m.measurementType).labelId
                                    Text(
                                        text = "$label ${formatCmValue(m.valueCm)}",
                                        style = PreLuvTypography.Meta.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.actionSelectedFg,
                                    )
                                }
                            }
                        }
                    }
                }

                // ITEM-2: Condition note ("Info dari Penjual") + Foto Cacat trigger
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(PreLuvRadius.Card))
                        .clickable { onOpenDefectPhoto(detail.listingId) },
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.statusReservedBg,
                ) {
                    Row(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Kondisi ${detail.product.conditionCode} (Info dari Penjual)",
                                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                color = colors.statusReservedFg,
                            )
                            Text(
                                text = detail.product.defectDescription?.takeIf { it.isNotBlank() }
                                    ?: detail.product.description.ifBlank { "Periksa foto bukti cacat sebelum menawar." },
                                style = PreLuvTypography.Caption,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(PreLuvSpacing.Sm))
                        PreLuvStatusPill(
                            text = "Foto Cacat",
                            tone = PreLuvStatusTone.Dark,
                        )
                    }
                }

                // ITEM-1: Seller privacy lock (never reveals phone/email before active COD)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val sellerName = detail.sellerProfile?.displayName ?: "Penjual Kampus"
                            BuyerAvatarCircle(displayName = sellerName, size = 40.dp)
                            Column {
                                Text(
                                    text = sellerName,
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = DistrictOption.displayLabel(detail.product.districtCode),
                                    style = PreLuvTypography.Caption,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Screen 4: ITEM-2 Foto Cacat & Kondisi
 * Ensures seller condition & defect notes stay readable even if remote Coil photo loading fails.
 */
@Composable
fun BuyerDefectPhotoScreen(
    listingId: String,
    uiState: BuyerUiState,
    resolvePhotoUrl: (String) -> String?,
    onBack: () -> Unit,
    onOpenReport: (ItemDetail) -> Unit,
) {
    val colors = PreLuvColors.current
    val detail = uiState.selectedDetail?.takeIf { it.listingId == listingId }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BuyerTopHeader(
                title = "Foto Cacat & Kondisi",
                onBack = onBack,
                trailingContent = {
                    if (detail != null) {
                        GlassCircleIconButton(
                            icon = Icons.Outlined.Flag,
                            contentDescription = "Laporkan",
                            onClick = { onOpenReport(detail) },
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                color = colors.background,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
                ) {
                    PreLuvButton(
                        text = "Kembali ke Detail",
                        onClick = onBack,
                        variant = PreLuvButtonVariant.Outline,
                        fillMaxWidth = true,
                    )
                }
            }
        },
    ) { innerPadding ->
        if (detail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Detail kondisi pakaian tidak tersedia.",
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
            }
            return@Scaffold
        }

        val defectPhoto = detail.photoForRole(PhotoRole.DEFECT) ?: detail.photos.lastOrNull()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.ScreenMargin),
        ) {
            BuyerGarmentStageImage(
                imageUrl = defectPhoto?.let { resolvePhotoUrl(it.objectPath) },
                title = detail.product.title,
                isDefectView = true,
                cornerRadius = PreLuvRadius.Large,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreLuvStatusPill(
                    text = "Info dari penjual",
                    tone = PreLuvStatusTone.Reserved,
                )
                PreLuvStatusPill(
                    text = "Kondisi ${detail.product.conditionCode}",
                    tone = PreLuvStatusTone.Available,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Large),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Text(
                        text = "Catatan Kondisi & Cacat",
                        style = PreLuvTypography.SectionTitle,
                        color = colors.textPrimary,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Small),
                        color = colors.stage,
                    ) {
                        Text(
                            text = detail.product.defectDescription?.takeIf { it.isNotBlank() }
                                ?: "Penjual tidak mencatat cacat khusus pada pakaian ini.",
                            style = PreLuvTypography.Body,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(PreLuvSpacing.Md),
                        )
                    }
                    if (detail.product.description.isNotBlank()) {
                        Text(
                            text = detail.product.description,
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }
                    val measurementChips = buildList {
                        add("Label ${detail.product.sizeLabel}")
                        detail.measurements.forEach { m ->
                            add("${MeasurementType.fromDb(m.measurementType).labelId} ${formatCmValue(m.valueCm)}")
                        }
                    }
                    PreLuvMetaChips(items = measurementChips, compact = true)
                }
            }
        }
    }
}

/**
 * Screen 5: WISH-1 Favorit
 * Keyed LazyColumn keeping sold favorites visible with 'Terjual' badge and disabled CTA.
 */
@Composable
fun BuyerFavoritesScreen(
    uiState: BuyerUiState,
    showAdminTab: Boolean,
    resolvePhotoUrl: (String) -> String?,
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onRemoveFavorite: (favoriteId: String, listingId: String) -> Unit,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BuyerTopHeader(
                title = "Favorit Saya",
                onBack = onBack,
                trailingContent = {
                    PreLuvStatusPill(
                        text = "${uiState.favorites.size} Barang",
                        tone = PreLuvStatusTone.Available,
                    )
                },
            )
        },
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Jelajah,
                showAdminTab = showAdminTab,
                onTabSelected = onNavigateTab,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .padding(horizontal = PreLuvSpacing.Lg),
            contentPadding = PaddingValues(
                top = PreLuvSpacing.Sm,
                bottom = innerPadding.calculateBottomPadding() + PreLuvSpacing.Lg,
            ),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "fav_feedback") {
                    BuyerFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            if (uiState.favorites.isEmpty()) {
                item(key = "fav_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Large),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Column(
                            modifier = Modifier.padding(PreLuvSpacing.Xl),
                            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        ) {
                            Text(
                                text = "Belum Ada Favorit",
                                style = PreLuvTypography.SectionTitle,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Ketuk ikon hati pada pakaian di katalog untuk menyimpannya di sini.",
                                style = PreLuvTypography.Body,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.favorites,
                    key = { it.favoriteId },
                ) { fav ->
                    val isSoldOrUnavailable = fav.isSoldOrUnavailable
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Large),
                        color = if (isSoldOrUnavailable) colors.statusClosedBg else colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Column(
                            modifier = Modifier.padding(PreLuvSpacing.Md),
                            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                BuyerGarmentStageImage(
                                    imageUrl = fav.coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                                    title = fav.product.title,
                                    cornerRadius = PreLuvRadius.Small,
                                    modifier = Modifier.size(width = 64.dp, height = 76.dp),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = fav.product.title,
                                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSoldOrUnavailable) colors.statusClosedFg else colors.textPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = formatRupiah(fav.product.priceIdr),
                                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSoldOrUnavailable) colors.statusClosedFg else colors.actionPrimary,
                                    )
                                    PreLuvMetaChips(
                                        items = listOf(
                                            fav.product.sizeLabel,
                                            DistrictOption.displayLabel(fav.product.districtCode),
                                        ),
                                        compact = true,
                                    )
                                }
                                PreLuvStatusPill(
                                    text = fav.availabilityStatus.labelId,
                                    tone = availabilityStatusTone(fav.availabilityStatus),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                            ) {
                                PreLuvButton(
                                    text = if (isSoldOrUnavailable) fav.availabilityStatus.labelId else "Buka Detail",
                                    onClick = { onOpenDetail(fav.listingId) },
                                    variant = PreLuvButtonVariant.Primary,
                                    enabled = !isSoldOrUnavailable,
                                    modifier = Modifier.weight(1f),
                                )
                                PreLuvButton(
                                    text = "Hapus",
                                    onClick = { onRemoveFavorite(fav.favoriteId, fav.listingId) },
                                    variant = PreLuvButtonVariant.Outline,
                                    leadingIcon = Icons.Outlined.DeleteOutline,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
