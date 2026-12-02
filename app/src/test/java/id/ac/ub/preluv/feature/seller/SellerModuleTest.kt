package id.ac.ub.preluv.feature.seller

import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.CodStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.ProfileDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SellerModuleTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `reserved listing blocks edit and archive per SELL-3`() = runTest {
        val fakeRepo = FakeSellerDataSource()
        val viewModel = SellerViewModel(fakeRepo)
        advanceUntilIdle()

        val reservedProduct = fakeRepo.listings.first { it.availabilityStatus == AvailabilityStatus.RESERVED.dbValue }

        assertFalse(viewModel.canEditListing(reservedProduct))
        assertFalse(viewModel.archiveListing(reservedProduct))
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.errorMessage!!.contains("Dipesan"))
    }

    @Test
    fun `photo upload failure allows independent retry without wiping other slots`() = runTest {
        val fakeRepo = FakeSellerDataSource(failRoles = mutableSetOf(PhotoRole.BACK))
        val viewModel = SellerViewModel(fakeRepo)
        advanceUntilIdle()

        viewModel.uploadPhotoSlot(PhotoRole.FRONT, "content://front", byteArrayOf(1, 2, 3))
        viewModel.uploadPhotoSlot(PhotoRole.BACK, "content://back", byteArrayOf(4, 5, 6))
        advanceUntilIdle()

        val afterFirstAttempt = viewModel.uiState.value.formState.photoSlots
        assertEquals(UploadSlotStatus.Uploaded, afterFirstAttempt[PhotoRole.FRONT]?.uploadStatus)
        assertEquals(UploadSlotStatus.Failed, afterFirstAttempt[PhotoRole.BACK]?.uploadStatus)

        // Simulasikan jaringan pulih lalu retry khusus slot BACK
        fakeRepo.failRoles.clear()
        viewModel.retryPhotoSlot(PhotoRole.BACK)
        advanceUntilIdle()

        val afterRetry = viewModel.uiState.value.formState.photoSlots
        assertEquals(UploadSlotStatus.Uploaded, afterRetry[PhotoRole.FRONT]?.uploadStatus)
        assertEquals(UploadSlotStatus.Uploaded, afterRetry[PhotoRole.BACK]?.uploadStatus)
        assertNotNull(afterRetry[PhotoRole.BACK]?.remoteObjectPath)
    }

    @Test
    fun `publish listing persists to repository and resets form idempotently`() = runTest {
        val fakeRepo = FakeSellerDataSource()
        val viewModel = SellerViewModel(fakeRepo)
        advanceUntilIdle()

        val category = fakeRepo.categories.first()
        viewModel.updateTitle("Kemeja Flanel Kotak Biru")
        viewModel.selectCategory(category)
        viewModel.updatePrice("45000")
        viewModel.selectDistrict(DistrictOption.LOWOKWARU)
        viewModel.updateChestWidth("52")
        viewModel.toggleContentRules(true)

        var succeeded = false
        val started = viewModel.publishCurrentListing { succeeded = true }
        advanceUntilIdle()

        assertTrue(started)
        assertTrue(succeeded)
        assertTrue(fakeRepo.listings.any { it.title == "Kemeja Flanel Kotak Biru" })
        assertEquals("", viewModel.uiState.value.formState.title)
    }

    @Test
    fun `accept offer invokes atomic RPC and locks listing to reserved`() = runTest {
        val fakeRepo = FakeSellerDataSource()
        val viewModel = SellerViewModel(fakeRepo)
        advanceUntilIdle()

        val offerId = fakeRepo.offers.first().offerId
        viewModel.acceptOffer(offerId)
        advanceUntilIdle()

        assertEquals(listOf(offerId), fakeRepo.acceptedOfferIds)
        assertEquals(
            AvailabilityStatus.RESERVED.dbValue,
            fakeRepo.listings.first { it.listingId == "listing-flanel" }.availabilityStatus,
        )
        assertEquals(OfferStatus.ACCEPTED.dbValue, fakeRepo.offers.first().status)
        assertNotNull(viewModel.uiState.value.actionMessage)
    }

    private class FakeSellerDataSource(
        val failRoles: MutableSet<PhotoRole> = mutableSetOf(),
    ) : SellerDataSource {
        val categories = listOf(
            CategoryDto(categoryId = "cat-1", name = "kemeja", label = "Kemeja", isActive = true),
        )
        val listings = mutableListOf(
            ProductDto(
                listingId = "listing-flanel",
                sellerId = "seller-1",
                categoryId = "cat-1",
                title = "Kemeja Flanel Vintage",
                priceIdr = 45000,
                districtCode = "lowokwaru",
                sizeLabel = "M",
                sizeFilterCode = "m",
                conditionCode = "good",
                availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
                moderationStatus = ModerationStatus.APPROVED.dbValue,
            ),
            ProductDto(
                listingId = "listing-corduroy",
                sellerId = "seller-1",
                categoryId = "cat-1",
                title = "Jaket Corduroy Cokelat",
                priceIdr = 95000,
                districtCode = "lowokwaru",
                sizeLabel = "L",
                sizeFilterCode = "l",
                conditionCode = "good",
                availabilityStatus = AvailabilityStatus.RESERVED.dbValue,
                moderationStatus = ModerationStatus.APPROVED.dbValue,
            ),
        )
        val offers = mutableListOf(
            SellerOfferItem(
                offerId = "offer-1",
                conversationId = "conv-1",
                listingId = "listing-flanel",
                productTitle = "Kemeja Flanel Vintage",
                productPriceIdr = 45000,
                productAvailabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
                buyerId = "buyer-1",
                buyerName = "Bella",
                buyerDistrictLabel = "Lowokwaru",
                amountIdr = 40000,
                meetingAt = "2026-12-03T16:00:00+07:00",
                meetingPlace = "Gerbang Veteran UB",
                status = OfferStatus.PENDING.dbValue,
            ),
        )
        val orders = mutableListOf<SellerOrderItem>()
        val acceptedOfferIds = mutableListOf<String>()

        override suspend fun fetchMyProfile(): Result<ProfileDto?> = Result.success(
            ProfileDto(userId = "seller-1", displayName = "Rizqi", homeDistrictCode = "lowokwaru"),
        )

        override suspend fun fetchActiveCategories(): Result<List<CategoryDto>> = Result.success(categories)

        override suspend fun fetchMyListings(): Result<List<ProductDto>> = Result.success(listings.toList())

        override suspend fun fetchMyListingsWithPhotos(): Result<SellerListingSnapshot> =
            Result.success(SellerListingSnapshot(listings.toList(), emptyMap()))

        override suspend fun fetchListingEditDetail(listingId: String): Result<SellerListingEditDetail?> =
            Result.success(listings.firstOrNull { it.listingId == listingId }?.let {
                SellerListingEditDetail(it, emptyList(), emptyList())
            })

        override suspend fun uploadListingPhoto(
            listingId: String,
            role: PhotoRole,
            bytes: ByteArray,
        ): Result<String> {
            if (role in failRoles) {
                return Result.failure(IllegalStateException("Koneksi terputus"))
            }
            return Result.success("listings/seller-1/$listingId/${role.dbValue}_test.jpg")
        }

        override suspend fun upsertListing(
            formState: SellerListingFormState,
            publish: Boolean,
        ): Result<ProductDto> {
            val saved = ProductDto(
                listingId = formState.listingId,
                sellerId = "seller-1",
                categoryId = formState.selectedCategory?.categoryId ?: "cat-1",
                title = formState.title,
                priceIdr = formState.priceIdr ?: 0,
                districtCode = formState.selectedDistrict.code,
                sizeLabel = formState.factorySize.label,
                sizeFilterCode = formState.factorySize.label.lowercase(),
                conditionCode = formState.condition.code,
                availabilityStatus = if (publish) AvailabilityStatus.AVAILABLE.dbValue else AvailabilityStatus.DRAFT.dbValue,
                moderationStatus = ModerationStatus.PENDING.dbValue,
            )
            listings.removeAll { it.listingId == saved.listingId }
            listings.add(0, saved)
            return Result.success(saved)
        }

        override suspend fun updateListingStatus(listingId: String, status: AvailabilityStatus): Result<Unit> {
            val index = listings.indexOfFirst { it.listingId == listingId }
            if (index >= 0) {
                listings[index] = listings[index].copy(availabilityStatus = status.dbValue)
            }
            return Result.success(Unit)
        }

        override suspend fun fetchIncomingOffers(): Result<List<SellerOfferItem>> = Result.success(offers.toList())

        override suspend fun acceptOfferAndLockListing(offerId: String): Result<String> {
            acceptedOfferIds.add(offerId)
            val idx = offers.indexOfFirst { it.offerId == offerId }
            if (idx >= 0) {
                val target = offers[idx]
                offers[idx] = target.copy(status = OfferStatus.ACCEPTED.dbValue)
                val pIdx = listings.indexOfFirst { it.listingId == target.listingId }
                if (pIdx >= 0) {
                    listings[pIdx] = listings[pIdx].copy(availabilityStatus = AvailabilityStatus.RESERVED.dbValue)
                }
            }
            return Result.success("agreement-1")
        }

        override suspend fun rejectOffer(offerId: String): Result<Unit> {
            val idx = offers.indexOfFirst { it.offerId == offerId }
            if (idx >= 0) {
                offers[idx] = offers[idx].copy(status = OfferStatus.REJECTED.dbValue)
            }
            return Result.success(Unit)
        }

        override suspend fun counterOffer(
            offer: SellerOfferItem,
            newAmountIdr: Int,
            newMeetingAt: String,
            newMeetingPlace: String,
        ): Result<Unit> = Result.success(Unit)

        override suspend fun fetchSellerOrders(): Result<List<SellerOrderItem>> = Result.success(orders.toList())

        override suspend fun completeCodOrder(agreementId: String): Result<Unit> {
            val idx = orders.indexOfFirst { it.agreementId == agreementId }
            if (idx >= 0) {
                orders[idx] = orders[idx].copy(status = CodStatus.COMPLETED.dbValue)
            }
            return Result.success(Unit)
        }

        override fun resolvePhotoUrl(pathOrUri: String?): String? = pathOrUri
    }
}
