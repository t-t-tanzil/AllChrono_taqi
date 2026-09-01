package com.allchrono.presentation.watches

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.allchrono.domain.model.Watch
import com.allchrono.presentation.watches.components.EmptyState
import com.allchrono.presentation.watches.components.WatchSearchBar
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

private const val LOAD_MORE_THRESHOLD = 4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchListRoute(
    onWatchClick: (Watch, Boolean) -> Unit,
    viewModel: WatchListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "ALLCHRONO",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                },
                actions = {
                    IconButton(onClick = viewModel::onFilterSheetOpen) {
                        BadgedBox(badge = { if (uiState.isFilterActive) Badge() }) {
                            Icon(imageVector = Icons.Outlined.Tune, contentDescription = "Filter")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            WatchSearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (uiState.isOffline) {
                OfflineBanner()
            }

            when {
                uiState.isLoading -> LoadingContent()
                uiState.error != null -> EmptyState(
                    title = "Something went wrong",
                    message = uiState.error.orEmpty(),
                    modifier = Modifier.weight(1f),
                )
                uiState.matchCount == 0 -> EmptyState(
                    title = "No watches found",
                    message = "Try adjusting your search or filters.",
                    modifier = Modifier.weight(1f),
                )
                else -> WatchGrid(
                    uiState = uiState,
                    onLoadMore = viewModel::onLoadMore,
                    onWatchClick = onWatchClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (uiState.isFilterSheetVisible) {
        FilterBottomSheet(
            minPrice = uiState.pendingMinPrice,
            maxPrice = uiState.pendingMaxPrice,
            sortOrder = uiState.pendingSortOrder,
            onMinPriceChange = viewModel::onPendingMinPriceChange,
            onMaxPriceChange = viewModel::onPendingMaxPriceChange,
            onSortOrderChange = viewModel::onPendingSortOrderChange,
            onClear = viewModel::onClearFilters,
            onApply = viewModel::onApplyFilters,
            onDismiss = viewModel::onFilterSheetDismiss,
        )
    }
}

@Composable
private fun WatchGrid(
    uiState: WatchListUiState,
    onLoadMore: () -> Unit,
    onWatchClick: (Watch, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()

    LaunchedEffect(gridState, uiState.hasMore) {
        snapshotFlow { gridState.layoutInfo }
            .filter { it.totalItemsCount > 0 }
            .distinctUntilChanged()
            .collect { layoutInfo ->
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@collect
                if (lastVisibleIndex >= layoutInfo.totalItemsCount - LOAD_MORE_THRESHOLD) {
                    onLoadMore()
                }
            }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = uiState.visibleWatches, key = { it.id }) { watch ->
            WatchCard(
                watch = watch,
                isOffline = uiState.isOffline,
                onClick = { onWatchClick(watch, uiState.isOffline) },
            )
        }

        if (uiState.hasMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(8.dp),
                        strokeWidth = 2.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun OfflineBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.WifiOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 6.dp),
        )
        Text(
            text = "You're offline — showing cached listings without images.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
