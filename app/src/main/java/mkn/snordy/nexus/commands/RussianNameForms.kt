package mkn.snordy.nexus.commands

object RussianNameForms {

    fun getForms(name: String): Set<String> {
        val normalized = normalizeRu(name)

        if (normalized.isBlank()) return emptySet()

        val forms = mutableSetOf(normalized)

        when {
            normalized.endsWith("ия") -> {
                val stem = normalized.dropLast(1)
                forms.add(stem + "ю")
                forms.add(stem + "и")
            }

            normalized.endsWith("а") -> {
                val stem = normalized.dropLast(1)
                forms.add(stem + "у")
                forms.add(stem + "е")
                forms.add(stem + "и")
            }

            normalized.endsWith("я") -> {
                val stem = normalized.dropLast(1)
                forms.add(stem + "ю")
                forms.add(stem + "е")
                forms.add(stem + "и")
            }

            normalized.endsWith("й") -> {
                val stem = normalized.dropLast(1)
                forms.add(stem + "я")
                forms.add(stem + "ю")
            }

            normalized.endsWith("ь") -> {
                val stem = normalized.dropLast(1)
                forms.add(stem + "я")
                forms.add(stem + "ю")
            }

            else -> {
                forms.add(normalized + "а")
                forms.add(normalized + "у")
            }
        }

        return forms
    }
}
