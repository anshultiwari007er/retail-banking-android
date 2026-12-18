package com.example.retailbank.data.repository

import com.example.retailbank.domain.model.Account
import com.example.retailbank.domain.model.AccountType
import com.example.retailbank.domain.repository.AccountRepository
import java.math.BigDecimal
import javax.inject.Inject

/** JSONPlaceholder has no banking data, so accounts are mocked locally. */
class MockAccountRepository @Inject constructor() : AccountRepository {
    override suspend fun getAccounts(): List<Account> = listOf(
        Account("acc-1234", AccountType.CURRENT, "**** 1234", BigDecimal("5250.00")),
        Account("acc-5678", AccountType.SAVINGS, "**** 5678", BigDecimal("12750.00")),
        Account("acc-9012", AccountType.CREDIT_CARD, "**** 9012", BigDecimal("1200.00")),
    )
}
