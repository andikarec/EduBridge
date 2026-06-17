package com.edubridge.easpemob.ui.instructor.assignment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.Submission
import com.edubridge.easpemob.databinding.ItemSubmissionBinding
import java.text.SimpleDateFormat
import java.util.Locale

class SubmissionAdapter(
    private val submissions: List<Submission>,
    private val onGradeClick: (Submission) -> Unit
) : RecyclerView.Adapter<SubmissionAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemSubmissionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubmissionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val submission = submissions[position]
        holder.binding.tvStudentName.text = submission.studentName
        
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        val dateStr = sdf.format(submission.submittedAt.toDate())
        holder.binding.tvSubmittedAt.text = "Dikumpulkan pada: $dateStr"
        
        holder.binding.tvAnswerPreview.text = submission.answer
        holder.binding.tvGrade.text = "Nilai: ${submission.grade ?: "-"}"
        
        holder.binding.btnGrade.setOnClickListener { onGradeClick(submission) }
    }

    override fun getItemCount(): Int = submissions.size
}