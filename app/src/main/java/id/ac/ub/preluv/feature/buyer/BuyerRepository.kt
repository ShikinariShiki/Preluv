package id.ac.ub.preluv.feature.buyer

import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.config.SupabaseConfig
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.CodAgreementDto
import id.ac.ub.preluv.core.model.CodStatus
import id.ac.ub.preluv.core.model.ConversationDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.FavoriteDto
import id.ac.ub.preluv.core.model.ListingMeasurementDto
import id.ac.ub.preluv.core.model.ListingPhotoDto
import id.ac.ub.preluv.core.model.MeasurementType
import id.ac.ub.preluv.core.model.MessageDto
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.OfferDto
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.PublicProfileDto
import id.ac.ub.preluv.core.model.ReportDto
import id.ac.ub.preluv.core.model.ReportStatus
import id.ac.ub.preluv.core.model.ReportTargetType
import id.ac.ub.preluv.core.session.AuthSessionProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

interface BuyerRepository {
    suspend fun loadBuyerSnapshot(): Result<BuyerSnapshot>

    suspend fun loadItemDetail(listingId: String): Result<ItemDetail>

    suspend fun toggleFavorite(listingId: String): Result<Boolean>

    suspend fun openOrCreateConversation(listingId: String): Result<ChatThreadState>

    suspend fun loadConversation(conversationId: String): Result<ChatThreadState>

    suspend fun sendMessage(
        conversationId: String,
        body: String,
        clientRequestId: String,
    ): Result<MessageDto>

    suspend fun appendDemoSellerReply(
        conversationId: String,
        sellerId: String,
        body: String,
    ): Result<MessageDto>

    suspend fun submitOffer(
        conversationId: String,
        listingId: String,
        amountIdr: Int,
        meetingAt: String,
        meetingPlace: String,
        supersedesOfferId: String? = null,
    ): Result<OfferDto>

    suspend fun cancelOffer(offerId: String): Result<OfferDto>

    suspend fun loadCodSummary(agreementId: String): Result<CodSummary>

    suspend fun confirmCodCompleted(agreementId: String): Result<CodSummary>

    suspend fun cancelCodAgreement(agreementId: String): Result<CodSummary>

    suspend fun submitListingReport(
        listingId: String,
        reasonCode: String,
        notes: String,
    ): Result<ReportDto>

    fun resolvePhotoUrl(objectPath: String): String?
}

interface BuyerDataSource {
    val sourceMode: BuyerDataSourceMode

    suspend fun fetchActiveCategories(): List<CategoryDto>
    suspend fun fetchCatalogProducts(): List<ProductDto>
    suspend fun fetchSellerPendingAvailableProducts(userId: String): List<ProductDto> = emptyList()
    suspend fun fetchProductsByIds(listingIds: List<String>): List<ProductDto>
    suspend fun fetchProductById(listingId: String): ProductDto?
    suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto>
    suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto>
    suspend fun fetchPublicProfiles(): List<PublicProfileDto>
    suspend fun fetchFavorites(userId: String): List<FavoriteDto>
    suspend fun insertFavorite(userId: String, listingId: String): FavoriteDto
    suspend fun deleteFavorite(favoriteId: String)
    suspend fun fetchConversations(userId: String): List<ConversationDto>
    suspend fun fetchConversationById(conversationId: String): ConversationDto?
    suspend fun fetchOrInsertConversation(
        listingId: String,
        buyerId: String,
        sellerId: String,
    ): ConversationDto

    suspend fun fetchMessages(conversationId: String): List<MessageDto>
    suspend fun insertMessageIdempotent(
        conversationId: String,
        senderId: String,
        clientRequestId: String,
        body: String,
    ): MessageDto

    suspend fun fetchOffersForConversation(conversationId: String): List<OfferDto>
    suspend fun fetchOffersForConversations(conversationIds: List<String>): List<OfferDto>
    suspend fun insertOffer(
        conversationId: String,
        listingId: String,
        proposedBy: String,
        amountIdr: Int,
        meetingAt: String,
        meetingPlace: String,
        supersedesOfferId: String?,
    ): OfferDto

    suspend fun updateOfferStatus(offerId: String, status: OfferStatus): OfferDto
    suspend fun fetchCodAgreements(userId: String): List<CodAgreementDto>
    suspend fun fetchCodAgreementById(agreementId: String): CodAgreementDto?
    suspend fun updateCodAgreementStatus(
        agreementId: String,
        status: CodStatus,
    ): CodAgreementDto

    suspend fun insertReport(
        reporterId: String,
        targetType: ReportTargetType,
        targetId: String,
        reasonCode: String,
        notes: String,
    ): ReportDto

    fun resolvePhotoUrl(objectPath: String): String?
}

@Serializable
private data class FavoriteInsertRow(
    @SerialName("user_id") val userId: String,
    @SerialName("listing_id") val listingId: String,
)

@Serializable
private data class ConversationInsertRow(
    @SerialName("listing_id") val listingId: String,
    @SerialName("buyer_id") val buyerId: String,
    @SerialName("seller_id") val sellerId: String,
)

@Serializable
private data class MessageInsertRow(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("client_request_id") val clientRequestId: String,
    @SerialName("body") val body: String,
)

@Serializable
private data class OfferInsertRow(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("proposed_by") val proposedBy: String,
    @SerialName("amount_idr") val amountIdr: Int,
    @SerialName("meeting_at") val meetingAt: String,
    @SerialName("meeting_place") val meetingPlace: String,
    @SerialName("status") val status: String = OfferStatus.PENDING.dbValue,
    @SerialName("supersedes_offer_id") val supersedesOfferId: String? = null,
)

@Serializable
private data class ReportInsertRow(
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("target_type") val targetType: String,
    @SerialName("target_id") val targetId: String,
    @SerialName("reason_code") val reasonCode: String,
    @SerialName("notes") val notes: String,
    @SerialName("status") val status: String = ReportStatus.OPEN.dbValue,
)

