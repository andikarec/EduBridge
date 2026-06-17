package com.edubridge.easpemob.ui.instructor.quiz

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
import com.edubridge.easpemob.data.model.Quiz
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentInstructorQuizBinding
import kotlinx.coroutines.launch

class InstructorQuizFragment : Fragment() {
    private var _binding: FragmentInstructorQuizBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private lateinit var adapter: InstructorQuizAdapter
    private var allQuizzes: List<Quiz> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorQuizBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupFilterButtons()

        binding.fabAddQuiz.setOnClickListener {
            findNavController().navigate(R.id.action_instructorQuizFragment_to_instructorAddQuizFragment)
        }

        binding.btnViewAllResults.setOnClickListener {
            findNavController().navigate(R.id.action_instructorQuizFragment_to_instructorQuizResultsFragment)
        }

        loadQuizzes()
    }

    private fun setupRecyclerView() {
        adapter = InstructorQuizAdapter(
            emptyList(),
            onEditClick = { quiz ->
                val bundle = Bundle().apply {
                    putString("quizId", quiz.id)
                    putString("title", quiz.title)
                }
                findNavController().navigate(R.id.action_instructorQuizFragment_to_instructorAddQuizFragment, bundle)
            },
            onDeleteClick = { quiz ->
                showDeleteDialog(quiz.id)
            },
            onManageQuestionsClick = { quiz ->
                val bundle = Bundle().apply {
                    putString("quizId", quiz.id)
                    putString("quizTitle", quiz.title)
                }
                findNavController().navigate(R.id.action_instructorQuizFragment_to_instructorAddQuestionFragment, bundle)
            }
        )
        binding.rvInstructorQuizzes.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearchQuiz.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterQuizzes(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterQuizzes(query: String) {
        val filtered = allQuizzes.filter {
            it.title.lowercase().contains(query.lowercase())
        }
        adapter.updateData(filtered)
    }

    private fun setupFilterButtons() {
        binding.btnFilterAll.setOnClickListener {
            updateFilterUI(it)
            adapter.updateData(allQuizzes)
        }
        binding.btnFilterBahasa.setOnClickListener {
            updateFilterUI(it)
            val filtered = allQuizzes.filter { it.title.lowercase().contains("bahasa") }
            adapter.updateData(filtered)
        }
        binding.btnFilterMatematika.setOnClickListener {
            updateFilterUI(it)
            val filtered = allQuizzes.filter { it.title.lowercase().contains("matematika") }
            adapter.updateData(filtered)
        }
        binding.btnFilterIpa.setOnClickListener {
            updateFilterUI(it)
            val filtered = allQuizzes.filter { it.title.lowercase().contains("ipa") }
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

    private fun loadQuizzes() {
        binding.pbInstructorQuizzes.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val quizzes = repository.getQuizzes()
                allQuizzes = quizzes
                binding.pbInstructorQuizzes.visibility = View.GONE
                adapter.updateData(allQuizzes)
            } catch (e: Exception) {
                binding.pbInstructorQuizzes.visibility = View.GONE
                Toast.makeText(requireContext(), "Gagal memuat kuis: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteDialog(quizId: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Kuis")
            .setMessage("Apakah Anda yakin ingin menghapus kuis ini?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteQuiz(quizId)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteQuiz(id: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.deleteQuiz(id)
                Toast.makeText(requireContext(), "Kuis berhasil dihapus", Toast.LENGTH_SHORT).show()
                loadQuizzes()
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