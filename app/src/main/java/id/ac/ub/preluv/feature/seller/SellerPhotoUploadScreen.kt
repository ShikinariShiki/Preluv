package id.ac.ub.preluv.feature.seller

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvButton
import id.ac.ub.preluv.ui.components.PreLuvButtonVariant
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography
import java.io.File
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class PendingPhotoEditSession(
    val role: PhotoRole,
    val slotTitle: String,
    val sourceBytes: ByteArray,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerPhotoUploadScreen(
    onNext: () -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SellerViewModel? = null,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val uiState = viewModel?.uiState?.collectAsState()?.value
    var localFormState by remember { mutableStateOf(SellerListingFormState()) }
    val formState = uiState?.formState ?: localFormState

    var pendingRole by remember { mutableStateOf<PhotoRole?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var pickerSheetRole by remember { mutableStateOf<PhotoRole?>(null) }
    var activeEditorSession by remember { mutableStateOf<PendingPhotoEditSession?>(null) }

    fun slotTitleFor(role: PhotoRole): String = when (role) {
        PhotoRole.FRONT -> if (isEn) "1. Front" else "1. Depan"
        PhotoRole.BACK -> if (isEn) "2. Back" else "2. Belakang"
        PhotoRole.DETAIL -> if (isEn) "3. Fabric Detail" else "3. Detail Kain"
        PhotoRole.DEFECT -> if (formState.isDefectPhotoRequired) {
            if (isEn) "4. Flaw Proof" else "4. Bukti Cacat"
        } else {
            if (isEn) "4. Extra Photo (Optional)" else "4. Foto Tambahan (Opsional)"
        }
    }

    fun recordSlotReadFailure(role: PhotoRole, uri: Uri, errMsg: String) {
        if (viewModel != null) {
            viewModel.setPhotoLocalUri(role, uri.toString())
            viewModel.updatePhotoSlotStatus(
                role = role,
                status = UploadSlotStatus.Failed,
                errorMessage = errMsg,
            )
        } else {
            val updated = localFormState.photoSlots.toMutableMap()
            updated[role] = PhotoSlotState(
                role = role,
                localUri = uri.toString(),
                uploadStatus = UploadSlotStatus.Failed,
                errorMessage = errMsg,
            )
            localFormState = localFormState.copy(photoSlots = updated)
        }
    }

    fun loadUriIntoEditor(role: PhotoRole, uri: Uri) {
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                }.getOrNull()
            }
            if (bytes != null && bytes.isNotEmpty()) {
                activeEditorSession = PendingPhotoEditSession(
                    role = role,
                    slotTitle = slotTitleFor(role),
                    sourceBytes = bytes,
                )
            } else {
                val errMsg = if (isEn) {
                    "Could not read the selected photo. Please try again."
                } else {
                    "Gagal membaca file foto. Pilih ulang foto."
                }
                recordSlotReadFailure(role, uri, errMsg)
            }
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val role = pendingRole ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        loadUriIntoEditor(role, uri)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val role = pendingRole ?: return@rememberLauncherForActivityResult
        val uri = pendingCameraUri ?: return@rememberLauncherForActivityResult
        pendingCameraUri = null
        if (!success) return@rememberLauncherForActivityResult
        loadUriIntoEditor(role, uri)
    }

    fun launchCameraFor(role: PhotoRole) {
        pendingRole = role
        val tempUri = runCatching {
            val cameraDir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
            val tempFile = File.createTempFile("preluv_${role.name.lowercase()}_", ".jpg", cameraDir)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", tempFile)
        }.getOrNull()

        if (tempUri == null) {
            val errMsg = if (isEn) {
                "Camera storage is not available right now."
            } else {
                "Penyimpanan kamera belum siap. Coba pilih dari galeri."
            }
            recordSlotReadFailure(role, Uri.EMPTY, errMsg)
            return
        }

        pendingCameraUri = tempUri
        takePictureLauncher.launch(tempUri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val role = pendingRole ?: return@rememberLauncherForActivityResult
        if (granted) {
            launchCameraFor(role)
        } else {
            val errMsg = if (isEn) {
                "Camera permission is required to take a photo."
            } else {
                "Izin kamera diperlukan untuk mengambil foto."
            }
            recordSlotReadFailure(role, Uri.EMPTY, errMsg)
        }
    }

    fun startCameraFlow(role: PhotoRole) {
        pendingRole = role
        val hasCameraPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCameraPermission) {
            launchCameraFor(role)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun startGalleryFlow(role: PhotoRole) {
        pendingRole = role
        galleryPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    fun openPickerFor(role: PhotoRole) {
        pickerSheetRole = role
    }

    fun openEditorForExisting(role: PhotoRole) {
        val slot = formState.photoSlots[role]
        val cached = viewModel?.getCachedPhotoBytes(role)
        if (cached != null && cached.isNotEmpty()) {
            activeEditorSession = PendingPhotoEditSession(
                role = role,
                slotTitle = slotTitleFor(role),
                sourceBytes = cached,
            )
            return
        }
        val uriStr = slot?.localUri ?: slot?.remoteObjectPath
        if (uriStr.isNullOrBlank()) {
            openPickerFor(role)
            return
        }
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                runCatching {
                    when {
                        uriStr.startsWith("content://") ->
                            context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { it.readBytes() }
                        uriStr.startsWith("file://") ->
                            Uri.parse(uriStr).path?.let { File(it).readBytes() }
                        uriStr.startsWith("http://") || uriStr.startsWith("https://") ->
                            URL(uriStr).openStream().use { it.readBytes() }
                        else -> null
                    }
                }.getOrNull()
            }
            if (bytes != null && bytes.isNotEmpty()) {
                activeEditorSession = PendingPhotoEditSession(
                    role = role,
                    slotTitle = slotTitleFor(role),
                    sourceBytes = bytes,
                )
            } else {
                openPickerFor(role)
            }
        }
    }

    val requiredCount = formState.requiredPhotoRoles.size
    val uploadedRequiredCount = formState.requiredPhotoRoles.count { formState.photoSlots[it]?.isUploaded == true }
    val failedRoles = formState.failedPhotoRoles

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreLuvButton(
                    text = if (formState.isSavingDraft) {
                        if (isEn) "Saving..." else "Menyimpan..."
                    } else {
                        if (isEn) "Save Draft" else "Simpan Draft"
                    },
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
                    text = strings.sellerStepPreview,
                    onClick = {
                        viewModel?.nextStep()
                        onNext()
                    },
                    variant = PreLuvButtonVariant.Primary,
                    modifier = Modifier.weight(1.35f),
                )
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
                title = if (isEn) "Upload Photos" else "Unggah Foto",
                onBack = {
                    viewModel?.previousStep()
                    onBack()
                },
            )

            SellerStepProgressBar(currentStep = 3)

            // Dynamic section title reflecting required vs optional slot 4
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (formState.isDefectPhotoRequired) {
                        if (isEn) "4 Required Photo Angles" else "4 Sudut Foto Wajib"
                    } else {
                        if (isEn) "3 Required Photos · 1 Optional" else "3 Foto Wajib · 1 Opsional"
                    },
                    style = PreLuvTypography.SectionTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    ),
                    color = colors.textPrimary,
                )
                Text(
                    text = if (isEn) {
                        "$uploadedRequiredCount of $requiredCount required uploaded · Tap a photo to crop, rotate, or mark details."
                    } else {
                        "$uploadedRequiredCount dari $requiredCount foto wajib siap · Ketuk foto untuk potong, putar, atau tandai detail."
                    },
                    style = PreLuvTypography.Caption,
                    color = colors.textSecondary,
                )
            }

            // 2x2 photo slot grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PhotoSlotItem(
                    title = slotTitleFor(PhotoRole.FRONT),
                    slotState = formState.photoSlots[PhotoRole.FRONT],
                    isOptional = false,
                    isEn = isEn,
                    modifier = Modifier.weight(1f),
                    onPickNew = { openPickerFor(PhotoRole.FRONT) },
                    onEditPhoto = { openEditorForExisting(PhotoRole.FRONT) },
                    onRetry = {
                        if (viewModel != null) viewModel.retryPhotoSlot(PhotoRole.FRONT)
                        else openPickerFor(PhotoRole.FRONT)
                    },
                )
                PhotoSlotItem(
                    title = slotTitleFor(PhotoRole.BACK),
                    slotState = formState.photoSlots[PhotoRole.BACK],
                    isOptional = false,
                    isEn = isEn,
                    modifier = Modifier.weight(1f),
                    onPickNew = { openPickerFor(PhotoRole.BACK) },
                    onEditPhoto = { openEditorForExisting(PhotoRole.BACK) },
                    onRetry = {
                        if (viewModel != null) viewModel.retryPhotoSlot(PhotoRole.BACK)
                        else openPickerFor(PhotoRole.BACK)
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PhotoSlotItem(
                    title = slotTitleFor(PhotoRole.DETAIL),
                    slotState = formState.photoSlots[PhotoRole.DETAIL],
                    isOptional = false,
                    isEn = isEn,
                    modifier = Modifier.weight(1f),
                    onPickNew = { openPickerFor(PhotoRole.DETAIL) },
                    onEditPhoto = { openEditorForExisting(PhotoRole.DETAIL) },
                    onRetry = {
                        if (viewModel != null) viewModel.retryPhotoSlot(PhotoRole.DETAIL)
                        else openPickerFor(PhotoRole.DETAIL)
                    },
                )
                PhotoSlotItem(
                    title = slotTitleFor(PhotoRole.DEFECT),
                    slotState = formState.photoSlots[PhotoRole.DEFECT],
                    isOptional = !formState.isDefectPhotoRequired,
                    isEn = isEn,
                    modifier = Modifier.weight(1f),
                    onPickNew = { openPickerFor(PhotoRole.DEFECT) },
                    onEditPhoto = { openEditorForExisting(PhotoRole.DEFECT) },
                    onRetry = {
                        if (viewModel != null) viewModel.retryPhotoSlot(PhotoRole.DEFECT)
                        else openPickerFor(PhotoRole.DEFECT)
                    },
                )
            }

            // Dynamic retry banner: ONLY rendered when at least one slot actually failed
            if (failedRoles.isNotEmpty()) {
                val failedNames = failedRoles.joinToString(", ") { slotTitleFor(it) }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.statusErrorBg,
                    border = BorderStroke(1.dp, colors.statusErrorFg.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = colors.statusErrorFg,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (isEn) {
                                "Upload failed for $failedNames. Retry that slot without refilling earlier steps."
                            } else {
                                "Unggah gagal pada $failedNames. Ulangi slot tersebut tanpa mengisi ulang form sebelumnya."
                            },
                            style = PreLuvTypography.Caption.copy(
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = colors.statusErrorFg,
                        )
                    }
                }
            }

            formState.formError?.let { err ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.statusErrorBg,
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
    }

    pickerSheetRole?.let { targetRole ->
        ModalBottomSheet(
            onDismissRequest = { pickerSheetRole = null },
            containerColor = colors.surface,
            contentColor = colors.textPrimary,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (isEn) "Choose Photo Source" else "Pilih Sumber Foto",
                    style = PreLuvTypography.SectionTitle.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    ),
                    color = colors.textPrimary,
                )

                Surface(
                    onClick = {
                        pickerSheetRole = null
                        startCameraFlow(targetRole)
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.stage,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = PreLuvHairlineIcons.Camera,
                            contentDescription = null,
                            tint = colors.actionPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = if (isEn) "Take Photo (Camera)" else "Ambil Foto (Kamera)",
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                        )
                    }
                }

                Surface(
                    onClick = {
                        pickerSheetRole = null
                        startGalleryFlow(targetRole)
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.stage,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = colors.actionPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = if (isEn) "Choose from Gallery" else "Pilih dari Galeri",
                            style = PreLuvTypography.Body.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                        )
                    }
                }
            }
        }
    }

    activeEditorSession?.let { session ->
        SellerPhotoEditorDialog(
            role = session.role,
            slotTitle = session.slotTitle,
            sourceBytes = session.sourceBytes,
            onDismiss = { activeEditorSession = null },
            onReplacePhoto = {
                val targetRole = session.role
                activeEditorSession = null
                openPickerFor(targetRole)
            },
            onConfirm = { editedUri, editedBytes ->
                val targetRole = session.role
                activeEditorSession = null
                if (viewModel != null) {
                    viewModel.uploadPhotoSlot(targetRole, editedUri, editedBytes)
                } else {
                    val updated = localFormState.photoSlots.toMutableMap()
                    updated[targetRole] = PhotoSlotState(
                        role = targetRole,
                        localUri = editedUri,
                        remoteObjectPath = "local/$targetRole",
                        uploadStatus = UploadSlotStatus.Uploaded,
                    )
                    localFormState = localFormState.copy(photoSlots = updated)
                }
            },
        )
    }
}

