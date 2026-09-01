package com.allchrono.core.network

import kotlinx.coroutines.flow.Flow

/**
 * Isolates connectivity checks behind a single abstraction so the UI never talks to
 * ConnectivityManager directly, and so it can be faked in tests.
 */
interface ConnectivityObserver {
    fun isCurrentlyConnected(): Boolean
    fun observe(): Flow<Boolean>
}
