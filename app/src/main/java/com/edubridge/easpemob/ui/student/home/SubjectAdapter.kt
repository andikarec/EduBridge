package com.edubridge.easpemob.ui.student.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.Material
import com.edubridge.easpemob.databinding.ItemSubjectBinding

class SubjectAdapter(
    private val subjects: List<Material>,
    private val onItemClick: (Material) -> Unit
) : RecyclerView.Adapter<SubjectAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemSubjectBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val subject = subjects[position]
        holder.binding.tvSubjectName.text = subject.title
        holder.binding.tvSubjectDesc.text = subject.chapters

        val iconRes = when {
            subject.title.contains("Matematika", ignoreCase = true) -> android.R.drawable.ic_menu_edit
            subject.title.contains("Bahasa", ignoreCase = true) -> android.R.drawable.ic_menu_agenda
            subject.title.contains("IPA", ignoreCase = true) || subject.title.contains("Sains", ignoreCase = true) -> android.R.drawable.ic_menu_compass
            else -> android.R.drawable.ic_menu_info_details
        }
        holder.binding.ivSubjectIcon.setImageResource(iconRes)

        holder.itemView.setOnClickListener { onItemClick(subject) }
    }

    override fun getItemCount(): Int = subjects.size
}