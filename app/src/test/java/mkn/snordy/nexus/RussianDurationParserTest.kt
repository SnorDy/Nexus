package mkn.snordy.nexus

import mkn.snordy.nexus.commands.RussianDurationParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RussianDurationParserTest {

    @Test
    fun parsesOneMinute() {
        assertEquals(60, RussianDurationParser.parse("одну минуту"))
    }

    @Test
    fun parsesSeveralMinutes() {
        assertEquals(300, RussianDurationParser.parse("пять минут"))
    }

    @Test
    fun parsesCoupleOfMinutes() {
        assertEquals(120, RussianDurationParser.parse("пару минут"))
    }

    @Test
    fun parsesHours() {
        assertEquals(7200, RussianDurationParser.parse("два часа"))
    }

    @Test
    fun parsesSeconds() {
        assertEquals(30, RussianDurationParser.parse("тридцать секунд"))
    }

    @Test
    fun parsesCombinedDuration() {
        assertEquals(
            5400,
            RussianDurationParser.parse("один час тридцать минут")
        )
    }

    @Test
    fun parsesMinutesAndSeconds() {
        assertEquals(
            505,
            RussianDurationParser.parse("восемь минут двадцать пять секунд")
        )
    }

    @Test
    fun returnsNullForInvalidInput() {
        assertNull(RussianDurationParser.parse("привет нексус"))
    }
}
