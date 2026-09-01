package com.allchrono.data.repository

import com.allchrono.data.datasource.WatchLocalDataSource
import com.allchrono.data.mapper.toDomainOrNull
import com.allchrono.domain.model.Watch
import com.allchrono.domain.repository.WatchRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WatchRepositoryImpl @Inject constructor(
    private val localDataSource: WatchLocalDataSource,
) : WatchRepository {

    private val mutex = Mutex()
    private var cachedWatches: List<Watch>? = null

    override suspend fun getWatches(): Result<List<Watch>> = mutex.withLock {
        cachedWatches?.let { return@withLock Result.success(it) }
        runCatching {
            localDataSource.loadWatches().mapNotNull { it.toDomainOrNull() }
        }.onSuccess { cachedWatches = it }
    }
}
