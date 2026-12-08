package id.ac.ub.preluv.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Malang districts supported in onboarding (AUTH-3), catalog filtering (SRCH-2), and listing COD areas.
 */
enum class DistrictOption(val code: String, val label: String) {
    LOWOKWARU("lowokwaru", "Lowokwaru"),
    KLOJEN("klojen", "Klojen"),
    SUKUN("sukun", "Sukun"),
    BLIMBING("blimbing", "Blimbing"),
    KEDUNGKANDANG("kedungkandang", "Kedungkandang");

    companion object {
        fun fromCode(code: String?): DistrictOption? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }

        fun displayLabel(code: String?): String =
            fromCode(code)?.label ?: code.orEmpty().replaceFirstChar { it.uppercase() }
    }
}

enum class UserRole(val dbValue: String) {
    USER("user"),
    ADMIN("admin");

    companion object {
        fun fromDb(value: String?): UserRole =
            entries.firstOrNull { it.dbValue == value } ?: USER
    }
}

enum class AccountStatus(val dbValue: String) {
    ACTIVE("active"),
    SUSPENDED("suspended"),
    PENDING_DELETION("pending_deletion");

    companion object {
        fun fromDb(value: String?): AccountStatus =
            entries.firstOrNull { it.dbValue == value } ?: ACTIVE
    }
}

enum class AvailabilityStatus(val dbValue: String, val labelId: String) {
    DRAFT("draft", "Draft"),
    AVAILABLE("available", "Tersedia"),
    RESERVED("reserved", "Dipesan"),
    SOLD("sold", "Terjual"),
    ARCHIVED("archived", "Archive");

    companion object {
        fun fromDb(value: String?): AvailabilityStatus =
            entries.firstOrNull { it.dbValue == value } ?: DRAFT
    }
}

enum class ModerationStatus(val dbValue: String, val labelId: String) {
    PENDING("pending", "Menunggu Tinjauan"),
    APPROVED("approved", "Disetujui"),
    REJECTED("rejected", "Ditolak"),
    HIDDEN("hidden", "Disembunyikan");

    companion object {
        fun fromDb(value: String?): ModerationStatus =
            entries.firstOrNull { it.dbValue == value } ?: PENDING
    }
}

enum class PhotoRole(val dbValue: String, val labelId: String) {
    FRONT("front", "Tampak Depan"),
    BACK("back", "Tampak Belakang"),
    DETAIL("detail", "Detail Bahan"),
    DEFECT("defect", "Bukti Cacat");

    companion object {
        fun fromDb(value: String?): PhotoRole =
            entries.firstOrNull { it.dbValue == value } ?: FRONT
    }
}

enum class MeasurementType(val dbValue: String, val labelId: String) {
    CHEST_WIDTH("chest_width", "Lebar Dada"),
    TOP_LENGTH("top_length", "Panjang Atasan"),
    WAIST_CIRC("waist_circ", "Lingkar Pinggang"),
    BOTTOM_LENGTH("bottom_length", "Panjang Bawahan");

    companion object {
        fun fromDb(value: String?): MeasurementType =
            entries.firstOrNull { it.dbValue == value } ?: CHEST_WIDTH
    }
}

enum class OfferStatus(val dbValue: String, val labelId: String) {
    PENDING("pending", "Menunggu"),
    ACCEPTED("accepted", "Diterima"),
    REJECTED("rejected", "Ditolak"),
    CANCELLED("cancelled", "Dibatalkan"),
    SUPERSEDED("superseded", "Digantikan"),
    COMPLETED("completed", "Selesai");

    companion object {
        fun fromDb(value: String?): OfferStatus =
            entries.firstOrNull { it.dbValue == value } ?: PENDING
    }
}

enum class CodStatus(val dbValue: String, val labelId: String) {
    ACTIVE("active", "Aktif"),
    OVERDUE("overdue", "Lewat Jadwal"),
    COMPLETED("completed", "Selesai"),
    CANCELLED("cancelled", "Dibatalkan");

    companion object {
        fun fromDb(value: String?): CodStatus =
            entries.firstOrNull { it.dbValue == value } ?: ACTIVE
    }
}

enum class ReportTargetType(val dbValue: String) {
    LISTING("listing"),
    ACCOUNT("account");

    companion object {
        fun fromDb(value: String?): ReportTargetType =
            entries.firstOrNull { it.dbValue == value } ?: LISTING
    }
}

enum class ReportStatus(val dbValue: String, val labelId: String) {
    OPEN("open", "Terbuka"),
    REVIEWED("reviewed", "Ditinjau"),
    RESOLVED("resolved", "Diselesaikan"),
    DISMISSED("dismissed", "Ditutup");

    companion object {
        fun fromDb(value: String?): ReportStatus =
            entries.firstOrNull { it.dbValue == value } ?: OPEN
    }
}

enum class DeletionStatus(val dbValue: String, val labelId: String) {
    PENDING("pending", "Menunggu Proses"),
    PROCESSING("processing", "Sedang Diproses"),
    COMPLETED("completed", "Selesai");

