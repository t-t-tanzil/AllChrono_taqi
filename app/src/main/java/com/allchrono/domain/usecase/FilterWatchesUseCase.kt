package com.allchrono.domain.usecase

import com.allchrono.domain.model.SortOrder
import com.allchrono.domain.model.Watch
import com.allchrono.domain.model.WatchFilter
import javax.inject.Inject

/**
 * Applies search, price-range filtering and sorting, in that order, so results are
 * deterministic regardless of how the underlying list was loaded.
 */
class FilterWatchesUseCase @Inject constructor() {

    operator fun invoke(watches: List<Watch>, filter: WatchFilter): List<Watch> {
        val query = filter.query.trim()

        val matched = watches.filter { watch ->
            matchesQuery(watch, query) && withinPriceRange(watch, filter.minPrice, filter.maxPrice)
        }

        return when (filter.sortOrder) {
            SortOrder.DEFAULT -> matched
            SortOrder.PRICE_LOW_TO_HIGH -> matched.sortedBy { it.price }
            SortOrder.PRICE_HIGH_TO_LOW -> matched.sortedByDescending { it.price }
        }
    }

    private fun matchesQuery(watch: Watch, query: String): Boolean {
        if (query.isEmpty()) return true
        return watch.make.contains(query, ignoreCase = true) ||
            watch.model.contains(query, ignoreCase = true) ||
            "${watch.make} ${watch.model}".contains(query, ignoreCase = true)
    }

    private fun withinPriceRange(watch: Watch, minPrice: Long?, maxPrice: Long?): Boolean {
        if (minPrice != null && watch.price < minPrice) return false
        if (maxPrice != null && watch.price > maxPrice) return false
        return true
    }
}
