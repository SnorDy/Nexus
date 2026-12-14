package mkn.snordy.nexus.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.functions.functions
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mkn.snordy.nexus.data.remote.DeviceRegistration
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

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()
    private val supabase = SupabaseClientProvider.client
    private val deviceRegistration = DeviceRegistration(supabase)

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

    fun testEdgeFunction() {
        viewModelScope.launch {
            try {
                val response = supabase.functions.invoke(
                    function = "send-notification"
                )

                Log.d("NexusFunction", response.bodyAsText())

            } catch (e: Exception) {
                Log.e("NexusFunction", "Ошибка вызова функции", e)
            }
        }
    }

    fun checkSession() {
        viewModelScope.launch {
            _authState.value = AuthState.CheckingSession

            try {
                val session = supabase.auth.currentSessionOrNull()

                if (session != null) {
                    registerCurrentDevice()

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
                    deviceRegistration.unregister(userId)
                }
                supabase.auth.signOut()

                _authState.value = AuthState.Idle

            } catch (e: Exception) {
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