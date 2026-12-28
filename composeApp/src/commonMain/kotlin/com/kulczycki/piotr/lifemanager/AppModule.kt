package com.kulczycki.piotr.lifemanager

import com.kulczycki.piotr.lifemanager.network.AuthClient
import com.kulczycki.piotr.lifemanager.network.SpaceClient
import com.kulczycki.piotr.lifemanager.network.TaskClient
import com.kulczycki.piotr.lifemanager.network.createTaskHttpClient
import com.kulczycki.piotr.lifemanager.repos.TasksRepository
import com.kulczycki.piotr.lifemanager.repos.SpacesRepository
import com.kulczycki.piotr.lifemanager.session.UserSession
import com.kulczycki.piotr.lifemanager.ui.auth.AuthViewModel
import com.kulczycki.piotr.lifemanager.ui.navigation.AppNavigationManager
import com.kulczycki.piotr.lifemanager.ui.navigation.AppNavigationManagerImpl
import org.koin.dsl.module

val appModule = module {
    single { createTaskHttpClient() }
    single { AuthClient("http://localhost:$SERVER_PORT", get()) }
    single { UserSession(get()) }
    single { AuthViewModel(get()) }
    single {
        val userSession = get<UserSession>()
        TaskClient("http://localhost:$SERVER_PORT", get()) { userSession.token.value }
    }
    single { TasksRepository(get()) }
    single {
        val userSession = get<UserSession>()
        SpaceClient("http://localhost:$SERVER_PORT", get()) { userSession.token.value }
    }
    single { SpacesRepository(get()) }
    single<AppNavigationManager> { AppNavigationManagerImpl() }
}
