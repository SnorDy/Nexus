package mkn.snordy.nexus.commands

class RuleBasedIntentParser : IntentParser {

    private class Rule(val intent: String, val regex: Regex, val slotNames: List<String>)

    private val rules: List<Rule> = listOf(
        Rule(
            intent = "create_note",
            regex = Regex(
                "^(?:пожалуйста\\s+)?(?:создай|создать|сделай|сделать|запиши|напиши|записать|добавь|добавить)\\s+(?:мне\\s+)?заметку$|" +
                        "^(?:сохрани|сохранить)\\s+(?:мне\\s+)?мысль$"
            ),
            slotNames = emptyList()
        ),
        Rule(
            intent = "call_contact",
            regex = Regex(
                "^(?:пожалуйста\\s+)?(?:позвони|набери|вызови)\\s+(.+)$"
            ),
            slotNames = listOf("contact")
        ),
        Rule(
            intent = "show_capabilities",
            regex = Regex(
                "^(?:пожалуйста\\s+)?(?:что\\s+ты\\s+умеешь|что\\s+умеет\\s+нексус|какие\\s+у\\s+тебя\\s+возможности)$"
            ),
            slotNames = emptyList()
        ),
        Rule(
            intent = "get_time",
            regex = Regex(
                "^(?:пожалуйста\\s+)?(?:сколько\\s+времени|который\\s+час|сколько\\s+сейчас\\s+времени|сколько\\s+время)$"
            ),
            slotNames = emptyList()
        ),
        Rule(
            intent = "set_alarm",
            regex = Regex(
                "^(?:пожалуйста\\s+)?(?:поставь|установи|создай)\\s+будильник\\s+на\\s+(.+)$"
            ),
            slotNames = listOf("time")
        ),
        Rule(
            intent = "set_timer",
            regex = Regex(
                "^(?:пожалуйста\\s+)?(?:поставь|установи|запусти)\\s+таймер\\s+на\\s+(.+)$"
            ),
            slotNames = listOf("duration")
        ),

        // "открой ютуб", "запусти приложение телеграм", "пожалуйста открой камеру"
        Rule(
            intent = "open_app",
            regex = Regex("^(?:пожалуйста\\s+)?(?:открой|открыть|запусти|запустить)\\s+(?:приложение\\s+)?(.+)$"),
            slotNames = listOf("app"),
        ),
    )

    override suspend fun parse(text: String): NexusIntent? {
        val t = normalizeRu(text)
        if (t.isEmpty()) return null

        for (rule in rules) {
            val m = rule.regex.matchEntire(t) ?: continue
            val slots =
                rule.slotNames.mapIndexed { i, name -> name to m.groupValues[i + 1].trim() }.toMap()
            return NexusIntent(name = rule.intent, slots = slots, rawText = text)
        }
        return null
    }
}
