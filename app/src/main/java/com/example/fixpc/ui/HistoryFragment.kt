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

class HistoryFragment : Fragment() {

    private val viewModel: FixPcViewModel by viewModels {
        val app = requireActivity().application as FixPcApplication
        FixPcViewModelFactory(app.knowledgeRepository, app.historyRepository, app.aiRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val rvHistory = view.findViewById<RecyclerView>(R.id.rv_history)
        val adapter = HistoryAdapter()
        rvHistory.layoutManager = LinearLayoutManager(requireContext())
        rvHistory.adapter = adapter
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.history.collect { sessions ->
                    adapter.submitList(sessions)
                }
            }
        }
    }
}

class HistoryAdapter :
    ListAdapter<DiagnosisSession, HistoryAdapter.ViewHolder>(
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
    }
}
