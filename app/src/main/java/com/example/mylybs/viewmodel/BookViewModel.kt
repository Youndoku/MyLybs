package com.example.mylybs.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylybs.data.entity.Book
import com.example.mylybs.data.repository.BookRepository
import com.example.mylybs.utils.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface BooksUiState {
    object Loading : BooksUiState
    data class Success(val books: List<Book>) : BooksUiState
    data class Error(val message: String) : BooksUiState
}

class BookViewModel(
    private val bookRepository: BookRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private fun getUserId(): Int = sessionManager.getUserId()

    @OptIn(ExperimentalCoroutinesApi::class)
    val booksUiState: StateFlow<BooksUiState> = _searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                bookRepository.getAllBooks(getUserId())
            } else {
                bookRepository.searchBooks(getUserId(), query)
            }
        }
        .map { BooksUiState.Success(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BooksUiState.Loading
        )

    fun updateSearchQuery(query: String) { _searchQuery.value = query }

    suspend fun getBookById(bookId: Int) = bookRepository.getBookById(bookId)

    fun insertBook(book: Book, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val bookToSave = if (book.userId == 0) book.copy(userId = getUserId()) else book
                bookRepository.insertBook(bookToSave)
                onSuccess()
            } catch (e: Exception) { onError(e.message ?: "Error") }
        }
    }

    fun updateBook(book: Book, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try { bookRepository.updateBook(book); onSuccess() }
            catch (e: Exception) { onError(e.message ?: "Error") }
        }
    }

    fun deleteBook(book: Book, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try { bookRepository.deleteBook(book); onSuccess() }
            catch (e: Exception) { onError(e.message ?: "Error") }
        }
    }

    fun getTotalBooks(userId: Int) = bookRepository.getTotalBooks(userId).stateIn(viewModelScope, SharingStarted.Lazily, 0)
    fun getBorrowedBooksCount(userId: Int) = bookRepository.getBorrowedBooksCount(userId).stateIn(viewModelScope, SharingStarted.Lazily, 0)
}