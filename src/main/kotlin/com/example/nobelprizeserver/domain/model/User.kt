package com.example.nobelprizeserver.domain.model

data class User(
    val id: Int,
    val username: String,
    val passwordHash: String,
    val role: String = "user"
)