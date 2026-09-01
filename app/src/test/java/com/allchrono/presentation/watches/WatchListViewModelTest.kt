package com.allchrono.presentation.watches

import com.allchrono.core.network.ConnectivityObserver
import com.allchrono.domain.model.Watch
import com.allchrono.domain.repository.WatchRepository
import com.allchrono.domain.usecase.FilterWatchesUseCase
import com.allchrono.domain.usecase.GetWatchesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WatchListViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(watchCount: Int = 25): WatchListViewModel {
        val watches = (1..watchCount).map {
            Watch(
                id = "w-$it",
                make = "Make $it",
                model = "Model $it",
                price = it * 100L,
                currency = "USD",
                imageUrl = "https://example.com/$it.jpg",
            )
        }
        val repository = FakeWatchRepository(watches)
        return WatchListViewModel(
            getWatchesUseCase = GetWatchesUseCase(repository),
            filterWatchesUseCase = FilterWatchesUseCase(),
            connectivityObserver = FakeConnectivityObserver(),
        )
    }

    @Test
    fun `initial load shows only the first page of 10`() = runTest {
        val viewModel = buildViewModel(watchCount = 25)

        assertEquals(10, viewModel.uiState.value.visibleWatches.size)
        assertTrue(viewModel.uiState.value.hasMore)
    }

    @Test
    fun `loading more grows the visible list by one page at a time`() = runTest {
        val viewModel = buildViewModel(watchCount = 25)

        viewModel.onLoadMore()
        assertEquals(20, viewModel.uiState.value.visibleWatches.size)

        viewModel.onLoadMore()
        assertEquals(25, viewModel.uiState.value.visibleWatches.size)
        assertFalse(viewModel.uiState.value.hasMore)
    }

    @Test
    fun `load more beyond the end is a no-op`() = runTest {
        val viewModel = buildViewModel(watchCount = 5)

        assertEquals(5, viewModel.uiState.value.visibleWatches.size)
        assertFalse(viewModel.uiState.value.hasMore)

        viewModel.onLoadMore()
        assertEquals(5, viewModel.uiState.value.visibleWatches.size)
    }

    @Test
    fun `changing the search query resets pagination back to one page`() = runTest {
        val viewModel = buildViewModel(watchCount = 25)
        viewModel.onLoadMore()
        assertEquals(20, viewModel.uiState.value.visibleWatches.size)

        viewModel.onSearchQueryChange("Make 1")

        assertTrue(viewModel.uiState.value.visibleWatches.size <= 10)
    }
}

private class FakeWatchRepository(private val watches: List<Watch>) : WatchRepository {
    override suspend fun getWatches(): Result<List<Watch>> = Result.success(watches)
}

private class FakeConnectivityObserver(private val connected: Boolean = true) : ConnectivityObserver {
    override fun isCurrentlyConnected(): Boolean = connected
    override fun observe(): Flow<Boolean> = flowOf(connected)
}
