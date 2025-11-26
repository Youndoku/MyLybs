package com.example.mylybs.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylybs.data.entity.Book
import com.example.mylybs.data.entity.Borrowing
import com.example.mylybs.data.entity.BorrowingWithBook
import com.example.mylybs.data.repository.BookRepository
import com.example.mylybs.data.repository.BorrowingRepository
import com.example.mylybs.utils.SessionManager // Import ini
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// UPDATE CONSTRUCTOR:
class BorrowingViewModel(
    private val borrowingRepository: BorrowingRepository,
    private val bookRepository: BookRepository,
    private val sessionManager: SessionManager // <--- Tambahkan ini
) : ViewModel() {

    private fun getUserId(): Int = sessionManager.getUserId()

    fun getAllBorrowings(userId: Int = getUserId()): StateFlow<List<BorrowingWithBook>> {
        return borrowingRepository.getAllBorrowings(userId)
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    }

    fun getActiveBorrowingsCount(userId: Int = getUserId()): StateFlow<Int> {
        return borrowingRepository.getActiveBorrowingsCount(userId)
            .stateIn(viewModelScope, SharingStarted.Lazily, 0)
    }

    fun insertBorrowing(
        borrowing: Borrowing,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // Pastikan userId terisi otomatis
                val finalBorrowing = if(borrowing.userId == 0) borrowing.copy(userId = getUserId()) else borrowing

                // Update book status to borrowed
                val book = bookRepository.getBookById(finalBorrowing.bookId)
                if (book != null) {
                    bookRepository.updateBook(book.copy(status = "borrowed"))
                    borrowingRepository.insertBorrowing(finalBorrowing)
                    onSuccess()
                } else {
                    onError("Buku tidak ditemukan")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Gagal menambah peminjaman")
            }
        }
    }

    fun returnBook(
        borrowing: Borrowing,
        returnDate: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val updatedBorrowing = borrowing.copy(
                    status = "returned",
                    returnDate = returnDate
                )
                borrowingRepository.updateBorrowing(updatedBorrowing)

                val book = bookRepository.getBookById(borrowing.bookId)
                if (book != null) {
                    bookRepository.updateBook(book.copy(status = "available"))
                }

                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal mengembalikan buku")
            }
        }
    }
}