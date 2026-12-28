package com.kulczycki.piotr.lifemanager.database

import com.kulczycki.piotr.lifemanager.database.models.SpaceEntity
import com.kulczycki.piotr.lifemanager.database.models.TaskEntity
import com.kulczycki.piotr.lifemanager.database.models.UserEntity
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object DatabaseConfig {
    private const val driver = "org.h2.Driver"
    private const val url = "jdbc:h2:./data/life_manager;MODE=MYSQL;IGNORECASE=TRUE"

    fun setUp() {
        val db = Database.connect(url, driver = driver)
        transaction(db){
            SchemaUtils.createMissingTablesAndColumns(UserEntity, SpaceEntity, TaskEntity)
        }
    }
}