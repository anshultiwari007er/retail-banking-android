package com.example.retailbank.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retailbank.domain.usecase.LoginResult
import com.example.retailbank.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val usernameError: Boolean = false,
    val passwordError: Boolean = false,
    val invalidCredentials: Boolean = false,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) = _uiState.update {
        it.copy(username = value, usernameError = false, invalidCredentials = false)
    }

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(password = value, passwordError = false, invalidCredentials = false)
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, invalidCredentials = false) }
            val result = loginUseCase(current.username, current.password)
            _uiState.update {
                when (result) {
                    LoginResult.Success -> it.copy(isLoading = false, isLoggedIn = true)
                    is LoginResult.InvalidInput -> it.copy(
                        isLoading = false,
                        usernameError = result.usernameMissing,
                        passwordError = result.passwordMissing,
                    )
                    LoginResult.InvalidCredentials -> it.copy(isLoading = false, invalidCredentials = true)
                }
            }
        }
    }
}
