package com.allchrono.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allchrono.core.network.ConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MIN_SPLASH_DURATION_MS = 900L

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Connectivity is checked so the listing can decide up front whether to even
            // attempt network images — the local dataset never waits on this result.
            val isConnected = connectivityObserver.isCurrentlyConnected()
            delay(MIN_SPLASH_DURATION_MS)
            _uiState.value = _uiState.value.copy(isConnected = isConnected, isReady = true)
        }
    }
}
