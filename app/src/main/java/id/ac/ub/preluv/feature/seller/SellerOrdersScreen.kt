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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.CodStatus
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography

@Composable
fun SellerOrdersScreen(
    onBack: () -> Unit,
    viewModel: SellerViewModel,
    modifier: Modifier = Modifier,
    onViewOffers: () -> Unit = {},
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            SellerTopHeader(
                title = strings.sellerOrders,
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

            if (uiState.isLoading && uiState.codOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = colors.actionPrimary)
                }
            } else if (uiState.codOrders.isEmpty()) {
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
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = if (isEn) "No Active COD Orders" else "Belum Ada Pesanan COD Aktif",
                                style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = if (isEn) {
                                    "Once you accept a buyer's COD offer, meetup details appear here and the item locks automatically."
                                } else {
                                    "Setelah menerima tawaran COD dari pembeli, detail pertemuan tampil di sini dan barang otomatis terkunci."
                                },
                                style = PreLuvTypography.Caption.copy(fontSize = 13.sp),
                                color = colors.textSecondary,
                            )
                            PreLuvButton(
                                text = if (isEn) "View Incoming Offers" else "Lihat Tawaran Masuk",
                                onClick = onViewOffers,
                                variant = PreLuvButtonVariant.Primary,
                                fillMaxWidth = true,
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(
                        items = uiState.codOrders,
                        key = { it.agreementId },
                    ) { order ->
                        SellerOrderCard(
                            order = order,
                            isSubmitting = uiState.isSubmittingAction,
                            isEn = isEn,
                            onCompleteCod = { viewModel.completeCodOrder(order.agreementId) },
                            onViewOffers = onViewOffers,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerOrderCard(
    order: SellerOrderItem,
    isSubmitting: Boolean,
    isEn: Boolean,
    onCompleteCod: () -> Unit,
    onViewOffers: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val codStatus = CodStatus.fromDb(order.status)
    val isActiveCod = codStatus == CodStatus.ACTIVE || codStatus == CodStatus.OVERDUE
    val statusTone = when (codStatus) {
        CodStatus.ACTIVE, CodStatus.OVERDUE -> PreLuvStatusTone.Reserved
        CodStatus.COMPLETED -> PreLuvStatusTone.Sold
        CodStatus.CANCELLED -> PreLuvStatusTone.Rejected
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.borderSubtle),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.stage),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!order.coverPhotoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = order.coverPhotoUrl,
                            contentDescription = order.productTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            text = order.productTitle.take(2).uppercase(),
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold),
                            color = colors.textSecondary,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = order.productTitle,
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = formatRupiah(order.agreedPriceIdr),
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                        color = colors.actionPrimary,
                    )
                    SellerInlineMetaText(
                        parts = listOf(
                            order.productDistrictLabel,
                            "COD ${order.buyerName}",
                        ),
                    )
                }

                PreLuvStatusPill(
                    text = if (isActiveCod) strings.listingReserved else codStatus.labelId,
                    tone = statusTone,
                )
            }
        }

        if (isActiveCod) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.statusReservedBg,
                border = BorderStroke(1.dp, colors.statusReservedFg.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = PreLuvHairlineIcons.Lock,
                        contentDescription = null,
                        tint = colors.statusReservedFg,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isEn) "Locked During Active COD" else "Terkunci Selama COD Aktif",
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = colors.statusReservedFg,
                        )
                        Text(
                            text = if (isEn) {
                                "Price, sizing, condition, and archiving cannot be changed while COD is active."
                            } else {
                                "Harga, ukuran, kondisi, dan arsip tidak dapat diubah selama kesepakatan COD berlangsung."
                            },
                            style = PreLuvTypography.Caption.copy(fontSize = 12.sp, lineHeight = 17.sp),
                            color = colors.textPrimary,
                        )
                    }
                }
            }
        }

        DetailAttributeRow(
            label = if (isEn) "Agreed Price" else "Harga Sepakat",
            value = formatRupiah(order.agreedPriceIdr),
        )
        DetailAttributeRow(
            label = if (isEn) "Size" else "Ukuran",
            value = "Label ${order.productSizeLabel}",
        )
        DetailAttributeRow(
            label = if (isEn) "Condition" else "Kondisi",
            value = order.productConditionLabel,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.surface,
            border = BorderStroke(1.5.dp, colors.actionPrimary),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (isEn) {
                        "COD Schedule with ${order.buyerName}"
                    } else {
                        "Jadwal COD dengan ${order.buyerName}"
                    },
                    style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    color = colors.textPrimary,
                )

                SellerInlineMetaText(
                    parts = listOf(order.meetingAt, order.meetingPlace),
                )

                if (isActiveCod) {
                    PreLuvButton(
                        text = if (isSubmitting) {
                            if (isEn) "Processing..." else "Memproses..."
                        } else {
                            if (isEn) "Mark COD Completed" else "Tandai COD Selesai"
                        },
                        onClick = onCompleteCod,
                        enabled = !isSubmitting,
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                    )
                }

                PreLuvButton(
                    text = if (isEn) "View Incoming Offers" else "Lihat Tawaran Masuk",
                    onClick = onViewOffers,
                    variant = PreLuvButtonVariant.Outline,
                    fillMaxWidth = true,
                )
            }
        }

        if (isActiveCod) {
            PreLuvButton(
                text = if (isEn) "Archiving Disabled While Reserved" else "Arsip Diblokir Saat Dipesan",
                onClick = {},
                enabled = false,
                variant = PreLuvButtonVariant.Outline,
                fillMaxWidth = true,
            )
        }
    }
}

@Composable
private fun DetailAttributeRow(
    label: String,
    value: String,
) {
    val colors = PreLuvColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = PreLuvTypography.Body.copy(fontSize = 14.sp),
                color = colors.textSecondary,
            )
            Text(
                text = value,
                style = PreLuvTypography.Body.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                color = colors.textPrimary,
            )
        }
        HorizontalDivider(color = colors.borderSubtle, thickness = 0.8.dp)
    }
}
