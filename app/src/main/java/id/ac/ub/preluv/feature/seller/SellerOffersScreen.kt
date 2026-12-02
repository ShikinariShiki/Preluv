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
import androidx.compose.material.icons.outlined.Person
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
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Halaman **Tawaran Masuk** untuk Seller.
 * Dibuat presisi sesuai desain Figma PNG Tawaran Masuk:
 * - Header: Tombol kembali bundar + Judul "Tawaran Masuk"
 * - Card 1: Kemeja Flanel Kotak Biru, Rp45.000, Badge Tersedia
 * - Card 2 (Border Hijau): Tawaran Bella
 *   - Avatar Bella, nama "Bella", chip "Lowokwaru", "09:38 WIB", badge "Menunggu"
 *   - Judul Tawaran: "Tawaran COD Rp40.000"
 *   - Chip jadwal: "Besok 16:00 WIB", "Gerbang Veteran UB"
 *   - 3 Tombol Aksi: [Terima] (Hijau tebal), [Ganti] (Outline), [Tolak] (Merah lembut)
 * - Banner 1: "Kunci Otomatis Satu Kesepakatan" (Menerima tawaran langsung mengunci barang dan menolak tawaran lain.)
 * - Banner 2: "Tawaran Paralel: Salsa (Rp38.000)" (Otomatis tertolak apabila tawaran Bella diterima lebih dulu.)
 * - Tombol Bawah: "Kembali ke Produk Saya"
 */
@Composable
fun SellerOffersScreen(
    onBack: () -> Unit,
    viewModel: SellerViewModel,
    modifier: Modifier = Modifier,
    onAcceptOffer: () -> Unit = {},
    onCounterOffer: () -> Unit = {},
    onRejectOffer: () -> Unit = {},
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
                    text = "Tawaran Masuk",
                    style = PreLuvTypography.ScreenTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = colors.textPrimary,
                )
            }

            // ==========================================
            // 1. KARTU PRODUK TERKAIT (Kemeja Flanel)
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
                            text = "Kemeja Flanel Kotak Biru",
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            ),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = "Rp45.000",
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            ),
                            color = colors.actionPrimary,
                        )
                    }

                    PreLuvStatusPill(
                        text = "Tersedia",
                        tone = PreLuvStatusTone.Available,
                    )
                }
            }

            // ==========================================
            // 2. KARTU TAWARAN BELLA (Border Hijau)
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
                    // Header Card: Avatar + Nama + Chip + Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Avatar
                            Surface(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape),
                                color = Color(0xFFE0E5E9),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = "Avatar Bella",
                                        tint = Color(0xFF5A6672),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Bella",
                                    style = PreLuvTypography.Body.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                    ),
                                    color = colors.textPrimary,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    OffersChip(text = "Lowokwaru")
                                    OffersChip(text = "09:38 WIB")
                                }
                            }
                        }

                        // Badge Status "Menunggu"
                        Surface(
                            shape = RoundedCornerShape(PreLuvRadius.Pill),
                            color = Color(0xFFFEF5D4),
                        ) {
                            Text(
                                text = "Menunggu",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = PreLuvTypography.Caption.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color(0xFF8A6100),
                            )
                        }
                    }

                    // Teks Tawaran
                    Text(
                        text = "Tawaran COD Rp40.000",
                        style = PreLuvTypography.SectionTitle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        ),
                        color = Color(0xFF0F6E56),
                    )

                    // Lokasi & Jadwal COD
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OffersChip(text = "Besok 16:00 WIB")
                        OffersChip(text = "Gerbang Veteran UB")
                    }

                    // 3 Tombol Aksi: [Terima] [Ganti] [Tolak]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PreLuvButton(
                            text = "Terima",
                            onClick = onAcceptOffer,
                            variant = PreLuvButtonVariant.Primary,
                            modifier = Modifier.weight(1.3f),
                        )
                        PreLuvButton(
                            text = "Ganti",
                            onClick = onCounterOffer,
                            variant = PreLuvButtonVariant.Outline,
                            modifier = Modifier.weight(1f),
                        )
                        PreLuvButton(
                            text = "Tolak",
                            onClick = onRejectOffer,
                            variant = PreLuvButtonVariant.DangerSoft,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // ==========================================
            // 3. BANNER INFO: KUNCI OTOMATIS SATU KESEPAKATAN
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEAF5F0),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Kunci Otomatis Satu Kesepakatan",
                        style = PreLuvTypography.Body.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                        color = Color(0xFF0F6E56),
                    )
                    Text(
                        text = "Menerima tawaran langsung mengunci barang dan menolak tawaran lain.",
                        style = PreLuvTypography.Caption.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = Color(0xFF355E50),
                    )
                }
            }

            // ==========================================
            // 4. BANNER INFO: TAWARAN PARALEL SALSA
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEDF1F5),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Tawaran Paralel: Salsa (Rp38.000)",
                        style = PreLuvTypography.Body.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF4C5D6A),
                        ),
                    )
                    Text(
                        text = "Otomatis tertolak apabila tawaran Bella diterima lebih dulu.",
                        style = PreLuvTypography.Caption.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFF6B7B88),
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // ==========================================
            // 5. TOMBOL KEMBALI KE PRODUK SAYA
            // ==========================================
            PreLuvButton(
                text = "Kembali ke Produk Saya",
                onClick = onBack,
                variant = PreLuvButtonVariant.Outline,
                fillMaxWidth = true,
                modifier = Modifier.height(48.dp),
            )

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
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
