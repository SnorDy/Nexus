package mkn.snordy.nexus.commands

class ShowFunctionHandler : CommandHandler {

    override val intentName = "show_capabilities"

    override suspend fun handle(intent: NexusIntent): CommandResult {
        return CommandResult.Success(
            "Я умею открывать приложения, создавать заметки, " +
                    "звонить контактам, устанавливать будильники и таймеры, " +
                    "а также сообщать текущее время. В дальнейшем у меня появятся и другие функции."
        )
    }
}
