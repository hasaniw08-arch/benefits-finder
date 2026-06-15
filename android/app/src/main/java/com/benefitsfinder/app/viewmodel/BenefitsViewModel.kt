package com.benefitsfinder.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.benefitsfinder.app.data.BenefitsRepository
import com.benefitsfinder.app.data.PreferencesSyncRepository
import com.benefitsfinder.app.data.UserPreferences
import com.benefitsfinder.app.data.UserPreferencesState
import com.benefitsfinder.app.data.model.BenefitProgram
import com.benefitsfinder.app.data.model.BenefitsResponse
import com.benefitsfinder.app.data.model.FacilitySummary
import com.benefitsfinder.app.data.model.LocationResponse
import com.benefitsfinder.app.data.model.ServiceLink
import com.benefitsfinder.app.ui.BenefitCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BenefitsUiState(
    val zipCode: String = "",
    val category: BenefitCategory = BenefitCategory.BENEFITS,
    val veteran: Boolean = false,
    val disabled: Boolean = false,
    val lowIncome: Boolean = false,
    val unemployed: Boolean = false,
    val favoriteProgramIds: List<String> = emptyList(),
    val location: LocationResponse? = null,
    val programs: List<BenefitProgram> = emptyList(),
    val serviceLinks: List<ServiceLink> = emptyList(),
    val facilities: List<FacilitySummary> = emptyList(),
    val locationWarning: String? = null,
    val expandedProgramId: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val zipError: String? = null,
    val disclaimer: String = "",
)

@HiltViewModel
class BenefitsViewModel @Inject constructor(
    private val repository: BenefitsRepository,
    private val userPreferences: UserPreferences,
    private val preferencesSync: PreferencesSyncRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BenefitsUiState())
    val uiState: StateFlow<BenefitsUiState> = _uiState.asStateFlow()

    val savedPreferences: StateFlow<UserPreferencesState> = userPreferences.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferencesState(),
    )

    init {
        viewModelScope.launch {
            preferencesSync.pullRemotePreferences()?.let { remote ->
                userPreferences.save(remote)
            }
            userPreferences.preferences.collect { prefs ->
                _uiState.update {
                    it.copy(
                        zipCode = prefs.zipCode,
                        category = prefs.category,
                        veteran = prefs.veteran,
                        disabled = prefs.disabled,
                        lowIncome = prefs.lowIncome,
                        unemployed = prefs.unemployed,
                        favoriteProgramIds = prefs.favoriteProgramIds,
                    )
                }
                if (prefs.zipCode.length == 5) {
                    loadBenefits(prefs.zipCode)
                }
            }
        }
    }

    fun onZipChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(5)
        _uiState.update {
            it.copy(
                zipCode = digitsOnly,
                zipError = null,
                errorMessage = null,
            )
        }
    }

    fun onCategorySelected(category: BenefitCategory) {
        _uiState.update { it.copy(category = category) }
        persistAndReload()
    }

    fun onToggleVeteran(enabled: Boolean) {
        _uiState.update { it.copy(veteran = enabled) }
        persistAndReload()
    }

    fun onToggleDisabled(enabled: Boolean) {
        _uiState.update { it.copy(disabled = enabled) }
        persistAndReload()
    }

    fun onToggleLowIncome(enabled: Boolean) {
        _uiState.update { it.copy(lowIncome = enabled) }
        persistAndReload()
    }

    fun onToggleUnemployed(enabled: Boolean) {
        _uiState.update { it.copy(unemployed = enabled) }
        persistAndReload()
    }

    fun onSearchClicked() {
        val zip = _uiState.value.zipCode
        if (zip.length != 5) {
            _uiState.update { it.copy(zipError = "Enter a valid 5-digit ZIP code.") }
            return
        }
        persistAndReload(force = true)
    }

    fun onProgramClicked(programId: String) {
        _uiState.update {
            val expanded = if (it.expandedProgramId == programId) null else programId
            it.copy(expandedProgramId = expanded)
        }
    }

    fun onTagFilterToggled(tag: String) {
        _uiState.update {
            when (tag) {
                "veteran" -> it.copy(veteran = !it.veteran)
                "disabled" -> it.copy(disabled = !it.disabled)
                "low_income" -> it.copy(lowIncome = !it.lowIncome)
                "unemployed" -> it.copy(unemployed = !it.unemployed)
                else -> it
            }
        }
        persistAndReload()
    }

    private fun persistAndReload(force: Boolean = false) {
        val state = _uiState.value
        if (state.zipCode.length != 5 && !force) return
        viewModelScope.launch {
            val prefs = UserPreferencesState(
                zipCode = state.zipCode,
                category = state.category,
                veteran = state.veteran,
                disabled = state.disabled,
                lowIncome = state.lowIncome,
                unemployed = state.unemployed,
                favoriteProgramIds = state.favoriteProgramIds,
            )
            userPreferences.save(prefs)
            preferencesSync.pushPreferences(prefs)
            if (state.zipCode.length == 5) {
                loadBenefits(state.zipCode)
            }
        }
    }

    private fun loadBenefits(zip: String) {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response: BenefitsResponse = repository.fetchBenefits(
                    zip = zip,
                    category = state.category.apiValue,
                    veteran = state.veteran,
                    disabled = state.disabled,
                    lowIncome = state.lowIncome,
                    unemployed = state.unemployed,
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        location = response.location,
                        programs = response.programs,
                        serviceLinks = response.service_links,
                        facilities = response.facilities,
                        locationWarning = response.location_warning,
                        disclaimer = response.disclaimer,
                        expandedProgramId = null,
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Unable to load benefits. Check your connection and try again.",
                    )
                }
            }
        }
    }
}
