package com.edubridge.easpemob.ui.student.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.edubridge.easpemob.data.model.ChatMessage
import com.edubridge.easpemob.databinding.ItemChatLeftBinding
import com.edubridge.easpemob.databinding.ItemChatRightBinding
import java.text.SimpleDateFormat
import java.util.Locale

class ChatAdapter(
    private val currentUserId: String,
    private var messages: List<ChatMessage>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_SENT = 1
        private const val VIEW_TYPE_RECEIVED = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].senderId == currentUserId) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_SENT) {
            val binding = ItemChatRightBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            SentMessageViewHolder(binding)
        } else {
            val binding = ItemChatLeftBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ReceivedMessageViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val timeStr = sdf.format(message.timestamp.toDate())

        if (holder is SentMessageViewHolder) {
            holder.binding.tvMessageRight.text = message.message
            holder.binding.tvTimeRight.text = timeStr
        } else if (holder is ReceivedMessageViewHolder) {
            holder.binding.tvMessageLeft.text = message.message
            holder.binding.tvTimeLeft.text = timeStr
        }
    }

    override fun getItemCount(): Int = messages.size

    fun updateMessages(newMessages: List<ChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    inner class SentMessageViewHolder(val binding: ItemChatRightBinding) : RecyclerView.ViewHolder(binding.root)
    inner class ReceivedMessageViewHolder(val binding: ItemChatLeftBinding) : RecyclerView.ViewHolder(binding.root)
}
