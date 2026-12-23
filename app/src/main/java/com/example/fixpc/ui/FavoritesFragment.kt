package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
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
import com.example.fixpc.model.FavoriteSolution
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FavoritesFragment : Fragment() {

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
        return inflater.inflate(R.layout.fragment_favorites, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        val rvFavorites = view.findViewById<RecyclerView>(R.id.rv_favorites)
        val layoutEmptyFav = view.findViewById<View>(R.id.layout_empty_fav)
        val btnClearAll = view.findViewById<Button>(R.id.btn_clear_all_fav)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val adapter = FavoritesAdapter(
            onItemClick = { item ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(item.title)
                    .setMessage("${item.description}\n\n${item.content}")
                    .setPositiveButton("Закрыть", null)
                    .show()
            },
            onDeleteClick = { item ->
                viewModel.deleteFavorite(item.id)
            }
        )
        rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        rvFavorites.adapter = adapter

        btnClearAll.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Очистка избранного")
                .setMessage("Вы действительно хотите удалить все решения из избранного?")
                .setPositiveButton("Очистить") { _, _ ->
                    viewModel.clearAllFavorites()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.favorites.collect { list ->
                    if (list.isEmpty()) {
                        layoutEmptyFav.visibility = View.VISIBLE
                        rvFavorites.visibility = View.GONE
                    } else {
                        layoutEmptyFav.visibility = View.GONE
                        rvFavorites.visibility = View.VISIBLE
                        adapter.submitList(list)
                    }
                }
            }
        }
    }
}

class FavoritesAdapter(
    private val onItemClick: (FavoriteSolution) -> Unit,
    private val onDeleteClick: (FavoriteSolution) -> Unit
) : ListAdapter<FavoriteSolution, FavoritesAdapter.ViewHolder>(
    object : DiffUtil.ItemCallback<FavoriteSolution>() {
        override fun areItemsTheSame(oldItem: FavoriteSolution, newItem: FavoriteSolution) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: FavoriteSolution, newItem: FavoriteSolution) = oldItem == newItem
    }
) {
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tv_fav_title)
        val sourceType: TextView = view.findViewById(R.id.tv_fav_source_type)
        val date: TextView = view.findViewById(R.id.tv_fav_date)
        val description: TextView = view.findViewById(R.id.tv_fav_description)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_fav_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_favorite, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.title.text = item.title
        holder.date.text = dateFormat.format(Date(item.dateAdded))
        holder.description.text = item.description.ifBlank { item.content }
        
        holder.sourceType.text = when (item.sourceType) {
            "CATEGORY" -> "Справочник"
            "DIAGNOSIS" -> "Диагностика"
            "AI" -> "ИИ Помощник"
            else -> item.category
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
        holder.btnDelete.setOnClickListener { onDeleteClick(item) }
    }
}
