package com.kulczycki.piotr.lifemanager.api

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.AuthenticationConfig
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.principal
import io.ktor.server.response.respond

object AuthConfig {
    private const val issuer = "life-manager"
    private const val audience = "life-manager-client"
    private val secret = System.getenv("LIFE_MANAGER_JWT_SECRET") ?: "change-this-private-project-secret"

    fun configure(config: AuthenticationConfig) {
        config.jwt("auth-jwt") {
            verifier(JWT.require(Algorithm.HMAC256(secret)).withIssuer(issuer).withAudience(audience).build())
            validate { credential ->
                credential.payload.getClaim("userId").asInt()?.let { JWTPrincipal(credential.payload) }
            }
        }
    }

    fun token(userId: Int): String =
        JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", userId)
            .sign(Algorithm.HMAC256(secret))
}

fun ApplicationCall.userId(): Int? =
    principal<JWTPrincipal>()?.payload?.getClaim("userId")?.asInt()

suspend fun ApplicationCall.withUserId(block: suspend (Int) -> Unit) {
    val userId = userId()
    if (userId != null) {
        block(userId)
    } else {
        respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid token"))
    }
}