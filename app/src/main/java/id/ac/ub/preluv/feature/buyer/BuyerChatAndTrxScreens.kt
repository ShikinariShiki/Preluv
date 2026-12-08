package id.ac.ub.preluv.feature.buyer

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.CodStatus
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.ui.components.GlassCircleIconButton
import id.ac.ub.preluv.ui.components.LiquidGlassFloatingNav
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.components.PreLuvNavTab
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Tab Pesan: lists buyer's active chat threads and COD agreements using keyed LazyColumn.
 */
@Composable
fun BuyerChatListScreen(
    uiState: BuyerUiState,
    showAdminTab: Boolean,
    resolvePhotoUrl: (String) -> String?,
    onOpenThread: (String) -> Unit,
    onOpenCod: (String) -> Unit,
    onNavigateTab: (PreLuvNavTab) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            LiquidGlassFloatingNav(
                activeTab = PreLuvNavTab.Pesan,
                showAdminTab = showAdminTab,
                onTabSelected = onNavigateTab,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = PreLuvSpacing.Lg),
            contentPadding = PaddingValues(
                top = PreLuvSpacing.Md,
                bottom = innerPadding.calculateBottomPadding() + PreLuvSpacing.Lg,
            ),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            item(key = "chat_list_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.chatTitle,
                        style = PreLuvTypography.ScreenTitle,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "${uiState.chatThreads.size} chat",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Medium),
                        color = colors.textSecondary,
                    )
                }
            }

            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "chat_list_feedback") {
                    BuyerFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            if (uiState.agreements.isNotEmpty()) {
                item(key = "cod_section_title") {
                    Text(
                        text = "Kesepakatan COD",
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.textSecondary,
                    )
                }
                items(
                    items = uiState.agreements,
                    key = { "cod-${it.agreementId}" },
                ) { cod ->
                    val statusTone = codStatusTone(cod.effectiveStatus)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(PreLuvRadius.Card))
                            .clickable { onOpenCod(cod.agreementId) },
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Row(
                            modifier = Modifier.padding(PreLuvSpacing.Md),
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BuyerGarmentStageImage(
                                imageUrl = cod.coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                                title = cod.product.title,
                                cornerRadius = PreLuvRadius.Small,
                                modifier = Modifier.size(52.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = cod.product.title,
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = formatRupiah(cod.agreement.agreedPriceIdr),
                                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                    color = colors.actionPrimary,
                                )
                                Text(
                                    text = cod.agreement.meetingPlace,
                                    style = PreLuvTypography.Caption,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            PreLuvStatusPill(
                                text = cod.effectiveStatus.labelId,
                                tone = statusTone,
                            )
                        }
                    }
                }
            }

            item(key = "threads_section_title") {
                Text(
                    text = "Percakapan",
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.textSecondary,
                )
            }

            if (uiState.chatThreads.isEmpty()) {
                item(key = "chat_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Large),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Column(
                            modifier = Modifier.padding(PreLuvSpacing.Xl),
                            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        ) {
                            Text(
                                text = strings.chatEmptyTitle,
                                style = PreLuvTypography.SectionTitle,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = strings.chatEmptyBody,
                                style = PreLuvTypography.Body,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.chatThreads,
                    key = { it.conversationId },
                ) { thread ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(PreLuvRadius.Large))
                            .clickable { onOpenThread(thread.conversationId) },
                        shape = RoundedCornerShape(PreLuvRadius.Large),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Row(
                            modifier = Modifier.padding(PreLuvSpacing.Md),
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BuyerGarmentStageImage(
                                imageUrl = thread.coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                                title = thread.product.title,
                                cornerRadius = PreLuvRadius.Small,
                                modifier = Modifier.size(56.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = thread.sellerName,
                                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = formatRupiah(thread.product.priceIdr),
                                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                        color = colors.actionPrimary,
                                    )
                                }
                                Text(
                                    text = thread.product.title,
                                    style = PreLuvTypography.Caption,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!thread.lastMessageBody.isNullOrBlank()) {
                                    Text(
                                        text = thread.lastMessageBody,
                                        style = PreLuvTypography.Caption,
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 6: CHAT-1..3 Ruang Chat
 * iOS 26 floating glass top header, sticky top garment summary card, keyed two-way bubbles,
 * inline OfferCard, failed-send retry banner reusing client_request_id, and floating composer pill.
 */
@Composable
fun BuyerChatScreen(
    uiState: BuyerUiState,
    resolvePhotoUrl: (String) -> String?,
    onBack: () -> Unit,
    onInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    onRetryMessage: (String) -> Unit,
    onOpenOfferSheet: () -> Unit,
    onCancelOffer: (String) -> Unit,
    onOpenCodSummary: (String) -> Unit,
    onOpenReportSheet: (listingId: String, title: String) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val thread = uiState.activeChat
    val currentUserId = uiState.currentUserId

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
            ) {
                // iOS 26 floating glass chat header: < | Center Glass Pill | Right Action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassCircleIconButton(
                        icon = PreLuvHairlineIcons.ArrowLeft,
                        contentDescription = PreLuvStrings.current.back,
                        onClick = onBack,
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        shadowElevation = 4.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val sellerName = thread?.sellerProfile?.displayName ?: "Penjual"
                            BuyerAvatarCircle(displayName = sellerName, size = 28.dp)
                            Column {
                                Text(
                                    text = sellerName,
                                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = DistrictOption.displayLabel(thread?.product?.districtCode),
                                    style = PreLuvTypography.Caption,
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    GlassCircleIconButton(
                        icon = Icons.Outlined.Flag,
                        contentDescription = "Laporkan",
                        onClick = {
                            if (thread != null) {
                                onOpenReportSheet(thread.listingId, thread.product.title)
                            }
                        },
                    )
                }

                // CHAT-1 Sticky garment summary card
                if (thread != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Row(
                            modifier = Modifier.padding(PreLuvSpacing.Sm),
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BuyerGarmentStageImage(
                                imageUrl = thread.coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                                title = thread.product.title,
                                cornerRadius = PreLuvRadius.Small,
                                modifier = Modifier.size(46.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = thread.product.title,
                                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = formatRupiah(thread.product.priceIdr),
                                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                    color = colors.actionPrimary,
                                )
                            }
                            val activeAgreement = thread.activeAgreement
                            if (activeAgreement != null) {
                                Surface(
                                    onClick = { onOpenCodSummary(activeAgreement.agreementId) },
                                    modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.actionPrimary,
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "Lihat COD",
                                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                            color = colors.actionPrimaryFg,
                                        )
                                    }
                                }
                            } else {
                                val canOffer = thread.availabilityStatus == AvailabilityStatus.AVAILABLE
                                Surface(
                                    onClick = { if (canOffer) onOpenOfferSheet() },
                                    modifier = Modifier.defaultMinSize(minHeight = 40.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (canOffer) colors.inkDark else colors.statusClosedBg,
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = if (canOffer) "Tawar" else thread.availabilityStatus.labelId,
                                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                            color = if (canOffer) colors.inkDarkFg else colors.statusClosedFg,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Floating composer pill matching Figma Page 03 Row 3 Screen 1
            Surface(
                color = colors.background,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding(),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    shadowElevation = 4.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GlassCircleIconButton(
                            icon = PreLuvHairlineIcons.PlusCircle,
                            contentDescription = PreLuvStrings.current.makeOffer,
                            onClick = onOpenOfferSheet,
                            size = 42.dp,
                        )
                        OutlinedTextField(
                            value = uiState.chatInputText,
                            onValueChange = onInputChange,
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                Text(
                                    text = "Tulis pesan ke penjual...",
                                    style = PreLuvTypography.Body,
                                    color = colors.textSecondary,
                                )
                            },
                            singleLine = true,
                            textStyle = PreLuvTypography.Body.copy(color = colors.textPrimary),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                cursorColor = colors.actionPrimary,
                            ),
                        )
                        Surface(
                            onClick = onSendMessage,
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.actionPrimary,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = "Kirim Pesan",
                                    tint = colors.actionPrimaryFg,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (thread == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (uiState.isLoading) "Memuat ruang chat..." else "Percakapan tidak ditemukan.",
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
            }
            return@Scaffold
        }

        val listState = rememberLazyListState()
        val totalListItems = thread.messages.size + thread.offers.size + (if (uiState.isSellerTyping) 1 else 0)
        LaunchedEffect(totalListItems) {
            if (totalListItems > 0) {
                listState.animateScrollToItem(totalListItems - 1)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = PreLuvSpacing.Lg),
            contentPadding = PaddingValues(vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                item(key = "chat_feedback") {
                    BuyerFeedbackBanner(
                        message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                        isError = uiState.errorMessage != null,
                        onDismiss = onDismissFeedback,
                    )
                }
            }

            items(
                items = thread.messages,
                key = { "msg-${it.localId}" },
            ) { msg ->
                val isMine = (currentUserId != null && msg.senderId == currentUserId) ||
                    msg.senderId == thread.conversation.buyerId
                if (msg.sendStatus == MessageSendStatus.FAILED) {
                    FailedChatBubble(
                        message = msg,
                        onRetry = { onRetryMessage(msg.localId) },
                    )
                } else {
                    TwoWayChatBubble(
                        message = msg,
                        isMine = isMine,
                        counterpartyName = thread.sellerProfile?.displayName ?: "Penjual",
                    )
                }
            }

            items(
                items = thread.offers,
                key = { "off-${it.offerId}" },
            ) { offerItem ->
                InlineOfferCard(
                    offerItem = offerItem,
                    activeAgreementId = thread.activeAgreement?.agreementId,
                    isListingAvailable = thread.availabilityStatus == AvailabilityStatus.AVAILABLE,
                    onCounterOffer = onOpenOfferSheet,
                    onCancelOffer = { onCancelOffer(offerItem.offerId) },
                    onOpenCodSummary = onOpenCodSummary,
                )
            }

            if (uiState.isSellerTyping) {
                item(key = "seller_typing_indicator") {
                    SellerTypingBubble(
                        counterpartyName = thread.sellerProfile?.displayName ?: "Penjual",
                    )
                }
            }
        }
    }
}

@Composable
private fun SellerTypingBubble(
    counterpartyName: String,
) {
    val colors = PreLuvColors.current
    val transition = rememberInfiniteTransition(label = "seller_typing_transition")
    val dotOffsets = listOf(0, 150, 300).map { delayMs ->
        transition.animateFloat(
            initialValue = 0f,
            targetValue = -5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 480, delayMillis = delayMs),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "typing_dot_$delayMs",
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        BuyerAvatarCircle(displayName = counterpartyName, size = 28.dp)
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = 4.dp,
                bottomEnd = 18.dp,
            ),
            color = colors.chatIn,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dotOffsets.forEach { offsetState ->
                    Box(
                        modifier = Modifier
                            .offset(y = offsetState.value.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colors.chatInFg.copy(alpha = 0.72f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun TwoWayChatBubble(
    message: ChatMessage,
    isMine: Boolean,
    counterpartyName: String,
) {
    val colors = PreLuvColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!isMine) {
            BuyerAvatarCircle(displayName = counterpartyName, size = 28.dp)
            Spacer(modifier = Modifier.width(8.dp))
        }
        Surface(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp,
            ),
            color = if (isMine) colors.chatOut else colors.chatIn,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = message.body,
                    style = PreLuvTypography.Body,
                    color = if (isMine) colors.chatOutFg else colors.chatInFg,
                )
                if (message.sendStatus == MessageSendStatus.SENDING) {
                    Text(
                        text = "Mengirim...",
                        style = PreLuvTypography.Caption,
                        color = colors.chatOutFg.copy(alpha = 0.78f),
                    )
                }
            }
        }
    }
}

@Composable
private fun FailedChatBubble(
    message: ChatMessage,
    onRetry: () -> Unit,
) {
    val colors = PreLuvColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 280.dp),
            shape = RoundedCornerShape(18.dp),
            color = colors.statusErrorBg,
            border = BorderStroke(1.dp, colors.statusErrorFg.copy(alpha = 0.45f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = "Gagal kirim",
                    tint = colors.statusErrorFg,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = message.body,
                    style = PreLuvTypography.Body,
                    color = colors.statusErrorFg,
                )
            }
        }
        Surface(
            onClick = onRetry,
            modifier = Modifier.defaultMinSize(minHeight = 38.dp),
            shape = RoundedCornerShape(8.dp),
            color = colors.statusErrorBg,
            border = BorderStroke(1.dp, colors.statusErrorFg),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = null,
                    tint = colors.statusErrorFg,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Kirim Ulang",
                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                    color = colors.statusErrorFg,
                )
            }
        }
    }
}

@Composable
private fun InlineOfferCard(
    offerItem: BuyerOffer,
    activeAgreementId: String?,
    isListingAvailable: Boolean,
    onCounterOffer: () -> Unit,
    onCancelOffer: () -> Unit,
    onOpenCodSummary: (String) -> Unit,
) {
    val colors = PreLuvColors.current
    val offer = offerItem.offer
    val status = offerItem.status
    val tone = when (status) {
        OfferStatus.ACCEPTED,
        OfferStatus.COMPLETED,
        -> PreLuvStatusTone.Available
        OfferStatus.PENDING -> PreLuvStatusTone.Pending
        OfferStatus.REJECTED,
        OfferStatus.CANCELLED,
        -> PreLuvStatusTone.Rejected
        OfferStatus.SUPERSEDED -> PreLuvStatusTone.Closed
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PreLuvRadius.Large),
        color = colors.surface,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (status == OfferStatus.ACCEPTED) colors.actionPrimary else colors.borderSubtle,
        ),
    ) {
        Column(
            modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tawaran COD",
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                PreLuvStatusPill(text = status.labelId, tone = tone)
            }
            Text(
                text = formatRupiah(offer.amountIdr),
                style = PreLuvTypography.Price,
                color = colors.actionPrimary,
            )
            Text(
                text = "${offer.meetingPlace} · ${formatCodTimestamp(offer.meetingAt)}",
                style = PreLuvTypography.Caption,
                color = colors.textSecondary,
            )

            when (status) {
                OfferStatus.ACCEPTED -> {
                    if (activeAgreementId != null) {
                        PreLuvButton(
                            text = "Lihat Ringkasan COD",
                            onClick = { onOpenCodSummary(activeAgreementId) },
                            variant = PreLuvButtonVariant.Primary,
                            fillMaxWidth = true,
                        )
                    }
                }
                OfferStatus.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        if (isListingAvailable) {
                            PreLuvButton(
                                text = "Tawar Ulang",
                                onClick = onCounterOffer,
                                variant = PreLuvButtonVariant.Secondary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        PreLuvButton(
                            text = "Batalkan",
                            onClick = onCancelOffer,
                            variant = PreLuvButtonVariant.Outline,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                else -> Unit
            }
        }
    }
}

/**
 * Screen 7: TRX-1..3 Ringkasan COD
 * Shows agreed price, meeting time/place, campus map preview, and 'Lewat Jadwal' without auto-completing.
 */
@Composable
fun BuyerCodSummaryScreen(
    agreementId: String,
    uiState: BuyerUiState,
    resolvePhotoUrl: (String) -> String?,
    onBack: () -> Unit,
    onConfirmCompleted: (String) -> Unit,
    onOpenCancelDialog: (agreementId: String, title: String) -> Unit,
    onOpenPaymentSim: (CodSummary) -> Unit,
    onDismissFeedback: () -> Unit,
) {
    val colors = PreLuvColors.current
    val summary = uiState.selectedCod?.takeIf { it.agreementId == agreementId }
        ?: uiState.agreements.firstOrNull { it.agreementId == agreementId }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BuyerTopHeader(
                title = "Ringkasan COD",
                onBack = onBack,
                trailingContent = {
                    if (summary != null) {
                        PreLuvStatusPill(
                            text = summary.effectiveStatus.labelId,
                            tone = codStatusTone(summary.effectiveStatus),
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (summary != null) {
                val isOpen = summary.effectiveStatus == CodStatus.ACTIVE ||
                    summary.effectiveStatus == CodStatus.OVERDUE
                Surface(
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        if (isOpen) {
                            PreLuvButton(
                                text = "Konfirmasi Selesai",
                                onClick = { onConfirmCompleted(summary.agreementId) },
                                variant = PreLuvButtonVariant.Primary,
                                fillMaxWidth = true,
                                loading = uiState.isSubmitting,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        ) {
                            PreLuvButton(
                                text = "Simulasi Bayar",
                                onClick = { onOpenPaymentSim(summary) },
                                variant = PreLuvButtonVariant.Outline,
                                modifier = Modifier.weight(1f),
                            )
                            if (isOpen) {
                                PreLuvButton(
                                    text = "Batalkan COD",
                                    onClick = {
                                        onOpenCancelDialog(summary.agreementId, summary.product.title)
                                    },
                                    variant = PreLuvButtonVariant.DangerSoft,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (summary == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Ringkasan COD tidak tersedia.",
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.ScreenMargin),
        ) {
            if (uiState.feedbackMessage != null || uiState.errorMessage != null) {
                BuyerFeedbackBanner(
                    message = uiState.errorMessage ?: uiState.feedbackMessage.orEmpty(),
                    isError = uiState.errorMessage != null,
                    onDismiss = onDismissFeedback,
                )
            }

            if (summary.effectiveStatus == CodStatus.OVERDUE) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.statusReservedBg,
                ) {
                    Row(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = colors.statusReservedFg,
                        )
                        Text(
                            text = "Lewat Jadwal: Transaksi tidak diselesaikan otomatis. Konfirmasi setelah bertemu atau batalkan bila tidak jadi.",
                            style = PreLuvTypography.Caption,
                            color = colors.statusReservedFg,
                        )
                    }
                }
            }

            // Campus meeting map illustration card matching Figma Page 03 Row 3 Screen 2
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Large),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.Md),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
                            .clip(RoundedCornerShape(PreLuvRadius.Card))
                            .background(colors.stage),
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            // Stylized campus blocks and meeting route
                            drawRect(
                                color = colors.actionSelected,
                                topLeft = Offset(w * 0.08f, h * 0.14f),
                                size = Size(w * 0.28f, h * 0.28f),
                            )
                            drawRect(
                                color = colors.actionSelected,
                                topLeft = Offset(w * 0.62f, h * 0.52f),
                                size = Size(w * 0.28f, h * 0.32f),
                            )
                            drawLine(
                                color = colors.actionPrimary,
                                start = Offset(w * 0.22f, h * 0.68f),
                                end = Offset(w * 0.72f, h * 0.34f),
                                strokeWidth = 3.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                            )
                            drawCircle(
                                color = colors.actionPrimary,
                                radius = 8.dp.toPx(),
                                center = Offset(w * 0.72f, h * 0.34f),
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(PreLuvSpacing.Sm),
                            shape = RoundedCornerShape(8.dp),
                            color = colors.inkDark,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = PreLuvHairlineIcons.MapPin,
                                    contentDescription = null,
                                    tint = colors.inkDarkFg,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = summary.agreement.meetingPlace,
                                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                    color = colors.inkDarkFg,
                                )
                            }
                        }
                    }

                    Text(
                        text = formatCodTimestamp(summary.agreement.meetingAt),
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Detail titik temu COD hanya terlihat oleh pembeli dan penjual transaksi ini.",
                        style = PreLuvTypography.Caption,
                        color = colors.textSecondary,
                    )
                }
            }

            // Agreed garment + price card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Large),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Row(
                    modifier = Modifier.padding(PreLuvSpacing.Md),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BuyerGarmentStageImage(
                        imageUrl = summary.coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                        title = summary.product.title,
                        cornerRadius = PreLuvRadius.Small,
                        modifier = Modifier.size(width = 60.dp, height = 72.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = summary.product.title,
                            style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = formatRupiah(summary.agreement.agreedPriceIdr),
                            style = PreLuvTypography.Price,
                            color = colors.actionPrimary,
                        )
                        Text(
                            text = "${summary.counterpartyName} · ${summary.product.sizeLabel}",
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            // Transaction steps checklist
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Large),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Text(
                        text = "Tahap COD Aman",
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                    )
                    listOf(
                        "Harga dan titik temu COD sudah disepakati bersama",
                        "Periksa langsung jahitan, ukuran, dan kondisi saat bertemu",
                        "Ketuk Konfirmasi Selesai setelah barang diterima",
                    ).forEach { step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = PreLuvHairlineIcons.Check,
                                contentDescription = null,
                                tint = colors.actionPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = step,
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Screen 8: SWAP-1 Tukar Tambah [Simulasi Pasca-PAM]
 * Side-by-side comparison of target seller garment and buyer's selected candidate with calculated rupiah difference.
 */
@Composable
fun BuyerSwapScreen(
    targetListingId: String,
    uiState: BuyerUiState,
    resolvePhotoUrl: (String) -> String?,
    onBack: () -> Unit,
    onSelectCandidate: (String) -> Unit,
    onSendProposalToChat: (String) -> Unit,
) {
    val colors = PreLuvColors.current
    val targetItem = uiState.allCatalogItems.firstOrNull { it.listingId == targetListingId }
    val selectedCandidate = uiState.swapCandidates.firstOrNull {
        it.listingId == uiState.selectedSwapCandidateId
    } ?: uiState.swapCandidates.firstOrNull()

    Scaffold(
        containerColor = colors.background,
        topBar = {
            BuyerTopHeader(
                title = "Tukar Tambah",
                onBack = onBack,
                trailingContent = {
                    PreLuvStatusPill(
                        text = "Simulasi Pasca-PAM",
                        tone = PreLuvStatusTone.Reserved,
                    )
                },
            )
        },
        bottomBar = {
            Surface(
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
                ) {
                    PreLuvButton(
                        text = "Kirim Usulan ke Chat",
                        onClick = { onSendProposalToChat(targetListingId) },
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                        loading = uiState.isSubmitting,
                        leadingIcon = Icons.Outlined.Handshake,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.ScreenMargin),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
            ) {
                SwapComparisonCard(
                    badgeLabel = "Barang Penjual",
                    title = targetItem?.product?.title ?: uiState.selectedDetail?.product?.title ?: "Pakaian Target",
                    priceIdr = targetItem?.product?.priceIdr ?: uiState.selectedDetail?.product?.priceIdr ?: 45000,
                    sizeLabel = targetItem?.product?.sizeLabel ?: uiState.selectedDetail?.product?.sizeLabel ?: "M",
                    imageUrl = targetItem?.coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                    highlighted = false,
                    modifier = Modifier.weight(1f),
                )
                SwapComparisonCard(
                    badgeLabel = "Pakaianmu",
                    title = selectedCandidate?.title ?: "Pilih Pakaian",
                    priceIdr = selectedCandidate?.priceIdr ?: 0,
                    sizeLabel = selectedCandidate?.sizeLabel ?: "-",
                    imageUrl = selectedCandidate?.coverPhoto?.let { resolvePhotoUrl(it.objectPath) },
                    highlighted = true,
                    modifier = Modifier.weight(1f),
                )
            }

            if (uiState.swapCandidates.isNotEmpty()) {
                Text(
                    text = "Pilih Pakaian Penukar",
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    items(
                        items = uiState.swapCandidates,
                        key = { it.listingId },
                    ) { cand ->
                        BuyerFilterChip(
                            label = cand.title,
                            selected = cand.listingId == selectedCandidate?.listingId,
                            onClick = { onSelectCandidate(cand.listingId) },
                            solidEmeraldWhenSelected = true,
                        )
                    }
                }
            }

            val targetPrice = targetItem?.product?.priceIdr ?: uiState.selectedDetail?.product?.priceIdr ?: 45000
            val candPrice = selectedCandidate?.priceIdr ?: 0
            val diff = targetPrice - candPrice
            val diffLabel = when {
                diff > 0 -> "Pembeli tambah ${formatRupiah(diff)}"
                diff < 0 -> "Penjual tambah ${formatRupiah(-diff)}"
                else -> "Setara Rp0"
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(PreLuvRadius.Large),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(PreLuvSpacing.ScreenMargin),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    Text(
                        text = "Selisih Nilai Tukar",
                        style = PreLuvTypography.Caption,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = diffLabel,
                        style = PreLuvTypography.Price,
                        color = colors.actionPrimary,
                    )
                    Text(
                        text = "Simulasi Pasca-PAM · Usulan masuk ke Ruang Chat",
                        style = PreLuvTypography.Caption,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SwapComparisonCard(
    badgeLabel: String,
    title: String,
    priceIdr: Int,
    sizeLabel: String,
    imageUrl: String?,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(PreLuvRadius.Large),
        color = if (highlighted) colors.actionSelected else colors.surface,
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) colors.actionPrimary else colors.borderSubtle,
        ),
    ) {
        Column(
            modifier = Modifier.padding(PreLuvSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
        ) {
            Text(
                text = badgeLabel,
                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                color = if (highlighted) colors.actionSelectedFg else colors.textSecondary,
            )
            BuyerGarmentStageImage(
                imageUrl = imageUrl,
                title = title,
                cornerRadius = PreLuvRadius.Card,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp),
            )
            Text(
                text = title,
                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatRupiah(priceIdr),
                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                color = colors.actionPrimary,
            )
            Text(
                text = "Ukuran $sizeLabel",
                style = PreLuvTypography.Caption,
                color = colors.textSecondary,
            )
        }
    }
}

private fun codStatusTone(status: CodStatus): PreLuvStatusTone = when (status) {
    CodStatus.ACTIVE -> PreLuvStatusTone.Available
    CodStatus.OVERDUE -> PreLuvStatusTone.Reserved
    CodStatus.COMPLETED -> PreLuvStatusTone.Sold
    CodStatus.CANCELLED -> PreLuvStatusTone.Rejected
}
