package com.example.do_an_tot_nghiep.adapter

import android.content.res.Resources
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.do_an_tot_nghiep.page.Profile.MedicalHistoryFragment
import com.example.do_an_tot_nghiep.page.Profile.ProfileInfoFragment

// File: ProfilePagerAdapter.kt
class ProfilePagerAdapter(
    activity: AppCompatActivity,
    private val userId: Int,
    private val isAddMode: Boolean
) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            // Truyền userId vào hàm newInstance
            0 -> ProfileInfoFragment.newInstance(userId, isAddMode)
            1 -> MedicalHistoryFragment.newInstance(userId)
            else -> throw Resources.NotFoundException("Position not found")
        }
    }
}