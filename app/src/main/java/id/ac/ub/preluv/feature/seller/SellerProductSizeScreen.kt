package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.feature.seller.SellerFactorySizeOption
import id.ac.ub.preluv.feature.seller.SellerListingFormState
import id.ac.ub.preluv.feature.seller.SellerViewModel
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Step 2 – ukuran dalam cm.
 * This composable follows the exact visual spec from the Figma screenshot
 * "SELL-1 Form Langkah 2 (Light Mode).png".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerProductSizeScreen(
    onNext: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SellerViewModel? = null,
) {
    // ----- State handling ----------------------------------------------------
    val uiState = viewModel?.uiState?.collectAsState()?.value
    var localFormState by remember { mutableStateOf(SellerListingFormState()) }
    val formState = uiState?.formState ?: localFormState

    var sizeLabel by remember { mutableStateOf(formState.factorySize?.label ?: "") }
    var chestWidth by remember { mutableStateOf(formState.chestWidthCm ?: "") }
    var topLength by remember { mutableStateOf(formState.topLengthCm ?: "") }
    var waistCirc by remember { mutableStateOf(formState.waistCircCm ?: "") }
    var bottomLength by remember { mutableStateOf(formState.bottomLengthCm ?: "") }

    var showGuideDialog by remember { mutableStateOf(false) }

    // ----- UI ---------------------------------------------------------------
    Scaffold(
        containerColor = Color(0xFFF4F5F7), // light gray background
        bottomBar = {
            PreLuvButton(
                text = "Lanjut ke Unggah Foto",
                onClick = {
                    viewModel?.nextStep()
                    onNext()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                variant = PreLuvButtonVariant.Primary
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md)
        ) {
            // Header ----------------------------------------------------------
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                IconButton(
                    onClick = {
                        viewModel?.previousStep()
                        onBack()
                    },
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color.White, shape = RoundedCornerShape(PreLuvRadius.Pill))
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Ukuran Pakaian",
                    style = PreLuvTypography.ScreenTitle.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold),
                    color = Color.Black
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            // Step indicator ---------------------------------------------------
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = Color(0xFFE4F3EE),
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    modifier = Modifier.padding(2.dp)
                ) {
                    Text(
                        text = "1. Jenis & Kondisi",
                        style = PreLuvTypography.Caption,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = Color(0xFF08765A),
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    modifier = Modifier.padding(2.dp)
                ) {
                    Text(
                        text = "2. Ukuran cm",
                        color = Color.White,
                        style = PreLuvTypography.Caption,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(PreLuvRadius.Pill),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCCCCCC))
                ) {
                    Text(
                        text = "3. Foto",
                        style = PreLuvTypography.Caption,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Information banner ----------------------------------------------
            Surface(
                color = Color(0xFFE4F3EE),
                shape = RoundedCornerShape(PreLuvRadius.Pill),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(15.dp)
                ) {
                    Text(
                        text = "Pisahkan label pabrik dan angka cm",
                        style = PreLuvTypography.Control.copy(
                            color = Color(0xFF08765A),
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pakaian Free Size atau Tanpa Label tetap wajib diisi angka sentimeter.",
                        style = PreLuvTypography.Body
                    )
                }
            }

            // Size label chips -------------------------------------------------
            Text(
                text = "Ukuran Label Pabrik",
                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
            ) {
                val options = listOf("S", "M", "L", "XL", "Free", "Tanpa Label")
                options.forEach { label ->
                    val selected = sizeLabel == label
                    val bg = if (selected) Color(0xFFE4F3EE) else Color(0xFFF0F0F0)
                    val txt = if (selected) Color(0xFF08765A) else Color.Black
                    Surface(
                        color = bg,
                        shape = RoundedCornerShape(PreLuvRadius.Pill),
                        modifier = Modifier.clickable {
                            sizeLabel = label
                            viewModel?.selectFactorySize(SellerFactorySizeOption.fromLabel(label))
                            if (viewModel == null) localFormState = localFormState.copy(factorySize = SellerFactorySizeOption.fromLabel(label))
                        }
                    ) {
                        Text(
                            text = label,
                            color = txt,
                            style = PreLuvTypography.Body,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Measured size header with "Cara Ukur" button --------------------
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ukuran Terukur (cm)",
                    style = PreLuvTypography.Control,
                    fontWeight = FontWeight.Bold
                )
                PreLuvButton(
                    text = "Cara Ukur",
                    onClick = { showGuideDialog = true },
                    variant = PreLuvButtonVariant.Dark,
                    modifier = Modifier
                )
            }

            // Input fields -----------------------------------------------------
            Column(verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm)) {
                // Lebar Dada
                Text(
                    text = "Lebar Dada (cm)",
                    style = PreLuvTypography.Body,
                    fontWeight = FontWeight.Medium
                )
                OutlinedTextField(
                    value = chestWidth,
                    onValueChange = { new ->
                        chestWidth = new
                        viewModel?.updateChestWidth(new)
                        if (viewModel == null) localFormState = localFormState.copy(chestWidthCm = new)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(11.dp)
                )
                // Panjang Atasan
                Text(
                    text = "Panjang Pakaian (cm)",
                    style = PreLuvTypography.Body,
                    fontWeight = FontWeight.Medium
                )
                OutlinedTextField(
                    value = topLength,
                    onValueChange = { new ->
                        topLength = new
                        viewModel?.updateTopLength(new)
                        if (viewModel == null) localFormState = localFormState.copy(topLengthCm = new)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(11.dp)
                )
                // Lingkar Pinggang
                Text(
                    text = "Lingkar Pinggang (cm)",
                    style = PreLuvTypography.Body,
                    fontWeight = FontWeight.Medium
                )
                OutlinedTextField(
                    value = waistCirc,
                    onValueChange = { new ->
                        waistCirc = new
                        viewModel?.updateWaistCirc(new)
                        if (viewModel == null) localFormState = localFormState.copy(waistCircCm = new)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(11.dp)
                )
                // Panjang Bawahan
                Text(
                    text = "Panjang Bawahan (cm)",
                    style = PreLuvTypography.Body,
                    fontWeight = FontWeight.Medium
                )
                OutlinedTextField(
                    value = bottomLength,
                    onValueChange = { new ->
                        bottomLength = new
                        viewModel?.updateBottomLength(new)
                        if (viewModel == null) localFormState = localFormState.copy(bottomLengthCm = new)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(11.dp)
                )
            }

            // Preview card -----------------------------------------------------
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(PreLuvRadius.Pill),
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Tampil di Katalog Pembeli",
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val labelChip = if (sizeLabel.isNotEmpty()) "Label $sizeLabel" else "Label -"
                        val chestChip = if (chestWidth.isNotEmpty()) "LD $chestWidth cm" else "LD -"
                        val waistChip = if (waistCirc.isNotEmpty()) "WP $waistCirc cm" else "WP -"
                        val bottomChip = if (bottomLength.isNotEmpty()) "P $bottomLength cm" else "P -"
                        listOf(labelChip, chestChip, waistChip, bottomChip).forEach { txt ->
                            Surface(
                                color = Color(0xFFE4F3EE),
                                shape = RoundedCornerShape(PreLuvRadius.Pill)
                            ) {
                                Text(
                                    text = txt,
                                    style = PreLuvTypography.Caption,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // OVERLAY MODAL: PANDUAN CARA UKUR (CM)
        // Mengikuti 100% presisi visual PNG Panduan Cara Ukur
        // ==========================================
        if (showGuideDialog) {
            BasicAlertDialog(
                onDismissRequest = { showGuideDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .padding(vertical = 24.dp),
                    shadowElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Drag handle bar abu-abu di atas
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(4.dp)
                                    .background(Color(0xFFCBD5E1), shape = RoundedCornerShape(2.dp))
                            )
                        }

                        // Header Dialog: Judul + Tombol X
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Panduan Cara Ukur (cm)",
                                style = PreLuvTypography.ScreenTitle.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                ),
                                color = Color.Black,
                            )
                            IconButton(
                                onClick = { showGuideDialog = false },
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

                        // KARTU 1: ATASAN DAN LUARAN
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFF8FAFC),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Atasan dan Luaran",
                                    style = PreLuvTypography.Body.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                    ),
                                    color = Color(0xFF0F172A),
                                )

                                // Ilustrasi box krem Atasan
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF1EFEA),
                                    border = BorderStroke(1.dp, Color(0xFFE2DDD5)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp, horizontal = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        // Chip Lebar Dada
                                        Surface(
                                            shape = RoundedCornerShape(PreLuvRadius.Pill),
                                            color = Color(0xFFE6A23C),
                                        ) {
                                            Text(
                                                text = "Lebar dada cm",
                                                style = PreLuvTypography.Caption.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            )
                                        }

                                        // Chip Panjang Baju
                                        Surface(
                                            shape = RoundedCornerShape(PreLuvRadius.Pill),
                                            color = Color(0xFF0F6E56),
                                        ) {
                                            Text(
                                                text = "Panjang baju cm",
                                                style = PreLuvTypography.Caption.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            )
                                        }

                                        Text(
                                            text = "Ukur pakaian dalam kondisi rata di meja",
                                            style = PreLuvTypography.Caption.copy(fontSize = 11.sp),
                                            color = Color(0xFF64748B),
                                        )
                                    }
                                }

                                Text(
                                    text = "Lebar dada: ukur mendatar dari ketiak kiri ke kanan.\nPanjang: bahu ke tepi bawah.",
                                    style = PreLuvTypography.Caption.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                    ),
                                    color = Color(0xFF475569),
                                )
                            }
                        }

                        // KARTU 2: BAWAHAN
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFF8FAFC),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Bawahan",
                                    style = PreLuvTypography.Body.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                    ),
                                    color = Color(0xFF0F172A),
                                )

                                // Ilustrasi box krem Bawahan
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFF1EFEA),
                                    border = BorderStroke(1.dp, Color(0xFFE2DDD5)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp, horizontal = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        // Chip Lingkar Pinggang
                                        Surface(
                                            shape = RoundedCornerShape(PreLuvRadius.Pill),
                                            color = Color(0xFFE6A23C),
                                        ) {
                                            Text(
                                                text = "Lingkar pinggang cm",
                                                style = PreLuvTypography.Caption.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            )
                                        }

                                        // Chip Panjang Celana
                                        Surface(
                                            shape = RoundedCornerShape(PreLuvRadius.Pill),
                                            color = Color(0xFF0F6E56),
                                        ) {
                                            Text(
                                                text = "Panjang celana cm",
                                                style = PreLuvTypography.Caption.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                ),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                            )
                                        }

                                        Text(
                                            text = "Kalikan dua lebar pinggang rata untuk lingkar",
                                            style = PreLuvTypography.Caption.copy(fontSize = 11.sp),
                                            color = Color(0xFF64748B),
                                        )
                                    }
                                }

                                Text(
                                    text = "Lingkar pinggang: ukur tepi atas mendatar lalu kali dua.\nPanjang: pinggang ke ujung bawah.",
                                    style = PreLuvTypography.Caption.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                    ),
                                    color = Color(0xFF475569),
                                )
                            }
                        }

                        // TOMBOL BAWAH HIJAU TEBAL
                        PreLuvButton(
                            text = "Mengerti, Kembali ke Form",
                            onClick = { showGuideDialog = false },
                            variant = PreLuvButtonVariant.Primary,
                            fillMaxWidth = true,
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }
        }
    }
}
