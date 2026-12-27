package com.lexidaily.app.data.local

import com.lexidaily.app.domain.model.WordLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CuratedWordPoolsTest {

    @Test
    fun allCuratedPools_haveRichCleanLowercaseWordsWithoutDuplicates() {
        listOf(WordLevel.EVERYDAY, WordLevel.EXPRESSIVE, WordLevel.ADVANCED).forEach { level ->
            val pool = CuratedWordPools.poolFor(level)
            assertTrue("Pool $level should have 200+ words, had ${pool.size}", pool.size >= 200)
            assertEquals("Pool $level contains duplicates", pool.size, pool.toSet().size)
            assertTrue(
                "Pool $level contains invalid entries",
                pool.all { word -> word == word.lowercase() && word.length >= 3 && word.all(Char::isLetter) }
            )
        }
    }

    @Test
    fun isCleanWildcardCandidate_filtersAwkwardInflectionsAndKeepsBaseWords() {
        assertFalse(CuratedWordPools.isCleanWildcardCandidate("peopling"))
        assertFalse(CuratedWordPools.isCleanWildcardCandidate("lyricised"))
        assertFalse(CuratedWordPools.isCleanWildcardCandidate("misedited"))
        assertFalse(CuratedWordPools.isCleanWildcardCandidate("subheads"))
        assertFalse(CuratedWordPools.isCleanWildcardCandidate("circularly"))

        assertTrue(CuratedWordPools.isCleanWildcardCandidate("pragmatic"))
        assertTrue(CuratedWordPools.isCleanWildcardCandidate("lucid"))
        assertTrue(CuratedWordPools.isCleanWildcardCandidate("bias"))
        assertTrue(CuratedWordPools.isCleanWildcardCandidate("focus"))
    }
}
