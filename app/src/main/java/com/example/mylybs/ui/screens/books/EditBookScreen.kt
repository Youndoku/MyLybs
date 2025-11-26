package com.example.mylybs.ui.screens.books

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mylybs.data.entity.Book
import com.example.mylybs.ui.components.CustomButton
import com.example.mylybs.ui.components.CustomTextField
import com.example.mylybs.utils.SessionManager
import com.example.mylybs.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBookScreen(
    navController: NavController,
    bookId: Int,
    sessionManager: SessionManager,
    bookViewModel: BookViewModel
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var currentBook by remember { mutableStateOf<Book?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Load data buku saat pertama kali dibuka
    LaunchedEffect(bookId) {
        val book = bookViewModel.getBookById(bookId)
        if (book != null) {
            currentBook = book
            title = book.title
            author = book.author
            genre = book.genre
            year = book.year.toString()
        }
    }

    // Dialog Konfirmasi Hapus
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Buku?") },
            text = { Text("Apakah Anda yakin ingin menghapus buku ini? Data tidak dapat dikembalikan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        currentBook?.let { book ->
                            bookViewModel.deleteBook(book,
                                onSuccess = {
                                    Toast.makeText(context, "Buku dihapus", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                },
                                onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                            )
                        }
                        showDeleteDialog = false
                    }
                ) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Buku") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            CustomTextField(value = title, onValueChange = { title = it }, label = "Judul Buku")
            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(value = author, onValueChange = { author = it }, label = "Penulis")
            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(value = genre, onValueChange = { genre = it }, label = "Genre")
            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = year,
                onValueChange = { if (it.length <= 4) year = it },
                label = "Tahun Terbit",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.weight(1f))

            CustomButton(
                text = "Update Buku",
                onClick = {
                    if (title.isBlank() || author.isBlank() || year.isBlank()) {
                        Toast.makeText(context, "Mohon lengkapi data", Toast.LENGTH_SHORT).show()
                        return@CustomButton
                    }

                    currentBook?.let { oldBook ->
                        isLoading = true
                        val updatedBook = oldBook.copy(
                            title = title,
                            author = author,
                            genre = genre,
                            year = year.toIntOrNull() ?: 0
                        )

                        bookViewModel.updateBook(
                            book = updatedBook,
                            onSuccess = {
                                isLoading = false
                                Toast.makeText(context, "Buku berhasil diupdate", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            },
                            onError = {
                                isLoading = false
                                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                },
                isLoading = isLoading
            )
        }
    }
}