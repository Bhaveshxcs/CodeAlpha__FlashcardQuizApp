package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Flashcard
import com.example.data.FlashcardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlashcardViewModel(private val repository: FlashcardRepository) : ViewModel() {

    // List of cards from database
    val allFlashcards: StateFlow<List<Flashcard>> = repository.allFlashcards
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current category selection
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Calculated filtered list of cards
    val filteredFlashcards: StateFlow<List<Flashcard>> = combine(
        allFlashcards,
        _selectedCategory
    ) { cards, category ->
        val filtered = if (category == "All") {
            cards
        } else {
            cards.filter { it.category.equals(category, ignoreCase = true) }
        }
        // If current index is out of bounds for the filtered list, reset it
        if (currentIndex.value >= filtered.size && filtered.isNotEmpty()) {
            _currentIndex.value = filtered.size - 1
        } else if (filtered.isEmpty()) {
            _currentIndex.value = 0
        }
        filtered
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current slide / flashcard index
    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    // Flag to toggle showing the answer on the current card
    private val _showAnswer = MutableStateFlow(false)
    val showAnswer: StateFlow<Boolean> = _showAnswer.asStateFlow()

    // List of unique categories derived from database + "All"
    val categories: StateFlow<List<String>> = allFlashcards
        .combine(_selectedCategory) { cards, _ ->
            val list = mutableListOf("All")
            list.addAll(cards.map { it.category }.distinct().filter { it.isNotBlank() })
            list
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf("All")
        )

    init {
        preLoadSampleDataIfNeeded()
    }

    private fun preLoadSampleDataIfNeeded() {
        viewModelScope.launch {
            if (repository.getCount() == 0) {
                val samples = listOf(
                    Flashcard(
                        question = "What is the only planet in our solar system that rotates clockwise on its axis?",
                        answer = "Venus",
                        category = "Science"
                    ),
                    Flashcard(
                        question = "What does HTML stand for in web development?",
                        answer = "HyperText Markup Language",
                        category = "Tech"
                    ),
                    Flashcard(
                        question = "Who wrote the famous tragic play 'Romeo and Juliet'?",
                        answer = "William Shakespeare",
                        category = "Literature"
                    ),
                    Flashcard(
                        question = "What is the approximate speed of light in a vacuum?",
                        answer = "299,792 kilometers per second (approx. 186,000 miles per second)",
                        category = "Science"
                    ),
                    Flashcard(
                        question = "Which continent is home to the Amazon Rainforest?",
                        answer = "South America",
                        category = "Geography"
                    ),
                    Flashcard(
                        question = "What is the smallest chemical unit of an element that retains its properties?",
                        answer = "An Atom",
                        category = "Science"
                    ),
                    Flashcard(
                        question = "Who is widely recognized as the father of modern computer science?",
                        answer = "Alan Turing",
                        category = "Tech"
                    )
                )
                repository.insertAll(samples)
            }
        }
    }

    fun nextCard() {
        val total = filteredFlashcards.value.size
        if (total > 1) {
            _showAnswer.value = false
            _currentIndex.value = (_currentIndex.value + 1) % total
        }
    }

    fun previousCard() {
        val total = filteredFlashcards.value.size
        if (total > 1) {
            _showAnswer.value = false
            _currentIndex.value = (_currentIndex.value - 1 + total) % total
        }
    }

    fun toggleAnswer() {
        _showAnswer.value = !_showAnswer.value
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        _showAnswer.value = false
        _currentIndex.value = 0
    }

    fun addFlashcard(question: String, answer: String, category: String) {
        viewModelScope.launch {
            val trimmedQuestion = question.trim()
            val trimmedAnswer = answer.trim()
            val trimmedCategory = if (category.trim().isBlank()) "General" else category.trim()

            if (trimmedQuestion.isNotEmpty() && trimmedAnswer.isNotEmpty()) {
                val newCard = Flashcard(
                    question = trimmedQuestion,
                    answer = trimmedAnswer,
                    category = trimmedCategory
                )
                repository.insertFlashcard(newCard)
            }
        }
    }

    fun editFlashcard(id: Int, question: String, answer: String, category: String) {
        viewModelScope.launch {
            val trimmedQuestion = question.trim()
            val trimmedAnswer = answer.trim()
            val trimmedCategory = if (category.trim().isBlank()) "General" else category.trim()

            if (trimmedQuestion.isNotEmpty() && trimmedAnswer.isNotEmpty()) {
                val updated = Flashcard(
                    id = id,
                    question = trimmedQuestion,
                    answer = trimmedAnswer,
                    category = trimmedCategory
                )
                repository.updateFlashcard(updated)
            }
        }
    }

    fun deleteFlashcard(flashcard: Flashcard) {
        viewModelScope.launch {
            repository.deleteFlashcard(flashcard)
            // Adjust current index if it goes out of bounds
            val currentList = filteredFlashcards.value
            val newTotal = currentList.size - 1
            if (_currentIndex.value >= newTotal && newTotal >= 0) {
                _currentIndex.value = maxOf(0, newTotal - 1)
            }
            _showAnswer.value = false
        }
    }

    companion object {
        fun provideFactory(repository: FlashcardRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(FlashcardViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return FlashcardViewModel(repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
