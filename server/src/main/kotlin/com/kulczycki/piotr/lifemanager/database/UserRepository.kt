package com.kulczycki.piotr.lifemanager.database

import com.kulczycki.piotr.lifemanager.database.models.SpaceEntity
import com.kulczycki.piotr.lifemanager.database.models.UserEntity
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update

class UserRepository {
    fun create(name: String, pin: String): Int = transaction {
        require(name.isNotBlank()) { "Name must not be blank" }
        require(pin.length >= 4 && pin.all(Char::isDigit)) { "PIN must contain at least 4 digits" }
        val id = UserEntity.insertAndGetId {
            it[UserEntity.name] = name.trim()
            it[pinHash] = PinHasher.hash(pin)
        }.value
        SpaceEntity.update({
            (SpaceEntity.id eq com.kulczycki.piotr.lifemanager.api.DEFAULT_SPACE_ID) and
                (SpaceEntity.userId eq null)
        }) {
            it[userId] = id
        }
        id
    }

    fun authenticate(pin: String): Int? = transaction {
        UserEntity.selectAll().firstOrNull { PinHasher.matches(pin, it[UserEntity.pinHash]) }?.get(UserEntity.id)?.value
    }
}
