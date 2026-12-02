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
 * Mengintegrasikan data katalog produk, tab filter, form 3 langkah, tawaran masuk, dan pesanan COD.
 */
data class SellerUiState(
    val isLoading: Boolean = false,
    val isSubmittingAction: Boolean = false,
    val categories: List<CategoryDto> = emptyList(),
    val listings: List<ProductDto> = emptyList(),
    val listingPhotosMap: Map<String, String> = emptyMap(),
    val listingChestWidthMap: Map<String, Double> = emptyMap(),
    val listingPhotoCountMap: Map<String, Int> = emptyMap(),
    val incomingOffers: List<SellerOfferItem> = emptyList(),
    val codOrders: List<SellerOrderItem> = emptyList(),
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val selectedTab: SellerTabFilter = SellerTabFilter.TERSEDIA,
    val headerInfo: SellerHeaderInfo = SellerHeaderInfo(),
    val formState: SellerListingFormState = SellerListingFormState(),
    val currentStep: Int = 1,
) {
    val filteredListings: List<ProductDto>
        get() = listings.filter { product ->
            product.availabilityStatus.equals(selectedTab.availabilityStatus.dbValue, ignoreCase = true)
        }
}

class SellerViewModel(
    private val repository: SellerDataSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SellerUiState())
    val uiState: StateFlow<SellerUiState> = _uiState.asStateFlow()

    // Simpan byte foto per slot di memori sesi agar tombol "Coba Lagi" dapat mengunggah ulang tanpa pilih ulang galeri.
    private val pendingPhotoBytes = mutableMapOf<PhotoRole, ByteArray>()

    init {
        loadSellerData()
    }

    fun loadSellerData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val profileResult = repository.fetchMyProfile()
            val categoriesResult = repository.fetchActiveCategories()
            val listingsResult = repository.fetchMyListingsWithPhotos()
            val offersResult = repository.fetchIncomingOffers()
            val ordersResult = repository.fetchSellerOrders()

            val profile = profileResult.getOrNull()
            val fetchedCategories = categoriesResult.getOrDefault(emptyList())
            val snapshot = listingsResult.getOrNull()
            val fetchedOffers = offersResult.getOrDefault(_uiState.value.incomingOffers)
            val fetchedOrders = ordersResult.getOrDefault(_uiState.value.codOrders)

            _uiState.update { current ->
                val resolvedListings = snapshot?.listings ?: current.listings
                val resolvedPhotos = snapshot?.coverPhotoUrls ?: current.listingPhotosMap
                val resolvedChestWidths = snapshot?.chestWidthCmByListing ?: current.listingChestWidthMap
                val resolvedPhotoCounts = snapshot?.photoCountByListing ?: current.listingPhotoCountMap
                val sellerName = profile?.displayName?.ifBlank { current.headerInfo.sellerName }
                    ?: current.headerInfo.sellerName
                val districtLabel = profile?.homeDistrictCode?.let { DistrictOption.displayLabel(it) }
                    ?.ifBlank { current.headerInfo.districtLabel }
                    ?: current.headerInfo.districtLabel

                current.copy(
                    isLoading = false,
                    categories = fetchedCategories.ifEmpty { current.categories },
                    listings = resolvedListings,
                    listingPhotosMap = resolvedPhotos,
                    listingChestWidthMap = resolvedChestWidths,
                    listingPhotoCountMap = resolvedPhotoCounts,
                    incomingOffers = fetchedOffers,
                    codOrders = fetchedOrders,
                    headerInfo = SellerHeaderInfo(
                        sellerName = sellerName,
                        districtLabel = districtLabel,
                        listingCount = resolvedListings.size,
                    ),
                    errorMessage = listingsResult.exceptionOrNull()?.message
                        ?: categoriesResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun refreshListings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val snapshotResult = repository.fetchMyListingsWithPhotos()
            _uiState.update { current ->
                val snapshot = snapshotResult.getOrNull()
                val updatedListings = snapshot?.listings ?: current.listings
                current.copy(
                    isLoading = false,
                    listings = updatedListings,
                    listingPhotosMap = snapshot?.coverPhotoUrls ?: current.listingPhotosMap,
                    listingChestWidthMap = snapshot?.chestWidthCmByListing ?: current.listingChestWidthMap,
                    listingPhotoCountMap = snapshot?.photoCountByListing ?: current.listingPhotoCountMap,
                    headerInfo = current.headerInfo.copy(listingCount = updatedListings.size),
                    errorMessage = snapshotResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    fun loadOrdersAndOffers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val offersResult = repository.fetchIncomingOffers()
            val ordersResult = repository.fetchSellerOrders()
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    incomingOffers = offersResult.getOrDefault(current.incomingOffers),
                    codOrders = ordersResult.getOrDefault(current.codOrders),
                    errorMessage = offersResult.exceptionOrNull()?.message
                        ?: ordersResult.exceptionOrNull()?.message,
                )
            }
        }
    }

    // ==========================================
    // PENGELOLAAN TAB PRODUK SAYA & GUARD SELL-3
    // ==========================================

    fun selectTab(tab: SellerTabFilter) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun canEditListing(product: ProductDto): Boolean {
        if (product.availabilityStatus.equals(AvailabilityStatus.RESERVED.dbValue, ignoreCase = true)) {
            _uiState.update {
                it.copy(errorMessage = "Pakaian sedang berstatus Dipesan dalam kesepakatan COD aktif")
            }
            return false
        }
        return true
    }

    fun canArchiveListing(product: ProductDto): Boolean {
        if (product.availabilityStatus.equals(AvailabilityStatus.RESERVED.dbValue, ignoreCase = true)) {
            _uiState.update {
                it.copy(errorMessage = "Pakaian sedang berstatus Dipesan dalam kesepakatan COD aktif")
            }
            return false
        }
        return true
    }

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
            current.copy(listings = updated, actionMessage = "Listing berhasil diarsipkan.")
        }
        viewModelScope.launch {
            repository.updateListingStatus(product.listingId, AvailabilityStatus.ARCHIVED)
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Gagal mengarsipkan listing di server.") }
                    refreshListings()
                }
        }
        return true
    }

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
                actionMessage = "Listing diaktifkan kembali.",
            )
        }
        viewModelScope.launch {
            repository.updateListingStatus(product.listingId, AvailabilityStatus.AVAILABLE)
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Gagal mengaktifkan listing di server.") }
                    refreshListings()
                }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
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
        pendingPhotoBytes.clear()
        _uiState.update {
            it.copy(
                formState = SellerListingFormState(listingId = UUID.randomUUID().toString()),
                currentStep = 1,
                errorMessage = null,
            )
        }
    }

    fun loadProductForEditById(
        listingId: String,
        fallbackProduct: ProductDto? = null,
    ) {
        if (fallbackProduct != null) {
            if (!loadProductForEdit(fallbackProduct)) return
        }
        viewModelScope.launch {
            repository.fetchListingEditDetail(listingId)
                .onSuccess { detail ->
                    if (detail != null) {
                        loadProductForEdit(
                            product = detail.product,
                            measurements = detail.measurements,
                            photos = detail.photos,
                        )
                    }
                }
                .onFailure { err ->
                    if (fallbackProduct == null) {
                        _uiState.update { it.copy(errorMessage = err.message ?: "Gagal memuat detail listing.") }
                    }
                }
        }
    }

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
        }?.valueCm?.let(::formatCmValue) ?: ""

        val topMeasurement = measurements.firstOrNull {
            it.measurementType.equals(MeasurementType.TOP_LENGTH.dbValue, ignoreCase = true)
        }?.valueCm?.let(::formatCmValue) ?: ""

        val waistMeasurement = measurements.firstOrNull {
            it.measurementType.equals(MeasurementType.WAIST_CIRC.dbValue, ignoreCase = true)
        }?.valueCm?.let(::formatCmValue) ?: ""

        val bottomMeasurement = measurements.firstOrNull {
            it.measurementType.equals(MeasurementType.BOTTOM_LENGTH.dbValue, ignoreCase = true)
        }?.valueCm?.let(::formatCmValue) ?: ""

        val matchedCategory = _uiState.value.categories.firstOrNull { it.categoryId == product.categoryId }
        val matchedCondition = SellerConditionOption.fromCode(product.conditionCode)
        val matchedDistrict = DistrictOption.fromCode(product.districtCode) ?: DistrictOption.LOWOKWARU
        val matchedSize = SellerFactorySizeOption.fromLabel(product.sizeLabel)

        val initialPhotoSlots = SellerListingFormState.defaultPhotoSlots().toMutableMap()
        photos.forEach { photo ->
            val role = PhotoRole.fromDb(photo.photoRole)
            initialPhotoSlots[role] = PhotoSlotState(
                role = role,
                localUri = repository.resolvePhotoUrl(photo.objectPath),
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
            current.copy(formState = current.formState.copy(title = title, formError = null))
        }
    }

    fun selectCategory(category: CategoryDto) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(selectedCategory = category, formError = null))
        }
    }

    fun updatePrice(price: String) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(priceInput = price, formError = null))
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
    // FORM LANGKAH 3: 4 SUDUT FOTO WAJIB + SUPABASE STORAGE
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

    fun uploadPhotoSlot(role: PhotoRole, localUri: String, bytes: ByteArray) {
        pendingPhotoBytes[role] = bytes
        val listingId = _uiState.value.formState.listingId.ifBlank { UUID.randomUUID().toString() }
        _uiState.update { current ->
            val updatedSlots = current.formState.photoSlots.toMutableMap()
            val existing = updatedSlots[role] ?: PhotoSlotState(role = role)
            updatedSlots[role] = existing.copy(
                localUri = localUri,
                uploadStatus = UploadSlotStatus.Uploading,
                errorMessage = null,
            )
            current.copy(
                formState = current.formState.copy(
                    listingId = listingId,
                    photoSlots = updatedSlots,
                ),
            )
        }
        viewModelScope.launch {
            repository.uploadListingPhoto(listingId, role, bytes)
                .onSuccess { remotePath ->
                    updatePhotoSlotStatus(
                        role = role,
                        status = UploadSlotStatus.Uploaded,
                        remotePath = remotePath,
                        errorMessage = null,
                    )
                }
                .onFailure { err ->
                    updatePhotoSlotStatus(
                        role = role,
                        status = UploadSlotStatus.Failed,
                        errorMessage = err.message ?: "Gagal mengunggah foto. Tekan Coba Lagi.",
                    )
                }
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
        val cachedBytes = pendingPhotoBytes[role]
        val slot = _uiState.value.formState.photoSlots[role]
        if (cachedBytes != null && !slot?.localUri.isNullOrBlank()) {
            uploadPhotoSlot(role, slot!!.localUri!!, cachedBytes)
            return
        }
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

    fun getCachedPhotoBytes(role: PhotoRole): ByteArray? = pendingPhotoBytes[role]

    fun clearPhotoSlot(role: PhotoRole) {
        pendingPhotoBytes.remove(role)
        _uiState.update { current ->
            val updatedSlots = current.formState.photoSlots.toMutableMap()
            updatedSlots[role] = PhotoSlotState(role = role)
            current.copy(formState = current.formState.copy(photoSlots = updatedSlots))
        }
    }

    // ==========================================
    // FORM LANGKAH 4: SIMPAN DRAF & TERBITKAN KE SUPABASE
    // ==========================================

    fun toggleContentRules(agreed: Boolean) {
        _uiState.update { current ->
            current.copy(formState = current.formState.copy(contentRulesAgreed = agreed))
        }
    }

    fun saveDraft(onComplete: () -> Unit = {}) {
        val currentForm = _uiState.value.formState
        if (currentForm.title.isBlank() || (currentForm.priceIdr ?: 0) <= 0 || currentForm.selectedCategory == null) {
            _uiState.update {
                it.copy(
                    formState = it.formState.copy(
                        formError = "Lengkapi judul, kategori, dan harga sebelum menyimpan draf.",
                    ),
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(formState = it.formState.copy(isSavingDraft = true, formError = null)) }
            repository.upsertListing(currentForm, publish = false)
                .onSuccess { saved ->
                    applySavedListingToState(saved, currentForm, SellerTabFilter.DRAF, "Draf berhasil disimpan.")
                    onComplete()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            formState = it.formState.copy(
                                isSavingDraft = false,
                                formError = err.message ?: "Gagal menyimpan draf ke server.",
                            ),
                        )
                    }
                }
        }
    }

    fun publishCurrentListing(onSuccess: () -> Unit = {}): Boolean {
        val currentForm = _uiState.value.formState
        if (currentForm.title.isBlank() || (currentForm.priceIdr ?: 0) <= 0) {
            _uiState.update {
                it.copy(
                    formState = it.formState.copy(
                        formError = "Lengkapi judul dan harga pakaian terlebih dahulu.",
                    ),
                )
            }
            return false
        }
        if (currentForm.selectedCategory == null) {
            val fallbackCategory = _uiState.value.categories.firstOrNull()
            if (fallbackCategory == null) {
                _uiState.update {
                    it.copy(
                        formState = it.formState.copy(
                            formError = "Kategori pakaian belum dipilih.",
                        ),
                    )
                }
                return false
            }
            _uiState.update { it.copy(formState = it.formState.copy(selectedCategory = fallbackCategory)) }
        }

        val formToSubmit = _uiState.value.formState
        viewModelScope.launch {
            _uiState.update { it.copy(formState = it.formState.copy(isPublishing = true, formError = null)) }
            repository.upsertListing(formToSubmit, publish = true)
                .onSuccess { saved ->
                    pendingPhotoBytes.clear()
                    val publishMsg = if (saved.moderationStatus.equals("approved", ignoreCase = true)) {
                        "Listing sudah tayang di katalog."
                    } else {
                        "Listing berhasil diterbitkan dan menunggu tinjauan."
                    }
                    applySavedListingToState(
                        saved = saved,
                        submittedForm = formToSubmit,
                        targetTab = SellerTabFilter.TERSEDIA,
                        message = publishMsg,
                    )
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            formState = it.formState.copy(
                                isPublishing = false,
                                formError = err.message ?: "Gagal menerbitkan listing ke Supabase.",
                            ),
                            errorMessage = err.message ?: "Gagal menerbitkan listing ke Supabase.",
                        )
                    }
                }
        }
        return true
    }

    private fun applySavedListingToState(
        saved: ProductDto,
        submittedForm: SellerListingFormState,
        targetTab: SellerTabFilter,
        message: String,
    ) {
        val frontPhoto = submittedForm.photoSlots[PhotoRole.FRONT]?.remoteObjectPath
            ?.let(repository::resolvePhotoUrl)
            ?: submittedForm.photoSlots[PhotoRole.FRONT]?.localUri

        _uiState.update { current ->
            val updatedListings = listOf(saved) + current.listings.filterNot { it.listingId == saved.listingId }
            val updatedPhotosMap = if (!frontPhoto.isNullOrBlank()) {
                current.listingPhotosMap + (saved.listingId to frontPhoto)
            } else {
                current.listingPhotosMap
            }
            val updatedChestMap = submittedForm.chestWidthCm.toDoubleOrNull()?.takeIf { it > 0.0 }?.let {
                current.listingChestWidthMap + (saved.listingId to it)
            } ?: current.listingChestWidthMap
            val updatedCountMap = if (submittedForm.uploadedPhotoCount > 0) {
                current.listingPhotoCountMap + (saved.listingId to submittedForm.uploadedPhotoCount)
            } else {
                current.listingPhotoCountMap
            }
            current.copy(
                listings = updatedListings,
                listingPhotosMap = updatedPhotosMap,
                listingChestWidthMap = updatedChestMap,
                listingPhotoCountMap = updatedCountMap,
                selectedTab = targetTab,
                headerInfo = current.headerInfo.copy(listingCount = updatedListings.size),
                formState = SellerListingFormState(listingId = UUID.randomUUID().toString()),
                currentStep = 1,
                actionMessage = message,
                errorMessage = null,
            )
        }
    }

    // ==========================================
    // TAWARAN MASUK (ATOMIC RPC) & PESANAN COD
    // ==========================================

    fun acceptOffer(offerId: String, onAccepted: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null, actionMessage = null) }
            repository.acceptOfferAndLockListing(offerId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            actionMessage = "Tawaran diterima! Listing otomatis dikunci menjadi Dipesan dan jadwal COD aktif.",
                        )
                    }
                    loadSellerData()
                    onAccepted()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Gagal menerima tawaran.",
                        )
                    }
                }
        }
    }

    fun rejectOffer(offerId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null, actionMessage = null) }
            repository.rejectOffer(offerId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            actionMessage = "Tawaran ditolak.",
                        )
                    }
                    loadOrdersAndOffers()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Gagal menolak tawaran.",
                        )
                    }
                }
        }
    }

    fun counterOffer(
        offer: SellerOfferItem,
        newAmountIdr: Int,
        newMeetingAt: String,
        newMeetingPlace: String,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null, actionMessage = null) }
            repository.counterOffer(offer, newAmountIdr, newMeetingAt, newMeetingPlace)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            actionMessage = "Tawaran balik berhasil dikirim ke ${offer.buyerName}.",
                        )
                    }
                    loadOrdersAndOffers()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Gagal mengirim tawaran balik.",
                        )
                    }
                }
        }
    }

    fun completeCodOrder(agreementId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, errorMessage = null, actionMessage = null) }
            repository.completeCodOrder(agreementId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            actionMessage = "Pesanan COD ditandai selesai dan produk berubah menjadi Terjual.",
                        )
                    }
                    loadSellerData()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            errorMessage = err.message ?: "Gagal menyelesaikan pesanan COD.",
                        )
                    }
                }
        }
    }

    private fun formatCmValue(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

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
