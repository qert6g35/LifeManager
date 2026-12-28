package com.kulczycki.piotr.lifemanager.repos

import com.kulczycki.piotr.lifemanager.api.TaskInput
import com.kulczycki.piotr.lifemanager.domainModels.Task
import com.kulczycki.piotr.lifemanager.network.TaskClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TasksRepository(private val client: TaskClient) {
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()
    private var activeSpaceId: Int? = null

    suspend fun refresh(spaceId: Int, query: String? = null) {
        activeSpaceId = spaceId
        val result = client.list(spaceId, query)
        if (activeSpaceId == spaceId) _tasks.value = result
    }

    suspend fun create(spaceId: Int, input: TaskInput) {
        val createdTask = client.create(spaceId, input)
        if (activeSpaceId == spaceId) _tasks.value = _tasks.value + createdTask
    }

    suspend fun update(spaceId: Int, task: Task, title: String) {
        val updatedTask = client.update(
            spaceId,
            task.id,
            TaskInput(
                title = title,
                description = task.description,
                startEpochMillis = task.startEpochMillis,
                lifetimeMillis = task.lifetimeMillis,
                repetition = task.repetition,
            ),
        )
        if (activeSpaceId == spaceId) {
            _tasks.value = _tasks.value.map { current ->
                if (current.id == task.id) updatedTask else current
            }
        }
    }

    suspend fun complete(spaceId: Int, id: Int) {
        val updatedTask = client.complete(spaceId, id)
        if (activeSpaceId == spaceId) {
            _tasks.value = _tasks.value.map { task ->
                if (task.id == id) updatedTask else task
            }
        }
    }

    suspend fun delete(spaceId: Int, id: Int) {
        client.delete(spaceId, id)
        if (activeSpaceId == spaceId) _tasks.value = _tasks.value.filterNot { it.id == id }
    }

    fun clear() {
        activeSpaceId = null
        _tasks.value = emptyList()
    }
}