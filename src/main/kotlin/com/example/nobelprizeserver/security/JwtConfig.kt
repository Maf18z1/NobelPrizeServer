package com.example.nobelprizeserver.security

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String,
    val expirationMs: Long = 30 * 60 * 1000L
)