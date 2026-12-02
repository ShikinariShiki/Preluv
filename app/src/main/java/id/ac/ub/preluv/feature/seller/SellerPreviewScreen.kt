package id.ac.ub.preluv.feature.seller

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import id.ac.ub.preluv.core.common.formatRupiah
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerPreviewScreen(
    onNext: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SellerViewModel? = null,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN

    val uiState = viewModel?.uiState?.collectAsState()?.value
    var localFormState by remember { mutableStateOf(SellerListingFormState(contentRulesAgreed = true)) }
    val formState = uiState?.formState ?: localFormState

    var showPublishConfirmDialog by remember { mutableStateOf(false) }

    val titleText = formState.title.ifBlank {
        if (isEn) "Untitled Listing" else "Judul Belum Diisi"
    }
    val priceText = formState.priceIdr?.let { formatRupiah(it) } ?: "Rp0"
    val sizeText = "Label ${formState.factorySize.label}"
    val ldMeasurement = formState.chestWidthCm.takeIf { it.isNotBlank() }?.let { "LD $it cm" }
    val districtText = formState.selectedDistrict.label
    val conditionText = if (isEn) {
        when (formState.condition) {
            SellerConditionOption.SEPERTI_BARU -> "Like New"
            SellerConditionOption.BAIK -> "Good"
            SellerConditionOption.CACAT_TERLIHAT -> "Visible Flaw"
        }
    } else {
        formState.condition.label
    }
    val photoCount = formState.uploadedPhotoCount
    val photoCountLabel = if (isEn) "$photoCount Photos" else "$photoCount Foto"

    val metaSummaryParts = listOfNotNull(
        sizeText,
        ldMeasurement,
        districtText.takeIf { it.isNotBlank() },
        conditionText,
    )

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
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    PreLuvButton(
                        text = strings.publishListing,
                        onClick = { showPublishConfirmDialog = true },
                        loading = formState.isPublishing,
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            SellerTopHeader(
                title = if (isEn) "Preview & Rules" else "Pratinjau & Aturan",
                onBack = {
                    viewModel?.previousStep()
                    onBack()
                },
            )

            // 1. Listing summary card (inline metadata, zero pill slop)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Surface(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(14.dp)),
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
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(32.dp),
                                        )
                                    }
                                },
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Checkroom,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(32.dp),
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
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = priceText,
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                            ),
                            color = colors.actionPrimary,
                        )
                        SellerInlineMetaText(parts = metaSummaryParts)
                        Text(
                            text = photoCountLabel,
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            // 2. Content rules card (crisp contrast in both Light and Dark themes)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.Shield,
                            contentDescription = null,
                            tint = colors.actionPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (isEn) "PreLuv Listing Rules" else "Aturan Konten PreLuv",
                            style = PreLuvTypography.SectionTitle.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            ),
                            color = colors.textPrimary,
                        )
                    }

                    val rules = if (isEn) {
                        listOf(
                            "1. Wearable clothes only. Shoes, bags, hats, and accessories are not allowed.",
                            "2. Use unfiltered real photos and note any visible flaws honestly.",
                            "3. Do not include personal phone numbers in the public description.",
                        )
                    } else {
                        listOf(
                            "1. Hanya pakaian layak pakai. Sepatu, tas, topi, dan aksesori ditolak.",
                            "2. Gunakan foto asli tanpa filter dan catat cacat yang terlihat.",
                            "3. Jangan tulis nomor kontak pribadi di deskripsi publik.",
                        )
                    }
                    rules.forEach { rule ->
                        Text(
                            text = rule,
                            style = PreLuvTypography.Body.copy(
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                            ),
                            color = colors.textSecondary,
                        )
                    }
                }
            }

            // 3. Dark-aware interactive confirmation row (never bright white on dark!)
            val isAgreed = formState.contentRulesAgreed
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        val nextAgreed = !isAgreed
                        if (viewModel != null) {
                            viewModel.toggleContentRules(nextAgreed)
                        } else {
                            localFormState = localFormState.copy(contentRulesAgreed = nextAgreed)
                        }
                    },
                shape = RoundedCornerShape(14.dp),
                color = if (isAgreed) colors.actionSelected else colors.surface,
                border = BorderStroke(
                    1.dp,
                    if (isAgreed) colors.actionPrimary.copy(alpha = 0.45f) else colors.borderControl,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = isAgreed,
                        onCheckedChange = { checked ->
                            if (viewModel != null) {
                                viewModel.toggleContentRules(checked)
                            } else {
                                localFormState = localFormState.copy(contentRulesAgreed = checked)
                            }
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.actionPrimary,
                            checkmarkColor = colors.actionPrimaryFg,
                            uncheckedColor = colors.borderControl,
                        ),
                    )
                    Text(
                        text = if (isEn) {
                            "Photos and condition match the actual item"
                        } else {
                            "Foto dan kondisi sudah sesuai barang asli"
                        },
                        style = PreLuvTypography.Body.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        ),
                        color = if (isAgreed) colors.actionSelectedFg else colors.textPrimary,
                    )
                }
            }

            // 4. Duplicate publish protection note
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = if (isEn) "Duplicate Protection" else "Perlindungan Terbit Ganda",
                        style = PreLuvTypography.Body.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = if (isEn) {
                            "Retrying on a slow connection still creates only one listing."
                        } else {
                            "Kirim ulang saat jaringan lambat tetap menghasilkan satu listing."
                        },
                        style = PreLuvTypography.Caption.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = colors.textSecondary,
                    )
                }
            }

            formState.formError?.let { err ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.statusErrorBg,
                    border = BorderStroke(1.dp, colors.statusErrorFg.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = err,
                        style = PreLuvTypography.Caption,
                        color = colors.statusErrorFg,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Dark-aware Publish Confirmation Dialog
        if (showPublishConfirmDialog) {
            BasicAlertDialog(
                onDismissRequest = { showPublishConfirmDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isEn) "Publish Listing Now?" else "Terbitkan Listing Sekarang?",
                                style = PreLuvTypography.ScreenTitle.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                ),
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                onClick = { showPublishConfirmDialog = false },
                                modifier = Modifier.size(34.dp),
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

                        // Dark-aware summary box
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.actionSelected,
                            border = BorderStroke(1.dp, colors.actionPrimary.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = titleText,
                                    style = PreLuvTypography.Body.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                    ),
                                    color = colors.textPrimary,
                                )
                                Text(
                                    text = priceText,
                                    style = PreLuvTypography.SectionTitle.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                    ),
                                    color = colors.actionSelectedFg,
                                )
                                SellerInlineMetaText(
                                    parts = listOfNotNull(sizeText, ldMeasurement, photoCountLabel),
                                )
                            }
                        }

                        Text(
                            text = if (isEn) {
                                "Your listing goes live in the catalog and remains subject to moderator review."
                            } else {
                                "Produk langsung tayang di katalog dan tetap dapat ditinjau tim moderator."
                            },
                            style = PreLuvTypography.Caption.copy(
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            ),
                            color = colors.textSecondary,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PreLuvButton(
                                text = if (isEn) "Review" else "Periksa",
                                onClick = { showPublishConfirmDialog = false },
                                variant = PreLuvButtonVariant.Outline,
                                modifier = Modifier.weight(1f),
                            )
                            PreLuvButton(
                                text = if (formState.isPublishing) {
                                    if (isEn) "Publishing..." else "Menerbitkan..."
                                } else {
                                    if (isEn) "Yes, Publish" else "Ya, Terbitkan"
                                },
                                onClick = {
                                    if (!formState.isPublishing) {
                                        showPublishConfirmDialog = false
                                        if (viewModel != null) {
                                            viewModel.toggleContentRules(true)
                                            viewModel.publishCurrentListing(onSuccess = onNext)
                                        } else {
                                            onNext()
                                        }
                                    }
                                },
                                variant = PreLuvButtonVariant.Primary,
                                modifier = Modifier.weight(1.25f),
                            )
                        }
                    }
                }
            }
        }
    }
}
