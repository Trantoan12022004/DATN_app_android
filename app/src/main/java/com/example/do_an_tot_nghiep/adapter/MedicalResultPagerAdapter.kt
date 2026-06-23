package com.example.do_an_tot_nghiep.adapter

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.do_an_tot_nghiep.model.MedicalRecord
import com.example.do_an_tot_nghiep.page.Profile.MedicalResultFragment
import com.example.do_an_tot_nghiep.page.Profile.MedicalResultImageFragment

class MedicalResultPagerAdapter(
    activity: AppCompatActivity,
    private val record: MedicalRecord?
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> MedicalResultFragment.newInstance(record)
            else -> MedicalResultImageFragment.newInstance(record)
        }
    }
}