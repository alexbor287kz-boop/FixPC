package com.example.fixpc.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.fixpc.FixPcApplication
import com.example.fixpc.R
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class AIAssistantFragment : Fragment() {

    private val viewModel: FixPcViewModel by viewModels {
        val app = requireActivity().application as FixPcApplication
        FixPcViewModelFactory(app.knowledgeRepository, app.historyRepository, app.aiRepository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ai_assistant, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val etDescription = view.findViewById<TextInputEditText>(R.id.et_description)
        val btnAnalyze = view.findViewById<Button>(R.id.btn_analyze)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar)
        val tvResponse = view.findViewById<TextView>(R.id.tv_response)

        viewModel.clearAIResponse()

        btnAnalyze.setOnClickListener {
            val text = etDescription.text.toString().trim()
            if (text.isNotEmpty()) {
                // Hide keyboard
                val imm = ContextCompat.getSystemService(requireContext(), InputMethodManager::class.java)
                imm?.hideSoftInputFromWindow(view.windowToken, 0)
                
                viewModel.askAI(text)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.isLoading.collect { isLoading ->
                        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                        btnAnalyze.isEnabled = !isLoading
                    }
                }
                launch {
                    viewModel.aiResponse.collect { response ->
                        if (response != null) {
                            tvResponse.text = response
                        } else {
                            tvResponse.text = ""
                        }
                    }
                }
            }
        }
    }
}
