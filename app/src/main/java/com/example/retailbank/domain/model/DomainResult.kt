package com.example.retailbank.domain.model

sealed interface DomainError {
    data object NoConnection : DomainError
    data class Server(val code: Int) : DomainError
    data object NoData : DomainError
    data object Unknown : DomainError
}

sealed interface DomainResult<out T> {
    data class Success<T>(val value: T) : DomainResult<T>
    data class Failure(val error: DomainError) : DomainResult<Nothing>
}
