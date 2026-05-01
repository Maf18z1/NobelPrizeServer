package com.example.nobelprizeserver

import com.example.nobelprizeserver.data.database.DatabaseFactory
import com.example.nobelprizeserver.di.AppModule
import com.example.nobelprizeserver.plugins.*
import com.example.nobelprizeserver.routing.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*

fun main() {
    val dbUrl = System.getenv("DB_URL")
        ?: "jdbc:postgresql://ep-fragrant-king-ab2wf39a.eu-west-2.aws.neon.tech/neondb?sslmode=require&user=neondb_owner&password=npg_7TRDwUBdWMN4"

    println("[Neon] Инициализация пула соединений...")
    DatabaseFactory.init(dbUrl)
    println("[Neon] Пул соединений готов")

    embeddedServer(Netty, port = 8080) {
        val appModule = AppModule()
        configureContentNegotiation()
        configureCallLogging()
        configureAuthentication(appModule.jwtConfig)
        configureStatusPages()
        routing {
            authRoutes(appModule)
            prizeRoutes(appModule)
        }
    }.start(wait = true)
}