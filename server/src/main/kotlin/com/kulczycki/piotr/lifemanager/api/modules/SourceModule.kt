package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.DEFAULT_SPACE_ID
import com.kulczycki.piotr.lifemanager.api.ErrorResponse
import com.kulczycki.piotr.lifemanager.api.SpaceListResponse
import com.kulczycki.piotr.lifemanager.api.SpaceResponse
import com.kulczycki.piotr.lifemanager.database.SpaceRepository
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import kotlin.text.toInt

fun Application.spaceModule(repository: SpaceRepository = SpaceRepository()) {
    install(ContentNegotiation) { json(Json { encodeDefaults = true }) }
    routing {
        route("/api/v1/spaces/") {
            get {
                if (call.parameters["spaceId"] != "$DEFAULT_SPACE_ID") {
                    call.respond(HttpStatusCode.NotFound, ErrorResponse("Space not found"))
                    return@get
                }
                call.respond(SpaceListResponse(repository.list()))
            }
            post {
                call.respond(HttpStatusCode.Created, SpaceResponse(repository.create(call.receive())))
            }
            put("/{id}") {
                call.respond(SpaceResponse(repository.update(call.parameters["id"]!!.toInt(), call.receive())))
            }
            delete("/{id}") {
                if (repository.delete(call.parameters["id"]!!.toInt())) call.respond(HttpStatusCode.NoContent)
                else call.respond(HttpStatusCode.NotFound, ErrorResponse("Task not found"))
            }
        }
    }
}

