package com.example.retailbank.data.remote

import com.example.retailbank.domain.model.Customer
import kotlinx.serialization.Serializable
import retrofit2.http.GET

interface UserApi {
    @GET("users")
    suspend fun getUsers(): List<UserDto>
}

@Serializable
data class UserDto(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
)

fun UserDto.toDomain() = Customer(id = id, name = name, username = username, email = email)
