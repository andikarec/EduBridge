package com.edubridge.easpemob.ui.student.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.model.Quiz
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentQuizListBinding
import kotlinx.coroutines.launch

class QuizListFragment : Fragment() {
    private var _binding: FragmentQuizListBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentQuizListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadQuizzes()
    }

    private fun loadQuizzes() {
        binding.pbQuizzes.visibility = View.VISIBLE
        
        // Buat data dummy Matematika agar pasti muncul
        val dummyQuizzes = listOf(
            Quiz(id = "dummy_math", title = "Matematika")
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val remoteQuizzes = repository.getQuizzes()
                binding.pbQuizzes.visibility = View.GONE
                
                // Gabungkan data dummy dengan data dari server (jika ada)
                val finalQuizzes = if (remoteQuizzes.isEmpty()) dummyQuizzes else remoteQuizzes
                
                binding.rvQuizzes.adapter = QuizAdapter(finalQuizzes) { quiz ->
                    val bundle = Bundle().apply {
                        putString("quizId", quiz.id)
                        putString("quizTitle", quiz.title)
                    }
                    findNavController().navigate(R.id.action_quizListFragment_to_quizPlayFragment, bundle)
                }
            } catch (e: Exception) {
                binding.pbQuizzes.visibility = View.GONE
                // Jika gagal koneksi, tetap tampilkan data dummy
                binding.rvQuizzes.adapter = QuizAdapter(dummyQuizzes) { quiz ->
                    val bundle = Bundle().apply {
                        putString("quizId", quiz.id)
                        putString("quizTitle", quiz.title)
                    }
                    findNavController().navigate(R.id.action_quizListFragment_to_quizPlayFragment, bundle)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}