package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.DEFAULT_SPACE_ID
import com.kulczycki.piotr.lifemanager.api.userId
import com.kulczycki.piotr.lifemanager.api.ErrorResponse
import com.kulczycki.piotr.lifemanager.api.SpaceListResponse
import com.kulczycki.piotr.lifemanager.api.SpaceResponse
import com.kulczycki.piotr.lifemanager.database.SpaceRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlin.text.toInt

fun Application.spaceModule(repository: SpaceRepository = SpaceRepository()) {
    routing {
        authenticate("auth-jwt") {
            route("/api/v1/spaces") {
            get {
                if (call.parameters["spaceId"] != "$DEFAULT_SPACE_ID") {
                    call.respond(HttpStatusCode.NotFound, ErrorResponse("Space not found"))
                    return@get
                }
                call.respond(SpaceListResponse(repository.list(call.userId())))
            }
            post {
                call.respond(HttpStatusCode.Created, SpaceResponse(repository.create(call.userId(), call.receive())))
            }
            put("/{id}") {
                call.respond(SpaceResponse(repository.update(call.userId(), call.parameters["id"]!!.toInt(), call.receive())))
            }
            delete("/{id}") {
                if (repository.delete(call.userId(), call.parameters["id"]!!.toInt())) call.respond(HttpStatusCode.NoContent)
                else call.respond(HttpStatusCode.NotFound, ErrorResponse("Task not found"))
                }
            }
        }
    }
}
