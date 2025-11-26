package com.example.mylybs.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mylybs.MyLybsApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                myLybsApplication().userRepository,
                myLybsApplication().sessionManager
            )
        }
        initializer {
            BookViewModel(
                myLybsApplication().bookRepository,
                myLybsApplication().sessionManager
            )
        }
        initializer {
            BorrowingViewModel(
                myLybsApplication().borrowingRepository,
                myLybsApplication().bookRepository,
                myLybsApplication().sessionManager
            )
        }
    }
}

fun CreationExtras.myLybsApplication(): MyLybsApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyLybsApplication)