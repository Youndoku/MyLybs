package com.example.mylybs.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mylybs.data.dao.BookDao
import com.example.mylybs.data.dao.BorrowingDao
import com.example.mylybs.data.dao.UserDao
import com.example.mylybs.data.entity.Book
import com.example.mylybs.data.entity.Borrowing
import com.example.mylybs.data.entity.User

@Database(
    entities = [User::class, Book::class, Borrowing::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun bookDao(): BookDao
    abstract fun borrowingDao(): BorrowingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mylybs_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}