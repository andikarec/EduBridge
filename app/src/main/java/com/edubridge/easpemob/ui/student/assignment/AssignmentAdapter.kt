package com.edubridge.easpemob.ui.student.assignment

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.model.Assignment
import com.edubridge.easpemob.databinding.ItemAssignmentBinding
import java.text.SimpleDateFormat
import java.util.Locale

class AssignmentAdapter(
    private var assignments: List<Assignment>,
    private val onItemClick: (Assignment) -> Unit
) : RecyclerView.Adapter<AssignmentAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemAssignmentBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAssignmentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val assignment = assignments[position]
        val context = holder.itemView.context
        
        holder.binding.tvAssignmentTitle.text = assignment.title
        holder.binding.tvAssignmentDesc.text = assignment.description
        
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        val deadlineDate = assignment.deadline?.toDate()
        val deadlineStr = deadlineDate?.let { sdf.format(it) } ?: "-"
        holder.binding.tvDeadline.text = "Deadline: $deadlineStr"

        // Logic based on subject name as requested
        val title = assignment.title.lowercase()
        when {
            title.contains("matematika") -> {
                // SELESAI
                holder.binding.tvStatusLabel.text = "Selesai"
                holder.binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(context, R.color.green_light))
                holder.binding.tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.green_accent))
                
                holder.binding.btnAction.visibility = View.GONE
                holder.binding.cardAssignment.strokeWidth = 0
                holder.binding.tvDeadline.setTextColor(ContextCompat.getColor(context, R.color.grey_text))
                holder.binding.ivDeadlineIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.grey_text))
            }
            title.contains("ipa") -> {
                // TERLAMBAT
                holder.binding.tvStatusLabel.text = "Terlambat"
                holder.binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(context, R.color.red_light))
                holder.binding.tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.red_accent))
                
                holder.binding.btnAction.visibility = View.VISIBLE
                holder.binding.btnAction.text = "Kumpulkan Segera"
                holder.binding.btnAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.red_accent))
                
                holder.binding.cardAssignment.strokeWidth = 2
                holder.binding.cardAssignment.strokeColor = ContextCompat.getColor(context, R.color.red_accent)
                
                holder.binding.tvDeadline.setTextColor(ContextCompat.getColor(context, R.color.red_accent))
                holder.binding.ivDeadlineIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.red_accent))
            }
            else -> {
                // BELUM DIKUMPULKAN (Default for Bahasa Indonesia and others)
                holder.binding.tvStatusLabel.text = "Belum dikumpulkan"
                holder.binding.cardStatus.setCardBackgroundColor(ContextCompat.getColor(context, R.color.cyan_light))
                holder.binding.tvStatusLabel.setTextColor(ContextCompat.getColor(context, R.color.cyan_accent))
                
                holder.binding.btnAction.visibility = View.VISIBLE
                holder.binding.btnAction.text = "Kumpulkan Tugas"
                holder.binding.btnAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.blue_primary))
                
                holder.binding.cardAssignment.strokeWidth = 0
                holder.binding.tvDeadline.setTextColor(ContextCompat.getColor(context, R.color.grey_text))
                holder.binding.ivDeadlineIcon.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.grey_text))
            }
        }

        // Set Category Badge
        val category = when {
            title.contains("bahasa") -> "BAHASA"
            title.contains("matematika") || title.contains("ipa") -> "SAINS"
            else -> "SOSIAL"
        }
        holder.binding.tvCategory.text = category
        
        holder.binding.btnAction.setOnClickListener { onItemClick(assignment) }
        holder.itemView.setOnClickListener { onItemClick(assignment) }
    }

    fun updateData(newAssignments: List<Assignment>) {
        assignments = newAssignments
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = assignments.size
}