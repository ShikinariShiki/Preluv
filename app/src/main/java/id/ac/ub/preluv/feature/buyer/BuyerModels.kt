package id.ac.ub.preluv.feature.buyer

import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.CodAgreementDto
import id.ac.ub.preluv.core.model.CodStatus
import id.ac.ub.preluv.core.model.ConversationDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.FavoriteDto
import id.ac.ub.preluv.core.model.ListingMeasurementDto
import id.ac.ub.preluv.core.model.ListingPhotoDto
import id.ac.ub.preluv.core.model.MessageDto
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.OfferDto
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.PublicProfileDto
import java.time.Instant

enum class BuyerDataSourceMode(val badgeLabel: String) {
    LIVE_SUPABASE("Data Langsung"),
    SAMPLE_OFFLINE("Data Sampel Prototipe"),
}

enum class CatalogSortOption(val label: String) {
    TERBARU("Terbaru"),
    TERMURAH("Termurah"),
    TERMAHAL("Termahal"),
}

enum class SizeFilterOption(val code: String, val label: String) {
    ALL("", "Semua"),
    S("s", "S"),
    M("m", "M"),
    L("l", "L"),
    XL("xl", "XL"),
    FREE("free", "Free Size"),
}

enum class MessageSendStatus {
    SENT,
    SENDING,
    FAILED,
}

enum class SimulationPaymentMethod(val label: String) {
    QRIS("QRIS (Simulasi)"),
    BANK_TRANSFER("Transfer Bank (Simulasi)"),
    COD_CASH("Tunai COD"),
}

enum class SimulationPaymentStatus(val label: String) {
    PENDING("Tertunda"),
    SUCCESS("Berhasil"),
    FAILED("Gagal"),
}

/**
 * Hoisted catalog filter & sort state retained inside BuyerViewModel across back-navigation (SRCH-1..3).
 */
data class BuyerFilterState(
    val query: String = "",
    val categoryId: String? = null,
    val sizeFilterCode: String? = null,
    val minPriceIdr: Int? = null,
    val maxPriceIdr: Int? = null,
    val districtCode: String? = null,
    val sortBy: CatalogSortOption = CatalogSortOption.TERBARU,
) {
    val hasActiveFilters: Boolean
        get() = query.isNotBlank() ||
            categoryId != null ||
            !sizeFilterCode.isNullOrBlank() ||
            minPriceIdr != null ||
            maxPriceIdr != null ||
            !districtCode.isNullOrBlank() ||
            sortBy != CatalogSortOption.TERBARU
}

data class CatalogItem(
    val product: ProductDto,
    val sellerName: String,
    val categoryLabel: String,
    val coverPhoto: ListingPhotoDto?,
    val photos: List<ListingPhotoDto>,
    val measurements: List<ListingMeasurementDto>,
    val isFavorited: Boolean = false,
) {
    val listingId: String get() = product.listingId
    val availabilityStatus: AvailabilityStatus get() = AvailabilityStatus.fromDb(product.availabilityStatus)
    val moderationStatus: ModerationStatus get() = ModerationStatus.fromDb(product.moderationStatus)
    val districtLabel: String get() = DistrictOption.displayLabel(product.districtCode)
}

data class ItemDetail(
    val product: ProductDto,
    val sellerProfile: PublicProfileDto?,
    val categoryLabel: String,
    val photos: List<ListingPhotoDto>,
    val measurements: List<ListingMeasurementDto>,
    val isFavorited: Boolean,
    val isOwnedByViewer: Boolean,
    val activeAgreement: CodAgreementDto?,
    val existingConversationId: String?,
) {
    val listingId: String get() = product.listingId
    val availabilityStatus: AvailabilityStatus get() = AvailabilityStatus.fromDb(product.availabilityStatus)

    /**
     * Seller private phone/email are never exposed on Detail before an active COD agreement exists (ITEM-1).
     */
    val canRevealPrivateMeetingInfo: Boolean
        get() = activeAgreement != null &&
            CodStatus.fromDb(activeAgreement.status) != CodStatus.CANCELLED

    fun photoForRole(role: PhotoRole): ListingPhotoDto? =
        photos.firstOrNull { it.photoRole == role.dbValue }
}

data class FavoriteItem(
    val favorite: FavoriteDto,
    val product: ProductDto,
    val sellerName: String,
    val categoryLabel: String,
    val coverPhoto: ListingPhotoDto?,
) {
    val favoriteId: String get() = favorite.favoriteId
    val listingId: String get() = product.listingId
    val availabilityStatus: AvailabilityStatus get() = AvailabilityStatus.fromDb(product.availabilityStatus)
    val isSoldOrUnavailable: Boolean get() = availabilityStatus != AvailabilityStatus.AVAILABLE
}

data class ChatMessage(
    val localId: String,
    val messageId: String?,
    val conversationId: String,
    val senderId: String,
    val clientRequestId: String,
    val body: String,
    val sentAt: String?,
    val sendStatus: MessageSendStatus = MessageSendStatus.SENT,
    val failureReason: String? = null,
) {
    companion object {
        fun fromDto(dto: MessageDto): ChatMessage = ChatMessage(
            localId = dto.messageId,
            messageId = dto.messageId,
            conversationId = dto.conversationId,
            senderId = dto.senderId,
            clientRequestId = dto.clientRequestId,
            body = dto.body,
            sentAt = dto.sentAt,
            sendStatus = MessageSendStatus.SENT,
        )
    }
}

