package id.ac.ub.preluv.feature.seller

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Step 3 – Unggah Foto (Empat Sudut Foto Wajib).
 * Dibuat presisi sesuai referensi PNG Figma:
 * - Header: Tombol kembali bundar + Judul "Unggah Foto"
 * - Step pills: "1. Jenis & Kondisi", "2. Ukuran cm", "3. Foto" (hijau aktif)
 * - Subtitle: "Empat Sudut Foto Wajib" (Bold)
 * - 4 Kartu Slot Foto dalam Grid 2x2:
 *   1. Depan
 *   2. Belakang (dengan state unggah gagal + tombol Coba Lagi)
 *   3. Detail Kain
 *   4. Bukti Cacat
 * - Setiap kartu:
 *   - Wadah foto rounded rectangle dengan latar abu-abu/gambar
 *   - Judul slot di bawah foto ("1. Depan", "2. Belakang", "3. Detail Kain", "4. Bukti Cacat")
 *   - Badge status "Terunggah" (hijau lembut) berada persis di bawah judul slot
 * - Banner kuning di bawah: "Ulangi slot Belakang tanpa mengisi ulang form sebelumnya."
 * - Baris tombol aksi bawah: [Simpan Draf] (Outline) & [Pratinjau] (Hijau tebal)
 */
