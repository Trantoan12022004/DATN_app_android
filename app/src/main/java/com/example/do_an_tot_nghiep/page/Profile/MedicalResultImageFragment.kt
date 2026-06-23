package com.example.do_an_tot_nghiep.page.Profile

import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.ImageAdapter
import com.example.do_an_tot_nghiep.databinding.FragmentMedicalResultImageBinding
import com.example.do_an_tot_nghiep.model.MedicalRecord
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MedicalResultImageFragment : Fragment() {
    private var _binding: FragmentMedicalResultImageBinding? = null
    private val binding get() = _binding!!
    private var bannerScrollJob: Job? = null

    companion object {
        fun newInstance(record: MedicalRecord?) = MedicalResultImageFragment().apply {
            arguments = Bundle().apply { putSerializable("EXTRA_RECORD", record) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        _binding = FragmentMedicalResultImageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupImageConfig()

        val record = arguments?.getSerializable("EXTRA_RECORD") as? MedicalRecord

        // Lấy imaging result đầu tiên để hiển thị (Nếu có nhiều, bạn có thể dùng RecyclerView bọc ngoài)
        val firstImaging = record?.imagingResults?.firstOrNull()

        firstImaging?.let {
//            binding.tvTitle.text = it.resultText ?: "Kết quả chẩn đoán hình ảnh"

            // Cài đặt ViewPager cho danh sách ảnh
            val imageAdapter = ImageAdapter(it.imageUrls)
            binding.viewPagerImage.adapter = imageAdapter
            autoScrollBanner(it.imageUrls.size)



//            binding.viewPagerImage.setPageTransformer { page, position ->
//                page.apply {
//                    val absPos = Math.abs(position)
//                    alpha = 1f - absPos * 0.3f // Mờ dần khi vuốt
//                    scaleY = 0.9f + (1f - absPos) * 0.1f // Thu nhỏ nhẹ
//                }
//            }
//            binding.viewPagerImage.getChildAt(0).setOnTouchListener { v, _ ->
//                v.parent.requestDisallowInterceptTouchEvent(true)
//                false
//            }


            binding.viewPagerImage.getChildAt(0).setOnTouchListener { v, _ ->
                v.parent.requestDisallowInterceptTouchEvent(true)
                false
            }
            // Cài đặt Kết luận (Bullet list)
            setupResults(listOf(it.resultText ?: "Không có kết luận"))

            setupConclusions(listOf(it.conclusionText ?: "Không có kết luận"))
        }
    }

    private fun autoScrollBanner(size: Int) {
        bannerScrollJob?.cancel()// Thêm kiểm tra size ở đây
        if (size <= 0) return

        bannerScrollJob = viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (isActive) {
                    delay(3000)
                    if (_binding != null) {
                        val nextItem = (binding.viewPagerImage.currentItem + 1) % size
                        binding.viewPagerImage.setCurrentItem(nextItem, true)
                    }
                }
            }
        }
    }

    private fun setupImageConfig() {
        val compositePageTransformer = CompositePageTransformer().apply {
            addTransformer(MarginPageTransformer(20))
            addTransformer { page, position ->
                val r = 1 - Math.abs(position)
                page.scaleY = 0.85f + r * 0.15f
            }
        }
        binding.viewPagerImage.apply {
            setPageTransformer(compositePageTransformer)
            offscreenPageLimit = 2
            getChildAt(0).overScrollMode = View.OVER_SCROLL_NEVER
        }
    }

    private fun setupResults(results: List<String>) {
        binding.llResults.removeAllViews()
        for (res in results) {
            val tv = TextView(requireContext()).apply {
                text = "• $res"
                textSize = 14f
                setPadding(0, 8, 0, 8)
                setTextColor(resources.getColor(R.color.black, null))
            }
            binding.llResults.addView(tv)
        }
    }

    private fun setupConclusions(conlusions: List<String>) {
        binding.llConclusions.removeAllViews()
        for (res in conlusions) {
            val tv = TextView(requireContext()).apply {
                text = "• $res"
                textSize = 14f
                setPadding(0, 8, 0, 8)
                setTextColor(resources.getColor(R.color.black, null))
            }
            binding.llConclusions.addView(tv)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}