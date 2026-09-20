package com.kulczycki.piotr.lifemanager.api

import com.kulczycki.piotr.lifemanager.domainModels.Task
import com.kulczycki.piotr.lifemanager.domainModels.TaskRepetition
import kotlinx.serialization.Serializable

const val DEFAULT_SPACE_ID = 420

@Serializable
data class TaskInput(
    val title: String,
    val description: String = "",
    val startEpochMillis: Long,
    val lifetimeMillis: Long,
    val repetition: TaskRepetition? = null,
)

@Serializable
data class TaskResponse(val task: Task)

@Serializable
data class TaskListResponse(val tasks: List<Task>)

@Serializable
data class ErrorResponse(val message: String)
