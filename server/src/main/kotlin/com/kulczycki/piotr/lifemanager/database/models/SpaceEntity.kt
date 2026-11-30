package com.kulczycki.piotr.lifemanager.database.models

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object SpaceEntity : IntIdTable("spaces") {
    val name = varchar("name", 256)
    val userId = reference("userId", UserEntity.id)
}