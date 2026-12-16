package mkn.snordy.nexus.data.remote

import com.google.firebase.messaging.FirebaseMessaging
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

class NoteRemoteRepository(
    private val supabase: SupabaseClient = SupabaseClientProvider.client
) {

    suspend fun uploadNote(note: RemoteNote) {
        supabase.from("notes").upsert(note)
    }

    suspend fun getNotes(userId: String): List<RemoteNote> {
        return supabase.from("notes").select {
            filter {
                eq("user_id", userId)
            }
        }.decodeList<RemoteNote>()
    }

    suspend fun notifyNotesChanged() {
        val token = FirebaseMessaging.getInstance().token.await()

        supabase.functions.invoke(
            function = "send-notification",
            body = buildJsonObject {
                put("type", JsonPrimitive("NOTES_CHANGED"))
                put("title", JsonPrimitive("Nexus"))
                put(
                    "body",
                    JsonPrimitive("Заметки обновлены на другом устройстве")
                )
                put("target", JsonPrimitive("notes"))
                put("excludeToken", JsonPrimitive(token))
            }
        )
    }
}
