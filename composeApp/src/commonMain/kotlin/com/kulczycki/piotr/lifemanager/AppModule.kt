package com.kulczycki.piotr.lifemanager

import com.kulczycki.piotr.lifemanager.network.AuthClient
import com.kulczycki.piotr.lifemanager.network.TaskClient
import com.kulczycki.piotr.lifemanager.network.createTaskHttpClient
import com.kulczycki.piotr.lifemanager.repos.TasksRepository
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
    single { TaskClient("http://localhost:$SERVER_PORT", get()) }
    single { TasksRepository(get()) }
    single<AppNavigationManager> { AppNavigationManagerImpl() }
}
