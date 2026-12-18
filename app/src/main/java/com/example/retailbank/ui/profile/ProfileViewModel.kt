package com.example.retailbank.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retailbank.domain.model.Customer
import com.example.retailbank.domain.model.DomainError
import com.example.retailbank.domain.model.DomainResult
import com.example.retailbank.domain.usecase.GetCustomerUseCase
import com.example.retailbank.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Success(val customer: Customer) : ProfileUiState
    data class Error(val error: DomainError) : ProfileUiState
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getCustomer: GetCustomerUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    /** Served from the shared repository cache, so opening this tab doesn't re-hit the API. */
    fun load() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            _uiState.value = when (val result = getCustomer()) {
                is DomainResult.Success -> ProfileUiState.Success(result.value)
                is DomainResult.Failure -> ProfileUiState.Error(result.error)
            }
        }
    }

    fun logout() = logoutUseCase()
}
