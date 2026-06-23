package com.example.do_an_tot_nghiep.model

data class ChatMessage(
    val id: String,
    val content: String,
    val senderType: SenderType,
    val timestamp: Long = System.currentTimeMillis(),
    val isFirstMessage: Boolean = false, // Để hiển thị Disclaimer
    val hasFeedback: Boolean = false     // Để hiển thị nút Like/Dislike
)

enum class SenderType {
    USER, BOT
}