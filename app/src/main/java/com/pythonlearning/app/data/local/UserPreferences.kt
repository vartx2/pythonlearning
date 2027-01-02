package com.pythonlearning.app.data.local
import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "user_settings")
data class UserSettings(
    val selectedSpecializationId: String? = null, val accentThemeId: String = "monochrome",
    val fontScalePercent: Int = 100, val remindersEnabled: Boolean = false
)
class UserPreferences(private val context: Context) {
    private object Keys {
        val specialization = stringPreferencesKey("selected_specialization_id")
        val theme = stringPreferencesKey("accent_theme_id")
        val fontScale = intPreferencesKey("font_scale_percent")
        val reminders = booleanPreferencesKey("reminders_enabled")
    }
    val settings: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(prefs[Keys.specialization], prefs[Keys.theme] ?: "monochrome", prefs[Keys.fontScale] ?: 100, prefs[Keys.reminders] ?: false)
    }
    suspend fun selectSpecialization(id: String) { context.settingsDataStore.edit { it[Keys.specialization] = id } }
    suspend fun updateTheme(id: String) { context.settingsDataStore.edit { it[Keys.theme] = id } }
    suspend fun updateFontScale(percent: Int) { context.settingsDataStore.edit { it[Keys.fontScale] = percent.coerceIn(85, 150) } }
    suspend fun setRemindersEnabled(enabled: Boolean) { context.settingsDataStore.edit { it[Keys.reminders] = enabled } }
}
