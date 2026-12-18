package com.example.retailbank.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retailbank.domain.model.Account
import com.example.retailbank.domain.model.Customer
import com.example.retailbank.domain.model.DomainError
import com.example.retailbank.domain.model.DomainResult
import com.example.retailbank.domain.usecase.GetAccountsUseCase
import com.example.retailbank.domain.usecase.GetCustomerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val customer: Customer? = null,
    val accounts: List<Account> = emptyList(),
    val error: DomainError? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCustomer: GetCustomerUseCase,
    private val getAccounts: GetAccountsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    /** Used for first load, pull-to-refresh and retry. */
    fun load(forceRefresh: Boolean = false) {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = it.customer == null,
                    isRefreshing = it.customer != null && forceRefresh,
                    error = null,
                )
            }
            val accounts = getAccounts()
            when (val result = getCustomer(forceRefresh)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        customer = result.value,
                        accounts = accounts,
                    )
                }
                is DomainResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, isRefreshing = false, error = result.error)
                }
            }
        }
    }
}
