package com.kulczycki.piotr.lifemanager.api

import com.kulczycki.piotr.lifemanager.database.TaskRepository
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun Application.apiModule(repository: TaskRepository = TaskRepository()) {
    install(ContentNegotiation) { json(Json { encodeDefaults = true }) }
    routing {
        get("/") { call.respondText("LifeManager API") }
        get("/health") { call.respond(mapOf("status" to "ok", "apiVersion" to "v1")) }
        route("/api/v1/spaces/{spaceId}/tasks") {
            get {
                if (call.parameters["spaceId"] != "$DEFAULT_SPACE_ID") {
                    call.respond(HttpStatusCode.NotFound, ErrorResponse("Space not found"))
                    return@get
                }
                call.respond(TaskListResponse(repository.list(call.request.queryParameters["q"])))
            }
            post {
                call.respond(HttpStatusCode.Created, TaskResponse(repository.create(call.receive())))
            }
            put("/{id}") {
                call.respond(TaskResponse(repository.update(call.parameters["id"]!!.toInt(), call.receive())))
            }
            delete("/{id}") {
                if (repository.delete(call.parameters["id"]!!.toInt())) call.respond(HttpStatusCode.NoContent)
                else call.respond(HttpStatusCode.NotFound, ErrorResponse("Task not found"))
            }
            post("/{id}/complete") {
                call.respond(TaskResponse(repository.complete(call.parameters["id"]!!.toInt())))
            }
        }
    }
}
