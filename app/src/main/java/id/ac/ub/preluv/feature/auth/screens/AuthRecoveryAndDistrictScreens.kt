package id.ac.ub.preluv.feature.auth.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.core.session.UserPreferredMode
import id.ac.ub.preluv.feature.auth.AuthUiState
import id.ac.ub.preluv.feature.auth.DistrictUiItem
import id.ac.ub.preluv.feature.auth.MalangDistrictDetectionResult
import id.ac.ub.preluv.feature.auth.MalangLocationResolver
import id.ac.ub.preluv.feature.auth.ProfileDistrictUiState
import id.ac.ub.preluv.feature.auth.RecoveryRequestMode
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.components.PreLuvMetaChips
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvRadius
import id.ac.ub.preluv.ui.theme.PreLuvSpacing
import id.ac.ub.preluv.ui.theme.PreLuvTypography
import kotlinx.coroutines.launch

/**
 * AUTH-2 Recovery screen: expired link recovery + pending listing availability check.
 */
@OptIn(ExperimentalComposeUiApi::class)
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
    val strings = PreLuvStrings.current
    val isEnglish = strings.language == PreLuvLanguage.EN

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
            title = if (isEnglish) "Recover Access" else "Pulihkan Akses",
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
                message = if (isEnglish) {
                    "Need a fresh verification or password reset link? Request one below."
                } else {
                    "Link verifikasi kedaluwarsa atau lupa sandi? Kirim ulang link baru di bawah."
                },
                isError = false,
            )

            // Crisp segmented mode control (replaces rounded pill buttons)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.stage,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    RecoveryRequestMode.entries.forEach { mode ->
                        val selected = uiState.recoveryMode == mode
                        Surface(
                            onClick = { onModeChange(mode) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) colors.surface else Color.Transparent,
                            border = if (selected) BorderStroke(1.dp, colors.borderSubtle) else null,
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (isEnglish) mode.labelEn else mode.labelId,
                                    style = PreLuvTypography.Caption.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) colors.textPrimary else colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = if (isEnglish) "Registered email" else "Email terdaftar",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textSecondary,
                    )

                    Pic1SoftInputField(
                        value = uiState.recoveryEmail,
                        onValueChange = onEmailChange,
                        placeholder = strings.emailPlaceholder,
                        isError = uiState.recoveryEmailError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!uiState.recoveryEmailError.isNullOrBlank()) {
                        Text(
                            text = uiState.recoveryEmailError,
                            style = PreLuvTypography.Caption,
                            color = colors.statusErrorFg,
                        )
                    }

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
                        text = if (isEnglish) "Send Link" else "Kirim Ulang Link",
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
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (isEnglish) "PENDING ACTION" else "AKSI TERTUNDA",
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.actionPrimary,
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
                                    text = preview?.title ?: if (isEnglish) "Resume Previous Item" else "Lanjutkan Barang Sebelumnya",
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
                                if (isEnglish) "Open Item Details" else "Buka Detail Pakaian"
                            } else {
                                if (isEnglish) "Recheck Availability" else "Cek Ulang Ketersediaan"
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
                text = if (isEnglish) "Back to Explore" else "Kembali ke Jelajah",
                onClick = onBackToExplore,
                variant = PreLuvButtonVariant.Outline,
                fillMaxWidth = true,
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Welcoming post-login Account Setup screen (Fixes #4, #5, #6, #7):
 * Smooth entrance after Google/email login, asks Buyer/Seller/Both preference,
 * offers Keep/Change saved area for returning accounts, and supports GPS Auto-District detection.
 */
@Composable
fun DistrictPickerScreen(
    uiState: ProfileDistrictUiState,
    onBackClick: () -> Unit,
    onSelectMode: (UserPreferredMode) -> Unit,
    onSelectDistrict: (DistrictOption) -> Unit,
    onKeepSavedDistrict: () -> Unit,
    onLocationDetectionStarted: () -> Unit,
    onLocationDetectionCompleted: (Result<MalangDistrictDetectionResult>, Boolean) -> Unit,
    onLocationPermissionDenied: (Boolean) -> Unit,
    onSaveDistrict: () -> Unit,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEnglish = strings.language == PreLuvLanguage.EN
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        contentVisible = true
    }

    fun runLocationLookup() {
        onLocationDetectionStarted()
        scope.launch {
            val result = MalangLocationResolver.detectCurrentMalangDistrict(context)
            onLocationDetectionCompleted(result, isEnglish)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            runLocationLookup()
        } else {
            onLocationPermissionDenied(isEnglish)
        }
    }

    fun requestCurrentLocation() {
        if (MalangLocationResolver.hasLocationPermission(context)) {
            runLocationLookup()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                ),
            )
        }
    }

    val firstName = uiState.displayName
        ?.trim()
        ?.substringBefore(" ")
        ?.takeIf { it.isNotBlank() }

    val greetingTitle = when {
        firstName != null && isEnglish -> "Welcome, $firstName"
        firstName != null -> "Halo, $firstName"
        isEnglish -> "Set up your account"
        else -> "Siapkan akunmu"
    }

    val greetingSubtitle = if (isEnglish) {
        "Pick how you plan to use PreLuv and your main Malang meetup area."
    } else {
        "Atur peran utamamu dan kecamatan COD di Malang sebelum mulai."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AnimatedVisibility(
            visible = contentVisible,
            enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) +
                slideInVertically(
                    initialOffsetY = { it / 16 },
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessLow),
                ),
            modifier = Modifier.weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = PreLuvSpacing.Lg,
                    end = PreLuvSpacing.Lg,
                    top = 18.dp,
                    bottom = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "welcome_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isEnglish) "ACCOUNT SETUP" else "PENGATURAN AKUN",
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.actionPrimary,
                        )
                        Text(
                            text = greetingTitle,
                            style = PreLuvTypography.ScreenTitle,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = greetingSubtitle,
                            style = PreLuvTypography.Body,
                            color = colors.textSecondary,
                        )
                    }
                }

                // Returning account saved area notice with quick keep option (Fix #6)
                val savedDistrict = uiState.savedDistrictFromProfile
                if (savedDistrict != null) {
                    item(key = "saved_area_notice") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.actionSelected,
                            border = BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = if (isEnglish) {
                                            "Saved area: ${savedDistrict.label}"
                                        } else {
                                            "Area tersimpan: ${savedDistrict.label}"
                                        },
                                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                                        color = colors.actionSelectedFg,
                                    )
                                    Text(
                                        text = if (isEnglish) {
                                            "Keep this area or choose another below."
                                        } else {
                                            "Tetap pakai area ini atau ganti di bawah."
                                        },
                                        style = PreLuvTypography.Caption,
                                        color = colors.textSecondary,
                                    )
                                }
                                Surface(
                                    onClick = onKeepSavedDistrict,
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.actionPrimary,
                                ) {
                                    Text(
                                        text = if (isEnglish) "Keep" else "Pakai",
                                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Bold),
                                        color = colors.actionPrimaryFg,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (!uiState.errorMessage.isNullOrBlank()) {
                    item(key = "error_banner") {
                        AuthFeedbackBanner(message = uiState.errorMessage, isError = true)
                    }
                }

                // Section 1: Buyer / Seller role preference (Fix #7)
                item(key = "role_header") {
                    Column(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = strings.chooseRoleTitle,
                            style = PreLuvTypography.SectionTitle,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = strings.chooseRoleSubtitle,
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }
                }

                item(key = "role_selector") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RolePreferenceCard(
                            icon = PreLuvHairlineIcons.Compass,
                            title = strings.roleBuyer,
                            description = strings.roleBuyerDesc,
                            selected = uiState.selectedMode == UserPreferredMode.BUYER,
                            onClick = { onSelectMode(UserPreferredMode.BUYER) },
                        )
                        RolePreferenceCard(
                            icon = PreLuvHairlineIcons.PlusCircle,
                            title = strings.roleSeller,
                            description = strings.roleSellerDesc,
                            selected = uiState.selectedMode == UserPreferredMode.SELLER,
                            onClick = { onSelectMode(UserPreferredMode.SELLER) },
                        )
                        RolePreferenceCard(
                            icon = PreLuvHairlineIcons.User,
                            title = strings.roleBoth,
                            description = strings.roleBothDesc,
                            selected = uiState.selectedMode == UserPreferredMode.BOTH,
                            onClick = { onSelectMode(UserPreferredMode.BOTH) },
                        )
                    }
                }

                // Section 2: Malang District + GPS Auto-Detect (Fix #5)
                item(key = "district_header") {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = strings.chooseDistrictTitle,
                            style = PreLuvTypography.SectionTitle,
                            color = colors.textPrimary,
                        )
                        Text(
                            text = strings.chooseDistrictSubtitle,
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }
                }

                item(key = "gps_auto_detect") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { if (!uiState.isDetectingLocation) requestCurrentLocation() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.actionSelected,
                            border = BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (uiState.isDetectingLocation) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.actionPrimary,
                                    )
                                } else {
                                    Icon(
                                        imageVector = PreLuvHairlineIcons.MapPin,
                                        contentDescription = null,
                                        tint = colors.actionPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (uiState.isDetectingLocation) {
                                        strings.detectingLocation
                                    } else if (isEnglish) {
                                        "Use Current Location"
                                    } else {
                                        "Isi Otomatis dari Lokasi Saat Ini"
                                    },
                                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.actionSelectedFg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        if (!uiState.locationStatusMessage.isNullOrBlank()) {
                            AuthFeedbackBanner(
                                message = uiState.locationStatusMessage,
                                isError = uiState.locationStatusIsWarning,
                            )
                        }
                    }
                }

                items(
                    items = uiState.districts,
                    key = { it.option.code },
                ) { item ->
                    DistrictChoiceCard(
                        item = item,
                        isSelected = item.option == uiState.selectedDistrict,
                        isGpsMatch = item.option == uiState.locationDetectedDistrict,
                        isEnglish = isEnglish,
                        onClick = { onSelectDistrict(item.option) },
                    )
                }
            }
        }

        // Clean docked footer CTA
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.borderSubtle),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PreLuvSpacing.Lg, vertical = 14.dp),
            ) {
                PreLuvButton(
                    text = if (isEnglish) "Save & Start" else "Simpan & Mulai",
                    onClick = onSaveDistrict,
                    variant = PreLuvButtonVariant.Primary,
                    loading = uiState.isSaving,
                    fillMaxWidth = true,
                )
            }
        }
    }
}

