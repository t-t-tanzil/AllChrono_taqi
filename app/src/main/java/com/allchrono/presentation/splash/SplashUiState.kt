package com.allchrono.presentation.splash

data class SplashUiState(
    val isReady: Boolean = false,
    val isConnected: Boolean = true,
    val loadError: String? = null,
)
