package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "my_alarm_settings")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_VOICE_GENDER = stringPreferencesKey("default_voice_gender")
        val DEFAULT_VOICE_STYLE = stringPreferencesKey("default_voice_style")
        val DEFAULT_VOICE_SPEED = floatPreferencesKey("default_voice_speed")
        val DEFAULT_VOICE_VOLUME = floatPreferencesKey("default_voice_volume")
        val GREETING_ENABLED = booleanPreferencesKey("greeting_enabled")
        val REPEAT_VOICE_ENABLED = booleanPreferencesKey("repeat_voice_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val PREFERRED_MALE_VOICE = stringPreferencesKey("preferred_male_voice")
        val PREFERRED_FEMALE_VOICE = stringPreferencesKey("preferred_female_voice")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            defaultVoiceGender = VoiceGender.fromName(prefs[Keys.DEFAULT_VOICE_GENDER]),
            defaultVoiceStyle = VoiceStyle.fromName(prefs[Keys.DEFAULT_VOICE_STYLE]),
            defaultVoiceSpeed = prefs[Keys.DEFAULT_VOICE_SPEED] ?: 0.92f,
            defaultVoiceVolume = prefs[Keys.DEFAULT_VOICE_VOLUME] ?: 1.0f,
            greetingEnabled = prefs[Keys.GREETING_ENABLED] ?: true,
            repeatVoiceEnabled = prefs[Keys.REPEAT_VOICE_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            preferredMaleVoiceName = prefs[Keys.PREFERRED_MALE_VOICE] ?: "",
            preferredFemaleVoiceName = prefs[Keys.PREFERRED_FEMALE_VOICE] ?: "",
        )
    }

    suspend fun getSettingsOnce(): AppSettings = settingsFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setDefaultVoiceGender(gender: VoiceGender) {
        context.dataStore.edit { it[Keys.DEFAULT_VOICE_GENDER] = gender.name }
    }

    suspend fun setDefaultVoiceStyle(style: VoiceStyle) {
        context.dataStore.edit { it[Keys.DEFAULT_VOICE_STYLE] = style.name }
    }

    suspend fun setDefaultVoiceSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.DEFAULT_VOICE_SPEED] = speed.coerceIn(0.6f, 1.5f) }
    }

    suspend fun setDefaultVoiceVolume(volume: Float) {
        context.dataStore.edit { it[Keys.DEFAULT_VOICE_VOLUME] = volume.coerceIn(0.2f, 1.0f) }
    }

    suspend fun setGreetingEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GREETING_ENABLED] = enabled }
    }

    suspend fun setRepeatVoiceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REPEAT_VOICE_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setPreferredMaleVoice(name: String) {
        context.dataStore.edit { it[Keys.PREFERRED_MALE_VOICE] = name }
    }

    suspend fun setPreferredFemaleVoice(name: String) {
        context.dataStore.edit { it[Keys.PREFERRED_FEMALE_VOICE] = name }
    }
}
