package com.example.retailbank.di

import com.example.retailbank.data.repository.CustomerRepositoryImpl
import com.example.retailbank.data.repository.MockAccountRepository
import com.example.retailbank.data.repository.MockAuthRepository
import com.example.retailbank.domain.repository.AccountRepository
import com.example.retailbank.domain.repository.AuthRepository
import com.example.retailbank.domain.repository.CustomerRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindAuth(impl: MockAuthRepository): AuthRepository
    @Binds @Singleton abstract fun bindCustomer(impl: CustomerRepositoryImpl): CustomerRepository
    @Binds @Singleton abstract fun bindAccounts(impl: MockAccountRepository): AccountRepository
}
