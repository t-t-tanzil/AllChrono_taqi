package com.allchrono.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class WatchDto(
    val id: String? = null,
    val make: String? = null,
    val model: String? = null,
    val price: Double? = null,
    val currency: String? = null,
    val imageUrl: String? = null,
)
