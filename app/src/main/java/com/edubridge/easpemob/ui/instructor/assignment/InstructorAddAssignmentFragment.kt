package com.edubridge.easpemob.ui.instructor.assignment

import android.app.DatePickerDialog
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
import com.edubridge.easpemob.data.model.Assignment
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentInstructorAddAssignmentBinding
import com.google.firebase.Timestamp
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import java.util.*

class InstructorAddAssignmentFragment : Fragment() {
    private var _binding: FragmentInstructorAddAssignmentBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private var selectedCalendar: Calendar? = null
    private var selectedFileUri: Uri? = null
    private var assignmentId: String? = null

    private val selectFileLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            val fileName = getFileName(it)
            binding.tvUploadTitle.text = "File Terlampir"
            binding.tvUploadSubtitle.text = fileName
            binding.ivUploadIcon.setImageResource(android.R.drawable.ic_menu_save)
            Toast.makeText(requireContext(), "File berhasil dilampirkan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorAddAssignmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ambil data dari argument jika ada (Mode Edit)
        assignmentId = arguments?.getString("assignmentId")
        if (assignmentId != null) {
            setupEditMode()
        }

        // Tombol Kembali
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Pilih Deadline
        binding.btnPickDeadline.setOnClickListener {
            showDatePicker()
        }

        // Tombol Simpan
        binding.btnSaveAssignment.setOnClickListener {
            saveAssignment()
        }

        // Area Upload File
        binding.btnUpload.setOnClickListener {
            selectFileLauncher.launch("*/*")
        }
    }

    private fun setupEditMode() {
        binding.tvHeaderTitle.text = "Edit Tugas"
        binding.etTitle.setText(arguments?.getString("title"))
        binding.etDescription.setText(arguments?.getString("description"))
        
        val deadlineMillis = arguments?.getLong("deadline") ?: 0
        if (deadlineMillis > 0) {
            selectedCalendar = Calendar.getInstance().apply {
                timeInMillis = deadlineMillis
            }
            val day = selectedCalendar!!.get(Calendar.DAY_OF_MONTH)
            val month = selectedCalendar!!.get(Calendar.MONTH) + 1
            val year = selectedCalendar!!.get(Calendar.YEAR)
            binding.tvSelectedDeadline.text = "$day/$month/$year"
            binding.tvSelectedDeadline.setTextColor(resources.getColor(android.R.color.black, null))
        }
        
        binding.btnSaveAssignment.text = "Perbarui Tugas"
    }

    private fun showDatePicker() {
        val calendar = selectedCalendar ?: Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                selectedCalendar = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                binding.tvSelectedDeadline.text = "$dayOfMonth/${month + 1}/$year"
                binding.tvSelectedDeadline.setTextColor(resources.getColor(android.R.color.black, null))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun getFileName(uri: Uri): String {
        var name = "Unknown"
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    name = it.getString(nameIndex)
                }
            }
        }
        return name
    }

    private fun saveAssignment() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val sessionManager = SessionManager(requireContext())

        if (title.isEmpty() || description.isEmpty() || selectedCalendar == null) {
            Toast.makeText(requireContext(), "Harap lengkapi semua data dan pilih deadline", Toast.LENGTH_SHORT).show()
            return
        }

        val assignment = Assignment(
            id = assignmentId ?: "",
            title = title,
            description = description,
            deadline = Timestamp(selectedCalendar!!.time),
            instructorId = sessionManager.getUserId() ?: "",
            createdAt = Timestamp.now()
        )

        binding.pbSave.visibility = View.VISIBLE
        binding.btnSaveAssignment.isEnabled = false

        MainScope().launch {
            try {
                if (assignmentId == null) {
                    repository.addAssignment(assignment)
                    Toast.makeText(requireContext(), "Tugas berhasil disimpan!", Toast.LENGTH_SHORT).show()
                } else {
                    repository.updateAssignment(assignment)
                    Toast.makeText(requireContext(), "Tugas berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                }
                binding.pbSave.visibility = View.GONE
                findNavController().popBackStack()
            } catch (e: Exception) {
                binding.pbSave.visibility = View.GONE
                binding.btnSaveAssignment.isEnabled = true
                Toast.makeText(requireContext(), "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}