package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ItemNearestAppointmentBinding
import com.example.do_an_tot_nghiep.helper.Helper.formatQueueStatus
import com.example.do_an_tot_nghiep.helper.Helper.formatStatus
import com.example.do_an_tot_nghiep.model.Appointments
import java.util.Date

class NearestAppointmentAdapter(
    private var list: List<Appointments>,
    private val onDetailClick: (Appointments) -> Unit,
    private val onAlarmClick: (Appointments) -> Unit
) : RecyclerView.Adapter<NearestAppointmentAdapter.ViewHolder>() {

    fun updateData(newList: List<Appointments>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNearestAppointmentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val appointment = list[position]
        holder.binding.apply {
            // Thêm các toán tử an toàn ?: ""
            tvStatus.text = formatStatus(appointment.status ?: "")
            tvTime.text = "${appointment.time ?: ""}, ${appointment.day ?: ""} ${appointment.month ?: ""} ${appointment.year ?: ""}"

            // calculateTime đã handle null date bên trong
            tvStt.text = calculateTime(appointment.fullDate)

            tvName.text = "Bệnh nhân: ${appointment.name ?: "N/A"}"
            tvService.text = "Lý do khám: ${appointment.serviceName ?: "N/A"}"

            root.setOnClickListener { onDetailClick(appointment) }
            btnSetAlarm.setOnClickListener { onAlarmClick(appointment) }
            tvDetail.setOnClickListener { onDetailClick(appointment) }
        }
    }

    override fun getItemCount() = list.size

    private fun calculateTime(date: Date?): String {
        if (date == null) return ""
        val diff = date.time - Date().time
        if (diff <= 0) return "Đã đến giờ"
        val minutes = diff / 1000 / 60
        val hours = minutes / 60
        val days = hours / 24
        return when {
            days > 0 -> "Còn $days ngày ${hours % 24} giờ"
            hours > 0 -> "Còn $hours giờ ${minutes % 60} phút"
            else -> "Còn $minutes phút"
        }
    }

    inner class ViewHolder(val binding: ItemNearestAppointmentBinding) :
        RecyclerView.ViewHolder(binding.root)
}
