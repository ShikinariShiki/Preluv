package id.ac.ub.preluv.feature.auth.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.feature.auth.AuthUiState
import id.ac.ub.preluv.feature.auth.DistrictUiItem
import id.ac.ub.preluv.feature.auth.ProfileDistrictUiState
import id.ac.ub.preluv.feature.auth.RecoveryRequestMode
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvMetaChips
import id.ac.ub.preluv.ui.components.PreLuvStatusPill
import id.ac.ub.preluv.ui.components.PreLuvStatusTone
import id.ac.ub.preluv.ui.components.PreLuvTextField
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography

/**
 * Page 03 Row 1 AUTH-2 Pulihkan Akses: expired link recovery + pending action listing check.
 */
@Composable
fun AuthRecoveryScreen(
    uiState: AuthUiState,
    onBackClick: () -> Unit,
    onEmailChange: (String) -> Unit,
    onModeChange: (RecoveryRequestMode) -> Unit,
    onResendLink: () -> Unit,
    onCheckPendingListing: () -> Unit,
    onResumePendingAction: () -> Unit,
    onBackToExplore: () -> Unit,
) {
    val colors = PreLuvColors.current

    LaunchedEffect(uiState.pendingAction?.listingId) {
        onCheckPendingListing()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding(),
    ) {
        AuthTopHeader(
            title = "Pulihkan Akses",
            onBackClick = onBackClick,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AuthFeedbackBanner(
                message = "Tautan verifikasi kedaluwarsa. Minta tautan baru di bawah.",
                isError = true,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RecoveryRequestMode.entries.forEach { mode ->
                    val selected = uiState.recoveryMode == mode
                    Surface(
                        onClick = { onModeChange(mode) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(PreLuvRadius.Pill),
                        color = if (selected) colors.actionSelected else colors.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) colors.actionPrimary else colors.borderSubtle,
                        ),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) colors.actionSelectedFg else colors.textPrimary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PreLuvTextField(
                        value = uiState.recoveryEmail,
                        onValueChange = onEmailChange,
                        label = "Email Terdaftar",
                        placeholder = "bella.ub@student.ac.id",
                        errorText = uiState.recoveryEmailError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    )

                    if (!uiState.errorMessage.isNullOrBlank()) {
                        AuthFeedbackBanner(message = uiState.errorMessage, isError = true)
                    }

                    if (!uiState.recoveryStatusMessage.isNullOrBlank()) {
                        AuthFeedbackBanner(
                            message = uiState.recoveryStatusMessage,
                            isError = false,
                        )
                    }

                    PreLuvButton(
                        text = "Kirim Ulang Tautan",
                        onClick = onResendLink,
                        variant = PreLuvButtonVariant.Primary,
                        loading = uiState.isSubmitting,
                        fillMaxWidth = true,
                    )
                }
            }

            if (uiState.pendingAction != null || uiState.pendingListingPreview != null) {
                val preview = uiState.pendingListingPreview
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surface,
                    border = BorderStroke(1.25.dp, colors.actionPrimary),
                    shadowElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PreLuvStatusPill(
                            text = "Aksi Tertunda",
                            tone = PreLuvStatusTone.Pending,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 60.dp, height = 70.dp)
                                    .clip(RoundedCornerShape(PreLuvRadius.Small))
                                    .background(colors.stage),
                                contentAlignment = Alignment.Center,
                            ) {
                                GarmentIllustrationCanvas(
                                    accentColor = colors.actionPrimary,
                                    fabricColor = Color(0xFF3E7CB1),
                                    collarColor = Color(0xFF1D3557),
                                    modifier = Modifier.padding(8.dp),
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = preview?.title ?: "Lanjutkan Aksi Sebelumnya",
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary,
                                )
                                if (preview != null) {
                                    Text(
                                        text = formatRupiah(preview.priceIdr),
                                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                        color = colors.actionPrimary,
                                    )
                                    PreLuvMetaChips(
                                        items = listOf(preview.sizeLabel, preview.availability.labelId),
                                        compact = true,
                                    )
                                }
                            }
                        }

                        if (!uiState.pendingActionWarning.isNullOrBlank()) {
                            AuthFeedbackBanner(
                                message = uiState.pendingActionWarning,
                                isError = true,
                            )
                        }

                        PreLuvButton(
                            text = if (preview == null || preview.isAvailable) {
                                "Buka Detail Pakaian"
                            } else {
                                "Cek Ulang Ketersediaan"
                            },
                            onClick = if (preview == null || preview.isAvailable) {
                                onResumePendingAction
                            } else {
                                onCheckPendingListing
                            },
                            variant = PreLuvButtonVariant.Dark,
                            loading = uiState.isCheckingPendingListing,
                            fillMaxWidth = true,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))

            PreLuvButton(
                text = "Kembali ke Jelajah",
                onClick = onBackToExplore,
                variant = PreLuvButtonVariant.Outline,
                fillMaxWidth = true,
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Page 03 Row 1 AUTH-3 Pilih Area Malang.
 */
@Composable
fun DistrictPickerScreen(
    uiState: ProfileDistrictUiState,
    onBackClick: () -> Unit,
    onSelectDistrict: (DistrictOption) -> Unit,
    onSaveDistrict: () -> Unit,
) {
    val colors = PreLuvColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding(),
    ) {
        AuthTopHeader(
            title = "Pilih Area Malang",
            onBackClick = onBackClick,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = PreLuvSpacing.Lg, vertical = PreLuvSpacing.Sm),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Kecamatan Utama COD",
                style = PreLuvTypography.ScreenTitle,
                color = colors.textPrimary,
            )

            if (!uiState.errorMessage.isNullOrBlank()) {
                AuthFeedbackBanner(message = uiState.errorMessage, isError = true)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = uiState.districts,
                    key = { it.option.code },
                ) { item ->
                    DistrictChoiceCard(
                        item = item,
                        isSelected = item.option == uiState.selectedDistrict,
                        onClick = { onSelectDistrict(item.option) },
                    )
                }
            }

            PreLuvButton(
                text = "Simpan Area & Mulai",
                onClick = onSaveDistrict,
                variant = PreLuvButtonVariant.Primary,
                loading = uiState.isSaving,
                fillMaxWidth = true,
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DistrictChoiceCard(
    item: DistrictUiItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = PreLuvColors.current
    val fill = if (isSelected) colors.actionSelected else colors.surface
    val borderColor = if (isSelected) colors.actionPrimary else colors.borderSubtle
    val borderWidth = if (isSelected) 1.6.dp else 1.dp
    val titleColor = if (isSelected) colors.actionSelectedFg else colors.textPrimary

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PreLuvRadius.Medium),
        color = fill,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = if (isSelected || colors.isDark) 0.dp else 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = item.option.label,
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = titleColor,
                )
                Text(
                    text = item.areaSummary,
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                )
            }

            Icon(
                imageVector = if (isSelected) {
                    Icons.Outlined.CheckCircle
                } else {
                    Icons.Outlined.LocationOn
                },
                contentDescription = if (isSelected) "Dipilih" else null,
                tint = if (isSelected) colors.actionPrimary else colors.textSecondary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
