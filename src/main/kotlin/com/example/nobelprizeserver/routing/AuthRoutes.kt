package com.example.nobelprizeserver.routing

import at.favre.lib.crypto.bcrypt.BCrypt
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.nobelprizeserver.di.AppModule
import com.example.nobelprizeserver.domain.model.LoginRequest
import com.example.nobelprizeserver.domain.model.LoginResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.*

fun Route.authRoutes(appModule: AppModule) {
    post("/auth/login") {
        val loginRequest = call.receive<LoginRequest>()
        println("[Auth] Получен запрос: username=${loginRequest.username}, password=${loginRequest.password}")

        val inputPasswordHash = BCrypt.withDefaults().hashToString(12, loginRequest.password.toCharArray())
        println("[Auth] Хэш введённого пароля: $inputPasswordHash")

        val user = appModule.userRepository.findByUsername(loginRequest.username)
        if (user != null) {
            println("[Auth] Найден пользователь: id=${user.id}, username=${user.username}, passwordHash=${user.passwordHash}")
            val verificationResult = BCrypt.verifyer().verify(loginRequest.password.toCharArray(), user.passwordHash)
            println("[Auth] Результат проверки BCrypt: ${verificationResult.verified}")
            if (verificationResult.verified) {
                val token = JWT.create()
                    .withAudience(appModule.jwtConfig.audience)
                    .withIssuer(appModule.jwtConfig.issuer)
                    .withClaim("userId", user.id)
                    .withClaim("username", user.username)
                    .withClaim("role", user.role)
                    .withExpiresAt(Date(System.currentTimeMillis() + appModule.jwtConfig.expirationMs))
                    .sign(Algorithm.HMAC256(appModule.jwtConfig.secret))
                call.respond(HttpStatusCode.OK, LoginResponse(token))
            } else {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
            }
        } else {
            println("[Auth] Пользователь не найден")
            call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
        }
    }
}