package com.allchrono.presentation.watches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.allchrono.core.network.ConnectivityObserver
import com.allchrono.domain.model.SortOrder
import com.allchrono.domain.model.Watch
import com.allchrono.domain.model.WatchFilter
import com.allchrono.domain.usecase.FilterWatchesUseCase
import com.allchrono.domain.usecase.GetWatchesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val PAGE_SIZE = 10

@HiltViewModel
class WatchListViewModel @Inject constructor(
    private val getWatchesUseCase: GetWatchesUseCase,
    private val filterWatchesUseCase: FilterWatchesUseCase,
    private val connectivityObserver: ConnectivityObserver,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WatchListUiState())
    val uiState: StateFlow<WatchListUiState> = _uiState.asStateFlow()

    private var allWatches: List<Watch> = emptyList()
    private var filteredWatches: List<Watch> = emptyList()
    private var visibleCount: Int = PAGE_SIZE

    init {
        loadWatches()
        connectivityObserver.observe()
            .onEach { isConnected -> _uiState.update { it.copy(isOffline = !isConnected) } }
            .launchIn(viewModelScope)
    }

    fun loadWatches() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getWatchesUseCase()
                .onSuccess { watches ->
                    allWatches = watches
                    applyFilterAndResetPagination()
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "Couldn't load the watch catalog.",
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilterAndResetPagination()
    }

    fun onLoadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || !state.hasMore) return

        _uiState.update { it.copy(isLoadingMore = true) }
        visibleCount = (visibleCount + PAGE_SIZE).coerceAtMost(filteredWatches.size)
        _uiState.update {
            it.copy(
                visibleWatches = filteredWatches.take(visibleCount),
                hasMore = visibleCount < filteredWatches.size,
                isLoadingMore = false,
            )
        }
    }

    fun onFilterSheetOpen() {
        _uiState.update {
            it.copy(
                isFilterSheetVisible = true,
                pendingMinPrice = it.minPrice,
                pendingMaxPrice = it.maxPrice,
                pendingSortOrder = it.sortOrder,
            )
        }
    }

    fun onFilterSheetDismiss() {
        _uiState.update { it.copy(isFilterSheetVisible = false) }
    }

    fun onPendingMinPriceChange(value: String) {
        _uiState.update { it.copy(pendingMinPrice = value.filter(Char::isDigit)) }
    }

    fun onPendingMaxPriceChange(value: String) {
        _uiState.update { it.copy(pendingMaxPrice = value.filter(Char::isDigit)) }
    }

    fun onPendingSortOrderChange(sortOrder: SortOrder) {
        _uiState.update { it.copy(pendingSortOrder = sortOrder) }
    }

    fun onClearFilters() {
        _uiState.update {
            it.copy(pendingMinPrice = "", pendingMaxPrice = "", pendingSortOrder = SortOrder.DEFAULT)
        }
    }

    fun onApplyFilters() {
        _uiState.update {
            it.copy(
                minPrice = it.pendingMinPrice,
                maxPrice = it.pendingMaxPrice,
                sortOrder = it.pendingSortOrder,
                isFilterSheetVisible = false,
            )
        }
        applyFilterAndResetPagination()
    }

    private fun applyFilterAndResetPagination() {
        val state = _uiState.value
        val filter = WatchFilter(
            query = state.searchQuery,
            minPrice = state.minPrice.toLongOrNull(),
            maxPrice = state.maxPrice.toLongOrNull(),
            sortOrder = state.sortOrder,
        )
        filteredWatches = filterWatchesUseCase(allWatches, filter)
        visibleCount = PAGE_SIZE.coerceAtMost(filteredWatches.size)

        _uiState.update {
            it.copy(
                visibleWatches = filteredWatches.take(visibleCount),
                matchCount = filteredWatches.size,
                hasMore = visibleCount < filteredWatches.size,
            )
        }
    }
}
