package com.example.do_an_tot_nghiep.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ItemAppointmentBinding
import com.example.do_an_tot_nghiep.databinding.ItemServiceBinding
import com.example.do_an_tot_nghiep.model.Appointments

class AppointmentAdapter(
    private var appointments: List<Appointments>,
    private val onItemClick: (Appointments) -> Unit
) : RecyclerView.Adapter<AppointmentAdapter.ViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemAppointmentBinding.inflate(
            android.view.LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = appointments[position]
        holder.binding.apply {
            tvType.text = item.type
            tvDay.text = item.day
            tvMonth.text = item.month
            tvTime.text = item.time
            tvServiceName.text = item.serviceName
            tvAddress.text = item.address
            tvName.text = item.name
            tvPhoneNumber.text = item.phoneNumber
            tvPatientTag.text = item.patientTag
            tvStatus.text = item.status

            root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun getItemCount() = appointments.size


    fun updateData(newList: List<Appointments>) {
        this.appointments = newList
        notifyDataSetChanged()
    }
    inner class ViewHolder(val binding: ItemAppointmentBinding) : RecyclerView.ViewHolder(binding.root)

}