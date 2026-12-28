package com.kulczycki.piotr.lifemanager

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.kulczycki.piotr.lifemanager.ui.auth.AuthScreen
import io.github.aakira.napier.Napier

@Composable
fun App() {
    Napier.i { "App started" }

    MaterialTheme {
        AuthScreen()
    }
}
