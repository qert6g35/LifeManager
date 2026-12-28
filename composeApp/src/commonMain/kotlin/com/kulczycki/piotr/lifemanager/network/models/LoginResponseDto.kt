package com.kulczycki.piotr.lifemanager.network.models

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponseDto(
    val name: String,
    val token: String,
)

