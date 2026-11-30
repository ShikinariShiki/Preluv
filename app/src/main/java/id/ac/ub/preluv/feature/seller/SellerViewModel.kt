package id.ac.ub.preluv.feature.seller

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.ListingMeasurementDto
import id.ac.ub.preluv.core.model.ListingPhotoDto
import id.ac.ub.preluv.core.model.MeasurementType
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.model.ProductDto
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State terpadu untuk modul Seller PreLuv.
 * Mengintegrasikan data katalog produk, tab filter, dan state form 3 langkah.
 */
data class SellerUiState(
    val isLoading: Boolean = false,
    val categories: List<CategoryDto> = emptyList(),
    val listings: List<ProductDto> = emptyList(),
    val listingPhotosMap: Map<String, String> = emptyMap(), // listingId -> cover photo uri/path
    val errorMessage: String? = null,

    // Tab filter Produk Saya (Tersedia, Dipesan, Draf, Terjual)
    val selectedTab: SellerTabFilter = SellerTabFilter.TERSEDIA,

    // Header info penjual (Rizqi, Lowokwaru, 3 Listing)
    val headerInfo: SellerHeaderInfo = SellerHeaderInfo(),

    // State form alur jual pakaian 3 langkah
    val formState: SellerListingFormState = SellerListingFormState(),

    // Langkah aktif pada form (1: Jenis & Kondisi, 2: Ukuran cm, 3: Foto)
    val currentStep: Int = 1,
) {
    /**
     * Daftar produk yang difilter berdasarkan tab aktif.
     */
    val filteredListings: List<ProductDto>
        get() = listings.filter { product ->
            product.availabilityStatus.equals(selectedTab.availabilityStatus.dbValue, ignoreCase = true)
        }
}

