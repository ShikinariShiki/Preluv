package id.ac.ub.preluv.feature.admin

import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.BlockDto
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DeletionImpactSnapshot
import id.ac.ub.preluv.core.model.DeletionRequestDto
import id.ac.ub.preluv.core.model.DeletionStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.ListingMeasurementDto
import id.ac.ub.preluv.core.model.ListingPhotoDto
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.PublicProfileDto
import id.ac.ub.preluv.core.model.ReportDto
import id.ac.ub.preluv.core.model.ReportStatus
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

@OptIn(ExperimentalCoroutinesApi::class)
class AdminModuleTest {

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
    fun softDeactivateCategoryUsesUpdateIsActiveFalseWithoutHardDelete() = runTest {
        val sessionProvider = FakeAuthSessionProvider(adminSession())
        val spyDataSource = SpyAdminDataSource()
        val repository = DefaultAdminRepository(sessionProvider, spyDataSource)

        val deactivated = repository.softDeactivateCategory("cat-kemeja").getOrThrow()

        assertFalse(deactivated.isActive)
        assertEquals(listOf("cat-kemeja" to false), spyDataSource.categoryActiveUpdates)
        assertEquals(1, spyDataSource.categories.count { it.categoryId == "cat-kemeja" })
        // Historical products referencing cat-kemeja remain intact
        assertTrue(spyDataSource.products.any { it.categoryId == "cat-kemeja" })
    }

    @Test
    fun nonAdminCannotExecuteAdminMutations() = runTest {
        val regularSession = AuthSessionState(
            isAuthenticated = true,
            isGuest = false,
            userId = "user-bella",
            email = "bella@ub.ac.id",
            displayName = "Bella",
            role = UserRole.USER,
            emailVerified = true,
        )
        val repository = DefaultAdminRepository(
            sessionProvider = FakeAuthSessionProvider(regularSession),
            dataSource = SpyAdminDataSource(),
        )

        val createRes = repository.createCategory("Sweater", "Atasan rajut")
        val approveRes = repository.approveProduct("list-denim-01")

        assertTrue(createRes.isFailure)
        assertTrue(createRes.exceptionOrNull() is SecurityException)
        assertTrue(approveRes.isFailure)
        assertTrue(approveRes.exceptionOrNull() is SecurityException)
    }

    @Test
    fun rejectOrHideProductRejectsBlankModerationNoteAndAcceptsNonEmptyNote() = runTest {
        val sessionProvider = FakeAuthSessionProvider(adminSession())
        val spyDataSource = SpyAdminDataSource()
        val repository = DefaultAdminRepository(sessionProvider, spyDataSource)

        val blankResult = repository.rejectOrHideProduct(
            listingId = "list-denim-01",
            targetStatus = ModerationStatus.REJECTED,
            moderationNote = "   ",
        )
        assertTrue(blankResult.isFailure)
        assertTrue(blankResult.exceptionOrNull() is IllegalArgumentException)
        assertEquals(0, spyDataSource.productModerationUpdates.size)

        val hiddenResult = repository.rejectOrHideProduct(
            listingId = "list-denim-01",
            targetStatus = ModerationStatus.HIDDEN,
            moderationNote = "Foto tidak jelas di bagian kerah.",
        ).getOrThrow()

        assertEquals(ModerationStatus.HIDDEN.dbValue, hiddenResult.moderationStatus)
        assertEquals("Foto tidak jelas di bagian kerah.", hiddenResult.moderationNote)
        assertEquals(1, spyDataSource.productModerationUpdates.size)
    }

    @Test
    fun blockToggleCreatesAndDeletesBlockStateCleanly() = runTest {
        val sessionProvider = FakeAuthSessionProvider(adminSession())
        val spyDataSource = SpyAdminDataSource()
        val repository = DefaultAdminRepository(sessionProvider, spyDataSource)

        val created = repository.createBlock("user-agus").getOrThrow()
        assertEquals("admin-kevin", created.blockerId)
        assertEquals("user-agus", created.blockedId)
        assertTrue(spyDataSource.blocks.any { it.blockId == created.blockId })

        repository.deleteBlock(created.blockId).getOrThrow()
        assertFalse(spyDataSource.blocks.any { it.blockId == created.blockId })
    }

