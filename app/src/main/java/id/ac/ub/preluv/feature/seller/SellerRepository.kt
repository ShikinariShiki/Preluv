package id.ac.ub.preluv.feature.seller

import id.ac.ub.preluv.core.config.PreLuvSupabaseClient
import id.ac.ub.preluv.core.config.SupabaseConfig
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.CodAgreementDto
import id.ac.ub.preluv.core.model.CodStatus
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
import id.ac.ub.preluv.core.session.AuthSessionProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class SellerListingSnapshot(
    val listings: List<ProductDto>,
    val coverPhotoUrls: Map<String, String>,
    val chestWidthCmByListing: Map<String, Double> = emptyMap(),
    val photoCountByListing: Map<String, Int> = emptyMap(),
)

data class SellerListingEditDetail(
    val product: ProductDto,
    val measurements: List<ListingMeasurementDto>,
    val photos: List<ListingPhotoDto>,
)

/**
 * Kontrak data Modul 1 Seller agar SellerViewModel mudah diuji di unit test
 * sekaligus terhubung penuh ke Supabase pada aplikasi produksi.
 */
interface SellerDataSource {
    suspend fun fetchMyProfile(): Result<ProfileDto?>
    suspend fun fetchActiveCategories(): Result<List<CategoryDto>>
    suspend fun fetchMyListings(): Result<List<ProductDto>>
    suspend fun fetchMyListingsWithPhotos(): Result<SellerListingSnapshot>
    suspend fun fetchListingEditDetail(listingId: String): Result<SellerListingEditDetail?>
    suspend fun uploadListingPhoto(
        listingId: String,
        role: PhotoRole,
        bytes: ByteArray,
    ): Result<String>
    suspend fun upsertListing(
        formState: SellerListingFormState,
        publish: Boolean,
    ): Result<ProductDto>
    suspend fun updateListingStatus(
        listingId: String,
        status: AvailabilityStatus,
    ): Result<Unit>
    suspend fun fetchIncomingOffers(): Result<List<SellerOfferItem>>
    suspend fun acceptOfferAndLockListing(offerId: String): Result<String>
    suspend fun rejectOffer(offerId: String): Result<Unit>
    suspend fun counterOffer(
        offer: SellerOfferItem,
        newAmountIdr: Int,
        newMeetingAt: String,
        newMeetingPlace: String,
    ): Result<Unit>
    suspend fun fetchSellerOrders(): Result<List<SellerOrderItem>>
    suspend fun completeCodOrder(agreementId: String): Result<Unit>
    fun resolvePhotoUrl(pathOrUri: String?): String?
}

@Serializable
private data class UpsertProductPayload(
    @SerialName("listing_id") val listingId: String,
    @SerialName("seller_id") val sellerId: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("price_idr") val priceIdr: Int,
    @SerialName("district_code") val districtCode: String,
    @SerialName("size_label") val sizeLabel: String,
    @SerialName("size_filter_code") val sizeFilterCode: String,
    @SerialName("condition_code") val conditionCode: String,
    @SerialName("defect_description") val defectDescription: String,
    @SerialName("availability_status") val availabilityStatus: String,
    @SerialName("moderation_status") val moderationStatus: String,
    @SerialName("swap_enabled") val swapEnabled: Boolean,
    @SerialName("client_request_id") val clientRequestId: String,
    @SerialName("published_at") val publishedAt: String? = null,
)

@Serializable
private data class UpsertMeasurementPayload(
    @SerialName("listing_id") val listingId: String,
    @SerialName("measurement_type") val measurementType: String,
    @SerialName("value_cm") val valueCm: Double,
)

@Serializable
private data class UpsertPhotoPayload(
    @SerialName("listing_id") val listingId: String,
    @SerialName("object_path") val objectPath: String,
    @SerialName("photo_role") val photoRole: String,
    @SerialName("sort_order") val sortOrder: Int,
    @SerialName("is_cover") val isCover: Boolean,
)

@Serializable
private data class CounterOfferInsertPayload(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("proposed_by") val proposedBy: String,
    @SerialName("amount_idr") val amountIdr: Int,
    @SerialName("meeting_at") val meetingAt: String,
    @SerialName("meeting_place") val meetingPlace: String,
    @SerialName("status") val status: String = OfferStatus.PENDING.dbValue,
    @SerialName("supersedes_offer_id") val supersedesOfferId: String,
)

