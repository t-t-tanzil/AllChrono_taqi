package com.allchrono.domain.model

data class Watch(
    val id: String,
    val make: String,
    val model: String,
    val price: Long,
    val currency: String,
    val imageUrl: String,
)
