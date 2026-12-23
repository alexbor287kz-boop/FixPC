package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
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
import com.example.fixpc.model.Category
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

import androidx.core.widget.doOnTextChanged
import com.google.android.material.textfield.TextInputEditText

class HomeFragment : Fragment() {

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
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etSearch = view.findViewById<TextInputEditText>(R.id.et_search)
        val cardAbout = view.findViewById<View>(R.id.card_about)
        val cardAiBubble = view.findViewById<View>(R.id.card_ai_bubble)
        val tvTitle = view.findViewById<TextView>(R.id.tv_title)
        val rvCategories = view.findViewById<RecyclerView>(R.id.rv_categories)
        val rvSearchResults = view.findViewById<RecyclerView>(R.id.rv_search_results)

        cardAiBubble.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_aiAssistantFragment)
        }

        val categoryAdapter = CategoryAdapter { category ->
            val action = HomeFragmentDirections.actionHomeFragmentToCategoryDetailFragment(category.id)
            findNavController().navigate(action)
        }
        rvCategories.layoutManager = LinearLayoutManager(requireContext())
        rvCategories.adapter = categoryAdapter

        val problemAdapter = ProblemAdapter { problem ->
            val action = HomeFragmentDirections.actionHomeFragmentToProblemDetailsFragment(problem.id)
            findNavController().navigate(action)
        }
        rvSearchResults.layoutManager = LinearLayoutManager(requireContext())
        rvSearchResults.adapter = problemAdapter

        etSearch.doOnTextChanged { text, _, _, _ ->
            viewModel.search(text?.toString() ?: "")
        }

        view.findViewById<FloatingActionButton>(R.id.fab_ai).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_aiAssistantFragment)
        }

        view.findViewById<Button>(R.id.btn_history).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_historyFragment)
        }

        view.findViewById<Button>(R.id.btn_my_pc).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_computerProfileFragment)
        }

        view.findViewById<Button>(R.id.btn_favorites).setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_favoritesFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.categories.collect { categories ->
                        categoryAdapter.submitList(categories)
                    }
                }
                launch {
                    viewModel.searchResults.collect { results ->
                        val isSearching = etSearch.text?.isNotBlank() == true
                        if (isSearching) {
                            cardAbout.visibility = View.GONE
                            cardAiBubble.visibility = View.GONE
                            tvTitle.visibility = View.GONE
                            rvCategories.visibility = View.GONE
                            rvSearchResults.visibility = View.VISIBLE
                            problemAdapter.submitList(results)
                        } else {
                            cardAbout.visibility = View.VISIBLE
                            cardAiBubble.visibility = View.VISIBLE
                            tvTitle.visibility = View.VISIBLE
                            rvCategories.visibility = View.VISIBLE
                            rvSearchResults.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }
}

class CategoryAdapter(private val onClick: (Category) -> Unit) :
    ListAdapter<Category, CategoryAdapter.ViewHolder>(
        object : DiffUtil.ItemCallback<Category>() {
            override fun areItemsTheSame(oldItem: Category, newItem: Category) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Category, newItem: Category) = oldItem == newItem
        }
    ) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tv_category_name)
        val desc: TextView = view.findViewById(R.id.tv_category_desc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.name.text = item.name
        holder.desc.text = item.description
        holder.itemView.setOnClickListener { onClick(item) }
    }
}
