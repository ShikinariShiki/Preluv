package id.ac.ub.preluv.feature.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.ac.ub.preluv.core.model.CategoryDto
import id.ac.ub.preluv.core.model.ModerationStatus
import id.ac.ub.preluv.core.model.ReportStatus
import id.ac.ub.preluv.core.session.AuthSessionProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: AdminRepository,
    private val sessionProvider: AuthSessionProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionProvider.sessionState.collect { session ->
                _uiState.update { current ->
                    current.copy(
                        isAuthenticated = session.isAuthenticated,
                        isAdmin = session.isAdmin,
                        currentUserId = session.userId,
                        currentDisplayName = session.displayName?.takeIf { it.isNotBlank() }
                            ?: session.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                            ?: "Pengguna PreLuv",
                        currentEmail = session.email.orEmpty(),
                        currentDistrictCode = session.homeDistrictCode,
                        currentAvatarUrl = if (session.isAuthenticated && session.userId != null) {
                            session.avatarUrl
                        } else {
                            null
                        },
                    )
                }
                refreshAll()
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val snapshotResult = repository.loadDashboardSnapshot()
            snapshotResult.onSuccess { snapshot ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        sourceMode = snapshot.sourceMode,
                        metrics = snapshot.metrics,
                        categories = snapshot.categories,
                        moderationProducts = snapshot.moderationProducts,
                        reports = snapshot.reports,
                        blocks = snapshot.blocks,
                        directoryProfiles = snapshot.directoryProfiles,
                        activityLogs = snapshot.activityLogs,
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal memuat data panel admin.",
                    )
                }
            }

            if (sessionProvider.sessionState.value.isAuthenticated) {
                loadDeletionState()
            }
        }
    }

    fun loadDeletionState() {
        viewModelScope.launch {
            val impact = repository.previewDeletionImpact()
            val latest = repository.fetchLatestDeletionRequest()
            _uiState.update { current ->
                current.copy(
                    deletionImpact = impact.getOrDefault(current.deletionImpact),
                    existingDeletionRequest = latest.getOrNull(),
                )
            }
        }
    }

    fun selectModerationFilter(filter: ProductModerationFilter) {
        _uiState.update { it.copy(moderationFilter = filter) }
    }

    fun selectReportFilter(filter: ReportQueueFilter) {
        _uiState.update { it.copy(reportFilter = filter) }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(overlay = AdminOverlayState.None) }
    }

    fun openCreateCategorySheet() {
        _uiState.update {
            it.copy(
                overlay = AdminOverlayState.CategoryForm(
                    editingCategory = null,
                    parentGroupLabel = "Atasan",
                    label = "",
                    description = "",
                ),
            )
        }
    }

    fun openEditCategorySheet(category: CategoryDto) {
        val parentLabel = _uiState.value.categories
            .firstOrNull { it.categoryId == category.parentId }
            ?.label ?: "Tanpa Induk"
        _uiState.update {
            it.copy(
                overlay = AdminOverlayState.CategoryForm(
                    editingCategory = category,
                    parentGroupLabel = parentLabel,
                    label = category.label,
                    description = category.description.orEmpty(),
                ),
            )
        }
    }

    fun updateCategoryForm(
        parentGroupLabel: String? = null,
        label: String? = null,
        description: String? = null,
    ) {
        _uiState.update { state ->
            val form = state.overlay as? AdminOverlayState.CategoryForm ?: return@update state
            state.copy(
                overlay = form.copy(
                    parentGroupLabel = parentGroupLabel ?: form.parentGroupLabel,
                    label = label ?: form.label,
                    description = description ?: form.description,
                    validationError = null,
                ),
            )
        }
    }

    fun submitCategoryForm() {
        val form = _uiState.value.overlay as? AdminOverlayState.CategoryForm ?: return
        if (form.label.isBlank()) {
            _uiState.update {
                it.copy(overlay = form.copy(validationError = "Nama jenis pakaian wajib diisi."))
            }
            return
        }

        val parentId = if (form.parentGroupLabel == "Tanpa Induk") {
            null
        } else {
            _uiState.value.categories
                .firstOrNull {
                    it.label.equals(form.parentGroupLabel, ignoreCase = true) ||
                        it.name.equals(form.parentGroupLabel, ignoreCase = true)
                }
                ?.categoryId
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (form.editingCategory == null) {
                repository.createCategory(
                    label = form.label,
                    description = form.description,
                    parentId = parentId,
                )
            } else {
                repository.updateCategory(
                    categoryId = form.editingCategory.categoryId,
                    label = form.label,
                    description = form.description,
                    parentId = parentId,
                )
            }

            result.onSuccess { saved ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = AdminOverlayState.None,
                        feedbackMessage = "Kategori ${saved.label} tersimpan.",
                    )
                }
                refreshAll()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = form.copy(
                            validationError = err.message ?: "Gagal menyimpan kategori.",
                        ),
                    )
                }
            }
        }
    }

    fun openDeactivateCategoryDialog(category: CategoryDto) {
        _uiState.update {
            it.copy(overlay = AdminOverlayState.DeactivateCategoryConfirm(category))
        }
    }

    fun confirmSoftDeactivateCategory() {
        val confirm = _uiState.value.overlay as? AdminOverlayState.DeactivateCategoryConfirm ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.softDeactivateCategory(confirm.category.categoryId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overlay = AdminOverlayState.None,
                            feedbackMessage = "Kategori ${updated.label} dinonaktifkan. Produk lama tetap aman.",
                        )
                    }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overlay = AdminOverlayState.None,
                            errorMessage = err.message ?: "Gagal menonaktifkan kategori.",
                        )
                    }
                }
        }
    }

    fun reactivateCategory(categoryId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.reactivateCategory(categoryId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "Kategori ${updated.label} diaktifkan kembali.",
                        )
                    }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal mengaktifkan kategori.",
                        )
                    }
                }
        }
    }

    fun approveProduct(listingId: String, onApproved: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.approveProduct(listingId)
                .onSuccess { product ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "${product.title} disetujui dan ditayangkan.",
                        )
                    }
                    refreshAll()
                    onApproved()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal menyetujui produk.",
                        )
                    }
                }
        }
    }

    fun openModerationNoteSheet(
        listingId: String,
        productTitle: String,
        targetStatus: ModerationStatus,
    ) {
        _uiState.update {
            it.copy(
                overlay = AdminOverlayState.ProductModerationNote(
                    listingId = listingId,
                    productTitle = productTitle,
                    targetStatus = targetStatus,
                    note = "",
                ),
            )
        }
    }

    fun updateModerationNoteText(note: String) {
        _uiState.update { state ->
            val sheet = state.overlay as? AdminOverlayState.ProductModerationNote ?: return@update state
            state.copy(overlay = sheet.copy(note = note, validationError = null))
        }
    }

    fun submitModerationNote(onCompleted: () -> Unit = {}) {
        val sheet = _uiState.value.overlay as? AdminOverlayState.ProductModerationNote ?: return
        if (sheet.note.isBlank()) {
            _uiState.update {
                it.copy(
                    overlay = sheet.copy(
                        validationError = "Catatan moderasi wajib diisi sebelum menolak atau menyembunyikan produk.",
                    ),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.rejectOrHideProduct(
                listingId = sheet.listingId,
                targetStatus = sheet.targetStatus,
                moderationNote = sheet.note,
            ).onSuccess { updated ->
                val actionLabel = if (sheet.targetStatus == ModerationStatus.REJECTED) {
                    "ditolak"
                } else {
                    "disembunyikan"
                }
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = AdminOverlayState.None,
                        feedbackMessage = "${updated.title} $actionLabel dengan catatan moderasi.",
                    )
                }
                refreshAll()
                onCompleted()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = sheet.copy(
                            validationError = err.message ?: "Gagal menyimpan catatan moderasi.",
                        ),
                    )
                }
            }
        }
    }

    fun openReportResolutionSheet(
        reportItem: AdminReportItem,
        targetStatus: ReportStatus,
    ) {
        _uiState.update {
            it.copy(
                overlay = AdminOverlayState.ReportResolutionSheet(
                    reportItem = reportItem,
                    targetStatus = targetStatus,
                    resolution = "",
                ),
            )
        }
    }

    fun updateReportResolutionText(resolution: String) {
        _uiState.update { state ->
            val sheet = state.overlay as? AdminOverlayState.ReportResolutionSheet ?: return@update state
            state.copy(overlay = sheet.copy(resolution = resolution, validationError = null))
        }
    }

    fun submitReportResolution() {
        val sheet = _uiState.value.overlay as? AdminOverlayState.ReportResolutionSheet ?: return
        if (sheet.resolution.isBlank()) {
            _uiState.update {
                it.copy(
                    overlay = sheet.copy(
                        validationError = "Catatan penyelesaian wajib diisi.",
                    ),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateReportStatus(
                reportId = sheet.reportItem.reportId,
                targetStatus = sheet.targetStatus,
                resolution = sheet.resolution,
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = AdminOverlayState.None,
                        feedbackMessage = "Tiket ${sheet.reportItem.ticketCode} diperbarui ke ${sheet.targetStatus.labelId}.",
                    )
                }
                refreshAll()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = sheet.copy(
                            validationError = err.message ?: "Gagal memperbarui laporan.",
                        ),
                    )
                }
            }
        }
    }

    fun openBlockAccountDialog(
        targetUserId: String? = null,
        targetDisplayName: String? = null,
    ) {
        val currentId = _uiState.value.currentUserId
        val blockedIds = _uiState.value.blocks.map { it.block.blockedId }.toSet()
        val candidates = _uiState.value.directoryProfiles.filter {
            it.userId != currentId && it.userId !in blockedIds
        }
        val selected = candidates.firstOrNull { it.userId == targetUserId }
            ?: candidates.firstOrNull()
        val resolvedId = targetUserId ?: selected?.userId.orEmpty()
        val resolvedName = targetDisplayName ?: selected?.displayName ?: "Akun Terlapor"

        _uiState.update {
            it.copy(
                overlay = AdminOverlayState.BlockAccountConfirm(
                    targetUserId = resolvedId,
                    targetDisplayName = resolvedName,
                    selectableTargets = candidates,
                ),
            )
        }
    }

    fun selectBlockTarget(userId: String, displayName: String) {
        _uiState.update { state ->
            val dialog = state.overlay as? AdminOverlayState.BlockAccountConfirm ?: return@update state
            state.copy(
                overlay = dialog.copy(
                    targetUserId = userId,
                    targetDisplayName = displayName,
                ),
            )
        }
    }

    fun confirmBlockAccount() {
        val dialog = _uiState.value.overlay as? AdminOverlayState.BlockAccountConfirm ?: return
        if (dialog.targetUserId.isBlank()) {
            _uiState.update {
                it.copy(
                    overlay = AdminOverlayState.None,
                    errorMessage = "Tidak ada akun target yang tersedia untuk diblokir.",
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.createBlock(dialog.targetUserId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overlay = AdminOverlayState.None,
                            feedbackMessage = "${dialog.targetDisplayName} berhasil diblokir.",
                        )
                    }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overlay = AdminOverlayState.None,
                            errorMessage = err.message ?: "Gagal memblokir akun.",
                        )
                    }
                }
        }
    }

    fun unblockAccount(blockItem: AdminBlockItem) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.deleteBlock(blockItem.blockId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "Blokir untuk ${blockItem.blockedDisplayName} dibuka.",
                        )
                    }
                    refreshAll()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal membuka blokir akun.",
                        )
                    }
                }
        }
    }

    fun openDeletionConfirmDialog() {
        _uiState.update { it.copy(overlay = AdminOverlayState.DeletionRequestConfirm) }
    }

    fun confirmDeletionRequest() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.submitDeletionRequest()
                .onSuccess { request ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overlay = AdminOverlayState.None,
                            existingDeletionRequest = request,
                            feedbackMessage = "Permintaan penghapusan akun tercatat (${request.requestId.take(8)}).",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            overlay = AdminOverlayState.None,
                            errorMessage = err.message ?: "Gagal mengirim permintaan penghapusan akun.",
                        )
                    }
                }
        }
    }

    fun openManageProfileSheet() {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                overlay = AdminOverlayState.ManageProfileSheet(
                    displayName = if (current.isAuthenticated) current.currentDisplayName else "",
                    districtCode = current.currentDistrictCode ?: "lowokwaru",
                ),
            )
        }
    }

    fun updateManageProfileForm(
        displayName: String? = null,
        districtCode: String? = null,
    ) {
        _uiState.update { state ->
            val sheet = state.overlay as? AdminOverlayState.ManageProfileSheet ?: return@update state
            state.copy(
                overlay = sheet.copy(
                    displayName = displayName ?: sheet.displayName,
                    districtCode = districtCode ?: sheet.districtCode,
                    validationError = null,
                ),
            )
        }
    }

    fun saveManageProfile() {
        val sheet = _uiState.value.overlay as? AdminOverlayState.ManageProfileSheet ?: return
        val cleanName = sheet.displayName.trim()
        if (cleanName.isEmpty()) {
            _uiState.update {
                it.copy(
                    overlay = sheet.copy(validationError = "Nama tampilan tidak boleh kosong."),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateOwnProfile(
                displayName = cleanName,
                homeDistrictCode = sheet.districtCode,
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        currentDisplayName = cleanName,
                        currentDistrictCode = sheet.districtCode,
                        overlay = AdminOverlayState.None,
                        feedbackMessage = "Profil berhasil diperbarui.",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        overlay = sheet.copy(
                            validationError = err.message ?: "Gagal memperbarui profil.",
                        ),
                    )
                }
            }
        }
    }

    fun uploadProfileAvatar(
        bytes: ByteArray,
        onSaved: (String) -> Unit = {},
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.uploadAvatar(bytes)
                .onSuccess { publicUrl ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            currentAvatarUrl = publicUrl.takeIf { url -> url.isNotBlank() }
                                ?: it.currentAvatarUrl,
                            feedbackMessage = "Foto profil berhasil diperbarui.",
                        )
                    }
                    if (publicUrl.isNotBlank()) {
                        onSaved(publicUrl)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal mengunggah foto profil.",
                        )
                    }
                }
        }
    }

    fun openThemePickerSheet() {
        _uiState.update { it.copy(overlay = AdminOverlayState.ThemePickerSheet) }
    }

    fun openNotificationsSheet() {
        _uiState.update { it.copy(overlay = AdminOverlayState.NotificationsSheet) }
    }

    fun toggleNotificationSetting(
        codUpdates: Boolean? = null,
        chatAlerts: Boolean? = null,
        offerAlerts: Boolean? = null,
    ) {
        _uiState.update { current ->
            current.copy(
                codNotifEnabled = codUpdates ?: current.codNotifEnabled,
                chatNotifEnabled = chatAlerts ?: current.chatNotifEnabled,
                offerNotifEnabled = offerAlerts ?: current.offerNotifEnabled,
            )
        }
    }

    fun openAboutPreLuvSheet() {
        _uiState.update { it.copy(overlay = AdminOverlayState.AboutPreLuvSheet) }
    }

    fun openHelpCenterSheet() {
        _uiState.update { it.copy(overlay = AdminOverlayState.HelpCenterSheet) }
    }

    fun openSignOutConfirmDialog() {
        _uiState.update { it.copy(overlay = AdminOverlayState.SignOutConfirm) }
    }

    fun signOut(onSignedOut: () -> Unit = {}) {
        viewModelScope.launch {
            sessionProvider.signOut()
            _uiState.update {
                it.copy(
                    overlay = AdminOverlayState.None,
                    feedbackMessage = null,
                    errorMessage = null,
                )
            }
            onSignedOut()
        }
    }

    fun resolvePhotoUrl(objectPath: String): String? = repository.resolvePhotoUrl(objectPath)
}

class AdminViewModelFactory(
    private val repository: AdminRepository,
    private val sessionProvider: AuthSessionProvider,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            return AdminViewModel(
                repository = repository,
                sessionProvider = sessionProvider,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
