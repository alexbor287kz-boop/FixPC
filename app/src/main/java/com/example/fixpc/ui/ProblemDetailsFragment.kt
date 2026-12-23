package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.fixpc.FixPcApplication
import com.example.fixpc.R
import com.example.fixpc.model.FavoriteSolution
import kotlinx.coroutines.launch

class ProblemDetailsFragment : Fragment() {

    private val args: ProblemDetailsFragmentArgs by navArgs()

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
        return inflater.inflate(R.layout.fragment_problem_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        val btnBookmark = view.findViewById<ImageButton>(R.id.btn_bookmark)
        val tvTitle = view.findViewById<TextView>(R.id.tv_detail_title)
        val tvDifficulty = view.findViewById<TextView>(R.id.tv_detail_difficulty)
        val tvDesc = view.findViewById<TextView>(R.id.tv_detail_desc)
        val tvCauses = view.findViewById<TextView>(R.id.tv_causes_list)
        val tvSolutions = view.findViewById<TextView>(R.id.tv_solutions_list)
        val btnStart = view.findViewById<Button>(R.id.btn_start_diagnosis)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        val problem = viewModel.getProblem(args.problemId)
        if (problem != null) {
            tvTitle.text = problem.title
            tvDifficulty.text = "Сложность: ${problem.difficulty}"
            tvDesc.text = problem.description
            
            tvCauses.text = if (problem.causes.isNotEmpty()) {
                problem.causes.joinToString("\n• ", prefix = "• ")
            } else {
                "Информация отсутствует"
            }

            tvSolutions.text = if (problem.solutions.isNotEmpty()) {
                problem.solutions.joinToString("\n• ", prefix = "• ")
            } else {
                "Информация отсутствует"
            }

            viewLifecycleOwner.lifecycleScope.launch {
                viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    viewModel.isFavorite(problem.id).collect { isFav ->
                        btnBookmark.setImageResource(
                            if (isFav) android.R.drawable.btn_star_big_on
                            else android.R.drawable.btn_star_big_off
                        )
                    }
                }
            }

            btnBookmark.setOnClickListener {
                val favSolution = FavoriteSolution(
                    id = problem.id,
                    sourceId = problem.id,
                    title = problem.title,
                    description = problem.description,
                    content = problem.solutions.joinToString("\n• ", prefix = "Рекомендации:\n• "),
                    category = "Справочник",
                    sourceType = "CATEGORY"
                )
                viewModel.toggleFavorite(favSolution) { isNowFav ->
                    val msg = if (isNowFav) "Добавлено в избранное" else "Удалено из избранного"
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                }
            }

            btnStart.setOnClickListener {
                val action = ProblemDetailsFragmentDirections.actionProblemDetailsFragmentToDiagnosisFragment(problem.id)
                findNavController().navigate(action)
            }
        } else {
            tvTitle.text = "Проблема не найдена"
            btnStart.visibility = View.GONE
            btnBookmark.visibility = View.GONE
        }
    }
}
