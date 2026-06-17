package com.edubridge.easpemob.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.R
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentLoginBinding
import com.edubridge.easpemob.ui.ViewModelFactory

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val repository = EduRepository()
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                binding.pbLogin.visibility = View.VISIBLE
                binding.btnLogin.isEnabled = false
                viewModel.login(email, password)
            } else {
                Toast.makeText(requireContext(), "Harap isi semua field", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.authState.observe(viewLifecycleOwner) { result ->
            binding.pbLogin.visibility = View.GONE
            binding.btnLogin.isEnabled = true
            result.onSuccess { user ->
                val sessionManager = SessionManager(requireContext())
                sessionManager.saveSession(user.uid, user.role, user.name)
                
                if (user.role == "Siswa") {
                    findNavController().navigate(R.id.action_loginFragment_to_studentHomeFragment)
                } else {
                    findNavController().navigate(R.id.action_loginFragment_to_instructorHomeFragment)
                }
            }.onFailure {
                Toast.makeText(requireContext(), "Login Gagal: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}