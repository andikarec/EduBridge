package com.edubridge.easpemob.ui.student.material

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.databinding.FragmentMaterialDetailBinding

class MaterialDetailFragment : Fragment() {
    private var _binding: FragmentMaterialDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMaterialDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val title = arguments?.getString("title") ?: "Materi"
        binding.tvDetailTitle.text = title

        setupRoadmap(title)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Navigate to Chat Konsultasi
        binding.btnMessageDetail.setOnClickListener {
            findNavController().navigate(R.id.action_materialDetailFragment_to_chatFragment)
        }
    }

    private fun setupRoadmap(title: String) {
        when (title) {
            "Bahasa Indonesia" -> {
                binding.tvRoadmapTitle.text = "PETA BAHASA INDONESIA\nSEMESTER 1"
                binding.tvBab1Title.text = "BAB 1: DEFINISI BAHASA INDONESIA"
                binding.tvBab2Title.text = "BAB 2: EJAAN YANG BENAR"
                binding.tvBab3Title.text = "BAB 3: TATA BAHASA"
            }
            "Matematika" -> {
                binding.tvRoadmapTitle.text = "PETA MATEMATIKA\nSEMESTER 1"
                binding.tvBab1Title.text = "BAB 1: ALJABAR"
                binding.tvBab2Title.text = "BAB 2: GEOMETRI"
                binding.tvBab3Title.text = "BAB 3: STATISTIKA"
            }
            "IPA Terpadu" -> {
                binding.tvRoadmapTitle.text = "PETA IPA TERPADU\nSEMESTER 1"
                binding.tvBab1Title.text = "BAB 1: FISIKA DASAR"
                binding.tvBab2Title.text = "BAB 2: KIMIA DASAR"
                binding.tvBab3Title.text = "BAB 3: BIOLOGI DASAR"
            }
            else -> {
                binding.tvRoadmapTitle.text = "PETA MATERI\nSEMESTER 1"
            }
        }

        binding.btnContinue.setOnClickListener {
            val bundle = Bundle().apply {
                putString("title", title)
            }
            findNavController().navigate(R.id.action_materialDetailFragment_to_materialStudyFragment, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}