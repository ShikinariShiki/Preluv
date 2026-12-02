package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.components.PreLuvTextField
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography

@Composable
fun SellerProductFormScreen(
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SellerViewModel? = null,
    onBack: () -> Unit = {},
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN

    val uiState = viewModel?.uiState?.collectAsState()?.value
    var localFormState by remember { mutableStateOf(SellerListingFormState()) }
    val formState = uiState?.formState ?: localFormState
    val categories = uiState?.categories ?: emptyList()

    var showCategorySheet by remember { mutableStateOf(false) }
    var showDistrictSheet by remember { mutableStateOf(false) }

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
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    PreLuvButton(
                        text = if (isEn) "Continue to Sizing" else "Lanjut ke Ukuran",
                        onClick = {
                            viewModel?.nextStep()
                            onNext()
                        },
                        variant = PreLuvButtonVariant.Primary,
                        fillMaxWidth = true,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            SellerTopHeader(
                title = strings.sellerNewListing,
                onBack = onBack,
            )

            SellerStepProgressBar(currentStep = 1)

            // 1. Kategori Pakaian
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isEn) "Clothing Category" else "Kategori Pakaian",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.borderControl, RoundedCornerShape(12.dp))
                        .clickable { showCategorySheet = true }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val categoryDisplay = getCategoryDisplayText(formState.selectedCategory)
                    Text(
                        text = categoryDisplay.ifBlank {
                            if (isEn) "Select clothing category" else "Pilih kategori pakaian"
                        },
                        style = PreLuvTypography.Body,
                        color = if (categoryDisplay.isNotBlank()) colors.textPrimary else colors.textSecondary,
                    )
                    Icon(
                        imageVector = PreLuvHairlineIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // 2. Judul Pakaian (true placeholder via OutlinedTextField)
            PreLuvTextField(
                label = if (isEn) "Item Title" else "Judul Pakaian",
                value = formState.title,
                onValueChange = { newTitle ->
                    if (viewModel != null) {
                        viewModel.updateTitle(newTitle)
                    } else {
                        localFormState = localFormState.copy(title = newTitle)
                    }
                },
                placeholder = if (isEn) "Blue plaid flannel shirt" else "Kemeja flanel kotak biru",
            )

            // 3. Harga (Rp)
            PreLuvTextField(
                label = if (isEn) "Price (Rp)" else "Harga (Rp)",
                value = formState.priceInput,
                onValueChange = { newPrice ->
                    val digitsOnly = newPrice.filter { it.isDigit() }
                    if (viewModel != null) {
                        viewModel.updatePrice(digitsOnly)
                    } else {
                        localFormState = localFormState.copy(priceInput = digitsOnly)
                    }
                },
                placeholder = "45000",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )

            // 4. Kecamatan COD
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isEn) "Meetup District (COD)" else "Kecamatan COD",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.borderControl, RoundedCornerShape(12.dp))
                        .clickable { showDistrictSheet = true }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.MapPin,
                            contentDescription = null,
                            tint = colors.actionPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = formState.selectedDistrict.label,
                            style = PreLuvTypography.Body,
                            color = colors.textPrimary,
                        )
                    }
                    Icon(
                        imageVector = PreLuvHairlineIcons.ChevronRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // 5. Kondisi (clean 3-segment selector instead of floating pills)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isEn) "Condition" else "Kondisi Pakaian",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.stage)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    SellerConditionOption.entries.forEach { option ->
                        val isSelected = formState.condition == option
                        val optionText = if (isEn) {
                            when (option) {
                                SellerConditionOption.SEPERTI_BARU -> "Like New"
                                SellerConditionOption.BAIK -> "Good"
                                SellerConditionOption.CACAT_TERLIHAT -> "Visible Flaw"
                            }
                        } else {
                            option.label
                        }
                        Surface(
                            onClick = {
                                if (viewModel != null) {
                                    viewModel.selectCondition(option)
                                } else {
                                    localFormState = localFormState.copy(condition = option)
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) colors.actionSelected else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.4f)) else null,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = optionText,
                                    style = PreLuvTypography.Caption.copy(
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (isSelected) colors.actionSelectedFg else colors.textSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // 6. Catatan Kondisi / Cacat
            PreLuvTextField(
                label = if (formState.isDefectPhotoRequired) {
                    if (isEn) "Flaw Notes (Required)" else "Catatan Cacat (Wajib)"
                } else {
                    if (isEn) "Condition Notes (Optional)" else "Catatan Kondisi (Opsional)"
                },
                value = formState.defectDescription,
                onValueChange = { newDesc ->
                    if (viewModel != null) {
                        viewModel.updateDefectDescription(newDesc)
                    } else {
                        localFormState = localFormState.copy(defectDescription = newDesc)
                    }
                },
                placeholder = if (isEn) {
                    "Describe wear or flaws if any"
                } else {
                    "Tulis catatan warna, bahan, atau cacat jika ada"
                },
                singleLine = false,
                minLines = 2,
                maxLines = 4,
            )

            // 7. Izinkan usulan tukar-tambah (real Switch instead of pill)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Open to Swap" else "Terima Usulan Tukar Tambah",
                            style = PreLuvTypography.Control,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = if (isEn) {
                                "Buyers can propose trading clothes."
                            } else {
                                "Pembeli boleh menawarkan tukar pakaian."
                            },
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = formState.swapEnabled,
                        onCheckedChange = { newSwap ->
                            if (viewModel != null) {
                                viewModel.toggleSwap(newSwap)
                            } else {
                                localFormState = localFormState.copy(swapEnabled = newSwap)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.actionPrimaryFg,
                            checkedTrackColor = colors.actionPrimary,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.stage,
                            uncheckedBorderColor = colors.borderControl,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryPickerBottomSheet(
    categories: List<CategoryDto>,
    selectedCategory: CategoryDto?,
    onCategorySelected: (CategoryDto) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var activeItem by remember {
        mutableStateOf(
            selectedCategory?.let { sel ->
                CATEGORY_SECTIONS.flatMap { it.second }.firstOrNull {
                    sel.name.contains(it.code, ignoreCase = true) || sel.label.contains(it.label, ignoreCase = true)
                }
            } ?: CategoryItemSpec("Atasan", "Kemeja", "kemeja"),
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
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.borderControl.copy(alpha = 0.5f))
                    .align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isEn) "Select Category" else "Pilih Kategori Pakaian",
                    style = PreLuvTypography.ScreenTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = colors.textPrimary,
                )

                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.stage,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.Close,
                            contentDescription = strings.close,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            CATEGORY_SECTIONS.forEach { (groupTitle, items) ->
                Text(
                    text = groupTitle,
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items.forEach { item ->
                        val isSelected = activeItem.label == item.label
                        Surface(
                            onClick = { activeItem = item },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) colors.actionSelected else colors.stage,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) colors.actionPrimary else colors.borderSubtle,
                            ),
                            modifier = Modifier.height(42.dp),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = item.label,
                                    style = PreLuvTypography.Body.copy(
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (isSelected) colors.actionSelectedFg else colors.textPrimary,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.stage,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Text(
                    text = if (isEn) {
                        "Shoes, hats, bags, and accessories are not supported on PreLuv yet."
                    } else {
                        "Sepatu, topi, tas, dan aksesori belum tersedia di PreLuv."
                    },
                    style = PreLuvTypography.Caption.copy(fontSize = 13.sp),
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            PreLuvButton(
                text = if (isEn) "Use ${activeItem.label}" else "Gunakan ${activeItem.label}",
                onClick = {
                    val resolvedCategory = resolveCategoryDto(activeItem, categories)
                    onCategorySelected(resolvedCategory)
                },
                variant = PreLuvButtonVariant.Primary,
                fillMaxWidth = true,
            )

            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

private fun resolveCategoryDto(item: CategoryItemSpec, categories: List<CategoryDto>): CategoryDto {
    categories.firstOrNull { it.name.equals(item.code, ignoreCase = true) }?.let {
        return it.copy(label = item.label)
    }

    categories.firstOrNull { it.label.contains(item.label, ignoreCase = true) }?.let {
        return it.copy(label = item.label)
    }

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

    return CategoryDto(
        categoryId = "cat-${item.code}",
        name = item.code,
        label = item.label,
        isActive = true,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DistrictPickerBottomSheet(
    selectedDistrict: DistrictOption,
    onDistrictSelected: (DistrictOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN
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
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.borderControl.copy(alpha = 0.5f))
                    .align(Alignment.CenterHorizontally),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isEn) "Select Meetup District" else "Pilih Kecamatan COD",
                    style = PreLuvTypography.ScreenTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = colors.textPrimary,
                )

                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.stage,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.Close,
                            contentDescription = strings.close,
                            tint = colors.textPrimary,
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
                        style = PreLuvTypography.Body.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 15.sp,
                        ),
                        color = if (isSelected) colors.actionSelectedFg else colors.textPrimary,
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.Check,
                            contentDescription = null,
                            tint = colors.actionSelectedFg,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}
