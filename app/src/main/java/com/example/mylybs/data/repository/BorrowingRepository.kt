package com.example.mylybs.data.repository

import com.example.mylybs.data.dao.BorrowingDao
import com.example.mylybs.data.entity.Borrowing
import com.example.mylybs.data.entity.BorrowingWithBook
import kotlinx.coroutines.flow.Flow

class BorrowingRepository(private val borrowingDao: BorrowingDao) {
    fun getAllBorrowings(userId: Int): Flow<List<BorrowingWithBook>> {
        return borrowingDao.getAllBorrowings(userId)
    }

    fun getBorrowingsByStatus(userId: Int, status: String): Flow<List<BorrowingWithBook>> {
        return borrowingDao.getBorrowingsByStatus(userId, status)
    }

    suspend fun getBorrowingById(borrowingId: Int): Borrowing? {
        return borrowingDao.getBorrowingById(borrowingId)
    }

    suspend fun insertBorrowing(borrowing: Borrowing): Long {
        return borrowingDao.insert(borrowing)
    }

    suspend fun updateBorrowing(borrowing: Borrowing) {
        borrowingDao.update(borrowing)
    }

    suspend fun deleteBorrowing(borrowing: Borrowing) {
        borrowingDao.delete(borrowing)
    }

    fun getActiveBorrowingsCount(userId: Int): Flow<Int> {
        return borrowingDao.getActiveBorrowingsCount(userId)
    }
}