package mkn.snordy.nexus.data.notes

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import io.github.jan.supabase.auth.auth
import mkn.snordy.nexus.data.remote.NoteRemoteRepository
import mkn.snordy.nexus.data.remote.SupabaseClientProvider
import mkn.snordy.nexus.data.notes.DatabaseProvider

class NoteSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val supabase = SupabaseClientProvider.client

            val userId = supabase.auth.currentSessionOrNull()
                ?.user
                ?.id

            if (userId == null) {
                Log.d("NexusSync", "Нет авторизованного пользователя")
                return Result.success()
            }

            val noteRepository = NoteRepository(
                DatabaseProvider.getDatabase(applicationContext).noteDao()
            )

            val remoteRepository = NoteRemoteRepository(supabase)

            noteRepository.syncLocalNotes(userId, remoteRepository)

            Log.d("NexusSync", "Фоновая синхронизация завершена")

            Result.success()

        } catch (e: Exception) {
            Log.e("NexusSync", "Ошибка фоновой синхронизации", e)
            Result.retry()
        }
    }
}
