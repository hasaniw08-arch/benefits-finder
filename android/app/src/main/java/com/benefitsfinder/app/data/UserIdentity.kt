package com.benefitsfinder.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.identityStore: DataStore<Preferences> by preferencesDataStore(name = "user_identity")

@Singleton
class UserIdentity @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
    }

    val userId: Flow<String?> = context.identityStore.data.map { prefs ->
        prefs[Keys.USER_ID]
    }

    suspend fun ensureUserId(): String {
        val existing = userId.first()
        if (!existing.isNullOrBlank()) {
            return existing
        }
        val localId = UUID.randomUUID().toString()
        persistUserId(localId)
        return localId
    }

    private suspend fun persistUserId(userId: String) {
        context.identityStore.edit { prefs ->
            prefs[Keys.USER_ID] = userId
        }
    }
}
