package com.kulczycki.piotr.lifemanager

import com.kulczycki.piotr.lifemanager.network.TaskClient
import com.kulczycki.piotr.lifemanager.network.createTaskHttpClient
import com.kulczycki.piotr.lifemanager.repos.TasksRepository
import org.koin.dsl.module

val appModule = module {
    single { createTaskHttpClient() }
    single { TaskClient("http://localhost:$SERVER_PORT", get()) }
    single { TasksRepository(get()) }
}

