package com.foundtrail.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "search_prefs")

class SearchPreferences(private val context: Context) {

    companion object {
        private val LAST_AIRPORT_CODE = stringPreferencesKey("last_airport_code")
    }

    val lastAirportCode: Flow<String?> = context.dataStore.data
        .map { prefs -> prefs[LAST_AIRPORT_CODE] }

    suspend fun saveLastAirportCode(code: String) {
        context.dataStore.edit { prefs -> prefs[LAST_AIRPORT_CODE] = code }
    }

    suspend fun clear() {
        context.dataStore.edit { it.remove(LAST_AIRPORT_CODE) }
    }
}