package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.ErrorResponse
import com.kulczycki.piotr.lifemanager.api.TaskListResponse
import com.kulczycki.piotr.lifemanager.api.TaskResponse
import com.kulczycki.piotr.lifemanager.api.withUserId
import com.kulczycki.piotr.lifemanager.database.TaskRepository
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

fun Application.taskRouting(repository: TaskRepository) {
    routing {
        authenticate("auth-jwt") {
            route("/api/v1/spaces/{spaceId}/tasks") {
                get {
                    val spaceId = call.parameters["spaceId"]?.toIntOrNull()
                        ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid space ID"))
                    call.withUserId { userId ->
                        call.respond(TaskListResponse(repository.list(userId, spaceId, call.request.queryParameters["q"])))
                    }
                }
                post {
                    val spaceId = call.parameters["spaceId"]?.toIntOrNull()
                        ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid space ID"))
                    call.withUserId { userId ->
                        call.respond(HttpStatusCode.Created, TaskResponse(repository.create(userId, spaceId, call.receive())))
                    }
                }
                put("/{id}") {
                    val spaceId = call.parameters["spaceId"]?.toIntOrNull()
                        ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid space ID"))
                    call.withUserId { userId ->
                        val taskId = call.parameters["id"]?.toIntOrNull()
                            ?: return@withUserId call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid task ID"))
                        call.respond(TaskResponse(repository.update(userId, spaceId, taskId, call.receive())))
                    }
                }
                delete("/{id}") {
                    val spaceId = call.parameters["spaceId"]?.toIntOrNull()
                        ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid space ID"))
                    call.withUserId { userId ->
                        val taskId = call.parameters["id"]?.toIntOrNull()
                            ?: return@withUserId call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid task ID"))
                        if (repository.delete(userId, spaceId, taskId)) call.respond(HttpStatusCode.NoContent)
                        else call.respond(HttpStatusCode.NotFound, ErrorResponse("Task not found"))
                    }
                }
                post("/{id}/complete") {
                    val spaceId = call.parameters["spaceId"]?.toIntOrNull()
                        ?: return@post call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid space ID"))
                    call.withUserId { userId ->
                        val taskId = call.parameters["id"]?.toIntOrNull()
                            ?: return@withUserId call.respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid task ID"))
                        val task = repository.complete(userId, spaceId, taskId)
                        call.respond(TaskResponse(task))
                    }
                }
            }
        }
    }
}