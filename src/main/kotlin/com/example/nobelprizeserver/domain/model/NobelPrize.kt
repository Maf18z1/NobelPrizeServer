package com.example.nobelprizeserver.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class NobelPrize(
    val id: Int = 0,
    val awardYear: String,
    val category: String,
    val laureates: List<Laureate> = emptyList(),
    val detailLink: String? = null
)

@Serializable
data class Laureate(
    val id: String,
    val fullName: String,
    val motivation: String? = null,
    val birthCountry: String? = null
)