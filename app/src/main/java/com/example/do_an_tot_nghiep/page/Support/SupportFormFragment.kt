package com.example.do_an_tot_nghiep.page.Support

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.activity.viewModels
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.FamilyMemberAdapter
import com.example.do_an_tot_nghiep.adapter.UploadImageAdapter
import com.example.do_an_tot_nghiep.container.AppointmentUpdateRequest
import com.example.do_an_tot_nghiep.container.BookingRequest
import com.example.do_an_tot_nghiep.container.SupportReq
import com.example.do_an_tot_nghiep.databinding.DialogConfirmAppointmentBinding
import com.example.do_an_tot_nghiep.databinding.DialogSupportSuccessBinding
import com.example.do_an_tot_nghiep.databinding.FragmentSupportFormBinding
import com.example.do_an_tot_nghiep.helper.Helper.formatDob
import com.example.do_an_tot_nghiep.helper.Helper.formatGender
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.model.SupportType
import com.example.do_an_tot_nghiep.page.Profile.ChoosePeopleViewModel
import com.example.do_an_tot_nghiep.page.Profile.MedicalHistoryFragment
import com.example.do_an_tot_nghiep.page.Profile.ProfileActivity
import com.example.do_an_tot_nghiep.page.Profile.ProfileViewModel
import com.example.do_an_tot_nghiep.page.Profile.RegisterResultActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import kotlin.getValue

class SupportFormFragment : Fragment() {
    private var _binding: FragmentSupportFormBinding? = null
    private val binding get() = _binding!!
    private lateinit var supportType: SupportType
    private lateinit var adapter: FamilyMemberAdapter
    private var userId: Int = -1
    private val viewModel: ChoosePeopleViewModel by activityViewModels()

    private val supportViewModel: SupportViewModel by viewModels()
    private val viewModel1: ProfileViewModel by viewModels()

    // Quản lý hình ảnh
    private lateinit var imageAdapter: UploadImageAdapter
    private val selectedImages = mutableListOf<Uri>()
    companion object {
        fun newInstance(type: SupportType) = SupportFormFragment().apply {
            arguments = Bundle().apply {
                putSerializable("SUPPORT_TYPE", type)
            }
        }
    }

    // Bộ chọn ảnh từ thiết bị
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImages.add(it)
            imageAdapter.notifyItemInserted(selectedImages.size - 1)
            updateImageVisibility()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportType = requireArguments().getSerializable("SUPPORT_TYPE") as SupportType


