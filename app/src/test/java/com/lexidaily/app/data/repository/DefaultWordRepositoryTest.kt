package com.lexidaily.app.data.repository

import com.lexidaily.app.data.local.AppPreferences
import com.lexidaily.app.data.local.WordDao
import com.lexidaily.app.data.local.WordEntity
import com.lexidaily.app.data.local.WordPreferences
import com.lexidaily.app.data.remote.DictionaryRemoteDataSource
import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WidgetTheme
import com.lexidaily.app.domain.model.WordLevel
import com.lexidaily.app.domain.model.WordMeaning
import com.lexidaily.app.domain.model.WordSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultWordRepositoryTest {

    @Test
    fun ensureDailyWord_reusesWordOnSameDayAndRollsOverNextDay() = runTest {
        var currentDate = "2026-12-27"
        var widgetSyncCount = 0
        val remote = FakeRemoteDataSource(
            randomBatches = ArrayDeque(listOf(listOf("lucid"), listOf("solace")))
        )
        val repo = DefaultWordRepository(
            wordDao = FakeWordDao(),
            preferencesStore = FakeWordPreferences(AppPreferences(wordLevel = WordLevel.WILDCARD)),
            remoteDataSource = remote,
            dateProvider = { currentDate },
            timeProvider = { 1000L },
            onWidgetSyncRequested = { widgetSyncCount++ }
        )

        val first = repo.ensureDailyWord()
        assertEquals("lucid", first.word)
        assertTrue(first.isDailyWord)
        assertEquals(1, remote.randomCalls)

        // Same day: returns cached entry without another network call
        val second = repo.ensureDailyWord()
        assertEquals("lucid", second.word)
        assertEquals(1, remote.randomCalls)

        // Next day: rolls over to a fresh word and syncs widget
        currentDate = "2026-12-28"
        val nextDay = repo.ensureDailyWord()
        assertEquals("solace", nextDay.word)
        assertEquals(2, remote.randomCalls)
        assertEquals(2, widgetSyncCount)
    }

    @Test
    fun fetchNewWord_curatedModeSkipsRandomApiAndLooksUpLiveDictionary() = runTest {
        val remote = FakeRemoteDataSource(randomBatches = ArrayDeque())
        val repo = DefaultWordRepository(
            wordDao = FakeWordDao(),
            preferencesStore = FakeWordPreferences(AppPreferences(wordLevel = WordLevel.EXPRESSIVE)),
            remoteDataSource = remote,
            dateProvider = { "2026-12-27" },
            timeProvider = { 2000L }
        )

        val word = repo.fetchNewWord(isDailyRollover = false)
        assertEquals(0, remote.randomCalls)
        assertTrue(remote.lookupCalls >= 1)
        assertEquals(WordSource.LIVE_API, word.source)
    }

    @Test
    fun fetchNewWord_fallsBackToOfflineBankWhenApisFail() = runTest {
        val remote = FakeRemoteDataSource(randomBatches = ArrayDeque(), returnNullLookup = true)
        val repo = DefaultWordRepository(
            wordDao = FakeWordDao(),
            preferencesStore = FakeWordPreferences(),
            remoteDataSource = remote,
            dateProvider = { "2026-12-27" },
            timeProvider = { 2000L }
        )

        val word = repo.fetchNewWord(isDailyRollover = false)
        assertEquals(WordSource.OFFLINE_FALLBACK, word.source)
        assertTrue(word.primaryDefinition.isNotBlank())
    }

    @Test
    fun fetchNewWord_prefersCandidateWithExampleSentence() = runTest {
        val remote = FakeRemoteDataSource(
            randomBatches = ArrayDeque(listOf(listOf("alpha", "beta"))),
            wordsWithoutExamples = setOf("alpha")
        )
        val repo = DefaultWordRepository(
            wordDao = FakeWordDao(),
            preferencesStore = FakeWordPreferences(AppPreferences(wordLevel = WordLevel.WILDCARD)),
            remoteDataSource = remote,
            dateProvider = { "2026-12-27" },
            timeProvider = { 2000L }
        )

        val word = repo.fetchNewWord()
        assertEquals("beta", word.word)
        assertEquals("Example with beta.", word.primaryExample)
    }

    @Test
    fun toggleFavorite_flipsStateAndNotifiesWidget() = runTest {
        var syncs = 0
        val remote = FakeRemoteDataSource(randomBatches = ArrayDeque(listOf(listOf("lucid"))))
        val repo = DefaultWordRepository(
            wordDao = FakeWordDao(),
            preferencesStore = FakeWordPreferences(AppPreferences(wordLevel = WordLevel.WILDCARD)),
            remoteDataSource = remote,
            dateProvider = { "2026-12-27" },
            timeProvider = { 3000L },
            onWidgetSyncRequested = { syncs++ }
        )

        val word = repo.fetchNewWord()
        assertFalse(word.isFavorite)
        assertTrue(repo.toggleFavorite(word.id))
        assertTrue(repo.getWordById(word.id)!!.isFavorite)
        assertFalse(repo.toggleFavorite(word.id))
        assertEquals(3, syncs)
    }

    @Test
    fun isActivelyRefreshing_expiresAfterTimeout() {
        val fresh = AppPreferences(isWidgetRefreshing = true, refreshStartedAtMillis = 10_000L)
        assertTrue(fresh.isActivelyRefreshing(nowMillis = 20_000L))
        assertFalse(fresh.isActivelyRefreshing(nowMillis = 35_000L))
        assertFalse(AppPreferences(isWidgetRefreshing = false, refreshStartedAtMillis = 10_000L).isActivelyRefreshing(11_000L))
    }

    private class FakeRemoteDataSource(
        private val randomBatches: ArrayDeque<List<String>>,
        private val returnNullLookup: Boolean = false,
        private val wordsWithoutExamples: Set<String> = emptySet()
    ) : DictionaryRemoteDataSource {
        var randomCalls = 0
        var lookupCalls = 0

        override suspend fun fetchRandomWords(count: Int, difficulty: Int?): List<String> {
            randomCalls++
            return if (randomBatches.isNotEmpty()) randomBatches.removeFirst() else emptyList()
        }

        override suspend fun lookupWord(
            word: String,
            shownDate: String,
            fetchedAtMillis: Long,
            source: WordSource,
            isDailyWord: Boolean
        ): DictionaryWord? {
            lookupCalls++
            if (returnNullLookup) return null
            return DictionaryWord(
                word = word,
                phonetic = "/test/",
                partOfSpeech = "adjective",
                primaryDefinition = "Definition for $word",
                primaryExample = if (word in wordsWithoutExamples) null else "Example with $word.",
                meanings = listOf(WordMeaning(partOfSpeech = "adjective")),
                synonyms = listOf("bright"),
                antonyms = listOf("dark"),
                source = source,
                isDailyWord = isDailyWord,
                shownDate = shownDate,
                fetchedAtMillis = fetchedAtMillis
            )
        }
    }

    private class FakeWordPreferences(
        initial: AppPreferences = AppPreferences()
    ) : WordPreferences {
        private val state = MutableStateFlow(initial)
        override val preferencesFlow: Flow<AppPreferences> = state
        override suspend fun getSnapshot(): AppPreferences = state.value

        override suspend fun setCurrentWord(wordId: Long, dailyDate: String?, updatedAtMillis: Long) {
            state.value = state.value.copy(
                currentWordId = wordId,
                lastDailyDate = dailyDate ?: state.value.lastDailyDate,
                lastUpdatedMillis = updatedAtMillis,
                isWidgetRefreshing = false
            )
        }

        override suspend fun setWidgetRefreshing(refreshing: Boolean) {
            state.value = state.value.copy(isWidgetRefreshing = refreshing)
        }

        override suspend fun setLastWidgetError(error: String?) {
            state.value = state.value.copy(lastWidgetError = error)
        }

        override suspend fun setDailyRefreshEnabled(enabled: Boolean) {
            state.value = state.value.copy(dailyRefreshEnabled = enabled)
        }

        override suspend fun setWidgetTheme(theme: WidgetTheme) {
            state.value = state.value.copy(widgetTheme = theme)
        }

        override suspend fun setWordLevel(level: WordLevel) {
            state.value = state.value.copy(wordLevel = level)
        }

        override suspend fun setSpeechAccent(accent: com.lexidaily.app.domain.model.SpeechAccent) {
            state.value = state.value.copy(speechAccent = accent)
        }
    }

    private class FakeWordDao : WordDao {
        private var nextId = 1L
        private val items = MutableStateFlow<List<WordEntity>>(emptyList())

        override fun observeAll(): Flow<List<WordEntity>> =
            items.map { list -> list.sortedByDescending { it.fetchedAtMillis } }

        override fun observeFavorites(): Flow<List<WordEntity>> =
            items.map { list -> list.filter { it.isFavorite }.sortedByDescending { it.fetchedAtMillis } }

        override fun observeById(id: Long): Flow<WordEntity?> =
            items.map { list -> list.firstOrNull { it.id == id } }

        override suspend fun getById(id: Long): WordEntity? = items.value.firstOrNull { it.id == id }

        override suspend fun findByWord(word: String): WordEntity? =
            items.value.firstOrNull { it.word.equals(word, ignoreCase = true) }

        override suspend fun getLatest(): WordEntity? = items.value.maxByOrNull { it.fetchedAtMillis }

        override suspend fun getRecentWords(limit: Int): List<String> =
            items.value.sortedByDescending { it.fetchedAtMillis }.take(limit).map { it.word.lowercase() }

        override suspend fun insert(entity: WordEntity): Long {
            val id = if (entity.id > 0L) entity.id else nextId++
            val saved = entity.copy(id = id)
            items.value = items.value.filterNot { it.id == id } + saved
            return id
        }

        override suspend fun updateFavorite(id: Long, isFavorite: Boolean) {
            items.value = items.value.map { if (it.id == id) it.copy(isFavorite = isFavorite) else it }
        }

        override suspend fun touchEntry(id: Long, fetchedAtMillis: Long, shownDate: String, isDailyWord: Boolean) {
            items.value = items.value.map {
                if (it.id == id) it.copy(fetchedAtMillis = fetchedAtMillis, shownDate = shownDate, isDailyWord = isDailyWord)
                else it
            }
        }

        override suspend fun deleteById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }

        override suspend fun clearNonFavoriteHistory(keepId: Long) {
            items.value = items.value.filter { it.isFavorite || it.id == keepId }
        }
    }
}
