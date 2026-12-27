package com.lexidaily.app.data.remote

import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WordDefinition
import com.lexidaily.app.domain.model.WordMeaning
import com.lexidaily.app.domain.model.WordSource
import kotlinx.serialization.json.Json

/**
 * Parses JSON payloads from Random Word API and Free Dictionary API v2.
 * Merges multiple entries (e.g., homonyms like "bank") and deduplicates
 * synonyms/antonyms from both meanings[] and definitions[] levels.
 */
class DictionaryJsonParser(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }
) {

    fun parseRandomWords(rawJson: String): List<String> {
        return runCatching {
            json.decodeFromString<List<String>>(rawJson)
                .map { it.trim().lowercase() }
                .filter { it.length >= 4 && it.all { ch -> ch.isLetter() } }
                .distinct()
        }.getOrDefault(emptyList())
    }

    fun parseDictionaryEntry(
        rawJson: String,
        shownDate: String,
        fetchedAtMillis: Long,
        source: WordSource = WordSource.LIVE_API,
        isDailyWord: Boolean = false
    ): DictionaryWord? {
        val entries = runCatching {
            json.decodeFromString<List<DictionaryEntryDto>>(rawJson)
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: return null

        val word = entries.firstOrNull { it.word.isNotBlank() }?.word?.trim() ?: return null

        val phonetic = entries.firstNotNullOfOrNull { entry ->
            entry.phonetic?.takeIf { it.isNotBlank() }
                ?: entry.phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text
        }?.trim()

        val mergedMeanings = mutableListOf<WordMeaning>()
        val allSynonyms = LinkedHashSet<String>()
        val allAntonyms = LinkedHashSet<String>()

        for (entry in entries) {
            for (meaningDto in entry.meanings) {
                val pos = meaningDto.partOfSpeech.trim().lowercase()
                if (pos.isEmpty()) continue

                val meaningSynonyms = LinkedHashSet<String>()
                val meaningAntonyms = LinkedHashSet<String>()

                meaningDto.synonyms.mapNotNull(::cleanTerm).forEach {
                    meaningSynonyms.add(it)
                    allSynonyms.add(it)
                }
                meaningDto.antonyms.mapNotNull(::cleanTerm).forEach {
                    meaningAntonyms.add(it)
                    allAntonyms.add(it)
                }

                val parsedDefinitions = meaningDto.definitions
                    .filter { it.definition.isNotBlank() }
                    .take(5)
                    .map { defDto ->
                        val defSyns = defDto.synonyms.mapNotNull(::cleanTerm).distinct()
                        val defAnts = defDto.antonyms.mapNotNull(::cleanTerm).distinct()
                        defSyns.forEach {
                            meaningSynonyms.add(it)
                            allSynonyms.add(it)
                        }
                        defAnts.forEach {
                            meaningAntonyms.add(it)
                            allAntonyms.add(it)
                        }
                        WordDefinition(
                            definition = defDto.definition.trim(),
                            example = defDto.example?.trim()?.takeIf { it.isNotEmpty() },
                            synonyms = defSyns,
                            antonyms = defAnts
                        )
                    }

                if (parsedDefinitions.isNotEmpty()) {
                    mergedMeanings.add(
                        WordMeaning(
                            partOfSpeech = pos,
                            definitions = parsedDefinitions,
                            synonyms = meaningSynonyms.toList(),
                            antonyms = meaningAntonyms.toList()
                        )
                    )
                }
            }
        }

        if (mergedMeanings.isEmpty()) return null

        // Group same parts of speech across homonym entries so UI stays clean.
        val groupedMeanings = mergedMeanings
            .groupBy { it.partOfSpeech }
            .map { (pos, items) ->
                WordMeaning(
                    partOfSpeech = pos,
                    definitions = items.flatMap { it.definitions }.distinctBy { it.definition }.take(6),
                    synonyms = items.flatMap { it.synonyms }.distinct().take(12),
                    antonyms = items.flatMap { it.antonyms }.distinct().take(12)
                )
            }

        // Prefer a primary definition that includes an example sentence for richer cards/widgets.
        val primaryMeaning = groupedMeanings.firstOrNull { m ->
            m.definitions.any { !it.example.isNullOrBlank() }
        } ?: groupedMeanings.first()

        val primaryDef = primaryMeaning.definitions.firstOrNull { !it.example.isNullOrBlank() }
            ?: primaryMeaning.definitions.first()

        val fallbackExample = groupedMeanings
            .asSequence()
            .flatMap { it.definitions.asSequence() }
            .mapNotNull { it.example }
            .firstOrNull()

        return DictionaryWord(
            word = word,
            phonetic = phonetic,
            partOfSpeech = primaryMeaning.partOfSpeech,
            primaryDefinition = primaryDef.definition,
            primaryExample = primaryDef.example ?: fallbackExample,
            meanings = groupedMeanings,
            synonyms = allSynonyms.filterNot { it.equals(word, ignoreCase = true) }.take(12),
            antonyms = allAntonyms.filterNot { it.equals(word, ignoreCase = true) }.take(12),
            source = source,
            isFavorite = false,
            isDailyWord = isDailyWord,
            shownDate = shownDate,
            fetchedAtMillis = fetchedAtMillis
        )
    }

    private fun cleanTerm(term: String): String? {
        val cleaned = term.trim().lowercase()
        return cleaned.takeIf { it.isNotEmpty() && it.length <= 36 }
    }
}
