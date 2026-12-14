package com.example.liftquest.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

//==========================================
// DataStore
//==========================================
private val Context.settingsStore by preferencesDataStore(name = "settings")

//==========================================
// Settings repository
// darkMode is null until the user picks a value, then the system setting is used
//==========================================
class SettingsRepository(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_mode")

    val darkMode: Flow<Boolean?> = context.settingsStore.data.map { it[darkModeKey] }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsStore.edit { it[darkModeKey] = enabled }
    }
}
