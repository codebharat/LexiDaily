package com.lexidaily.app.data.remote

import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WordSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

interface DictionaryRemoteDataSource {
    suspend fun fetchRandomWords(count: Int = 6, difficulty: Int? = 1): List<String>
    suspend fun lookupWord(
        word: String,
        shownDate: String,
        fetchedAtMillis: Long,
        source: WordSource = WordSource.LIVE_API,
        isDailyWord: Boolean = false
    ): DictionaryWord?
}

/**
 * Integrates two free, no-API-key services:
 * 1. Random Word API: https://random-word-api.herokuapp.com/word
 * 2. Free Dictionary API: https://api.dictionaryapi.dev/api/v2/entries/en/{word}
 */
class FreeDictionaryRemoteDataSource(
    private val client: OkHttpClient = defaultOkHttpClient(),
    private val parser: DictionaryJsonParser = DictionaryJsonParser(),
    private val randomWordBaseUrl: String = DEFAULT_RANDOM_WORD_URL,
    private val dictionaryBaseUrl: String = DEFAULT_DICTIONARY_URL
) : DictionaryRemoteDataSource {

    override suspend fun fetchRandomWords(count: Int, difficulty: Int?): List<String> =
        withContext(Dispatchers.IO) {
            val safeCount = count.coerceIn(1, if (difficulty != null) 5 else 10)
            val primaryUrl = randomWordBaseUrl.toHttpUrl().newBuilder()
                .addQueryParameter("number", safeCount.toString())
                .apply {
                    if (difficulty != null) {
                        addQueryParameter("diff", difficulty.coerceIn(1, 5).toString())
                    }
                }
                .build()

            val words = executeGet(primaryUrl.toString())?.let(parser::parseRandomWords).orEmpty()
            if (words.isNotEmpty() || difficulty == null) {
                return@withContext words
            }

            // Fallback without diff query parameter if the API ignores/rejects diff
            val fallbackUrl = randomWordBaseUrl.toHttpUrl().newBuilder()
                .addQueryParameter("number", "8")
                .build()
            executeGet(fallbackUrl.toString())?.let(parser::parseRandomWords).orEmpty()
        }

    override suspend fun lookupWord(
        word: String,
        shownDate: String,
        fetchedAtMillis: Long,
        source: WordSource,
        isDailyWord: Boolean
    ): DictionaryWord? = withContext(Dispatchers.IO) {
        val cleanWord = word.trim().lowercase()
        if (cleanWord.isEmpty()) return@withContext null

        val url = dictionaryBaseUrl.toHttpUrl().newBuilder()
            .addPathSegment(cleanWord)
            .build()

        val body = executeGet(url.toString()) ?: return@withContext null
        parser.parseDictionaryEntry(
            rawJson = body,
            shownDate = shownDate,
            fetchedAtMillis = fetchedAtMillis,
            source = source,
            isDailyWord = isDailyWord
        )
    }

    private fun executeGet(url: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "LexiDaily/1.0 (Android)")
            .header("Accept", "application/json")
            .build()

        // Single quick retry on transient 5xx responses (e.g., cache misses on Cloudflare)
        repeat(2) { attempt ->
            try {
                client.newCall(request).execute().use { response ->
                    when {
                        response.isSuccessful -> return response.body?.string()
                        response.code == 404 || response.code == 429 -> return null
                        response.code in 500..599 && attempt == 0 -> Unit
                        else -> return null
                    }
                }
            } catch (_: IOException) {
                if (attempt == 1) return null
            }
        }
        return null
    }

    companion object {
        const val DEFAULT_RANDOM_WORD_URL = "https://random-word-api.herokuapp.com/word"
        const val DEFAULT_DICTIONARY_URL = "https://api.dictionaryapi.dev/api/v2/entries/en"

        fun defaultOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .writeTimeout(4, TimeUnit.SECONDS)
            .callTimeout(8, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
}
