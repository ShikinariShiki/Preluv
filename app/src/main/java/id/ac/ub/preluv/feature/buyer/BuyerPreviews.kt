package id.ac.ub.preluv.feature.buyer

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.CodAgreementDto
import id.ac.ub.preluv.core.model.CodStatus
import id.ac.ub.preluv.core.model.ConversationDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.FavoriteDto
import id.ac.ub.preluv.core.model.ListingMeasurementDto
import id.ac.ub.preluv.core.model.ListingPhotoDto
import id.ac.ub.preluv.core.model.MeasurementType
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.OfferDto
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.model.ProductDto
import id.ac.ub.preluv.core.model.PublicProfileDto
import id.ac.ub.preluv.ui.theme.PreLuvTheme

private val PreviewFlanel = ProductDto(
    listingId = "list-flanel-01",
    sellerId = "user-rizqi",
    categoryId = "cat-kemeja",
    title = "Kemeja Flanel Kotak Biru",
    description = "Katun flanel tebal lembut, kancing lengkap.",
    priceIdr = 45000,
    districtCode = DistrictOption.LOWOKWARU.code,
    sizeLabel = "M",
    sizeFilterCode = "m",
    conditionCode = "Baik",
    defectDescription = "Warna manset kiri sedikit pudar halus.",
    availabilityStatus = AvailabilityStatus.AVAILABLE.dbValue,
    moderationStatus = ModerationStatus.APPROVED.dbValue,
    swapEnabled = true,
)