        // Yêu cầu: Tư vấn kết quả chuyển đến màn RegisterResultActivity
//        if (supportType == SupportType.RESULT) {
//            val userId = SessionManager(requireContext()).getUserId()
//            val intent = Intent(requireContext(), ProfileActivity::class.java).apply {
//                putExtra("USER_ID", userId) // Truyền ID người dùng hiện tại
//                putExtra("SELECT_TAB", 1)   // 1 là index của tab MedicalHistoryFragment
//            }
//            startActivity(intent)
//            parentFragmentManager.popBackStack() // Đóng màn hình SupportForm
//        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSupportFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        setupListeners()
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        // Adapter người thân
        adapter = FamilyMemberAdapter(emptyList()) { member -> viewModel.setSelectedMember(member) }
        binding.rvMembers.adapter = adapter
        binding.rvMembers.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        // Adapter hình ảnh đính kèm
        imageAdapter = UploadImageAdapter(selectedImages) { position ->
            selectedImages.removeAt(position)
            imageAdapter.notifyItemRemoved(position)
            updateImageVisibility()
        }
        binding.rvImages.adapter = imageAdapter
        binding.rvImages.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
    }


    private fun updateImageVisibility() {
        val hasImages = selectedImages.isNotEmpty()
        binding.tvImagesTitle.visibility = if (hasImages) View.VISIBLE else View.GONE
        binding.rvImages.visibility = if (hasImages) View.VISIBLE else View.GONE
    }


    private fun observeViewModel() {
        // Quan sát danh sách người thân
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.familyMembers.collectLatest { members ->
                members?.let {
                    adapter.updateData(it)
                }
            }
        }

        // Quan sát người đang được chọn để cập nhật UI
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.selectedMember.collectLatest { selected ->
                selected?.let {
                    binding.tvFullName.text = it.fullName
                    binding.tvBirthDate.text = formatDob(it.birthDate) ?: "Chưa cập nhật"
                    binding.tvGender.text = formatGender(it.gender)
                    binding.tvPhone.text = it.phone
                    adapter.updateSelectedId(it.id)
                    userId = it.id
                }
            }
        }

        // Quan sát kết quả gửi yêu cầu hỗ trợ (GIỮ LẠI CÁI NÀY VÀ XÓA CÁI Ở TRÊN)
        viewLifecycleOwner.lifecycleScope.launch {
            supportViewModel.submitSuccess.collect { success ->
                if (success == true) {
                    resetForm()
                    showConfirmDialog()
                } else if (success == false) {
                    Toast.makeText(requireContext(), "Gửi yêu cầu thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            supportViewModel.isLoading.collectLatest { isLoading ->
                binding.btnSubmit.isEnabled = !isLoading

                binding.btnSubmit.text = if (isLoading) {
                    "Đang gửi dữ liệu..."
                } else {
                    "Gửi tư vấn"
                }

                binding.btnSubmit.alpha = if (isLoading) 0.6f else 1f
            }
        }
    }

    private fun resetForm() {
        // 1. Xóa nội dung nhập liệu
        binding.etDescription.text?.clear()

        // 2. Reset chuyên khoa về mặc định
        binding.textView4.text = ""

        // 3. Xóa danh sách ảnh đã chọn
        selectedImages.clear()
        imageAdapter.notifyDataSetChanged()

        // 4. Cập nhật lại ẩn hiện của tiêu đề ảnh
        updateImageVisibility()

        // 5. (Tùy chọn) Reset người thân về mặc định nếu cần
        // viewModel.setSelectedMember(null)
    }


    private fun showConfirmDialog() {
        val dialog = Dialog(requireContext())
        val dialogBinding = DialogSupportSuccessBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        // Làm cho nền dialog trong suốt để bo góc hoạt động
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show() // PHẢI gọi show() trước khi chỉnh kích thước

        // --- ĐOẠN CODE CHỈNH KÍCH THƯỚC NẰM Ở ĐÂY ---
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.90).toInt(), // Chiếm 90% chiều rộng màn hình
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT     // Chiều cao tự co giãn
        )

        dialogBinding.btnClose.setOnClickListener {
            dialog.dismiss()
            supportViewModel.resetSubmitStatus()
        }
        // Làm cho nền dialog trong suốt để bo góc hoạt động
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialog.show()

    }

    private fun showSpecialtyDialog() {
        val specialties = listOf(
            "Răng miệng" to "Đau răng, viêm lợi, niềng răng, nhổ răng,...",
            "Tiêu hoá" to "Tiêu hoá kém, đau bụng, nôn mửa,...",
            "Da liễu" to "Ngứa da, mẩn đỏ, bỏng,...",
            "Hô hấp" to "Ho, khó thở, đau họng, đau ngực,...",
            "Thần kinh" to "Đau đầu, chóng mặt, mất ngủ, đau dây thần kinh,...",
            "Xương khớp" to "Gãy xương, sưng/đau khớp, đau lưng,...",
            "Khác" to "Vấn đề khác chưa có trong danh mục liệt kê phía trên..."
        )

        val specialtyNames = specialties.map { it.first }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Chọn chuyên khoa")
            .setItems(specialtyNames) { _, which ->
                binding.textView4.text = specialties[which].first
            }
            .show()
    }


    private fun setupUI() {
        binding.tvTitle.text = when (supportType) {
            SupportType.DISEASE -> "Tư vấn bệnh lý"
            SupportType.PRODUCT_SERVICE -> "Tư vấn sản phẩm, dịch vụ"
            SupportType.PROCEDURE -> "Tư vấn thủ tục"
        }

        // Xử lý ẩn hiện theo yêu cầu
        when (supportType) {
            SupportType.PRODUCT_SERVICE -> {
                binding.specialty.visibility = View.GONE
                binding.cardSpecialty.visibility = View.GONE
                binding.attachment.visibility = View.GONE
                binding.layoutAddImage.visibility = View.GONE // Bạn cần thêm ID này vào XML
            }
            SupportType.PROCEDURE -> {
                binding.specialty.visibility = View.GONE
                binding.cardSpecialty.visibility = View.GONE
            }
            else -> {}
        }
    }





        // Setup RecyclerView người thân ở đây

    private fun setupListeners() {
        binding.selectSpecialty.setOnClickListener {
            showSpecialtyDialog()
        }

        binding.ivBack.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }

        // Mở bộ chọn ảnh khi nhấn vào layout thêm ảnh
        binding.layoutAddImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSubmit.setOnClickListener {
            val description = binding.etDescription.text.toString().trim()
            val selectedMember = viewModel.selectedMember.value // Lấy từ ChoosePeopleViewModel

            if (selectedMember == null) {
                Toast.makeText(requireContext(), "Vui lòng chọn người cần tư vấn", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (description.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập mô tả chi tiết", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val specialty = binding.textView4.text.toString().trim()
            supportViewModel.uploadImages(selectedImages) { urls ->
                // Bước 2: Sau khi có URL ảnh, tạo request gửi lên server
                val request = SupportReq(
                    userId = selectedMember.id,
                    type = supportType.name, // DISEASE, PRODUCT_SERVICE...
                    description = description,
                    specialty = if (binding.specialty.visibility == View.VISIBLE) "Chuyên khoa $specialty" else null,
                    attachments = urls,
                    note = "Yêu cầu từ ứng dụng Android"
                )
                supportViewModel.submitSupport(request)
            }
        }

        binding.btnSubmitAi.setOnClickListener {
            val description = binding.etDescription.text.toString().trim()
            val selectedMember = viewModel.selectedMember.value // Lấy thông tin người thân đang chọn

            if (selectedMember == null) {
                Toast.makeText(requireContext(), "Vui lòng chọn người cần tư vấn", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (description.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập mô tả chi tiết", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val specialty = binding.textView4.text.toString().trim()
            val typeText = when (supportType) {
                SupportType.DISEASE -> "về bệnh lý"
                SupportType.PRODUCT_SERVICE -> "về sản phẩm/dịch vụ"
                SupportType.PROCEDURE -> "về thủ tục"
            }

            val specialtyText = if (binding.specialty.visibility == View.VISIBLE && specialty.isNotEmpty()) {
                " thuộc chuyên khoa $specialty"
            } else ""

            // Tạo câu hỏi từ thông tin form
            val question = "Chào trợ lý AI, tôi muốn tư vấn $typeText cho ${selectedMember.fullName}$specialtyText. Nội dung chi tiết như sau: $description"

            // Chuyển sang màn hình Chatbot và truyền theo câu hỏi
            val intent = Intent(requireContext(), AiChatbotActivity::class.java).apply {
                putExtra("INITIAL_MESSAGE", question)
            }
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
