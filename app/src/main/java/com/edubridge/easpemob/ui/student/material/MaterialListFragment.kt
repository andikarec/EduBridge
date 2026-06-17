package com.edubridge.easpemob.ui.student.material

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.model.Material
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentMaterialListBinding
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MaterialListFragment : Fragment() {
    private var _binding: FragmentMaterialListBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMaterialListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadMaterials()
    }

    private fun loadMaterials() {
        binding.pbMaterials.visibility = View.VISIBLE
        MainScope().launch {
            try {
                var materials = repository.getMaterials()
                
                // If no materials in Firestore, show sample data for demo
                if (materials.isEmpty()) {
                    materials = listOf(
                        Material(
                            id = "1",
                            title = "Bahasa Indonesia",
                            description = "Definisi, ejaan, dan tata bahasa.",
                            category = "BAHASA",
                            chapters = "12 Bab",
                            progress = 80,
                            badge = "TRENDING"
                        ),
                        Material(
                            id = "2",
                            title = "IPA Terpadu",
                            description = "Fisika, Kimia, dan Biologi dasar.",
                            category = "SAINS",
                            chapters = "14 Bab",
                            progress = 50,
                            badge = "NEW"
                        ),
                        Material(
                            id = "3",
                            title = "Matematika",
                            description = "Aljabar, Geometri, Statistika.",
                            category = "MATEMATIKA",
                            chapters = "18 Bab",
                            progress = 85
                        )
                    )
                }

                binding.pbMaterials.visibility = View.GONE
                binding.rvMaterials.adapter = MaterialAdapter(materials) { material ->
                    val bundle = Bundle().apply {
                        putString("materialId", material.id)
                        putString("title", material.title)
                        putString("instructor", material.instructorName)
                        putString("content", material.content)
                        putString("videoUrl", material.videoUrl)
                    }
                    findNavController().navigate(R.id.action_materialListFragment_to_materialDetailFragment, bundle)
                }
            } catch (e: Exception) {
                binding.pbMaterials.visibility = View.GONE
                Toast.makeText(requireContext(), "Gagal memuat materi: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}