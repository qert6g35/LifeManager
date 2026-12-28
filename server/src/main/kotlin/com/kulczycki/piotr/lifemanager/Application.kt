package com.kulczycki.piotr.lifemanager

import com.kulczycki.piotr.lifemanager.api.ApiConfig
import com.kulczycki.piotr.lifemanager.api.modules.apiModule
import com.kulczycki.piotr.lifemanager.database.DatabaseConfig
import com.kulczycki.piotr.lifemanager.serverModule
import io.ktor.server.application.Application
import org.koin.core.context.startKoin

fun main() {
    DatabaseConfig.setUp()
    ApiConfig.setUp()
}

fun Application.module() {
    startKoin { modules(serverModule) }
    apiModule()
}
