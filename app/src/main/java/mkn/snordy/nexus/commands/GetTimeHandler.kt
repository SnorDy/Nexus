package mkn.snordy.nexus.commands

import android.util.Log
import java.time.LocalTime

class GetTimeHandler : CommandHandler {

    override val intentName = "get_time"

    override suspend fun handle(intent: NexusIntent): CommandResult {
        val time = LocalTime.now()

        val hour = time.hour
        val minute = time.minute

        val hourText = when {
            hour % 10 == 1 && hour % 100 != 11 -> "час"
            (hour % 10 in 2..4 && hour % 100 !in 12..14) -> "часа"
            else -> "часов"
        }

        val minuteText = when {
            minute % 10 == 1 && minute % 100 != 11 -> "минута"
            minute % 10 in 2..4 && minute % 100 !in 12..14 -> "минуты"
            else -> "минут"
        }

        val message = when {
            minute == 0 -> "Сейчас $hour $hourText ровно."
            else -> "Сейчас $hour $hourText $minute $minuteText."
        }
        Log.d("NexusTime", "hour=$hour, minute=$minute, message=$message")

        return CommandResult.Success(message)
    }
}