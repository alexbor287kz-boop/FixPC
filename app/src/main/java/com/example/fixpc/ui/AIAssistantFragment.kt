package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fixpc.FixPcApplication
import com.example.fixpc.R
import com.example.fixpc.model.ChatMessage
import com.example.fixpc.model.DiagnosisSession
import com.example.fixpc.model.FavoriteSolution
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AIAssistantFragment : Fragment() {

    private val viewModel: FixPcViewModel by viewModels {
        val app = requireActivity().application as FixPcApplication
        FixPcViewModelFactory(
            app.knowledgeRepository,
            app.historyRepository,
            app.aiRepository,
            app.computerProfileRepository,
            app.favoritesRepository
        )
    }

    private var isQuickMode = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ai_assistant, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val drawerLayout = view.findViewById<DrawerLayout>(R.id.drawer_layout)
        val btnDrawerOpen = view.findViewById<ImageButton>(R.id.btn_drawer_open)
        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        val btnNewChat = view.findViewById<Button>(R.id.btn_new_chat)
        
        val rvChatMessages = view.findViewById<RecyclerView>(R.id.rv_chat_messages)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar)
        
        val toggleMode = view.findViewById<MaterialButtonToggleGroup>(R.id.toggle_response_mode)
        val etMessage = view.findViewById<TextInputEditText>(R.id.et_message)
        val btnSend = view.findViewById<ImageButton>(R.id.btn_send)

        val rvDrawerHistory = view.findViewById<RecyclerView>(R.id.rv_drawer_ai_history)
        val btnClearDrawerHistory = view.findViewById<Button>(R.id.btn_clear_drawer_ai_history)

        // Setup Chat RecyclerView
        val chatAdapter = ChatAdapter(
            onFavClick = { aiMsg ->
                val stableId = "ai_${aiMsg.text.hashCode()}"
                val favSolution = FavoriteSolution(
                    id = stableId,
                    sourceId = stableId,
                    title = "Совет ИИ-Помощника",
                    description = if (aiMsg.text.length > 80) aiMsg.text.take(80) + "..." else aiMsg.text,
                    content = aiMsg.text,
                    category = "ИИ Помощник",
                    sourceType = "AI"
                )
                viewModel.toggleFavorite(favSolution) { isNowFav ->
                    val msg = if (isNowFav) "Добавлено в избранное" else "Удалено из избранного"
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                }
            },
            onRetryClick = {
                viewModel.regenerateLastAiResponse(isQuickMode)
            }
        )
        val chatLayoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        rvChatMessages.layoutManager = chatLayoutManager
        rvChatMessages.adapter = chatAdapter

        // Setup Drawer History RecyclerView
        val drawerHistoryAdapter = AiHistoryDrawerAdapter(
            onItemClick = { session ->
                viewModel.loadAiChatSession(session)
                drawerLayout.closeDrawer(GravityCompat.START)
            },
            onDeleteClick = { session ->
                viewModel.deleteSession(session.id)
            }
        )
        rvDrawerHistory.layoutManager = LinearLayoutManager(requireContext())
        rvDrawerHistory.adapter = drawerHistoryAdapter

        // Navigation & Actions
        btnDrawerOpen.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        btnNewChat.setOnClickListener {
            viewModel.startNewAiChat()
            etMessage.setText("")
        }

        toggleMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                isQuickMode = (checkedId == R.id.btn_mode_quick)
            }
        }

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                etMessage.setText("")
                val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
                imm?.hideSoftInputFromWindow(view.windowToken, 0)
                
                viewModel.askAiChat(text, isQuickMode)
            }
        }

        btnClearDrawerHistory.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Очистка истории ИИ")
                .setMessage("Вы уверены, что хотите очистить историю всех диалогов с ИИ?")
                .setPositiveButton("Очистить") { _, _ ->
                    // Delete AI sessions
                    viewModel.history.value.filter { it.problemId == null }.forEach { session ->
                        viewModel.deleteSession(session.id)
                    }
                    viewModel.startNewAiChat()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }

        // Coroutine observers
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.isLoading.collect { isLoading ->
                        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                        btnSend.isEnabled = !isLoading
                    }
                }
                launch {
                    viewModel.chatMessages.collect { messages ->
                        chatAdapter.submitList(messages) {
                            if (messages.isNotEmpty()) {
                                rvChatMessages.smoothScrollToPosition(messages.size - 1)
                            }
                        }
                    }
                }
                launch {
                    viewModel.history.collect { sessions ->
                        val aiSessions = sessions.filter { it.problemId == null }
                        drawerHistoryAdapter.submitList(aiSessions)
                    }
                }
                launch {
                    viewModel.favorites.collect { favs ->
                        val set = favs.map { it.content }.toSet()
                        chatAdapter.updateFavorites(set)
                    }
                }
            }
        }
    }
}

