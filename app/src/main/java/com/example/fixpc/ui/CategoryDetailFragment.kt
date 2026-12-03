package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.fixpc.FixPcApplication
import com.example.fixpc.R
import com.example.fixpc.model.Problem

class CategoryDetailFragment : Fragment() {

    private val args: CategoryDetailFragmentArgs by navArgs()

    private val viewModel: FixPcViewModel by viewModels {
        val app = requireActivity().application as FixPcApplication
        FixPcViewModelFactory(app.knowledgeRepository, app.historyRepository, app.aiRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_category_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvProblems = view.findViewById<RecyclerView>(R.id.rv_problems)
        val adapter = ProblemAdapter { problem ->
            val action = CategoryDetailFragmentDirections.actionCategoryDetailFragmentToDiagnosisFragment(problem.id)
            findNavController().navigate(action)
        }
        rvProblems.layoutManager = LinearLayoutManager(requireContext())
        rvProblems.adapter = adapter
        
        // Find problems directly
        val problems = viewModel.getProblemsForCategory(args.categoryId)
        adapter.submitList(problems)
    }
}

class ProblemAdapter(private val onClick: (Problem) -> Unit) :
    ListAdapter<Problem, ProblemAdapter.ViewHolder>(
        object : DiffUtil.ItemCallback<Problem>() {
            override fun areItemsTheSame(oldItem: Problem, newItem: Problem) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Problem, newItem: Problem) = oldItem == newItem
        }
    ) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tv_problem_title)
        val desc: TextView = view.findViewById(R.id.tv_problem_desc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_problem, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.title.text = item.title
        holder.desc.text = item.description
        holder.itemView.setOnClickListener { onClick(item) }
    }
}
