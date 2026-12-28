package com.kulczycki.piotr.lifemanager.database

import com.kulczycki.piotr.lifemanager.api.AuthConfig
import com.kulczycki.piotr.lifemanager.api.AuthResponse
import com.kulczycki.piotr.lifemanager.database.models.SpaceEntity
import com.kulczycki.piotr.lifemanager.database.models.UserEntity
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update

data class AuthenticatedUser(val id: Int, val name: String) {
    val authResponse get(): AuthResponse = AuthResponse(
        name = name,
        token = AuthConfig.token(id),
    )
}

class UserRepository {
    fun create(name: String, pin: String): Int = transaction {
        val normalizedName = name.trim()
        require(normalizedName.isNotBlank()) { "Name must not be blank" }
        require(pin.length >= 4 && pin.all(Char::isDigit)) { "PIN must contain at least 4 digits" }
        require(UserEntity.selectAll().none { it[UserEntity.name].equals(normalizedName, ignoreCase = true) }) {
            "Name is already in use"
        }
        val id = UserEntity.insertAndGetId {
            it[UserEntity.name] = normalizedName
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

    fun authenticate(name: String, pin: String): AuthenticatedUser? = transaction {
        val normalizedName = name.trim()
        val user = UserEntity.selectAll()
            .firstOrNull { it[UserEntity.name].equals(normalizedName, ignoreCase = true) }
            ?: return@transaction null
        if (PinHasher.matches(pin, user[UserEntity.pinHash])) {
            AuthenticatedUser(id = user[UserEntity.id].value, name = user[UserEntity.name])
        } else {
            null
        }
    }
}
