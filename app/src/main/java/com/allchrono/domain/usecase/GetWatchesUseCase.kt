package com.allchrono.domain.usecase

import com.allchrono.domain.model.Watch
import com.allchrono.domain.repository.WatchRepository
import javax.inject.Inject

class GetWatchesUseCase @Inject constructor(
    private val repository: WatchRepository,
) {
    suspend operator fun invoke(): Result<List<Watch>> = repository.getWatches()
}
