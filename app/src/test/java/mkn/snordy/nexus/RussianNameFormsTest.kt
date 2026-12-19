package mkn.snordy.nexus

import mkn.snordy.nexus.commands.RussianNameForms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RussianNameFormsTest {

    @Test
    fun returnsEmptySetForEmptyName() {
        assertTrue(RussianNameForms.getForms("").isEmpty())
        assertTrue(RussianNameForms.getForms("   ").isEmpty())
    }

    @Test
    fun generatesFormsForNameEndingWithA() {
        val forms = RussianNameForms.getForms("Анна")

        assertEquals(
            setOf("анна", "анну", "анне",  "анни"),
            forms
        )
    }

    @Test
    fun generatesFormsForNameEndingWithYa() {
        val forms = RussianNameForms.getForms("Мария")

        assertEquals(
            setOf("мария", "марию", "марии"),
            forms
        )
    }

    @Test
    fun generatesFormsForNameEndingWithYaSoft() {
        val forms = RussianNameForms.getForms("Наталья")

        assertEquals(
            setOf("наталья", "наталью", "наталье", "натальи"),
            forms
        )
    }

    @Test
    fun generatesFormsForNameEndingWithY() {
        val forms = RussianNameForms.getForms("Андрей")

        assertEquals(
            setOf("андрей", "андрея", "андрею"),
            forms
        )
    }

    @Test
    fun generatesFormsForNameEndingWithSoftSign() {
        val forms = RussianNameForms.getForms("Игорь")

        assertEquals(
            setOf("игорь", "игоря", "игорю"),
            forms
        )
    }

    @Test
    fun generatesFormsForNameEndingWithConsonant() {
        val forms = RussianNameForms.getForms("Иван")

        assertEquals(
            setOf("иван", "ивана", "ивану"),
            forms
        )
    }
}
