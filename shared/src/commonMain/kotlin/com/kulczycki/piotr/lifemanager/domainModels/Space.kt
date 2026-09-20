package com.kulczycki.piotr.lifemanager.domainModels

data class Space(
    val id: Int,
    val name: String,
    // User handling
    //val users: List<User>
    val tasks: List<Task>
)