    @Test
    fun deletionRequestSubmissionIsIdempotentAcrossRepeatedCallsAndDuplicateIndexErrors() = runTest {
        val userSession = AuthSessionState(
            isAuthenticated = true,
            isGuest = false,
            userId = "user-bella",
            email = "bella@ub.ac.id",
            displayName = "Bella",
            role = UserRole.USER,
            emailVerified = true,
        )
        val sessionProvider = FakeAuthSessionProvider(userSession)
        val spyDataSource = SpyAdminDataSource()
        val repository = DefaultAdminRepository(sessionProvider, spyDataSource)

        val impact = repository.previewDeletionImpact().getOrThrow()
        assertEquals(1, impact.activeListingsCount)
        assertEquals(1, impact.activeCodCount)

        val first = repository.submitDeletionRequest().getOrThrow()
        val second = repository.submitDeletionRequest().getOrThrow()

        assertEquals(first.requestId, second.requestId)
        assertEquals(1, spyDataSource.deletionRequests.count { it.userId == "user-bella" })

        // Simulate concurrent insert hitting PostgreSQL partial unique index 23505
        val raceDataSource = SpyAdminDataSource(simulateRaceOnFirstInsertForUser = "user-bella")
        val raceRepo = DefaultAdminRepository(sessionProvider, raceDataSource)
        val raceRecovered = raceRepo.submitDeletionRequest().getOrThrow()
        assertEquals(DeletionStatus.PENDING.dbValue, raceRecovered.status)
        assertEquals(1, raceDataSource.deletionRequests.count { it.userId == "user-bella" })
    }

    @Test
    fun viewModelDrivesUdfOverlaysValidationAndBlockToggle() = runTest(testDispatcher) {
        val sessionProvider = FakeAuthSessionProvider(adminSession())
        val spyDataSource = SpyAdminDataSource()
        val repository = DefaultAdminRepository(sessionProvider, spyDataSource)
        val viewModel = AdminViewModel(repository, sessionProvider)

        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.metrics.pendingProductsCount)

        // Blank moderation note validation keeps sheet open with validationError
        viewModel.openModerationNoteSheet("list-denim-01", "Jaket Denim", ModerationStatus.REJECTED)
        viewModel.updateModerationNoteText("   ")
        viewModel.submitModerationNote()
        advanceUntilIdle()
        val sheet = viewModel.uiState.value.overlay as? AdminOverlayState.ProductModerationNote
        assertNotNull(sheet?.validationError)

        // Valid note updates product and closes overlay
        viewModel.updateModerationNoteText("Kategori tidak sesuai.")
        viewModel.submitModerationNote()
        advanceUntilIdle()
        assertEquals(AdminOverlayState.None, viewModel.uiState.value.overlay)
        assertEquals(0, viewModel.uiState.value.metrics.pendingProductsCount)

        // Block and unblock via ViewModel
        viewModel.openBlockAccountDialog("user-agus", "Agus")
        viewModel.confirmBlockAccount()
        advanceUntilIdle()
        val blockItem = viewModel.uiState.value.blocks.firstOrNull { it.block.blockedId == "user-agus" }
        assertNotNull(blockItem)

