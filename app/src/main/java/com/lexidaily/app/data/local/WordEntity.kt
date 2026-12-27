package com.lexidaily.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.lexidaily.app.domain.model.DictionaryWord
import com.lexidaily.app.domain.model.WordMeaning
import com.lexidaily.app.domain.model.WordSource
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(
    tableName = "word_history",
    indices = [
        Index(value = ["word"]),
        Index(value = ["isFavorite"]),
        Index(value = ["fetchedAtMillis"])
    ]
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val word: String,
    val phonetic: String?,
    val partOfSpeech: String,
    val primaryDefinition: String,
    val primaryExample: String?,
    val meaningsJson: String,
    val synonymsJson: String,
    val antonymsJson: String,
    val source: String,
    val isFavorite: Boolean,
    val isDailyWord: Boolean,
    val shownDate: String,
    val fetchedAtMillis: Long
)

object WordEntityMapper {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun toEntity(domain: DictionaryWord): WordEntity = WordEntity(
        id = domain.id,
        word = domain.word.lowercase(),
        phonetic = domain.phonetic,
        partOfSpeech = domain.partOfSpeech,
        primaryDefinition = domain.primaryDefinition,
        primaryExample = domain.primaryExample,
        meaningsJson = json.encodeToString(domain.meanings),
        synonymsJson = json.encodeToString(domain.synonyms),
        antonymsJson = json.encodeToString(domain.antonyms),
        source = domain.source.name,
        isFavorite = domain.isFavorite,
        isDailyWord = domain.isDailyWord,
        shownDate = domain.shownDate,
        fetchedAtMillis = domain.fetchedAtMillis
    )

    fun toDomain(entity: WordEntity): DictionaryWord {
        val meanings = runCatching {
            json.decodeFromString<List<WordMeaning>>(entity.meaningsJson)
        }.getOrDefault(emptyList())
        val synonyms = runCatching {
            json.decodeFromString<List<String>>(entity.synonymsJson)
        }.getOrDefault(emptyList())
        val antonyms = runCatching {
            json.decodeFromString<List<String>>(entity.antonymsJson)
        }.getOrDefault(emptyList())
        val source = runCatching {
            WordSource.valueOf(entity.source)
        }.getOrDefault(WordSource.LIVE_API)

        return DictionaryWord(
            id = entity.id,
            word = entity.word,
            phonetic = entity.phonetic,
            partOfSpeech = entity.partOfSpeech,
            primaryDefinition = entity.primaryDefinition,
            primaryExample = entity.primaryExample,
            meanings = meanings,
            synonyms = synonyms,
            antonyms = antonyms,
            source = source,
            isFavorite = entity.isFavorite,
            isDailyWord = entity.isDailyWord,
            shownDate = entity.shownDate,
            fetchedAtMillis = entity.fetchedAtMillis
        )
    }
}
