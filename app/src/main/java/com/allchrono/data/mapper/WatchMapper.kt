package com.allchrono.data.mapper

import com.allchrono.data.dto.WatchDto
import com.allchrono.domain.model.Watch

/**
 * Skips malformed records (missing id/make/model/image or a negative price) instead of
 * crashing the whole load — one bad entry in a ~1000-item dataset shouldn't sink the list.
 */
fun WatchDto.toDomainOrNull(): Watch? {
    val safeId = id?.takeIf { it.isNotBlank() } ?: return null
    val safeMake = make?.takeIf { it.isNotBlank() } ?: return null
    val safeModel = model?.takeIf { it.isNotBlank() } ?: return null
    val safeImageUrl = imageUrl?.takeIf { it.isNotBlank() } ?: return null
    val safePrice = price?.takeIf { it >= 0 } ?: return null

    return Watch(
        id = safeId,
        make = safeMake,
        model = safeModel,
        price = safePrice.toLong(),
        currency = currency?.takeIf { it.isNotBlank() } ?: "USD",
        imageUrl = safeImageUrl,
    )
}
