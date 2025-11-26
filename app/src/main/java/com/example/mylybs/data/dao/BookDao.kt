package com.example.mylybs.data.dao

import androidx.room.*
import com.example.mylybs.data.entity.Book
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: Book): Long

    @Update
    suspend fun update(book: Book)

    @Delete
    suspend fun delete(book: Book)

    @Query("SELECT * FROM books WHERE userId = :userId ORDER BY title ASC")
    fun getAllBooks(userId: Int): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBookById(bookId: Int): Book?

    @Query("SELECT * FROM books WHERE userId = :userId AND status = :status")
    fun getBooksByStatus(userId: Int, status: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE userId = :userId AND (title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%')")
    fun searchBooks(userId: Int, query: String): Flow<List<Book>>

    @Query("SELECT COUNT(*) FROM books WHERE userId = :userId")
    fun getTotalBooks(userId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM books WHERE userId = :userId AND status = 'borrowed'")
    fun getBorrowedBooksCount(userId: Int): Flow<Int>
}