/**
 * Handles Seller data access through the shared Supabase client.
 */
class SellerRepository(
    private val sessionProvider: AuthSessionProvider,
    private val supabaseConfig: SupabaseConfig = SupabaseConfig(),
    private val clientProvider: () -> SupabaseClient? = {
        PreLuvSupabaseClient.clientOrNull(supabaseConfig)
    },
) : SellerDataSource {

    override suspend fun fetchMyProfile(): Result<ProfileDto?> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            client.from("profiles")
                .select {
                    filter { eq("user_id", sellerId) }
                }
                .decodeList<ProfileDto>()
                .firstOrNull()
        }

    override suspend fun fetchActiveCategories(): Result<List<CategoryDto>> =
        runCatching {
            val client = requireSupabaseClient()
            client.from("categories")
                .select {
                    filter { eq("is_active", true) }
                    order("label", Order.ASCENDING)
                }
                .decodeList<CategoryDto>()
        }

    override suspend fun fetchMyListings(): Result<List<ProductDto>> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            client.from("products")
                .select {
                    filter { eq("seller_id", sellerId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<ProductDto>()
        }

    override suspend fun fetchMyListingsWithPhotos(): Result<SellerListingSnapshot> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            val listings = client.from("products")
                .select {
                    filter { eq("seller_id", sellerId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<ProductDto>()

            val listingIds = listings.map { it.listingId }
            var photoCountMap: Map<String, Int> = emptyMap()
            val coverMap = if (listingIds.isEmpty()) {
                emptyMap()
            } else {
                val photos = client.from("listing_photos")
                    .select {
                        filter { isIn("listing_id", listingIds) }
                        order("sort_order", Order.ASCENDING)
                    }
                    .decodeList<ListingPhotoDto>()
                val groupedPhotos = photos.groupBy { it.listingId }
                photoCountMap = groupedPhotos.mapValues { (_, list) -> list.size }
                groupedPhotos.mapValues { (_, list) ->
                    val cover = list.firstOrNull { it.isCover }
                        ?: list.firstOrNull { it.photoRole == PhotoRole.FRONT.dbValue }
                        ?: list.first()
                    resolvePhotoUrl(cover.objectPath) ?: cover.objectPath
                }
            }

            val chestWidthMap = if (listingIds.isEmpty()) {
                emptyMap()
            } else {
                runCatching {
                    client.from("listing_measurements")
                        .select {
                            filter {
                                isIn("listing_id", listingIds)
                                eq("measurement_type", MeasurementType.CHEST_WIDTH.dbValue)
                            }
                        }
                        .decodeList<ListingMeasurementDto>()
                        .associate { it.listingId to it.valueCm }
                }.getOrDefault(emptyMap())
            }

            SellerListingSnapshot(
                listings = listings,
                coverPhotoUrls = coverMap,
                chestWidthCmByListing = chestWidthMap,
                photoCountByListing = photoCountMap,
            )
        }

    override suspend fun fetchListingEditDetail(listingId: String): Result<SellerListingEditDetail?> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            val product = client.from("products")
                .select {
                    filter {
                        eq("listing_id", listingId)
                        eq("seller_id", sellerId)
                    }
                }
                .decodeList<ProductDto>()
                .firstOrNull() ?: return@runCatching null

            val measurements = client.from("listing_measurements")
                .select {
                    filter { eq("listing_id", listingId) }
                }
                .decodeList<ListingMeasurementDto>()

            val photos = client.from("listing_photos")
                .select {
                    filter { eq("listing_id", listingId) }
                    order("sort_order", Order.ASCENDING)
                }
                .decodeList<ListingPhotoDto>()

            SellerListingEditDetail(
                product = product,
                measurements = measurements,
                photos = photos,
            )
        }

    override suspend fun uploadListingPhoto(
        listingId: String,
        role: PhotoRole,
        bytes: ByteArray,
    ): Result<String> =
        runCatching {
            require(bytes.isNotEmpty()) { "File foto kosong. Pilih ulang foto." }
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            val safeListingId = ensureValidUuid(listingId)
            val objectPath = "listings/$sellerId/$safeListingId/${role.dbValue}_${UUID.randomUUID()}.jpg"
            client.storage.from(LISTING_PHOTOS_BUCKET).upload(
                path = objectPath,
                data = bytes,
            ) {
                upsert = true
            }
            objectPath
        }

    override suspend fun upsertListing(
        formState: SellerListingFormState,
        publish: Boolean,
    ): Result<ProductDto> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            val price = requireNotNull(formState.priceIdr?.takeIf { it > 0 }) {
                "Harga pakaian harus lebih besar dari Rp0."
            }
            val categoryId = requireNotNull(formState.selectedCategory?.categoryId) {
                "Pilih kategori pakaian terlebih dahulu."
            }
            val listingUuid = ensureValidUuid(formState.listingId)
            val availability = if (publish) {
                AvailabilityStatus.AVAILABLE.dbValue
            } else {
                AvailabilityStatus.DRAFT.dbValue
            }

            val publishedAtIso = if (publish) Instant.now().toString() else null

            fun buildPayload(moderationStatus: ModerationStatus) = UpsertProductPayload(
                listingId = listingUuid,
                sellerId = sellerId,
                categoryId = categoryId,
                title = formState.title.trim(),
                description = formState.defectDescription.trim(),
                priceIdr = price,
                districtCode = formState.selectedDistrict.code,
                sizeLabel = formState.factorySize.label,
                sizeFilterCode = formState.factorySize.label.lowercase(),
                conditionCode = formState.condition.code,
                defectDescription = formState.defectDescription.trim(),
                availabilityStatus = availability,
                moderationStatus = moderationStatus.dbValue,
                swapEnabled = formState.swapEnabled,
                clientRequestId = listingUuid,
                publishedAt = publishedAtIso,
            )

            // Try post-moderation (approved) on publish so listings appear immediately once migration 002 is live;
            // fall back to pending automatically if server RLS still enforces pending.
            val savedProduct = executePostModerationUpsert(publish = publish) { targetModeration ->
                client.from("products")
                    .upsert(buildPayload(targetModeration)) {
                        onConflict = "listing_id"
                        select()
                    }
                    .decodeSingle<ProductDto>()
            }

            val measurementPayloads = buildList {
                formState.chestWidthCm.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                    add(UpsertMeasurementPayload(listingUuid, MeasurementType.CHEST_WIDTH.dbValue, it))
                }
                formState.topLengthCm.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                    add(UpsertMeasurementPayload(listingUuid, MeasurementType.TOP_LENGTH.dbValue, it))
                }
                formState.waistCircCm.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                    add(UpsertMeasurementPayload(listingUuid, MeasurementType.WAIST_CIRC.dbValue, it))
                }
                formState.bottomLengthCm.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                    add(UpsertMeasurementPayload(listingUuid, MeasurementType.BOTTOM_LENGTH.dbValue, it))
                }
            }
            if (measurementPayloads.isNotEmpty()) {
                client.from("listing_measurements").upsert(measurementPayloads) {
                    onConflict = "listing_id,measurement_type"
                }
            }

            val photoPayloads = PhotoRole.entries.mapIndexedNotNull { index, role ->
                val remotePath = formState.photoSlots[role]?.remoteObjectPath
                    ?.takeIf { it.isNotBlank() && !it.startsWith("content://") && !it.startsWith("file://") }
                    ?: return@mapIndexedNotNull null
                UpsertPhotoPayload(
                    listingId = listingUuid,
                    objectPath = remotePath,
                    photoRole = role.dbValue,
                    sortOrder = index,
                    isCover = role == PhotoRole.FRONT,
                )
            }
            if (photoPayloads.isNotEmpty()) {
                client.from("listing_photos").upsert(photoPayloads) {
                    onConflict = "listing_id,photo_role"
                }
            }

            savedProduct
        }

    override suspend fun updateListingStatus(
        listingId: String,
        status: AvailabilityStatus,
    ): Result<Unit> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            client.from("products").update(
                buildJsonObject {
                    put("availability_status", status.dbValue)
                },
            ) {
                filter {
                    eq("listing_id", listingId)
                    eq("seller_id", sellerId)
                }
            }
        }

    override suspend fun fetchIncomingOffers(): Result<List<SellerOfferItem>> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            val myListings = client.from("products")
                .select {
                    filter { eq("seller_id", sellerId) }
                }
                .decodeList<ProductDto>()
            if (myListings.isEmpty()) return@runCatching emptyList()

            val productById = myListings.associateBy { it.listingId }
            val offers = client.from("offers")
                .select {
                    filter { isIn("listing_id", myListings.map { it.listingId }) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<OfferDto>()
            if (offers.isEmpty()) return@runCatching emptyList()

            val buyerIds = offers.map { it.proposedBy }.distinct()
            val profilesById = client.from("public_profiles")
                .select {
                    filter { isIn("user_id", buyerIds) }
                }
                .decodeList<PublicProfileDto>()
                .associateBy { it.userId }

            offers.mapNotNull { offer ->
                val product = productById[offer.listingId] ?: return@mapNotNull null
                val buyer = profilesById[offer.proposedBy]
                SellerOfferItem(
                    offerId = offer.offerId,
                    conversationId = offer.conversationId,
                    listingId = offer.listingId,
                    productTitle = product.title,
                    productPriceIdr = product.priceIdr,
                    productAvailabilityStatus = product.availabilityStatus,
                    buyerId = offer.proposedBy,
                    buyerName = buyer?.displayName?.ifBlank { "Pembeli PreLuv" } ?: "Pembeli PreLuv",
                    buyerDistrictLabel = DistrictOption.displayLabel(buyer?.homeDistrictCode ?: product.districtCode),
                    amountIdr = offer.amountIdr,
                    meetingAt = offer.meetingAt,
                    meetingPlace = offer.meetingPlace,
                    status = offer.status,
                    createdAt = offer.createdAt,
                )
            }
        }

    override suspend fun acceptOfferAndLockListing(offerId: String): Result<String> =
        runCatching {
            val client = requireSupabaseClient()
            requireSellerId(client)
            val result = client.postgrest.rpc(
                function = "accept_offer_and_lock_listing",
                parameters = buildJsonObject {
                    put("p_offer_id", offerId)
                },
            )
            result.decodeAs<String>()
        }

    override suspend fun rejectOffer(offerId: String): Result<Unit> =
        runCatching {
            val client = requireSupabaseClient()
            requireSellerId(client)
            client.from("offers").update(
                buildJsonObject {
                    put("status", OfferStatus.REJECTED.dbValue)
                },
            ) {
                filter { eq("offer_id", offerId) }
            }
        }

    override suspend fun counterOffer(
        offer: SellerOfferItem,
        newAmountIdr: Int,
        newMeetingAt: String,
        newMeetingPlace: String,
    ): Result<Unit> =
        runCatching {
            require(newAmountIdr > 0) { "Nominal tawaran balik harus lebih dari Rp0." }
            require(newMeetingPlace.isNotBlank()) { "Lokasi COD tidak boleh kosong." }
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)

            client.from("offers").update(
                buildJsonObject {
                    put("status", OfferStatus.SUPERSEDED.dbValue)
                },
            ) {
                filter { eq("offer_id", offer.offerId) }
            }

            client.from("offers").insert(
                CounterOfferInsertPayload(
                    conversationId = offer.conversationId,
                    listingId = offer.listingId,
                    proposedBy = sellerId,
                    amountIdr = newAmountIdr,
                    meetingAt = newMeetingAt.ifBlank { offer.meetingAt },
                    meetingPlace = newMeetingPlace.trim(),
                    supersedesOfferId = offer.offerId,
                ),
            )
        }

    override suspend fun fetchSellerOrders(): Result<List<SellerOrderItem>> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            val agreements = client.from("cod_agreements")
                .select {
                    filter { eq("seller_id", sellerId) }
                    order("meeting_at", Order.ASCENDING)
                }
                .decodeList<CodAgreementDto>()
            if (agreements.isEmpty()) return@runCatching emptyList()

            val listingIds = agreements.map { it.listingId }.distinct()
            val buyerIds = agreements.map { it.buyerId }.distinct()

            val productsById = client.from("products")
                .select {
                    filter { isIn("listing_id", listingIds) }
                }
                .decodeList<ProductDto>()
                .associateBy { it.listingId }

            val photosByListing = client.from("listing_photos")
                .select {
                    filter { isIn("listing_id", listingIds) }
                    order("sort_order", Order.ASCENDING)
                }
                .decodeList<ListingPhotoDto>()
                .groupBy { it.listingId }

            val buyersById = client.from("public_profiles")
                .select {
                    filter { isIn("user_id", buyerIds) }
                }
                .decodeList<PublicProfileDto>()
                .associateBy { it.userId }

            agreements.map { cod ->
                val product = productsById[cod.listingId]
                val buyer = buyersById[cod.buyerId]
                val cover = photosByListing[cod.listingId]?.let { list ->
                    list.firstOrNull { it.isCover } ?: list.firstOrNull()
                }
                SellerOrderItem(
                    agreementId = cod.agreementId,
                    offerId = cod.offerId,
                    listingId = cod.listingId,
                    productTitle = product?.title ?: "Produk PreLuv",
                    productDistrictLabel = DistrictOption.displayLabel(product?.districtCode),
                    productSizeLabel = product?.sizeLabel ?: "-",
                    productConditionLabel = SellerConditionOption.fromCode(product?.conditionCode).label,
                    productAvailabilityStatus = product?.availabilityStatus ?: AvailabilityStatus.RESERVED.dbValue,
                    buyerId = cod.buyerId,
                    buyerName = buyer?.displayName?.ifBlank { "Pembeli PreLuv" } ?: "Pembeli PreLuv",
                    agreedPriceIdr = cod.agreedPriceIdr,
                    meetingAt = cod.meetingAt,
                    meetingPlace = cod.meetingPlace,
                    status = cod.status,
                    coverPhotoUrl = resolvePhotoUrl(cover?.objectPath),
                )
            }
        }

    override suspend fun completeCodOrder(agreementId: String): Result<Unit> =
        runCatching {
            val client = requireSupabaseClient()
            val sellerId = requireSellerId(client)
            client.from("cod_agreements").update(
                buildJsonObject {
                    put("status", CodStatus.COMPLETED.dbValue)
                },
            ) {
                filter {
                    eq("agreement_id", agreementId)
                    eq("seller_id", sellerId)
                }
            }
        }

    override fun resolvePhotoUrl(pathOrUri: String?): String? {
        if (pathOrUri.isNullOrBlank()) return null
        if (
            pathOrUri.startsWith("http://") ||
            pathOrUri.startsWith("https://") ||
            pathOrUri.startsWith("content://") ||
            pathOrUri.startsWith("file://")
        ) {
            return pathOrUri
        }
        val base = supabaseConfig.supabaseUrl.trimEnd('/')
        if (base.isBlank()) return pathOrUri
        val normalized = pathOrUri.trimStart('/')
        return "$base/storage/v1/object/public/$LISTING_PHOTOS_BUCKET/$normalized"
    }

    private fun requireSupabaseClient(): SupabaseClient {
        return requireNotNull(clientProvider()) {
            "Koneksi Supabase belum tersedia. Periksa konfigurasi local.properties."
        }
    }

    private suspend fun requireSellerId(client: SupabaseClient): String {
        val session = sessionProvider.sessionState.first()
        check(session.isAuthenticated) {
            "Silakan login terlebih dahulu untuk membuka fitur Seller."
        }
        val authenticatedUserId = client.auth.currentUserOrNull()?.id ?: session.userId
        check(!authenticatedUserId.isNullOrBlank()) {
            "Sesi login tidak ditemukan. Silakan login kembali."
        }
        return authenticatedUserId
    }

    private fun ensureValidUuid(candidate: String): String =
        runCatching { UUID.fromString(candidate).toString() }
            .getOrElse { UUID.randomUUID().toString() }

    companion object {
        const val LISTING_PHOTOS_BUCKET = "listing-photos"

        /**
         * Attempts post-moderation publish with APPROVED first and falls back to PENDING
         * if server RLS still requires pending status prior to migration 002.
         */
        internal suspend fun <T> executePostModerationUpsert(
            publish: Boolean,
            attempt: suspend (ModerationStatus) -> T,
        ): T {
            if (!publish) {
                return attempt(ModerationStatus.PENDING)
            }
            return try {
                attempt(ModerationStatus.APPROVED)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                attempt(ModerationStatus.PENDING)
            }
        }
    }
}
