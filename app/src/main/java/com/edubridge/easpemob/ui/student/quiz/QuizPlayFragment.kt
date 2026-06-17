package com.edubridge.easpemob.ui.student.quiz

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.model.Question
import com.edubridge.easpemob.data.model.QuizResult
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentQuizPlayBinding
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

class QuizPlayFragment : Fragment() {
    private var _binding: FragmentQuizPlayBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    
    private var quizId: String? = null
    private var quizTitle: String? = null
    private var questions: List<Question> = emptyList()
    private var currentIndex = 0
    private var userAnswers = mutableMapOf<Int, Int>() // Index soal -> Index jawaban
    private var isReviewMode = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentQuizPlayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        quizId = arguments?.getString("quizId")
        quizTitle = arguments?.getString("quizTitle")

        setupUI()
        loadQuestions()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        
        binding.btnPrevious.setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                displayQuestion()
            }
        }

        binding.btnNextAction.setOnClickListener {
            if (isReviewMode) {
                if (currentIndex < questions.size - 1) {
                    currentIndex++
                    displayQuestion()
                } else {
                    findNavController().popBackStack()
                }
            } else {
                if (currentIndex < questions.size - 1) {
                    currentIndex++
                    displayQuestion()
                } else {
                    submitQuiz()
                }
            }
        }

        // Setup Option Clicks
        setupOptionClick(binding.cardOption1, 0)
        setupOptionClick(binding.cardOption2, 1)
        setupOptionClick(binding.cardOption3, 2)
        setupOptionClick(binding.cardOption4, 3)
    }

    private fun setupOptionClick(card: View, index: Int) {
        card.setOnClickListener {
            if (!isReviewMode) {
                userAnswers[currentIndex] = index
                updateOptionSelection()
                updateAnsweredCount()
            }
        }
    }

    private fun loadQuestions() {
        val id = quizId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                questions = repository.getQuestions(id)
                if (questions.isEmpty() && quizTitle?.contains("Matematika", true) == true) {
                    questions = getDummyQuestions()
                }
                
                if (questions.isNotEmpty()) {
                    binding.tvTotalQuestionsInfo.text = "${questions.size} Soal"
                    displayQuestion()
                } else {
                    Toast.makeText(requireContext(), "Soal tidak tersedia", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
            } catch (e: Exception) {
                questions = getDummyQuestions()
                displayQuestion()
            }
        }
    }

    private fun getDummyQuestions(): List<Question> {
        return listOf(
            Question(
                id = "1",
                questionText = "1. 100 + 100 =",
                options = listOf("200", "150", "300", "500"),
                correctAnswerIndex = 0
            ),
            Question(
                id = "2",
                questionText = "2. 100 - 100 =",
                options = listOf("50", "15", "30", "0"),
                correctAnswerIndex = 3
            )
        )
    }

    private fun displayQuestion() {
        val question = questions[currentIndex]
        binding.tvQuestionNumber.text = "Soal ${currentIndex + 1} dari ${questions.size}"
        binding.tvQuestionText.text = question.questionText
        
        binding.tvOption1.text = question.options.getOrNull(0) ?: ""
        binding.tvOption2.text = question.options.getOrNull(1) ?: ""
        binding.tvOption3.text = question.options.getOrNull(2) ?: ""
        binding.tvOption4.text = question.options.getOrNull(3) ?: ""
        
        updateOptionSelection()
        updateAnsweredCount()
        
        // Update Bottom Buttons
        binding.btnPrevious.isEnabled = currentIndex > 0
        if (isReviewMode) {
            binding.btnNextAction.text = if (currentIndex == questions.size - 1) "Selesai" else "Selanjutnya"
        } else {
            binding.btnNextAction.text = if (currentIndex == questions.size - 1) "Kumpulkan" else "Selanjutnya"
        }

        if (isReviewMode) {
            showReviewColors()
        } else {
            binding.cardDiscussionTip.visibility = View.GONE
        }
    }

    private fun updateOptionSelection() {
        val selected = userAnswers[currentIndex]
        val options = listOf(binding.rbOption1, binding.rbOption2, binding.rbOption3, binding.rbOption4)
        val cards = listOf(binding.cardOption1, binding.cardOption2, binding.cardOption3, binding.cardOption4)
        
        options.forEachIndexed { i, rb -> rb.isChecked = (i == selected) }
        cards.forEachIndexed { i, card -> 
            if (i == selected) {
                card.strokeColor = ContextCompat.getColor(requireContext(), R.color.blue_primary)
                card.strokeWidth = 4
            } else {
                card.strokeColor = ContextCompat.getColor(requireContext(), R.color.grey_text)
                card.strokeWidth = 1
            }
        }
    }

    private fun updateAnsweredCount() {
        binding.tvAnsweredCount.text = "${userAnswers.size} terjawab"
    }

    private fun submitQuiz() {
        var correctCount = 0
        questions.forEachIndexed { index, question ->
            if (userAnswers[index] == question.correctAnswerIndex) {
                correctCount++
            }
        }
        
        val score = (correctCount.toDouble() / questions.size * 100).toInt()
        val sessionManager = SessionManager(requireContext())
        
        val result = QuizResult(
            quizId = quizId ?: "",
            quizTitle = quizTitle ?: "Kuis",
            studentId = sessionManager.getUserId() ?: "",
            studentName = sessionManager.getUserName() ?: "Siswa",
            score = score,
            totalQuestions = questions.size,
            completedAt = Timestamp.now()
        )

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.saveQuizResult(result)
                Toast.makeText(requireContext(), "Kuis berhasil dikumpulkan. Skor: $score", Toast.LENGTH_LONG).show()
                isReviewMode = true
                currentIndex = 0
                binding.tvHeaderTitle.text = "PEMBAHASAN"
                displayQuestion()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal menyimpan hasil: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showReviewColors() {
        val question = questions[currentIndex]
        val userAnswer = userAnswers[currentIndex]
        val correctAnswer = question.correctAnswerIndex
        
        val cards = listOf(binding.cardOption1, binding.cardOption2, binding.cardOption3, binding.cardOption4)
        val rbs = listOf(binding.rbOption1, binding.rbOption2, binding.rbOption3, binding.rbOption4)
        
        cards.forEachIndexed { i, card ->
            when {
                i == correctAnswer -> {
                    card.strokeColor = ContextCompat.getColor(requireContext(), R.color.green_accent)
                    card.strokeWidth = 4
                    rbs[i].buttonTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.blue_primary))
                    rbs[i].isChecked = true
                }
                i == userAnswer && userAnswer != correctAnswer -> {
                    card.strokeColor = ContextCompat.getColor(requireContext(), R.color.red_accent)
                    card.strokeWidth = 4
                    rbs[i].buttonTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.red_accent))
                    rbs[i].isChecked = true
                }
                else -> {
                    card.strokeColor = ContextCompat.getColor(requireContext(), R.color.grey_text)
                    card.strokeWidth = 1
                    rbs[i].isChecked = false
                }
            }
        }

        binding.cardDiscussionTip.visibility = if (userAnswer != correctAnswer) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}