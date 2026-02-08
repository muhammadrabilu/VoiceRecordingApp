package com.voicerecordingapp.model

import androidx.compose.runtime.mutableStateListOf

data class Message(
    val author: String,
    val messageType: MessageType,
    val content: Any? = null,
    val fileLocation: Int? = null,
    val timestamp: String,
) {
    fun isMe() = author.equals("me", ignoreCase = true)
}

enum class MessageType {
    IMAGE, VIDEO, VOICE, TEXT
}

val conversations = mutableStateListOf(
    Message(
        author = "Me",
        content = "This is a test of a message",
        messageType = MessageType.TEXT,
        timestamp = System.currentTimeMillis().toString()
    ),
    Message(
        author = "friend",
        content = " Hi Zainab, I’m interested in the red dress and would like to proceed at ₦35,000. Let me know if that works.",
        messageType = MessageType.TEXT,
        timestamp = System.currentTimeMillis().toString()
    ),
    Message(
        author = "friend",
        content = "Oh okay, I understand. If I go ahead with ₦40,000, can delivery be done this week? ✅",
        messageType = MessageType.TEXT,
        timestamp = System.currentTimeMillis().toString()
    ),

    )