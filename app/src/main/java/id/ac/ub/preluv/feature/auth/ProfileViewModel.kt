package id.ac.ub.preluv.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.session.AppPreferences
import id.ac.ub.preluv.core.session.AuthSessionProvider
import id.ac.ub.preluv.core.session.UserPreferredMode
import id.ac.ub.preluv.navigation.PreLuvRoutes
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DistrictUiItem(
    val option: DistrictOption,
    val areaSummary: String,
)

data class ProfileDistrictUiState(
    val displayName: String? = null,
    val savedDistrictFromProfile: DistrictOption? = null,
    val districts: List<DistrictUiItem> = ProfileViewModel.DEFAULT_MALANG_DISTRICTS,
    val selectedDistrict: DistrictOption = DistrictOption.LOWOKWARU,
    val selectedMode: UserPreferredMode = UserPreferredMode.BOTH,
    val isDetectingLocation: Boolean = false,
    val locationStatusMessage: String? = null,
    val locationStatusIsWarning: Boolean = false,
    val locationDetectedDistrict: DistrictOption? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val lastSavedDistrictCode: String? = null,
)

/**
 * Manages post-login Account Setup: Buyer/Seller preference, Malang COD district selection,
 * GPS auto-detection, and keeping or updating a returning account's saved area.
 */
