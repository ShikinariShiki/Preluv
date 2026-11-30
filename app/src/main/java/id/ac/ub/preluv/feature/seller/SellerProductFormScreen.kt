package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Layar Form Jual Langkah 1 (Jenis & Kondisi)
 * Acuan Desain: SELL-1 Form Langkah 1 (Light Mode).png & Overlay · Pilih Kategori Pakaian.png
 */
@Composable
fun SellerProductFormScreen(
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SellerViewModel? = null,
    onBack: () -> Unit = {},
) {
    val colors = PreLuvColors.current

    // Jika viewModel disediakan, baca dari StateFlow SellerViewModel; jika tidak, fallback ke state lokal
    val uiState = viewModel?.uiState?.collectAsState()?.value
    var localFormState by remember { mutableStateOf(SellerListingFormState()) }
    val formState = uiState?.formState ?: localFormState
    val categories = uiState?.categories ?: emptyList()

    var showCategorySheet by remember { mutableStateOf(false) }
    var showDistrictSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            // ==========================================
            // TOP BAR: Tombol Kembali + Judul Layar
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                Surface(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.CenterStart),
                    shape = CircleShape,
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderControl),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = colors.inkDark,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Text(
                    text = "Jual Pakaian",
                    style = PreLuvTypography.ScreenTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colors.inkDark,
                    modifier = Modifier.align(Alignment.Center),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ==========================================
            // STEP INDICATOR (3 Pills)
            // ==========================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Langkah 1: Aktif
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(colors.actionPrimary)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "1. Jenis & Kondisi",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }

                // Langkah 2: Inaktif
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.borderControl, RoundedCornerShape(100.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "2. Ukuran cm",
                        color = colors.inkDark,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                    )
                }

                // Langkah 3: Inaktif
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.borderControl, RoundedCornerShape(100.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "3. Foto",
                        color = colors.inkDark,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ==========================================
            // FORM FIELDS CONTAINER
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1. Kategori Pakaian
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Kategori Pakaian",
                        style = PreLuvTypography.Body,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkDark,
                        fontSize = 14.sp,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(colors.surface, RoundedCornerShape(12.dp))
                            .border(1.dp, colors.borderControl, RoundedCornerShape(12.dp))
                            .clickable { showCategorySheet = true }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val categoryDisplay = getCategoryDisplayText(formState.selectedCategory)
                        Text(
                            text = categoryDisplay.ifBlank { "Pilih kategori pakaian" },
                            fontSize = 14.sp,
                            color = if (categoryDisplay.isNotBlank()) colors.inkDark else colors.textSecondary,
                        )

                        CategoryGridIcon(color = colors.actionPrimary)
                    }
                }

                // 2. Judul Pakaian
                SellerFormInputField(
                    label = "Judul Pakaian",
                    value = formState.title,
                    onValueChange = { newTitle ->
                        if (viewModel != null) {
                            viewModel.updateTitle(newTitle)
                        } else {
                            localFormState = localFormState.copy(title = newTitle)
                        }
                    },
                    placeholder = "Contoh: Kemeja Flanel Kotak Biru",
                )

                // 3. Harga (Rp)
                SellerFormInputField(
                    label = "Harga (Rp)",
                    value = formState.priceInput,
                    onValueChange = { newPrice ->
                        val digitsOnly = newPrice.filter { it.isDigit() }
                        if (viewModel != null) {
                            viewModel.updatePrice(digitsOnly)
                        } else {
                            localFormState = localFormState.copy(priceInput = digitsOnly)
                        }
                    },
                    placeholder = "Contoh: 45000",
                    keyboardType = KeyboardType.Number,
                )

                // 4. Kecamatan COD
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Kecamatan COD",
                        style = PreLuvTypography.Body,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkDark,
                        fontSize = 14.sp,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(colors.surface, RoundedCornerShape(12.dp))
                            .border(1.dp, colors.borderControl, RoundedCornerShape(12.dp))
                            .clickable { showDistrictSheet = true }
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = formState.selectedDistrict.label,
                            fontSize = 14.sp,
                            color = colors.inkDark,
                        )
                    }
                }

                // 5. Kondisi (Info dari Penjual)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Kondisi (Info dari Penjual)",
                        style = PreLuvTypography.Body,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkDark,
                        fontSize = 14.sp,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SellerConditionOption.entries.forEach { option ->
                            val isSelected = formState.condition == option
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(
                                        if (isSelected) colors.actionSelected else colors.stage
                                    )
                                    .clickable {
                                        if (viewModel != null) {
                                            viewModel.selectCondition(option)
                                        } else {
                                            localFormState = localFormState.copy(condition = option)
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = option.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) colors.actionSelectedFg else colors.textSecondary,
                                )
                            }
                        }
                    }
                }

                // 6. Catatan Cacat
                SellerFormInputField(
                    label = "Catatan Cacat",
                    value = formState.defectDescription,
                    onValueChange = { newDesc ->
                        if (viewModel != null) {
                            viewModel.updateDefectDescription(newDesc)
                        } else {
                            localFormState = localFormState.copy(defectDescription = newDesc)
                        }
                    },
                    placeholder = "Deskripsikan detail cacat jika ada",
                )

                // 7. Izinkan usulan tukar-tambah
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderControl),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Izinkan usulan tukar-tambah",
                            style = PreLuvTypography.Body,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkDark,
                            fontSize = 14.sp,
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    if (formState.swapEnabled) colors.actionSelected else colors.stage
                                )
                                .clickable {
                                    val newSwap = !formState.swapEnabled
                                    if (viewModel != null) {
                                        viewModel.toggleSwap(newSwap)
                                    } else {
                                        localFormState = localFormState.copy(swapEnabled = newSwap)
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (formState.swapEnabled) "Aktif" else "Nonaktif",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (formState.swapEnabled) colors.actionSelectedFg else colors.textSecondary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ==========================================
            // TOMBOL AKSI: Lanjut ke Ukuran cm
            // ==========================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Button(
                    onClick = {
                        viewModel?.nextStep()
                        onNext()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(100.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.actionPrimary,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(
                        text = "Lanjut ke Ukuran cm",
                        style = PreLuvTypography.Body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }

    // ==========================================
    // OVERLAY: Pilih Kategori Pakaian
    // Sesuai Overlay · Pilih Kategori Pakaian.png
    // ==========================================
    if (showCategorySheet) {
        CategoryPickerBottomSheet(
            categories = categories,
            selectedCategory = formState.selectedCategory,
            onCategorySelected = { category ->
                if (viewModel != null) {
                    viewModel.selectCategory(category)
                } else {
                    localFormState = localFormState.copy(selectedCategory = category)
                }
                showCategorySheet = false
            },
            onDismiss = { showCategorySheet = false },
        )
    }

    // ==========================================
    // OVERLAY: Pilih Kecamatan COD
    // ==========================================
    if (showDistrictSheet) {
        DistrictPickerBottomSheet(
            selectedDistrict = formState.selectedDistrict,
            onDistrictSelected = { district ->
                if (viewModel != null) {
                    viewModel.selectDistrict(district)
                } else {
                    localFormState = localFormState.copy(selectedDistrict = district)
                }
                showDistrictSheet = false
            },
            onDismiss = { showDistrictSheet = false },
        )
    }
}

/**
 * Text field custom dengan styling konsisten token PreLuv V3.
 */
@Composable
private fun SellerFormInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val colors = PreLuvColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = PreLuvTypography.Body,
            fontWeight = FontWeight.Bold,
            color = colors.inkDark,
            fontSize = 14.sp,
        )
        Spacer(modifier = Modifier.height(6.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = PreLuvTypography.Body.fontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = colors.inkDark,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            cursorBrush = SolidColor(colors.actionPrimary),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(colors.surface, RoundedCornerShape(12.dp))
                        .border(1.dp, colors.borderControl, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 14.sp,
                            color = colors.textSecondary,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

/**
 * Ikon 2x2 grid warna hijau untuk field Kategori Pakaian sesuai desain SELL-1 Form Langkah 1.
 */
@Composable
private fun CategoryGridIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(modifier = Modifier.size(7.dp).background(color, RoundedCornerShape(1.5.dp)))
                Box(modifier = Modifier.size(7.dp).background(color, RoundedCornerShape(1.5.dp)))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(modifier = Modifier.size(7.dp).background(color, RoundedCornerShape(1.5.dp)))
                Box(modifier = Modifier.size(7.dp).background(color, RoundedCornerShape(1.5.dp)))
            }
        }
    }
}

/**
 * Representasi item pada Overlay Pilih Kategori Pakaian
 */
private data class CategoryItemSpec(
    val group: String,
    val label: String,
    val code: String,
)

private val CATEGORY_SECTIONS = listOf(
    "Atasan" to listOf(
        CategoryItemSpec("Atasan", "Kemeja", "kemeja"),
        CategoryItemSpec("Atasan", "Kaos", "kaos"),
        CategoryItemSpec("Atasan", "Blus", "blus"),
    ),
    "Bawahan" to listOf(
        CategoryItemSpec("Bawahan", "Celana", "celana"),
        CategoryItemSpec("Bawahan", "Rok", "rok"),
    ),
    "Luaran" to listOf(
        CategoryItemSpec("Luaran", "Jaket", "jaket"),
        CategoryItemSpec("Luaran", "Kardigan", "kardigan"),
    ),
)

/**
 * Format tampilan teks kategori pada form (e.g. "Atasan, Kemeja").
 */
private fun getCategoryDisplayText(category: CategoryDto?): String {
    if (category == null) return ""
    val group = when {
        category.name.contains("kemeja", ignoreCase = true) ||
                category.name.contains("kaos", ignoreCase = true) ||
                category.name.contains("blus", ignoreCase = true) ||
                category.name.contains("atasan", ignoreCase = true) -> "Atasan"
        category.name.contains("celana", ignoreCase = true) ||
                category.name.contains("rok", ignoreCase = true) ||
                category.name.contains("bawahan", ignoreCase = true) -> "Bawahan"
        category.name.contains("jaket", ignoreCase = true) ||
                category.name.contains("kardigan", ignoreCase = true) ||
                category.name.contains("luaran", ignoreCase = true) ||
                category.name.contains("rajut", ignoreCase = true) -> "Luaran"
        else -> ""
    }
    return if (group.isNotBlank() && !category.label.contains(group, ignoreCase = true)) {
        "$group, ${category.label}"
    } else {
        category.label
    }
}

/**
 * Bottom Sheet Overlay Pilih Kategori Pakaian
 * Acuan Visual: Overlay · Pilih Kategori Pakaian.png
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryPickerBottomSheet(
    categories: List<CategoryDto>,
    selectedCategory: CategoryDto?,
    onCategorySelected: (CategoryDto) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = PreLuvColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Default item yang sedang aktif di sheet (prioritas: kategori terpilih atau 'Kemeja' seperti PNG)
    var activeItem by remember {
        mutableStateOf(
            selectedCategory?.let { sel ->
                CATEGORY_SECTIONS.flatMap { it.second }.firstOrNull {
                    sel.name.contains(it.code, ignoreCase = true) || sel.label.contains(it.label, ignoreCase = true)
                }
            } ?: CategoryItemSpec("Atasan", "Kemeja", "kemeja")
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = colors.surface,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = 28.dp),
        ) {
            // Drag handle abu-abu di tengah atas
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color(0xFFD8DCE2))
                    .align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Header: Judul + Tombol Close (X)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Pilih Kategori Pakaian",
                    style = PreLuvTypography.ScreenTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colors.inkDark,
                )

                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = Color(0xFFF0F2F5),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.inkDark,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Grup Kategori: Atasan, Bawahan, Luaran
            CATEGORY_SECTIONS.forEach { (groupTitle, items) ->
                Text(
                    text = groupTitle,
                    style = PreLuvTypography.Body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = colors.inkDark,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items.forEach { item ->
                        val isSelected = activeItem.label == item.label
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .background(
                                    if (isSelected) colors.actionSelected else Color(0xFFEEF2F6)
                                )
                                .clickable { activeItem = item }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = item.label,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colors.actionSelectedFg else Color(0xFF5A6578),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Banner Informasi: "Sepatu, topi, tas, dan aksesori belum tersedia di PreLuv."
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFEEF2F6),
            ) {
                Text(
                    text = "Sepatu, topi, tas, dan aksesori belum tersedia di PreLuv.",
                    style = PreLuvTypography.Body,
                    fontSize = 13.sp,
                    color = Color(0xFF5A6578),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tombol Aksi: "Gunakan [Nama Kategori]"
            Button(
                onClick = {
                    val resolvedCategory = resolveCategoryDto(activeItem, categories)
                    onCategorySelected(resolvedCategory)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(100.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.actionPrimary,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(
                    text = "Gunakan ${activeItem.label}",
                    style = PreLuvTypography.Body,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White,
                )
            }

            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

/**
 * Mencocokkan CategoryItemSpec dengan CategoryDto dari database tanpa membuat UUID sembarangan.
 */
private fun resolveCategoryDto(item: CategoryItemSpec, categories: List<CategoryDto>): CategoryDto {
    // 1. Cari kecocokan exact name
    categories.firstOrNull { it.name.equals(item.code, ignoreCase = true) }?.let {
        return it.copy(label = item.label)
    }

    // 2. Cari kecocokan label
    categories.firstOrNull { it.label.contains(item.label, ignoreCase = true) }?.let {
        return it.copy(label = item.label)
    }

    // 3. Cari kecocokan grup induk di database (atasan, bawahan, jaket_luaran)
    val groupMatch = categories.firstOrNull {
        when (item.group) {
            "Atasan" -> it.name.contains("atasan", ignoreCase = true)
            "Bawahan" -> it.name.contains("bawahan", ignoreCase = true)
            "Luaran" -> it.name.contains("jaket", ignoreCase = true) ||
                    it.name.contains("luaran", ignoreCase = true) ||
                    it.name.contains("rajut", ignoreCase = true)
            else -> false
        }
    }
    if (groupMatch != null) {
        return groupMatch.copy(label = item.label)
    }

    // 4. Fallback jika kategori database belum selesai dimuat
    return CategoryDto(
        categoryId = "cat-${item.code}",
        name = item.code,
        label = item.label,
        isActive = true,
    )
}

/**
 * Bottom Sheet Overlay Pilih Kecamatan COD
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DistrictPickerBottomSheet(
    selectedDistrict: DistrictOption,
    onDistrictSelected: (DistrictOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = PreLuvColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = colors.surface,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = 28.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color(0xFFD8DCE2))
                    .align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Pilih Kecamatan COD",
                    style = PreLuvTypography.ScreenTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colors.inkDark,
                )

                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = Color(0xFFF0F2F5),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = colors.inkDark,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            DistrictOption.entries.forEach { district ->
                val isSelected = district == selectedDistrict
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) colors.actionSelected else Color.Transparent)
                        .clickable { onDistrictSelected(district) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = district.label,
                        style = PreLuvTypography.Body,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) colors.actionSelectedFg else colors.inkDark,
                        fontSize = 15.sp,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}