class SupabaseBuyerDataSource(
    private val client: SupabaseClient,
    private val supabaseConfig: SupabaseConfig,
) : BuyerDataSource {

    override val sourceMode: BuyerDataSourceMode = BuyerDataSourceMode.LIVE_SUPABASE

    override suspend fun fetchActiveCategories(): List<CategoryDto> =
        client.from("categories")
            .select {
                filter { eq("is_active", true) }
                order("created_at", Order.ASCENDING)
            }
            .decodeList()

    override suspend fun fetchCatalogProducts(): List<ProductDto> =
        client.from("products")
            .select {
                filter {
                    eq("availability_status", AvailabilityStatus.AVAILABLE.dbValue)
                    eq("moderation_status", ModerationStatus.APPROVED.dbValue)
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList()

    override suspend fun fetchSellerPendingAvailableProducts(userId: String): List<ProductDto> =
        client.from("products")
            .select {
                filter {
                    eq("seller_id", userId)
                    eq("availability_status", AvailabilityStatus.AVAILABLE.dbValue)
                    eq("moderation_status", ModerationStatus.PENDING.dbValue)
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList()

    override suspend fun fetchProductsByIds(listingIds: List<String>): List<ProductDto> {
        if (listingIds.isEmpty()) return emptyList()
        return client.from("products")
            .select {
                filter { isIn("listing_id", listingIds.distinct()) }
            }
            .decodeList()
    }

    override suspend fun fetchProductById(listingId: String): ProductDto? =
        client.from("products")
            .select {
                filter { eq("listing_id", listingId) }
            }
            .decodeSingleOrNull()

    override suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto> {
        if (listingIds.isEmpty()) return emptyList()
        return client.from("listing_photos")
            .select {
                filter { isIn("listing_id", listingIds.distinct()) }
                order("sort_order", Order.ASCENDING)
            }
            .decodeList()
    }

    override suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto> {
        if (listingIds.isEmpty()) return emptyList()
        return client.from("listing_measurements")
            .select {
                filter { isIn("listing_id", listingIds.distinct()) }
            }
            .decodeList()
    }

    override suspend fun fetchPublicProfiles(): List<PublicProfileDto> =
        client.from("public_profiles")
            .select()
            .decodeList()

    override suspend fun fetchFavorites(userId: String): List<FavoriteDto> =
        client.from("favorites")
            .select {
                filter { eq("user_id", userId) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList()

    override suspend fun insertFavorite(userId: String, listingId: String): FavoriteDto {
        return runCatching {
            client.from("favorites")
                .insert(FavoriteInsertRow(userId = userId, listingId = listingId)) {
                    select()
                }
                .decodeSingle<FavoriteDto>()
        }.getOrElse { err ->
            val existing = client.from("favorites")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("listing_id", listingId)
                    }
                }
                .decodeSingleOrNull<FavoriteDto>()
            existing ?: throw err
        }
    }

    override suspend fun deleteFavorite(favoriteId: String) {
        client.from("favorites").delete {
            filter { eq("favorite_id", favoriteId) }
        }
    }

    override suspend fun fetchConversations(userId: String): List<ConversationDto> =
        client.from("conversations")
            .select {
                filter {
                    or {
                        eq("buyer_id", userId)
                        eq("seller_id", userId)
                    }
                }
                order("updated_at", Order.DESCENDING)
            }
            .decodeList()

    override suspend fun fetchConversationById(conversationId: String): ConversationDto? =
        client.from("conversations")
            .select {
                filter { eq("conversation_id", conversationId) }
            }
            .decodeSingleOrNull()

    override suspend fun fetchOrInsertConversation(
        listingId: String,
        buyerId: String,
        sellerId: String,
    ): ConversationDto {
        val existing = client.from("conversations")
            .select {
                filter {
                    eq("listing_id", listingId)
                    eq("buyer_id", buyerId)
                }
            }
            .decodeSingleOrNull<ConversationDto>()
        if (existing != null) return existing

        return runCatching {
            client.from("conversations")
                .insert(
                    ConversationInsertRow(
                        listingId = listingId,
                        buyerId = buyerId,
                        sellerId = sellerId,
                    )
                ) {
                    select()
                }
                .decodeSingle<ConversationDto>()
        }.getOrElse { err ->
            client.from("conversations")
                .select {
                    filter {
                        eq("listing_id", listingId)
                        eq("buyer_id", buyerId)
                    }
                }
                .decodeSingleOrNull<ConversationDto>()
                ?: throw err
        }
    }

    override suspend fun fetchMessages(conversationId: String): List<MessageDto> =
        client.from("messages")
            .select {
                filter { eq("conversation_id", conversationId) }
                order("sent_at", Order.ASCENDING)
            }
            .decodeList()

    override suspend fun insertMessageIdempotent(
        conversationId: String,
        senderId: String,
        clientRequestId: String,
        body: String,
    ): MessageDto {
        return runCatching {
            client.from("messages")
                .insert(
                    MessageInsertRow(
                        conversationId = conversationId,
                        senderId = senderId,
                        clientRequestId = clientRequestId,
                        body = body,
                    )
                ) {
                    select()
                }
                .decodeSingle<MessageDto>()
        }.getOrElse { err ->
            val existing = client.from("messages")
                .select {
                    filter {
                        eq("conversation_id", conversationId)
                        eq("client_request_id", clientRequestId)
                    }
                }
                .decodeSingleOrNull<MessageDto>()
            existing ?: throw err
        }
    }

    override suspend fun fetchOffersForConversation(conversationId: String): List<OfferDto> =
        client.from("offers")
            .select {
                filter { eq("conversation_id", conversationId) }
                order("created_at", Order.ASCENDING)
            }
            .decodeList()

    override suspend fun fetchOffersForConversations(conversationIds: List<String>): List<OfferDto> {
        if (conversationIds.isEmpty()) return emptyList()
        return client.from("offers")
            .select {
                filter { isIn("conversation_id", conversationIds.distinct()) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList()
    }

    override suspend fun insertOffer(
        conversationId: String,
        listingId: String,
        proposedBy: String,
        amountIdr: Int,
        meetingAt: String,
        meetingPlace: String,
        supersedesOfferId: String?,
    ): OfferDto =
        client.from("offers")
            .insert(
                OfferInsertRow(
                    conversationId = conversationId,
                    listingId = listingId,
                    proposedBy = proposedBy,
                    amountIdr = amountIdr,
                    meetingAt = meetingAt,
                    meetingPlace = meetingPlace,
                    status = OfferStatus.PENDING.dbValue,
                    supersedesOfferId = supersedesOfferId,
                )
            ) {
                select()
            }
            .decodeSingle()

    override suspend fun updateOfferStatus(offerId: String, status: OfferStatus): OfferDto =
        client.from("offers")
            .update({
                set("status", status.dbValue)
            }) {
                filter { eq("offer_id", offerId) }
                select()
            }
            .decodeSingle()

    override suspend fun fetchCodAgreements(userId: String): List<CodAgreementDto> =
        client.from("cod_agreements")
            .select {
                filter {
                    or {
                        eq("buyer_id", userId)
                        eq("seller_id", userId)
                    }
                }
                order("meeting_at", Order.DESCENDING)
            }
            .decodeList()

    override suspend fun fetchCodAgreementById(agreementId: String): CodAgreementDto? =
        client.from("cod_agreements")
            .select {
                filter { eq("agreement_id", agreementId) }
            }
            .decodeSingleOrNull()

    override suspend fun updateCodAgreementStatus(
        agreementId: String,
        status: CodStatus,
    ): CodAgreementDto =
        client.from("cod_agreements")
            .update({
                set("status", status.dbValue)
            }) {
                filter { eq("agreement_id", agreementId) }
                select()
            }
            .decodeSingle()

    override suspend fun insertReport(
        reporterId: String,
        targetType: ReportTargetType,
        targetId: String,
        reasonCode: String,
        notes: String,
    ): ReportDto =
        client.from("reports")
            .insert(
                ReportInsertRow(
                    reporterId = reporterId,
                    targetType = targetType.dbValue,
                    targetId = targetId,
                    reasonCode = reasonCode,
                    notes = notes,
                    status = ReportStatus.OPEN.dbValue,
                )
            ) {
                select()
            }
            .decodeSingle()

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
 * Offline prototype data source aligned with Figma Page 03 Rows 2-4 and supabase/seed.sql.
 * Used when local.properties lacks Supabase credentials or inside unit tests.
 */
class InMemorySampleBuyerDataSource : BuyerDataSource {

    override val sourceMode: BuyerDataSourceMode = BuyerDataSourceMode.SAMPLE_OFFLINE

    private val categories = mutableListOf(
        CategoryDto("cat-atasan", "atasan", null, "Atasan", "Kaos, blus, tunik, dan atasan kasual", true, "2026-11-20T08:00:00Z"),
        CategoryDto("cat-kemeja", "kemeja", "cat-atasan", "Kemeja", "Kemeja lengan panjang, lengan pendek, dan flanel", true, "2026-11-20T08:05:00Z"),
        CategoryDto("cat-luaran", "jaket_luaran", null, "Jaket & Luaran", "Jaket, kardigan, blazer, dan hoodie", true, "2026-11-20T08:10:00Z"),
        CategoryDto("cat-bawahan", "bawahan", null, "Bawahan", "Celana panjang, rok, culotte, dan celana pendek", true, "2026-11-20T08:15:00Z"),
        CategoryDto("cat-rajut", "rajut", "cat-atasan", "Rajut", "Sweater rajut, vest rajut, dan knitwear", true, "2026-11-20T08:20:00Z"),
    )

    private val profiles = mutableListOf(
        PublicProfileDto("user-rizqi", "Rizqi Pratama", DistrictOption.LOWOKWARU.code),
        PublicProfileDto("user-dimas", "Dimas Saputra", DistrictOption.SUKUN.code),
        PublicProfileDto("user-rina", "Rina Kartika", DistrictOption.LOWOKWARU.code),
        PublicProfileDto("user-fajar", "Fajar Nugroho", DistrictOption.BLIMBING.code),
        PublicProfileDto("user-nadia", "Nadia Putri", DistrictOption.KLOJEN.code),
        PublicProfileDto("user-bella", "Bella Anggraini", DistrictOption.LOWOKWARU.code),
    )

    val products = mutableListOf(
        ProductDto(
            listingId = "list-flanel-01",
            sellerId = "user-rizqi",
            categoryId = "cat-kemeja",
            title = "Kemeja Flanel Kotak Biru",
            description = "Katun flanel tebal lembut, kancing lengkap, nyaman dipakai kuliah di Malang.",
            priceIdr = 45000,
            districtCode = DistrictOption.LOWOKWARU.code,
            sizeLabel = "M",
            sizeFilterCode = "m",
            conditionCode = "Baik",
            defectDescription = "Warna manset kiri sedikit pudar halus karena cuci normal.",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            swapEnabled = true,
            createdAt = "2026-11-26T10:00:00Z",
        ),
        ProductDto(
            listingId = "list-denim-02",
            sellerId = "user-dimas",
            categoryId = "cat-luaran",
            title = "Jaket Denim Washed",
            description = "Denim washed rapi, resleting dan kancing berfungsi lancar.",
            priceIdr = 85000,
            districtCode = DistrictOption.SUKUN.code,
            sizeLabel = "L",
            sizeFilterCode = "l",
            conditionCode = "Baik",
            defectDescription = "Fading halus di bagian ujung lengan kiri.",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            swapEnabled = false,
            createdAt = "2026-11-26T09:30:00Z",
        ),
        ProductDto(
            listingId = "list-kardigan-03",
            sellerId = "user-rina",
            categoryId = "cat-rajut",
            title = "Kardigan Rajut Cream",
            description = "Rajut lembut hangat, tidak gatal, cocok untuk ruangan ber-AC.",
            priceIdr = 65000,
            districtCode = DistrictOption.LOWOKWARU.code,
            sizeLabel = "Free Size",
            sizeFilterCode = "free",
            conditionCode = "Sangat Baik",
            defectDescription = "",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            swapEnabled = true,
            createdAt = "2026-11-26T09:00:00Z",
        ),
        ProductDto(
            listingId = "list-chino-04",
            sellerId = "user-fajar",
            categoryId = "cat-bawahan",
            title = "Celana Chino Olive",
            description = "Bahan katun twill stretch, potongan lurus untuk praktikum.",
            priceIdr = 72000,
            districtCode = DistrictOption.BLIMBING.code,
            sizeLabel = "30",
            sizeFilterCode = "m",
            conditionCode = "Baik",
            defectDescription = "Noda titik kecil 3 mm di bawah lutut kanan.",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            swapEnabled = true,
            createdAt = "2026-11-26T08:30:00Z",
        ),
        ProductDto(
            listingId = "list-linen-05",
            sellerId = "user-nadia",
            categoryId = "cat-atasan",
            title = "Blus Linen Sage",
            description = "Linen adem, warna sage natural, baru dipakai dua kali.",
            priceIdr = 55000,
            districtCode = DistrictOption.KLOJEN.code,
            sizeLabel = "S",
            sizeFilterCode = "s",
            conditionCode = "Sangat Baik",
            defectDescription = "",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            swapEnabled = false,
            createdAt = "2026-11-26T08:00:00Z",
        ),
        ProductDto(
            listingId = "list-kaos-06",
            sellerId = "user-dimas",
            categoryId = "cat-atasan",
            title = "Kaos Oversize Abu",
            description = "Katun combed 24s adem untuk harian.",
            priceIdr = 35000,
            districtCode = DistrictOption.KEDUNGKANDANG.code,
            sizeLabel = "XL",
            sizeFilterCode = "xl",
            conditionCode = "Baik",
            defectDescription = "Label leher agak pudar.",
            availabilityStatus = AvailabilityStatus.SOLD.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            swapEnabled = false,
            createdAt = "2026-11-24T15:00:00Z",
        ),
        ProductDto(
            listingId = "list-corduroy-07",
            sellerId = "user-rina",
            categoryId = "cat-luaran",
            title = "Jaket Corduroy Coklat",
            description = "Corduroy halus hangat, sedang dipesan untuk COD di UB.",
            priceIdr = 95000,
            districtCode = DistrictOption.LOWOKWARU.code,
            sizeLabel = "M",
            sizeFilterCode = "m",
            conditionCode = "Sangat Baik",
            defectDescription = "",
            availabilityStatus = AvailabilityStatus.RESERVED.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            swapEnabled = false,
            createdAt = "2026-11-25T16:00:00Z",
        ),
        ProductDto(
            listingId = "list-overshirt-08",
            sellerId = "user-dimas",
            categoryId = "cat-luaran",
            title = "Overshirt Corduroy Coklat Tua",
            description = "Corduroy halus nyaman dijadikan outer harian, kancing penuh tanpa robek.",
            priceIdr = 92000,
            districtCode = DistrictOption.KEDUNGKANDANG.code,
            sizeLabel = "XL",
            sizeFilterCode = "xl",
            conditionCode = "Baik",
            defectDescription = "",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.APPROVED.dbValue,
            swapEnabled = true,
            createdAt = "2026-11-26T07:30:00Z",
        ),
    )

    private val photos = mutableListOf(
        ListingPhotoDto(
            "ph-f1",
            "list-flanel-01",
            "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80",
            PhotoRole.FRONT.dbValue,
            0,
            true,
        ),
        ListingPhotoDto(
            "ph-f2",
            "list-flanel-01",
            "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=800&q=80",
            PhotoRole.BACK.dbValue,
            1,
            false,
        ),
        ListingPhotoDto(
            "ph-f3",
            "list-flanel-01",
            "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?auto=format&fit=crop&w=800&q=80",
            PhotoRole.DETAIL.dbValue,
            2,
            false,
        ),
        ListingPhotoDto(
            "ph-f4",
            "list-flanel-01",
            "sample/flanel/defect",
            PhotoRole.DEFECT.dbValue,
            3,
            false,
        ),
        ListingPhotoDto(
            "ph-d1",
            "list-denim-02",
            "https://images.unsplash.com/photo-1576995853123-5a10305d93c0?auto=format&fit=crop&w=800&q=80",
            PhotoRole.FRONT.dbValue,
            0,
            true,
        ),
        ListingPhotoDto(
            "ph-d2",
            "list-denim-02",
            "sample/denim/defect",
            PhotoRole.DEFECT.dbValue,
            1,
            false,
        ),
        ListingPhotoDto(
            "ph-k1",
            "list-kardigan-03",
            "https://images.unsplash.com/photo-1620799140408-edc6dcb6d633?auto=format&fit=crop&w=800&q=80",
            PhotoRole.FRONT.dbValue,
            0,
            true,
        ),
        ListingPhotoDto(
            "ph-c1",
            "list-chino-04",
            "https://images.unsplash.com/photo-1473966968600-fa801b869a1a?auto=format&fit=crop&w=800&q=80",
            PhotoRole.FRONT.dbValue,
            0,
            true,
        ),
        ListingPhotoDto(
            "ph-l1",
            "list-linen-05",
            "https://images.unsplash.com/photo-1564257631407-4deb1f99d992?auto=format&fit=crop&w=800&q=80",
            PhotoRole.FRONT.dbValue,
            0,
            true,
        ),
        ListingPhotoDto(
            "ph-t1",
            "list-kaos-06",
            "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80",
            PhotoRole.FRONT.dbValue,
            0,
            true,
        ),
        ListingPhotoDto(
            "ph-o1",
            "list-overshirt-08",
            "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=800&q=80",
            PhotoRole.FRONT.dbValue,
            0,
            true,
        ),
    )

    private val measurements = mutableListOf(
        ListingMeasurementDto("ms-1", "list-flanel-01", MeasurementType.CHEST_WIDTH.dbValue, 54.0),
        ListingMeasurementDto("ms-2", "list-flanel-01", MeasurementType.TOP_LENGTH.dbValue, 70.0),
        ListingMeasurementDto("ms-3", "list-denim-02", MeasurementType.CHEST_WIDTH.dbValue, 58.0),
        ListingMeasurementDto("ms-4", "list-denim-02", MeasurementType.TOP_LENGTH.dbValue, 68.0),
        ListingMeasurementDto("ms-5", "list-kardigan-03", MeasurementType.CHEST_WIDTH.dbValue, 52.0),
        ListingMeasurementDto("ms-6", "list-kardigan-03", MeasurementType.TOP_LENGTH.dbValue, 62.0),
        ListingMeasurementDto("ms-7", "list-chino-04", MeasurementType.WAIST_CIRC.dbValue, 78.0),
        ListingMeasurementDto("ms-8", "list-chino-04", MeasurementType.BOTTOM_LENGTH.dbValue, 96.0),
        ListingMeasurementDto("ms-9", "list-linen-05", MeasurementType.CHEST_WIDTH.dbValue, 47.0),
        ListingMeasurementDto("ms-10", "list-linen-05", MeasurementType.TOP_LENGTH.dbValue, 63.0),
        ListingMeasurementDto("ms-11", "list-overshirt-08", MeasurementType.CHEST_WIDTH.dbValue, 60.0),
        ListingMeasurementDto("ms-12", "list-overshirt-08", MeasurementType.TOP_LENGTH.dbValue, 73.0),
    )

    val favorites = mutableListOf(
        FavoriteDto("fav-1", "guest-or-sample", "list-flanel-01", "2026-11-26T11:00:00Z"),
        FavoriteDto("fav-2", "guest-or-sample", "list-kardigan-03", "2026-11-26T11:05:00Z"),
        FavoriteDto("fav-3", "guest-or-sample", "list-kaos-06", "2026-11-25T16:00:00Z"),
    )

    val conversations = mutableListOf(
        ConversationDto("conv-01", "list-flanel-01", "guest-or-sample", "user-rizqi", "2026-11-26T12:02:00Z"),
        ConversationDto("conv-02", "list-kardigan-03", "guest-or-sample", "user-rina", "2026-11-26T11:45:00Z"),
        ConversationDto("conv-03", "list-denim-02", "guest-or-sample", "user-dimas", "2026-11-26T10:30:00Z"),
        ConversationDto("conv-04", "list-linen-05", "guest-or-sample", "user-nadia", "2026-11-26T09:15:00Z"),
    )

    val messages = mutableListOf(
        MessageDto("msg-1", "conv-01", "guest-or-sample", "req-init-1", "Halo kak, kemeja flanel kotaknya masih ready?", "2026-11-26T12:00:00Z"),
        MessageDto("msg-2", "conv-01", "user-rizqi", "req-init-2", "Halo kak! Masih ready ya, bahan katun tebal dan kancing lengkap semua. Siap COD di Gerbang Veteran UB atau Suhat.", "2026-11-26T12:02:00Z"),
        MessageDto("msg-3", "conv-02", "guest-or-sample", "req-init-3", "Kak, kardigan rajut cream-nya ada minus atau benang ketarik?", "2026-11-26T11:40:00Z"),
        MessageDto("msg-4", "conv-02", "user-rina", "req-init-4", "Aman kak, baru dipakai 2 kali ke kampus. Rajutnya halus dan tidak berbulu, bisa dicek langsung waktu ketemuan di Perpus Pusat UB.", "2026-11-26T11:45:00Z"),
        MessageDto("msg-5", "conv-03", "guest-or-sample", "req-init-5", "Mas, jaket denim washed ukuran L lebar dadanya berapa cm ya?", "2026-11-26T10:25:00Z"),
        MessageDto("msg-6", "conv-03", "user-dimas", "req-init-6", "Lebar dada 58 cm dan panjang 68 cm kak, pas buat tinggi 168-175 cm. Resleting masih mulus lancar.", "2026-11-26T10:30:00Z"),
        MessageDto("msg-7", "conv-04", "guest-or-sample", "req-init-7", "Kak, blus linen sage-nya masih bisa nego tipis untuk COD Klojen?", "2026-11-26T09:10:00Z"),
        MessageDto("msg-8", "conv-04", "user-nadia", "req-init-8", "Boleh kak, kalau ambil hari ini sekitar Alun-Alun Malang atau Kayutangan bisa lepas Rp50.000 ya.", "2026-11-26T09:15:00Z"),
    )

    val offers = mutableListOf(
        OfferDto(
            offerId = "off-01",
            conversationId = "conv-01",
            listingId = "list-flanel-01",
            proposedBy = "guest-or-sample",
            amountIdr = 40000,
            meetingAt = Instant.now().plus(2, ChronoUnit.DAYS).toString(),
            meetingPlace = "Gerbang Veteran UB",
            status = OfferStatus.PENDING.dbValue,
            createdAt = "2026-11-26T12:05:00Z",
        ),
    )

    val codAgreements = mutableListOf(
        CodAgreementDto(
            agreementId = "cod-01",
            offerId = "off-01",
            listingId = "list-corduroy-07",
            buyerId = "guest-or-sample",
            sellerId = "user-rina",
            agreedPriceIdr = 85000,
            meetingAt = Instant.now().plus(1, ChronoUnit.DAYS).toString(),
            meetingPlace = "Perpustakaan Pusat UB",
            status = CodStatus.ACTIVE.dbValue,
        ),
    )

    val reports = mutableListOf<ReportDto>()

    override suspend fun fetchActiveCategories(): List<CategoryDto> =
        categories.filter { it.isActive }

    override suspend fun fetchCatalogProducts(): List<ProductDto> =
        products.filter {
            it.availabilityStatus == AvailabilityStatus.AVAILABLE.dbValue &&
                it.moderationStatus == ModerationStatus.APPROVED.dbValue
        }

    override suspend fun fetchSellerPendingAvailableProducts(userId: String): List<ProductDto> =
        products.filter {
            it.sellerId == userId &&
                it.availabilityStatus == AvailabilityStatus.AVAILABLE.dbValue &&
                it.moderationStatus == ModerationStatus.PENDING.dbValue
        }

    override suspend fun fetchProductsByIds(listingIds: List<String>): List<ProductDto> =
        products.filter { it.listingId in listingIds }

    override suspend fun fetchProductById(listingId: String): ProductDto? =
        products.firstOrNull { it.listingId == listingId }

    override suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto> =
        photos.filter { it.listingId in listingIds }.sortedBy { it.sortOrder }

    override suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto> =
        measurements.filter { it.listingId in listingIds }

    override suspend fun fetchPublicProfiles(): List<PublicProfileDto> = profiles.toList()

    override suspend fun fetchFavorites(userId: String): List<FavoriteDto> =
        favorites.filter { it.userId == userId || it.userId == "guest-or-sample" }

    override suspend fun insertFavorite(userId: String, listingId: String): FavoriteDto {
        val existing = favorites.firstOrNull {
            (it.userId == userId || it.userId == "guest-or-sample") && it.listingId == listingId
        }
        if (existing != null) return existing
        val created = FavoriteDto(
            favoriteId = "fav-${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            listingId = listingId,
            createdAt = Instant.now().toString(),
        )
        favorites.add(0, created)
        return created
    }

    override suspend fun deleteFavorite(favoriteId: String) {
        favorites.removeAll { it.favoriteId == favoriteId }
    }

    override suspend fun fetchConversations(userId: String): List<ConversationDto> =
        conversations.filter {
            it.buyerId == userId || it.buyerId == "guest-or-sample" || it.sellerId == userId
        }

    override suspend fun fetchConversationById(conversationId: String): ConversationDto? =
        conversations.firstOrNull { it.conversationId == conversationId }

    override suspend fun fetchOrInsertConversation(
        listingId: String,
        buyerId: String,
        sellerId: String,
    ): ConversationDto {
        val existing = conversations.firstOrNull {
            it.listingId == listingId && (it.buyerId == buyerId || it.buyerId == "guest-or-sample")
        }
        if (existing != null) return existing
        val created = ConversationDto(
            conversationId = "conv-${UUID.randomUUID().toString().take(8)}",
            listingId = listingId,
            buyerId = buyerId,
            sellerId = sellerId,
            updatedAt = Instant.now().toString(),
        )
        conversations.add(0, created)
        return created
    }

    override suspend fun fetchMessages(conversationId: String): List<MessageDto> =
        messages.filter { it.conversationId == conversationId }

    override suspend fun insertMessageIdempotent(
        conversationId: String,
        senderId: String,
        clientRequestId: String,
        body: String,
    ): MessageDto {
        val existing = messages.firstOrNull {
            it.conversationId == conversationId && it.clientRequestId == clientRequestId
        }
        if (existing != null) return existing

        val created = MessageDto(
            messageId = "msg-${UUID.randomUUID().toString().take(8)}",
            conversationId = conversationId,
            senderId = senderId,
            clientRequestId = clientRequestId,
            body = body,
            sentAt = Instant.now().toString(),
        )
        messages.add(created)
        return created
    }

    override suspend fun fetchOffersForConversation(conversationId: String): List<OfferDto> =
        offers.filter { it.conversationId == conversationId }

    override suspend fun fetchOffersForConversations(conversationIds: List<String>): List<OfferDto> =
        offers.filter { it.conversationId in conversationIds }

    override suspend fun insertOffer(
        conversationId: String,
        listingId: String,
        proposedBy: String,
        amountIdr: Int,
        meetingAt: String,
        meetingPlace: String,
        supersedesOfferId: String?,
    ): OfferDto {
        if (supersedesOfferId != null) {
            offers.replaceAll { offer ->
                if (offer.offerId == supersedesOfferId && offer.status == OfferStatus.PENDING.dbValue) {
                    offer.copy(status = OfferStatus.SUPERSEDED.dbValue)
                } else {
                    offer
                }
            }
        }
        val created = OfferDto(
            offerId = "off-${UUID.randomUUID().toString().take(8)}",
            conversationId = conversationId,
            listingId = listingId,
            proposedBy = proposedBy,
            amountIdr = amountIdr,
            meetingAt = meetingAt,
            meetingPlace = meetingPlace,
            status = OfferStatus.PENDING.dbValue,
            supersedesOfferId = supersedesOfferId,
            createdAt = Instant.now().toString(),
        )
        offers.add(created)
        return created
    }

    override suspend fun updateOfferStatus(offerId: String, status: OfferStatus): OfferDto {
        val idx = offers.indexOfFirst { it.offerId == offerId }
        if (idx < 0) throw IllegalArgumentException("Tawaran tidak ditemukan.")
        val updated = offers[idx].copy(status = status.dbValue)
        offers[idx] = updated
        return updated
    }

    override suspend fun fetchCodAgreements(userId: String): List<CodAgreementDto> =
        codAgreements.filter {
            it.buyerId == userId || it.buyerId == "guest-or-sample" || it.sellerId == userId
        }

    override suspend fun fetchCodAgreementById(agreementId: String): CodAgreementDto? =
        codAgreements.firstOrNull { it.agreementId == agreementId }

    override suspend fun updateCodAgreementStatus(
        agreementId: String,
        status: CodStatus,
    ): CodAgreementDto {
        val idx = codAgreements.indexOfFirst { it.agreementId == agreementId }
        if (idx < 0) throw IllegalArgumentException("Kesepakatan COD tidak ditemukan.")
        val current = codAgreements[idx]
        val updated = current.copy(
            status = status.dbValue,
            completedAt = if (status == CodStatus.COMPLETED) Instant.now().toString() else current.completedAt,
            cancelledAt = if (status == CodStatus.CANCELLED) Instant.now().toString() else current.cancelledAt,
        )
        codAgreements[idx] = updated

        val prodIdx = products.indexOfFirst { it.listingId == current.listingId }
        if (prodIdx >= 0) {
            when (status) {
                CodStatus.COMPLETED -> {
                    products[prodIdx] = products[prodIdx].copy(
                        availabilityStatus = AvailabilityStatus.SOLD.dbValue,
                    )
                }
                CodStatus.CANCELLED -> {
                    if (products[prodIdx].availabilityStatus == AvailabilityStatus.RESERVED.dbValue) {
                        products[prodIdx] = products[prodIdx].copy(
                            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
                        )
                    }
                }
                else -> Unit
            }
        }
        return updated
    }

    override suspend fun insertReport(
        reporterId: String,
        targetType: ReportTargetType,
        targetId: String,
        reasonCode: String,
        notes: String,
    ): ReportDto {
        val created = ReportDto(
            reportId = "rpt-${UUID.randomUUID().toString().take(8)}",
            reporterId = reporterId,
            targetType = targetType.dbValue,
            targetId = targetId,
            reasonCode = reasonCode,
            notes = notes,
            status = ReportStatus.OPEN.dbValue,
            createdAt = Instant.now().toString(),
        )
        reports.add(0, created)
        return created
    }

    override fun resolvePhotoUrl(objectPath: String): String? =
        if (objectPath.startsWith("http://") || objectPath.startsWith("https://")) {
            objectPath
        } else {
            null
        }
}

class DefaultBuyerRepository(
    private val sessionProvider: AuthSessionProvider,
    private val dataSource: BuyerDataSource,
) : BuyerRepository {

    private val demoFallbackDataSource by lazy { InMemorySampleBuyerDataSource() }

    private fun isDemoListingId(listingId: String): Boolean =
        dataSource.sourceMode == BuyerDataSourceMode.LIVE_SUPABASE && listingId.startsWith("list-")

    private fun isDemoConversationId(conversationId: String): Boolean =
        dataSource.sourceMode == BuyerDataSourceMode.LIVE_SUPABASE && conversationId.startsWith("conv-")

    private suspend fun buildDemoCategoryRemap(liveCategories: List<CategoryDto>): Map<String, String> {
        val demoCats = demoFallbackDataSource.fetchActiveCategories()
        val liveBySlug = liveCategories.associateBy { it.name.lowercase() }
        val liveByLabel = liveCategories.associateBy { it.label.lowercase() }
        return demoCats.associate { demoCat ->
            val matched = liveBySlug[demoCat.name.lowercase()]
                ?: liveByLabel[demoCat.label.lowercase()]
            demoCat.categoryId to (matched?.categoryId ?: demoCat.categoryId)
        }
    }

    override suspend fun loadBuyerSnapshot(): Result<BuyerSnapshot> = runCatching {
        val session = sessionProvider.sessionState.value
        val userId = session.userId
        val fetchedCategories = runCatching { dataSource.fetchActiveCategories() }.getOrDefault(emptyList())
        val categories = if (fetchedCategories.isNotEmpty()) {
            fetchedCategories
        } else {
            demoFallbackDataSource.fetchActiveCategories()
        }
        val categoryMap = categories.associate { it.categoryId to it.label }

        val liveApproved = runCatching { dataSource.fetchCatalogProducts() }.getOrDefault(emptyList())
        val ownPending = if (userId != null) {
            runCatching { dataSource.fetchSellerPendingAvailableProducts(userId) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val mergedLiveProducts = (ownPending + liveApproved).distinctBy { it.listingId }

        val shouldAttachDemoCatalog =
            dataSource.sourceMode == BuyerDataSourceMode.LIVE_SUPABASE && mergedLiveProducts.size < 3

        val demoProductsRemapped = if (shouldAttachDemoCatalog) {
            val catRemap = buildDemoCategoryRemap(categories)
            val liveTitles = mergedLiveProducts.map { it.title.trim().lowercase() }.toSet()
            demoFallbackDataSource.fetchCatalogProducts()
                .filterNot { it.title.trim().lowercase() in liveTitles }
                .map { prod ->
                    prod.copy(categoryId = catRemap[prod.categoryId] ?: prod.categoryId)
                }
        } else {
            emptyList()
        }

        val catalogProducts = mergedLiveProducts + demoProductsRemapped

        val demoConversationsRaw = if (dataSource.sourceMode == BuyerDataSourceMode.LIVE_SUPABASE && userId != null) {
            demoFallbackDataSource.conversations.filter {
                it.buyerId == userId || it.buyerId == "guest-or-sample" || it.sellerId == userId
            }
        } else {
            emptyList()
        }

        val liveProfiles = runCatching { dataSource.fetchPublicProfiles() }.getOrDefault(emptyList())
        val demoProfiles = if (shouldAttachDemoCatalog || demoConversationsRaw.isNotEmpty()) {
            demoFallbackDataSource.fetchPublicProfiles()
        } else {
            emptyList()
        }
        val profileMap = (demoProfiles + liveProfiles).associateBy { it.userId }

        val favoritesRaw = if (userId != null || dataSource.sourceMode == BuyerDataSourceMode.SAMPLE_OFFLINE) {
            runCatching { dataSource.fetchFavorites(userId ?: "guest-or-sample") }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val demoFavoritesRaw = if (dataSource.sourceMode == BuyerDataSourceMode.LIVE_SUPABASE && userId != null) {
            demoFallbackDataSource.favorites.filter { it.userId == userId }
        } else {
            emptyList()
        }

        val combinedFavoritesRaw = (favoritesRaw + demoFavoritesRaw).distinctBy { it.listingId }

        val conversationsRaw = if (userId != null || dataSource.sourceMode == BuyerDataSourceMode.SAMPLE_OFFLINE) {
            runCatching { dataSource.fetchConversations(userId ?: "guest-or-sample") }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val agreementsRaw = if (userId != null || dataSource.sourceMode == BuyerDataSourceMode.SAMPLE_OFFLINE) {
            runCatching { dataSource.fetchCodAgreements(userId ?: "guest-or-sample") }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val liveExtraIds = (favoritesRaw.map { it.listingId } +
            conversationsRaw.map { it.listingId } +
            agreementsRaw.map { it.listingId })
            .distinct()
            .filter { id -> !isDemoListingId(id) && mergedLiveProducts.none { it.listingId == id } }

        val extraLiveProducts = if (liveExtraIds.isNotEmpty()) {
            runCatching { dataSource.fetchProductsByIds(liveExtraIds) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val demoExtraIds = (demoFavoritesRaw.map { it.listingId } + demoConversationsRaw.map { it.listingId })
            .distinct()
            .filter { id -> demoProductsRemapped.none { it.listingId == id } }

        val extraDemoProducts = if (demoExtraIds.isNotEmpty()) {
            val catRemap = buildDemoCategoryRemap(categories)
            demoFallbackDataSource.fetchProductsByIds(demoExtraIds).map { prod ->
                prod.copy(categoryId = catRemap[prod.categoryId] ?: prod.categoryId)
            }
        } else {
            emptyList()
        }

        val allLiveIds = (mergedLiveProducts + extraLiveProducts).map { it.listingId }.distinct()
        val allDemoIds = (demoProductsRemapped + extraDemoProducts).map { it.listingId }.distinct()

        val allProductsMap = (catalogProducts + extraLiveProducts + extraDemoProducts).associateBy { it.listingId }

        val livePhotos = if (allLiveIds.isNotEmpty()) {
            runCatching { dataSource.fetchListingPhotos(allLiveIds) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val demoPhotos = if (allDemoIds.isNotEmpty()) {
            demoFallbackDataSource.fetchListingPhotos(allDemoIds)
        } else {
            emptyList()
        }
        val photosByListing = (livePhotos + demoPhotos).groupBy { it.listingId }

        val liveMeasurements = if (allLiveIds.isNotEmpty()) {
            runCatching { dataSource.fetchListingMeasurements(allLiveIds) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val demoMeasurements = if (allDemoIds.isNotEmpty()) {
            demoFallbackDataSource.fetchListingMeasurements(allDemoIds)
        } else {
            emptyList()
        }
        val measurementsByListing = (liveMeasurements + demoMeasurements).groupBy { it.listingId }
        val favoriteListingIds = combinedFavoritesRaw.map { it.listingId }.toSet()

        val catalogItems = catalogProducts.map { product ->
            val listingPhotos = photosByListing[product.listingId].orEmpty()
            CatalogItem(
                product = product,
                sellerName = profileMap[product.sellerId]?.displayName ?: "Penjual Kampus",
                categoryLabel = categoryMap[product.categoryId] ?: "Pakaian",
                coverPhoto = listingPhotos.firstOrNull { it.isCover } ?: listingPhotos.firstOrNull(),
                photos = listingPhotos,
                measurements = measurementsByListing[product.listingId].orEmpty(),
                isFavorited = product.listingId in favoriteListingIds,
            )
        }

        val favoriteItems = combinedFavoritesRaw.mapNotNull { fav ->
            val product = allProductsMap[fav.listingId] ?: return@mapNotNull null
            val listingPhotos = photosByListing[product.listingId].orEmpty()
            FavoriteItem(
                favorite = fav,
                product = product,
                sellerName = profileMap[product.sellerId]?.displayName ?: "Penjual Kampus",
                categoryLabel = categoryMap[product.categoryId] ?: "Pakaian",
                coverPhoto = listingPhotos.firstOrNull { it.isCover } ?: listingPhotos.firstOrNull(),
            )
        }

        val offersForConvs = runCatching {
            dataSource.fetchOffersForConversations(conversationsRaw.map { it.conversationId })
        }.getOrDefault(emptyList()).groupBy { it.conversationId }

        val demoOffersForConvs = if (demoConversationsRaw.isNotEmpty()) {
            demoFallbackDataSource.fetchOffersForConversations(demoConversationsRaw.map { it.conversationId })
                .groupBy { it.conversationId }
        } else {
            emptyMap()
        }

        val activeAgreementsByListing = agreementsRaw
            .filter {
                val status = CodStatus.fromDb(it.status)
                status == CodStatus.ACTIVE || status == CodStatus.OVERDUE
            }
            .associateBy { it.listingId }

        val liveThreadSummaries = conversationsRaw.mapNotNull { conv ->
            val product = allProductsMap[conv.listingId] ?: return@mapNotNull null
            val listingPhotos = photosByListing[product.listingId].orEmpty()
            val msgs = runCatching { dataSource.fetchMessages(conv.conversationId) }.getOrDefault(emptyList())
            val latestOffer = offersForConvs[conv.conversationId]?.maxByOrNull { it.createdAt.orEmpty() }
            ChatThreadSummary(
                conversation = conv,
                product = product,
                sellerName = profileMap[conv.sellerId]?.displayName ?: "Penjual Kampus",
                coverPhoto = listingPhotos.firstOrNull { it.isCover } ?: listingPhotos.firstOrNull(),
                lastMessageBody = msgs.lastOrNull()?.body,
                latestOffer = latestOffer,
                activeAgreement = activeAgreementsByListing[conv.listingId],
            )
        }

        val demoThreadSummaries = demoConversationsRaw.mapNotNull { conv ->
            val product = allProductsMap[conv.listingId] ?: return@mapNotNull null
            val listingPhotos = photosByListing[product.listingId].orEmpty()
            val msgs = demoFallbackDataSource.fetchMessages(conv.conversationId)
            val latestOffer = demoOffersForConvs[conv.conversationId]?.maxByOrNull { it.createdAt.orEmpty() }
            ChatThreadSummary(
                conversation = conv,
                product = product,
                sellerName = profileMap[conv.sellerId]?.displayName ?: "Penjual Kampus",
                coverPhoto = listingPhotos.firstOrNull { it.isCover } ?: listingPhotos.firstOrNull(),
                lastMessageBody = msgs.lastOrNull()?.body,
                latestOffer = latestOffer,
                activeAgreement = null,
            )
        }

        val threadSummaries = liveThreadSummaries + demoThreadSummaries

        val codSummaries = agreementsRaw.mapNotNull { agreement ->
            val product = allProductsMap[agreement.listingId] ?: return@mapNotNull null
            val listingPhotos = photosByListing[product.listingId].orEmpty()
            val counterpartyId = if (agreement.buyerId == userId) agreement.sellerId else agreement.buyerId
            CodSummary(
                agreement = agreement,
                product = product,
                counterpartyName = profileMap[counterpartyId]?.displayName ?: "Penjual Kampus",
                coverPhoto = listingPhotos.firstOrNull { it.isCover } ?: listingPhotos.firstOrNull(),
                isOverdueByClock = isMeetingTimestampOverdue(agreement.meetingAt),
            )
        }

        val swapCandidates = catalogProducts
            .filter { it.listingId != catalogProducts.firstOrNull()?.listingId }
            .take(3)
            .map { prod ->
                val listingPhotos = photosByListing[prod.listingId].orEmpty()
                SwapCandidate(
                    listingId = prod.listingId,
                    title = prod.title,
                    priceIdr = prod.priceIdr,
                    sizeLabel = prod.sizeLabel,
                    districtCode = prod.districtCode,
                    coverPhoto = listingPhotos.firstOrNull { it.isCover } ?: listingPhotos.firstOrNull(),
                )
            }

        BuyerSnapshot(
            sourceMode = dataSource.sourceMode,
            categories = categories,
            catalogItems = catalogItems,
            favorites = favoriteItems,
            threads = threadSummaries,
            agreements = codSummaries,
            swapCandidates = swapCandidates,
        )
    }

    override suspend fun loadItemDetail(listingId: String): Result<ItemDetail> = runCatching {
        val activeSource = if (isDemoListingId(listingId)) demoFallbackDataSource else dataSource
        val product = activeSource.fetchProductById(listingId)
            ?: throw IllegalStateException("Pakaian tidak ditemukan atau sudah tidak tersedia.")
        val categories = runCatching { activeSource.fetchActiveCategories() }.getOrDefault(emptyList())
        val categoryLabel = categories.firstOrNull { it.categoryId == product.categoryId }?.label ?: "Pakaian"
        val photos = runCatching { activeSource.fetchListingPhotos(listOf(listingId)) }.getOrDefault(emptyList())
        val measurements = runCatching { activeSource.fetchListingMeasurements(listOf(listingId)) }.getOrDefault(emptyList())
        val profiles = runCatching { activeSource.fetchPublicProfiles() }.getOrDefault(emptyList())
        val sellerProfile = profiles.firstOrNull { it.userId == product.sellerId }

        val session = sessionProvider.sessionState.value
        val userId = session.userId
        val favorites = if (isDemoListingId(listingId)) {
            if (userId != null) demoFallbackDataSource.favorites.filter { it.userId == userId } else emptyList()
        } else if (userId != null || dataSource.sourceMode == BuyerDataSourceMode.SAMPLE_OFFLINE) {
            runCatching { dataSource.fetchFavorites(userId ?: "guest-or-sample") }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val agreements = if (!isDemoListingId(listingId) && userId != null) {
            runCatching { dataSource.fetchCodAgreements(userId) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val activeAgreement = agreements.firstOrNull {
            it.listingId == listingId &&
                (CodStatus.fromDb(it.status) == CodStatus.ACTIVE || CodStatus.fromDb(it.status) == CodStatus.OVERDUE)
        }
        val conversations = if (isDemoListingId(listingId) && userId != null) {
            demoFallbackDataSource.conversations.filter { it.buyerId == userId }
        } else if (userId != null) {
            runCatching { dataSource.fetchConversations(userId) }.getOrDefault(emptyList())
        } else {
            emptyList()
        }
        val existingConv = conversations.firstOrNull { it.listingId == listingId && it.buyerId == userId }

        ItemDetail(
            product = product,
            sellerProfile = sellerProfile,
            categoryLabel = categoryLabel,
            photos = photos,
            measurements = measurements,
            isFavorited = favorites.any { it.listingId == listingId },
            isOwnedByViewer = userId != null && product.sellerId == userId,
            activeAgreement = activeAgreement,
            existingConversationId = existingConv?.conversationId,
        )
    }

    override suspend fun toggleFavorite(listingId: String): Result<Boolean> = runCatching {
        val userId = requireAuthenticatedUserId()
        if (isDemoListingId(listingId)) {
            val existing = demoFallbackDataSource.favorites.firstOrNull {
                it.userId == userId && it.listingId == listingId
            }
            if (existing != null) {
                demoFallbackDataSource.deleteFavorite(existing.favoriteId)
                false
            } else {
                demoFallbackDataSource.insertFavorite(userId, listingId)
                true
            }
        } else {
            val existing = dataSource.fetchFavorites(userId).firstOrNull { it.listingId == listingId }
            if (existing != null) {
                dataSource.deleteFavorite(existing.favoriteId)
                false
            } else {
                dataSource.insertFavorite(userId, listingId)
                true
            }
        }
    }

    override suspend fun openOrCreateConversation(listingId: String): Result<ChatThreadState> = runCatching {
        val userId = requireAuthenticatedUserId()
        val activeSource = if (isDemoListingId(listingId)) demoFallbackDataSource else dataSource
        val product = activeSource.fetchProductById(listingId)
            ?: throw IllegalStateException("Pakaian tidak ditemukan.")
        if (product.sellerId == userId) {
            throw IllegalStateException("Kamu tidak dapat membuka chat pembeli untuk listing milik sendiri.")
        }
        val conv = activeSource.fetchOrInsertConversation(
            listingId = listingId,
            buyerId = userId,
            sellerId = product.sellerId,
        )
        buildChatThreadState(activeSource, conv, product, userId)
    }

    override suspend fun loadConversation(conversationId: String): Result<ChatThreadState> = runCatching {
        val userId = requireAuthenticatedUserId()
        val activeSource = if (isDemoConversationId(conversationId)) demoFallbackDataSource else dataSource
        val conv = activeSource.fetchConversationById(conversationId)
            ?: throw IllegalStateException("Percakapan tidak ditemukan.")
        val product = activeSource.fetchProductById(conv.listingId)
            ?: throw IllegalStateException("Listing percakapan tidak ditemukan.")
        buildChatThreadState(activeSource, conv, product, userId)
    }

    private suspend fun buildChatThreadState(
        activeSource: BuyerDataSource,
        conv: ConversationDto,
        product: ProductDto,
        userId: String,
    ): ChatThreadState {
        val profiles = runCatching { activeSource.fetchPublicProfiles() }.getOrDefault(emptyList())
        val sellerProfile = profiles.firstOrNull { it.userId == conv.sellerId }
        val photos = runCatching { activeSource.fetchListingPhotos(listOf(product.listingId)) }.getOrDefault(emptyList())
        val messages = activeSource.fetchMessages(conv.conversationId).map { ChatMessage.fromDto(it) }
        val offers = activeSource.fetchOffersForConversation(conv.conversationId).map { BuyerOffer(it) }
        val agreements = runCatching { activeSource.fetchCodAgreements(userId) }.getOrDefault(emptyList())
        val activeAgreement = agreements.firstOrNull {
            it.listingId == product.listingId &&
                CodStatus.fromDb(it.status) != CodStatus.CANCELLED
        }
        return ChatThreadState(
            conversation = conv,
            product = product,
            sellerProfile = sellerProfile,
            coverPhoto = photos.firstOrNull { it.isCover } ?: photos.firstOrNull(),
            messages = messages,
            offers = offers,
            activeAgreement = activeAgreement,
        )
    }

    override suspend fun sendMessage(
        conversationId: String,
        body: String,
        clientRequestId: String,
    ): Result<MessageDto> = runCatching {
        val userId = requireAuthenticatedUserId()
        val cleanBody = body.trim()
        require(cleanBody.isNotEmpty()) { "Pesan tidak boleh kosong." }
        val activeSource = if (isDemoConversationId(conversationId)) demoFallbackDataSource else dataSource
        activeSource.insertMessageIdempotent(
            conversationId = conversationId,
            senderId = userId,
            clientRequestId = clientRequestId,
            body = cleanBody,
        )
    }

    override suspend fun appendDemoSellerReply(
        conversationId: String,
        sellerId: String,
        body: String,
    ): Result<MessageDto> = runCatching {
        val activeSource = if (isDemoConversationId(conversationId)) demoFallbackDataSource else dataSource
        activeSource.insertMessageIdempotent(
            conversationId = conversationId,
            senderId = sellerId,
            clientRequestId = "seller-reply-${UUID.randomUUID()}",
            body = body.trim(),
        )
    }

    override suspend fun submitOffer(
        conversationId: String,
        listingId: String,
        amountIdr: Int,
        meetingAt: String,
        meetingPlace: String,
        supersedesOfferId: String?,
    ): Result<OfferDto> = runCatching {
        val userId = requireAuthenticatedUserId()
        require(amountIdr > 0) { "Nominal tawaran harus lebih besar dari Rp0." }
        val cleanPlace = meetingPlace.trim()
        require(cleanPlace.isNotEmpty()) { "Titik temu COD wajib diisi." }

        val activeSource = if (isDemoListingId(listingId)) demoFallbackDataSource else dataSource
        val product = activeSource.fetchProductById(listingId)
            ?: throw IllegalStateException("Pakaian tidak ditemukan.")
        val status = AvailabilityStatus.fromDb(product.availabilityStatus)
        if (status != AvailabilityStatus.AVAILABLE) {
            throw IllegalStateException("Tawaran ditolak karena pakaian berstatus ${status.labelId}.")
        }
        if (product.sellerId == userId) {
            throw IllegalStateException("Pemilik listing tidak dapat mengajukan tawaran pembeli.")
        }

        activeSource.insertOffer(
            conversationId = conversationId,
            listingId = listingId,
            proposedBy = userId,
            amountIdr = amountIdr,
            meetingAt = meetingAt,
            meetingPlace = cleanPlace,
            supersedesOfferId = supersedesOfferId,
        )
    }

    override suspend fun cancelOffer(offerId: String): Result<OfferDto> = runCatching {
        requireAuthenticatedUserId()
        val activeSource = if (dataSource.sourceMode == BuyerDataSourceMode.LIVE_SUPABASE && offerId.startsWith("off-")) {
            demoFallbackDataSource
        } else {
            dataSource
        }
        activeSource.updateOfferStatus(offerId, OfferStatus.CANCELLED)
    }

    override suspend fun loadCodSummary(agreementId: String): Result<CodSummary> = runCatching {
        val userId = requireAuthenticatedUserId()
        val agreement = dataSource.fetchCodAgreementById(agreementId)
            ?: throw IllegalStateException("Kesepakatan COD tidak ditemukan.")
        val product = dataSource.fetchProductById(agreement.listingId)
            ?: throw IllegalStateException("Listing kesepakatan COD tidak ditemukan.")
        val photos = runCatching { dataSource.fetchListingPhotos(listOf(product.listingId)) }.getOrDefault(emptyList())
        val profiles = runCatching { dataSource.fetchPublicProfiles() }.getOrDefault(emptyList())
        val counterpartyId = if (agreement.buyerId == userId) agreement.sellerId else agreement.buyerId
        CodSummary(
            agreement = agreement,
            product = product,
            counterpartyName = profiles.firstOrNull { it.userId == counterpartyId }?.displayName ?: "Penjual Kampus",
            coverPhoto = photos.firstOrNull { it.isCover } ?: photos.firstOrNull(),
            isOverdueByClock = isMeetingTimestampOverdue(agreement.meetingAt),
        )
    }

    override suspend fun confirmCodCompleted(agreementId: String): Result<CodSummary> = runCatching {
        requireAuthenticatedUserId()
        dataSource.updateCodAgreementStatus(agreementId, CodStatus.COMPLETED)
        loadCodSummary(agreementId).getOrThrow()
    }

    override suspend fun cancelCodAgreement(agreementId: String): Result<CodSummary> = runCatching {
        requireAuthenticatedUserId()
        dataSource.updateCodAgreementStatus(agreementId, CodStatus.CANCELLED)
        loadCodSummary(agreementId).getOrThrow()
    }

    override suspend fun submitListingReport(
        listingId: String,
        reasonCode: String,
        notes: String,
    ): Result<ReportDto> = runCatching {
        val userId = requireAuthenticatedUserId()
        require(reasonCode.isNotBlank()) { "Alasan laporan wajib dipilih." }
        val activeSource = if (isDemoListingId(listingId)) demoFallbackDataSource else dataSource
        activeSource.insertReport(
            reporterId = userId,
            targetType = ReportTargetType.LISTING,
            targetId = listingId,
            reasonCode = reasonCode.trim(),
            notes = notes.trim(),
        )
    }

    override fun resolvePhotoUrl(objectPath: String): String? =
        dataSource.resolvePhotoUrl(objectPath)

    private fun requireAuthenticatedUserId(): String {
        val session = sessionProvider.sessionState.value
        if (!session.isAuthenticated || session.userId.isNullOrBlank()) {
            throw SecurityException("Silakan masuk ke akun PreLuv terlebih dahulu.")
        }
        return session.userId
    }

    companion object {
        fun create(
            sessionProvider: AuthSessionProvider,
            supabaseConfig: SupabaseConfig = SupabaseConfig(),
        ): BuyerRepository {
            val client = PreLuvSupabaseClient.clientOrNull(supabaseConfig)
            val dataSource = if (client != null) {
                SupabaseBuyerDataSource(client = client, supabaseConfig = supabaseConfig)
            } else {
                InMemorySampleBuyerDataSource()
            }
            return DefaultBuyerRepository(
                sessionProvider = sessionProvider,
                dataSource = dataSource,
            )
        }
    }
}
