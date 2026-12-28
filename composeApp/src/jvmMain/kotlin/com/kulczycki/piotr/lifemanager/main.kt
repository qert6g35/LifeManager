package com.kulczycki.piotr.lifemanager

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.koin.core.context.startKoin

fun main() {
    startKoin { modules(appModule) }

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "LifeManager - desktop",
        ) {
            App()
        }
    }
}
