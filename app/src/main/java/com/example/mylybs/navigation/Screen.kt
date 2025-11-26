package com.example.mylybs.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Books : Screen("books")
    object AddBook : Screen("add_book")
    object EditBook : Screen("edit_book/{bookId}") {
        fun createRoute(bookId: Int) = "edit_book/$bookId"
    }
    object Borrowings : Screen("borrowings")
    object AddBorrowing : Screen("add_borrowing")
    object Profile : Screen("profile")
}
