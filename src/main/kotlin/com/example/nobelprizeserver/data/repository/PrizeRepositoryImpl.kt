package com.example.nobelprizeserver.data.repository

import com.example.nobelprizeserver.data.database.DatabaseFactory
import com.example.nobelprizeserver.domain.model.Laureate
import com.example.nobelprizeserver.domain.model.NobelPrize
import com.example.nobelprizeserver.domain.repository.PrizeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PrizeRepositoryImpl : PrizeRepository {
    override suspend fun getAllPrizes(): List<NobelPrize> = withContext(Dispatchers.IO) {
        DatabaseFactory.withRetry {
            DatabaseFactory.getConnection().use { conn ->
                val prizes = mutableListOf<NobelPrize>()
                conn.prepareStatement("SELECT id, award_year, category, detail_link FROM prizes").use { stmt ->
                    stmt.executeQuery().use { rs ->
                        while (rs.next()) {
                            val prizeId = rs.getInt("id")
                            val laureates = getLaureatesByPrizeId(conn, prizeId)
                            prizes.add(
                                NobelPrize(
                                    id = prizeId,
                                    awardYear = rs.getString("award_year"),
                                    category = rs.getString("category"),
                                    laureates = laureates,
                                    detailLink = rs.getString("detail_link")
                                )
                            )
                        }
                    }
                }
                prizes
            }
        }
    }

    override suspend fun getPrize(year: String, category: String): NobelPrize? = withContext(Dispatchers.IO) {
        DatabaseFactory.withRetry {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement("SELECT id, award_year, category, detail_link FROM prizes WHERE award_year = ? AND category = ?").use { stmt ->
                    stmt.setString(1, year)
                    stmt.setString(2, category)
                    stmt.executeQuery().use { rs ->
                        if (rs.next()) {
                            val prizeId = rs.getInt("id")
                            val laureates = getLaureatesByPrizeId(conn, prizeId)
                            NobelPrize(
                                id = prizeId,
                                awardYear = rs.getString("award_year"),
                                category = rs.getString("category"),
                                laureates = laureates,
                                detailLink = rs.getString("detail_link")
                            )
                        } else null
                    }
                }
            }
        }
    }

    override suspend fun getFavoritePrizes(userId: Int): List<NobelPrize> = withContext(Dispatchers.IO) {
        DatabaseFactory.withRetry {
            DatabaseFactory.getConnection().use { conn ->
                val prizes = mutableListOf<NobelPrize>()
                conn.prepareStatement(
                    """
                    SELECT p.id, p.award_year, p.category, p.detail_link 
                    FROM prizes p 
                    INNER JOIN user_prizes up ON p.id = up.prize_id 
                    WHERE up.user_id = ?
                    """.trimIndent()
                ).use { stmt ->
                    stmt.setInt(1, userId)
                    stmt.executeQuery().use { rs ->
                        while (rs.next()) {
                            val prizeId = rs.getInt("id")
                            val laureates = getLaureatesByPrizeId(conn, prizeId)
                            prizes.add(
                                NobelPrize(
                                    id = prizeId,
                                    awardYear = rs.getString("award_year"),
                                    category = rs.getString("category"),
                                    laureates = laureates,
                                    detailLink = rs.getString("detail_link")
                                )
                            )
                        }
                    }
                }
                prizes
            }
        }
    }

    override suspend fun addFavoritePrize(userId: Int, prizeId: Int) = withContext(Dispatchers.IO) {
        DatabaseFactory.withRetry {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement("INSERT INTO user_prizes (user_id, prize_id, added_at) VALUES (?, ?, ?)").use { stmt ->
                    stmt.setInt(1, userId)
                    stmt.setInt(2, prizeId)
                    stmt.setLong(3, System.currentTimeMillis())
                    stmt.executeUpdate()
                }
            }
            Unit
        }
    }

    override suspend fun removeFavoritePrize(userId: Int, prizeId: Int) = withContext(Dispatchers.IO) {
        DatabaseFactory.withRetry {
            DatabaseFactory.getConnection().use { conn ->
                conn.prepareStatement("DELETE FROM user_prizes WHERE user_id = ? AND prize_id = ?").use { stmt ->
                    stmt.setInt(1, userId)
                    stmt.setInt(2, prizeId)
                    stmt.executeUpdate()
                }
            }
            Unit
        }
    }

    // в файле PrizeRepositoryImpl.kt
    private fun getLaureatesByPrizeId(conn: java.sql.Connection, prizeId: Int): List<Laureate> {
        val laureates = mutableListOf<Laureate>()
        conn.prepareStatement(
            "SELECT id, full_name, motivation, birth_country FROM laureates WHERE prize_id = ?"
        ).use { stmt ->
            stmt.setInt(1, prizeId)
            stmt.executeQuery().use { rs ->
                while (rs.next()) {
                    laureates.add(
                        Laureate(
                            id = rs.getInt("id").toString(),
                            fullName = rs.getString("full_name"),
                            motivation = rs.getString("motivation"),
                            birthCountry = rs.getString("birth_country") ?: "Unknown"
                        )
                    )
                }
            }
        }
        return laureates
    }
}