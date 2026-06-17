package com.edubridge.easpemob.ui.instructor.material

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.model.Material
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentInstructorMaterialBinding
import kotlinx.coroutines.launch

class InstructorMaterialFragment : Fragment() {
    private var _binding: FragmentInstructorMaterialBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private lateinit var adapter: InstructorMaterialAdapter
    private var allMaterials: List<Material> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorMaterialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupFilterButtons()

        binding.fabAddMaterial.setOnClickListener {
            findNavController().navigate(R.id.action_instructorMaterialFragment_to_instructorAddMaterialFragment)
        }

        loadMaterials()
    }

    private fun setupRecyclerView() {
        adapter = InstructorMaterialAdapter(
            emptyList(),
            onEditClick = { material ->
                val bundle = Bundle().apply {
                    putString("materialId", material.id)
                    putString("title", material.title)
                    putString("description", material.description)
                    putString("category", material.category)
                    putString("chapters", material.chapters.replace(" Bab", ""))
                }
                findNavController().navigate(R.id.action_instructorMaterialFragment_to_instructorAddMaterialFragment, bundle)
            },
            onDeleteClick = { material ->
                showDeleteDialog(material.id)
            },
            onChatClick = { material ->
                // Di sini biasanya navigasi ke daftar chat dari siswa untuk materi ini
                // Untuk sementara, kita arahkan ke ChatFragment dengan parameter yang sesuai
                val bundle = Bundle().apply {
                    putString("materialId", material.id)
                    putString("materialTitle", material.title)
                    putBoolean("isInstructor", true)
                }
                findNavController().navigate(R.id.chatFragment, bundle)
            }
        )
        binding.rvInstructorMaterials.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearchMaterial.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterMaterials(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterMaterials(query: String) {
        val filtered = allMaterials.filter {
            it.title.lowercase().contains(query.lowercase()) ||
            it.description.lowercase().contains(query.lowercase())
        }
        adapter.updateData(filtered)
    }

    private fun setupFilterButtons() {
        binding.btnFilterAll.setOnClickListener {
            updateFilterUI(it)
            adapter.updateData(allMaterials)
        }
        binding.btnFilterBahasa.setOnClickListener {
            updateFilterUI(it)
            val filtered = allMaterials.filter { it.category.lowercase().contains("bahasa") }
            adapter.updateData(filtered)
        }
        binding.btnFilterMatematika.setOnClickListener {
            updateFilterUI(it)
            val filtered = allMaterials.filter { it.category.lowercase().contains("matematika") }
            adapter.updateData(filtered)
        }
        binding.btnFilterIpa.setOnClickListener {
            updateFilterUI(it)
            val filtered = allMaterials.filter { it.category.lowercase().contains("ipa") }
            adapter.updateData(filtered)
        }
    }

    private fun updateFilterUI(selectedView: View) {
        val buttons = listOf(
            binding.btnFilterAll,
            binding.btnFilterBahasa,
            binding.btnFilterMatematika,
            binding.btnFilterIpa
        )
        buttons.forEach { btn ->
            if (btn == selectedView) {
                btn.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.primary_blue))
                btn.setTextColor(Color.WHITE)
            } else {
                btn.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
                btn.setTextColor(Color.BLACK)
            }
        }
    }

    private fun loadMaterials() {
        binding.pbInstructorMaterials.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val materials = repository.getMaterials()
                allMaterials = materials
                binding.pbInstructorMaterials.visibility = View.GONE
                adapter.updateData(allMaterials)
            } catch (e: Exception) {
                binding.pbInstructorMaterials.visibility = View.GONE
                Toast.makeText(requireContext(), "Gagal memuat materi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteDialog(materialId: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Materi")
            .setMessage("Apakah Anda yakin ingin menghapus materi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteMaterial(materialId)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteMaterial(id: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.deleteMaterial(id)
                Toast.makeText(requireContext(), "Materi berhasil dihapus", Toast.LENGTH_SHORT).show()
                loadMaterials()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal menghapus: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}