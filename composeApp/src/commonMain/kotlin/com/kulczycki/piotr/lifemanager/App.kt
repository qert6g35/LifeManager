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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kulczycki.piotr.lifemanager.api.TaskInput
import com.kulczycki.piotr.lifemanager.repos.TasksRepository
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun App() {
    val scope = rememberCoroutineScope()
    val tasksRepository = koinInject<TasksRepository>()
    val tasks by tasksRepository.tasks.collectAsState()
    var title by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching { tasksRepository.refresh() }
            .onSuccess { error = null }
            .onFailure { error = it.message ?: "Unable to load tasks" }
    }
    MaterialTheme {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ){
                Text("Tasks", style = MaterialTheme.typography.headlineMedium)
                Button(
                    onClick = {
                        scope.launch {
                            runCatching { tasksRepository.refresh() }
                                .onSuccess { error = null }
                                .onFailure { error = it.message ?: "Unable to load tasks" }
                        }
                    }
                ) {
                    Text("Refresh")
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                                tasksRepository.create(
                                    TaskInput(
                                        title = title,
                                        startEpochMillis = System.currentTimeMillis(),
                                        lifetimeMillis = 86_400_000,
                                    ),
                                )
                            }.onSuccess {
                                title = ""
                                error = null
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
                                        runCatching { tasksRepository.complete(task.id) }
                                                .onSuccess { error = null }
                                            .onFailure { error = it.message ?: "Unable to complete task" }
                                    }
                                }) { Text("Done") }
                            }
                            Button(onClick = {
                                scope.launch {
                                    runCatching { tasksRepository.delete(task.id) }
                                        .onSuccess { error = null }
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
