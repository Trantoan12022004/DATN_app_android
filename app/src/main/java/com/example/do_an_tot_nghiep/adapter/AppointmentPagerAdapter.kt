package com.example.do_an_tot_nghiep.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.do_an_tot_nghiep.page.Appointment.AppointmentListFragment

class AppointmentPagerAdapter(fragment: Fragment, private val titles: List<String>) : FragmentStateAdapter(fragment) {

    override fun createFragment(position: Int): Fragment {
        return AppointmentListFragment.newInstance(titles[position])
    }

    override fun getItemCount(): Int = titles.size

}