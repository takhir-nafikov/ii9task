package org.ufku.ii9task

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.ui.tooling.preview.Preview

import org.ufku.ii9task.domain.Server

@Composable
@Preview
fun App() {
    MaterialTheme {
        val server = Server()
        var inputText by remember { mutableStateOf("") }
        var responseText by remember { mutableStateOf("Ответ сервера появится здесь") }
        var isLoading by remember { mutableStateOf(false) }

        val scope = rememberCoroutineScope()


        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                // Ввод и действия
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Введите сообщение") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    withContext(Dispatchers.IO) {
                                        val answer = server.invokeRequest(inputText)
                                        withContext(Dispatchers.Main) {
                                            responseText = answer
                                            isLoading = false
                                        }
                                    }
                                }
                            },
                            enabled = inputText.isNotBlank() && !isLoading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isLoading) "Отправка..." else "Отправить")
                        }

                        // Вторая кнопка
                        Button(
                            onClick = {
                                server.saveToFile()
                            },
                            enabled = !isLoading,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Сохранить")
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                // Блок ответа
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopStart
                ) {
                    Text(
                        text = responseText,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

    }
}