class SellerViewModel(
    private val repository: SellerRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SellerUiState())
    val uiState: StateFlow<SellerUiState> = _uiState.asStateFlow()

    init {
        loadSellerData()
    }

    // ==========================================
    // FUNGSI LAMA (DIPERTAHANKAN)
    // ==========================================

    fun loadSellerData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            val categoriesResult = repository.fetchActiveCategories()
            val listingsResult = repository.fetchMyListings()

            val fetchedCategories = categoriesResult.getOrDefault(emptyList())
            val fetchedListings = listingsResult.getOrNull()

            _uiState.update { current ->
                val initialListings = fetchedListings ?: if (current.listings.isEmpty()) defaultDemoListings() else current.listings
                current.copy(
                    isLoading = false,
                    categories = fetchedCategories,
                    listings = initialListings,
                    headerInfo = current.headerInfo.copy(
                        listingCount = initialListings.size
                    ),
                    errorMessage = if (fetchedListings != null) null else categoriesResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun refreshListings() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            val result = repository.fetchMyListings()

            _uiState.update { current ->
                val updatedListings = result.getOrDefault(current.listings)
                current.copy(
                    isLoading = false,
                    listings = updatedListings,
                    headerInfo = current.headerInfo.copy(
                        listingCount = updatedListings.size
                    ),
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    // ==========================================
    // PENGELOLAAN TAB PRODUK SAYA & GUARD
    // ==========================================

    fun selectTab(tab: SellerTabFilter) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    /**
     * Guard SELL-3: Menolak perubahan atau pengeditan listing jika pakaian sedang berstatus 'reserved'.
     */
    fun canEditListing(product: ProductDto): Boolean {
        if (product.availabilityStatus.equals(AvailabilityStatus.RESERVED.dbValue, ignoreCase = true)) {
            _uiState.update {
                it.copy(errorMessage = "Pakaian sedang berstatus Dipesan dalam kesepakatan COD aktif")
            }
            return false
        }
        return true
    }

    /**
     * Guard SELL-3: Menolak pengarsipan listing jika pakaian sedang berstatus 'reserved'.
     */
    fun canArchiveListing(product: ProductDto): Boolean {
        if (product.availabilityStatus.equals(AvailabilityStatus.RESERVED.dbValue, ignoreCase = true)) {
            _uiState.update {
                it.copy(errorMessage = "Pakaian sedang berstatus Dipesan dalam kesepakatan COD aktif")
            }
            return false
        }
        return true
    }

    /**
     * Mengarsipkan listing pakaian secara lokal pada state.
     * Status pakaian diubah menjadi ARCHIVED dan tab filter diarahkan ke Draf jika diinginkan.
     */
    fun archiveListing(product: ProductDto): Boolean {
        if (!canArchiveListing(product)) return false
        _uiState.update { current ->
            val updated = current.listings.map { item ->
                if (item.listingId == product.listingId) {
                    item.copy(availabilityStatus = AvailabilityStatus.ARCHIVED.dbValue)
                } else {
                    item
                }
            }
            current.copy(listings = updated)
        }
        return true
    }

    /**
     * Mengaktifkan kembali listing pakaian dari arsip/draf ke status AVAILABLE (Tersedia).
     */
    fun restoreListing(product: ProductDto) {
        _uiState.update { current ->
            val updated = current.listings.map { item ->
                if (item.listingId == product.listingId) {
                    item.copy(availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue)
                } else {
                    item
                }
            }
            current.copy(
                listings = updated,
                selectedTab = SellerTabFilter.TERSEDIA,
            )
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // ==========================================
    // PENGELOLAAN LANGKAH FORM (STEP 1 - 3)
    // ==========================================

    fun goToStep(step: Int) {
        if (step in 1..3) {
            _uiState.update { it.copy(currentStep = step) }
        }
    }

    fun nextStep() {
        _uiState.update { current ->
            val next = (current.currentStep + 1).coerceAtMost(3)
            current.copy(currentStep = next)
        }
    }

    fun previousStep() {
        _uiState.update { current ->
            val prev = (current.currentStep - 1).coerceAtLeast(1)
            current.copy(currentStep = prev)
        }
    }

    fun resetForm() {
        _uiState.update {
            it.copy(
                formState = SellerListingFormState(listingId = UUID.randomUUID().toString()),
                currentStep = 1,
            )
        }
    }

    /**
     * Memuat data produk yang sudah ada ke dalam form untuk diedit, dengan proteksi SELL-3 lock.
     */
    fun loadProductForEdit(
        product: ProductDto,
        measurements: List<ListingMeasurementDto> = emptyList(),
        photos: List<ListingPhotoDto> = emptyList(),
    ): Boolean {
        if (!canEditListing(product)) {
            return false
        }

        val chestMeasurement = measurements.firstOrNull {
            it.measurementType.equals(MeasurementType.CHEST_WIDTH.dbValue, ignoreCase = true)
        }?.valueCm?.toString() ?: ""

        val topMeasurement = measurements.firstOrNull {
            it.measurementType.equals(MeasurementType.TOP_LENGTH.dbValue, ignoreCase = true)
        }?.valueCm?.toString() ?: ""

        val waistMeasurement = measurements.firstOrNull {
            it.measurementType.equals(MeasurementType.WAIST_CIRC.dbValue, ignoreCase = true)
        }?.valueCm?.toString() ?: ""

        val bottomMeasurement = measurements.firstOrNull {
            it.measurementType.equals(MeasurementType.BOTTOM_LENGTH.dbValue, ignoreCase = true)
        }?.valueCm?.toString() ?: ""

        val matchedCategory = _uiState.value.categories.firstOrNull { it.categoryId == product.categoryId }
        val matchedCondition = SellerConditionOption.fromCode(product.conditionCode)
        val matchedDistrict = DistrictOption.fromCode(product.districtCode) ?: DistrictOption.LOWOKWARU
        val matchedSize = SellerFactorySizeOption.fromLabel(product.sizeLabel)

        val initialPhotoSlots = SellerListingFormState.defaultPhotoSlots().toMutableMap()
        photos.forEach { photo ->
            val role = PhotoRole.fromDb(photo.photoRole)
            initialPhotoSlots[role] = PhotoSlotState(
                role = role,
                remoteObjectPath = photo.objectPath,
                uploadStatus = UploadSlotStatus.Uploaded,
            )
        }

        _uiState.update { current ->
            current.copy(
                formState = SellerListingFormState(
                    listingId = product.listingId,
                    title = product.title,
                    selectedCategory = matchedCategory,
                    priceInput = product.priceIdr.toString(),
                    selectedDistrict = matchedDistrict,
                    condition = matchedCondition,
                    defectDescription = product.defectDescription.orEmpty(),
                    swapEnabled = product.swapEnabled,
                    factorySize = matchedSize,
                    chestWidthCm = chestMeasurement,
                    topLengthCm = topMeasurement,
                    waistCircCm = waistMeasurement,
                    bottomLengthCm = bottomMeasurement,
                    photoSlots = initialPhotoSlots,
                    contentRulesAgreed = true,
                ),
                currentStep = 1,
                errorMessage = null,
            )
        }
        return true
    }

    // ==========================================
    // FORM LANGKAH 1: JENIS & KONDISI
    // ==========================================

    fun updateTitle(title: String) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(title = title))
        }
    }

    fun selectCategory(category: CategoryDto) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(selectedCategory = category))
        }
    }

    fun updatePrice(price: String) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(priceInput = price))
        }
    }

    fun selectDistrict(district: DistrictOption) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(selectedDistrict = district))
        }
    }

    fun selectCondition(condition: SellerConditionOption) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(condition = condition))
        }
    }

    fun updateDefectDescription(desc: String) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(defectDescription = desc))
        }
    }

    fun toggleSwap(enabled: Boolean) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(swapEnabled = enabled))
        }
    }

    // ==========================================
    // FORM LANGKAH 2: UKURAN CM
    // ==========================================

    fun selectFactorySize(size: SellerFactorySizeOption) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(factorySize = size))
        }
    }

    fun updateChestWidth(value: String) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(chestWidthCm = value))
        }
    }

    fun updateTopLength(value: String) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(topLengthCm = value))
        }
    }

    fun updateWaistCirc(value: String) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(waistCircCm = value))
        }
    }

    fun updateBottomLength(value: String) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(bottomLengthCm = value))
        }
    }

    // ==========================================
    // FORM LANGKAH 3: 4 SUDUT FOTO WAJIB
    // ==========================================

    fun setPhotoLocalUri(role: PhotoRole, uri: String) {
        _uiState.update { current ->
            val updatedSlots = current.formState.photoSlots.toMutableMap()
            val existing = updatedSlots[role] ?: PhotoSlotState(role = role)
            updatedSlots[role] = existing.copy(
                localUri = uri,
                uploadStatus = UploadSlotStatus.Idle,
                errorMessage = null,
            )
            current.copy(formState = current.formState.copy(photoSlots = updatedSlots))
        }
    }

    fun updatePhotoSlotStatus(
        role: PhotoRole,
        status: UploadSlotStatus,
        remotePath: String? = null,
        errorMessage: String? = null,
    ) {
        _uiState.update { current ->
            val updatedSlots = current.formState.photoSlots.toMutableMap()
            val existing = updatedSlots[role] ?: PhotoSlotState(role = role)
            updatedSlots[role] = existing.copy(
                uploadStatus = status,
                remoteObjectPath = remotePath ?: existing.remoteObjectPath,
                errorMessage = errorMessage,
            )
            current.copy(formState = current.formState.copy(photoSlots = updatedSlots))
        }
    }

    fun retryPhotoSlot(role: PhotoRole) {
        _uiState.update { current ->
            val updatedSlots = current.formState.photoSlots.toMutableMap()
            val existing = updatedSlots[role] ?: PhotoSlotState(role = role)
            updatedSlots[role] = existing.copy(
                uploadStatus = UploadSlotStatus.Uploading,
                errorMessage = null,
            )
            current.copy(formState = current.formState.copy(photoSlots = updatedSlots))
        }
    }

    fun clearPhotoSlot(role: PhotoRole) {
        _uiState.update { current ->
            val updatedSlots = current.formState.photoSlots.toMutableMap()
            updatedSlots[role] = PhotoSlotState(role = role)
            current.copy(formState = current.formState.copy(photoSlots = updatedSlots))
        }
    }

    // ==========================================
    // FORM LANGKAH 3 / PRATINJAU: ATURAN KONTEN
    // ==========================================

    fun toggleContentRules(agreed: Boolean) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(contentRulesAgreed = agreed))
        }
    }

    // ==========================================
    // FORM LANGKAH 4 / PUBLIKASI: TERBITKAN LISTING KE PRODUK SAYA
    // ==========================================

    /**
     * Menerbitkan listing yang diisi Seller dari Form ke daftar Produk Saya.
     * Mengonversi SellerListingFormState menjadi ProductDto aktual dan menambahkannya ke listings.
     */
    fun publishCurrentListing(): Boolean {
        val currentForm = _uiState.value.formState
        if (currentForm.title.isBlank() || (currentForm.priceIdr ?: 0) <= 0) {
            return false
        }

        val frontPhotoPath = currentForm.photoSlots[PhotoRole.FRONT]?.localUri
            ?: currentForm.photoSlots[PhotoRole.FRONT]?.remoteObjectPath

        val newProduct = ProductDto(
            listingId = currentForm.listingId.ifBlank { UUID.randomUUID().toString() },
            sellerId = "current-user",
            categoryId = currentForm.selectedCategory?.categoryId ?: "cat-atasan",
            title = currentForm.title,
            description = currentForm.defectDescription,
            priceIdr = currentForm.priceIdr ?: 0,
            districtCode = currentForm.selectedDistrict.code,
            sizeLabel = currentForm.factorySize.label,
            sizeFilterCode = currentForm.factorySize.label.lowercase(),
            conditionCode = currentForm.condition.code,
            defectDescription = currentForm.defectDescription.ifBlank { null },
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            swapEnabled = currentForm.swapEnabled,
        )

        _uiState.update { current ->
            val updatedListings = listOf(newProduct) + current.listings.filterNot { it.listingId == newProduct.listingId }
            val updatedPhotosMap = if (!frontPhotoPath.isNullOrBlank()) {
                current.listingPhotosMap + (newProduct.listingId to frontPhotoPath)
            } else {
                current.listingPhotosMap
            }
            current.copy(
                listings = updatedListings,
                listingPhotosMap = updatedPhotosMap,
                selectedTab = SellerTabFilter.TERSEDIA,
                headerInfo = current.headerInfo.copy(
                    listingCount = updatedListings.size
                ),
                formState = SellerListingFormState(listingId = UUID.randomUUID().toString()),
                currentStep = 1,
            )
        }
        return true
    }

    companion object {
        fun defaultDemoListings(): List<ProductDto> = listOf(
            ProductDto(
                listingId = "demo-kemeja-flanel",
                sellerId = "demo-seller",
                categoryId = "cat-atasan",
                title = "Kemeja Flanel Kotak Biru",
                description = "Kemeja flanel katun halus",
                priceIdr = 45000,
                districtCode = "lowokwaru",
                sizeLabel = "M",
                sizeFilterCode = "m",
                conditionCode = "good",
                availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            ),
            ProductDto(
                listingId = "demo-jaket-corduroy",
                sellerId = "demo-seller",
                categoryId = "cat-outerwear",
                title = "Jaket Corduroy Cokelat",
                description = "Jaket corduroy hangat",
                priceIdr = 95000,
                districtCode = "lowokwaru",
                sizeLabel = "L",
                sizeFilterCode = "l",
                conditionCode = "good",
                availabilityStatus = AvailabilityStatus.RESERVED.dbValue,
            ),
            ProductDto(
                listingId = "demo-kardigan-rajut",
                sellerId = "demo-seller",
                categoryId = "cat-knitwear",
                title = "Kardigan Rajut Krem",
                description = "Kardigan rajut lembut",
                priceIdr = 60000,
                districtCode = "lowokwaru",
                sizeLabel = "Free",
                sizeFilterCode = "free",
                conditionCode = "like_new",
                availabilityStatus = AvailabilityStatus.DRAFT.dbValue,
            ),
        )
    }
}
