package com.edubridge.easpemob.ui.student.home

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.databinding.ItemSubjectPerformanceBinding

data class SubjectPerformance(
    val name: String,
    val semester: String,
    val totalScore: Int,
    val assignmentScore: Int,
    val quizScore: Int,
    val utsScore: Int,
    val startColor: Int,
    val endColor: Int,
    val iconRes: Int
)

class PerformanceAdapter(private val list: List<SubjectPerformance>) :
    RecyclerView.Adapter<PerformanceAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemSubjectPerformanceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubjectPerformanceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]
        holder.binding.tvSubjectName.text = data.name
        holder.binding.tvSemester.text = data.semester
        holder.binding.tvTotalScore.text = data.totalScore.toString()
        holder.binding.tvAssignmentScore.text = data.assignmentScore.toString()
        holder.binding.tvQuizScore.text = data.quizScore.toString()
        holder.binding.tvUtsScore.text = data.utsScore.toString()
        holder.binding.ivSubjectIcon.setImageResource(data.iconRes)

        val gradient = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(data.startColor, data.endColor)
        )
        gradient.cornerRadius = 28f * holder.itemView.context.resources.displayMetrics.density
        holder.binding.llBackground.background = gradient
    }

    override fun getItemCount(): Int = list.size
}