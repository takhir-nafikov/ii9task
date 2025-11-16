package org.ufku.ii9task

import ai.z.openapi.service.model.ChatMessage
import kotlinx.serialization.json.Json
import java.io.File
import kotlinx.serialization.Serializable

@Serializable
data class ChatMessageJson(
    val role: String,
    val message: String,
)

fun ChatMessage.toJson(): ChatMessageJson {
    return ChatMessageJson(this.role, (this.content) as? String ?: "")
}

fun readMessagesFromFile(file: File): List<ChatMessageJson> {
    val json = file.readText()
    return if (json.isEmpty()) {
        listOf()
    } else {
        Json.decodeFromString(json)
    }
}

fun writeMessagesToFile(messages: List<ChatMessageJson>, file: File) {
    val json = Json.encodeToString(messages)
    file.writeText(json)
}

fun ChatMessageJson.toOriginal(): ChatMessage {
    return ChatMessage.builder()
        .role(this.role)
        .content(this.message)
        .build()
}