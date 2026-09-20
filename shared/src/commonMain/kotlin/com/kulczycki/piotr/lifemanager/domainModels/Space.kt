package com.kulczycki.piotr.lifemanager.domainModels

import kotlinx.serialization.Serializable

@Serializable
data class Space(
    val id: Int,
    val name: String,
    // User handling
    //val users: List<User>
    val tasks: List<Task>
)