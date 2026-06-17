package com.edubridge.easpemob.ui.student.assignment

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.data.model.Submission
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentAssignmentSubmitBinding
import com.google.firebase.Timestamp
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class AssignmentSubmitFragment : Fragment() {
    private var _binding: FragmentAssignmentSubmitBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private var assignmentId: String? = null
    private var assignmentTitle: String? = null
    private var selectedFileUri: Uri? = null

    private val filePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedFileUri = result.data?.data
            selectedFileUri?.let { uri ->
                val fileName = getFileName(uri)
                binding.tvSelectedFile.text = fileName
                binding.tvSelectedFile.visibility = View.VISIBLE
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAssignmentSubmitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        assignmentId = arguments?.getString("assignmentId")
        assignmentTitle = arguments?.getString("assignmentTitle")

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.cardUpload.setOnClickListener {
            openFilePicker()
        }

        binding.btnSendTask.setOnClickListener {
            if (selectedFileUri != null) {
                submitAssignment()
            } else {
                Toast.makeText(requireContext(), "Silakan pilih file terlebih dahulu", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCloseSuccess.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            val mimeTypes = arrayOf(
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "image/jpeg",
                "image/png"
            )
            putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
        }
        filePickerLauncher.launch(intent)
    }

    private fun getFileName(uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
            cursor.use { c ->
                if (c != null && c.moveToFirst()) {
                    val index = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        result = c.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != null && cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result ?: "Unknown File"
    }

    private fun submitAssignment() {
        val sessionManager = SessionManager(requireContext())
        val notes = binding.etNotes.text.toString()
        
        // In a real app, we would upload the file to Firebase Storage first
        // and then save the download URL in the answer field.
        // For this task, we'll use the file name as the answer.
        
        val submission = Submission(
            assignmentId = assignmentId ?: "",
            studentId = sessionManager.getUserId() ?: "",
            studentName = sessionManager.getUserName() ?: "",
            answer = "File: ${binding.tvSelectedFile.text} | Catatan: $notes",
            submittedAt = Timestamp.now()
        )

        binding.btnSendTask.isEnabled = false

        MainScope().launch {
            try {
                repository.submitAssignment(submission)
                binding.layoutSuccess.visibility = View.VISIBLE
            } catch (e: Exception) {
                binding.btnSendTask.isEnabled = true
                Toast.makeText(requireContext(), "Gagal mengumpulkan tugas: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}