package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.components.PreLuvTextField
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerProductSizeScreen(
    onNext: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SellerViewModel? = null,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN

    val uiState = viewModel?.uiState?.collectAsState()?.value
    var localFormState by remember { mutableStateOf(SellerListingFormState()) }
    val formState = uiState?.formState ?: localFormState

    var showGuideDialog by remember { mutableStateOf(false) }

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
                        text = if (isEn) "Continue to Photos" else "Lanjut ke Unggah Foto",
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
            verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            SellerTopHeader(
                title = if (isEn) "Clothing Size" else "Ukuran Pakaian",
                onBack = {
                    viewModel?.previousStep()
                    onBack()
                },
            )

            SellerStepProgressBar(currentStep = 2)

            // Clean theme-aware info card (zero pill border radius)
            Surface(
                color = colors.actionSelected,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (isEn) {
                            "Separate tag size and cm measurements"
                        } else {
                            "Pisahkan label pabrik dan angka cm"
                        },
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = colors.actionSelectedFg,
                    )
                    Text(
                        text = if (isEn) {
                            "Free Size or unlabeled items still need at least one cm measurement."
                        } else {
                            "Pakaian Free Size atau Tanpa Label tetap wajib diisi angka sentimeter."
                        },
                        style = PreLuvTypography.Caption.copy(fontSize = 13.sp, lineHeight = 18.sp),
                        color = colors.textPrimary,
                    )
                }
            }

            // Factory size label selector (clean flat tiles, >= 44dp height)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isEn) "Factory Size Tag" else "Ukuran Label Pabrik",
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    SellerFactorySizeOption.entries.forEach { option ->
                        val selected = formState.factorySize == option
                        Surface(
                            onClick = {
                                if (viewModel != null) {
                                    viewModel.selectFactorySize(option)
                                } else {
                                    localFormState = localFormState.copy(factorySize = option)
                                }
                            },
                            color = if (selected) colors.actionSelected else colors.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.actionPrimary else colors.borderControl,
                            ),
                            modifier = Modifier.height(44.dp),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = option.label,
                                    style = PreLuvTypography.Control.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) colors.actionSelectedFg else colors.textPrimary,
                                )
                            }
                        }
                    }
                }
            }

            // Measured size header with "Cara Ukur" button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (isEn) "Measurements (cm)" else "Ukuran Terukur (cm)",
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                Surface(
                    onClick = { showGuideDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderControl),
                    modifier = Modifier.height(40.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.HelpCircle,
                            contentDescription = null,
                            tint = colors.actionPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (isEn) "How to Measure" else "Cara Ukur",
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            ),
                            color = colors.textPrimary,
                        )
                    }
                }
            }

            // Measurement inputs using PreLuvTextField (dark/light aware, true placeholder)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PreLuvTextField(
                    label = if (isEn) "Chest Width (cm)" else "Lebar Dada (cm)",
                    value = formState.chestWidthCm,
                    onValueChange = { raw ->
                        val sanitized = sanitizeDecimalInput(raw)
                        if (viewModel != null) {
                            viewModel.updateChestWidth(sanitized)
                        } else {
                            localFormState = localFormState.copy(chestWidthCm = sanitized)
                        }
                    },
                    placeholder = "52",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )

                PreLuvTextField(
                    label = if (isEn) "Top Length (cm)" else "Panjang Pakaian (cm)",
                    value = formState.topLengthCm,
                    onValueChange = { raw ->
                        val sanitized = sanitizeDecimalInput(raw)
                        if (viewModel != null) {
                            viewModel.updateTopLength(sanitized)
                        } else {
                            localFormState = localFormState.copy(topLengthCm = sanitized)
                        }
                    },
                    placeholder = "68",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )

                PreLuvTextField(
                    label = if (isEn) "Waist Circumference (cm)" else "Lingkar Pinggang (cm)",
                    value = formState.waistCircCm,
                    onValueChange = { raw ->
                        val sanitized = sanitizeDecimalInput(raw)
                        if (viewModel != null) {
                            viewModel.updateWaistCirc(sanitized)
                        } else {
                            localFormState = localFormState.copy(waistCircCm = sanitized)
                        }
                    },
                    placeholder = "76",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )

                PreLuvTextField(
                    label = if (isEn) "Bottom Length (cm)" else "Panjang Bawahan (cm)",
                    value = formState.bottomLengthCm,
                    onValueChange = { raw ->
                        val sanitized = sanitizeDecimalInput(raw)
                        if (viewModel != null) {
                            viewModel.updateBottomLength(sanitized)
                        } else {
                            localFormState = localFormState.copy(bottomLengthCm = sanitized)
                        }
                    },
                    placeholder = "98",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            }

            // Clean inline preview card (no pill slop)
            Surface(
                color = colors.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (isEn) "Shown in Buyer Catalog" else "Tampil di Katalog Pembeli",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textSecondary,
                    )
                    val summaryParts = buildList {
                        add("Label ${formState.factorySize.label}")
                        if (formState.chestWidthCm.isNotBlank()) add("LD ${formState.chestWidthCm} cm")
                        if (formState.topLengthCm.isNotBlank()) add("P ${formState.topLengthCm} cm")
                        if (formState.waistCircCm.isNotBlank()) add("LP ${formState.waistCircCm} cm")
                        if (formState.bottomLengthCm.isNotBlank()) add("PB ${formState.bottomLengthCm} cm")
                    }
                    Text(
                        text = summaryParts.joinToString(" · "),
                        style = PreLuvTypography.Body.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (showGuideDialog) {
            MeasureGuideDialog(
                isEn = isEn,
                onDismiss = { showGuideDialog = false },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MeasureGuideDialog(
    isEn: Boolean,
    onDismiss: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isEn) "Measurement Guide (cm)" else "Panduan Cara Ukur (cm)",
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
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                GuideSectionCard(
                    title = if (isEn) "Tops & Outerwear" else "Atasan dan Luaran",
                    calloutPrimary = if (isEn) "Chest width (flat, pit to pit)" else "Lebar dada (rata, ketiak ke ketiak)",
                    calloutSecondary = if (isEn) "Length (shoulder to bottom hem)" else "Panjang baju (bahu ke tepi bawah)",
                    tip = if (isEn) {
                        "Lay the garment flat on a table before measuring."
                    } else {
                        "Ukur pakaian dalam kondisi rata di meja."
                    },
                )

                GuideSectionCard(
                    title = if (isEn) "Bottoms" else "Bawahan",
                    calloutPrimary = if (isEn) "Waist circumference (flat width x 2)" else "Lingkar pinggang (lebar rata x 2)",
                    calloutSecondary = if (isEn) "Length (waistband to hem)" else "Panjang bawahan (pinggang ke ujung bawah)",
                    tip = if (isEn) {
                        "Measure the top waistband flat, then double it for circumference."
                    } else {
                        "Ukur tepi pinggang rata lalu kalikan dua untuk lingkar."
                    },
                )

                PreLuvButton(
                    text = if (isEn) "Got It" else "Mengerti",
                    onClick = onDismiss,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                )
            }
        }
    }
}

@Composable
private fun GuideSectionCard(
    title: String,
    calloutPrimary: String,
    calloutSecondary: String,
    tip: String,
) {
    val colors = PreLuvColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.stage,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.statusReservedBg,
            ) {
                Text(
                    text = calloutPrimary,
                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.statusReservedFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.actionSelected,
            ) {
                Text(
                    text = calloutSecondary,
                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.actionSelectedFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            Text(
                text = tip,
                style = PreLuvTypography.Caption.copy(fontSize = 12.sp, lineHeight = 17.sp),
                color = colors.textSecondary,
            )
        }
    }
}

private fun sanitizeDecimalInput(input: String): String {
    val filtered = input.filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    if (firstDot < 0) return filtered
    val before = filtered.substring(0, firstDot + 1)
    val after = filtered.substring(firstDot + 1).replace(".", "")
    return before + after
}
