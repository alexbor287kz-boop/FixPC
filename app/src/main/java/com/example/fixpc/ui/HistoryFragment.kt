package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fixpc.FixPcApplication
import com.example.fixpc.R
import com.example.fixpc.model.DiagnosisSession
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import android.widget.ImageButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder

import android.widget.Button
import com.google.android.material.button.MaterialButtonToggleGroup

import androidx.navigation.fragment.findNavController

class HistoryFragment : Fragment() {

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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        val rvHistory = view.findViewById<RecyclerView>(R.id.rv_history)
        val tvEmptyHistory = view.findViewById<TextView>(R.id.tv_empty_history)
        val btnClearAll = view.findViewById<Button>(R.id.btn_clear_all)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val adapter = HistoryAdapter(
            onItemClick = { session ->
                val details = StringBuilder()
                session.userDescription?.let { details.append("Описание: $it\n\n") }
                details.append("Результат: ${session.result}\n")
                if (session.recommendations.isNotEmpty()) {
                    details.append("\nРекомендации:\n• ").append(session.recommendations.joinToString("\n• "))
                }
                
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(session.problemTitle)
                    .setMessage(details.toString())
                    .setPositiveButton("Закрыть", null)
                    .show()
            },
            onDeleteClick = { session ->
                viewModel.deleteSession(session.id)
            }
        )
        rvHistory.layoutManager = LinearLayoutManager(requireContext())
        rvHistory.adapter = adapter

        btnClearAll.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Очистка истории категорий")
                .setMessage("Вы действительно хотите очистить историю мастер-диагностики?")
                .setPositiveButton("Очистить") { _, _ ->
                    // Clear category sessions
                    viewModel.history.value.filter { it.problemId != null }.forEach { session ->
                        viewModel.deleteSession(session.id)
                    }
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.history.collect { sessions ->
                    val categorySessions = sessions.filter { it.problemId != null }
                    if (categorySessions.isEmpty()) {
                        tvEmptyHistory.visibility = View.VISIBLE
                        rvHistory.visibility = View.GONE
                    } else {
                        tvEmptyHistory.visibility = View.GONE
                        rvHistory.visibility = View.VISIBLE
                        adapter.submitList(categorySessions)
                    }
                }
            }
        }
    }
}

class HistoryAdapter(
    private val onItemClick: (DiagnosisSession) -> Unit,
    private val onDeleteClick: (DiagnosisSession) -> Unit
) : ListAdapter<DiagnosisSession, HistoryAdapter.ViewHolder>(
        object : DiffUtil.ItemCallback<DiagnosisSession>() {
            override fun areItemsTheSame(oldItem: DiagnosisSession, newItem: DiagnosisSession) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: DiagnosisSession, newItem: DiagnosisSession) = oldItem == newItem
        }
    ) {
        
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val problem: TextView = view.findViewById(R.id.tv_history_problem)
        val date: TextView = view.findViewById(R.id.tv_history_date)
        val result: TextView = view.findViewById(R.id.tv_history_result)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.problem.text = item.problemTitle
        holder.date.text = dateFormat.format(Date(item.createdAt))
        holder.result.text = item.result
        
        holder.itemView.setOnClickListener { onItemClick(item) }
        holder.btnDelete.setOnClickListener { onDeleteClick(item) }
    }
}
