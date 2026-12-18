package mkn.snordy.nexus.commands

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.util.Log

object RussianTimeParser {

    fun parse(text: String): Pair<Int, Int>? {
        val normalized = text.lowercase()
            .replace('ё', 'е')
            .trim()

        val digits = Regex("""^(\d{1,2})[: ](\d{1,2})$""")
            .matchEntire(normalized)

        if (digits != null) {
            val hour = digits.groupValues[1].toInt()
            val minute = digits.groupValues[2].toInt()

            return if (hour in 0..23 && minute in 0..59) {
                hour to minute
            } else null
        }

        val words = normalized.split(Regex("\\s+"))

        val period = words.lastOrNull()?.let {
            when (it) {
                "утра", "утром" -> "morning"
                "дня", "днем" -> "day"
                "вечера", "вечером" -> "evening"
                "ночи", "ночью" -> "night"
                else -> null
            }
        }

        val timeWords = if (period != null) {
            words.dropLast(1)
        } else {
            words
        }

        if (timeWords.isEmpty()) return null

        val twoWordHour = if (timeWords.size >= 2) {
            RussianNumberParser.parse(timeWords.take(2))
        } else null

        val hour: Int
        val minuteWords: List<String>

        if (twoWordHour != null && twoWordHour in 10..23) {
            hour = twoWordHour
            minuteWords = timeWords.drop(2)
        } else {
            hour = RussianNumberParser.parse(timeWords.take(1))
                ?: return null
            minuteWords = timeWords.drop(1)
        }

        val minute = if (minuteWords.isEmpty()) {
            if (period == null) return null
            0
        } else {
            RussianNumberParser.parse(minuteWords) ?: return null
        }

        if (hour !in 0..23 || minute !in 0..59) return null


        val convertedHour = when (period) {
            "morning" -> if (hour == 12) 0 else hour

            "day" -> if (hour in 1..11) hour + 12 else hour

            "evening" -> if (hour in 1..11) hour + 12 else hour

            "night" -> when {
                hour == 12 -> 0
                hour in 6..11 -> hour + 12
                else -> hour
            }

            else -> hour
        }

        return convertedHour to minute
    }
}


class SetAlarmHandler(
    private val context: Context
) : CommandHandler {

    override val intentName = "set_alarm"


    override suspend fun handle(intent: NexusIntent): CommandResult {
        val time = intent.slots["time"]
            ?: return CommandResult.Failure("Не понял время.")

        val parsedTime = RussianTimeParser.parse(time)
            ?: return CommandResult.Failure("Не понял время.")

        val (hour, minute) = parsedTime

        val alarmIntent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return try {
            context.startActivity(alarmIntent)
            CommandResult.Success("Будильник поставлен.")
        } catch (e: Exception) {
            Log.e("SetAlarmHandler", "Ошибка установки будильника", e)
            CommandResult.Failure("Не удалось установить будильник.")
        }
    }

}
