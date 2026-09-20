package com.kulczycki.piotr.lifemanager.repos

import com.kulczycki.piotr.lifemanager.SERVER_PORT
import com.kulczycki.piotr.lifemanager.network.TaskClient
import com.kulczycki.piotr.lifemanager.api.TaskInput
import com.kulczycki.piotr.lifemanager.network.createTaskHttpClient
import com.kulczycki.piotr.lifemanager.domainModels.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TasksRepository {
    private val  client = TaskClient("http://localhost:$SERVER_PORT", createTaskHttpClient())

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    suspend fun refresh(query: String? = null) {
        _tasks.value = client.list(query)
    }

    suspend fun create(input: TaskInput) {
        _tasks.value = _tasks.value + client.create(input)
    }

    suspend fun complete(id: Int) {
        val updatedTask = client.complete(id)
        _tasks.value = _tasks.value.map { task ->
            if (task.id == id) updatedTask else task
        }
    }

    suspend fun delete(id: Int) {
        client.delete(id)
        _tasks.value = _tasks.value.filterNot { it.id == id }
    }
}