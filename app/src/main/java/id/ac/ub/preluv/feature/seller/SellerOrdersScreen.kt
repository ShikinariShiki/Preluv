package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Halaman **Kelola Pesanan** untuk Seller.
 * Dibuat presisi sesuai desain Figma PNG Kelola Pesanan:
 * - Header dengan tombol Back bundar dan judul "Kelola Pesanan"
 * - Card Produk: Jaket Corduroy Cokelat, Rp95.000, chip "Lowokwaru", "COD Bella", badge "Dipesan"
 * - Banner Peringatan Kuning: "Terkunci Selama COD Aktif"
 * - List Info Rincian: Harga, Ukuran, Kondisi
 * - Card Hijau Border: "Jadwal COD dengan Bella", chip waktu & tempat, tombol "Lihat Tawaran Masuk"
 * - Tombol Bawah: "Arsipkan Diblokir Saat Dipesan" (Disabled)
 */
@Composable
fun SellerOrdersScreen(
    onBack: () -> Unit,
    viewModel: SellerViewModel,
    modifier: Modifier = Modifier,
    onViewOffers: () -> Unit = {},
) {
    val colors = PreLuvColors.current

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

            // ==========================================
            // HEADER: Tombol Back Bundar + Judul Tengah
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(44.dp)
                        .background(colors.surface, shape = CircleShape)
                        .padding(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Kembali ke Produk Saya",
                        tint = colors.textPrimary,
                    )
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

            // ==========================================
            // 1. KARTU PRODUK TERKAIT
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Thumbnail Foto Produk
                    Surface(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        color = colors.stage,
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Checkroom,
                                contentDescription = null,
                                tint = colors.textSecondary.copy(alpha = 0.6f),
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Jaket Corduroy Cokelat",
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            ),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Rp95.000",
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            ),
                            color = colors.actionPrimary,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SmallMetaChip(text = "Lowokwaru")
                            SmallMetaChip(text = "COD Bella")
                        }
                        PreLuvStatusPill(
                            text = "Dipesan",
                            tone = PreLuvStatusTone.Reserved,
                        )
                    }
                }
            }

            // ==========================================
            // 2. BANNER KUNING: TERKUNCI SELAMA COD AKTIF
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFEF5D4),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFF8A6100),
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Terkunci Selama COD Aktif",
                            style = PreLuvTypography.Body.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            ),
                            color = Color(0xFF5C4100),
                        )
                        Text(
                            text = "Harga, ukuran, kondisi, dan pengarsipan dikunci sampai COD selesai.",
                            style = PreLuvTypography.Caption.copy(
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            ),
                            color = Color(0xFF6B5824),
                        )
                    }
                }
            }

            // ==========================================
            // 3. ROW DETAIL ITEM (Harga, Ukuran, Kondisi)
            // ==========================================
            DetailAttributeRow(label = "Harga", value = "Rp95.000")
            DetailAttributeRow(label = "Ukuran", value = "Label L, LD 58 cm")
            DetailAttributeRow(label = "Kondisi", value = "Baik (Info dari Penjual)")

            // ==========================================
            // 4. KARTU JADWAL COD DENGAN BELLA
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.5.dp, Color(0xFF0F6E56)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Jadwal COD dengan Bella",
                        style = PreLuvTypography.SectionTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        ),
                        color = colors.textPrimary,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SmallMetaChip(text = "Besok 16:00 WIB")
                        SmallMetaChip(text = "Gerbang Veteran UB")
                    }

                    PreLuvButton(
                        text = "Lihat Tawaran Masuk",
                        onClick = onViewOffers,
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // ==========================================
            // 5. TOMBOL BAWAH (DISABLED)
            // ==========================================
            Surface(
                shape = RoundedCornerShape(PreLuvRadius.Pill),
                color = Color(0xFFEAEFF2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Text(
                        text = "Arsipkan Diblokir Saat Dipesan",
                        style = PreLuvTypography.Control.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                        ),
                        color = Color(0xFF5A6E78),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun DetailAttributeRow(label: String, value: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFEDF1F5),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = PreLuvTypography.Body.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = Color(0xFF5A6672),
            )
            Text(
                text = value,
                style = PreLuvTypography.Body.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = Color(0xFF23313D),
            )
        }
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
