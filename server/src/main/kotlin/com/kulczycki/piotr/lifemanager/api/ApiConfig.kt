package com.kulczycki.piotr.lifemanager.api

import com.kulczycki.piotr.lifemanager.SERVER_PORT
import com.kulczycki.piotr.lifemanager.api.modules.apiModule
import com.kulczycki.piotr.lifemanager.serverModule
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import org.koin.core.context.startKoin

object ApiConfig {
    fun setUp() {
        startKoin { modules(serverModule) }
        embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0") {
            apiModule()
        }.start(wait = true)
    }
}