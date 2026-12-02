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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.CodStatus
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Halaman **Kelola Pesanan** untuk Seller yang terhubung langsung ke tabel `cod_agreements` di Supabase.
 */
@Composable
fun SellerOrdersScreen(
    onBack: () -> Unit,
    viewModel: SellerViewModel,
    modifier: Modifier = Modifier,
    onViewOffers: () -> Unit = {},
) {
    val colors = PreLuvColors.current
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
                    text = "Kelola Pesanan",
                    style = PreLuvTypography.ScreenTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = colors.textPrimary,
                )
            }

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

            if (uiState.isLoading && uiState.codOrders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = Color(0xFF0E6B50))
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
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Belum Ada Pesanan COD Aktif",
                                style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Setelah kamu menerima tawaran COD dari pembeli, rincian pertemuan akan tampil di sini dan barang terkunci otomatis.",
                                style = PreLuvTypography.Caption.copy(fontSize = 13.sp),
                                color = colors.textSecondary,
                            )
                            PreLuvButton(
                                text = "Lihat Tawaran Masuk",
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
    onCompleteCod: () -> Unit,
    onViewOffers: () -> Unit,
) {
    val colors = PreLuvColors.current
    val codStatus = CodStatus.fromDb(order.status)
    val isActiveCod = codStatus == CodStatus.ACTIVE || codStatus == CodStatus.OVERDUE
    val statusTone = when (codStatus) {
        CodStatus.ACTIVE, CodStatus.OVERDUE -> PreLuvStatusTone.Reserved
        CodStatus.COMPLETED -> PreLuvStatusTone.Sold
        CodStatus.CANCELLED -> PreLuvStatusTone.Rejected
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Kartu Produk Pesanan
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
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
                        .background(Color(0xFF9C785B)),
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
                            color = Color.White,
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
                        color = Color(0xFF0E6B50),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SmallMetaChip(text = order.productDistrictLabel)
                        SmallMetaChip(text = "COD ${order.buyerName}")
                    }
                }

                PreLuvStatusPill(
                    text = if (isActiveCod) "Dipesan" else codStatus.labelId,
                    tone = statusTone,
                )
            }
        }

        if (isActiveCod) {
            // Banner Peringatan Kuning (SELL-3 Lock)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFF8E6),
                border = BorderStroke(1.dp, Color(0xFFF3D078)),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = Color(0xFF9A6700),
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Terkunci Selama COD Aktif",
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = Color(0xFF7A5200),
                        )
                        Text(
                            text = "Harga, ukuran, kondisi, dan arsip tidak dapat diubah selama kesepakatan COD berlangsung.",
                            style = PreLuvTypography.Caption.copy(fontSize = 12.sp, lineHeight = 17.sp),
                            color = Color(0xFF8A6010),
                        )
                    }
                }
            }
        }

        // Row Detail Item
        DetailAttributeRow(label = "Harga Sepakat", value = formatRupiah(order.agreedPriceIdr))
        DetailAttributeRow(label = "Ukuran", value = "Label ${order.productSizeLabel}")
        DetailAttributeRow(label = "Kondisi", value = order.productConditionLabel)

        // Kartu Jadwal COD
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.surface,
            border = BorderStroke(1.5.dp, Color(0xFF0E6B50)),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Jadwal COD dengan ${order.buyerName}",
                    style = PreLuvTypography.SectionTitle.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                    color = colors.textPrimary,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SmallMetaChip(text = order.meetingAt)
                    SmallMetaChip(text = order.meetingPlace)
                }

                if (isActiveCod) {
                    PreLuvButton(
                        text = if (isSubmitting) "Memproses..." else "Tandai COD Selesai",
                        onClick = onCompleteCod,
                        enabled = !isSubmitting,
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                    )
                }

                PreLuvButton(
                    text = "Lihat Tawaran Masuk",
                    onClick = onViewOffers,
                    variant = PreLuvButtonVariant.Outline,
                    fillMaxWidth = true,
                )
            }
        }

        if (isActiveCod) {
            PreLuvButton(
                text = "Arsipkan Diblokir Saat Dipesan",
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

@Composable
private fun SmallMetaChip(text: String) {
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
