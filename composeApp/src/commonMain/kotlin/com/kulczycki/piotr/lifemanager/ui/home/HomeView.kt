package com.kulczycki.piotr.lifemanager.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kulczycki.piotr.lifemanager.api.SpaceInput
import com.kulczycki.piotr.lifemanager.api.TaskInput
import com.kulczycki.piotr.lifemanager.domainModels.Task
import com.kulczycki.piotr.lifemanager.repos.SpacesRepository
import com.kulczycki.piotr.lifemanager.repos.TasksRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.time.Clock
import org.koin.compose.koinInject

@Composable
fun HomeView() {
    val spacesRepository = koinInject<SpacesRepository>()
    val tasksRepository = koinInject<TasksRepository>()
    val spaces by spacesRepository.spaces.collectAsState()
    val tasks by tasksRepository.tasks.collectAsState()
    val scope = rememberCoroutineScope()
    var selectedSpaceId by remember { mutableStateOf<Int?>(null) }
    var showAddSpaceDialog by remember { mutableStateOf(false) }
    var showDeleteSpaceDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var newSpaceName by remember { mutableStateOf("") }
    var newTaskTitle by remember { mutableStateOf("") }

    fun launchRequest(action: suspend () -> Unit) {
        scope.launch {
            errorMessage = null
            try {
                action()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                errorMessage = error.localizedMessage ?: "Wystąpił błąd"
            }
        }
    }

    LaunchedEffect(spacesRepository) {
        launchRequest { spacesRepository.refresh() }
    }
    LaunchedEffect(spaces, selectedSpaceId) {
        val spaceId = selectedSpaceId
        if (spaceId == null || spaces.none { it.id == spaceId }) {
            selectedSpaceId = spaces.firstOrNull()?.id
        } else {
            tasksRepository.clear()
            launchRequest { tasksRepository.refresh(spaceId) }
        }
    }
    val selectedSpace = spaces.firstOrNull { it.id == selectedSpaceId }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            spaces.forEach { space ->
                FilterChip(
                    selected = selectedSpaceId == space.id,
                    onClick = { selectedSpaceId = space.id },
                    label = { Text(space.name) },
                )
            }
            OutlinedButton(onClick = { showAddSpaceDialog = true }) {
                Text("+ Space")
            }
            if (selectedSpaceId != null) {
                TextButton(onClick = { showDeleteSpaceDialog = true }) {
                    Text("Usuń space")
                }
            }
        }

        errorMessage?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }

        if (selectedSpace == null) {
            Text("Dodaj space, aby zacząć.")
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    label = { Text("Nowe zadanie") },
                    singleLine = true,
                )
                Button(
                    enabled = newTaskTitle.isNotBlank(),
                    onClick = {
                        val spaceId = selectedSpace.id
                        val title = newTaskTitle.trim()
                        launchRequest {
                            val now = Clock.System.now().toEpochMilliseconds()
                            tasksRepository.create(
                                spaceId,
                                TaskInput(title = title, startEpochMillis = now, lifetimeMillis = 86_400_000L),
                            )
                            newTaskTitle = ""
                        }
                    },
                ) {
                    Text("Dodaj")
                }
            }

            if (tasks.isEmpty()) {
                Text("Brak zadań w tym space.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tasks, key = { it.id }) { task ->
                        TaskRow(
                            task = task,
                            onSave = { updatedTitle ->
                                launchRequest {
                                    tasksRepository.update(selectedSpace.id, task, updatedTitle)
                                }
                            },
                            onDoneChange = { isDone ->
                                if (isDone && !task.isDone) {
                                    launchRequest { tasksRepository.complete(selectedSpace.id, task.id) }
                                }
                            },
                            onDelete = {
                                launchRequest { tasksRepository.delete(selectedSpace.id, task.id) }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showAddSpaceDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddSpaceDialog = false
                newSpaceName = ""
            },
            title = { Text("Dodaj space") },
            text = {
                OutlinedTextField(
                    value = newSpaceName,
                    onValueChange = { newSpaceName = it },
                    label = { Text("Nazwa") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newSpaceName.isNotBlank(),
                    onClick = {
                        val name = newSpaceName.trim()
                        launchRequest {
                            val createdSpace = spacesRepository.create(SpaceInput(name))
                            selectedSpaceId = createdSpace.id
                            showAddSpaceDialog = false
                            newSpaceName = ""
                        }
                    },
                ) {
                    Text("Dodaj")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddSpaceDialog = false
                        newSpaceName = ""
                    },
                ) {
                    Text("Anuluj")
                }
            },
        )
    }

    if (showDeleteSpaceDialog && selectedSpace != null) {
        AlertDialog(
            onDismissRequest = { showDeleteSpaceDialog = false },
            title = { Text("Usunąć space?") },
            text = { Text("Space „${selectedSpace.name}” i jego zadania zostaną usunięte.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val deletedSpaceId = selectedSpace.id
                        launchRequest {
                            spacesRepository.delete(deletedSpaceId)
                            selectedSpaceId =
                                spacesRepository.spaces.value.firstOrNull { it.id != deletedSpaceId }?.id
                            tasksRepository.clear()
                            showDeleteSpaceDialog = false
                        }
                    },
                ) {
                    Text("Usuń")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteSpaceDialog = false }) {
                    Text("Anuluj")
                }
            },
        )
    }
}

@Composable
private fun TaskRow(
    task: Task,
    onSave: (String) -> Unit,
    onDoneChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    var title by remember(task.id, task.title) { mutableStateOf(task.title) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = task.isDone, enabled = !task.isDone, onCheckedChange = onDoneChange)
        OutlinedTextField(
            modifier = Modifier.weight(1f),
            value = title,
            onValueChange = { title = it },
            label = { Text("Zadanie") },
            singleLine = true,
        )
        TextButton(
            enabled = title.isNotBlank() && title != task.title,
            onClick = { onSave(title.trim()) },
        ) {
            Text("Zapisz")
        }
        TextButton(onClick = onDelete) {
            Text("Usuń")
        }
    }
}
