package com.kulczycki.piotr.lifemanager.network

import com.kulczycki.piotr.lifemanager.api.SpaceInput
import com.kulczycki.piotr.lifemanager.api.SpaceListResponse
import com.kulczycki.piotr.lifemanager.api.SpaceResponse
import com.kulczycki.piotr.lifemanager.domainModels.Space
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class SpaceClient(
    private val baseUrl: String,
    private val httpClient: HttpClient,
    private val tokenProvider: () -> String?,
) {
    suspend fun list(): List<Space> =
        httpClient.get("$baseUrl/api/v1/spaces") {
            authorize(tokenProvider)
        }.body<SpaceListResponse>().spaces

    suspend fun create(input: SpaceInput): Space =
        httpClient.post("$baseUrl/api/v1/spaces") {
            authorize(tokenProvider)
            contentType(ContentType.Application.Json)
            setBody(input)
        }.body<SpaceResponse>().space

    suspend fun delete(id: Int) {
        httpClient.delete("$baseUrl/api/v1/spaces/$id") {
            authorize(tokenProvider)
        }
    }
}
