package com.lexidaily.app.data.repository

import com.lexidaily.app.data.local.AppPreferences
import com.lexidaily.app.data.local.OfflineWordBank
import com.lexidaily.app.data.local.WordDao
import com.lexidaily.app.data.local.WordEntityMapper
import com.lexidaily.app.data.local.WordPreferences
import com.lexidaily.app.data.remote.DictionaryRemoteDataSource
import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.SpeechAccent
import com.lexidaily.app.domain.model.WidgetTheme
import com.lexidaily.app.domain.model.WordLevel
import com.lexidaily.app.domain.model.WordSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

interface WordRepository {
    val currentWord: Flow<DictionaryWord?>
    val history: Flow<List<DictionaryWord>>
    val favorites: Flow<List<DictionaryWord>>
    val preferences: Flow<AppPreferences>

    suspend fun getWordById(id: Long): DictionaryWord?
    suspend fun getCurrentWordSnapshot(): DictionaryWord?
    suspend fun ensureDailyWord(): DictionaryWord
    suspend fun fetchNewWord(isDailyRollover: Boolean = false): DictionaryWord
    suspend fun lookupWord(query: String): Result<DictionaryWord>
    suspend fun toggleFavorite(wordId: Long): Boolean
    suspend fun deleteWord(wordId: Long)
    suspend fun clearHistoryExceptFavorites()
    suspend fun setDailyRefreshEnabled(enabled: Boolean)
    suspend fun setWidgetTheme(theme: WidgetTheme)
    suspend fun setWordLevel(level: WordLevel)
    suspend fun setSpeechAccent(accent: SpeechAccent)
    suspend fun setWidgetRefreshing(refreshing: Boolean)
}

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultWordRepository(
    private val wordDao: WordDao,
    private val preferencesStore: WordPreferences,
    private val remoteDataSource: DictionaryRemoteDataSource,
    private val dateProvider: () -> String = { LocalDate.now().toString() },
    private val timeProvider: () -> Long = { System.currentTimeMillis() },
    private val onWidgetSyncRequested: suspend () -> Unit = {}
) : WordRepository {

    private val fetchMutex = Mutex()

    override val preferences: Flow<AppPreferences> = preferencesStore.preferencesFlow

    override val currentWord: Flow<DictionaryWord?> = preferencesStore.preferencesFlow
        .map { it.currentWordId }
        .flatMapLatest { id ->
            if (id <= 0L) flowOf(null) else wordDao.observeById(id).map { it?.let(WordEntityMapper::toDomain) }
        }

    override val history: Flow<List<DictionaryWord>> = wordDao.observeAll().map { entities ->
        entities.map(WordEntityMapper::toDomain)
    }

    override val favorites: Flow<List<DictionaryWord>> = wordDao.observeFavorites().map { entities ->
        entities.map(WordEntityMapper::toDomain)
    }

    override suspend fun getWordById(id: Long): DictionaryWord? =
        wordDao.getById(id)?.let(WordEntityMapper::toDomain)

    override suspend fun getCurrentWordSnapshot(): DictionaryWord? {
        val prefs = preferencesStore.getSnapshot()
        if (prefs.currentWordId > 0L) {
            wordDao.getById(prefs.currentWordId)?.let { return WordEntityMapper.toDomain(it) }
        }
        return wordDao.getLatest()?.let(WordEntityMapper::toDomain)
    }

    override suspend fun ensureDailyWord(): DictionaryWord {
        val today = dateProvider()
        val prefs = preferencesStore.getSnapshot()
        if (prefs.lastDailyDate == today && prefs.currentWordId > 0L) {
            wordDao.getById(prefs.currentWordId)?.let {
                return WordEntityMapper.toDomain(it)
            }
        }
        return fetchNewWord(isDailyRollover = true)
    }

    override suspend fun fetchNewWord(isDailyRollover: Boolean): DictionaryWord = fetchMutex.withLock {
        val today = dateProvider()
        val now = timeProvider()
        val prefs = preferencesStore.getSnapshot()
        val recentWords = wordDao.getRecentWords(limit = 350).toSet()
        val currentWordText = getCurrentWordSnapshot()?.word?.lowercase()
        val excluded = if (currentWordText != null) recentWords + currentWordText else recentWords

        val fetchedFromApi = tryFetchVerifiedRandomWord(
            wordLevel = prefs.wordLevel,
            excludedWords = excluded,
            shownDate = today,
            fetchedAtMillis = now,
            isDailyWord = isDailyRollover
        )

        val chosenWord = fetchedFromApi ?: OfflineWordBank.pickWord(
            excludedWords = excluded,
            shownDate = today,
            fetchedAtMillis = now,
            isDailyWord = isDailyRollover
        )

        val existing = wordDao.findByWord(chosenWord.word)
        val savedWord = if (existing != null && chosenWord.source == WordSource.OFFLINE_FALLBACK) {
            wordDao.touchEntry(existing.id, now, today, isDailyRollover || existing.isDailyWord)
            WordEntityMapper.toDomain(
                existing.copy(
                    fetchedAtMillis = now,
                    shownDate = today,
                    isDailyWord = isDailyRollover || existing.isDailyWord
                )
            )
        } else {
            val entity = WordEntityMapper.toEntity(
                chosenWord.copy(
                    id = existing?.id ?: 0L,
                    isFavorite = existing?.isFavorite ?: false,
                    isDailyWord = isDailyRollover || (existing?.isDailyWord ?: false)
                )
            )
            val rowId = wordDao.insert(entity)
            chosenWord.copy(
                id = rowId,
                isFavorite = entity.isFavorite,
                isDailyWord = entity.isDailyWord
            )
        }

        preferencesStore.setCurrentWord(
            wordId = savedWord.id,
            dailyDate = today,
            updatedAtMillis = now
        )
        onWidgetSyncRequested()
        savedWord
    }

    override suspend fun lookupWord(query: String): Result<DictionaryWord> {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter an English word to look up."))
        }

        val today = dateProvider()
        val now = timeProvider()

        val remote = remoteDataSource.lookupWord(
            word = clean,
            shownDate = today,
            fetchedAtMillis = now,
            source = WordSource.MANUAL_LOOKUP,
            isDailyWord = false
        )

        if (remote != null) {
            val existing = wordDao.findByWord(remote.word)
            val savedEntity = WordEntityMapper.toEntity(
                remote.copy(
                    id = existing?.id ?: 0L,
                    isFavorite = existing?.isFavorite ?: false,
                    isDailyWord = existing?.isDailyWord ?: false
                )
            )
            val id = wordDao.insert(savedEntity)
            val saved = remote.copy(
                id = id,
                isFavorite = savedEntity.isFavorite,
                isDailyWord = savedEntity.isDailyWord
            )
            preferencesStore.setCurrentWord(
                wordId = saved.id,
                dailyDate = null,
                updatedAtMillis = now
            )
            onWidgetSyncRequested()
            return Result.success(saved)
        }

        // Check local history if API lookup failed or word is offline
        val local = wordDao.findByWord(clean)
        if (local != null) {
            wordDao.touchEntry(local.id, now, today, local.isDailyWord)
            preferencesStore.setCurrentWord(local.id, null, now)
            onWidgetSyncRequested()
            return Result.success(WordEntityMapper.toDomain(local))
        }

        return Result.failure(NoSuchElementException("No definition found for \"$clean\"."))
    }

    override suspend fun toggleFavorite(wordId: Long): Boolean {
        val entity = wordDao.getById(wordId) ?: return false
        val newState = !entity.isFavorite
        wordDao.updateFavorite(wordId, newState)
        onWidgetSyncRequested()
        return newState
    }

    override suspend fun deleteWord(wordId: Long) {
        val prefs = preferencesStore.getSnapshot()
        wordDao.deleteById(wordId)
        if (prefs.currentWordId == wordId) {
            val next = wordDao.getLatest()
            if (next != null) {
                preferencesStore.setCurrentWord(next.id, null, next.fetchedAtMillis)
            } else {
                preferencesStore.setCurrentWord(0L, "", 0L)
            }
            onWidgetSyncRequested()
        }
    }

    override suspend fun clearHistoryExceptFavorites() {
        val keepId = preferencesStore.getSnapshot().currentWordId
        wordDao.clearNonFavoriteHistory(keepId)
    }

    override suspend fun setDailyRefreshEnabled(enabled: Boolean) {
        preferencesStore.setDailyRefreshEnabled(enabled)
    }

    override suspend fun setWidgetTheme(theme: WidgetTheme) {
        preferencesStore.setWidgetTheme(theme)
        onWidgetSyncRequested()
    }

    override suspend fun setWordLevel(level: WordLevel) {
        preferencesStore.setWordLevel(level)
    }

    override suspend fun setSpeechAccent(accent: SpeechAccent) {
        preferencesStore.setSpeechAccent(accent)
    }

    override suspend fun setWidgetRefreshing(refreshing: Boolean) {
        preferencesStore.setWidgetRefreshing(refreshing)
        onWidgetSyncRequested()
    }

    private suspend fun tryFetchVerifiedRandomWord(
        wordLevel: WordLevel,
        excludedWords: Set<String>,
        shownDate: String,
        fetchedAtMillis: Long,
        isDailyWord: Boolean
    ): DictionaryWord? {
        if (wordLevel != WordLevel.WILDCARD) {
            val curatedCandidates = com.lexidaily.app.data.local.CuratedWordPools.pickCandidates(
                level = wordLevel,
                excludedWords = excludedWords,
                count = 4
            )
            findBestValidWord(
                candidates = curatedCandidates,
                excludedWords = excludedWords,
                shownDate = shownDate,
                fetchedAtMillis = fetchedAtMillis,
                isDailyWord = isDailyWord
            )?.let { return it }
            return null
        }

        // Wildcard mode: pull from Random Word API and filter out awkward inflections
        val primaryCandidates = remoteDataSource.fetchRandomWords(count = 5, difficulty = 1)
            .let { raw ->
                val clean = raw.filter(com.lexidaily.app.data.local.CuratedWordPools::isCleanWildcardCandidate)
                clean.ifEmpty { raw }
            }
        findBestValidWord(
            candidates = primaryCandidates,
            excludedWords = excludedWords,
            shownDate = shownDate,
            fetchedAtMillis = fetchedAtMillis,
            isDailyWord = isDailyWord
        )?.let { return it }

        // Fallback without diff filter only if Attempt 1 yielded no valid entry
        val fallbackCandidates = remoteDataSource.fetchRandomWords(count = 8, difficulty = null)
            .let { raw ->
                val clean = raw.filter(com.lexidaily.app.data.local.CuratedWordPools::isCleanWildcardCandidate)
                clean.ifEmpty { raw }
            }
        return findBestValidWord(
            candidates = fallbackCandidates,
            excludedWords = excludedWords,
            shownDate = shownDate,
            fetchedAtMillis = fetchedAtMillis,
            isDailyWord = isDailyWord
        )
    }

    /**
     * Looks up up to 3 candidate words live via Free Dictionary API.
     * Immediately returns the first entry that includes a real example sentence;
     * otherwise keeps the first valid entry as a fallback.
     */
    private suspend fun findBestValidWord(
        candidates: List<String>,
        excludedWords: Set<String>,
        shownDate: String,
        fetchedAtMillis: Long,
        isDailyWord: Boolean
    ): DictionaryWord? {
        if (candidates.isEmpty()) return null
        val filtered = candidates
            .filterNot { it in excludedWords }
            .ifEmpty { candidates }
            .shuffled()

        var fallbackEntry: DictionaryWord? = null
        for (candidate in filtered.take(3)) {
            val entry = remoteDataSource.lookupWord(
                word = candidate,
                shownDate = shownDate,
                fetchedAtMillis = fetchedAtMillis,
                source = WordSource.LIVE_API,
                isDailyWord = isDailyWord
            ) ?: continue

            if (!entry.primaryExample.isNullOrBlank()) {
                return entry
            }
            if (fallbackEntry == null) {
                fallbackEntry = entry
            }
        }
        return fallbackEntry
    }
}
