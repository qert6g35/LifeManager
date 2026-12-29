package com.kulczycki.piotr.lifemanager.database

import com.kulczycki.piotr.lifemanager.api.TaskInput
import com.kulczycki.piotr.lifemanager.api.ApiException
import com.kulczycki.piotr.lifemanager.domainModels.Task
import com.kulczycki.piotr.lifemanager.domainModels.TaskRepetition
import com.kulczycki.piotr.lifemanager.database.models.TaskEntity
import com.kulczycki.piotr.lifemanager.database.models.SpaceEntity
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update

class TaskRepository(
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    fun list(userId: Int, spaceId: Int, query: String?): List<Task> = transaction {
        requireOwnSpace(userId, spaceId)
        TaskEntity
            .selectAll()
            .where { TaskEntity.spaceId eq spaceId }
            .let { rows -> if (query.isNullOrBlank()) rows else rows.andWhere { TaskEntity.title like "%${query.trim()}%" } }
            .orderBy(TaskEntity.isDone to SortOrder.ASC, TaskEntity.startEpochMillis to SortOrder.ASC)
            .map (::toTask)
    }

    fun create(userId: Int, spaceId: Int, input: TaskInput): Task = transaction {
        requireOwnSpace(userId, spaceId)
        validate(input)
        val newElementID = TaskEntity.insertAndGetId {
            it[TaskEntity.spaceId] = spaceId
            it[title] = input.title.trim()
            it[description] = input.description
            it[startEpochMillis] = input.startEpochMillis
            it[lifetimeMillis] = input.lifetimeMillis
            it[repetitionJson] = input.repetition?.let { repetition -> json.encodeToString(repetition) }
        }.value
        TaskEntity.selectAll().where { (TaskEntity.id eq newElementID) and (TaskEntity.spaceId eq spaceId) }.single().let(::toTask)
    }

    fun update(userId: Int, spaceId: Int, id: Int, input: TaskInput): Task = transaction {
        requireOwnTask(userId, spaceId, id)
        validate(input)
        val updated = TaskEntity.update({ (TaskEntity.id eq id) and (TaskEntity.spaceId eq spaceId) }) {
            it[title] = input.title.trim()
            it[description] = input.description
            it[startEpochMillis] = input.startEpochMillis
            it[lifetimeMillis] = input.lifetimeMillis
            it[repetitionJson] = input.repetition?.let { repetition -> json.encodeToString(repetition) }
            it[repetitionIndex] = 0
        }
        if (updated == 0) throw ApiException(HttpStatusCode.BadRequest, "Task $id was not found")
        TaskEntity.selectAll().where { (TaskEntity.id eq id) and (TaskEntity.spaceId eq spaceId) }.single().let(::toTask)
    }

    fun delete(userId: Int, spaceId: Int, id: Int): Unit = transaction {
        requireOwnTask(userId, spaceId, id)
        val deleted = TaskEntity.deleteWhere { (TaskEntity.id eq id) and (TaskEntity.spaceId eq spaceId) }
        if (deleted == 0) throw ApiException(HttpStatusCode.BadRequest, "Task $id was not found")
    }

    fun complete(userId: Int, spaceId: Int, id: Int): Task = transaction {
        requireOwnTask(userId, spaceId, id)
        val row = TaskEntity.selectAll().where { (TaskEntity.id eq id) and (TaskEntity.spaceId eq spaceId) }.singleOrNull()
            ?: throw ApiException(HttpStatusCode.BadRequest, "Task $id was not found")
        val repetition = row[TaskEntity.repetitionJson]?.let { json.decodeFromString<TaskRepetition>(it) }
        if (repetition == null) {
            TaskEntity.update({ (TaskEntity.id eq id) and (TaskEntity.spaceId eq spaceId) }) { it[isDone] = true }
        } else {
            TODO("Not implemented yet: repeating tasks are not supported yet")
        }
        TaskEntity.selectAll().where { (TaskEntity.id eq id) and (TaskEntity.spaceId eq spaceId) }.single().let(::toTask)
    }

    private fun validate(input: TaskInput) {
        if (input.title.isBlank()) throw ApiException(HttpStatusCode.BadRequest, "Title must not be blank")
        if (input.lifetimeMillis <= 0) throw ApiException(HttpStatusCode.BadRequest, "Lifetime must be positive")
    }

    private fun requireOwnSpace(userId: Int, spaceId: Int) {
        if (SpaceEntity.selectAll().where { (SpaceEntity.id eq spaceId) and (SpaceEntity.userId eq userId) }.empty()) {
            throw ApiException(HttpStatusCode.BadRequest, "Space not found")
        }
    }

    private fun requireOwnTask(userId: Int, spaceId: Int, id: Int) {
        if (!ownsTask(userId, spaceId, id)) {
            throw ApiException(HttpStatusCode.BadRequest, "Task $id was not found")
        }
    }

    private fun ownsTask(userId: Int, spaceId: Int, id: Int): Boolean =
        TaskEntity.innerJoin(SpaceEntity)
            .selectAll()
            .where { (TaskEntity.id eq id) and (TaskEntity.spaceId eq spaceId) and (SpaceEntity.userId eq userId) }
            .singleOrNull() != null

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
