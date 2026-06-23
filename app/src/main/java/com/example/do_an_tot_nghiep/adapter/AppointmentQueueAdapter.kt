package com.example.do_an_tot_nghiep.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.do_an_tot_nghiep.databinding.ItemQueueAppointmentBinding
import com.example.do_an_tot_nghiep.helper.Helper.formatQueueStatus
import com.example.do_an_tot_nghiep.helper.Helper.formatStatus
import com.example.do_an_tot_nghiep.model.Appointments

class AppointmentQueueAdapter(
    private var list: List<Appointments>,
    private val onDetailClick: (Appointments) -> Unit,
    private val onAlarmClick: (Appointments) -> Unit
) : RecyclerView.Adapter<AppointmentQueueAdapter.ViewHolder>() {

    fun updateData(newList: List<Appointments>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQueueAppointmentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val appointment = list[position]
        val isCompleted = appointment.queueStatus == "COMPLETED"
        holder.binding.apply {
            tvTime.text = "${appointment.time}, ${appointment.day} ${appointment.month} ${appointment.year}"
            tvStt.text = appointment.queuePosition?.let { String.format("%02d", it) } ?: "N/A"
            if (isCompleted) {
                tvTitle.text = "Lịch khám đã hoàn thành"
                tvStatus.text = "Xem kết quả"

            } else {
                tvTitle.text = "Đang khám: ${appointment.currentExaminingOrder?.let { String.format("%02d", it) } ?: "N/A"}"
                tvStatus.text = formatQueueStatus(appointment.queueStatus)

            }

            tvName.text = "Bệnh nhân: ${appointment.name}"
            tvReason.text = "Lý do khám: ${appointment.serviceName}"
            tvDoctor.text = "Bác sĩ: ${appointment.doctorName ?: "Đang cập nhật"}"
            tvLocation.text = "Phòng: ${appointment.specialization ?: "Đang cập nhật"}"

            root.setOnClickListener { onDetailClick(appointment) }
        }
    }

    override fun getItemCount() = list.size

    inner class ViewHolder(val binding: ItemQueueAppointmentBinding) :
        RecyclerView.ViewHolder(binding.root)
}