package mkn.snordy.nexus.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mkn.snordy.nexus.data.remote.SupabaseClientProvider

sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState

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

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}