package com.edubridge.easpemob.ui.student.home

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.model.Material
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentStudentHomeBinding
import com.edubridge.easpemob.ui.ViewModelFactory
import com.edubridge.easpemob.ui.student.progress.ProgressViewModel
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import androidx.core.content.ContextCompat
import com.google.android.material.tabs.TabLayoutMediator

class HomeFragment : Fragment() {
    private var _binding: FragmentStudentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var progressViewModel: ProgressViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStudentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val sessionManager = SessionManager(requireContext())
        val userId = sessionManager.getUserId() ?: ""
        binding.tvGreeting.text = "Halo, ${sessionManager.getUserName()}!"

        val repository = EduRepository()
        val factory = ViewModelFactory(repository)
        progressViewModel = ViewModelProvider(this, factory)[ProgressViewModel::class.java]

        setupObservers()
        progressViewModel.loadStudentProgress(userId)
        
        setupRecyclerViews()
        setupPerformanceViewPager()
    }

    private fun setupPerformanceViewPager() {
        val performanceList = listOf(
            SubjectPerformance(
                "Matematika", "Semester Genap 2024", 85, 88, 85, 82,
                Color.parseColor("#3A7BD5"), Color.parseColor("#00D2FF"),
                android.R.drawable.ic_menu_edit
            ),
            SubjectPerformance(
                "Fisika", "Semester Genap 2024", 78, 82, 75, 77,
                Color.parseColor("#00b09b"), Color.parseColor("#96c93d"),
                android.R.drawable.ic_menu_compass
            ),
            SubjectPerformance(
                "Bahasa Indonesia", "Semester Genap 2024", 92, 95, 90, 91,
                Color.parseColor("#f12711"), Color.parseColor("#f5af19"),
                android.R.drawable.ic_menu_agenda
            )
        )

        val adapter = PerformanceAdapter(performanceList)
        binding.vpPerformance.adapter = adapter
        TabLayoutMediator(binding.tlIndicator, binding.vpPerformance) { _, _ -> }.attach()
        binding.vpPerformance.offscreenPageLimit = 3
    }

    private fun setupObservers() {
        progressViewModel.progress.observe(viewLifecycleOwner) { progress ->
            progress?.let {
                val stats = listOf(
                    SummaryStat(it.completedMaterials.size.toString(), "MATERI"),
                    SummaryStat(it.totalAssignments.toString(), "TUGAS"),
                    SummaryStat(it.averageGrade.toInt().toString(), "NILAI RATA-RATA")
                )
                binding.rvBadges.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                binding.rvBadges.adapter = BadgeAdapter(stats)
            }
        }

        progressViewModel.quizResults.observe(viewLifecycleOwner) { results ->
            if (!results.isNullOrEmpty()) {
                val entries = results.mapIndexed { index, quizResult -> 
                    Entry(index.toFloat() + 1, quizResult.score.toFloat()) 
                }
                setupChart(entries)
            }
        }
    }

    private fun setupChart(entries: List<Entry>) {
        val dataSet = LineDataSet(entries, "Nilai")
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.blue_primary)
        
        dataSet.color = primaryColor
        dataSet.setCircleColor(primaryColor)
        dataSet.lineWidth = 2f
        dataSet.setDrawFilled(true)
        dataSet.fillColor = primaryColor
        dataSet.fillAlpha = 50

        binding.chartProgress.data = LineData(dataSet)
        binding.chartProgress.description.isEnabled = false
        binding.chartProgress.animateX(1000)
        binding.chartProgress.invalidate()
    }

    private fun setupRecyclerViews() {
        val subjects = listOf(
            Material(id = "1", title = "Bahasa Indonesia", chapters = "12 Bab", category = "BAHASA"),
            Material(id = "3", title = "Matematika", chapters = "8 Bab", category = "MATEMATIKA"),
            Material(id = "2", title = "IPA Terpadu", chapters = "10 Bab", category = "SAINS")
        )

        binding.rvSubjects.adapter = SubjectAdapter(subjects) { subject ->
            val bundle = Bundle().apply {
                putString("materialId", subject.id)
                putString("title", subject.title)
            }
            findNavController().navigate(R.id.action_studentHomeFragment_to_materialDetailFragment, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}