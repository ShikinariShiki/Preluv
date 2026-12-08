package id.ac.ub.preluv.feature.admin

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DeletionStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.MeasurementType
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.model.ReportStatus
import id.ac.ub.preluv.core.model.ReportTargetType
import id.ac.ub.preluv.core.session.LocalAppPreferences
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.core.session.PreLuvThemeMode
import id.ac.ub.preluv.core.session.UserPreferredMode
import id.ac.ub.preluv.ui.components.GlassCircleIconButton
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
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
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Panel Admin",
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
                    Text(
                        text = "${uiState.currentDisplayName} · Moderator · $districtLabel",
                        style = PreLuvTypography.Caption,
                        color = colors.textSecondary,
                    )
                }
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
                                text = "Hanya akun admin aktif yang bisa mengubah kategori, meninjau produk, dan menyelesaikan laporan.",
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

            item(key = "admin_menu_group") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Large),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Outlined.Category,
                            title = "Kelola Kategori",
                            rightValue = "${uiState.metrics.activeCategoriesCount} aktif",
                            onClick = onOpenCategories,
                        )
                        ProfileGroupDivider()
                        ProfileMenuRow(
                            icon = PreLuvHairlineIcons.Shield,
                            title = "Moderasi Produk",
                            rightValue = "${uiState.metrics.pendingProductsCount} baru",
                            onClick = onOpenModerationQueue,
                        )
                        ProfileGroupDivider()
                        ProfileMenuRow(
                            icon = Icons.Outlined.Flag,
                            title = "Antrian Laporan",
                            rightValue = "${uiState.metrics.openReportsCount} tiket",
                            onClick = onOpenReportsQueue,
                        )
                        ProfileGroupDivider()
                        ProfileMenuRow(
                            icon = Icons.Outlined.Block,
                            title = "Akun Diblokir",
                            rightValue = if (uiState.metrics.activeBlocksCount > 0) {
                                "${uiState.metrics.activeBlocksCount} akun"
                            } else {
                                "Aman"
                            },
                            onClick = onOpenBlocksAndAccount,
                        )
                    }
                }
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
                                text = "${log.summary} · ${log.timeLabel}",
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
                        leadingIcon = PreLuvHairlineIcons.PlusCircle,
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
                        text = "Kategori yang sudah dipakai cukup dinonaktifkan agar data pakaian lama tetap aman.",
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
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = category.label,
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = titleColor,
                                )
                                Text(
                                    text = "Induk: $parentLabel",
                                    style = PreLuvTypography.Caption,
                                    color = colors.textSecondary,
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
 * Screen 3: MOD-3 Antrian Moderasi Produk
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
                        text = "Kembali ke Panel",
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
                        AdminFilterTile(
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
                        title = "Antrian Kosong",
                        description = "Belum ada produk dengan status ${uiState.moderationFilter.label}.",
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
                                    Text(
                                        text = "${item.sellerName} · ${DistrictOption.displayLabel(item.product.districtCode)}",
                                        style = PreLuvTypography.Caption,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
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
                    description = "Data produk tidak tersedia atau sudah diperbarui.",
                )
            }
            return@Scaffold
        }

        val measurementText = buildList {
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
        }.joinToString(" · ")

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
                    Text(
                        text = "${item.sellerName} · ${DistrictOption.displayLabel(item.product.districtCode)} · ${item.categoryLabel}",
                        style = PreLuvTypography.Caption,
                        color = colors.textSecondary,
                    )

                    Text(
                        text = "Foto Pakaian",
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
                        text = "Ukuran & Detail",
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = measurementText,
                        style = PreLuvTypography.Meta,
                        color = colors.textSecondary,
                    )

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
                                text = "Kondisi ${item.product.conditionCode}",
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
                        text = "Cek Kelayakan Konten",
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.actionSelectedFg,
                    )
                    listOf(
                        "Termasuk pakaian layak pakai (${item.categoryLabel})",
                        "Foto dan ukuran sentimeter siap ditinjau",
                        "Tidak mencantumkan nomor kontak pribadi",
                    ).forEach { checkText ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PreLuvHairlineIcons.Check,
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
 * Screen 5: MOD-3 Antrian Laporan Pelanggaran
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
                        text = "Kembali ke Panel",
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
                        AdminFilterTile(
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
                        description = "Belum ada laporan pada filter ini.",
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
                                    text = if (targetType == ReportTargetType.LISTING) "Produk" else "Akun",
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

                            Text(
                                text = "Pelapor ${item.reporterName} · ${status.labelId}",
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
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
                                            text = "Tinjau Produk",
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
 * Redesigned Profile Screen (ACCOUNT_HOME) replicating Pic 2's clean grouped-card hierarchy
 * in PreLuv V3 Light and Dark tokens, with hairline icons, live ID/EN language toggle,
 * live Theme selector, Manage Profile, COD appointments, and Sign Out -> Onboarding redirect.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileHomeScreen(
    uiState: AdminUiState,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenManageProfile: () -> Unit,
    onUploadAvatar: (ByteArray) -> Unit = {},
    onOpenSecurityAndBlocks: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenCodAppointments: () -> Unit,
    onOpenHelpCenter: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenDeletionScreen: () -> Unit,
    onOpenSignOutConfirm: () -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appPreferences = LocalAppPreferences.current
    val prefsState by appPreferences.state.collectAsStateWithLifecycle()
    val isEn = strings.language == PreLuvLanguage.EN

    var showAvatarSheet by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun handlePickedAvatarUri(uri: Uri) {
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                decodeAndCompressAvatar(context, uri)
            }
            if (bytes != null) {
                onUploadAvatar(bytes)
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val capturedUri = pendingCameraUri
        pendingCameraUri = null
        if (success && capturedUri != null) {
            handlePickedAvatarUri(capturedUri)
        }
    }

    fun launchCameraCapture() {
        val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
        val tempFile = File.createTempFile("avatar_", ".jpg", dir)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile,
        )
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            handlePickedAvatarUri(uri)
        }
    }

    val activeUserId = uiState.currentUserId?.takeIf { uiState.isAuthenticated }
    val avatarUrl = if (activeUserId != null) {
        uiState.currentAvatarUrl ?: appPreferences.getAvatarUrl(activeUserId)
    } else {
        null
    }

    val districtLabel = uiState.currentDistrictCode?.takeIf { it.isNotBlank() }?.let {
        DistrictOption.displayLabel(it)
    }

    val themeValueLabel = when (prefsState.themeMode) {
        PreLuvThemeMode.SYSTEM -> strings.themeSystem
        PreLuvThemeMode.LIGHT -> strings.themeLight
        PreLuvThemeMode.DARK -> strings.themeDark
    }
    val languageValueLabel = if (prefsState.language == PreLuvLanguage.EN) "English" else "Indonesia"

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Akun,
                showAdminTab = uiState.isAdmin,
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
                bottom = innerPadding.calculateBottomPadding() + PreLuvSpacing.Xl,
            ),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            item(key = "profile_top_title") {
                Text(
                    text = if (isEn) "Profile" else "Profil",
                    style = PreLuvTypography.ScreenTitle,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                )
            }

            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "profile_feedback") {
                    AdminFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            item(key = "profile_identity_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(PreLuvRadius.Large))
                        .clickable {
                            if (uiState.isAuthenticated) onOpenManageProfile() else onOpenAuth()
                        },
                    shape = RoundedCornerShape(PreLuvRadius.Large),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clickable {
                                    if (uiState.isAuthenticated && activeUserId != null) {
                                        showAvatarSheet = true
                                    } else {
                                        onOpenAuth()
                                    }
                                },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(colors.actionSelected)
                                    .align(Alignment.Center),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (uiState.isAuthenticated && activeUserId != null) {
                                    if (!avatarUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(avatarUrl)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = "Foto Profil",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        val initial = uiState.currentDisplayName
                                            .trim()
                                            .firstOrNull()
                                            ?.uppercaseChar()
                                            ?.toString()
                                            ?: "P"
                                        Text(
                                            text = initial,
                                            style = PreLuvTypography.ScreenTitle,
                                            color = colors.actionSelectedFg,
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = PreLuvHairlineIcons.User,
                                        contentDescription = null,
                                        tint = colors.actionSelectedFg,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            if (uiState.isAuthenticated && activeUserId != null) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(colors.surface)
                                        .border(1.dp, colors.borderSubtle, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = PreLuvHairlineIcons.Camera,
                                        contentDescription = "Ubah Foto Profil",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = if (uiState.isAuthenticated) {
                                    uiState.currentDisplayName
                                } else {
                                    strings.guestMode
                                },
                                style = PreLuvTypography.SectionTitle,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val subtitle = if (uiState.isAuthenticated) {
                                listOfNotNull(
                                    uiState.currentEmail.takeIf { it.isNotBlank() },
                                    districtLabel,
                                ).joinToString(" · ").ifBlank { strings.activeAccount }
                            } else {
                                if (isEn) {
                                    "Sign in to save clothes and arrange COD"
                                } else {
                                    "Masuk untuk simpan barang dan atur COD"
                                }
                            }
                            Text(
                                text = subtitle,
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (!uiState.isAuthenticated) {
                item(key = "profile_guest_cta") {
                    PreLuvButton(
                        text = if (isEn) "Sign in or Create Account" else "Masuk atau Daftar",
                        onClick = onOpenAuth,
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                    )
                }
            }

            // Section 1: Account / Akun
            item(key = "profile_section_account") {
                ProfileSectionGroup(title = strings.accountSection) {
                    ProfileMenuRow(
                        icon = PreLuvHairlineIcons.User,
                        title = strings.manageProfile,
                        rightValue = districtLabel,
                        onClick = {
                            if (uiState.isAuthenticated) onOpenManageProfile() else onOpenAuth()
                        },
                    )
                    ProfileGroupDivider()
                    ProfileMenuRow(
                        icon = PreLuvHairlineIcons.Lock,
                        title = if (isEn) "Password & Security" else strings.privacySecurityLabel,
                        rightValue = if (uiState.blocks.isNotEmpty()) "${uiState.blocks.size}" else null,
                        onClick = onOpenSecurityAndBlocks,
                    )
                    ProfileGroupDivider()
                    ProfileMenuRow(
                        icon = PreLuvHairlineIcons.Bell,
                        title = strings.notificationsLabel,
                        onClick = onOpenNotifications,
                    )
                    ProfileGroupDivider()
                    ProfileMenuRow(
                        icon = PreLuvHairlineIcons.Globe,
                        title = strings.languageLabel,
                        rightValue = languageValueLabel,
                        onClick = { appPreferences.toggleLanguage() },
                    )
                }
            }

            // Section 2: Preferences / Preferensi
            item(key = "profile_section_preferences") {
                ProfileSectionGroup(title = strings.preferencesSection) {
                    ProfileMenuRow(
                        icon = PreLuvHairlineIcons.Compass,
                        title = if (isEn) "About PreLuv" else "Tentang PreLuv",
                        onClick = onOpenAbout,
                    )
                    ProfileGroupDivider()
                    ProfileMenuRow(
                        icon = if (prefsState.themeMode == PreLuvThemeMode.DARK) {
                            PreLuvHairlineIcons.Moon
                        } else {
                            PreLuvHairlineIcons.Sun
                        },
                        title = if (isEn) "Theme" else "Tema",
                        rightValue = themeValueLabel,
                        onClick = onOpenThemePicker,
                    )
                    ProfileGroupDivider()
                    ProfileMenuRow(
                        icon = PreLuvHairlineIcons.Calendar,
                        title = if (isEn) "COD Appointments" else "Pesanan COD",
                        onClick = onOpenCodAppointments,
                    )
                }
            }

            // Section 3: Support / Bantuan
            item(key = "profile_section_support") {
                ProfileSectionGroup(title = strings.supportSection) {
                    ProfileMenuRow(
                        icon = PreLuvHairlineIcons.HelpCircle,
                        title = strings.helpCenterLabel,
                        onClick = onOpenHelpCenter,
                    )
                    if (uiState.isAdmin) {
                        ProfileGroupDivider()
                        ProfileMenuRow(
                            icon = PreLuvHairlineIcons.Shield,
                            title = strings.adminPanelLabel,
                            onClick = onOpenAdminDashboard,
                        )
                    }
                    if (uiState.isAuthenticated) {
                        ProfileGroupDivider()
                        ProfileMenuRow(
                            icon = PreLuvHairlineIcons.Trash,
                            title = if (isEn) "Request Account Deletion" else "Hapus Akun",
                            onClick = onOpenDeletionScreen,
                        )
                        ProfileGroupDivider()
                        ProfileMenuRow(
                            icon = PreLuvHairlineIcons.LogOut,
                            title = strings.logoutLabel,
                            tint = colors.statusErrorFg,
                            onClick = onOpenSignOutConfirm,
                        )
                    }
                }
            }
        }
    }

    if (showAvatarSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAvatarSheet = false },
            containerColor = colors.surface,
            contentColor = colors.textPrimary,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
                verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
            ) {
                Text(
                    text = "Foto Profil",
                    style = PreLuvTypography.SectionTitle,
                    color = colors.textPrimary,
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showAvatarSheet = false
                            val hasCamera = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasCamera) {
                                launchCameraCapture()
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.background,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.Camera,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Ambil Foto (Kamera)",
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showAvatarSheet = false
                            galleryPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.background,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Pilih dari Galeri",
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(PreLuvSpacing.Sm))
            }
        }
    }
}

private fun decodeAndCompressAvatar(context: Context, uri: Uri): ByteArray? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val rawWidth = bounds.outWidth
    val rawHeight = bounds.outHeight
    if (rawWidth <= 0 || rawHeight <= 0) return null

    var sampleSize = 1
    while ((rawWidth / sampleSize) > 1024 || (rawHeight / sampleSize) > 1024) {
        sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val decoded = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, decodeOpts)
    } ?: return null

    val maxDim = 512
    val scale = minOf(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height, 1f)
    val targetWidth = (decoded.width * scale).toInt().coerceAtLeast(1)
    val targetHeight = (decoded.height * scale).toInt().coerceAtLeast(1)
    val scaled = if (scale < 1f) {
        Bitmap.createScaledBitmap(decoded, targetWidth, targetHeight, true).also {
            if (it !== decoded) decoded.recycle()
        }
    } else {
        decoded
    }

    return ByteArrayOutputStream().use { out ->
        scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
        scaled.recycle()
        out.toByteArray()
    }
}

