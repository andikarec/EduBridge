package com.edubridge.easpemob.ui.instructor.material

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.Material
import com.edubridge.easpemob.databinding.ItemMaterialInstructorBinding

class InstructorMaterialAdapter(
    private var materials: List<Material>,
    private val onEditClick: (Material) -> Unit,
    private val onDeleteClick: (Material) -> Unit,
    private val onChatClick: (Material) -> Unit
) : RecyclerView.Adapter<InstructorMaterialAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMaterialInstructorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMaterialInstructorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val material = materials[position]
        holder.binding.tvMaterialTitle.text = material.title
        holder.binding.tvMaterialDesc.text = material.description
        holder.binding.tvMaterialInfo.text = "${material.category} • ${material.chapters}"
        
        holder.binding.btnEdit.setOnClickListener { onEditClick(material) }
        holder.binding.btnDelete.setOnClickListener { onDeleteClick(material) }
        holder.binding.btnChat.setOnClickListener { onChatClick(material) }
    }

    override fun getItemCount(): Int = materials.size

    fun updateData(newList: List<Material>) {
        materials = newList
        notifyDataSetChanged()
    }
}