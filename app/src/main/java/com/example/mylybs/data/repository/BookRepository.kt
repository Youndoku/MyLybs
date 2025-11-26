package com.example.mylybs.data.repository

import com.example.mylybs.data.dao.BookDao
import com.example.mylybs.data.entity.Book
import kotlinx.coroutines.flow.Flow

class BookRepository(private val bookDao: BookDao) {
    fun getAllBooks(userId: Int): Flow<List<Book>> {
        return bookDao.getAllBooks(userId)
    }

    suspend fun getBookById(bookId: Int): Book? {
        return bookDao.getBookById(bookId)
    }

    fun getBooksByStatus(userId: Int, status: String): Flow<List<Book>> {
        return bookDao.getBooksByStatus(userId, status)
    }

    fun searchBooks(userId: Int, query: String): Flow<List<Book>> {
        return bookDao.searchBooks(userId, query)
    }

    suspend fun insertBook(book: Book): Long {
        return bookDao.insert(book)
    }

    suspend fun updateBook(book: Book) {
        bookDao.update(book)
    }

    suspend fun deleteBook(book: Book) {
        bookDao.delete(book)
    }

    fun getTotalBooks(userId: Int): Flow<Int> {
        return bookDao.getTotalBooks(userId)
    }

    fun getBorrowedBooksCount(userId: Int): Flow<Int> {
        return bookDao.getBorrowedBooksCount(userId)
    }
}