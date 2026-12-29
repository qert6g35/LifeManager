package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.ErrorResponse
import com.kulczycki.piotr.lifemanager.api.TaskListResponse
import com.kulczycki.piotr.lifemanager.api.TaskResponse
import com.kulczycki.piotr.lifemanager.api.withUserId
import com.kulczycki.piotr.lifemanager.database.TaskRepository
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

fun Application.taskRouting(repository: TaskRepository) {
    routing {
        authenticate("auth-jwt") {
            route("/api/v1/spaces/{spaceId}/tasks") {
                get {
                    call.withSpaceId { userId, spaceId ->
                        call.respond(TaskListResponse(repository.list(userId, spaceId, call.request.queryParameters["q"])))
                    }
                }
                post {
                    call.withSpaceId { userId, spaceId ->
                        call.respond(HttpStatusCode.Created, TaskResponse(repository.create(userId, spaceId, call.receive())))
                    }
                }
                put("/{id}") {
                    call.withSpaceAndTaskIds { userId, spaceId, taskId ->
                        call.respond(TaskResponse(repository.update(userId, spaceId, taskId, call.receive())))
                    }
                }
                delete("/{id}") {
                    call.withSpaceAndTaskIds { userId, spaceId, taskId ->
                        repository.delete(userId, spaceId, taskId)
                        call.respond(HttpStatusCode.NoContent)
                    }
                }
                post("/{id}/complete") {
                    call.withSpaceAndTaskIds { userId, spaceId, taskId ->
                        call.respond(TaskResponse(repository.complete(userId, spaceId, taskId)))
                    }
                }
            }
        }
    }
}

private suspend fun ApplicationCall.withSpaceId(block: suspend (userId: Int, spaceId: Int) -> Unit) {
    val spaceId = parameters["spaceId"]?.toIntOrNull()
        ?: return respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid space ID"))
    withUserId { userId -> block(userId, spaceId) }
}

private suspend fun ApplicationCall.withSpaceAndTaskIds(
    block: suspend (userId: Int, spaceId: Int, taskId: Int) -> Unit,
) {
    val spaceId = parameters["spaceId"]?.toIntOrNull()
        ?: return respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid space ID"))
    val taskId = parameters["id"]?.toIntOrNull()
        ?: return respond(HttpStatusCode.BadRequest, ErrorResponse("Invalid task ID"))
    withUserId { userId -> block(userId, spaceId, taskId) }
}
