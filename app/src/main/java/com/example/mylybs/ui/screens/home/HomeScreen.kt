package com.example.mylybs.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mylybs.navigation.Screen
import com.example.mylybs.ui.components.StatCard
import com.example.mylybs.ui.theme.PrimaryBlue
import com.example.mylybs.ui.theme.SecondaryGreen
import com.example.mylybs.ui.theme.WarningOrange
import com.example.mylybs.utils.SessionManager
import com.example.mylybs.viewmodel.BookViewModel
import com.example.mylybs.viewmodel.BorrowingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    sessionManager: SessionManager,
    bookViewModel: BookViewModel,
    borrowingViewModel: BorrowingViewModel
) {
    val name = sessionManager.getName() ?: "User"
    val userId = sessionManager.getUserId()

    // Collect Data Realtime
    val totalBooks by bookViewModel.getTotalBooks(userId).collectAsState()
    val borrowedBooks by bookViewModel.getBorrowedBooksCount(userId).collectAsState()
    val activeBorrowings by borrowingViewModel.getActiveBorrowingsCount(userId).collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Halo, $name 👋", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Selamat Datang kembali", style = MaterialTheme.typography.bodySmall)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                    IconButton(onClick = {
                        sessionManager.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Section Statistik
            Text("Statistik", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Total Buku",
                    value = totalBooks.toString(),
                    icon = Icons.Default.LibraryBooks,
                    backgroundColor = PrimaryBlue,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Dipinjam",
                    value = borrowedBooks.toString(),
                    icon = Icons.Default.Bookmark,
                    backgroundColor = WarningOrange,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            StatCard(
                title = "Peminjaman Aktif",
                value = activeBorrowings.toString(),
                icon = Icons.Default.Schedule,
                backgroundColor = SecondaryGreen,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section Menu
            Text("Menu Utama", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            MenuCard(
                title = "Kelola Buku",
                subtitle = "Tambah, edit, dan hapus koleksi buku",
                icon = Icons.Default.Book,
                onClick = { navController.navigate(Screen.Books.route) }
            )

            MenuCard(
                title = "Peminjaman",
                subtitle = "Catat buku yang dipinjam teman",
                icon = Icons.Default.People,
                onClick = { navController.navigate(Screen.Borrowings.route) }
            )

            MenuCard(
                title = "Profil Saya",
                subtitle = "Lihat dan edit informasi akun",
                icon = Icons.Default.AccountCircle,
                onClick = { navController.navigate(Screen.Profile.route) }
            )
        }
    }
}

@Composable
fun MenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}