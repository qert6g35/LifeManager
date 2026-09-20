package com.kulczycki.piotr.lifemanager

import com.kulczycki.piotr.lifemanager.api.ApiConfig
import com.kulczycki.piotr.lifemanager.api.modules.apiModule
import com.kulczycki.piotr.lifemanager.database.DatabaseConfig
import io.ktor.server.application.Application

fun main() {
    DatabaseConfig.setUp()
    ApiConfig.setUp()
}

fun Application.module() {
    apiModule()
}
