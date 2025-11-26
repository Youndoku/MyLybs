package com.example.mylybs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.mylybs.navigation.NavGraph
import com.example.mylybs.ui.theme.MyLybsTheme
import com.example.mylybs.viewmodel.AppViewModelProvider
import com.example.mylybs.viewmodel.AuthViewModel
import com.example.mylybs.viewmodel.BookViewModel
import com.example.mylybs.viewmodel.BorrowingViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Casting ke MyLybsApplication
        val app = application as MyLybsApplication
        val sessionManager = app.sessionManager

        val authViewModel: AuthViewModel by viewModels { AppViewModelProvider.Factory }
        val bookViewModel: BookViewModel by viewModels { AppViewModelProvider.Factory }
        val borrowingViewModel: BorrowingViewModel by viewModels { AppViewModelProvider.Factory }

        setContent {
            MyLybsTheme { // <-- Gunakan MyLybsTheme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavGraph(
                        navController = navController,
                        sessionManager = sessionManager,
                        authViewModel = authViewModel,
                        bookViewModel = bookViewModel,
                        borrowingViewModel = borrowingViewModel
                    )
                }
            }
        }
    }
}