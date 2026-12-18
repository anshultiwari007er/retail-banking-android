package com.example.retailbank.domain

import com.example.retailbank.domain.repository.AuthRepository
import com.example.retailbank.domain.usecase.LoginResult
import com.example.retailbank.domain.usecase.LoginUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LoginUseCaseTest {

    private val auth = mockk<AuthRepository>()
    private val useCase = LoginUseCase(auth)

    @Test
    fun `valid credentials succeed`() = runTest {
        coEvery { auth.login("testuser", "Password123") } returns true

        assertEquals(LoginResult.Success, useCase("testuser", "Password123"))
    }

    @Test
    fun `username is trimmed before authenticating`() = runTest {
        coEvery { auth.login("testuser", "Password123") } returns true

        assertEquals(LoginResult.Success, useCase("  testuser ", "Password123"))
    }

    @Test
    fun `wrong credentials return InvalidCredentials`() = runTest {
        coEvery { auth.login(any(), any()) } returns false

        assertEquals(LoginResult.InvalidCredentials, useCase("testuser", "nope"))
    }

    @Test
    fun `blank fields are rejected without calling the repository`() = runTest {
        assertEquals(
            LoginResult.InvalidInput(usernameMissing = true, passwordMissing = true),
            useCase("   ", ""),
        )
        assertEquals(
            LoginResult.InvalidInput(usernameMissing = false, passwordMissing = true),
            useCase("testuser", ""),
        )
        coVerify(exactly = 0) { auth.login(any(), any()) }
    }
}
