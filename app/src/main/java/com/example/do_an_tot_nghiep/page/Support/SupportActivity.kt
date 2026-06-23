package com.example.do_an_tot_nghiep.page.Support

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.do_an_tot_nghiep.R
import com.example.do_an_tot_nghiep.adapter.SupportAdapter
import com.example.do_an_tot_nghiep.databinding.ActivitySupportBinding
import com.example.do_an_tot_nghiep.helper.SessionManager
import com.example.do_an_tot_nghiep.model.FAQItem
import com.example.do_an_tot_nghiep.model.SupportType
import com.example.do_an_tot_nghiep.page.Profile.ChoosePeopleViewModel
import kotlin.getValue

class SupportActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySupportBinding
    private val viewModel: ChoosePeopleViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySupportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge()
        setupRecyclerView()
        setupListeners()
        setupBackStackListener()

        val sessionManager = SessionManager(this)
        val currentUserId = sessionManager.getUserId()
        if (currentUserId != -1) {
            viewModel.getFamilyMembers(currentUserId)
        } else {
            Toast.makeText(this, "Không tìm thấy thông tin người dùng", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBackStackListener() {
        supportFragmentManager.addOnBackStackChangedListener {
            if (supportFragmentManager.backStackEntryCount == 0) {
                binding.fragmentContainer.visibility = View.GONE
            }
        }
    }

    private fun setupEdgeToEdge() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, maxOf(systemBars.bottom, ime.bottom))
            insets
        }
    }

    private fun setupListeners() {
        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.clSearch.setOnClickListener {
            startActivity(Intent(this, AiChatbotActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        val faqList = listOf(
            FAQItem(R.drawable.ic_tvsp_cskh, getString(R.string.support_faq_product_title), getString(R.string.support_faq_product_desc), SupportType.PRODUCT_SERVICE),
            FAQItem(R.drawable.ic_tvbl_cskh, getString(R.string.support_faq_disease_title), getString(R.string.support_faq_disease_desc), SupportType.DISEASE),
            FAQItem(R.drawable.ic_tvtt_gt_cskh, getString(R.string.support_faq_procedure_title), getString(R.string.support_faq_procedure_desc), SupportType.PROCEDURE),
        )

        binding.rvFaq.apply {
            layoutManager = LinearLayoutManager(this@SupportActivity)
            adapter = SupportAdapter(faqList) { type -> openSupportFragment(type) }
        }
    }

    private fun openSupportFragment(type: SupportType) {
        val fragment = SupportFormFragment.newInstance(type)
        // Hiện container trước khi thực hiện transaction
        binding.fragmentContainer.visibility = View.VISIBLE

        supportFragmentManager.beginTransaction()
//            .setCustomAnimations(
//                android.R.anim.slide_in_left, // Hiệu ứng đi vào
//                android.R.anim.fade_out,      // Hiệu ứng Activity bên dưới mờ đi
//                android.R.anim.fade_in,       // Khi quay lại
//                android.R.anim.slide_out_right
//            )
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

}