data class BuyerOffer(
    val offer: OfferDto,
) {
    val offerId: String get() = offer.offerId
    val status: OfferStatus get() = OfferStatus.fromDb(offer.status)
}

data class ChatThreadSummary(
    val conversation: ConversationDto,
    val product: ProductDto,
    val sellerName: String,
    val coverPhoto: ListingPhotoDto?,
    val lastMessageBody: String?,
    val latestOffer: OfferDto?,
    val activeAgreement: CodAgreementDto?,
) {
    val conversationId: String get() = conversation.conversationId
}

data class ChatThreadState(
    val conversation: ConversationDto,
    val product: ProductDto,
    val sellerProfile: PublicProfileDto?,
    val coverPhoto: ListingPhotoDto?,
    val messages: List<ChatMessage>,
    val offers: List<BuyerOffer>,
    val activeAgreement: CodAgreementDto?,
    val hasActiveBlock: Boolean = false,
) {
    val listingId: String get() = product.listingId
    val availabilityStatus: AvailabilityStatus get() = AvailabilityStatus.fromDb(product.availabilityStatus)
}

data class CodSummary(
    val agreement: CodAgreementDto,
    val product: ProductDto,
    val counterpartyName: String,
    val coverPhoto: ListingPhotoDto?,
    val isOverdueByClock: Boolean,
) {
    val agreementId: String get() = agreement.agreementId
    val rawStatus: CodStatus get() = CodStatus.fromDb(agreement.status)

    /**
     * TRX-3: Overdue agreements surface 'Lewat Jadwal' without ever auto-completing to Sold.
     */
    val effectiveStatus: CodStatus
        get() = when {
            rawStatus == CodStatus.ACTIVE && isOverdueByClock -> CodStatus.OVERDUE
            else -> rawStatus
        }
}

data class SwapCandidate(
    val listingId: String,
    val title: String,
    val priceIdr: Int,
    val sizeLabel: String,
    val districtCode: String,
    val coverPhoto: ListingPhotoDto?,
)

data class BuyerSnapshot(
    val sourceMode: BuyerDataSourceMode,
    val categories: List<CategoryDto>,
    val catalogItems: List<CatalogItem>,
    val favorites: List<FavoriteItem>,
    val threads: List<ChatThreadSummary>,
    val agreements: List<CodSummary>,
    val swapCandidates: List<SwapCandidate>,
)

sealed interface BuyerOverlayState {
    data object None : BuyerOverlayState

    data class TourGuide(val step: Int = 1) : BuyerOverlayState

    data class FilterSheet(
        val draft: BuyerFilterState,
        val minPriceInput: String,
        val maxPriceInput: String,
        val priceError: String? = null,
    ) : BuyerOverlayState

    data class OfferSheet(
        val listingId: String,
        val conversationId: String?,
        val productTitle: String,
        val listingPriceIdr: Int,
        val coverPhotoPath: String?,
        val amountInput: String,
        val meetingPlaceInput: String,
        val meetingTimePreset: String,
        val supersedesOfferId: String? = null,
        val validationError: String? = null,
    ) : BuyerOverlayState

    data class PaymentSimulationSheet(
        val listingId: String,
        val productTitle: String,
        val amountIdr: Int,
        val coverPhotoPath: String?,
        val method: SimulationPaymentMethod = SimulationPaymentMethod.QRIS,
        val simStatus: SimulationPaymentStatus = SimulationPaymentStatus.PENDING,
    ) : BuyerOverlayState

    data class ReportListingSheet(
        val listingId: String,
        val productTitle: String,
        val selectedReason: String = "Kondisi atau cacat tidak sesuai",
        val notesInput: String = "",
        val validationError: String? = null,
    ) : BuyerOverlayState

    data class CancelCodDialog(
        val agreementId: String,
        val listingTitle: String,
        val reasonInput: String = "",
        val validationError: String? = null,
    ) : BuyerOverlayState
}

data class BuyerUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isAuthenticated: Boolean = false,
    val currentUserId: String? = null,
    val currentDisplayName: String = "Tamu",
    val currentDistrictCode: String? = null,
    val sourceMode: BuyerDataSourceMode = BuyerDataSourceMode.SAMPLE_OFFLINE,
    val categories: List<CategoryDto> = emptyList(),
    val filterState: BuyerFilterState = BuyerFilterState(),
    val allCatalogItems: List<CatalogItem> = emptyList(),
    val filteredCatalogItems: List<CatalogItem> = emptyList(),
    val selectedDetail: ItemDetail? = null,
    val favorites: List<FavoriteItem> = emptyList(),
    val chatThreads: List<ChatThreadSummary> = emptyList(),
    val activeChat: ChatThreadState? = null,
    val chatInputText: String = "",
    val isSellerTyping: Boolean = false,
    val simulateNextMessageFailure: Boolean = false,
    val agreements: List<CodSummary> = emptyList(),
    val selectedCod: CodSummary? = null,
    val swapCandidates: List<SwapCandidate> = emptyList(),
    val selectedSwapCandidateId: String? = null,
    val overlay: BuyerOverlayState = BuyerOverlayState.None,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null,
    val lastReportTicketCode: String? = null,
)

internal fun isMeetingTimestampOverdue(meetingAt: String, now: Instant = Instant.now()): Boolean {
    return runCatching {
        Instant.parse(meetingAt).isBefore(now)
    }.getOrDefault(false)
}

