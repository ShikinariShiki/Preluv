package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.AvailabilityStatus
import id.ac.ub.preluv.core.model.OfferStatus
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Halaman **Tawaran Masuk** untuk Seller yang terhubung langsung ke tabel `offers`
 * dan RPC atomik `accept_offer_and_lock_listing` di Supabase.
 */
@Composable
fun SellerOffersScreen(
    onBack: () -> Unit,
    viewModel: SellerViewModel,
    modifier: Modifier = Modifier,
    onAcceptOffer: (SellerOfferItem) -> Unit = { offer -> viewModel.acceptOffer(offer.offerId) },
    onRejectOffer: (SellerOfferItem) -> Unit = { offer -> viewModel.rejectOffer(offer.offerId) },
) {
    val colors = PreLuvColors.current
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
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                PreLuvButton(
                    text = "Kembali ke Produk Saya",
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
                .padding(innerPadding)
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Header: Tombol Back Bundar + Judul Tengah
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.CenterStart)
                        .clickable { onBack() },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Text(
                    text = "Tawaran Masuk",
                    style = PreLuvTypography.ScreenTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = colors.textPrimary,
                )
            }

            // Feedback sukses atau error dari Supabase
            uiState.actionMessage?.let { msg ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFE7F5EE),
                    border = BorderStroke(1.dp, Color(0xFF9CD3B8)),
                ) {
                    Text(
                        text = msg,
                        style = PreLuvTypography.Caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = Color(0xFF0E6B50),
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            uiState.errorMessage?.let { err ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFDECEC),
                    border = BorderStroke(1.dp, Color(0xFFEFA5A5)),
                ) {
                    Text(
                        text = err,
                        style = PreLuvTypography.Caption.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = Color(0xFFB32626),
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Banner Kunci Otomatis Satu Kesepakatan (TRX-2)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Kunci Otomatis Satu Kesepakatan",
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Menerima satu tawaran langsung mengunci barang menjadi Dipesan dan menolak tawaran lain pada produk yang sama.",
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
                    CircularProgressIndicator(color = Color(0xFF0E6B50))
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
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Belum Ada Tawaran Masuk",
                                style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Tawaran COD dari pembeli di ruang chat akan muncul otomatis di halaman ini.",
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
                            onAccept = { onAcceptOffer(offer) },
                            onCounter = { counterTarget = offer },
                            onReject = { onRejectOffer(offer) },
                        )
                    }

                    if (historyOffers.isNotEmpty()) {
                        item(key = "offers_history_header") {
                            Text(
                                text = "Riwayat Tawaran",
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
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(
            width = if (isPending) 1.5.dp else 1.dp,
            color = if (isPending) Color(0xFF0E6B50) else colors.borderSubtle,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Info produk terkait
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
                    Text(
                        text = "Harga listing ${formatRupiah(offer.productPriceIdr)} • ${AvailabilityStatus.fromDb(offer.productAvailabilityStatus).labelId}",
                        style = PreLuvTypography.Caption.copy(fontSize = 12.sp),
                        color = colors.textSecondary,
                    )
                }
                PreLuvStatusPill(text = offerStatus.labelId, tone = statusTone)
            }

            // Header Pembeli
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6B4E3D)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = offer.buyerName.take(1).uppercase(),
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
                        color = Color.White,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = offer.buyerName,
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = colors.textPrimary,
                    )
                    OffersChip(text = offer.buyerDistrictLabel)
                }
            }

            // Nominal tawaran COD
            Text(
                text = "Tawaran COD ${formatRupiah(offer.amountIdr)}",
                style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                color = Color(0xFF0E6B50),
            )

            // Jadwal dan Lokasi COD
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OffersChip(text = offer.meetingAt)
                OffersChip(text = offer.meetingPlace)
            }

            if (isPending) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PreLuvButton(
                        text = "Terima",
                        onClick = onAccept,
                        enabled = !isSubmitting,
                        variant = PreLuvButtonVariant.Primary,
                        modifier = Modifier.weight(1.3f),
                    )
                    PreLuvButton(
                        text = "Ganti",
                        onClick = onCounter,
                        enabled = !isSubmitting,
                        variant = PreLuvButtonVariant.Outline,
                        modifier = Modifier.weight(1f),
                    )
                    PreLuvButton(
                        text = "Tolak",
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
    onDismiss: () -> Unit,
    onSubmit: (Int, String, String) -> Unit,
) {
    var priceText by remember(offer.offerId) { mutableStateOf(offer.amountIdr.toString()) }
    var meetingAtText by remember(offer.offerId) { mutableStateOf(offer.meetingAt) }
    var meetingPlaceText by remember(offer.offerId) { mutableStateOf(offer.meetingPlace) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Kirim Tawaran Balik") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter(Char::isDigit) },
                    label = { Text("Harga COD Baru (Rp)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = meetingAtText,
                    onValueChange = { meetingAtText = it },
                    label = { Text("Jadwal COD (ISO / Waktu)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = meetingPlaceText,
                    onValueChange = { meetingPlaceText = it },
                    label = { Text("Titik Temu COD") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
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
                Text("Kirim")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
    )
}

@Composable
private fun OffersChip(text: String) {
    Surface(
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = Color(0xFFE9EEF2),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = PreLuvTypography.Caption.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = Color(0xFF4C5D6A),
            )
        }
    }
}
