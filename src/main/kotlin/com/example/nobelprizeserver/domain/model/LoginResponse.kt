package com.example.nobelprizeserver.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(val token: String)