        viewModel.unblockAccount(blockItem!!)
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.blocks.firstOrNull { it.block.blockedId == "user-agus" })
    }

    @Test
    fun manageProfileUpdatesSessionAndSignOutInvokesOnboardingRedirectCallback() = runTest(testDispatcher) {
        val sessionProvider = FakeAuthSessionProvider(adminSession())
        val spyDataSource = SpyAdminDataSource()
        val repository = DefaultAdminRepository(sessionProvider, spyDataSource)
        val viewModel = AdminViewModel(repository, sessionProvider)
        advanceUntilIdle()

        viewModel.openManageProfileSheet()
        viewModel.updateManageProfileForm(displayName = "   ")
        viewModel.saveManageProfile()
        val invalidSheet = viewModel.uiState.value.overlay as? AdminOverlayState.ManageProfileSheet
        assertNotNull(invalidSheet?.validationError)

        viewModel.updateManageProfileForm(
            displayName = "Kevin Malang",
            districtCode = DistrictOption.BLIMBING.code,
        )
        viewModel.saveManageProfile()
        advanceUntilIdle()

        assertEquals(AdminOverlayState.None, viewModel.uiState.value.overlay)
        assertEquals("Kevin Malang", viewModel.uiState.value.currentDisplayName)
        assertEquals(DistrictOption.BLIMBING.code, viewModel.uiState.value.currentDistrictCode)
        assertEquals("Kevin Malang", sessionProvider.sessionState.value.displayName)
        assertEquals(DistrictOption.BLIMBING.code, sessionProvider.sessionState.value.homeDistrictCode)

        var redirectedToOnboarding = false
        viewModel.openSignOutConfirmDialog()
        assertEquals(AdminOverlayState.SignOutConfirm, viewModel.uiState.value.overlay)
        viewModel.signOut { redirectedToOnboarding = true }
        advanceUntilIdle()

        assertTrue(redirectedToOnboarding)
        assertTrue(sessionProvider.signOutCalled)
        assertEquals(AdminOverlayState.None, viewModel.uiState.value.overlay)
    }

    private fun adminSession() = AuthSessionState(
        isAuthenticated = true,
        isGuest = false,
        userId = "admin-kevin",
        email = "kevin.admin@preluv.id",
        displayName = "Kak Kevin",
        role = UserRole.ADMIN,
        homeDistrictCode = DistrictOption.LOWOKWARU.code,
        emailVerified = true,
    )
}

private class FakeAuthSessionProvider(
    initialState: AuthSessionState,
) : AuthSessionProvider {
    private val _state = MutableStateFlow(initialState)
    override val sessionState: StateFlow<AuthSessionState> = _state.asStateFlow()

    override suspend fun refreshSession(): Result<AuthSessionState> = Result.success(_state.value)

    override suspend fun checkListingAvailability(listingId: String): Result<AvailabilityStatus> =
        Result.success(AvailabilityStatus.AVAILABLE)

    override fun updateLocalProfile(
        displayName: String?,
        homeDistrictCode: String?,
        role: UserRole?,
        avatarUrl: String?,
    ) {
        _state.update {
            it.copy(
                displayName = displayName ?: it.displayName,
                homeDistrictCode = homeDistrictCode ?: it.homeDistrictCode,
                role = role ?: it.role,
                avatarUrl = avatarUrl ?: it.avatarUrl,
            )
        }
    }

    override fun setPendingAction(action: PendingAuthAction?) {
        _state.update { it.copy(pendingAction = action) }
    }

    override fun consumePendingAction(): PendingAuthAction? {
        val current = _state.value.pendingAction
        _state.update { it.copy(pendingAction = null) }
        return current
    }

    var signOutCalled: Boolean = false

    override suspend fun signOut(): Result<Unit> {
        signOutCalled = true
        _state.value = AuthSessionState(isAuthenticated = false, isGuest = true)
        return Result.success(Unit)
    }
}

