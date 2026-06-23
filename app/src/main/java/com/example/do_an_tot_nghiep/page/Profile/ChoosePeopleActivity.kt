package com.example.do_an_tot_nghiep.page.Profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.observe
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.FamilyMemberAdapter
import com.example.do_an_tot_nghiep.databinding.ActivityChoosePeopleBinding
import com.example.do_an_tot_nghiep.helper.Helper
import com.example.do_an_tot_nghiep.helper.Helper.formatDob
import com.example.do_an_tot_nghiep.helper.Helper.formatGender
import com.example.do_an_tot_nghiep.helper.SessionManager
import kotlinx.coroutines.launch

class ChoosePeopleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChoosePeopleBinding
    private val viewModel: ChoosePeopleViewModel by viewModels()
    private var userId: Int = -1
    private lateinit var adapter: FamilyMemberAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChoosePeopleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val sessionManager = SessionManager(this)
        val currentUserId = sessionManager.getUserId()
        if (currentUserId != -1) {
            viewModel.getFamilyMembers(currentUserId)
        } else {
            Toast.makeText(this, "Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show()
        }
        setupRecyclerView()
        setupViewModel()

        setupListeners()
    }



    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        binding.tvDetail.setOnClickListener {
            val selectedMember = viewModel.selectedMember.value
            if (selectedMember != null) {
                val intent = Intent(this, ProfileActivity::class.java)
                // Gửi ID của người được chọn sang ProfileActivity
                intent.putExtra("USER_ID", selectedMember.id)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Vui lòng chọn một thành viên", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnConfirm.setOnClickListener {
            val selectedMember = viewModel.selectedMember.value
            if (selectedMember != null) {
                // Tạo intent để chứa dữ liệu trả về
                val resultIntent = Intent()
                resultIntent.putExtra("SELECTED_ID", selectedMember.id)
                resultIntent.putExtra("SELECTED_NAME", selectedMember.fullName)
                resultIntent.putExtra("SELECTED_PHONE", selectedMember.phone)
                resultIntent.putExtra("SELECTED_DOB", selectedMember.birthDate)
                resultIntent.putExtra("SELECTED_GENDER", selectedMember.gender)

                val fullAddress = Helper.formatFullAddress(
                    selectedMember.addressDetail,
                    selectedMember.ward,
                    selectedMember.district,
                    selectedMember.province
                )
                resultIntent.putExtra("SELECTED_ADDRESS", fullAddress)

                // Trả kết quả về cho màn hình gọi nó
                setResult(RESULT_OK, resultIntent)
                finish() // Đóng màn hình này lại
            } else {
                Toast.makeText(this, "Vui lòng chọn một thành viên", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnAddMember.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("IS_ADD_MODE", true) // Báo hiệu chế độ thêm mới
            startActivity(intent)
        }

        binding.tvDetail.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_ID", userId) // Báo hiệu chế độ thêm mới
            startActivity(intent)
        }


    }

    private fun setupRecyclerView() {
        adapter = FamilyMemberAdapter(emptyList()) { member ->
            viewModel.setSelectedMember(member)
        }
        binding.rvMembers.adapter = adapter
        // PHẢI có HORIZONTAL nếu muốn danh sách nằm ngang như thiết kế
        binding.rvMembers.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
    }

    private fun setupViewModel() {
        lifecycleScope.launch {
            // Lắng nghe danh sách thành viên
            launch {
                viewModel.familyMembers.collect { members ->
                    members?.let { adapter.updateData(it) }
                    binding.countFamily.text = "(${members?.size ?: 0})"
                    Log.d("API_DEBUG", "Family relationLabel: ${members}")

                }
            }

            // 4. Lắng nghe thành viên đang được chọn để update TableLayout
            launch {
                viewModel.selectedMember.collect { member ->
                    member?.let {
                        // Update dữ liệu lên TableLayout
                        binding.tvName.text = it.fullName
                        binding.tvDob.text = formatDob(it.birthDate) ?: "Chưa cập nhật"
                        binding.tvGender.text = formatGender(it.gender)
                        binding.tvPhone.text = it.phone

                        // Update trạng thái highlight trong Adapter
                        adapter.updateSelectedId(it.id)
                        userId = it.id
                    }


                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
// Gọi lại API để lấy danh sách mới nhất mỗi khi quay lại màn hình này
        val sessionManager = SessionManager(this)
        val currentUserId = sessionManager.getUserId()
        if (currentUserId != -1) {
            viewModel.getFamilyMembers(currentUserId)
        }

        // Lắng nghe dữ liệu đổ vào adapter (giữ nguyên logic collect cũ của bạn)
        lifecycleScope.launch {
            viewModel.familyMembers.collect { members ->
                members?.let { adapter.updateData(it) }
            }
        }
    }
}