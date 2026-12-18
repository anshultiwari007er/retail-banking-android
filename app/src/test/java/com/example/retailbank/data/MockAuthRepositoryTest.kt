package com.example.retailbank.data

import com.example.retailbank.data.repository.MockAuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MockAuthRepositoryTest {

    private val repository = MockAuthRepository()

    @Test
    fun `demo credentials start a session and logout clears it`() = runTest {
        assertTrue(repository.login("testuser", "Password123"))
        assertTrue(repository.isLoggedIn.value)

        repository.logout()
        assertFalse(repository.isLoggedIn.value)
    }

    @Test
    fun `wrong password is rejected and no session starts`() = runTest {
        assertFalse(repository.login("testuser", "password123"))
        assertFalse(repository.isLoggedIn.value)
    }
}
