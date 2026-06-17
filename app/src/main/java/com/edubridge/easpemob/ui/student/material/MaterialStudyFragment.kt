package com.edubridge.easpemob.ui.student.material

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.databinding.FragmentMaterialStudyBinding
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener

class MaterialStudyFragment : Fragment() {
    private var _binding: FragmentMaterialStudyBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMaterialStudyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val title = arguments?.getString("title") ?: "Bahasa Indonesia"
        binding.tvStudyTitle.text = title

        // Back button goes directly to Material List page as requested
        binding.btnBackStudy.setOnClickListener {
            findNavController().navigate(R.id.materialListFragment)
        }

        binding.btnNextStudy.setOnClickListener {
            Toast.makeText(requireContext(), "Jawaban terkirim! Melanjutkan ke materi berikutnya...", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp() // Or go back to roadmap
        }

        // Setup YouTube Player with a sample video for Bahasa Indonesia
        lifecycle.addObserver(binding.youtubePlayerView)
        binding.youtubePlayerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                // Sample video ID for education
                youTubePlayer.cueVideo("Lp9p0_f0C8s", 0f) 
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}