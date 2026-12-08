package id.ac.ub.preluv.feature.seller

import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.PhotoRole
import java.util.UUID

/**
 * Filter tab untuk layar "Produk Saya" sesuai desain SELL-1 Produk Saya (Light Mode).
 */
enum class SellerTabFilter(val label: String, val availabilityStatus: AvailabilityStatus) {
    TERSEDIA("Tersedia", AvailabilityStatus.AVAILABLE),
    DIPESAN("Dipesan", AvailabilityStatus.RESERVED),
    DRAF("Draft", AvailabilityStatus.DRAFT),
    TERJUAL("Terjual", AvailabilityStatus.SOLD),
    ARSIP("Archive", AvailabilityStatus.ARCHIVED);

    companion object {
        fun fromAvailability(status: String?): SellerTabFilter {
            val availability = AvailabilityStatus.fromDb(status)
            return entries.firstOrNull { it.availabilityStatus == availability } ?: TERSEDIA
        }
    }
}

/**
 * Opsi kondisi pakaian pada Form Langkah 1 sesuai desain SELL-1 Form Langkah 1.
 */
enum class SellerConditionOption(val code: String, val label: String) {
    SEPERTI_BARU("like_new", "Seperti Baru"),
    BAIK("good", "Baik"),
    CACAT_TERLIHAT("visible_defect", "Cacat Terlihat");

    companion object {
        fun fromCode(code: String?): SellerConditionOption =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BAIK
    }
}

/**
 * Opsi label ukuran pabrik pada Form Langkah 2 sesuai desain SELL-1 Form Langkah 2.
 */
enum class SellerFactorySizeOption(val label: String) {
    S("S"),
    M("M"),
    L("L"),
    XL("XL"),
    FREE("Free"),
    TANPA_LABEL("Tanpa Label");

    companion object {
        fun fromLabel(label: String?): SellerFactorySizeOption =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: M
    }
}

/**
 * Status pengunggahan foto mandiri per slot foto.
 */
enum class UploadSlotStatus {
    Idle,
    Uploading,
    Uploaded,
    Failed,
}

/**
 * State untuk satu kartu foto sudut wajib sesuai desain SELL-2 Form Langkah 3.
 * Menggunakan enum [PhotoRole] resmi dari core.model (FRONT, BACK, DETAIL, DEFECT).
 */
data class PhotoSlotState(
    val role: PhotoRole,
    val localUri: String? = null,
    val remoteObjectPath: String? = null,
    val uploadStatus: UploadSlotStatus = UploadSlotStatus.Idle,
    val errorMessage: String? = null,
) {
    val isUploaded: Boolean get() = uploadStatus == UploadSlotStatus.Uploaded && !remoteObjectPath.isNullOrBlank()
    val isFailed: Boolean get() = uploadStatus == UploadSlotStatus.Failed
    val isUploading: Boolean get() = uploadStatus == UploadSlotStatus.Uploading
}

/**
 * State form terpadu 3 langkah penjualan pakaian preloved PreLuv.
 */
