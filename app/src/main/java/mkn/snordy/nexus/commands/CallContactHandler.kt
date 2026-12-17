package mkn.snordy.nexus.commands

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import mkn.snordy.nexus.NexusState
import mkn.snordy.nexus.commands.ContactNameMatcher.normalizePhone

class CallContactHandler(
    private val context: Context
) : CommandHandler {

    override val intentName = "call_contact"
    private var pendingContacts: List<PhoneContact> = emptyList()
    val isWaitingForClarification: Boolean
        get() = pendingContacts.isNotEmpty()

    override suspend fun handle(intent: NexusIntent): CommandResult {
        val contactName = intent.slots["contact"]
            ?: return CommandResult.Failure("Не удалось определить имя контакта.")

        var contactsGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        var callGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED

        if (!contactsGranted || !callGranted) {
            NexusState.requestCallPermissions(contactName)

            val granted = NexusState.callPermissionResult
                .filterNotNull()
                .first()

            NexusState.clearCallPermissionRequest()

            if (!granted) {
                return CommandResult.Failure(
                    "Для звонков необходимо разрешить доступ к контактам и телефону."
                )
            }

            contactsGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED

            callGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED
        }

        if (!contactsGranted || !callGranted) {
            return CommandResult.Failure("Не все необходимые разрешения получены.")
        }

        val contacts = withContext(Dispatchers.IO) {
            ContactNameMatcher.getContacts(context)
        }
        Log.d("ContactSearch", "Ищу контакт: $contactName")
        Log.d("ContactSearch", "Все контакты: ${contacts.map { it.name }.distinct()}")

        val matches = ContactNameMatcher.findMatches(contactName, contacts)

        Log.d(
            "ContactSearch",
            "Результаты поиска: ${matches.map { it.name }}, ${matches.map { it.number }}"
        )

        if (matches.isEmpty()) {
            return CommandResult.Failure("Контакт $contactName не найден.")
        }

        if (matches.size > 1) {
            pendingContacts = matches.distinctBy {
                normalizePhone(it.number)
            }

            val names = pendingContacts
                .map { it.name }
                .distinct()

            return CommandResult.NeedsClarification(
                "Нашел несколько контактов: ${names.joinToString(", ")}. Кому позвонить?"
            )
        }


        val contact = matches.first()

        val callIntent = Intent(
            Intent.ACTION_CALL,
            Uri.fromParts("tel", contact.number, null)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        context.startActivity(callIntent)

        return CommandResult.Success("Звоню ${contact.name}.")
    }


    fun handleClarification(answer: String): CommandResult {
        if (pendingContacts.isEmpty()) {
            return CommandResult.Failure("Нет контактов для уточнения.")
        }

        val normalizedAnswer = normalizeRu(answer).split(" ").filter { it.isNotBlank() }

        val exactMatches = pendingContacts.filter { contact ->
            val contactWords = normalizeRu(contact.name)
                .split(" ")
                .filter { it.isNotBlank() }

            normalizedAnswer.size == contactWords.size &&
                    normalizedAnswer.zip(contactWords).all { (answerWord, contactWord) ->
                        answerWord in RussianNameForms.getForms(contactWord)
                    }
        }

        if (exactMatches.size == 1) {
            pendingContacts = emptyList()

            val contact = exactMatches.first()
            return CommandResult.Success("Звоню ${contact.name}.")
        }

        Log.d("TEST CALL", exactMatches.toString())

        if (exactMatches.size > 1) {
            pendingContacts = exactMatches

            return CommandResult.NeedsClarification(
                "Нашел несколько совпадений: ${
                    exactMatches.map { it.name }.distinct().joinToString(", ")
                }. Уточни еще раз."
            )
        }

        val matches = ContactNameMatcher.findMatches(answer, pendingContacts)

        if (matches.isEmpty()) {
            return CommandResult.NeedsClarification(
                "Не удалось определить контакт. Повтори, пожалуйста."
            )
        }

        pendingContacts = matches

        return CommandResult.NeedsClarification(
            "Уточни, пожалуйста: ${matches.map { it.name }.distinct().joinToString(", ")}."
        )
    }

    fun cancelClarification() {
        pendingContacts = emptyList()
    }

}
