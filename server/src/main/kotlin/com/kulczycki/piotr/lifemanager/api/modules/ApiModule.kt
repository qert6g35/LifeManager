package com.kulczycki.piotr.lifemanager.api.modules

import io.ktor.server.application.*
import io.ktor.server.response.respondText
import io.ktor.server.routing.*

fun Application.apiModule() {
    routing {
        get("/") {
            call.respondText("Life Manager API")
        }
    }
}

