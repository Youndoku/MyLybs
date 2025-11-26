package com.example.mylybs.data.dao

import androidx.room.*
import com.example.mylybs.data.entity.Borrowing
import com.example.mylybs.data.entity.BorrowingWithBook
import kotlinx.coroutines.flow.Flow

@Dao
interface BorrowingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(borrowing: Borrowing): Long

    @Update
    suspend fun update(borrowing: Borrowing)

    @Delete
    suspend fun delete(borrowing: Borrowing)

    @Transaction
    @Query("SELECT * FROM borrowings WHERE userId = :userId ORDER BY borrowDate DESC")
    fun getAllBorrowings(userId: Int): Flow<List<BorrowingWithBook>>

    @Transaction
    @Query("SELECT * FROM borrowings WHERE userId = :userId AND status = :status ORDER BY borrowDate DESC")
    fun getBorrowingsByStatus(userId: Int, status: String): Flow<List<BorrowingWithBook>>

    @Query("SELECT * FROM borrowings WHERE id = :borrowingId")
    suspend fun getBorrowingById(borrowingId: Int): Borrowing?

    @Query("SELECT COUNT(*) FROM borrowings WHERE userId = :userId AND status = 'active'")
    fun getActiveBorrowingsCount(userId: Int): Flow<Int>
}