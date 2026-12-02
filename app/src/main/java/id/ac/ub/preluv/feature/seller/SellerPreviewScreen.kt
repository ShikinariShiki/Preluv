package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Step 4 – Pratinjau & Aturan.
 * Dibuat presisi sesuai referensi PNG Figma Pratinjau & Aturan:
 * - Header: Tombol kembali bundar + Judul tengah "Pratinjau & Aturan"
 * - Card 1 (Kartu Produk):
 *   - Thumbnail foto produk (crop proporsional rounded rectangle)
 *   - Nama produk (bold)
 *   - Harga produk (hijau bold)
 *   - Baris chip: [Label M] [LD 52 cm] [Lowokwaru]
 *   - Baris chip kedua / kondisi: [Baik]
 * - Card 2 (Aturan Konten PreLuv):
 *   - Ikon perisai centang + judul "Aturan Konten PreLuv"
 *   - 1. Hanya pakaian layak pakai. Sepatu, tas, topi, dan aksesori ditolak.
 *   - 2. Foto asli tanpa filter dan wajib menulis cacat yang terlihat.
 *   - 3. Nomor kontak pribadi tidak ditulis di deskripsi publik.
 * - Banner 3 (Konfirmasi):
 *   - Ikon centang lingkaran + teks "Foto dan kondisi sudah sesuai barang asli"
 * - Card 4 (Perlindungan Terbit Ganda):
 *   - Judul bold "Perlindungan Terbit Ganda"
 *   - Subtitle "Kirim ulang saat jaringan lemah tetap menghasilkan satu listing."
 * - Tombol Bawah: [Terbitkan Listing] (Hijau tebal)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerPreviewScreen(
    onNext: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SellerViewModel? = null,
) {
    val colors = PreLuvColors.current
    val uiState = viewModel?.uiState?.collectAsState()?.value
    var localFormState by remember { mutableStateOf(SellerListingFormState()) }
    val formState = uiState?.formState ?: localFormState

    var showPublishConfirmDialog by remember { mutableStateOf(false) }

    // Ambil data aktual form seller
    val titleText = formState.title.ifBlank { "Kemeja Flanel Kotak Biru" }
    val priceText = formState.priceIdr?.let { formatRupiah(it) } ?: "Rp45.000"
    val sizeText = "Label ${formState.factorySize.label}"
    val ldMeasurement = if (formState.chestWidthCm.isNotBlank()) "LD ${formState.chestWidthCm} cm" else "LD 52 cm"
    val districtText = formState.selectedDistrict.label.ifBlank { "Lowokwaru" }
    val conditionText = formState.condition.label.ifBlank { "Baik" }

    // Foto depan produk aktual
    val frontPhotoUri = formState.photoSlots[PhotoRole.FRONT]?.localUri
        ?: formState.photoSlots[PhotoRole.FRONT]?.remoteObjectPath

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.background,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    PreLuvButton(
                        text = "Terbitkan Listing",
                        onClick = { showPublishConfirmDialog = true },
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                        modifier = Modifier.height(52.dp),
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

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
                    onClick = {
                        viewModel?.previousStep()
                        onBack()
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(44.dp)
                        .background(colors.surface, shape = CircleShape)
                        .padding(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Kembali ke Step 3",
                        tint = colors.textPrimary,
                    )
                }

                Text(
                    text = "Pratinjau & Aturan",
                    style = PreLuvTypography.ScreenTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = colors.textPrimary,
                )
            }

            // ==========================================
            // 1. KARTU PRODUK (SESUAI INPUT AKTUAL SELLER)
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
                    verticalAlignment = Alignment.Top,
                ) {
                    // Thumbnail Foto Produk
                    Surface(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        color = colors.stage,
                    ) {
                        if (!frontPhotoUri.isNullOrBlank()) {
                            SubcomposeAsyncImage(
                                model = frontPhotoUri,
                                contentDescription = titleText,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                error = {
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
                            )
                        } else {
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
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = titleText,
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                        )
                        Text(
                            text = priceText,
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            ),
                            color = colors.actionPrimary,
                        )

                        // Baris Chip 1: Label M, LD
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PreviewMetaChip(text = sizeText)
                            PreviewMetaChip(text = ldMeasurement)
                        }

                        // Baris Chip 2: Lowokwaru di bawah LD sejajar dengan Baik
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PreviewMetaChip(text = districtText)
                            PreviewMetaChip(text = conditionText)
                        }
                    }
                }
            }

            // ==========================================
            // 2. KARTU ATURAN KONTEN PRELUV
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Security,
                            contentDescription = null,
                            tint = Color(0xFF0F6E56),
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Aturan Konten PreLuv",
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            ),
                            color = colors.textPrimary,
                        )
                    }

                    Text(
                        text = "1. Hanya pakaian layak pakai. Sepatu, tas, topi, dan aksesori ditolak.",
                        style = PreLuvTypography.Body.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = Color(0xFF334155),
                    )

                    Text(
                        text = "2. Foto asli tanpa filter dan wajib menulis cacat yang terlihat.",
                        style = PreLuvTypography.Body.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = Color(0xFF334155),
                    )

                    Text(
                        text = "3. Nomor kontak pribadi tidak ditulis di deskripsi publik.",
                        style = PreLuvTypography.Body.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = Color(0xFF334155),
                    )
                }
            }

            // ==========================================
            // 3. BANNER CENTANG HIJAU
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEAF5F0),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF0F6E56),
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Foto dan kondisi sudah sesuai barang asli",
                        style = PreLuvTypography.Body.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        ),
                        color = Color(0xFF0F6E56),
                    )
                }
            }

            // ==========================================
            // 4. KARTU PERLINDUNGAN TERBIT GANDA
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Perlindungan Terbit Ganda",
                        style = PreLuvTypography.Body.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "Kirim ulang saat jaringan lemah tetap menghasilkan satu listing.",
                        style = PreLuvTypography.Caption.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = colors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // ==========================================
        // OVERLAY DIALOG: TERBITKAN LISTING SEKARANG?
        // Mengikuti 100% presisi visual PNG Terbitkan Listing Sekarang
        // ==========================================
        if (showPublishConfirmDialog) {
            BasicAlertDialog(
                onDismissRequest = { showPublishConfirmDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp),
                    shadowElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Header Dialog: Judul + Tombol X
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Terbitkan Listing Sekarang?",
                                style = PreLuvTypography.ScreenTitle.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                ),
                                color = Color.Black,
                            )
                            IconButton(
                                onClick = { showPublishConfirmDialog = false },
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(Color(0xFFF1F5F9), shape = CircleShape),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = Color.Black,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        // Banner Hijau Lembut Sesuai PNG
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFEAF5F0),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = titleText,
                                    style = PreLuvTypography.Body.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                    ),
                                    color = Color(0xFF0F6E56),
                                )
                                Text(
                                    text = priceText,
                                    style = PreLuvTypography.SectionTitle.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                    ),
                                    color = Color(0xFF0F6E56),
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PreviewMetaChip(text = sizeText)
                                    PreviewMetaChip(text = ldMeasurement)
                                    PreviewMetaChip(text = "4 Foto")
                                }
                            }
                        }

                        // Keterangan moderator
                        Text(
                            text = "Produk akan ditinjau tim moderator sebelum atau saat tampil di katalog.",
                            style = PreLuvTypography.Caption.copy(
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            ),
                            color = Color(0xFF475569),
                        )

                        // Baris Tombol Aksi: [Periksa / Kembali] & [Ya, Terbitkan]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Tombol Periksa (Batal/Kembali)
                            Surface(
                                onClick = { showPublishConfirmDialog = false },
                                shape = RoundedCornerShape(PreLuvRadius.Pill),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, Color(0xFF64748B)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp),
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Periksa",
                                        style = PreLuvTypography.Control.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                        ),
                                        color = Color(0xFF1E293B),
                                    )
                                }
                            }

                            // Tombol Ya, Terbitkan (Hijau Tua Presisi PNG)
                            Surface(
                                onClick = {
                                    if (!formState.isPublishing) {
                                        showPublishConfirmDialog = false
                                        if (viewModel != null) {
                                            viewModel.publishCurrentListing(onSuccess = onNext)
                                        } else {
                                            onNext()
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(PreLuvRadius.Pill),
                                color = Color(0xFF0F6E56),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(46.dp),
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (formState.isPublishing) "Menerbitkan..." else "Ya, Terbitkan",
                                        style = PreLuvTypography.Control.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                        ),
                                        color = Color.White,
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

@Composable
private fun PreviewMetaChip(text: String) {
    Surface(
        shape = RoundedCornerShape(PreLuvRadius.Pill),
        color = Color(0xFFEDF1F5),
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
