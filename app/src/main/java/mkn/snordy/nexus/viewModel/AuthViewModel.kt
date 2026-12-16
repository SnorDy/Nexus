package mkn.snordy.nexus.viewModel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.functions.functions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import mkn.snordy.nexus.data.notes.DatabaseProvider
import mkn.snordy.nexus.data.notes.NoteRepository
import mkn.snordy.nexus.data.remote.DeviceRegistration
import mkn.snordy.nexus.data.remote.NoteRemoteRepository
import mkn.snordy.nexus.data.remote.SupabaseClientProvider

sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState
    data object CheckingSession : AuthState

    data class Success(
        val userName: String,
        val email: String?
    ) : AuthState

    data class EmailConfirmation(
        val email: String
    ) : AuthState

    data class Error(
        val message: String
    ) : AuthState
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    private val supabase = SupabaseClientProvider.client
    private val deviceRegistration = DeviceRegistration(supabase)

    private val noteRepository = NoteRepository(
        DatabaseProvider.getDatabase(application).noteDao()
    )

    private val noteRemoteRepository = NoteRemoteRepository(supabase)

    private suspend fun syncNotes(userId: String): Boolean {
        return try {
            noteRepository.syncLocalNotes(userId, noteRemoteRepository)
            Log.d("NexusSync", "Заметки успешно синхронизированы")
            true
        } catch (e: Exception) {
            Log.e("NexusSync", "Ошибка синхронизации заметок", e)
            sendEvent(
                type = "SYNC_FAILED",
                title = "Nexus",
                body = "Не удалось синхронизировать заметки. Проверьте подключение к интернету."
            )
            false
        }
    }

    private suspend fun registerCurrentDevice() {
        try {
            val userId = supabase.auth.currentSessionOrNull()
                ?.user
                ?.id
                ?: return

            deviceRegistration.register(userId)

            Log.d("NexusDevice", "Устройство зарегистрировано")
        } catch (e: Exception) {
            Log.e("NexusDevice", "Ошибка регистрации устройства", e)
        }
    }

    private suspend fun sendEvent(
        type: String,
        title: String,
        body: String
    ) {
        try {
            supabase.functions.invoke(
                function = "send-notification",
                body = buildJsonObject {
                    put("type", JsonPrimitive(type))
                    put("title", JsonPrimitive(title))
                    put("body", JsonPrimitive(body))
                    put("target", JsonPrimitive("main"))
                }
            )

            Log.d("NexusNotification", "Отправлено событие: $type")
        } catch (e: Exception) {
            Log.e("NexusNotification", "Ошибка отправки события: $type", e)
        }
    }

    fun checkSession() {
        viewModelScope.launch {
            _authState.value = AuthState.CheckingSession

            try {
                val session = supabase.auth.currentSessionOrNull()

                if (session != null) {
                    registerCurrentDevice()

                    val userId = session.user?.id

                    if (userId != null) {
                        syncNotes(userId)
                    }

                    val email = session.user?.email

                    _authState.value = AuthState.Success(
                        userName = email?.substringBefore("@")
                            ?: "Пользователь",
                        email = email
                    )
                } else {
                    _authState.value = AuthState.Idle
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(
                    e.message ?: "Не удалось восстановить сессию"
                )
            }
        }
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                supabase.auth.signUpWith(Email) {
                    this.email = email.trim()
                    this.password = password
                }

                _authState.value =
                    AuthState.EmailConfirmation(email.trim())

            } catch (e: Exception) {
                _authState.value = AuthState.Error(
                    e.message ?: "Ошибка регистрации"
                )
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                supabase.auth.signInWith(Email) {
                    this.email = email.trim()
                    this.password = password
                }

                registerCurrentDevice()

                val userId = supabase.auth.currentSessionOrNull()
                    ?.user
                    ?.id

                if (userId != null) {
                    sendEvent(
                        type = "NEW_DEVICE",
                        title = "Nexus",
                        body = "Выполнен вход в аккаунт"
                    )

                    val syncSuccessful = syncNotes(userId)

                    if (syncSuccessful) {
                        sendEvent(
                            type = "SYNC_COMPLETED",
                            title = "Nexus",
                            body = "Заметки успешно синхронизированы"
                        )
                    }
                }

                _authState.value = AuthState.Success(
                    userName = email.substringBefore("@"),
                    email = email
                )

            } catch (e: Exception) {
                _authState.value = AuthState.Error(
                    e.message ?: "Ошибка авторизации"
                )
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                val userId = supabase.auth.currentSessionOrNull()
                    ?.user
                    ?.id

                if (userId != null) {
                    syncNotes(userId)
                    deviceRegistration.unregister(userId)
                }

                supabase.auth.signOut()
                _authState.value = AuthState.Idle

            } catch (e: Exception) {
                Log.e("NexusAuth", "Ошибка при выходе из аккаунта", e)

                _authState.value = AuthState.Error(
                    e.message ?: "Не удалось выйти из аккаунта"
                )
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