/**
 * Screen 6: Privacy, Security & Blocked Accounts (ADMIN_BLOCKS)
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
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN

    Scaffold(
        containerColor = colors.background,
        topBar = {
            if (!showBottomNav && onBack != null) {
                AdminTopHeader(
                    title = if (isEn) "Password & Security" else "Privasi & Keamanan",
                    onBack = onBack,
                )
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
                        text = if (isEn) "Sign in or Create Account" else "Masuk atau Daftar",
                        onClick = onOpenAuth,
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                    )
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
                            text = if (isEn) "Account Blocking" else "Blokir Akun",
                            style = PreLuvTypography.SectionTitle,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = if (isEn) {
                                "Blocked accounts cannot send new messages. Active COD details remain accessible for safety."
                            } else {
                                "Akun yang diblokir tidak bisa mengirim pesan baru. Detail COD yang sedang berjalan tetap bisa diakses."
                            },
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                        PreLuvButton(
                            text = if (isEn) "Block an Account" else "Blokir Akun",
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
                    text = if (isEn) "Blocked Accounts" else "Daftar Akun Diblokir",
                    style = PreLuvTypography.SectionTitle,
                    color = colors.textPrimary,
                )
            }

            if (uiState.blocks.isEmpty()) {
                item(key = "empty_blocks") {
                    AdminEmptyStateCard(
                        title = if (isEn) "No Blocked Accounts" else "Belum Ada Akun Diblokir",
                        description = if (isEn) {
                            "Accounts you block will appear here and can be unblocked anytime."
                        } else {
                            "Akun yang kamu blokir akan muncul di sini dan bisa dibuka kapan saja."
                        },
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
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = blockItem.blockedDisplayName,
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = if (isEn) {
                                        "Blocked by ${blockItem.blockerDisplayName}"
                                    } else {
                                        "Diblokir oleh ${blockItem.blockerDisplayName}"
                                    },
                                    style = PreLuvTypography.Caption,
                                    color = colors.textSecondary,
                                )
                            }
                            Spacer(modifier = Modifier.width(PreLuvSpacing.Sm))
                            PreLuvButton(
                                text = if (isEn) "Unblock" else "Buka Blokir",
                                onClick = { onUnblock(blockItem) },
                                variant = PreLuvButtonVariant.Outline,
                                enabled = uiState.isAuthenticated && !uiState.isSubmitting,
                            )
                        }
                    }
                }
            }

            if (uiState.isAuthenticated) {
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
                                text = if (isEn) "Account Deletion" else "Penghapusan Akun",
                                style = PreLuvTypography.SectionTitle,
                                color = colors.statusErrorFg,
                            )
                            Text(
                                text = if (isEn) {
                                    "Review active listings and COD impact before submitting a deletion request."
                                } else {
                                    "Tinjau dampak produk aktif dan jadwal COD sebelum mengajukan penghapusan akun."
                                },
                                style = PreLuvTypography.Caption,
                                color = colors.textPrimary,
                            )
                            PreLuvButton(
                                text = if (isEn) "Request Account Deletion" else "Ajukan Hapus Akun",
                                onClick = onOpenDeletionScreen,
                                variant = PreLuvButtonVariant.Danger,
                                fillMaxWidth = true,
                                leadingIcon = PreLuvHairlineIcons.Trash,
                            )
                        }
                    }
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
                        leadingIcon = PreLuvHairlineIcons.Trash,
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
                        text = "Dampak Penghapusan",
                        style = PreLuvTypography.SectionTitle,
                        color = colors.statusErrorFg,
                    )
                    Text(
                        text = "1. ${impact.activeListingsCount} produk berstatus Tersedia atau Dipesan akan diarsipkan otomatis",
                        style = PreLuvTypography.Body,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "2. ${impact.activeCodCount} jadwal COD aktif harus diselesaikan atau dibatalkan dulu",
                        style = PreLuvTypography.Body,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "3. ${impact.openOffersCount} tawaran terbuka dan simpanan favorit dihapus setelah verifikasi selesai",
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
                        text = "Halaman Web Bantuan",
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
                            "Permintaan aktif tercatat (${existing.requestId.take(8)}). Mengetuk ulang tidak membuat permintaan ganda."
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
 * Hosts Admin, Safety, and Profile overlays via PreLuvOverlaySheet / PreLuvOverlayDialog.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOverlayHost(
    overlay: AdminOverlayState,
    uiState: AdminUiState = AdminUiState(),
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
    onUpdateManageProfile: (displayName: String?, districtCode: String?) -> Unit = { _, _ -> },
    onSaveManageProfile: () -> Unit = {},
    onToggleNotification: (cod: Boolean?, chat: Boolean?, offer: Boolean?) -> Unit = { _, _, _ -> },
    onConfirmSignOut: () -> Unit = {},
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val appPreferences = LocalAppPreferences.current
    val prefsState by appPreferences.state.collectAsStateWithLifecycle()
    val isEn = strings.language == PreLuvLanguage.EN

    when (overlay) {
        AdminOverlayState.None -> Unit

        is AdminOverlayState.ManageProfileSheet -> {
            PreLuvOverlaySheet(
                title = strings.manageProfile,
                onDismissRequest = onDismiss,
            ) {
                PreLuvTextField(
                    value = overlay.displayName,
                    onValueChange = { onUpdateManageProfile(it, null) },
                    label = strings.fullNameLabel,
                    placeholder = strings.fullNamePlaceholder,
                    errorText = overlay.validationError,
                )

                Text(
                    text = strings.areaPreference,
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    DistrictOption.entries.forEach { district ->
                        AdminFilterTile(
                            label = district.label,
                            selected = overlay.districtCode.equals(district.code, ignoreCase = true),
                            onClick = { onUpdateManageProfile(null, district.code) },
                        )
                    }
                }

                Text(
                    text = strings.preferredModeLabel,
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    listOf(
                        UserPreferredMode.BUYER to strings.roleBuyer,
                        UserPreferredMode.SELLER to strings.roleSeller,
                        UserPreferredMode.BOTH to strings.roleBoth,
                    ).forEach { (mode, label) ->
                        AdminFilterTile(
                            label = label,
                            selected = prefsState.preferredMode == mode,
                            onClick = { appPreferences.setPreferredMode(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                PreLuvButton(
                    text = strings.save,
                    onClick = onSaveManageProfile,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                    loading = isSubmitting,
                )
            }
        }

        AdminOverlayState.ThemePickerSheet -> {
            PreLuvOverlaySheet(
                title = strings.themeLabel,
                onDismissRequest = onDismiss,
            ) {
                listOf(
                    Triple(PreLuvThemeMode.SYSTEM, strings.themeSystem, if (isEn) "Matches your device setting" else "Mengikuti pengaturan ponsel"),
                    Triple(PreLuvThemeMode.LIGHT, strings.themeLight, if (isEn) "Bright crisp canvas" else "Tampilan cerah dan bersih"),
                    Triple(PreLuvThemeMode.DARK, strings.themeDark, if (isEn) "Low-glare dark canvas" else "Tampilan gelap nyaman di mata"),
                ).forEach { (mode, title, desc) ->
                    val selected = prefsState.themeMode == mode
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(PreLuvRadius.Card))
                            .clickable {
                                appPreferences.setThemeMode(mode)
                                onDismiss()
                            },
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = if (selected) colors.actionSelected else colors.stage,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) colors.actionPrimary else colors.borderSubtle,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) colors.actionSelectedFg else colors.textPrimary,
                                )
                                Text(
                                    text = desc,
                                    style = PreLuvTypography.Caption,
                                    color = colors.textSecondary,
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = PreLuvHairlineIcons.Check,
                                    contentDescription = null,
                                    tint = colors.actionSelectedFg,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        AdminOverlayState.NotificationsSheet -> {
            PreLuvOverlaySheet(
                title = strings.notificationsLabel,
                onDismissRequest = onDismiss,
            ) {
                ProfileToggleRow(
                    title = if (isEn) "COD Schedule Reminders" else "Pengingat Jadwal COD",
                    subtitle = if (isEn) "Alerts before campus meetup time" else "Notifikasi sebelum waktu temu di kampus",
                    checked = uiState.codNotifEnabled,
                    onCheckedChange = { onToggleNotification(it, null, null) },
                )
                ProfileGroupDivider()
                ProfileToggleRow(
                    title = if (isEn) "Chat Messages" else "Pesan Chat Baru",
                    subtitle = if (isEn) "Replies from buyers and sellers" else "Balasan dari pembeli atau penjual",
                    checked = uiState.chatNotifEnabled,
                    onCheckedChange = { onToggleNotification(null, it, null) },
                )
                ProfileGroupDivider()
                ProfileToggleRow(
                    title = if (isEn) "Offer Updates" else "Status Tawaran",
                    subtitle = if (isEn) "Incoming, accepted, or counter offers" else "Tawaran masuk, diterima, atau ditawar ulang",
                    checked = uiState.offerNotifEnabled,
                    onCheckedChange = { onToggleNotification(null, null, it) },
                )
                Spacer(modifier = Modifier.height(4.dp))
                PreLuvButton(
                    text = strings.done,
                    onClick = onDismiss,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                )
            }
        }

        AdminOverlayState.AboutPreLuvSheet -> {
            PreLuvOverlaySheet(
                title = if (isEn) "About PreLuv" else "Tentang PreLuv",
                onDismissRequest = onDismiss,
            ) {
                Text(
                    text = "PreLuv · ${strings.brandTagline}",
                    style = PreLuvTypography.SectionTitle,
                    color = colors.textPrimary,
                )
                Text(
                    text = if (isEn) {
                        "PreLuv helps students around Malang buy and sell wearable preloved clothes with honest centimeter measurements, clear condition photos, and safe campus COD meetups."
                    } else {
                        "PreLuv memudahkan mahasiswa sekitar Malang menjual dan membeli pakaian preloved layak pakai dengan ukuran sentimeter yang jelas, foto kondisi jujur, dan COD aman di area kampus."
                    },
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
                Text(
                    text = "v4.0 · Lowokwaru, Klojen, Sukun, Blimbing, Kedungkandang",
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                )
                PreLuvButton(
                    text = strings.close,
                    onClick = onDismiss,
                    variant = PreLuvButtonVariant.Outline,
                    fillMaxWidth = true,
                )
            }
        }

        AdminOverlayState.HelpCenterSheet -> {
            PreLuvOverlaySheet(
                title = strings.helpCenterLabel,
                onDismissRequest = onDismiss,
            ) {
                val tips = if (isEn) {
                    listOf(
                        "Always check measured cm dimensions before making an offer.",
                        "Arrange COD meetups in public campus spots such as UB Veteran Gate or Central Library.",
                        "Inspect stitching, fabric, and condition in person before confirming COD completion.",
                        "Use the report button on any listing that violates PreLuv clothing-only rules.",
                    )
                } else {
                    listOf(
                        "Cek ukuran sentimeter terukur sebelum mengajukan tawaran.",
                        "Pilih titik temu COD di area ramai kampus seperti Gerbang Veteran UB atau Perpustakaan Pusat.",
                        "Periksa jahitan, bahan, dan kondisi pakaian langsung sebelum konfirmasi selesai.",
                        "Gunakan tombol laporkan jika menemukan produk di luar kategori pakaian atau foto menyesatkan.",
                    )
                }
                tips.forEach { tip ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.Check,
                            contentDescription = null,
                            tint = colors.actionPrimary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(16.dp),
                        )
                        Text(
                            text = tip,
                            style = PreLuvTypography.Body,
                            color = colors.textPrimary,
                        )
                    }
                }
                PreLuvButton(
                    text = strings.close,
                    onClick = onDismiss,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                )
            }
        }

        AdminOverlayState.SignOutConfirm -> {
            PreLuvOverlayDialog(
                title = strings.logoutConfirmTitle,
                onDismissRequest = onDismiss,
            ) {
                Text(
                    text = strings.logoutConfirmBody,
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    PreLuvButton(
                        text = strings.cancel,
                        onClick = onDismiss,
                        variant = PreLuvButtonVariant.Outline,
                        modifier = Modifier.weight(1f),
                    )
                    PreLuvButton(
                        text = strings.logoutLabel,
                        onClick = onConfirmSignOut,
                        variant = PreLuvButtonVariant.Danger,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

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
                        AdminFilterTile(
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
                            text = "Kategori ${overlay.category.label} tidak akan muncul di form jual baru.",
                            style = PreLuvTypography.Control,
                            color = colors.statusReservedFg,
                        )
                        Text(
                            text = "Produk lama yang memakai kategori ini tetap tampil normal.",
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
                    text = "Alasan Cepat",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    listOf(
                        "Bukan Pakaian" to "Produk berada di luar kategori pakaian PreLuv.",
                        "Foto Buram" to "Foto pakaian kurang jelas, mohon unggah ulang dengan fokus tajam.",
                        "Kontak Pribadi" to "Deskripsi memuat nomor kontak pribadi yang tidak diizinkan.",
                    ).forEach { (chipLabel, template) ->
                        AdminFilterTile(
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
                    placeholder = "Tuliskan alasan moderasi dengan jelas",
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
                        "Produk Disembunyikan" to "Produk disembunyikan dan catatan dikirim ke penjual.",
                        "Peringatan Akun" to "Peringatan pelanggaran dicatat pada akun terlapor.",
                        "Tidak Terbukti" to "Laporan sudah diperiksa dan belum ditemukan pelanggaran.",
                    ).forEach { (chipLabel, template) ->
                        AdminFilterTile(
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
                            AdminFilterTile(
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
                            text = "Pesan baru antara kedua akun langsung ditolak.",
                            style = PreLuvTypography.Control,
                            color = colors.statusErrorFg,
                        )
                        Text(
                            text = "Detail COD yang sedang berjalan tetap bisa diakses.",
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
                            text = "Permintaan penghapusan akun kamu akan dicatat untuk diproses.",
                            style = PreLuvTypography.Control,
                            color = colors.statusErrorFg,
                        )
                        Text(
                            text = "Mengetuk ulang tidak membuat permintaan ganda.",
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
private fun ProfileSectionGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = PreLuvColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Medium),
            color = colors.textSecondary,
            modifier = Modifier.padding(start = 4.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(PreLuvRadius.Large),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.borderSubtle),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    rightValue: String? = null,
    tint: Color? = null,
) {
    val colors = PreLuvColors.current
    val resolvedTint = tint ?: colors.textPrimary
    val arrowTint = tint ?: colors.textSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = resolvedTint,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = title,
            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Medium),
            color = resolvedTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (!rightValue.isNullOrBlank()) {
            Text(
                text = rightValue,
                style = PreLuvTypography.Caption,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        Icon(
            imageVector = PreLuvHairlineIcons.ArrowRight,
            contentDescription = null,
            tint = arrowTint,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun ProfileGroupDivider() {
    val colors = PreLuvColors.current
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.75.dp,
        color = colors.borderSubtle,
    )
}

@Composable
private fun ProfileToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = PreLuvColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = PreLuvTypography.Control,
                color = colors.textPrimary,
            )
            Text(
                text = subtitle,
                style = PreLuvTypography.Caption,
                color = colors.textSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.actionPrimaryFg,
                checkedTrackColor = colors.actionPrimary,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.stage,
                uncheckedBorderColor = colors.borderSubtle,
            ),
        )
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
            icon = PreLuvHairlineIcons.ArrowLeft,
            contentDescription = PreLuvStrings.current.back,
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
private fun AdminFilterTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val shape = RoundedCornerShape(8.dp)
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) colors.actionSelected else colors.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) colors.actionPrimary else colors.borderSubtle,
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
