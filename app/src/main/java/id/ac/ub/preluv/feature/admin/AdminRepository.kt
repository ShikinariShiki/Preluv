package id.ac.ub.preluv.feature.admin

import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.config.SupabaseConfig
import id.ac.ub.preluv.core.model.AccountStatus
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.BlockDto
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.CodAgreementDto
import id.ac.ub.preluv.core.model.CodStatus
import id.ac.ub.preluv.core.model.DeletionImpactSnapshot
import id.ac.ub.preluv.core.model.DeletionRequestDto
import id.ac.ub.preluv.core.model.DeletionStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.ListingMeasurementDto
import id.ac.ub.preluv.core.model.ListingPhotoDto
import id.ac.ub.preluv.core.model.MeasurementType
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.OfferDto
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.ProfileDto
import id.ac.ub.preluv.core.model.PublicProfileDto
import id.ac.ub.preluv.core.model.ReportDto
import id.ac.ub.preluv.core.model.ReportStatus
import id.ac.ub.preluv.core.model.ReportTargetType
import id.ac.ub.preluv.core.model.UserRole
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.AuthSessionState
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Repository contract for Phase B Modul 3 (Admin, Safety, Categories, Blocks, and Deletion Requests).
 */
interface AdminRepository {
    suspend fun loadDashboardSnapshot(): Result<AdminDashboardSnapshot>

    suspend fun createCategory(
        label: String,
        description: String,
        parentId: String? = null,
    ): Result<CategoryDto>

    suspend fun updateCategory(
        categoryId: String,
        label: String,
        description: String,
        parentId: String? = null,
    ): Result<CategoryDto>

    /**
     * Soft-deactivates a category strictly via UPDATE is_active = false. Never issues SQL DELETE.
     */
    suspend fun softDeactivateCategory(categoryId: String): Result<CategoryDto>

    suspend fun reactivateCategory(categoryId: String): Result<CategoryDto>

    suspend fun approveProduct(
        listingId: String,
        optionalNote: String? = null,
    ): Result<ProductDto>

    /**
     * Rejects or hides a product. Requires a non-empty moderation_note per MOD-3.
     */
    suspend fun rejectOrHideProduct(
        listingId: String,
        targetStatus: ModerationStatus,
        moderationNote: String,
    ): Result<ProductDto>

    /**
     * Updates a report status (resolved/dismissed require a non-empty resolution note).
     */
    suspend fun updateReportStatus(
        reportId: String,
        targetStatus: ReportStatus,
        resolution: String,
    ): Result<ReportDto>

    suspend fun createBlock(blockedUserId: String): Result<BlockDto>

    suspend fun deleteBlock(blockId: String): Result<Unit>

    suspend fun previewDeletionImpact(): Result<DeletionImpactSnapshot>

    suspend fun fetchLatestDeletionRequest(): Result<DeletionRequestDto?>

    /**
     * Submits a pending deletion request idempotently per user_id (ACCT-1, ACCT-2).
     */
    suspend fun submitDeletionRequest(): Result<DeletionRequestDto>

    suspend fun updateOwnProfile(
        displayName: String,
        homeDistrictCode: String?,
    ): Result<Unit> = Result.success(Unit)

    suspend fun uploadAvatar(bytes: ByteArray): Result<String> = Result.success("")

    fun resolvePhotoUrl(objectPath: String): String?
}

/**
 * Storage/Postgrest abstraction allowing DefaultAdminRepository to run against live Supabase,
 * offline sample fallback, or deterministic unit-test fakes.
 */
interface AdminDataSource {
    val sourceMode: AdminDataSourceMode

    suspend fun isActiveAdminInDatabase(userId: String): Boolean
    suspend fun fetchCategories(): List<CategoryDto>
    suspend fun insertCategory(
        name: String,
        parentId: String?,
        label: String,
        description: String,
    ): CategoryDto

    suspend fun updateCategory(
        categoryId: String,
        parentId: String?,
        label: String,
        description: String,
    ): CategoryDto

    suspend fun setCategoryActive(categoryId: String, isActive: Boolean): CategoryDto

    suspend fun fetchProducts(): List<ProductDto>
    suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto>
    suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto>
    suspend fun updateProductModeration(
        listingId: String,
        status: ModerationStatus,
        moderationNote: String?,
    ): ProductDto

    suspend fun fetchReports(): List<ReportDto>
    suspend fun updateReportStatus(
        reportId: String,
        status: ReportStatus,
        resolution: String?,
    ): ReportDto

    suspend fun fetchBlocks(userId: String?, isAdmin: Boolean): List<BlockDto>
    suspend fun insertBlock(blockerId: String, blockedId: String): BlockDto
    suspend fun deleteBlock(blockId: String)

    suspend fun fetchPublicProfiles(): List<PublicProfileDto>
    suspend fun fetchDeletionImpact(userId: String): DeletionImpactSnapshot
    suspend fun fetchDeletionRequests(userId: String): List<DeletionRequestDto>
    suspend fun insertDeletionRequest(
        userId: String,
        impactSnapshot: DeletionImpactSnapshot,
    ): DeletionRequestDto

    suspend fun updateOwnProfile(
        userId: String,
        displayName: String,
        homeDistrictCode: String?,
    ) {}

    suspend fun uploadAvatar(
        userId: String,
        bytes: ByteArray,
    ): String = ""

