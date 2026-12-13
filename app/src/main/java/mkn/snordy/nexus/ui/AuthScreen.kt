
package mkn.snordy.nexus.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import mkn.snordy.nexus.viewModel.AuthState
import mkn.snordy.nexus.viewModel.AuthViewModel

@Composable
fun AuthScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    val authState by viewModel.authState.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (val state = authState) {

                AuthState.Idle -> {
                    Text(
                        text = if (isRegister) "Регистрация"
                        else "Авторизация",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Пароль") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (isRegister) {
                                viewModel.signUp(email, password)
                            } else {
                                viewModel.signIn(email, password)
                            }
                        },
                        enabled = email.isNotBlank() &&
                                password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (isRegister) "Зарегистрироваться"
                            else "Войти"
                        )
                    }

                    TextButton(
                        onClick = {
                            isRegister = !isRegister
                            viewModel.resetState()
                        }
                    ) {
                        Text(
                            if (isRegister)
                                "Уже есть аккаунт? Войти"
                            else
                                "Нет аккаунта? Зарегистрироваться"
                        )
                    }

                    TextButton(onClick = onBack) {
                        Text("Отмена")
                    }
                }

                AuthState.Loading -> {
                    CircularProgressIndicator()
                    Text("Подождите...")
                }

                is AuthState.EmailConfirmation -> {
                    Text(
                        "Проверьте почту",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text(
                        "Мы отправили письмо для подтверждения " +
                                "адреса ${state.email}. " +
                                "Перейдите по ссылке в письме, " +
                                "а затем вернитесь сюда и войдите."
                    )

                    Button(
                        onClick = {
                            viewModel.resetState()
                            isRegister = false
                        }
                    ) {
                        Text("Перейти ко входу")
                    }
                }

                is AuthState.Success -> {
                    Text(
                        "Привет, ${state.userName}!",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Button(onClick = onBack) {
                        Text("Продолжить")
                    }
                }
                is AuthState.CheckingSession -> {
                    CircularProgressIndicator()
                    Text("Проверка авторизации...")
                }

                is AuthState.Error -> {
                    Text(
                        text = "Ошибка: ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(
                        onClick = {
                            viewModel.resetState()
                        }
                    ) {
                        Text("Назад")
                    }
                }
            }
        }
    }
}
