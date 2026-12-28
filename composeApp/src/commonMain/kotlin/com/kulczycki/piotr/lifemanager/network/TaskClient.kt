package com.kulczycki.piotr.lifemanager.network

import com.kulczycki.piotr.lifemanager.api.TaskInput
import com.kulczycki.piotr.lifemanager.api.TaskListResponse
import com.kulczycki.piotr.lifemanager.api.TaskResponse
import com.kulczycki.piotr.lifemanager.domainModels.Task
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.*
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class TaskClient(
    private val baseUrl: String,
    private val httpClient: HttpClient,
    private val tokenProvider: () -> String?,
) {
    suspend fun list(spaceId: Int, query: String? = null): List<Task> =
        httpClient.get("$baseUrl/api/v1/spaces/$spaceId/tasks") {
            authorize(tokenProvider)
            query?.let { parameter("q", it) }
        }.body<TaskListResponse>().tasks

    suspend fun create(spaceId: Int, input: TaskInput): Task =
        httpClient.post("$baseUrl/api/v1/spaces/$spaceId/tasks") {
            authorize(tokenProvider)
            contentType(ContentType.Application.Json)
            setBody(input)
        }.body<TaskResponse>().task

    suspend fun update(spaceId: Int, id: Int, input: TaskInput): Task =
        httpClient.put("$baseUrl/api/v1/spaces/$spaceId/tasks/$id") {
            authorize(tokenProvider)
            contentType(ContentType.Application.Json)
            setBody(input)
        }.body<TaskResponse>().task

    suspend fun complete(spaceId: Int, id: Int): Task =
        httpClient.post("$baseUrl/api/v1/spaces/$spaceId/tasks/$id/complete") {
            authorize(tokenProvider)
        }.body<TaskResponse>().task

    suspend fun delete(spaceId: Int, id: Int) {
        httpClient.delete("$baseUrl/api/v1/spaces/$spaceId/tasks/$id") {
            authorize(tokenProvider)
        }
    }
}

fun createTaskHttpClient() = HttpClient {
    install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
}