@Composable
fun SellerPhotoUploadScreen(
    onNext: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SellerViewModel? = null,
) {
    val colors = PreLuvColors.current
    val context = LocalContext.current
    val uiState = viewModel?.uiState?.collectAsState()?.value
    var localFormState by remember { mutableStateOf(SellerListingFormState()) }
    val formState = uiState?.formState ?: localFormState

    var pendingRole by remember { mutableStateOf<PhotoRole?>(null) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { pickedUri ->
            val selectedUri = pickedUri.toString()
            pendingRole?.let { role ->
                if (viewModel != null) {
                    val bytes = runCatching {
                        context.contentResolver.openInputStream(pickedUri)?.use { it.readBytes() }
                    }.getOrNull()
                    if (bytes != null && bytes.isNotEmpty()) {
                        viewModel.uploadPhotoSlot(role, selectedUri, bytes)
                    } else {
                        viewModel.setPhotoLocalUri(role, selectedUri)
                        viewModel.updatePhotoSlotStatus(
                            role = role,
                            status = UploadSlotStatus.Failed,
                            errorMessage = "Gagal membaca berkas foto. Silakan pilih ulang.",
                        )
                    }
                } else {
                    val updated = formState.photoSlots.toMutableMap()
                    val existing = updated[role] ?: PhotoSlotState(role = role)
                    updated[role] = existing.copy(
                        localUri = selectedUri,
                        uploadStatus = UploadSlotStatus.Uploaded,
                    )
                    localFormState = localFormState.copy(photoSlots = updated)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        bottomBar = {
            // Baris Tombol Aksi Bawah: [Simpan Draf] [Pratinjau]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreLuvButton(
                    text = if (formState.isSavingDraft) "Menyimpan..." else "Simpan Draf",
                    onClick = {
                        if (viewModel != null) {
                            viewModel.saveDraft(onComplete = onBack)
                        } else {
                            onBack()
                        }
                    },
                    enabled = !formState.isSavingDraft,
                    variant = PreLuvButtonVariant.Outline,
                    modifier = Modifier.weight(1f),
                )
                PreLuvButton(
                    text = "Pratinjau",
                    onClick = {
                        viewModel?.nextStep()
                        onNext()
                    },
                    variant = PreLuvButtonVariant.Primary,
                    modifier = Modifier.weight(1.4f),
                )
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
                        contentDescription = "Kembali ke Step 2",
                        tint = colors.textPrimary,
                    )
                }

                Text(
                    text = "Unggah Foto",
                    style = PreLuvTypography.ScreenTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = colors.textPrimary,
                )
            }

            // ==========================================
            // STEP PILLS: 1. Jenis & Kondisi | 2. Ukuran cm | 3. Foto
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = Color(0xFFDFF0E9),
                    modifier = Modifier.weight(1.2f),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "1. Jenis & Kondisi",
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                            ),
                            color = Color(0xFF0F6E56),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = Color(0xFFDFF0E9),
                    modifier = Modifier.weight(1.1f),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "2. Ukuran cm",
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                            ),
                            color = Color(0xFF0F6E56),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = Color(0xFF0F6E56),
                    modifier = Modifier.weight(1.1f),
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "3. Foto",
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                            color = Color.White,
                        )
                    }
                }
            }

            // ==========================================
            // SUBTITLE: Empat Sudut Foto Wajib
            // ==========================================
            Text(
                text = "Empat Sudut Foto Wajib",
                style = PreLuvTypography.SectionTitle.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                ),
                color = colors.textPrimary,
            )

            // ==========================================
            // GRID 2x2 KARTU SLOT FOTO
            // ==========================================
            // Baris 1: 1. Depan & 2. Belakang
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PhotoSlotItem(
                    title = "1. Depan",
                    role = PhotoRole.FRONT,
                    slotState = formState.photoSlots[PhotoRole.FRONT],
                    modifier = Modifier.weight(1f),
                    onPick = {
                        pendingRole = PhotoRole.FRONT
                        photoPicker.launch("image/*")
                    },
                )

                PhotoSlotItem(
                    title = "2. Belakang",
                    role = PhotoRole.BACK,
                    slotState = formState.photoSlots[PhotoRole.BACK],
                    modifier = Modifier.weight(1f),
                    onPick = {
                        pendingRole = PhotoRole.BACK
                        photoPicker.launch("image/*")
                    },
                    onRetry = {
                        pendingRole = PhotoRole.BACK
                        photoPicker.launch("image/*")
                    },
                )
            }

            // Baris 2: 3. Detail Kain & 4. Bukti Cacat
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PhotoSlotItem(
                    title = "3. Detail Kain",
                    role = PhotoRole.DETAIL,
                    slotState = formState.photoSlots[PhotoRole.DETAIL],
                    modifier = Modifier.weight(1f),
                    onPick = {
                        pendingRole = PhotoRole.DETAIL
                        photoPicker.launch("image/*")
                    },
                )

                PhotoSlotItem(
                    title = "4. Bukti Cacat",
                    role = PhotoRole.DEFECT,
                    slotState = formState.photoSlots[PhotoRole.DEFECT],
                    modifier = Modifier.weight(1f),
                    onPick = {
                        pendingRole = PhotoRole.DEFECT
                        photoPicker.launch("image/*")
                    },
                )
            }

            // ==========================================
            // BANNER KUNING: INFORMASI ULANGI SLOT
            // ==========================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFEF5D4),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFF8A6100),
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Ulangi slot Belakang tanpa mengisi ulang form sebelumnya.",
                        style = PreLuvTypography.Caption.copy(
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = Color(0xFF6B5824),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

/**
 * Komponen satu slot kartu foto sesuai desain PNG Figma.
 */
@Composable
private fun PhotoSlotItem(
    title: String,
    role: PhotoRole,
    slotState: PhotoSlotState?,
    modifier: Modifier = Modifier,
    onPick: () -> Unit,
    onRetry: () -> Unit = onPick,
) {
    val colors = PreLuvColors.current
    val hasPhoto = !slotState?.localUri.isNullOrBlank() || !slotState?.remoteObjectPath.isNullOrBlank()
    val isFailed = slotState?.isFailed == true

    val cardBorder = when {
        isFailed -> BorderStroke(1.5.dp, Color(0xFFD43838))
        hasPhoto -> BorderStroke(1.5.dp, Color(0xFF0F6E56))
        else -> BorderStroke(1.dp, colors.borderSubtle)
    }

    val cardBg = if (isFailed) Color(0xFFFDE8E8) else colors.surface

    Surface(
        modifier = modifier.clickable { onPick() },
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = cardBorder,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Wadah Foto Kotak Rounded
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp)),
                color = if (isFailed) Color.White else Color(0xFFF0F4F7),
            ) {
                when {
                    isFailed -> {
                        // Tampilan Gagal Sesuai PNG
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = "Gagal",
                                tint = Color(0xFFD43838),
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Unggah gagal",
                                style = PreLuvTypography.Caption.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                ),
                                color = Color(0xFFD43838),
                            )
                        }
                    }

                    hasPhoto -> {
                        // Tampilkan Gambar Terunggah
                        AsyncImage(
                            model = slotState?.localUri ?: slotState?.remoteObjectPath,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    else -> {
                        // Placeholder Ikon Gambar
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = "Placeholder",
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }
                }
            }

            // Judul Slot Foto: "1. Depan", "2. Belakang", dll.
            Text(
                text = title,
                style = PreLuvTypography.Body.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                ),
                color = if (isFailed) Color(0xFFC02A2A) else colors.textPrimary,
            )

            // Status atau Tombol Coba Lagi di Bawah Judul
            if (isFailed) {
                Surface(
                    onClick = onRetry,
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = Color(0xFFB32626),
                    modifier = Modifier.fillMaxWidth().height(34.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Coba Lagi",
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            ),
                            color = Color.White,
                        )
                    }
                }
            } else if (hasPhoto) {
                // Badge Terunggah Hijau Lembut Persis Sesuai PNG
                Surface(
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    color = Color(0xFFDFF0E9),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Terunggah",
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                            ),
                            color = Color(0xFF0F6E56),
                        )
                    }
                }
            } else {
                // Spacer penyeimbang tinggi jika belum ada foto
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
