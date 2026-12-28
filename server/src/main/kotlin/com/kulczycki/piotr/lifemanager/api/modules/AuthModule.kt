package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.ErrorResponse
import com.kulczycki.piotr.lifemanager.api.LoginInput
import com.kulczycki.piotr.lifemanager.database.UserRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class UserInput(val name: String, val pin: String)

fun Application.authRouting(repository: UserRepository) {
    routing {
        route("/api/v1/auth/") {
            post("register") {
                val input = call.receive<UserInput>()
                runCatching { repository.create(input.name, input.pin) }
                    .onFailure {
                        call.respond(HttpStatusCode.Conflict, ErrorResponse(it.message ?: "Failed creating user"))
                        return@post
                    }
                val newUser = repository.authenticate(input.name, input.pin)
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid credentials"))
                val authResponse = newUser.authResponse
                call.respond(HttpStatusCode.Accepted, authResponse)
            }
            post("login") {
                val input = call.receive<LoginInput>()
                val user = repository.authenticate(input.name, input.pin)
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid credentials"))
                call.respond(HttpStatusCode.Accepted, user.authResponse)
            }
        }
    }
}