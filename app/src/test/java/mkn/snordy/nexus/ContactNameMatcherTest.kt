package mkn.snordy.nexus

import mkn.snordy.nexus.commands.ContactNameMatcher
import mkn.snordy.nexus.commands.PhoneContact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactNameMatcherTest {

    private val contacts = listOf(
        PhoneContact("Иван Иванов", "+7 (999) 123-45-67"),
        PhoneContact("Пётр Петров", "8 900 111-22-33"),
        PhoneContact("Александр Смирнов", "+7 901 222-33-44")
    )

    @Test
    fun findsExactName() {
        val result = ContactNameMatcher.findMatches("Иван Иванов", contacts)

        assertEquals(1, result.size)
        assertEquals("Иван Иванов", result[0].name)
    }

    @Test
    fun findsNameWithoutCaseSensitivity() {
        val result = ContactNameMatcher.findMatches("иван иванов", contacts)

        assertEquals(1, result.size)
        assertEquals("Иван Иванов", result[0].name)
    }

    @Test
    fun findsNameWithDifferentWordForms() {
        val result = ContactNameMatcher.findMatches("Ивана Иванова", contacts)

        assertEquals(1, result.size)
        assertEquals("Иван Иванов", result[0].name)
    }

    @Test
    fun findsNameWithMinorPronunciationError() {
        val result = ContactNameMatcher.findMatches("Александр Смирноф", contacts)

        assertEquals(1, result.size)
        assertEquals("Александр Смирнов", result[0].name)
    }

    @Test
    fun returnsEmptyListForUnknownName() {
        val result = ContactNameMatcher.findMatches("Василий Кузнецов", contacts)

        assertTrue(result.isEmpty())
    }

    @Test
    fun returnsEmptyListForEmptyName() {
        val result = ContactNameMatcher.findMatches("", contacts)

        assertTrue(result.isEmpty())
    }

    @Test
    fun normalizesRussianPhoneNumberStartingWithEight() {
        assertEquals(
            "79991234567",
            ContactNameMatcher.normalizePhone("8 (999) 123-45-67")
        )
    }

    @Test
    fun keepsPhoneNumberStartingWithSeven() {
        assertEquals(
            "79991234567",
            ContactNameMatcher.normalizePhone("+7 (999) 123-45-67")
        )
    }

    @Test
    fun removesNonDigitCharacters() {
        assertEquals(
            "123456789",
            ContactNameMatcher.normalizePhone("+1 (234) 567-89")
        )
    }
}