    fun resolvePhotoUrl(objectPath: String): String?
}

@Serializable
private data class CategoryInsertRow(
    @SerialName("name") val name: String,
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("label") val label: String,
    @SerialName("description") val description: String,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
private data class BlockInsertRow(
    @SerialName("blocker_id") val blockerId: String,
    @SerialName("blocked_id") val blockedId: String,
)

@Serializable
private data class DeletionRequestInsertRow(
    @SerialName("user_id") val userId: String,
    @SerialName("status") val status: String = DeletionStatus.PENDING.dbValue,
    @SerialName("impact_snapshot") val impactSnapshot: DeletionImpactSnapshot,
)

class SupabaseAdminDataSource(
    private val client: SupabaseClient,
    private val supabaseConfig: SupabaseConfig,
) : AdminDataSource {

    override val sourceMode: AdminDataSourceMode = AdminDataSourceMode.LIVE_SUPABASE

    override suspend fun isActiveAdminInDatabase(userId: String): Boolean {
        val profile = client.from("profiles")
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeSingleOrNull<ProfileDto>()
            ?: return false
        return UserRole.fromDb(profile.role) == UserRole.ADMIN &&
            AccountStatus.fromDb(profile.accountStatus) == AccountStatus.ACTIVE
    }

    override suspend fun fetchCategories(): List<CategoryDto> =
        client.from("categories")
            .select {
                order("created_at", Order.ASCENDING)
            }
            .decodeList()

    override suspend fun insertCategory(
        name: String,
        parentId: String?,
        label: String,
        description: String,
    ): CategoryDto =
        client.from("categories")
            .insert(
                CategoryInsertRow(
                    name = name,
                    parentId = parentId,
                    label = label,
                    description = description,
                    isActive = true,
                )
            ) {
                select()
            }
            .decodeSingle()

    override suspend fun updateCategory(
        categoryId: String,
        parentId: String?,
        label: String,
        description: String,
    ): CategoryDto =
        client.from("categories")
            .update({
                set("parent_id", parentId)
                set("label", label)
                set("description", description)
            }) {
                filter { eq("category_id", categoryId) }
                select()
            }
            .decodeSingle()

    override suspend fun setCategoryActive(categoryId: String, isActive: Boolean): CategoryDto =
        client.from("categories")
            .update({
                set("is_active", isActive)
            }) {
                filter { eq("category_id", categoryId) }
                select()
            }
            .decodeSingle()

    override suspend fun fetchProducts(): List<ProductDto> =
        client.from("products")
            .select {
                order("created_at", Order.DESCENDING)
            }
            .decodeList()

    override suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto> {
        if (listingIds.isEmpty()) return emptyList()
        return client.from("listing_photos")
            .select {
                filter { isIn("listing_id", listingIds) }
                order("sort_order", Order.ASCENDING)
            }
            .decodeList()
    }

    override suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto> {
        if (listingIds.isEmpty()) return emptyList()
        return client.from("listing_measurements")
            .select {
                filter { isIn("listing_id", listingIds) }
            }
            .decodeList()
    }

    override suspend fun updateProductModeration(
        listingId: String,
        status: ModerationStatus,
        moderationNote: String?,
    ): ProductDto =
        client.from("products")
            .update({
                set("moderation_status", status.dbValue)
                set("moderation_note", moderationNote)
            }) {
                filter { eq("listing_id", listingId) }
                select()
            }
            .decodeSingle()

    override suspend fun fetchReports(): List<ReportDto> =
        client.from("reports")
            .select {
                order("created_at", Order.DESCENDING)
            }
            .decodeList()

    override suspend fun updateReportStatus(
        reportId: String,
        status: ReportStatus,
        resolution: String?,
    ): ReportDto =
        client.from("reports")
            .update({
                set("status", status.dbValue)
                set("resolution", resolution)
            }) {
                filter { eq("report_id", reportId) }
                select()
            }
            .decodeSingle()

    override suspend fun fetchBlocks(userId: String?, isAdmin: Boolean): List<BlockDto> {
        if (userId == null) return emptyList()
        return client.from("blocks")
            .select {
                if (!isAdmin) {
                    filter { eq("blocker_id", userId) }
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList()
    }

    override suspend fun insertBlock(blockerId: String, blockedId: String): BlockDto =
        client.from("blocks")
            .insert(BlockInsertRow(blockerId = blockerId, blockedId = blockedId)) {
                select()
            }
            .decodeSingle()

    override suspend fun deleteBlock(blockId: String) {
        client.from("blocks").delete {
            filter { eq("block_id", blockId) }
        }
    }

    override suspend fun fetchPublicProfiles(): List<PublicProfileDto> =
        client.from("public_profiles")
            .select()
            .decodeList()

    override suspend fun fetchDeletionImpact(userId: String): DeletionImpactSnapshot {
        val activeListings = client.from("products")
            .select {
                filter {
                    eq("seller_id", userId)
                    isIn(
                        "availability_status",
                        listOf(
                            AvailabilityStatus.AVAILABLE.dbValue,
                            AvailabilityStatus.RESERVED.dbValue,
                        ),
                    )
                }
            }
            .decodeList<ProductDto>()

        val activeCods = client.from("cod_agreements")
            .select {
                filter {
                    or {
                        eq("buyer_id", userId)
                        eq("seller_id", userId)
                    }
                    isIn(
                        "status",
                        listOf(CodStatus.ACTIVE.dbValue, CodStatus.OVERDUE.dbValue),
                    )
                }
            }
            .decodeList<CodAgreementDto>()

        val openOffers = runCatching {
            client.from("offers")
                .select {
                    filter {
                        eq("proposed_by", userId)
                        eq("status", OfferStatus.PENDING.dbValue)
                    }
                }
                .decodeList<OfferDto>()
        }.getOrDefault(emptyList())

        return DeletionImpactSnapshot(
            activeListingsCount = activeListings.size,
            activeCodCount = activeCods.size,
            openOffersCount = openOffers.size,
        )
    }

    override suspend fun fetchDeletionRequests(userId: String): List<DeletionRequestDto> =
        client.from("deletion_requests")
            .select {
                filter { eq("user_id", userId) }
                order("requested_at", Order.DESCENDING)
            }
            .decodeList()

    override suspend fun insertDeletionRequest(
        userId: String,
        impactSnapshot: DeletionImpactSnapshot,
    ): DeletionRequestDto =
        client.from("deletion_requests")
            .insert(
                DeletionRequestInsertRow(
                    userId = userId,
                    status = DeletionStatus.PENDING.dbValue,
                    impactSnapshot = impactSnapshot,
                )
            ) {
                select()
            }
            .decodeSingle()

    override suspend fun updateOwnProfile(
        userId: String,
        displayName: String,
        homeDistrictCode: String?,
    ) {
        client.from("profiles")
            .update({
                set("display_name", displayName)
                if (!homeDistrictCode.isNullOrBlank()) {
                    set("home_district_code", homeDistrictCode)
                }
            }) {
                filter { eq("user_id", userId) }
            }
    }

    override suspend fun uploadAvatar(
        userId: String,
        bytes: ByteArray,
    ): String {
        val objectPath = "profiles/$userId/avatar.jpg"
        client.storage.from("avatars").upload(
            path = objectPath,
            data = bytes,
        ) {
            upsert = true
        }
        val base = supabaseConfig.supabaseUrl.trimEnd('/')
        if (!base.startsWith("https://") && !base.startsWith("http://")) {
            throw IllegalStateException("URL Supabase tidak valid.")
        }
        val publicUrl = "$base/storage/v1/object/public/avatars/$objectPath?v=${System.currentTimeMillis()}"
        client.from("profiles")
            .update({
                set("avatar_url", publicUrl)
            }) {
                filter { eq("user_id", userId) }
            }
        return publicUrl
    }

    override fun resolvePhotoUrl(objectPath: String): String? {
        if (objectPath.startsWith("http://") || objectPath.startsWith("https://")) {
            return objectPath
        }
        val base = supabaseConfig.supabaseUrl.trimEnd('/')
        if (!base.startsWith("https://")) return null
        val normalized = objectPath.trimStart('/')
        return "$base/storage/v1/object/public/listing-photos/$normalized"
    }
}

/**
 * In-memory sample fallback synchronized with FigCraft Page 05 data and supabase/seed.sql.
 * Used cleanly when Supabase local.properties keys are unconfigured or during offline demo/testing.
 */
class InMemorySampleAdminDataSource : AdminDataSource {

    override val sourceMode: AdminDataSourceMode = AdminDataSourceMode.SAMPLE_OFFLINE

    private val profiles = mutableListOf(
        PublicProfileDto("user-dimas", "Dimas", DistrictOption.SUKUN.code),
        PublicProfileDto("user-rizqi", "Rizqi", DistrictOption.LOWOKWARU.code),
        PublicProfileDto("user-bella", "Bella", DistrictOption.KLOJEN.code),
        PublicProfileDto("user-agus", "Agus (@agus_skn)", DistrictOption.SUKUN.code),
        PublicProfileDto("user-rina", "Rina", DistrictOption.LOWOKWARU.code),
        PublicProfileDto("user-fajar", "Fajar", DistrictOption.BLIMBING.code),
        PublicProfileDto("user-rio", "Rio (@rio_mlg)", DistrictOption.KEDUNGKANDANG.code),
    )

    private val categories = mutableListOf(
        CategoryDto("cat-atasan", "atasan", null, "Atasan", "Kaos, blus, tunik, dan atasan kasual", true, "2026-11-20T08:00:00Z"),
        CategoryDto("cat-kemeja", "kemeja", "cat-atasan", "Kemeja", "Kemeja lengan panjang, lengan pendek, dan flanel", true, "2026-11-20T08:05:00Z"),
        CategoryDto("cat-kaos", "kaos", "cat-atasan", "Kaos", "Kaos katun dan atasan harian", true, "2026-11-20T08:10:00Z"),
        CategoryDto("cat-bawahan", "bawahan", null, "Bawahan", "Celana panjang, rok, culotte, dan celana pendek", true, "2026-11-20T08:15:00Z"),
        CategoryDto("cat-luaran", "jaket_luaran", null, "Jaket & Kardigan", "Jaket, kardigan, blazer, dan hoodie", true, "2026-11-20T08:20:00Z"),
        CategoryDto("cat-rajut", "rajut", "cat-atasan", "Rajut", "Sweater rajut, vest rajut, dan knitwear", true, "2026-11-20T08:25:00Z"),
        CategoryDto("cat-pesta", "kemeja_pesta", "cat-atasan", "Kemeja Pesta", "Kemeja formal khusus acara kampus", false, "2026-11-20T08:30:00Z"),
    )

    private val products = mutableListOf(
        ProductDto(
            listingId = "list-denim-01",
            sellerId = "user-dimas",
            categoryId = "cat-luaran",
            title = "Jaket Denim Washed",
            description = "Warna pudar merata, kancing lengkap, nyaman dipakai kuliah.",
            priceIdr = 85000,
            districtCode = DistrictOption.SUKUN.code,
            sizeLabel = "L",
            sizeFilterCode = "l",
            conditionCode = "Baik",
            defectDescription = "Fading halus di ujung lengan kiri",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.PENDING.dbValue,
            createdAt = "2026-11-26T08:10:00Z",
        ),
        ProductDto(
            listingId = "list-sweater-02",
            sellerId = "user-rina",
            categoryId = "cat-rajut",
            title = "Sweater Rajut Cream",
            description = "Rajut lembut tidak berbulu, cocok dipakai malam di Malang.",
            priceIdr = 65000,
            districtCode = DistrictOption.LOWOKWARU.code,
            sizeLabel = "M",
            sizeFilterCode = "m",
            conditionCode = "Sangat Baik",
            defectDescription = "",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.PENDING.dbValue,
            createdAt = "2026-11-26T08:20:00Z",
        ),
        ProductDto(
            listingId = "list-linen-03",
            sellerId = "user-bella",
            categoryId = "cat-kemeja",
            title = "Kemeja Linen Sage",
            description = "Bahan adem, kancing cadangan masih terpasang di tag dalam.",
            priceIdr = 70000,
            districtCode = DistrictOption.KLOJEN.code,
            sizeLabel = "S",
            sizeFilterCode = "s",
            conditionCode = "Sangat Baik",
            defectDescription = "",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.PENDING.dbValue,
            createdAt = "2026-11-26T08:30:00Z",
        ),
        ProductDto(
            listingId = "list-chino-04",
            sellerId = "user-fajar",
            categoryId = "cat-bawahan",
            title = "Celana Chino Khaki",
            description = "Resleting lancar, potongan rapi untuk kegiatan praktikum.",
            priceIdr = 90000,
            districtCode = DistrictOption.BLIMBING.code,
            sizeLabel = "30",
            sizeFilterCode = "m",
            conditionCode = "Baik",
            defectDescription = "Lipatan bawah sedikit memudar",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.PENDING.dbValue,
            createdAt = "2026-11-26T08:40:00Z",
        ),
        ProductDto(
            listingId = "list-flanel-05",
            sellerId = "user-rizqi",
            categoryId = "cat-kemeja",
            title = "Kemeja Flanel Kotak Biru",
            description = "Katun tebal halus, siap COD sekitar UB.",
            priceIdr = 45000,
            districtCode = DistrictOption.LOWOKWARU.code,
            sizeLabel = "M",
            sizeFilterCode = "m",
            conditionCode = "Baik",
            defectDescription = "",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            moderationNote = null,
            createdAt = "2026-11-25T14:00:00Z",
        ),
        ProductDto(
            listingId = "list-sepatu-06",
            sellerId = "user-agus",
            categoryId = "cat-bawahan",
            title = "Sepatu Kanvas Bekas",
            description = "Ukuran 42 masih layak.",
            priceIdr = 55000,
            districtCode = DistrictOption.SUKUN.code,
            sizeLabel = "42",
            sizeFilterCode = "free",
            conditionCode = "Cukup",
            defectDescription = "Sol agak tipis",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.REJECTED.dbValue,
            moderationNote = "Sepatu berada di luar kategori pakaian PreLuv.",
            createdAt = "2026-11-25T11:00:00Z",
        ),
        ProductDto(
            listingId = "list-kulit-07",
            sellerId = "user-agus",
            categoryId = "cat-luaran",
            title = "Jaket Kulit Rusak Parah",
            description = "Bagian kerah terkelupas.",
            priceIdr = 40000,
            districtCode = DistrictOption.SUKUN.code,
            sizeLabel = "L",
            sizeFilterCode = "l",
            conditionCode = "Rusak Ringan",
            defectDescription = "Kulit sintetis mengelupas di bahu",
            availabilityStatus = AvailabilityStatus.ARCHIVED.dbValue,
            moderationStatus = ModerationStatus.HIDDEN.dbValue,
            moderationNote = "Disembunyikan dari katalog publik dan tautan berbagi.",
            createdAt = "2026-11-24T17:00:00Z",
        ),
    )

    private val photos = mutableListOf(
        ListingPhotoDto("ph-1", "list-denim-01", "sample/denim/front", PhotoRole.FRONT.dbValue, 0, true),
        ListingPhotoDto("ph-2", "list-denim-01", "sample/denim/back", PhotoRole.BACK.dbValue, 1, false),
        ListingPhotoDto("ph-3", "list-denim-01", "sample/denim/detail", PhotoRole.DETAIL.dbValue, 2, false),
        ListingPhotoDto("ph-4", "list-denim-01", "sample/denim/defect", PhotoRole.DEFECT.dbValue, 3, false),
    )

    private val measurements = mutableListOf(
        ListingMeasurementDto("ms-1", "list-denim-01", MeasurementType.CHEST_WIDTH.dbValue, 56.0),
        ListingMeasurementDto("ms-2", "list-denim-01", MeasurementType.TOP_LENGTH.dbValue, 68.0),
        ListingMeasurementDto("ms-3", "list-sweater-02", MeasurementType.CHEST_WIDTH.dbValue, 52.0),
        ListingMeasurementDto("ms-4", "list-sweater-02", MeasurementType.TOP_LENGTH.dbValue, 62.0),
        ListingMeasurementDto("ms-5", "list-linen-03", MeasurementType.CHEST_WIDTH.dbValue, 48.0),
        ListingMeasurementDto("ms-6", "list-linen-03", MeasurementType.TOP_LENGTH.dbValue, 64.0),
        ListingMeasurementDto("ms-7", "list-chino-04", MeasurementType.WAIST_CIRC.dbValue, 78.0),
        ListingMeasurementDto("ms-8", "list-chino-04", MeasurementType.BOTTOM_LENGTH.dbValue, 96.0),
    )

    private val reports = mutableListOf(
        ReportDto(
            reportId = "rpt-104",
            reporterId = "user-bella",
            targetType = ReportTargetType.LISTING.dbValue,
            targetId = "list-sepatu-06",
            reasonCode = "Produk di luar kategori pakaian",
            notes = "Produk berada di luar kategori pakaian PreLuv.",
            status = ReportStatus.OPEN.dbValue,
            createdAt = "2026-11-26T09:05:00Z",
        ),
        ReportDto(
            reportId = "rpt-102",
            reporterId = "user-rizqi",
            targetType = ReportTargetType.ACCOUNT.dbValue,
            targetId = "user-agus",
            reasonCode = "Pesan tidak sopan",
            notes = "Pesan berulang tidak sopan di ruang chat.",
            status = ReportStatus.REVIEWED.dbValue,
            createdAt = "2026-11-26T08:40:00Z",
        ),
        ReportDto(
            reportId = "rpt-098",
            reporterId = "user-bella",
            targetType = ReportTargetType.LISTING.dbValue,
            targetId = "list-kulit-07",
            reasonCode = "Kondisi tidak sesuai foto",
            notes = "Foto tidak memperlihatkan kerusakan bahan.",
            status = ReportStatus.RESOLVED.dbValue,
            resolution = "Listing ditolak dan catatan dikirim ke penjual.",
            createdAt = "2026-11-25T16:10:00Z",
        ),
    )

    private val blocks = mutableListOf(
        BlockDto(
            blockId = "blk-01",
            blockerId = "admin-kevin",
            blockedId = "user-rio",
            createdAt = "2026-11-25T12:00:00Z",
        ),
    )

    private val deletionRequests = mutableListOf<DeletionRequestDto>()

    override suspend fun isActiveAdminInDatabase(userId: String): Boolean = true

    override suspend fun fetchCategories(): List<CategoryDto> = categories.toList()

    override suspend fun insertCategory(
        name: String,
        parentId: String?,
        label: String,
        description: String,
    ): CategoryDto {
        val created = CategoryDto(
            categoryId = "cat-${UUID.randomUUID().toString().take(8)}",
            name = name,
            parentId = parentId,
            label = label,
            description = description,
            isActive = true,
            createdAt = "2026-11-27T10:00:00Z",
        )
        categories.add(created)
        return created
    }

    override suspend fun updateCategory(
        categoryId: String,
        parentId: String?,
        label: String,
        description: String,
    ): CategoryDto {
        val idx = categories.indexOfFirst { it.categoryId == categoryId }
        if (idx < 0) throw IllegalArgumentException("Kategori tidak ditemukan")
        val updated = categories[idx].copy(
            parentId = parentId,
            label = label,
            description = description,
        )
        categories[idx] = updated
        return updated
    }

    override suspend fun setCategoryActive(categoryId: String, isActive: Boolean): CategoryDto {
        val idx = categories.indexOfFirst { it.categoryId == categoryId }
        if (idx < 0) throw IllegalArgumentException("Kategori tidak ditemukan")
        val updated = categories[idx].copy(isActive = isActive)
        categories[idx] = updated
        return updated
    }

    override suspend fun fetchProducts(): List<ProductDto> = products.toList()

    override suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto> =
        photos.filter { it.listingId in listingIds }

    override suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto> =
        measurements.filter { it.listingId in listingIds }

    override suspend fun updateProductModeration(
        listingId: String,
        status: ModerationStatus,
        moderationNote: String?,
    ): ProductDto {
        val idx = products.indexOfFirst { it.listingId == listingId }
        if (idx < 0) throw IllegalArgumentException("Listing tidak ditemukan")
        val updated = products[idx].copy(
            moderationStatus = status.dbValue,
            moderationNote = moderationNote,
        )
        products[idx] = updated
        return updated
    }

    override suspend fun fetchReports(): List<ReportDto> = reports.toList()

    override suspend fun updateReportStatus(
        reportId: String,
        status: ReportStatus,
        resolution: String?,
    ): ReportDto {
        val idx = reports.indexOfFirst { it.reportId == reportId }
        if (idx < 0) throw IllegalArgumentException("Laporan tidak ditemukan")
        val updated = reports[idx].copy(
            status = status.dbValue,
            resolution = resolution,
        )
        reports[idx] = updated
        return updated
    }

    override suspend fun fetchBlocks(userId: String?, isAdmin: Boolean): List<BlockDto> {
        if (isAdmin) return blocks.toList()
        if (userId == null) return emptyList()
        return blocks.filter { it.blockerId == userId }
    }

    override suspend fun insertBlock(blockerId: String, blockedId: String): BlockDto {
        val existing = blocks.firstOrNull { it.blockerId == blockerId && it.blockedId == blockedId }
        if (existing != null) return existing
        val created = BlockDto(
            blockId = "blk-${UUID.randomUUID().toString().take(8)}",
            blockerId = blockerId,
            blockedId = blockedId,
            createdAt = "2026-11-27T10:15:00Z",
        )
        blocks.add(0, created)
        return created
    }

    override suspend fun deleteBlock(blockId: String) {
        blocks.removeAll { it.blockId == blockId }
    }

    override suspend fun fetchPublicProfiles(): List<PublicProfileDto> = profiles.toList()

    override suspend fun fetchDeletionImpact(userId: String): DeletionImpactSnapshot {
        val activeListings = products.count {
            it.sellerId == userId &&
                (it.availabilityStatus == AvailabilityStatus.AVAILABLE.dbValue ||
                    it.availabilityStatus == AvailabilityStatus.RESERVED.dbValue)
        }
        return if (activeListings > 0) {
            DeletionImpactSnapshot(
                activeListingsCount = activeListings,
                activeCodCount = 1,
                openOffersCount = 1,
            )
        } else {
            DeletionImpactSnapshot(
                activeListingsCount = 2,
                activeCodCount = 1,
                openOffersCount = 1,
            )
        }
    }

    override suspend fun fetchDeletionRequests(userId: String): List<DeletionRequestDto> =
        deletionRequests.filter { it.userId == userId }

    override suspend fun insertDeletionRequest(
        userId: String,
        impactSnapshot: DeletionImpactSnapshot,
    ): DeletionRequestDto {
        val created = DeletionRequestDto(
            requestId = "del-${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            status = DeletionStatus.PENDING.dbValue,
            impactSnapshot = impactSnapshot,
            requestedAt = "2026-11-27T10:20:00Z",
            resolvedAt = null,
        )
        deletionRequests.add(0, created)
        return created
    }

    override fun resolvePhotoUrl(objectPath: String): String? =
        if (objectPath.startsWith("http://") || objectPath.startsWith("https://")) {
            objectPath
        } else {
            null
        }
}

class DefaultAdminRepository(
    private val sessionProvider: AuthSessionProvider,
    private val dataSource: AdminDataSource,
) : AdminRepository {

    private val activityLogBuffer = mutableListOf(
        AdminActivityLogItem(
            id = "log-1",
            summary = "Menyetujui Kemeja Flanel Kotak Biru",
            timeLabel = "09:15",
        ),
        AdminActivityLogItem(
            id = "log-2",
            summary = "Menonaktifkan Kemeja Pesta tanpa hapus produk lama",
            timeLabel = "08:50",
        ),
    )

    override suspend fun loadDashboardSnapshot(): Result<AdminDashboardSnapshot> = runCatching {
        val session = sessionProvider.sessionState.value
        val categories = dataSource.fetchCategories()
        val products = dataSource.fetchProducts()
        val listingIds = products.map { it.listingId }
        val photos = dataSource.fetchListingPhotos(listingIds)
        val measurements = dataSource.fetchListingMeasurements(listingIds)
        val reports = dataSource.fetchReports()
        val blocks = dataSource.fetchBlocks(session.userId, session.isAdmin)
        val profiles = dataSource.fetchPublicProfiles()

        val profileNames = profiles.associate { it.userId to it.displayName }
        val categoryNames = categories.associate { it.categoryId to it.label }
        val productMap = products.associateBy { it.listingId }
        val photosByListing = photos.groupBy { it.listingId }
        val measurementsByListing = measurements.groupBy { it.listingId }

        val moderationItems = products.map { product ->
            AdminModerationProductItem(
                product = product,
                sellerName = profileNames[product.sellerId] ?: "Penjual PreLuv",
                categoryLabel = categoryNames[product.categoryId] ?: "Pakaian",
                photos = photosByListing[product.listingId].orEmpty().sortedBy { it.sortOrder },
                measurements = measurementsByListing[product.listingId].orEmpty(),
            )
        }

        val reportItems = reports.mapIndexed { index, report ->
            val targetType = ReportTargetType.fromDb(report.targetType)
            val linkedProduct = if (targetType == ReportTargetType.LISTING) {
                productMap[report.targetId]
            } else {
                null
            }
            val targetTitle = when (targetType) {
                ReportTargetType.LISTING -> linkedProduct?.title ?: "Listing Terlapor"
                ReportTargetType.ACCOUNT -> profileNames[report.targetId] ?: "Akun Terlapor"
            }
            val targetAccountId = when (targetType) {
                ReportTargetType.ACCOUNT -> report.targetId
                ReportTargetType.LISTING -> linkedProduct?.sellerId
            }
            val codeSuffix = report.reportId.filter { it.isDigit() }.takeLast(3).ifEmpty {
                (100 + index).toString()
            }
            AdminReportItem(
                report = report,
                ticketCode = "#RPT-$codeSuffix",
                targetTitle = targetTitle,
                reporterName = profileNames[report.reporterId] ?: "Pengguna",
                targetAccountId = targetAccountId,
            )
        }

        val blockItems = blocks.map { block ->
            AdminBlockItem(
                block = block,
                blockedDisplayName = profileNames[block.blockedId] ?: "Akun ${block.blockedId.take(6)}",
                blockerDisplayName = profileNames[block.blockerId] ?: (session.displayName ?: "Anda"),
            )
        }

        AdminDashboardSnapshot(
            sourceMode = dataSource.sourceMode,
            categories = categories,
            moderationProducts = moderationItems,
            reports = reportItems,
            blocks = blockItems,
            directoryProfiles = profiles,
            activityLogs = activityLogBuffer.toList(),
        )
    }

    override suspend fun createCategory(
        label: String,
        description: String,
        parentId: String?,
    ): Result<CategoryDto> = runCatching {
        requireActiveAdmin()
        val trimmedLabel = label.trim()
        require(trimmedLabel.isNotEmpty()) { "Nama kategori wajib diisi." }
        val slug = trimmedLabel
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifEmpty { "kategori_${UUID.randomUUID().toString().take(6)}" }
        val created = dataSource.insertCategory(
            name = slug,
            parentId = parentId,
            label = trimmedLabel,
            description = description.trim(),
        )
        recordActivity("Menambahkan kategori ${created.label}")
        created
    }

    override suspend fun updateCategory(
        categoryId: String,
        label: String,
        description: String,
        parentId: String?,
    ): Result<CategoryDto> = runCatching {
        requireActiveAdmin()
        val trimmedLabel = label.trim()
        require(trimmedLabel.isNotEmpty()) { "Nama kategori wajib diisi." }
        val updated = dataSource.updateCategory(
            categoryId = categoryId,
            parentId = parentId,
            label = trimmedLabel,
            description = description.trim(),
        )
        recordActivity("Memperbarui kategori ${updated.label}")
        updated
    }

    override suspend fun softDeactivateCategory(categoryId: String): Result<CategoryDto> = runCatching {
        requireActiveAdmin()
        val updated = dataSource.setCategoryActive(categoryId = categoryId, isActive = false)
        recordActivity("Menonaktifkan ${updated.label} tanpa hapus produk lama")
        updated
    }

    override suspend fun reactivateCategory(categoryId: String): Result<CategoryDto> = runCatching {
        requireActiveAdmin()
        val updated = dataSource.setCategoryActive(categoryId = categoryId, isActive = true)
        recordActivity("Mengaktifkan kembali kategori ${updated.label}")
        updated
    }

    override suspend fun approveProduct(
        listingId: String,
        optionalNote: String?,
    ): Result<ProductDto> = runCatching {
        requireActiveAdmin()
        val cleanedNote = optionalNote?.trim()?.takeIf { it.isNotEmpty() }
        val updated = dataSource.updateProductModeration(
            listingId = listingId,
            status = ModerationStatus.APPROVED,
            moderationNote = cleanedNote,
        )
        recordActivity("Menyetujui ${updated.title}")
        updated
    }

    override suspend fun rejectOrHideProduct(
        listingId: String,
        targetStatus: ModerationStatus,
        moderationNote: String,
    ): Result<ProductDto> = runCatching {
        requireActiveAdmin()
        require(targetStatus == ModerationStatus.REJECTED || targetStatus == ModerationStatus.HIDDEN) {
            "Status moderasi harus Ditolak atau Disembunyikan."
        }
        val trimmedNote = moderationNote.trim()
        require(trimmedNote.isNotEmpty()) {
            "Catatan moderasi wajib diisi sebelum menolak atau menyembunyikan produk."
        }
        val updated = dataSource.updateProductModeration(
            listingId = listingId,
            status = targetStatus,
            moderationNote = trimmedNote,
        )
        val verb = if (targetStatus == ModerationStatus.REJECTED) "Menolak" else "Menyembunyikan"
        recordActivity("$verb ${updated.title}")
        updated
    }

    override suspend fun updateReportStatus(
        reportId: String,
        targetStatus: ReportStatus,
        resolution: String,
    ): Result<ReportDto> = runCatching {
        requireActiveAdmin()
        val trimmedResolution = resolution.trim()
        if (targetStatus == ReportStatus.RESOLVED || targetStatus == ReportStatus.DISMISSED) {
            require(trimmedResolution.isNotEmpty()) {
                "Catatan penyelesaian wajib diisi saat menyelesaikan atau mengabaikan laporan."
            }
        }
        val updated = dataSource.updateReportStatus(
            reportId = reportId,
            status = targetStatus,
            resolution = trimmedResolution.takeIf { it.isNotEmpty() },
        )
        recordActivity("Memperbarui laporan ${reportId.take(8)} menjadi ${targetStatus.labelId}")
        updated
    }

    override suspend fun createBlock(blockedUserId: String): Result<BlockDto> = runCatching {
        val userId = requireAuthenticatedUserId()
        require(blockedUserId.isNotBlank()) { "Akun target blokir wajib dipilih." }
        require(blockedUserId != userId) { "Tidak dapat memblokir akun sendiri." }
        val created = dataSource.insertBlock(blockerId = userId, blockedId = blockedUserId)
        recordActivity("Memblokir akun target")
        created
    }

    override suspend fun deleteBlock(blockId: String): Result<Unit> = runCatching {
        requireAuthenticatedUserId()
        require(blockId.isNotBlank()) { "ID blokir tidak valid." }
        dataSource.deleteBlock(blockId)
        recordActivity("Membuka blokir akun")
    }

    override suspend fun previewDeletionImpact(): Result<DeletionImpactSnapshot> = runCatching {
        val userId = requireAuthenticatedUserId()
        dataSource.fetchDeletionImpact(userId)
    }

    override suspend fun fetchLatestDeletionRequest(): Result<DeletionRequestDto?> = runCatching {
        val userId = requireAuthenticatedUserId()
        val requests = dataSource.fetchDeletionRequests(userId)
        requests.firstOrNull { DeletionStatus.fromDb(it.status) == DeletionStatus.PENDING }
            ?: requests.firstOrNull()
    }

    override suspend fun submitDeletionRequest(): Result<DeletionRequestDto> = runCatching {
        val userId = requireAuthenticatedUserId()
        val existingPending = dataSource.fetchDeletionRequests(userId)
            .firstOrNull { DeletionStatus.fromDb(it.status) == DeletionStatus.PENDING }
        if (existingPending != null) {
            return@runCatching existingPending
        }

        val impact = dataSource.fetchDeletionImpact(userId)
        try {
            val created = dataSource.insertDeletionRequest(
                userId = userId,
                impactSnapshot = impact,
            )
            recordActivity("Mencatat permintaan penghapusan akun")
            created
        } catch (ex: Exception) {
            if (isDuplicatePendingViolation(ex)) {
                dataSource.fetchDeletionRequests(userId)
                    .firstOrNull { DeletionStatus.fromDb(it.status) == DeletionStatus.PENDING }
                    ?: throw ex
            } else {
                throw ex
            }
        }
    }

    override suspend fun updateOwnProfile(
        displayName: String,
        homeDistrictCode: String?,
    ): Result<Unit> = runCatching {
        val userId = requireAuthenticatedUserId()
        val trimmedName = displayName.trim()
        require(trimmedName.isNotEmpty()) { "Nama tampilan wajib diisi." }
        dataSource.updateOwnProfile(
            userId = userId,
            displayName = trimmedName,
            homeDistrictCode = homeDistrictCode,
        )
        sessionProvider.updateLocalProfile(
            displayName = trimmedName,
            homeDistrictCode = homeDistrictCode,
        )
    }

    override suspend fun uploadAvatar(bytes: ByteArray): Result<String> = runCatching {
        val userId = requireAuthenticatedUserId()
        require(bytes.isNotEmpty()) { "Foto profil kosong. Pilih ulang foto." }
        val publicUrl = dataSource.uploadAvatar(
            userId = userId,
            bytes = bytes,
        )
        if (publicUrl.isNotBlank()) {
            sessionProvider.updateLocalProfile(avatarUrl = publicUrl)
        }
        publicUrl
    }

    override fun resolvePhotoUrl(objectPath: String): String? =
        dataSource.resolvePhotoUrl(objectPath)

    private suspend fun requireActiveAdmin(): AuthSessionState {
        val session = sessionProvider.sessionState.value
        val userId = session.userId
        if (!session.isAuthenticated || userId.isNullOrBlank() || session.role != UserRole.ADMIN) {
            throw SecurityException("Akses ditolak: hanya akun admin aktif yang dapat melakukan moderasi.")
        }
        val activeInDb = dataSource.isActiveAdminInDatabase(userId)
        if (!activeInDb) {
            throw SecurityException("Akses ditolak: status admin pada profil tidak aktif.")
        }
        return session
    }

    private fun requireAuthenticatedUserId(): String {
        val session = sessionProvider.sessionState.value
        val userId = session.userId
        if (!session.isAuthenticated || userId.isNullOrBlank()) {
            throw SecurityException("Silakan masuk terlebih dahulu untuk melanjutkan tindakan ini.")
        }
        return userId
    }

    private fun isDuplicatePendingViolation(error: Throwable): Boolean {
        val message = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")
            .lowercase()
        return message.contains("23505") ||
            message.contains("duplicate key") ||
            message.contains("deletion_requests_one_pending_per_user_idx")
    }

    private fun recordActivity(summary: String) {
        activityLogBuffer.add(
            0,
            AdminActivityLogItem(
                id = "log-${UUID.randomUUID().toString().take(6)}",
                summary = summary,
                timeLabel = "Baru saja",
            ),
        )
        if (activityLogBuffer.size > 6) {
            activityLogBuffer.removeAt(activityLogBuffer.lastIndex)
        }
    }

    companion object {
        fun create(
            sessionProvider: AuthSessionProvider,
            supabaseConfig: SupabaseConfig = SupabaseConfig(),
        ): DefaultAdminRepository {
            val client = PreLuvSupabaseClient.clientOrNull(supabaseConfig)
            val dataSource = if (client != null) {
                SupabaseAdminDataSource(client = client, supabaseConfig = supabaseConfig)
            } else {
                InMemorySampleAdminDataSource()
            }
            return DefaultAdminRepository(
                sessionProvider = sessionProvider,
                dataSource = dataSource,
            )
        }
    }
}
