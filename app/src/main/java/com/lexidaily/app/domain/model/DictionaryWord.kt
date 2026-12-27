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
