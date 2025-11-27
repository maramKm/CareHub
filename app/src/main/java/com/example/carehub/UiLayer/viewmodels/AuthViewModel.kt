package com.example.carehub.UiLayer.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carehub.domain.models.User
import com.example.carehub.domain.repositories.AuthRepository
import com.example.carehub.domain.usecases.auth.LoginUseCase
import com.example.carehub.domain.usecases.auth.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    private val _navigationEvent = MutableSharedFlow<NavigationDestination>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(loading = true)
            try {
                val user = loginUseCase(email, password)
                _uiState.value = AuthUiState(user = user, success = true)
                _navigationEvent.emit(NavigationDestination.Home(user.role))
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.message ?: "Login failed")
            }
        }
    }


    fun register(fullName: String, email: String, password: String, role: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(loading = true)
            try {
                val user = registerUseCase(fullName, email, password, role)
                _uiState.value = AuthUiState(user = user, success = true)
                _navigationEvent.emit(NavigationDestination.Home(user.role))
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.message ?: "Registration failed")
            }
        }
    }

    fun getCurrentUserId(): String? = authRepository.currentUid()


    fun signOut() {
        authRepository.signOut()
        _uiState.value = AuthUiState()
    }

    fun clear() {
        _uiState.value = AuthUiState()
    }
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

sealed class NavigationDestination {
    object Login : NavigationDestination()
    data class Home(val role: String) : NavigationDestination()
}
data class AuthUiState(
    val loading: Boolean = false,
    val user: User? = null,
    val success: Boolean = false,
    val error: String? = null
)