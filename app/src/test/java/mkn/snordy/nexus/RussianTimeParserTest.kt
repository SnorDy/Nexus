package mkn.snordy.nexus
import mkn.snordy.nexus.commands.RussianTimeParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RussianTimeParserTest {

    @Test
    fun parsesTimeWithMorning() {
        assertEquals(8 to 0, RussianTimeParser.parse("восемь утра"))
    }

    @Test
    fun parsesTimeWithEvening() {
        assertEquals(22 to 0, RussianTimeParser.parse("десять вечера"))
    }

    @Test
    fun parsesTimeWithMinutes() {
        assertEquals(18 to 30, RussianTimeParser.parse("18:30"))
    }

    @Test
    fun parsesNoon() {
        assertEquals(12 to 0, RussianTimeParser.parse("двенадцать дня"))
    }

    @Test
    fun parsesMidnight() {
        assertEquals(0 to 0, RussianTimeParser.parse("двенадцать ночи"))
    }

    @Test
    fun returnsNullForInvalidTime() {
        assertNull(RussianTimeParser.parse("какая-то фраза"))
    }
}
