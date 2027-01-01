package com.lexidaily.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lexidaily.app.LexiDailyApp
import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WidgetTheme
import com.lexidaily.app.worker.DailyWordScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    TODAY("Today"),
    HISTORY("History"),
    FAVORITES("Favorites")
}

data class LexiDailyUiState(
    val currentWord: DictionaryWord? = null,
    val history: List<DictionaryWord> = emptyList(),
    val favorites: List<DictionaryWord> = emptyList(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLookingUp: Boolean = false,
    val dailyRefreshEnabled: Boolean = true,
    val widgetTheme: WidgetTheme = WidgetTheme.PARCHMENT,
    val wordLevel: com.lexidaily.app.domain.model.WordLevel = com.lexidaily.app.domain.model.WordLevel.EXPRESSIVE,
    val speechAccent: com.lexidaily.app.domain.model.SpeechAccent = com.lexidaily.app.domain.model.SpeechAccent.US,
    val activeUtteranceId: String? = null,
    val lastUpdatedMillis: Long = 0L,
    val lastWidgetError: String? = null,
    val historyQuery: String = "",
    val favoritesQuery: String = "",
    val selectedTab: AppTab = AppTab.TODAY,
    val detailWord: DictionaryWord? = null,
    val showSettings: Boolean = false,
    val showLookupDialog: Boolean = false,
    val feedbackMessage: String? = null
) {
    val filteredHistory: List<DictionaryWord>
        get() = if (historyQuery.isBlank()) {
            history
        } else {
            val q = historyQuery.trim().lowercase()
            history.filter {
                it.word.lowercase().contains(q) ||
                    it.primaryDefinition.lowercase().contains(q) ||
                    it.partOfSpeech.lowercase().contains(q)
            }
        }

    val filteredFavorites: List<DictionaryWord>
        get() = if (favoritesQuery.isBlank()) {
            favorites
        } else {
            val q = favoritesQuery.trim().lowercase()
            favorites.filter {
                it.word.lowercase().contains(q) ||
                    it.primaryDefinition.lowercase().contains(q) ||
                    it.partOfSpeech.lowercase().contains(q)
            }
        }
}

private data class TransientState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLookingUp: Boolean = false,
    val historyQuery: String = "",
    val favoritesQuery: String = "",
    val selectedTab: AppTab = AppTab.TODAY,
    val detailWordId: Long? = null,
    val showSettings: Boolean = false,
    val showLookupDialog: Boolean = false,
    val feedbackMessage: String? = null
)

class LexiDailyViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as LexiDailyApp
    private val repository = app.container.wordRepository

    private val transientState = MutableStateFlow(TransientState())
    private val speaker = com.lexidaily.app.audio.PronunciationSpeaker(
        context = application,
        onUnavailable = { message ->
            transientState.update { it.copy(feedbackMessage = message) }
        }
    )

    val uiState: StateFlow<LexiDailyUiState> = combine(
        combine(
            repository.currentWord,
            repository.history,
            repository.favorites,
            repository.preferences
        ) { current, history, favorites, prefs ->
            listOf(current, history, favorites, prefs)
        },
        transientState,
        speaker.activeUtteranceId
    ) { repoValues, local, activeUtterance ->
        val current = repoValues[0] as DictionaryWord?
        @Suppress("UNCHECKED_CAST")
        val history = repoValues[1] as List<DictionaryWord>
        @Suppress("UNCHECKED_CAST")
        val favorites = repoValues[2] as List<DictionaryWord>
        val prefs = repoValues[3] as com.lexidaily.app.data.local.AppPreferences

        val resolvedDetail = local.detailWordId?.let { id ->
            history.firstOrNull { it.id == id } ?: current?.takeIf { it.id == id }
        }
        LexiDailyUiState(
            currentWord = current,
            history = history,
            favorites = favorites,
            isLoading = local.isLoading && current == null,
            isRefreshing = local.isRefreshing || prefs.isActivelyRefreshing(),
            isLookingUp = local.isLookingUp,
            dailyRefreshEnabled = prefs.dailyRefreshEnabled,
            widgetTheme = prefs.widgetTheme,
            wordLevel = prefs.wordLevel,
            speechAccent = prefs.speechAccent,
            activeUtteranceId = activeUtterance,
            lastUpdatedMillis = prefs.lastUpdatedMillis,
            lastWidgetError = prefs.lastWidgetError,
            historyQuery = local.historyQuery,
            favoritesQuery = local.favoritesQuery,
            selectedTab = local.selectedTab,
            detailWord = resolvedDetail,
            showSettings = local.showSettings,
            showLookupDialog = local.showLookupDialog,
            feedbackMessage = local.feedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LexiDailyUiState()
    )

    init {
        speaker.warmUp()
        viewModelScope.launch {
            runCatching { repository.ensureDailyWord() }
                .onFailure {
                    transientState.update {
                        it.copy(feedbackMessage = "Could not load today’s word right now.")
                    }
                }
            transientState.update { it.copy(isLoading = false) }
        }
    }

    fun selectTab(tab: AppTab) {
        transientState.update { it.copy(selectedTab = tab) }
    }

    fun refreshWord() {
        if (transientState.value.isRefreshing) return
        viewModelScope.launch {
            transientState.update { it.copy(isRefreshing = true) }
            runCatching { repository.fetchNewWord(isDailyRollover = false) }
                .onSuccess { word ->
                    val label = if (word.source.name == "OFFLINE_FALLBACK") {
                        "Loaded “${word.displayWord}” from offline bank"
                    } else {
                        null
                    }
                    transientState.update { it.copy(feedbackMessage = label) }
                }
                .onFailure {
                    transientState.update {
                        it.copy(feedbackMessage = "Unable to refresh word. Please try again.")
                    }
                }
            transientState.update { it.copy(isRefreshing = false) }
        }
    }

    fun lookupWord(query: String, closeDialogOnSuccess: Boolean = true) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            transientState.update { it.copy(isLookingUp = true) }
            repository.lookupWord(cleaned)
                .onSuccess { found ->
                    transientState.update {
                        it.copy(
                            isLookingUp = false,
                            showLookupDialog = if (closeDialogOnSuccess) false else it.showLookupDialog,
                            selectedTab = AppTab.TODAY,
                            detailWordId = null,
                            feedbackMessage = "Showing “${found.displayWord}”"
                        )
                    }
                }
                .onFailure { err ->
                    transientState.update {
                        it.copy(
                            isLookingUp = false,
                            feedbackMessage = err.message ?: "Word not found."
                        )
                    }
                }
        }
    }

    fun toggleFavorite(wordId: Long) {
        viewModelScope.launch {
            val isNowFavorite = repository.toggleFavorite(wordId)
            transientState.update {
                it.copy(
                    feedbackMessage = if (isNowFavorite) "Saved to Favorites" else "Removed from Favorites"
                )
            }
        }
    }

    fun deleteWord(wordId: Long) {
        viewModelScope.launch {
            repository.deleteWord(wordId)
            transientState.update {
                it.copy(
                    detailWordId = if (it.detailWordId == wordId) null else it.detailWordId,
                    feedbackMessage = "Removed from history"
                )
            }
        }
    }

    fun clearNonFavoriteHistory() {
        viewModelScope.launch {
            repository.clearHistoryExceptFavorites()
            transientState.update { it.copy(feedbackMessage = "Cleared non-favorite history") }
        }
    }

    fun openWordFromWidget(wordId: Long) {
        if (wordId <= 0L) return
        viewModelScope.launch {
            val word = repository.getWordById(wordId)
            if (word != null) {
                val current = repository.getCurrentWordSnapshot()
                if (current?.id == word.id) {
                    transientState.update { it.copy(selectedTab = AppTab.TODAY, detailWordId = null) }
                } else {
                    transientState.update { it.copy(detailWordId = word.id) }
                }
            }
        }
    }

    fun openWordDetail(word: DictionaryWord) {
        transientState.update { it.copy(detailWordId = word.id) }
    }

    fun closeWordDetail() {
        transientState.update { it.copy(detailWordId = null) }
    }

    fun setHistoryQuery(query: String) {
        transientState.update { it.copy(historyQuery = query) }
    }

    fun setFavoritesQuery(query: String) {
        transientState.update { it.copy(favoritesQuery = query) }
    }

    fun setShowSettings(show: Boolean) {
        transientState.update { it.copy(showSettings = show) }
    }

    fun setShowLookupDialog(show: Boolean) {
        transientState.update { it.copy(showLookupDialog = show) }
    }

    fun setDailyRefreshEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDailyRefreshEnabled(enabled)
            DailyWordScheduler.scheduleDailySync(app, enabled)
            transientState.update {
                it.copy(
                    feedbackMessage = if (enabled) {
                        "Daily word sync enabled"
                    } else {
                        "Daily background sync paused"
                    }
                )
            }
        }
    }

    fun setWidgetTheme(theme: WidgetTheme) {
        viewModelScope.launch {
            repository.setWidgetTheme(theme)
            transientState.update {
                it.copy(feedbackMessage = "Widget theme set to ${theme.displayName}")
            }
        }
    }

    fun consumeFeedback() {
        transientState.update { it.copy(feedbackMessage = null) }
    }

    fun setWordLevel(level: com.lexidaily.app.domain.model.WordLevel) {
        viewModelScope.launch {
            repository.setWordLevel(level)
            transientState.update {
                it.copy(feedbackMessage = "Word level: ${level.displayName}")
            }
            refreshWord()
        }
    }

    fun setSpeechAccent(accent: com.lexidaily.app.domain.model.SpeechAccent) {
        viewModelScope.launch {
            repository.setSpeechAccent(accent)
            transientState.update {
                it.copy(feedbackMessage = "Voice accent: ${accent.displayName}")
            }
            speaker.speakWord("LexiDaily", accent, slow = false)
        }
    }

    fun speakWord(word: String, slow: Boolean = false) {
        speaker.speakWord(word, uiState.value.speechAccent, slow = slow)
    }

    fun spellWord(word: String) {
        speaker.spellWord(word, uiState.value.speechAccent)
    }

    fun speakExample(sentence: String) {
        speaker.speakExample(sentence, uiState.value.speechAccent)
    }

    fun resetAndRefreshWidget() {
        viewModelScope.launch {
            app.container.wordPreferences.setLastWidgetError(null)
            repository.setWidgetRefreshing(false)
            refreshWord()
        }
    }

    override fun onCleared() {
        speaker.release()
        super.onCleared()
    }
}
