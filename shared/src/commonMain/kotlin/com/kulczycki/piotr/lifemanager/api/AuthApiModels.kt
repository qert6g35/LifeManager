package com.kulczycki.piotr.lifemanager.api

import kotlinx.serialization.Serializable

@Serializable
data class LoginInput(
    val name: String,
    val pin: String,
)

@Serializable
data class RegisterInput(
    val name: String,
    val pin: String,
)

@Serializable
data class AuthResponse(
    val name: String,
    val token: String,
)
