package com.example.mylybs.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.mylybs.ui.screens.auth.LoginScreen
import com.example.mylybs.ui.screens.auth.RegisterScreen
import com.example.mylybs.ui.screens.auth.SplashScreen
import com.example.mylybs.ui.screens.books.AddBookScreen
import com.example.mylybs.ui.screens.books.BooksScreen
import com.example.mylybs.ui.screens.books.EditBookScreen
import com.example.mylybs.ui.screens.borrowings.AddBorrowingScreen
import com.example.mylybs.ui.screens.borrowings.BorrowingsScreen
import com.example.mylybs.ui.screens.home.HomeScreen
import com.example.mylybs.ui.screens.profile.ProfileScreen
import com.example.mylybs.utils.SessionManager
import com.example.mylybs.viewmodel.AuthViewModel
import com.example.mylybs.viewmodel.BookViewModel
import com.example.mylybs.viewmodel.BorrowingViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    sessionManager: SessionManager,
    authViewModel: AuthViewModel,
    bookViewModel: BookViewModel,
    borrowingViewModel: BorrowingViewModel
) {
    val startDestination = if (sessionManager.isLoggedIn()) {
        Screen.Home.route
    } else {
        Screen.Splash.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }

        composable(Screen.Login.route) {
            LoginScreen(
                navController = navController,
                authViewModel = authViewModel,
                sessionManager = sessionManager
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                navController = navController,
                authViewModel = authViewModel,
                sessionManager = sessionManager
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                sessionManager = sessionManager,
                bookViewModel = bookViewModel,
                borrowingViewModel = borrowingViewModel
            )
        }

        composable(Screen.Books.route) {
            BooksScreen(
                navController = navController,
                sessionManager = sessionManager,
                bookViewModel = bookViewModel
            )
        }

        composable(Screen.AddBook.route) {
            AddBookScreen(
                navController = navController,
                sessionManager = sessionManager,
                bookViewModel = bookViewModel
            )
        }

        composable(
            route = Screen.EditBook.route,
            arguments = listOf(
                navArgument("bookId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getInt("bookId") ?: 0
            EditBookScreen(
                navController = navController,
                bookId = bookId,
                sessionManager = sessionManager,
                bookViewModel = bookViewModel
            )
        }

        composable(Screen.Borrowings.route) {
            BorrowingsScreen(
                navController = navController,
                sessionManager = sessionManager,
                borrowingViewModel = borrowingViewModel
            )
        }

        composable(Screen.AddBorrowing.route) {
            AddBorrowingScreen(
                navController = navController,
                sessionManager = sessionManager,
                bookViewModel = bookViewModel,
                borrowingViewModel = borrowingViewModel
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                navController = navController,
                sessionManager = sessionManager
            )
        }
    }
}