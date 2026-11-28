package kr.personal.vnime

import org.junit.Assert.assertEquals
import org.junit.Test

class HangulComposerTest {
    @Test
    fun composesTwoBeolsikKeystrokesIntoSyllables() {
        val composer = HangulComposer()

        "dkssud".forEach(composer::appendKey)

        assertEquals("안녕", composer.text)
    }

    /** Checks shifted initials, compound vowels, and a split final consonant. */
    @Test
    fun composesShiftedKeysAndMovesACompoundFinalBeforeTheNextVowel() {
        val composer = HangulComposer()

        "Rkrhkrtk".forEach(composer::appendKey)

        assertEquals("까곽사", composer.text)
    }

    /** Backspace removes one physical key and recomposes the remaining input. */
    @Test
    fun backspaceRecomposesTheCurrentSyllable() {
        val composer = HangulComposer()
        "dkssud".forEach(composer::appendKey)

        composer.backspace()

        assertEquals("안녀", composer.text)
    }
}
