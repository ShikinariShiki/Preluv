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
import id.ac.ub.preluv.core.model.OfferDto
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.PublicProfileDto
import id.ac.ub.preluv.core.model.ReportDto
import id.ac.ub.preluv.core.model.ReportTargetType
import id.ac.ub.preluv.core.model.UserRole
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.AuthSessionState
import id.ac.ub.preluv.core.session.PendingAuthAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalCoroutinesApi::class)
class BuyerModuleTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setupMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun filterSheetRejectsMinPriceGreaterThanMaxPriceAndRetainsFilters() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = null))
        val dataSource = SpyBuyerDataSource()
        val repository = DefaultBuyerRepository(sessionProvider, dataSource)
        val viewModel = BuyerViewModel(repository, sessionProvider)
        advanceUntilIdle()

        viewModel.updateSearchQuery("Kemeja")
        viewModel.openFilterSheet()
        viewModel.updateFilterDraft(
            districtCode = DistrictOption.LOWOKWARU.code,
            sortBy = CatalogSortOption.TERMURAH,
            minPriceInput = "90000",
            maxPriceInput = "40000",
        )
        viewModel.applyFilterSheet()

        val invalidSheet = viewModel.uiState.value.overlay as BuyerOverlayState.FilterSheet
        assertEquals(
            "Harga minimum tidak boleh lebih besar dari harga maksimum.",
            invalidSheet.priceError,
        )

        viewModel.updateFilterDraft(minPriceInput = "40000", maxPriceInput = "80000")
        viewModel.applyFilterSheet()

        assertTrue(viewModel.uiState.value.overlay is BuyerOverlayState.None)
        assertEquals(40000, viewModel.uiState.value.filterState.minPriceIdr)
        assertEquals(80000, viewModel.uiState.value.filterState.maxPriceIdr)
        assertEquals("Kemeja", viewModel.uiState.value.filterState.query)
        assertEquals(1, viewModel.uiState.value.filteredCatalogItems.size)

        // Simulate opening Detail Pakaian and returning to catalog; filters remain hoisted in VM
        viewModel.loadItemDetail("list-flanel-01")
        advanceUntilIdle()
        assertEquals("Kemeja", viewModel.uiState.value.filterState.query)
        assertEquals(DistrictOption.LOWOKWARU.code, viewModel.uiState.value.filterState.districtCode)
        assertEquals(CatalogSortOption.TERMURAH, viewModel.uiState.value.filterState.sortBy)
    }

    @Test
    fun sortingByTermurahAndTermahalOrdersCatalogConsistently() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = null))
        val dataSource = SpyBuyerDataSource()
        val repository = DefaultBuyerRepository(sessionProvider, dataSource)
        val viewModel = BuyerViewModel(repository, sessionProvider)
        advanceUntilIdle()

        viewModel.openFilterSheet()
        viewModel.updateFilterDraft(sortBy = CatalogSortOption.TERMURAH)
        viewModel.applyFilterSheet()
        val ascPrices = viewModel.uiState.value.filteredCatalogItems.map { it.product.priceIdr }
        assertEquals(ascPrices.sorted(), ascPrices)

        viewModel.openFilterSheet()
        viewModel.updateFilterDraft(sortBy = CatalogSortOption.TERMAHAL)
        viewModel.applyFilterSheet()
        val descPrices = viewModel.uiState.value.filteredCatalogItems.map { it.product.priceIdr }
        assertEquals(descPrices.sortedDescending(), descPrices)
    }

    @Test
    fun guestTappingFavoriteRedirectsToAuthAndSetsPendingAction() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(AuthSessionState(isAuthenticated = false, isGuest = true))
        val dataSource = SpyBuyerDataSource()
        val repository = DefaultBuyerRepository(sessionProvider, dataSource)
        val viewModel = BuyerViewModel(repository, sessionProvider)
        val emitted = mutableListOf<BuyerNavigationEvent>()
        val job = launch { viewModel.events.collect { emitted.add(it) } }
        advanceUntilIdle()

        // Guest can still browse catalog and open item detail
        assertTrue(viewModel.uiState.value.filteredCatalogItems.isNotEmpty())
        viewModel.loadItemDetail("list-flanel-01")
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.selectedDetail)

        viewModel.onToggleFavorite("list-flanel-01")
        advanceUntilIdle()

        assertTrue(emitted.any { it is BuyerNavigationEvent.RequireAuthGateway })
        assertEquals("list-flanel-01", sessionProvider.sessionState.value.pendingAction?.listingId)
        job.cancel()
    }

    @Test
    fun favoritesCrudWorksAndSoldFavoriteDisplaysSoldStatusWithoutCrash() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = null))
        val dataSource = SpyBuyerDataSource()
        val repository = DefaultBuyerRepository(sessionProvider, dataSource)
        val viewModel = BuyerViewModel(repository, sessionProvider)
        advanceUntilIdle()

        // Seed includes a sold favorite ("list-kaos-06")
        val soldFav = viewModel.uiState.value.favorites.firstOrNull { it.listingId == "list-kaos-06" }
        assertNotNull(soldFav)
        assertTrue(soldFav!!.isSoldOrUnavailable)
        assertEquals(AvailabilityStatus.SOLD, soldFav.availabilityStatus)

        // Create favorite on denim jacket
        viewModel.onToggleFavorite("list-denim-02")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.favorites.any { it.listingId == "list-denim-02" })

        // Delete favorite on denim jacket
        val denimFav = viewModel.uiState.value.favorites.first { it.listingId == "list-denim-02" }
        viewModel.removeFavorite(denimFav.favoriteId, denimFav.listingId)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.favorites.any { it.listingId == "list-denim-02" })
    }

    @Test
    fun failedChatMessageRetryReusesExactClientRequestIdWithoutDuplicateRows() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = DistrictOption.LOWOKWARU.code))
        val dataSource = SpyBuyerDataSource()
        val repository = DefaultBuyerRepository(sessionProvider, dataSource)
        val viewModel = BuyerViewModel(repository, sessionProvider)
        advanceUntilIdle()

        viewModel.loadConversation("conv-01")
        advanceUntilIdle()
        val initialServerCount = dataSource.messages.size

        viewModel.setSimulateNextMessageFailure(true)
        viewModel.updateChatInput("Apakah lengan masih mulus?")
        viewModel.sendChatMessage()
        advanceUntilIdle()

        val failedMsg = viewModel.uiState.value.activeChat!!.messages
            .last { it.sendStatus == MessageSendStatus.FAILED }
        val originalReqId = failedMsg.clientRequestId

        // Retry once and then call direct repository idempotent insert with same clientRequestId
        viewModel.retryFailedMessage(failedMsg.localId)
        advanceUntilIdle()
        repository.sendMessage("conv-01", failedMsg.body, originalReqId).getOrThrow()

        // 1 retried buyer message + 1 reactive seller auto-reply (with zero duplicate clientRequestId rows)
        assertEquals(initialServerCount + 2, dataSource.messages.size)
        assertEquals(1, dataSource.messages.count { it.clientRequestId == originalReqId })
    }

    @Test
    fun offerRejectsUnavailableItemAndCounterOfferSupersedesPreviousPendingOffer() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = DistrictOption.LOWOKWARU.code))
        val dataSource = SpyBuyerDataSource()
        val repository = DefaultBuyerRepository(sessionProvider, dataSource)

        val soldOfferResult = repository.submitOffer(
            conversationId = "conv-01",
            listingId = "list-kaos-06",
            amountIdr = 30000,
            meetingAt = Instant.now().plus(1, ChronoUnit.DAYS).toString(),
            meetingPlace = "Gerbang Veteran UB",
        )
        assertTrue(soldOfferResult.isFailure)

        val counterOffer = repository.submitOffer(
            conversationId = "conv-01",
            listingId = "list-flanel-01",
            amountIdr = 42000,
            meetingAt = Instant.now().plus(1, ChronoUnit.DAYS).toString(),
            meetingPlace = "Perpustakaan Pusat UB",
            supersedesOfferId = "off-01",
        ).getOrThrow()

        val oldOffer = dataSource.offers.first { it.offerId == "off-01" }
        assertEquals(OfferStatus.SUPERSEDED.dbValue, oldOffer.status)
        assertEquals(OfferStatus.PENDING.dbValue, counterOffer.status)
    }

    @Test
    fun overdueCodRemainsOverdueWithoutAutoCompletingToSold() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = DistrictOption.LOWOKWARU.code))
        val dataSource = SpyBuyerDataSource().apply {
            codAgreements[0] = codAgreements[0].copy(
                meetingAt = Instant.now().minus(5, ChronoUnit.HOURS).toString(),
                status = CodStatus.ACTIVE.dbValue,
            )
        }
        val repository = DefaultBuyerRepository(sessionProvider, dataSource)
        val viewModel = BuyerViewModel(repository, sessionProvider)
        advanceUntilIdle()

        viewModel.loadCodSummary("cod-01")
        advanceUntilIdle()

        val summary = viewModel.uiState.value.selectedCod!!
        assertEquals(CodStatus.OVERDUE, summary.effectiveStatus)
        assertEquals("Lewat Jadwal", summary.effectiveStatus.labelId)
        // Product must NOT auto-complete to Sold
        val product = dataSource.products.first { it.listingId == "list-corduroy-07" }
        assertFalse(product.availabilityStatus == AvailabilityStatus.SOLD.dbValue)
        assertEquals(AvailabilityStatus.RESERVED.dbValue, product.availabilityStatus)
    }

    @Test
    fun ownerGuardHidesBuyerOfferAndReportCreatesOpenTicket() = runTest(testDispatcher) {
        val sellerSession = AuthSessionState(
            isAuthenticated = true,
            isGuest = false,
            userId = "user-rizqi",
            email = "rizqi@ub.ac.id",
            displayName = "Rizqi",
            role = UserRole.USER,
            emailVerified = true,
        )
        val sellerSessionProvider = FakeBuyerAuthSessionProvider(sellerSession)
        val dataSource = SpyBuyerDataSource()
        val sellerRepo = DefaultBuyerRepository(sellerSessionProvider, dataSource)

        val ownerDetail = sellerRepo.loadItemDetail("list-flanel-01").getOrThrow()
        assertTrue(ownerDetail.isOwnedByViewer)
        assertFalse(ownerDetail.canRevealPrivateMeetingInfo)

        val buyerSessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = DistrictOption.LOWOKWARU.code))
        val buyerRepo = DefaultBuyerRepository(buyerSessionProvider, dataSource)
        val buyerViewModel = BuyerViewModel(buyerRepo, buyerSessionProvider)
        advanceUntilIdle()

        buyerViewModel.openReportListingSheet("list-flanel-01", "Kemeja Flanel Kotak Biru")
        buyerViewModel.updateReportSheet(
            selectedReason = "Kondisi atau cacat tidak sesuai",
            notesInput = "Noda belum terfoto jelas.",
        )
        buyerViewModel.submitReportListing()
        advanceUntilIdle()

        assertEquals(1, dataSource.reports.size)
        assertEquals(ReportTargetType.LISTING.dbValue, dataSource.reports.first().targetType)
        assertNotNull(buyerViewModel.uiState.value.lastReportTicketCode)
    }

    @Test
    fun defaultDistrictFilterStaysAllAreasAndSignOutResetsUserState() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = DistrictOption.LOWOKWARU.code))
        val dataSource = SpyBuyerDataSource()
        val repository = DefaultBuyerRepository(sessionProvider, dataSource)
        val viewModel = BuyerViewModel(repository, sessionProvider)
        advanceUntilIdle()

        // Default district filter must stay null (All Areas) so items in Klojen/Blimbing/Sukun/Kedungkandang appear
        assertNull(viewModel.uiState.value.filterState.districtCode)
        val districts = viewModel.uiState.value.filteredCatalogItems.map { it.product.districtCode }.toSet()
        assertTrue(DistrictOption.LOWOKWARU.code in districts)
        assertTrue(DistrictOption.KLOJEN.code in districts)
        assertTrue(DistrictOption.BLIMBING.code in districts)

        // Apply filter then sign out -> filters and user-scoped lists clear cleanly
        viewModel.updateSearchQuery("Flanel")
        viewModel.openFilterSheet()
        viewModel.updateFilterDraft(districtCode = DistrictOption.LOWOKWARU.code)
        viewModel.applyFilterSheet()
        assertEquals("Flanel", viewModel.uiState.value.filterState.query)

        sessionProvider.signOut()
        advanceUntilIdle()

        assertEquals("", viewModel.uiState.value.filterState.query)
        assertNull(viewModel.uiState.value.filterState.districtCode)
        assertNull(viewModel.uiState.value.currentUserId)
    }

    @Test
    fun liveModeShowsSellerOwnPendingListingAndRealisticMalangDemoFallback() = runTest(testDispatcher) {
        val sessionProvider = FakeBuyerAuthSessionProvider(bellaSession(district = DistrictOption.BLIMBING.code))
        val liveSource = LiveSparseBuyerDataSource(sellerId = "user-bella")
        val repository = DefaultBuyerRepository(sessionProvider, liveSource)

        val snapshot = repository.loadBuyerSnapshot().getOrThrow()

        // Seller's own pending available listing appears first, followed by Malang demo catalog fallback
        assertTrue(snapshot.catalogItems.size >= 5)
        assertEquals("uuid-seller-pending-01", snapshot.catalogItems.first().listingId)
        assertTrue(snapshot.catalogItems.any { it.listingId == "list-flanel-01" })

        // Demo item detail resolves cleanly without hitting live UUID query
        val demoDetail = repository.loadItemDetail("list-flanel-01").getOrThrow()
        assertEquals("Kemeja Flanel Kotak Biru", demoDetail.product.title)
        assertTrue(demoDetail.measurements.isNotEmpty())
    }

    private fun bellaSession(district: String?): AuthSessionState = AuthSessionState(
        isAuthenticated = true,
        isGuest = false,
        userId = "user-bella",
        email = "bella@student.ub.ac.id",
        displayName = "Bella",
        role = UserRole.USER,
        homeDistrictCode = district,
        emailVerified = true,
    )
}

