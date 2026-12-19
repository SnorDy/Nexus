package mkn.snordy.nexus

import kotlinx.coroutines.runBlocking
import mkn.snordy.nexus.commands.RuleBasedIntentParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RuleBasedIntentParserTest {

    private val parser = RuleBasedIntentParser()

    @Test
    fun parsesCreateNote() = runBlocking {
        val result = parser.parse("создай заметку")

        assertEquals("create_note", result?.name)
        assertEquals(emptyMap<String, String>(), result?.slots)
    }

    @Test
    fun parsesSaveThought() = runBlocking {
        val result = parser.parse("сохрани мысль")

        assertEquals("create_note", result?.name)
    }

    @Test
    fun parsesCallContact() = runBlocking {
        val result = parser.parse("позвони Ивану")

        assertEquals("call_contact", result?.name)
        assertEquals("ивану", result?.slots?.get("contact"))
    }

    @Test
    fun parsesShowCapabilities() = runBlocking {
        val result = parser.parse("что ты умеешь")

        assertEquals("show_capabilities", result?.name)
    }

    @Test
    fun parsesGetTime() = runBlocking {
        val result = parser.parse("который час")

        assertEquals("get_time", result?.name)
    }

    @Test
    fun parsesSetAlarm() = runBlocking {
        val result = parser.parse("поставь будильник на восемь утра")

        assertEquals("set_alarm", result?.name)
        assertEquals("восемь утра", result?.slots?.get("time"))
    }

    @Test
    fun parsesSetTimer() = runBlocking {
        val result = parser.parse("поставь таймер на одну минуту")

        assertEquals("set_timer", result?.name)
        assertEquals("одну минуту", result?.slots?.get("duration"))
    }

    @Test
    fun parsesOpenApp() = runBlocking {
        val result = parser.parse("открой телеграм")

        assertEquals("open_app", result?.name)
        assertEquals("телеграм", result?.slots?.get("app"))
    }

    @Test
    fun parsesOpenAppWithApplicationWord() = runBlocking {
        val result = parser.parse("запусти приложение ютуб")

        assertEquals("open_app", result?.name)
        assertEquals("ютуб", result?.slots?.get("app"))
    }

    @Test
    fun parsesPoliteCommand() = runBlocking {
        val result = parser.parse("пожалуйста открой камеру")

        assertEquals("open_app", result?.name)
        assertEquals("камеру", result?.slots?.get("app"))
    }

    @Test
    fun preservesOriginalText() = runBlocking {
        val original = "Открой Телеграм"

        val result = parser.parse(original)

        assertEquals(original, result?.rawText)
    }

    @Test
    fun returnsNullForUnknownCommand() = runBlocking {
        val result = parser.parse("привет нексус")

        assertNull(result)
    }

    @Test
    fun returnsNullForEmptyText() = runBlocking {
        assertNull(parser.parse(""))
        assertNull(parser.parse("   "))
    }
}
