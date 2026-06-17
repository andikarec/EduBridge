package com.edubridge.easpemob.ui.instructor.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentInstructorQuizResultsBinding
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class InstructorQuizResultsFragment : Fragment() {
    private var _binding: FragmentInstructorQuizResultsBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorQuizResultsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadAllResults()
    }

    private fun loadAllResults() {
        binding.pbLoading.visibility = View.VISIBLE
        MainScope().launch {
            try {
                val results = repository.getAllQuizResults()
                binding.pbLoading.visibility = View.GONE
                binding.rvAllResults.adapter = QuizResultInstructorAdapter(results)
            } catch (e: Exception) {
                binding.pbLoading.visibility = View.GONE
                Toast.makeText(requireContext(), "Gagal memuat hasil kuis: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}