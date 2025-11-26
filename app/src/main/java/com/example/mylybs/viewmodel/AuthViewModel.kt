package com.example.mylybs.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylybs.data.entity.User
import com.example.mylybs.data.repository.UserRepository
import com.example.mylybs.utils.DateUtils
import com.example.mylybs.utils.SessionManager // Pastikan import ini ada
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// UPDATE CONSTRUCTOR DI BAWAH INI:
class AuthViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager // <--- Tambahkan ini
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(username: String, password: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                val user = userRepository.login(username, password)
                if (user != null) {
                    // Simpan session saat login berhasil
                    sessionManager.saveLoginSession(user.id, user.username, user.name)
                    _authState.value = AuthState.Success(user)
                } else {
                    _authState.value = AuthState.Error("Username atau password salah")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun register(username: String, password: String, name: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading

                val existingUser = userRepository.getUserByUsername(username)
                if (existingUser != null) {
                    _authState.value = AuthState.Error("Username sudah digunakan")
                    return@launch
                }

                val user = User(
                    username = username,
                    password = password,
                    name = name,
                    createdAt = DateUtils.getCurrentDateTime()
                )

                val userId = userRepository.register(user)
                if (userId > 0) {
                    val newUser = user.copy(id = userId.toInt())
                    // Simpan session saat register berhasil (auto login)
                    sessionManager.saveLoginSession(newUser.id, newUser.username, newUser.name)
                    _authState.value = AuthState.Success(newUser)
                } else {
                    _authState.value = AuthState.Error("Registrasi gagal")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}