private class FakeBuyerAuthSessionProvider(
    initialSession: AuthSessionState,
) : AuthSessionProvider {
    private val _sessionState = MutableStateFlow(initialSession)
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    override suspend fun refreshSession(): Result<AuthSessionState> = Result.success(_sessionState.value)

    override suspend fun checkListingAvailability(listingId: String): Result<AvailabilityStatus> =
        Result.success(AvailabilityStatus.AVAILABLE)

    override fun updateLocalProfile(
        displayName: String?,
        homeDistrictCode: String?,
        role: UserRole?,
        avatarUrl: String?,
    ) {
        _sessionState.update {
            it.copy(
                displayName = displayName ?: it.displayName,
                homeDistrictCode = homeDistrictCode ?: it.homeDistrictCode,
                role = role ?: it.role,
                avatarUrl = avatarUrl ?: it.avatarUrl,
            )
        }
    }

    override fun setPendingAction(action: PendingAuthAction?) {
        _sessionState.update { it.copy(pendingAction = action) }
    }

    override fun consumePendingAction(): PendingAuthAction? {
        val current = _sessionState.value.pendingAction
        _sessionState.update { it.copy(pendingAction = null) }
        return current
    }

    override suspend fun signOut(): Result<Unit> {
        _sessionState.value = AuthSessionState(
            isAuthenticated = false,
            isGuest = true,
            userId = null,
            homeDistrictCode = null,
        )
        return Result.success(Unit)
    }
}

private class LiveSparseBuyerDataSource(
    private val sellerId: String,
) : BuyerDataSource {
    override val sourceMode: BuyerDataSourceMode = BuyerDataSourceMode.LIVE_SUPABASE

    private val liveCategories = listOf(
        CategoryDto("uuid-cat-atasan", "atasan", null, "Atasan", "Atasan kasual", true),
        CategoryDto("uuid-cat-kemeja", "kemeja", null, "Kemeja", "Kemeja flanel", true),
        CategoryDto("uuid-cat-luaran", "jaket_luaran", null, "Jaket & Luaran", "Jaket dan luaran", true),
        CategoryDto("uuid-cat-bawahan", "bawahan", null, "Bawahan", "Celana dan rok", true),
        CategoryDto("uuid-cat-rajut", "rajut", null, "Rajut", "Sweater rajut", true),
    )

    private val ownPendingProduct = ProductDto(
        listingId = "uuid-seller-pending-01",
        sellerId = sellerId,
        categoryId = "uuid-cat-kemeja",
        title = "Kemeja Oxford Putih",
        description = "Baru saja diunggah penjual.",
        priceIdr = 60000,
        districtCode = DistrictOption.BLIMBING.code,
        sizeLabel = "L",
        sizeFilterCode = "l",
        conditionCode = "Baik",
        availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
        moderationStatus = "pending",
    )

    override suspend fun fetchActiveCategories(): List<CategoryDto> = liveCategories
    override suspend fun fetchCatalogProducts(): List<ProductDto> = emptyList()
    override suspend fun fetchSellerPendingAvailableProducts(userId: String): List<ProductDto> =
        if (userId == sellerId) listOf(ownPendingProduct) else emptyList()
    override suspend fun fetchProductsByIds(listingIds: List<String>): List<ProductDto> = emptyList()
    override suspend fun fetchProductById(listingId: String): ProductDto? =
        if (listingId == ownPendingProduct.listingId) ownPendingProduct else null
    override suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto> = emptyList()
    override suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto> = emptyList()
    override suspend fun fetchPublicProfiles(): List<PublicProfileDto> = listOf(
        PublicProfileDto(sellerId, "Bella", DistrictOption.BLIMBING.code),
    )
    override suspend fun fetchFavorites(userId: String): List<FavoriteDto> = emptyList()
    override suspend fun insertFavorite(userId: String, listingId: String): FavoriteDto =
        FavoriteDto("fav-live", userId, listingId)
    override suspend fun deleteFavorite(favoriteId: String) = Unit
    override suspend fun fetchConversations(userId: String): List<ConversationDto> = emptyList()
    override suspend fun fetchConversationById(conversationId: String): ConversationDto? = null
    override suspend fun fetchOrInsertConversation(listingId: String, buyerId: String, sellerId: String): ConversationDto =
        ConversationDto("conv-live", listingId, buyerId, sellerId)
    override suspend fun fetchMessages(conversationId: String): List<MessageDto> = emptyList()
    override suspend fun insertMessageIdempotent(
        conversationId: String,
        senderId: String,
        clientRequestId: String,
        body: String,
    ): MessageDto = MessageDto("msg-live", conversationId, senderId, clientRequestId, body)
    override suspend fun fetchOffersForConversation(conversationId: String): List<OfferDto> = emptyList()
    override suspend fun fetchOffersForConversations(conversationIds: List<String>): List<OfferDto> = emptyList()
    override suspend fun insertOffer(
        conversationId: String,
        listingId: String,
        proposedBy: String,
        amountIdr: Int,
        meetingAt: String,
        meetingPlace: String,
        supersedesOfferId: String?,
    ): OfferDto = OfferDto("off-live", conversationId, listingId, proposedBy, amountIdr, meetingAt, meetingPlace)
    override suspend fun updateOfferStatus(offerId: String, status: OfferStatus): OfferDto =
        OfferDto(offerId, "conv-live", ownPendingProduct.listingId, sellerId, 50000, Instant.now().toString(), "UB", status.dbValue)
    override suspend fun fetchCodAgreements(userId: String): List<CodAgreementDto> = emptyList()
    override suspend fun fetchCodAgreementById(agreementId: String): CodAgreementDto? = null
    override suspend fun updateCodAgreementStatus(agreementId: String, status: CodStatus): CodAgreementDto =
        CodAgreementDto(agreementId, "off-live", ownPendingProduct.listingId, sellerId, "other", 50000, Instant.now().toString(), "UB", status.dbValue)
    override suspend fun insertReport(
        reporterId: String,
        targetType: ReportTargetType,
        targetId: String,
        reasonCode: String,
        notes: String,
    ): ReportDto = ReportDto("rpt-live", reporterId, targetType.dbValue, targetId, reasonCode, notes)
    override fun resolvePhotoUrl(objectPath: String): String? =
        objectPath.takeIf { it.startsWith("http://") || it.startsWith("https://") }
}

