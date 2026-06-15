package com.benefitsfinder.app.data

import com.benefitsfinder.app.data.model.RemoteUserPreferences
import com.benefitsfinder.app.ui.BenefitCategory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesSyncRepository @Inject constructor(
    private val userSyncApi: UserSyncApi,
    private val userIdentity: UserIdentity,
) {
    suspend fun pullRemotePreferences(): UserPreferencesState? {
        return try {
            userIdentity.ensureUserId()
            val remote = userSyncApi.getPreferences()
            remote.toLocalState()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun pushPreferences(state: UserPreferencesState) {
        try {
            userIdentity.ensureUserId()
            userSyncApi.savePreferences(state.toRemote())
        } catch (_: Exception) {
            // Offline or server unavailable; local DataStore remains source of truth.
        }
    }
}

private fun UserPreferencesState.toRemote(): RemoteUserPreferences =
    RemoteUserPreferences(
        zipCode = zipCode,
        category = category.apiValue,
        veteran = veteran,
        disabled = disabled,
        lowIncome = lowIncome,
        unemployed = unemployed,
        favoriteProgramIds = favoriteProgramIds,
    )

private fun RemoteUserPreferences.toLocalState(): UserPreferencesState =
    UserPreferencesState(
        zipCode = zipCode,
        category = BenefitCategory.fromApiValue(category),
        veteran = veteran,
        disabled = disabled,
        lowIncome = lowIncome,
        unemployed = unemployed,
        favoriteProgramIds = favoriteProgramIds,
    )
