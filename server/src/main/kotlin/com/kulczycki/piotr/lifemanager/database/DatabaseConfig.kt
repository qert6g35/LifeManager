package com.kulczycki.piotr.lifemanager.database

import com.kulczycki.piotr.lifemanager.database.models.SpaceEntity
import com.kulczycki.piotr.lifemanager.database.models.TaskEntity
import com.kulczycki.piotr.lifemanager.database.models.UserEntity
import com.kulczycki.piotr.lifemanager.api.DEFAULT_SPACE_ID
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.insertIgnore
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object DatabaseConfig {
    private const val driver = "org.h2.Driver"
    private const val url = "jdbc:h2:./data/life_manager;MODE=MYSQL;IGNORECASE=TRUE"

    fun setUp() {
        val db = Database.connect(url, driver = driver)
        transaction(db){
            SchemaUtils.createMissingTablesAndColumns(UserEntity, SpaceEntity, TaskEntity)
            val defaultUserId = UserEntity.insertAndGetId {
                it[name] = "Default user"
                it[pinHash] = PinHasher.hash("1234")
            }
            SpaceEntity.insertIgnore {
                it[id] = DEFAULT_SPACE_ID
                it[name] = "Default space"
                it[userId] = defaultUserId.value
            }
        }
    }
}