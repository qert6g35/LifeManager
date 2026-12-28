package com.kulczycki.piotr.lifemanager

import com.kulczycki.piotr.lifemanager.database.SpaceRepository
import com.kulczycki.piotr.lifemanager.database.TaskRepository
import com.kulczycki.piotr.lifemanager.database.UserRepository
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val serverModule = module {
    single { Json { ignoreUnknownKeys = true } }
    single { UserRepository() }
    single { SpaceRepository(get()) }
    single { TaskRepository(get()) }
}

