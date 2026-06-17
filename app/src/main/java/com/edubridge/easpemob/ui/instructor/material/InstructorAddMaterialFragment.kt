package com.edubridge.easpemob.ui.instructor.material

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
import com.edubridge.easpemob.data.model.Material
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentInstructorAddMaterialBinding
import com.google.firebase.Timestamp
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class InstructorAddMaterialFragment : Fragment() {
    private var _binding: FragmentInstructorAddMaterialBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private var selectedFileUri: Uri? = null
    private var materialId: String? = null

    private val selectFileLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            val fileName = getFileName(it)
            binding.tvUploadTitle.text = "File Terpilih"
            binding.tvUploadSubtitle.text = fileName
            binding.ivUploadIcon.setImageResource(android.R.drawable.ic_menu_save)
            Toast.makeText(requireContext(), "File berhasil dipilih", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorAddMaterialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ambil data dari argument jika ada (Mode Edit)
        materialId = arguments?.getString("materialId")
        if (materialId != null) {
            setupEditMode()
        }

        // Tombol Kembali
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Tombol Simpan/Tambah
        binding.btnSaveMaterial.setOnClickListener {
            saveMaterial()
        }

        // Area Upload
        binding.btnUpload.setOnClickListener {
            selectFileLauncher.launch("*/*")
        }
    }

    private fun setupEditMode() {
        binding.tvHeaderTitle.text = "Edit Materi"
        binding.etTitle.setText(arguments?.getString("title"))
        binding.etDescription.setText(arguments?.getString("description"))
        binding.etCategory.setText(arguments?.getString("category"))
        binding.etChapters.setText(arguments?.getString("chapters"))
        binding.btnSaveMaterial.text = "Perbarui Materi"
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

    private fun saveMaterial() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val category = binding.etCategory.text.toString().trim()
        val chapters = binding.etChapters.text.toString().trim()
        val sessionManager = SessionManager(requireContext())

        if (title.isEmpty() || description.isEmpty() || category.isEmpty() || chapters.isEmpty()) {
            Toast.makeText(requireContext(), "Harap lengkapi semua data materi", Toast.LENGTH_SHORT).show()
            return
        }

        val material = Material(
            id = materialId ?: "",
            title = title,
            description = description,
            category = category,
            chapters = "$chapters Bab",
            instructorId = sessionManager.getUserId() ?: "",
            instructorName = sessionManager.getUserName() ?: "",
            createdAt = Timestamp.now()
        )

        binding.pbSave.visibility = View.VISIBLE
        binding.btnSaveMaterial.isEnabled = false

        MainScope().launch {
            try {
                if (materialId == null) {
                    repository.addMaterial(material)
                    Toast.makeText(requireContext(), "Materi berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                } else {
                    repository.updateMaterial(material)
                    Toast.makeText(requireContext(), "Materi berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                }
                binding.pbSave.visibility = View.GONE
                findNavController().popBackStack()
            } catch (e: Exception) {
                binding.pbSave.visibility = View.GONE
                binding.btnSaveMaterial.isEnabled = true
                Toast.makeText(requireContext(), "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}