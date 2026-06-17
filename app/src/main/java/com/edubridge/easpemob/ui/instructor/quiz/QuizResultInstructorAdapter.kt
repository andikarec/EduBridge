package com.edubridge.easpemob.ui.instructor.quiz

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.QuizResult
import com.edubridge.easpemob.databinding.ItemQuizResultInstructorBinding
import java.text.SimpleDateFormat
import java.util.Locale

class QuizResultInstructorAdapter(private val results: List<QuizResult>) :
    RecyclerView.Adapter<QuizResultInstructorAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemQuizResultInstructorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQuizResultInstructorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val result = results[position]
        holder.binding.tvStudentName.text = result.studentName.ifEmpty { "Siswa ID: ${result.studentId}" }
        holder.binding.tvQuizTitle.text = result.quizTitle
        holder.binding.tvScore.text = "Skor: ${result.score}"
        
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        val dateStr = sdf.format(result.completedAt.toDate())
        holder.binding.tvDate.text = "Selesai pada: $dateStr"
    }

    override fun getItemCount(): Int = results.size
}