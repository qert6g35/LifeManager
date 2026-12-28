package com.kulczycki.piotr.lifemanager.network

import com.kulczycki.piotr.lifemanager.api.ErrorResponse
import com.kulczycki.piotr.lifemanager.api.LoginInput
import com.kulczycki.piotr.lifemanager.api.RegisterInput
import com.kulczycki.piotr.lifemanager.network.models.LoginResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthClient(
    private val baseUrl: String,
    private val httpClient: HttpClient,
) {
    suspend fun register(name: String, pin: String): LoginResponseDto {
        val response = httpClient.post("$baseUrl/api/v1/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(RegisterInput(name, pin))
        }
        ensureSuccess(response)
        return response.body()
    }

    suspend fun login(name: String, pin: String): LoginResponseDto {
        val response = httpClient.post("$baseUrl/api/v1/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginInput(name, pin))
        }
        ensureSuccess(response)
        return response.body()
    }

    private suspend fun ensureSuccess(response: HttpResponse) {
        if (response.status.value !in 200..299) {
            val message = runCatching { response.body<ErrorResponse>().message }
                .getOrDefault(response.status.description)
            throw IllegalArgumentException(message)
        }
    }
}


