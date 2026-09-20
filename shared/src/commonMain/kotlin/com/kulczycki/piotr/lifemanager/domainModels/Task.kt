package com.kulczycki.piotr.lifemanager.domainModels

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val startEpochMillis: Long,
    val lifetimeMillis: Long,
    val isDone: Boolean,
    val repetition: TaskRepetition? = null,
) {
    fun isActive(nowEpochMillis: Long): Boolean =
        !isDone &&
            startEpochMillis <= nowEpochMillis &&
            nowEpochMillis < startEpochMillis + lifetimeMillis
}