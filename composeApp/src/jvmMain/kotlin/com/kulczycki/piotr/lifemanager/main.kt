package com.kulczycki.piotr.lifemanager

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.koin.core.context.startKoin

fun main() {
    Napier.base(DebugAntilog())
    Napier.i("LifeManager started on Desktop")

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
