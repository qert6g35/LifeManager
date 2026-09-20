package com.kulczycki.piotr.lifemanager.database

import com.kulczycki.piotr.lifemanager.api.SpaceInput
import com.kulczycki.piotr.lifemanager.database.models.SpaceEntity
import com.kulczycki.piotr.lifemanager.database.models.TaskEntity
import com.kulczycki.piotr.lifemanager.domainModels.Space
import com.kulczycki.piotr.lifemanager.domainModels.Task
import com.kulczycki.piotr.lifemanager.domainModels.TaskRepetition
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update

class SpaceRepository(
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    fun list(): List<Space> = transaction {
        SpaceEntity
            .selectAll()
            .map(::toSpace)
    }

    fun get(id: Int): Space = transaction {
        SpaceEntity
            .selectAll()
            .where { SpaceEntity.id eq id }
            .single()
            .let(::toSpace)
    }

    fun create(input: SpaceInput): Space = transaction {
        validate(input)
        val id = SpaceEntity.insertAndGetId {
            it[SpaceEntity.name] = input.name.trim()
        }.value

        SpaceEntity
            .selectAll()
            .where { SpaceEntity.id eq id }
            .single()
            .let(::toSpace)
    }

    fun update(id: Int, input: SpaceInput): Space = transaction {
        validate(input)
        val updated = SpaceEntity.update({ SpaceEntity.id eq id }) {
            it[SpaceEntity.name] = input.name.trim()
        }
        if (updated == 0) error("Space $id was not found")

        SpaceEntity
            .selectAll()
            .where { SpaceEntity.id eq id }
            .single()
            .let(::toSpace)
    }

    fun delete(id: Int): Boolean = transaction {
        SpaceEntity.deleteWhere { SpaceEntity.id eq id } > 0
    }

    private fun validate(input: SpaceInput) {
        require(input.name.isNotBlank()) { "Space name must not be blank" }
    }

    private fun toSpace(row: ResultRow): Space {
        val spaceId = row[SpaceEntity.id].value
        val tasks = TaskEntity
            .selectAll()
            .where { TaskEntity.spaceId eq spaceId }
            .map(::toTask)

        return Space(
            id = spaceId,
            name = row[SpaceEntity.name],
            tasks = tasks,
        )
    }

    private fun toTask(row: ResultRow) = Task(
        id = row[TaskEntity.id].value,
        title = row[TaskEntity.title],
        description = row[TaskEntity.description],
        startEpochMillis = row[TaskEntity.startEpochMillis],
        lifetimeMillis = row[TaskEntity.lifetimeMillis],
        isDone = row[TaskEntity.isDone],
        repetition = row[TaskEntity.repetitionJson]?.let {
            json.decodeFromString<TaskRepetition>(it)
        },
    )
}
