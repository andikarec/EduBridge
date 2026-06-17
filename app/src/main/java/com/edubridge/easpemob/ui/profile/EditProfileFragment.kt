package com.edubridge.easpemob.ui.profile

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentEditProfileBinding
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class EditProfileFragment : Fragment() {
    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private var selectedImageUri: Uri? = null

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.ivEditProfile.setImageURI(it)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val session = SessionManager(requireContext())
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        // Tampilkan data saat ini
        binding.etName.setText(session.getUserName())
        binding.etEmail.setText(session.getUserEmail())
        binding.etPhone.setText(session.getUserPhone())

        binding.fabChangePhoto.setOnClickListener {
            getContent.launch("image/*")
        }

        binding.btnSaveProfile.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()

            if (name.isNotEmpty() && email.isNotEmpty()) {
                updateProfile(session, name, email, phone)
            } else {
                if (name.isEmpty()) binding.tilName.error = "Nama tidak boleh kosong"
                if (email.isEmpty()) binding.tilEmail.error = "Email tidak boleh kosong"
            }
        }
    }

    private fun updateProfile(session: SessionManager, name: String, email: String, phone: String) {
        val userId = session.getUserId() ?: return
        binding.pbLoading.visibility = View.VISIBLE
        binding.btnSaveProfile.isEnabled = false
        binding.tilName.error = null
        binding.tilEmail.error = null

        MainScope().launch {
            try {
                val updates = mapOf(
                    "name" to name,
                    "email" to email,
                    "phoneNumber" to phone
                )
                
                db.collection("users").document(userId).update(updates).await()
                
                // Update session local
                session.saveSession(
                    userId = userId,
                    role = session.getUserRole() ?: "",
                    name = name,
                    email = email,
                    phone = phone
                )

                Toast.makeText(requireContext(), "Profil diperbarui", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            } catch (e: Exception) {
                binding.pbLoading.visibility = View.GONE
                binding.btnSaveProfile.isEnabled = true
                Toast.makeText(requireContext(), "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}