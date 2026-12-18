package com.example.retailbank.ui

import com.example.retailbank.data.repository.MockAccountRepository
import com.example.retailbank.domain.model.Customer
import com.example.retailbank.domain.model.DomainError
import com.example.retailbank.domain.model.DomainResult
import com.example.retailbank.domain.repository.CustomerRepository
import com.example.retailbank.domain.usecase.GetAccountsUseCase
import com.example.retailbank.domain.usecase.GetCustomerUseCase
import com.example.retailbank.testutil.MainDispatcherRule
import com.example.retailbank.ui.home.HomeViewModel
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val customer = Customer(1, "Leanne Graham", "Bret", "Sincere@april.biz")
    private val repository = mockk<CustomerRepository>()

    private fun viewModel() = HomeViewModel(
        getCustomer = GetCustomerUseCase(repository),
        getAccounts = GetAccountsUseCase(MockAccountRepository()),
    )

    @Test
    fun `successful load exposes customer and three mock accounts`() {
        coEvery { repository.getCustomer(any()) } returns DomainResult.Success(customer)

        val state = viewModel().uiState.value

        assertFalse(state.isLoading)
        assertEquals(customer, state.customer)
        assertEquals(3, state.accounts.size)
        assertNull(state.error)
    }

    @Test
    fun `failure exposes an error and retry recovers`() {
        coEvery { repository.getCustomer(any()) } returnsMany listOf(
            DomainResult.Failure(DomainError.NoConnection),
            DomainResult.Success(customer),
        )

        val vm = viewModel()
        assertEquals(DomainError.NoConnection, vm.uiState.value.error)
        assertNull(vm.uiState.value.customer)

        vm.load(forceRefresh = true)

        assertNull(vm.uiState.value.error)
        assertNotNull(vm.uiState.value.customer)
    }
}