data class SellerListingFormState(
    // Identitas draf / listing (otomatis diinisialisasi UUID klien untuk idempotensi)
    val listingId: String = UUID.randomUUID().toString(),

    // Langkah 1: Jenis & Kondisi
    val title: String = "",
    val selectedCategory: CategoryDto? = null,
    val priceInput: String = "",
    val selectedDistrict: DistrictOption = DistrictOption.LOWOKWARU,
    val condition: SellerConditionOption = SellerConditionOption.BAIK,
    val defectDescription: String = "",
    val swapEnabled: Boolean = false,

    // Langkah 2: Ukuran cm
    val factorySize: SellerFactorySizeOption = SellerFactorySizeOption.M,
    val chestWidthCm: String = "",
    val topLengthCm: String = "",
    val waistCircCm: String = "",
    val bottomLengthCm: String = "",

    // Langkah 3: 4 Sudut Foto Wajib
    val photoSlots: Map<PhotoRole, PhotoSlotState> = defaultPhotoSlots(),

    // Pratinjau & Aturan Konten (MOD-1 Gate)
    val contentRulesAgreed: Boolean = false,

    // Status pemrosesan form
    val isSavingDraft: Boolean = false,
    val isPublishing: Boolean = false,
    val formError: String? = null,
) {
    val priceIdr: Int? get() = priceInput.filter { it.isDigit() }.toIntOrNull()

    val isStep1Valid: Boolean
        get() = title.isNotBlank() &&
                selectedCategory != null &&
                (priceIdr ?: 0) > 0 &&
                (condition != SellerConditionOption.CACAT_TERLIHAT || defectDescription.isNotBlank())

    val isStep2Valid: Boolean
        get() {
            val chestValid = chestWidthCm.isBlank() || (chestWidthCm.toDoubleOrNull() ?: 0.0) > 0.0
            val topValid = topLengthCm.isBlank() || (topLengthCm.toDoubleOrNull() ?: 0.0) > 0.0
            val waistValid = waistCircCm.isBlank() || (waistCircCm.toDoubleOrNull() ?: 0.0) > 0.0
            val bottomValid = bottomLengthCm.isBlank() || (bottomLengthCm.toDoubleOrNull() ?: 0.0) > 0.0
            val hasAtLeastOneMeasurement =
                chestWidthCm.isNotBlank() || topLengthCm.isNotBlank() || waistCircCm.isNotBlank() || bottomLengthCm.isNotBlank()
            return chestValid && topValid && waistValid && bottomValid && hasAtLeastOneMeasurement
        }

    val isDefectPhotoRequired: Boolean
        get() = condition == SellerConditionOption.CACAT_TERLIHAT

    val requiredPhotoRoles: List<PhotoRole>
        get() = if (isDefectPhotoRequired) {
            listOf(PhotoRole.FRONT, PhotoRole.BACK, PhotoRole.DETAIL, PhotoRole.DEFECT)
        } else {
            listOf(PhotoRole.FRONT, PhotoRole.BACK, PhotoRole.DETAIL)
        }

    val isStep3Valid: Boolean
        get() = requiredPhotoRoles.all { role ->
            photoSlots[role]?.isUploaded == true
        }

    val failedPhotoRoles: List<PhotoRole>
        get() = PhotoRole.entries.filter { role ->
            photoSlots[role]?.isFailed == true
        }

    val uploadedPhotoCount: Int
        get() = PhotoRole.entries.count { role ->
            photoSlots[role]?.isUploaded == true
        }

    val isReadyToPublish: Boolean
        get() = isStep1Valid && isStep2Valid && isStep3Valid && contentRulesAgreed

    companion object {
        fun defaultPhotoSlots(): Map<PhotoRole, PhotoSlotState> =
            PhotoRole.entries.associateWith { role ->
                PhotoSlotState(role = role)
            }
    }
}

/**
 * State header info penjual pada layar "Produk Saya".
 */
data class SellerHeaderInfo(
    val sellerName: String = "",
    val districtLabel: String = "",
    val listingCount: Int = 0,
)

/**
 * Representasi satu tawaran masuk pada layar "Tawaran Masuk" penjual.
 */
data class SellerOfferItem(
    val offerId: String,
    val conversationId: String,
    val listingId: String,
    val productTitle: String,
    val productPriceIdr: Int,
    val productAvailabilityStatus: String,
    val buyerId: String,
    val buyerName: String,
    val buyerDistrictLabel: String,
    val amountIdr: Int,
    val meetingAt: String,
    val meetingPlace: String,
    val status: String,
    val createdAt: String? = null,
)

/**
 * Representasi satu pesanan COD aktif atau selesai pada layar "Kelola Pesanan" penjual.
 */
data class SellerOrderItem(
    val agreementId: String,
    val offerId: String,
    val listingId: String,
    val productTitle: String,
    val productDistrictLabel: String,
    val productSizeLabel: String,
    val productConditionLabel: String,
    val productAvailabilityStatus: String,
    val buyerId: String,
    val buyerName: String,
    val agreedPriceIdr: Int,
    val meetingAt: String,
    val meetingPlace: String,
    val status: String,
    val coverPhotoUrl: String? = null,
)