class ChatAdapter(
    private val onFavClick: ((ChatMessage) -> Unit)? = null,
    private val onRetryClick: (() -> Unit)? = null
) : ListAdapter<ChatMessage, RecyclerView.ViewHolder>(
    object : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem == newItem
        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage) = oldItem == newItem
    }
) {
    private var favoritedTexts: Set<String> = emptySet()

    fun updateFavorites(favSet: Set<String>) {
        favoritedTexts = favSet
        notifyDataSetChanged()
    }

    companion object {
        private const val TYPE_USER = 1
        private const val TYPE_AI = 2
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).isUser) TYPE_USER else TYPE_AI
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_USER) {
            val view = inflater.inflate(R.layout.item_chat_user, parent, false)
            UserViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_chat_ai, parent, false)
            AiViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        if (holder is UserViewHolder) {
            holder.tvMessage.text = message.text
        } else if (holder is AiViewHolder) {
            holder.tvMessage.text = message.text

            // Скрываем кнопки повтора и избранного на самом первом приветственном сообщении
            if (position == 0) {
                holder.btnFav.visibility = View.GONE
                holder.btnRetry.visibility = View.GONE
            } else {
                holder.btnFav.visibility = View.VISIBLE
                holder.btnRetry.visibility = View.VISIBLE

                val isFav = favoritedTexts.contains(message.text)
                holder.btnFav.setImageResource(
                    if (isFav) android.R.drawable.btn_star_big_on
                    else android.R.drawable.btn_star_big_off
                )

                holder.btnFav.setOnClickListener { onFavClick?.invoke(message) }
                holder.btnRetry.setOnClickListener { onRetryClick?.invoke() }
            }
        }
    }

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMessage: TextView = view.findViewById(R.id.tv_user_message)
    }

    class AiViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMessage: TextView = view.findViewById(R.id.tv_ai_message)
        val btnFav: ImageButton = view.findViewById(R.id.btn_fav_chat)
        val btnRetry: ImageButton = view.findViewById(R.id.btn_retry_chat)
    }
}

class AiHistoryDrawerAdapter(
    private val onItemClick: (DiagnosisSession) -> Unit,
    private val onDeleteClick: (DiagnosisSession) -> Unit
) : ListAdapter<DiagnosisSession, AiHistoryDrawerAdapter.ViewHolder>(
    object : DiffUtil.ItemCallback<DiagnosisSession>() {
        override fun areItemsTheSame(oldItem: DiagnosisSession, newItem: DiagnosisSession) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: DiagnosisSession, newItem: DiagnosisSession) = oldItem == newItem
    }
) {
    private val dateFormat = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tv_drawer_chat_title)
        val date: TextView = view.findViewById(R.id.tv_drawer_chat_date)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_drawer_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ai_history_drawer, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.title.text = item.problemTitle
        holder.date.text = dateFormat.format(Date(item.createdAt))
        
        holder.itemView.setOnClickListener { onItemClick(item) }
        holder.btnDelete.setOnClickListener { onDeleteClick(item) }
    }
}
