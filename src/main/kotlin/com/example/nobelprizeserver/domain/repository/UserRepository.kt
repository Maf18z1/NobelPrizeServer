package com.example.nobelprizeserver.domain.repository

import com.example.nobelprizeserver.domain.model.User

interface UserRepository {
    suspend fun findByUsername(username: String): User?
    suspend fun createUser(username: String, passwordHash: String): User
}