package com.edubridge.easpemob.ui.student.progress

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentProgressBinding
import com.edubridge.easpemob.ui.ViewModelFactory
import com.edubridge.easpemob.ui.student.home.BadgeAdapter
import com.edubridge.easpemob.ui.student.home.SummaryStat
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import androidx.core.content.ContextCompat
import com.edubridge.easpemob.R
import java.util.Locale

class ProgressFragment : Fragment() {
    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProgressViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val repository = EduRepository()
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ProgressViewModel::class.java]

        val sessionManager = SessionManager(requireContext())
        val userId = sessionManager.getUserId() ?: ""

        setupObservers()
        viewModel.loadStudentProgress(userId)
    }

    private fun setupObservers() {
        viewModel.progress.observe(viewLifecycleOwner) { progress ->
            progress?.let {
                binding.tvScoreMain.text = String.format(Locale.US, "%.1f", (it.completedMaterials.size.toDouble() / 20 * 100))
                
                val stats = listOf(
                    SummaryStat(it.completedMaterials.size.toString(), "MATERI"),
                    SummaryStat(it.totalAssignments.toString(), "TUGAS"),
                    SummaryStat(it.averageGrade.toInt().toString(), "NILAI RATA-RATA")
                )
                binding.rvBadges.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                binding.rvBadges.adapter = BadgeAdapter(stats)
            }
        }

        viewModel.quizResults.observe(viewLifecycleOwner) { results ->
            if (results != null && results.isNotEmpty()) {
                val entries = results.mapIndexed { index, quizResult -> 
                    Entry(index.toFloat() + 1, quizResult.score.toFloat()) 
                }
                setupChart(entries)
            }
        }
    }

    private fun setupChart(entries: List<Entry>) {
        val dataSet = LineDataSet(entries, "Perkembangan Nilai")
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.blue_primary)
        
        dataSet.color = primaryColor
        dataSet.setCircleColor(primaryColor)
        dataSet.lineWidth = 2f
        dataSet.circleRadius = 4f
        dataSet.setDrawCircleHole(false)
        dataSet.valueTextSize = 10f
        dataSet.setDrawFilled(true)
        dataSet.fillColor = primaryColor
        dataSet.fillAlpha = 50

        binding.chartLearningProgress.data = LineData(dataSet)
        binding.chartLearningProgress.description.isEnabled = false
        binding.chartLearningProgress.xAxis.setDrawGridLines(false)
        binding.chartLearningProgress.axisLeft.setDrawGridLines(false)
        binding.chartLearningProgress.axisRight.isEnabled = false
        binding.chartLearningProgress.animateX(1000)
        binding.chartLearningProgress.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}