package com.kulczycki.piotr.lifemanager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kulczycki.piotr.lifemanager.api.TaskInput
import com.kulczycki.piotr.lifemanager.domainModels.Task
import kotlinx.coroutines.launch

@Composable
fun App() {
    val scope = rememberCoroutineScope()
    val client = remember { TaskClient("http://localhost:$SERVER_PORT", createTaskHttpClient()) }
    var tasks by remember { mutableStateOf<List<Task>>(emptyList()) }
    var title by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun refresh() {
        scope.launch {
            runCatching { client.list() }
                .onSuccess { tasks = it; error = null }
                .onFailure { error = it.message ?: "Unable to load tasks" }
        }
    }

    LaunchedEffect(Unit) { refresh() }
    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Tasks", style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("New task") },
                )
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        scope.launch {
                            runCatching {
                                tasks = tasks.plus(client.create(
                                    TaskInput(
                                        title = title,
                                        startEpochMillis = System.currentTimeMillis(),
                                        lifetimeMillis = 86_400_000,
                                    ),
                                ))
                            }.onSuccess {
                                title = ""
                                refresh()
                            }.onFailure { error = it.message ?: "Unable to create task" }
                        }
                    },
                ) { Text("Add") }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tasks, key = { it.id }) { task ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(task.title)
                            if (task.isDone) Text("Completed")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!task.isDone) {
                                Button(onClick = {
                                    scope.launch {
                                        runCatching { client.complete(task.id) }
                                            .onSuccess { refresh() }
                                            .onFailure { error = it.message ?: "Unable to complete task" }
                                    }
                                }) { Text("Done") }
                            }
                            Button(onClick = {
                                scope.launch {
                                    runCatching { client.delete(task.id) }
                                        .onSuccess { refresh() }
                                        .onFailure { error = it.message ?: "Unable to delete task" }
                                }
                            }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
}
