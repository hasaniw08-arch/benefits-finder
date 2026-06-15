package com.benefitsfinder.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.benefitsfinder.app.ui.BenefitCategory
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

data class UserPreferencesState(
    val zipCode: String = "",
    val category: BenefitCategory = BenefitCategory.BENEFITS,
    val veteran: Boolean = false,
    val disabled: Boolean = false,
    val lowIncome: Boolean = false,
    val unemployed: Boolean = false,
    val favoriteProgramIds: List<String> = emptyList(),
)

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val ZIP = stringPreferencesKey("zip_code")
        val CATEGORY = stringPreferencesKey("category")
        val VETERAN = booleanPreferencesKey("veteran")
        val DISABLED = booleanPreferencesKey("disabled")
        val LOW_INCOME = booleanPreferencesKey("low_income")
        val UNEMPLOYED = booleanPreferencesKey("unemployed")
        val FAVORITES = stringSetPreferencesKey("favorite_program_ids")
    }

    val preferences: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        UserPreferencesState(
            zipCode = prefs[Keys.ZIP].orEmpty(),
            category = BenefitCategory.fromApiValue(prefs[Keys.CATEGORY] ?: BenefitCategory.BENEFITS.apiValue),
            veteran = prefs[Keys.VETERAN] ?: false,
            disabled = prefs[Keys.DISABLED] ?: false,
            lowIncome = prefs[Keys.LOW_INCOME] ?: false,
            unemployed = prefs[Keys.UNEMPLOYED] ?: false,
            favoriteProgramIds = prefs[Keys.FAVORITES]?.toList().orEmpty(),
        )
    }

    suspend fun save(state: UserPreferencesState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ZIP] = state.zipCode
            prefs[Keys.CATEGORY] = state.category.apiValue
            prefs[Keys.VETERAN] = state.veteran
            prefs[Keys.DISABLED] = state.disabled
            prefs[Keys.LOW_INCOME] = state.lowIncome
            prefs[Keys.UNEMPLOYED] = state.unemployed
            prefs[Keys.FAVORITES] = state.favoriteProgramIds.toSet()
        }
    }
}
