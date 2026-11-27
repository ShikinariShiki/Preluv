package id.ac.ub.preluv.feature.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DeletionStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.MeasurementType
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.model.ReportStatus
import id.ac.ub.preluv.core.model.ReportTargetType
import id.ac.ub.preluv.ui.components.GlassCircleIconButton
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvMetaChips
import id.ac.ub.preluv.ui.components.PreLuvNavTab
import id.ac.ub.preluv.ui.components.PreLuvOverlayDialog
import id.ac.ub.preluv.ui.components.PreLuvOverlaySheet
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.components.PreLuvTextField
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Screen 1: MOD-3 Dashboard Admin PreLuv
 */
@Composable
fun AdminDashboardScreen(
    uiState: AdminUiState,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    onOpenCategories: () -> Unit,
    onOpenModerationQueue: () -> Unit,
    onOpenReportsQueue: () -> Unit,
    onOpenBlocksAndAccount: () -> Unit,
    onOpenAuth: () -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val districtLabel = DistrictOption.displayLabel(
        uiState.currentDistrictCode ?: DistrictOption.LOWOKWARU.code,
    )

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Admin,
                showAdminTab = true,
                onTabSelected = onNavigateTab,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = PreLuvSpacing.Lg),
            contentPadding = PaddingValues(
                top = PreLuvSpacing.Md,
                bottom = innerPadding.calculateBottomPadding() + PreLuvSpacing.Lg,
            ),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Dashboard Admin PreLuv",
                        style = PreLuvTypography.ScreenTitle,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(PreLuvSpacing.Sm))
                    PreLuvStatusPill(
                        text = uiState.sourceMode.badgeLabel,
                        tone = if (uiState.sourceMode == AdminDataSourceMode.LIVE_SUPABASE) {
                            PreLuvStatusTone.Available
                        } else {
                            PreLuvStatusTone.Reserved
                        },
                    )
                }
            }

            item(key = "meta_chips") {
                PreLuvMetaChips(
                    items = listOf(uiState.currentDisplayName, "Moderator", districtLabel),
                )
            }

            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "banner_feedback") {
                    AdminFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            if (!uiState.isAdmin) {
                item(key = "role_guard_banner") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = colors.statusErrorBg,
                        border = BorderStroke(1.dp, colors.statusErrorFg.copy(alpha = 0.35f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        ) {
                            Text(
                                text = "Akses Moderasi Terbatas",
                                style = PreLuvTypography.SectionTitle,
                                color = colors.statusErrorFg,
                            )
                            Text(
                                text = "Mutasi kategori, produk, dan laporan hanya diizinkan bagi akun dengan peran admin aktif.",
                                style = PreLuvTypography.Body,
                                color = colors.textPrimary,
                            )
                            if (!uiState.isAuthenticated) {
                                PreLuvButton(
                                    text = "Masuk sebagai Admin",
                                    onClick = onOpenAuth,
                                    variant = PreLuvButtonVariant.Danger,
                                    fillMaxWidth = true,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "metrics_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    AdminMetricTile(
                        count = uiState.metrics.pendingProductsCount,
                        label = "Menunggu",
                        containerColor = colors.statusReservedBg,
                        contentColor = colors.statusReservedFg,
                        onClick = onOpenModerationQueue,
                        modifier = Modifier.weight(1f),
                    )
                    AdminMetricTile(
                        count = uiState.metrics.openReportsCount,
                        label = "Laporan",
                        containerColor = colors.statusErrorBg,
                        contentColor = colors.statusErrorFg,
                        onClick = onOpenReportsQueue,
                        modifier = Modifier.weight(1f),
                    )
                    AdminMetricTile(
                        count = uiState.metrics.activeCategoriesCount,
                        label = "Kategori",
                        containerColor = colors.actionSelected,
                        contentColor = colors.actionSelectedFg,
                        onClick = onOpenCategories,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item(key = "menu_categories") {
                AdminDashboardMenuCard(
                    icon = Icons.Outlined.Category,
                    iconTint = colors.actionPrimary,
                    title = "Kelola Kategori",
                    badgeText = "${uiState.metrics.activeCategoriesCount} Aktif",
                    badgeTone = PreLuvStatusTone.Available,
                    onClick = onOpenCategories,
                )
            }

            item(key = "menu_moderation") {
                AdminDashboardMenuCard(
                    icon = Icons.Outlined.Shield,
                    iconTint = colors.actionPrimary,
                    title = "Antrean Moderasi Produk",
                    badgeText = "${uiState.metrics.pendingProductsCount} Baru",
                    badgeTone = PreLuvStatusTone.Pending,
                    onClick = onOpenModerationQueue,
                )
            }

            item(key = "menu_reports") {
                AdminDashboardMenuCard(
                    icon = Icons.Outlined.Flag,
                    iconTint = colors.statusErrorFg,
                    title = "Antrean Laporan",
                    badgeText = "${uiState.metrics.openReportsCount} Tiket",
                    badgeTone = PreLuvStatusTone.Rejected,
                    onClick = onOpenReportsQueue,
                )
            }

            item(key = "menu_blocks") {
                AdminDashboardMenuCard(
                    icon = Icons.Outlined.Block,
                    iconTint = colors.textPrimary,
                    title = "Akun & Blokir",
                    badgeText = if (uiState.metrics.activeBlocksCount > 0) {
                        "${uiState.metrics.activeBlocksCount} Blokir"
                    } else {
                        "Aman"
                    },
                    badgeTone = PreLuvStatusTone.Closed,
                    onClick = onOpenBlocksAndAccount,
                )
            }

            item(key = "activity_log") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Column(
                        modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Xs),
                    ) {
                        Text(
                            text = "Aktivitas Terbaru",
                            style = PreLuvTypography.Control,
                            color = colors.textPrimary,
                        )
                        uiState.activityLogs.forEach { log ->
                            Text(
                                text = "${log.summary} pada ${log.timeLabel}",
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 2: MOD-3 Kelola Kategori
 */
@Composable
fun AdminCategoriesScreen(
    uiState: AdminUiState,
    onBack: () -> Unit,
    onOpenCreateCategory: () -> Unit,
    onOpenEditCategory: (CategoryDto) -> Unit,
    onOpenDeactivateDialog: (CategoryDto) -> Unit,
    onReactivateCategory: (String) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val parentLookup = uiState.categories.associate { it.categoryId to it.label }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            AdminTopHeader(title = "Kelola Kategori", onBack = onBack)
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
                        text = "Tambah Kategori Baru",
                        onClick = onOpenCreateCategory,
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                        leadingIcon = Icons.Outlined.Add,
                        enabled = uiState.isAdmin && !uiState.isSubmitting,
                    )
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = PreLuvSpacing.Lg),
            contentPadding = PaddingValues(vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            item(key = "category_rule_note") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.actionSelected,
                ) {
                    Text(
                        text = "Kategori terpakai dinonaktifkan agar relasi produk lama tetap aman.",
                        style = PreLuvTypography.Caption,
                        color = colors.actionSelectedFg,
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                    )
                }
            }

            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "feedback") {
                    AdminFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            items(
                items = uiState.categories,
                key = { it.categoryId },
            ) { category ->
                val parentLabel = category.parentId?.let { parentLookup[it] } ?: "Utama"
                val cardFill = if (category.isActive) colors.surface else colors.statusClosedBg
                val titleColor = if (category.isActive) colors.textPrimary else colors.statusClosedFg

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = cardFill,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Column(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = category.label,
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = titleColor,
                                )
                                PreLuvMetaChips(
                                    items = listOf(parentLabel),
                                    compact = true,
                                )
                            }
                            Spacer(modifier = Modifier.width(PreLuvSpacing.Sm))
                            PreLuvStatusPill(
                                text = if (category.isActive) "Aktif" else "Nonaktif",
                                tone = if (category.isActive) {
                                    PreLuvStatusTone.Available
                                } else {
                                    PreLuvStatusTone.Closed
                                },
                            )
                        }

                        if (!category.description.isNullOrBlank()) {
                            Text(
                                text = category.description.orEmpty(),
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        ) {
                            PreLuvButton(
                                text = "Ubah",
                                onClick = { onOpenEditCategory(category) },
                                variant = PreLuvButtonVariant.Outline,
                                enabled = uiState.isAdmin && !uiState.isSubmitting,
                                modifier = Modifier.weight(1f),
                            )
                            if (category.isActive) {
                                PreLuvButton(
                                    text = "Nonaktifkan",
                                    onClick = { onOpenDeactivateDialog(category) },
                                    variant = PreLuvButtonVariant.DangerSoft,
                                    enabled = uiState.isAdmin && !uiState.isSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                PreLuvButton(
                                    text = "Aktifkan",
                                    onClick = { onReactivateCategory(category.categoryId) },
                                    variant = PreLuvButtonVariant.Secondary,
                                    enabled = uiState.isAdmin && !uiState.isSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 3: MOD-3 Antrean Moderasi Produk
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminModerationQueueScreen(
    uiState: AdminUiState,
    resolvePhotoUrl: (String) -> String?,
    onBack: () -> Unit,
    onSelectFilter: (ProductModerationFilter) -> Unit,
    onOpenDetail: (String) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val countsByStatus = ModerationStatus.entries.associateWith { status ->
        uiState.moderationProducts.count { it.moderationStatus == status }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            AdminTopHeader(title = "Moderasi Produk", onBack = onBack)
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
                        text = "Kembali ke Dashboard",
                        onClick = onBack,
                        variant = PreLuvButtonVariant.Outline,
                        fillMaxWidth = true,
                    )
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = PreLuvSpacing.Lg),
            contentPadding = PaddingValues(vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            item(key = "status_filters") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    ProductModerationFilter.entries.forEach { filter ->
                        val count = countsByStatus[filter.status] ?: 0
                        val selected = uiState.moderationFilter == filter
                        AdminFilterChip(
                            label = if (count > 0) "${filter.label} ($count)" else filter.label,
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                        )
                    }
                }
            }

            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "feedback") {
                    AdminFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            if (uiState.filteredModerationProducts.isEmpty()) {
                item(key = "empty_mod_queue") {
                    AdminEmptyStateCard(
                        title = "Antrean Kosong",
                        description = "Belum ada listing dengan status ${uiState.moderationFilter.label}.",
                    )
                }
            } else {
                items(
                    items = uiState.filteredModerationProducts,
                    key = { it.listingId },
                ) { item ->
                    val coverPhoto = item.photos.firstOrNull { it.isCover } ?: item.photos.firstOrNull()
                    val statusTone = moderationTone(item.moderationStatus)
                    val borderColor = when (item.moderationStatus) {
                        ModerationStatus.PENDING -> colors.statusReservedFg.copy(alpha = 0.65f)
                        ModerationStatus.REJECTED -> colors.statusErrorFg.copy(alpha = 0.45f)
                        else -> colors.borderSubtle
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Large),
                        color = colors.surface,
                        border = BorderStroke(1.2.dp, borderColor),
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
                                AdminListingThumbnail(
                                    imageUrl = coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                                    contentDescription = item.product.title,
                                    modifier = Modifier.size(width = 64.dp, height = 76.dp),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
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
                                    PreLuvMetaChips(
                                        items = listOf(
                                            item.sellerName,
                                            DistrictOption.displayLabel(item.product.districtCode),
                                        ),
                                        compact = true,
                                    )
                                    PreLuvStatusPill(
                                        text = item.moderationStatus.labelId,
                                        tone = statusTone,
                                    )
                                }
                            }

                            if (!item.product.moderationNote.isNullOrBlank()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(PreLuvRadius.Small),
                                    color = if (item.moderationStatus == ModerationStatus.REJECTED) {
                                        colors.statusErrorBg
                                    } else {
                                        colors.statusClosedBg
                                    },
                                ) {
                                    Text(
                                        text = "Catatan: ${item.product.moderationNote}",
                                        style = PreLuvTypography.Caption,
                                        color = colors.textPrimary,
                                        modifier = Modifier.padding(PreLuvSpacing.Sm),
                                    )
                                }
                            }

                            PreLuvButton(
                                text = "Tinjau Produk",
                                onClick = { onOpenDetail(item.listingId) },
                                variant = if (item.moderationStatus == ModerationStatus.PENDING) {
                                    PreLuvButtonVariant.Primary
                                } else {
                                    PreLuvButtonVariant.Outline
                                },
                                fillMaxWidth = true,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 4: MOD-3 Detail Tinjau Produk
 */
@Composable
fun AdminModerationDetailScreen(
    listingId: String,
    uiState: AdminUiState,
    resolvePhotoUrl: (String) -> String?,
    onBack: () -> Unit,
    onApprove: (String) -> Unit,
    onOpenRejectSheet: (AdminModerationProductItem) -> Unit,
    onOpenHideSheet: (AdminModerationProductItem) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val item = uiState.moderationProducts.firstOrNull { it.listingId == listingId }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            AdminTopHeader(title = "Tinjau Produk", onBack = onBack)
        },
        bottomBar = {
            if (item != null) {
                Surface(
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        PreLuvButton(
                            text = "Setujui & Tayangkan",
                            onClick = { onApprove(item.listingId) },
                            variant = PreLuvButtonVariant.Primary,
                            fillMaxWidth = true,
                            enabled = uiState.isAdmin && !uiState.isSubmitting,
                            loading = uiState.isSubmitting,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        ) {
                            PreLuvButton(
                                text = "Tolak & Catat",
                                onClick = { onOpenRejectSheet(item) },
                                variant = PreLuvButtonVariant.DangerSoft,
                                enabled = uiState.isAdmin && !uiState.isSubmitting,
                                modifier = Modifier.weight(1f),
                            )
                            PreLuvButton(
                                text = "Sembunyikan",
                                onClick = { onOpenHideSheet(item) },
                                variant = PreLuvButtonVariant.Outline,
                                enabled = uiState.isAdmin && !uiState.isSubmitting,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (item == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(PreLuvSpacing.Lg),
                contentAlignment = Alignment.Center,
            ) {
                AdminEmptyStateCard(
                    title = "Produk Tidak Ditemukan",
                    description = "Data listing tidak tersedia atau sudah diperbarui.",
                )
            }
            return@Scaffold
        }

        val measurementLabels = buildList {
            add("Label ${item.product.sizeLabel}")
            item.measurements.forEach { m ->
                val type = MeasurementType.fromDb(m.measurementType)
                val formatted = if (m.valueCm % 1.0 == 0.0) {
                    m.valueCm.toInt().toString()
                } else {
                    m.valueCm.toString()
                }
                add("${type.labelId} $formatted cm")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.ScreenMargin),
        ) {
            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                AdminFeedbackBanner(
                    message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                    isError = uiState.errorMessage != null,
                    onDismiss = onDismissFeedback,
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
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                ) {
                    PreLuvStatusPill(
                        text = item.moderationStatus.labelId,
                        tone = moderationTone(item.moderationStatus),
                    )
                    Text(
                        text = item.product.title,
                        style = PreLuvTypography.ScreenTitle,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = formatRupiah(item.product.priceIdr),
                        style = PreLuvTypography.Price,
                        color = colors.actionPrimary,
                    )
                    PreLuvMetaChips(
                        items = listOf(
                            item.sellerName,
                            DistrictOption.displayLabel(item.product.districtCode),
                            item.categoryLabel,
                        ),
                    )

                    Text(
                        text = "Galeri 4 Sudut Pakaian",
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        items(
                            items = PhotoRole.entries,
                            key = { it.dbValue },
                        ) { role ->
                            val photo = item.photos.firstOrNull { it.photoRole == role.dbValue }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                AdminListingThumbnail(
                                    imageUrl = photo?.let { resolvePhotoUrl(it.objectPath) },
                                    contentDescription = role.labelId,
                                    modifier = Modifier.size(width = 88.dp, height = 104.dp),
                                )
                                Text(
                                    text = role.labelId,
                                    style = PreLuvTypography.Caption,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Ukuran Label dan Sentimeter",
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )
                    PreLuvMetaChips(items = measurementLabels)

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Small),
                        color = colors.stage,
                    ) {
                        Column(
                            modifier = Modifier.padding(PreLuvSpacing.Md),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Kondisi ${item.product.conditionCode} (Info dari Penjual)",
                                style = PreLuvTypography.Control,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = item.product.description.ifBlank { "Tidak ada catatan tambahan." },
                                style = PreLuvTypography.Body,
                                color = colors.textSecondary,
                            )
                            if (!item.product.defectDescription.isNullOrBlank()) {
                                Text(
                                    text = "Catatan cacat: ${item.product.defectDescription}",
                                    style = PreLuvTypography.Meta,
                                    color = colors.statusErrorFg,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Card),
                color = colors.actionSelected,
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Text(
                        text = "Pemeriksaan Aturan Konten",
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.actionSelectedFg,
                    )
                    listOf(
                        "Kategori termasuk pakaian layak pakai (${item.categoryLabel})",
                        "Foto 4 sudut dan ukuran sentimeter siap ditinjau",
                        "Tidak memuat nomor kontak pribadi di deskripsi",
                    ).forEach { checkText ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = colors.actionSelectedFg,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = checkText,
                                style = PreLuvTypography.Caption,
                                color = colors.textPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 5: MOD-3 Antrean Laporan Pelanggaran
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminReportsQueueScreen(
    uiState: AdminUiState,
    onBack: () -> Unit,
    onSelectFilter: (ReportQueueFilter) -> Unit,
    onOpenResolveSheet: (AdminReportItem, ReportStatus) -> Unit,
    onJumpToModerationDetail: (String) -> Unit,
    onJumpToBlockAccount: (String?, String?) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current

    Scaffold(
        containerColor = colors.background,
        topBar = {
            AdminTopHeader(title = "Laporan Pelanggaran", onBack = onBack)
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
                        text = "Kembali ke Dashboard",
                        onClick = onBack,
                        variant = PreLuvButtonVariant.Outline,
                        fillMaxWidth = true,
                    )
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = PreLuvSpacing.Lg),
            contentPadding = PaddingValues(vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            item(key = "report_filters") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    ReportQueueFilter.entries.forEach { filter ->
                        AdminFilterChip(
                            label = filter.label,
                            selected = uiState.reportFilter == filter,
                            onClick = { onSelectFilter(filter) },
                        )
                    }
                }
            }

            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "feedback") {
                    AdminFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            if (uiState.filteredReports.isEmpty()) {
                item(key = "empty_reports") {
                    AdminEmptyStateCard(
                        title = "Tidak Ada Tiket",
                        description = "Belum ada laporan pelanggaran pada filter ini.",
                    )
                }
            } else {
                items(
                    items = uiState.filteredReports,
                    key = { it.reportId },
                ) { item ->
                    val status = item.reportStatus
                    val isClosed = status == ReportStatus.RESOLVED || status == ReportStatus.DISMISSED
                    val targetType = ReportTargetType.fromDb(item.report.targetType)

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Large),
                        color = if (isClosed) colors.statusClosedBg else colors.surface,
                        border = BorderStroke(
                            width = 1.2.dp,
                            color = if (status == ReportStatus.OPEN) {
                                colors.statusErrorFg.copy(alpha = 0.6f)
                            } else {
                                colors.borderSubtle
                            },
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Tiket ${item.ticketCode}",
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = when (status) {
                                        ReportStatus.OPEN -> colors.statusErrorFg
                                        ReportStatus.REVIEWED -> colors.statusReservedFg
                                        else -> colors.statusClosedFg
                                    },
                                )
                                PreLuvStatusPill(
                                    text = if (targetType == ReportTargetType.LISTING) "Listing" else "Akun",
                                    tone = when (status) {
                                        ReportStatus.OPEN -> PreLuvStatusTone.Rejected
                                        ReportStatus.REVIEWED -> PreLuvStatusTone.Pending
                                        else -> PreLuvStatusTone.Closed
                                    },
                                )
                            }

                            Text(
                                text = item.targetTitle,
                                style = PreLuvTypography.SectionTitle,
                                color = colors.textPrimary,
                            )

                            PreLuvMetaChips(
                                items = listOf("Pelapor ${item.reporterName}", status.labelId),
                                compact = true,
                            )

                            Text(
                                text = "Alasan: ${item.report.reasonCode}. ${item.report.notes.orEmpty()}".trim(),
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )

                            if (!item.report.resolution.isNullOrBlank()) {
                                Text(
                                    text = "Penyelesaian: ${item.report.resolution}",
                                    style = PreLuvTypography.Caption,
                                    color = colors.textPrimary,
                                )
                            }

                            if (!isClosed) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                                ) {
                                    PreLuvButton(
                                        text = "Selesaikan",
                                        onClick = { onOpenResolveSheet(item, ReportStatus.RESOLVED) },
                                        variant = PreLuvButtonVariant.Danger,
                                        enabled = uiState.isAdmin && !uiState.isSubmitting,
                                        modifier = Modifier.weight(1f),
                                    )
                                    PreLuvButton(
                                        text = "Abaikan",
                                        onClick = { onOpenResolveSheet(item, ReportStatus.DISMISSED) },
                                        variant = PreLuvButtonVariant.Outline,
                                        enabled = uiState.isAdmin && !uiState.isSubmitting,
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                                ) {
                                    if (targetType == ReportTargetType.LISTING) {
                                        PreLuvButton(
                                            text = "Tinjau Listing",
                                            onClick = { onJumpToModerationDetail(item.report.targetId) },
                                            variant = PreLuvButtonVariant.Secondary,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (!item.targetAccountId.isNullOrBlank()) {
                                        PreLuvButton(
                                            text = "Blokir Akun",
                                            onClick = {
                                                onJumpToBlockAccount(item.targetAccountId, item.targetTitle)
                                            },
                                            variant = PreLuvButtonVariant.Outline,
                                            modifier = Modifier.weight(1f),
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
}

/**
 * Screen 6: MOD-2 & ACCT-1 Akun & Blokir
 */
@Composable
fun AdminAccountAndBlocksScreen(
    uiState: AdminUiState,
    showBottomNav: Boolean,
    onBack: (() -> Unit)?,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenAuth: () -> Unit,
    onSignOut: () -> Unit,
    onOpenBlockDialog: () -> Unit,
    onUnblock: (AdminBlockItem) -> Unit,
    onOpenDeletionScreen: () -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current

    Scaffold(
        containerColor = colors.background,
        topBar = {
            if (!showBottomNav && onBack != null) {
                AdminTopHeader(title = "Akun & Blokir", onBack = onBack)
            }
        },
        bottomBar = {
            if (showBottomNav) {
                LiquidGlassFloatingNav(
                    activeTab = PreLuvNavTab.Akun,
                    showAdminTab = uiState.isAdmin,
                    onTabSelected = onNavigateTab,
                )
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (showBottomNav) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = PreLuvSpacing.Lg),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + PreLuvSpacing.Md,
                bottom = innerPadding.calculateBottomPadding() + PreLuvSpacing.Lg,
            ),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            item(key = "profile_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Large),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(colors.actionSelected),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                tint = colors.actionSelectedFg,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = if (uiState.isAuthenticated) uiState.currentDisplayName else "Pengunjung PreLuv",
                                style = PreLuvTypography.SectionTitle,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = if (uiState.isAuthenticated) {
                                    uiState.currentEmail.ifBlank { "Akun Terverifikasi" }
                                } else {
                                    "Mode Tamu"
                                },
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )
                        }
                        PreLuvStatusPill(
                            text = when {
                                uiState.isAdmin -> "Admin"
                                uiState.isAuthenticated -> "Aktif"
                                else -> "Tamu"
                            },
                            tone = when {
                                uiState.isAdmin -> PreLuvStatusTone.Dark
                                uiState.isAuthenticated -> PreLuvStatusTone.Available
                                else -> PreLuvStatusTone.Closed
                            },
                        )
                    }
                }
            }

            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "feedback") {
                    AdminFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            if (!uiState.isAuthenticated) {
                item(key = "auth_cta") {
                    PreLuvButton(
                        text = "Masuk atau Daftar",
                        onClick = onOpenAuth,
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                    )
                }
            }

            if (uiState.isAdmin && showBottomNav) {
                item(key = "open_admin_dashboard") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(PreLuvRadius.Card))
                            .clickable(onClick = onOpenAdminDashboard),
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = colors.actionSelected,
                        border = BorderStroke(1.2.dp, colors.actionPrimary),
                    ) {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = PreLuvSpacing.MinTouchTarget)
                                .padding(PreLuvSpacing.ScreenMargin),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = colors.actionSelectedFg,
                                )
                                Text(
                                    text = "Buka Dashboard Admin PreLuv",
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = colors.actionSelectedFg,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.actionSelectedFg,
                            )
                        }
                    }
                }
            }

            item(key = "block_policy_card") {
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
                            text = "Kebijakan Blokir Akun",
                            style = PreLuvTypography.SectionTitle,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "1. Pesan baru antara kedua akun langsung ditolak setelah diblokir.",
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = "2. Status dan bantuan pada COD yang sedang aktif tetap tersedia.",
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                        PreLuvButton(
                            text = "Blokir Akun Terlapor",
                            onClick = onOpenBlockDialog,
                            variant = PreLuvButtonVariant.Outline,
                            fillMaxWidth = true,
                            leadingIcon = Icons.Outlined.Block,
                            enabled = uiState.isAuthenticated && !uiState.isSubmitting,
                        )
                    }
                }
            }

            item(key = "blocks_section_title") {
                Text(
                    text = "Daftar Akun Diblokir",
                    style = PreLuvTypography.SectionTitle,
                    color = colors.textPrimary,
                )
            }

            if (uiState.blocks.isEmpty()) {
                item(key = "empty_blocks") {
                    AdminEmptyStateCard(
                        title = "Belum Ada Akun Diblokir",
                        description = "Akun yang diblokir tidak dapat mengirim pesan baru ke akun Anda.",
                    )
                }
            } else {
                items(
                    items = uiState.blocks,
                    key = { it.blockId },
                ) { blockItem ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(PreLuvSpacing.Md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = blockItem.blockedDisplayName,
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                )
                                PreLuvMetaChips(
                                    items = listOf("Diblokir oleh ${blockItem.blockerDisplayName}"),
                                    compact = true,
                                )
                            }
                            Spacer(modifier = Modifier.width(PreLuvSpacing.Sm))
                            PreLuvButton(
                                text = "Buka Blokir",
                                onClick = { onUnblock(blockItem) },
                                variant = PreLuvButtonVariant.Outline,
                                enabled = uiState.isAuthenticated && !uiState.isSubmitting,
                            )
                        }
                    }
                }
            }

            item(key = "delete_account_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Large),
                    color = colors.statusErrorBg,
                ) {
                    Column(
                        modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        Text(
                            text = "Penghapusan Akun",
                            style = PreLuvTypography.SectionTitle,
                            color = colors.statusErrorFg,
                        )
                        Text(
                            text = "Tersedia melalui aplikasi dan jalur web pendukung PreLuv.",
                            style = PreLuvTypography.Caption,
                            color = colors.textPrimary,
                        )
                        PreLuvButton(
                            text = "Minta Penghapusan Akun",
                            onClick = onOpenDeletionScreen,
                            variant = PreLuvButtonVariant.Danger,
                            fillMaxWidth = true,
                            leadingIcon = Icons.Outlined.DeleteOutline,
                            enabled = uiState.isAuthenticated,
                        )
                    }
                }
            }

            if (uiState.isAuthenticated) {
                item(key = "sign_out_btn") {
                    PreLuvButton(
                        text = "Keluar dari Akun",
                        onClick = onSignOut,
                        variant = PreLuvButtonVariant.Ghost,
                        fillMaxWidth = true,
                    )
                }
            }
        }
    }
}

/**
 * Screen 7: ACCT-1..2 Permintaan Hapus Akun
 */
@Composable
fun AdminAccountDeletionScreen(
    uiState: AdminUiState,
    onBack: () -> Unit,
    onOpenConfirmDialog: () -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val impact = uiState.deletionImpact
    val existing = uiState.existingDeletionRequest

    Scaffold(
        containerColor = colors.background,
        topBar = {
            AdminTopHeader(title = "Hapus Akun", onBack = onBack)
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
                        text = "Ajukan Penghapusan Akun",
                        onClick = onOpenConfirmDialog,
                        variant = PreLuvButtonVariant.Danger,
                        fillMaxWidth = true,
                        leadingIcon = Icons.Outlined.DeleteOutline,
                        enabled = uiState.isAuthenticated && !uiState.isSubmitting,
                        loading = uiState.isSubmitting,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                AdminFeedbackBanner(
                    message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                    isError = uiState.errorMessage != null,
                    onDismiss = onDismissFeedback,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Large),
                color = colors.surface,
                border = BorderStroke(1.2.dp, colors.statusErrorFg),
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Text(
                        text = "Pratinjau Dampak Penghapusan",
                        style = PreLuvTypography.SectionTitle,
                        color = colors.statusErrorFg,
                    )
                    Text(
                        text = "1. ${impact.activeListingsCount} listing berstatus Tersedia atau Dipesan akan diarsipkan otomatis",
                        style = PreLuvTypography.Body,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "2. ${impact.activeCodCount} kesepakatan COD aktif harus diselesaikan atau dibatalkan dulu",
                        style = PreLuvTypography.Body,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "3. ${impact.openOffersCount} tawaran terbuka dan favorit dihapus setelah verifikasi selesai",
                        style = PreLuvTypography.Body,
                        color = colors.textPrimary,
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Large),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Xs),
                ) {
                    Text(
                        text = "Jalur Web Pendukung",
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "https://preluv-pam.web.app/hapus-akun",
                        style = PreLuvTypography.Meta,
                        color = colors.actionPrimary,
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Card),
                color = if (existing != null) colors.statusReservedBg else colors.actionSelected,
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Status Permintaan",
                            style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                            color = if (existing != null) {
                                colors.statusReservedFg
                            } else {
                                colors.actionSelectedFg
                            },
                        )
                        if (existing != null) {
                            val delStatus = DeletionStatus.fromDb(existing.status)
                            PreLuvStatusPill(
                                text = delStatus.labelId,
                                tone = PreLuvStatusTone.Pending,
                            )
                        }
                    }

                    Text(
                        text = if (existing != null) {
                            "Permintaan aktif sudah tercatat (${existing.requestId.take(8)}). Pengiriman ulang tetap menjaga satu permintaan unik."
                        } else {
                            "Belum ada permintaan aktif. Pengiriman ulang tetap mencatat satu permintaan unik."
                        },
                        style = PreLuvTypography.Caption,
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }
}

/**
 * Hosts all 5 Admin & Safety overlays via PreLuvOverlaySheet / PreLuvOverlayDialog.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOverlayHost(
    overlay: AdminOverlayState,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onUpdateCategoryForm: (parentGroupLabel: String?, label: String?, description: String?) -> Unit,
    onSubmitCategoryForm: () -> Unit,
    onConfirmSoftDeactivateCategory: () -> Unit,
    onUpdateModerationNote: (String) -> Unit,
    onSubmitModerationNote: () -> Unit,
    onUpdateReportResolution: (String) -> Unit,
    onSubmitReportResolution: () -> Unit,
    onSelectBlockTarget: (userId: String, displayName: String) -> Unit,
    onConfirmBlockAccount: () -> Unit,
    onConfirmDeletionRequest: () -> Unit,
) {
    val colors = PreLuvColors.current

    when (overlay) {
        AdminOverlayState.None -> Unit

        is AdminOverlayState.CategoryForm -> {
            PreLuvOverlaySheet(
                title = "Tambah atau Edit Kategori",
                onDismissRequest = onDismiss,
            ) {
                Text(
                    text = "Kelompok Induk",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    listOf("Atasan", "Bawahan", "Jaket & Luaran", "Tanpa Induk").forEach { grp ->
                        AdminFilterChip(
                            label = grp,
                            selected = overlay.parentGroupLabel == grp,
                            onClick = { onUpdateCategoryForm(grp, null, null) },
                        )
                    }
                }
                PreLuvTextField(
                    value = overlay.label,
                    onValueChange = { onUpdateCategoryForm(null, it, null) },
                    label = "Nama Jenis Pakaian",
                    placeholder = "Sweater Rajut",
                    errorText = overlay.validationError,
                )
                PreLuvTextField(
                    value = overlay.description,
                    onValueChange = { onUpdateCategoryForm(null, null, it) },
                    label = "Deskripsi Ringkas",
                    placeholder = "Atasan rajut hangat lengan panjang",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                )
                PreLuvButton(
                    text = "Simpan Kategori",
                    onClick = onSubmitCategoryForm,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                    loading = isSubmitting,
                )
            }
        }

        is AdminOverlayState.DeactivateCategoryConfirm -> {
            PreLuvOverlayDialog(
                title = "Nonaktifkan Kategori?",
                onDismissRequest = onDismiss,
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.statusReservedBg,
                ) {
                    Column(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Kategori ${overlay.category.label} tidak akan muncul pada form jual baru.",
                            style = PreLuvTypography.Control,
                            color = colors.statusReservedFg,
                        )
                        Text(
                            text = "Produk lama yang sudah memakai kategori ini tetap terbaca.",
                            style = PreLuvTypography.Caption,
                            color = colors.textPrimary,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    PreLuvButton(
                        text = "Batal",
                        onClick = onDismiss,
                        variant = PreLuvButtonVariant.Outline,
                        modifier = Modifier.weight(1f),
                    )
                    PreLuvButton(
                        text = "Nonaktifkan",
                        onClick = onConfirmSoftDeactivateCategory,
                        variant = PreLuvButtonVariant.Danger,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        is AdminOverlayState.ProductModerationNote -> {
            val confirmText = if (overlay.targetStatus == ModerationStatus.REJECTED) {
                "Simpan & Tolak"
            } else {
                "Simpan & Sembunyikan"
            }
            PreLuvOverlaySheet(
                title = "Catatan Moderasi",
                onDismissRequest = onDismiss,
            ) {
                Text(
                    text = "Templat Alasan Cepat",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    listOf(
                        "Bukan Pakaian" to "Produk berada di luar kategori pakaian PreLuv.",
                        "Foto Buram" to "Foto pakaian kurang jelas, mohon unggah ulang 4 sudut.",
                        "Kontak Pribadi" to "Deskripsi memuat nomor kontak pribadi yang dilarang.",
                    ).forEach { (chipLabel, template) ->
                        AdminFilterChip(
                            label = chipLabel,
                            selected = overlay.note == template,
                            onClick = { onUpdateModerationNote(template) },
                        )
                    }
                }
                PreLuvTextField(
                    value = overlay.note,
                    onValueChange = onUpdateModerationNote,
                    label = "Catatan untuk Penjual (${overlay.productTitle})",
                    placeholder = "Tuliskan alasan moderasi secara jelas",
                    errorText = overlay.validationError,
                    singleLine = false,
                    minLines = 3,
                    maxLines = 5,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    PreLuvButton(
                        text = "Batal",
                        onClick = onDismiss,
                        variant = PreLuvButtonVariant.Outline,
                    )
                    PreLuvButton(
                        text = confirmText,
                        onClick = onSubmitModerationNote,
                        variant = PreLuvButtonVariant.Danger,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        is AdminOverlayState.ReportResolutionSheet -> {
            PreLuvOverlaySheet(
                title = "Catatan Penyelesaian Laporan",
                onDismissRequest = onDismiss,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    listOf(
                        "Listing Disembunyikan" to "Listing disembunyikan dan catatan dikirim ke penjual.",
                        "Peringatan Akun" to "Peringatan pelanggaran telah dicatat pada akun terlapor.",
                        "Tidak Terbukti" to "Laporan diperiksa dan belum ditemukan pelanggaran aturan konten.",
                    ).forEach { (chipLabel, template) ->
                        AdminFilterChip(
                            label = chipLabel,
                            selected = overlay.resolution == template,
                            onClick = { onUpdateReportResolution(template) },
                        )
                    }
                }
                PreLuvTextField(
                    value = overlay.resolution,
                    onValueChange = onUpdateReportResolution,
                    label = "Keputusan (${overlay.reportItem.ticketCode})",
                    placeholder = "Tuliskan catatan penyelesaian",
                    errorText = overlay.validationError,
                    singleLine = false,
                    minLines = 3,
                    maxLines = 5,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    PreLuvButton(
                        text = "Batal",
                        onClick = onDismiss,
                        variant = PreLuvButtonVariant.Outline,
                    )
                    PreLuvButton(
                        text = "Simpan Keputusan",
                        onClick = onSubmitReportResolution,
                        variant = PreLuvButtonVariant.Primary,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        is AdminOverlayState.BlockAccountConfirm -> {
            PreLuvOverlayDialog(
                title = "Blokir Akun ${overlay.targetDisplayName}?",
                onDismissRequest = onDismiss,
            ) {
                if (overlay.selectableTargets.size > 1) {
                    Text(
                        text = "Pilih Akun Target",
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        overlay.selectableTargets.take(4).forEach { profile ->
                            AdminFilterChip(
                                label = profile.displayName,
                                selected = profile.userId == overlay.targetUserId,
                                onClick = { onSelectBlockTarget(profile.userId, profile.displayName) },
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.statusErrorBg,
                ) {
                    Column(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Pesan baru antara kedua akun akan langsung ditolak.",
                            style = PreLuvTypography.Control,
                            color = colors.statusErrorFg,
                        )
                        Text(
                            text = "Akses status dan bantuan pada COD aktif tetap tersedia.",
                            style = PreLuvTypography.Caption,
                            color = colors.textPrimary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    PreLuvButton(
                        text = "Batal",
                        onClick = onDismiss,
                        variant = PreLuvButtonVariant.Outline,
                        modifier = Modifier.weight(1f),
                    )
                    PreLuvButton(
                        text = "Ya, Blokir",
                        onClick = onConfirmBlockAccount,
                        variant = PreLuvButtonVariant.Danger,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        AdminOverlayState.DeletionRequestConfirm -> {
            PreLuvOverlayDialog(
                title = "Kirim Permintaan Hapus Akun?",
                onDismissRequest = onDismiss,
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.statusErrorBg,
                ) {
                    Column(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Tindakan ini mencatat permintaan penghapusan akun Anda.",
                            style = PreLuvTypography.Control,
                            color = colors.statusErrorFg,
                        )
                        Text(
                            text = "Pengetukan ulang tidak membuat permintaan ganda.",
                            style = PreLuvTypography.Caption,
                            color = colors.textPrimary,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    PreLuvButton(
                        text = "Batal",
                        onClick = onDismiss,
                        variant = PreLuvButtonVariant.Outline,
                        modifier = Modifier.weight(1f),
                    )
                    PreLuvButton(
                        text = "Kirim Permintaan",
                        onClick = onConfirmDeletionRequest,
                        variant = PreLuvButtonVariant.Danger,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminTopHeader(
    title: String,
    onBack: () -> Unit,
) {
    val colors = PreLuvColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm),
        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassCircleIconButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Kembali",
            onClick = onBack,
        )
        Text(
            text = title,
            style = PreLuvTypography.ScreenTitle,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AdminMetricTile(
    count: Int,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 72.dp)
            .clip(RoundedCornerShape(PreLuvRadius.Card))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(PreLuvRadius.Card),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.padding(PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = count.toString(),
                style = PreLuvTypography.ScreenTitle,
                color = contentColor,
            )
            Text(
                text = label,
                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AdminDashboardMenuCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    badgeText: String,
    badgeTone: PreLuvStatusTone,
    onClick: () -> Unit,
) {
    val colors = PreLuvColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PreLuvSpacing.MinTouchTarget)
            .clip(RoundedCornerShape(PreLuvRadius.Card))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(PreLuvRadius.Card),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = PreLuvSpacing.Md, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(PreLuvSpacing.Sm))
            Row(
                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreLuvStatusPill(text = badgeText, tone = badgeTone)
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun AdminFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = PreLuvColors.current
    Surface(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(PreLuvRadius.Pill))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = if (selected) colors.actionSelected else colors.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) colors.actionPrimary else colors.borderSubtle,
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) colors.actionSelectedFg else colors.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AdminListingThumbnail(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val context = LocalContext.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(PreLuvRadius.Small))
            .background(colors.stage),
        contentAlignment = Alignment.Center,
    ) {
        if (imageUrl.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = contentDescription,
                tint = colors.textSecondary,
                modifier = Modifier.size(24.dp),
            )
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = contentDescription,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun AdminFeedbackBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit,
) {
    val colors = PreLuvColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PreLuvRadius.Card))
            .clickable(onClick = onDismiss),
        shape = RoundedCornerShape(PreLuvRadius.Card),
        color = if (isError) colors.statusErrorBg else colors.actionSelected,
    ) {
        Text(
            text = message,
            style = PreLuvTypography.Caption,
            color = if (isError) colors.statusErrorFg else colors.actionSelectedFg,
            modifier = Modifier.padding(PreLuvSpacing.Md),
        )
    }
}

@Composable
private fun AdminEmptyStateCard(
    title: String,
    description: String,
) {
    val colors = PreLuvColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PreLuvRadius.Card),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(PreLuvSpacing.Lg),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Xs),
        ) {
            Text(
                text = title,
                style = PreLuvTypography.SectionTitle,
                color = colors.textPrimary,
            )
            Text(
                text = description,
                style = PreLuvTypography.Body,
                color = colors.textSecondary,
            )
        }
    }
}

private fun moderationTone(status: ModerationStatus): PreLuvStatusTone = when (status) {
    ModerationStatus.PENDING -> PreLuvStatusTone.Pending
    ModerationStatus.APPROVED -> PreLuvStatusTone.Approved
    ModerationStatus.REJECTED -> PreLuvStatusTone.Rejected
    ModerationStatus.HIDDEN -> PreLuvStatusTone.Closed
}
