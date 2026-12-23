package com.example.fixpc.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fixpc.model.Category
import com.example.fixpc.model.ChatMessage
import com.example.fixpc.model.ComputerProfile
import com.example.fixpc.model.DiagnosisSession
import com.example.fixpc.model.FavoriteSolution
import com.example.fixpc.model.Problem
import com.example.fixpc.repository.AIRepository
import com.example.fixpc.repository.ComputerProfileRepository
import com.example.fixpc.repository.FavoritesRepository
import com.example.fixpc.repository.HistoryRepository
import com.example.fixpc.repository.KnowledgeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class FixPcViewModel(
    private val knowledgeRepository: KnowledgeRepository,
    private val historyRepository: HistoryRepository,
    private val aiRepository: AIRepository,
    private val computerProfileRepository: ComputerProfileRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _history = MutableStateFlow<List<DiagnosisSession>>(emptyList())
    val history: StateFlow<List<DiagnosisSession>> = _history.asStateFlow()

    private val _computerProfile = MutableStateFlow<ComputerProfile?>(null)
    val computerProfile: StateFlow<ComputerProfile?> = _computerProfile.asStateFlow()

    private val _favorites = MutableStateFlow<List<FavoriteSolution>>(emptyList())
    val favorites: StateFlow<List<FavoriteSolution>> = _favorites.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Problem>>(emptyList())
    val searchResults: StateFlow<List<Problem>> = _searchResults.asStateFlow()

    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("Привет! Я твой ИИ-Помощник по ПК. Расскажи, что у тебя произошло, и я подскажу, как всё исправить!", false)
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private var currentAiSessionId: String = UUID.randomUUID().toString()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadCategories()
        loadHistory()
        loadComputerProfile()
        loadFavorites()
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

    private fun loadComputerProfile() {
        viewModelScope.launch {
            computerProfileRepository.getProfileFlow().collect { profile ->
                _computerProfile.value = profile
            }
        }
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            favoritesRepository.getAllFavorites().collect { list ->
                _favorites.value = list
            }
        }
    }

    fun saveComputerProfile(profile: ComputerProfile) {
        viewModelScope.launch {
            computerProfileRepository.saveProfile(profile)
        }
    }

    fun clearComputerProfile() {
        viewModelScope.launch {
            computerProfileRepository.clearProfile()
        }
    }

    fun isFavorite(id: String): Flow<Boolean> {
        return favoritesRepository.isFavoriteFlow(id)
    }

    fun toggleFavorite(solution: FavoriteSolution, onResult: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val isNowFav = favoritesRepository.toggleFavorite(solution)
            onResult?.invoke(isNowFav)
        }
    }

    fun deleteFavorite(id: String) {
        viewModelScope.launch {
            favoritesRepository.deleteFavorite(id)
        }
    }

    fun clearAllFavorites() {
        viewModelScope.launch {
            favoritesRepository.clearAll()
        }
    }

    fun getProblemsForCategory(categoryId: String): List<Problem> {
        return knowledgeRepository.getProblemsByCategory(categoryId)
    }

    fun getProblem(problemId: String): Problem? {
        return knowledgeRepository.getProblemById(problemId)
    }

    fun search(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
        } else {
            _searchResults.value = knowledgeRepository.searchProblems(query)
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            historyRepository.deleteSession(sessionId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepository.clearAll()
        }
    }

    fun askAiChat(userText: String, isQuickMode: Boolean) {
        if (userText.isBlank()) return

        val userMsg = ChatMessage(userText, true)
        val updatedList = _chatMessages.value + userMsg
        _chatMessages.value = updatedList

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val pcContext = _computerProfile.value?.toFormattedContext()
                val response = aiRepository.analyzeProblem(userText, isQuickMode, pcContext)
                val aiMsg = ChatMessage(response, false)
                val newList = _chatMessages.value + aiMsg
                _chatMessages.value = newList

                val firstUserMsg = newList.firstOrNull { it.isUser }?.text ?: userText
                val title = if (firstUserMsg.length > 25) "Запрос: ${firstUserMsg.take(25)}..." else "Запрос: $firstUserMsg"
                val serializedMessages = newList.joinToString("|||") { "${if (it.isUser) "USER" else "AI"}:::${it.text}" }

                val session = DiagnosisSession(
                    id = currentAiSessionId,
                    problemId = null,
                    problemTitle = title,
                    userDescription = serializedMessages,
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

    fun regenerateLastAiResponse(isQuickMode: Boolean) {
        val currentList = _chatMessages.value
        if (currentList.isEmpty()) return

        val lastUserMsg = currentList.lastOrNull { it.isUser }?.text
        if (lastUserMsg.isNullOrBlank()) return

        val trimmedList = currentList.dropLastWhile { !it.isUser }
        _chatMessages.value = trimmedList

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val pcContext = _computerProfile.value?.toFormattedContext()
                val response = aiRepository.analyzeProblem(lastUserMsg, isQuickMode, pcContext)
                val aiMsg = ChatMessage(response, false)
                val newList = _chatMessages.value + aiMsg
                _chatMessages.value = newList

                val firstUserMsg = newList.firstOrNull { it.isUser }?.text ?: lastUserMsg
                val title = if (firstUserMsg.length > 25) "Запрос: ${firstUserMsg.take(25)}..." else "Запрос: $firstUserMsg"
                val serializedMessages = newList.joinToString("|||") { "${if (it.isUser) "USER" else "AI"}:::${it.text}" }

                val session = DiagnosisSession(
                    id = currentAiSessionId,
                    problemId = null,
                    problemTitle = title,
                    userDescription = serializedMessages,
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

    fun loadAiChatSession(session: DiagnosisSession) {
        currentAiSessionId = session.id
        val rawData = session.userDescription
        if (!rawData.isNullOrBlank() && rawData.contains(":::")) {
            val list = rawData.split("|||").mapNotNull { part ->
                val pieces = part.split(":::", limit = 2)
                if (pieces.size == 2) {
                    ChatMessage(pieces[1], pieces[0] == "USER")
                } else null
            }
            if (list.isNotEmpty()) {
                _chatMessages.value = list
                return
            }
        }
        _chatMessages.value = listOf(
            ChatMessage(session.userDescription ?: "Проблема", true),
            ChatMessage(session.result, false)
        )
    }

    fun startNewAiChat() {
        currentAiSessionId = UUID.randomUUID().toString()
        _chatMessages.value = listOf(
            ChatMessage("Привет! Я твой ИИ-Помощник по ПК. Расскажи, что у тебя произошло, и я подскажу, как всё исправить!", false)
        )
    }

    fun askAI(description: String) {
        askAiChat(description, false)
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
    private val aiRepository: AIRepository,
    private val computerProfileRepository: ComputerProfileRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FixPcViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FixPcViewModel(
                knowledgeRepository,
                historyRepository,
                aiRepository,
                computerProfileRepository,
                favoritesRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
