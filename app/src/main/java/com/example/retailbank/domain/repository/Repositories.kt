package com.example.retailbank.domain.repository

import com.example.retailbank.domain.model.Account
import com.example.retailbank.domain.model.Customer
import com.example.retailbank.domain.model.DomainResult
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    /** Mock session state. Held in memory only; nothing is persisted. */
    val isLoggedIn: StateFlow<Boolean>

    /** Returns true and starts a mock session when the credentials are accepted. */
    suspend fun login(username: String, password: String): Boolean

    fun logout()
}

interface CustomerRepository {
    /** Cached after the first success so tabs don't trigger repeated requests. */
    suspend fun getCustomer(forceRefresh: Boolean = false): DomainResult<Customer>

    fun clearCache()
}

interface AccountRepository {
    suspend fun getAccounts(): List<Account>
}