@Composable
private fun PhotoSlotItem(
    title: String,
    slotState: PhotoSlotState?,
    isOptional: Boolean,
    isEn: Boolean,
    onPickNew: () -> Unit,
    onEditPhoto: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val hasPhoto = !slotState?.localUri.isNullOrBlank() || !slotState?.remoteObjectPath.isNullOrBlank()
    val isFailed = slotState?.isFailed == true
    val isUploading = slotState?.isUploading == true
    val isUploaded = slotState?.isUploaded == true

    val cardBorder = when {
        isFailed -> BorderStroke(1.5.dp, colors.statusErrorFg)
        isUploaded -> BorderStroke(1.5.dp, colors.actionPrimary)
        else -> BorderStroke(1.dp, colors.borderSubtle)
    }

    val cardBg = if (isFailed) colors.statusErrorBg else colors.surface

    Surface(
        modifier = modifier.clickable {
            when {
                isFailed -> onRetry()
                hasPhoto && !isUploading -> onEditPhoto()
                !isUploading -> onPickNew()
            }
        },
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = cardBorder,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isFailed) colors.surface else colors.stage),
            ) {
                when {
                    isFailed -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = colors.statusErrorFg,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isEn) "Upload failed" else "Unggah gagal",
                                style = PreLuvTypography.Caption.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                ),
                                color = colors.statusErrorFg,
                            )
                        }
                    }

                    hasPhoto -> {
                        AsyncImage(
                            model = slotState?.localUri ?: slotState?.remoteObjectPath,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (isUploading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(colors.background.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.5.dp,
                                    color = colors.actionPrimary,
                                )
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = PreLuvHairlineIcons.Camera,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isEn) "Tap to add" else "Pilih foto",
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }

            Text(
                text = title,
                style = PreLuvTypography.Body.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                ),
                color = if (isFailed) colors.statusErrorFg else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            when {
                isFailed -> {
                    Surface(
                        onClick = onRetry,
                        shape = RoundedCornerShape(8.dp),
                        color = colors.dangerSolid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = colors.dangerSolidFg,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.retry,
                                style = PreLuvTypography.Caption.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                ),
                                color = colors.dangerSolidFg,
                            )
                        }
                    }
                }

                isUploading -> {
                    Text(
                        text = if (isEn) "Uploading..." else "Mengunggah...",
                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.Medium),
                        color = colors.textSecondary,
                    )
                }

                isUploaded -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = PreLuvHairlineIcons.Check,
                                contentDescription = null,
                                tint = colors.actionPrimary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (isEn) "Uploaded" else "Terunggah",
                                style = PreLuvTypography.Caption.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                ),
                                color = colors.actionPrimary,
                            )
                        }
                        Text(
                            text = strings.edit,
                            style = PreLuvTypography.Caption.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onEditPhoto() }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }

                else -> {
                    Text(
                        text = if (isOptional) {
                            if (isEn) "Optional" else "Opsional"
                        } else {
                            if (isEn) "Required" else "Wajib"
                        },
                        style = PreLuvTypography.Caption.copy(fontSize = 11.sp),
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}
