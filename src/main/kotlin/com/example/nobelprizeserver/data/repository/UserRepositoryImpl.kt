package com.example.nobelprizeserver.data.repository

import com.example.nobelprizeserver.data.database.DatabaseFactory
import com.example.nobelprizeserver.domain.model.User
import com.example.nobelprizeserver.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.ResultSet

class UserRepositoryImpl : UserRepository {
    override suspend fun findByUsername(username: String): User? = withContext(Dispatchers.IO) {
        DatabaseFactory.withRetry {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement("SELECT id, username, password_hash, role FROM users WHERE username = ?").use { stmt ->
                    stmt.setString(1, username)
                    stmt.executeQuery().use { rs ->
                        if (rs.next()) rs.toUser() else null
                    }
                }
            }
        }
    }

    override suspend fun createUser(username: String, passwordHash: String): User = withContext(Dispatchers.IO) {
        DatabaseFactory.withRetry {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement(
                    "INSERT INTO users (username, password_hash) VALUES (?, ?)",
                    java.sql.Statement.RETURN_GENERATED_KEYS
                ).use { stmt ->
                    stmt.setString(1, username)
                    stmt.setString(2, passwordHash)
                    stmt.executeUpdate()
                    val generatedKeys = stmt.generatedKeys
                    if (generatedKeys.next()) {
                        User(id = generatedKeys.getInt(1), username = username, passwordHash = passwordHash)
                    } else throw Exception("Failed to create user")
                }
            }
        }
    }

    private fun ResultSet.toUser(): User {
        return User(
            id = getInt("id"),
            username = getString("username"),
            passwordHash = getString("password_hash"),
            role = getString("role")
        )
    }
}