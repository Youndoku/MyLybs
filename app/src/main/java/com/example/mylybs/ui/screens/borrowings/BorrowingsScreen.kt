package com.example.mylybs.ui.screens.borrowings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mylybs.data.entity.BorrowingWithBook
import com.example.mylybs.navigation.Screen
import com.example.mylybs.ui.components.EmptyState
import com.example.mylybs.ui.theme.PrimaryBlue
import com.example.mylybs.ui.theme.SecondaryGreen
import com.example.mylybs.utils.DateUtils
import com.example.mylybs.utils.SessionManager
import com.example.mylybs.viewmodel.BorrowingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorrowingsScreen(
    navController: NavController,
    sessionManager: SessionManager,
    borrowingViewModel: BorrowingViewModel
) {
    val userId = sessionManager.getUserId()
    val borrowings by borrowingViewModel.getAllBorrowings(userId).collectAsState(initial = emptyList())
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Peminjaman") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AddBorrowing.route) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, "Pinjamkan Buku")
            }
        }
    ) { padding ->
        if (borrowings.isEmpty()) {
            EmptyState(
                icon = Icons.Default.History,
                message = "Belum ada riwayat peminjaman",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 80.dp),
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {
                items(borrowings) { item ->
                    BorrowingCard(
                        item = item,
                        onReturnClick = {
                            borrowingViewModel.returnBook(
                                borrowing = item.borrowing,
                                returnDate = DateUtils.getCurrentDate(),
                                onSuccess = {
                                    Toast.makeText(context, "Buku dikembalikan", Toast.LENGTH_SHORT).show()
                                },
                                onError = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BorrowingCard(
    item: BorrowingWithBook,
    onReturnClick: () -> Unit
) {
    val isActive = item.borrowing.status == "active"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.book.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (isActive) PrimaryBlue.copy(alpha = 0.1f) else SecondaryGreen.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = if (isActive) "DIPINJAM" else "DIKEMBALIKAN",
                        color = if (isActive) PrimaryBlue else SecondaryGreen,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Peminjam: ", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text(item.borrowing.borrowerName, style = MaterialTheme.typography.bodyMedium)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tanggal Pinjam: ", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text(item.borrowing.borrowDate, style = MaterialTheme.typography.bodyMedium)
            }

            if (!isActive) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Tanggal Kembali: ", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text(item.borrowing.returnDate ?: "-", style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (isActive) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onReturnClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryGreen)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tandai Sudah Kembali")
                }
            }
        }
    }
}