package id.ac.ub.preluv.feature.buyer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvOverlayDialog
import id.ac.ub.preluv.ui.components.PreLuvOverlaySheet
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.components.PreLuvTextField
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Hosts all 8 Modul 2 Buyer overlays from Figma Page 03 Row 4:
 * 1-3. Tour 1/3, 2/3, 3/3 modals
 * 4. Filter & Urutkan sheet (with min > max inline validation)
 * 5. Ajukan Tawaran COD sheet
 * 6. Simulasi Pembayaran sheet (PAY-1 strictly badged 'Simulasi Pasca-PAM')
 * 7. Laporkan Listing sheet (inserts public.reports ticket)
 * 8. Batalkan COD dialog
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuyerOverlayHost(
    overlay: BuyerOverlayState,
    categories: List<CategoryDto>,
    isSubmitting: Boolean,
    resolvePhotoUrl: (String) -> String?,
    onDismiss: () -> Unit,
    onSetTourStep: (Int) -> Unit,
    onUpdateFilterDraft: (
        categoryId: String?,
        clearCategory: Boolean,
        sizeFilterCode: String?,
        clearSize: Boolean,
        districtCode: String?,
        clearDistrict: Boolean,
        sortBy: CatalogSortOption?,
        minPriceInput: String?,
        maxPriceInput: String?,
    ) -> Unit,
    onApplyFilterSheet: () -> Unit,
    onResetFilters: () -> Unit,
    onUpdateOfferSheet: (amount: String?, place: String?, timePreset: String?) -> Unit,
    onSubmitOfferSheet: () -> Unit,
    onUpdatePaymentSim: (SimulationPaymentMethod?, SimulationPaymentStatus?) -> Unit,
    onUpdateReportSheet: (reason: String?, notes: String?) -> Unit,
    onSubmitReportSheet: () -> Unit,
    onUpdateCancelCodReason: (String) -> Unit,
    onConfirmCancelCod: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN

    when (overlay) {
        BuyerOverlayState.None -> Unit

        is BuyerOverlayState.TourGuide -> {
            val (title, headline, desc) = when (overlay.step) {
                1 -> Triple(
                    if (isEn) "Guide 1/3" else "Panduan 1/3",
                    if (isEn) "Check Measured Sizes" else "Cek Ukuran Nyata",
                    if (isEn) {
                        "Filter Malang student listings by category, price, and exact centimeter dimensions."
                    } else {
                        "Saring pakaian mahasiswa Malang berdasarkan kategori, harga, dan ukuran sentimeter."
                    },
                )
                2 -> Triple(
                    if (isEn) "Guide 2/3" else "Panduan 2/3",
                    if (isEn) "Review Photos & Condition" else "Periksa Foto & Kondisi",
                    if (isEn) {
                        "Inspect every angle and seller wear notes before placing an offer."
                    } else {
                        "Lihat foto pakaian dan catatan kondisi dari penjual sebelum menawar."
                    },
                )
                else -> Triple(
                    if (isEn) "Guide 3/3" else "Panduan 3/3",
                    if (isEn) "Negotiate & Campus COD" else "Tawar & COD Kampus",
                    if (isEn) {
                        "Chat directly and agree on a safe public campus meetup spot."
                    } else {
                        "Diskusikan harga di chat lalu sepakati titik temu COD yang aman di kampus."
                    },
                )
            }

            PreLuvOverlayDialog(
                title = title,
                onDismissRequest = onDismiss,
            ) {
                Text(
                    text = if (isEn) "Step ${overlay.step} of 3" else "Langkah ${overlay.step} dari 3",
                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.actionPrimary,
                )
                Text(
                    text = headline,
                    style = PreLuvTypography.SectionTitle,
                    color = colors.textPrimary,
                )
                Text(
                    text = desc,
                    style = PreLuvTypography.Body,
                    color = colors.textSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    PreLuvButton(
                        text = if (overlay.step < 3) (if (isEn) "Skip" else "Lewati") else strings.close,
                        onClick = onDismiss,
                        variant = PreLuvButtonVariant.Outline,
                        modifier = Modifier.weight(1f),
                    )
                    PreLuvButton(
                        text = if (overlay.step < 3) strings.next else (if (isEn) "Start Exploring" else "Mulai Jelajah"),
                        onClick = {
                            if (overlay.step < 3) {
                                onSetTourStep(overlay.step + 1)
                            } else {
                                onDismiss()
                            }
                        },
                        variant = PreLuvButtonVariant.Primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        is BuyerOverlayState.FilterSheet -> {
            PreLuvOverlaySheet(
                title = strings.filterTitle,
                onDismissRequest = onDismiss,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                ) {
                    Text(
                        text = if (isEn) "Category" else "Kategori",
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        BuyerFilterChip(
                            label = strings.allCategories,
                            selected = overlay.draft.categoryId == null,
                            onClick = {
                                onUpdateFilterDraft(null, true, null, false, null, false, null, null, null)
                            },
                            solidEmeraldWhenSelected = true,
                        )
                        categories.forEach { cat ->
                            BuyerFilterChip(
                                label = cat.label,
                                selected = overlay.draft.categoryId == cat.categoryId,
                                onClick = {
                                    onUpdateFilterDraft(cat.categoryId, false, null, false, null, false, null, null, null)
                                },
                                solidEmeraldWhenSelected = true,
                            )
                        }
                    }

                    Text(
                        text = if (isEn) "Size" else "Ukuran",
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        SizeFilterOption.entries.forEach { opt ->
                            val selected = (overlay.draft.sizeFilterCode.orEmpty()) == opt.code
                            val sizeLabel = if (opt == SizeFilterOption.ALL) strings.allCategories else opt.label
                            BuyerFilterChip(
                                label = sizeLabel,
                                selected = selected,
                                onClick = {
                                    onUpdateFilterDraft(
                                        null,
                                        false,
                                        opt.code,
                                        opt.code.isEmpty(),
                                        null,
                                        false,
                                        null,
                                        null,
                                        null,
                                    )
                                },
                            )
                        }
                    }

                    Text(
                        text = if (isEn) "Malang Area" else "Kecamatan Malang",
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                        verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        BuyerFilterChip(
                            label = strings.allAreas,
                            selected = overlay.draft.districtCode.isNullOrBlank(),
                            onClick = {
                                onUpdateFilterDraft(null, false, null, false, null, true, null, null, null)
                            },
                            solidEmeraldWhenSelected = true,
                        )
                        DistrictOption.entries.forEach { district ->
                            BuyerFilterChip(
                                label = district.label,
                                selected = overlay.draft.districtCode == district.code,
                                onClick = {
                                    onUpdateFilterDraft(null, false, null, false, district.code, false, null, null, null)
                                },
                                solidEmeraldWhenSelected = true,
                            )
                        }
                    }

                    Text(
                        text = if (isEn) "Price Range (IDR)" else "Rentang Harga (Rupiah)",
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        PreLuvTextField(
                            value = overlay.minPriceInput,
                            onValueChange = { value ->
                                onUpdateFilterDraft(
                                    null,
                                    false,
                                    null,
                                    false,
                                    null,
                                    false,
                                    null,
                                    value.filter(Char::isDigit),
                                    null,
                                )
                            },
                            label = if (isEn) "Min Price" else "Harga Min",
                            placeholder = "30000",
                            errorText = if (overlay.priceError != null) "Cek batas min" else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                        PreLuvTextField(
                            value = overlay.maxPriceInput,
                            onValueChange = { value ->
                                onUpdateFilterDraft(
                                    null,
                                    false,
                                    null,
                                    false,
                                    null,
                                    false,
                                    null,
                                    null,
                                    value.filter(Char::isDigit),
                                )
                            },
                            label = if (isEn) "Max Price" else "Harga Max",
                            placeholder = "100000",
                            errorText = if (overlay.priceError != null) "Cek batas max" else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (overlay.priceError != null) {
                        Text(
                            text = overlay.priceError,
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.statusErrorFg,
                        )
                    }

                    Text(
                        text = strings.sortTitle,
                        style = PreLuvTypography.Control,
                        color = colors.textPrimary,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = colors.stage,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CatalogSortOption.entries.forEach { sort ->
                                val selected = overlay.draft.sortBy == sort
                                val sortLabel = if (isEn) {
                                    when (sort) {
                                        CatalogSortOption.TERBARU -> "Newest"
                                        CatalogSortOption.TERMURAH -> "Lowest"
                                        CatalogSortOption.TERMAHAL -> "Highest"
                                    }
                                } else {
                                    sort.label
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            onUpdateFilterDraft(null, false, null, false, null, false, sort, null, null)
                                        },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) colors.actionPrimary else colors.stage,
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = sortLabel,
                                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (selected) colors.actionPrimaryFg else colors.textSecondary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    ) {
                        PreLuvButton(
                            text = strings.reset,
                            onClick = onResetFilters,
                            variant = PreLuvButtonVariant.Outline,
                            modifier = Modifier.weight(0.4f),
                        )
                        PreLuvButton(
                            text = strings.apply,
                            onClick = onApplyFilterSheet,
                            variant = PreLuvButtonVariant.Primary,
                            modifier = Modifier.weight(0.6f),
                        )
                    }
                }
            }
        }

        is BuyerOverlayState.OfferSheet -> {
            val placePresets = listOf("Gerbang Veteran UB", "Perpustakaan Pusat UB", "Filkom UB")
            val timePresets = listOf("Hari Ini, 16.00 WIB", "Besok, 15.00 WIB", "Akhir Pekan, 10.00 WIB")

            PreLuvOverlaySheet(
                title = "Ajukan Tawaran COD",
                onDismissRequest = onDismiss,
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.stage,
                ) {
                    Row(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BuyerGarmentStageImage(
                            imageUrl = overlay.coverPhotoPath?.let { resolvePhotoUrl(it) },
                            title = overlay.productTitle,
                            cornerRadius = PreLuvRadius.Small,
                            modifier = Modifier.size(48.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = overlay.productTitle,
                                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Harga tayang ${formatRupiah(overlay.listingPriceIdr)}",
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }

                PreLuvTextField(
                    value = overlay.amountInput,
                    onValueChange = { v -> onUpdateOfferSheet(v.filter(Char::isDigit), null, null) },
                    label = "Nominal Tawaran (Rp)",
                    placeholder = "40000",
                    errorText = overlay.validationError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )

                Text(
                    text = "Titik Temu COD",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    placePresets.forEach { preset ->
                        BuyerFilterChip(
                            label = preset,
                            selected = overlay.meetingPlaceInput == preset,
                            onClick = { onUpdateOfferSheet(null, preset, null) },
                        )
                    }
                }

                PreLuvTextField(
                    value = overlay.meetingPlaceInput,
                    onValueChange = { onUpdateOfferSheet(null, it, null) },
                    label = "Lokasi Pertemuan",
                    placeholder = "Gerbang Veteran UB",
                )

                Text(
                    text = "Jadwal Pertemuan",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    timePresets.forEach { time ->
                        BuyerFilterChip(
                            label = time,
                            selected = overlay.meetingTimePreset == time,
                            onClick = { onUpdateOfferSheet(null, null, time) },
                        )
                    }
                }

                PreLuvButton(
                    text = "Kirim Tawaran",
                    onClick = onSubmitOfferSheet,
                    variant = PreLuvButtonVariant.Primary,
                    fillMaxWidth = true,
                    loading = isSubmitting,
                )
                PreLuvButton(
                    text = "Batal",
                    onClick = onDismiss,
                    variant = PreLuvButtonVariant.Outline,
                    fillMaxWidth = true,
                )
            }
        }

        is BuyerOverlayState.PaymentSimulationSheet -> {
            val serviceFee = if (overlay.method == SimulationPaymentMethod.COD_CASH) 0 else 1500
            val total = overlay.amountIdr + serviceFee

            PreLuvOverlaySheet(
                title = "Simulasi Pembayaran",
                onDismissRequest = onDismiss,
            ) {
                PreLuvStatusPill(
                    text = "SIMULASI Pasca-PAM",
                    tone = PreLuvStatusTone.Reserved,
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.stage,
                ) {
                    Row(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BuyerGarmentStageImage(
                            imageUrl = overlay.coverPhotoPath?.let { resolvePhotoUrl(it) },
                            title = overlay.productTitle,
                            cornerRadius = PreLuvRadius.Small,
                            modifier = Modifier.size(48.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = overlay.productTitle,
                                style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Total ${formatRupiah(total)}",
                                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                color = colors.actionPrimary,
                            )
                        }
                    }
                }

                Text(
                    text = "Metode Pembayaran",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    SimulationPaymentMethod.entries.forEach { method ->
                        BuyerFilterChip(
                            label = method.label,
                            selected = overlay.method == method,
                            onClick = { onUpdatePaymentSim(method, null) },
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.background,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Column(
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Harga Pakaian", style = PreLuvTypography.Caption, color = colors.textSecondary)
                            Text(formatRupiah(overlay.amountIdr), style = PreLuvTypography.Caption, color = colors.textPrimary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Biaya Layanan (Simulasi)", style = PreLuvTypography.Caption, color = colors.textSecondary)
                            Text(formatRupiah(serviceFee), style = PreLuvTypography.Caption, color = colors.textPrimary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Total Pembayaran", style = PreLuvTypography.Control, color = colors.textPrimary)
                            Text(formatRupiah(total), style = PreLuvTypography.Control, color = colors.actionPrimary)
                        }
                    }
                }

                Text(
                    text = "Pratinjau Status (Simulasi Pasca-PAM)",
                    style = PreLuvTypography.Control,
                    color = colors.textPrimary,
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = colors.stage,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SimulationPaymentStatus.entries.forEach { st ->
                            val selected = overlay.simStatus == st
                            val bg = when {
                                selected && st == SimulationPaymentStatus.PENDING -> colors.statusReservedBg
                                selected && st == SimulationPaymentStatus.SUCCESS -> colors.actionSelected
                                selected && st == SimulationPaymentStatus.FAILED -> colors.statusErrorBg
                                else -> colors.stage
                            }
                            val fg = when {
                                selected && st == SimulationPaymentStatus.PENDING -> colors.statusReservedFg
                                selected && st == SimulationPaymentStatus.SUCCESS -> colors.actionSelectedFg
                                selected && st == SimulationPaymentStatus.FAILED -> colors.statusErrorFg
                                else -> colors.textSecondary
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onUpdatePaymentSim(null, st) },
                                shape = RoundedCornerShape(8.dp),
                                color = bg,
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = st.label,
                                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                        color = fg,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.statusReservedBg,
                ) {
                    Text(
                        text = "Simulasi Pasca-PAM: tidak ada pemanggilan gateway pembayaran atau transaksi perbankan nyata.",
                        style = PreLuvTypography.Caption,
                        color = colors.statusReservedFg,
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                    )
                }

                PreLuvButton(
                    text = "Tutup Simulasi",
                    onClick = onDismiss,
                    variant = PreLuvButtonVariant.Dark,
                    fillMaxWidth = true,
                )
            }
        }

        is BuyerOverlayState.ReportListingSheet -> {
            val reasons = listOf(
                "Produk di luar kategori pakaian",
                "Kondisi atau cacat tidak sesuai",
                "Foto menyesatkan atau duplikat",
                "Dugaan penipuan atau harga tidak wajar",
            )

            PreLuvOverlaySheet(
                title = "Laporkan Listing",
                onDismissRequest = onDismiss,
            ) {
                Text(
                    text = overlay.productTitle,
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )

                reasons.forEach { reason ->
                    val isSelected = overlay.selectedReason == reason
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(PreLuvRadius.Card))
                            .clickable { onUpdateReportSheet(reason, null) },
                        shape = RoundedCornerShape(PreLuvRadius.Card),
                        color = if (isSelected) colors.statusErrorBg else colors.stage,
                        border = if (isSelected) BorderStroke(1.dp, colors.statusErrorFg) else null,
                    ) {
                        Row(
                            modifier = Modifier.padding(PreLuvSpacing.Md),
                            horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isSelected) {
                                    Icons.Outlined.RadioButtonChecked
                                } else {
                                    Icons.Outlined.RadioButtonUnchecked
                                },
                                contentDescription = null,
                                tint = if (isSelected) colors.statusErrorFg else colors.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = reason,
                                style = PreLuvTypography.Caption.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) colors.statusErrorFg else colors.textPrimary,
                            )
                        }
                    }
                }

                PreLuvTextField(
                    value = overlay.notesInput,
                    onValueChange = { onUpdateReportSheet(null, it) },
                    label = "Catatan Tambahan",
                    placeholder = "Jelaskan ketidaksesuaian yang ditemukan...",
                    errorText = overlay.validationError,
                    singleLine = false,
                    minLines = 2,
                )

                PreLuvButton(
                    text = "Kirim Laporan",
                    onClick = onSubmitReportSheet,
                    variant = PreLuvButtonVariant.Danger,
                    fillMaxWidth = true,
                    loading = isSubmitting,
                )
            }
        }

        is BuyerOverlayState.CancelCodDialog -> {
            PreLuvOverlayDialog(
                title = "Batalkan COD?",
                onDismissRequest = onDismiss,
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(PreLuvRadius.Card),
                    color = colors.statusErrorBg,
                ) {
                    Text(
                        text = "${overlay.listingTitle} akan kembali berstatus Tersedia jika tidak dibatasi oleh moderasi.",
                        style = PreLuvTypography.Caption,
                        color = colors.statusErrorFg,
                        modifier = Modifier.padding(PreLuvSpacing.Md),
                    )
                }

                PreLuvTextField(
                    value = overlay.reasonInput,
                    onValueChange = onUpdateCancelCodReason,
                    label = "Alasan Pembatalan",
                    placeholder = "Jadwal kuliah bentrok, tidak jadi bertemu",
                    errorText = overlay.validationError,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(PreLuvSpacing.Sm),
                ) {
                    PreLuvButton(
                        text = "Kembali",
                        onClick = onDismiss,
                        variant = PreLuvButtonVariant.Outline,
                        modifier = Modifier.weight(1f),
                    )
                    PreLuvButton(
                        text = "Ya, Batalkan",
                        onClick = onConfirmCancelCod,
                        variant = PreLuvButtonVariant.Danger,
                        loading = isSubmitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

