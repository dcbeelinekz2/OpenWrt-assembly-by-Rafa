package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppThemeMode
import com.example.data.remote.OpenWrtNetwork
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "wrtforge_prefs")

data class UserSettings(
    val asuBaseUrl: String = OpenWrtNetwork.DEFAULT_ASU_URL,
    val downloadsBaseUrl: String = OpenWrtNetwork.DEFAULT_DOWNLOADS_URL,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val ASU_BASE_URL = stringPreferencesKey("asu_base_url")
        val DOWNLOADS_BASE_URL = stringPreferencesKey("downloads_base_url")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settings: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            asuBaseUrl = prefs[Keys.ASU_BASE_URL]?.takeIf { it.isNotBlank() }
                ?: OpenWrtNetwork.DEFAULT_ASU_URL,
            downloadsBaseUrl = prefs[Keys.DOWNLOADS_BASE_URL]?.takeIf { it.isNotBlank() }
                ?: OpenWrtNetwork.DEFAULT_DOWNLOADS_URL,
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
        )
    }

    suspend fun updateServerUrls(asuUrl: String, downloadsUrl: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ASU_BASE_URL] = asuUrl.trim().trimEnd('/')
            prefs[Keys.DOWNLOADS_BASE_URL] = downloadsUrl.trim().trimEnd('/')
        }
    }

    suspend fun resetServerUrls() {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ASU_BASE_URL] = OpenWrtNetwork.DEFAULT_ASU_URL
            prefs[Keys.DOWNLOADS_BASE_URL] = OpenWrtNetwork.DEFAULT_DOWNLOADS_URL
        }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.id
        }
    }
}
