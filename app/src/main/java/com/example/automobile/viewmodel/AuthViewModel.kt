package com.example.automobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.automobile.model.User
import com.example.automobile.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        checkUserLoggedIn()
    }

    private fun checkUserLoggedIn() {
        if (authRepository.isUserLoggedIn()) {
            val userId = authRepository.getUserId()
            if (userId != null) {
                viewModelScope.launch {
                    _isLoading.value = true
                    _currentUser.value = authRepository.getUserData(userId)
                    _isLoading.value = false
                }
            }
        }
    }

    fun signIn(email: String, password: String, onNavigate: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            val result = authRepository.signIn(email, password)
            if (result.isSuccess) {
                val user = result.getOrNull()
                _currentUser.value = user
                onNavigate(user?.role ?: "user")
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Login failed"
            }
            _isLoading.value = false
        }
    }

    fun signUp(email: String, password: String, role: String, onNavigate: (String) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            val result = authRepository.signUp(email, password, role)
            if (result.isSuccess) {
                val user = result.getOrNull()
                _currentUser.value = user
                onNavigate(user?.role ?: "user")
            } else {
                _errorMessage.value = result.exceptionOrNull()?.message ?: "Sign up failed"
            }
            _isLoading.value = false
        }
    }

    fun signOut(onNavigateToAuth: () -> Unit) {
        authRepository.logout()
        _currentUser.value = null
        onNavigateToAuth()
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
