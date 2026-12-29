package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.withUserId
import com.kulczycki.piotr.lifemanager.api.ErrorResponse
import com.kulczycki.piotr.lifemanager.api.SpaceListResponse
import com.kulczycki.piotr.lifemanager.api.SpaceResponse
import com.kulczycki.piotr.lifemanager.database.SpaceRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.spaceRouting(repository: SpaceRepository) {
    routing {
        authenticate("auth-jwt") {
            route("/api/v1/spaces") {
                get {
                    call.withUserId { userId ->
                        call.respond(SpaceListResponse(repository.list(userId)))
                    }
                }
                post {
                    call.withUserId { userId ->
                        call.respond(
                            HttpStatusCode.Created,
                            SpaceResponse(repository.create(userId, call.receive()))
                        )
                    }
                }
                put("/{id}") {
                    call.withSpaceId { userId, spaceId ->
                        call.respond(SpaceResponse(repository.update(userId, spaceId, call.receive())))
                    }
                }
                delete("/{id}") {
                    call.withSpaceId { userId, spaceId ->
                        repository.delete(userId, spaceId)
                        call.respond(HttpStatusCode.NoContent)
                    }
                }
            }
        }
    }
}

private suspend fun ApplicationCall.withSpaceId(block: suspend (userId: Int, spaceId: Int) -> Unit) {
    val spaceId = parameters["id"]?.toIntOrNull()
        ?: return respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid space ID"))
    withUserId { userId -> block(userId, spaceId) }
}
