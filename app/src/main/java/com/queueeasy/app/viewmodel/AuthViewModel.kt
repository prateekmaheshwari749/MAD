package com.queueeasy.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.queueeasy.app.data.model.User
import com.queueeasy.app.data.model.UserRole
import com.queueeasy.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        val uid = repository.getCurrentUserId()
        if (uid != null) {
            viewModelScope.launch {
                val user = repository.getUserDetails(uid)
                _currentUser.value = user
                if (user != null) {
                    _authState.value = AuthState.Success(user)
                }
            }
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.login(email, pass)
                val uid = repository.currentUser?.uid
                if (uid != null) {
                    val user = repository.getUserDetails(uid)
                    _currentUser.value = user
                    if (user != null) {
                        _authState.value = AuthState.Success(user)
                    } else {
                        _authState.value = AuthState.Error("User details not found")
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun register(name: String, email: String, phone: String, pass: String, role: UserRole) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.register(name, email, phone, pass, role)
                val uid = repository.currentUser?.uid
                if (uid != null) {
                    val user = repository.getUserDetails(uid)
                    _currentUser.value = user
                    if (user != null) {
                        _authState.value = AuthState.Success(user)
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            try {
                repository.forgotPassword(email)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
        _authState.value = AuthState.Idle
    }
}
