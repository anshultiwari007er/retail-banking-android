package com.example.retailbank.data.repository

import com.example.retailbank.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock authentication for the assessment only. The demo credential is a fixed constant,
 * no real credentials are collected, and nothing (including the session) is persisted.
 */
@Singleton
class MockAuthRepository @Inject constructor() : AuthRepository {

    private val _isLoggedIn = MutableStateFlow(false)
    override val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    override suspend fun login(username: String, password: String): Boolean {
        val ok = username == DEMO_USERNAME && password == DEMO_PASSWORD
        _isLoggedIn.value = ok
        return ok
    }

    override fun logout() {
        _isLoggedIn.value = false
    }

    companion object {
        const val DEMO_USERNAME = "testuser"
        const val DEMO_PASSWORD = "Password123"
    }
}
