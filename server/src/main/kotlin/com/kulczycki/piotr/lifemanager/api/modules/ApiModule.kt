package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.AuthConfig
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.response.respondText
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun Application.apiModule() {
    // module installations
    install(ContentNegotiation) { json(Json { encodeDefaults = true }) }
    install(Authentication) { AuthConfig.configure(this) }

    // default route
    routing {
        get("/") {
            call.respondText("Life Manager API")
        }
    }


    // routes
    authModule()
    spaceModule()
    taskModule()
}
