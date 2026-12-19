package mkn.snordy.nexus

import mkn.snordy.nexus.commands.RussianNumberParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RussianNumberParserTest {

    @Test
    fun parsesSingleDigit() {
        assertEquals(5, RussianNumberParser.parse(listOf("пять")))
    }

    @Test
    fun parsesAlternativeFormsOfOne() {
        assertEquals(1, RussianNumberParser.parse(listOf("одна")))
        assertEquals(1, RussianNumberParser.parse(listOf("одну")))
        assertEquals(1, RussianNumberParser.parse(listOf("одно")))
    }

    @Test
    fun parsesTeenNumbers() {
        assertEquals(15, RussianNumberParser.parse(listOf("пятнадцать")))
        assertEquals(19, RussianNumberParser.parse(listOf("девятнадцать")))
    }

    @Test
    fun parsesTens() {
        assertEquals(20, RussianNumberParser.parse(listOf("двадцать")))
        assertEquals(50, RussianNumberParser.parse(listOf("пятьдесят")))
    }

    @Test
    fun parsesCompoundNumbers() {
        assertEquals(25, RussianNumberParser.parse(listOf("двадцать", "пять")))
        assertEquals(38, RussianNumberParser.parse(listOf("тридцать", "восемь")))
        assertEquals(49, RussianNumberParser.parse(listOf("сорок", "девять")))
    }

    @Test
    fun parsesZero() {
        assertEquals(0, RussianNumberParser.parse(listOf("ноль")))
    }

    @Test
    fun parsesPairAsTwo() {
        assertEquals(2, RussianNumberParser.parse(listOf("пару")))
    }

    @Test
    fun returnsNullForInvalidInput() {
        assertNull(RussianNumberParser.parse(emptyList()))
        assertNull(RussianNumberParser.parse(listOf("сто")))
        assertNull(RussianNumberParser.parse(listOf("двадцать", "сто")))
        assertNull(RussianNumberParser.parse(listOf("пять", "два")))
        assertNull(RussianNumberParser.parse(listOf("один", "два", "три")))
    }
}
