package com.example.mylybs

import android.app.Application
import com.example.mylybs.data.database.AppDatabase
import com.example.mylybs.data.repository.BookRepository
import com.example.mylybs.data.repository.BorrowingRepository
import com.example.mylybs.data.repository.UserRepository
import com.example.mylybs.utils.SessionManager

class MyLybsApplication : Application() {
    // Inisialisasi Database
    private val database by lazy { AppDatabase.getDatabase(this) }

    // Inisialisasi Session & Repositories
    val sessionManager by lazy { SessionManager(this) }
    val userRepository by lazy { UserRepository(database.userDao()) }
    val bookRepository by lazy { BookRepository(database.bookDao()) }
    val borrowingRepository by lazy { BorrowingRepository(database.borrowingDao()) }
}