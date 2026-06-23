package com.example.do_an_tot_nghiep.page.Support

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.ChatBotAdapter
import com.example.do_an_tot_nghiep.databinding.ActivityAiChatbotBinding
import com.example.do_an_tot_nghiep.databinding.ActivityChoosePeopleBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.getValue

class AiChatbotActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAiChatbotBinding
    private val viewModel: SupportViewModel by viewModels()
    private lateinit var chatAdapter: ChatBotAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAiChatbotBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime()) // Lấy thông tin bàn phím
            // Sử dụng maxOf để lấy giá trị lớn nhất giữa thanh điều hướng và bàn phím
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, ime.bottom)
            )
            insets
        }


        sessionManager = SessionManager(this)

        val name = sessionManager.getUserName() ?: "bạn"
        setupRecyclerView()
        setupListeners()
        observeViewModel()
        // Kiểm tra tin nhắn ban đầu từ màn hình SupportForm gửi sang
        val initialMessage = intent.getStringExtra("INITIAL_MESSAGE")
        if (!initialMessage.isNullOrEmpty()) {
            val userId = sessionManager.getUserId()
            if (userId != -1) {
                // Gửi tin nhắn tự động
                viewModel.sendMessage(userId, initialMessage)
            }
        } else {
            // Nếu không có tin nhắn ban đầu thì mới hiện lời chào mặc định
            viewModel.sendGreeting(name)
        }
    }


    private fun setupRecyclerView() {
        chatAdapter = ChatBotAdapter(emptyList()) { message ->
            // Xử lý khi click vào tin nhắn nếu cần
        }
        binding.rvChat.apply {
            adapter = chatAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }


    private fun setupListeners() {
        binding.ivBack.setOnClickListener {

            val fragment = supportFragmentManager.findFragmentByTag("ChatHistory")
            if (fragment != null && fragment.isVisible) {
                toggleHistoryFragment()
            } else {
                finish()
            }
        }

        binding.btnSend.setOnClickListener {
            val messageText = binding.etMessage.text.toString().trim()
            val userId = sessionManager.getUserId()

            if (userId == -1) {
                Toast.makeText(this, "Vui lòng đăng nhập", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (messageText.isNotEmpty()) {
                viewModel.sendMessage(userId, messageText)
                binding.etMessage.setText("") // Xóa nội dung input sau khi gửi
            }
        }

        binding.ivHistory.setOnClickListener {
            toggleHistoryFragment()
        }
    }

    // Thêm hàm toggleHistoryFragment vào AiChatbotActivity class
    private fun toggleHistoryFragment() {
        val fragment = supportFragmentManager.findFragmentByTag("ChatHistory")
        if (fragment != null && fragment.isVisible) {
            binding.fragmentContainer.visibility = View.GONE
            supportFragmentManager.beginTransaction().hide(fragment).commit()
        } else {
            binding.fragmentContainer.visibility = View.VISIBLE
            val chatHistoryFragment = ChatHistoryFragment().apply {
                onThreadSelected = { threadId ->
                    // Khi chọn 1 thread: Load lịch sử và ẩn Fragment
                    viewModel.loadHistory(threadId, sessionManager.getUserId())
                    toggleHistoryFragment() // Ẩn fragment đi
                }
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, chatHistoryFragment, "ChatHistory")
                .commit()
        }
    }


    private fun observeViewModel() {
        // Lắng nghe danh sách tin nhắn mới
        lifecycleScope.launch {
            viewModel.messages.collectLatest { messages ->
                chatAdapter.updateData(messages)
                if (messages.isNotEmpty()) {
                    // Cuộn xuống tin nhắn cuối cùng
                    binding.rvChat.scrollToPosition(messages.size - 1)
                }
            }
        }

        // Hiển thị trạng thái loading (có thể thêm ProgressBar nếu cần)
        lifecycleScope.launch {
            viewModel.isLoading.collectLatest { isLoading ->
                binding.btnSend.isEnabled = !isLoading
                // Bạn có thể show/hide 1 view "Bot đang trả lời..." ở đây
            }
        }
    }

}