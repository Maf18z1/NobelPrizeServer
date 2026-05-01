package com.example.nobelprizeserver.di

import com.example.nobelprizeserver.data.repository.PrizeRepositoryImpl
import com.example.nobelprizeserver.data.repository.UserRepositoryImpl
import com.example.nobelprizeserver.domain.repository.PrizeRepository
import com.example.nobelprizeserver.domain.repository.UserRepository
import com.example.nobelprizeserver.security.JwtConfig

class AppModule {
    val jwtConfig = JwtConfig(
        secret = "my-super-secret-key-at-least-32-characters",
        issuer = "nobel-prize-server",
        audience = "nobel-prize-client",
        realm = "Nobel Prize API"
    )
    val prizeRepository: PrizeRepository = PrizeRepositoryImpl()
    val userRepository: UserRepository = UserRepositoryImpl()
}