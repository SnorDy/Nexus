package mkn.snordy.nexus.ui.functionscreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import mkn.snordy.nexus.ui.components.NexusCard
import mkn.snordy.nexus.ui.theme.NexusBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FunctionsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NexusBackground,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        text = "Возможности Nexus",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FunctionCard(
                    title = "Приложения",
                    description = "Nexus умеет открывать установленные приложения.",
                    examples = listOf(
                        "«Нексус, открой Telegram»",
                        "«Нексус, запусти YouTube»"
                    )
                )
            }

            item {
                FunctionCard(
                    title = "Заметки",
                    description = "Создавай заметки голосом и сохраняй их.",
                    examples = listOf(
                        "«Нексус, создай заметку»"
                    )
                )
            }

            item {
                FunctionCard(
                    title = "Звонки",
                    description = "Nexus может находить контакты и звонить им.",
                    examples = listOf(
                        "«Нексус, позвони маме»"
                    )
                )
            }

            item {
                FunctionCard(
                    title = "Будильники",
                    description = "Устанавливай будильники на нужное время.",
                    examples = listOf(
                        "«Нексус, поставь будильник на восемь утра»"
                    )
                )
            }

            item {
                FunctionCard(
                    title = "Таймеры",
                    description = "Запускай таймеры на нужную продолжительность.",
                    examples = listOf(
                        "«Нексус, поставь таймер на пять минут»",
                        "«Нексус, поставь таймер на тридцать секунд»"
                    )
                )
            }

            item {
                FunctionCard(
                    title = "Текущее время",
                    description = "Узнавай, который сейчас час.",
                    examples = listOf(
                        "«Нексус, который час?»",
                        "«Нексус, сколько сейчас времени?»"
                    )
                )
            }

            item {
                FunctionCard(
                    title = "Аккаунт и синхронизация",
                    description = "Создай аккаунт Nexus, чтобы синхронизировать свои заметки и получать к ним доступ с разных устройств.",
                    examples = listOf(
                        "Синхронизация заметок между устройствами",
                        "Хранение заметок в привязке к аккаунту",
                    )
                )
            }

            item {
                FunctionCard(
                    title = "Помощь",
                    description = "Nexus может рассказать о своих возможностях.",
                    examples = listOf(
                        "«Нексус, что ты умеешь?»"
                    )
                )
            }
        }
    }
}

@Composable
private fun FunctionCard(
    title: String,
    description: String,
    examples: List<String>
) {
    NexusCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            examples.forEach { example ->
                Text(
                    text = "• $example",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
