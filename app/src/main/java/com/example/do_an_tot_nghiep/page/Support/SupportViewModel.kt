package com.example.do_an_tot_nghiep.page.Support

import android.net.Uri
import android.util.Log
import androidx.fragment.app.add
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.do_an_tot_nghiep.configuration.RetrofitClient
import com.example.do_an_tot_nghiep.container.ChatMessage
import com.example.do_an_tot_nghiep.container.MessageRequest
import com.example.do_an_tot_nghiep.container.SupportReq
import com.example.do_an_tot_nghiep.container.ThreadData
import com.example.do_an_tot_nghiep.container.ThreadRequest
import com.example.do_an_tot_nghiep.repository.ChatBotRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SupportViewModel : ViewModel() {

    private val repository = ChatBotRepository(RetrofitClient.apiService)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _currentThreadId = MutableStateFlow<Int?>(null)
    val currentThreadId: StateFlow<Int?> = _currentThreadId

    private val _threads = MutableStateFlow<List<ThreadData>>(emptyList())

    val threads = _threads.asStateFlow()

    private val _submitSuccess = MutableStateFlow<Boolean?>(null)
    val submitSuccess = _submitSuccess.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading




    fun submitSupport(req: SupportReq) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.createSupport(req)
            _submitSuccess.value = (response != null)
            _isLoading.value = false
        }
    }
    // Thêm vào trong class SupportViewModel
    fun resetSubmitStatus() {
        _submitSuccess.value = null
    }


    fun uploadImages(uris: List<Uri>, onComplete: (List<String>) -> Unit) {
        if (uris.isEmpty()) {
            onComplete(emptyList())
            return
        }

        val uploadedUrls = mutableListOf<String>()
        var count = 0
        _isLoading.value = true

        uris.forEach { uri ->
            MediaManager.get().upload(uri)
                .unsigned("doantotnghiep") // Tạo "Upload preset" là Unsigned trên web Cloudinary
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String) {}
                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        val url = resultData["secure_url"] as String
                        uploadedUrls.add(url)
                        if (++count == uris.size) {
                            _isLoading.value = false
                            onComplete(uploadedUrls)
                        }
//                    Log.d("CLOUDINARY", "Upload thành công: $url")
                    }

                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        if (++count == uris.size) {
                            _isLoading.value = false
                            onComplete(uploadedUrls)
                        }
                    }
                    override fun onReschedule(requestId: String, error: ErrorInfo) {}
                }).dispatch()
        }
    }

    // Gửi tin nhắn: Nếu chưa có thread thì tạo mới, sau đó gửi tin
    fun sendMessage(userId: Int, text: String) {
        if (text.isBlank()) return

        // 1. Thêm tin nhắn của User và tin nhắn "Loading" của AI vào UI ngay lập tức
        val currentList = _messages.value.toMutableList()

        // Tin nhắn tạm của User (id = -1)
        val tempUserMsg = ChatMessage(
            id = -1,
            threadId = _currentThreadId.value ?: 0,
            role = "USER",
            content = text,
            createdAt = ""
        )
        // Tin nhắn tạm của Bot (id = -2 để nhận diện loading)
        val loadingMsg = ChatMessage(
            id = -2,
            threadId = _currentThreadId.value ?: 0,
            role = "ASSISTANT",
            content = "...",
            createdAt = ""
        )

        currentList.add(tempUserMsg)
        currentList.add(loadingMsg)
        _messages.value = currentList




        viewModelScope.launch {
            _isLoading.value = true

            val threadId = _currentThreadId.value

            if (threadId == null) {
                val threadRequest = ThreadRequest(userId, text.take(20))
                val threadRes = repository.createThread(threadRequest)

                if (threadRes != null) {
                    _currentThreadId.value = threadRes.data.id
                    performSendMessage(userId, threadRes.data.id, text)
                } else {


                    val currentList = _messages.value.toMutableList()
                    val timestamp = System.currentTimeMillis().toInt()
                    Log.d("DEBUG_ID", timestamp.toString())
                    currentList.add(ChatMessage(
                        id = timestamp,
                        threadId = 0,
                        role = "USER",
                        content = text,
                        createdAt = ""
                    ))
                    currentList.add(ChatMessage(
                        id = timestamp + 1,
                        threadId = 0,
                        role = "ASSISTANT",
                        content = "Hệ thống đang gặp lỗi, bạn vui lòng đợi một chút rồi thử lại nhé.",
                        createdAt = ""
                    ))

                    _messages.value = currentList
                    _isLoading.value = false
                }
            } else {
                performSendMessage(userId, threadId, text)

                Log.d("API_DEBUG1", "currentList = $currentList, ${threadId}")

            }
        }
    }

    fun sendGreeting(userName: String) {
        // Chỉ hiển thị lời chào nếu danh sách tin nhắn đang trống (chưa load history hoặc chưa chat)
        if (_messages.value.isEmpty()) {
            val greetingMsg = ChatMessage(
                id = 0, // ID 0 cho tin nhắn hệ thống/chào mừng
                threadId = 0,
                role = "ASSISTANT",
                content = "Xin chào $userName, tôi là trợ lý thông minh hỗ trợ các thắc mắc về sức khỏe. Hôm nay tôi có thể giúp gì cho bạn?",
                createdAt = ""
            )
            _messages.value = listOf(greetingMsg)
        }
    }

    // Hàm xóa các tin nhắn tạm (id -1 và -2)
    private fun removeTempMessages() {
        val currentList = _messages.value.toMutableList()
        currentList.removeAll { it.id == -1 || it.id == -2 }
        _messages.value = currentList
    }

    private suspend fun performSendMessage(userId: Int, threadId: Int, text: String) {
        val messageRequest = MessageRequest(userId, threadId, text)
        val response = repository.sendMessage(messageRequest)

        // 2. Xóa tin nhắn tạm trước khi add tin nhắn thật từ API
        removeTempMessages()

        val currentList = _messages.value.toMutableList()

        if (response != null) {
            // API trả về cả tin nhắn của User và Assistant chính xác
            currentList.add(response.data.userMessage)
            response.data.assistantMessage?.let {
                currentList.add(it)
            }
        } else {
            val timestamp = System.currentTimeMillis().toInt()
            currentList.add(ChatMessage(
                id = timestamp,
                threadId = threadId,
                role = "USER",
                content = text,
                createdAt = ""
            ))

            currentList.add(ChatMessage(
                id = timestamp + 1,
                threadId = threadId,
                role = "ASSISTANT",
                content = "Hệ thống đang gặp lỗi, bạn vui lòng đợi một chút rồi thử lại nhé.",
                createdAt = ""
            ))
        }
        _messages.value = currentList
        _isLoading.value = false
    }


    // Load lại lịch sử cuộc trò chuyện (nếu người dùng quay lại thread cũ)
    fun loadHistory(threadId: Int, userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _currentThreadId.value = threadId
            val history = repository.getHistory(threadId, userId)
            if (history != null) {
                _messages.value = history.data
            }
            _isLoading.value = false
        }
    }

    fun fetchThreads(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = repository.getThreads(userId)
            if (response != null) {
                _threads.value = response.data
            }
            _isLoading.value = false
        }
    }
}