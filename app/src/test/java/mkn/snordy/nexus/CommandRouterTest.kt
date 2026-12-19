package mkn.snordy.nexus

import mkn.snordy.nexus.commands.CommandHandler
import mkn.snordy.nexus.commands.CommandResult
import mkn.snordy.nexus.commands.CommandRouter
import mkn.snordy.nexus.commands.IntentParser
import mkn.snordy.nexus.commands.NexusIntent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CommandRouterTest {

    private val testIntent = NexusIntent(
        name = "test_command",
        slots = mapOf("value" to "hello"),
        rawText = "тестовая команда"
    )

    private class TestHandler(
        override val intentName: String,
        private val result: CommandResult
    ) : CommandHandler {
        var receivedIntent: NexusIntent? = null

        override suspend fun handle(intent: NexusIntent): CommandResult {
            receivedIntent = intent
            return result
        }
    }

    @Test
    fun sendsIntentToCorrectHandler() = runBlocking {
        val expected = CommandResult.Success("Готово")
        val handler = TestHandler("test_command", expected)

        val router = CommandRouter(
            parsers = listOf(IntentParser { testIntent }),
            handlers = listOf(handler)
        )

        val result = router.process("тестовая команда")

        assertEquals(expected, result)
        assertEquals(testIntent, handler.receivedIntent)
    }

    @Test
    fun returnsFailureWhenNoParserRecognizesCommand() = runBlocking {
        val router = CommandRouter(
            parsers = listOf(IntentParser { null }),
            handlers = emptyList()
        )

        val result = router.process("неизвестная команда")

        assertEquals(
            CommandResult.Failure("Не понял команду: «неизвестная команда»"),
            result
        )
    }

    @Test
    fun returnsFailureWhenHandlerIsMissing() = runBlocking {
        val router = CommandRouter(
            parsers = listOf(IntentParser { testIntent }),
            handlers = emptyList()
        )

        val result = router.process("тестовая команда")

        assertEquals(
            CommandResult.Failure("Пока не умею: test_command"),
            result
        )
    }


    @Test
    fun rethrowsCancellationException() {
        val handler = object : CommandHandler {
            override val intentName = "test_command"

            override suspend fun handle(intent: NexusIntent): CommandResult {
                throw CancellationException("Cancelled")
            }
        }

        val router = CommandRouter(
            parsers = listOf(IntentParser { testIntent }),
            handlers = listOf(handler)
        )

        assertThrows(CancellationException::class.java) {
            runBlocking {
                router.process("тестовая команда")
            }
        }
    }
}
