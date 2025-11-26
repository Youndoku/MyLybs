package com.example.mylybs.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class BorrowingWithBook(
    @Embedded val borrowing: Borrowing,
    @Relation(
        parentColumn = "bookId",
        entityColumn = "id"
    )
    val book: Book
)