package mkn.snordy.nexus.commands

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import mkn.snordy.nexus.WakeWordMatcher

data class PhoneContact(
    val name: String,
    val number: String
)

object ContactNameMatcher {

    fun findMatches(
        spokenName: String,
        contacts: List<PhoneContact>
    ): List<PhoneContact> {

        val spokenWords = normalizeRu(spokenName)
            .split(" ")
            .filter { it.isNotBlank() }

        if (spokenWords.isEmpty()) return emptyList()

        val matches = mutableListOf<Pair<PhoneContact, Int>>()

        for (contact in contacts) {
            val contactWords = normalizeRu(contact.name)
                .split(" ")
                .filter { it.isNotBlank() }

            if (contactWords.isEmpty()) continue

            val exactFormMatch =
                spokenWords.size == contactWords.size &&
                        spokenWords.zip(contactWords).all { (spokenWord, contactWord) ->
                            spokenWord in RussianNameForms.getForms(contactWord)
                        }

            if (exactFormMatch) {
                matches.add(contact to 0)
                continue
            }

            val availableWords = contactWords.toMutableList()
            var totalDistance = 0
            var isMatch = true

            for (spokenWord in spokenWords) {
                var bestWordIndex = -1
                var bestDistance = Int.MAX_VALUE

                for (i in availableWords.indices) {
                    val forms = RussianNameForms.getForms(availableWords[i])

                    val distance = if (spokenWord in forms) {
                        0
                    } else {
                        forms.minOf { form ->
                            WakeWordMatcher.lev(spokenWord, form)
                        }
                    }

                    if (distance < bestDistance) {
                        bestDistance = distance
                        bestWordIndex = i
                    }
                }

                val maxDistance = if (spokenWord.length >= 6) 1 else 0

                if (bestDistance > maxDistance || bestWordIndex == -1) {
                    isMatch = false
                    break
                }

                totalDistance += bestDistance
                availableWords.removeAt(bestWordIndex)
            }

            if (isMatch) {
                matches.add(contact to totalDistance)
            }
        }

        if (matches.isEmpty()) return emptyList()

        val exactMatches = matches.filter { (contact, distance) ->
            distance == 0 &&
                    normalizeRu(contact.name) == normalizeRu(spokenName)
        }

        if (exactMatches.isNotEmpty()) {
            return exactMatches
                .map { it.first }
                .distinctBy { normalizePhone(it.number) }
        }

        val bestDistance = matches.minOf { it.second }

        return matches
            .filter { it.second == bestDistance }
            .map { it.first }
            .distinctBy { normalizePhone(it.number) }
    }

    fun normalizePhone(number: String): String {
        val digits = number.filter { it.isDigit() }

        return when {
            digits.length == 11 && digits.startsWith("8") ->
                "7" + digits.drop(1)
            digits.length == 11 && digits.startsWith("7") ->
                digits
            else -> digits
        }
    }


    fun getContacts(context: Context): List<PhoneContact> {
        val permission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        )

        if (permission != PackageManager.PERMISSION_GRANTED) {
            throw SecurityException("Нет разрешения на чтение контактов")
        }

        val contacts = mutableListOf<PhoneContact>()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )

        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )?.use { cursor ->

            val nameIndex = cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
            )

            val numberIndex = cursor.getColumnIndex(
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )

            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIndex)
                val number = cursor.getString(numberIndex)

                if (!name.isNullOrBlank() && !number.isNullOrBlank()) {
                    contacts.add(PhoneContact(name, number))
                }
            }
        }

        return contacts
    }


}
