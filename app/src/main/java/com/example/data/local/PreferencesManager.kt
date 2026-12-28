package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taallam_prefs")

data class UserPrefs(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.AR,
    val reciterId: String = "ar.alafasy",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val fontSizeScale: Float = 1.0f,
    val totalStars: Int = 0,
    val bestStreak: Int = 0,
    val wuduStepsDone: Set<Int> = emptySet(),
    val prayerStepsDone: Set<Int> = emptySet(),
    val lettersPracticed: Set<String> = emptySet(),
    val useNaturalVoice: Boolean = true,
    val teacherVoiceName: String = "hamed"
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val WUDU_DONE = stringSetPreferencesKey("wudu_done")
        val PRAYER_DONE = stringSetPreferencesKey("prayer_done")
        val LETTERS_PRACTICED = stringSetPreferencesKey("letters_practiced")
        val USE_NATURAL_VOICE = booleanPreferencesKey("use_natural_voice")
        val TEACHER_VOICE_NAME = stringPreferencesKey("teacher_voice_name")
    }

    val prefs: Flow<UserPrefs> = context.dataStore.data.map { p ->
        val theme = when (p[Keys.THEME_MODE]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.DARK.name -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
        UserPrefs(
            themeMode = theme,
            language = AppLanguage.fromCode(p[Keys.LANGUAGE] ?: AppLanguage.AR.code),
            reciterId = p[Keys.RECITER_ID] ?: "ar.alafasy",
            reminderEnabled = p[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = p[Keys.REMINDER_HOUR] ?: 18,
            reminderMinute = p[Keys.REMINDER_MINUTE] ?: 0,
            lastSurahNumber = p[Keys.LAST_SURAH] ?: 1,
            lastAyahNumber = p[Keys.LAST_AYAH] ?: 1,
            fontSizeScale = p[Keys.FONT_SCALE] ?: 1.0f,
            totalStars = p[Keys.TOTAL_STARS] ?: 0,
            bestStreak = p[Keys.BEST_STREAK] ?: 0,
            wuduStepsDone = p[Keys.WUDU_DONE]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
            prayerStepsDone = p[Keys.PRAYER_DONE]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
            lettersPracticed = p[Keys.LETTERS_PRACTICED] ?: emptySet(),
            useNaturalVoice = p[Keys.USE_NATURAL_VOICE] ?: true,
            teacherVoiceName = p[Keys.TEACHER_VOICE_NAME] ?: "hamed"
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setLastRead(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_SURAH] = surahNumber
            it[Keys.LAST_AYAH] = ayahNumber
        }
    }

    suspend fun setFontSizeScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.8f, 1.6f) }
    }

    suspend fun addStars(delta: Int, streak: Int = 0) {
        context.dataStore.edit {
            val current = it[Keys.TOTAL_STARS] ?: 0
            it[Keys.TOTAL_STARS] = current + delta
            val best = it[Keys.BEST_STREAK] ?: 0
            if (streak > best) it[Keys.BEST_STREAK] = streak
        }
    }

    suspend fun markWuduStep(stepIndex: Int) {
        context.dataStore.edit {
            val set = (it[Keys.WUDU_DONE] ?: emptySet()).toMutableSet()
            if (set.add(stepIndex.toString())) {
                it[Keys.TOTAL_STARS] = (it[Keys.TOTAL_STARS] ?: 0) + 1
            }
            it[Keys.WUDU_DONE] = set
        }
    }

    suspend fun resetWuduProgress() {
        context.dataStore.edit { it[Keys.WUDU_DONE] = emptySet() }
    }

    suspend fun markPrayerStep(stepIndex: Int) {
        context.dataStore.edit {
            val set = (it[Keys.PRAYER_DONE] ?: emptySet()).toMutableSet()
            if (set.add(stepIndex.toString())) {
                it[Keys.TOTAL_STARS] = (it[Keys.TOTAL_STARS] ?: 0) + 1
            }
            it[Keys.PRAYER_DONE] = set
        }
    }

    suspend fun resetPrayerProgress() {
        context.dataStore.edit { it[Keys.PRAYER_DONE] = emptySet() }
    }

    suspend fun markLetterPracticed(letter: String) {
        context.dataStore.edit {
            val set = (it[Keys.LETTERS_PRACTICED] ?: emptySet()).toMutableSet()
            if (set.add(letter)) {
                it[Keys.TOTAL_STARS] = (it[Keys.TOTAL_STARS] ?: 0) + 1
            }
            it[Keys.LETTERS_PRACTICED] = set
        }
    }

    suspend fun setUseNaturalVoice(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_NATURAL_VOICE] = enabled }
    }

    suspend fun setTeacherVoiceName(voiceName: String) {
        context.dataStore.edit { it[Keys.TEACHER_VOICE_NAME] = voiceName }
    }
}
