package com.kulczycki.piotr.lifemanager.api.modules

import com.kulczycki.piotr.lifemanager.api.AuthConfig
import com.kulczycki.piotr.lifemanager.api.ApiException
import com.kulczycki.piotr.lifemanager.api.ErrorResponse
import com.kulczycki.piotr.lifemanager.database.SpaceRepository
import com.kulczycki.piotr.lifemanager.database.TaskRepository
import com.kulczycki.piotr.lifemanager.database.UserRepository
import io.ktor.server.auth.Authentication
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.koin.core.context.GlobalContext

fun Application.apiModule() {
    val koin = GlobalContext.get()

    // module installations
    install(ContentNegotiation) { json(Json { encodeDefaults = true }) }
    install(Authentication) { AuthConfig.configure(this) }
    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respond(cause.status, ErrorResponse(cause.message))
        }
    }

    // default route
    routing {
        get("/") {
            call.respondText("Life Manager API")
        }
    }


    // routes
    authRouting(koin.get<UserRepository>())
    spaceRouting(koin.get<SpaceRepository>())
    taskRouting(koin.get<TaskRepository>())
}