private class SpyAdminDataSource(
    private val simulateRaceOnFirstInsertForUser: String? = null,
) : AdminDataSource {
    override val sourceMode: AdminDataSourceMode = AdminDataSourceMode.SAMPLE_OFFLINE

    val categoryActiveUpdates = mutableListOf<Pair<String, Boolean>>()
    val productModerationUpdates = mutableListOf<Triple<String, ModerationStatus, String?>>()

    val categories = mutableListOf(
        CategoryDto("cat-atasan", "atasan", null, "Atasan", "Atasan kasual", true),
        CategoryDto("cat-kemeja", "kemeja", "cat-atasan", "Kemeja", "Kemeja flanel", true),
    )

    val products = mutableListOf(
        ProductDto(
            listingId = "list-denim-01",
            sellerId = "user-bella",
            categoryId = "cat-kemeja",
            title = "Jaket Denim",
            description = "Kondisi bagus",
            priceIdr = 85000,
            districtCode = DistrictOption.SUKUN.code,
            sizeLabel = "L",
            sizeFilterCode = "l",
            conditionCode = "Baik",
            availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
            moderationStatus = ModerationStatus.PENDING.dbValue,
        ),
    )

    val reports = mutableListOf(
        ReportDto(
            reportId = "rpt-1",
            reporterId = "user-rizqi",
            targetType = ReportTargetType.ACCOUNT.dbValue,
            targetId = "user-agus",
            reasonCode = "Spam",
            notes = "Chat berulang",
            status = ReportStatus.OPEN.dbValue,
        ),
    )

    val blocks = mutableListOf<BlockDto>()
    val deletionRequests = mutableListOf<DeletionRequestDto>()
    private var raceTriggered = false

    override suspend fun isActiveAdminInDatabase(userId: String): Boolean = true

    override suspend fun fetchCategories(): List<CategoryDto> = categories.toList()

    override suspend fun insertCategory(
        name: String,
        parentId: String?,
        label: String,
        description: String,
    ): CategoryDto {
        val row = CategoryDto("cat-${categories.size + 1}", name, parentId, label, description, true)
        categories.add(row)
        return row
    }

    override suspend fun updateCategory(
        categoryId: String,
        parentId: String?,
        label: String,
        description: String,
    ): CategoryDto {
        val idx = categories.indexOfFirst { it.categoryId == categoryId }
        val updated = categories[idx].copy(parentId = parentId, label = label, description = description)
        categories[idx] = updated
        return updated
    }

    override suspend fun setCategoryActive(categoryId: String, isActive: Boolean): CategoryDto {
        categoryActiveUpdates.add(categoryId to isActive)
        val idx = categories.indexOfFirst { it.categoryId == categoryId }
        val updated = categories[idx].copy(isActive = isActive)
        categories[idx] = updated
        return updated
    }

    override suspend fun fetchProducts(): List<ProductDto> = products.toList()

    override suspend fun fetchListingPhotos(listingIds: List<String>): List<ListingPhotoDto> = emptyList()

    override suspend fun fetchListingMeasurements(listingIds: List<String>): List<ListingMeasurementDto> =
        emptyList()

    override suspend fun updateProductModeration(
        listingId: String,
        status: ModerationStatus,
        moderationNote: String?,
    ): ProductDto {
        productModerationUpdates.add(Triple(listingId, status, moderationNote))
        val idx = products.indexOfFirst { it.listingId == listingId }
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
        val updated = reports[idx].copy(status = status.dbValue, resolution = resolution)
        reports[idx] = updated
        return updated
    }

    override suspend fun fetchBlocks(userId: String?, isAdmin: Boolean): List<BlockDto> = blocks.toList()

    override suspend fun insertBlock(blockerId: String, blockedId: String): BlockDto {
        val row = BlockDto("blk-${blocks.size + 1}", blockerId, blockedId)
        blocks.add(row)
        return row
    }

    override suspend fun deleteBlock(blockId: String) {
        blocks.removeAll { it.blockId == blockId }
    }

    override suspend fun fetchPublicProfiles(): List<PublicProfileDto> = listOf(
        PublicProfileDto("user-bella", "Bella", DistrictOption.KLOJEN.code),
        PublicProfileDto("user-agus", "Agus", DistrictOption.SUKUN.code),
    )

    override suspend fun fetchDeletionImpact(userId: String): DeletionImpactSnapshot {
        val count = products.count { it.sellerId == userId }
        return DeletionImpactSnapshot(
            activeListingsCount = count,
            activeCodCount = 1,
            openOffersCount = 0,
        )
    }

    override suspend fun fetchDeletionRequests(userId: String): List<DeletionRequestDto> =
        deletionRequests.filter { it.userId == userId }

    override suspend fun insertDeletionRequest(
        userId: String,
        impactSnapshot: DeletionImpactSnapshot,
    ): DeletionRequestDto {
        if (!raceTriggered && userId == simulateRaceOnFirstInsertForUser) {
            raceTriggered = true
            deletionRequests.add(
                DeletionRequestDto(
                    requestId = "del-race-existing",
                    userId = userId,
                    status = DeletionStatus.PENDING.dbValue,
                    impactSnapshot = impactSnapshot,
                ),
            )
            throw IllegalStateException("ERROR: duplicate key value violates unique constraint \"deletion_requests_one_pending_per_user_idx\" (23505)")
        }
        val row = DeletionRequestDto(
            requestId = "del-${deletionRequests.size + 1}",
            userId = userId,
            status = DeletionStatus.PENDING.dbValue,
            impactSnapshot = impactSnapshot,
        )
        deletionRequests.add(row)
        return row
    }

    override fun resolvePhotoUrl(objectPath: String): String? = null
}
