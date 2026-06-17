package com.edubridge.easpemob.ui.instructor.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentInstructorHomeBinding

class InstructorHomeFragment : Fragment() {
    private var _binding: FragmentInstructorHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val sessionManager = SessionManager(requireContext())
        binding.tvInstructorGreeting.text = "Halo, ${sessionManager.getUserName()}!"
        
        setupClickListeners()
        fetchStats()
    }

    private fun setupClickListeners() {
        binding.btnAddMaterial.setOnClickListener {
            findNavController().navigate(R.id.instructorMaterialFragment)
        }
        
        binding.btnCreateQuiz.setOnClickListener {
            findNavController().navigate(R.id.instructorQuizFragment)
        }
        
        binding.btnViewSubmissions.setOnClickListener {
            findNavController().navigate(R.id.instructorAssignmentFragment)
        }
        
        binding.btnManageStudents.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }

        binding.tvViewAllSubmissions.setOnClickListener {
            findNavController().navigate(R.id.instructorAssignmentFragment)
        }

        binding.btnActionGrade.setOnClickListener {
            // Langsung ke daftar pengumpulan jika memungkinkan, 
            // atau ke fragment utama tugas
            findNavController().navigate(R.id.instructorAssignmentFragment)
        }
    }

    private fun fetchStats() {
        // Data statistik dummy (Bisa dihubungkan ke repository/Firestore nantinya)
        binding.tvTotalMaterials.text = "12"
        binding.tvTotalQuizzes.text = "3"
        binding.tvTotalStudents.text = "45"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}