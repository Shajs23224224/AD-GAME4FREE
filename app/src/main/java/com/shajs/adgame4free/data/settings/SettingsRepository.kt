package com.shajs.adgame4free.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shajs.adgame4free.core.model.AssistantMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "assistant_settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val MODE = stringPreferencesKey("preferred_mode")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val DIAGNOSTICS = booleanPreferencesKey("diagnostics_enabled")
    }

    val settings: Flow<AssistantSettings> = context.settingsDataStore.data.map { prefs ->
        AssistantSettings(
            preferredMode = runCatching {
                AssistantMode.valueOf(prefs[Keys.MODE] ?: AssistantMode.SUPERVISED.name)
            }.getOrDefault(AssistantMode.SUPERVISED),
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            diagnosticsEnabled = prefs[Keys.DIAGNOSTICS] ?: true
        )
    }

    suspend fun update(settings: AssistantSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MODE] = settings.preferredMode.name
            prefs[Keys.HAPTICS] = settings.hapticsEnabled
            prefs[Keys.DIAGNOSTICS] = settings.diagnosticsEnabled
        }
    }
}
