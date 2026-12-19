package mkn.snordy.nexus

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WakeWordMatcherTest {

    @Test
    fun recognizesExactWakeWord() {
        assertEquals("", WakeWordMatcher.match("нексус"))
    }

    @Test
    fun recognizesWakeWordAtBeginning() {
        assertEquals("открой заметки", WakeWordMatcher.match("нексус открой заметки"))
    }

    @Test
    fun recognizesWakeWordAfterSeveralWords() {
        assertEquals("поставь таймер", WakeWordMatcher.match("привет нексус поставь таймер"))
    }

    @Test
    fun recognizesAlternativePronunciation() {
        assertEquals("привет", WakeWordMatcher.match("нексос привет"))
        assertEquals("привет", WakeWordMatcher.match("наиксус привет"))
    }

    @Test
    fun recognizesWakeWordWithOneMistake() {
        assertEquals("открой браузер", WakeWordMatcher.match("некзус открой браузер"))
    }

    @Test
    fun recognizesWakeWordSplitIntoTwoWords() {
        assertEquals("открой заметки", WakeWordMatcher.match("на иксус открой заметки"))
    }

    @Test
    fun rejectsBlockedWord() {
        assertNull(WakeWordMatcher.match("лексус открой заметки"))
    }

    @Test
    fun rejectsWakeWordTooFarInSentence() {
        assertNull(WakeWordMatcher.match("привет друг как дела нексус"))
    }

    @Test
    fun returnsNullWithoutWakeWord() {
        assertNull(WakeWordMatcher.match("открой заметки"))
    }

    @Test
    fun calculatesLevenshteinDistance() {
        assertEquals(0, WakeWordMatcher.lev("нексус", "нексус"))
        assertEquals(1, WakeWordMatcher.lev("нексос", "нексус"))
        assertEquals(6, WakeWordMatcher.lev("абв", "нексус"))
    }
}