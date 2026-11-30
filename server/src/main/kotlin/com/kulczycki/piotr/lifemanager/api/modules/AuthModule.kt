package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.AuthConfig
import com.kulczycki.piotr.lifemanager.api.ErrorResponse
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

@Serializable
data class LoginInput(val pin: String)

@Serializable
data class UserCreatedResponse(val userId: Int)

@Serializable
data class LoginResponse(val token: String)

fun Application.authModule(repository: UserRepository = UserRepository()) {
    routing {
        route("/api/v1") {
            post("/users") {
                val input = call.receive<UserInput>()
                call.respond(HttpStatusCode.Created, UserCreatedResponse(repository.create(input.name, input.pin)))
            }
            post("/auth/login") {
                val input = call.receive<LoginInput>()
                val userId = repository.authenticate(input.pin)
                    ?: return@post call.respond(HttpStatusCode.Unauthorized, ErrorResponse("Invalid credentials"))
                call.respond(LoginResponse(AuthConfig.token(userId)))
            }
        }
    }
}
