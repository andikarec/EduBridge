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
import com.edubridge.easpemob.data.model.User
import com.edubridge.easpemob.data.repository.EduRepository
import com.edubridge.easpemob.databinding.FragmentRegisterBinding
import com.edubridge.easpemob.ui.ViewModelFactory

class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val repository = EduRepository()
        val factory = ViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        // Handle Role Selection (Show/Hide Referral Code)
        binding.rgRole.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rb_pemateri) {
                binding.tilReferral.visibility = View.VISIBLE
            } else {
                binding.tilReferral.visibility = View.GONE
                binding.etReferral.text?.clear()
            }
        }

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val referralCode = binding.etReferral.text.toString().trim()
            val isPemateri = binding.rbPemateri.isChecked
            val role = if (isPemateri) "Pemateri" else "Siswa"

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), "Harap isi semua field utama", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validasi Kode Referral (Contoh sederhana: tidak boleh kosong untuk pemateri)
            if (isPemateri && referralCode.isEmpty()) {
                Toast.makeText(requireContext(), "Pemateri wajib memasukkan kode referral", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.pbRegister.visibility = View.VISIBLE
            binding.btnRegister.isEnabled = false
            
            val user = User(name = name, email = email, role = role)
            // Anda bisa menambahkan referralCode ke parameter register jika ViewModel sudah mendukungnya
            viewModel.register(user, password)
        }

        viewModel.authState.observe(viewLifecycleOwner) { result ->
            binding.pbRegister.visibility = View.GONE
            binding.btnRegister.isEnabled = true
            result.onSuccess {
                Toast.makeText(requireContext(), "Registrasi Berhasil, Silakan Login", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }.onFailure {
                Toast.makeText(requireContext(), "Registrasi Gagal: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}