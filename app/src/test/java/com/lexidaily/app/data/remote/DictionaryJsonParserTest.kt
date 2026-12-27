package com.lexidaily.app.data.remote

import com.lexidaily.app.domain.model.WordSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DictionaryJsonParserTest {

    private val parser = DictionaryJsonParser()

    @Test
    fun parseRandomWords_filtersShortAndNonAlphaAndDeduplicates() {
        val raw = """["hi", "Serendipity", "serendipity", "co-op", "1234", "lucid", "  ephemeral "]"""
        val result = parser.parseRandomWords(raw)
        assertEquals(listOf("serendipity", "lucid", "ephemeral"), result)
    }

    @Test
    fun parseDictionaryEntry_mergesHomonymsAndDeduplicatesSynonymsAndAntonyms() {
        val raw = """
            [
              {
                "word": "bank",
                "phonetics": [{"text": "/bæŋk/", "audio": ""}],
                "meanings": [
                  {
                    "partOfSpeech": "noun",
                    "definitions": [
                      {
                        "definition": "A financial institution.",
                        "synonyms": ["treasury", "vault"],
                        "antonyms": []
                      }
                    ],
                    "synonyms": ["lender", "treasury"],
                    "antonyms": ["debtor"]
                  }
                ]
              },
              {
                "word": "bank",
                "meanings": [
                  {
                    "partOfSpeech": "noun",
                    "definitions": [
                      {
                        "definition": "The land alongside a river.",
                        "example": "We rested on the grassy bank.",
                        "synonyms": ["shore"],
                        "antonyms": ["midstream"]
                      }
                    ],
                    "synonyms": ["embankment"],
                    "antonyms": []
                  },
                  {
                    "partOfSpeech": "verb",
                    "definitions": [
                      {
                        "definition": "To tilt sideways while turning.",
                        "synonyms": ["tilt"],
                        "antonyms": ["level"]
                      }
                    ],
                    "synonyms": [],
                    "antonyms": []
                  }
                ]
              }
            ]
        """.trimIndent()

        val word = parser.parseDictionaryEntry(
            rawJson = raw,
            shownDate = "2026-12-27",
            fetchedAtMillis = 123456L,
            source = WordSource.LIVE_API,
            isDailyWord = true
        )

        assertNotNull(word)
        word!!
        assertEquals("bank", word.word)
        assertEquals("Bank", word.displayWord)
        assertEquals("/bæŋk/", word.phonetic)
        assertTrue(word.isDailyWord)
        assertEquals("We rested on the grassy bank.", word.primaryExample)
        assertEquals("The land alongside a river.", word.primaryDefinition)
        // Grouped into 2 parts of speech (noun merged, verb)
        assertEquals(2, word.meanings.size)
        assertEquals(2, word.meanings.first { it.partOfSpeech == "noun" }.definitions.size)
        // Deduplicated merged synonyms across both entries and both levels
        assertEquals(listOf("lender", "treasury", "vault", "embankment", "shore", "tilt"), word.synonyms)
        assertEquals(listOf("debtor", "midstream", "level"), word.antonyms)
    }

    @Test
    fun parseDictionaryEntry_returnsNullForErrorObjectOrEmptyArray() {
        assertNull(parser.parseDictionaryEntry("[]", "2026-12-27", 0L))
        assertNull(
            parser.parseDictionaryEntry(
                """{"title":"No Definitions Found"}""",
                "2026-12-27",
                0L
            )
        )
    }
}
