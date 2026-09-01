package com.allchrono.presentation.watches

import com.allchrono.domain.model.SortOrder
import com.allchrono.domain.model.Watch

data class WatchListUiState(
    val visibleWatches: List<Watch> = emptyList(),
    val matchCount: Int = 0,
    val searchQuery: String = "",
    val minPrice: String = "",
    val maxPrice: String = "",
    val sortOrder: SortOrder = SortOrder.DEFAULT,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val isOffline: Boolean = false,
    val isFilterSheetVisible: Boolean = false,
    val error: String? = null,
    // Staged edits inside the filter sheet — only committed to the fields above on Apply.
    val pendingMinPrice: String = "",
    val pendingMaxPrice: String = "",
    val pendingSortOrder: SortOrder = SortOrder.DEFAULT,
) {
    val isFilterActive: Boolean
        get() = minPrice.isNotBlank() || maxPrice.isNotBlank() || sortOrder != SortOrder.DEFAULT
}
