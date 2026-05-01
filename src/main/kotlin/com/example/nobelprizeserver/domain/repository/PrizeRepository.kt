package com.example.nobelprizeserver.domain.repository

import com.example.nobelprizeserver.domain.model.NobelPrize

interface PrizeRepository {
    suspend fun getAllPrizes(): List<NobelPrize>
    suspend fun getPrize(year: String, category: String): NobelPrize?
    suspend fun getFavoritePrizes(userId: Int): List<NobelPrize>
    suspend fun addFavoritePrize(userId: Int, prizeId: Int)
    suspend fun removeFavoritePrize(userId: Int, prizeId: Int)
}