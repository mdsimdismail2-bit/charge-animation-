package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AccentTheme
import com.example.model.AlertLanguageMode
import com.example.model.ChargingEffect
import com.example.model.defaultBengaliMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.chargePulseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "charge_pulse_settings"
)

data class PersistedSettings(
    val targetPercent: Int = 80,
    val selectedEffect: ChargingEffect = ChargingEffect.LIQUID_WAVE,
    val accentTheme: AccentTheme = AccentTheme.CYBER_EMERALD,
    val languageMode: AlertLanguageMode = AlertLanguageMode.BENGALI,
    val alertMessage: String = defaultBengaliMessage(80),
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true
)

class ChargePreferencesRepository(private val context: Context) {

    private object Keys {
        val TARGET_PERCENT = intPreferencesKey("target_percent")
        val SELECTED_EFFECT = stringPreferencesKey("selected_effect")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val LANGUAGE_MODE = stringPreferencesKey("language_mode")
        val ALERT_MESSAGE = stringPreferencesKey("alert_message")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
    }

    val settingsFlow: Flow<PersistedSettings> = context.chargePulseDataStore.data.map { prefs ->
        val target = (prefs[Keys.TARGET_PERCENT] ?: 80).coerceIn(1, 100)
        val effect = prefs[Keys.SELECTED_EFFECT]?.let { name ->
            ChargingEffect.entries.find { it.name == name }
        } ?: ChargingEffect.LIQUID_WAVE
        val theme = prefs[Keys.ACCENT_THEME]?.let { name ->
            AccentTheme.entries.find { it.name == name }
        } ?: AccentTheme.CYBER_EMERALD
        val lang = prefs[Keys.LANGUAGE_MODE]?.let { name ->
            AlertLanguageMode.entries.find { it.name == name }
        } ?: AlertLanguageMode.BENGALI
        val message = prefs[Keys.ALERT_MESSAGE] ?: defaultBengaliMessage(target)
        val sound = prefs[Keys.SOUND_ENABLED] ?: true
        val voice = prefs[Keys.VOICE_ENABLED] ?: true

        PersistedSettings(
            targetPercent = target,
            selectedEffect = effect,
            accentTheme = theme,
            languageMode = lang,
            alertMessage = message,
            soundEnabled = sound,
            voiceEnabled = voice
        )
    }

    suspend fun updateTargetPercent(target: Int) {
        context.chargePulseDataStore.edit { prefs ->
            prefs[Keys.TARGET_PERCENT] = target.coerceIn(1, 100)
        }
    }

    suspend fun updateEffect(effect: ChargingEffect) {
        context.chargePulseDataStore.edit { prefs ->
            prefs[Keys.SELECTED_EFFECT] = effect.name
        }
    }

    suspend fun updateAccentTheme(theme: AccentTheme) {
        context.chargePulseDataStore.edit { prefs ->
            prefs[Keys.ACCENT_THEME] = theme.name
        }
    }

    suspend fun updateLanguageAndMessage(mode: AlertLanguageMode, message: String) {
        context.chargePulseDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_MODE] = mode.name
            prefs[Keys.ALERT_MESSAGE] = message
        }
    }

    suspend fun updateAlertMessage(message: String) {
        context.chargePulseDataStore.edit { prefs ->
            prefs[Keys.ALERT_MESSAGE] = message
        }
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        context.chargePulseDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun updateVoiceEnabled(enabled: Boolean) {
        context.chargePulseDataStore.edit { prefs ->
            prefs[Keys.VOICE_ENABLED] = enabled
        }
    }
}
