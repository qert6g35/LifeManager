package com.kulczycki.piotr.lifemanager.database.models

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable


object SpaceEntity : IntIdTable("spaces") {
    val name = varchar("name", 256)
}

object TaskEntity : IntIdTable("tasks") {
    val spaceId = reference("spaceId", SpaceEntity.id)
    val title = varchar("title", 256)
    val description = varchar("description", 4096)
    val startEpochMillis = long("startEpochMillis")
    val lifetimeMillis = long("lifetimeMillis")
    val isDone = bool("isDone").default(false)
    val repetitionJson = varchar("repetitionJson", 4096).nullable()
    val repetitionIndex = integer("repetitionIndex").default(0)
}
