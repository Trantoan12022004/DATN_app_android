package com.example.do_an_tot_nghiep.page.Profile

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.container.ProfileCreateUserRequest
import com.example.do_an_tot_nghiep.container.Relation
import com.example.do_an_tot_nghiep.databinding.FragmentProfileInfoBinding
import com.example.do_an_tot_nghiep.helper.Helper.formatDob
import com.example.do_an_tot_nghiep.helper.Helper.formatGender
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class ProfileInfoFragment : Fragment() {

    private var _binding: FragmentProfileInfoBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    private var userId: Int = -1
    private var isAddMode: Boolean = false
    private var avtUrl: String? = null
    private var selectedGender: String = ""
    private var selectedRelationKey: String = "CHILD"
    private var selectedRelationLabel: String = "Con"

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            binding.shapeableImageView.setImageURI(it)
            viewModel.uploadToCloudinary(it)
        }
    }

    private val addressLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val province = data?.getStringExtra("PROVINCE")
            val district = data?.getStringExtra("DISTRICT")
            val ward = data?.getStringExtra("WARD")

            binding.tvTP.text = province
            binding.tvPh.text = if (district != null && ward != null) "$district, $ward" else ""
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        parseArguments()
        setupUI()
        setupListeners()
        setupObservers()
        loadData()
    }

    private fun parseArguments() {
        arguments?.let {
            userId = it.getInt(ARG_USER_ID, -1)
            isAddMode = it.getBoolean(ARG_IS_ADD_MODE, false)
        }
    }

    private fun setupUI() {
        if (isAddMode) {
            binding.textView.text = "Thêm thành viên mới"
            binding.btnSave.text = "Thêm thành viên"
            clearFields()
            toggleFieldsEnabled(true)
        } else {
            binding.textView.text = "Thông tin cá nhân"
            binding.btnSave.text = "Lưu"
            toggleFieldsEnabled(false)
        }
        setupDateWatcher()
    }

    private fun clearFields() {
        with(binding) {
            etName.setText("")
            etPhone.setText("")
            etEmail.setText("")
            etDob.setText("")
            etGender.text = ""
            etAddressDetail.setText("")
            etRelation.text = ""
            tvTP.text = ""
            tvPh.text = ""
            shapeableImageView.setImageResource(R.drawable.ic_avatar_man)
        }
    }

    private fun toggleFieldsEnabled(isEnabled: Boolean) {
        with(binding) {
            etName.isEnabled = isEnabled
            etPhone.isEnabled = isEnabled
            etDob.isEnabled = isEnabled
            genderCard.isEnabled = isEnabled
            relationCard.isEnabled = isEnabled
            // Email và Địa chỉ chi tiết luôn mở để người dùng có thể cập nhật
            etEmail.isEnabled = true
            etAddressDetail.isEnabled = true
            addressCard.isEnabled = true
        }
    }

    private fun setupListeners() {
        binding.shapeableImageView.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            if (validateForm()) {
                performSave()
            }
        }

        binding.addressCard.setOnClickListener {
            val intent = Intent(requireContext(), ChooseAddressActivity::class.java)
            addressLauncher.launch(intent)
        }

        binding.genderCard.setOnClickListener {
            showGenderDialog()
        }

        binding.relationCard.setOnClickListener {
            showRelationDialog()
        }
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.profile.collectLatest { profile ->
                profile?.let {
                    with(binding) {
                        etName.setText(it.fullName)
                        etPhone.setText(it.phone)
                        etDob.setText(formatDob(it.birthDate))
                        etGender.text = formatGender(it.gender)
                        etEmail.setText(it.email)
                        tvTP.text = it.province ?: "Chọn tỉnh/thành"
                        tvPh.text = if (it.district != null) "${it.district}, ${it.ward}" else "Chọn quận/huyện"
                        etAddressDetail.setText(it.addressDetail)

                        selectedGender = it.gender ?: ""
                        avtUrl = it.avatarUrl

                        Glide.with(this@ProfileInfoFragment)
                            .load(it.avatarUrl)
                            .placeholder(R.drawable.ic_avatar_man)
                            .into(shapeableImageView)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.avatarUrl.collectLatest { url ->
                avtUrl = url
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collectLatest { isLoading ->
                binding.btnSave.isEnabled = !isLoading
                if (isLoading) {
                    binding.btnSave.text = "Đang xử lý..."
                } else {
                    binding.btnSave.text = if (isAddMode) "Thêm thành viên" else "Lưu"
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isSuccess.collectLatest { isSuccess ->
                if (isSuccess) {
                    val message = if (isAddMode) "Thành công" else "Cập nhật thành công"
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    requireActivity().finish()
                }
            }
        }
    }

    private fun loadData() {
        if (!isAddMode && userId != -1) {
            viewModel.loadProfile(userId)
        }
    }

    private fun showGenderDialog() {
        val genders = arrayOf("MALE", "FEMALE", "OTHER")
        val genderLabels = genders.map { formatGender(it) }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Chọn giới tính")
            .setItems(genderLabels) { _, which ->
                selectedGender = genders[which]
                binding.etGender.text = genderLabels[which]
            }
            .show()
    }

    private fun showRelationDialog() {
        val relations = listOf(
            "GRANDFATHER_PATERNAL" to "Ông nội",
            "GRANDFATHER_MATERNAL" to "Ông ngoại",
            "GRANDMOTHER_PATERNAL" to "Bà nội",
            "GRANDMOTHER_MATERNAL" to "Bà ngoại",
            "FATHER" to "Bố",
            "MOTHER" to "Mẹ",
            "SPOUSE_HUSBAND" to "Chồng",
            "SPOUSE_WIFE" to "Vợ",
            "CHILD" to "Con",
            "OLDER_BROTHER" to "Anh trai",
            "OLDER_SISTER" to "Chị gái",
            "YOUNGER_SIBLING" to "Em",
            "GRANDCHILD" to "Cháu"
        )

        val relationNames = relations.map { it.second }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Chọn mối quan hệ")
            .setItems(relationNames) { _, which ->
                selectedRelationKey = relations[which].first
                selectedRelationLabel = relations[which].second
                binding.etRelation.text = selectedRelationLabel
            }
            .show()
    }

    private fun setupDateWatcher() {
        binding.etDob.addTextChangedListener(object : android.text.TextWatcher {
            private var isUpdating = false
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                if (isUpdating) return
                isUpdating = true
                val input = s.toString().replace("-", "")
                val formatted = StringBuilder()
                for (i in input.indices) {
                    formatted.append(input[i])
                    if ((i == 1 || i == 3) && i < input.length - 1) formatted.append("-")
                }
                s?.replace(0, s.length, formatted.toString())
                isUpdating = false
            }
        })
    }

    private fun validateForm(): Boolean {
        var isValid = true
        with(binding) {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val dob = etDob.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val relation = etRelation.text.toString().trim()
            val gender = etGender.text.toString().trim()
            val province = tvTP.text.toString().trim()

            tvErrorName.visibility = if (name.isEmpty()) View.VISIBLE else View.GONE
            tvErrorPhone.visibility = if (phone.length < 10) View.VISIBLE else View.GONE
            tvErrorDob.visibility = if (dob.length < 10) View.VISIBLE else View.GONE
            tvErrorGender.visibility = if (gender.isEmpty() || gender == "Chọn giới tính") View.VISIBLE else View.GONE
            tvErrorRelation.visibility = if (isAddMode && (relation.isEmpty() || relation == "Chọn mối quan hệ")) View.VISIBLE else View.GONE
            tvErrorAddress.visibility = if (province.isEmpty() || province.contains("Chọn")) View.VISIBLE else View.GONE

            if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tvErrorEmail.visibility = View.VISIBLE
                tvErrorEmail.text = "Email không hợp lệ"
                isValid = false
            } else {
                tvErrorEmail.visibility = View.GONE
            }

            if (tvErrorName.visibility == View.VISIBLE || tvErrorPhone.visibility == View.VISIBLE ||
                tvErrorDob.visibility == View.VISIBLE || tvErrorGender.visibility == View.VISIBLE ||
                tvErrorRelation.visibility == View.VISIBLE || tvErrorAddress.visibility == View.VISIBLE
            ) {
                isValid = false
            }
        }
        return isValid
    }

    private fun performSave() {
        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val dobStr = binding.etDob.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val addressDetail = binding.etAddressDetail.text.toString().trim()
        val province = binding.tvTP.text.toString().trim()
        val districtWard = binding.tvPh.text.toString().split(", ")
        val district = if (districtWard.isNotEmpty()) districtWard[0] else ""
        val ward = if (districtWard.size > 1) districtWard[1].trim() else ""

        // Chuyển đổi định dạng ngày sang yyyy-MM-dd để gửi lên server
        val formattedDob = try {
            val inputFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dobStr)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            dobStr
        }

        if (isAddMode) {
            val relation = Relation(
                toUserId = userId,
                type = selectedRelationKey,
                note = selectedRelationLabel,
                createReverse = true
            )

            val request = ProfileCreateUserRequest(
                fullName = name,
                phone = phone,
                email = email.ifEmpty { null },
                hashPassword = null,
                birthDate = formattedDob,
                gender = selectedGender,
                province = province,
                district = district,
                ward = ward,
                addressDetail = addressDetail,
                avatarUrl = avtUrl,
                relation = relation
            )
            viewModel.createProfileUser(request)
        } else {
            // TODO: Implement Update Logic
            Toast.makeText(requireContext(), "Tính năng cập nhật đang được phát triển", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_USER_ID = "user_id"
        private const val ARG_IS_ADD_MODE = "is_add_mode"

        @JvmStatic
        fun newInstance(userId: Int, isAddMode: Boolean = false) = ProfileInfoFragment().apply {
            arguments = Bundle().apply {
                putInt(ARG_USER_ID, userId)
                putBoolean(ARG_IS_ADD_MODE, isAddMode)
            }
        }
    }
}
