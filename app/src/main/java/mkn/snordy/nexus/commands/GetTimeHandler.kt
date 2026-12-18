package mkn.snordy.nexus.commands

import java.time.LocalTime
import java.time.format.DateTimeFormatter

class GetTimeHandler : CommandHandler {

    override val intentName = "get_time"

    override suspend fun handle(intent: NexusIntent): CommandResult {
        val time = LocalTime.now()

        val hour = time.hour
        val minute = time.minute

        val message = when {
            minute == 0 -> "Сейчас $hour часов ровно."
            minute == 1 -> "Сейчас $hour час $minute минута."
            minute in 2..4 -> "Сейчас $hour часа $minute минуты."
            else -> "Сейчас $hour часов $minute минут."
        }

        return CommandResult.Success(message)
    }
}
