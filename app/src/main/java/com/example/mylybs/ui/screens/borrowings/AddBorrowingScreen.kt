package com.example.mylybs.ui.screens.borrowings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mylybs.data.entity.Book
import com.example.mylybs.data.entity.Borrowing
import com.example.mylybs.ui.components.CustomButton
import com.example.mylybs.ui.components.CustomTextField
import com.example.mylybs.utils.DateUtils
import com.example.mylybs.utils.SessionManager
import com.example.mylybs.viewmodel.BookViewModel
import com.example.mylybs.viewmodel.BorrowingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBorrowingScreen(
    navController: NavController,
    sessionManager: SessionManager,
    bookViewModel: BookViewModel,
    borrowingViewModel: BorrowingViewModel
) {
    val userId = sessionManager.getUserId()
    var borrowerName by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf<Book?>(null) }
    var isExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    // 👇 PERBAIKAN DISINI: emptyList<Book>()
    val booksUiState by bookViewModel.booksUiState.collectAsState()

    // Ambil buku dari UiState
    val allBooks = when(val state = booksUiState) {
        is com.example.mylybs.viewmodel.BooksUiState.Success -> state.books
        else -> emptyList()
    }

    val availableBooks = allBooks.filter { it.status == "available" }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catat Peminjaman") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            ExposedDropdownMenuBox(expanded = isExpanded, onExpandedChange = { isExpanded = !isExpanded }, modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedBook?.title ?: "Pilih Buku",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    label = { Text("Buku yang dipinjam") }
                )
                ExposedDropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
                    if (availableBooks.isEmpty()) {
                        DropdownMenuItem(text = { Text("Tidak ada buku tersedia") }, onClick = { isExpanded = false })
                    } else {
                        availableBooks.forEach { book ->
                            DropdownMenuItem(text = { Text(book.title) }, onClick = { selectedBook = book; isExpanded = false })
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            CustomTextField(value = borrowerName, onValueChange = { borrowerName = it }, label = "Nama Peminjam", leadingIcon = Icons.Default.Person)
            Spacer(modifier = Modifier.weight(1f))
            CustomButton(
                text = "Simpan Peminjaman",
                onClick = {
                    if (borrowerName.isBlank() || selectedBook == null) {
                        Toast.makeText(context, "Pilih buku dan isi nama peminjam", Toast.LENGTH_SHORT).show(); return@CustomButton
                    }
                    isLoading = true
                    val borrowing = Borrowing(bookId = selectedBook!!.id, userId = userId, borrowerName = borrowerName, borrowDate = DateUtils.getCurrentDate(), status = "active")
                    borrowingViewModel.insertBorrowing(borrowing, onSuccess = { isLoading = false; Toast.makeText(context, "Peminjaman dicatat", Toast.LENGTH_SHORT).show(); navController.popBackStack() }, onError = { isLoading = false; Toast.makeText(context, it, Toast.LENGTH_SHORT).show() })
                },
                isLoading = isLoading
            )
        }
    }
}