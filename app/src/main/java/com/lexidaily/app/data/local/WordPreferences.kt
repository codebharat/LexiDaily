package com.lexidaily.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lexidaily.app.domain.model.SpeechAccent
import com.lexidaily.app.domain.model.WidgetTheme
import com.lexidaily.app.domain.model.WordLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.lexiDailyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lexidaily_prefs"
)

data class AppPreferences(
    val currentWordId: Long = 0L,
    val lastDailyDate: String = "",
    val lastUpdatedMillis: Long = 0L,
    val dailyRefreshEnabled: Boolean = true,
    val widgetTheme: WidgetTheme = WidgetTheme.PARCHMENT,
    val wordLevel: WordLevel = WordLevel.EXPRESSIVE,
    val speechAccent: SpeechAccent = SpeechAccent.US,
    val isWidgetRefreshing: Boolean = false,
    val refreshStartedAtMillis: Long = 0L,
    val lastWidgetError: String? = null
) {
    fun isActivelyRefreshing(nowMillis: Long = System.currentTimeMillis()): Boolean =
        isWidgetRefreshing && (refreshStartedAtMillis == 0L || nowMillis - refreshStartedAtMillis < REFRESH_TIMEOUT_MS)

    companion object {
        const val REFRESH_TIMEOUT_MS = 22_000L
    }
}

interface WordPreferences {
    val preferencesFlow: Flow<AppPreferences>
    suspend fun getSnapshot(): AppPreferences
    suspend fun setCurrentWord(wordId: Long, dailyDate: String?, updatedAtMillis: Long)
    suspend fun setWidgetRefreshing(refreshing: Boolean)
    suspend fun setLastWidgetError(error: String?)
    suspend fun setDailyRefreshEnabled(enabled: Boolean)
    suspend fun setWidgetTheme(theme: WidgetTheme)
    suspend fun setWordLevel(level: WordLevel)
    suspend fun setSpeechAccent(accent: SpeechAccent)
}

class DataStoreWordPreferences(private val context: Context) : WordPreferences {

    private object Keys {
        val CURRENT_WORD_ID = longPreferencesKey("current_word_id")
        val LAST_DAILY_DATE = stringPreferencesKey("last_daily_date")
        val LAST_UPDATED_MILLIS = longPreferencesKey("last_updated_millis")
        val DAILY_REFRESH_ENABLED = booleanPreferencesKey("daily_refresh_enabled")
        val WIDGET_THEME = stringPreferencesKey("widget_theme")
        val WORD_LEVEL = stringPreferencesKey("word_level")
        val SPEECH_ACCENT = stringPreferencesKey("speech_accent")
        val IS_WIDGET_REFRESHING = booleanPreferencesKey("is_widget_refreshing")
        val REFRESH_STARTED_AT = longPreferencesKey("refresh_started_at_millis")
        val LAST_WIDGET_ERROR = stringPreferencesKey("last_widget_error")
    }

    override val preferencesFlow: Flow<AppPreferences> = context.lexiDailyDataStore.data.map { prefs ->
        AppPreferences(
            currentWordId = prefs[Keys.CURRENT_WORD_ID] ?: 0L,
            lastDailyDate = prefs[Keys.LAST_DAILY_DATE] ?: "",
            lastUpdatedMillis = prefs[Keys.LAST_UPDATED_MILLIS] ?: 0L,
            dailyRefreshEnabled = prefs[Keys.DAILY_REFRESH_ENABLED] ?: true,
            widgetTheme = WidgetTheme.fromKey(prefs[Keys.WIDGET_THEME]),
            wordLevel = WordLevel.fromKey(prefs[Keys.WORD_LEVEL]),
            speechAccent = SpeechAccent.fromKey(prefs[Keys.SPEECH_ACCENT]),
            isWidgetRefreshing = prefs[Keys.IS_WIDGET_REFRESHING] ?: false,
            refreshStartedAtMillis = prefs[Keys.REFRESH_STARTED_AT] ?: 0L,
            lastWidgetError = prefs[Keys.LAST_WIDGET_ERROR]?.takeIf { it.isNotBlank() }
        )
    }

    override suspend fun getSnapshot(): AppPreferences = preferencesFlow.first()

    override suspend fun setCurrentWord(
        wordId: Long,
        dailyDate: String?,
        updatedAtMillis: Long
    ) {
        context.lexiDailyDataStore.edit { prefs ->
            prefs[Keys.CURRENT_WORD_ID] = wordId
            prefs[Keys.LAST_UPDATED_MILLIS] = updatedAtMillis
            if (dailyDate != null) {
                prefs[Keys.LAST_DAILY_DATE] = dailyDate
            }
            prefs[Keys.IS_WIDGET_REFRESHING] = false
            prefs[Keys.REFRESH_STARTED_AT] = 0L
            prefs.remove(Keys.LAST_WIDGET_ERROR)
        }
    }

    override suspend fun setWidgetRefreshing(refreshing: Boolean) {
        context.lexiDailyDataStore.edit { prefs ->
            prefs[Keys.IS_WIDGET_REFRESHING] = refreshing
            prefs[Keys.REFRESH_STARTED_AT] = if (refreshing) System.currentTimeMillis() else 0L
        }
    }

    override suspend fun setLastWidgetError(error: String?) {
        context.lexiDailyDataStore.edit { prefs ->
            if (error.isNullOrBlank()) {
                prefs.remove(Keys.LAST_WIDGET_ERROR)
            } else {
                prefs[Keys.LAST_WIDGET_ERROR] = error.take(240)
            }
        }
    }

    override suspend fun setDailyRefreshEnabled(enabled: Boolean) {
        context.lexiDailyDataStore.edit { prefs ->
            prefs[Keys.DAILY_REFRESH_ENABLED] = enabled
        }
    }

    override suspend fun setWidgetTheme(theme: WidgetTheme) {
        context.lexiDailyDataStore.edit { prefs ->
            prefs[Keys.WIDGET_THEME] = theme.key
        }
    }

    override suspend fun setWordLevel(level: WordLevel) {
        context.lexiDailyDataStore.edit { prefs ->
            prefs[Keys.WORD_LEVEL] = level.key
        }
    }

    override suspend fun setSpeechAccent(accent: SpeechAccent) {
        context.lexiDailyDataStore.edit { prefs ->
            prefs[Keys.SPEECH_ACCENT] = accent.key
        }
    }
}
