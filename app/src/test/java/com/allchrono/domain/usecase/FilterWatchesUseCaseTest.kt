package com.allchrono.domain.usecase

import com.allchrono.domain.model.SortOrder
import com.allchrono.domain.model.Watch
import com.allchrono.domain.model.WatchFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FilterWatchesUseCaseTest {

    private lateinit var useCase: FilterWatchesUseCase
    private lateinit var watches: List<Watch>

    @Before
    fun setUp() {
        useCase = FilterWatchesUseCase()
        watches = listOf(
            watch(id = "w-1", make = "Rolex", model = "Submariner Date", price = 14500),
            watch(id = "w-2", make = "Omega", model = "Speedmaster Professional", price = 7200),
            watch(id = "w-3", make = "Rolex", model = "Datejust 36", price = 10780),
            watch(id = "w-4", make = "Casio", model = "G-Shock GA-2100", price = 580),
            watch(id = "w-5", make = "Patek Philippe", model = "Nautilus 5711", price = 144980),
        )
    }

    @Test
    fun `search matches model name case-insensitively`() {
        val result = useCase(watches, WatchFilter(query = "submariner"))

        assertEquals(1, result.size)
        assertEquals("w-1", result.first().id)
    }

    @Test
    fun `search matches make and make-plus-model combos`() {
        val byMake = useCase(watches, WatchFilter(query = "Rolex"))
        assertEquals(2, byMake.size)

        val byCombo = useCase(watches, WatchFilter(query = "Rolex Submariner"))
        assertEquals(1, byCombo.size)
        assertEquals("w-1", byCombo.first().id)
    }

    @Test
    fun `price range only returns watches within bounds`() {
        val result = useCase(watches, WatchFilter(minPrice = 5000, maxPrice = 10000))

        assertEquals(1, result.size)
        assertEquals("w-2", result.first().id)
    }

    @Test
    fun `blank min or max price is treated as no bound`() {
        val result = useCase(watches, WatchFilter(minPrice = null, maxPrice = null))

        assertEquals(watches.size, result.size)
    }

    @Test
    fun `sort low to high is ascending by price`() {
        val result = useCase(watches, WatchFilter(sortOrder = SortOrder.PRICE_LOW_TO_HIGH))

        val prices = result.map { it.price }
        assertEquals(prices.sorted(), prices)
    }

    @Test
    fun `sort high to low is descending by price`() {
        val result = useCase(watches, WatchFilter(sortOrder = SortOrder.PRICE_HIGH_TO_LOW))

        val prices = result.map { it.price }
        assertEquals(prices.sortedDescending(), prices)
    }

    @Test
    fun `search, price range and sort compose together`() {
        val result = useCase(
            watches,
            WatchFilter(query = "o", minPrice = 1000, maxPrice = 20000, sortOrder = SortOrder.PRICE_LOW_TO_HIGH),
        )

        assertTrue(result.isNotEmpty())
        assertEquals(result.map { it.price }.sorted(), result.map { it.price })
        assertTrue(result.all { it.price in 1000..20000 })
    }

    private fun watch(id: String, make: String, model: String, price: Long) = Watch(
        id = id,
        make = make,
        model = model,
        price = price,
        currency = "USD",
        imageUrl = "https://example.com/$id.jpg",
    )
}
