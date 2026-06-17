package com.edubridge.easpemob.ui.instructor.assignment

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentInstructorSubmissionListBinding
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class InstructorSubmissionListFragment : Fragment() {
    private var _binding: FragmentInstructorSubmissionListBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private var assignmentId: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorSubmissionListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        assignmentId = arguments?.getString("assignmentId")
        val assignmentTitle = arguments?.getString("assignmentTitle")
        binding.tvTitle.text = "Pengumpulan: $assignmentTitle"

        loadSubmissions()
    }

    private fun loadSubmissions() {
        val id = assignmentId ?: return
        binding.pbSubmissions.visibility = View.VISIBLE
        MainScope().launch {
            try {
                val submissions = repository.getSubmissions(id)
                binding.pbSubmissions.visibility = View.GONE
                binding.rvSubmissions.adapter = SubmissionAdapter(submissions) { submission ->
                    showGradeDialog(submission.id)
                }
            } catch (e: Exception) {
                binding.pbSubmissions.visibility = View.GONE
                Toast.makeText(requireContext(), "Gagal memuat pengumpulan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showGradeDialog(submissionId: String) {
        val editText = EditText(requireContext())
        editText.inputType = InputType.TYPE_CLASS_NUMBER
        editText.hint = "Masukkan nilai (0-100)"

        AlertDialog.Builder(requireContext())
            .setTitle("Beri Nilai")
            .setView(editText)
            .setPositiveButton("Simpan") { _, _ ->
                val gradeStr = editText.text.toString()
                if (gradeStr.isNotEmpty()) {
                    val grade = gradeStr.toInt()
                    updateGrade(submissionId, grade)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateGrade(submissionId: String, grade: Int) {
        MainScope().launch {
            try {
                repository.updateSubmissionGrade(submissionId, grade)
                Toast.makeText(requireContext(), "Nilai berhasil diperbarui", Toast.LENGTH_SHORT).show()
                loadSubmissions() // Refresh list
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memperbarui nilai: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}