@Composable
private fun RolePreferenceCard(
    icon: ImageVector,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = PreLuvColors.current
    val fill = if (selected) colors.actionSelected else colors.surface
    val borderColor = if (selected) colors.actionPrimary else colors.borderSubtle
    val borderWidth = if (selected) 1.5.dp else 1.dp

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = fill,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) colors.actionPrimary.copy(alpha = 0.14f) else colors.stage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) colors.actionPrimary else colors.textPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) colors.actionSelectedFg else colors.textPrimary,
                )
                Text(
                    text = description,
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                )
            }
            if (selected) {
                Icon(
                    imageVector = PreLuvHairlineIcons.Check,
                    contentDescription = null,
                    tint = colors.actionPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun DistrictChoiceCard(
    item: DistrictUiItem,
    isSelected: Boolean,
    isGpsMatch: Boolean,
    isEnglish: Boolean,
    onClick: () -> Unit,
) {
    val colors = PreLuvColors.current
    val fill = if (isSelected) colors.actionSelected else colors.surface
    val borderColor = if (isSelected) colors.actionPrimary else colors.borderSubtle
    val borderWidth = if (isSelected) 1.5.dp else 1.dp
    val titleColor = if (isSelected) colors.actionSelectedFg else colors.textPrimary

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = fill,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.option.label,
                        style = PreLuvTypography.Control.copy(fontWeight = FontWeight.Bold),
                        color = titleColor,
                    )
                    if (isGpsMatch) {
                        Text(
                            text = if (isEnglish) "GPS match" else "Sesuai GPS",
                            style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.actionPrimary,
                        )
                    }
                }
                Text(
                    text = item.areaSummary,
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                )
            }

            Icon(
                imageVector = if (isSelected) PreLuvHairlineIcons.Check else PreLuvHairlineIcons.MapPin,
                contentDescription = if (isSelected) "Dipilih" else null,
                tint = if (isSelected) colors.actionPrimary else colors.textSecondary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
