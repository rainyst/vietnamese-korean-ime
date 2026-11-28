package kr.personal.vnime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingTokenQueueTest {
    @Test
    fun failedCandidateCommitKeepsTheQueueAndSuccessfulPhraseConsumesItsPrefix() {
        val queue = PendingTokenQueue(
            listOf(
                DictionaryEntry(DictionaryType.WORD, listOf("씬"), "Xin"),
                DictionaryEntry(DictionaryType.SENTENCE, listOf("씬", "깜", "언"), "Xin cảm ơn")
            )
        )
        listOf("씬", "깜", "언", "새단어").forEach(queue::enqueue)

        val candidate = queue.candidates().first()
        assertEquals("Xin cảm ơn", candidate.text)
        assertFalse(queue.choose(candidate) { false })
        assertEquals(listOf("씬", "깜", "언", "새단어"), queue.tokens)

        assertTrue(queue.choose(candidate) { true })
        assertEquals(listOf("새단어"), queue.tokens)
    }

    @Test
    fun blankTokensAreIgnoredAndClearStartsANewSession() {
        val queue = PendingTokenQueue(emptyList())
        listOf("", "  ", "한글").forEach(queue::enqueue)

        assertEquals(listOf("한글"), queue.tokens)
        queue.clear()
        assertEquals(emptyList<String>(), queue.tokens)
    }

    /** A prefix suggestion consumes the typed queue token, not the full dictionary alias. */
    @Test
    fun selectingAPrefixCandidateConsumesOnlyTheQueuedToken() {
        val queue = PendingTokenQueue(listOf(DictionaryEntry(DictionaryType.WORD, listOf("깜언"), "Cảm ơn")))
        queue.enqueue("깜")

        val candidate = queue.candidates().first()

        assertTrue(queue.choose(candidate) { it == "Cảm ơn" })
        assertEquals(emptyList<String>(), queue.tokens)
    }

    /** Sentence suggestions remain the complete punctuation-free phrase at each prefix. */
    @Test
    fun sentenceEntrySuggestsTheWholePhraseForEachComposingPrefix() {
        val queue = PendingTokenQueue(
            listOf(DictionaryEntry(DictionaryType.SENTENCE, listOf("반다쯥더"), "bạn đã giúp đỡ"))
        )
        val expected = "bạn đã giúp đỡ"

        listOf("반", "반다", "반다쯥", "반다쯥더").forEach { prefix ->
            assertEquals(listOf(expected), queue.suggestionsForCurrentToken(prefix).map { it.text })
        }
        queue.enqueue("반다쯥더")
        val candidate = queue.candidates().single()
        assertTrue(queue.choose(candidate) { it == expected })
        assertEquals(emptyList<String>(), queue.tokens)
    }

    @Test
    fun demoDictionaryRanksDifferentWordsForBanAndBandaPrefixes() {
        val queue = PendingTokenQueue(demoDictionary)

        assertEquals(
            listOf("bạn", "bạn đã giúp đỡ", "bánh đa", "bánh mì"),
            queue.suggestionsForCurrentToken("반").map { it.text }
        )
        assertEquals(
            listOf("bánh đa", "bạn đã giúp đỡ", "bạn", "bánh mì"),
            queue.suggestionsForCurrentToken("반다").map { it.text }
        )
        assertEquals(
            listOf("bạn đã giúp đỡ", "bánh đa"),
            queue.suggestionsForCurrentToken("반다쯥").map { it.text }
        )
        assertEquals(
            listOf("bạn đã giúp đỡ"),
            queue.suggestionsForCurrentToken("반다쯥더").map { it.text }
        )
    }
}
