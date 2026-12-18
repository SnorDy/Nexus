package mkn.snordy.nexus.commands

object RussianDurationParser {

    fun parse(text: String): Int? {
        val words = text.lowercase()
            .replace('ё', 'е')
            .trim()
            .split(Regex("\\s+"))

        var totalSeconds = 0
        var index = 0
        var foundTime = false

        while (index < words.size) {
            val numberWords = mutableListOf<String>()

            while (
                index < words.size &&
                words[index] !in listOf(
                    "час", "часа", "часов",
                    "минута", "минуты", "минут","минуту",
                    "секунда", "секунды", "секунд","секунду"
                )
            ) {
                numberWords.add(words[index])
                index++
            }

            val number = RussianNumberParser.parse(numberWords)
                ?: return null

            if (index >= words.size) return null

            when (words[index]) {
                "час", "часа", "часов" -> {
                    totalSeconds += number * 3600
                }

                "минута", "минуты", "минут", "минуту" -> {
                    totalSeconds += number * 60
                }

                "секунда", "секунды", "секунд", "секунду" -> {
                    totalSeconds += number
                }

                else -> return null
            }

            foundTime = true
            index++
        }

        return if (foundTime && totalSeconds > 0) {
            totalSeconds
        } else {
            null
        }
    }
}
