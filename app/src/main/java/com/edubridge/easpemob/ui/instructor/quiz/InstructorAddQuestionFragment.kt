package com.edubridge.easpemob.ui.instructor.quiz

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.model.Question
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentInstructorAddQuestionBinding
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class InstructorAddQuestionFragment : Fragment() {
    private var _binding: FragmentInstructorAddQuestionBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private var quizId: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorAddQuestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        quizId = arguments?.getString("quizId")
        val quizTitle = arguments?.getString("quizTitle")
        binding.tvHeaderTitle.text = "Kuis: $quizTitle"

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSaveQuestion.setOnClickListener {
            saveQuestion()
        }
    }

    private fun saveQuestion() {
        val questionText = binding.etQuestion.text.toString()
        val opt1 = binding.etOption1.text.toString()
        val opt2 = binding.etOption2.text.toString()
        val opt3 = binding.etOption3.text.toString()
        val opt4 = binding.etOption4.text.toString()

        val selectedRadioId = binding.rgCorrectAnswer.checkedRadioButtonId
        val correctAnswerIndex = when (selectedRadioId) {
            R.id.rb_1 -> 0
            R.id.rb_2 -> 1
            R.id.rb_3 -> 2
            R.id.rb_4 -> 3
            else -> -1
        }

        if (questionText.isEmpty() || opt1.isEmpty() || opt2.isEmpty() || opt3.isEmpty() || opt4.isEmpty() || correctAnswerIndex == -1) {
            Toast.makeText(requireContext(), "Harap isi semua field dan pilih jawaban benar", Toast.LENGTH_SHORT).show()
            return
        }

        val question = Question(
            quizId = quizId ?: "",
            questionText = questionText,
            options = listOf(opt1, opt2, opt3, opt4),
            correctAnswerIndex = correctAnswerIndex
        )

        binding.pbSave.visibility = View.VISIBLE
        binding.btnSaveQuestion.isEnabled = false

        MainScope().launch {
            try {
                repository.addQuestion(question)
                binding.pbSave.visibility = View.GONE
                binding.btnSaveQuestion.isEnabled = true
                Toast.makeText(requireContext(), "Soal berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                
                // Clear fields for next question
                clearFields()
            } catch (e: Exception) {
                binding.pbSave.visibility = View.GONE
                binding.btnSaveQuestion.isEnabled = true
                Toast.makeText(requireContext(), "Gagal menambahkan soal: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearFields() {
        binding.etQuestion.text?.clear()
        binding.etOption1.text?.clear()
        binding.etOption2.text?.clear()
        binding.etOption3.text?.clear()
        binding.etOption4.text?.clear()
        binding.rgCorrectAnswer.clearCheck()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}