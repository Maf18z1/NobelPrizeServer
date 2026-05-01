package com.example.nobelprizeserver.data.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.*
import java.sql.Connection

object DatabaseFactory {
    private var dataSource: HikariDataSource? = null

    fun init(dbUrl: String) {
        val config = HikariConfig().apply {
            jdbcUrl = dbUrl
            driverClassName = "org.postgresql.Driver"
            maximumPoolSize = 10
            minimumIdle = 2
            maxLifetime = 900_000
            idleTimeout = 300_000
            connectionTimeout = 30_000
            validationTimeout = 5_000
            keepaliveTime = 60_000
            connectionTestQuery = "SELECT 1"
            addDataSourceProperty("ssl", "true")
            addDataSourceProperty("sslmode", "require")
            addDataSourceProperty("loginTimeout", "30")
            addDataSourceProperty("connectTimeout", "30")
            addDataSourceProperty("tcpKeepAlive", "true")
        }
        dataSource = HikariDataSource(config)
    }

    fun getConnection(): Connection {
        return dataSource?.connection ?: throw IllegalStateException("Database not initialized")
    }

        suspend fun <T> withRetry(block: suspend () -> T): T {
        var lastException: Exception? = null
        for (attempt in 0..5) {
            try {
                return block()
            } catch (e: Exception) {
                lastException = e
                if (attempt < 5 && (e.message?.contains("Ошибка ввода/вывода") == true || e.message?.contains("Connection reset") == true)) {
                    val delay = 2000L * (1L shl attempt)
                    println("[Neon] Повтор через ${delay / 1000}с из-за: ${e.message}")
                    delay(delay)
                } else throw e
            }
        }
        throw lastException ?: RuntimeException("Не удалось выполнить операцию")
    }
}