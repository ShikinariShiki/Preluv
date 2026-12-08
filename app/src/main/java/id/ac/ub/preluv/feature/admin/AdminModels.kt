package id.ac.ub.preluv.feature.admin

import id.ac.ub.preluv.core.model.BlockDto
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DeletionImpactSnapshot
import id.ac.ub.preluv.core.model.DeletionRequestDto
import id.ac.ub.preluv.core.model.ListingMeasurementDto
import id.ac.ub.preluv.core.model.ListingPhotoDto
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.PublicProfileDto
import id.ac.ub.preluv.core.model.ReportDto
import id.ac.ub.preluv.core.model.ReportStatus

enum class AdminDataSourceMode(val badgeLabel: String) {
    LIVE_SUPABASE("Data Langsung"),
    SAMPLE_OFFLINE("Data Sampel Prototipe"),
}

enum class ProductModerationFilter(val label: String, val status: ModerationStatus) {
    PENDING("Menunggu", ModerationStatus.PENDING),
    APPROVED("Disetujui", ModerationStatus.APPROVED),
    REJECTED("Ditolak", ModerationStatus.REJECTED),
    HIDDEN("Sembunyi", ModerationStatus.HIDDEN),
}

enum class ReportQueueFilter(val label: String, val status: ReportStatus?) {
    ALL("Semua", null),
    OPEN("Terbuka", ReportStatus.OPEN),
    REVIEWED("Ditinjau", ReportStatus.REVIEWED),
    RESOLVED("Selesai", ReportStatus.RESOLVED),
    DISMISSED("Diabaikan", ReportStatus.DISMISSED),
}

data class AdminDashboardMetrics(
    val pendingProductsCount: Int = 0,
    val openReportsCount: Int = 0,
    val activeCategoriesCount: Int = 0,
    val activeBlocksCount: Int = 0,
)

data class AdminActivityLogItem(
    val id: String,
    val summary: String,
    val timeLabel: String,
)

data class AdminModerationProductItem(
    val product: ProductDto,
    val sellerName: String,
    val categoryLabel: String,
    val photos: List<ListingPhotoDto>,
    val measurements: List<ListingMeasurementDto>,
) {
    val listingId: String get() = product.listingId
    val moderationStatus: ModerationStatus get() = ModerationStatus.fromDb(product.moderationStatus)
}

data class AdminReportItem(
    val report: ReportDto,
    val ticketCode: String,
    val targetTitle: String,
    val reporterName: String,
    val targetAccountId: String?,
) {
    val reportId: String get() = report.reportId
    val reportStatus: ReportStatus get() = ReportStatus.fromDb(report.status)
}

data class AdminBlockItem(
    val block: BlockDto,
    val blockedDisplayName: String,
    val blockerDisplayName: String,
) {
    val blockId: String get() = block.blockId
}

data class AdminDashboardSnapshot(
    val sourceMode: AdminDataSourceMode,
    val categories: List<CategoryDto>,
    val moderationProducts: List<AdminModerationProductItem>,
    val reports: List<AdminReportItem>,
    val blocks: List<AdminBlockItem>,
    val directoryProfiles: List<PublicProfileDto>,
    val activityLogs: List<AdminActivityLogItem>,
) {
    val metrics: AdminDashboardMetrics
        get() = AdminDashboardMetrics(
            pendingProductsCount = moderationProducts.count {
                it.moderationStatus == ModerationStatus.PENDING
            },
            openReportsCount = reports.count {
                it.reportStatus == ReportStatus.OPEN || it.reportStatus == ReportStatus.REVIEWED
            },
            activeCategoriesCount = categories.count { it.isActive },
            activeBlocksCount = blocks.size,
        )
}

sealed interface AdminOverlayState {
    data object None : AdminOverlayState

    data class CategoryForm(
        val editingCategory: CategoryDto? = null,
        val parentGroupLabel: String = "Atasan",
        val label: String = "",
        val description: String = "",
        val validationError: String? = null,
    ) : AdminOverlayState

    data class DeactivateCategoryConfirm(
        val category: CategoryDto,
    ) : AdminOverlayState

    data class ProductModerationNote(
        val listingId: String,
        val productTitle: String,
        val targetStatus: ModerationStatus,
        val note: String = "",
        val validationError: String? = null,
    ) : AdminOverlayState

    data class ReportResolutionSheet(
        val reportItem: AdminReportItem,
        val targetStatus: ReportStatus,
        val resolution: String = "",
        val validationError: String? = null,
    ) : AdminOverlayState

    data class BlockAccountConfirm(
        val targetUserId: String,
        val targetDisplayName: String,
        val selectableTargets: List<PublicProfileDto> = emptyList(),
    ) : AdminOverlayState

    data object DeletionRequestConfirm : AdminOverlayState

    data class ManageProfileSheet(
        val displayName: String = "",
        val districtCode: String = "lowokwaru",
        val validationError: String? = null,
    ) : AdminOverlayState

    data object ThemePickerSheet : AdminOverlayState

    data object NotificationsSheet : AdminOverlayState

    data object AboutPreLuvSheet : AdminOverlayState

    data object HelpCenterSheet : AdminOverlayState

    data object SignOutConfirm : AdminOverlayState
}

data class AdminUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isAdmin: Boolean = false,
    val currentUserId: String? = null,
    val currentDisplayName: String = "Pengguna PreLuv",
    val currentEmail: String = "",
    val currentDistrictCode: String? = null,
    val currentAvatarUrl: String? = null,
    val sourceMode: AdminDataSourceMode = AdminDataSourceMode.SAMPLE_OFFLINE,
    val metrics: AdminDashboardMetrics = AdminDashboardMetrics(),
    val categories: List<CategoryDto> = emptyList(),
    val moderationFilter: ProductModerationFilter = ProductModerationFilter.PENDING,
    val moderationProducts: List<AdminModerationProductItem> = emptyList(),
    val reportFilter: ReportQueueFilter = ReportQueueFilter.ALL,
    val reports: List<AdminReportItem> = emptyList(),
    val blocks: List<AdminBlockItem> = emptyList(),
    val directoryProfiles: List<PublicProfileDto> = emptyList(),
    val activityLogs: List<AdminActivityLogItem> = emptyList(),
    val deletionImpact: DeletionImpactSnapshot = DeletionImpactSnapshot(),
    val existingDeletionRequest: DeletionRequestDto? = null,
    val codNotifEnabled: Boolean = true,
    val chatNotifEnabled: Boolean = true,
    val offerNotifEnabled: Boolean = true,
    val overlay: AdminOverlayState = AdminOverlayState.None,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null,
) {
    val filteredModerationProducts: List<AdminModerationProductItem>
        get() = moderationProducts.filter { it.moderationStatus == moderationFilter.status }

    val filteredReports: List<AdminReportItem>
        get() = when (val target = reportFilter.status) {
            null -> reports
            else -> reports.filter { it.reportStatus == target }
        }
}