    companion object {
        fun fromDb(value: String?): DeletionStatus =
            entries.firstOrNull { it.dbValue == value } ?: PENDING
    }
}

@Serializable
data class ProfileDto(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("phone") val phone: String? = null,
    @SerialName("home_district_code") val homeDistrictCode: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("role") val role: String = UserRole.USER.dbValue,
    @SerialName("email_verified_at") val emailVerifiedAt: String? = null,
    @SerialName("account_status") val accountStatus: String = AccountStatus.ACTIVE.dbValue,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class PublicProfileDto(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("home_district_code") val homeDistrictCode: String? = null,
)

@Serializable
data class CategoryDto(
    @SerialName("category_id") val categoryId: String,
    @SerialName("name") val name: String,
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("label") val label: String,
    @SerialName("description") val description: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ProductDto(
    @SerialName("listing_id") val listingId: String,
    @SerialName("seller_id") val sellerId: String,
    @SerialName("category_id") val categoryId: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String = "",
    @SerialName("price_idr") val priceIdr: Int,
    @SerialName("district_code") val districtCode: String,
    @SerialName("size_label") val sizeLabel: String,
    @SerialName("size_filter_code") val sizeFilterCode: String,
    @SerialName("condition_code") val conditionCode: String,
    @SerialName("defect_description") val defectDescription: String? = null,
    @SerialName("availability_status") val availabilityStatus: String = AvailabilityStatus.DRAFT.dbValue,
    @SerialName("moderation_status") val moderationStatus: String = ModerationStatus.PENDING.dbValue,
    @SerialName("moderation_note") val moderationNote: String? = null,
    @SerialName("swap_enabled") val swapEnabled: Boolean = false,
    @SerialName("published_at") val publishedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ListingMeasurementDto(
    @SerialName("measurement_id") val measurementId: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("measurement_type") val measurementType: String,
    @SerialName("value_cm") val valueCm: Double,
)

@Serializable
data class ListingPhotoDto(
    @SerialName("photo_id") val photoId: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("object_path") val objectPath: String,
    @SerialName("photo_role") val photoRole: String,
    @SerialName("sort_order") val sortOrder: Int = 0,
    @SerialName("is_cover") val isCover: Boolean = false,
)

@Serializable
data class FavoriteDto(
    @SerialName("favorite_id") val favoriteId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ConversationDto(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("buyer_id") val buyerId: String,
    @SerialName("seller_id") val sellerId: String,
    @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class MessageDto(
    @SerialName("message_id") val messageId: String,
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("client_request_id") val clientRequestId: String,
    @SerialName("body") val body: String,
    @SerialName("sent_at") val sentAt: String? = null,
)

@Serializable
data class OfferDto(
    @SerialName("offer_id") val offerId: String,
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("proposed_by") val proposedBy: String,
    @SerialName("amount_idr") val amountIdr: Int,
    @SerialName("meeting_at") val meetingAt: String,
    @SerialName("meeting_place") val meetingPlace: String,
    @SerialName("status") val status: String = OfferStatus.PENDING.dbValue,
    @SerialName("supersedes_offer_id") val supersedesOfferId: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class CodAgreementDto(
    @SerialName("agreement_id") val agreementId: String,
    @SerialName("offer_id") val offerId: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("buyer_id") val buyerId: String,
    @SerialName("seller_id") val sellerId: String,
    @SerialName("agreed_price_idr") val agreedPriceIdr: Int,
    @SerialName("meeting_at") val meetingAt: String,
    @SerialName("meeting_place") val meetingPlace: String,
    @SerialName("status") val status: String = CodStatus.ACTIVE.dbValue,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("cancelled_at") val cancelledAt: String? = null,
)

@Serializable
data class BlockDto(
    @SerialName("block_id") val blockId: String,
    @SerialName("blocker_id") val blockerId: String,
    @SerialName("blocked_id") val blockedId: String,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class ReportDto(
    @SerialName("report_id") val reportId: String,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("target_type") val targetType: String,
    @SerialName("target_id") val targetId: String,
    @SerialName("reason_code") val reasonCode: String,
    @SerialName("notes") val notes: String? = null,
    @SerialName("status") val status: String = ReportStatus.OPEN.dbValue,
    @SerialName("resolution") val resolution: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class DeletionImpactSnapshot(
    @SerialName("active_listings_count") val activeListingsCount: Int = 0,
    @SerialName("active_cod_count") val activeCodCount: Int = 0,
    @SerialName("open_offers_count") val openOffersCount: Int = 0,
)

@Serializable
data class DeletionRequestDto(
    @SerialName("request_id") val requestId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("status") val status: String = DeletionStatus.PENDING.dbValue,
    @SerialName("impact_snapshot") val impactSnapshot: DeletionImpactSnapshot = DeletionImpactSnapshot(),
    @SerialName("requested_at") val requestedAt: String? = null,
    @SerialName("resolved_at") val resolvedAt: String? = null,
)
