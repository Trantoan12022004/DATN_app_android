package com.example.do_an_tot_nghiep.page.Auth

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.do_an_tot_nghiep.MainActivity
import com.example.do_an_tot_nghiep.databinding.FragmentUpdateProfileBinding
import com.example.do_an_tot_nghiep.helper.Helper.formatGender
import kotlinx.coroutines.launch
import java.util.Calendar

class UpdateProfileFragment : Fragment() {
    private var _binding: FragmentUpdateProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RegisterViewModel by activityViewModels()
    private var selectedGender: String = ""
    private var province: String = ""
    private var refCode: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentUpdateProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvGender.setOnClickListener { showGenderDialog() }

        // Chọn ngày sinh
//        binding.etDob.setOnClickListener { showDatePicker() }



        binding.btnFinalConfirm.setOnClickListener {
            val name = binding.etFullName.text.toString().trim()
            val dob = binding.etDob.text.toString().trim()

            if (name.isEmpty() || dob.isEmpty() || selectedGender.isEmpty()) {
                Toast.makeText(context, "Vui lòng điền đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.updateProfile(name, selectedGender, dob, province, refCode)
        }

        // Theo dõi kết quả
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isProfileUpdated.collect { isSuccess ->
                if (isSuccess) {
                    Toast.makeText(context, "Bạn đã đăng kí thành công vui lòng đăng nhập", Toast.LENGTH_LONG).show()
                    val intent = Intent(requireActivity(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.message.collect { msg ->
                msg?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show(); viewModel.clearMessage() }
            }
        }
    }

    private fun showGenderDialog() {
        val genders = arrayOf("MALE", "FEMALE", "OTHER")
        val genderLabels = genders.map { formatGender(it) }.toTypedArray()

        AlertDialog.Builder(requireContext())
            .setTitle("Chọn giới tính")
            .setItems(genderLabels) { _, which ->
                selectedGender = genders[which]
                binding.tvGender.text = genderLabels[which]
            }
            .show()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, year, month, day ->
            val dateStr = String.format("%d-%02d-%02d", year, month + 1, day)
            binding.etDob.setText(dateStr)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}