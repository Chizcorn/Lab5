package com.example.lab5.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.flightSearchDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flight_search_preferences"
)

class SearchPreferencesDataSource(context: Context) {
    private val dataStore = context.flightSearchDataStore

    val lastSearchCode: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[LAST_SEARCH_CODE].orEmpty()
        }

    suspend fun saveLastSearchCode(iataCode: String) {
        dataStore.edit { preferences ->
            val normalizedCode = iataCode.trim().uppercase()
            if (normalizedCode.isBlank()) {
                preferences.remove(LAST_SEARCH_CODE)
            } else {
                preferences[LAST_SEARCH_CODE] = normalizedCode
            }
        }
    }

    private companion object {
        val LAST_SEARCH_CODE = stringPreferencesKey("last_search_code")
    }
}
