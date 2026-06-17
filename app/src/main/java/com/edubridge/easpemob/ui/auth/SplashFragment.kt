package com.edubridge.easpemob.ui.auth

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentSplashBinding

class SplashFragment : Fragment() {
    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        Handler(Looper.getMainLooper()).postDelayed({
            checkSession()
        }, 2000)
    }

    private fun checkSession() {
        val sessionManager = SessionManager(requireContext())
        if (sessionManager.isLoggedIn()) {
            val role = sessionManager.getUserRole()
            if (role == "Siswa") {
                findNavController().navigate(R.id.action_splashFragment_to_studentHomeFragment)
            } else {
                findNavController().navigate(R.id.action_splashFragment_to_instructorHomeFragment)
            }
        } else {
            findNavController().navigate(R.id.action_splashFragment_to_welcomeFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}