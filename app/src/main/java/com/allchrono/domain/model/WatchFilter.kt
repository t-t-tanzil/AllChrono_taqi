package com.allchrono.domain.model

data class WatchFilter(
    val query: String = "",
    val minPrice: Long? = null,
    val maxPrice: Long? = null,
    val sortOrder: SortOrder = SortOrder.DEFAULT,
)
