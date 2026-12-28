package com.kulczycki.piotr.lifemanager.network

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders

internal fun HttpRequestBuilder.authorize(tokenProvider: () -> String?) {
    val token = tokenProvider() ?: throw IllegalStateException("User is not authenticated")
    header(HttpHeaders.Authorization, "Bearer $token")
}
