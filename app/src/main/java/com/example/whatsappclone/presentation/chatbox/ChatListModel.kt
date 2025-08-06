package com.example.whatsappclone.presentation.chatbox

data class ChatListModel(
    val image: Int? = null,
    val name: String = "",
    val time: String = "",
    val message: String = "",
    val userId: String = "",
    val phoneNumber: String = "",
    val profileImage: String? = null
)
