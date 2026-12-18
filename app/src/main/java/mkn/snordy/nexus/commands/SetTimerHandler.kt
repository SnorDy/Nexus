package mkn.snordy.nexus.commands

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock

class SetTimerHandler(
    private val context: Context
) : CommandHandler {

    override val intentName = "set_timer"

    override suspend fun handle(intent: NexusIntent): CommandResult {
        val durationText = intent.slots["duration"] as? String
            ?: return CommandResult.Failure("Не понял продолжительность таймера.")

        val durationSeconds = RussianDurationParser.parse(durationText)
            ?: return CommandResult.Failure("Не понял продолжительность таймера.")

        val timerIntent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, durationSeconds)
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            putExtra(AlarmClock.EXTRA_MESSAGE, "Nexus")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        return try {
            context.startActivity(timerIntent)
            CommandResult.Success("Таймер запущен.")
        } catch (e: Exception) {
            CommandResult.Failure("Не удалось запустить таймер.")
        }
    }
}
