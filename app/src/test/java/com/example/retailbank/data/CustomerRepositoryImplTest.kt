package com.example.retailbank.data

import com.example.retailbank.data.remote.UserApi
import com.example.retailbank.data.remote.UserDto
import com.example.retailbank.data.repository.CustomerRepositoryImpl
import com.example.retailbank.domain.model.DomainError
import com.example.retailbank.domain.model.DomainResult
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class CustomerRepositoryImplTest {

    private class FakeUserApi(var behaviour: suspend () -> List<UserDto>) : UserApi {
        var calls = 0
        override suspend fun getUsers(): List<UserDto> {
            calls++
            return behaviour()
        }
    }

    private val users = listOf(
        UserDto(1, "Leanne Graham", "Bret", "Sincere@april.biz"),
        UserDto(2, "Ervin Howell", "Antonette", "Shanna@melissa.tv"),
    )

    @Test
    fun `maps the first returned user to the customer`() = runTest {
        val repo = CustomerRepositoryImpl(FakeUserApi { users })

        val result = repo.getCustomer() as DomainResult.Success

        assertEquals("Leanne Graham", result.value.name)
        assertEquals("Bret", result.value.username)
        assertEquals("Sincere@april.biz", result.value.email)
    }

    @Test
    fun `second call is served from cache until a refresh is forced`() = runTest {
        val api = FakeUserApi { users }
        val repo = CustomerRepositoryImpl(api)

        repo.getCustomer()
        repo.getCustomer()
        assertEquals(1, api.calls)

        repo.getCustomer(forceRefresh = true)
        assertEquals(2, api.calls)
    }

    @Test
    fun `clearing the cache triggers a new request`() = runTest {
        val api = FakeUserApi { users }
        val repo = CustomerRepositoryImpl(api)

        repo.getCustomer()
        repo.clearCache()
        repo.getCustomer()

        assertEquals(2, api.calls)
    }

    @Test
    fun `IOException maps to NoConnection`() = runTest {
        val repo = CustomerRepositoryImpl(FakeUserApi { throw IOException("offline") })

        assertEquals(DomainResult.Failure(DomainError.NoConnection), repo.getCustomer())
    }

    @Test
    fun `HTTP error maps to Server with the status code`() = runTest {
        val repo = CustomerRepositoryImpl(FakeUserApi {
            throw HttpException(Response.error<List<UserDto>>(500, "".toResponseBody(null)))
        })

        assertEquals(DomainResult.Failure(DomainError.Server(500)), repo.getCustomer())
    }

    @Test
    fun `empty list maps to NoData`() = runTest {
        val repo = CustomerRepositoryImpl(FakeUserApi { emptyList() })

        assertEquals(DomainResult.Failure(DomainError.NoData), repo.getCustomer())
    }
}
