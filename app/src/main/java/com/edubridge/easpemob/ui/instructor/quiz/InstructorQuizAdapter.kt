package com.edubridge.easpemob.ui.instructor.quiz

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.Quiz
import com.edubridge.easpemob.databinding.ItemQuizInstructorBinding

class InstructorQuizAdapter(
    private var quizzes: List<Quiz>,
    private val onEditClick: (Quiz) -> Unit,
    private val onDeleteClick: (Quiz) -> Unit,
    private val onManageQuestionsClick: (Quiz) -> Unit
) : RecyclerView.Adapter<InstructorQuizAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemQuizInstructorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQuizInstructorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val quiz = quizzes[position]
        
        holder.binding.tvQuizTitle.text = quiz.title
        holder.binding.tvQuizDesc.text = "Kuis Pembelajaran" // Bisa disesuaikan jika ada field deskripsi
        holder.binding.tvCategory.text = if (quiz.title.contains("Matematika", true)) "Sains" else "Umum"
        
        holder.binding.btnEdit.setOnClickListener { onEditClick(quiz) }
        holder.binding.btnDelete.setOnClickListener { onDeleteClick(quiz) }
        holder.binding.btnManageQuestions.setOnClickListener { onManageQuestionsClick(quiz) }
    }

    override fun getItemCount(): Int = quizzes.size

    fun updateData(newList: List<Quiz>) {
        quizzes = newList
        notifyDataSetChanged()
    }
}