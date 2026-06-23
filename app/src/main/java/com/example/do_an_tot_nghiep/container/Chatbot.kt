package com.example.do_an_tot_nghiep.container

// ChatBotContainer.kt

//Create Thread
data class ThreadResponse(
    val status: String,
    val data: ThreadData
)

data class ThreadData(
    val id: Int,
    val userId: Int,
    val title: String,
    val createdAt: String,
    val updatedAt: String
)

data class ThreadRequest(
    val userId: Int,
    val title: String
)

//Get list Threads
data class ThreadsResponse(
    val status: String,
    val data: List<ThreadData>
)

data class MessageRequest(
    val userId: Int,
    val threadId: Int,
    val message: String
)

data class MessageResponse(
    val status: String,
    val data: MessageData
)

data class MessageData(
    val thread: ThreadData,
    val userMessage: ChatMessage,
    val assistantMessage: ChatMessage? = null
)

data class ChatMessage(
    val id: Int,
    val threadId: Int,
    val role: String, // "USER" or "ASSISTANT"
    val content: String,
    val createdAt: String
)

data class HistoryResponse(
    val status: String,
    val data: List<ChatMessage>,
    val paging: Paging
)

data class Paging(
    val page: Int,
    val pageSize: Int,
    val total: Int,
    val totalPages: Int
)

data class DeleteResponse(
    val status: String,
    val data: DeleteData
)

data class DeleteData(
    val deleted: Boolean
)

