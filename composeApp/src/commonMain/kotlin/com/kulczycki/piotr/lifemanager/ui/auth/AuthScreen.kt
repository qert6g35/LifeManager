package com.kulczycki.piotr.lifemanager.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.koin.compose.koinInject

@Composable
fun AuthScreen(onLoginSuccess: () -> Unit = {}) {
    val viewModel = koinInject<AuthViewModel>()
    val state by viewModel.state.collectAsState()

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Logowanie ...", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                CircularProgressIndicator()
            }
        }
        return
    }

    val isRegistration = state.destination == AuthDestination.Registration
    val submit = {
        if (isRegistration) {
            viewModel.register(onLoginSuccess)
        } else {
            viewModel.login(onLoginSuccess)
        }
    }
    val switchMode = if (isRegistration) viewModel::showLogin else viewModel::showRegistration

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (isRegistration) "Rejestracja" else "Logowanie",
                style = MaterialTheme.typography.headlineMedium,
            )
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::updateName,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nazwa użytkownika") },
                singleLine = true,
                enabled = !state.isLoading,
            )
            OutlinedTextField(
                value = state.pin,
                onValueChange = viewModel::updatePin,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("PIN") },
                singleLine = true,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            )
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = submit,
                enabled = !state.isLoading && state.name.isNotBlank() && state.pin.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    when {
                        state.isLoading -> "Proszę czekać…"
                        isRegistration -> "Zarejestruj się"
                        else -> "Zaloguj się"
                    },
                )
            }
            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = switchMode,
                enabled = !state.isLoading,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(if (isRegistration) "Masz już konto? Zaloguj się" else "Nie masz konta? Zarejestruj się")
            }
        }
    }
}