private class SpyBuyerDataSource : BuyerDataSource {
    private val delegate = InMemorySampleBuyerDataSource()

    val products get() = delegate.products
    val messages get() = delegate.messages
    val offers get() = delegate.offers
    val codAgreements get() = delegate.codAgreements
    val reports get() = delegate.reports

    override val sourceMode: BuyerDataSourceMode = delegate.sourceMode

    override suspend fun fetchActiveCategories(): List<CategoryDto> = delegate.fetchActiveCategories()
    override suspend fun fetchCatalogProducts(): List<ProductDto> = delegate.fetchCatalogProducts()
    override suspend fun fetchProductsByIds(listingIds: List<String>): List<ProductDto> =
        delegate.fetchProductsByIds(listingIds)
    override suspend fun fetchProductById(listingId: String): ProductDto? =
        delegate.fetchProductById(listingId)
    override suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto> =
        delegate.fetchListingPhotos(listingIds)
    override suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto> =
        delegate.fetchListingMeasurements(listingIds)
    override suspend fun fetchPublicProfiles(): List<PublicProfileDto> =
        delegate.fetchPublicProfiles()
    override suspend fun fetchFavorites(userId: String): List<FavoriteDto> =
        delegate.fetchFavorites(userId)
    override suspend fun insertFavorite(userId: String, listingId: String): FavoriteDto =
        delegate.insertFavorite(userId, listingId)
    override suspend fun deleteFavorite(favoriteId: String) =
        delegate.deleteFavorite(favoriteId)
    override suspend fun fetchConversations(userId: String): List<ConversationDto> =
        delegate.fetchConversations(userId)
    override suspend fun fetchConversationById(conversationId: String): ConversationDto? =
        delegate.fetchConversationById(conversationId)
    override suspend fun fetchOrInsertConversation(
        listingId: String,
        buyerId: String,
        sellerId: String,
    ): ConversationDto = delegate.fetchOrInsertConversation(listingId, buyerId, sellerId)
    override suspend fun fetchMessages(conversationId: String): List<MessageDto> =
        delegate.fetchMessages(conversationId)
    override suspend fun insertMessageIdempotent(
        conversationId: String,
        senderId: String,
        clientRequestId: String,
        body: String,
    ): MessageDto = delegate.insertMessageIdempotent(conversationId, senderId, clientRequestId, body)
    override suspend fun fetchOffersForConversation(conversationId: String): List<OfferDto> =
        delegate.fetchOffersForConversation(conversationId)
    override suspend fun fetchOffersForConversations(conversationIds: List<String>): List<OfferDto> =
        delegate.fetchOffersForConversations(conversationIds)
    override suspend fun insertOffer(
        conversationId: String,
        listingId: String,
        proposedBy: String,
        amountIdr: Int,
        meetingAt: String,
        meetingPlace: String,
        supersedesOfferId: String?,
    ): OfferDto = delegate.insertOffer(
        conversationId,
        listingId,
        proposedBy,
        amountIdr,
        meetingAt,
        meetingPlace,
        supersedesOfferId,
    )
    override suspend fun updateOfferStatus(offerId: String, status: OfferStatus): OfferDto =
        delegate.updateOfferStatus(offerId, status)
    override suspend fun fetchCodAgreements(userId: String): List<CodAgreementDto> =
        delegate.fetchCodAgreements(userId)
    override suspend fun fetchCodAgreementById(agreementId: String): CodAgreementDto? =
        delegate.fetchCodAgreementById(agreementId)
    override suspend fun updateCodAgreementStatus(
        agreementId: String,
        status: CodStatus,
    ): CodAgreementDto = delegate.updateCodAgreementStatus(agreementId, status)
    override suspend fun insertReport(
        reporterId: String,
        targetType: ReportTargetType,
        targetId: String,
        reasonCode: String,
        notes: String,
    ): ReportDto = delegate.insertReport(reporterId, targetType, targetId, reasonCode, notes)
    override fun resolvePhotoUrl(objectPath: String): String? =
        delegate.resolvePhotoUrl(objectPath)
}
