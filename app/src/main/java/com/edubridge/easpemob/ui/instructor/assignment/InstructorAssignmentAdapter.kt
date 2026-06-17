package com.edubridge.easpemob.ui.instructor.assignment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.Assignment
import com.edubridge.easpemob.databinding.ItemAssignmentInstructorBinding
import java.text.SimpleDateFormat
import java.util.Locale

class InstructorAssignmentAdapter(
    private var assignments: List<Assignment>,
    private val onEditClick: (Assignment) -> Unit,
    private val onDeleteClick: (Assignment) -> Unit
) : RecyclerView.Adapter<InstructorAssignmentAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemAssignmentInstructorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAssignmentInstructorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val assignment = assignments[position]
        holder.binding.tvAssignmentTitle.text = assignment.title
        
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val deadlineStr = assignment.deadline?.toDate()?.let { sdf.format(it) } ?: "-"
        holder.binding.tvDeadline.text = "Deadline: $deadlineStr"
        
        holder.binding.btnEdit.setOnClickListener { onEditClick(assignment) }
        holder.binding.btnDelete.setOnClickListener { onDeleteClick(assignment) }
    }

    override fun getItemCount(): Int = assignments.size

    fun updateData(newList: List<Assignment>) {
        assignments = newList
        notifyDataSetChanged()
    }
}