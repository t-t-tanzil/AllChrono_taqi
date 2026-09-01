package com.allchrono.domain.repository

import com.allchrono.domain.model.Watch

interface WatchRepository {
    suspend fun getWatches(): Result<List<Watch>>
}
