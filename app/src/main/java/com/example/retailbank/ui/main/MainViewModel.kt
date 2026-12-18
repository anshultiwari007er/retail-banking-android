package com.example.retailbank.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retailbank.domain.repository.AuthRepository
import com.example.retailbank.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Holds the system splash on screen briefly, then decides the start destination from the mock session. */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _startRoute = MutableStateFlow<String?>(null)
    val startRoute: StateFlow<String?> = _startRoute.asStateFlow()

    init {
        viewModelScope.launch {
            delay(MIN_SPLASH_MS)
            _startRoute.value = if (authRepository.isLoggedIn.value) Routes.MAIN else Routes.LOGIN
        }
    }

    private companion object {
        const val MIN_SPLASH_MS = 800L
    }
}
