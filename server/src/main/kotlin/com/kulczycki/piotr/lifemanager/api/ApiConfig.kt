package com.kulczycki.piotr.lifemanager.api

import com.kulczycki.piotr.lifemanager.SERVER_PORT
import com.kulczycki.piotr.lifemanager.api.modules.apiModule
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

object ApiConfig {
    fun setUp(){
        embeddedServer(Netty, port = SERVER_PORT, host = "0.0.0.0", module = Application::apiModule)
            .start(wait = true)
    }
}