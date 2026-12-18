package com.example.retailbank.domain.model

import java.math.BigDecimal

data class Customer(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
)

enum class AccountType { CURRENT, SAVINGS, CREDIT_CARD }

data class Account(
    val id: String,
    val type: AccountType,
    /** Already masked, e.g. "**** 1234". Full account numbers never enter the app. */
    val maskedNumber: String,
    val balance: BigDecimal,
)
