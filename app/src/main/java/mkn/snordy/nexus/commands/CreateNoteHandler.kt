package mkn.snordy.nexus.commands


import NoteCreationSession

class CreateNoteHandler(
    private val session: NoteCreationSession
) : CommandHandler {

    override val intentName = "create_note"

    override suspend fun handle(intent: NexusIntent): CommandResult {
        session.start()

        return CommandResult.Success(
            "Начинаю создание заметки."
        )
    }
}