package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AmpLimitMode
import com.example.model.AppThemeStyle
import com.example.model.MemoryPreset
import com.example.model.ParameterConfig
import com.example.model.ShutdownOption

class VoltifyPreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadMacAddress(): String = prefs.getString(KEY_MAC_ADDRESS, "") ?: ""

    fun saveMacAddress(mac: String) {
        prefs.edit().putString(KEY_MAC_ADDRESS, mac.trim().uppercase()).apply()
    }

    fun isSoundFeedbackEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_FEEDBACK, true)

    fun saveSoundFeedbackEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_FEEDBACK, enabled).apply()
    }

    fun loadAppTheme(): AppThemeStyle =
        AppThemeStyle.fromKey(prefs.getString(KEY_APP_THEME, null))

    fun saveAppTheme(theme: AppThemeStyle) {
        prefs.edit().putString(KEY_APP_THEME, theme.name).apply()
    }

    fun isDisplayOn(): Boolean = prefs.getBoolean(KEY_DISPLAY_ON, true)

    fun saveDisplayOn(isOn: Boolean) {
        prefs.edit().putBoolean(KEY_DISPLAY_ON, isOn).apply()
    }

    fun isOutputOn(): Boolean = prefs.getBoolean(KEY_OUTPUT_ON, false)

    fun saveOutputOn(isOn: Boolean) {
        prefs.edit().putBoolean(KEY_OUTPUT_ON, isOn).apply()
    }

    fun isWattGraphEnabled(): Boolean = prefs.getBoolean(KEY_WATT_GRAPH, false)

    fun saveWattGraphEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WATT_GRAPH, enabled).apply()
    }

    fun loadParameterConfig(): ParameterConfig {
        return ParameterConfig(
            setVolt = prefs.getFloat(KEY_SET_VOLT, 12.0f).coerceIn(1.5f, 40.0f),
            setAmp = prefs.getFloat(KEY_SET_AMP, 2.0f),
            ampLimitMode = AmpLimitMode.fromKey(prefs.getString(KEY_AMP_LIMIT_MODE, null)),
            ampLimitValue = prefs.getFloat(KEY_AMP_LIMIT_VALUE, 5.0f),
            protectionVoltage = prefs.getFloat(KEY_PROTECTION_VOLT, 32.0f),
            shutdownOption = ShutdownOption.fromKey(prefs.getString(KEY_SHUTDOWN_OPTION, null)),
            shutdownValue = prefs.getInt(KEY_SHUTDOWN_VALUE, 60)
        )
    }

    fun saveParameterConfig(config: ParameterConfig) {
        prefs.edit()
            .putFloat(KEY_SET_VOLT, config.setVolt)
            .putFloat(KEY_SET_AMP, config.setAmp)
            .putString(KEY_AMP_LIMIT_MODE, config.ampLimitMode.name)
            .putFloat(KEY_AMP_LIMIT_VALUE, config.ampLimitValue)
            .putFloat(KEY_PROTECTION_VOLT, config.protectionVoltage)
            .putString(KEY_SHUTDOWN_OPTION, config.shutdownOption.name)
            .putInt(KEY_SHUTDOWN_VALUE, config.shutdownValue)
            .apply()
    }

    fun loadMemoryPresets(): List<MemoryPreset> {
        return defaultPresets.mapIndexed { idx, fallback ->
            MemoryPreset(
                index = idx,
                name = prefs.getString("${KEY_MEM_PREFIX}${idx}_name", fallback.name)
                    ?: fallback.name,
                iconKey = prefs.getString("${KEY_MEM_PREFIX}${idx}_icon", fallback.iconKey)
                    ?: fallback.iconKey,
                setVolt = prefs.getFloat("${KEY_MEM_PREFIX}${idx}_volt", fallback.setVolt),
                setAmp = prefs.getFloat("${KEY_MEM_PREFIX}${idx}_amp", fallback.setAmp)
            )
        }
    }

    fun saveMemoryPreset(preset: MemoryPreset) {
        val idx = preset.index
        prefs.edit()
            .putString("${KEY_MEM_PREFIX}${idx}_name", preset.name)
            .putString("${KEY_MEM_PREFIX}${idx}_icon", preset.iconKey)
            .putFloat("${KEY_MEM_PREFIX}${idx}_volt", preset.setVolt)
            .putFloat("${KEY_MEM_PREFIX}${idx}_amp", preset.setAmp)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "voltify_shared_prefs"
        private const val KEY_MAC_ADDRESS = "device_mac_address"
        private const val KEY_SOUND_FEEDBACK = "sound_feedback_enabled"
        private const val KEY_APP_THEME = "app_theme_style"
        private const val KEY_DISPLAY_ON = "display_on"
        private const val KEY_OUTPUT_ON = "output_on"
        private const val KEY_WATT_GRAPH = "watt_graph_enabled"
        private const val KEY_SET_VOLT = "param_set_volt"
        private const val KEY_SET_AMP = "param_set_amp"
        private const val KEY_AMP_LIMIT_MODE = "param_amp_limit_mode"
        private const val KEY_AMP_LIMIT_VALUE = "param_amp_limit_value"
        private const val KEY_PROTECTION_VOLT = "param_protection_volt"
        private const val KEY_SHUTDOWN_OPTION = "param_shutdown_option"
        private const val KEY_SHUTDOWN_VALUE = "param_shutdown_value"
        private const val KEY_MEM_PREFIX = "memory_btn_"

        val defaultPresets = listOf(
            MemoryPreset(0, "3.3V Logic", "memory", 3.30f, 1.00f),
            MemoryPreset(1, "5V USB", "usb", 5.00f, 2.00f),
            MemoryPreset(2, "Li-Ion 1S", "battery", 4.20f, 1.50f),
            MemoryPreset(3, "12V Rail", "bolt", 12.00f, 3.00f),
            MemoryPreset(4, "19V Bench", "power", 19.00f, 4.00f),
            MemoryPreset(5, "24V Motor", "speed", 24.00f, 5.00f)
        )
    }
}
