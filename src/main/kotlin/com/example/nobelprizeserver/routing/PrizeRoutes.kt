package com.example.nobelprizeserver.routing

import com.example.nobelprizeserver.di.AppModule
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.prizeRoutes(appModule: AppModule) {
    authenticate("auth-jwt") {
        get("/prizes") {
            val prizes = appModule.prizeRepository.getAllPrizes()
            call.respond(prizes)
        }
        get("/prizes/{year}/{category}") {
            val year = call.parameters["year"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val category = call.parameters["category"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val prize = appModule.prizeRepository.getPrize(year, category)
            if (prize != null) {
                call.respond(prize)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Prize not found"))
            }
        }
        get("/prizes/{year}/{category}/laureates") {
            val year = call.parameters["year"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val category = call.parameters["category"] ?: return@get call.respond(HttpStatusCode.BadRequest)
            val prize = appModule.prizeRepository.getPrize(year, category)
            if (prize != null) {
                call.respond(prize.laureates)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Prize not found"))
            }
        }

        // Избранное
        get("/users/me/prizes") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.payload?.getClaim("userId")?.asInt()
                ?: return@get call.respond(HttpStatusCode.Unauthorized)
            val prizes = appModule.prizeRepository.getFavoritePrizes(userId)
            call.respond(prizes)
        }
        post("/users/me/prizes/{prizeId}") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.payload?.getClaim("userId")?.asInt()
                ?: return@post call.respond(HttpStatusCode.Unauthorized)
            val prizeId = call.parameters["prizeId"]?.toIntOrNull()
                ?: return@post call.respond(HttpStatusCode.BadRequest)
            appModule.prizeRepository.addFavoritePrize(userId, prizeId)
            call.respond(HttpStatusCode.Created)
        }
        delete("/users/me/prizes/{prizeId}") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.payload?.getClaim("userId")?.asInt()
                ?: return@delete call.respond(HttpStatusCode.Unauthorized)
            val prizeId = call.parameters["prizeId"]?.toIntOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest)
            appModule.prizeRepository.removeFavoritePrize(userId, prizeId)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}