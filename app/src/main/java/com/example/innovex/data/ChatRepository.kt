package com.example.innovex.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

object ChatRepository {
    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    val chats: StateFlow<List<Chat>> = _chats.asStateFlow()

    private val _messages = MutableStateFlow<Map<String, List<Message>>>(emptyMap())
    val messages: StateFlow<Map<String, List<Message>>> = _messages.asStateFlow()

    init {
        // Start empty
    }

    fun sendMessage(chatId: String, content: String) {
        val currentUserId = AuthRepository.currentUser.value?.id ?: "guest"
        val newMessage = Message(
            id = UUID.randomUUID().toString(),
            senderId = currentUserId,
            receiverId = _chats.value.find { it.id == chatId }?.participantId ?: "",
            content = content,
            timestamp = System.currentTimeMillis()
        )
        
        _messages.update { current ->
            val chatMessages = current[chatId] ?: emptyList()
            current + (chatId to (chatMessages + newMessage))
        }

        _chats.update { currentChats ->
            currentChats.map { chat ->
                if (chat.id == chatId) {
                    chat.copy(lastMessage = content, timestamp = System.currentTimeMillis(), unreadCount = 0)
                } else chat
            }
        }
    }

    fun getOrCreateChat(participantId: String, participantName: String): String {
        val existingChat = _chats.value.find { it.participantId == participantId }
        if (existingChat != null) return existingChat.id

        val newChatId = UUID.randomUUID().toString()
        val newChat = Chat(
            id = newChatId,
            participantId = participantId,
            participantName = participantName,
            lastMessage = "Start of conversation",
            timestamp = System.currentTimeMillis(),
            unreadCount = 0
        )
        _chats.update { listOf(newChat) + it }
        _messages.update { it + (newChatId to emptyList()) }
        return newChatId
    }

    fun markAsRead(chatId: String) {
        _chats.update { currentChats ->
            currentChats.map { chat ->
                if (chat.id == chatId) chat.copy(unreadCount = 0) else chat
            }
        }
    }
}
