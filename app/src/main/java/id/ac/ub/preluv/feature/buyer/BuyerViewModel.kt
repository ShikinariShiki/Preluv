package id.ac.ub.preluv.feature.buyer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.PendingAuthAction
import id.ac.ub.preluv.navigation.PreLuvRoutes
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

sealed interface BuyerNavigationEvent {
    data class NavigateTo(val route: String) : BuyerNavigationEvent
    data object RequireAuthGateway : BuyerNavigationEvent
}

class BuyerViewModel(
    private val repository: BuyerRepository,
    private val sessionProvider: AuthSessionProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BuyerUiState())
    val uiState: StateFlow<BuyerUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BuyerNavigationEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<BuyerNavigationEvent> = _events.asSharedFlow()

    private var lastObservedUserId: String? = null
    private var hasObservedSession = false

    init {
        viewModelScope.launch {
            sessionProvider.sessionState.collect { session ->
                val accountChanged = hasObservedSession && lastObservedUserId != session.userId
                hasObservedSession = true
                lastObservedUserId = session.userId

                _uiState.update { current ->
                    // Default catalog filter stays on All Areas (null) so cross-district listings are visible immediately.
                    val nextFilter = if (accountChanged) BuyerFilterState() else current.filterState
                    current.copy(
                        isAuthenticated = session.isAuthenticated,
                        currentUserId = session.userId,
                        currentDisplayName = session.displayName?.takeIf { it.isNotBlank() } ?: "Tamu",
                        currentDistrictCode = session.homeDistrictCode,
                        filterState = nextFilter,
                        filteredCatalogItems = applyCatalogFilters(current.allCatalogItems, nextFilter),
                        favorites = if (accountChanged) emptyList() else current.favorites,
                        chatThreads = if (accountChanged) emptyList() else current.chatThreads,
                        activeChat = if (accountChanged) null else current.activeChat,
                        agreements = if (accountChanged) emptyList() else current.agreements,
                        selectedCod = if (accountChanged) null else current.selectedCod,
                        selectedDetail = if (accountChanged) null else current.selectedDetail,
                        overlay = if (accountChanged) BuyerOverlayState.None else current.overlay,
                        feedbackMessage = if (accountChanged) null else current.feedbackMessage,
                        errorMessage = if (accountChanged) null else current.errorMessage,
                    )
                }
                refreshAll()
            }
        }
    }

    fun resetUserSessionState() {
        val resetFilter = BuyerFilterState()
        _uiState.update { current ->
            current.copy(
                filterState = resetFilter,
                filteredCatalogItems = applyCatalogFilters(current.allCatalogItems, resetFilter),
                favorites = emptyList(),
                chatThreads = emptyList(),
                activeChat = null,
                agreements = emptyList(),
                selectedCod = null,
                selectedDetail = null,
                overlay = BuyerOverlayState.None,
                feedbackMessage = null,
                errorMessage = null,
            )
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.loadBuyerSnapshot()
                .onSuccess { snapshot ->
                    _uiState.update { current ->
                        val refreshedDetail = current.selectedDetail?.let { detail ->
                            val updatedItem = snapshot.catalogItems.firstOrNull { it.listingId == detail.listingId }
                            if (updatedItem != null) {
                                detail.copy(isFavorited = updatedItem.isFavorited)
                            } else {
                                detail.copy(
                                    isFavorited = snapshot.favorites.any { it.listingId == detail.listingId },
                                )
                            }
                        }
                        current.copy(
                            isLoading = false,
                            sourceMode = snapshot.sourceMode,
                            categories = snapshot.categories,
                            allCatalogItems = snapshot.catalogItems,
                            filteredCatalogItems = applyCatalogFilters(
                                snapshot.catalogItems,
                                current.filterState,
                            ),
                            favorites = snapshot.favorites,
                            chatThreads = snapshot.threads,
                            agreements = snapshot.agreements,
                            swapCandidates = snapshot.swapCandidates,
                            selectedSwapCandidateId = current.selectedSwapCandidateId
                                ?: snapshot.swapCandidates.firstOrNull()?.listingId,
                            selectedDetail = refreshedDetail,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat katalog pakaian.",
                        )
                    }
                }
        }
    }

    fun updateSearchQuery(query: String) {
        updateFilterState { it.copy(query = query) }
    }

    fun selectCategoryChip(categoryId: String?) {
        updateFilterState { it.copy(categoryId = categoryId) }
    }

    fun resetFilters() {
        val reset = BuyerFilterState()
        _uiState.update { current ->
            current.copy(
                filterState = reset,
                filteredCatalogItems = applyCatalogFilters(current.allCatalogItems, reset),
                overlay = BuyerOverlayState.None,
            )
        }
    }

    private fun updateFilterState(transform: (BuyerFilterState) -> BuyerFilterState) {
        _uiState.update { current ->
            val updated = transform(current.filterState)
            current.copy(
                filterState = updated,
                filteredCatalogItems = applyCatalogFilters(current.allCatalogItems, updated),
            )
        }
    }

    fun openTourGuide(step: Int = 1) {
        _uiState.update {
            it.copy(overlay = BuyerOverlayState.TourGuide(step = step.coerceIn(1, 3)))
        }
    }

    fun setTourStep(step: Int) {
        _uiState.update {
            it.copy(overlay = BuyerOverlayState.TourGuide(step = step.coerceIn(1, 3)))
        }
    }

    fun openFilterSheet() {
        val current = _uiState.value.filterState
        _uiState.update {
            it.copy(
                overlay = BuyerOverlayState.FilterSheet(
                    draft = current,
                    minPriceInput = current.minPriceIdr?.toString().orEmpty(),
                    maxPriceInput = current.maxPriceIdr?.toString().orEmpty(),
                    priceError = null,
                ),
            )
        }
    }

    fun updateFilterDraft(
        categoryId: String? = null,
        clearCategory: Boolean = false,
        sizeFilterCode: String? = null,
        clearSize: Boolean = false,
        districtCode: String? = null,
        clearDistrict: Boolean = false,
        sortBy: CatalogSortOption? = null,
        minPriceInput: String? = null,
        maxPriceInput: String? = null,
    ) {
        _uiState.update { state ->
            val sheet = state.overlay as? BuyerOverlayState.FilterSheet ?: return@update state
            val nextDraft = sheet.draft.copy(
                categoryId = if (clearCategory) null else (categoryId ?: sheet.draft.categoryId),
                sizeFilterCode = if (clearSize) null else (sizeFilterCode ?: sheet.draft.sizeFilterCode),
                districtCode = if (clearDistrict) null else (districtCode ?: sheet.draft.districtCode),
                sortBy = sortBy ?: sheet.draft.sortBy,
            )
            state.copy(
                overlay = sheet.copy(
                    draft = nextDraft,
                    minPriceInput = minPriceInput ?: sheet.minPriceInput,
                    maxPriceInput = maxPriceInput ?: sheet.maxPriceInput,
                    priceError = null,
                ),
            )
        }
    }

    fun applyFilterSheet() {
        val sheet = _uiState.value.overlay as? BuyerOverlayState.FilterSheet ?: return
        val minText = sheet.minPriceInput.trim()
        val maxText = sheet.maxPriceInput.trim()

        val parsedMin = if (minText.isEmpty()) null else minText.toIntOrNull()
        val parsedMax = if (maxText.isEmpty()) null else maxText.toIntOrNull()

        val validationError = when {
            minText.isNotEmpty() && (parsedMin == null || parsedMin < 0) ->
                "Harga minimum harus berupa angka rupiah yang valid."
            maxText.isNotEmpty() && (parsedMax == null || parsedMax < 0) ->
                "Harga maksimum harus berupa angka rupiah yang valid."
            parsedMin != null && parsedMax != null && parsedMin > parsedMax ->
                "Harga minimum tidak boleh lebih besar dari harga maksimum."
            else -> null
        }

        if (validationError != null) {
            _uiState.update {
                it.copy(overlay = sheet.copy(priceError = validationError))
            }
            return
        }

        val applied = sheet.draft.copy(
            minPriceIdr = parsedMin,
            maxPriceIdr = parsedMax,
        )
        _uiState.update { current ->
            current.copy(
                filterState = applied,
                filteredCatalogItems = applyCatalogFilters(current.allCatalogItems, applied),
                overlay = BuyerOverlayState.None,
            )
        }
    }

    fun loadItemDetail(listingId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.loadItemDetail(listingId)
                .onSuccess { detail ->
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            selectedDetail = detail,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat detail pakaian.",
                        )
                    }
                }
        }
    }

    fun onToggleFavorite(listingId: String) {
        if (!ensureAuthenticated(PreLuvRoutes.buyerDetail(listingId), listingId)) return

        viewModelScope.launch {
            val availabilityOk = verifyListingStillAvailableForAction(listingId)
            if (!availabilityOk) return@launch

            repository.toggleFavorite(listingId)
                .onSuccess { nowFavorited ->
                    _uiState.update { current ->
                        val updatedCatalog = current.allCatalogItems.map { item ->
                            if (item.listingId == listingId) item.copy(isFavorited = nowFavorited) else item
                        }
                        val updatedDetail = current.selectedDetail?.let { detail ->
                            if (detail.listingId == listingId) detail.copy(isFavorited = nowFavorited) else detail
                        }
                        current.copy(
                            allCatalogItems = updatedCatalog,
                            filteredCatalogItems = applyCatalogFilters(updatedCatalog, current.filterState),
                            selectedDetail = updatedDetail,
                            feedbackMessage = if (nowFavorited) {
                                "Disimpan ke Favorit."
                            } else {
                                "Dihapus dari Favorit."
                            },
                        )
                    }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorMessage = err.message ?: "Gagal memperbarui Favorit.")
                    }
                }
        }
    }

    fun removeFavorite(favoriteId: String, listingId: String) {
        if (!ensureAuthenticated(PreLuvRoutes.BUYER_FAVORITES, listingId)) return
        viewModelScope.launch {
            val isCurrentlyFavorited = _uiState.value.favorites.any { it.favoriteId == favoriteId }
            if (!isCurrentlyFavorited) return@launch
            repository.toggleFavorite(listingId)
                .onSuccess {
                    _uiState.update { current ->
                        current.copy(
                            favorites = current.favorites.filterNot { it.favoriteId == favoriteId },
                            feedbackMessage = "Dihapus dari Favorit.",
                        )
                    }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(errorMessage = err.message ?: "Gagal menghapus favorit.")
                    }
                }
        }
    }

    fun openChatFromDetail(listingId: String) {
        if (!ensureAuthenticated(PreLuvRoutes.buyerDetail(listingId), listingId)) return

        viewModelScope.launch {
            val available = verifyListingStillAvailableForAction(listingId)
            if (!available) return@launch

            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.openOrCreateConversation(listingId)
                .onSuccess { thread ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            activeChat = thread,
                        )
                    }
                    _events.tryEmit(BuyerNavigationEvent.NavigateTo(PreLuvRoutes.buyerChat(thread.conversation.conversationId)))
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal membuka ruang chat.",
                        )
                    }
                }
        }
    }

    fun loadConversation(conversationId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.loadConversation(conversationId)
                .onSuccess { thread ->
                    _uiState.update { current ->
                        val failedLocalMessages = current.activeChat
                            ?.takeIf { it.conversation.conversationId == conversationId }
                            ?.messages
                            ?.filter { it.sendStatus == MessageSendStatus.FAILED }
                            .orEmpty()
                        current.copy(
                            isLoading = false,
                            activeChat = thread.copy(
                                messages = mergeServerAndFailedMessages(
                                    serverMessages = thread.messages,
                                    failedMessages = failedLocalMessages,
                                ),
                            ),
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat percakapan.",
                        )
                    }
                }
        }
    }

    fun updateChatInput(text: String) {
        _uiState.update { it.copy(chatInputText = text) }
    }

    fun setSimulateNextMessageFailure(enabled: Boolean) {
        _uiState.update { it.copy(simulateNextMessageFailure = enabled) }
    }

    fun sendChatMessage() {
        val thread = _uiState.value.activeChat ?: return
        val body = _uiState.value.chatInputText.trim()
        if (body.isEmpty()) return
        val senderId = _uiState.value.currentUserId ?: run {
            ensureAuthenticated(PreLuvRoutes.buyerChat(thread.conversation.conversationId), thread.listingId)
            return
        }

        val clientRequestId = UUID.randomUUID().toString()
        val localId = "local-$clientRequestId"
        val pending = ChatMessage(
            localId = localId,
            messageId = null,
            conversationId = thread.conversation.conversationId,
            senderId = senderId,
            clientRequestId = clientRequestId,
            body = body,
            sentAt = Instant.now().toString(),
            sendStatus = MessageSendStatus.SENDING,
        )

        _uiState.update { current ->
            val currentThread = current.activeChat ?: return@update current
            current.copy(
                chatInputText = "",
                activeChat = currentThread.copy(messages = currentThread.messages + pending),
            )
        }

        dispatchChatMessage(
            conversationId = thread.conversation.conversationId,
            localId = localId,
            body = body,
            clientRequestId = clientRequestId,
        )
    }

    fun retryFailedMessage(localId: String) {
        val thread = _uiState.value.activeChat ?: return
        val failed = thread.messages.firstOrNull {
            it.localId == localId && it.sendStatus == MessageSendStatus.FAILED
        } ?: return

        _uiState.update { current ->
            val currentThread = current.activeChat ?: return@update current
            current.copy(
                activeChat = currentThread.copy(
                    messages = currentThread.messages.map { msg ->
                        if (msg.localId == localId) {
                            msg.copy(sendStatus = MessageSendStatus.SENDING, failureReason = null)
                        } else {
                            msg
                        }
                    },
                ),
            )
        }

        dispatchChatMessage(
            conversationId = thread.conversation.conversationId,
            localId = localId,
            body = failed.body,
            clientRequestId = failed.clientRequestId,
        )
    }

    private fun dispatchChatMessage(
        conversationId: String,
        localId: String,
        body: String,
        clientRequestId: String,
    ) {
        viewModelScope.launch {
            if (_uiState.value.simulateNextMessageFailure) {
                _uiState.update { current ->
                    val currentThread = current.activeChat ?: return@update current
                    current.copy(
                        simulateNextMessageFailure = false,
                        activeChat = currentThread.copy(
                            messages = currentThread.messages.map { msg ->
                                if (msg.localId == localId) {
                                    msg.copy(
                                        sendStatus = MessageSendStatus.FAILED,
                                        failureReason = "Koneksi terputus saat mengirim pesan.",
                                    )
                                } else {
                                    msg
                                }
                            },
                        ),
                    )
                }
                return@launch
            }

            repository.sendMessage(
                conversationId = conversationId,
                body = body,
                clientRequestId = clientRequestId,
            ).onSuccess { saved ->
                _uiState.update { current ->
                    val currentThread = current.activeChat ?: return@update current
                    current.copy(
                        activeChat = currentThread.copy(
                            messages = currentThread.messages.map { msg ->
                                if (msg.localId == localId || msg.clientRequestId == saved.clientRequestId) {
                                    ChatMessage.fromDto(saved)
                                } else {
                                    msg
                                }
                            },
                        ),
                    )
                }
                val activeThread = _uiState.value.activeChat
                val isDemoOrOffline = _uiState.value.sourceMode == BuyerDataSourceMode.SAMPLE_OFFLINE ||
                    conversationId.startsWith("conv-")
                if (isDemoOrOffline && activeThread != null && activeThread.conversation.conversationId == conversationId) {
                    triggerDemoSellerReply(
                        conversationId = conversationId,
                        userText = body,
                        product = activeThread.product,
                        sellerId = activeThread.conversation.sellerId,
                    )
                }
            }.onFailure { err ->
                _uiState.update { current ->
                    val currentThread = current.activeChat ?: return@update current
                    current.copy(
                        activeChat = currentThread.copy(
                            messages = currentThread.messages.map { msg ->
                                if (msg.localId == localId) {
                                    msg.copy(
                                        sendStatus = MessageSendStatus.FAILED,
                                        failureReason = err.message ?: "Gagal mengirim pesan.",
                                    )
                                } else {
                                    msg
                                }
                            },
                        ),
                    )
                }
            }
        }
    }

    private suspend fun triggerDemoSellerReply(
        conversationId: String,
        userText: String,
        product: ProductDto,
        sellerId: String,
    ) {
        _uiState.update { it.copy(isSellerTyping = true) }
        delay(1600L)

        val replyBody = buildContextAwareSellerReply(userText, product)
        val savedReply = repository.appendDemoSellerReply(
            conversationId = conversationId,
            sellerId = sellerId,
            body = replyBody,
        ).getOrNull()

        val replyMessage = if (savedReply != null) {
            ChatMessage.fromDto(savedReply)
        } else {
            ChatMessage(
                localId = "demo-reply-${UUID.randomUUID()}",
                messageId = null,
                conversationId = conversationId,
                senderId = sellerId,
                clientRequestId = "demo-reply-${UUID.randomUUID()}",
                body = replyBody,
                sentAt = Instant.now().toString(),
                sendStatus = MessageSendStatus.SENT,
            )
        }

        _uiState.update { current ->
            val currentThread = current.activeChat
            val updatedActive = if (currentThread != null && currentThread.conversation.conversationId == conversationId) {
                currentThread.copy(messages = currentThread.messages + replyMessage)
            } else {
                currentThread
            }
            val updatedThreads = current.chatThreads.map { summary ->
                if (summary.conversationId == conversationId) {
                    summary.copy(lastMessageBody = replyBody)
                } else {
                    summary
                }
            }
            current.copy(
                isSellerTyping = false,
                activeChat = updatedActive,
                chatThreads = updatedThreads,
            )
        }
    }

    private fun buildContextAwareSellerReply(
        userText: String,
        product: ProductDto,
    ): String {
        val text = userText.lowercase()
        val priceFormatted = formatRupiah(product.priceIdr)
        return when {
            listOf("halo", "hai", "permisi", "pagi", "siang", "sore", "malam", "ready", "masih", "ada").any { it in text } ->
                "Halo kak! ${product.title} masih ready ya, kondisi ${product.conditionCode.lowercase()}. Mau tanya detail ukuran atau langsung atur COD?"
            listOf("ukuran", "ld", "cm", "size", "panjang", "muat", "fit").any { it in text } ->
                "Untuk size labelnya ${product.sizeLabel} kak. Detail ukuran sentimeternya sudah tercantum di halaman produk, kalau butuh difotokan ulang pakai meteran kabari saja ya."
            listOf("nego", "harga", "kurang", "bisa", "pas", "tawar", "diskon").any { it in text } ->
                "Harga pasnya $priceFormatted kak, tapi kalau ambil lewat COD di sekitar kampus UB boleh nego tipis kok. Langsung ajukan tawaran lewat tombol Tawar ya!"
            listOf("cacat", "kondisi", "noda", "minus", "sobek", "luntur").any { it in text } ->
                if (!product.defectDescription.isNullOrBlank()) {
                    "Kondisinya ${product.conditionCode.lowercase()} kak, minusnya cuma: ${product.defectDescription} Selain itu aman dan siap pakai."
                } else {
                    "Kondisinya ${product.conditionCode.lowercase()} tanpa noda atau sobek kak, selalu dicuci bersih dan disimpan rapi."
                }
            listOf("cod", "ketemuan", "ub", "suhat", "veteran", "perpus", "klojen", "lowokwaru").any { it in text } ->
                "Bisa banget kak! Aku biasa COD di Gerbang Veteran UB, Perpus Pusat UB, atau area Suhat jam 13.00-17.00 WIB. Mau ketemuan hari apa?"
            else ->
                "Siap kak, terima kasih sudah chat! ${product.title} tersedia untuk COD area Malang. Kabari saja kalau mau tanya ukuran atau langsung ajukan tawaran ya."
        }
    }

    fun openOfferSheetForDetail(detail: ItemDetail) {
        if (!ensureAuthenticated(PreLuvRoutes.buyerDetail(detail.listingId), detail.listingId)) return
        if (detail.isOwnedByViewer) {
            _uiState.update {
                it.copy(errorMessage = "Pemilik listing tidak dapat mengajukan tawaran pada pakaian sendiri.")
            }
            return
        }
        if (detail.availabilityStatus != AvailabilityStatus.AVAILABLE) {
            _uiState.update {
                it.copy(errorMessage = "Tawaran ditolak karena pakaian berstatus ${detail.availabilityStatus.labelId}.")
            }
            return
        }

        val suggestedOffer = (detail.product.priceIdr * 0.9).toInt().coerceAtLeast(1000)
        _uiState.update {
            it.copy(
                overlay = BuyerOverlayState.OfferSheet(
                    listingId = detail.listingId,
                    conversationId = detail.existingConversationId,
                    productTitle = detail.product.title,
                    listingPriceIdr = detail.product.priceIdr,
                    coverPhotoPath = detail.photos.firstOrNull { p -> p.isCover }?.objectPath
                        ?: detail.photos.firstOrNull()?.objectPath,
                    amountInput = suggestedOffer.toString(),
                    meetingPlaceInput = "Gerbang Veteran UB",
                    meetingTimePreset = "Besok, 15.00 WIB",
                ),
            )
        }
    }

    fun openOfferSheetFromChat(supersedesOfferId: String? = null) {
        val thread = _uiState.value.activeChat ?: return
        if (!ensureAuthenticated(PreLuvRoutes.buyerChat(thread.conversation.conversationId), thread.listingId)) {
            return
        }
        if (thread.availabilityStatus != AvailabilityStatus.AVAILABLE) {
            _uiState.update {
                it.copy(errorMessage = "Tawaran ditolak karena pakaian berstatus ${thread.availabilityStatus.labelId}.")
            }
            return
        }

        val activePendingOfferId = supersedesOfferId ?: thread.offers
            .lastOrNull { it.status == OfferStatus.PENDING }
            ?.offerId

        _uiState.update {
            it.copy(
                overlay = BuyerOverlayState.OfferSheet(
                    listingId = thread.listingId,
                    conversationId = thread.conversation.conversationId,
                    productTitle = thread.product.title,
                    listingPriceIdr = thread.product.priceIdr,
                    coverPhotoPath = thread.coverPhoto?.objectPath,
                    amountInput = thread.product.priceIdr.toString(),
                    meetingPlaceInput = "Perpustakaan Pusat UB",
                    meetingTimePreset = "Besok, 15.00 WIB",
                    supersedesOfferId = activePendingOfferId,
                ),
            )
        }
    }

    fun updateOfferSheet(
        amountInput: String? = null,
        meetingPlaceInput: String? = null,
        meetingTimePreset: String? = null,
    ) {
        _uiState.update { state ->
            val sheet = state.overlay as? BuyerOverlayState.OfferSheet ?: return@update state
            state.copy(
                overlay = sheet.copy(
                    amountInput = amountInput ?: sheet.amountInput,
                    meetingPlaceInput = meetingPlaceInput ?: sheet.meetingPlaceInput,
                    meetingTimePreset = meetingTimePreset ?: sheet.meetingTimePreset,
                    validationError = null,
                ),
            )
        }
    }

    fun submitOfferSheet() {
        val sheet = _uiState.value.overlay as? BuyerOverlayState.OfferSheet ?: return
        val amount = sheet.amountInput.trim().toIntOrNull()
        val place = sheet.meetingPlaceInput.trim()

        val error = when {
            amount == null || amount <= 0 -> "Masukkan nominal tawaran rupiah yang valid."
            place.isEmpty() -> "Pilih atau isi titik temu COD di Malang."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(overlay = sheet.copy(validationError = error)) }
            return
        }

        val meetingAtIso = presetToIsoTimestamp(sheet.meetingTimePreset)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val convId = sheet.conversationId ?: run {
                val created = repository.openOrCreateConversation(sheet.listingId)
                if (created.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overlay = sheet.copy(
                                validationError = created.exceptionOrNull()?.message
                                    ?: "Gagal menyiapkan ruang chat tawaran.",
                            ),
                        )
                    }
                    return@launch
                }
                created.getOrThrow().conversation.conversationId
            }

            repository.submitOffer(
                conversationId = convId,
                listingId = sheet.listingId,
                amountIdr = amount!!,
                meetingAt = meetingAtIso,
                meetingPlace = place,
                supersedesOfferId = sheet.supersedesOfferId,
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = BuyerOverlayState.None,
                        feedbackMessage = "Tawaran ${formatRupiah(amount)} dikirim ke penjual.",
                    )
                }
                loadConversation(convId)
                refreshAll()
                val isDemoOrOffline = _uiState.value.sourceMode == BuyerDataSourceMode.SAMPLE_OFFLINE ||
                    convId.startsWith("conv-")
                val activeThread = _uiState.value.activeChat
                if (isDemoOrOffline) {
                    val product = activeThread?.product
                    val sellerId = activeThread?.conversation?.sellerId ?: "user-rizqi"
                    if (product != null) {
                        viewModelScope.launch {
                            triggerDemoSellerReply(
                                conversationId = convId,
                                userText = "tawaran nego harga ${formatRupiah(amount)} cod di $place",
                                product = product,
                                sellerId = sellerId,
                            )
                        }
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = sheet.copy(
                            validationError = err.message ?: "Gagal mengirim tawaran COD.",
                        ),
                    )
                }
            }
        }
    }

    fun cancelOffer(offerId: String) {
        val convId = _uiState.value.activeChat?.conversation?.conversationId
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.cancelOffer(offerId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "Tawaran dibatalkan.",
                        )
                    }
                    if (convId != null) loadConversation(convId)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal membatalkan tawaran.",
                        )
                    }
                }
        }
    }

    fun loadCodSummary(agreementId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.loadCodSummary(agreementId)
                .onSuccess { summary ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedCod = summary,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat ringkasan COD.",
                        )
                    }
                }
        }
    }

    fun confirmCodCompleted(agreementId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.confirmCodCompleted(agreementId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedCod = updated,
                            feedbackMessage = "Transaksi COD dikonfirmasi selesai. Status pakaian kini Terjual.",
                        )
                    }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal mengonfirmasi COD selesai.",
                        )
                    }
                }
        }
    }

    fun openCancelCodDialog(agreementId: String, listingTitle: String) {
        _uiState.update {
            it.copy(
                overlay = BuyerOverlayState.CancelCodDialog(
                    agreementId = agreementId,
                    listingTitle = listingTitle,
                ),
            )
        }
    }

    fun updateCancelCodReason(reason: String) {
        _uiState.update { state ->
            val dialog = state.overlay as? BuyerOverlayState.CancelCodDialog ?: return@update state
            state.copy(overlay = dialog.copy(reasonInput = reason, validationError = null))
        }
    }

    fun confirmCancelCodDialog() {
        val dialog = _uiState.value.overlay as? BuyerOverlayState.CancelCodDialog ?: return
        if (dialog.reasonInput.trim().isEmpty()) {
            _uiState.update {
                it.copy(
                    overlay = dialog.copy(validationError = "Alasan pembatalan wajib diisi."),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.cancelCodAgreement(dialog.agreementId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedCod = updated,
                            overlay = BuyerOverlayState.None,
                            feedbackMessage = "Kesepakatan COD dibatalkan. Pakaian kembali berstatus Tersedia.",
                        )
                    }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overlay = dialog.copy(
                                validationError = err.message ?: "Gagal membatalkan kesepakatan COD.",
                            ),
                        )
                    }
                }
        }
    }

    fun openPaymentSimulationSheet(
        listingId: String,
        productTitle: String,
        amountIdr: Int,
        coverPhotoPath: String?,
    ) {
        _uiState.update {
            it.copy(
                overlay = BuyerOverlayState.PaymentSimulationSheet(
                    listingId = listingId,
                    productTitle = productTitle,
                    amountIdr = amountIdr,
                    coverPhotoPath = coverPhotoPath,
                ),
            )
        }
    }

    fun updatePaymentSimulation(
        method: SimulationPaymentMethod? = null,
        simStatus: SimulationPaymentStatus? = null,
    ) {
        _uiState.update { state ->
            val sheet = state.overlay as? BuyerOverlayState.PaymentSimulationSheet ?: return@update state
            state.copy(
                overlay = sheet.copy(
                    method = method ?: sheet.method,
                    simStatus = simStatus ?: sheet.simStatus,
                ),
            )
        }
    }

    fun openReportListingSheet(listingId: String, productTitle: String) {
        if (!ensureAuthenticated(PreLuvRoutes.buyerDetail(listingId), listingId)) return
        _uiState.update {
            it.copy(
                overlay = BuyerOverlayState.ReportListingSheet(
                    listingId = listingId,
                    productTitle = productTitle,
                ),
            )
        }
    }

    fun updateReportSheet(
        selectedReason: String? = null,
        notesInput: String? = null,
    ) {
        _uiState.update { state ->
            val sheet = state.overlay as? BuyerOverlayState.ReportListingSheet ?: return@update state
            state.copy(
                overlay = sheet.copy(
                    selectedReason = selectedReason ?: sheet.selectedReason,
                    notesInput = notesInput ?: sheet.notesInput,
                    validationError = null,
                ),
            )
        }
    }

    fun submitReportListing() {
        val sheet = _uiState.value.overlay as? BuyerOverlayState.ReportListingSheet ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.submitListingReport(
                listingId = sheet.listingId,
                reasonCode = sheet.selectedReason,
                notes = sheet.notesInput,
            ).onSuccess { report ->
                val ticket = report.reportId.takeLast(6).uppercase()
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = BuyerOverlayState.None,
                        lastReportTicketCode = ticket,
                        feedbackMessage = "Laporan diterima dengan tiket #$ticket.",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = sheet.copy(
                            validationError = err.message ?: "Gagal mengirim laporan listing.",
                        ),
                    )
                }
            }
        }
    }

    fun selectSwapCandidate(listingId: String) {
        _uiState.update { it.copy(selectedSwapCandidateId = listingId) }
    }

    fun sendSwapProposalToChat(targetListingId: String) {
        if (!ensureAuthenticated(PreLuvRoutes.buyerDetail(targetListingId), targetListingId)) return
        val candidate = _uiState.value.swapCandidates.firstOrNull {
            it.listingId == _uiState.value.selectedSwapCandidateId
        } ?: _uiState.value.swapCandidates.firstOrNull()

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val threadResult = repository.openOrCreateConversation(targetListingId)
            threadResult.onSuccess { thread ->
                val diff = thread.product.priceIdr - (candidate?.priceIdr ?: 0)
                val diffText = when {
                    diff > 0 -> "tambah ${formatRupiah(diff)}"
                    diff < 0 -> "selisih kembali ${formatRupiah(-diff)}"
                    else -> "tukar setara Rp0"
                }
                val candidateTitle = candidate?.title ?: "Pakaian Pilihan Pembeli"
                val messageBody = "[Simulasi Tukar Tambah] Usulan menukar $candidateTitle untuk ${thread.product.title} ($diffText)."
                val clientReqId = UUID.randomUUID().toString()
                repository.sendMessage(thread.conversation.conversationId, messageBody, clientReqId)
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        activeChat = thread,
                        feedbackMessage = "Usulan simulasi tukar tambah dikirim ke Ruang Chat.",
                    )
                }
                _events.tryEmit(BuyerNavigationEvent.NavigateTo(PreLuvRoutes.buyerChat(thread.conversation.conversationId)))
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = err.message ?: "Gagal mengirim usulan tukar tambah.",
                    )
                }
            }
        }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(overlay = BuyerOverlayState.None) }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    fun resolvePhotoUrl(objectPath: String): String? =
        repository.resolvePhotoUrl(objectPath)

    private fun ensureAuthenticated(targetRoute: String, listingId: String?): Boolean {
        val session = sessionProvider.sessionState.value
        if (session.isAuthenticated) return true
        sessionProvider.setPendingAction(
            PendingAuthAction(targetRoute = targetRoute, listingId = listingId),
        )
        _events.tryEmit(BuyerNavigationEvent.RequireAuthGateway)
        return false
    }

    private suspend fun verifyListingStillAvailableForAction(listingId: String): Boolean {
        val availability = sessionProvider.checkListingAvailability(listingId)
            .getOrElse { AvailabilityStatus.AVAILABLE }
        if (availability != AvailabilityStatus.AVAILABLE) {
            _uiState.update {
                it.copy(
                    errorMessage = "Status pakaian kini ${availability.labelId}. Aksi tidak dapat dilanjutkan.",
                )
            }
            refreshAll()
            return false
        }
        return true
    }

    private fun presetToIsoTimestamp(preset: String): String {
        val base = Instant.now()
        return when {
            preset.contains("Hari Ini", ignoreCase = true) ->
                base.plus(3, ChronoUnit.HOURS).toString()
            preset.contains("Akhir Pekan", ignoreCase = true) ->
                base.plus(3, ChronoUnit.DAYS).toString()
            else ->
                base.plus(1, ChronoUnit.DAYS).toString()
        }
    }

    private fun mergeServerAndFailedMessages(
        serverMessages: List<ChatMessage>,
        failedMessages: List<ChatMessage>,
    ): List<ChatMessage> {
        val serverReqIds = serverMessages.map { it.clientRequestId }.toSet()
        val remainingFailed = failedMessages.filterNot { it.clientRequestId in serverReqIds }
        return serverMessages + remainingFailed
    }

    companion object {
        fun applyCatalogFilters(
            items: List<CatalogItem>,
            filter: BuyerFilterState,
        ): List<CatalogItem> {
            val cleanQuery = filter.query.trim()
            val filtered = items.filter { item ->
                val product = item.product
                val matchesQuery = cleanQuery.isEmpty() ||
                    product.title.contains(cleanQuery, ignoreCase = true) ||
                    product.description.contains(cleanQuery, ignoreCase = true) ||
                    item.categoryLabel.contains(cleanQuery, ignoreCase = true) ||
                    item.districtLabel.contains(cleanQuery, ignoreCase = true)

                val matchesCategory = filter.categoryId == null ||
                    product.categoryId == filter.categoryId

                val matchesSize = filter.sizeFilterCode.isNullOrBlank() ||
                    product.sizeFilterCode.equals(filter.sizeFilterCode, ignoreCase = true)

                val matchesDistrict = filter.districtCode.isNullOrBlank() ||
                    product.districtCode.equals(filter.districtCode, ignoreCase = true)

                val matchesMinPrice = filter.minPriceIdr == null ||
                    product.priceIdr >= filter.minPriceIdr

                val matchesMaxPrice = filter.maxPriceIdr == null ||
                    product.priceIdr <= filter.maxPriceIdr

                matchesQuery &&
                    matchesCategory &&
                    matchesSize &&
                    matchesDistrict &&
                    matchesMinPrice &&
                    matchesMaxPrice
            }

            return when (filter.sortBy) {
                CatalogSortOption.TERBARU -> filtered.sortedWith(
                    compareByDescending<CatalogItem> { it.product.createdAt.orEmpty() }
                        .thenBy { it.listingId },
                )
                CatalogSortOption.TERMURAH -> filtered.sortedWith(
                    compareBy<CatalogItem> { it.product.priceIdr }
                        .thenByDescending { it.product.createdAt.orEmpty() }
                        .thenBy { it.listingId },
                )
                CatalogSortOption.TERMAHAL -> filtered.sortedWith(
                    compareByDescending<CatalogItem> { it.product.priceIdr }
                        .thenByDescending { it.product.createdAt.orEmpty() }
                        .thenBy { it.listingId },
                )
            }
        }
    }
}

class BuyerViewModelFactory(
    private val repository: BuyerRepository,
    private val sessionProvider: AuthSessionProvider,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BuyerViewModel::class.java)) {
            return BuyerViewModel(
                repository = repository,
                sessionProvider = sessionProvider,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
