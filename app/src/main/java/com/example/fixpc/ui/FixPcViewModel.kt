package com.example.fixpc.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fixpc.model.Category
import com.example.fixpc.model.DiagnosisSession
import com.example.fixpc.model.Problem
import com.example.fixpc.repository.AIRepository
import com.example.fixpc.repository.HistoryRepository
import com.example.fixpc.repository.KnowledgeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class FixPcViewModel(
    private val knowledgeRepository: KnowledgeRepository,
    private val historyRepository: HistoryRepository,
    private val aiRepository: AIRepository
) : ViewModel() {

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _history = MutableStateFlow<List<DiagnosisSession>>(emptyList())
    val history: StateFlow<List<DiagnosisSession>> = _history.asStateFlow()

    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadCategories()
        loadHistory()
    }

    private fun loadCategories() {
        _categories.value = knowledgeRepository.getCategories()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            historyRepository.getAllSessions().collect {
                _history.value = it
            }
        }
    }

    fun getProblemsForCategory(categoryId: String): List<Problem> {
        return knowledgeRepository.getProblemsByCategory(categoryId)
    }

    fun getProblem(problemId: String): Problem? {
        return knowledgeRepository.getProblemById(problemId)
    }

    fun askAI(description: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _aiResponse.value = null
            try {
                val response = aiRepository.analyzeProblem(description)
                _aiResponse.value = response
                
                // Save session
                val session = DiagnosisSession(
                    id = UUID.randomUUID().toString(),
                    problemId = null,
                    problemTitle = "AI Ассистент",
                    userDescription = description,
                    result = response,
                    recommendations = emptyList(),
                    createdAt = System.currentTimeMillis()
                )
                historyRepository.saveSession(session)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearAIResponse() {
        _aiResponse.value = null
    }

    fun saveDiagnosisResult(problem: Problem, result: String) {
        viewModelScope.launch {
            val session = DiagnosisSession(
                id = UUID.randomUUID().toString(),
                problemId = problem.id,
                problemTitle = problem.title,
                userDescription = null,
                result = result,
                recommendations = problem.solutions,
                createdAt = System.currentTimeMillis()
            )
            historyRepository.saveSession(session)
        }
    }
}

class FixPcViewModelFactory(
    private val knowledgeRepository: KnowledgeRepository,
    private val historyRepository: HistoryRepository,
    private val aiRepository: AIRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FixPcViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FixPcViewModel(knowledgeRepository, historyRepository, aiRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
