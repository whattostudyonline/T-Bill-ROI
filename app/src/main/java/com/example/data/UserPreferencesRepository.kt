package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tbill_prefs")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME_OVERRIDE = booleanPreferencesKey("dark_theme_override")
    }

    val darkThemeOverride: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME_OVERRIDE]
    }

    suspend fun setDarkThemeOverride(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME_OVERRIDE] = isDark
        }
    }
}
