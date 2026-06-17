package com.edubridge.easpemob.ui.student.material

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.Material
import com.edubridge.easpemob.databinding.ItemMaterialBinding
import android.graphics.Color
import com.edubridge.easpemob.R

class MaterialAdapter(
    private val materials: List<Material>,
    private val onItemClick: (Material) -> Unit
) : RecyclerView.Adapter<MaterialAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMaterialBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMaterialBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val material = materials[position]
        holder.binding.tvMaterialTitle.text = material.title
        holder.binding.tvMaterialDesc.text = material.description
        holder.binding.tvCategory.text = material.category.uppercase()
        holder.binding.tvChapters.text = material.chapters
        holder.binding.pbProgress.progress = material.progress
        holder.binding.tvProgressPercent.text = "${material.progress}%"

        // Dynamic Badge
        if (material.badge.isNotEmpty()) {
            holder.binding.cardBadge.visibility = android.view.View.VISIBLE
            holder.binding.tvBadge.text = material.badge.uppercase()
            
            // Set badge colors based on text
            when (material.badge.uppercase()) {
                "TRENDING" -> {
                    holder.binding.cardBadge.setCardBackgroundColor(Color.parseColor("#E0F2F1"))
                    holder.binding.tvBadge.setTextColor(Color.parseColor("#009688"))
                }
                "NEW" -> {
                    holder.binding.cardBadge.setCardBackgroundColor(Color.parseColor("#E8EAF6"))
                    holder.binding.tvBadge.setTextColor(Color.parseColor("#3F51B5"))
                }
                else -> {
                    holder.binding.cardBadge.setCardBackgroundColor(Color.parseColor("#F5F5F5"))
                    holder.binding.tvBadge.setTextColor(Color.parseColor("#757575"))
                }
            }
        } else {
            holder.binding.cardBadge.visibility = android.view.View.GONE
        }

        // Category card color
        when (material.category.uppercase()) {
            "BAHASA" -> {
                holder.binding.cardCategory.setCardBackgroundColor(Color.parseColor("#E3F2FD"))
                holder.binding.tvCategory.setTextColor(Color.parseColor("#1E88E5"))
                holder.binding.ivMaterialIcon.setImageResource(R.drawable.ic_launcher_foreground) // Use appropriate icons
            }
            "SAINS" -> {
                holder.binding.cardCategory.setCardBackgroundColor(Color.parseColor("#FFEBEE"))
                holder.binding.tvCategory.setTextColor(Color.parseColor("#E53935"))
            }
            "MATEMATIKA" -> {
                holder.binding.cardCategory.setCardBackgroundColor(Color.parseColor("#FFF3E0"))
                holder.binding.tvCategory.setTextColor(Color.parseColor("#FB8C00"))
            }
        }

        holder.itemView.setOnClickListener { onItemClick(material) }
    }

    override fun getItemCount(): Int = materials.size
}