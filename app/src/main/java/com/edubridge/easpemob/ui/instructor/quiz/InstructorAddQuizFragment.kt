package com.edubridge.easpemob.ui.instructor.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.data.model.Quiz
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentInstructorAddQuizBinding
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

class InstructorAddQuizFragment : Fragment() {
    private var _binding: FragmentInstructorAddQuizBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private var quizId: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorAddQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        quizId = arguments?.getString("quizId")
        val title = arguments?.getString("title")

        if (quizId != null) {
            binding.tvHeaderTitle.text = "Edit Kuis"
            binding.etQuizTitle.setText(title)
            binding.btnSaveQuiz.text = "Update Kuis"
        }

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSaveQuiz.setOnClickListener {
            saveQuiz()
        }
    }

    private fun saveQuiz() {
        val title = binding.etQuizTitle.text.toString()
        val sessionManager = SessionManager(requireContext())

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), "Judul kuis tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        binding.pbSave.visibility = View.VISIBLE
        binding.btnSaveQuiz.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (quizId != null) {
                    val updatedQuiz = Quiz(
                        id = quizId!!,
                        title = title,
                        instructorId = sessionManager.getUserId() ?: "",
                        createdAt = Timestamp.now()
                    )
                    repository.updateQuiz(updatedQuiz)
                    Toast.makeText(requireContext(), "Kuis berhasil diperbarui", Toast.LENGTH_SHORT).show()
                } else {
                    val quiz = Quiz(
                        title = title,
                        instructorId = sessionManager.getUserId() ?: "",
                        createdAt = Timestamp.now()
                    )
                    repository.addQuiz(quiz)
                    Toast.makeText(requireContext(), "Kuis berhasil dibuat", Toast.LENGTH_SHORT).show()
                }
                binding.pbSave.visibility = View.GONE
                findNavController().popBackStack()
            } catch (e: Exception) {
                binding.pbSave.visibility = View.GONE
                binding.btnSaveQuiz.isEnabled = true
                Toast.makeText(requireContext(), "Gagal menyimpan kuis: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}