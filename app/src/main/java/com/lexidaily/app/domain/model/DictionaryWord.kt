package com.lexidaily.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class WordDefinition(
    val definition: String,
    val example: String? = null,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

@Serializable
data class WordMeaning(
    val partOfSpeech: String,
    val definitions: List<WordDefinition> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

enum class WordSource(val label: String) {
    LIVE_API("Live API"),
    OFFLINE_FALLBACK("Offline Bank"),
    MANUAL_LOOKUP("Lookup")
}

enum class WidgetTheme(val key: String, val displayName: String) {
    PARCHMENT("parchment", "Warm Paper"),
    MIDNIGHT("midnight", "Midnight Ink"),
    DYNAMIC("dynamic", "System Theme");

    companion object {
        fun fromKey(key: String?): WidgetTheme =
            entries.firstOrNull { it.key == key } ?: PARCHMENT
    }
}

enum class WordLevel(
    val key: String,
    val displayName: String,
    val description: String
) {
    EVERYDAY(
        key = "everyday",
        displayName = "Everyday",
        description = "Practical words you naturally hear and use in daily conversations."
    ),
    EXPRESSIVE(
        key = "expressive",
        displayName = "Smart & Work",
        description = "Clear, expressive vocabulary upgrades for meetings, writing, and reading."
    ),
    ADVANCED(
        key = "advanced",
        displayName = "Advanced",
        description = "Richer literary and academic words to stretch your vocabulary."
    ),
    WILDCARD(
        key = "wildcard",
        displayName = "Wildcard API",
        description = "Unfiltered surprises from Random Word API (inflections filtered out)."
    );

    companion object {
        fun fromKey(key: String?): WordLevel =
            entries.firstOrNull { it.key == key } ?: EXPRESSIVE
    }
}

enum class SpeechAccent(
    val key: String,
    val displayName: String,
    val languageTag: String
) {
    US("us", "US English", "en-US"),
    UK("uk", "UK English", "en-GB"),
    INDIA("in", "Indian English", "en-IN");

    companion object {
        fun fromKey(key: String?): SpeechAccent =
            entries.firstOrNull { it.key == key } ?: US
    }
}

data class DictionaryWord(
    val id: Long = 0L,
    val word: String,
    val phonetic: String? = null,
    val partOfSpeech: String,
    val primaryDefinition: String,
    val primaryExample: String? = null,
    val meanings: List<WordMeaning> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val source: WordSource = WordSource.LIVE_API,
    val isFavorite: Boolean = false,
    val isDailyWord: Boolean = false,
    val shownDate: String,
    val fetchedAtMillis: Long
) {
    val displayWord: String
        get() = word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}
