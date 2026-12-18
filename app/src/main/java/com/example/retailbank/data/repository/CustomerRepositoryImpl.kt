package com.example.retailbank.data.repository

import com.example.retailbank.data.remote.UserApi
import com.example.retailbank.data.remote.toDomain
import com.example.retailbank.domain.model.Customer
import com.example.retailbank.domain.model.DomainError
import com.example.retailbank.domain.model.DomainResult
import com.example.retailbank.domain.repository.CustomerRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepositoryImpl @Inject constructor(
    private val api: UserApi,
) : CustomerRepository {

    private val mutex = Mutex()

    @Volatile
    private var cached: Customer? = null

    override suspend fun getCustomer(forceRefresh: Boolean): DomainResult<Customer> = mutex.withLock {
        val existing = cached
        if (existing != null && !forceRefresh) return@withLock DomainResult.Success(existing)
        fetch()
    }

    private suspend fun fetch(): DomainResult<Customer> = try {
        // The assessment allows using the first returned user as the logged-in customer.
        val first = api.getUsers().firstOrNull()
        if (first == null) {
            DomainResult.Failure(DomainError.NoData)
        } else {
            val customer = first.toDomain()
            cached = customer
            DomainResult.Success(customer)
        }
    } catch (e: IOException) {
        DomainResult.Failure(DomainError.NoConnection)
    } catch (e: HttpException) {
        DomainResult.Failure(DomainError.Server(e.code()))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DomainResult.Failure(DomainError.Unknown)
    }

    override fun clearCache() {
        cached = null
    }
}
