package com.kulczycki.piotr.lifemanager.database

import com.kulczycki.piotr.lifemanager.database.models.SpaceEntity
import com.kulczycki.piotr.lifemanager.database.models.TaskEntity
import com.kulczycki.piotr.lifemanager.api.DEFAULT_SPACE_ID
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object DatabaseConfig {
    private const val driver = "org.h2.Driver"
    private const val url = "jdbc:h2:./data/life_manager;MODE=MYSQL;IGNORECASE=TRUE"

    fun setUp() {
        Database.connect(url, driver = driver)
        transaction {
            SchemaUtils.createMissingTablesAndColumns(SpaceEntity, TaskEntity)
            SpaceEntity.insertIgnore {
                it[id] = DEFAULT_SPACE_ID
                it[name] = "Default space"
            }
        }
    }
}