class ProfileViewModel(
    private val repository: AuthRepository,
    private val sessionProvider: AuthSessionProvider,
) : ViewModel() {

    private val currentSession = sessionProvider.sessionState.value
    private val savedDistrict = DistrictOption.fromCode(currentSession.homeDistrictCode)
    private val initialMode = currentSession.preferredMode
        ?.let { UserPreferredMode.fromCode(it) }
        ?: UserPreferredMode.BOTH

    private val _uiState = MutableStateFlow(
        ProfileDistrictUiState(
            displayName = currentSession.displayName,
            savedDistrictFromProfile = savedDistrict,
            selectedDistrict = savedDistrict ?: DistrictOption.LOWOKWARU,
            selectedMode = initialMode,
            lastSavedDistrictCode = currentSession.homeDistrictCode,
        ),
    )
    val uiState: StateFlow<ProfileDistrictUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AuthNavigationEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<AuthNavigationEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            sessionProvider.sessionState.collect { session ->
                val profileDistrict = DistrictOption.fromCode(session.homeDistrictCode)
                _uiState.update { state ->
                    state.copy(
                        displayName = session.displayName,
                        savedDistrictFromProfile = profileDistrict,
                        lastSavedDistrictCode = session.homeDistrictCode,
                    )
                }
            }
        }
    }

    fun selectPreferredMode(mode: UserPreferredMode) {
        _uiState.update {
            it.copy(selectedMode = mode, errorMessage = null)
        }
    }

    fun selectDistrict(district: DistrictOption) {
        _uiState.update {
            it.copy(
                selectedDistrict = district,
                errorMessage = null,
            )
        }
    }

    fun onLocationDetectionStarted() {
        _uiState.update {
            it.copy(
                isDetectingLocation = true,
                locationStatusMessage = null,
                locationStatusIsWarning = false,
                errorMessage = null,
            )
        }
    }

    fun onLocationDetectionCompleted(
        result: Result<MalangDistrictDetectionResult>,
        isEnglish: Boolean = false,
    ) {
        result.fold(
            onSuccess = { detected ->
                val message = when {
                    detected.outsideMalangArea -> if (isEnglish) {
                        "Your GPS is outside Kota Malang. Highlighted ${detected.district.label}, or pick your preferred area below."
                    } else {
                        "Lokasi GPS di luar Kota Malang. Area terdekat disetel ke ${detected.district.label}, atau pilih manual di bawah."
                    }
                    else -> if (isEnglish) {
                        "Detected area: ${detected.district.label}"
                    } else {
                        "Lokasi terdeteksi: ${detected.district.label}"
                    }
                }
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        selectedDistrict = detected.district,
                        locationDetectedDistrict = detected.district,
                        locationStatusMessage = message,
                        locationStatusIsWarning = detected.outsideMalangArea,
                    )
                }
            },
            onFailure = { err ->
                val fallbackMsg = if (isEnglish) {
                    "Could not detect your location right now. Pick your Malang area manually below."
                } else {
                    err.message ?: "Lokasi belum terdeteksi. Pilih area Malang secara manual di bawah."
                }
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        locationStatusMessage = fallbackMsg,
                        locationStatusIsWarning = true,
                    )
                }
            },
        )
    }

    fun onLocationPermissionDenied(isEnglish: Boolean = false) {
        _uiState.update {
            it.copy(
                isDetectingLocation = false,
                locationStatusMessage = if (isEnglish) {
                    "Location permission was not granted. You can pick your Malang area manually."
                } else {
                    "Izin lokasi tidak diaktifkan. Kamu tetap bisa pilih area Malang di bawah."
                },
                locationStatusIsWarning = true,
            )
        }
    }

    fun keepSavedDistrictAndContinue(appPreferences: AppPreferences? = null) {
        val saved = _uiState.value.savedDistrictFromProfile
        if (saved != null) {
            _uiState.update { it.copy(selectedDistrict = saved) }
        }
        saveDistrictAndStart(appPreferences)
    }

    fun saveDistrictAndStart(appPreferences: AppPreferences? = null) {
        val chosen = _uiState.value.selectedDistrict
        val chosenMode = _uiState.value.selectedMode
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = repository.updateHomeDistrict(chosen)
            result.fold(
                onSuccess = {
                    repository.updatePreferredMode(chosenMode)
                    appPreferences?.setPreferredMode(chosenMode)
                    sessionProvider.sessionState.value.userId?.let { userId ->
                        appPreferences?.markSetupCompleted(userId)
                    }
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            savedDistrictFromProfile = chosen,
                            lastSavedDistrictCode = chosen.code,
                        )
                    }
                    val defaultDestination = if (chosenMode == UserPreferredMode.SELLER) {
                        PreLuvRoutes.SELLER_HOME
                    } else {
                        PreLuvRoutes.BUYER_HOME
                    }
                    val pending = sessionProvider.sessionState.value.pendingAction
                    if (pending?.listingId != null) {
                        val preview = repository.verifyPendingListingAvailability(pending.listingId).getOrNull()
                        if (preview != null && preview.isAvailable) {
                            val consumed = sessionProvider.consumePendingAction()
                            _events.emit(
                                AuthNavigationEvent.NavigateTo(
                                    route = consumed?.targetRoute ?: defaultDestination,
                                    popUpToRoute = PreLuvRoutes.ONBOARDING,
                                    inclusive = true,
                                ),
                            )
                        } else {
                            _events.emit(AuthNavigationEvent.NavigateTo(PreLuvRoutes.AUTH_RECOVERY))
                        }
                    } else {
                        val consumed = sessionProvider.consumePendingAction()
                        _events.emit(
                            AuthNavigationEvent.NavigateTo(
                                route = consumed?.targetRoute ?: defaultDestination,
                                popUpToRoute = PreLuvRoutes.ONBOARDING,
                                inclusive = true,
                            ),
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = err.message ?: "Gagal menyimpan area Malang.",
                        )
                    }
                },
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    companion object {
        val DEFAULT_MALANG_DISTRICTS: List<DistrictUiItem> = listOf(
            DistrictUiItem(
                option = DistrictOption.LOWOKWARU,
                areaSummary = "UB, Polinema, Jl. Soekarno-Hatta",
            ),
            DistrictUiItem(
                option = DistrictOption.KLOJEN,
                areaSummary = "UM, Alun-Alun, Stasiun Kota",
            ),
            DistrictUiItem(
                option = DistrictOption.SUKUN,
                areaSummary = "Dieng, Bandungrejosari, Janti",
            ),
            DistrictUiItem(
                option = DistrictOption.BLIMBING,
                areaSummary = "Suhat Timur, Arjosari, Borobudur",
            ),
            DistrictUiItem(
                option = DistrictOption.KEDUNGKANDANG,
                areaSummary = "Sawojajar, Madyopuro, Buring",
            ),
        )

        fun factory(
            repository: AuthRepository,
            sessionProvider: AuthSessionProvider,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel(repository, sessionProvider) as T
            }
        }
    }
}
