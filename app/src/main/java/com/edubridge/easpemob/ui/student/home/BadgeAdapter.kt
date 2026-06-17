package com.edubridge.easpemob.ui.student.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.databinding.ItemBadgeBinding

data class SummaryStat(
    val value: String,
    val label: String
)

class BadgeAdapter(private val stats: List<SummaryStat>) : RecyclerView.Adapter<BadgeAdapter.ViewHolder>() {
    class ViewHolder(val binding: ItemBadgeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBadgeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stat = stats[position]
        holder.binding.tvBadgeValue.text = stat.value
        holder.binding.tvBadgeName.text = stat.label
    }

    override fun getItemCount(): Int = stats.size
}