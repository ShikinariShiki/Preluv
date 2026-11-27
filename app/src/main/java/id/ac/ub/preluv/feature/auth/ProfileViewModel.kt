package id.ac.ub.preluv.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import id.ac.ub.preluv.core.model.DistrictOption
import id.ac.ub.preluv.core.session.AuthSessionProvider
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
    val districts: List<DistrictUiItem> = ProfileViewModel.DEFAULT_MALANG_DISTRICTS,
    val selectedDistrict: DistrictOption = DistrictOption.LOWOKWARU,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val lastSavedDistrictCode: String? = null,
)

/**
 * Manages AUTH-3 Malang home district preference and profile-level session state.
 */
class ProfileViewModel(
    private val repository: AuthRepository,
    private val sessionProvider: AuthSessionProvider,
) : ViewModel() {

    private val initialDistrict = DistrictOption.fromCode(
        sessionProvider.sessionState.value.homeDistrictCode,
    ) ?: DistrictOption.LOWOKWARU

    private val _uiState = MutableStateFlow(
        ProfileDistrictUiState(
            selectedDistrict = initialDistrict,
            lastSavedDistrictCode = sessionProvider.sessionState.value.homeDistrictCode,
        ),
    )
    val uiState: StateFlow<ProfileDistrictUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AuthNavigationEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<AuthNavigationEvent> = _events.asSharedFlow()

    fun selectDistrict(district: DistrictOption) {
        _uiState.update {
            it.copy(selectedDistrict = district, errorMessage = null)
        }
    }

    fun saveDistrictAndStart() {
        val chosen = _uiState.value.selectedDistrict
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = repository.updateHomeDistrict(chosen)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            lastSavedDistrictCode = chosen.code,
                        )
                    }
                    val pending = sessionProvider.sessionState.value.pendingAction
                    if (pending?.listingId != null) {
                        val preview = repository.verifyPendingListingAvailability(pending.listingId).getOrNull()
                        if (preview != null && preview.isAvailable) {
                            val consumed = sessionProvider.consumePendingAction()
                            _events.emit(
                                AuthNavigationEvent.NavigateTo(
                                    route = consumed?.targetRoute ?: PreLuvRoutes.BUYER_HOME,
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
                                route = consumed?.targetRoute ?: PreLuvRoutes.BUYER_HOME,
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
                areaSummary = "Area UB, Polinema, Jl. Soekarno-Hatta",
            ),
            DistrictUiItem(
                option = DistrictOption.KLOJEN,
                areaSummary = "Area UM, Alun-Alun, Stasiun Kota",
            ),
            DistrictUiItem(
                option = DistrictOption.SUKUN,
                areaSummary = "Area Dieng, Bandungrejosari, Janti",
            ),
            DistrictUiItem(
                option = DistrictOption.BLIMBING,
                areaSummary = "Area Suhat Timur, Arjosari, Borobudur",
            ),
            DistrictUiItem(
                option = DistrictOption.KEDUNGKANDANG,
                areaSummary = "Area Sawojajar, Madyopuro, Buring",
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
