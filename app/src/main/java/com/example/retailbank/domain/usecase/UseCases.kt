package com.example.retailbank.domain.usecase

import com.example.retailbank.domain.model.Account
import com.example.retailbank.domain.model.Customer
import com.example.retailbank.domain.model.DomainResult
import com.example.retailbank.domain.repository.AccountRepository
import com.example.retailbank.domain.repository.AuthRepository
import com.example.retailbank.domain.repository.CustomerRepository
import javax.inject.Inject

sealed interface LoginResult {
    data object Success : LoginResult
    data class InvalidInput(val usernameMissing: Boolean, val passwordMissing: Boolean) : LoginResult
    data object InvalidCredentials : LoginResult
}

class LoginUseCase @Inject constructor(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): LoginResult {
        val user = username.trim()
        if (user.isEmpty() || password.isEmpty()) {
            return LoginResult.InvalidInput(
                usernameMissing = user.isEmpty(),
                passwordMissing = password.isEmpty(),
            )
        }
        return if (authRepository.login(user, password)) LoginResult.Success else LoginResult.InvalidCredentials
    }
}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val customerRepository: CustomerRepository,
) {
    operator fun invoke() {
        authRepository.logout()
        customerRepository.clearCache()
    }
}

class GetCustomerUseCase @Inject constructor(private val repository: CustomerRepository) {
    suspend operator fun invoke(forceRefresh: Boolean = false): DomainResult<Customer> =
        repository.getCustomer(forceRefresh)
}

class GetAccountsUseCase @Inject constructor(private val repository: AccountRepository) {
    suspend operator fun invoke(): List<Account> = repository.getAccounts()
}