private val PreviewSampleUiState = BuyerUiState(
    isAuthenticated = true,
    currentUserId = "user-bella",
    currentDisplayName = "Bella",
    currentDistrictCode = DistrictOption.LOWOKWARU.code,
    categories = listOf(
        CategoryDto("cat-atasan", "atasan", null, "Atasan", isActive = true),
        CategoryDto("cat-kemeja", "kemeja", null, "Kemeja", isActive = true),
        CategoryDto("cat-luaran", "jaket_luaran", null, "Jaket & Luaran", isActive = true),
    ),
    filteredCatalogItems = listOf(
        CatalogItem(
            product = PreviewFlanel,
            sellerName = "Rizqi",
            categoryLabel = "Kemeja",
            coverPhoto = null,
            photos = emptyList(),
            measurements = listOf(
                ListingMeasurementDto("m1", "list-flanel-01", MeasurementType.CHEST_WIDTH.dbValue, 54.0),
            ),
            isFavorited = true,
        ),
        CatalogItem(
            product = PreviewFlanel.copy(
                listingId = "list-denim-02",
                title = "Jaket Denim Washed",
                priceIdr = 85000,
                sizeLabel = "L",
                districtCode = DistrictOption.SUKUN.code,
            ),
            sellerName = "Dimas",
            categoryLabel = "Jaket & Luaran",
            coverPhoto = null,
            photos = emptyList(),
            measurements = emptyList(),
        ),
    ),
    selectedDetail = ItemDetail(
        product = PreviewFlanel,
        sellerProfile = PublicProfileDto("user-rizqi", "Rizqi", DistrictOption.LOWOKWARU.code),
        categoryLabel = "Kemeja",
        photos = listOf(
            ListingPhotoDto("p1", "list-flanel-01", "sample/front", PhotoRole.FRONT.dbValue, 0, true),
            ListingPhotoDto("p2", "list-flanel-01", "sample/defect", PhotoRole.DEFECT.dbValue, 3, false),
        ),
        measurements = listOf(
            ListingMeasurementDto("m1", "list-flanel-01", MeasurementType.CHEST_WIDTH.dbValue, 54.0),
            ListingMeasurementDto("m2", "list-flanel-01", MeasurementType.TOP_LENGTH.dbValue, 70.0),
        ),
        isFavorited = true,
        isOwnedByViewer = false,
        activeAgreement = null,
        existingConversationId = "conv-01",
    ),
    favorites = listOf(
        FavoriteItem(
            favorite = FavoriteDto("fav-1", "user-bella", "list-flanel-01"),
            product = PreviewFlanel,
            sellerName = "Rizqi",
            categoryLabel = "Kemeja",
            coverPhoto = null,
        ),
        FavoriteItem(
            favorite = FavoriteDto("fav-2", "user-bella", "list-kaos-06"),
            product = PreviewFlanel.copy(
                listingId = "list-kaos-06",
                title = "Kaos Oversize Abu",
                priceIdr = 35000,
                availabilityStatus = AvailabilityStatus.SOLD.dbValue,
            ),
            sellerName = "Dimas",
            categoryLabel = "Atasan",
            coverPhoto = null,
        ),
    ),
    activeChat = ChatThreadState(
        conversation = ConversationDto("conv-01", "list-flanel-01", "user-bella", "user-rizqi"),
        product = PreviewFlanel,
        sellerProfile = PublicProfileDto("user-rizqi", "Rizqi", DistrictOption.LOWOKWARU.code),
        coverPhoto = null,
        messages = listOf(
            ChatMessage("1", "1", "conv-01", "user-bella", "req-1", "Kak, kemejanya masih ada?", null),
            ChatMessage("2", "2", "conv-01", "user-rizqi", "req-2", "Masih ada kak, siap COD di UB.", null),
            ChatMessage(
                localId = "3",
                messageId = null,
                conversationId = "conv-01",
                senderId = "user-bella",
                clientRequestId = "req-3",
                body = "Bisa ketemu sore ini?",
                sentAt = null,
                sendStatus = MessageSendStatus.FAILED,
            ),
        ),
        offers = listOf(
            BuyerOffer(
                OfferDto(
                    offerId = "off-1",
                    conversationId = "conv-01",
                    listingId = "list-flanel-01",
                    proposedBy = "user-bella",
                    amountIdr = 40000,
                    meetingAt = "2026-11-28T08:00:00Z",
                    meetingPlace = "Gerbang Veteran UB",
                    status = OfferStatus.PENDING.dbValue,
                ),
            ),
        ),
        activeAgreement = null,
    ),
    selectedCod = CodSummary(
        agreement = CodAgreementDto(
            agreementId = "cod-01",
            offerId = "off-1",
            listingId = "list-flanel-01",
            buyerId = "user-bella",
            sellerId = "user-rizqi",
            agreedPriceIdr = 40000,
            meetingAt = "2026-11-28T08:00:00Z",
            meetingPlace = "Perpustakaan Pusat UB",
            status = CodStatus.ACTIVE.dbValue,
        ),
        product = PreviewFlanel,
        counterpartyName = "Rizqi",
        coverPhoto = null,
        isOverdueByClock = true,
    ),
)

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun PreviewBuyerCatalogLight() {
    PreLuvTheme(darkTheme = false) {
        BuyerCatalogScreen(
            uiState = PreviewSampleUiState,
            showAdminTab = false,
            resolvePhotoUrl = { null },
            onSearchQueryChange = {},
            onSelectCategory = {},
            onOpenFilterSheet = {},
            onResetFilters = {},
            onOpenTourGuide = {},
            onOpenFavorites = {},
            onOpenDetail = {},
            onToggleFavorite = {},
            onNavigateTab = {},
            onDismissFeedback = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun PreviewBuyerCatalogDark() {
    PreLuvTheme(darkTheme = true) {
        BuyerCatalogScreen(
            uiState = PreviewSampleUiState,
            showAdminTab = false,
            resolvePhotoUrl = { null },
            onSearchQueryChange = {},
            onSelectCategory = {},
            onOpenFilterSheet = {},
            onResetFilters = {},
            onOpenTourGuide = {},
            onOpenFavorites = {},
            onOpenDetail = {},
            onToggleFavorite = {},
            onNavigateTab = {},
            onDismissFeedback = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun PreviewBuyerDetailLight() {
    PreLuvTheme(darkTheme = false) {
        BuyerItemDetailScreen(
            listingId = "list-flanel-01",
            uiState = PreviewSampleUiState,
            resolvePhotoUrl = { null },
            onBack = {},
            onToggleFavorite = {},
            onOpenDefectPhoto = {},
            onOpenChat = {},
            onOpenOfferSheet = {},
            onOpenReportSheet = {},
            onOpenSwapPreview = {},
            onManageOwnListing = {},
            onDismissFeedback = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun PreviewBuyerChatDark() {
    PreLuvTheme(darkTheme = true) {
        BuyerChatScreen(
            uiState = PreviewSampleUiState,
            resolvePhotoUrl = { null },
            onBack = {},
            onInputChange = {},
            onSendMessage = {},
            onRetryMessage = {},
            onOpenOfferSheet = {},
            onCancelOffer = {},
            onOpenCodSummary = {},
            onOpenReportSheet = { _, _ -> },
            onDismissFeedback = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun PreviewBuyerCodLight() {
    PreLuvTheme(darkTheme = false) {
        BuyerCodSummaryScreen(
            agreementId = "cod-01",
            uiState = PreviewSampleUiState,
            resolvePhotoUrl = { null },
            onBack = {},
            onConfirmCompleted = {},
            onOpenCancelDialog = { _, _ -> },
            onOpenPaymentSim = {},
            onDismissFeedback = {},
        )
    }
}

