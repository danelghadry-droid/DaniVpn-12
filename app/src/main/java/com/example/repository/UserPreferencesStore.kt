package com.example.repository

import android.content.Context
import com.example.model.AppThemePreset

/**
 * Crash-proof SharedPreferences store for user customization settings
 * (Theme Customizer preset and Sound Effects preferences).
 */
object UserPreferencesStore {

    private const val PREFS_NAME = "danivpn_user_preferences"
    private const val KEY_THEME_PRESET = "theme_preset_name"
    private const val KEY_SOUND_ENABLED = "sound_effects_enabled"
    private const val KEY_SOUND_VOLUME = "sound_effects_volume"

    data class SavedUserPrefs(
        val themePreset: AppThemePreset = AppThemePreset.STEEL_CHROME,
        val soundEffectsEnabled: Boolean = true,
        val soundVolume: Float = 0.65f
    )

    fun load(context: Context?): SavedUserPrefs {
        val ctx = context ?: return SavedUserPrefs()
        return try {
            val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val presetName = prefs.getString(KEY_THEME_PRESET, AppThemePreset.STEEL_CHROME.name)
            val preset = AppThemePreset.entries.find { it.name == presetName }
                ?: AppThemePreset.STEEL_CHROME
            val soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true)
            val soundVolume = prefs.getFloat(KEY_SOUND_VOLUME, 0.65f).coerceIn(0.15f, 1.0f)
            SavedUserPrefs(
                themePreset = preset,
                soundEffectsEnabled = soundEnabled,
                soundVolume = soundVolume
            )
        } catch (_: Exception) {
            SavedUserPrefs()
        }
    }

    fun saveThemePreset(context: Context?, preset: AppThemePreset) {
        val ctx = context ?: return
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_THEME_PRESET, preset.name)
                .apply()
        } catch (_: Exception) {
        }
    }

    fun saveSoundSettings(context: Context?, enabled: Boolean, volume: Float) {
        val ctx = context ?: return
        try {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_SOUND_ENABLED, enabled)
                .putFloat(KEY_SOUND_VOLUME, volume.coerceIn(0.15f, 1.0f))
                .apply()
        } catch (_: Exception) {
        }
    }
}
