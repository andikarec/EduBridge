package com.edubridge.easpemob.ui.student.assignment

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.model.Assignment
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentAssignmentListBinding
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.util.Calendar

class AssignmentListFragment : Fragment() {
    private var _binding: FragmentAssignmentListBinding? = null
    private val binding get() = _binding!!
    private val repository = EduRepository()
    private lateinit var adapter: AssignmentAdapter
    private var allAssignments: List<Assignment> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAssignmentListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilterButtons()
        setupSearch()
        loadAssignments()
    }

    private fun setupRecyclerView() {
        adapter = AssignmentAdapter(emptyList()) { assignment ->
            val bundle = Bundle().apply {
                putString("assignmentId", assignment.id)
                putString("assignmentTitle", assignment.title)
            }
            findNavController().navigate(R.id.action_assignmentListFragment_to_assignmentSubmitFragment, bundle)
        }
        binding.rvAssignments.adapter = adapter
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
        binding.btnFilterPending.setOnClickListener {
            updateFilterUI(it)
            val filtered = allAssignments.filter { it.title.lowercase().contains("bahasa") }
            adapter.updateData(filtered)
        }
        binding.btnFilterDone.setOnClickListener {
            updateFilterUI(it)
            val filtered = allAssignments.filter { it.title.lowercase().contains("matematika") }
            adapter.updateData(filtered)
        }
        binding.btnFilterLate.setOnClickListener {
            updateFilterUI(it)
            val filtered = allAssignments.filter { it.title.lowercase().contains("ipa") }
            adapter.updateData(filtered)
        }
    }

    private fun updateFilterUI(selectedView: View) {
        val buttons = listOf(
            binding.btnFilterAll, 
            binding.btnFilterPending, 
            binding.btnFilterDone, 
            binding.btnFilterLate
        )
        buttons.forEach { btn ->
            if (btn == selectedView) {
                btn.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.blue_primary))
                btn.setTextColor(Color.WHITE)
            } else {
                btn.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
                btn.setTextColor(Color.BLACK)
            }
        }
    }

    private fun loadAssignments() {
        binding.pbAssignments.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                var assignments = repository.getAssignments()
                if (assignments.isEmpty()) {
                    assignments = getDummyAssignments()
                }
                allAssignments = assignments
                binding.pbAssignments.visibility = View.GONE
                adapter.updateData(allAssignments)
            } catch (e: Exception) {
                binding.pbAssignments.visibility = View.GONE
                allAssignments = getDummyAssignments()
                adapter.updateData(allAssignments)
            }
        }
    }

    private fun getDummyAssignments(): List<Assignment> {
        val calendar = Calendar.getInstance()
        
        // Bahasa Indonesia (Belum)
        calendar.set(2024, 4, 22)
        val task1 = Assignment(
            id = "1",
            title = "Bahasa Indonesia",
            description = "Buatlah teks eksposisi minimal 300 kata tentang lingkungan hidup.",
            deadline = Timestamp(calendar.time)
        )

        // Matematika (Selesai)
        calendar.set(2024, 4, 23)
        val task2 = Assignment(
            id = "2",
            title = "Matematika",
            description = "Kerjakan soal aljabar halaman 45-47 dan tunjukkan penyelesaiannya.",
            deadline = Timestamp(calendar.time)
        )

        // IPA (Terlambat)
        calendar.set(2024, 4, 18)
        val task3 = Assignment(
            id = "3",
            title = "IPA",
            description = "Buat laporan praktikum tentang reaksi kimia asam basa.",
            deadline = Timestamp(calendar.time)
        )

        return listOf(task1, task2, task3)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}