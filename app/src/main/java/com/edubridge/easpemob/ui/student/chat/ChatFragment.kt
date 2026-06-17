package com.edubridge.easpemob.ui.student.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.edubridge.easpemob.data.model.ChatMessage
import com.edubridge.easpemob.data.session.SessionManager
import com.edubridge.easpemob.databinding.FragmentChatBinding
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {
    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: ChatAdapter
    private var currentUserId: String = ""
    private var instructorId: String = "dummy_instructor_id" // Ideally passed via arguments

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager(requireContext())
        currentUserId = session.getUserId() ?: ""

        setupRecyclerView()
        setupListeners()
        loadMessages()
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter(currentUserId, emptyList())
        binding.rvChatMessages.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBackChat.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSendChat.setOnClickListener {
            val messageText = binding.etMessage.text.toString().trim()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
            }
        }
    }

    private fun sendMessage(text: String) {
        val message = ChatMessage(
            senderId = currentUserId,
            receiverId = instructorId,
            message = text,
            timestamp = Timestamp.now()
        )

        binding.etMessage.text.clear()

        // Simpan ke Firestore (Opsional: Kita bisa tambahkan dummy data jika Firestore belum siap)
        db.collection("chats").add(message)
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Gagal mengirim pesan", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadMessages() {
        // Mendengarkan pesan secara Real-time
        db.collection("chats")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    // Jika gagal (misal belum ada koleksi), tampilkan dummy
                    showDummyMessages()
                    return@addSnapshotListener
                }

                val messages = snapshots?.toObjects(ChatMessage::class.java) ?: emptyList()
                if (messages.isEmpty()) {
                    showDummyMessages()
                } else {
                    adapter.updateMessages(messages)
                    binding.rvChatMessages.scrollToPosition(messages.size - 1)
                }
            }
    }

    private fun showDummyMessages() {
        val dummy = listOf(
            ChatMessage(senderId = instructorId, message = "Halo, ada yang bisa saya bantu terkait materi ini?", receiverId = currentUserId),
            ChatMessage(senderId = currentUserId, message = "Terima kasih, Ibu! Saya ingin bertanya tentang bagian Ejaan.", receiverId = instructorId)
        )
        adapter.updateMessages(dummy)
        binding.rvChatMessages.scrollToPosition(dummy.size - 1)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
