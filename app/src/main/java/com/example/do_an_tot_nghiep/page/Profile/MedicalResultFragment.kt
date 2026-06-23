package com.example.do_an_tot_nghiep.page.Profile

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.adapter.LabResultAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentMedicalResultBinding
import com.example.do_an_tot_nghiep.model.MedicalRecord

class MedicalResultFragment : Fragment() {
    private var _binding: FragmentMedicalResultBinding? = null
    private val binding get() = _binding!!

    companion object {
        fun newInstance(record: MedicalRecord?) = MedicalResultFragment().apply {
            arguments = Bundle().apply { putSerializable("EXTRA_RECORD", record) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentMedicalResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val record = arguments?.getSerializable("EXTRA_RECORD") as? MedicalRecord

        val labResults = record?.labResults ?: emptyList()
        binding.rvMedicalResult.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = LabResultAdapter(labResults)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}