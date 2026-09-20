package com.kulczycki.piotr.lifemanager.database

import com.kulczycki.piotr.lifemanager.api.DEFAULT_SPACE_ID
import com.kulczycki.piotr.lifemanager.api.TaskInput
import com.kulczycki.piotr.lifemanager.domainModels.Task
import com.kulczycki.piotr.lifemanager.domainModels.TaskRepetition
import com.kulczycki.piotr.lifemanager.database.models.TaskEntity
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update

class TaskRepository(
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    fun list(query: String?): List<Task> = transaction {
        TaskEntity
            .selectAll()
            .where { TaskEntity.spaceId eq DEFAULT_SPACE_ID }
            .let { rows -> if (query.isNullOrBlank()) rows else rows.andWhere { TaskEntity.title like "%${query.trim()}%" } }
            .orderBy(TaskEntity.isDone to SortOrder.ASC, TaskEntity.startEpochMillis to SortOrder.ASC)
            .map (::toTask)
    }

    fun create(input: TaskInput): Task = transaction {
        validate(input)
        val newElementID = TaskEntity.insertAndGetId {
            it[spaceId] = DEFAULT_SPACE_ID
            it[title] = input.title.trim()
            it[description] = input.description
            it[startEpochMillis] = input.startEpochMillis
            it[lifetimeMillis] = input.lifetimeMillis
            it[repetitionJson] = input.repetition?.let { repetition -> json.encodeToString(repetition) }
        }.value
        TaskEntity.selectAll().where { TaskEntity.id eq newElementID }.single().let(::toTask)
    }

    fun update(id: Int, input: TaskInput): Task = transaction {
        validate(input)
        val updated = TaskEntity.update({ (TaskEntity.id eq id) }) {
            it[title] = input.title.trim()
            it[description] = input.description
            it[startEpochMillis] = input.startEpochMillis
            it[lifetimeMillis] = input.lifetimeMillis
            it[repetitionJson] = input.repetition?.let { repetition -> json.encodeToString(repetition) }
            it[repetitionIndex] = 0
        }
        if (updated == 0) error("Task $id was not found")
        TaskEntity.selectAll().where { TaskEntity.id eq id }.single().let(::toTask)
    }

    fun delete(id: Int): Boolean = transaction {
        TaskEntity.deleteWhere { (TaskEntity.id eq id) } > 0
    }

    fun complete(id: Int): Task = transaction {
        val row = TaskEntity.selectAll().where { (TaskEntity.id eq id) }.singleOrNull()
            ?: error("Task $id was not found")
        val repetition = row[TaskEntity.repetitionJson]?.let { json.decodeFromString<TaskRepetition>(it) }
        if (repetition == null) {
            TaskEntity.update({ TaskEntity.id eq id }) { it[isDone] = true }
        } else {
            TODO("Not implemented yet: repeating tasks are not supported yet")
        }
        TaskEntity.selectAll().where { TaskEntity.id eq id }.single().let(::toTask)
    }

    private fun validate(input: TaskInput) {
        require(input.title.isNotBlank()) { "Title must not be blank" }
        require(input.lifetimeMillis > 0) { "Lifetime must be positive" }
    }

    private fun toTask(row: ResultRow) = Task(
        id = row[TaskEntity.id].value,
        title = row[TaskEntity.title],
        description = row[TaskEntity.description],
        startEpochMillis = row[TaskEntity.startEpochMillis],
        lifetimeMillis = row[TaskEntity.lifetimeMillis],
        isDone = row[TaskEntity.isDone],
        repetition = row[TaskEntity.repetitionJson]?.let { json.decodeFromString<TaskRepetition>(it) },
    )
}
