package com.lexidaily.app.audio

import com.lexidaily.app.domain.model.SpeechAccent
import org.junit.Assert.assertEquals
import org.junit.Test

class PronunciationFormatterTest {

    @Test
    fun formatSpelling_outputsUppercaseLettersSeparatedByPauses() {
        assertEquals("L. U. C. I. D", PronunciationFormatter.formatSpelling("lucid"))
        assertEquals("C. A. T", PronunciationFormatter.formatSpelling("  cat-1 "))
        assertEquals("", PronunciationFormatter.formatSpelling("   "))
    }

    @Test
    fun normalizeSentence_trimsQuotesAndWhitespace() {
        assertEquals(
            "She gave a lucid explanation.",
            PronunciationFormatter.normalizeSentence("  “She gave a lucid explanation.”  ")
        )
    }

    @Test
    fun speechAccentFromKey_mapsAccentsAndDefaultsToUs() {
        assertEquals(SpeechAccent.US, SpeechAccent.fromKey("us"))
        assertEquals(SpeechAccent.UK, SpeechAccent.fromKey("uk"))
        assertEquals(SpeechAccent.INDIA, SpeechAccent.fromKey("in"))
        assertEquals(SpeechAccent.US, SpeechAccent.fromKey("unknown"))
        assertEquals(SpeechAccent.US, SpeechAccent.fromKey(null))
    }
}
