package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.components.PreLuvTextField
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography

@Composable
fun SellerOffersScreen(
    onBack: () -> Unit,
    viewModel: SellerViewModel,
    modifier: Modifier = Modifier,
    onAcceptOffer: (SellerOfferItem) -> Unit = { offer -> viewModel.acceptOffer(offer.offerId) },
    onRejectOffer: (SellerOfferItem) -> Unit = { offer -> viewModel.rejectOffer(offer.offerId) },
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN

    val uiState by viewModel.uiState.collectAsState()
    var counterTarget by remember { mutableStateOf<SellerOfferItem?>(null) }

    val pendingOffers = uiState.incomingOffers.filter {
        it.status.equals(OfferStatus.PENDING.dbValue, ignoreCase = true)
    }
    val historyOffers = uiState.incomingOffers.filterNot {
        it.status.equals(OfferStatus.PENDING.dbValue, ignoreCase = true)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                PreLuvButton(
                    text = if (isEn) "Back to My Shop" else "Kembali ke Toko Saya",
                    onClick = onBack,
                    variant = PreLuvButtonVariant.Outline,
                    fillMaxWidth = true,
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            SellerTopHeader(
                title = strings.sellerOffers,
                onBack = onBack,
            )

            uiState.actionMessage?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.actionSelected,
                    border = BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = msg,
                        style = PreLuvTypography.Caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = colors.actionSelectedFg,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            uiState.errorMessage?.let { err ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.statusErrorBg,
                    border = BorderStroke(1.dp, colors.statusErrorFg.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = err,
                        style = PreLuvTypography.Caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = colors.statusErrorFg,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Lock rule notice
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = PreLuvHairlineIcons.Lock,
                        contentDescription = null,
                        tint = colors.actionPrimary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isEn) "Single Active Deal Lock" else "Kunci Otomatis Satu Kesepakatan",
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = if (isEn) {
                                "Accepting one offer reserves the item and declines competing offers automatically."
                            } else {
                                "Menerima satu tawaran langsung mengunci barang menjadi Dipesan dan menolak tawaran lain pada produk yang sama."
                            },
                            style = PreLuvTypography.Caption.copy(fontSize = 12.sp, lineHeight = 17.sp),
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            if (uiState.isLoading && uiState.incomingOffers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = colors.actionPrimary)
                }
            } else if (uiState.incomingOffers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (isEn) "No Incoming Offers Yet" else "Belum Ada Tawaran Masuk",
                                style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = if (isEn) {
                                    "COD offers sent by buyers in chat will appear here."
                                } else {
                                    "Tawaran COD dari pembeli di ruang chat akan tampil di halaman ini."
                                },
                                style = PreLuvTypography.Caption.copy(fontSize = 13.sp),
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = pendingOffers,
                        key = { it.offerId },
                    ) { offer ->
                        SellerOfferCard(
                            offer = offer,
                            isSubmitting = uiState.isSubmittingAction,
                            isEn = isEn,
                            onAccept = { onAcceptOffer(offer) },
                            onCounter = { counterTarget = offer },
                            onReject = { onRejectOffer(offer) },
                        )
                    }

                    if (historyOffers.isNotEmpty()) {
                        item(key = "offers_history_header") {
                            Text(
                                text = if (isEn) "Offer History" else "Riwayat Tawaran",
                                style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                                color = colors.textSecondary,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        items(
                            items = historyOffers,
                            key = { it.offerId },
                        ) { offer ->
                            SellerOfferCard(
                                offer = offer,
                                isSubmitting = uiState.isSubmittingAction,
                                isEn = isEn,
                                onAccept = {},
                                onCounter = {},
                                onReject = {},
                            )
                        }
                    }
                }
            }
        }
    }

    counterTarget?.let { target ->
        SellerCounterOfferDialog(
            offer = target,
            isEn = isEn,
            onDismiss = { counterTarget = null },
            onSubmit = { amount, meetingAt, place ->
                viewModel.counterOffer(target, amount, meetingAt, place)
                counterTarget = null
            },
        )
    }
}

