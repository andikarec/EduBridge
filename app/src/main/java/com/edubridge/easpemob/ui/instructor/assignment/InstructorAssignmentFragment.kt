package com.edubridge.easpemob.ui.instructor.assignment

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
import com.edubridge.easpemob.data.model.Assignment
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentInstructorAssignmentBinding
import kotlinx.coroutines.launch

class InstructorAssignmentFragment : Fragment() {
    private var _binding: FragmentInstructorAssignmentBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private lateinit var adapter: InstructorAssignmentAdapter
    private var allAssignments: List<Assignment> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInstructorAssignmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupFilterButtons()

        binding.fabAddAssignment.setOnClickListener {
            findNavController().navigate(R.id.action_instructorAssignmentFragment_to_instructorAddAssignmentFragment)
        }

        loadAssignments()
    }

    private fun setupRecyclerView() {
        adapter = InstructorAssignmentAdapter(
            emptyList(),
            onEditClick = { assignment ->
                val bundle = Bundle().apply {
                    putString("assignmentId", assignment.id)
                    putString("title", assignment.title)
                    putString("description", assignment.description)
                    putLong("deadline", assignment.deadline?.toDate()?.time ?: 0)
                }
                findNavController().navigate(R.id.action_instructorAssignmentFragment_to_instructorAddAssignmentFragment, bundle)
            },
            onDeleteClick = { assignment ->
                showDeleteDialog(assignment.id)
            }
        )
        binding.rvInstructorAssignments.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearchAssignment.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterAssignments(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterAssignments(query: String) {
        val filtered = allAssignments.filter {
            it.title.lowercase().contains(query.lowercase()) ||
            it.description.lowercase().contains(query.lowercase())
        }
        adapter.updateData(filtered)
    }

    private fun setupFilterButtons() {
        binding.btnFilterAll.setOnClickListener {
            updateFilterUI(it)
            adapter.updateData(allAssignments)
        }
        binding.btnFilterBahasa.setOnClickListener {
            updateFilterUI(it)
            val filtered = allAssignments.filter { it.title.lowercase().contains("bahasa") }
            adapter.updateData(filtered)
        }
        binding.btnFilterMatematika.setOnClickListener {
            updateFilterUI(it)
            val filtered = allAssignments.filter { it.title.lowercase().contains("matematika") }
            adapter.updateData(filtered)
        }
        binding.btnFilterIpa.setOnClickListener {
            updateFilterUI(it)
            val filtered = allAssignments.filter { it.title.lowercase().contains("ipa") }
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

    private fun loadAssignments() {
        binding.pbInstructorAssignments.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val assignments = repository.getAssignments()
                allAssignments = assignments
                binding.pbInstructorAssignments.visibility = View.GONE
                adapter.updateData(allAssignments)
            } catch (e: Exception) {
                binding.pbInstructorAssignments.visibility = View.GONE
                Toast.makeText(requireContext(), "Gagal memuat tugas: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteDialog(assignmentId: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Tugas")
            .setMessage("Apakah Anda yakin ingin menghapus tugas ini?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteAssignment(assignmentId)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteAssignment(id: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                repository.deleteAssignment(id)
                Toast.makeText(requireContext(), "Tugas berhasil dihapus", Toast.LENGTH_SHORT).show()
                loadAssignments()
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