package mkn.snordy.nexus.commands

object RussianNumberParser {

    private val units = mapOf(
        "ноль" to 0,
        "один" to 1,
        "одна" to 1,
        "одно" to 1,
        "один" to 1,
        "одна" to 1,
        "одну" to 1,
        "два" to 2,
        "пару" to 2,
        "две" to 2,
        "три" to 3,
        "четыре" to 4,
        "пять" to 5,
        "шесть" to 6,
        "семь" to 7,
        "восемь" to 8,
        "девять" to 9
    )

    private val tens = mapOf(
        "десять" to 10,
        "одиннадцать" to 11,
        "двенадцать" to 12,
        "тринадцать" to 13,
        "четырнадцать" to 14,
        "пятнадцать" to 15,
        "шестнадцать" to 16,
        "семнадцать" to 17,
        "восемнадцать" to 18,
        "девятнадцать" to 19,
        "двадцать" to 20,
        "тридцать" to 30,
        "сорок" to 40,
        "пятьдесят" to 50
    )


    fun parse(words: List<String>): Int? {
        if (words.isEmpty() || words.size > 2) return null

        if (words.size == 1) {
            return units[words[0]] ?: tens[words[0]]
        }

        if (words[0] == "ноль") {
            return units[words[1]]
        }

        val first = tens[words[0]] ?: return null
        val second = units[words[1]] ?: return null

        if (first < 20) return null

        return first + second
    }

}