@Composable
private fun SellerOfferCard(
    offer: SellerOfferItem,
    isSubmitting: Boolean,
    isEn: Boolean,
    onAccept: () -> Unit,
    onCounter: () -> Unit,
    onReject: () -> Unit,
) {
    val colors = PreLuvColors.current
    val isPending = offer.status.equals(OfferStatus.PENDING.dbValue, ignoreCase = true)
    val offerStatus = OfferStatus.fromDb(offer.status)
    val statusTone = when (offerStatus) {
        OfferStatus.ACCEPTED, OfferStatus.COMPLETED -> PreLuvStatusTone.Available
        OfferStatus.PENDING -> PreLuvStatusTone.Reserved
        else -> PreLuvStatusTone.Rejected
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(
            width = if (isPending) 1.5.dp else 1.dp,
            color = if (isPending) colors.actionPrimary else colors.borderSubtle,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = offer.productTitle,
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                        color = colors.textPrimary,
                    )
                    SellerInlineMetaText(
                        parts = listOf(
                            "${if (isEn) "Listed" else "Harga listing"} ${formatRupiah(offer.productPriceIdr)}",
                            AvailabilityStatus.fromDb(offer.productAvailabilityStatus).labelId,
                        ),
                    )
                }
                PreLuvStatusPill(text = offerStatus.labelId, tone = statusTone)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.actionSelected),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = offer.buyerName.take(1).uppercase(),
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = colors.actionSelectedFg,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = offer.buyerName,
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = colors.textPrimary,
                    )
                    SellerInlineMetaText(parts = listOf(offer.buyerDistrictLabel))
                }
            }

            Text(
                text = "${if (isEn) "COD Offer" else "Tawaran COD"} ${formatRupiah(offer.amountIdr)}",
                style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold, fontSize = 17.sp),
                color = colors.actionPrimary,
            )

            SellerInlineMetaText(
                parts = listOf(offer.meetingAt, offer.meetingPlace),
            )

            if (isPending) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PreLuvButton(
                        text = if (isEn) "Accept" else "Terima",
                        onClick = onAccept,
                        enabled = !isSubmitting,
                        variant = PreLuvButtonVariant.Primary,
                        modifier = Modifier.weight(1.25f),
                    )
                    PreLuvButton(
                        text = if (isEn) "Counter" else "Ganti",
                        onClick = onCounter,
                        enabled = !isSubmitting,
                        variant = PreLuvButtonVariant.Outline,
                        modifier = Modifier.weight(1f),
                    )
                    PreLuvButton(
                        text = if (isEn) "Decline" else "Tolak",
                        onClick = onReject,
                        enabled = !isSubmitting,
                        variant = PreLuvButtonVariant.DangerSoft,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun SellerCounterOfferDialog(
    offer: SellerOfferItem,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Int, String, String) -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    var priceText by remember(offer.offerId) { mutableStateOf(offer.amountIdr.toString()) }
    var meetingAtText by remember(offer.offerId) { mutableStateOf(offer.meetingAt) }
    var meetingPlaceText by remember(offer.offerId) { mutableStateOf(offer.meetingPlace) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Text(
                text = if (isEn) "Send Counter Offer" else "Kirim Tawaran Balik",
                style = PreLuvTypography.SectionTitle,
                color = colors.textPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PreLuvTextField(
                    label = if (isEn) "New COD Price (Rp)" else "Harga COD Baru (Rp)",
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    placeholder = "45000",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                PreLuvTextField(
                    label = if (isEn) "Meetup Time" else "Jadwal COD",
                    value = meetingAtText,
                    onValueChange = { meetingAtText = it },
                    placeholder = "16:00 WIB",
                )
                PreLuvTextField(
                    label = if (isEn) "Meetup Spot" else "Titik Temu COD",
                    value = meetingPlaceText,
                    onValueChange = { meetingPlaceText = it },
                    placeholder = "Gerbang Veteran UB",
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = priceText.toIntOrNull() ?: return@TextButton
                    if (amount > 0 && meetingPlaceText.isNotBlank()) {
                        onSubmit(amount, meetingAtText.trim(), meetingPlaceText.trim())
                    }
                },
            ) {
                Text(
                    text = if (isEn) "Send" else "Kirim",
                    color = colors.actionPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = strings.cancel,
                    color = colors.textSecondary,
                )
            }
        },
    )
}
