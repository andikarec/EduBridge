package com.edubridge.easpemob.ui.student.quiz

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.Quiz
import com.edubridge.easpemob.databinding.ItemQuizBinding

class QuizAdapter(
    private var quizzes: List<Quiz>,
    private val onStartClick: (Quiz) -> Unit
) : RecyclerView.Adapter<QuizAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemQuizBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemQuizBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val quiz = quizzes[position]
        
        // Mengisi data sesuai desain kuis Matematika
        if (quiz.title.equals("Matematika", ignoreCase = true)) {
            holder.binding.tvQuizTitle.text = "Matematika"
            holder.binding.tvQuizDesc.text = "Penjumlahan dan Pengurangan"
            holder.binding.tvCategory.text = "Sains"
            holder.binding.tvDeadline.text = "Deadline: 22 Mei 2024"
        } else {
            holder.binding.tvQuizTitle.text = quiz.title
            holder.binding.tvQuizDesc.text = "Kuis Pembelajaran"
            holder.binding.tvCategory.text = "Umum"
            holder.binding.tvDeadline.text = "Deadline: -"
        }

        holder.binding.btnStartQuiz.setOnClickListener { onStartClick(quiz) }
    }

    override fun getItemCount(): Int = quizzes.size

    fun updateData(newList: List<Quiz>) {
        quizzes = newList
        notifyDataSetChanged()
    }
}