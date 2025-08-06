package com.example.whatsappclone.presentation.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.whatsappclone.model.Message
import com.example.whatsappclone.presentation.chatbox.ChatListModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import okio.IOException
import java.io.ByteArrayInputStream
import java.io.InputStream
import javax.inject.Inject

@HiltViewModel
class BaseViewMode @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val database: FirebaseDatabase
) : ViewModel() {
    fun searchUserByPhoneNumber(phoneNumber: String, callback: (ChatListModel?) -> Unit) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            Log.e("BaseViewmodel", "User is not authenticated")
            callback(null)
            return
        }

        val userRef = database.reference.child("users")
        userRef.orderByChild("phoneNumber").equalTo(phoneNumber)
            .addListenerForSingleValueEvent(
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            val user = snapshot.children.first().getValue(ChatListModel::class.java)
                            callback(user)
                        } else {
                            callback(null)
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("BaseViewmodel", "${error.message}, ${error.details}")
                        callback(null)
                    }
                }
            )
    }

    fun getChatForUser(userId: String, callback: (List<ChatListModel>) -> Unit) {
        val chatRef = database.reference.child("users/$userId/chats")
        chatRef.orderByChild("userId").equalTo(userId)

            .addListenerForSingleValueEvent(
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val chatList = mutableListOf<ChatListModel>()

                        snapshot.children.forEach { dataSnapshot ->
                            val chat = dataSnapshot.getValue(ChatListModel::class.java)
                            if (chat != null) {
                                chatList.add(chat)
                            }
                        }
                        callback(chatList)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("BaseViewmodel-fetchChat", "${error.message}, ${error.details}")
                        callback(emptyList())
                    }
                }
            )
    }

    var chatListState = MutableStateFlow<List<ChatListModel>>(emptyList())
        private set

    init {
        loadChatData()
    }

    private fun loadChatData() {
        val currentUserId = firebaseAuth.currentUser?.uid
        if (currentUserId != null) {
            val chatRef = database.reference.child("chats")

            chatRef.orderByChild("userId").equalTo(currentUserId)
                .addValueEventListener(
                    object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            val chatList = mutableListOf<ChatListModel>()

                            snapshot.children.forEach { dataSnapshot ->
                                val chat = dataSnapshot.getValue(ChatListModel::class.java)

                                if (chat != null) {
                                    chatList.add(chat)
                                }
                            }
                            chatListState.value = chatList
                        }

                        override fun onCancelled(error: DatabaseError) {
                            Log.e("BaseViewmodel-fetchChat", "${error.message}, ${error.details}")
                        }
                    }

                )
        }
    }

    fun addChat(newChat: ChatListModel) {
        val currentUserId = firebaseAuth.currentUser?.uid

        if (currentUserId != null) {
            val newChatRef = database.reference.child("chats").push()
            val chatWithUser = newChat.copy(
                userId = currentUserId
            )
            newChatRef.setValue(ChatListModel::class.java)
                .addOnCompleteListener {
                    Log.d("BaseViewmodel", "Chat added successfully")
                }
                .addOnFailureListener {
                    Log.e("BaseViewmodel", it.toString())
                }
        } else {
            Log.e("BaseViewmodel", "User not authenticated")
        }
    }

    private val databaseReference = database.reference
    fun sendMessage(senderPhoneNumber: String, receiverPhoneNumber: String, messageText: String) {
        val messageId = databaseReference.push().key ?: return
        val message = Message(
            senderPhoneNumber = senderPhoneNumber,
            message = messageText,
            timeStamp = System.currentTimeMillis()
        )

        databaseReference.child("messages")
            .child(senderPhoneNumber)
            .child(receiverPhoneNumber)
            .child(messageId)
            .setValue(message)

        databaseReference.child("messages")
            .child(receiverPhoneNumber)
            .child(senderPhoneNumber)
            .child(messageId)
            .setValue(message)
    }

    fun getMessage(
        senderPhoneNumber: String,
        receiverPhoneNumber: String,
        onNewMessage: (Message) -> Unit
    ) {
        val messageRef = databaseReference.child("messages")
            .child(senderPhoneNumber)
            .child(receiverPhoneNumber)

        messageRef.addChildEventListener(
            object : ChildEventListener {
                override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                    val message = snapshot.getValue(Message::class.java)

                    if (message != null) {
                        onNewMessage(message)
                    }
                }

                override fun onChildChanged(
                    snapshot: DataSnapshot,
                    previousChildName: String?
                ) {

                }

                override fun onChildRemoved(snapshot: DataSnapshot) {

                }

                override fun onChildMoved(
                    snapshot: DataSnapshot,
                    previousChildName: String?
                ) {

                }

                override fun onCancelled(error: DatabaseError) {

                }
            }
        )
    }

    fun fetchLastMessageForChat(
        senderPhoneNumber: String,
        receiverPhoneNumber: String,
        onLastMessageFetch: (String, String) -> Unit
    ) {
        val chatRef = database.reference
            .child("messages")
            .child(senderPhoneNumber)
            .child(receiverPhoneNumber)
        chatRef.orderByChild("timeStamp").limitToLast(1)
            .addListenerForSingleValueEvent(
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            val lastMessage =
                                snapshot.children.firstOrNull()?.child("message")?.value as? String
                            val timeStamp = snapshot.children.firstOrNull()
                                ?.child("timeStamp")?.value as? String
                            onLastMessageFetch(lastMessage ?: "", timeStamp ?: "")
                        } else {
                            onLastMessageFetch("", "")
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        onLastMessageFetch("", "")
                    }
                }
            )
    }

    fun loadChatList(
        currentUserPhoneNumber: String,
        onChatListLoaded: (List<ChatListModel>) -> Unit
    ) {
        val chatList = mutableListOf<ChatListModel>()
        val chatRef = database.reference
            .child("chats")
            .child(currentUserPhoneNumber)

        chatRef.addListenerForSingleValueEvent(
            object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        snapshot.children.forEach { dataSnapshot ->
                            val phoneNumber = dataSnapshot.key ?: return@forEach

                            val name = dataSnapshot.child("name").value as? String ?: "Unknown"

                            val image = dataSnapshot.child("image").value as? String

                            val profileImageBitmap = image?.let { decodeBase64ToBitmap(it) }

                            fetchLastMessageForChat(
                                currentUserPhoneNumber,
                                phoneNumber
                            ) { lastMessage, time ->
                                chatList.add(
                                    ChatListModel(
                                        name = name,
                                        image = profileImageBitmap,
                                        message = lastMessage,
                                        time = time
                                    )
                                )

                                if (chatList.size == snapshot.childrenCount.toInt()) {
                                    onChatListLoaded(chatList)
                                }
                            }
                        }
                    } else {
                        onChatListLoaded(emptyList())
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    onChatListLoaded(emptyList())
                }
            }
        )
    }

    private fun decodeBase64ToBitmap(base64Image: String): Bitmap? {
        return try {
            val decodedByte = Base64.decode(base64Image, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedByte, 0, decodedByte.size)
        } catch (e: IOException) {
            null
        }

    }

    fun base64ToBitmap(base64String: String): Bitmap? {
        return try {
            val decodedByte = Base64.decode(base64String, Base64.DEFAULT)
            val inputStream: InputStream = ByteArrayInputStream(decodedByte)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: IOException) {
            null
        }
    }
}





































