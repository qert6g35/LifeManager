package com.kulczycki.piotr.lifemanager.database.models

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object UserEntity : IntIdTable("users") {
    val name = varchar("name", 256).uniqueIndex("users_name_unique")
    val pinHash = varchar("pinHash", 512)
}
