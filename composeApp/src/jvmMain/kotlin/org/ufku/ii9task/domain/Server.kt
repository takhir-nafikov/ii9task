package org.ufku.ii9task.domain

import ai.z.openapi.ZaiClient
import ai.z.openapi.service.model.ChatCompletionCreateParams
import ai.z.openapi.service.model.ChatCompletionResponse
import ai.z.openapi.service.model.ChatMessage
import ai.z.openapi.service.model.ChatMessageRole
import ai.z.openapi.service.model.ChatThinking
import ai.z.openapi.service.model.ChatThinkingType
import androidx.compose.runtime.remember
import io.github.cdimascio.dotenv.dotenv
import kotlinx.coroutines.Dispatchers
import org.ufku.ii9task.readMessagesFromFile
import org.ufku.ii9task.toJson
import org.ufku.ii9task.toOriginal
import org.ufku.ii9task.writeMessagesToFile
import java.io.File
import java.util.concurrent.TimeUnit

class Server() {
    private val apiKey = dotenv().get("API_KEY")


    private val zaiClient: ZaiClient = ZaiClient.builder()
        .apiKey(apiKey)
        .baseUrl("https://api.z.ai/api/coding/paas/v4/")
        .enableTokenCache()
        .tokenExpire(3600000) // 1 hour
        .connectionPool(10, 5, TimeUnit.MINUTES)
        .build()

    private val systemMessage = ChatMessage.builder()
        .role(ChatMessageRole.SYSTEM.value())
        .content("Ты поддерживаешь пользователя")
        .build()

    private val history: MutableList<ChatMessage> by lazy {
        val result = mutableListOf<ChatMessage>()
        val users = readMessagesFromFile(File("messages.json"))
        result.add(systemMessage)
        users.forEach {
            result.add(it.toOriginal())
        }
        result
    }

    fun invokeRequest(userText: String): String {
        val userMessage = createUserMessage(userText)
        saveMessage(userMessage)

        val request = createUserRequest()
        val response: ChatCompletionResponse = zaiClient.chat().createChatCompletion(request)

        return if (response.isSuccess) {
            val text = (response.data.choices[0].message.content) as? String ?: ""

            val message = createAssistantMessage(text)
            history.add(message)

            text
        } else {
            response.msg
        }
    }

    private fun createUserRequest() : ChatCompletionCreateParams {
        return ChatCompletionCreateParams.builder()
            .model("glm-4.6")
            .messages(history)
            .temperature(0.9f)
            .maxTokens(1024)
            .thinking(ChatThinking.builder().type(ChatThinkingType.DISABLED.value()).build())
            .build()
    }

    private fun createUserMessage(userText: String) : ChatMessage {
        return ChatMessage.builder()
            .role(ChatMessageRole.USER.value())
            .content(userText)
            .build()
    }

    private fun createAssistantMessage(aText: String) : ChatMessage {
        return ChatMessage.builder()
            .role(ChatMessageRole.ASSISTANT.value())
            .content(aText)
            .build()
    }

    private fun saveMessage(message: ChatMessage) {
        history.add(message)
    }

    fun saveToFile() {
        val saveList = history.filter { it.role != ChatMessageRole.SYSTEM.value() }.map { it.toJson() }
        writeMessagesToFile(saveList, File("messages.json"))
    }
}